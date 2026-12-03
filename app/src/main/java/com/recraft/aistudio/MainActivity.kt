package com.recraft.aistudio

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

val Bg = Color(0xFF060609)
val Panel = Color(0xFF121218)
val Panel2 = Color(0xFF1B1B24)
val Violet = Color(0xFF8B5CF6)
val VioletDeep = Color(0xFF5B21B6)
val Cyan = Color(0xFF22D3EE)
val Muted = Color(0xFF9CA3AF)
val Good = Color(0xFF34D399)
val Bad = Color(0xFFF87171)
val Warn = Color(0xFFFBBF24)

internal enum class Screen { HOME, PROJECTS, MODELS, SETTINGS, SETUP, EDITOR }

class MainActivity : ComponentActivity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Violet,
                    secondary = Cyan,
                    background = Bg,
                    surface = Panel,
                    surfaceVariant = Panel2,
                    onPrimary = Color.White,
                    onSecondary = Color.Black,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                ReCraftApp()
            }
        }
    }
}

@Composable
private fun ReCraftApp() {
    val context = LocalContext.current.applicationContext
    val store = remember { ProjectStore(context) }
    val settings = remember { SettingsStore(context) }
    var projects by remember { mutableStateOf<List<Project>>(emptyList()) }
    var screen by remember { mutableStateOf(Screen.HOME) }
    var activeId by remember { mutableStateOf<String?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val snackbar = remember { SnackbarHostState() }
    val job by ProcessingManager.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        projects = store.recoverInterrupted()
    }
    LaunchedEffect(job.project) {
        val updated = job.project ?: return@LaunchedEffect
        projects = if (projects.any { it.id == updated.id }) {
            projects.map { if (it.id == updated.id) updated else it }
        } else {
            projects + updated
        }
    }
    LaunchedEffect(message) {
        val text = message ?: return@LaunchedEffect
        snackbar.showSnackbar(text)
        message = null
    }

    val active = projects.firstOrNull { it.id == activeId }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        message = "Reading video metadata…"
        scope.launch {
            val result = withContext(Dispatchers.IO) { runCatching { store.create(uri) } }
            result.onSuccess { project ->
                projects = store.all()
                activeId = project.id
                screen = Screen.SETUP
                message = "Imported ${project.name}"
            }.onFailure { error ->
                message = "Import failed: ${error.message ?: "unsupported video"}"
            }
        }
    }
    val newProject = { picker.launch(arrayOf("video/*")) }

    Scaffold(
        containerColor = Bg,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (screen in listOf(Screen.HOME, Screen.PROJECTS, Screen.MODELS, Screen.SETTINGS)) {
                BottomNav(screen) { screen = it }
            }
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Bg)
        ) {
            when (screen) {
                Screen.HOME -> HomeScreen(
                    projects = projects,
                    onNew = { newProject() },
                    onOpen = { project -> activeId = project.id; screen = Screen.SETUP },
                    onProjects = { screen = Screen.PROJECTS },
                    onModels = { screen = Screen.MODELS },
                    onSettings = { screen = Screen.SETTINGS }
                )
                Screen.PROJECTS -> ProjectsScreen(
                    projects = projects,
                    onNew = { newProject() },
                    onOpen = { project -> activeId = project.id; screen = Screen.SETUP },
                    onDelete = { project ->
                        if (job.running && job.project?.id == project.id) {
                            ProcessingManager.cancel()
                        }
                        store.delete(project.id)
                        projects = store.all()
                        if (activeId == project.id) activeId = null
                        message = "Project removed from ReCraft"
                    }
                )
                Screen.MODELS -> ModelsScreen(context)
                Screen.SETTINGS -> SettingsScreen(context, settings)
                Screen.SETUP -> if (active != null) {
                    SetupScreen(
                        project = active,
                        job = job,
                        onBack = { screen = Screen.HOME },
                        onUpdate = { updated ->
                            store.save(updated)
                            projects = projects.map { if (it.id == updated.id) updated else it }
                        },
                        onStart = { configured ->
                            store.save(configured)
                            activeId = configured.id
                            ProcessingManager.start(context, configured, store)
                            screen = Screen.EDITOR
                        }
                    )
                } else {
                    MissingProject { screen = Screen.HOME }
                }
                Screen.EDITOR -> if (active != null) {
                    EditorScreen(
                        project = active,
                        job = job,
                        onBack = { screen = Screen.HOME },
                        onCancel = { ProcessingManager.cancel() },
                        onRetry = {
                            ProcessingManager.reset()
                            ProcessingManager.start(context, active, store)
                        },
                        onShare = {
                            val uri = active.exportedUri.takeIf { it.isNotBlank() }
                            if (uri == null) message = "No exported video yet"
                            else shareVideo(context, Uri.parse(uri))
                        },
                        onOpen = {
                            val uri = active.exportedUri.takeIf { it.isNotBlank() }
                            if (uri == null) message = "No exported video yet"
                            else openVideo(context, Uri.parse(uri))
                        }
                    )
                } else {
                    MissingProject { screen = Screen.HOME }
                }
            }
        }
    }
}

@Composable
private fun BottomNav(screen: Screen, go: (Screen) -> Unit) {
    val items = listOf(
        Triple(Screen.HOME, "Home", Icons.Default.Home),
        Triple(Screen.PROJECTS, "Projects", Icons.Default.VideoLibrary),
        Triple(Screen.MODELS, "AI Models", Icons.Default.Memory),
        Triple(Screen.SETTINGS, "Settings", Icons.Default.Settings)
    )
    NavigationBar(containerColor = Color(0xFF0B0B10)) {
        items.forEach { (target, label, icon) ->
            NavigationBarItem(
                selected = screen == target,
                onClick = { go(target) },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label) }
            )
        }
    }
}

@Composable
private fun MissingProject(back: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
        androidx.compose.material3.TextButton(onClick = back) {
            Text("Project not found — go home")
        }
    }
}

internal fun shareVideo(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "video/mp4"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching {
        context.startActivity(Intent.createChooser(intent, "Share exported video"))
    }
}

internal fun openVideo(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, "video/mp4")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(intent) }
}
