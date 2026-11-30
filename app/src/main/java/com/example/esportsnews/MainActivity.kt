
@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.example.esportsnews
import androidx.media3.common.C
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.transformer.*
import androidx.media3.transformer.Composition as Media3Composition
import java.io.File
import java.io.FileInputStream

private val Bg = Color(0xFF090B10)
private val Panel = Color(0xFF171B25)
private val Accent = Color(0xFFFF334F)
private val Muted = Color(0xFF9AA3B2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EsportsMakerApp(this) }
    }
}

private fun loadLogoBitmap(
    context: Context,
    uri: Uri
): Bitmap? {
    return try {
        val original = context.contentResolver
            .openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: return null

        val maxDimension = 160f
        val scale = minOf(
            1f,
            maxDimension / maxOf(
                original.width,
                original.height
            )
        )

        if (scale < 1f) {
            Bitmap.createScaledBitmap(
                original,
                (original.width * scale).toInt().coerceAtLeast(1),
                (original.height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            original
        }
    } catch (_: Exception) {
        null
    }
}

private fun saveToGallery(
    context: Context,
    source: File
): Boolean {
    return try {
        val values = ContentValues().apply {
            put(
                MediaStore.Video.Media.DISPLAY_NAME,
                "KL_Highlights_${System.currentTimeMillis()}.mp4"
            )
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")

            if (android.os.Build.VERSION.SDK_INT >= 29) {
                put(
                    MediaStore.Video.Media.RELATIVE_PATH,
                    "Movies/KL Highlights"
                )
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            values
        ) ?: return false

        resolver.openOutputStream(uri)?.use { output ->
            FileInputStream(source).use { input ->
                input.copyTo(output)
            }
        } ?: return false

        if (android.os.Build.VERSION.SDK_INT >= 29) {
            val done = ContentValues().apply {
                put(MediaStore.Video.Media.IS_PENDING, 0)
            }
            resolver.update(uri, done, null, null)
        }

        true
    } catch (_: Exception) {
        false
    }
}

@Composable
fun EsportsMakerApp(activity: MainActivity) {

    var headline by remember { mutableStateOf("") }
    var media by remember { mutableStateOf(listOf<Uri>()) }
    var voice by remember { mutableStateOf<Uri?>(null) }
    var logo by remember { mutableStateOf<Uri?>(null) }
var logoScale by remember { mutableStateOf(1f) }
    var status by remember {
        mutableStateOf("Add your news assets to begin.")
    }

    var exporting by remember { mutableStateOf(false) }

    val logoPreview = remember(logo) {
        logo?.let { loadLogoBitmap(activity, it) }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenMultipleDocuments()
    ) { picked ->
        media = picked
        status = "${picked.size} image(s) selected."
    }

    val audioPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { picked ->
        voice = picked

        if (picked != null) {
            try {
                activity.contentResolver.takePersistableUriPermission(
                    picked,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}

            status = "Narrator audio selected."
        }
    }

    val logoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { picked ->
        if (picked != null) {
            try {
                activity.contentResolver.takePersistableUriPermission(
                    picked,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}

            logo = picked
            status = "Logo selected successfully."
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            background = Bg,
            surface = Panel,
            primary = Accent,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {

        Column(
            Modifier
                .fillMaxSize()
                .background(Bg)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Column {
                Text(
                    "KL",
                    color = Accent,
                    fontSize = 12.sp,
                    letterSpacing = 3.sp
                )

                Text(
                    "HIGHLIGHTS",
                    color = Color.White,
                    fontSize = 26.sp
                )
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "CREATE NEWS VIDEO",
                        color = Accent,
                        fontSize = 12.sp
                    )

                    Text(
                        "Your story. Your voice. Your style.",
                        color = Color.White
                    )

                    Text(
                        "Vertical format • 9:16 • 1080 × 1920",
                        color = Muted,
                        fontSize = 12.sp
                    )
                }
            }

            OutlinedTextField(
                value = headline,
                onValueChange = { headline = it },
                label = { Text("News headline") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            SectionTitle("01  NEWS IMAGES")

            ActionCard(
                "Upload Images",
                "${media.size} image(s) selected",
                Icons.Default.AddPhotoAlternate
            ) {
                imagePicker.launch(arrayOf("image/*"))
            }

            SectionTitle("02  NARRATOR")

            ActionCard(
                "Upload Narrator Voice",
                if (voice == null) "MP3 / WAV / M4A"
                else "Audio selected",
                Icons.Default.Mic
            ) {
                audioPicker.launch(arrayOf("audio/*"))
            }

            // LOGO UPLOAD SECTION
            SectionTitle("03  BRAND LOGO")

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        "UPLOAD YOUR LOGO",
                        color = Color.White
                    )

                    if (logoPreview != null) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(
                Bg,
                RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            bitmap = logoPreview.asImageBitmap(),
            contentDescription = "Logo Preview",
            modifier = Modifier
                .width(90.dp * logoScale)
                .height(65.dp * logoScale),
            contentScale = ContentScale.Fit
        )
    }

    Text(
        "LOGO SIZE: ${(logoScale * 100).toInt()}%",
        color = Color.White,
        fontSize = 12.sp
    )

    Slider(
        value = logoScale,
        onValueChange = { logoScale = it },
        valueRange = 0.5f..2f,
        steps = 5
    )

    Text(
        "Logo Preview • Top Right • Small",
        color = Muted,
        fontSize = 12.sp
    )
} else {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(90.dp)
                                .background(
                                    Bg,
                                    RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "No logo selected",
                                color = Muted
                            )
                        }
                    }

                    Button(
                        onClick = {
                            logoPicker.launch(arrayOf("image/*"))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Accent
                        )
                    ) {
                        Icon(
                            Icons.Default.Image,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("CHOOSE LOGO")
                    }

                    if (logo != null) {
                        OutlinedButton(
                            onClick = {
                                logo = null
                                status = "Logo removed."
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("REMOVE LOGO")
                        }
                    }
                }
            }

            SectionTitle("04  VIDEO SETTINGS")

            Text(
                "5 seconds per image • 30 FPS • Vertical 9:16",
                color = Muted,
                fontSize = 12.sp
            )

            Button(
                enabled = !exporting,
                onClick = {

                    when {
                        headline.isBlank() ->
                            status = "Please enter a headline."

                        media.isEmpty() ->
                            status = "Please select images."

                        voice == null ->
                            status = "Please select narrator audio."

                        logo != null && logoPreview == null ->
                            status = "Cannot read logo. Please select another image."

                        else -> {

                            exporting = true
                            status = "Preparing video..."

                            try {

                                val clips = media.map { uri ->

                                    val item = MediaItem.Builder()
                                        .setUri(uri)
                                        .setImageDurationMs(5000)
                                        .build()

                                    val clipBuilder =
                                        EditedMediaItem.Builder(item)
                                            .setFrameRate(30)

                                    // Add logo watermark to every image
                                    if (logoPreview != null) {

                                        val settings = StaticOverlaySettings.Builder()
                                                .setOverlayFrameAnchor(
                                                    1f,
                                                    1f
                                                )
                                                .setBackgroundFrameAnchor(
                                                    0.90f,
                                                    0.90f
                                                )
                                                .setScale(logoScale, logoScale)
                                                .build()

                                        val logoOverlay =
                                            BitmapOverlay.createStaticBitmapOverlay(
                                                logoPreview,
                                                settings
                                            )

                                        clipBuilder.setEffects(
                                            Effects(
                                                emptyList(),
                                                listOf(
                                                    OverlayEffect(
                                                        listOf(logoOverlay)
                                                    )
                                                )
                                            )
                                        )
                                    }

                                    clipBuilder.build()
                                }

                // Video sequence
val videoSequence =
    EditedMediaItemSequence.Builder(clips).build()

// Narrator audio
val audioItem =
    EditedMediaItem.Builder(
        MediaItem.fromUri(voice!!)
    ).build()

val audioSequence =
    EditedMediaItemSequence.Builder(
        listOf(audioItem)
    ).build()

// Create composition

// Random transition sound effects
val soundEffects = listOf(
    R.raw.whoosh to 650_000L,
    R.raw.swish to 420_000L,
    R.raw.soft_hit to 320_000L,
    R.raw.airy_sweep to 800_000L
)

val soundSequenceBuilder =
    EditedMediaItemSequence.Builder(
        setOf(C.TRACK_TYPE_AUDIO)
    )

var previousSound = -1
var gapDuration = 5_000_000L

for (i in 1 until media.size) {

    soundSequenceBuilder.addGap(gapDuration)

    val availableSounds =
        soundEffects.filter {
            it.first != previousSound
        }

    val selectedSound =
        availableSounds.random()

    previousSound = selectedSound.first

    val soundUri = Uri.parse(
        "android.resource://${activity.packageName}/${selectedSound.first}"
    )

    val soundItem =
        EditedMediaItem.Builder(
            MediaItem.fromUri(soundUri)
        ).build()

    soundSequenceBuilder.addItem(soundItem)

    gapDuration =
        5_000_000L - selectedSound.second
}

val sequences = mutableListOf(
    videoSequence,
    audioSequence
)

if (media.size > 1) {
    sequences.add(soundSequenceBuilder.build())
}

val composition =
    Media3Composition.Builder(sequences).build()

                                val outputDir =
                                    activity.getExternalFilesDir(
                                        Environment.DIRECTORY_MOVIES
                                    ) ?: activity.cacheDir

                                val outputFile = File(
                                    outputDir,
                                    "KL_Highlights_${System.currentTimeMillis()}.mp4"
                                )

                                val transformer =
                                    Transformer.Builder(activity)
                                        .setLooper(Looper.getMainLooper())
                                        .addListener(
                                            object : Transformer.Listener {

                                                override fun onCompleted(
                                                    composition: Media3Composition,
                                                    exportResult: ExportResult
                                                ) {
                                                    val saved =
                                                        saveToGallery(
                                                            activity,
                                                            outputFile
                                                        )

                                                    exporting = false

                                                    status = if (saved) {
                                                        "Video exported with logo! Check Gallery > Movies > KL Highlights."
                                                    } else {
                                                        "Video created at: ${outputFile.absolutePath}"
                                                    }
                                                }

                                                override fun onError(
                                                    composition: Media3Composition,
                                                    exportResult: ExportResult,
                                                    exportException: ExportException
                                                ) {
                                                    exporting = false

                                                    status =
                                                        "Export failed: ${exportException.message}"
                                                }
                                            }
                                        )
                                        .build()

                                transformer.start(
                                    composition,
                                    outputFile.absolutePath
                                )

                            } catch (e: Exception) {
                                exporting = false
                                status = "Error: ${e.message}"
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent
                ),
                shape = RoundedCornerShape(14.dp)
            ) {

                if (exporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                    Spacer(Modifier.width(10.dp))
                    Text("RENDERING...")

                } else {
                    Icon(
                        Icons.Default.Movie,
                        contentDescription = null
                    )

                    Spacer(Modifier.width(8.dp))
                    Text("GENERATE NEWS VIDEO")
                }
            }

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Panel
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = Accent
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        status,
                        color = Muted,
                        fontSize = 13.sp
                    )
                }
            }

            Text(
                "KL HIGHLIGHTS • MVP 0.3",
                color = Muted,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp
            )
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        color = Accent,
        fontSize = 12.sp,
        letterSpacing = 1.5.sp
    )
}

@Composable
fun ActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = Panel
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Accent,
                modifier = Modifier.size(28.dp)
            )

            Spacer(Modifier.width(14.dp))

            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White)
                Text(
                    subtitle,
                    color = Muted,
                    fontSize = 12.sp
                )
            }

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Muted
            )
        }
    }
}
