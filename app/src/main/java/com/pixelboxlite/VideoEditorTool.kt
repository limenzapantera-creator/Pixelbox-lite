package com.pixelboxlite

import android.content.Context
import android.net.Uri
import android.media.MediaMetadataRetriever
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

private data class VideoClip(val uri: Uri, val name: String, val durationMs: Long)

@Composable
fun VideoEditorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clips = remember { mutableStateListOf<VideoClip>() }
    var selected by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Importa vídeos para comenzar") }
    var exporting by remember { mutableStateOf(false) }
    var trimStart by remember { mutableFloatStateOf(0f) }
    var trimEnd by remember { mutableFloatStateOf(1f) }
    var tool by remember { mutableStateOf("Editar") }
    var projectName by remember { mutableStateOf("Mi proyecto") }
    var exportUri by remember { mutableStateOf<Uri?>(null) }

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = false
        }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }

    val importVideos = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        uris.forEach { uri ->
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val info = readVideoInfo(context, uri)
            clips.add(VideoClip(uri, info.first, info.second))
        }
        if (clips.isNotEmpty()) {
            selected = clips.lastIndex
            player.setMediaItem(MediaItem.fromUri(clips[selected].uri))
            player.prepare()
            trimStart = 0f
            trimEnd = 1f
            status = "${clips.size} clip(s) en la línea de tiempo"
        }
    }

    val createExport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("video/mp4")) { uri ->
        exportUri = uri
        val clip = clips.getOrNull(selected)
        if (uri != null && clip != null) {
            exporting = true
            status = "Preparando exportación…"
            scope.launch {
                try {
                    val temp = File(context.cacheDir, "pixelbox_export_${System.currentTimeMillis()}.mp4")
                    val item = MediaItem.Builder().setUri(clip.uri)
                        .setClippingConfiguration(
                            MediaItem.ClippingConfiguration.Builder()
                                .setStartPositionMs((clip.durationMs * trimStart).toLong())
                                .setEndPositionMs((clip.durationMs * trimEnd).toLong())
                                .build()
                        ).build()
                    val transformer = Transformer.Builder(context).build()
                    val done = kotlinx.coroutines.CompletableDeferred<Boolean>()
                    transformer.addListener(object : Transformer.Listener {
                        override fun onCompleted(composition: androidx.media3.transformer.Composition, exportResult: ExportResult) {
                            done.complete(true)
                        }
                        override fun onError(composition: androidx.media3.transformer.Composition, exportResult: ExportResult, exportException: ExportException) {
                            done.completeExceptionally(exportException)
                        }
                    })
                    transformer.start(EditedMediaItem.Builder(item).build(), temp.absolutePath)
                    done.await()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { output -> temp.inputStream().use { it.copyTo(output) } }
                            ?: error("No se pudo escribir el archivo de destino")
                        temp.delete()
                    }
                    status = "Vídeo exportado correctamente"
                } catch (e: Exception) {
                    status = "Error al exportar: ${e.message ?: "formato no compatible"}"
                } finally { exporting = false }
            }
        }
    }

    val current = clips.getOrNull(selected)
    val bg = Color(0xFF17191D)
    val panel = Color(0xFF24272D)
    val accent = Color(0xFFE5B7AD)

    Column(Modifier.fillMaxSize().background(bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text("Pixelbox Studio", color = Color.White, fontSize = 17.sp)
                Text(projectName, color = Color.LightGray, fontSize = 11.sp)
            }
            TextButton(onClick = { if (current != null && !exporting) createExport.launch("Pixelbox_video.mp4") }, enabled = current != null && !exporting) {
                Icon(Icons.Filled.Save, null, tint = accent)
                Text(" Exportar", color = accent)
            }
        }
        Box(Modifier.fillMaxWidth().weight(0.42f).padding(horizontal = 12.dp).background(Color.Black, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            if (current == null) {
                Text("Tu vídeo aparecerá aquí", color = Color.Gray)
            } else {
                AndroidViewPlayer(player, Modifier.fillMaxSize())
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                if (current != null) {
                    if (player.isPlaying) player.pause() else player.play()
                    playing = player.isPlaying
                }
            }, enabled = current != null) { Icon(Icons.Filled.PlayArrow, null, tint = Color.White) }
            Text(if (current == null) "00:00" else formatVideoTime(player.currentPosition), color = Color.White, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text(if (current == null) "Sin clip" else formatVideoTime(current.durationMs), color = Color.LightGray, fontSize = 12.sp)
            IconButton(onClick = { importVideos.launch(arrayOf("video/*")) }) { Icon(Icons.Filled.Add, "Añadir vídeo", tint = accent) }
        }
        Column(Modifier.fillMaxWidth().weight(0.58f).background(panel, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Línea de tiempo", color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { importVideos.launch(arrayOf("video/*")) }) { Text("＋ Añadir", color = accent) }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                clips.forEachIndexed { index, clip ->
                    Surface(
                        color = if (index == selected) accent else Color(0xFF3A3E46),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.width(112.dp).height(55.dp).clickable {
                            selected = index
                            player.setMediaItem(MediaItem.fromUri(clip.uri)); player.prepare()
                            trimStart = 0f; trimEnd = 1f
                        }
                    ) {
                        Column(Modifier.padding(7.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Text(clip.name, color = if (index == selected) bg else Color.White, fontSize = 10.sp, maxLines = 1)
                            Text(formatVideoTime(clip.durationMs), color = if (index == selected) bg else Color.LightGray, fontSize = 9.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Recortar clip seleccionado", color = Color.White, fontSize = 12.sp)
            if (current != null) {
                Text("Inicio: ${formatVideoTime((current.durationMs * trimStart).toLong())}", color = Color.LightGray, fontSize = 10.sp)
                Slider(value = trimStart, onValueChange = { trimStart = it.coerceIn(0f, trimEnd - .01f) }, valueRange = 0f..1f)
                Text("Final: ${formatVideoTime((current.durationMs * trimEnd).toLong())}", color = Color.LightGray, fontSize = 10.sp)
                Slider(value = trimEnd, onValueChange = { trimEnd = it.coerceIn(trimStart + .01f, 1f) }, valueRange = 0f..1f)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("Editar", "Audio", "Texto", "Filtros", "Velocidad", "Formato").forEach { name ->
                    FilterChip(selected = tool == name, onClick = { tool = name }, label = { Text(name, fontSize = 11.sp) })
                }
            }
            Spacer(Modifier.height(6.dp))
            when (tool) {
                "Audio" -> Text("Añadir música y mezclar pistas: siguiente módulo de edición.", color = Color.LightGray, fontSize = 11.sp)
                "Texto" -> Text("Títulos, subtítulos y capas de texto: siguiente módulo.", color = Color.LightGray, fontSize = 11.sp)
                "Filtros" -> Text("Filtros y corrección de color: siguiente módulo.", color = Color.LightGray, fontSize = 11.sp)
                "Velocidad" -> Text("Curvas y control de velocidad: siguiente módulo.", color = Color.LightGray, fontSize = 11.sp)
                "Formato" -> Text("La exportación inicial conserva el formato compatible de origen.", color = Color.LightGray, fontSize = 11.sp)
                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ContentCut, null, tint = accent)
                    Text("  Selecciona un clip y ajusta sus puntos de inicio y final.", color = Color.LightGray, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(5.dp))
            Text(status, color = if (status.startsWith("Error")) Color(0xFFFF9A91) else Color.LightGray, fontSize = 10.sp, maxLines = 2)
        }
    }
}

@Composable
private fun AndroidViewPlayer(player: ExoPlayer, modifier: Modifier = Modifier) {
    androidx.compose.ui.viewinterop.AndroidView(
        factory = { context -> androidx.media3.ui.PlayerView(context).apply { this.player = player; useController = true } },
        modifier = modifier,
        update = { it.player = player }
    )
}

private fun readVideoInfo(context: Context, uri: Uri): Pair<String, Long> {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        val name = uri.lastPathSegment?.substringAfterLast('/')?.take(24)?.ifBlank { null } ?: "Clip"
        name to duration
    } catch (_: Exception) { "Clip" to 0L } finally { runCatching { retriever.release() } }
}

private fun formatVideoTime(ms: Long): String {
    val total = (ms.coerceAtLeast(0L) / 1000L)
    return String.format(Locale.US, "%02d:%02d", total / 60, total % 60)
}
