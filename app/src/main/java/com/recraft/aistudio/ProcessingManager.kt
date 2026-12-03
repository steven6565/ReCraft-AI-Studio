package com.recraft.aistudio

import android.content.Context
import androidx.media3.common.MimeTypes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class JobState(
    val project: Project? = null,
    val running: Boolean = false,
    val stage: String = "",
    val progress: Float = 0f,
    val etaMs: Long = -1L,
    val error: String = "",
    val done: Boolean = false
)

/**
 * Application-scoped processing job. The actual render runs through Media3 Transformer on the
 * main looper (required by Media3) while analysis and file IO run on IO threads. Progress is
 * persisted after every stage so a killed app shows an honest "Interrupted" state on restart.
 */
object ProcessingManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val _state = MutableStateFlow(JobState())
    val state: StateFlow<JobState> = _state.asStateFlow()
    private var job: Job? = null

    val isRunning: Boolean get() = job?.isActive == true

    fun start(context: Context, project: Project, store: ProjectStore) {
        if (isRunning) return
        val app = context.applicationContext
        val startedAt = System.currentTimeMillis()
        var current = project.copy(
            status = Project.STATUS_ANALYZING,
            stage = "Starting",
            progress = 0.01f,
            exportedUri = "",
            log = ""
        )
        store.save(current)

        fun publish(stage: String, progress: Float) {
            val safe = progress.coerceIn(0f, 1f)
            val eta = if (safe > 0.04f && safe < 1f) {
                ((System.currentTimeMillis() - startedAt) * ((1f - safe) / safe)).toLong()
            } else {
                -1L
            }
            current = current.copy(stage = stage, progress = safe)
            store.save(current)
            _state.value = JobState(current, true, stage, safe, eta, "", false)
            ProcessingService.update(app, current.name, stage, safe)
        }

        val launched = scope.launch {
            try {
                ProcessingService.start(app, current.name, "Starting")
                publish("AI analysis", 0.02f)
                val analysis = VideoAnalyzer(app).analyze(current) { fraction, stage ->
                    publish(stage, 0.02f + fraction * 0.18f)
                }
                current = current.copy(
                    log = "On-device analysis: ${analysis.sampleCount} frames sampled, " +
                        "${analysis.sceneCutsMs.size} scene cuts, " +
                        "average motion ${"%.3f".format(analysis.averageMotion)}.\n" +
                        "Highlight window: ${analysis.highlightStartMs / 1000}s–" +
                        "${analysis.highlightEndMs / 1000}s"
                )
                val trim = when (current.mode) {
                    Project.MODE_HIGHLIGHT -> analysis.highlightStartMs to analysis.highlightEndMs
                    Project.MODE_MANUAL -> current.trimStartMs to current.trimEndSafe
                    else -> 0L to current.durationMs
                }
                current = current.copy(
                    trimStartMs = trim.first,
                    trimEndMs = trim.second,
                    status = Project.STATUS_RENDERING
                )
                publish("Auto edit: ${current.mode}", 0.22f)

                val (width, height) = ExportEngine.targetSize(current.resolution, current.aspect)
                val mime = if (current.codec == "H.265") MimeTypes.VIDEO_H265 else MimeTypes.VIDEO_H264
                val options = ExportOptions(
                    targetWidth = width,
                    targetHeight = height,
                    trimStartMs = trim.first,
                    trimEndMs = trim.second,
                    includeAudio = current.hasAudio,
                    videoMimeType = mime,
                    caption = if (current.captionsEnabled) current.captionText else ""
                )
                val uri = ExportEngine(app).export(current, options) { fraction, stage ->
                    publish(stage, 0.24f + fraction * 0.72f)
                }
                current = current.copy(
                    status = Project.STATUS_EXPORTED,
                    stage = "Exported",
                    progress = 1f,
                    exportedUri = uri.toString()
                )
                store.save(current)
                _state.value = JobState(current, false, "Exported", 1f, 0L, "", true)
            } catch (e: CancellationException) {
                current = current.copy(
                    status = Project.STATUS_CANCELLED,
                    stage = "Cancelled by you",
                    progress = 0f
                )
                store.save(current)
                _state.value = JobState(current, false, "Cancelled", 0f, -1L, "", false)
            } catch (e: Exception) {
                val message = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
                current = current.copy(
                    status = Project.STATUS_FAILED,
                    stage = "Failed",
                    progress = 0f,
                    log = current.log + "\nError: $message"
                )
                store.save(current)
                _state.value = JobState(current, false, "Failed", 0f, -1L, message, false)
            } finally {
                ProcessingService.stop(app)
            }
        }
        job = launched
        launched.invokeOnCompletion {
            if (job === launched) job = null
        }
    }

    fun cancel() {
        job?.cancel()
    }

    fun reset() {
        if (!isRunning) _state.value = JobState()
    }
}
