package com.recraft.aistudio

data class Project(
    val id: String,
    val name: String,
    val uri: String,
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val hasAudio: Boolean,
    val mode: String = MODE_FULL,
    val status: String = STATUS_READY,
    val stage: String = "",
    val progress: Float = 0f,
    val exportedUri: String = "",
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 0L,
    val resolution: String = "1080p",
    val aspect: String = "16:9",
    val codec: String = "H.264",
    val captionsEnabled: Boolean = false,
    val captionText: String = "",
    val thumbnailPath: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val log: String = ""
) {
    val trimEndSafe: Long get() = if (trimEndMs > trimStartMs) trimEndMs else durationMs
    val selectedDurationMs: Long get() = (trimEndSafe - trimStartMs).coerceAtLeast(0L)

    companion object {
        const val MODE_FULL = "Full Video Smart Edit"
        const val MODE_HIGHLIGHT = "AI Highlight Clips"
        const val MODE_MANUAL = "Manual Editor"

        const val STATUS_READY = "Ready to start"
        const val STATUS_ANALYZING = "Analyzing"
        const val STATUS_RENDERING = "Rendering"
        const val STATUS_EXPORTED = "Exported"
        const val STATUS_FAILED = "Failed"
        const val STATUS_CANCELLED = "Cancelled"
        const val STATUS_INTERRUPTED = "Interrupted"

        val ACTIVE_STATUSES = setOf(STATUS_ANALYZING, STATUS_RENDERING)
    }
}
