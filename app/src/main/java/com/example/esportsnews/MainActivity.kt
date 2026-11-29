package com.example.esportsnews

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF090B10)
private val Panel = Color(0xFF171B25)
private val Accent = Color(0xFFFF334F)
private val Muted = Color(0xFF9AA3B2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EsportsMakerApp() }
    }
}

@Composable
fun EsportsMakerApp() {
    var headline by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("KL HIGHLIGHTS") }
    var media by remember { mutableStateOf(listOf<Uri>()) }
    var voice by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("Add your news assets to begin.") }
    var showSettings by remember { mutableStateOf(false) }

    val mediaPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { picked -> media = picked; status = "${picked.size} media file(s) selected." }

    val audioPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { picked -> voice = picked; status = if (picked != null) "Narrator audio selected." else status }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Accent, onBackground = Color.White,
        onSurface = Color.White
    )) {
        Column(
            Modifier.fillMaxSize().background(Bg).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("KL", color = Accent, fontSize = 12.sp, letterSpacing = 3.sp)
                    Text("HIGHLIGHTS", color = Color.White, fontSize = 26.sp)
                }
                IconButton(onClick = { showSettings = !showSettings }) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White)
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CREATE NEWS VIDEO", color = Accent, fontSize = 12.sp)
                    Text("Your story. Your voice. Your style.", color = Color.White, fontSize = 18.sp)
                    Text("Vertical format • 9:16 • 1080 × 1920", color = Muted, fontSize = 12.sp)
                }
            }
            if (showSettings) {
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Your esports brand name") }, modifier = Modifier.fillMaxWidth())
            }
            OutlinedTextField(
                value = headline, onValueChange = { headline = it },
                label = { Text("News headline") }, placeholder = { Text("Enter your esports news headline") },
                modifier = Modifier.fillMaxWidth(), minLines = 2
            )
            SectionTitle("01  NEWS MEDIA")
            ActionCard("Upload Images / Videos", "${media.size} file(s) selected", Icons.Default.AddPhotoAlternate) {
                mediaPicker.launch("*/*")
            }
            SectionTitle("02  NARRATOR")
            ActionCard("Upload Narrator Voice", if (voice == null) "MP3 / WAV / M4A" else "Audio selected", Icons.Default.Mic) {
                audioPicker.launch("audio/*")
            }
            SectionTitle("03  VIDEO STYLE")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StyleChip("Slide", true)
                StyleChip("Zoom", true)
                StyleChip("Impact FX", true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StyleChip("Captions", true)
                StyleChip("News Intro", true)
                StyleChip("9:16", true)
            }
            Button(
                onClick = {
                    status = when {
                        headline.isBlank() -> "Please enter a news headline."
                        media.isEmpty() -> "Please upload at least one image or video."
                        voice == null -> "Please upload your narrator audio."
                        else -> "Assets ready. Video rendering engine is the next implementation step."
                    }
                },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Accent),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Movie, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("GENERATE NEWS VIDEO")
            }
            Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(12.dp)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = Accent)
                    Spacer(Modifier.width(10.dp))
                    Text(status, color = Muted, fontSize = 13.sp)
                }
            }
            Text("KL HIGHLIGHTS • MVP 0.1", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text, color = Accent, fontSize = 12.sp, letterSpacing = 1.5.sp)
}

@Composable
fun ActionCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(onClick = onClick, colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Accent, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Muted)
        }
    }
}

@Composable
fun StyleChip(label: String, selected: Boolean) {
    Surface(color = if (selected) Color(0xFF34202A) else Panel, shape = RoundedCornerShape(20.dp)) {
        Text(label, color = if (selected) Accent else Muted, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), fontSize = 11.sp)
    }
}
