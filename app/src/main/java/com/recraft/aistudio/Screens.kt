package com.recraft.aistudio

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ClosedCaption
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal fun Header(
    title: String,
    subtitle: String = "RECRAFT AI STUDIO  •  v1.5.0",
    back: (() -> Unit)? = null
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (back != null) {
            IconButton(onClick = back) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
        }
        Image(
            painter = painterResource(R.drawable.ic_recraft),
            contentDescription = "ReCraft logo",
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Cyan, fontSize = 9.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
internal fun HomeScreen(
    projects: List<Project>,
    onNew: () -> Unit,
    onOpen: (Project) -> Unit,
    onProjects: () -> Unit,
    onModels: () -> Unit,
    onSettings: () -> Unit
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Header("ReCraft") }
        item {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF3B1E78), Color(0xFF102A3C), Color(0xFF0B0B12))
                        )
                    )
                    .padding(22.dp)
            ) {
                Column {
                    Text(
                        "CREATE ORIGINAL\nSTORIES",
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        lineHeight = 31.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "On-device editing. Optional AI. No watermark.",
                        color = Color(0xFFD8D2E5),
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = onNew,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("NEW PROJECT", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickAction(
                    title = "SMART AUTO EDIT",
                    subtitle = "Scene-aware local edit",
                    icon = Icons.Default.AutoAwesome,
                    modifier = Modifier.weight(1f),
                    onClick = onNew
                )
                QuickAction(
                    title = "IMPORT VIDEO",
                    subtitle = "MP4, MOV, MKV, WebM",
                    icon = Icons.Default.Videocam,
                    modifier = Modifier.weight(1f),
                    onClick = onNew
                )
            }
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    value = projects.size.toString(),
                    label = "PROJECTS",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = projects.count { it.status == Project.STATUS_EXPORTED }.toString(),
                    label = "EXPORTED",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    value = "100%",
                    label = "ON-DEVICE",
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "RECENT PROJECTS",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onProjects) { Text("View all", color = Cyan) }
            }
        }
        if (projects.isEmpty()) {
            item { EmptyCard("Import a video to create your first project.", onNew) }
        } else {
            items(projects.take(4)) { project ->
                ProjectCard(project) { onOpen(project) }
            }
        }
        item {
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("POWERED BY OPEN COMPONENTS", color = Cyan, fontSize = 10.sp, letterSpacing = 1.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Media3 Transformer rendering, real scene analysis and optional PeakCut-compatible speech models. " +
                            "PeakCut concepts are used under the MIT license with attribution.",
                        color = Muted,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onModels, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Memory, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Models", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = onSettings, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Tune, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Settings", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickAction(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier
            .height(92.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(Modifier.padding(14.dp)) {
            Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(21.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Text(subtitle, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel)) {
        Column(Modifier.padding(vertical = 14.dp, horizontal = 12.dp)) {
            Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 9.sp, letterSpacing = 0.8.sp)
        }
    }
}

@Composable
private fun EmptyCard(text: String, onNew: () -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.Movie, null, tint = Violet, modifier = Modifier.size(34.dp))
            Spacer(Modifier.height(8.dp))
            Text(text, color = Muted, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Button(onClick = onNew) { Text("IMPORT VIDEO") }
        }
    }
}

@Composable
internal fun ProjectsScreen(
    projects: List<Project>,
    onNew: () -> Unit,
    onOpen: (Project) -> Unit,
    onDelete: (Project) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<Project?>(null) }
    Column(Modifier.fillMaxSize()) {
        Header("Projects")
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${projects.size} saved locally",
                color = Muted,
                fontSize = 12.sp,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = onNew, shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Default.Add, null, Modifier.size(17.dp))
                Spacer(Modifier.width(5.dp))
                Text("New")
            }
        }
        Spacer(Modifier.height(10.dp))
        if (projects.isEmpty()) {
            EmptyCard("No projects yet. Import a video to begin.", onNew)
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(projects) { project ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) {
                            ProjectCard(project) { onOpen(project) }
                        }
                        IconButton(onClick = { pendingDelete = project }) {
                            Icon(Icons.Default.Delete, "Delete project", tint = Muted)
                        }
                    }
                }
            }
        }
    }
    val deleting = pendingDelete
    if (deleting != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete project?") },
            text = { Text("The project record and thumbnail are removed. The original video and exported MP4 are not deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    onDelete(deleting)
                    pendingDelete = null
                }) { Text("Delete", color = Bad) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
internal fun ProjectCard(project: Project, onClick: () -> Unit) {
    Card(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProjectThumb(project.thumbnailPath, Modifier.size(62.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    project.name,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    "${project.width}×${project.height}  •  ${formatDuration(project.durationMs)}  •  ${project.resolution}",
                    color = Muted,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(5.dp))
                StatusPill(project.status)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
internal fun ProjectThumb(path: String, modifier: Modifier) {
    val bitmap = remember(path) {
        path.takeIf { it.isNotBlank() }?.let {
            runCatching { BitmapFactory.decodeFile(it) }.getOrNull()
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = null,
            modifier = modifier.clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Panel2),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Movie, null, tint = Violet)
        }
    }
}

@Composable
internal fun StatusPill(status: String) {
    val color = when (status) {
        Project.STATUS_EXPORTED -> Good
        Project.STATUS_FAILED -> Bad
        Project.STATUS_CANCELLED, Project.STATUS_INTERRUPTED -> Warn
        Project.STATUS_ANALYZING, Project.STATUS_RENDERING -> Cyan
        else -> Muted
    }
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(status, color = color, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun SetupScreen(
    project: Project,
    job: JobState,
    onBack: () -> Unit,
    onUpdate: (Project) -> Unit,
    onStart: (Project) -> Unit
) {
    var mode by remember(project.id) { mutableStateOf(project.mode) }
    var resolution by remember(project.id) { mutableStateOf(project.resolution) }
    var aspect by remember(project.id) { mutableStateOf(project.aspect) }
    var codec by remember(project.id) { mutableStateOf(project.codec) }
    var captions by remember(project.id) { mutableStateOf(project.captionsEnabled) }
    var captionText by remember(project.id) { mutableStateOf(project.captionText) }
    var trimStart by remember(project.id) { mutableFloatStateOf(project.trimStartMs.toFloat()) }
    var trimEnd by remember(project.id) { mutableFloatStateOf(project.trimEndSafe.toFloat()) }
    var error by remember { mutableStateOf("") }
    val duration = project.durationMs.coerceAtLeast(1_000L)
    val thisJobRunning = job.running && job.project?.id == project.id

    fun persist() {
        onUpdate(
            project.copy(
                mode = mode,
                resolution = resolution,
                aspect = aspect,
                codec = codec,
                captionsEnabled = captions,
                captionText = captionText
            )
        )
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Header("Configure Project", back = onBack)
        VideoPreview(Uri.parse(project.uri))
        Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(
                project.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                "${project.width} × ${project.height}  •  ${formatDuration(project.durationMs)}  •  " +
                    if (project.hasAudio) "audio available" else "no audio track",
                color = Muted,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(18.dp))
            SectionTitle("EDITING MODE")
            ModeCard(
                title = Project.MODE_FULL,
                subtitle = "Keep the complete duration and render it with your export settings",
                selected = mode == Project.MODE_FULL,
                icon = Icons.Default.Movie
            ) { mode = Project.MODE_FULL; persist() }
            ModeCard(
                title = Project.MODE_HIGHLIGHT,
                subtitle = "Analyse scenes on-device and export the most active moment",
                selected = mode == Project.MODE_HIGHLIGHT,
                icon = Icons.Default.AutoAwesome
            ) { mode = Project.MODE_HIGHLIGHT; persist() }
            ModeCard(
                title = Project.MODE_MANUAL,
                subtitle = "Choose exact start and end points, then render",
                selected = mode == Project.MODE_MANUAL,
                icon = Icons.Default.ContentCut
            ) { mode = Project.MODE_MANUAL; persist() }

            Spacer(Modifier.height(20.dp))
            SectionTitle("TRIM")
            if (mode == Project.MODE_MANUAL) {
                Text(
                    "Start ${formatDuration(trimStart.toLong())}   •   End ${formatDuration(trimEnd.toLong())}   •   " +
                        "${formatDuration((trimEnd - trimStart).toLong())} selected",
                    color = Color.White,
                    fontSize = 12.sp
                )
                Slider(
                    value = trimStart,
                    onValueChange = { trimStart = it.coerceAtMost((trimEnd - 1_000f).coerceAtLeast(0f)) },
                    valueRange = 0f..duration.toFloat()
                )
                Slider(
                    value = trimEnd,
                    onValueChange = { trimEnd = it.coerceAtLeast((trimStart + 1_000f).coerceAtMost(duration.toFloat())) },
                    valueRange = 0f..duration.toFloat()
                )
            } else if (mode == Project.MODE_HIGHLIGHT) {
                Text(
                    "The best scene is selected after the on-device AI analysis stage.",
                    color = Muted,
                    fontSize = 12.sp
                )
            } else {
                Text("The full ${formatDuration(project.durationMs)} video is exported.", color = Muted, fontSize = 12.sp)
            }

            Spacer(Modifier.height(20.dp))
            SectionTitle("RESOLUTION")
            ChipRow(listOf("720p", "1080p", "4K"), resolution) { resolution = it; persist() }
            Spacer(Modifier.height(14.dp))
            SectionTitle("ASPECT RATIO")
            ChipRow(listOf("16:9", "9:16", "1:1"), aspect) { aspect = it; persist() }
            Spacer(Modifier.height(14.dp))
            SectionTitle("CODEC")
            ChipRow(listOf("H.264", "H.265"), codec) { codec = it; persist() }
            Spacer(Modifier.height(6.dp))
            Text(
                if (codec == "H.265") "H.265 uses HEVC. If this device cannot encode it, ReCraft retries with H.264."
                else "H.264 is the most compatible choice for social platforms.",
                color = Muted,
                fontSize = 11.sp
            )

            Spacer(Modifier.height(20.dp))
            SectionTitle("CAPTIONS")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Burn a caption into the export", color = Color.White, fontSize = 13.sp)
                    Text("Rendered by Media3, not a fake overlay.", color = Muted, fontSize = 11.sp)
                }
                Switch(checked = captions, onCheckedChange = { captions = it; persist() })
            }
            if (captions) {
                OutlinedTextField(
                    value = captionText,
                    onValueChange = { captionText = it; persist() },
                    label = { Text("Caption text") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3
                )
            }

            Spacer(Modifier.height(20.dp))
            SectionTitle("OUTPUT")
            Text(
                "${resolution} • ${aspect} • ${codec} • MP4 / AAC\n" +
                    "Saved to Movies/ReCraft AI Studio",
                color = Muted,
                fontSize = 12.sp
            )

            if (thisJobRunning) {
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { job.progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = Cyan
                )
                Text(job.stage, color = Cyan, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
            }
            if (error.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(error, color = Bad, fontSize = 12.sp)
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    val end = if (mode == Project.MODE_MANUAL) trimEnd.toLong() else project.durationMs
                    val start = if (mode == Project.MODE_MANUAL) trimStart.toLong() else 0L
                    if (mode == Project.MODE_MANUAL && end - start < 1_000L) {
                        error = "Select at least one second of video"
                        return@Button
                    }
                    if (captions && captionText.isBlank()) {
                        error = "Enter caption text or turn captions off"
                        return@Button
                    }
                    error = ""
                    onStart(
                        project.copy(
                            mode = mode,
                            resolution = resolution,
                            aspect = aspect,
                            codec = codec,
                            captionsEnabled = captions,
                            captionText = captionText,
                            trimStartMs = start,
                            trimEndMs = end,
                            status = Project.STATUS_READY,
                            stage = "",
                            progress = 0f,
                            exportedUri = "",
                            log = ""
                        )
                    )
                },
                enabled = !thisJobRunning,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(15.dp)
            ) {
                Icon(Icons.Default.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text("START PROJECT", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun ModeCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .then(
                if (selected) Modifier.border(1.dp, Violet, RoundedCornerShape(16.dp))
                else Modifier
            )
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) Color(0xFF24183D) else Panel
        )
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (selected) Violet else Muted, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(subtitle, color = Muted, fontSize = 11.sp)
            }
            Icon(
                if (selected) Icons.Default.CheckCircle else Icons.Default.ChevronRight,
                null,
                tint = if (selected) Violet else Muted
            )
        }
    }
}

@Composable
internal fun ChipRow(options: List<String>, selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            FilterChip(
                selected = option == selected,
                onClick = { onSelect(option) },
                label = { Text(option, fontSize = 11.sp) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        color = Cyan,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 1.1.sp,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
internal fun EditorScreen(
    project: Project,
    job: JobState,
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onRetry: () -> Unit,
    onShare: () -> Unit,
    onOpen: () -> Unit
) {
    val live = job.project?.takeIf { it.id == project.id } ?: project
    val running = job.running && live.id == project.id
    val progress = if (running) job.progress else live.progress
    val stage = if (running) job.stage else live.stage.ifBlank { live.status }
    val previewUri = live.exportedUri.takeIf { it.isNotBlank() }?.let { Uri.parse(it) }
        ?: Uri.parse(live.uri)

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Header(if (live.status == Project.STATUS_EXPORTED) "Export ready" else "Editor", back = onBack)
        VideoPreview(previewUri)
        Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
            Text(
                live.name,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusPill(live.status)
                Spacer(Modifier.width(8.dp))
                Text(stage, color = Muted, fontSize = 11.sp, modifier = Modifier.weight(1f))
                if (running && job.etaMs > 0) Text("ETA ${formatEta(job.etaMs)}", color = Cyan, fontSize = 11.sp)
            }
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (live.status == Project.STATUS_FAILED) Bad else Cyan
            )
            Spacer(Modifier.height(6.dp))
            Text("${(progress * 100).toInt()}%", color = Color.White, fontSize = 11.sp)

            Spacer(Modifier.height(16.dp))
            SectionTitle("PIPELINE")
            PipelineRow("AI Analysis", progress >= 0.20f || live.status == Project.STATUS_EXPORTED)
            PipelineRow("Auto Edit", progress >= 0.27f || live.status == Project.STATUS_EXPORTED)
            PipelineRow("Render ${live.resolution} ${live.aspect}", progress >= 0.94f || live.status == Project.STATUS_EXPORTED)
            PipelineRow("MP4 Export", live.status == Project.STATUS_EXPORTED)

            Spacer(Modifier.height(16.dp))
            SectionTitle("OUTPUT SETTINGS")
            Text(
                "${live.mode}\n${live.resolution} • ${live.aspect} • ${live.codec} • " +
                    (if (live.hasAudio) "AAC audio" else "no audio") +
                    "\nTrim ${formatDuration(live.trimStartMs)} – ${formatDuration(live.trimEndSafe)}",
                color = Muted,
                fontSize = 12.sp
            )

            if (job.error.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1114))) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Warning, null, tint = Bad)
                        Spacer(Modifier.width(8.dp))
                        Text(job.error, color = Bad, fontSize = 12.sp)
                    }
                }
            }

            if (live.log.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Column(Modifier.padding(12.dp)) {
                        Text("ANALYSIS LOG", color = Cyan, fontSize = 9.sp, letterSpacing = 1.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(live.log, color = Muted, fontSize = 11.sp)
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            when {
                running -> {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Cancel, null, tint = Bad)
                        Spacer(Modifier.width(8.dp))
                        Text("CANCEL EXPORT", color = Bad, fontWeight = FontWeight.Bold)
                    }
                }
                live.status == Project.STATUS_EXPORTED -> {
                    Button(
                        onClick = onShare,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Share, null)
                        Spacer(Modifier.width(8.dp))
                        Text("SHARE MP4", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpen, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.OpenInNew, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Open")
                        }
                        OutlinedButton(onClick = onRetry, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Default.Refresh, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Export again")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Saved to Movies/ReCraft AI Studio", color = Muted, fontSize = 11.sp)
                }
                else -> {
                    Button(
                        onClick = onRetry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Refresh, null)
                        Spacer(Modifier.width(8.dp))
                        Text("RETRY EXPORT", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PipelineRow(label: String, done: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            if (done) Icons.Default.CheckCircle else Icons.Default.Science,
            null,
            tint = if (done) Good else Muted,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(label, color = if (done) Color.White else Muted, fontSize = 12.sp)
    }
}

@Composable
internal fun VideoPreview(uri: Uri) {
    val context = LocalContext.current
    val player = remember(uri) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = false
        }
    }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = true
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(220.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
    )
}

private data class ModelUi(
    val downloading: Boolean = false,
    val progress: Float = 0f,
    val stage: String = "",
    val error: String = ""
)

@Composable
internal fun ModelsScreen(context: Context) {
    val manager = remember { ModelManager(context.applicationContext) }
    var states by remember { mutableStateOf<Map<String, ModelUi>>(emptyMap()) }
    var installed by remember {
        mutableStateOf(manager.specs.associate { it.id to manager.validate(it) })
    }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { Header("AI Models") }
        item {
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF21152E))
            ) {
                Row(Modifier.padding(14.dp)) {
                    Icon(Icons.Default.Science, null, tint = Violet)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Real PeakCut-compatible model packages", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(
                            "Names, URLs and the Arabic SHA-256 come from PeakCut at commit " +
                                "9bfd8818ed2399b580c5a0d499a5288d94afe7b9. Downloads and validation are real. " +
                                "On-device Sherpa-ONNX inference is not bundled in this APK, so no transcription is faked.",
                            color = Muted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
        items(manager.specs) { spec ->
            val ui = states[spec.id] ?: ModelUi()
            val check = installed[spec.id] ?: manager.validate(spec)
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Memory, null, tint = Cyan, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(spec.label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("${spec.language}  •  ~${spec.sizeMb} MB  •  ${spec.id}", color = Muted, fontSize = 10.sp)
                        }
                        if (check.first) Icon(Icons.Default.Verified, "Installed", tint = Good)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(spec.credit, color = Muted, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(check.second, color = if (check.first) Good else Muted, fontSize = 11.sp)
                    if (ui.downloading) {
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { ui.progress },
                            modifier = Modifier.fillMaxWidth(),
                            color = Cyan
                        )
                        Text(ui.stage, color = Cyan, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                    if (ui.error.isNotBlank()) {
                        Text(ui.error, color = Bad, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (ui.downloading) {
                            OutlinedButton(
                                onClick = { downloadJob?.cancel() },
                                modifier = Modifier.weight(1f)
                            ) { Text("Cancel") }
                        } else if (check.first) {
                            OutlinedButton(
                                onClick = {
                                    manager.delete(spec)
                                    installed = installed + (spec.id to manager.validate(spec))
                                    states = states + (spec.id to ModelUi(stage = "Deleted"))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Delete")
                            }
                            OutlinedButton(
                                onClick = {
                                    installed = installed + (spec.id to manager.validate(spec))
                                    states = states + (spec.id to ModelUi(stage = "Validation refreshed"))
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Validate") }
                        } else {
                            Button(
                                onClick = {
                                    if (downloadJob?.isActive == true) return@Button
                                    states = states + (spec.id to ModelUi(true, 0f, "Starting download"))
                                    downloadJob = scope.launch {
                                        try {
                                            manager.download(spec) { fraction, stage ->
                                                states = states + (spec.id to ModelUi(true, fraction, stage))
                                            }
                                            installed = installed + (spec.id to manager.validate(spec))
                                            states = states + (spec.id to ModelUi(false, 1f, "Installed"))
                                        } catch (e: CancellationException) {
                                            states = states + (spec.id to ModelUi(false, 0f, "Download cancelled"))
                                            throw e
                                        } catch (e: Exception) {
                                            states = states + (
                                                spec.id to ModelUi(false, 0f, "", e.message ?: "Download failed")
                                            )
                                        } finally {
                                            downloadJob = null
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Download, null, Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Download")
                            }
                        }
                    }
                }
            }
        }
        item {
            Card(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                colors = CardDefaults.cardColors(containerColor = Panel)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("MODEL STORAGE", color = Cyan, fontSize = 10.sp, letterSpacing = 1.sp)
                    Text(
                        formatBytes(manager.totalInstalledSize()) + " installed in app-private storage",
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Text(
                        "Models are downloaded only when you tap Download. They are never bundled in the APK.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
internal fun SettingsScreen(context: Context, settings: SettingsStore) {
    var provider by remember { mutableStateOf(settings.provider) }
    var baseUrl by remember { mutableStateOf(settings.baseUrl) }
    var apiKey by remember { mutableStateOf(settings.apiKey) }
    var model by remember { mutableStateOf(settings.model) }
    var resolution by remember { mutableStateOf(settings.defaultResolution) }
    var aspect by remember { mutableStateOf(settings.defaultAspect) }
    var codec by remember { mutableStateOf(settings.defaultCodec) }
    var result by remember { mutableStateOf("") }
    var testing by remember { mutableStateOf(false) }
    var cacheSize by remember { mutableStateOf(dirSize(context.cacheDir)) }
    val scope = rememberCoroutineScope()
    val modelsSize = remember { ModelManager(context.applicationContext).totalInstalledSize() }

    fun saveAll() {
        settings.provider = provider
        settings.baseUrl = baseUrl.trim()
        settings.apiKey = apiKey.trim()
        settings.model = model.trim()
        settings.defaultResolution = resolution
        settings.defaultAspect = aspect
        settings.defaultCodec = codec
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Header("Settings")
        Column(Modifier.padding(horizontal = 20.dp)) {
            SectionTitle("OPTIONAL AI PROVIDER")
            Text(
                "Local editing never needs an API key. If you add one, it is stored in " +
                    "EncryptedSharedPreferences and never committed to the repository.",
                color = Muted,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(8.dp))
            ChipRow(listOf("None", "OpenAI-compatible", "Gemini"), provider) {
                provider = it
                saveAll()
            }
            if (provider != "None") {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("Base URL") },
                    placeholder = { Text("https://api.example.com/v1") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API key") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = model,
                    onValueChange = { model = it },
                    label = { Text("Model name (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            saveAll()
                            result = "Saved securely"
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Save") }
                    OutlinedButton(
                        onClick = {
                            saveAll()
                            testing = true
                            result = "Testing…"
                            scope.launch {
                                result = withContext(Dispatchers.IO) {
                                    settings.testConnection().fold(
                                        { "✓ $it" },
                                        { "✗ ${it.message ?: "Connection failed"}" }
                                    )
                                }
                                testing = false
                            }
                        },
                        enabled = !testing && baseUrl.isNotBlank(),
                        modifier = Modifier.weight(1f)
                    ) { Text(if (testing) "Testing…" else "Test") }
                }
                if (result.isNotBlank()) {
                    Text(
                        result,
                        color = if (result.startsWith("✓")) Good else if (result.startsWith("✗")) Bad else Muted,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                Text(
                    "Note: the connection test uses an OpenAI-compatible GET /models endpoint. " +
                        "Cloud AI is optional and is not used by the local Auto Edit pipeline.",
                    color = Muted,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle("EXPORT DEFAULTS")
            Text("New projects start with these values.", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(6.dp))
            ChipRow(listOf("720p", "1080p", "4K"), resolution) { resolution = it; saveAll() }
            Spacer(Modifier.height(6.dp))
            ChipRow(listOf("16:9", "9:16", "1:1"), aspect) { aspect = it; saveAll() }
            Spacer(Modifier.height(6.dp))
            ChipRow(listOf("H.264", "H.265"), codec) { codec = it; saveAll() }

            Spacer(Modifier.height(22.dp))
            SectionTitle("STORAGE")
            SettingRow("App cache", formatBytes(cacheSize), Icons.Default.Storage)
            SettingRow("Speech models", formatBytes(modelsSize), Icons.Default.Memory)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    context.cacheDir.listFiles()?.forEach { runCatching { it.deleteRecursively() } }
                    cacheSize = dirSize(context.cacheDir)
                    result = "Cache cleared"
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Clear cache") }

            Spacer(Modifier.height(22.dp))
            SectionTitle("PRIVACY")
            Card(colors = CardDefaults.cardColors(containerColor = Panel)) {
                Row(Modifier.padding(14.dp)) {
                    Icon(Icons.Default.Lock, null, tint = Good)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Video import, scene analysis, trimming, rendering and export happen on this device. " +
                            "No video is uploaded by the local pipeline. Model downloads and an optional provider " +
                            "connection are the only network operations.",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(22.dp))
            SectionTitle("DIAGNOSTICS")
            val version = remember {
                runCatching {
                    context.packageManager.getPackageInfo(context.packageName, 0).versionName
                }.getOrNull() ?: "1.5.0"
            }
            SettingRow("ReCraft", "v$version (versionCode 2)", Icons.Default.Info)
            SettingRow("Android", "${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})", Icons.Default.Info)
            SettingRow("Device", "${Build.MANUFACTURER} ${Build.MODEL}", Icons.Default.Info)
            SettingRow("ABI", Build.SUPPORTED_ABIS.joinToString(), Icons.Default.Info)
            SettingRow("PeakCut reference", "9bfd8818ed2399b580c5a0d499a5288d94afe7b9", Icons.Default.Cloud)

            Spacer(Modifier.height(22.dp))
            SectionTitle("ABOUT")
            Text(
                "ReCraft AI Studio v1.5.0\n" +
                    "PeakCut concepts and model metadata are used under the MIT license. " +
                    "PeakCut branding and trademarks are not reused. See THIRD_PARTY_NOTICES.md and MODEL_LICENSES.md.",
                color = Muted,
                fontSize = 11.sp
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Cyan, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(9.dp))
        Text(label, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
        Text(value, color = Muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

internal fun formatDuration(ms: Long): String {
    val total = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(total / 60L, total % 60L)
}

internal fun formatEta(ms: Long): String {
    if (ms <= 0L) return "—"
    val seconds = (ms / 1000L).coerceAtLeast(1L)
    return if (seconds < 60L) "~${seconds}s" else "~${seconds / 60L}m ${seconds % 60L}s"
}

internal fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "%.1f KB".format(kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return "%.1f MB".format(mb)
    return "%.2f GB".format(mb / 1024.0)
}

internal fun dirSize(dir: File): Long =
    if (!dir.exists()) 0L else dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
