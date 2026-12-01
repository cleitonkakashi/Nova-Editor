package com.novaeditor.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.FileProvider
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.Composition
import java.io.File

private val Background = Color(0xFF090B12)
private val Panel = Color(0xFF151A27)
private val Accent = Color(0xFF69A7FF)
private val Violet = Color(0xFF9A7BFF)
private val MainText = Color(0xFFF2F4FA)
private val Muted = Color(0xFF929BAD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NovaEditorApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NovaEditorApp() {
    val context = LocalContext.current
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var trimRange by remember { mutableStateOf(0f..1f) }
    var exportedFile by remember { mutableStateOf<File?>(null) }
    var exporting by remember { mutableStateOf(false) }
    var exportMessage by remember { mutableStateOf("Importe um vídeo para começar") }
    var transformer by remember { mutableStateOf<Transformer?>(null) }

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = false
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY && player.duration > 0) {
                    durationMs = player.duration
                    trimRange = 0f..1f
                }
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(videoUri) {
        videoUri?.let {
            durationMs = 0L
            player.setMediaItem(MediaItem.fromUri(it))
            player.prepare()
            player.playWhenReady = false
            exportMessage = "Vídeo carregado. Ajuste o trecho e exporte."
            exportedFile = null
        }
    }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) videoUri = uri
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            secondary = Violet,
            background = Background,
            surface = Panel,
            onBackground = MainText,
            onSurface = MainText
        )
    ) {
        Scaffold(containerColor = Background) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("NOVA", color = MainText, fontSize = 27.sp, fontWeight = FontWeight.Black, letterSpacing = 3.sp)
                        Text("EDITOR  •  STUDIO", color = Accent, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    }
                    Surface(color = Panel, shape = RoundedCornerShape(50)) {
                        Text("BETA 0.1", color = Violet, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Text("SEU PROJETO", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)

                Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (videoUri == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(205.dp)
                                    .background(Color(0xFF0E1421), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Default.Movie, contentDescription = null, tint = Accent, modifier = Modifier.size(42.dp))
                                    Text("Nenhum vídeo selecionado", color = MainText, fontWeight = FontWeight.SemiBold)
                                    Text("Importe um vídeo da galeria para começar", color = Muted, fontSize = 12.sp)
                                }
                            }
                        } else {
                            AndroidView(
                                factory = { ctx ->
                                    PlayerView(ctx).apply {
                                        this.player = player
                                        useController = true
                                        setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
                                    }
                                },
                                update = { it.player = player },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .background(Color.Black, RoundedCornerShape(14.dp))
                            )
                        }

                        Button(
                            onClick = {
                                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Accent, contentColor = Color(0xFF08111F))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (videoUri == null) "IMPORTAR VÍDEO" else "TROCAR VÍDEO", fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text("TIMELINE", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ContentCut, tint = Accent, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Faixa de vídeo", color = MainText, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Text(if (durationMs > 0) formatTime(durationMs) else "--:--", color = Muted, fontSize = 12.sp)
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(Color(0xFF202B40), RoundedCornerShape(9.dp))
                                .padding(5.dp)
                        ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight()
                                    .background(
                                        brush = androidx.compose.ui.graphics.Brush.horizontalGradient(listOf(Accent.copy(alpha = 0.55f), Violet.copy(alpha = 0.65f))),
                                        shape = RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(if (videoUri == null) "AGUARDANDO MÍDIA" else "CLIPE • VÍDEO", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                            }
                        }
                        Text("Ajuste o início e o fim do trecho que deseja exportar.", color = Muted, fontSize = 12.sp)
                        if (videoUri != null && durationMs > 1000) {
                            Text("Trecho: ${formatTime((durationMs * trimRange.start).toLong())} — ${formatTime((durationMs * trimRange.endInclusive).toLong())}", color = Accent, fontSize = 12.sp)
                            RangeSlider(
                                value = trimRange,
                                onValueChange = { range ->
                                    val minGap = 0.02f
                                    trimRange = if (range.endInclusive - range.start < minGap) {
                                        range.start..(range.start + minGap).coerceAtMost(1f)
                                    } else range
                                },
                                valueRange = 0f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = Accent,
                                    activeTrackColor = Violet,
                                    inactiveTrackColor = Color(0xFF39445A)
                                )
                            )
                        } else {
                            Text("A duração aparecerá após o vídeo carregar.", color = Muted, fontSize = 12.sp)
                        }
                    }
                }

                Text("EXPORTAÇÃO", color = Muted, fontSize = 11.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("MP4 • Qualidade da origem", color = MainText, fontWeight = FontWeight.SemiBold)
                        Text(exportMessage, color = Muted, fontSize = 12.sp)
                        Button(
                            onClick = {
                                val uri = videoUri
                                if (uri == null || durationMs <= 0L || exporting) {
                                    Toast.makeText(context, "Importe um vídeo e aguarde carregar.", Toast.LENGTH_SHORT).show()
                                } else {
                                    val startMs = (durationMs * trimRange.start).toLong()
                                    val endMs = (durationMs * trimRange.endInclusive).toLong()
                                    if (endMs - startMs < 500) {
                                        Toast.makeText(context, "Selecione um trecho maior que meio segundo.", Toast.LENGTH_SHORT).show()
                                    } else {
                                        try {
                                            exporting = true
                                            exportMessage = "Preparando exportação..."
                                            val outputDir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "NovaEditor")
                                            outputDir.mkdirs()
                                            val output = File(outputDir, "nova_${System.currentTimeMillis()}.mp4")
                                            val clippedItem = MediaItem.Builder()
                                                .setUri(uri)
                                                .setClippingConfiguration(
                                                    MediaItem.ClippingConfiguration.Builder()
                                                        .setStartPositionMs(startMs)
                                                        .setEndPositionMs(endMs)
                                                        .build()
                                                )
                                                .build()
                                            val listener = object : Transformer.Listener {
                                                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                                                    exporting = false
                                                    exportedFile = output
                                                    exportMessage = "Exportação concluída! Arquivo salvo no armazenamento do app."
                                                }
                                                override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                                                    exporting = false
                                                    exportMessage = "Não foi possível exportar: ${exportException.message ?: "erro de mídia"}"
                                                }
                                            }
                                            transformer = Transformer.Builder(context).addListener(listener).build()
                                            transformer?.start(EditedMediaItem.Builder(clippedItem).build(), output.absolutePath)
                                            exportMessage = "Exportando vídeo... mantenha o aplicativo aberto."
                                        } catch (e: Exception) {
                                            exporting = false
                                            exportMessage = "Falha ao iniciar exportação: ${e.message ?: "erro desconhecido"}"
                                        }
                                    }
                                }
                            },
                            enabled = videoUri != null && !exporting,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(13.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Violet, contentColor = Color.White)
                        ) {
                            if (exporting) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                                Spacer(Modifier.width(9.dp))
                                Text("EXPORTANDO...")
                            } else {
                                Text("EXPORTAR VÍDEO", fontWeight = FontWeight.Bold)
                            }
                        }
                        if (exportedFile != null) {
                            OutlinedButton(
                                onClick = {
                                    val file = exportedFile ?: return@OutlinedButton
                                    val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                    val share = Intent(Intent.ACTION_SEND).apply {
                                        type = "video/mp4"
                                        putExtra(Intent.EXTRA_STREAM, contentUri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(share, "Compartilhar vídeo"))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("COMPARTILHAR VÍDEO")
                            }
                        }
                    }
                }

                Text(
                    "NOVA EDITOR • Versão inicial em desenvolvimento",
                    color = Color(0xFF626D80),
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
