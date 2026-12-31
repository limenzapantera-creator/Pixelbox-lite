package com.pixelboxlite

import android.content.Context
import android.text.SpannableString
import android.text.style.ForegroundColorSpan
import android.text.Spanned
import android.net.Uri
import android.media.MediaMetadataRetriever
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.audio.SpeedProvider
import androidx.media3.effect.CanvasOverlay
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Composition
import androidx.media3.transformer.Effects
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.RgbFilter
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.Presentation
import androidx.media3.effect.TextOverlay
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

private data class VideoClip(val uri: Uri, val name: String, val sourceDurationMs: Long, val startMs: Long = 0L, val endMs: Long = sourceDurationMs, val speed: Float = 1f) { val durationMs: Long get() = (endMs - startMs).coerceAtLeast(0L) }
private data class MaskKeyframe(val timeMs: Long, val points: List<Offset>)

@OptIn(UnstableApi::class)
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
    var maskPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var maskKeyframes by remember { mutableStateOf<List<MaskKeyframe>>(emptyList()) }
    var maskEnabled by remember { mutableStateOf(true) }
    var playheadMs by remember { mutableLongStateOf(0L) }
    var speed by remember { mutableFloatStateOf(1f) }
    var overlayText by remember { mutableStateOf("Tu texto") }
    var textSize by remember { mutableFloatStateOf(28f) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var backgroundAudioUri by remember { mutableStateOf<Uri?>(null) }
    var backgroundAudioName by remember { mutableStateOf<String?>(null) }
    var muteOriginalAudio by remember { mutableStateOf(false) }
    var filterMode by remember { mutableStateOf("Normal") }
    var exportHeight by remember { mutableIntStateOf(720) }
    var exportAspect by remember { mutableStateOf("Original") }
    var cropToFill by remember { mutableStateOf(false) }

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
            speed = clips[selected].speed
            player.setPlaybackSpeed(speed)
            player.setMediaItem(clippedMediaItem(clips[selected]))
            player.prepare()
            trimStart = 0f
            trimEnd = 1f
            playheadMs = 0L
            maskPoints = emptyList()
            maskKeyframes = emptyList()
            status = "${clips.size} clip(s) en la línea de tiempo"
        }
    }

    val importAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            backgroundAudioUri = uri
            backgroundAudioName = uri.lastPathSegment?.substringAfterLast('/')?.take(28) ?: "Audio externo"
            status = "Pista de audio añadida al proyecto"
        }
    }

    val saveProject = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            try {
                val data = org.json.JSONObject().put("name", projectName).put("selected", selected)
                    .put("trimStart", trimStart.toDouble()).put("trimEnd", trimEnd.toDouble())
                    .put("text", overlayText).put("textSize", textSize.toDouble())
                    .put("brightness", brightness.toDouble()).put("contrast", contrast.toDouble())
                    .put("saturation", saturation.toDouble()).put("filter", filterMode)
                    .put("muteOriginal", muteOriginalAudio)
                    .put("speed", speed.toDouble())
                    .put("maskEnabled", maskEnabled)
                    .put("maskPoints", org.json.JSONArray().also { a -> maskPoints.forEach { p -> a.put(org.json.JSONArray().put(p.x.toDouble()).put(p.y.toDouble())) } })
                    .put("maskKeyframes", org.json.JSONArray().also { a -> maskKeyframes.forEach { k ->
                        a.put(org.json.JSONObject().put("time", k.timeMs).put("points",
                            org.json.JSONArray().also { pts -> k.points.forEach { p -> pts.put(org.json.JSONArray().put(p.x.toDouble()).put(p.y.toDouble())) } }))
                    } })
                    .put("exportHeight", exportHeight)
                    .put("exportAspect", exportAspect)
                    .put("cropToFill", cropToFill)
                    .put("audioUri", backgroundAudioUri?.toString())
                val clipArray = org.json.JSONArray()
                clips.forEach { clip ->
                    clipArray.put(org.json.JSONObject().put("uri", clip.uri.toString()).put("name", clip.name)
                        .put("sourceDuration", clip.sourceDurationMs).put("start", clip.startMs).put("end", clip.endMs).put("speed", clip.speed))
                }
                data.put("clips", clipArray)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(data.toString(2)) }
                        ?: error("No se pudo guardar el proyecto")
                }
                status = "Proyecto guardado"
            } catch (e: Exception) { status = "Error al guardar proyecto: ${e.message}" }
        }
    }
    val openProject = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            try {
                runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("No se pudo leer el proyecto")
                }
                val data = org.json.JSONObject(raw)
                val restored = mutableListOf<VideoClip>()
                val clipArray = data.getJSONArray("clips")
                for (i in 0 until clipArray.length()) {
                    val item = clipArray.getJSONObject(i)
                    val source = item.getLong("sourceDuration")
                    val clipUri = Uri.parse(item.getString("uri"))
                    runCatching { context.contentResolver.takePersistableUriPermission(clipUri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
                    restored += VideoClip(clipUri, item.optString("name", "Clip"), source,
                        item.optLong("start", 0L), item.optLong("end", source), item.optDouble("speed", 1.0).toFloat().coerceIn(.25f, 3f))
                }
                clips.clear(); clips.addAll(restored)
                projectName = data.optString("name", "Mi proyecto")
                selected = data.optInt("selected", 0).coerceIn(0, (clips.size - 1).coerceAtLeast(0))
                trimStart = data.optDouble("trimStart", 0.0).toFloat().coerceIn(0f, .99f)
                trimEnd = data.optDouble("trimEnd", 1.0).toFloat().coerceIn(trimStart + .01f, 1f)
                overlayText = data.optString("text", "")
                textSize = data.optDouble("textSize", 28.0).toFloat()
                brightness = data.optDouble("brightness", 0.0).toFloat()
                contrast = data.optDouble("contrast", 1.0).toFloat()
                saturation = data.optDouble("saturation", 1.0).toFloat()
                filterMode = data.optString("filter", "Normal")
                exportHeight = data.optInt("exportHeight", 720).let { if (it in listOf(480, 720, 1080)) it else 720 }
                exportAspect = data.optString("exportAspect", "Original").let { if (it in listOf("Original", "16:9", "9:16", "1:1")) it else "Original" }
                cropToFill = data.optBoolean("cropToFill", false)
                muteOriginalAudio = data.optBoolean("muteOriginal", false)
                speed = data.optDouble("speed", 1.0).toFloat().coerceIn(.25f, 3f)
                player.setPlaybackSpeed(speed)
                maskEnabled = data.optBoolean("maskEnabled", true)
                maskPoints = data.optJSONArray("maskPoints")?.let { arr ->
                    (0 until arr.length()).mapNotNull { i -> arr.optJSONArray(i)?.let { p -> if (p.length() >= 2) Offset(p.optDouble(0).toFloat(), p.optDouble(1).toFloat()) else null } }
                } ?: emptyList()
                maskKeyframes = data.optJSONArray("maskKeyframes")?.let { arr ->
                    (0 until arr.length()).mapNotNull { i ->
                        arr.optJSONObject(i)?.let { k ->
                            val pts = k.optJSONArray("points") ?: org.json.JSONArray()
                            MaskKeyframe(k.optLong("time"), (0 until pts.length()).mapNotNull { j ->
                                pts.optJSONArray(j)?.let { p -> if (p.length() >= 2) Offset(p.optDouble(0).toFloat(), p.optDouble(1).toFloat()) else null }
                            })
                        }
                    }
                } ?: emptyList()
                backgroundAudioUri = data.optString("audioUri").takeIf { it.isNotBlank() && it != "null" }?.let(Uri::parse)
                backgroundAudioName = backgroundAudioUri?.lastPathSegment?.substringAfterLast('/')
                if (clips.isNotEmpty()) {
                    speed = clips[selected].speed
                    player.setPlaybackSpeed(speed)
                    player.setMediaItem(clippedMediaItem(clips[selected])); player.prepare()
                }
                status = "Proyecto cargado: ${clips.size} clip(s)"
            } catch (e: Exception) { status = "Error al abrir proyecto: ${e.message}" }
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
                    val videoEffects = buildList<androidx.media3.common.Effect> {
                        if (exportAspect != "Original") {
                            val ratio = when (exportAspect) {
                                "16:9" -> 16f / 9f
                                "9:16" -> 9f / 16f
                                else -> 1f
                            }
                            add(Presentation.createForAspectRatio(ratio, if (cropToFill) Presentation.LAYOUT_SCALE_TO_FIT_WITH_CROP else Presentation.LAYOUT_SCALE_TO_FIT))
                        }
                        add(Presentation.createForHeight(exportHeight))
                        if (brightness != 0f) add(Brightness(brightness.coerceIn(-1f, 1f)))
                        if (contrast != 1f) add(Contrast((contrast - 1f).coerceIn(-1f, 1f)))
                        if (saturation != 1f) add(HslAdjustment.Builder().adjustSaturation(((saturation - 1f) * 100f).coerceIn(-100f, 100f)).build())
                        when (filterMode) {
                            "Blanco y negro" -> add(RgbFilter.createGrayscaleFilter())
                            "Invertido" -> add(RgbFilter.createInvertedFilter())
                        }
                        if (overlayText.isNotBlank()) {
                            val styled = SpannableString(overlayText)
                            styled.setSpan(ForegroundColorSpan(android.graphics.Color.WHITE), 0, styled.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            add(OverlayEffect(listOf(TextOverlay.createStaticTextOverlay(styled))))
                        }
                    }
                    val editedClips = clips.mapIndexedNotNull { index, timelineClip ->
                        val start = if (index == selected) timelineClip.startMs + (timelineClip.durationMs * trimStart).toLong() else timelineClip.startMs
                        val end = if (index == selected) timelineClip.startMs + (timelineClip.durationMs * trimEnd).toLong() else timelineClip.endMs
                        if (end <= start) null else {
                            val media = MediaItem.Builder().setUri(timelineClip.uri)
                                .setClippingConfiguration(MediaItem.ClippingConfiguration.Builder()
                                    .setStartPositionMs(start).setEndPositionMs(end).build()).build()
                            val clipEffects = videoEffects.toMutableList()
                            if (index == selected && maskEnabled && (maskPoints.size >= 2 || maskKeyframes.isNotEmpty())) {
                                val savedKeys = maskKeyframes.toList()
                                val savedPoints = maskPoints.toList()
                                val maskOverlay = object : CanvasOverlay(true) {
                                    override fun onDraw(canvas: android.graphics.Canvas, presentationTimeUs: Long) {
                                        val points = interpolateMask(savedKeys, presentationTimeUs / 1000L) ?: savedPoints
                                        if (points.size < 2) return
                                        val path = android.graphics.Path().apply {
                                            moveTo(points.first().x * canvas.width, points.first().y * canvas.height)
                                            points.drop(1).forEach { lineTo(it.x * canvas.width, it.y * canvas.height) }
                                            if (points.size >= 3) close()
                                        }
                                        if (points.size >= 3) {
                                            canvas.drawPath(path, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                                                color = android.graphics.Color.argb(48, 255, 205, 90)
                                                style = android.graphics.Paint.Style.FILL
                                            })
                                        }
                                        canvas.drawPath(path, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                                            color = android.graphics.Color.rgb(255, 205, 90)
                                            style = android.graphics.Paint.Style.STROKE
                                            strokeWidth = (canvas.width * 0.004f).coerceAtLeast(3f)
                                            strokeJoin = android.graphics.Paint.Join.ROUND
                                            strokeCap = android.graphics.Paint.Cap.ROUND
                                        })
                                    }
                                }
                                clipEffects.add(OverlayEffect(listOf(maskOverlay)))
                            }
                            val builder = EditedMediaItem.Builder(media)
                                .setRemoveAudio(muteOriginalAudio)
                                .setEffects(Effects(emptyList(), clipEffects))
                            if (timelineClip.speed != 1f) {
                                val clipSpeed = timelineClip.speed
                                builder.setSpeed(object : SpeedProvider {
                                    override fun getSpeed(presentationTimeUs: Long): Float = clipSpeed
                                    override fun getNextSpeedChangeTimeUs(timeUs: Long): Long = androidx.media3.common.C.TIME_UNSET
                                })
                            }
                            builder.build()
                        }
                    }
                    require(editedClips.isNotEmpty()) { "La línea de tiempo no contiene clips exportables" }
                    val videoSequence = EditedMediaItemSequence.Builder(editedClips).build()
                    val sequences = mutableListOf(videoSequence)
                    backgroundAudioUri?.let { audioUri ->
                        val audioItem = EditedMediaItem.Builder(MediaItem.fromUri(audioUri)).build()
                        sequences += EditedMediaItemSequence.Builder(listOf(audioItem)).setIsLooping(true).build()
                    }
                    val composition = Composition.Builder(sequences).build()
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
                    transformer.start(composition, temp.absolutePath)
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
    LaunchedEffect(player, current, tool, maskKeyframes) {
        while (true) {
            if (current != null && player.isPlaying) {
                playheadMs = player.currentPosition.coerceIn(0L, current.durationMs)
                if (tool == "Máscara" && maskKeyframes.isNotEmpty()) {
                    val interpolated = interpolateMask(maskKeyframes, playheadMs)
                    if (interpolated != null && interpolated != maskPoints) maskPoints = interpolated
                }
            }
            delay(120)
        }
    }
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
            TextButton(onClick = { openProject.launch(arrayOf("application/json", "text/*")) }) { Text("Abrir", color = Color.LightGray) }
            TextButton(onClick = { saveProject.launch("${projectName.replace(' ', '_')}.pixelbox.json") }) { Text("Guardar", color = Color.LightGray) }
            TextButton(onClick = { if (current != null && !exporting) createExport.launch("Pixelbox_video.mp4") }, enabled = current != null && !exporting) {
                Icon(Icons.Filled.Save, null, tint = accent)
                Text(" Exportar", color = accent)
            }
        }
        Box(Modifier.fillMaxWidth().weight(0.42f).padding(horizontal = 12.dp).background(Color.Black, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            if (current == null) {
                Text("Tu vídeo aparecerá aquí", color = Color.Gray)
            } else {
                Box(Modifier.fillMaxSize()) {
                    AndroidViewPlayer(player, Modifier.fillMaxSize())
                    if (overlayText.isNotBlank()) {
                        Text(overlayText, color = Color.White, fontSize = (textSize / 2.2f).sp,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(18.dp))
                    }
                    if (tool == "Máscara" && maskEnabled) {
                        AnimatedMaskCanvas(maskPoints, Modifier.fillMaxSize()) { point, isStart ->
                            maskPoints = if (isStart) listOf(point) else maskPoints + point
                        }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                if (current != null) {
                    if (player.isPlaying) player.pause() else player.play()
                    playing = player.isPlaying
                }
            }, enabled = current != null) { Icon(Icons.Filled.PlayArrow, null, tint = Color.White) }
            Text(if (current == null) "00:00" else formatVideoTime(playheadMs), color = Color.White, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text(if (current == null) "Sin clip" else formatVideoTime(current.durationMs), color = Color.LightGray, fontSize = 12.sp)
            IconButton(onClick = { importVideos.launch(arrayOf("video/*")) }) { Icon(Icons.Filled.Add, "Añadir vídeo", tint = accent) }
        }
        if (current != null) {
            Slider(value = playheadMs.toFloat().coerceIn(0f, current.durationMs.toFloat().coerceAtLeast(1f)),
                onValueChange = { value -> playheadMs = value.toLong(); player.seekTo(value.toLong()) },
                valueRange = 0f..current.durationMs.toFloat().coerceAtLeast(1f),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp))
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
                            speed = clip.speed
                            player.setPlaybackSpeed(speed)
                            player.setMediaItem(clippedMediaItem(clip)); player.prepare()
                            trimStart = 0f; trimEnd = 1f
                            playheadMs = 0L; maskPoints = emptyList(); maskKeyframes = emptyList()
                        }
                    ) {
                        Column(Modifier.padding(7.dp), verticalArrangement = Arrangement.SpaceBetween) {
                            Text(clip.name, color = if (index == selected) bg else Color.White, fontSize = 10.sp, maxLines = 1)
                            Text(formatVideoTime(clip.durationMs), color = if (index == selected) bg else Color.LightGray, fontSize = 9.sp)
                        }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = {
                    val clip = clips.getOrNull(selected)
                    if (clip != null) {
                        val cut = clip.startMs + (clip.durationMs * ((trimStart + trimEnd) / 2f)).toLong()
                        if (cut > clip.startMs && cut < clip.endMs) {
                            clips[selected] = clip.copy(endMs = cut)
                            clips.add(selected + 1, clip.copy(name = clip.name + " · 2", startMs = cut))
                            selected += 1; trimStart = 0f; trimEnd = 1f; playheadMs = 0L
                            player.setMediaItem(clippedMediaItem(clips[selected])); player.prepare()
                            status = "Clip dividido en dos segmentos"
                        } else status = "El recorte es demasiado corto para dividirlo"
                    }
                }, enabled = current != null) { Text("Dividir") }
                OutlinedButton(onClick = {
                    if (selected > 0) {
                        val item = clips.removeAt(selected); clips.add(selected - 1, item); selected -= 1
                    } else if (selected < clips.lastIndex) {
                        val item = clips.removeAt(selected); clips.add(selected + 1, item); selected += 1
                    }
                    if (clips.isNotEmpty()) { speed = clips[selected].speed; player.setPlaybackSpeed(speed); player.setMediaItem(clippedMediaItem(clips[selected])); player.prepare() }
                    status = "Orden de clips actualizado"
                }, enabled = current != null && clips.size > 1) { Text("Mover") }
                OutlinedButton(onClick = {
                    if (clips.size > 1) {
                        clips.removeAt(selected); selected = selected.coerceAtMost(clips.lastIndex)
                        trimStart = 0f; trimEnd = 1f; playheadMs = 0L
                        player.setMediaItem(clippedMediaItem(clips[selected])); player.prepare()
                        status = "Clip eliminado"
                    }
                }, enabled = current != null && clips.size > 1) { Icon(Icons.Filled.Delete, null); Text(" Quitar") }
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
                listOf("Editar", "Máscara", "Audio", "Texto", "Filtros", "Velocidad", "Formato").forEach { name ->
                    FilterChip(selected = tool == name, onClick = { tool = name }, label = { Text(name, fontSize = 11.sp) })
                }
            }
            Spacer(Modifier.height(6.dp))
            when (tool) {
                "Máscara" -> {
                    Text("Máscara animada · fotogramas clave", color = Color.White, fontSize = 12.sp)
                    Text("Posición: ${formatVideoTime(playheadMs)}", color = Color.LightGray, fontSize = 10.sp)
                    if (current != null) {
                        Slider(
                            value = playheadMs.toFloat().coerceIn(0f, current.durationMs.toFloat().coerceAtLeast(1f)),
                            onValueChange = { value ->
                                playheadMs = value.toLong()
                                val ordered = maskKeyframes.sortedBy { it.timeMs }
                                val before = ordered.lastOrNull { it.timeMs <= playheadMs }
                                val after = ordered.firstOrNull { it.timeMs >= playheadMs }
                                if (before != null && after != null && before != after &&
                                    before.points.size == after.points.size && after.timeMs > before.timeMs) {
                                    val t = (playheadMs - before.timeMs).toFloat() / (after.timeMs - before.timeMs)
                                    maskPoints = before.points.zip(after.points).map { (a, b) ->
                                        Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
                                    }
                                } else if (before != null) maskPoints = before.points
                                else if (after != null) maskPoints = after.points
                            },
                            valueRange = 0f..current.durationMs.toFloat().coerceAtLeast(1f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = maskEnabled, onClick = { maskEnabled = !maskEnabled }, label = { Text("Mostrar máscara") })
                        Button(onClick = {
                            if (maskPoints.size >= 2) {
                                maskKeyframes = (maskKeyframes.filterNot { it.timeMs == playheadMs } +
                                    MaskKeyframe(playheadMs, maskPoints.toList())).sortedBy { it.timeMs }
                                status = "Fotograma clave guardado en ${formatVideoTime(playheadMs)}"
                            } else status = "Dibuja primero una máscara sobre la vista previa"
                        }) { Text("◆ Añadir rombo") }
                        OutlinedButton(onClick = { maskPoints = emptyList() }) { Text("Limpiar") }
                    }
                    Text("Dibuja o modifica la forma en la vista previa y pulsa ◆ para guardar su forma en ese instante.", color = Color.LightGray, fontSize = 10.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        maskKeyframes.forEach { key ->
                            AssistChip(
                                onClick = { playheadMs = key.timeMs; maskPoints = key.points },
                                label = { Text("◆ ${formatVideoTime(key.timeMs)}", fontSize = 10.sp) }
                            )
                        }
                    }
                    Text("La forma se interpola entre rombos y se dibuja también en el vídeo exportado.", color = Color.LightGray, fontSize = 9.sp)
                }
                "Audio" -> {
                    Text("Pistas de audio", color = Color.White, fontSize = 12.sp)
                    Text("Audio original: ${if (muteOriginalAudio) "silenciado" else "conservado"}", color = Color.LightGray, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        FilterChip(selected = muteOriginalAudio, onClick = { muteOriginalAudio = !muteOriginalAudio }, label = { Text("Silenciar original") })
                        Button(onClick = { importAudio.launch(arrayOf("audio/*")) }) { Icon(Icons.Filled.MusicNote, null); Text(" Añadir pista") }
                    }
                    if (backgroundAudioUri != null) {
                        Text("Pista: ${backgroundAudioName ?: "Audio externo"}", color = Color.LightGray, fontSize = 10.sp)
                        OutlinedButton(onClick = { backgroundAudioUri = null; backgroundAudioName = null; status = "Pista externa quitada" }) { Text("Quitar pista") }
                        Text("La pista externa se mezcla durante toda la duración de la línea de tiempo.", color = Color.LightGray, fontSize = 10.sp)
                    } else Text("Importa una pista de audio para mezclarla con los clips al exportar.", color = Color.LightGray, fontSize = 10.sp)
                }
                "Texto" -> {
                    Text("Capa de texto del proyecto", color = Color.White, fontSize = 12.sp)
                    OutlinedTextField(value = overlayText, onValueChange = { overlayText = it }, label = { Text("Contenido") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Text("Tamaño: ${textSize.toInt()}", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = textSize, onValueChange = { textSize = it }, valueRange = 12f..72f)
                    Text("La capa de texto se incrusta en todos los clips al exportar.", color = Color.LightGray, fontSize = 10.sp)
                }
                "Filtros" -> {
                    Text("Ajustes de imagen", color = Color.White, fontSize = 12.sp)
                    Text("Brillo: ${(brightness * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = brightness, onValueChange = { brightness = it }, valueRange = -1f..1f)
                    Text("Contraste: ${String.format(Locale.US, "%.1f", contrast)}", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = contrast, onValueChange = { contrast = it }, valueRange = 0f..2f)
                    Text("Saturación: ${String.format(Locale.US, "%.1f", saturation)}", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..2f)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Normal", "Blanco y negro", "Invertido").forEach { mode ->
                            FilterChip(selected = filterMode == mode, onClick = { filterMode = mode }, label = { Text(mode, fontSize = 10.sp) })
                        }
                    }
                    Text("Brillo, contraste y filtros se aplican al vídeo exportado.", color = Color.LightGray, fontSize = 10.sp)
                }
                "Velocidad" -> {
                    Text("Velocidad de reproducción", color = Color.White, fontSize = 12.sp)
                    Text("${String.format(Locale.US, "%.2f", speed)}×", color = Color.LightGray, fontSize = 12.sp)
                    Slider(value = speed, onValueChange = { speed = it; player.setPlaybackSpeed(it); clips.getOrNull(selected)?.let { clip -> clips[selected] = clip.copy(speed = it) } }, valueRange = .25f..3f)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(.25f, .5f, 1f, 1.5f, 2f, 3f).forEach { v ->
                            FilterChip(selected = speed == v, onClick = { speed = v; player.setPlaybackSpeed(v); clips.getOrNull(selected)?.let { clip -> clips[selected] = clip.copy(speed = v) } }, label = { Text("${v}×") })
                        }
                    }
                    Text("La velocidad del clip seleccionado también se aplica al exportar. El audio original mantiene su tono natural.", color = Color(0xFFFFD18A), fontSize = 10.sp)
                }
                "Formato" -> {
                    Text("Exportación MP4", color = Color.White, fontSize = 12.sp)
                    Text("Resolución", color = Color.LightGray, fontSize = 10.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(480, 720, 1080).forEach { h -> FilterChip(selected = exportHeight == h, onClick = { exportHeight = h }, label = { Text("${h}p") }) }
                    }
                    Text("Relación de aspecto", color = Color.LightGray, fontSize = 10.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Original", "16:9", "9:16", "1:1").forEach { ratio -> FilterChip(selected = exportAspect == ratio, onClick = { exportAspect = ratio }, label = { Text(ratio) }) }
                    }
                    FilterChip(selected = cropToFill, onClick = { cropToFill = !cropToFill }, label = { Text(if (cropToFill) "Rellenar recortando" else "Ajustar sin recortar") })
                    Text("Exporta todos los clips en orden, aplica recortes, velocidad, filtros, texto, máscara animada y mezcla la pista externa si existe.", color = Color.LightGray, fontSize = 10.sp)
                }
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

@Composable
private fun AnimatedMaskCanvas(points: List<Offset>, modifier: Modifier = Modifier, onPoint: (Offset, Boolean) -> Unit) {
    Canvas(
        modifier.pointerInput(Unit) {
            detectDragGestures(
                onDragStart = { start ->
                    // A new stroke begins at the user's touch position.
                    val normalized = Offset(start.x / size.width, start.y / size.height)
                    onPoint(normalized, true)
                },
                onDrag = { change, _ ->
                    val normalized = Offset(change.position.x / size.width, change.position.y / size.height)
                    onPoint(normalized, false)
                    change.consume()
                }
            )
        }
    ) {
        if (points.size >= 2) {
            val path = Path().apply {
                moveTo(points.first().x * size.width, points.first().y * size.height)
                points.drop(1).forEach { lineTo(it.x * size.width, it.y * size.height) }
            }
            drawPath(path, Color(0xFFFFD36A), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}


private fun interpolateMask(keyframes: List<MaskKeyframe>, timeMs: Long): List<Offset>? {
    val ordered = keyframes.sortedBy { it.timeMs }
    val before = ordered.lastOrNull { it.timeMs <= timeMs }
    val after = ordered.firstOrNull { it.timeMs >= timeMs }
    if (before == null) return after?.points
    if (after == null || before == after || before.points.size != after.points.size || after.timeMs <= before.timeMs) return before.points
    val t = (timeMs - before.timeMs).toFloat() / (after.timeMs - before.timeMs).toFloat()
    return before.points.zip(after.points).map { (a, b) ->
        Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
    }
}

private fun clippedMediaItem(clip: VideoClip): MediaItem = MediaItem.Builder().setUri(clip.uri)
    .setClippingConfiguration(MediaItem.ClippingConfiguration.Builder()
        .setStartPositionMs(clip.startMs).setEndPositionMs(clip.endMs).build()).build()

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
