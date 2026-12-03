package com.recraft.aistudio

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class ProjectStore(private val context: Context) {
    private val prefs = context.getSharedPreferences("recraft_projects_v3", Context.MODE_PRIVATE)
    private val key = "items"

    fun all(): List<Project> = runCatching {
        val array = JSONArray(prefs.getString(key, "[]"))
        (0 until array.length())
            .mapNotNull { i -> runCatching { fromJson(array.getJSONObject(i)) }.getOrNull() }
            .sortedByDescending { it.createdAt }
    }.getOrDefault(emptyList())

    fun save(project: Project) {
        val items = all().filterNot { it.id == project.id } + project
        val array = JSONArray()
        items.forEach { array.put(toJson(it)) }
        prefs.edit().putString(key, array.toString()).apply()
    }

    fun delete(id: String) {
        val project = all().firstOrNull { it.id == id }
        val items = all().filterNot { it.id == id }
        val array = JSONArray()
        items.forEach { array.put(toJson(it)) }
        prefs.edit().putString(key, array.toString()).apply()
        project?.thumbnailPath?.takeIf { it.isNotBlank() }?.let { runCatching { File(it).delete() } }
    }

    fun recoverInterrupted(): List<Project> {
        all().forEach { project ->
            if (project.status in Project.ACTIVE_STATUSES) {
                save(
                    project.copy(
                        status = Project.STATUS_INTERRUPTED,
                        stage = "Previous run stopped before it finished",
                        progress = 0f,
                        log = project.log + "\nInterrupted: the app was closed while processing."
                    )
                )
            }
        }
        return all()
    }

    fun create(uri: Uri): Project {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            if (duration <= 0L) error("The selected file has no readable video duration")
            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                ?.toIntOrNull() ?: 0
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                ?.toIntOrNull() ?: 0
            val rotation = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
                ?.toIntOrNull() ?: 0
            val hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) == "yes"
            var frameRate = 0f
            var bitrate = 0
            runCatching {
                val extractor = MediaExtractor()
                try {
                    extractor.setDataSource(context, uri, null)
                    for (i in 0 until extractor.trackCount) {
                        val format = extractor.getTrackFormat(i)
                        if (format.getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true) {
                            frameRate = if (format.containsKey(MediaFormat.KEY_FRAME_RATE)) {
                                format.getInteger(MediaFormat.KEY_FRAME_RATE).toFloat()
                            } else 0f
                            bitrate = if (format.containsKey(MediaFormat.KEY_BIT_RATE)) {
                                format.getInteger(MediaFormat.KEY_BIT_RATE)
                            } else 0
                            break
                        }
                    }
                } finally {
                    runCatching { extractor.release() }
                }
            }
            val swapped = rotation == 90 || rotation == 270
            val displayWidth = if (swapped) height else width
            val displayHeight = if (swapped) width else height
            val id = UUID.randomUUID().toString()
            val thumbnail = makeThumbnail(retriever, id)
            val project = Project(
                id = id,
                name = displayName(uri),
                uri = uri.toString(),
                durationMs = duration,
                width = displayWidth,
                height = displayHeight,
                hasAudio = hasAudio,
                trimEndMs = duration,
                thumbnailPath = thumbnail,
                log = "Imported ${displayWidth}x${displayHeight}, ${duration / 1000}s, " +
                    "${frameRate.toInt()} fps, ${bitrate / 1000} kbps, audio=$hasAudio"
            )
            save(project)
            return project
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun makeThumbnail(retriever: MediaMetadataRetriever, id: String): String = runCatching {
        val bitmap = retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: return ""
        val dir = File(context.filesDir, "thumbnails").apply { mkdirs() }
        val file = File(dir, "$id.jpg")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 84, it) }
        bitmap.recycle()
        file.absolutePath
    }.getOrDefault("")

    private fun displayName(uri: Uri): String =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        } ?: "Untitled video"

    private fun toJson(p: Project) = JSONObject().apply {
        put("id", p.id); put("name", p.name); put("uri", p.uri); put("duration", p.durationMs)
        put("width", p.width); put("height", p.height); put("audio", p.hasAudio); put("mode", p.mode)
        put("status", p.status); put("stage", p.stage); put("progress", p.progress.toDouble())
        put("exported", p.exportedUri); put("trimStart", p.trimStartMs); put("trimEnd", p.trimEndMs)
        put("resolution", p.resolution); put("aspect", p.aspect); put("codec", p.codec)
        put("captions", p.captionsEnabled); put("captionText", p.captionText)
        put("thumbnail", p.thumbnailPath); put("created", p.createdAt); put("log", p.log)
    }

    private fun fromJson(o: JSONObject): Project {
        val duration = o.optLong("duration")
        return Project(
            id = o.getString("id"),
            name = o.optString("name", "Untitled video"),
            uri = o.getString("uri"),
            durationMs = duration,
            width = o.optInt("width"),
            height = o.optInt("height"),
            hasAudio = o.optBoolean("audio"),
            mode = o.optString("mode", Project.MODE_FULL),
            status = o.optString("status", Project.STATUS_READY),
            stage = o.optString("stage"),
            progress = o.optDouble("progress", 0.0).toFloat(),
            exportedUri = o.optString("exported"),
            trimStartMs = o.optLong("trimStart"),
            trimEndMs = o.optLong("trimEnd", duration),
            resolution = o.optString("resolution", "1080p"),
            aspect = o.optString("aspect", "16:9"),
            codec = o.optString("codec", "H.264"),
            captionsEnabled = o.optBoolean("captions"),
            captionText = o.optString("captionText"),
            thumbnailPath = o.optString("thumbnail"),
            createdAt = o.optLong("created", System.currentTimeMillis()),
            log = o.optString("log")
        )
    }
}
