package com.pixelboxlite

import android.content.Context
import android.Manifest
import android.media.MediaRecorder
import android.net.Uri
import android.media.MediaMetadataRetriever
import android.graphics.BitmapFactory
import android.graphics.Bitmap
import android.graphics.Typeface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.C
import androidx.media3.common.audio.SpeedProvider
import androidx.media3.common.audio.GainProcessor
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.Crop
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbMatrix
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.CanvasOverlay
import androidx.media3.common.OverlaySettings
import androidx.media3.effect.StaticOverlaySettings
import androidx.media3.effect.TextureOverlay
import androidx.media3.common.util.UnstableApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private data class VideoClip(val uri: Uri, val name: String, val durationMs: Long, val speed: Float = 1f, val sourceStartMs: Long = 0L, val sourceEndMs: Long = durationMs, val audioGain: Float = 1f, val audioMuted: Boolean = false, val brightness: Float = 0f, val contrast: Float = 1f, val saturation: Float = 1f, val rotation: Int = 0, val cropH: Float = 0f, val cropV: Float = 0f, val zoom: Float = 1f, val fadeInMs: Float = 0f, val fadeOutMs: Float = 0f, val trimStart: Float = 0f, val trimEnd: Float = 1f, val audioFadeInMs: Float = 0f, val audioFadeOutMs: Float = 0f) { val segmentDurationMs: Long get() = (sourceEndMs - sourceStartMs).coerceAtLeast(0L) }
private data class AudioTrackClip(val uri: Uri, val name: String, val durationMs: Long, val gain: Float = 0.8f, val muted: Boolean = false, val trimStartMs: Long = 0L, val trimEndMs: Long = durationMs, val fadeInMs: Float = 0f, val fadeOutMs: Float = 0f, val timelineStartMs: Long = 0L)
private data class EditorSnapshot(
    val clips: List<VideoClip>, val audioTracks: List<AudioTrackClip>, val projectPlayheadMs: Long,
    val maskPoints: List<Offset>, val maskKeyframes: List<MaskKeyframe>, val overlayKeyframes: List<OverlayKeyframe>,
    val maskEnabled: Boolean, val maskShape: String, val maskOpacity: Float,
    val overlayText: String, val overlayColor: Int, val textSize: Float, val textAlpha: Float,
    val textPositionX: Float, val textPositionY: Float, val textBold: Boolean, val textItalic: Boolean,
    val textBackground: Boolean, val textAlignment: String, val textFontFamily: String, val textRotation: Float,
    val imageOverlayUri: Uri?, val imageOverlayScale: Float, val imageOverlayAlpha: Float,
    val imageOverlayX: Float, val imageOverlayY: Float, val imageOverlayRotation: Float,
    val outputRatio: String, val outputHeight: Int, val musicGain: Float,
    val musicFadeInMs: Float, val musicFadeOutMs: Float, val originalAudioGain: Float
)
internal data class MaskKeyframe(val timeMs: Long, val points: List<Offset>)
internal data class OverlayKeyframe(val timeMs: Long, val textX: Float, val textY: Float, val textSize: Float, val textAlpha: Float, val imageX: Float, val imageY: Float, val imageScale: Float, val imageAlpha: Float, val textRotation: Float = 0f, val imageRotation: Float = 0f)

@OptIn(UnstableApi::class)
@Composable
fun VideoEditorScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clips = remember { mutableStateListOf<VideoClip>() }
    val audioTracks = remember { mutableStateListOf<AudioTrackClip>() }
    var selected by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Importa vídeos para comenzar") }
    var exporting by remember { mutableStateOf(false) }
    var exportProgress by remember { mutableIntStateOf(0) }
    var exportCancelled by remember { mutableStateOf(false) }
    var voiceRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var voiceRecordingFile by remember { mutableStateOf<File?>(null) }
    var isVoiceRecording by remember { mutableStateOf(false) }
    val voiceRecordingFinalized = remember { java.util.concurrent.atomic.AtomicBoolean(true) }
    val voiceRecorderRef = remember { java.util.concurrent.atomic.AtomicReference<MediaRecorder?>(null) }
    val voiceFileRef = remember { java.util.concurrent.atomic.AtomicReference<File?>(null) }
    var exportOverlayBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var activeTransformer by remember { mutableStateOf<Transformer?>(null) }
    var trimStart by remember { mutableFloatStateOf(0f) }
    var trimEnd by remember { mutableFloatStateOf(1f) }
    var tool by remember { mutableStateOf("Editar") }
    var projectName by remember { mutableStateOf("Mi proyecto") }
    var restoreTrigger by remember { mutableIntStateOf(0) }
    var importingProject by remember { mutableStateOf(false) }
    var confirmBackupImport by remember { mutableStateOf(false) }
    var exportUri by remember { mutableStateOf<Uri?>(null) }
    var maskPoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var maskKeyframes by remember { mutableStateOf<List<MaskKeyframe>>(emptyList()) }
    var overlayKeyframes by remember { mutableStateOf<List<OverlayKeyframe>>(emptyList()) }
    var maskEnabled by remember { mutableStateOf(true) }
    var maskShape by remember { mutableStateOf("Libre") }
    var maskOpacity by remember { mutableFloatStateOf(0.25f) }
    var playheadMs by remember { mutableLongStateOf(0L) }
    var projectPlayheadMs by remember { mutableLongStateOf(0L) }
    var isProjectScrubbing by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var musicGain by remember { mutableFloatStateOf(0.8f) }
    var originalAudioGain by remember { mutableFloatStateOf(1f) }
    var clipAudioFadeInMs by remember { mutableFloatStateOf(0f) }
    var clipAudioFadeOutMs by remember { mutableFloatStateOf(0f) }
    var musicFadeInMs by remember { mutableFloatStateOf(0f) }
    var musicFadeOutMs by remember { mutableFloatStateOf(0f) }
    var overlayText by remember { mutableStateOf("Tu texto") }
    var imageOverlayUri by remember { mutableStateOf<Uri?>(null) }
    var imageOverlayScale by remember { mutableFloatStateOf(0.35f) }
    var imageOverlayAlpha by remember { mutableFloatStateOf(1f) }
    var imageOverlayX by remember { mutableFloatStateOf(0.75f) }
    var imageOverlayY by remember { mutableFloatStateOf(0.75f) }
    var imageOverlayRotation by remember { mutableFloatStateOf(0f) }
    var textSize by remember { mutableFloatStateOf(28f) }
    var overlayColor by remember { mutableIntStateOf(android.graphics.Color.WHITE) }
    var textAlpha by remember { mutableFloatStateOf(1f) }
    var textPositionX by remember { mutableFloatStateOf(0f) }
    var textPositionY by remember { mutableFloatStateOf(-0.75f) }
    var textRotation by remember { mutableFloatStateOf(0f) }
    var textBackground by remember { mutableStateOf(false) }
    var textBold by remember { mutableStateOf(false) }
    var textItalic by remember { mutableStateOf(false) }
    var textAlignment by remember { mutableStateOf("Centro") }
    var textFontFamily by remember { mutableStateOf("sans-serif") }
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var outputHeight by remember { mutableIntStateOf(720) }
    var timelineZoom by remember { mutableFloatStateOf(1f) }
    var clipNameDraft by remember { mutableStateOf("") }
    var outputRatio by remember { mutableStateOf("Original") }
    var rotationDegrees by remember { mutableIntStateOf(0) }
    var cropHorizontal by remember { mutableFloatStateOf(0f) }
    var cropVertical by remember { mutableFloatStateOf(0f) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var videoFadeInMs by remember { mutableFloatStateOf(0f) }
    var videoFadeOutMs by remember { mutableFloatStateOf(0f) }

    fun updateSelectedClip(transform: (VideoClip) -> VideoClip) {
        val clip = clips.getOrNull(selected) ?: return
        clips[selected] = transform(clip)
    }
    fun loadClipAdjustments(clip: VideoClip) {
        clipNameDraft = clip.name
        brightness = clip.brightness; contrast = clip.contrast; saturation = clip.saturation
        rotationDegrees = clip.rotation; cropHorizontal = clip.cropH; cropVertical = clip.cropV; zoom = clip.zoom
        videoFadeInMs = clip.fadeInMs; videoFadeOutMs = clip.fadeOutMs
        trimStart = clip.trimStart; trimEnd = clip.trimEnd
        clipAudioFadeInMs = clip.audioFadeInMs; clipAudioFadeOutMs = clip.audioFadeOutMs
    }
    fun captureEditorSnapshot() = EditorSnapshot(
        clips.toList(), audioTracks.toList(), projectPlayheadMs, maskPoints.toList(), maskKeyframes.toList(), overlayKeyframes.toList(),
        maskEnabled, maskShape, maskOpacity, overlayText, overlayColor, textSize, textAlpha,
        textPositionX, textPositionY, textBold, textItalic, textBackground, textAlignment, textFontFamily, textRotation,
        imageOverlayUri, imageOverlayScale, imageOverlayAlpha, imageOverlayX, imageOverlayY, imageOverlayRotation,
        outputRatio, outputHeight, musicGain, musicFadeInMs, musicFadeOutMs, originalAudioGain
    )
    fun checkpointTimeline() {
        undoHistory = (undoHistory + captureEditorSnapshot()).takeLast(40)
        redoHistory = emptyList()
    }
    fun startVoiceRecording() {
        if (isVoiceRecording) return
        val file = File(context.filesDir, "voice_${System.currentTimeMillis()}.m4a")
        var pendingRecorder: MediaRecorder? = null
        runCatching {
            val recorder = if (android.os.Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
            pendingRecorder = recorder
            recorder.setAudioSource(MediaRecorder.AudioSource.MIC)
            recorder.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            recorder.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            recorder.setAudioEncodingBitRate(128000)
            recorder.setAudioSamplingRate(44100)
            recorder.setOutputFile(file.absolutePath)
            recorder.prepare()
            recorder.start()
            voiceRecorder = recorder
            voiceRecorderRef.set(recorder)
            voiceFileRef.set(file)
            voiceRecordingFinalized.set(false)
            pendingRecorder = null
            voiceRecordingFile = file
            isVoiceRecording = true
            status = "Grabando voz. Pulsa Detener para terminar."
        }.onFailure {
            runCatching { pendingRecorder?.release() }
            runCatching { file.delete() }
            status = "No se pudo iniciar la grabación: ${it.message}"
        }
    }
    fun stopVoiceRecording() {
        val recorder = voiceRecorder ?: return
        val recordingStopped = runCatching { recorder.stop() }.isSuccess
        runCatching { recorder.reset(); recorder.release() }
        voiceRecordingFinalized.set(true)
        voiceRecorder = null
        voiceRecorderRef.set(null)
        voiceFileRef.set(null)
        isVoiceRecording = false
        val file = voiceRecordingFile
        voiceRecordingFile = null
        if (recordingStopped && file != null && file.exists() && file.length() > 1024L) {
            val duration = runCatching {
                val retriever = MediaMetadataRetriever()
                try { retriever.setDataSource(file.absolutePath); retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L } finally { retriever.release() }
            }.getOrDefault(0L)
            checkpointTimeline()
            audioTracks.add(AudioTrackClip(Uri.fromFile(file), "Voz grabada", duration.coerceAtLeast(1L)))
            status = "Grabación añadida como pista de audio"
        } else {
            runCatching { file?.delete() }
            status = "Grabación vacía descartada"
        }
    }
    fun buildPreviewEffects(clip: VideoClip): List<androidx.media3.common.Effect> {
        val effects = mutableListOf<androidx.media3.common.Effect>()
        if (clip.fadeInMs > 0f || clip.fadeOutMs > 0f) {
            effects.add(object : RgbMatrix {
                override fun getMatrix(presentationTimeUs: Long, useHdr: Boolean): FloatArray {
                    val sourceTimeMs = presentationTimeUs / 1000f
                    val trimInMs = clip.segmentDurationMs * clip.trimStart
                    val trimOutMs = clip.segmentDurationMs * clip.trimEnd
                    val outputTimeMs = (sourceTimeMs - trimInMs).coerceAtLeast(0f) / clip.speed
                    val trimmedOutputDurationMs = (trimOutMs - trimInMs).coerceAtLeast(1f) / clip.speed
                    val fadeIn = if (clip.fadeInMs > 0f) (outputTimeMs / clip.fadeInMs).coerceIn(0f, 1f) else 1f
                    val fadeOut = if (clip.fadeOutMs > 0f) ((trimmedOutputDurationMs - outputTimeMs) / clip.fadeOutMs).coerceIn(0f, 1f) else 1f
                    val amount = minOf(fadeIn, fadeOut)
                    return floatArrayOf(amount, 0f, 0f, 0f, 0f, amount, 0f, 0f, 0f, 0f, amount, 0f, 0f, 0f, 0f, 1f)
                }
            })
        }
        if (clip.rotation != 0 || clip.zoom != 1f) effects.add(ScaleAndRotateTransformation.Builder().setRotationDegrees(clip.rotation.toFloat()).setScale(clip.zoom, clip.zoom).build())
        if (clip.cropH > 0f || clip.cropV > 0f) effects.add(Crop(-1f + clip.cropH, 1f - clip.cropH, -1f + clip.cropV, 1f - clip.cropV))
        if (clip.brightness != 0f) effects.add(Brightness(clip.brightness))
        if (clip.contrast != 1f) effects.add(Contrast((clip.contrast - 1f).coerceIn(-1f, 1f)))
        if (clip.saturation != 1f) effects.add(HslAdjustment.Builder().adjustSaturation(((clip.saturation - 1f) * 100f).coerceIn(-100f, 100f)).build())
        return effects
    }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(Unit) {
        onDispose {
            if (!voiceRecordingFinalized.get()) {
                val recorder = voiceRecorderRef.getAndSet(null)
                runCatching { recorder?.stop() }
                runCatching { recorder?.release() }
                runCatching { voiceFileRef.getAndSet(null)?.delete() }
                voiceRecordingFinalized.set(true)
            }
        }
    }
    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            setVideoEffects(emptyList())
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = false
        }
    }
    DisposableEffect(Unit) { onDispose { player.release() } }
    val audioPreviewPlayers = remember { mutableStateListOf<ExoPlayer>() }
    val audioPreviewUris = audioTracks.map { it.uri.toString() }
    LaunchedEffect(audioPreviewUris) {
        audioPreviewPlayers.forEach { runCatching { it.release() } }
        audioPreviewPlayers.clear()
        audioTracks.forEach { track ->
            runCatching {
                val audioPlayer = ExoPlayer.Builder(context).build()
                audioPlayer.setAudioAttributes(androidx.media3.common.AudioAttributes.DEFAULT, false)
                audioPlayer.setMediaItem(MediaItem.fromUri(track.uri))
                audioPlayer.volume = 0f
                audioPreviewPlayers.add(audioPlayer)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { audioPreviewPlayers.forEach { runCatching { it.release() } }; audioPreviewPlayers.clear() }
    }
    fun updateProjectPlayheadForSelected() {
        projectPlayheadMs = clips.take(selected).sumOf { clip -> (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong() }
    }
    fun updateProjectPlayheadFromLocalTime(localTimeMs: Long) {
        val clip = clips.getOrNull(selected) ?: return
        val previousDuration = clips.take(selected).sumOf { item -> (item.segmentDurationMs * (item.trimEnd - item.trimStart).coerceAtLeast(0f) / item.speed).toLong() }
        val trimIn = (clip.segmentDurationMs * clip.trimStart).toLong()
        projectPlayheadMs = previousDuration + ((localTimeMs - trimIn).coerceAtLeast(0L) / clip.speed).toLong()
    }
    fun seekProjectTimeline(targetMs: Long) {
        if (clips.isEmpty()) return
        val totalDuration = clips.sumOf { clip -> (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong() }
        val target = targetMs.coerceIn(0L, totalDuration.coerceAtLeast(0L))
        var elapsed = 0L
        for (index in clips.indices) {
            val clip = clips[index]
            val outputDuration = (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong().coerceAtLeast(1L)
            if (target < elapsed + outputDuration || index == clips.lastIndex) {
                selected = index
                speed = clip.speed
                loadClipAdjustments(clip)
                player.setVideoEffects(buildPreviewEffects(clip))
                player.setMediaItem(previewMediaItem(clip))
                player.prepare()
                player.setPlaybackSpeed(clip.speed)
                val trimIn = (clip.segmentDurationMs * clip.trimStart).toLong()
                val trimOut = (clip.segmentDurationMs * clip.trimEnd).toLong()
                val localOutputMs = (target - elapsed).coerceIn(0L, outputDuration)
                playheadMs = if (target >= totalDuration) trimOut else (trimIn + (localOutputMs * clip.speed).toLong()).coerceIn(trimIn, trimOut)
                player.seekTo(playheadMs)
                projectPlayheadMs = target
                return
            }
            elapsed += outputDuration
        }
    }
    LaunchedEffect(player) {
        while (true) {
            if (player.mediaItemCount > 0) {
                var position = player.currentPosition.coerceAtLeast(0L)
                val selectedClip = clips.getOrNull(selected)
                val trimIn = selectedClip?.let { (it.segmentDurationMs * it.trimStart).toLong() } ?: 0L
                val trimLimit = selectedClip?.let { (it.segmentDurationMs * it.trimEnd).toLong() } ?: Long.MAX_VALUE
                if (selectedClip != null && player.isPlaying) {
                    if (position >= trimLimit) {
                        if (selected < clips.lastIndex) {
                            val nextIndex = selected + 1
                            val nextClip = clips[nextIndex]
                            selected = nextIndex
                            loadClipAdjustments(nextClip)
                            player.setVideoEffects(buildPreviewEffects(nextClip))
                            player.setMediaItem(previewMediaItem(nextClip))
                            player.prepare()
                            player.setPlaybackSpeed(nextClip.speed)
                            position = (nextClip.segmentDurationMs * nextClip.trimStart).toLong()
                            player.seekTo(position)
                            player.play()
                        } else {
                            player.pause()
                            position = trimLimit
                            player.seekTo(position)
                        }
                    } else if (position < trimIn) {
                        position = trimIn
                        player.seekTo(position)
                    }
                }
                if (selectedClip != null) {
                    val localPlaybackMs = (position - trimIn).coerceAtLeast(0L).toFloat() / selectedClip.speed
                    val trimmedDurationMs = (trimLimit - trimIn).coerceAtLeast(1L).toFloat() / selectedClip.speed
                    val audioFadeIn = if (selectedClip.audioFadeInMs > 0f) (localPlaybackMs / selectedClip.audioFadeInMs).coerceIn(0f, 1f) else 1f
                    val audioFadeOut = if (selectedClip.audioFadeOutMs > 0f) ((trimmedDurationMs - localPlaybackMs) / selectedClip.audioFadeOutMs).coerceIn(0f, 1f) else 1f
                    player.volume = if (selectedClip.audioMuted) 0f else (originalAudioGain * selectedClip.audioGain * minOf(audioFadeIn, audioFadeOut)).coerceIn(0f, 1f)
                }
                if (position != playheadMs) playheadMs = position
                playing = player.isPlaying
                val timelineClip = clips.getOrNull(selected)
                val projectPositionMs = if (timelineClip == null) 0L else {
                    val previousDuration = clips.take(selected).sumOf { clip -> (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong() }
                    val trimIn = (timelineClip.segmentDurationMs * timelineClip.trimStart).toLong()
                    previousDuration + ((position - trimIn).coerceAtLeast(0L) / timelineClip.speed).toLong()
                }
                if (!isProjectScrubbing && projectPlayheadMs != projectPositionMs) projectPlayheadMs = projectPositionMs
                audioTracks.forEachIndexed { index, track ->
                    val audioPlayer = audioPreviewPlayers.getOrNull(index) ?: return@forEachIndexed
                    val projectDuration = clips.sumOf { clip -> (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong() }
                    val trackDuration = minOf((track.trimEndMs - track.trimStartMs).coerceAtLeast(0L), (projectDuration - track.timelineStartMs).coerceAtLeast(0L))
                    val trackPositionMs = projectPositionMs - track.timelineStartMs
                    if (player.isPlaying && trackPositionMs >= 0L && trackPositionMs < trackDuration) {
                        val targetPosition = track.trimStartMs + trackPositionMs
                        if (audioPlayer.playbackState == Player.STATE_IDLE) audioPlayer.prepare()
                        if (kotlin.math.abs(audioPlayer.currentPosition - targetPosition) > 180L) audioPlayer.seekTo(targetPosition)
                        val fadeIn = minOf(if (musicFadeInMs > 0f) (trackPositionMs / musicFadeInMs).coerceIn(0f, 1f) else 1f, if (track.fadeInMs > 0f) (trackPositionMs / track.fadeInMs).coerceIn(0f, 1f) else 1f)
                        val fadeOut = minOf(if (musicFadeOutMs > 0f) ((trackDuration - trackPositionMs) / musicFadeOutMs).coerceIn(0f, 1f) else 1f, if (track.fadeOutMs > 0f) ((trackDuration - trackPositionMs) / track.fadeOutMs).coerceIn(0f, 1f) else 1f)
                        audioPlayer.volume = if (track.muted) 0f else (track.gain * musicGain * minOf(fadeIn, fadeOut)).coerceIn(0f, 1f)
                        if (!audioPlayer.isPlaying) audioPlayer.play()
                    } else {
                        audioPlayer.pause()
                        audioPlayer.volume = 0f
                    }
                }
            }
            kotlinx.coroutines.delay(120)
        }
    }

    val requestMicrophone = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> if (granted) startVoiceRecording() else status = "Permiso de micrófono denegado" }
    val importVideos = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        var skipped = 0
        val imported = uris.mapNotNull { uri ->
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val info = readVideoInfo(context, uri)
            if (info.second > 0L) Triple(uri, info.first, info.second) else { skipped++; null }
        }
        if (imported.isNotEmpty()) checkpointTimeline()
        imported.forEach { (uri, name, duration) -> clips.add(VideoClip(uri, name, duration)) }
        if (imported.isNotEmpty()) {
            selected = clips.lastIndex
            speed = clips[selected].speed
            loadClipAdjustments(clips[selected])
            player.setVideoEffects(buildPreviewEffects(clips[selected]))
            player.setMediaItem(previewMediaItem(clips[selected]))
            player.prepare()
            trimStart = 0f
            trimEnd = 1f
            playheadMs = 0L
            projectPlayheadMs = clips.take(selected).sumOf { clip -> (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong() }
            status = "${imported.size} clip(s) añadidos a la línea de tiempo" + if (skipped > 0) "; $skipped archivo(s) omitido(s)" else ""
        } else if (skipped > 0) status = "No se pudieron leer los archivos seleccionados"
    }


    val importOverlayImage = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            checkpointTimeline()
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            imageOverlayUri = uri
            status = "Imagen añadida como capa superpuesta"
        }
    }
    val importAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        var skipped = 0
        val imported = uris.mapNotNull { uri ->
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            val info = readMediaInfo(context, uri)
            if (info.second > 0L) AudioTrackClip(uri, info.first, info.second) else { skipped++; null }
        }
        if (imported.isNotEmpty()) checkpointTimeline()
        audioTracks.addAll(imported)
        status = if (imported.isEmpty()) "No se pudo leer el audio seleccionado" else "${imported.size} pista(s) añadidas" + if (skipped > 0) "; $skipped archivo(s) omitido(s)" else ""
    }

        val createExport = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("video/mp4")) { uri ->
        exportUri = uri
        val clip = clips.getOrNull(selected)
        if (uri != null && clip != null) {
            exporting = true
            exportProgress = 0
            exportCancelled = false
            status = "Preparando exportación..."
            scope.launch {
                var tempFile: File? = null
                try {
                    val temp = File(context.cacheDir, "pixelbox_export_${System.currentTimeMillis()}.mp4")
                    tempFile = temp
                    val loadedOverlayBitmap = imageOverlayUri?.let { uri -> withContext(Dispatchers.IO) { loadEditorOverlayBitmap(context, uri) } }
                    exportOverlayBitmap = loadedOverlayBitmap
                    val videoItems = clips.mapIndexed { index, video ->
                        val mediaBuilder = MediaItem.Builder().setUri(video.uri)
                        val segmentLength = video.segmentDurationMs
                        val startMs = video.sourceStartMs + (segmentLength * video.trimStart).toLong()
                        val endMs = video.sourceStartMs + (segmentLength * video.trimEnd).toLong()
                        mediaBuilder.setClippingConfiguration(
                            MediaItem.ClippingConfiguration.Builder()
                                .setStartPositionMs(startMs)
                                .setEndPositionMs(endMs.coerceAtLeast(startMs + 1L))
                                .build()
                        )
                        val videoEffects = mutableListOf<androidx.media3.common.Effect>()
                        if (video.fadeInMs > 0f || video.fadeOutMs > 0f) {
                            val clipOutputDurationUs = (video.segmentDurationMs.toFloat() * (video.trimEnd - video.trimStart).coerceAtLeast(0f) / video.speed * 1000f).toLong().coerceAtLeast(1L)
                            videoEffects.add(object : RgbMatrix {
                                override fun getMatrix(presentationTimeUs: Long, useHdr: Boolean): FloatArray {
                                    val timeMs = presentationTimeUs / 1000f
                                    val durationMs = clipOutputDurationUs / 1000f
                                    val fadeIn = if (video.fadeInMs > 0f) (timeMs / video.fadeInMs).coerceIn(0f, 1f) else 1f
                                    val fadeOut = if (video.fadeOutMs > 0f) ((durationMs - timeMs) / video.fadeOutMs).coerceIn(0f, 1f) else 1f
                                    val amount = minOf(fadeIn, fadeOut)
                                    return floatArrayOf(amount, 0f, 0f, 0f, 0f, amount, 0f, 0f, 0f, 0f, amount, 0f, 0f, 0f, 0f, 1f)
                                }
                            })
                        }
                        if (video.rotation != 0 || video.zoom != 1f) videoEffects.add(ScaleAndRotateTransformation.Builder().setRotationDegrees(video.rotation.toFloat()).setScale(video.zoom, video.zoom).build())
                        if (video.cropH > 0f || video.cropV > 0f) videoEffects.add(Crop(-1f + video.cropH, 1f - video.cropH, -1f + video.cropV, 1f - video.cropV))
                        val targetRatio = when (outputRatio) {
                            "16:9" -> 16f / 9f
                            "9:16" -> 9f / 16f
                            "1:1" -> 1f
                            else -> 0f
                        }
                        if (targetRatio > 0f) {
                            val targetWidth = ((outputHeight * targetRatio).toInt() / 2 * 2).coerceAtLeast(2)
                            videoEffects.add(Presentation.createForWidthAndHeight(targetWidth, outputHeight, Presentation.LAYOUT_SCALE_TO_FIT))
                        } else {
                            videoEffects.add(Presentation.createForHeight(outputHeight))
                        }
                        if (video.brightness != 0f) videoEffects.add(Brightness(video.brightness.coerceIn(-1f, 1f)))
                        if (video.contrast != 1f) videoEffects.add(Contrast((video.contrast - 1f).coerceIn(-1f, 1f)))
                        if (video.saturation != 1f) {
                            videoEffects.add(HslAdjustment.Builder().adjustSaturation(((video.saturation - 1f) * 100f).coerceIn(-100f, 100f)).build())
                        }
                        val overlays = mutableListOf<TextureOverlay>()
                        if (overlayText.isNotBlank()) overlays.add(AnimatedTextCanvasOverlay(overlayText, overlayColor, textSize, textAlpha, textPositionX, textPositionY, textBackground, textBold, textItalic, textAlignment, textFontFamily, textRotation, overlayKeyframes, video.speed, (video.segmentDurationMs * video.trimStart).toLong()))
                        if (maskEnabled && (maskKeyframes.isNotEmpty() || maskPoints.size >= 2)) overlays.add(AnimatedMaskMatteOverlay(maskKeyframes.ifEmpty { listOf(MaskKeyframe(0L, resampleMaskPoints(maskPoints))) }, video.speed, maskOpacity, (video.segmentDurationMs * video.trimStart).toLong()))
                        loadedOverlayBitmap?.let { bitmap -> overlays.add(AnimatedBitmapOverlay(bitmap, imageOverlayScale, imageOverlayAlpha, imageOverlayX, imageOverlayY, imageOverlayRotation, overlayKeyframes, video.speed, (video.segmentDurationMs * video.trimStart).toLong())) }
                        if (overlays.isNotEmpty()) videoEffects.add(OverlayEffect(overlays))
                        val originalGain = GainProcessor(object : GainProcessor.GainProvider {
                            override fun getGainFactorAtSamplePosition(samplePosition: Long, sampleRate: Int): Float {
                                if (video.audioMuted) return 0f
                                // GainProcessor receives the source-stream position, not the trimmed clip's local time.
                                val timeMs = (samplePosition * 1000f / sampleRate - startMs).coerceAtLeast(0f) / video.speed
                                val durationMs = (video.segmentDurationMs.toFloat() * (video.trimEnd - video.trimStart).coerceAtLeast(0f) / video.speed)
                                val fadeIn = if (video.audioFadeInMs > 0f) (timeMs / video.audioFadeInMs).coerceIn(0f, 1f) else 1f
                                val fadeOut = if (video.audioFadeOutMs > 0f) ((durationMs - timeMs) / video.audioFadeOutMs).coerceIn(0f, 1f) else 1f
                                return (originalAudioGain * video.audioGain * minOf(fadeIn, fadeOut)).coerceIn(0f, 1f)
                            }
                            override fun isUnityUntil(samplePosition: Long, sampleRate: Int): Long {
                                if (video.audioMuted || originalAudioGain * video.audioGain < 0.999f) return C.TIME_UNSET
                                val durationMs = video.segmentDurationMs.toFloat() * (video.trimEnd - video.trimStart).coerceAtLeast(0f) / video.speed
                                val fadeOutStartMs = if (video.audioFadeOutMs > 0f) (durationMs - video.audioFadeOutMs).coerceAtLeast(0f) else Float.POSITIVE_INFINITY
                                return if (fadeOutStartMs.isInfinite()) C.TIME_END_OF_SOURCE else ((startMs + fadeOutStartMs * video.speed) * sampleRate / 1000f).toLong().coerceAtLeast(samplePosition + 1L)
                            }
                        })
                        val effects = Effects(listOf(originalGain), videoEffects)
                        val speedProvider = object : SpeedProvider {
                            override fun getSpeed(timeUs: Long): Float = video.speed
                            override fun getNextSpeedChangeTimeUs(timeUs: Long): Long = C.TIME_UNSET
                        }
                        EditedMediaItem.Builder(mediaBuilder.build()).setEffects(effects).setSpeed(speedProvider).build()
                    }
                    val sequences = mutableListOf(EditedMediaItemSequence.withAudioAndVideoFrom(videoItems))
                    val projectDurationMs = clips.sumOf { video -> (video.segmentDurationMs.toFloat() * (video.trimEnd - video.trimStart).coerceAtLeast(0f) / video.speed).toLong() }
                    audioTracks.forEach { audio ->
                        if (audio.timelineStartMs >= projectDurationMs) return@forEach
                        val audioDurationMs = minOf((audio.trimEndMs - audio.trimStartMs).coerceAtLeast(1L), (projectDurationMs - audio.timelineStartMs).coerceAtLeast(1L)).toFloat()
                        val gain = GainProcessor(object : GainProcessor.GainProvider {
                            override fun getGainFactorAtSamplePosition(samplePosition: Long, sampleRate: Int): Float {
                                // Convert the absolute source position back to this track's trimmed local time.
                                val timeMs = (samplePosition * 1000f / sampleRate - audio.trimStartMs).coerceAtLeast(0f)
                                val durationMs = audioDurationMs
                                val fadeIn = minOf(if (musicFadeInMs > 0f) (timeMs / musicFadeInMs).coerceIn(0f, 1f) else 1f, if (audio.fadeInMs > 0f) (timeMs / audio.fadeInMs).coerceIn(0f, 1f) else 1f)
                                val fadeOut = minOf(if (musicFadeOutMs > 0f) ((durationMs - timeMs) / musicFadeOutMs).coerceIn(0f, 1f) else 1f, if (audio.fadeOutMs > 0f) ((durationMs - timeMs) / audio.fadeOutMs).coerceIn(0f, 1f) else 1f)
                                return (if (audio.muted) 0f else audio.gain * musicGain * minOf(fadeIn, fadeOut)).coerceIn(0f, 1f)
                            }
                            override fun isUnityUntil(samplePosition: Long, sampleRate: Int): Long {
                                if (audio.muted || audio.gain * musicGain < 0.999f) return C.TIME_UNSET
                                val durationMs = audioDurationMs
                                val globalFadeStart = if (musicFadeOutMs > 0f) (durationMs - musicFadeOutMs).coerceAtLeast(0f) else Float.POSITIVE_INFINITY
                                val trackFadeStart = if (audio.fadeOutMs > 0f) (durationMs - audio.fadeOutMs).coerceAtLeast(0f) else Float.POSITIVE_INFINITY
                                val fadeOutStartMs = minOf(globalFadeStart, trackFadeStart)
                                return if (fadeOutStartMs.isInfinite()) C.TIME_END_OF_SOURCE else ((audio.trimStartMs + fadeOutStartMs) * sampleRate / 1000f).toLong().coerceAtLeast(samplePosition + 1L)
                            }
                        })
                        val audioItem = MediaItem.Builder().setUri(audio.uri).setClippingConfiguration(
                            MediaItem.ClippingConfiguration.Builder()
                                .setStartPositionMs(audio.trimStartMs.coerceAtLeast(0L))
                                .setEndPositionMs(minOf(audio.trimEndMs, audio.trimStartMs + audioDurationMs.toLong()).coerceIn(audio.trimStartMs + 1L, audio.durationMs.coerceAtLeast(audio.trimStartMs + 1L)))
                                .build()
                        ).build()
                        val background = EditedMediaItem.Builder(audioItem)
                            .setEffects(Effects(listOf(gain), emptyList()))
                            .build()
                        val audioSequence = EditedMediaItemSequence.Builder(setOf(C.TRACK_TYPE_AUDIO))
                            .addGap(audio.timelineStartMs * 1000L)
                            .addItem(background)
                            .build()
                        sequences.add(audioSequence)
                    }
                    val composition = Composition.Builder(sequences).build()
                    val transformer = Transformer.Builder(context).build()
                    activeTransformer = transformer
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
                    while (!done.isCompleted) {
                        val progressHolder = ProgressHolder()
                        if (transformer.getProgress(progressHolder) == Transformer.PROGRESS_STATE_AVAILABLE) {
                            exportProgress = progressHolder.progress.coerceIn(0, 100)
                        }
                        kotlinx.coroutines.delay(250)
                    }
                    done.await()
                    exportProgress = 100
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { output -> temp.inputStream().use { it.copyTo(output) } }
                            ?: error("No se pudo escribir el archivo de destino")
                        temp.delete()
                    }
                    status = "Vídeo exportado correctamente"
                } catch (e: Exception) {
                    status = if (exportCancelled) "Exportación cancelada" else "Error al exportar: ${e.message ?: "formato no compatible"}"
                } finally {
                    tempFile?.let { runCatching { it.delete() } }
                    activeTransformer = null
                    exportOverlayBitmap?.let { bitmap -> if (!bitmap.isRecycled) bitmap.recycle() }
                    exportOverlayBitmap = null
                    exporting = false
                    exportCancelled = false
                }
            }
        }
    }

    var undoHistory by remember { mutableStateOf<List<EditorSnapshot>>(emptyList()) }
    var redoHistory by remember { mutableStateOf<List<EditorSnapshot>>(emptyList()) }
    var clipEditActive by remember { mutableStateOf(false) }

    fun beginClipEdit() { if (!clipEditActive) { checkpointTimeline(); clipEditActive = true } }
    fun finishClipEdit() { clipEditActive = false }
    fun restoreTimeline(snapshot: EditorSnapshot) {
        clipEditActive = false
        clips.clear()
        clips.addAll(snapshot.clips)
        audioTracks.clear()
        audioTracks.addAll(snapshot.audioTracks)
        maskPoints = snapshot.maskPoints
        maskKeyframes = snapshot.maskKeyframes
        overlayKeyframes = snapshot.overlayKeyframes
        maskEnabled = snapshot.maskEnabled
        maskShape = snapshot.maskShape
        maskOpacity = snapshot.maskOpacity
        overlayText = snapshot.overlayText
        overlayColor = snapshot.overlayColor
        textSize = snapshot.textSize
        textAlpha = snapshot.textAlpha
        textPositionX = snapshot.textPositionX
        textPositionY = snapshot.textPositionY
        textBold = snapshot.textBold
        textItalic = snapshot.textItalic
        textBackground = snapshot.textBackground
        textAlignment = snapshot.textAlignment
        textFontFamily = snapshot.textFontFamily
        textRotation = snapshot.textRotation
        imageOverlayUri = snapshot.imageOverlayUri
        imageOverlayScale = snapshot.imageOverlayScale
        imageOverlayAlpha = snapshot.imageOverlayAlpha
        imageOverlayX = snapshot.imageOverlayX
        imageOverlayY = snapshot.imageOverlayY
        imageOverlayRotation = snapshot.imageOverlayRotation
        outputRatio = snapshot.outputRatio
        outputHeight = snapshot.outputHeight
        musicGain = snapshot.musicGain
        musicFadeInMs = snapshot.musicFadeInMs
        musicFadeOutMs = snapshot.musicFadeOutMs
        originalAudioGain = snapshot.originalAudioGain
        if (clips.isNotEmpty()) seekProjectTimeline(snapshot.projectPlayheadMs)
        else { player.stop(); playheadMs = 0L; projectPlayheadMs = 0L }
    }
    fun undoTimeline() {
        if (undoHistory.isNotEmpty()) {
            redoHistory = redoHistory + captureEditorSnapshot()
            val previous = undoHistory.last()
            undoHistory = undoHistory.dropLast(1)
            restoreTimeline(previous)
            status = "Cambio deshecho"
        }
    }
    fun redoTimeline() {
        if (redoHistory.isNotEmpty()) {
            undoHistory = (undoHistory + captureEditorSnapshot()).takeLast(40)
            val next = redoHistory.last()
            redoHistory = redoHistory.dropLast(1)
            restoreTimeline(next)
            status = "Cambio restaurado"
        }
    }
    var draftStatus by remember { mutableStateOf("Borrador local") }
    fun saveDraft(showStatus: Boolean = true) {
        runCatching {
            val root = JSONObject()
            root.put("schemaVersion", 2)
            root.put("projectName", projectName)
            root.put("overlayText", overlayText)
            root.put("imageOverlayUri", imageOverlayUri?.toString() ?: "")
            root.put("imageOverlayScale", imageOverlayScale.toDouble())
            root.put("imageOverlayAlpha", imageOverlayAlpha.toDouble())
            root.put("imageOverlayX", imageOverlayX.toDouble())
            root.put("imageOverlayY", imageOverlayY.toDouble())
            root.put("imageOverlayRotation", imageOverlayRotation.toDouble())
            root.put("textSize", textSize.toDouble())
            root.put("overlayColor", overlayColor)
            root.put("textAlpha", textAlpha.toDouble())
            root.put("textPositionX", textPositionX.toDouble())
            root.put("textPositionY", textPositionY.toDouble())
            root.put("textRotation", textRotation.toDouble())
            root.put("textBackground", textBackground)
            root.put("textBold", textBold)
            root.put("textItalic", textItalic)
            root.put("textAlignment", textAlignment)
            root.put("textFontFamily", textFontFamily)
            root.put("musicGain", musicGain.toDouble())
            root.put("originalAudioGain", originalAudioGain.toDouble())
            root.put("musicFadeInMs", musicFadeInMs.toDouble())
            root.put("musicFadeOutMs", musicFadeOutMs.toDouble())
            root.put("selected", selected)
            root.put("projectPlayheadMs", projectPlayheadMs)
            root.put("trimStart", trimStart.toDouble())
            root.put("trimEnd", trimEnd.toDouble())
            root.put("brightness", brightness.toDouble())
            root.put("contrast", contrast.toDouble())
            root.put("saturation", saturation.toDouble())
            root.put("outputHeight", outputHeight)
            root.put("outputRatio", outputRatio)
            root.put("rotationDegrees", rotationDegrees)
            root.put("cropHorizontal", cropHorizontal.toDouble())
            root.put("cropVertical", cropVertical.toDouble())
            root.put("zoom", zoom.toDouble())
            root.put("videoFadeInMs", videoFadeInMs.toDouble())
            root.put("videoFadeOutMs", videoFadeOutMs.toDouble())
            root.put("speed", speed.toDouble())
            val keyframesJson = JSONArray()
            maskKeyframes.forEach { key ->
                val pointArray = JSONArray()
                key.points.forEach { point -> pointArray.put(JSONArray().put(point.x.toDouble()).put(point.y.toDouble())) }
                keyframesJson.put(JSONObject().put("timeMs", key.timeMs).put("points", pointArray))
            }
            root.put("maskKeyframes", keyframesJson)
            val overlayKeysJson = JSONArray()
            overlayKeyframes.forEach { key ->
                overlayKeysJson.put(JSONObject().put("timeMs", key.timeMs).put("textX", key.textX.toDouble()).put("textY", key.textY.toDouble()).put("textSize", key.textSize.toDouble()).put("textAlpha", key.textAlpha.toDouble()).put("imageX", key.imageX.toDouble()).put("imageY", key.imageY.toDouble()).put("imageScale", key.imageScale.toDouble()).put("imageAlpha", key.imageAlpha.toDouble()).put("textRotation", key.textRotation.toDouble()).put("imageRotation", key.imageRotation.toDouble()))
            }
            root.put("overlayKeyframes", overlayKeysJson)
            root.put("maskEnabled", maskEnabled)
            root.put("maskShape", maskShape)
            root.put("maskOpacity", maskOpacity.toDouble())
            val currentMask = JSONArray()
            maskPoints.forEach { point -> currentMask.put(JSONArray().put(point.x.toDouble()).put(point.y.toDouble())) }
            root.put("maskPoints", currentMask)
            root.put("savedAt", System.currentTimeMillis())
            val items = JSONArray()
            clips.forEach { clip ->
                items.put(JSONObject().put("uri", clip.uri.toString()).put("name", clip.name).put("durationMs", clip.durationMs).put("speed", clip.speed.toDouble()).put("sourceStartMs", clip.sourceStartMs).put("sourceEndMs", clip.sourceEndMs).put("audioGain", clip.audioGain.toDouble()).put("audioMuted", clip.audioMuted).put("brightness", clip.brightness.toDouble()).put("contrast", clip.contrast.toDouble()).put("saturation", clip.saturation.toDouble()).put("rotation", clip.rotation).put("cropH", clip.cropH.toDouble()).put("cropV", clip.cropV.toDouble()).put("zoom", clip.zoom.toDouble()).put("fadeInMs", clip.fadeInMs.toDouble()).put("fadeOutMs", clip.fadeOutMs.toDouble()).put("trimStart", clip.trimStart.toDouble()).put("trimEnd", clip.trimEnd.toDouble()).put("audioFadeInMs", clip.audioFadeInMs.toDouble()).put("audioFadeOutMs", clip.audioFadeOutMs.toDouble()))
            }
            root.put("clips", items)
            val audioItems = JSONArray()
            audioTracks.forEach { audio -> audioItems.put(JSONObject().put("uri", audio.uri.toString()).put("name", audio.name).put("durationMs", audio.durationMs).put("gain", audio.gain.toDouble()).put("muted", audio.muted).put("trimStartMs", audio.trimStartMs).put("trimEndMs", audio.trimEndMs).put("fadeInMs", audio.fadeInMs.toDouble()).put("fadeOutMs", audio.fadeOutMs.toDouble()).put("timelineStartMs", audio.timelineStartMs)) }
            root.put("audioTracks", audioItems)
            File(context.filesDir, "pixelbox_video_project.json").writeText(root.toString())
            draftStatus = "Borrador guardado en el dispositivo"
            if (showStatus) status = draftStatus
        }.onFailure { if (showStatus) status = "No se pudo guardar el borrador: ${it.message}" }
    }
    DisposableEffect(lifecycleOwner, isVoiceRecording) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                finishClipEdit()
                if (isVoiceRecording) stopVoiceRecording()
                if (!importingProject) saveDraft(showStatus = false)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(10000)
            if (!importingProject) saveDraft(showStatus = false)
        }
    }
    val exportProjectBackup = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            saveDraft(showStatus = false)
            scope.launch {
                runCatching {
                    withContext(Dispatchers.IO) {
                        val saved = File(context.filesDir, "pixelbox_video_project.json")
                        context.contentResolver.openOutputStream(uri)?.use { output -> saved.inputStream().use { it.copyTo(output) } } ?: error("No se pudo crear la copia")
                    }
                    status = "Copia del proyecto exportada"
                }.onFailure { status = "No se pudo crear la copia del proyecto" }
            }
        }
    }

    val importProjectBackup = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            if (isVoiceRecording) stopVoiceRecording()
            importingProject = true
            scope.launch {
                runCatching {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("No se pudo leer la copia")
                    }
                    val parsed = JSONObject(json)
                    val schemaVersion = parsed.optInt("schemaVersion", 1)
                    require(schemaVersion in 1..2) { "Versión de copia no compatible" }
                    require(parsed.has("clips") || parsed.has("audioTracks")) { "El archivo no parece una copia de Pixelbox Studio" }
                    withContext(Dispatchers.IO) { File(context.filesDir, "pixelbox_video_project.json").writeText(json) }
                    player.stop()
                    player.clearMediaItems()
                    clips.clear()
                    audioTracks.clear()
                    undoHistory = emptyList()
                    redoHistory = emptyList()
                    clipEditActive = false
                    maskPoints = emptyList()
                    maskKeyframes = emptyList()
                    overlayKeyframes = emptyList()
                    selected = 0
                    restoreTrigger += 1
                    status = "Copia importada; recuperando el proyecto..."
                }.onFailure {
                    importingProject = false
                    status = "No se pudo importar la copia: ${it.message}"
                }
            }
        }
    }

    LaunchedEffect(restoreTrigger) {
        if (clips.isEmpty()) {
            runCatching {
                val file = File(context.filesDir, "pixelbox_video_project.json")
                if (file.exists()) {
                    val root = JSONObject(file.readText())
                    val savedClips = root.optJSONArray("clips") ?: JSONArray()
                    val restored = mutableListOf<VideoClip>()
                    for (i in 0 until savedClips.length()) {
                        val item = savedClips.getJSONObject(i)
                        val uri = Uri.parse(item.getString("uri"))
                        require(uri.scheme == "content" || uri.scheme == "file") { "La copia contiene una dirección multimedia no local" }
                        val duration = item.optLong("durationMs", 1L).coerceAtLeast(1L)
                        val sourceStart = item.optLong("sourceStartMs", 0L).coerceIn(0L, duration - 1L)
                        val sourceEnd = item.optLong("sourceEndMs", duration).coerceIn(sourceStart + 1L, duration)
                        val savedTrimStart = item.optDouble("trimStart", 0.0).toFloat().coerceIn(0f, 0.99f)
                        val savedTrimEnd = item.optDouble("trimEnd", 1.0).toFloat().coerceIn(savedTrimStart + 0.01f, 1f)
                        restored.add(VideoClip(
                            uri = uri, name = item.optString("name", "Clip"), durationMs = duration,
                            speed = item.optDouble("speed", 1.0).toFloat().coerceIn(.25f, 3f),
                            sourceStartMs = sourceStart, sourceEndMs = sourceEnd,
                            audioGain = item.optDouble("audioGain", 1.0).toFloat().coerceIn(0f, 1f), audioMuted = item.optBoolean("audioMuted", false),
                            brightness = item.optDouble("brightness", 0.0).toFloat().coerceIn(-1f, 1f), contrast = item.optDouble("contrast", 1.0).toFloat().coerceIn(0f, 2f),
                            saturation = item.optDouble("saturation", 1.0).toFloat().coerceIn(0f, 2f), rotation = item.optInt("rotation", 0),
                            cropH = item.optDouble("cropH", 0.0).toFloat().coerceIn(0f, 0.8f), cropV = item.optDouble("cropV", 0.0).toFloat().coerceIn(0f, 0.8f),
                            zoom = item.optDouble("zoom", 1.0).toFloat().coerceIn(1f, 2.5f),
                            fadeInMs = item.optDouble("fadeInMs", 0.0).toFloat().coerceIn(0f, 5000f), fadeOutMs = item.optDouble("fadeOutMs", 0.0).toFloat().coerceIn(0f, 5000f),
                            trimStart = savedTrimStart, trimEnd = savedTrimEnd,
                            audioFadeInMs = item.optDouble("audioFadeInMs", 0.0).toFloat().coerceIn(0f, 5000f), audioFadeOutMs = item.optDouble("audioFadeOutMs", 0.0).toFloat().coerceIn(0f, 5000f)
                        ))
                    }
                    clips.addAll(restored)
                    val savedAudio = root.optJSONArray("audioTracks") ?: JSONArray()
                    for (i in 0 until savedAudio.length()) {
                        val item = savedAudio.getJSONObject(i)
                        val audioUri = Uri.parse(item.getString("uri"))
                        require(audioUri.scheme == "content" || audioUri.scheme == "file") { "La copia contiene una dirección de audio no local" }
                        val duration = item.optLong("durationMs", 1L).coerceAtLeast(1L)
                        val trimStart = item.optLong("trimStartMs", 0L).coerceIn(0L, duration - 1L)
                        val trimEnd = item.optLong("trimEndMs", duration).coerceIn(trimStart + 1L, duration)
                        audioTracks.add(AudioTrackClip(
                            audioUri, item.optString("name", "Audio"), duration,
                            item.optDouble("gain", 0.8).toFloat().coerceIn(0f, 1f), item.optBoolean("muted", false),
                            trimStart, trimEnd, item.optDouble("fadeInMs", 0.0).toFloat().coerceIn(0f, 10000f),
                            item.optDouble("fadeOutMs", 0.0).toFloat().coerceIn(0f, 10000f), item.optLong("timelineStartMs", 0L).coerceIn(0L, 3600000L)
                        ))
                    }
                    projectName = root.optString("projectName", "Mi proyecto")
                    overlayText = root.optString("overlayText", "Tu texto")
                    imageOverlayUri = root.optString("imageOverlayUri", "").takeIf { it.isNotBlank() }?.let { value -> Uri.parse(value).takeIf { it.scheme == "content" || it.scheme == "file" } }
                    imageOverlayScale = root.optDouble("imageOverlayScale", 0.35).toFloat().coerceIn(0.1f, 1f)
                    imageOverlayAlpha = root.optDouble("imageOverlayAlpha", 1.0).toFloat().coerceIn(0f, 1f)
                    imageOverlayX = root.optDouble("imageOverlayX", 0.75).toFloat().coerceIn(-1f, 1f)
                    imageOverlayY = root.optDouble("imageOverlayY", 0.75).toFloat().coerceIn(-1f, 1f)
                    imageOverlayRotation = root.optDouble("imageOverlayRotation", 0.0).toFloat().coerceIn(-180f, 180f)
                    textSize = root.optDouble("textSize", 28.0).toFloat().coerceIn(12f, 72f)
                    overlayColor = root.optInt("overlayColor", android.graphics.Color.WHITE)
                    textAlpha = root.optDouble("textAlpha", 1.0).toFloat().coerceIn(0f, 1f)
                    textPositionX = root.optDouble("textPositionX", 0.0).toFloat().coerceIn(-1f, 1f)
                    textPositionY = root.optDouble("textPositionY", -0.75).toFloat().coerceIn(-1f, 1f)
                    textRotation = root.optDouble("textRotation", 0.0).toFloat().coerceIn(-180f, 180f)
                    textBackground = root.optBoolean("textBackground", false)
                    textBold = root.optBoolean("textBold", false)
                    textItalic = root.optBoolean("textItalic", false)
                    textAlignment = root.optString("textAlignment", "Centro").takeIf { it == "Izquierda" || it == "Centro" || it == "Derecha" } ?: "Centro"
                    textFontFamily = root.optString("textFontFamily", "sans-serif").takeIf { it in listOf("sans-serif", "serif", "monospace", "cursive") } ?: "sans-serif"
                    musicGain = root.optDouble("musicGain", 0.8).toFloat().coerceIn(0f, 1f)
                    originalAudioGain = root.optDouble("originalAudioGain", 1.0).toFloat().coerceIn(0f, 1f)
                    musicFadeInMs = root.optDouble("musicFadeInMs", 0.0).toFloat().coerceIn(0f, 10000f)
                    musicFadeOutMs = root.optDouble("musicFadeOutMs", 0.0).toFloat().coerceIn(0f, 10000f)
                    selected = root.optInt("selected", 0).coerceIn(0, (clips.size - 1).coerceAtLeast(0))
                    trimStart = root.optDouble("trimStart", 0.0).toFloat().coerceIn(0f, 0.99f)
                    trimEnd = root.optDouble("trimEnd", 1.0).toFloat().coerceIn(trimStart + 0.01f, 1f)
                    brightness = root.optDouble("brightness", 0.0).toFloat().coerceIn(-1f, 1f)
                    contrast = root.optDouble("contrast", 1.0).toFloat().coerceIn(0f, 2f)
                    saturation = root.optDouble("saturation", 1.0).toFloat().coerceIn(0f, 2f)
                    outputHeight = root.optInt("outputHeight", 720).coerceIn(480, 1080)
                    outputRatio = root.optString("outputRatio", "Original").takeIf { it == "Original" || it == "16:9" || it == "9:16" || it == "1:1" } ?: "Original"
                    rotationDegrees = root.optInt("rotationDegrees", 0).let { if (it == 0 || it == 90 || it == 180 || it == 270) it else 0 }
                    cropHorizontal = root.optDouble("cropHorizontal", 0.0).toFloat().coerceIn(0f, 0.8f)
                    cropVertical = root.optDouble("cropVertical", 0.0).toFloat().coerceIn(0f, 0.8f)
                    zoom = root.optDouble("zoom", 1.0).toFloat().coerceIn(1f, 2.5f)
                    videoFadeInMs = root.optDouble("videoFadeInMs", 0.0).toFloat().coerceIn(0f, 5000f)
                    videoFadeOutMs = root.optDouble("videoFadeOutMs", 0.0).toFloat().coerceIn(0f, 5000f)
                    speed = root.optDouble("speed", 1.0).toFloat().coerceIn(0.25f, 3f)
                    maskEnabled = root.optBoolean("maskEnabled", true)
                    maskShape = root.optString("maskShape", "Libre").takeIf { it == "Libre" || it == "Rectángulo" || it == "Elipse" } ?: "Libre"
                    maskOpacity = root.optDouble("maskOpacity", 0.25).toFloat().coerceIn(0f, 1f)
                    val savedPoints = root.optJSONArray("maskPoints") ?: JSONArray()
                    for (j in 0 until savedPoints.length()) { val p = savedPoints.getJSONArray(j); maskPoints = maskPoints + Offset(p.optDouble(0).toFloat().coerceIn(0f, 1f), p.optDouble(1).toFloat().coerceIn(0f, 1f)) }
                    val savedKeys = root.optJSONArray("maskKeyframes") ?: JSONArray()
                    val savedOverlayKeys = root.optJSONArray("overlayKeyframes") ?: JSONArray()
                    for (i in 0 until savedOverlayKeys.length()) {
                        val key = savedOverlayKeys.getJSONObject(i)
                        overlayKeyframes = overlayKeyframes + OverlayKeyframe(key.optLong("timeMs", 0L), key.optDouble("textX", 0.0).toFloat(), key.optDouble("textY", -0.75).toFloat(), key.optDouble("textSize", 28.0).toFloat(), key.optDouble("textAlpha", 1.0).toFloat(), key.optDouble("imageX", 0.75).toFloat(), key.optDouble("imageY", 0.75).toFloat(), key.optDouble("imageScale", 0.35).toFloat(), key.optDouble("imageAlpha", 1.0).toFloat(), key.optDouble("textRotation", 0.0).toFloat(), key.optDouble("imageRotation", 0.0).toFloat())
                    }
                    for (i in 0 until savedKeys.length()) {
                        val key = savedKeys.getJSONObject(i)
                        val pointArray = key.optJSONArray("points") ?: JSONArray()
                        val points = mutableListOf<Offset>()
                        for (j in 0 until pointArray.length()) { val p = pointArray.getJSONArray(j); points.add(Offset(p.optDouble(0).toFloat().coerceIn(0f, 1f), p.optDouble(1).toFloat().coerceIn(0f, 1f))) }
                        maskKeyframes.add(MaskKeyframe(key.optLong("timeMs", 0L), resampleMaskPoints(points)))
                    }
                    if (clips.isNotEmpty()) {
                        selected = selected.coerceIn(0, clips.lastIndex)
                        val defaultProjectPosition = clips.take(selected).sumOf { clip -> (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong() }
                        seekProjectTimeline(root.optLong("projectPlayheadMs", defaultProjectPosition))
                        status = "Borrador recuperado"
                    }
                }
            }.onFailure { status = "No se pudo recuperar el borrador anterior" }
            importingProject = false
        }
    }

    LaunchedEffect(playheadMs, overlayKeyframes) {
        val key = interpolateOverlayKeyframe(playheadMs, overlayKeyframes)
        if (key != null) {
            textPositionX = key.textX; textPositionY = key.textY; textSize = key.textSize; textAlpha = key.textAlpha
            imageOverlayX = key.imageX; imageOverlayY = key.imageY; imageOverlayScale = key.imageScale; imageOverlayAlpha = key.imageAlpha; textRotation = key.textRotation; imageOverlayRotation = key.imageRotation
        }
    }

    LaunchedEffect(playheadMs, maskKeyframes) {
        val interpolatedMask = interpolateMaskKeyframe(playheadMs, maskKeyframes)
        if (interpolatedMask.isNotEmpty()) maskPoints = interpolatedMask
    }

    val current = clips.getOrNull(selected)
    LaunchedEffect(current?.brightness, current?.contrast, current?.saturation, current?.rotation, current?.cropH, current?.cropV, current?.zoom) {
        current?.let { player.setVideoEffects(buildPreviewEffects(it)) }
    }
    LaunchedEffect(current?.audioGain, current?.audioMuted, originalAudioGain) {
        player.volume = if (current?.audioMuted == true) 0f else (current?.audioGain ?: 1f) * originalAudioGain
    }

    val bg = Color(0xFF17191D)
    val panel = Color(0xFF24272D)
    val accent = Color(0xFFE5B7AD)

    if (confirmBackupImport) {
        AlertDialog(
            onDismissRequest = { confirmBackupImport = false },
            title = { Text("Reemplazar proyecto") },
            text = { Text("Importar una copia reemplazará el proyecto que está abierto. La copia no contiene los vídeos ni el audio originales.") },
            confirmButton = {
                TextButton(onClick = { confirmBackupImport = false; importProjectBackup.launch(arrayOf("application/json")) }) { Text("Continuar") }
            },
            dismissButton = { TextButton(onClick = { confirmBackupImport = false }) { Text("Cancelar") } }
        )
    }
    Column(Modifier.fillMaxSize().background(bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { finishClipEdit(); if (isVoiceRecording) stopVoiceRecording(); if (!importingProject) saveDraft(showStatus = false); onBack() }, enabled = !importingProject && !exporting) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Color.White) }
            Column(Modifier.weight(1f)) {
                Text("Pixelbox Studio", color = Color.White, fontSize = 17.sp)
                Text("Las copias guardan la edición, no los archivos multimedia.", color = Color.LightGray, fontSize = 8.sp)
                OutlinedTextField(value = projectName, onValueChange = { projectName = it.take(48) }, modifier = Modifier.width(160.dp), singleLine = true, textStyle = androidx.compose.ui.text.TextStyle(color = Color.LightGray, fontSize = 11.sp), placeholder = { Text("Nombre del proyecto", fontSize = 10.sp) })
            }
            TextButton(onClick = { saveDraft() }, enabled = !importingProject && !isVoiceRecording) { Text("Guardar", color = accent) }
            TextButton(onClick = { confirmBackupImport = true }, enabled = !exporting && !importingProject) { Text("Abrir copia", color = Color.LightGray) }
            TextButton(onClick = { exportProjectBackup.launch("Pixelbox_proyecto.json") }, enabled = !exporting && !importingProject && !isVoiceRecording) { Text("Copia", color = Color.LightGray) }
            if (exporting) TextButton(onClick = { exportCancelled = true; activeTransformer?.cancel(); status = "Cancelando exportación..." }) { Text("Cancelar", color = Color(0xFFFFA69D)) }
            TextButton(onClick = { if (current != null && !exporting && !isVoiceRecording) createExport.launch("Pixelbox_video.mp4") }, enabled = current != null && !exporting && !importingProject && !isVoiceRecording) {
                Icon(Icons.Filled.Save, null, tint = accent)
                Text(" Exportar", color = accent)
            }
        }
        BoxWithConstraints(Modifier.fillMaxWidth().weight(0.42f).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
            val previewAspectRatio = when (outputRatio) { "16:9" -> 16f / 9f; "9:16" -> 9f / 16f; "1:1" -> 1f; else -> 16f / 9f }
            val previewWidth = minOf(maxWidth, maxHeight * previewAspectRatio)
            val previewHeight = previewWidth / previewAspectRatio
            Box(Modifier.width(previewWidth).height(previewHeight).background(Color.Black, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            if (current == null) {
                Text("Tu vídeo aparecerá aquí", color = Color.Gray)
            } else {
                Box(Modifier.fillMaxSize()) {
                    AndroidViewPlayer(player, Modifier.fillMaxSize())
                    if (maskEnabled && (maskPoints.size >= 2 || tool == "Máscara")) {
                        AnimatedMaskCanvas(maskPoints, maskOpacity, Modifier.fillMaxSize(), interactive = tool == "Máscara") { point, isStart ->
                            if (isStart) checkpointTimeline(); maskPoints = if (isStart || maskShape == "Libre" && maskPoints.isEmpty()) listOf(point) else if (maskShape == "Libre") maskPoints + point else buildMaskShape(maskShape, maskPoints.firstOrNull() ?: point, point)
                        }
                    }
                    if (overlayText.isNotBlank()) {
                        Text(
                            text = overlayText,
                            color = Color(overlayColor),
                            fontSize = (textSize * 0.45f).sp,
                            fontWeight = if (textBold) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal,
                            fontStyle = if (textItalic) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal,
                            fontFamily = when (textFontFamily) { "serif" -> androidx.compose.ui.text.font.FontFamily.Serif; "monospace" -> androidx.compose.ui.text.font.FontFamily.Monospace; "cursive" -> androidx.compose.ui.text.font.FontFamily.Cursive; else -> androidx.compose.ui.text.font.FontFamily.SansSerif },
                            textAlign = when (textAlignment) { "Izquierda" -> androidx.compose.ui.text.style.TextAlign.Start; "Derecha" -> androidx.compose.ui.text.style.TextAlign.End; else -> androidx.compose.ui.text.style.TextAlign.Center },
                            modifier = Modifier.align(Alignment.Center).offset(x = (textPositionX * 35f).dp, y = (-textPositionY * 35f).dp).graphicsLayer(rotationZ = textRotation).background(if (textBackground) Color(0xBB000000) else Color.Transparent, RoundedCornerShape(5.dp)).padding(horizontal = 5.dp, vertical = 2.dp).alpha(textAlpha)
                        )
                    }
                    imageOverlayUri?.let { uri ->
                        VideoImageOverlayPreview(uri, Modifier.align(Alignment.TopEnd).fillMaxWidth(imageOverlayScale.coerceIn(0.1f, 1f)).padding(10.dp).offset(x = (imageOverlayX * 35f).dp, y = (-imageOverlayY * 35f).dp).graphicsLayer(rotationZ = imageOverlayRotation).alpha(imageOverlayAlpha))
                    }
                }
            }
            }
        }
        if (current != null) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp)) {
                val trimMin = current.segmentDurationMs * trimStart
                val trimMax = current.segmentDurationMs * trimEnd
                Slider(
                    value = playheadMs.toFloat().coerceIn(trimMin, trimMax.coerceAtLeast(trimMin + 1f)),
                    onValueChange = { value -> if (player.isPlaying) player.pause(); playing = false; playheadMs = value.toLong(); player.seekTo(playheadMs); projectPlayheadMs = clips.take(selected).sumOf { clip -> (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong() } + ((playheadMs - trimMin.toLong()).coerceAtLeast(0L) / current.speed).toLong() },
                    valueRange = trimMin..trimMax.coerceAtLeast(trimMin + 1f)
                )
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = {
                if (current != null) {
                    if (player.isPlaying) player.pause() else {
                        val trimIn = (current.segmentDurationMs * trimStart).toLong()
                        val trimOut = (current.segmentDurationMs * trimEnd).toLong()
                        if (player.currentPosition < trimIn || player.currentPosition >= trimOut) {
                            player.seekTo(trimIn)
                            playheadMs = trimIn
                        }
                        player.play()
                    }
                    playing = player.isPlaying
                }
            }, enabled = current != null) { Icon(if (player.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, if (player.isPlaying) "Pausar" else "Reproducir", tint = Color.White) }
            Text(if (current == null) "00:00" else formatVideoTime(playheadMs), color = Color.White, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text(if (current == null) "Sin clip" else formatVideoTime(current.segmentDurationMs), color = Color.LightGray, fontSize = 12.sp)
            IconButton(onClick = { importVideos.launch(arrayOf("video/*")) }, enabled = !exporting && !importingProject) { Icon(Icons.Filled.Add, "Añadir vídeo", tint = accent) }
        }
        Column(Modifier.fillMaxWidth().weight(0.58f).background(panel, RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp)).padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Línea de tiempo", color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { importVideos.launch(arrayOf("video/*")) }, enabled = !exporting && !importingProject) { Text("＋ Añadir", color = accent) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Pista principal", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { undoTimeline() }, enabled = undoHistory.isNotEmpty()) { Text("↶ Deshacer", fontSize = 10.sp, color = Color.White) }
                TextButton(onClick = { redoTimeline() }, enabled = redoHistory.isNotEmpty()) { Text("↷ Rehacer", fontSize = 10.sp, color = Color.White) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Zoom de línea de tiempo", color = Color.LightGray, fontSize = 9.sp)
                Slider(value = timelineZoom, onValueChange = { timelineZoom = it }, valueRange = 0.5f..2.5f, modifier = Modifier.weight(1f))
                Text("${(timelineZoom * 100).toInt()}%", color = Color.White, fontSize = 9.sp)
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                clips.forEachIndexed { index, clip ->
                    Surface(
                        color = if (index == selected) accent else Color(0xFF3A3E46),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.width((((clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed / 2500f).coerceIn(76f, 210f)) * timelineZoom).dp).height(55.dp).clickable {
                            selected = index
                            speed = clip.speed
                            loadClipAdjustments(clip)
                            player.setVideoEffects(buildPreviewEffects(clip))
                            player.setMediaItem(previewMediaItem(clip)); player.prepare(); player.setPlaybackSpeed(clip.speed)
                            playheadMs = (clip.segmentDurationMs * clip.trimStart).toLong()
                            player.seekTo(playheadMs)
                            projectPlayheadMs = clips.take(index).sumOf { item -> (item.segmentDurationMs * (item.trimEnd - item.trimStart).coerceAtLeast(0f) / item.speed).toLong() }
                        }
                    ) {
                        Box(Modifier.fillMaxSize()) {
                            Row(Modifier.fillMaxSize()) {
                                val thumbnailSamples = if (android.os.Build.VERSION.SDK_INT >= 27) listOf(0.12f, 0.5f, 0.88f) else listOf(0.5f)
                                thumbnailSamples.forEach { fraction ->
                                    VideoClipThumbnail(clip.uri, clip.sourceStartMs + (clip.segmentDurationMs * (clip.trimStart + (clip.trimEnd - clip.trimStart) * fraction)).toLong(), Modifier.weight(1f).fillMaxHeight())
                                }
                            }
                            Box(Modifier.fillMaxSize().background(Color(0x66000000)))
                            Column(Modifier.fillMaxSize().padding(7.dp), verticalArrangement = Arrangement.SpaceBetween) {
                                Text(clip.name, color = Color.White, fontSize = 10.sp, maxLines = 1)
                                Text(formatVideoTime((clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong()), color = Color.White, fontSize = 9.sp)
                            }
                        }
                    }
            }

            if (current != null) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedButton(onClick = {
                        if (selected > 0) { checkpointTimeline(); val item = clips.removeAt(selected); clips.add(selected - 1, item); selected--; speed = item.speed; loadClipAdjustments(item); player.setVideoEffects(buildPreviewEffects(item)); player.setMediaItem(previewMediaItem(item)); player.prepare(); player.setPlaybackSpeed(item.speed); playheadMs = (item.segmentDurationMs * item.trimStart).toLong(); player.seekTo(playheadMs); updateProjectPlayheadForSelected(); status = "Clip movido hacia la izquierda" }
                    }, enabled = selected > 0, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("← Mover", fontSize = 10.sp) }
                    OutlinedButton(onClick = {
                        if (selected < clips.lastIndex) { checkpointTimeline(); val item = clips.removeAt(selected); clips.add(selected + 1, item); selected++; speed = item.speed; loadClipAdjustments(item); player.setVideoEffects(buildPreviewEffects(item)); player.setMediaItem(previewMediaItem(item)); player.prepare(); player.setPlaybackSpeed(item.speed); playheadMs = (item.segmentDurationMs * item.trimStart).toLong(); player.seekTo(playheadMs); updateProjectPlayheadForSelected(); status = "Clip movido hacia la derecha" }
                    }, enabled = selected < clips.lastIndex, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Mover →", fontSize = 10.sp) }
                    OutlinedButton(onClick = {
                        val cutAt = current.sourceStartMs + player.currentPosition.coerceAtLeast(0L)
                        if (cutAt > current.sourceStartMs + 250L && cutAt < current.sourceEndMs - 250L) {
                            checkpointTimeline()
                            val left = current.copy(name = current.name.take(16) + " A", sourceEndMs = cutAt, trimStart = 0f, trimEnd = 1f)
                            val right = current.copy(name = current.name.take(16) + " B", sourceStartMs = cutAt, trimStart = 0f, trimEnd = 1f)
                            clips[selected] = left
                            clips.add(selected + 1, right)
                            selected++
                            player.setMediaItem(previewMediaItem(right)); player.prepare(); player.setPlaybackSpeed(right.speed)
                            playheadMs = 0L; trimStart = 0f; trimEnd = 1f
                            updateProjectPlayheadForSelected()
                            status = "Clip dividido en dos segmentos"
                        } else status = "Mueve el cabezal al interior del clip para dividirlo"
                    }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Dividir", fontSize = 10.sp) }
                    OutlinedButton(onClick = { checkpointTimeline(); val copy = current.copy(name = current.name.take(18) + " copia"); clips.add(selected + 1, copy); selected++; speed = copy.speed; loadClipAdjustments(copy); player.setVideoEffects(buildPreviewEffects(copy)); player.setMediaItem(previewMediaItem(copy)); player.prepare(); player.setPlaybackSpeed(copy.speed); playheadMs = (copy.segmentDurationMs * copy.trimStart).toLong(); player.seekTo(playheadMs); updateProjectPlayheadForSelected(); status = "Clip duplicado" }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Duplicar", fontSize = 10.sp) }
                    OutlinedButton(onClick = {
                        checkpointTimeline(); clips.removeAt(selected); selected = selected.coerceAtMost(clips.lastIndex).coerceAtLeast(0); val next = clips.getOrNull(selected); if (next != null) { speed = next.speed; loadClipAdjustments(next); player.setVideoEffects(buildPreviewEffects(next)); player.setMediaItem(previewMediaItem(next)); player.prepare(); player.setPlaybackSpeed(next.speed); playheadMs = (next.segmentDurationMs * next.trimStart).toLong(); player.seekTo(playheadMs); updateProjectPlayheadForSelected() } else { player.stop(); playheadMs = 0L; projectPlayheadMs = 0L }; status = "Clip eliminado"
                    }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Eliminar", fontSize = 10.sp, color = Color(0xFFFFA69D)) }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("Recortar clip seleccionado", color = Color.White, fontSize = 12.sp)
            if (current != null) {
                Text("Inicio: ${formatVideoTime((current.segmentDurationMs * trimStart).toLong())}", color = Color.LightGray, fontSize = 10.sp)
                Slider(value = trimStart, onValueChange = { value -> beginClipEdit(); trimStart = value.coerceIn(0f, trimEnd - .01f); updateSelectedClip { clip -> clip.copy(trimStart = trimStart) }; playheadMs = (current.segmentDurationMs * trimStart).toLong(); player.seekTo(playheadMs) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..1f)
                Text("Final: ${formatVideoTime((current.segmentDurationMs * trimEnd).toLong())}", color = Color.LightGray, fontSize = 10.sp)
                Slider(value = trimEnd, onValueChange = { value -> beginClipEdit(); trimEnd = value.coerceIn(trimStart + .01f, 1f); updateSelectedClip { clip -> clip.copy(trimEnd = trimEnd) }; playheadMs = playheadMs.coerceAtMost((current.segmentDurationMs * trimEnd).toLong()); player.seekTo(playheadMs) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..1f)
            }
            if (clips.size > 1) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Transición a negro", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.weight(1f))
                    listOf(0, 250, 500, 750).forEach { duration ->
                        TextButton(onClick = {
                            if (selected < clips.lastIndex) {
                                checkpointTimeline()
                                clips[selected] = clips[selected].copy(fadeOutMs = duration.toFloat())
                                clips[selected + 1] = clips[selected + 1].copy(fadeInMs = duration.toFloat())
                                status = if (duration == 0) "Transición eliminada" else "Fundido a negro de " + duration + " ms aplicado entre clips"
                            }
                        }, enabled = selected < clips.lastIndex, contentPadding = PaddingValues(horizontal = 5.dp)) { Text("${duration}ms", color = accent, fontSize = 9.sp) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                listOf("Editar", "Máscara", "Audio", "Texto", "Filtros", "Velocidad", "Formato").forEach { name ->
                    FilterChip(selected = tool == name, onClick = { tool = name }, label = { Text(name, fontSize = 11.sp) })
                }
            }
            Spacer(Modifier.height(6.dp))
            if (tool == "Editar" && clips.isNotEmpty()) {
                Text("Pista de vídeo · " + clips.size + " segmento(s)", color = Color.LightGray, fontSize = 9.sp)
                Row(Modifier.fillMaxWidth().height(7.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    clips.forEachIndexed { index, clip ->
                        val outputDuration = (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).coerceAtLeast(1f)
                        Box(Modifier.weight(outputDuration).fillMaxHeight().background(if (index == selected) accent else Color(0xFF59616C), RoundedCornerShape(3.dp)))
                    }
                }
                if (audioTracks.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text("Pistas de audio · " + audioTracks.size + " capa(s)", color = Color.LightGray, fontSize = 9.sp)
                    val timelineDurationMs = clips.sumOf { clip -> (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong() }.coerceAtLeast(1L)
                    audioTracks.forEachIndexed { index, audio ->
                        Row(Modifier.fillMaxWidth().height(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("A" + (index + 1), color = Color.LightGray, fontSize = 8.sp, modifier = Modifier.width(18.dp))
                            BoxWithConstraints(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF343940), RoundedCornerShape(3.dp))) {
                                val startFraction = (audio.timelineStartMs.toFloat() / timelineDurationMs).coerceIn(0f, 1f)
                                val lengthFraction = ((audio.trimEndMs - audio.trimStartMs).coerceAtLeast(0L).toFloat() / timelineDurationMs).coerceIn(0f, 1f - startFraction)
                                Box(Modifier.offset(x = maxWidth * startFraction).width(maxWidth * lengthFraction).fillMaxHeight().background(if (audio.muted) Color(0xFF5A4545) else Color(0xFF77A6A0), RoundedCornerShape(3.dp)))
                            }
                        }
                    }
                }
            }
            if (clips.isNotEmpty()) {
                val projectDuration = clips.sumOf { clip -> (clip.segmentDurationMs * (clip.trimEnd - clip.trimStart).coerceAtLeast(0f) / clip.speed).toLong() }.coerceAtLeast(1L)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Proyecto", color = Color.LightGray, fontSize = 9.sp)
                    Spacer(Modifier.weight(1f))
                    Text(formatVideoTime(projectPlayheadMs) + " / " + formatVideoTime(projectDuration), color = Color.White, fontSize = 9.sp)
                }
                Slider(
                    value = projectPlayheadMs.toFloat().coerceIn(0f, projectDuration.toFloat()),
                    onValueChange = { value ->
                        if (!isProjectScrubbing && player.isPlaying) player.pause()
                        playing = false
                        isProjectScrubbing = true
                        projectPlayheadMs = value.toLong()
                    },
                    onValueChangeFinished = { seekProjectTimeline(projectPlayheadMs); isProjectScrubbing = false },
                    valueRange = 0f..projectDuration.toFloat()
                )
            }
            when (tool) {                "Máscara" -> {
                    Text("Máscara personalizada · recorte con fondo negro", color = Color.White, fontSize = 12.sp)
                    Text("Posición: ${formatVideoTime(playheadMs)}", color = Color.LightGray, fontSize = 10.sp)
                    if (current != null) {
                        Slider(
                            value = playheadMs.toFloat().coerceIn(0f, current.segmentDurationMs.toFloat().coerceAtLeast(1f)),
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
                            valueRange = 0f..current.segmentDurationMs.toFloat().coerceAtLeast(1f)
                        )
                    }
                    Text("Forma de máscara", color = Color.LightGray, fontSize = 10.sp)
                    Text("Opacidad del contorno: ${(maskOpacity * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = maskOpacity, onValueChange = { beginClipEdit(); maskOpacity = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..1f)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Libre", "Rectángulo", "Elipse").forEach { shape -> FilterChip(selected = maskShape == shape, onClick = { checkpointTimeline(); maskShape = shape; maskPoints = emptyList() }, label = { Text(shape) }) }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = maskEnabled, onClick = { checkpointTimeline(); maskEnabled = !maskEnabled }, label = { Text("Aplicar máscara") })
                        Button(onClick = {
                            if (maskPoints.size >= 2) {
                                checkpointTimeline()
                                maskKeyframes = (maskKeyframes.filterNot { it.timeMs == playheadMs } +
                                    MaskKeyframe(playheadMs, resampleMaskPoints(maskPoints))).sortedBy { it.timeMs }
                                status = "Fotograma clave guardado en ${formatVideoTime(playheadMs)}"
                            } else status = "Dibuja primero una máscara sobre la vista previa"
                        }) { Text("◆ Añadir rombo") }
                        OutlinedButton(onClick = { checkpointTimeline(); maskPoints = emptyList() }) { Text("Limpiar") }
                    }
                    Text("El exterior de la forma se oscurece y el interior conserva el vídeo. El MP4 resultante usa negro fuera de la máscara; no guarda transparencia real.", color = Color.LightGray, fontSize = 10.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        maskKeyframes.forEach { key ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AssistChip(onClick = { playheadMs = key.timeMs; player.seekTo(key.timeMs); updateProjectPlayheadFromLocalTime(key.timeMs); maskPoints = key.points }, label = { Text("◆ ${formatVideoTime(key.timeMs)}", fontSize = 10.sp) })
                                IconButton(onClick = { checkpointTimeline(); maskKeyframes = maskKeyframes.filterNot { it.timeMs == key.timeMs } }) { Icon(Icons.Filled.Delete, "Eliminar rombo", tint = Color(0xFFFFA69D)) }
                            }
                        }
                    }
                    Text("Las formas se normalizan para interpolar entre rombos de manera uniforme.", color = Color.LightGray, fontSize = 9.sp)
                }
                "Audio" -> {
                    Text("Pistas de audio", color = Color.White, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isVoiceRecording) Button(onClick = { stopVoiceRecording() }) { Text("Detener grabación") }
                        else OutlinedButton(onClick = { requestMicrophone.launch(Manifest.permission.RECORD_AUDIO) }, enabled = !exporting && !importingProject) { Text("Grabar voz") }
                        Text(if (isVoiceRecording) "● Grabando" else "Grabación local", color = if (isVoiceRecording) Color(0xFFFF8B82) else Color.LightGray, fontSize = 10.sp)
                    }
                    Text("La grabación solo empieza al pulsar el botón y se guarda localmente. Al salir del editor se detiene.", color = Color.LightGray, fontSize = 10.sp)
                    Text("La vista previa mezcla el audio original y las pistas externas sincronizadas; la exportación conserva esa mezcla.", color = Color.LightGray, fontSize = 10.sp)
                    Text("Volumen del audio original: ${(originalAudioGain * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = originalAudioGain, onValueChange = { beginClipEdit(); originalAudioGain = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..1f)
                    if (current != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Audio del clip seleccionado", color = Color.White, fontSize = 10.sp, modifier = Modifier.weight(1f))
                            FilterChip(selected = current.audioMuted, onClick = { checkpointTimeline(); clips[selected] = current.copy(audioMuted = !current.audioMuted) }, label = { Text(if (current.audioMuted) "Silenciado" else "Activo") })
                        }
                        Text("Volumen del clip: ${(current.audioGain * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = current.audioGain, onValueChange = { value -> beginClipEdit(); clips[selected] = current.copy(audioGain = value) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..1f)
                        Text("Fundido de entrada del audio: " + current.audioFadeInMs.toInt() + " ms", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = current.audioFadeInMs, onValueChange = { value -> beginClipEdit(); clips[selected] = current.copy(audioFadeInMs = value) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..5000f)
                        Text("Fundido de salida del audio: " + current.audioFadeOutMs.toInt() + " ms", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = current.audioFadeOutMs, onValueChange = { value -> beginClipEdit(); clips[selected] = current.copy(audioFadeOutMs = value) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..5000f)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Añade música o una pista sonora externa.", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        Button(onClick = { importAudio.launch(arrayOf("audio/*")) }, enabled = !exporting && !importingProject && !isVoiceRecording) { Icon(Icons.Filled.MusicNote, null); Text(" Importar") }
                    }
                    audioTracks.forEachIndexed { index, audio ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MusicNote, null, tint = accent)
                            Column(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                                Text(audio.name, color = Color.White, fontSize = 11.sp, maxLines = 1)
                                Text(formatVideoTime(audio.durationMs), color = Color.LightGray, fontSize = 9.sp)
                            }
                            TextButton(onClick = { if (index > 0) { checkpointTimeline(); val item = audioTracks.removeAt(index); audioTracks.add(index - 1, item) } }, enabled = index > 0) { Text("↑", color = Color.White) }
                            TextButton(onClick = { if (index < audioTracks.lastIndex) { checkpointTimeline(); val item = audioTracks.removeAt(index); audioTracks.add(index + 1, item) } }, enabled = index < audioTracks.lastIndex) { Text("↓", color = Color.White) }
                            TextButton(onClick = { checkpointTimeline(); audioTracks.add(index + 1, audio.copy(name = audio.name.take(20) + " copia")) }, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Duplicar", fontSize = 9.sp, color = Color.White) }
                            FilterChip(selected = audio.muted, onClick = { checkpointTimeline(); audioTracks[index] = audio.copy(muted = !audio.muted) }, label = { Text(if (audio.muted) "Silenciada" else "Activa", fontSize = 9.sp) })
                            IconButton(onClick = { checkpointTimeline(); audioTracks.removeAt(index); status = "Pista de audio eliminada" }) { Icon(Icons.Filled.Delete, null, tint = Color(0xFFFFA69D)) }
                        }
                        Text("Inicio en línea de tiempo: ${formatVideoTime(audio.timelineStartMs)}", color = Color.LightGray, fontSize = 9.sp)
                        Slider(value = audio.timelineStartMs.toFloat(), onValueChange = { value -> beginClipEdit(); audioTracks[index] = audio.copy(timelineStartMs = value.toLong().coerceIn(0L, 3600000L)) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..3600000f)
                        Text("Volumen individual: " + (audio.gain * 100).toInt() + "%", color = Color.LightGray, fontSize = 9.sp)
                        Slider(value = audio.gain, onValueChange = { value -> beginClipEdit(); audioTracks[index] = audio.copy(gain = value) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..1f)
                        Text("Fundido entrada: " + audio.fadeInMs.toInt() + " ms", color = Color.LightGray, fontSize = 9.sp)
                        Slider(value = audio.fadeInMs, onValueChange = { value -> beginClipEdit(); audioTracks[index] = audio.copy(fadeInMs = value) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..10000f)
                        Text("Fundido salida: " + audio.fadeOutMs.toInt() + " ms", color = Color.LightGray, fontSize = 9.sp)
                        Slider(value = audio.fadeOutMs, onValueChange = { value -> beginClipEdit(); audioTracks[index] = audio.copy(fadeOutMs = value) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..10000f)
                        Text("Recorte: " + formatVideoTime(audio.trimStartMs) + " – " + formatVideoTime(audio.trimEndMs), color = Color.LightGray, fontSize = 9.sp)
                        Slider(value = audio.trimStartMs.toFloat().coerceIn(0f, (audio.trimEndMs - 1L).coerceAtLeast(0L).toFloat()), onValueChange = { value -> beginClipEdit(); audioTracks[index] = audio.copy(trimStartMs = value.toLong().coerceIn(0L, (audio.trimEndMs - 1L).coerceAtLeast(0L))) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..audio.durationMs.toFloat().coerceAtLeast(1f))
                        Slider(value = audio.trimEndMs.toFloat().coerceIn((audio.trimStartMs + 1L).toFloat(), audio.durationMs.toFloat().coerceAtLeast((audio.trimStartMs + 1L).toFloat())), onValueChange = { value -> beginClipEdit(); audioTracks[index] = audio.copy(trimEndMs = value.toLong().coerceIn(audio.trimStartMs + 1L, audio.durationMs.coerceAtLeast(audio.trimStartMs + 1L))) }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..audio.durationMs.toFloat().coerceAtLeast(1f))
                    }
                    if (audioTracks.isEmpty()) Text("Todavía no hay pistas externas. El audio original del vídeo se conserva.", color = Color.LightGray, fontSize = 10.sp)
                    else {
                        Text("Volumen de música: ${(musicGain * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = musicGain, onValueChange = { beginClipEdit(); musicGain = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..1f)
                        Text("Fundido de entrada: ${musicFadeInMs.toInt()} ms", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = musicFadeInMs, onValueChange = { beginClipEdit(); musicFadeInMs = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..5000f)
                        Text("Fundido de salida: ${musicFadeOutMs.toInt()} ms", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = musicFadeOutMs, onValueChange = { beginClipEdit(); musicFadeOutMs = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..5000f)
                        Text("Las pistas se mezclan con el vídeo y respetan su recorte. Puedes ajustar el volumen y silenciar cada pista por separado.", color = Color.LightGray, fontSize = 10.sp)
                    }
                }
                "Texto" -> {
                    Text("Capas de texto e imagen", color = Color.White, fontSize = 12.sp)
                    OutlinedTextField(value = overlayText, onValueChange = { beginClipEdit(); overlayText = it }, label = { Text("Contenido del texto") }, modifier = Modifier.fillMaxWidth().onFocusChanged { if (!it.isFocused) finishClipEdit() }, singleLine = false, minLines = 1, maxLines = 4)
                    Text("Color del texto", color = Color.LightGray, fontSize = 10.sp)
                    FilterChip(selected = textBackground, onClick = { checkpointTimeline(); textBackground = !textBackground }, label = { Text("Fondo oscuro") })
                    Text("Tipografía", color = Color.LightGray, fontSize = 10.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("sans-serif" to "Simple", "serif" to "Serif", "monospace" to "Mono", "cursive" to "Manuscrita").forEach { (font, label) ->
                            FilterChip(selected = textFontFamily == font, onClick = { checkpointTimeline(); textFontFamily = font }, label = { Text(label) })
                        }
                    }
                    Text("Alineación", color = Color.LightGray, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Izquierda", "Centro", "Derecha").forEach { alignment ->
                            FilterChip(selected = textAlignment == alignment, onClick = { checkpointTimeline(); textAlignment = alignment }, label = { Text(alignment) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = textBold, onClick = { checkpointTimeline(); textBold = !textBold }, label = { Text("Negrita") })
                        FilterChip(selected = textItalic, onClick = { checkpointTimeline(); textItalic = !textItalic }, label = { Text("Cursiva") })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(android.graphics.Color.WHITE, android.graphics.Color.BLACK, android.graphics.Color.YELLOW, android.graphics.Color.RED, android.graphics.Color.CYAN).forEach { colorValue ->
                            Surface(color = Color(colorValue), shape = RoundedCornerShape(50), modifier = Modifier.size(30.dp).clickable { checkpointTimeline(); overlayColor = colorValue }, border = if (overlayColor == colorValue) androidx.compose.foundation.BorderStroke(3.dp, accent) else null) {}
                        }
                    }
                    Text("Tamaño: ${textSize.toInt()}", color = Color.LightGray, fontSize = 10.sp)

                    Slider(value = textSize, onValueChange = { beginClipEdit(); textSize = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = 12f..72f)
                    Text("Opacidad del texto: ${(textAlpha * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = textAlpha, onValueChange = { beginClipEdit(); textAlpha = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..1f)
                    Text("Posición horizontal", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = textPositionX, onValueChange = { beginClipEdit(); textPositionX = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = -1f..1f)
                    Text("Posición vertical", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = textPositionY, onValueChange = { beginClipEdit(); textPositionY = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = -1f..1f)
                    Text("Rotación del texto: ${textRotation.toInt()}°", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = textRotation, onValueChange = { beginClipEdit(); textRotation = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = -180f..180f)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (imageOverlayUri == null) "Sin imagen superpuesta" else "Imagen superpuesta añadida", color = Color.LightGray, fontSize = 10.sp, modifier = Modifier.weight(1f))
                        Button(onClick = { importOverlayImage.launch(arrayOf("image/*")) }) { Text("Añadir imagen") }
                    }
                    if (imageOverlayUri != null) OutlinedButton(onClick = { checkpointTimeline(); imageOverlayUri = null }) { Text("Quitar imagen") }
                    if (imageOverlayUri != null) {
                        Text("Tamaño de imagen: ${(imageOverlayScale * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = imageOverlayScale, onValueChange = { beginClipEdit(); imageOverlayScale = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0.1f..1f)
                        Text("Opacidad: ${(imageOverlayAlpha * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = imageOverlayAlpha, onValueChange = { beginClipEdit(); imageOverlayAlpha = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..1f)
                        Text("Posición horizontal", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = imageOverlayX, onValueChange = { beginClipEdit(); imageOverlayX = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = -1f..1f)
                        Text("Posición vertical", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = imageOverlayY, onValueChange = { beginClipEdit(); imageOverlayY = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = -1f..1f)
                        Text("Rotación de imagen: ${imageOverlayRotation.toInt()}°", color = Color.LightGray, fontSize = 10.sp)
                        Slider(value = imageOverlayRotation, onValueChange = { beginClipEdit(); imageOverlayRotation = it }, onValueChangeFinished = { finishClipEdit() }, valueRange = -180f..180f)
                    }
                    Text("Animación de capas", color = Color.White, fontSize = 12.sp)
                    Button(onClick = {
                        checkpointTimeline()
                        val key = OverlayKeyframe(playheadMs, textPositionX, textPositionY, textSize, textAlpha, imageOverlayX, imageOverlayY, imageOverlayScale, imageOverlayAlpha, textRotation, imageOverlayRotation)
                        overlayKeyframes = (overlayKeyframes.filterNot { it.timeMs == playheadMs } + key).sortedBy { it.timeMs }
                        status = "Rombo de animación guardado"
                    }) { Text("◆ Añadir rombo en " + formatVideoTime(playheadMs)) }
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        overlayKeyframes.forEach { key ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AssistChip(onClick = { playheadMs = key.timeMs; player.seekTo(key.timeMs); updateProjectPlayheadFromLocalTime(key.timeMs) }, label = { Text("◆ " + formatVideoTime(key.timeMs), fontSize = 10.sp) })
                                IconButton(onClick = { checkpointTimeline(); overlayKeyframes = overlayKeyframes.filterNot { it.timeMs == key.timeMs } }) { Icon(Icons.Filled.Delete, "Eliminar rombo", tint = Color(0xFFFFA69D)) }
                            }
                        }
                    }
                    Text("Los rombos animan posición, tamaño y opacidad del texto y la imagen entre puntos.", color = Color.LightGray, fontSize = 10.sp)
                    Text("El texto y la imagen se incorporan al vídeo exportado.", color = Color.LightGray, fontSize = 10.sp)
                }
                "Filtros" -> {
                    Text("Ajustes de imagen", color = Color.White, fontSize = 12.sp)
                    Text("Preajustes", color = Color.LightGray, fontSize = 10.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        FilterChip(selected = brightness == 0f && contrast == 1f && saturation == 1f, onClick = { checkpointTimeline(); brightness = 0f; contrast = 1f; saturation = 1f; updateSelectedClip { it.copy(brightness = 0f, contrast = 1f, saturation = 1f) } }, label = { Text("Original") })
                        FilterChip(selected = brightness == 0.08f && contrast == 1.08f && saturation == 1.18f, onClick = { checkpointTimeline(); brightness = 0.08f; contrast = 1.08f; saturation = 1.18f; updateSelectedClip { it.copy(brightness = 0.08f, contrast = 1.08f, saturation = 1.18f) } }, label = { Text("Vívido") })
                        FilterChip(selected = saturation == 0f, onClick = { checkpointTimeline(); brightness = 0f; contrast = 1f; saturation = 0f; updateSelectedClip { it.copy(brightness = 0f, contrast = 1f, saturation = 0f) } }, label = { Text("B/N") })
                        FilterChip(selected = brightness == -0.08f && contrast == 1.18f && saturation == 0.72f, onClick = { checkpointTimeline(); brightness = -0.08f; contrast = 1.18f; saturation = 0.72f; updateSelectedClip { it.copy(brightness = -0.08f, contrast = 1.18f, saturation = 0.72f) } }, label = { Text("Cine") })
                        FilterChip(selected = brightness == 0.12f && contrast == 0.92f && saturation == 0.82f, onClick = { checkpointTimeline(); brightness = 0.12f; contrast = 0.92f; saturation = 0.82f; updateSelectedClip { it.copy(brightness = 0.12f, contrast = 0.92f, saturation = 0.82f) } }, label = { Text("Suave") })
                    }
                    Text("Brillo: ${(brightness * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = brightness, onValueChange = { value -> beginClipEdit(); brightness = value; updateSelectedClip { clip -> clip.copy(brightness = value) } }, onValueChangeFinished = { finishClipEdit() }, valueRange = -1f..1f)
                    Text("Contraste: ${String.format(Locale.US, "%.1f", contrast)}", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = contrast, onValueChange = { value -> beginClipEdit(); contrast = value; updateSelectedClip { clip -> clip.copy(contrast = value) } }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..2f)
                    Text("Saturación: ${String.format(Locale.US, "%.1f", saturation)}", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = saturation, onValueChange = { value -> beginClipEdit(); saturation = value; updateSelectedClip { clip -> clip.copy(saturation = value) } }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..2f)
                    Text("Estos ajustes se aplican al render final al exportar.", color = Color(0xFFFFD18A), fontSize = 10.sp)
                }
                "Velocidad" -> {
                    Text("Velocidad de reproducción", color = Color.White, fontSize = 12.sp)
                    Text("${String.format(Locale.US, "%.2f", speed)}×", color = Color.LightGray, fontSize = 12.sp)
                    Slider(value = speed, onValueChange = { value -> beginClipEdit(); speed = value; player.setPlaybackSpeed(value); current?.let { clip -> clips[selected] = clip.copy(speed = value) } }, onValueChangeFinished = { finishClipEdit() }, valueRange = .25f..3f)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(.25f, .5f, 1f, 1.5f, 2f, 3f).forEach { v ->
                            FilterChip(selected = speed == v, onClick = { checkpointTimeline(); speed = v; player.setPlaybackSpeed(v); current?.let { clip -> clips[selected] = clip.copy(speed = v) } }, label = { Text("${v}×") })
                        }
                    }
                    Text("La velocidad de este clip se aplica también durante la exportación.", color = Color(0xFFFFD18A), fontSize = 10.sp)
                }
                "Formato" -> {
                    Text("Formato y resolución de salida", color = Color.White, fontSize = 12.sp)
                    Text("Resolución: " + outputHeight + "p", color = Color.LightGray, fontSize = 10.sp)
                    Text("Fundido de entrada del clip: " + videoFadeInMs.toInt() + " ms", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = videoFadeInMs, onValueChange = { value -> beginClipEdit(); videoFadeInMs = value; updateSelectedClip { clip -> clip.copy(fadeInMs = value) } }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..5000f)
                    Text("Fundido de salida del clip: " + videoFadeOutMs.toInt() + " ms", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = videoFadeOutMs, onValueChange = { value -> beginClipEdit(); videoFadeOutMs = value; updateSelectedClip { clip -> clip.copy(fadeOutMs = value) } }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..5000f)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(480, 720, 1080).forEach { value ->
                            FilterChip(selected = outputHeight == value, onClick = { checkpointTimeline(); outputHeight = value }, label = { Text(value.toString() + "p") })
                        }
                    }
                    Text("Rotación", color = Color.LightGray, fontSize = 10.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf(0, 90, 180, 270).forEach { degrees ->
                            FilterChip(selected = rotationDegrees == degrees, onClick = { checkpointTimeline(); rotationDegrees = degrees; updateSelectedClip { it.copy(rotation = degrees) } }, label = { Text(degrees.toString() + "°") })
                        }
                    }
                    Text("Recorte horizontal: ${(cropHorizontal * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = cropHorizontal, onValueChange = { value -> beginClipEdit(); cropHorizontal = value; updateSelectedClip { clip -> clip.copy(cropH = value) } }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..0.8f)
                    Text("Recorte vertical: ${(cropVertical * 100).toInt()}%", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = cropVertical, onValueChange = { value -> beginClipEdit(); cropVertical = value; updateSelectedClip { clip -> clip.copy(cropV = value) } }, onValueChangeFinished = { finishClipEdit() }, valueRange = 0f..0.8f)
                    Text("Relación de aspecto", color = Color.LightGray, fontSize = 10.sp)
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Original", "16:9", "9:16", "1:1").forEach { value ->
                            FilterChip(selected = outputRatio == value, onClick = { checkpointTimeline(); outputRatio = value }, label = { Text(value) })
                        }
                    }
                    Text("La salida se adapta con bandas cuando sea necesario, sin deformar la imagen.", color = Color.LightGray, fontSize = 10.sp)
                }
                "Editar" -> {
                    Text("Clip seleccionado", color = Color.White, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = clipNameDraft, onValueChange = { clipNameDraft = it.take(48) }, label = { Text("Nombre del clip") }, singleLine = true, modifier = Modifier.weight(1f))
                        Button(onClick = { checkpointTimeline(); updateSelectedClip { it.copy(name = clipNameDraft.ifBlank { it.name }) }; status = "Nombre del clip actualizado" }) { Text("Aplicar") }
                    }
                    Text("Transformación del vídeo", color = Color.White, fontSize = 12.sp)
                    Text("Zoom: " + String.format(Locale.US, "%.2f", zoom) + "×", color = Color.LightGray, fontSize = 10.sp)
                    Slider(value = zoom, onValueChange = { value -> beginClipEdit(); zoom = value; updateSelectedClip { clip -> clip.copy(zoom = value) } }, onValueChangeFinished = { finishClipEdit() }, valueRange = 1f..2.5f)
                    Text("Usa el zoom junto con el recorte para encuadrar el contenido.", color = Color.LightGray, fontSize = 10.sp)
                    OutlinedButton(onClick = {
                        checkpointTimeline()
                        rotationDegrees = 0; cropHorizontal = 0f; cropVertical = 0f; zoom = 1f
                        updateSelectedClip { it.copy(rotation = 0, cropH = 0f, cropV = 0f, zoom = 1f) }
                        player.setVideoEffects(buildPreviewEffects(clips[selected]))
                        status = "Transformación restablecida"
                    }, modifier = Modifier.fillMaxWidth()) { Text("Restablecer transformación") }
                }
                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ContentCut, null, tint = accent)
                    Text("  Selecciona un clip y ajusta sus puntos de inicio y final.", color = Color.LightGray, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.height(5.dp))
            if (exporting) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(progress = { exportProgress / 100f }, modifier = Modifier.weight(1f))
                    Text(" " + exportProgress + "%", color = Color.White, fontSize = 10.sp)
                }
            }
            Text(status, color = if (status.startsWith("Error")) Color(0xFFFF9A91) else Color.LightGray, fontSize = 10.sp, maxLines = 2)
        }
    }
}
}

internal fun interpolateMaskKeyframe(timeMs: Long, keyframes: List<MaskKeyframe>): List<Offset> {
    if (keyframes.isEmpty()) return emptyList()
    val ordered = keyframes.sortedBy { it.timeMs }
    val before = ordered.lastOrNull { it.timeMs <= timeMs } ?: ordered.first()
    val after = ordered.firstOrNull { it.timeMs >= timeMs } ?: before
    if (before.timeMs == after.timeMs) return resampleMaskPoints(before.points)
    val progress = ((timeMs - before.timeMs).toFloat() / (after.timeMs - before.timeMs)).coerceIn(0f, 1f)
    val start = resampleMaskPoints(before.points)
    val end = resampleMaskPoints(after.points)
    return start.zip(end).map { (a, b) -> Offset(a.x + (b.x - a.x) * progress, a.y + (b.y - a.y) * progress) }
}
internal fun resampleMaskPoints(points: List<Offset>, count: Int = 64): List<Offset> {
    if (points.size < 2 || count < 2) return points
    val closed = points + points.first()
    val lengths = closed.zipWithNext().map { (a, b) -> kotlin.math.hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat() }
    val total = lengths.sum()
    if (total <= 0f) return List(count) { points.first() }
    return (0 until count).map { index ->
        var target = total * index / count
        var segment = 0
        while (segment < lengths.lastIndex && target > lengths[segment]) { target -= lengths[segment]; segment++ }
        val a = closed[segment]; val b = closed[segment + 1]
        val t = if (lengths[segment] <= 0f) 0f else (target / lengths[segment]).coerceIn(0f, 1f)
        Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
    }
}

internal fun buildMaskShape(shape: String, start: Offset, end: Offset): List<Offset> {
    val left = minOf(start.x, end.x); val right = maxOf(start.x, end.x)
    val top = minOf(start.y, end.y); val bottom = maxOf(start.y, end.y)
    if (shape == "Rectángulo") return listOf(Offset(left, top), Offset(right, top), Offset(right, bottom), Offset(left, bottom))
    if (shape == "Elipse") {
        val cx = (left + right) / 2f; val cy = (top + bottom) / 2f
        val rx = (right - left) / 2f; val ry = (bottom - top) / 2f
        return (0 until 48).map { index -> val angle = index * (2f * Math.PI.toFloat() / 48f); Offset(cx + kotlin.math.cos(angle) * rx, cy + kotlin.math.sin(angle) * ry) }
    }
    return listOf(start, end)
}

internal fun interpolateOverlayKeyframe(timeMs: Long, keyframes: List<OverlayKeyframe>): OverlayKeyframe? {
    val ordered = keyframes.sortedBy { it.timeMs }
    val before = ordered.lastOrNull { it.timeMs <= timeMs } ?: ordered.firstOrNull() ?: return null
    val after = ordered.firstOrNull { it.timeMs >= timeMs } ?: before
    if (before == after || after.timeMs <= before.timeMs) return before
    val t = (timeMs - before.timeMs).toFloat() / (after.timeMs - before.timeMs)
    fun mix(a: Float, b: Float): Float = a + (b - a) * t
    return OverlayKeyframe(timeMs, mix(before.textX, after.textX), mix(before.textY, after.textY), mix(before.textSize, after.textSize), mix(before.textAlpha, after.textAlpha), mix(before.imageX, after.imageX), mix(before.imageY, after.imageY), mix(before.imageScale, after.imageScale), mix(before.imageAlpha, after.imageAlpha), mix(before.textRotation, after.textRotation), mix(before.imageRotation, after.imageRotation))
}

private fun loadEditorOverlayBitmap(context: Context, uri: Uri): Bitmap? {
    return runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (bounds.outWidth / sample > 2048 || bounds.outHeight / sample > 2048) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    }.getOrNull()
}

@UnstableApi
private class AnimatedBitmapOverlay(
    private val bitmap: Bitmap,
    private val scale: Float,
    private val alpha: Float,
    private val x: Float,
    private val y: Float,
    private val rotation: Float,
    private val keyframes: List<OverlayKeyframe>,
    private val timeScale: Float,
    private val timeOffsetMs: Long
) : BitmapOverlay() {
    override fun getBitmap(presentationTimeUs: Long): Bitmap = bitmap
    override fun getOverlaySettings(presentationTimeUs: Long): OverlaySettings {
        val key = interpolateOverlayKeyframe((presentationTimeUs / 1000f * timeScale).toLong() + timeOffsetMs, keyframes)
        val actualScale = (key?.imageScale ?: scale).coerceIn(0.05f, 1f)
        val actualAlpha = (key?.imageAlpha ?: alpha).coerceIn(0f, 1f)
        return StaticOverlaySettings.Builder()
            .setScale(actualScale, actualScale)
            .setAlphaScale(actualAlpha)
            .setRotationDegrees(key?.imageRotation ?: rotation)
            .setBackgroundFrameAnchor((key?.imageX ?: x).coerceIn(-1f, 1f), (key?.imageY ?: y).coerceIn(-1f, 1f))
            .setOverlayFrameAnchor(0f, 0f)
            .build()
    }
}

@UnstableApi
private class AnimatedMaskMatteOverlay(private val keyframes: List<MaskKeyframe>, private val timeScale: Float, private val opacity: Float, private val timeOffsetMs: Long) : CanvasOverlay(true) {
    override fun onDraw(canvas: android.graphics.Canvas, presentationTimeUs: Long) {
        val timeMs = (presentationTimeUs / 1000f * timeScale).toLong() + timeOffsetMs
        val points = interpolateMaskKeyframe(timeMs, keyframes)
        canvas.drawColor(android.graphics.Color.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
        if (points.size < 2) return
        val mattePath = android.graphics.Path().apply {
            fillType = android.graphics.Path.FillType.INVERSE_WINDING
            moveTo(points.first().x * canvas.width, points.first().y * canvas.height)
            points.drop(1).forEach { lineTo(it.x * canvas.width, it.y * canvas.height) }
            close()
        }
        canvas.drawPath(mattePath, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.BLACK; style = android.graphics.Paint.Style.FILL })
        val outlinePath = android.graphics.Path().apply {
            moveTo(points.first().x * canvas.width, points.first().y * canvas.height)
            points.drop(1).forEach { lineTo(it.x * canvas.width, it.y * canvas.height) }
            close()
        }
        canvas.drawPath(outlinePath, android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb((255 * opacity).toInt(), 255, 211, 106); style = android.graphics.Paint.Style.STROKE; strokeWidth = 4f })
    }
}

@UnstableApi
private class AnimatedTextCanvasOverlay(
    private val text: String,
    private val color: Int,
    private val sizeSp: Float,
    private val alpha: Float,
    private val x: Float,
    private val y: Float,
    private val background: Boolean,
    private val bold: Boolean,
    private val italic: Boolean,
    private val alignment: String,
    private val fontFamily: String,
    private val rotation: Float,
    private val keyframes: List<OverlayKeyframe>,
    private val timeScale: Float,
    private val timeOffsetMs: Long
) : CanvasOverlay(true) {
    override fun onDraw(canvas: android.graphics.Canvas, presentationTimeUs: Long) {
        val key = interpolateOverlayKeyframe((presentationTimeUs / 1000f * timeScale).toLong() + timeOffsetMs, keyframes)
        val scale = (key?.textSize ?: sizeSp).coerceIn(12f, 120f)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = (((key?.textAlpha ?: alpha).coerceIn(0f, 1f)) * 255f).toInt()
            textSize = (scale * canvas.width / 720f).coerceAtLeast(12f)
            typeface = android.graphics.Typeface.create(fontFamily, if (bold && italic) android.graphics.Typeface.BOLD_ITALIC else if (bold) android.graphics.Typeface.BOLD else if (italic) android.graphics.Typeface.ITALIC else android.graphics.Typeface.NORMAL)
            textAlign = when (alignment) { "Izquierda" -> android.graphics.Paint.Align.LEFT; "Derecha" -> android.graphics.Paint.Align.RIGHT; else -> android.graphics.Paint.Align.CENTER }
        }
        val px = ((((key?.textX ?: x) + 1f) / 2f) * canvas.width).coerceIn(0f, canvas.width.toFloat())
        val py = (((1f - (key?.textY ?: y)) / 2f) * canvas.height).coerceIn(0f, canvas.height.toFloat())
        val baseline = (py + paint.textSize / 2f).coerceIn(paint.textSize, canvas.height.toFloat())
        canvas.save()
        canvas.rotate(key?.textRotation ?: rotation, px, baseline)
        val lines = text.split("\n")
        val lineHeight = paint.fontMetrics.bottom - paint.fontMetrics.top
        if (background) {
            val width = lines.maxOfOrNull { paint.measureText(it) } ?: 0f
            val left = when (paint.textAlign) { android.graphics.Paint.Align.LEFT -> px; android.graphics.Paint.Align.RIGHT -> px - width; else -> px - width / 2f }
            val rect = android.graphics.RectF(left - 12f, baseline - paint.textSize, left + width + 12f, baseline + lineHeight * (lines.size - 1) + paint.textSize * 0.3f)
            val bgPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.argb(190, 0, 0, 0); alpha = paint.alpha }
            canvas.drawRoundRect(rect, 10f, 10f, bgPaint)
        }
        lines.forEachIndexed { index, line -> canvas.drawText(line, px, baseline + lineHeight * index, paint) }
        canvas.restore()
    }
}

@Composable
private fun VideoClipThumbnail(uri: Uri, frameTimeMs: Long, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null, uri, frameTimeMs) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, uri)
                    val frameTimeUs = frameTimeMs.coerceAtLeast(0L) * 1000L
                    val frame = if (android.os.Build.VERSION.SDK_INT >= 27) retriever.getScaledFrameAtTime(frameTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC, 240, 135) else retriever.getFrameAtTime(frameTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    frame?.let { source ->
                        val scaled = Bitmap.createScaledBitmap(source, 240, 135, true)
                        if (scaled !== source) source.recycle()
                        scaled.asImageBitmap()
                    }
                } finally { retriever.release() }
            }.getOrNull()
        }
    }
    if (bitmap != null) Image(bitmap = bitmap!!, contentDescription = "Miniatura del clip", modifier = modifier)
}

@Composable
private fun VideoImageOverlayPreview(uri: Uri, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(initialValue = null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample.coerceAtLeast(1) }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options)?.asImageBitmap() }
            }.getOrNull()
        }
    }
    if (bitmap != null) Image(bitmap = bitmap!!, contentDescription = "Imagen superpuesta", modifier = modifier)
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
private fun AnimatedMaskCanvas(points: List<Offset>, opacity: Float, modifier: Modifier = Modifier, interactive: Boolean = true, onPoint: (Offset, Boolean) -> Unit) {
    Canvas(
        modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.pointerInput(interactive) {
            if (interactive) {
                detectDragGestures(
                    onDragStart = { start ->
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
        }
    ) {
        if (points.size >= 2) {
            val path = Path().apply {
                moveTo(points.first().x * size.width, points.first().y * size.height)
                points.drop(1).forEach { lineTo(it.x * size.width, it.y * size.height) }
                close()
            }
            drawRect(Color.Black.copy(alpha = 0.92f))
            drawPath(path, Color.Transparent, blendMode = BlendMode.Clear)
            drawPath(path, Color(0xFFFFD36A).copy(alpha = opacity), style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}


private fun previewMediaItem(clip: VideoClip): MediaItem {
    return MediaItem.Builder().setUri(clip.uri).setClippingConfiguration(
        MediaItem.ClippingConfiguration.Builder()
            .setStartPositionMs(clip.sourceStartMs)
            .setEndPositionMs(clip.sourceEndMs)
            .build()
    ).build()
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


private fun readMediaInfo(context: Context, uri: Uri): Pair<String, Long> {
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(context, uri)
        val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        val name = uri.lastPathSegment?.substringAfterLast('/')?.take(24)?.ifBlank { null } ?: "Audio"
        name to duration
    } catch (_: Exception) { "Audio" to 0L } finally { runCatching { retriever.release() } }
}

private fun formatVideoTime(ms: Long): String {
    val total = (ms.coerceAtLeast(0L) / 1000L)
    return String.format(Locale.US, "%02d:%02d", total / 60, total % 60)
}
