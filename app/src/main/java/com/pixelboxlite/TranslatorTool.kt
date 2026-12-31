package com.pixelboxlite

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslatorOptions

private data class PixelboxLanguage(
    val label: String,
    val modelCode: String,
    val isBritishEnglish: Boolean = false
)

private val pixelboxLanguages = listOf(
    PixelboxLanguage("Español", TranslateLanguage.SPANISH),
    PixelboxLanguage("English", TranslateLanguage.ENGLISH),
    PixelboxLanguage("Português", TranslateLanguage.PORTUGUESE),
    PixelboxLanguage("English (UK)", TranslateLanguage.ENGLISH, true)
)

@Composable
internal fun TranslatorScreen(onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Categorías") }
        Text("Traductor", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Traduce texto y descarga los paquetes para trabajar sin conexión.", color = Color.Gray, fontSize = 13.sp)
        TranslatorTool()
    }
}

@Composable
private fun TranslatorTool() {
    val context = LocalContext.current
    var source by remember { mutableStateOf(pixelboxLanguages[0]) }
    var target by remember { mutableStateOf(pixelboxLanguages[1]) }
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Los paquetes se descargan desde internet y quedan disponibles en el dispositivo.") }
    var busy by remember { mutableStateOf(false) }

    fun finishWithError(message: String) {
        busy = false
        status = message
    }

    fun translateText() {
        val text = input.trim()
        if (text.isEmpty()) {
            status = "Escribe un texto para traducir."
            return
        }
        if (source.modelCode == target.modelCode) {
            output = if (target.isBritishEnglish) toBritishEnglish(text) else text
            status = if (source.isBritishEnglish != target.isBritishEnglish) {
                "Se aplicó la adaptación de escritura británica. Ambos perfiles comparten el modelo inglés."
            } else "El idioma de origen y destino es el mismo."
            return
        }

        busy = true
        output = ""
        status = "Comprobando y descargando los modelos necesarios..."
        val options = TranslatorOptions.Builder()
            .setSourceLanguage(source.modelCode)
            .setTargetLanguage(target.modelCode)
            .build()
        val translator = Translation.getClient(options)
        translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
            .addOnSuccessListener {
                status = "Traduciendo..."
                translator.translate(text)
                    .addOnSuccessListener { translated ->
                        output = if (target.isBritishEnglish) toBritishEnglish(translated) else translated
                        busy = false
                        status = "Traducción terminada. El texto se procesó en el dispositivo."
                        translator.close()
                    }
                    .addOnFailureListener { error ->
                        translator.close()
                        finishWithError("No se pudo traducir: ${error.localizedMessage ?: "error desconocido"}.")
                    }
            }
            .addOnFailureListener { error ->
                translator.close()
                finishWithError("No se pudieron descargar los modelos: ${error.localizedMessage ?: "comprueba la conexión"}.")
            }
    }

    fun downloadDefaultLanguages() {
        if (busy) return
        busy = true
        status = "Descargando los paquetes de español, inglés y portugués..."
        val pairs = listOf(
            TranslateLanguage.SPANISH to TranslateLanguage.ENGLISH,
            TranslateLanguage.ENGLISH to TranslateLanguage.PORTUGUESE,
            TranslateLanguage.PORTUGUESE to TranslateLanguage.SPANISH
        )
        lateinit var next: (Int) -> Unit
        next = { index ->
            if (index >= pairs.size) {
                busy = false
                status = "Paquetes base descargados. English (UK) reutiliza el modelo inglés."
            } else {
                val pair = pairs[index]
                val options = TranslatorOptions.Builder()
                    .setSourceLanguage(pair.first)
                    .setTargetLanguage(pair.second)
                    .build()
                val translator = Translation.getClient(options)
                translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
                    .addOnSuccessListener {
                        translator.close()
                        next(index + 1)
                    }
                    .addOnFailureListener { error ->
                        translator.close()
                        finishWithError("La descarga se detuvo: ${error.localizedMessage ?: "comprueba internet"}")
                    }
            }
        }
        next(0)
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LanguagePicker("Desde", source, pixelboxLanguages) { source = it }
            LanguagePicker("Hacia", target, pixelboxLanguages) { target = it }
        }
        OutlinedButton(
            onClick = { val old = source; source = target; target = old; output = "" },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Intercambiar idiomas") }

        OutlinedTextField(
            value = input,
            onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Texto original") },
            minLines = 5,
            maxLines = 9
        )

        Button(onClick = { translateText() }, enabled = !busy && input.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Text("Traducir")
        }

        OutlinedButton(onClick = { downloadDefaultLanguages() }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text("Descargar idiomas predeterminados")
        }

        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        Text(status, color = if (status.startsWith("No se")) Color(0xFFB04D45) else Color.Gray, fontSize = 12.sp)

        if (output.isNotEmpty()) {
            Surface(color = Color.White, shape = RoundedCornerShape(13.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Traducción", fontWeight = FontWeight.SemiBold, color = Ink)
                    Text(output, color = Ink, fontSize = 15.sp)
                    OutlinedButton(onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Traducción", output))
                        status = "Traducción copiada."
                    }) { Text("Copiar resultado") }
                }
            }
        }

        Text(
            "Los modelos se descargan bajo demanda. Después, la traducción compatible puede funcionar sin conexión. Google ML Kit ofrece modelos para español, inglés y portugués; English (UK) usa el modelo English con ajustes frecuentes de ortografía británica, no un modelo regional independiente.",
            color = Color.Gray, fontSize = 11.sp
        )
    }
}

@Composable
private fun RowScope.LanguagePicker(
    label: String,
    selected: PixelboxLanguage,
    options: List<PixelboxLanguage>,
    onSelect: (PixelboxLanguage) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(Modifier.weight(1f)) {
        Column {
            Text(label, color = Color.Gray, fontSize = 11.sp)
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(selected.label, fontSize = 12.sp, maxLines = 1)
            }
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { language ->
                DropdownMenuItem(
                    text = { Text(language.label) },
                    onClick = { onSelect(language); expanded = false }
                )
            }
        }
    }
}

private fun toBritishEnglish(text: String): String {
    val spelling = linkedMapOf(
        "color" to "colour",
        "colors" to "colours",
        "favorite" to "favourite",
        "favorites" to "favourites",
        "center" to "centre",
        "centers" to "centres",
        "theater" to "theatre",
        "theaters" to "theatres",
        "organize" to "organise",
        "organizes" to "organises",
        "organized" to "organised",
        "organizing" to "organising",
        "analyze" to "analyse",
        "analyzed" to "analysed",
        "traveling" to "travelling",
        "traveled" to "travelled",
        "canceled" to "cancelled",
        "gray" to "grey",
        "meter" to "metre",
        "meters" to "metres",
        "license" to "licence",
        "licenses" to "licences"
    )
    var result = text
    for ((american, british) in spelling) {
        val pattern = Regex("\\b" + Regex.escape(american) + "\\b", RegexOption.IGNORE_CASE)
        result = pattern.replace(result) { match ->
            when {
                match.value == match.value.uppercase() -> british.uppercase()
                match.value.firstOrNull()?.isUpperCase() == true ->
                    british.replaceFirstChar { it.uppercase() }
                else -> british
            }
        }
    }
    return result
}
