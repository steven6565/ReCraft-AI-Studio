package com.recraft.aistudio

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

/**
 * On-device scene analysis used by Auto Edit. It samples real frames from the selected video,
 * measures frame-to-frame luminance/colour change, finds scene cuts and picks the most active
 * window as a highlight. No network and no API key are involved.
 */
class VideoAnalyzer(private val context: Context) {

    data class Result(
        val sceneCutsMs: List<Long>,
        val highlightStartMs: Long,
        val highlightEndMs: Long,
        val sampleCount: Int,
        val averageMotion: Float
    )

    suspend fun analyze(
        project: Project,
        onProgress: suspend (Float, String) -> Unit
    ): Result = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, Uri.parse(project.uri))
            val duration = project.durationMs.coerceAtLeast(1L)
            val samples = ((duration / 2_000L).coerceIn(8L, 90L)).toInt()
            var previous: IntArray? = null
            val changes = ArrayList<Pair<Long, Float>>(samples)
            val cuts = ArrayList<Long>()
            var totalMotion = 0f

            for (index in 0 until samples) {
                coroutineContext.ensureActive()
                val atMs = duration * index / samples
                val bitmap = runCatching {
                    retriever.getFrameAtTime(
                        atMs * 1_000L,
                        MediaMetadataRetriever.OPTION_CLOSEST_SYNC
                    )
                }.getOrNull()
                if (bitmap != null) {
                    val small = Bitmap.createScaledBitmap(bitmap, 24, 24, true)
                    if (small !== bitmap) bitmap.recycle()
                    val pixels = IntArray(24 * 24)
                    small.getPixels(pixels, 0, 24, 0, 0, 24, 24)
                    small.recycle()
                    val current = pixels
                    val prev = previous
                    if (prev != null) {
                        var diff = 0L
                        for (i in current.indices) {
                            val a = current[i]
                            val b = prev[i]
                            diff += kotlin.math.abs(((a shr 16) and 0xFF) - ((b shr 16) and 0xFF))
                            diff += kotlin.math.abs(((a shr 8) and 0xFF) - ((b shr 8) and 0xFF))
                            diff += kotlin.math.abs((a and 0xFF) - (b and 0xFF))
                        }
                        val motion = diff.toFloat() / (current.size * 3 * 255f)
                        changes += atMs to motion
                        totalMotion += motion
                        if (motion > 0.16f) cuts += atMs
                    }
                    previous = current
                }
                onProgress(
                    (index + 1).toFloat() / samples,
                    "AI analysis: scene ${index + 1} of $samples"
                )
            }

            val windowMs = highlightWindow(duration)
            var bestStart = 0L
            var bestScore = -1f
            if (duration <= windowMs) {
                bestStart = 0L
                bestScore = changes.sumOf { it.second.toDouble() }.toFloat()
            } else {
                val step = (duration / 120L).coerceAtLeast(500L)
                var start = 0L
                while (start + windowMs <= duration) {
                    val end = start + windowMs
                    val score = changes
                        .asSequence()
                        .filter { it.first in start..end }
                        .sumOf { it.second.toDouble() }
                        .toFloat()
                    if (score > bestScore) {
                        bestScore = score
                        bestStart = start
                    }
                    start += step
                }
            }

            val alignedStart = cuts.filter { it <= bestStart }.maxOrNull()?.coerceAtLeast(0L) ?: bestStart
            val start = alignedStart.coerceIn(0L, (duration - windowMs).coerceAtLeast(0L))
            val end = (start + windowMs).coerceAtMost(duration)
            val average = if (changes.isEmpty()) 0f else totalMotion / changes.size

            Result(
                sceneCutsMs = cuts.distinct().sorted().take(40),
                highlightStartMs = start,
                highlightEndMs = end.coerceAtLeast(start + 1_000L),
                sampleCount = samples,
                averageMotion = average
            )
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun highlightWindow(durationMs: Long): Long = when {
        durationMs <= 12_000L -> durationMs
        durationMs <= 60_000L -> 12_000L
        durationMs <= 300_000L -> 20_000L
        else -> 30_000L
    }
}
