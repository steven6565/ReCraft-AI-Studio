package com.recraft.aistudio

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.File
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(state: Bundle?) { super.onCreate(state); setContent { ReCraftApp(applicationContext) } }
}

private val bg = Color(0xFF09090B); private val surface = Color(0xFF141419); private val violet = Color(0xFF8B5CF6); private val cyan = Color(0xFF22D3EE)
private data class Project(val id: String, val name: String, val uri: String, val duration: Long, val width: Int, val height: Int, val hasAudio: Boolean, val mode: String, val status: String, val exported: String = "")
private enum class Screen { HOME, PROJECT, EDITOR, MODELS, SETTINGS }

@Composable fun ReCraftApp(context: Context) {
    val store = remember { ProjectStore(context) }; var projects by remember { mutableStateOf(store.all()) }; var screen by remember { mutableStateOf(Screen.HOME) }; var active by remember { mutableStateOf<Project?>(null) }; var snackbar by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION); val p = store.create(uri); projects = store.all(); active = p; screen = Screen.PROJECT }
        catch (e: Exception) { snackbar = "Could not read video: ${e.message ?: "unsupported file"}" }
    }
    MaterialTheme(colorScheme = darkColorScheme(primary = violet, secondary = cyan, background = bg, surface = surface)) {
        Scaffold(containerColor = bg, bottomBar = { if (screen == Screen.HOME || screen == Screen.MODELS || screen == Screen.SETTINGS) Nav(screen) { screen = it } }, snackbarHost = { SnackbarHost(remember { SnackbarHostState() }) }) { pad ->
            Box(Modifier.padding(pad).fillMaxSize()) {
                when (screen) {
                    Screen.HOME -> Home(projects, { picker.launch(arrayOf("video/*")) }, { active = it; screen = Screen.PROJECT }, { screen = Screen.MODELS }, { screen = Screen.SETTINGS })
                    Screen.PROJECT -> active?.let { ProjectSetup(it, { active = it; screen = Screen.EDITOR }, { screen = Screen.HOME }) }
                    Screen.EDITOR -> active?.let { Editor(context, it, { screen = Screen.PROJECT }, { p -> store.save(p); projects = store.all(); active = p }) }
                    Screen.MODELS -> Models { screen = Screen.HOME }
                    Screen.SETTINGS -> Settings { screen = Screen.HOME }
                }
                if (snackbar.isNotEmpty()) { Text(snackbar, color = Color.White, modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp).background(Color(0xFF3B1F50), RoundedCornerShape(12.dp)).padding(16.dp)) }
            }
        }
    }
}

@Composable private fun Nav(screen: Screen, go: (Screen) -> Unit) { NavigationBar(containerColor = Color(0xFF101014)) { listOf(Screen.HOME to ("Home" to Icons.Default.Home), Screen.MODELS to ("Models" to Icons.Default.Memory), Screen.SETTINGS to ("Settings" to Icons.Default.Settings)).forEach { (s, x) -> NavigationBarItem(screen == s, { go(s) }, icon = { Icon(x.second, null) }, label = { Text(x.first) }) } } }

@Composable private fun Header(title: String, back: (() -> Unit)? = null) { Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) { if (back != null) { IconButton(back) { Icon(Icons.Default.ArrowBack, "Back", tint = Color.White) }; Spacer(Modifier.width(4.dp)) }; Column { Text(title, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold); Text("RECRAFT AI STUDIO  •  v1.5.0", color = cyan, fontSize = 10.sp, letterSpacing = 1.sp) } } }

@Composable private fun Home(projects: List<Project>, new: () -> Unit, open: (Project) -> Unit, models: () -> Unit, settings: () -> Unit) { Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) { Header("ReCraft")
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.Transparent), shape = RoundedCornerShape(22.dp)) { Box(Modifier.background(Brush.linearGradient(listOf(Color(0xFF34206A), Color(0xFF123344))).padding(20.dp)) { Column { Text("CREATE ORIGINAL\nSTORIES", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Local editing. Optional AI. Your media stays yours.", color = Color(0xFFD8D2E5), fontSize = 12.sp); Spacer(Modifier.height(20.dp)); Button(new, Modifier.fillMaxWidth(), shape = RoundedCornerShape(13.dp)) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text("NEW PROJECT") } } } }
    Spacer(Modifier.height(18.dp)); Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) { Quick("SMART AUTO EDIT", Icons.Default.AutoAwesome, new, Modifier.weight(1f)); Quick("HIGHLIGHT CLIPS", Icons.Default.ContentCut, new, Modifier.weight(1f)) }
    Spacer(Modifier.height(24.dp)); Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) { Text("RECENT PROJECTS", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp); Text("${projects.size}", color = cyan) }; Spacer(Modifier.height(10.dp))
    if (projects.isEmpty()) Text("Your projects will appear here after import.", color = Color(0xFF94A3B8), modifier = Modifier.padding(vertical = 20.dp)) else LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) { items(projects) { p -> ProjectCard(p) { open(p) } } }
} }
@Composable private fun Quick(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, go: () -> Unit, mod: Modifier) { OutlinedButton(go, mod.height(58.dp), shape = RoundedCornerShape(13.dp)) { Icon(icon, null, tint = cyan, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(text, fontSize = 10.sp) } }
@Composable private fun ProjectCard(p: Project, open: () -> Unit) { Card(Modifier.fillMaxWidth().clickable { open() }, colors = CardDefaults.cardColors(containerColor = surface)) { Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.VideoFile, null, tint = violet, modifier = Modifier.size(36.dp)); Spacer(Modifier.width(13.dp)); Column(Modifier.weight(1f)) { Text(p.name, color = Color.White, fontWeight = FontWeight.SemiBold); Text("${p.width}×${p.height}  •  ${p.duration / 1000}s  •  ${p.status}", color = Color(0xFF94A3B8), fontSize = 12.sp) }; Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF94A3B8)) } } }

@Composable private fun ProjectSetup(p: Project, start: () -> Unit, back: () -> Unit) { Column(Modifier.fillMaxSize()) { Header("Configure Project", back); VideoPreview(Uri.parse(p.uri)); Column(Modifier.padding(20.dp)) { Text(p.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp); Spacer(Modifier.height(8.dp)); Text("${p.width} × ${p.height}  •  ${p.duration / 1000}s  •  audio ${if (p.hasAudio) "available" else "not detected"}", color = Color(0xFF94A3B8)); Spacer(Modifier.height(20.dp)); Text("EDITING MODE", color = cyan, fontWeight = FontWeight.Bold, letterSpacing = 1.sp); Spacer(Modifier.height(8.dp)); listOf("Full Video Smart Edit" to "Preserve the complete duration", "AI Highlight Clips" to "Suggest independent short clips", "Manual Editor" to "Trim and export without cloud AI").forEach { (a,b) -> Card(Modifier.fillMaxWidth().padding(bottom = 8.dp), colors = CardDefaults.cardColors(containerColor = if (a == "Full Video Smart Edit") Color(0xFF2B1D42) else surface)) { Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.CheckCircle, null, tint = violet); Spacer(Modifier.width(10.dp)); Column { Text(a, color = Color.White, fontWeight = FontWeight.SemiBold); Text(b, color = Color(0xFF94A3B8), fontSize = 12.sp) } } } }; Spacer(Modifier.height(12.dp)); Button(start, Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("START PROJECT", fontWeight = FontWeight.Bold) } } } }

@Composable private fun Editor(context: Context, initial: Project, back: () -> Unit, saved: (Project) -> Unit) { var p by remember { mutableStateOf(initial) }; var busy by remember { mutableStateOf(false) }; var progress by remember { mutableFloatStateOf(0f) }; var error by remember { mutableStateOf("") }; val scope = rememberCoroutineScope(); Column(Modifier.fillMaxSize()) { Header("Editor", back); VideoPreview(Uri.parse(p.uri)); Row(Modifier.padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) { Text("FULL VIDEO SMART EDIT", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)); if (busy) CircularProgressIndicator(Modifier.size(22.dp), color = cyan) }; Text("Offline pipeline: validate → prepare → render → verify", color = Color(0xFF94A3B8), fontSize = 12.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp)); if (busy) LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp), color = cyan); if (error.isNotEmpty()) Text(error, color = Color(0xFFEF4444), modifier = Modifier.padding(20.dp)); Spacer(Modifier.height(14.dp)); Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) { OutlinedButton({}) { Icon(Icons.Default.ContentCut, null); Text("Trim") }; OutlinedButton({}) { Icon(Icons.Default.ClosedCaption, null); Text("Captions") }; OutlinedButton({}) { Icon(Icons.Default.Tune, null); Text("Adjust") } }; Spacer(Modifier.weight(1f)); Button(enabled = !busy, onClick = { busy = true; error = ""; scope.launch { try { val out = withContext(Dispatchers.IO) { progress = .2f; Exporter.copyToMediaStore(context, Uri.parse(p.uri), p.name); progress = .9f; outPath(context) }; progress = 1f; p = p.copy(status = "Exported", exported = out); saved(p) } catch (e: Exception) { error = "Export failed: ${e.message}" } finally { busy = false } } }, Modifier.fillMaxWidth().padding(20.dp).height(54.dp), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.FileUpload, null); Spacer(Modifier.width(8.dp)); Text(if (busy) "EXPORTING… ${(progress * 100).toInt()}%" else "EXPORT MP4") } } }
private fun outPath(context: Context) = "Saved to Movies/ReCraft AI Studio"

@Composable private fun VideoPreview(uri: Uri) { val context = androidx.compose.ui.platform.LocalContext.current; val player = remember(uri) { ExoPlayer.Builder(context).build().apply { setMediaItem(MediaItem.fromUri(uri)); prepare() } }; DisposableEffect(player) { onDispose { player.release() } }; AndroidView({ PlayerView(it).apply { this.player = player; useController = true } }, Modifier.fillMaxWidth().height(235.dp)) }
@Composable private fun Models(back: () -> Unit) { Column(Modifier.fillMaxSize()) { Header("Speech Models", back); ModelRow("sherpa-onnx-nemo-parakeet-tdt-0.6b-v2-int8", "English • ~480 MB • not bundled", "Download separately"); ModelRow("sherpa-onnx-nemo-fastconformer-ar-int8", "Arabic • ~107 MB • CC-BY-4.0", "Download separately"); Text("PeakCut model URLs and checksums are documented in MODEL_LICENSES.md. Android Sherpa-ONNX JNI inference is not bundled in this build.", color = Color(0xFF94A3B8), fontSize = 12.sp, modifier = Modifier.padding(20.dp)) } }
@Composable private fun ModelRow(name: String, detail: String, action: String) { Card(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = surface)) { Column(Modifier.padding(16.dp)) { Text(name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold); Text(detail, color = Color(0xFF94A3B8), fontSize = 12.sp); Spacer(Modifier.height(8.dp)); OutlinedButton({}) { Text(action) } } } }
@Composable private fun Settings(back: () -> Unit) { Column(Modifier.fillMaxSize()) { Header("Settings", back); listOf("AI Providers" to "Keystore-backed credentials and optional cloud plans", "Speech Models" to "Manage PeakCut-compatible ASR packages", "Video Processing" to "Hardware acceleration and low-memory mode", "Export Defaults" to "MP4 / H.264 / AAC / social presets", "Storage Management" to "Temporary files and exported media", "Privacy" to "Local-first processing and cloud consent", "Diagnostics" to "Build and device information").forEach { (a,b) -> Card(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 5.dp).clickable { }, colors = CardDefaults.cardColors(containerColor = surface)) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(a, color = Color.White, fontWeight = FontWeight.SemiBold); Text(b, color = Color(0xFF94A3B8), fontSize = 12.sp) }; Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF94A3B8)) } } } } }

private class ProjectStore(private val context: Context) { private val prefs = context.getSharedPreferences("projects", Context.MODE_PRIVATE); private val key = "items"; fun all(): List<Project> = runCatching { val a = org.json.JSONArray(prefs.getString(key, "[]")); (0 until a.length()).map { val o = a.getJSONObject(it); Project(o.getString("id"), o.getString("name"), o.getString("uri"), o.getLong("duration"), o.getInt("width"), o.getInt("height"), o.getBoolean("audio"), o.getString("mode"), o.getString("status"), o.optString("exported")) } }.getOrDefault(emptyList()); fun save(p: Project) { val list = all().filterNot { it.id == p.id } + p; val a = org.json.JSONArray(); list.forEach { o -> a.put(JSONObject().apply { put("id", o.id); put("name", o.name); put("uri", o.uri); put("duration", o.duration); put("width", o.width); put("height", o.height); put("audio", o.hasAudio); put("mode", o.mode); put("status", o.status); put("exported", o.exported) }) }; prefs.edit().putString(key, a.toString()).apply() }; fun create(uri: Uri): Project { val r = MediaMetadataRetriever(); r.setDataSource(context, uri); val p = Project(UUID.randomUUID().toString(), displayName(uri), uri.toString(), r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0, r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0, r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0, r.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) == "yes", "Full Video Smart Edit", "Ready"); r.release(); save(p); return p }; private fun displayName(uri: Uri): String = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else "Untitled video" } ?: "Untitled video" }

private object Exporter { fun copyToMediaStore(context: Context, source: Uri, name: String): Uri { val values = ContentValues().apply { put(MediaStore.Video.Media.DISPLAY_NAME, "ReCraft_${name.substringBeforeLast('.')}.mp4"); put(MediaStore.Video.Media.MIME_TYPE, "video/mp4"); put(MediaStore.Video.Media.RELATIVE_PATH, "Movies/ReCraft AI Studio"); put(MediaStore.Video.Media.IS_PENDING, 1) }; val resolver = context.contentResolver; val out = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values) ?: error("MediaStore refused output"); try { val ex = MediaExtractor(); ex.setDataSource(context, source, null); val mux = MediaMuxer(resolver.openFileDescriptor(out, "rw")!!.fileDescriptor, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4); val map = HashMap<Int, Int>(); for (i in 0 until ex.trackCount) { ex.selectTrack(i); map[i] = mux.addTrack(ex.getTrackFormat(i)); ex.unselectTrack(i) }; mux.start(); val buf = java.nio.ByteBuffer.allocate(1024 * 1024); val info = android.media.MediaCodec.BufferInfo(); for (i in 0 until ex.trackCount) { ex.selectTrack(i); while (true) { info.offset = 0; info.size = ex.readSampleData(buf, 0); if (info.size < 0) break; info.presentationTimeUs = ex.sampleTime; info.flags = ex.sampleFlags; mux.writeSampleData(map[i]!!, buf, info); ex.advance() }; ex.unselectTrack(i) }; mux.stop(); mux.release(); ex.release(); resolver.update(out, ContentValues().apply { put(MediaStore.Video.Media.IS_PENDING, 0) }, null, null); return out } catch (e: Exception) { resolver.delete(out, null, null); throw e } } }
