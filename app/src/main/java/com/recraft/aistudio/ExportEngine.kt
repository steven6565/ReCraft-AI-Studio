package com.recraft.aistudio

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.BackgroundColorSpan
import android.text.style.ForegroundColorSpan
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.OverlaySettings
import androidx.media3.effect.Presentation
import androidx.media3.effect.TextOverlay
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.roundToInt

data class ExportOptions(
    val targetWidth: Int,
    val targetHeight: Int,
    val trimStartMs: Long,
    val trimEndMs: Long,
    val includeAudio: Boolean,
    val videoMimeType: String,
    val caption: String = ""
)

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
class ExportEngine(private val context: Context) {

    suspend fun export(
        project: Project,
        options: ExportOptions,
        onProgress: (Float, String) -> Unit
    ): Uri {
        val output = File(context.cacheDir, "recraft_${project.id}_${System.currentTimeMillis()}.mp4")
        if (output.exists()) output.delete()
        try {
            var mime = options.videoMimeType
            onProgress(0.26f, "Preparing hardware encoder")
            try {
                render(project, options.copy(videoMimeType = mime), output, onProgress)
            } catch (e: ExportException) {
                val unsupported = e.errorCode == ExportException.ERROR_CODE_ENCODER_INIT_FAILED ||
                    e.errorCode == ExportException.ERROR_CODE_ENCODING_FORMAT_UNSUPPORTED
                if (mime == MimeTypes.VIDEO_H265 && unsupported) {
                    output.delete()
                    mime = MimeTypes.VIDEO_H264
                    onProgress(0.26f, "H.265 unavailable on this device — retrying with H.264")
                    render(project, options.copy(videoMimeType = mime), output, onProgress)
                } else {
                    throw e
                }
            }
            if (!output.exists() || output.length() < 1024L) {
                error("The encoder produced an empty file")
            }
            onProgress(0.96f, "Saving MP4 to the gallery")
            val saved = withContext(Dispatchers.IO) { saveToGallery(output, project) }
            withContext(Dispatchers.IO) { verify(saved) }
            onProgress(1f, "Export complete")
            return saved
        } finally {
            if (output.exists()) output.delete()
        }
    }

    private suspend fun render(
        project: Project,
        options: ExportOptions,
        output: File,
        onProgress: (Float, String) -> Unit
    ) = withContext(Dispatchers.Main) {
        coroutineScope {
            val start = options.trimStartMs.coerceAtLeast(0L)
            val end = options.trimEndMs.coerceAtMost(project.durationMs)
            val hasTrim = end > start && (start > 0L || end < project.durationMs)
            val clipping = MediaItem.ClippingConfiguration.Builder().apply {
                setStartPositionMs(start)
                if (hasTrim) setEndPositionMs(end)
            }.build()
            val mediaItem = MediaItem.Builder()
                .setUri(Uri.parse(project.uri))
                .setClippingConfiguration(clipping)
                .build()

            val videoEffects = ArrayList<Effect>()
            videoEffects += Presentation.createForWidthAndHeight(
                options.targetWidth,
                options.targetHeight,
                Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP
            )
            if (options.caption.isNotBlank()) {
                videoEffects += captionEffect(options.caption, options.targetHeight)
            }
            val effects = if (videoEffects.isEmpty()) {
                Effects.EMPTY
            } else {
                Effects(emptyList(), videoEffects)
            }
            val edited = EditedMediaItem.Builder(mediaItem)
                .setRemoveAudio(!options.includeAudio || !project.hasAudio)
                .setEffects(effects)
                .build()

            val transformer = Transformer.Builder(context)
                .setVideoMimeType(options.videoMimeType)
                .setAudioMimeType(MimeTypes.AUDIO_AAC)
                .build()
            val finished = AtomicBoolean(false)
            val poller = launch {
                val holder = ProgressHolder()
                while (isActive && !finished.get()) {
                    val state = transformer.getProgress(holder)
                    if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                        val fraction = (holder.progress / 100f).coerceIn(0f, 1f)
                        onProgress(0.27f + fraction * 0.66f, "Rendering ${(fraction * 100).roundToInt()}%")
                    }
                    delay(250)
                }
            }
            try {
                suspendCancellableCoroutine<Unit> { continuation ->
                    continuation.invokeOnCancellation {
                        Handler(Looper.getMainLooper()).post { transformer.cancel() }
                    }
                    transformer.addListener(object : Transformer.Listener {
                        override fun onCompleted(
                            composition: Composition,
                            exportResult: ExportResult
                        ) {
                            if (finished.compareAndSet(false, true)) continuation.resume(Unit)
                        }

                        override fun onError(
                            composition: Composition,
                            exportResult: ExportResult,
                            exportException: ExportException
                        ) {
                            if (finished.compareAndSet(false, true)) {
                                continuation.resumeWithException(exportException)
                            }
                        }
                    })
                    onProgress(0.27f, "Starting render")
                    transformer.start(edited, output.absolutePath)
                }
            } catch (e: CancellationException) {
                transformer.cancel()
                throw e
            } finally {
                finished.set(true)
                poller.cancel()
            }
        }
    }

    private fun captionEffect(text: String, targetHeight: Int): Effect {
        val size = (targetHeight / 20).coerceAtLeast(28)
        val span = SpannableString(text.trim()).apply {
            setSpan(ForegroundColorSpan(Color.WHITE), 0, length, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE)
            setSpan(
                BackgroundColorSpan(Color.argb(170, 0, 0, 0)),
                0,
                length,
                SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            setSpan(AbsoluteSizeSpan(size, true), 0, length, SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        val settings = OverlaySettings.Builder()
            .setBackgroundFrameAnchor(0f, 0.72f)
            .build()
        return OverlayEffect(listOf(TextOverlay.createStaticTextOverlay(span, settings)))
    }

    private fun saveToGallery(file: File, project: Project): Uri {
        val resolver = context.contentResolver
        val safeName = project.name.substringBeforeLast('.')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "ReCraft_video" }
        val values = ContentValues().apply {
            put(
                MediaStore.Video.Media.DISPLAY_NAME,
                "ReCraft_${safeName}_${System.currentTimeMillis()}.mp4"
            )
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/ReCraft AI Studio")
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Android media library refused the output file")
        try {
            resolver.openOutputStream(uri)?.use { out ->
                file.inputStream().use { input -> input.copyTo(out, 256 * 1024) }
            } ?: error("Could not open the output media file")
            resolver.update(
                uri,
                ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) },
                null,
                null
            )
            return uri
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }

    private fun verify(uri: Uri) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            if (duration <= 0L) error("Exported file could not be read back")
        } finally {
            runCatching { retriever.release() }
        }
    }

    companion object {
        fun targetSize(resolution: String, aspect: String): Pair<Int, Int> {
            val shortSide = when (resolution) {
                "720p" -> 720
                "4K" -> 2160
                else -> 1080
            }
            return when (aspect) {
                "9:16" -> shortSide to (shortSide * 16 / 9)
                "1:1" -> shortSide to shortSide
                else -> (shortSide * 16 / 9) to shortSide
            }
        }
    }
}
