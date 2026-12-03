package com.recraft.aistudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { ReCraftApp() } }
}

private val Purple = Color(0xFFB77BFF); private val Bg = Color(0xFF0B0910); private val Card = Color(0xFF17131F)
private data class Preset(val title: String, val subtitle: String, val icon: String)
private val presets = listOf(Preset("Original Quality", "Natural polish", "✦"), Preset("Creative Reels", "Fast, vertical stories", "◈"), Preset("Commentary", "Add your voice", "◉"), Preset("Documentary", "Context & narration", "▣"), Preset("Professional", "Clean master", "◆"), Preset("Custom Editor", "Your timeline", "⚙"))

@Composable fun ReCraftApp() {
    var tab by remember { mutableIntStateOf(0) }; var video by remember { mutableStateOf<Uri?>(null) }; var selected by remember { mutableStateOf(presets[1]) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> video = uri }
    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Bg, surface = Card)) {
        Scaffold(containerColor = Bg, bottomBar = { NavigationBar(containerColor = Color(0xFF100D16)) { listOf("Home" to Icons.Default.Home, "Projects" to Icons.Default.VideoLibrary, "Settings" to Icons.Default.Settings).forEachIndexed { i, pair -> NavigationBarItem(selected = tab == i, onClick = { tab = i }, icon = { Icon(pair.second, null) }, label = { Text(pair.first) }) } } }) { pad ->
            Column(Modifier.padding(pad).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(22.dp)); Text("ReCraft", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold); Text("AI VIDEO STUDIO", color = Purple, fontSize = 11.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(24.dp))
                if (tab == 0) Home(video, picker, selected, { selected = it }) else if (tab == 1) Projects(video) else Settings()
                Spacer(Modifier.height(100.dp))
            }
        }
    }
}

@Composable private fun Home(video: Uri?, picker: androidx.activity.result.ActivityResultLauncher<Array<String>>, selected: Preset, choose: (Preset) -> Unit) {
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent), modifier = Modifier.fillMaxWidth().height(190.dp)) {
        Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(Color(0xFF342050), Color(0xFF151020)))).padding(22.dp)) { Column { Text("CREATE SOMETHING\nORIGINAL", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.weight(1f)); Button(onClick = { picker.launch(arrayOf("video/*")) }, shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(8.dp)); Text(if (video == null) "Import video" else "Choose another") } } }
    }
    if (video != null) { Spacer(Modifier.height(18.dp)); VideoPreview(video); Text("Ready to edit", color = Color(0xFFBDB5C8), modifier = Modifier.padding(top = 8.dp)) }
    Spacer(Modifier.height(28.dp)); Text("EDITING PRESETS", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp); Spacer(Modifier.height(12.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) { items(presets) { p -> PresetCard(p, p == selected) { choose(p) } } }
    Spacer(Modifier.height(28.dp)); Text("WORKFLOW", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp); Spacer(Modifier.height(12.dp))
    listOf("AI analysis plan" to "Optional Gemini analysis; basic editing stays offline", "Rights & originality review" to "Declare ownership, licenses and attribution", "Export for social" to "Reels, landscape, square and original aspect ratio").forEach { (a,b) -> Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), colors = CardDefaults.cardColors(containerColor = Card)) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.CheckCircle, null, tint = Purple); Spacer(Modifier.width(14.dp)); Column { Text(a, color = Color.White, fontWeight = FontWeight.SemiBold); Text(b, color = Color(0xFFAAA2B2), fontSize = 12.sp) } } } }
}

@Composable private fun PresetCard(p: Preset, active: Boolean, click: () -> Unit) { Card(Modifier.width(142.dp).height(116.dp).clickable { click() }, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (active) Color(0xFF35234B) else Card)) { Column(Modifier.padding(15.dp)) { Text(p.icon, color = Purple, fontSize = 25.sp); Spacer(Modifier.weight(1f)); Text(p.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp); Text(p.subtitle, color = Color(0xFFAAA2B2), fontSize = 11.sp) } } }

@Composable private fun VideoPreview(uri: Uri?) { if (uri == null) return; val context = androidx.compose.ui.platform.LocalContext.current; val player = remember(uri) { ExoPlayer.Builder(context).build().apply { setMediaItem(MediaItem.fromUri(uri)); prepare() } }; DisposableEffect(player) { onDispose { player.release() } }; AndroidView({ PlayerView(it).apply { this.player = player; useController = true } }, Modifier.fillMaxWidth().height(220.dp).padding(top = 12.dp)) }
@Composable private fun Projects(video: Uri?) { Text("PROJECTS", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp); Spacer(Modifier.height(16.dp)); Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Card)) { Column(Modifier.padding(20.dp)) { Icon(Icons.Default.VideoLibrary, null, tint = Purple, modifier = Modifier.size(36.dp)); Spacer(Modifier.height(12.dp)); Text(if (video == null) "No projects yet" else "Current imported project", color = Color.White, fontWeight = FontWeight.Bold); Text("Your source files remain on-device.", color = Color(0xFFAAA2B2), fontSize = 13.sp) } } }
@Composable private fun Settings() { Text("SETTINGS", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp); Spacer(Modifier.height(16.dp)); listOf("Gemini API key" to "Optional • stored using Android Keystore", "Theme" to "Dark / Light", "Storage" to "Manage previews and temporary files", "Privacy" to "No cloud upload without consent").forEach { (a,b) -> Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), colors = CardDefaults.cardColors(containerColor = Card)) { Column(Modifier.padding(18.dp)) { Text(a, color = Color.White, fontWeight = FontWeight.SemiBold); Text(b, color = Color(0xFFAAA2B2), fontSize = 12.sp) } } } }
