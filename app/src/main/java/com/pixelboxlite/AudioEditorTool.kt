package com.pixelboxlite

import android.content.Context
import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private const val MAX_AUDIO_SECONDS = 300
private const val MAX_DECODED_BYTES = 24 * 1024 * 1024
private const val MAX_INPUT_BYTES = 32 * 1024 * 1024

@Composable
internal fun AudioEditorScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Categorías") }
        Text("Editor de audio", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Importa, recorta, procesa y exporta tus grabaciones.", color = Color.Gray, fontSize = 13.sp)
        AudioEditorTool()
    }
}

@Composable
private fun AudioEditorTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var audio by remember { mutableStateOf<PcmAudio?>(null) }
    var originalAudio by remember { mutableStateOf<PcmAudio?>(null) }
    var undoAudio by remember { mutableStateOf<PcmAudio?>(null) }
    var secondAudio by remember { mutableStateOf<PcmAudio?>(null) }
    var sourceName by remember { mutableStateOf("Sin audio seleccionado") }
    var status by remember { mutableStateOf("Abre un archivo de audio para comenzar.") }
    var trimStart by remember { mutableStateOf("0") }
    var trimEnd by remember { mutableStateOf("") }
    var splitAt by remember { mutableStateOf("10") }
    var fadeSeconds by remember { mutableStateOf("2") }
    var echoDelay by remember { mutableStateOf("0.25") }
    var filterCutoff by remember { mutableStateOf("800") }
    var mixGain by remember { mutableFloatStateOf(0.7f) }
    var gain by remember { mutableFloatStateOf(1f) }
    var splitFirst by remember { mutableStateOf<PcmAudio?>(null) }
    var splitSecond by remember { mutableStateOf<PcmAudio?>(null) }
    var pendingExport by remember { mutableStateOf<PcmAudio?>(null) }
    var busy by remember { mutableStateOf(false) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    val openAudio = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            status = "Leyendo y decodificando el audio..."
            try {
                val decoded = withContext(Dispatchers.IO) { decodeAudioDocument(context, uri) }
                audio = decoded
                originalAudio = decoded
                undoAudio = null
                sourceName = queryDisplayName(context, uri) ?: "Audio importado"
                trimStart = "0"
                trimEnd = String.format(java.util.Locale.US, "%.2f", decoded.durationSeconds)
                splitFirst = null
                splitSecond = null
                status = "Audio importado. ${decoded.channels} canal(es), ${decoded.sampleRate} Hz."
            } catch (error: Exception) {
                status = "No se pudo abrir el audio: ${error.message ?: "formato no compatible"}"
            } finally { busy = false }
        }
    }

    val openSecond = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            status = "Preparando el segundo audio..."
            try {
                secondAudio = withContext(Dispatchers.IO) { decodeAudioDocument(context, uri) }
                status = "Segundo audio listo para unir."
            } catch (error: Exception) {
                status = "No se pudo abrir el segundo audio: ${error.message ?: "formato no compatible"}"
            } finally { busy = false }
        }
    }

    val saveAudio = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("audio/wav")) { uri ->
        val export = pendingExport
        if (uri != null && export != null) scope.launch {
            busy = true
            status = "Guardando archivo WAV..."
            try {
                withContext(Dispatchers.IO) {
                    val output = context.contentResolver.openOutputStream(uri)
                        ?: error("Android no permitió crear el archivo")
                    output.use { writeWav(export, it) }
                }
                status = "Audio guardado correctamente en la ubicación elegida."
            } catch (error: Exception) {
                status = "No se pudo guardar: ${error.message ?: "error de escritura"}"
            } finally {
                busy = false
                pendingExport = null
            }
        }
    }

    DisposableEffect(player) {
        onDispose { try { player?.release() } catch (_: Exception) { } }
    }

    fun export(data: PcmAudio, name: String) {
        pendingExport = data
        saveAudio.launch(name)
    }

    fun applyEdit(label: String, operation: (PcmAudio) -> PcmAudio) {
        val current = audio ?: return
        try {
            val edited = operation(current)
            undoAudio = current
            audio = edited
            trimStart = "0"
            trimEnd = String.format(java.util.Locale.US, "%.2f", audio!!.durationSeconds)
            splitFirst = null
            splitSecond = null
            status = "${label} aplicado."
        } catch (error: Exception) {
            status = error.message ?: "No se pudo aplicar la edición."
        }
    }

    val current = audio
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(onClick = { openAudio.launch(arrayOf("audio/*")) }, enabled = !busy, modifier = Modifier.weight(1f)) {
            Text("Importar audio")
        }
        OutlinedButton(onClick = { openSecond.launch(arrayOf("audio/*")) }, enabled = current != null && !busy, modifier = Modifier.weight(1f)) {
            Text("Añadir otro")
        }
    }
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    Text(status, color = if (status.startsWith("No se pudo")) Color(0xFFB04D45) else Color.Gray, fontSize = 12.sp)
    Text("Archivo: ${sourceName}", fontSize = 12.sp, color = Ink)

    if (current == null) {
        Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Text(
                "Formatos admitidos: WAV y formatos que el decodificador multimedia de Android pueda abrir, como MP3, M4A o AAC. La edición se procesa localmente.",
                Modifier.padding(14.dp), color = Color.Gray, fontSize = 13.sp
            )
        }
        return
    }

    Surface(color = Color.White, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Pista de audio", color = Ink, fontWeight = FontWeight.SemiBold)
            AudioWaveform(current)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatAudioTime(current.durationSeconds), color = Ink, fontWeight = FontWeight.SemiBold)
                Text("${current.sampleRate} Hz · ${if (current.channels == 1) "Mono" else "Estéreo"}", color = Color.Gray, fontSize = 12.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    scope.launch {
                        try {
                            val file = withContext(Dispatchers.IO) {
                                val output = java.io.File(context.cacheDir, "pixelbox-preview.wav")
                                output.outputStream().use { writeWav(current, it) }
                                output
                            }
                            try { player?.release() } catch (_: Exception) { }
                            val next = MediaPlayer()
                            next.setDataSource(file.absolutePath)
                            next.setOnCompletionListener {
                                try { it.release() } catch (_: Exception) { }
                                if (player === it) player = null
                            }
                            next.setOnPreparedListener { it.start() }
                            next.prepareAsync()
                            player = next
                            status = "Preparando vista previa..."
                        } catch (error: Exception) {
                            status = "No se pudo reproducir: ${error.message ?: "error multimedia"}"
                        }
                    }
                }, modifier = Modifier.weight(1f)) { Text("Vista previa") }
                OutlinedButton(onClick = {
                    try { player?.stop(); player?.release() } catch (_: Exception) { }
                    player = null
                    status = "Reproducción detenida."
                }, modifier = Modifier.weight(1f), enabled = player != null) { Text("Detener") }
            }
            Button(onClick = { export(current, "pixelbox-audio.wav") }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text("Guardar / exportar WAV")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val previous = undoAudio
                    if (previous != null) {
                        audio = previous
                        undoAudio = null
                        trimStart = "0"
                        trimEnd = String.format(java.util.Locale.US, "%.2f", previous.durationSeconds)
                        splitFirst = null
                        splitSecond = null
                        status = "Última edición deshecha."
                    }
                }, enabled = undoAudio != null && !busy, modifier = Modifier.weight(1f)) {
                    Text("Deshacer")
                }
                OutlinedButton(onClick = {
                    val original = originalAudio
                    if (original != null) {
                        undoAudio = current
                        audio = original
                        trimStart = "0"
                        trimEnd = String.format(java.util.Locale.US, "%.2f", original.durationSeconds)
                        splitFirst = null
                        splitSecond = null
                        status = "Audio original restaurado."
                    }
                }, enabled = originalAudio != null && current !== originalAudio && !busy, modifier = Modifier.weight(1f)) {
                    Text("Restaurar original")
                }
            }
        }
    }

    Text("Recortar y dividir", color = Ink, fontWeight = FontWeight.SemiBold)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(trimStart, { trimStart = it }, modifier = Modifier.weight(1f),
            label = { Text("Inicio (seg.)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(trimEnd, { trimEnd = it }, modifier = Modifier.weight(1f),
            label = { Text("Final (seg.)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
    }
    Button(onClick = {
        val start = trimStart.replace(',', '.').toDoubleOrNull()
        val end = trimEnd.replace(',', '.').toDoubleOrNull()
        if (start == null || end == null) status = "Introduce tiempos válidos."
        else applyEdit("Recorte") { AudioEngine.trim(it, start, end) }
    }, enabled = !busy, modifier = Modifier.fillMaxWidth()) { Text("Aplicar recorte") }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(splitAt, { splitAt = it }, modifier = Modifier.weight(1f),
            label = { Text("Dividir en (seg.)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Button(onClick = {
            val at = splitAt.replace(',', '.').toDoubleOrNull()
            if (at == null || at <= 0 || at >= current.durationSeconds) {
                status = "El punto de división debe estar dentro de la pista."
            } else try {
                val parts = AudioEngine.split(current, at)
                splitFirst = parts.first
                splitSecond = parts.second
                status = "Pista dividida. Puedes guardar cada parte por separado."
            } catch (error: Exception) { status = error.message ?: "No se pudo dividir." }
        }, enabled = !busy) { Text("Dividir") }
    }
    if (splitFirst != null && splitSecond != null) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { export(splitFirst!!, "pixelbox-parte-1.wav") }, modifier = Modifier.weight(1f)) {
                Text("Guardar parte 1")
            }
            OutlinedButton(onClick = { export(splitSecond!!, "pixelbox-parte-2.wav") }, modifier = Modifier.weight(1f)) {
                Text("Guardar parte 2")
            }
        }
    }

    Divider(color = Color(0xFFE9E5E0))
    Text("Volumen y efectos", color = Ink, fontWeight = FontWeight.SemiBold)
    Text("Volumen: ${String.format(java.util.Locale.US, "%.2f", gain)}×", color = Color.Gray, fontSize = 12.sp)
    Slider(value = gain, onValueChange = { gain = it }, valueRange = 0f..3f)
    Button(onClick = { applyEdit("Cambio de volumen") { AudioEngine.gain(it, gain.toDouble()) } },
        modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("Aplicar volumen") }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(fadeSeconds, { fadeSeconds = it }, modifier = Modifier.weight(1f),
            label = { Text("Duración fade (s)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            OutlinedButton(onClick = {
                val seconds = fadeSeconds.replace(',', '.').toDoubleOrNull()
                if (seconds == null) status = "Duración de fade no válida."
                else applyEdit("Fade in") { AudioEngine.fade(it, seconds, true) }
            }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("Entrada gradual") }
            OutlinedButton(onClick = {
                val seconds = fadeSeconds.replace(',', '.').toDoubleOrNull()
                if (seconds == null) status = "Duración de fade no válida."
                else applyEdit("Fade out") { AudioEngine.fade(it, seconds, false) }
            }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("Salida gradual") }
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { applyEdit("Normalización") { AudioEngine.normalize(it) } },
            modifier = Modifier.weight(1f), enabled = !busy) { Text("Normalizar") }
        OutlinedButton(onClick = { applyEdit("Inversión") { AudioEngine.reverse(it) } },
            modifier = Modifier.weight(1f), enabled = !busy) { Text("Revertir audio") }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(0.75, 1.25, 1.5, 2.0).forEach { factor ->
            OutlinedButton(onClick = { applyEdit("Velocidad ${factor}×") { AudioEngine.speed(it, factor) } },
                enabled = !busy, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 3.dp)) {
                Text("${factor}×", fontSize = 11.sp)
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(echoDelay, { echoDelay = it }, modifier = Modifier.weight(1f),
            label = { Text("Eco (seg.)") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedButton(onClick = {
            val seconds = echoDelay.replace(',', '.').toDoubleOrNull()
            if (seconds == null) status = "Duración de eco no válida."
            else applyEdit("Eco") { AudioEngine.echo(it, seconds) }
        }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Aplicar eco") }
    }
    Text("Filtros de frecuencia", color = Ink, fontWeight = FontWeight.SemiBold)
    OutlinedTextField(
        filterCutoff, { filterCutoff = it }, modifier = Modifier.fillMaxWidth(),
        label = { Text("Frecuencia de corte (Hz)") }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = {
            val hz = filterCutoff.replace(',', '.').toDoubleOrNull()
            if (hz == null) status = "Frecuencia no válida."
            else applyEdit("Filtro pasa bajos") { AudioEngine.lowPass(it, hz) }
        }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Pasa bajos") }
        OutlinedButton(onClick = {
            val hz = filterCutoff.replace(',', '.').toDoubleOrNull()
            if (hz == null) status = "Frecuencia no válida."
            else applyEdit("Filtro pasa altos") { AudioEngine.highPass(it, hz) }
        }, enabled = !busy, modifier = Modifier.weight(1f)) { Text("Pasa altos") }
    }

    Divider(color = Color(0xFFE9E5E0))
    Text("Unir pistas", color = Ink, fontWeight = FontWeight.SemiBold)
    Text(
        secondAudio?.let { "Segundo archivo listo: ${formatAudioTime(it.durationSeconds)}" }
            ?: "Importa un segundo archivo con «Añadir otro» para unirlo al final de la pista actual.",
        color = Color.Gray, fontSize = 12.sp
    )
    Button(onClick = {
        val other = secondAudio
        if (other == null) status = "Primero importa el segundo audio."
        else {
            applyEdit("Unión de pistas") { AudioEngine.join(it, other) }
            secondAudio = null
        }
    }, enabled = secondAudio != null && !busy, modifier = Modifier.fillMaxWidth()) {
        Text("Unir al final")
    }
    Text("Mezclar pistas", color = Ink, fontWeight = FontWeight.SemiBold)
    Text("Superpone el segundo audio desde el inicio de la pista actual.", color = Color.Gray, fontSize = 12.sp)
    Text("Volumen de la segunda pista: ${String.format(java.util.Locale.US, "%.2f", mixGain)}×",
        color = Color.Gray, fontSize = 12.sp)
    Slider(value = mixGain, onValueChange = { mixGain = it }, valueRange = 0f..2f)
    OutlinedButton(onClick = {
        val other = secondAudio
        if (other == null) status = "Primero importa el segundo audio."
        else {
            applyEdit("Mezcla de pistas") { AudioEngine.mix(it, other, mixGain.toDouble()) }
            secondAudio = null
        }
    }, enabled = secondAudio != null && !busy, modifier = Modifier.fillMaxWidth()) {
        Text("Mezclar con la pista actual")
    }
    Text(
        "El cambio de velocidad también modifica el tono. La exportación se realiza en WAV PCM de 16 bits. El audio se procesa en el dispositivo y hay límites de tamaño para proteger la memoria del teléfono.",
        color = Color.Gray, fontSize = 11.sp
    )
}

@Composable
private fun AudioWaveform(audio: PcmAudio) {
    val peaks = remember(audio) {
        val count = 180
        DoubleArray(count) { index ->
            val start = index * audio.frameCount / count
            val end = max(start + 1, (index + 1) * audio.frameCount / count).coerceAtMost(audio.frameCount)
            var peak = 0
            for (frame in start until end) for (channel in 0 until audio.channels) {
                peak = max(peak, abs(audio.samples[frame * audio.channels + channel].toInt()))
            }
            peak / 32768.0
        }
    }
    Canvas(Modifier.fillMaxWidth().height(72.dp).background(Color(0xFFF6F3EF), RoundedCornerShape(9.dp))) {
        val step = size.width / peaks.size
        peaks.forEachIndexed { index, peak ->
            val height = (peak.toFloat() * size.height * 0.9f).coerceAtLeast(2f)
            drawLine(
                color = Color(0xFFB8756E),
                start = androidx.compose.ui.geometry.Offset(index * step + step / 2f, (size.height - height) / 2f),
                end = androidx.compose.ui.geometry.Offset(index * step + step / 2f, (size.height + height) / 2f),
                strokeWidth = max(1f, step * 0.65f),
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
        }
    }
}

private fun formatAudioTime(seconds: Double): String {
    val total = seconds.toInt().coerceAtLeast(0)
    return String.format(java.util.Locale.US, "%02d:%02d", total / 60, total % 60)
}

private fun queryDisplayName(context: Context, uri: Uri): String? = try {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }
} catch (_: Exception) { null }

private fun decodeAudioDocument(context: Context, uri: Uri): PcmAudio {
    val isWav = context.contentResolver.openInputStream(uri)?.use { input ->
        val header = ByteArray(12)
        var offset = 0
        while (offset < header.size) {
            val count = input.read(header, offset, header.size - offset)
            if (count < 0) break
            offset += count
        }
        offset == 12 &&
            String(header, 0, 4, Charsets.US_ASCII) == "RIFF" &&
            String(header, 8, 4, Charsets.US_ASCII) == "WAVE"
    } ?: error("No se pudo leer el archivo.")
    if (!isWav) return decodeWithMediaCodec(context, uri)

    val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            if (output.size() + count > MAX_INPUT_BYTES) error("El WAV supera el límite de importación de 32 MB.")
            output.write(buffer, 0, count)
        }
        output.toByteArray()
    } ?: error("No se pudo leer el WAV.")
    return decodeWavBytes(bytes)
}

private fun decodeWavBytes(bytes: ByteArray): PcmAudio {
    val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
    require(String(bytes, 0, 4, Charsets.US_ASCII) == "RIFF" && String(bytes, 8, 4, Charsets.US_ASCII) == "WAVE")
    var format = 0
    var channels = 0
    var sampleRate = 0
    var bits = 0
    var dataOffset = -1
    var dataLength = 0
    var position = 12
    while (position + 8 <= bytes.size) {
        val id = String(bytes, position, 4, Charsets.US_ASCII)
        val chunkSize = buffer.getInt(position + 4).toLong() and 0xFFFFFFFFL
        val start = position + 8
        if (chunkSize > Int.MAX_VALUE || start.toLong() + chunkSize > bytes.size) break
        when (id) {
            "fmt " -> if (chunkSize >= 16) {
                format = buffer.getShort(start).toInt() and 0xFFFF
                channels = buffer.getShort(start + 2).toInt() and 0xFFFF
                sampleRate = buffer.getInt(start + 4)
                bits = buffer.getShort(start + 14).toInt() and 0xFFFF
            }
            "data" -> { dataOffset = start; dataLength = chunkSize.toInt() }
        }
        position = start + chunkSize.toInt() + (chunkSize.toInt() and 1)
    }
    require(format == 1 || format == 3) { "El WAV debe usar PCM o PCM flotante." }
    require(channels in 1..2 && sampleRate in 8_000..192_000) { "Canales o frecuencia no compatibles." }
    require(dataOffset >= 0 && dataLength > 0) { "El WAV no contiene datos de audio." }
    require((format == 1 && bits in listOf(8, 16, 24, 32)) || (format == 3 && bits == 32)) {
        "Profundidad de audio WAV no compatible."
    }
    val bytesPerSample = bits / 8
    val totalSamples = dataLength / bytesPerSample
    require(totalSamples % channels == 0) { "Datos WAV incompletos." }
    require(totalSamples / channels <= sampleRate * MAX_AUDIO_SECONDS) { "La pista supera el límite de cinco minutos." }
    val samples = ShortArray(totalSamples)
    for (i in 0 until totalSamples) {
        val offset = dataOffset + i * bytesPerSample
        val value = when {
            format == 3 -> (buffer.getFloat(offset).coerceIn(-1f, 1f) * 32767f).roundToInt()
            bits == 8 -> (((bytes[offset].toInt() and 0xFF) - 128) shl 8)
            bits == 16 -> buffer.getShort(offset).toInt()
            bits == 24 -> {
                var value24 = (bytes[offset].toInt() and 0xFF) or
                    ((bytes[offset + 1].toInt() and 0xFF) shl 8) or ((bytes[offset + 2].toInt() and 0xFF) shl 16)
                if ((value24 and 0x800000) != 0) value24 = value24 or -0x1000000
                value24 shr 8
            }
            else -> buffer.getInt(offset) shr 16
        }
        samples[i] = value.coerceIn(-32768, 32767).toShort()
    }
    return PcmAudio(sampleRate, channels, samples)
}

private fun decodeWithMediaCodec(context: Context, uri: Uri): PcmAudio {
    val extractor = MediaExtractor()
    var decoder: MediaCodec? = null
    try {
        extractor.setDataSource(context, uri, null)
        var audioTrack = -1
        var inputFormat: MediaFormat? = null
        for (index in 0 until extractor.trackCount) {
            val candidate = extractor.getTrackFormat(index)
            val mime = candidate.getString(MediaFormat.KEY_MIME) ?: continue
            if (mime.startsWith("audio/") && mime != "audio/raw") {
                audioTrack = index
                inputFormat = candidate
                break
            }
        }
        require(audioTrack >= 0) { "Android no reconoce este formato. Prueba con WAV, MP3 o M4A." }
        val selectedFormat = inputFormat ?: error("No se encontró una pista de audio.")
        extractor.selectTrack(audioTrack)
        val mime = selectedFormat.getString(MediaFormat.KEY_MIME)
            ?: error("El archivo no declara un formato de audio válido.")
        val codec = MediaCodec.createDecoderByType(mime)
        decoder = codec
        codec.configure(selectedFormat, null, null, 0)
        codec.start()

        var sampleRate = selectedFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
        var channels = selectedFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
        var pcmEncoding = AudioFormat.ENCODING_PCM_16BIT
        var inputDone = false
        var outputDone = false
        val pcmOutput = ByteArrayOutputStream()
        val info = MediaCodec.BufferInfo()
        var loopGuard = 0

        while (!outputDone && loopGuard++ < 120_000) {
            if (!inputDone) {
                val inputIndex = codec.dequeueInputBuffer(10_000)
                if (inputIndex >= 0) {
                    val inputBuffer = codec.getInputBuffer(inputIndex)!!
                    inputBuffer.clear()
                    val size = extractor.readSampleData(inputBuffer, 0)
                    if (size < 0) {
                        codec.queueInputBuffer(inputIndex, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                        inputDone = true
                    } else {
                        codec.queueInputBuffer(inputIndex, 0, size, extractor.sampleTime, 0)
                        extractor.advance()
                    }
                }
            }
            when (val outputIndex = codec.dequeueOutputBuffer(info, 10_000)) {
                MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                    val outputFormat = codec.outputFormat
                    sampleRate = outputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    channels = outputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    pcmEncoding = try { outputFormat.getInteger(MediaFormat.KEY_PCM_ENCODING) }
                        catch (_: Exception) { AudioFormat.ENCODING_PCM_16BIT }
                    require(channels in 1..2) { "El audio multicanal no es compatible." }
                }
                MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                else -> if (outputIndex >= 0) {
                    if (info.size > 0) {
                        val outputBuffer = codec.getOutputBuffer(outputIndex)!!
                        outputBuffer.position(info.offset)
                        outputBuffer.limit(info.offset + info.size)
                        val raw = ByteArray(info.size)
                        outputBuffer.get(raw)
                        when (pcmEncoding) {
                            AudioFormat.ENCODING_PCM_FLOAT -> {
                                val data = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN)
                                val converted = ByteArrayOutputStream(raw.size / 2)
                                while (data.remaining() >= 4) {
                                    val sample = (data.float.coerceIn(-1f, 1f) * 32767f).roundToInt()
                                    converted.write(sample and 0xFF)
                                    converted.write((sample shr 8) and 0xFF)
                                }
                                pcmOutput.write(converted.toByteArray())
                            }
                            AudioFormat.ENCODING_PCM_8BIT -> raw.forEach { value ->
                                val sample = (value.toInt() and 0xFF) - 128
                                pcmOutput.write((sample shl 8) and 0xFF)
                                pcmOutput.write((sample shr 8) and 0xFF)
                            }
                            else -> pcmOutput.write(raw)
                        }
                        val maximum = sampleRate.toLong() * channels * 2L * MAX_AUDIO_SECONDS
                        require(pcmOutput.size().toLong() <= min(MAX_DECODED_BYTES.toLong(), maximum)) {
                            "La pista supera el límite de cinco minutos o la memoria permitida."
                        }
                    }
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) outputDone = true
                    codec.releaseOutputBuffer(outputIndex, false)
                }
            }
        }
        require(outputDone) { "La decodificación tardó demasiado o el archivo está dañado." }
        require(pcmOutput.size() >= channels * 2) { "No se encontró audio decodificable." }
        require(sampleRate in 8_000..192_000 && channels in 1..2) { "Formato de audio no compatible." }
        val raw = pcmOutput.toByteArray()
        val shortBuffer = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        val samples = ShortArray(shortBuffer.remaining())
        shortBuffer.get(samples)
        return PcmAudio(sampleRate, channels, samples)
    } finally {
        try { decoder?.stop() } catch (_: Exception) { }
        try { decoder?.release() } catch (_: Exception) { }
        try { extractor.release() } catch (_: Exception) { }
    }
}

private fun writeWav(audio: PcmAudio, output: OutputStream) {
    val dataSizeLong = audio.samples.size.toLong() * 2L
    require(dataSizeLong <= Int.MAX_VALUE - 36) { "El WAV resultante es demasiado grande." }
    val dataSize = dataSizeLong.toInt()
    output.write("RIFF".toByteArray(Charsets.US_ASCII))
    writeIntLe(output, 36 + dataSize)
    output.write("WAVE".toByteArray(Charsets.US_ASCII))
    output.write("fmt ".toByteArray(Charsets.US_ASCII))
    writeIntLe(output, 16)
    writeShortLe(output, 1)
    writeShortLe(output, audio.channels)
    writeIntLe(output, audio.sampleRate)
    writeIntLe(output, audio.sampleRate * audio.channels * 2)
    writeShortLe(output, audio.channels * 2)
    writeShortLe(output, 16)
    output.write("data".toByteArray(Charsets.US_ASCII))
    writeIntLe(output, dataSize)
    val block = ByteArray(16 * 1024)
    var index = 0
    while (index < audio.samples.size) {
        val count = min(block.size / 2, audio.samples.size - index)
        for (i in 0 until count) {
            val value = audio.samples[index + i].toInt()
            block[i * 2] = (value and 0xFF).toByte()
            block[i * 2 + 1] = ((value shr 8) and 0xFF).toByte()
        }
        output.write(block, 0, count * 2)
        index += count
    }
}

private fun writeIntLe(output: OutputStream, value: Int) {
    output.write(value and 0xFF)
    output.write((value shr 8) and 0xFF)
    output.write((value shr 16) and 0xFF)
    output.write((value shr 24) and 0xFF)
}

private fun writeShortLe(output: OutputStream, value: Int) {
    output.write(value and 0xFF)
    output.write((value shr 8) and 0xFF)
}
