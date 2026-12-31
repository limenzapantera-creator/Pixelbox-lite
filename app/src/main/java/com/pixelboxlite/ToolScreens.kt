package com.pixelboxlite

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.media.MediaPlayer
import android.media.MediaMetadataRetriever
import android.widget.VideoView
import android.widget.MediaController
import android.webkit.MimeTypeMap
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebChromeClient
import android.webkit.ConsoleMessage
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.Bundle
import android.os.Build
import android.os.SystemClock
import android.provider.OpenableColumns
import android.util.Base64
import android.text.Html
import android.util.Xml
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import java.util.UUID
import java.text.Normalizer
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import java.util.zip.ZipEntry
import java.util.zip.CRC32
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import java.io.StringReader
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.documentfile.provider.DocumentFile
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.Path
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Calendar
import java.util.TimeZone
import java.math.BigInteger
import kotlin.math.*


@Composable
internal fun ToolPage(tool: Tool, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(18.dp).verticalScroll(rememberScrollState())) {
        TextButton(onClick = onBack) { Text("← Categorías") }
        Text(tool.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text(tool.category, color = Color.Gray, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        when (tool.id) {
            "timer" -> StopwatchTool()
            "units" -> UnitConverterTool()
            "text" -> TextAnalyzerTool()
            "textcase" -> TextCaseTool()
            "reverse" -> ReverseTextTool()
            "wordfreq" -> WordFrequencyTool()
            "base" -> BaseConverterTool()
            "calc" -> ScientificCalculatorTool()
            "percent" -> PercentageTool()
            "ratio" -> RatioTool()
            "roman" -> RomanNumeralTool()
            "prime" -> PrimeFactorTool()
            "fraction" -> FractionTool()
            "equation" -> EquationTool()
            "geometry" -> GeometryTool()
            "ohm" -> OhmTool()
            "density" -> DensityTool()
            "motion" -> MotionTool()
            "energy" -> EnergyTool()
            "pressure" -> PressureTool()
            "countdown" -> CountdownTool()
            "datediff" -> DateDifferenceTool()
            "timestamp" -> TimestampTool()
            "transfer" -> TransferTimeTool()
            "uuid" -> UuidTool()
            "random" -> RandomNumberTool()
            "slug" -> SlugTool()
            "textsort" -> TextSortTool()
            "regex" -> RegexTool()
            "contrast" -> ContrastTool()
            "jsonminify" -> JsonMinifyTool()
            "password" -> PasswordTool()
            "aes" -> AesTool()
            "morse" -> MorseTool()
            "caesar" -> CaesarTool()
            "charfreq" -> CharacterFrequencyTool()
            "dedupe" -> DedupeLinesTool()
            "textbinary" -> TextBinaryTool()
            "binarytext" -> BinaryTextTool()
            "hex" -> HexTool()
            "entities" -> HtmlEntitiesTool()
            "uriparse" -> UriParserTool()
            "filesize" -> FileSizeTool()
            "aspect" -> AspectRatioTool()
            "palette" -> PaletteTool()
            "cidr" -> CidrTool()
            "csv" -> CsvToJsonTool()
            "jwt" -> JwtDecoderTool()
            "crc" -> Crc32Tool()
            "sha512" -> Sha512Tool()
            "cmyk" -> CmykTool()
            "hsl" -> HslTool()
            "shadow" -> CssShadowTool()
            "stats" -> StatisticsTool()
            "vector" -> VectorTool()
            "matrix" -> MatrixTool()
            "factorial" -> FactorialTool()
            "fibonacci" -> FibonacciTool()
            "derivative" -> DerivativeTool()
            "integral" -> IntegralTool()
            "complex" -> ComplexTool()
            "graph" -> GraphTool()
            "matrix3" -> Matrix3Tool()
            "gcd" -> GcdTool()
            "linear" -> LinearSystemTool()
            "logarithm" -> LogarithmTool()
            "trigtriangle" -> TrigTriangleTool()
            "polynomial" -> PolynomialTool()
            "arithsum" -> ArithmeticSumTool()
            "flexbox" -> FlexboxTool()
            "cssgrid" -> CssGridTool()
            "transform" -> CssTransformTool()
            "jsonpath" -> JsonPathTool()
            "combinatorics" -> CombinatoricsTool()
            "modpow" -> ModularPowerTool()
            "sieve" -> PrimeSieveTool()
            "remainder" -> RemainderTool()
            "matrixinverse" -> MatrixInverseTool()
            "vectorangle" -> VectorAngleTool()
            "sector" -> SectorTool()
            "heron" -> HeronTool()
            "distance2d" -> Distance2dTool()
            "midpoint" -> MidpointTool()
            "slope" -> SlopeTool()
            "sphere" -> SphereTool()
            "cylinder" -> CylinderTool()
            "trapezoid" -> TrapezoidTool()
            "parallelogram" -> ParallelogramTool()
            "polygon" -> PolygonTool()
            "cone" -> ConeTool()
            "prism" -> PrismTool()
            "distance3d" -> Distance3dTool()
            "midpoint3d" -> Midpoint3dTool()
            "chord" -> ChordTool()
            "trianglealtitude" -> TriangleAltitudeTool()
            "dotproduct" -> DotProductTool()
            "crossproduct" -> CrossProductTool()
            "vectornormalize" -> VectorNormalizeTool()
            "vectorprojection" -> VectorProjectionTool()
            "triangleangles" -> TriangleAnglesTool()
            "cosinelaw" -> CosineLawTool()
            "sinelaw" -> SineLawTool()
            "circle" -> CircleTool()
            "rectdiag" -> RectangleDiagonalTool()
            "distancepointline" -> DistancePointLineTool()
            "logbase" -> LogBaseTool()
            "scientificnotation" -> ScientificNotationTool()
            "binaryarith" -> BinaryArithmeticTool()
            "bitwise" -> BitwiseTool()
            "primerange" -> PrimeRangeTool()
            "lcm" -> LcmTool()
            "permutation" -> PermutationTool()
            "polynomialvalue" -> PolynomialValueTool()
            "quadraticroots" -> QuadraticRootsTool()
            "integerfactor" -> IntegerFactorTool()
            "vectorangle2d" -> VectorAngle2dTool()
            "triangleperimeter" -> TrianglePerimeterTool()
            "force" -> ForceTool()
            "work" -> WorkTool()
            "power" -> PowerTool()
            "momentum" -> MomentumTool()
            "wave" -> WaveTool()
            "heat" -> SpecificHeatTool()
            "kinetic" -> KineticEnergyTool()
            "potential" -> PotentialEnergyTool()
            "hooke" -> HookeTool()
            "buoyancy" -> BuoyancyTool()
            "pressure" -> PressureTool()
            "electricpower" -> ElectricPowerTool()
            "resistors" -> ResistorsTool()
            "lens" -> LensTool()
            "magnification" -> MagnificationTool()
            "halflife" -> HalfLifeTool()
            "divider" -> VoltageDividerTool()
            "frequencyperiod" -> FrequencyPeriodTool()
            "decibel" -> DecibelTool()
            "thermalexpansion" -> ThermalExpansionTool()
            "rctime" -> RcTimeTool()
            "capacitorenergy" -> CapacitorEnergyTool()
            "springenergy" -> SpringEnergyTool()
            "gravityfield" -> GravityFieldTool()
            "escapevelocity" -> EscapeVelocityTool()
            "orbitalspeed" -> OrbitalSpeedTool()
            "dayofyear" -> DayOfYearTool()
            "weeknumber" -> WeekNumberTool()
            "leapyear" -> LeapYearTool()
            "durationformat" -> DurationFormatTool()
            "businessdays" -> BusinessDaysTool()
            "timezone" -> TimeZoneTool()
            "dateformat" -> DateFormatTool()
            "dateaddmonths" -> DateAddMonthsTool()
            "workdayscount" -> WorkDaysCountTool()
            "countdowndate" -> CountdownDateTool()
            "pomodoro" -> PomodoroTool()
            "unicode" -> UnicodeTool()
            "querybuilder" -> QueryBuilderTool()
            "transition" -> CssTransitionTool()
            "regexreplace" -> RegexReplaceTool()
            "htmlescape" -> HtmlEscapeTool()
            "jsonstring" -> JsonStringTool()
            "queryparse" -> QueryParseTool()
            "markdown" -> MarkdownPreviewTool()
            "mediaquery" -> MediaQueryTool()
            "fontstack" -> FontStackTool()
            "opacity" -> OpacityTool()
            "cssborder" -> CssBorderTool()
            "colorconvert" -> ColorConvertTool()
            "colorblend" -> ColorBlendTool()
            "complementary" -> ComplementaryTool()
            "luminance" -> LuminanceTool()
            "temperaturecolor" -> TemperatureColorTool()
            "tintshade" -> TintShadeTool()
            "randomcolor" -> RandomColorTool()
            "coloralpha" -> ColorAlphaTool()
            "textcontrast" -> TextContrastTool()
            "colorchannels" -> ColorChannelsTool()
            "hexalpha" -> HexAlphaTool()
            "gradient" -> GradientTool()
            "boxshadow" -> BoxShadowTool()
            "textshadow" -> TextShadowTool()
            "outline" -> OutlineTool()
            "cssfilter" -> CssFilterTool()
            "aspectratio" -> AspectRatioTool()
            "objectfit" -> ObjectFitTool()
            "cssgap" -> CssGapTool()
            "zindex" -> ZIndexTool()
            "cssposition" -> CssPositionTool()
            "cssvariables" -> CssVariablesTool()
            "fontstyle" -> FontStyleTool()
            "lineheight" -> LineHeightTool()
            "letterspacing" -> LetterSpacingTool()
            "textdecoration" -> TextDecorationTool()
            "borderradius" -> BorderRadiusTool()
            "spacingcss" -> SpacingCssTool()
            "dimensionscss" -> DimensionsCssTool()
            "flexgrow" -> FlexGrowTool()
            "gridareas" -> GridAreasTool()
            "cursorcss" -> CursorCssTool()
            "sortlines" -> SortLinesTool()
            "reverselines" -> ReverseLinesTool()
            "removeblank" -> RemoveBlankLinesTool()
            "trimlines" -> TrimLinesTool()
            "wordfreq" -> WordFrequencyTool()
            "uniquewords" -> UniqueWordsTool()
            "caseconvert" -> CaseConvertTool()
            "snakecase" -> SnakeCaseTool()
            "kebabcase" -> KebabCaseTool()
            "palindrome" -> PalindromeTool()
            "textrepeat" -> TextRepeatTool()
            "lineprefix" -> LinePrefixTool()
            "extractemail" -> ExtractEmailTool()
            "extracturl" -> ExtractUrlTool()
            "sentencecount" -> SentenceCountTool()
            "textwrap" -> TextWrapTool()
            "spaces" -> SpacesTool()
            "removeaccents" -> RemoveAccentsTool()
            "rot13" -> Rot13Tool()
            "textsha" -> TextShaTool()
            "jsontoCsv" -> JsonToCsvTool()
            "csvdelimiter" -> CsvDelimiterTool()
            "markdowntable" -> MarkdownTableTool()
            "htmlminify" -> HtmlMinifyTool()
            "cssminify" -> CssMinifyTool()
            "jsonpointer" -> JsonPointerTool()
            "jsondiff" -> JsonDiffTool()
            "csvstats" -> CsvStatsTool()
            "csvtranspose" -> CsvTransposeTool()
            "jsonflatten" -> JsonFlattenTool()
            "macformat" -> MacFormatterTool()
            "ipv4binary" -> Ipv4BinaryTool()
            "ipv4hex" -> Ipv4HexTool()
            "ipclass" -> IpClassTool()
            "wildcard" -> WildcardTool()
            "iprange" -> IpRangeTool()
            "urlparts" -> UrlPartsTool()
            "portrange" -> PortRangeTool()
            "bandwidth" -> BandwidthTool()
            "urlcodec" -> UrlCodecTool()
            "extension" -> ExtensionTool()
            "filename" -> FilenameTool()
            "filesizeunits" -> FileSizeUnitsTool()
            "filemeta" -> FileMetaTool()
            "textviewer" -> TextViewerTool()
            "textstatsfile" -> TextStatsFileTool()
            "ziplist" -> ZipListTool()
            "base64file" -> Base64FileTool()
            "textfilecompare" -> TextFileCompareTool()
            "filesignature" -> FileSignatureTool()
            "angle" -> AngleTool()
            "pythagoras" -> PythagorasTool()
            "primecheck" -> PrimeCheckTool()
            "divisors" -> DivisorsTool()
            "binarycalc" -> BinaryCalculatorTool()
            "dateadd" -> DateAddTool()
            "weekday" -> WeekdayTool()
            "sql" -> SqlFormatterTool()
            "hmac" -> HmacTool()
            "base32" -> Base32Tool()
            "json" -> JsonFormatterTool()
            "color" -> ColorTool()
            "hash" -> HashTool()
            "base64" -> Base64Tool()
            "url" -> UrlTool()
            "notes" -> NotesTool()
            "pdf" -> PdfViewerTool()
            "files" -> FileExplorerTool()
            "archive" -> ArchiveTool()
            "qr" -> QrGeneratorTool()
            "qrread" -> QrReaderTool()
            "datauri" -> DataUriTool()
            "xml" -> XmlValidatorTool()
            "textcompare" -> TextCompareTool()
            "gradient" -> CssGradientTool()
            "mime" -> MimeTool()
            "gzip" -> GzipTool()
            "colormix" -> ColorMixTool()
            "radius" -> CssRadiusTool()
            "linenumber" -> LineNumberTool()
            "network" -> NetworkDiagnosticTool()
            "html" -> HtmlExecutorTool()
            "image" -> ImageEditorTool()
            "layers" -> LayerDrawingTool()
            "svg" -> SvgTool()
            "audio" -> AudioPlayerTool()
            "video" -> VideoPlayerTool()
            "imageinfo" -> ImageInfoTool()
            "pixelate" -> PixelateTool()
            "flip" -> ImageFlipTool()
            "crop" -> ImageCropTool()
            "bgremove" -> BackgroundRemovalTool()
            "vectorizer" -> RasterToSvgTool()
            "mediainfo" -> MediaInfoTool()
            "pdfinfo" -> PdfInfoTool()
            else -> {
                Text("Este módulo todavía no está implementado.", color = Ink)
                Spacer(Modifier.height(8.dp))
                Text("No se muestra como funcional hasta que sus operaciones estén listas.", color = Color.Gray, fontSize = 13.sp)
            }
        }
    }
}

@Composable
internal fun StopwatchTool() {
    var running by remember { mutableStateOf(false) }
    var accumulated by remember { mutableLongStateOf(0L) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(running) {
        while (running) {
            now = SystemClock.elapsedRealtime()
            delay(30)
        }
    }
    val elapsed = accumulated + if (running) now - startedAt else 0L
    val hundredths = (elapsed / 10) % 100
    val seconds = (elapsed / 1000) % 60
    val minutes = (elapsed / 60000) % 60
    val hours = elapsed / 3600000
    Spacer(Modifier.height(28.dp))
    Text(String.format(Locale.US, "%02d:%02d:%02d.%02d", hours, minutes, seconds, hundredths),
        fontSize = 32.sp, fontWeight = FontWeight.Medium, color = Ink)
    Spacer(Modifier.height(24.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = {
            if (running) { accumulated += SystemClock.elapsedRealtime() - startedAt; running = false }
            else { startedAt = SystemClock.elapsedRealtime(); running = true }
        }) { Text(if (running) "Pausar" else "Iniciar") }
        OutlinedButton(onClick = { running = false; accumulated = 0L; now = SystemClock.elapsedRealtime() }) { Text("Reiniciar") }
    }
}

@Composable
internal fun UnitConverterTool() {
    val groups = listOf("Longitud", "Área", "Masa", "Temperatura", "Volumen", "Velocidad", "Tiempo")
    var group by remember { mutableStateOf(groups[0]) }
    var amount by remember { mutableStateOf("1") }
    var from by remember { mutableStateOf("Metro") }
    var to by remember { mutableStateOf("Kilómetro") }
    val units = when (group) {
        "Longitud" -> listOf("Metro", "Kilómetro", "Centímetro", "Milímetro", "Milla", "Pie", "Pulgada")
        "Área" -> listOf("Metro cuadrado", "Kilómetro cuadrado", "Hectárea", "Centímetro cuadrado")
        "Masa" -> listOf("Kilogramo", "Gramo", "Miligramo", "Libra", "Onza")
        "Temperatura" -> listOf("Celsius", "Fahrenheit", "Kelvin")
        "Velocidad" -> listOf("Metro/segundo", "Kilómetro/hora", "Milla/hora", "Nudo")
        "Tiempo" -> listOf("Segundo", "Minuto", "Hora", "Día")
        else -> listOf("Litro", "Mililitro", "Metro cúbico", "Galón US")
    }
    LaunchedEffect(group) { from = units.first(); to = units.getOrElse(1) { units.first() } }
    val parsed = amount.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
    val result = parsed?.let { convertUnits(it, group, from, to) }
    Spacer(Modifier.height(10.dp))
    Text("Tipo de conversión", color = Ink, fontWeight = FontWeight.SemiBold)
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        groups.forEach { name ->
            FilterChip(selected = group == name, onClick = { group = name }, label = { Text(name, fontSize = 11.sp) })
        }
    }
    OutlinedTextField(amount, { amount = it }, Modifier.fillMaxWidth(), label = { Text("Cantidad") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
    Spacer(Modifier.height(8.dp))
    UnitPicker("De", units, from) { from = it }
    UnitPicker("A", units, to) { to = it }
    Spacer(Modifier.height(18.dp))
    Text("Resultado", color = Color.Gray)
    Text(result?.let { String.format(Locale.US, "%.10g", it) } ?: "Introduce un número válido",
        fontSize = 23.sp, fontWeight = FontWeight.SemiBold, color = Ink)
}

@Composable
internal fun UnitPicker(label: String, options: List<String>, selected: String, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) { Text("$label: $selected") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { item ->
                DropdownMenuItem(text = { Text(item) }, onClick = { onSelect(item); expanded = false })
            }
        }
    }
}

internal fun convertUnits(value: Double, group: String, from: String, to: String): Double {
    if (group == "Temperatura") {
        val c = when (from) { "Fahrenheit" -> (value - 32) * 5 / 9; "Kelvin" -> value - 273.15; else -> value }
        return when (to) { "Fahrenheit" -> c * 9 / 5 + 32; "Kelvin" -> c + 273.15; else -> c }
    }
    val factors = when (group) {
        "Longitud" -> mapOf("Metro" to 1.0, "Kilómetro" to 1000.0, "Centímetro" to .01, "Milímetro" to .001, "Milla" to 1609.344, "Pie" to .3048, "Pulgada" to .0254)
        "Área" -> mapOf("Metro cuadrado" to 1.0, "Kilómetro cuadrado" to 1_000_000.0, "Hectárea" to 10_000.0, "Centímetro cuadrado" to .0001)
        "Masa" -> mapOf("Kilogramo" to 1.0, "Gramo" to .001, "Miligramo" to .000001, "Libra" to .45359237, "Onza" to .028349523125)
        "Velocidad" -> mapOf("Metro/segundo" to 1.0, "Kilómetro/hora" to (1.0 / 3.6), "Milla/hora" to .44704, "Nudo" to .514444)
        "Tiempo" -> mapOf("Segundo" to 1.0, "Minuto" to 60.0, "Hora" to 3600.0, "Día" to 86400.0)
        else -> mapOf("Litro" to .001, "Mililitro" to .000001, "Metro cúbico" to 1.0, "Galón US" to .003785411784)
    }
    return value * (factors[from] ?: 1.0) / (factors[to] ?: 1.0)
}

@Composable
internal fun TextAnalyzerTool() {
    var input by remember { mutableStateOf("") }
    val words = remember(input) { Regex("\\S+").findAll(input).count() }
    val lines = remember(input) { if (input.isEmpty()) 0 else input.count { it == '\n' } + 1 }
    val sentences = remember(input) { Regex("[.!?]+").findAll(input).count() }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth().weight(1f, fill = false),
            label = { Text("Escribe o pega tu texto") }, minLines = 7)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Metric("Caracteres", input.length.toString())
            Metric("Palabras", words.toString())
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Metric("Líneas", lines.toString())
            Metric("Oraciones", sentences.toString())
        }
        OutlinedButton(onClick = { input = "" }, enabled = input.isNotEmpty()) { Text("Borrar texto") }
    }
}

@Composable
internal fun Metric(label: String, value: String) {
    Surface(color = Color.White, shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.width(135.dp).padding(13.dp)) {
            Text(label, color = Color.Gray, fontSize = 12.sp)
            Text(value, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
internal fun BaseConverterTool() {
    var value by remember { mutableStateOf("1010") }
    var base by remember { mutableIntStateOf(2) }
    val number = remember(value, base) { value.trim().toLongOrNull(base) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Base de entrada", color = Ink, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            listOf(2, 8, 10, 16).forEach { b ->
                FilterChip(selected = base == b, onClick = { base = b }, label = { Text("Base $b") })
            }
        }
        OutlinedTextField(value, { value = it.uppercase() }, Modifier.fillMaxWidth(),
            label = { Text("Número en base $base") }, singleLine = true)
        if (number == null) {
            Text("Número no válido para la base $base.", color = Color(0xFFB04D45))
        } else {
            listOf(2, 8, 10, 16).forEach { target ->
                Surface(color = Color.White, shape = RoundedCornerShape(10.dp)) {
                    Row(Modifier.fillMaxWidth().padding(13.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Base $target", color = Color.Gray)
                        Text(number.toString(target).uppercase(), color = Ink, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}


@Composable
internal fun ScientificCalculatorTool() {
    var expression by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<String?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(expression, { expression = it; result = null }, Modifier.fillMaxWidth(),
            label = { Text("Expresión") }, placeholder = { Text("Ej.: (12 + 8) * sqrt(9)") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("sin(", "cos(", "tan(", "sqrt(", "log(", "ln(", "π", "^", "(", ")").forEach { key ->
                OutlinedButton(onClick = { expression += key }, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 5.dp)) {
                    Text(key, fontSize = 11.sp)
                }
            }
        }
        Button(onClick = {
            result = try { formatNumber(ExpressionParser(expression).parse()) }
            catch (_: Exception) { "Expresión no válida" }
        }, enabled = expression.isNotBlank()) { Text("Calcular") }
        result?.let { Text("Resultado: $it", fontSize = 21.sp, fontWeight = FontWeight.SemiBold, color = Ink) }
        Text("Funciones: sin, cos, tan (grados), sqrt, log (base 10), ln y potencia ^.", fontSize = 12.sp, color = Color.Gray)
    }
}

internal fun formatNumber(value: Double): String {
    require(value.isFinite()) { "Resultado fuera del rango" }
    return if (value == value.toLong().toDouble()) value.toLong().toString()
    else String.format(Locale.US, "%.12g", value)
}

internal class ExpressionParser(private val source: String, private val variables: Map<String, Double> = emptyMap()) {
    private var pos = 0
    fun parse(): Double {
        val v = expression()
        skip()
        require(pos == source.length)
        return v
    }
    internal fun skip() { while (pos < source.length && source[pos].isWhitespace()) pos++ }
    internal fun eat(ch: Char): Boolean {
        skip()
        if (pos < source.length && source[pos] == ch) { pos++; return true }
        return false
    }
    internal fun expression(): Double {
        var x = term()
        while (true) x = when { eat('+') -> x + term(); eat('-') -> x - term(); else -> return x }
    }
    internal fun term(): Double {
        var x = unary()
        while (true) x = when { eat('*') -> x * unary(); eat('/') -> x / unary(); else -> return x }
    }
    internal fun power(): Double {
        val x = primary()
        return if (eat('^')) x.pow(unary()) else x
    }
    internal fun unary(): Double {
        if (eat('+')) return unary()
        if (eat('-')) return -unary()
        return power()
    }
    internal fun primary(): Double {
        skip()
        if (eat('(')) {
            val x = expression()
            require(eat(')'))
            return x
        }
        if (pos < source.length && source[pos] == 'π') { pos++; return PI }
        val start = pos
        while (pos < source.length && (source[pos].isDigit() || source[pos] == '.' || source[pos] == ',')) pos++
        if (pos > start) return source.substring(start, pos).replace(',', '.').toDouble()
        val wordStart = pos
        while (pos < source.length && source[pos].isLetter()) pos++
        val word = source.substring(wordStart, pos).lowercase()
        if (word == "pi") return PI
        if (word == "e") return E
        if (variables.containsKey(word)) return variables[word]!!
        require(word.isNotEmpty() && eat('('))
        val arg = expression()
        require(eat(')'))
        return when (word) {
            "sin" -> sin(Math.toRadians(arg))
            "cos" -> cos(Math.toRadians(arg))
            "tan" -> tan(Math.toRadians(arg))
            "sqrt" -> sqrt(arg)
            "log" -> log10(arg)
            "ln" -> ln(arg)
            else -> error("Función desconocida")
        }
    }
}

@Composable
internal fun JsonFormatterTool() {
    var source by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(source, { source = it }, Modifier.fillMaxWidth().weight(1f, fill = false),
            label = { Text("JSON de entrada") }, minLines = 5)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                try {
                    val trimmed = source.trim()
                    output = when {
                        trimmed.startsWith("{") -> org.json.JSONObject(trimmed).toString(2)
                        trimmed.startsWith("[") -> org.json.JSONArray(trimmed).toString(2)
                        else -> error("El JSON debe comenzar con { o [")
                    }
                    error = ""
                } catch (e: Exception) { output = ""; error = "JSON inválido: ${e.message ?: "revisa la sintaxis"}" }
            }, enabled = source.isNotBlank()) { Text("Formatear") }
            OutlinedButton(onClick = { source = ""; output = ""; error = "" }) { Text("Limpiar") }
        }
        if (error.isNotEmpty()) Text(error, color = Color(0xFFB04D45), fontSize = 12.sp)
        if (output.isNotEmpty()) {
            Text("Resultado", fontWeight = FontWeight.SemiBold, color = Ink)
            Text(output, color = Ink, fontSize = 12.sp)
        }
    }
}

@Composable
internal fun ColorTool() {
    var hex by remember { mutableStateOf("#B8756E") }
    val parsed = remember(hex) {
        try {
            val raw = hex.trim().removePrefix("#")
            val full = if (raw.length == 3) raw.map { "$it$it" }.joinToString("") else raw
            if (full.length != 6) null else full.toLong(16).toInt() or (0xFF shl 24)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(hex, { hex = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color hexadecimal") }, singleLine = true)
        if (parsed == null) Text("Usa un formato como #AABBCC o #ABC.", color = Color(0xFFB04D45))
        else {
            Box(Modifier.fillMaxWidth().height(100.dp).background(Color(parsed), RoundedCornerShape(14.dp)))
            val r = (parsed shr 16) and 255
            val g = (parsed shr 8) and 255
            val b = parsed and 255
            Text("HEX: #${String.format(Locale.US, "%02X%02X%02X", r, g, b)}", color = Ink)
            Text("RGB: $r, $g, $b", color = Ink)
            val hsl = rgbToHsl(r, g, b)
            Text("HSL: ${String.format(Locale.US, "%.1f°, %.1f%%, %.1f%%", hsl[0], hsl[1], hsl[2])}", color = Ink)
        }
    }
}


internal fun rgbToHsl(red: Int, green: Int, blue: Int): DoubleArray {
    val r = red / 255.0
    val g = green / 255.0
    val b = blue / 255.0
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val lightness = (max + min) / 2.0
    val saturation = if (delta == 0.0) 0.0 else delta / (1.0 - abs(2.0 * lightness - 1.0))
    val hue = when {
        delta == 0.0 -> 0.0
        max == r -> 60.0 * (((g - b) / delta) % 6.0)
        max == g -> 60.0 * ((b - r) / delta + 2.0)
        else -> 60.0 * ((r - g) / delta + 4.0)
    }
    return doubleArrayOf((hue + 360.0) % 360.0, saturation * 100.0, lightness * 100.0)
}


@Composable
internal fun HashTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }
    var fileResult by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            fileName = uri.lastPathSegment ?: "Archivo seleccionado"
            scope.launch {
                fileResult = "Calculando..."
                fileResult = withContext(Dispatchers.IO) {
                    try {
                        val digest = MessageDigest.getInstance("SHA-256")
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            val buffer = ByteArray(8192)
                            while (true) {
                                val count = stream.read(buffer)
                                if (count < 0) break
                                digest.update(buffer, 0, count)
                            }
                        } ?: error("No se pudo abrir el archivo")
                        digest.digest().joinToString("") { "%02x".format(it) }
                    } catch (e: Exception) {
                        "Error: ${e.message ?: "no se pudo leer el archivo"}"
                    }
                }
            }
        }
    }
    val digest = remember(input) {
        if (input.isEmpty()) "" else MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Calcular la huella de un texto o archivo sin subirlo a internet.", fontSize = 12.sp, color = Color.Gray)
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto de entrada") }, minLines = 4)
        Text("SHA-256 del texto", color = Color.Gray, fontSize = 12.sp)
        if (digest.isNotEmpty()) {
            Text(digest, color = Ink, fontSize = 13.sp)
            CopyTextButton(digest)
        }
        OutlinedButton(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Seleccionar archivo") }
        if (fileName.isNotEmpty()) {
            Text(fileName, color = Color.Gray, fontSize = 12.sp)
            Text(fileResult, color = Ink, fontSize = 13.sp)
            if (fileResult != "Calculando..." && !fileResult.startsWith("Error:")) CopyTextButton(fileResult)
        }
        Text("SHA-256 genera una huella de verificación, no cifra el contenido.", fontSize = 12.sp, color = Color.Gray)
    }
}

@Composable
internal fun Base64Tool() {
    var input by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(true) }
    val result = remember(input, mode) {
        try {
            if (mode) Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            else String(Base64.decode(input, Base64.DEFAULT), Charsets.UTF_8)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode, onClick = { mode = true }, label = { Text("Codificar") })
            FilterChip(selected = !mode, onClick = { mode = false }, label = { Text("Decodificar") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entrada") }, minLines = 4)
        Text("Resultado", color = Color.Gray, fontSize = 12.sp)
        Text(result ?: "Entrada Base64 inválida.", color = if (result == null) Color(0xFFB04D45) else Ink, fontSize = 13.sp)
        Text("Base64 no es cifrado ni protege información.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
internal fun UrlTool() {
    var input by remember { mutableStateOf("") }
    var encode by remember { mutableStateOf(true) }
    val result = remember(input, encode) {
        try {
            if (encode) URLEncoder.encode(input, "UTF-8")
            else URLDecoder.decode(input, "UTF-8")
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = encode, onClick = { encode = true }, label = { Text("Codificar") })
            FilterChip(selected = !encode, onClick = { encode = false }, label = { Text("Decodificar") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto o URL") }, minLines = 3)
        Text("Resultado", color = Color.Gray, fontSize = 12.sp)
        Text(result ?: "No se pudo procesar la entrada.", color = Ink, fontSize = 13.sp)
    }
}

 
@Composable
internal fun CopyTextButton(value: String) {
    val context = LocalContext.current
    OutlinedButton(onClick = {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Pixelbox Lite", value))
    }) { Text("Copiar resultado") }
}


private fun saveInUserDataFolder(context: Context, filename: String, mimeType: String, writer: (OutputStream) -> Unit): Boolean {
    val folder = context.getSharedPreferences("pixelbox_preferences", 0).getString("data_folder_uri", null) ?: return false
    val root = DocumentFile.fromTreeUri(context, Uri.parse(folder)) ?: return false
    val file = root.findFile(filename) ?: root.createFile(mimeType, filename) ?: return false
    val output = context.contentResolver.openOutputStream(file.uri) ?: return false
    output.use(writer)
    return true
}

private fun saveBitmapInUserDataFolder(context: Context, filename: String, bitmap: Bitmap): Boolean {
    return saveInUserDataFolder(context, filename, "image/png") { output ->
        check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) { "No se pudo codificar el PNG." }
    }
}

@Composable
internal fun NotesTool() {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri == null) {
            status = "Guardado cancelado."
        } else {
            status = try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(text) }
                    ?: error("No se pudo crear el archivo.")
                "Archivo guardado correctamente."
            } catch (e: Exception) {
                "Error al guardar: " + (e.message ?: "desconocido")
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(text, { text = it; status = "" }, Modifier.fillMaxWidth().heightIn(min = 220.dp),
            label = { Text("Tu nota") }, placeholder = { Text("Escribe aquí...") })
        Button(onClick = {
            try {
                if (saveInUserDataFolder(context, "Nota Pixelbox.txt", "text/plain") { it.write(text.toByteArray(Charsets.UTF_8)) }) {
                    status = "Nota guardada en la carpeta de datos."
                } else saveLauncher.launch("Nota Pixelbox.txt")
            } catch (e: Exception) { status = "Error al guardar: " + (e.message ?: "desconocido") }
        }, enabled = text.isNotBlank()) {
            Text("Guardar nota")
        }
        if (status.isNotEmpty()) Text(status, color = Color.Gray, fontSize = 12.sp)
        Text("Si configuraste una carpeta de datos, la nota se guarda allí; si no, Android te pide la ubicación.", color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun PdfViewerTool() {
    val context = LocalContext.current
    var uri by remember { mutableStateOf<Uri?>(null) }
    var pageIndex by remember { mutableIntStateOf(0) }
    var pageCount by remember { mutableIntStateOf(0) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var status by remember { mutableStateOf("Selecciona un documento PDF.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selected ->
        if (selected != null) {
            uri = selected
            pageIndex = 0
            status = "Abriendo documento..."
        }
    }
    LaunchedEffect(uri, pageIndex) {
        val selected = uri ?: return@LaunchedEffect
        try {
            val result = withContext(Dispatchers.IO) {
                context.contentResolver.openFileDescriptor(selected, "r")?.use { descriptor ->
                    PdfRenderer(descriptor).use { renderer ->
                        require(renderer.pageCount > 0) { "El PDF no contiene páginas." }
                        val index = pageIndex.coerceIn(0, renderer.pageCount - 1)
                        renderer.openPage(index).use { page ->
                            val scale = minOf(2.0, 1500.0 / maxOf(page.width, page.height))
                            val image = Bitmap.createBitmap(
                                (page.width * scale).toInt().coerceAtLeast(1),
                                (page.height * scale).toInt().coerceAtLeast(1),
                                Bitmap.Config.ARGB_8888
                            )
                            image.eraseColor(AndroidColor.WHITE)
                            page.render(image, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            Pair(renderer.pageCount, image)
                        }
                    }
                } ?: error("No se pudo abrir el PDF.")
            }
            pageCount = result.first
            bitmap = result.second
            status = ""
        } catch (e: Exception) {
            bitmap = null
            status = "No se pudo leer el PDF: " + (e.message ?: "archivo no compatible")
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("application/pdf")) }) { Text("Abrir PDF") }
        if (pageCount > 0) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { if (pageIndex > 0) pageIndex-- }, enabled = pageIndex > 0) { Text("Anterior") }
                Text("Página ${pageIndex + 1} de $pageCount", color = Ink, fontSize = 12.sp)
                OutlinedButton(onClick = { if (pageIndex < pageCount - 1) pageIndex++ }, enabled = pageIndex < pageCount - 1) { Text("Siguiente") }
            }
        }
        if (status.isNotEmpty()) Text(status, color = Color.Gray, fontSize = 12.sp)
        bitmap?.let { page ->
            Image(page.asImageBitmap(), contentDescription = "Página del documento PDF",
                modifier = Modifier.fillMaxWidth().heightIn(max = 650.dp))
        }
    }
}


@Composable
internal fun QrGeneratorTool() {
    var content by remember { mutableStateOf("") }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var error by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(content, { content = it; error = "" }, Modifier.fillMaxWidth(),
            label = { Text("Texto o enlace") }, minLines = 3)
        Button(onClick = {
            try {
                require(content.isNotBlank()) { "Escribe el contenido primero." }
                val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 512, 512)
                val image = Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888)
                for (y in 0 until matrix.height) {
                    for (x in 0 until matrix.width) {
                        image.setPixel(x, y, if (matrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
                    }
                }
                bitmap = image
                error = ""
            } catch (e: Exception) {
                bitmap = null
                error = e.message ?: "No se pudo generar el código."
            }
        }, enabled = content.isNotBlank()) { Text("Generar código QR") }
        if (error.isNotEmpty()) Text(error, color = Color(0xFFB04D45), fontSize = 12.sp)
        bitmap?.let { image ->
            Image(image.asImageBitmap(), contentDescription = "Código QR generado",
                modifier = Modifier.size(240.dp).align(Alignment.CenterHorizontally))
            Text("El QR se genera sin conexión.", color = Color.Gray, fontSize = 12.sp)
        }
    }
}


@Composable
internal fun TextCaseTool() {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { output = input.uppercase() }, enabled = input.isNotEmpty()) { Text("MAYÚSCULAS") }
            OutlinedButton(onClick = { output = input.lowercase() }, enabled = input.isNotEmpty()) { Text("minúsculas") }
        }
        OutlinedButton(onClick = {
            output = input.split(" ").joinToString(" ") { word ->
                word.lowercase().replaceFirstChar { it.titlecase() }
            }
        }, enabled = input.isNotEmpty()) { Text("Tipo título") }
        if (output.isNotEmpty()) {
            Text(output, color = Ink)
            CopyTextButton(output)
        }
    }
}

@Composable
internal fun ReverseTextTool() {
    var input by remember { mutableStateOf("") }
    val output = remember(input) { input.reversed() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto original") }, minLines = 4)
        Text("Resultado", color = Color.Gray, fontSize = 12.sp)
        Text(output, color = Ink)
        if (input.isNotEmpty()) CopyTextButton(output)
    }
}

@Composable
internal fun PercentageTool() {
    var first by remember { mutableStateOf("15") }
    var second by remember { mutableStateOf("200") }
    val a = first.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
    val b = second.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Porcentaje de una cantidad", color = Ink, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Porcentaje (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Cantidad") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        if (a != null && b != null) {
            Text("$a% de $b = ${formatNumber(a * b / 100.0)}", color = Ink, fontSize = 19.sp)
            Text("Aumento del $a%: ${formatNumber(b * (1 + a / 100.0))}", color = Ink)
            Text("Disminución del $a%: ${formatNumber(b * (1 - a / 100.0))}", color = Ink)
            if (b != 0.0) Text("$a es el ${formatNumber(a / b * 100.0)}% de $b", color = Ink)
        } else Text("Introduce dos números válidos.", color = Color.Gray)
    }
}

@Composable
internal fun RatioTool() {
    var first by remember { mutableStateOf("24") }
    var second by remember { mutableStateOf("36") }
    val a = first.toLongOrNull()
    val b = second.toLongOrNull()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Primer número") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Segundo número") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (a != null && b != null && a != 0L && b != 0L && a != Long.MIN_VALUE && b != Long.MIN_VALUE) {
            val divisor = gcdLong(kotlin.math.abs(a), kotlin.math.abs(b))
            Text("Razón simplificada: ${a / divisor} : ${b / divisor}", color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            Text("Divisor común máximo: $divisor", color = Color.Gray)
        } else Text("Introduce dos enteros distintos de cero.", color = Color.Gray)
    }
}

internal fun gcdLong(a: Long, b: Long): Long {
    var x = a
    var y = b
    while (y != 0L) { val remainder = x % y; x = y; y = remainder }
    return x
}

@Composable
internal fun RomanNumeralTool() {
    var input by remember { mutableStateOf("2026") }
    val numeric = input.toIntOrNull()
    val roman = remember(input) { numeric?.takeIf { it in 1..3999 }?.let { toRoman(it) } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Número decimal o romano") }, singleLine = true)
        val result = if (numeric != null) roman ?: "Usa un número entre 1 y 3999." else input.takeIf { it.isNotBlank() }?.let { fromRoman(it)?.toString() ?: "Número romano inválido." }
        Text("Resultado: ${result ?: "Introduce un valor."}", color = Ink, fontSize = 20.sp)
    }
}

internal fun toRoman(number: Int): String {
    var n = number
    val values = listOf(1000 to "M", 900 to "CM", 500 to "D", 400 to "CD", 100 to "C", 90 to "XC", 50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I")
    val result = StringBuilder()
    values.forEach { (value, symbol) -> while (n >= value) { result.append(symbol); n -= value } }
    return result.toString()
}

internal fun fromRoman(text: String): Int? {
    val symbols = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100, 'D' to 500, 'M' to 1000)
    if (text.isEmpty() || text.any { it !in symbols }) return null
    var total = 0
    for (i in text.indices) {
        val current = symbols[text[i]]!!
        val next = symbols[text.getOrNull(i + 1)] ?: 0
        total += if (current < next) -current else current
    }
    return total.takeIf { it in 1..3999 && toRoman(it) == text }
}

@Composable
internal fun PrimeFactorTool() {
    var input by remember { mutableStateOf("360") }
    val number = input.toLongOrNull()
    val factors = remember(number) { number?.takeIf { it in 2..1_000_000_000_000L }?.let { primeFactors(it) } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entero entre 2 y 1 billón") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        Text(factors?.joinToString(" × ") ?: "Introduce un entero dentro del rango.", color = Ink, fontSize = 20.sp)
    }
}

internal fun primeFactors(number: Long): List<Long> {
    var n = number
    val factors = mutableListOf<Long>()
    while (n % 2L == 0L) { factors.add(2L); n /= 2L }
    var divisor = 3L
    while (divisor <= n / divisor) {
        while (n % divisor == 0L) { factors.add(divisor); n /= divisor }
        divisor += 2L
    }
    if (n > 1L) factors.add(n)
    return factors
}


@Composable
internal fun NetworkDiagnosticTool() {
    val context = LocalContext.current
    var details by remember { mutableStateOf(readNetworkDetails(context)) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Estado de conectividad del dispositivo", color = Ink, fontWeight = FontWeight.SemiBold)
        Button(onClick = { details = readNetworkDetails(context) }) { Text("Actualizar diagnóstico") }
        details.forEach { line ->
            Surface(color = Color.White, shape = RoundedCornerShape(10.dp)) {
                Text(line, Modifier.fillMaxWidth().padding(13.dp), color = Ink, fontSize = 13.sp)
            }
        }
        Text("Solo consulta el estado de conexión del sistema. No captura tráfico ni inspecciona otros dispositivos.", color = Color.Gray, fontSize = 12.sp)
    }
}

internal fun readNetworkDetails(context: Context): List<String> {
    val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val network = manager.activeNetwork
        ?: return listOf("Conexión: sin red activa", "Internet validado: no")
    val caps = manager.getNetworkCapabilities(network)
        ?: return listOf("Conexión: estado no disponible")
    val transports = mutableListOf<String>()
    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) transports.add("Wi-Fi")
    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) transports.add("Datos móviles")
    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) transports.add("Ethernet")
    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH)) transports.add("Bluetooth")
    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) transports.add("VPN")
    return listOf(
        "Transporte: " + (transports.joinToString(", ").ifEmpty { "Otro" }),
        "Internet disponible: " + if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) "sí" else "no",
        "Internet validado por Android: " + if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) "sí" else "no",
        "Conexión medida: " + if (manager.isActiveNetworkMetered) "sí" else "no",
        "Red restringida: " + if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_RESTRICTED)) "no" else "sí"
    )
}


@Composable
internal fun ImageEditorTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var image by remember { mutableStateOf<Bitmap?>(null) }
    var original by remember { mutableStateOf<Bitmap?>(null) }
    var resizeWidth by remember { mutableStateOf("") }
    var resizeHeight by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Selecciona una imagen para editarla.") }
    val openPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                status = "Cargando imagen..."
                val loaded = withContext(Dispatchers.IO) {
                    try {
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                        var sample = 1
                        while (bounds.outWidth / sample > 1800 || bounds.outHeight / sample > 1800) sample *= 2
                        val options = BitmapFactory.Options().apply { inSampleSize = sample }
                        val decoded = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                            ?: error("No se pudo leer la imagen.")
                        Pair(decoded, "Imagen cargada: ${decoded.width} × ${decoded.height}")
                    } catch (e: Exception) {
                        Pair(null, "Error al abrir la imagen: " + (e.message ?: "formato no compatible"))
                    }
                }
                loaded.first?.let {
                    image = it
                    original = it
                    resizeWidth = it.width.toString()
                    resizeHeight = it.height.toString()
                }
                status = loaded.second
            }
        }
    }
    val savePicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        val current = image
        if (uri != null && current != null) {
            status = try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    if (!current.compress(Bitmap.CompressFormat.PNG, 100, stream)) error("No se pudo exportar.")
                } ?: error("No se pudo crear el archivo.")
                "Imagen PNG guardada."
            } catch (e: Exception) { "Error al guardar: " + (e.message ?: "desconocido") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { openPicker.launch(arrayOf("image/*")) }) { Text("Abrir imagen") }
        if (image != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = {
                    image = image?.let { source ->
                        val matrix = Matrix().apply { postRotate(90f) }
                        Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
                    }
                }) { Text("Girar 90°") }
                OutlinedButton(onClick = {
                    image = image?.let { source ->
                        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                        val paint = Paint().apply {
                            colorFilter = ColorMatrixColorFilter(ColorMatrix().apply { setSaturation(0f) })
                        }
                        AndroidCanvas(output).drawBitmap(source, 0f, 0f, paint)
                        output
                    }
                }) { Text("Blanco y negro") }
                OutlinedButton(onClick = {
                    image = image?.let { source ->
                        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                        val invert = ColorMatrix(floatArrayOf(
                            -1f, 0f, 0f, 0f, 255f,
                            0f, -1f, 0f, 0f, 255f,
                            0f, 0f, -1f, 0f, 255f,
                            0f, 0f, 0f, 1f, 0f
                        ))
                        AndroidCanvas(output).drawBitmap(source, 0f, 0f, Paint().apply { colorFilter = ColorMatrixColorFilter(invert) })
                        output
                    }
                }) { Text("Invertir") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = { image = original }) { Text("Restaurar") }
                Button(onClick = { if (image?.let { saveBitmapInUserDataFolder(context, "Pixelbox-imagen.png", it) } != true) savePicker.launch("Pixelbox-imagen.png") }) { Text("Guardar PNG") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(resizeWidth, { resizeWidth = it }, Modifier.weight(1f), label = { Text("Ancho px") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
                OutlinedTextField(resizeHeight, { resizeHeight = it }, Modifier.weight(1f), label = { Text("Alto px") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            }
            OutlinedButton(onClick = {
                val w = resizeWidth.toIntOrNull()
                val h = resizeHeight.toIntOrNull()
                if (w != null && h != null && w in 1..4096 && h in 1..4096 && w.toLong() * h <= 16_000_000L) {
                    image = image?.let { Bitmap.createScaledBitmap(it, w, h, true) }
                    status = "Tamaño de imagen actualizado."
                } else status = "Dimensiones no válidas. Máximo 4096 × 4096 y 16 megapíxeles."
            }, enabled = image != null) { Text("Cambiar tamaño") }
            image?.let { current ->
                Image(current.asImageBitmap(), contentDescription = "Vista previa de imagen",
                    modifier = Modifier.fillMaxWidth().heightIn(max = 430.dp))
                Text("${current.width} × ${current.height} px", color = Color.Gray, fontSize = 12.sp)
            }
        }
        Text(status, color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun AudioPlayerTool() {
    val context = LocalContext.current
    val player = remember { MediaPlayer() }
    var prepared by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Selecciona un archivo de audio.") }
    var fileName by remember { mutableStateOf("") }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                player.reset()
                prepared = false
                playing = false
                fileName = uri.lastPathSegment ?: "Audio seleccionado"
                player.setDataSource(context, uri)
                player.setOnPreparedListener {
                    prepared = true
                    status = "Audio listo."
                }
                player.setOnCompletionListener {
                    playing = false
                    status = "Reproducción terminada."
                }
                player.setOnErrorListener { _, _, _ ->
                    prepared = false
                    playing = false
                    status = "No se pudo reproducir este formato."
                    true
                }
                status = "Cargando audio..."
                player.prepareAsync()
            } catch (e: Exception) {
                prepared = false
                playing = false
                status = "Error: " + (e.message ?: "archivo no compatible")
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(onClick = { picker.launch(arrayOf("audio/*")) }) { Text("Seleccionar audio") }
        if (fileName.isNotEmpty()) Text(fileName, color = Ink, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (prepared) {
                    if (player.isPlaying) { player.pause(); playing = false }
                    else { player.start(); playing = true; status = "Reproduciendo." }
                }
            }, enabled = prepared) { Text(if (playing) "Pausar" else "Reproducir") }
            OutlinedButton(onClick = {
                if (prepared) { player.pause(); player.seekTo(0); playing = false; status = "Audio detenido." }
            }, enabled = prepared) { Text("Volver al inicio") }
        }
        Text(status, color = Color.Gray, fontSize = 12.sp)
        Text("Reproductor local. No sube ni comparte el archivo.", color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun FileExplorerTool() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pixelbox_files", 0) }
    var folderUri by remember {
        mutableStateOf(prefs.getString("folder_uri", null)?.let { Uri.parse(it) })
    }
    var entries by remember { mutableStateOf<List<DocumentFile>>(emptyList()) }
    var status by remember { mutableStateOf("Selecciona una carpeta para explorar sus archivos.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                prefs.edit().putString("folder_uri", uri.toString()).apply()
                folderUri = uri
            } catch (e: Exception) {
                status = "No se pudo guardar el acceso a la carpeta."
            }
        }
    }
    LaunchedEffect(folderUri) {
        val root = folderUri?.let { DocumentFile.fromTreeUri(context, it) }
        entries = root?.listFiles()?.sortedWith(compareBy<DocumentFile> { !it.isDirectory }.thenBy { it.name?.lowercase() ?: "" }) ?: emptyList()
        status = if (root == null) "Selecciona una carpeta para comenzar." else "${entries.size} elementos encontrados."
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(folderUri) }) { Text(if (folderUri == null) "Elegir carpeta" else "Cambiar carpeta") }
        Text(status, color = Color.Gray, fontSize = 12.sp)
        if (entries.isEmpty() && folderUri != null) Text("La carpeta está vacía o Android no permite leer su contenido.", color = Color.Gray)
        entries.forEach { item ->
            Surface(color = Color.White, shape = RoundedCornerShape(10.dp)) {
                Row(
                    Modifier.fillMaxWidth().clickable {
                        if (!item.isDirectory) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(item.uri, item.type ?: "*/*")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "Abrir archivo"))
                            } catch (_: Exception) { status = "No hay una aplicación compatible para abrir este archivo." }
                        } else status = "Para explorar subcarpetas, selecciona esa carpeta desde el selector de Android."
                    }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (item.isDirectory) "CARPETA" else "ARCHIVO", color = Color(0xFF718CA8), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.name ?: "Sin nombre", color = Ink, fontSize = 13.sp, maxLines = 2)
                        Text(if (item.isDirectory) "Carpeta" else "${item.length()} bytes", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }
        }
        Text("El acceso se limita a la carpeta que selecciones. No se solicita permiso general de almacenamiento.", color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun SvgTool() {
    val context = LocalContext.current
    var source by remember { mutableStateOf("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"240\" height=\"160\" viewBox=\"0 0 240 160\">\n  <rect x=\"20\" y=\"20\" width=\"200\" height=\"120\" rx=\"16\" fill=\"#D5E1ED\"/>\n</svg>") }
    var report by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf(false) }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/svg+xml")) { uri ->
        if (uri != null) {
            report = try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(source) }
                    ?: error("No se pudo crear el archivo.")
                "SVG guardado."
            } catch (e: Exception) { "Error al guardar: " + (e.message ?: "desconocido") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(source, { source = it; report = "" }, Modifier.fillMaxWidth().heightIn(min = 230.dp),
            label = { Text("Código SVG") }, minLines = 9)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                report = try {
                    require(!source.contains("<!DOCTYPE", true) && !source.contains("<!ENTITY", true)) { "No se permite DTD ni entidades externas." }
                    val parser = Xml.newPullParser()
                    parser.setInput(StringReader(source))
                    var root = ""
                    var shapes = 0
                    while (parser.next() != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                        if (parser.eventType == org.xmlpull.v1.XmlPullParser.START_TAG) {
                            if (root.isEmpty()) root = parser.name
                            if (parser.name in listOf("path", "rect", "circle", "ellipse", "line", "polygon", "polyline")) shapes++
                        }
                    }
                    require(root == "svg") { "El elemento raíz debe ser <svg>." }
                    "SVG válido. Elementos gráficos detectados: $shapes."
                } catch (e: Exception) { "SVG no válido: " + (e.message ?: "error de sintaxis") }
            }, enabled = source.isNotBlank()) { Text("Validar SVG") }
            OutlinedButton(onClick = { save.launch("Pixelbox-dibujo.svg") }, enabled = source.isNotBlank()) { Text("Guardar SVG") }
            OutlinedButton(onClick = { preview = !preview }, enabled = source.isNotBlank()) { Text(if (preview) "Ocultar vista" else "Vista previa") }
        }
        if (report.isNotEmpty()) Text(report, color = Ink, fontSize = 12.sp)
        if (preview) {
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(240.dp).background(Color.White, RoundedCornerShape(10.dp)),
                factory = { viewContext ->
                    WebView(viewContext).apply {
                        settings.javaScriptEnabled = false
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.blockNetworkLoads = true
                    }
                },
                update = { it.loadDataWithBaseURL(null, "<html><body style='margin:0;padding:8px'>$source</body></html>", "text/html", "UTF-8", null) }
            )
        }
        Text("Editor SVG con validación y vista previa local sin acceso a la red.", color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun SettingsPage(
    fontScale: Float,
    onFontScale: (Float) -> Unit,
    palette: String,
    onPalette: (String) -> Unit,
    favorites: List<String>,
    dataFolder: String?,
    onPickDataFolder: () -> Unit,
    onImportFavorites: (List<String>) -> Unit,
    onClearData: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var message by remember { mutableStateOf("") }
    var customHex by remember { mutableStateOf("#B8756E") }
    var confirmClear by remember { mutableStateOf(false) }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            try {
                val data = org.json.JSONObject()
                    .put("version", 1)
                    .put("fontScale", fontScale.toDouble())
                    .put("palette", palette)
                    .put("favorites", org.json.JSONArray(favorites))
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(data.toString(2)) }
                    ?: error("No se pudo crear el archivo.")
                message = "Configuración exportada."
            } catch (e: Exception) { message = "Error al exportar: " + (e.message ?: "desconocido") }
        }
    }
    val importPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    ?: error("No se pudo leer el archivo.")
                val data = org.json.JSONObject(json)
                val scale = data.optDouble("fontScale", 1.0).toFloat().coerceIn(.85f, 1.3f)
                val rawPalette = data.optString("palette", "soft")
                val selectedPalette = if (rawPalette in listOf("soft", "lavender", "sage", "sand")) rawPalette else try { AndroidColor.parseColor(rawPalette); rawPalette } catch (_: Exception) { "soft" }
                val array = data.optJSONArray("favorites") ?: org.json.JSONArray()
                val imported = buildList {
                    for (i in 0 until array.length()) {
                        val id = array.optString(i)
                        if (catalog.any { it.id == id }) add(id)
                    }
                }
                onFontScale(scale)
                onPalette(selectedPalette)
                onImportFavorites(imported)
                message = "Configuración importada."
            } catch (e: Exception) { message = "Archivo de configuración no válido: " + (e.message ?: "error") }
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TextButton(onClick = onBack) { Text("← Volver") }
        Text("Ajustes", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Tamaño del texto: ${(fontScale * 100).toInt()}%", color = Ink)
        Slider(value = fontScale, onValueChange = onFontScale, valueRange = .85f..1.3f)
        Text("Paleta de colores", color = Ink, fontWeight = FontWeight.SemiBold)
        listOf("soft" to "Rojo y azul suave", "lavender" to "Lavanda", "sage" to "Salvia", "sand" to "Arena").forEach { option ->
            FilterChip(selected = palette == option.first, onClick = { onPalette(option.first) }, label = { Text(option.second) })
        }
        OutlinedTextField(customHex, { customHex = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color personalizado HEX") }, singleLine = true)
        OutlinedButton(onClick = {
            try { AndroidColor.parseColor(customHex); onPalette(customHex) ; message = "Color personalizado aplicado." }
            catch (_: Exception) { message = "Formato HEX no válido." }
        }) { Text("Aplicar color") }
        Divider()
        Text("Configuración", color = Ink, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { export.launch("Pixelbox-configuracion.json") }) { Text("Exportar") }
            OutlinedButton(onClick = { importPicker.launch(arrayOf("application/json", "text/*")) }) { Text("Importar") }
        }
        if (message.isNotEmpty()) Text(message, color = Color.Gray, fontSize = 12.sp)
        Divider()
        Text("Diagnóstico", color = Ink, fontWeight = FontWeight.SemiBold)
        Text("Versión de Android: ${Build.VERSION.RELEASE}", color = Ink, fontSize = 13.sp)
        Text("Nivel de API: ${Build.VERSION.SDK_INT}", color = Ink, fontSize = 13.sp)
        Text("Herramientas registradas: ${catalog.size}", color = Ink, fontSize = 13.sp)
        Text("Favoritos guardados: ${favorites.size}", color = Ink, fontSize = 13.sp)
        Text("Pixelbox Lite procesa las herramientas compatibles en el dispositivo. No necesita una cuenta.", color = Color.Gray, fontSize = 12.sp)
        Divider()
        Text("Permisos y privacidad", color = Ink, fontWeight = FontWeight.SemiBold)
        Text("• Estado de red: solo consulta el tipo de conexión y si Android valida Internet.", color = Color.Gray, fontSize = 12.sp)
        Text("• Archivos: el acceso se concede mediante el selector de documentos o carpetas de Android.", color = Color.Gray, fontSize = 12.sp)
        Text("• Audio: reproduce archivos seleccionados; no utiliza el micrófono.", color = Color.Gray, fontSize = 12.sp)
        Text("No se solicita ubicación, contactos, cámara ni acceso general al almacenamiento.", color = Color.Gray, fontSize = 12.sp)
        Divider()
        Text("Carpeta de datos de usuario", color = Ink, fontWeight = FontWeight.SemiBold)
        Text(if (dataFolder == null) "Todavía no hay una carpeta configurada." else "Carpeta de datos configurada. Las notas y algunas exportaciones de imagen se guardan allí; el resto usa el selector de Android.", color = Color.Gray, fontSize = 12.sp)
        OutlinedButton(onClick = onPickDataFolder) { Text(if (dataFolder == null) "Elegir carpeta" else "Cambiar carpeta") }
        Divider()
        OutlinedButton(onClick = { confirmClear = true }) { Text("Borrar configuración y favoritos") }
        Text("Los documentos que guardaste fuera de la aplicación no se borran.", color = Color.Gray, fontSize = 12.sp)
    }
    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Borrar datos de Pixelbox Lite") },
            text = { Text("Se borrarán favoritos, ajustes y el acceso guardado a la carpeta. Los archivos que guardaste fuera de la app permanecerán intactos.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearData()
                    confirmClear = false
                    message = "Configuración y favoritos borrados."
                }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancelar") } }
        )
    }
}


private val pixelPatterns = mapOf(
    "timer" to listOf("00100", "01110", "10001", "10101", "01110"),
    "units" to listOf("00100", "01110", "10101", "01110", "00100"),
    "text" to listOf("01110", "10001", "11111", "10001", "10001"),
    "textcase" to listOf("11010", "10101", "11111", "10101", "10101"),
    "reverse" to listOf("00111", "01000", "11111", "01000", "11100"),
    "wordfreq" to listOf("11111", "00000", "00010", "01000", "11111"),
    "base" to listOf("11010", "10101", "10101", "10101", "11010"),
    "calc" to listOf("00100", "00100", "11111", "00100", "00100"),
    "audioeditor" to listOf("00100", "10101", "10101", "10101", "00100"),
    "videoeditor" to listOf("11111", "10001", "10101", "11001", "11111"),
    "translator" to listOf("10001", "01010", "00100", "01010", "10001"),
    "percent" to listOf("11001", "11010", "00100", "01011", "10011"),
    "ratio" to listOf("10001", "00100", "11111", "00100", "10001"),
    "roman" to listOf("10001", "11011", "10101", "10001", "10001"),
    "prime" to listOf("11110", "10001", "11110", "10000", "10000"),
    "fraction" to listOf("00010", "00100", "01110", "00100", "01000"),
    "equation" to listOf("10001", "00110", "01100", "00110", "10001"),
    "geometry" to listOf("00100", "01110", "10101", "11111", "10001"),
    "ohm" to listOf("00100", "01010", "10001", "01010", "00100"),
    "density" to listOf("00100", "01010", "10001", "11111", "00100"),
    "motion" to listOf("10000", "11000", "11100", "11110", "11111"),
    "energy" to listOf("00010", "00110", "01100", "11000", "10000"),
    "pressure" to listOf("11111", "00000", "00001", "10010", "11111"),
    "countdown" to listOf("11001", "10010", "00100", "01001", "10011"),
    "datediff" to listOf("11111", "10001", "10101", "10001", "11111"),
    "timestamp" to listOf("00100", "01110", "10101", "00100", "00100"),
    "transfer" to listOf("11000", "01100", "00110", "00011", "00001"),
    "uuid" to listOf("10001", "11111", "10101", "11111", "10001"),
    "random" to listOf("10101", "01110", "11111", "01110", "10101"),
    "slug" to listOf("10000", "10000", "11110", "00010", "00010"),
    "textsort" to listOf("11111", "00100", "00100", "00100", "11111"),
    "regex" to listOf("11001", "00110", "01100", "00110", "11001"),
    "contrast" to listOf("11111", "00000", "01110", "00000", "11111"),
    "jsonminify" to listOf("01110", "01010", "01010", "01010", "01110"),
    "password" to listOf("01110", "10001", "11111", "11011", "11111"),
    "aes" to listOf("11111", "10001", "11011", "10101", "11111"),
    "morse" to listOf("10101", "10101", "11111", "10101", "10101"),
    "caesar" to listOf("00100", "01110", "10001", "01110", "00100"),
    "charfreq" to listOf("10101", "10101", "10101", "10101", "11111"),
    "dedupe" to listOf("11111", "01010", "00100", "01010", "11111"),
    "textbinary" to listOf("10001", "11001", "10101", "10011", "10001"),
    "binarytext" to listOf("11111", "00100", "01110", "00100", "11111"),
    "hex" to listOf("00100", "01010", "11111", "01010", "00100"),
    "entities" to listOf("11111", "00100", "01010", "00100", "11111"),
    "uriparse" to listOf("10001", "11011", "00100", "11011", "10001"),
    "filesize" to listOf("11111", "00001", "00111", "00001", "11111"),
    "aspect" to listOf("10101", "10001", "11111", "10001", "10101"),
    "palette" to listOf("01110", "10101", "11011", "10101", "01110"),
    "cidr" to listOf("10001", "01110", "00100", "01110", "10001"),
    "csv" to listOf("10001", "11111", "00100", "11111", "10001"),
    "jwt" to listOf("11011", "10001", "11111", "10001", "11011"),
    "crc" to listOf("01110", "10001", "10111", "10000", "01110"),
    "sha512" to listOf("10001", "11111", "01010", "11111", "10001"),
    "cmyk" to listOf("10101", "01110", "10101", "01110", "10101"),
    "hsl" to listOf("11011", "10001", "10101", "10001", "11011"),
    "shadow" to listOf("11111", "10000", "10110", "00010", "11111"),
    "complex" to listOf("10101", "00100", "01110", "00100", "10101"),
    "graph" to listOf("10001", "10010", "10100", "11000", "11111"),
    "matrix3" to listOf("11111", "10101", "11111", "10101", "11111"),
    "stats" to listOf("10101", "10101", "11111", "00100", "00100"),
    "vector" to listOf("10001", "11011", "01110", "00100", "00100"),
    "matrix" to listOf("11111", "10101", "11011", "10101", "11111"),
    "factorial" to listOf("11111", "10000", "11110", "10000", "10000"),
    "fibonacci" to listOf("10101", "01110", "00100", "01110", "10101"),
    "derivative" to listOf("00100", "01110", "11111", "00100", "00100"),
    "integral" to listOf("10001", "10001", "01010", "01010", "00100"),
    "html" to listOf("10101", "11111", "10001", "11111", "10101"),
    "files" to listOf("11110", "10001", "11111", "10001", "11111"),
    "archive" to listOf("11111", "10001", "11111", "10101", "11111"),
    "angle" to listOf("00100", "01110", "10001", "11111", "00100"),
    "pythagoras" to listOf("10001", "11001", "10101", "10011", "11111"),
    "primecheck" to listOf("11111", "10001", "11111", "10001", "11111"),
    "divisors" to listOf("11011", "10001", "01110", "10001", "11011"),
    "binarycalc" to listOf("11011", "10001", "11011", "10001", "11011"),
    "dateadd" to listOf("11111", "10001", "10001", "10001", "11111"),
    "weekday" to listOf("11111", "10101", "10101", "10101", "11111"),
    "sql" to listOf("11111", "10001", "01110", "10001", "11111"),
    "hmac" to listOf("10001", "11011", "10101", "11011", "10001"),
    "base32" to listOf("10101", "11111", "01010", "11111", "10101"),
    "pdf" to listOf("11111", "10001", "11110", "10000", "10000"),
    "image" to listOf("11111", "10001", "10101", "10011", "11111"),
    "layers" to listOf("11111", "10101", "00100", "10101", "11111"),
    "svg" to listOf("11111", "10000", "11110", "00001", "11110"),
    "audio" to listOf("10001", "11011", "11111", "11011", "10001"),
    "video" to listOf("11110", "10011", "10101", "10011", "11110"),
    "logbase" to listOf("11111", "00000", "00101", "00010", "11111"),
    "scientificnotation" to listOf("11111", "00000", "00101", "00011", "11111"),
    "binaryarith" to listOf("11111", "00000", "00101", "00100", "11111"),
    "bitwise" to listOf("10001", "01010", "00100", "01010", "10001"),
    "primerange" to listOf("11111", "00000", "00101", "00101", "11111"),
    "lcm" to listOf("11111", "00000", "00101", "00110", "11111"),
    "permutation" to listOf("11111", "00000", "00101", "00111", "11111"),
    "polynomialvalue" to listOf("11111", "00000", "00101", "01000", "11111"),
    "quadraticroots" to listOf("11111", "00000", "00101", "01001", "11111"),
    "integerfactor" to listOf("11111", "00000", "00101", "01010", "11111"),
    "jsontoCsv" to listOf("11111", "00000", "00100", "11000", "11111"),
    "csvdelimiter" to listOf("11111", "00000", "00101", "01011", "11111"),
    "markdowntable" to listOf("11111", "00000", "00100", "11001", "11111"),
    "htmlminify" to listOf("11111", "00000", "00100", "11010", "11111"),
    "cssminify" to listOf("11111", "00000", "00100", "11011", "11111"),
    "jsonpointer" to listOf("11111", "00000", "00100", "11100", "11111"),
    "jsondiff" to listOf("11111", "00000", "00100", "11101", "11111"),
    "csvstats" to listOf("11111", "00000", "00100", "11110", "11111"),
    "csvtranspose" to listOf("11111", "00000", "00100", "11111", "11111"),
    "jsonflatten" to listOf("11111", "00000", "00101", "00000", "11111"),
    "colorblend" to listOf("11111", "00000", "00100", "01110", "11111"),
    "complementary" to listOf("11111", "00000", "00101", "00001", "11111"),
    "luminance" to listOf("11111", "00000", "00100", "01111", "11111"),
    "temperaturecolor" to listOf("00100", "01110", "11111", "01110", "00100"),
    "tintshade" to listOf("11111", "00000", "00100", "10000", "11111"),
    "randomcolor" to listOf("11111", "00000", "00100", "10001", "11111"),
    "coloralpha" to listOf("11111", "00000", "00100", "10010", "11111"),
    "textcontrast" to listOf("11111", "00000", "00100", "10011", "11111"),
    "colorchannels" to listOf("11111", "00000", "00100", "10100", "11111"),
    "hexalpha" to listOf("11111", "00000", "00100", "10101", "11111"),
    "fontstyle" to listOf("11111", "00000", "00100", "00101", "11111"),
    "lineheight" to listOf("11111", "00000", "00100", "00110", "11111"),
    "letterspacing" to listOf("11111", "00000", "00100", "00111", "11111"),
    "textdecoration" to listOf("11111", "00000", "00100", "01000", "11111"),
    "borderradius" to listOf("01110", "10001", "10000", "10001", "01110"),
    "spacingcss" to listOf("11111", "00000", "00100", "10110", "11111"),
    "dimensionscss" to listOf("11111", "00000", "00100", "01001", "11111"),
    "flexgrow" to listOf("11111", "00000", "00100", "01010", "11111"),
    "gridareas" to listOf("11111", "00000", "00100", "01011", "11111"),
    "cursorcss" to listOf("11111", "00000", "00100", "01100", "11111"),
    "textrepeat" to listOf("11111", "00000", "00011", "11011", "11111"),
    "lineprefix" to listOf("11111", "00000", "00011", "11100", "11111"),
    "extractemail" to listOf("11111", "00000", "00011", "11101", "11111"),
    "extracturl" to listOf("11111", "00000", "00100", "01101", "11111"),
    "sentencecount" to listOf("11111", "00000", "00011", "11110", "11111"),
    "textwrap" to listOf("11111", "00000", "00011", "11111", "11111"),
    "spaces" to listOf("11111", "00000", "00100", "00000", "11111"),
    "removeaccents" to listOf("11111", "00000", "00100", "00001", "11111"),
    "rot13" to listOf("11111", "00000", "00100", "00010", "11111"),
    "textsha" to listOf("11111", "00000", "00100", "00011", "11111"),
    "dayofyear" to listOf("11111", "00000", "00011", "10001", "11111"),
    "weeknumber" to listOf("11111", "00000", "00011", "10010", "11111"),
    "leapyear" to listOf("11111", "00000", "00011", "10011", "11111"),
    "durationformat" to listOf("11111", "00000", "00011", "10100", "11111"),
    "businessdays" to listOf("11111", "00000", "00011", "10101", "11111"),
    "timezone" to listOf("11111", "00000", "00011", "10110", "11111"),
    "dateformat" to listOf("11111", "00000", "00011", "10111", "11111"),
    "dateaddmonths" to listOf("11111", "00000", "00100", "10111", "11111"),
    "workdayscount" to listOf("11111", "00000", "00011", "11000", "11111"),
    "countdowndate" to listOf("01110", "10001", "10101", "10001", "01110"),
    "divider" to listOf("11111", "00000", "00011", "01000", "11111"),
    "frequencyperiod" to listOf("11111", "00000", "00011", "01001", "11111"),
    "decibel" to listOf("11111", "00000", "00011", "01010", "11111"),
    "thermalexpansion" to listOf("11111", "00000", "00100", "00100", "11111"),
    "rctime" to listOf("11111", "00000", "00011", "01011", "11111"),
    "capacitorenergy" to listOf("11111", "00000", "00011", "01100", "11111"),
    "springenergy" to listOf("10101", "01010", "10101", "01010", "10101"),
    "gravityfield" to listOf("11111", "00000", "00011", "11001", "11111"),
    "escapevelocity" to listOf("00100", "01100", "11100", "01100", "00100"),
    "orbitalspeed" to listOf("11111", "00000", "00011", "11010", "11111"),
    "cssvariables" to listOf("11111", "00000", "00011", "00111", "11111"),
    "gradient" to listOf("11111", "10001", "01010", "00100", "11111"),
    "boxshadow" to listOf("11111", "00000", "00010", "11111", "11111"),
    "textshadow" to listOf("11111", "00000", "00011", "00000", "11111"),
    "outline" to listOf("11111", "00000", "00011", "00001", "11111"),
    "cssfilter" to listOf("11111", "00000", "00011", "01101", "11111"),
    "aspectratio" to listOf("11111", "00000", "00011", "00010", "11111"),
    "objectfit" to listOf("11111", "00000", "00011", "00011", "11111"),
    "cssgap" to listOf("11111", "00000", "00011", "00100", "11111"),
    "zindex" to listOf("11111", "00010", "00100", "01000", "11111"),
    "cssposition" to listOf("11111", "00000", "00011", "00101", "11111"),
    "vectorangle2d" to listOf("11111", "00000", "00011", "00110", "11111"),
    "triangleperimeter" to listOf("00100", "01110", "10101", "11111", "00100"),
    "dotproduct" to listOf("11111", "00000", "00010", "11101", "11111"),
    "crossproduct" to listOf("11111", "00000", "00010", "10011", "11111"),
    "vectornormalize" to listOf("11111", "00000", "00010", "10100", "11111"),
    "vectorprojection" to listOf("11111", "00000", "00010", "10101", "11111"),
    "triangleangles" to listOf("11111", "00000", "00010", "10110", "11111"),
    "cosinelaw" to listOf("11111", "00000", "00010", "10111", "11111"),
    "sinelaw" to listOf("11111", "00000", "00010", "11000", "11111"),
    "circle" to listOf("01110", "10001", "10001", "10001", "01110"),
    "rectdiag" to listOf("11111", "00000", "00010", "11001", "11111"),
    "distancepointline" to listOf("11111", "00000", "00010", "11010", "11111"),
    "extension" to listOf("11111", "00000", "00001", "11011", "11111"),
    "filename" to listOf("11111", "00000", "00010", "01010", "11111"),
    "filesizeunits" to listOf("11111", "00000", "00010", "01011", "11111"),
    "filemeta" to listOf("11111", "00000", "00010", "01100", "11111"),
    "textviewer" to listOf("11111", "00000", "00010", "01101", "11111"),
    "textstatsfile" to listOf("11111", "00000", "00010", "01110", "11111"),
    "ziplist" to listOf("11111", "00000", "00010", "01111", "11111"),
    "base64file" to listOf("11111", "00000", "00010", "10000", "11111"),
    "textfilecompare" to listOf("11111", "00000", "00010", "11011", "11111"),
    "filesignature" to listOf("11111", "10001", "10111", "10001", "11111"),
    "macformat" to listOf("11111", "00000", "00001", "11111", "11111"),
    "ipv4binary" to listOf("11111", "00000", "00010", "00000", "11111"),
    "ipv4hex" to listOf("11111", "00000", "00010", "00001", "11111"),
    "ipclass" to listOf("11111", "00000", "00010", "00010", "11111"),
    "wildcard" to listOf("11111", "00000", "00010", "10001", "11111"),
    "iprange" to listOf("11111", "00000", "00010", "00011", "11111"),
    "urlparts" to listOf("11111", "00000", "00010", "00100", "11111"),
    "portrange" to listOf("11111", "00000", "00010", "10010", "11111"),
    "bandwidth" to listOf("11111", "00000", "00010", "00101", "11111"),
    "urlcodec" to listOf("11111", "00000", "00010", "00110", "11111"),
    "sortlines" to listOf("11111", "00000", "00001", "11001", "11111"),
    "reverselines" to listOf("11111", "00000", "00010", "00111", "11111"),
    "removeblank" to listOf("11111", "00000", "00001", "11010", "11111"),
    "trimlines" to listOf("11111", "10000", "10000", "10000", "11111"),
    "wordfreq" to listOf("10101", "11111", "00000", "11111", "10101"),
    "uniquewords" to listOf("11111", "10101", "10001", "10101", "11111"),
    "caseconvert" to listOf("11111", "10001", "11111", "10001", "10001"),
    "snakecase" to listOf("10001", "10001", "01010", "00100", "00100"),
    "kebabcase" to listOf("10001", "10001", "11111", "10001", "10001"),
    "palindrome" to listOf("11111", "00000", "00010", "11100", "11111"),
    "kinetic" to listOf("11111", "00000", "00001", "01111", "11111"),
    "potential" to listOf("11111", "00000", "00001", "10000", "11111"),
    "hooke" to listOf("11111", "00000", "00001", "10001", "11111"),
    "buoyancy" to listOf("11111", "00000", "00010", "11110", "11111"),
    "pressure" to listOf("10101", "01010", "11111", "01010", "10101"),
    "electricpower" to listOf("11111", "00000", "00011", "01110", "11111"),
    "resistors" to listOf("11111", "00000", "00001", "10011", "11111"),
    "lens" to listOf("11111", "00000", "00001", "11100", "11111"),
    "magnification" to listOf("11111", "00000", "00001", "10100", "11111"),
    "halflife" to listOf("11111", "00000", "00001", "10101", "11111"),
    "regexreplace" to listOf("11111", "00000", "00010", "01001", "11111"),
    "htmlescape" to listOf("11111", "00000", "00001", "01000", "11111"),
    "jsonstring" to listOf("11111", "00000", "00001", "01001", "11111"),
    "queryparse" to listOf("10001", "11111", "10001", "11111", "10001"),
    "markdown" to listOf("11111", "10100", "11110", "10100", "10100"),
    "mediaquery" to listOf("11111", "00000", "00001", "01010", "11111"),
    "fontstack" to listOf("11111", "00100", "00100", "00100", "00100"),
    "opacity" to listOf("11111", "00000", "00001", "10110", "11111"),
    "cssborder" to listOf("11111", "00000", "00001", "01011", "11111"),
    "colorconvert" to listOf("11111", "00000", "00001", "01100", "11111"),
    "trapezoid" to listOf("11111", "10001", "10001", "01010", "00100"),
    "parallelogram" to listOf("01111", "10001", "10001", "10001", "11110"),
    "polygon" to listOf("11111", "00000", "00001", "00011", "11111"),
    "cone" to listOf("00100", "01010", "10001", "10001", "11111"),
    "prism" to listOf("11111", "00000", "00001", "00100", "11111"),
    "distance3d" to listOf("11111", "00000", "00001", "01101", "11111"),
    "midpoint3d" to listOf("11111", "00000", "00001", "00101", "11111"),
    "chord" to listOf("11111", "00000", "00001", "00110", "11111"),
    "trianglealtitude" to listOf("11111", "00000", "00001", "10111", "11111"),
    "distance2d" to listOf("11111", "00000", "00001", "00000", "11111"),
    "midpoint" to listOf("11111", "00000", "00001", "00001", "11111"),
    "slope" to listOf("10000", "10000", "10100", "10100", "11111"),
    "sphere" to listOf("11111", "00000", "00001", "11101", "11111"),
    "cylinder" to listOf("11111", "00000", "00001", "00010", "11111"),
    "force" to listOf("11111", "00000", "00000", "11000", "11111"),
    "work" to listOf("11111", "00000", "00001", "01110", "11111"),
    "power" to listOf("11111", "00000", "00001", "11000", "11111"),
    "momentum" to listOf("10001", "10101", "11111", "10101", "10001"),
    "wave" to listOf("11111", "00000", "00000", "11001", "11111"),
    "heat" to listOf("11111", "00000", "00000", "11010", "11111"),
    "pomodoro" to listOf("01110", "10001", "10111", "10001", "01110"),
    "unicode" to listOf("11111", "00000", "00000", "11011", "11111"),
    "querybuilder" to listOf("11111", "00000", "00000", "11100", "11111"),
    "transition" to listOf("11111", "00000", "00000", "11101", "11111"),
    "combinatorics" to listOf("11111", "00000", "00000", "10011", "11111"),
    "modpow" to listOf("10101", "11111", "00100", "11111", "10101"),
    "sieve" to listOf("11111", "00000", "00000", "10100", "11111"),
    "remainder" to listOf("11111", "00000", "00000", "11110", "11111"),
    "matrixinverse" to listOf("11111", "00000", "00000", "10101", "11111"),
    "vectorangle" to listOf("11111", "00000", "00001", "00111", "11111"),
    "sector" to listOf("11110", "10001", "10001", "10000", "10000"),
    "heron" to listOf("11111", "00000", "00000", "10110", "11111"),
    "gcd" to listOf("11111", "00000", "00000", "01101", "11111"),
    "linear" to listOf("11111", "00000", "00000", "01110", "11111"),
    "logarithm" to listOf("11111", "10000", "10111", "10001", "11111"),
    "trigtriangle" to listOf("00100", "01100", "10100", "11111", "10000"),
    "polynomial" to listOf("11111", "10001", "11111", "10000", "10000"),
    "arithsum" to listOf("11111", "00000", "00000", "01111", "11111"),
    "flexbox" to listOf("11111", "00000", "00000", "10000", "11111"),
    "cssgrid" to listOf("11111", "00000", "00000", "10001", "11111"),
    "transform" to listOf("11111", "00000", "00000", "10111", "11111"),
    "jsonpath" to listOf("11111", "00001", "01110", "00001", "11111"),
    "imageinfo" to listOf("11111", "00000", "00000", "01001", "11111"),
    "pixelate" to listOf("11111", "00000", "00011", "01111", "11111"),
    "flip" to listOf("11111", "00000", "00000", "01010", "11111"),
    "crop" to listOf("11111", "00000", "00000", "01011", "11111"),
    "vectorizer" to listOf("10001", "01110", "11111", "01110", "10001"),
    "bgremove" to listOf("11111", "10001", "11011", "10001", "11111"),
    "mediainfo" to listOf("11111", "00000", "00000", "01100", "11111"),
    "pdfinfo" to listOf("11111", "10001", "11111", "10000", "11111"),
    "qrread" to listOf("11111", "00000", "00000", "11111", "11111"),
    "datauri" to listOf("11111", "00000", "00000", "00001", "11111"),
    "xml" to listOf("11111", "00000", "00000", "00010", "11111"),
    "textcompare" to listOf("11111", "00000", "00000", "00011", "11111"),
    "gradient" to listOf("11111", "00000", "00000", "00100", "11111"),
    "mime" to listOf("11111", "00000", "00000", "00101", "11111"),
    "gzip" to listOf("11111", "00000", "00000", "00110", "11111"),
    "colormix" to listOf("11111", "00000", "00000", "00111", "11111"),
    "radius" to listOf("11110", "10000", "10000", "10000", "11111"),
    "linenumber" to listOf("11111", "00000", "00000", "01000", "11111"),
    "network" to listOf("11111", "00000", "00000", "10010", "11111"),
    "hash" to listOf("01010", "11111", "01010", "11111", "01010"),
    "json" to listOf("01110", "01000", "01100", "01000", "01110"),
    "base64" to listOf("11111", "00000", "00001", "11110", "11111"),
    "url" to listOf("10001", "10101", "00100", "10101", "10001"),
    "color" to listOf("11111", "00000", "00011", "10000", "11111"),
    "qr" to listOf("11011", "11011", "00100", "10111", "10111"),
    "notes" to listOf("11111", "10000", "11110", "10000", "11111")
)

@Composable
internal fun PixelIcon(id: String, background: Color) {
    val pattern = pixelPatterns[id] ?: listOf("11111", "10001", "10101", "10001", "11111")
    Box(Modifier.size(36.dp).background(background, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(26.dp)) {
            val cell = size.width / 5f
            pattern.forEachIndexed { y, row ->
                row.forEachIndexed { x, bit ->
                    if (bit == '1') drawRect(
                        color = Ink,
                        topLeft = Offset(x * cell, y * cell),
                        size = Size(cell * .82f, cell * .82f)
                    )
                }
            }
        }
    }
}


@Composable
internal fun HtmlExecutorTool() {
    val context = LocalContext.current
    var html by remember { mutableStateOf("<h1>Hola, Pixelbox</h1>\n<p>Tu proyecto funciona sin conexión.</p>") }
    var css by remember { mutableStateOf("body { font-family: sans-serif; padding: 20px; background: #f8f5f1; color: #34383e; }") }
    var js by remember { mutableStateOf("console.log('Pixelbox Lite listo');") }
    var tab by remember { mutableStateOf("HTML") }
    var document by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    val saveZip = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            status = try {
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    ZipOutputStream(output).use { zip ->
                        listOf("index.html" to html, "styles.css" to css, "script.js" to js).forEach { (name, data) ->
                            zip.putNextEntry(ZipEntry(name))
                            zip.write(data.toByteArray(Charsets.UTF_8))
                            zip.closeEntry()
                        }
                    }
                } ?: error("No se pudo crear el ZIP.")
                "Proyecto ZIP exportado."
            } catch (e: Exception) { "Error al exportar: " + (e.message ?: "desconocido") }
        }
    }
    val importZip = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                var loadedHtml = ""
                var loadedCss = ""
                var loadedJs = ""
                var total = 0
                context.contentResolver.openInputStream(uri)?.use { input ->
                    ZipInputStream(input).use { zip ->
                        while (true) {
                            val entry = zip.nextEntry ?: break
                            if (!entry.isDirectory && entry.name in listOf("index.html", "styles.css", "script.js")) {
                                val bytes = readZipEntryLimited(zip, 5_000_000 - total)
                                total += bytes.size
                                require(total <= 5_000_000) { "El proyecto supera 5 MB." }
                                val value = String(bytes, Charsets.UTF_8)
                                when (entry.name) {
                                    "index.html" -> loadedHtml = value
                                    "styles.css" -> loadedCss = value
                                    "script.js" -> loadedJs = value
                                }
                            }
                            zip.closeEntry()
                        }
                    }
                } ?: error("No se pudo leer el ZIP.")
                require(loadedHtml.isNotEmpty()) { "El ZIP no contiene index.html." }
                html = loadedHtml
                css = loadedCss
                js = loadedJs
                status = "Proyecto importado."
            } catch (e: Exception) { status = "ZIP no válido: " + (e.message ?: "error") }
        }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/html")) { uri ->
        if (uri != null) {
            status = try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(document) }
                    ?: error("No se pudo crear el archivo.")
                "Proyecto HTML guardado."
            } catch (e: Exception) { "Error al guardar: " + (e.message ?: "desconocido") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("HTML", "CSS", "JS").forEach { name ->
                FilterChip(selected = tab == name, onClick = { tab = name }, label = { Text(name) })
            }
        }
        when (tab) {
            "HTML" -> OutlinedTextField(html, { html = it }, Modifier.fillMaxWidth().heightIn(min = 180.dp), label = { Text("HTML") }, minLines = 7)
            "CSS" -> OutlinedTextField(css, { css = it }, Modifier.fillMaxWidth().heightIn(min = 180.dp), label = { Text("CSS") }, minLines = 7)
            else -> OutlinedTextField(js, { js = it }, Modifier.fillMaxWidth().heightIn(min = 180.dp), label = { Text("JavaScript") }, minLines = 7)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                document = "<!doctype html><html><head><meta charset=\"utf-8\"><style>$css</style></head><body>$html<script>$js</script></body></html>"
                preview = true
                status = "Vista previa local. Las solicitudes de red están bloqueadas."
            }) { Text("Ejecutar") }
            OutlinedButton(onClick = {
                document = "<!doctype html><html><head><meta charset=\"utf-8\"><style>$css</style></head><body>$html<script>$js</script></body></html>"
                save.launch("Pixelbox-proyecto.html")
            }) { Text("Guardar HTML") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { saveZip.launch("Pixelbox-proyecto.zip") }) { Text("Exportar ZIP") }
            OutlinedButton(onClick = { importZip.launch(arrayOf("application/zip", "application/x-zip-compressed")) }) { Text("Importar ZIP") }
        }
        if (preview) {
            Text("Vista previa", color = Ink, fontWeight = FontWeight.SemiBold)
            AndroidView(
                modifier = Modifier.fillMaxWidth().height(330.dp),
                factory = { viewContext ->
                    WebView(viewContext).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = false
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.blockNetworkLoads = true
                        webChromeClient = object : WebChromeClient() {
                            override fun onConsoleMessage(message: ConsoleMessage): Boolean {
                                status = "Consola: ${message.message()} (línea ${message.lineNumber()})"
                                return true
                            }
                        }
                        webViewClient = WebViewClient()
                    }
                },
                update = { it.loadDataWithBaseURL(null, document, "text/html", "UTF-8", null) }
            )
        }
        if (status.isNotEmpty()) Text(status, color = Color.Gray, fontSize = 12.sp)
    }
}


private data class PaintStroke(
    val points: SnapshotStateList<Offset>,
    val color: Color,
    val layer: Int
)

@Composable
internal fun LayerDrawingTool() {
    val strokes = remember { mutableStateListOf<PaintStroke>() }
    val visibility = remember { mutableStateListOf(true) }
    var activeLayer by remember { mutableIntStateOf(0) }
    var activeColor by remember { mutableStateOf(Color(0xFF34383E)) }
    var currentStroke by remember { mutableStateOf<PaintStroke?>(null) }
    var canvasWidth by remember { mutableFloatStateOf(1f) }
    var canvasHeight by remember { mutableFloatStateOf(1f) }
    val colors = listOf(Color(0xFF34383E), Color(0xFFB8756E), Color(0xFF718CA8), Color(0xFF718E7A))
    val context = LocalContext.current
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) {
            try {
                val width = 1000
                val height = 700
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(AndroidColor.WHITE)
                val canvas = AndroidCanvas(bitmap)
                val scaleX = width / canvasWidth.coerceAtLeast(1f)
                val scaleY = height / canvasHeight.coerceAtLeast(1f)
                strokes.filter { visibility.getOrElse(it.layer) { true } }.forEach { stroke ->
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = stroke.color.toArgb()
                        strokeWidth = 5f * scaleX
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                    }
                    stroke.points.zipWithNext().forEach { (a, b) ->
                        canvas.drawLine(a.x * scaleX, a.y * scaleY, b.x * scaleX, b.y * scaleY, paint)
                    }
                    if (stroke.points.size == 1) {
                        val p = stroke.points.first()
                        canvas.drawCircle(p.x * scaleX, p.y * scaleY, 3f * scaleX, paint)
                    }
                }
                context.contentResolver.openOutputStream(uri)?.use { output ->
                    if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, output)) error("No se pudo exportar.")
                } ?: error("No se pudo crear el archivo.")
                bitmap.recycle()
            } catch (e: Exception) { }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Capa ${activeLayer + 1}", color = Ink, fontWeight = FontWeight.SemiBold)
            OutlinedButton(onClick = {
                if (visibility.size < 5) {
                    visibility.add(true)
                    activeLayer = visibility.lastIndex
                }
            }, enabled = visibility.size < 5) { Text("Añadir capa") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            visibility.indices.forEach { index ->
                FilterChip(selected = activeLayer == index, onClick = { activeLayer = index },
                    label = { Text("Capa ${index + 1}") })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            colors.forEach { color ->
                Box(Modifier.size(28.dp).background(color, RoundedCornerShape(6.dp)).clickable { activeColor = color })
            }
            OutlinedButton(onClick = { visibility[activeLayer] = !visibility[activeLayer] }) {
                Text(if (visibility[activeLayer]) "Ocultar" else "Mostrar")
            }
        }
        Canvas(
            Modifier.fillMaxWidth().height(350.dp).background(Color.White, RoundedCornerShape(10.dp))
                .onSizeChanged { canvasWidth = it.width.toFloat(); canvasHeight = it.height.toFloat() }
                .pointerInput(activeLayer, activeColor) {
                    detectDragGestures(
                        onDragStart = { position ->
                            val stroke = PaintStroke(mutableStateListOf(position), activeColor, activeLayer)
                            strokes.add(stroke)
                            currentStroke = stroke
                        },
                        onDrag = { change, _ ->
                            currentStroke?.points?.add(change.position)
                            change.consume()
                        },
                        onDragEnd = { currentStroke = null },
                        onDragCancel = { currentStroke = null }
                    )
                }
        ) {
            strokes.filter { visibility.getOrElse(it.layer) { true } }.forEach { stroke ->
                if (stroke.points.size == 1) {
                    drawCircle(stroke.color, 3.dp.toPx(), stroke.points.first())
                } else {
                    stroke.points.zipWithNext().forEach { (a, b) ->
                        drawLine(stroke.color, a, b, strokeWidth = 5.dp.toPx(), cap = StrokeCap.Round)
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { strokes.removeAll { it.layer == activeLayer } }) { Text("Limpiar capa") }
            OutlinedButton(onClick = { strokes.lastOrNull { it.layer == activeLayer }?.let { strokes.remove(it) } }) { Text("Deshacer") }
            Button(onClick = { save.launch("Pixelbox-dibujo.png") }, enabled = strokes.isNotEmpty()) { Text("Exportar PNG") }
        }
        Text("Dibujo multicapa básico. Puedes mostrar, ocultar, limpiar y exportar cada composición.", color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun FractionTool() {
    var a by remember { mutableStateOf("1") }
    var b by remember { mutableStateOf("2") }
    var c by remember { mutableStateOf("1") }
    var d by remember { mutableStateOf("3") }
    var operation by remember { mutableStateOf("+") }
    val values = listOf(a, b, c, d).map { it.toLongOrNull() }
    val result = remember(a, b, c, d, operation) {
        try {
            val (n1, d1, n2, d2) = values
            if (listOf(n1, d1, n2, d2).any { it == null || it == Long.MIN_VALUE || kotlin.math.abs(it) > 1_000_000_000L } || d1 == 0L || d2 == 0L) null
            else {
                val x = n1!!; val y = d1!!; val z = n2!!; val w = d2!!
                val numerator = when (operation) { "+" -> x * w + z * y; "-" -> x * w - z * y; "×" -> x * z; else -> x * w }
                val denominator = when (operation) { "+", "-" -> y * w; "×" -> y * w; else -> y * z }
                if (denominator == 0L) null else {
                    val divisor = gcdLong(kotlin.math.abs(numerator), kotlin.math.abs(denominator)).coerceAtLeast(1L)
                    "${numerator / divisor}/${denominator / divisor}"
                }
            }
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Primera fracción", color = Ink, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(a, { a = it }, Modifier.weight(1f), label = { Text("Numerador") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(b, { b = it }, Modifier.weight(1f), label = { Text("Denominador") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("+", "-", "×", "÷").forEach { op -> FilterChip(selected = operation == op, onClick = { operation = op }, label = { Text(op) }) }
        }
        Text("Segunda fracción", color = Ink, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(c, { c = it }, Modifier.weight(1f), label = { Text("Numerador") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(d, { d = it }, Modifier.weight(1f), label = { Text("Denominador") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
        Text("Resultado: ${result ?: "Revisa los valores y evita dividir por cero."}", color = Ink, fontSize = 20.sp)
    }
}

@Composable
internal fun EquationTool() {
    var a by remember { mutableStateOf("1") }
    var b by remember { mutableStateOf("-3") }
    var c by remember { mutableStateOf("2") }
    val result = remember(a, b, c) {
        val av = a.toDoubleOrNull()
        val bv = b.toDoubleOrNull()
        val cv = c.toDoubleOrNull()
        if (av == null || bv == null || cv == null || !av.isFinite() || !bv.isFinite() || !cv.isFinite()) "Introduce coeficientes válidos."
        else if (av == 0.0 && bv == 0.0) "No hay una ecuación lineal o cuadrática válida."
        else if (av == 0.0) "x = ${formatNumber(-cv / bv)}"
        else {
            val discriminant = bv * bv - 4 * av * cv
            if (discriminant >= 0) {
                val root = sqrt(discriminant)
                "x₁ = ${formatNumber((-bv + root) / (2 * av))}\nx₂ = ${formatNumber((-bv - root) / (2 * av))}"
            } else {
                val real = -bv / (2 * av)
                val imaginary = sqrt(-discriminant) / abs(2 * av)
                "x₁ = ${formatNumber(real)} + ${formatNumber(imaginary)}i\nx₂ = ${formatNumber(real)} - ${formatNumber(imaginary)}i"
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Resuelve ax² + bx + c = 0", color = Ink, fontWeight = FontWeight.SemiBold)
        listOf("a" to a, "b" to b, "c" to c).forEach { (label, value) ->
            OutlinedTextField(value, { new -> when (label) { "a" -> a = new; "b" -> b = new; else -> c = new } },
                Modifier.fillMaxWidth(), label = { Text("Coeficiente $label") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
        }
        Text(result, color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun GeometryTool() {
    var shape by remember { mutableStateOf("Círculo") }
    var first by remember { mutableStateOf("5") }
    var second by remember { mutableStateOf("8") }
    val x = first.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val y = second.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Círculo", "Rectángulo", "Triángulo").forEach { item ->
                FilterChip(selected = shape == item, onClick = { shape = item }, label = { Text(item) })
            }
        }
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text(if (shape == "Círculo") "Radio" else "Base o ancho") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (shape != "Círculo") OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text(if (shape == "Rectángulo") "Alto" else "Altura") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (x == null || (shape != "Círculo" && y == null)) Text("Introduce medidas positivas.", color = Color.Gray)
        else if (shape == "Círculo") {
            Text("Área: ${formatNumber(PI * x * x)}", color = Ink)
            Text("Perímetro: ${formatNumber(2 * PI * x)}", color = Ink)
        } else if (shape == "Rectángulo") {
            Text("Área: ${formatNumber(x * y!!)}", color = Ink)
            Text("Perímetro: ${formatNumber(2 * (x + y))}", color = Ink)
        } else Text("Área: ${formatNumber(x * y!! / 2)}", color = Ink)
    }
}

@Composable
internal fun StatisticsTool() {
    var input by remember { mutableStateOf("4, 8, 6, 5, 3, 7, 9") }
    val values = remember(input) {
        input.split(",", ";", " ", "\n", "\t").mapNotNull { it.trim().replace(',', '.').toDoubleOrNull()?.takeIf { n -> n.isFinite() } }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Números separados por coma o espacio") }, minLines = 3)
        if (values.isEmpty()) Text("No se detectaron números.", color = Color.Gray)
        else {
            val sorted = values.sorted()
            val mean = values.average()
            val median = if (sorted.size % 2 == 1) sorted[sorted.size / 2] else (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2
            val variance = values.map { (it - mean) * (it - mean) }.average()
            listOf(
                "Cantidad" to values.size.toString(),
                "Media" to formatNumber(mean),
                "Mediana" to formatNumber(median),
                "Mínimo" to formatNumber(sorted.first()),
                "Máximo" to formatNumber(sorted.last()),
                "Desviación estándar poblacional" to formatNumber(sqrt(variance))
            ).forEach { (label, value) -> Text("$label: $value", color = Ink) }
        }
    }
}

@Composable
internal fun VectorTool() {
    var input by remember { mutableStateOf("1, 2, 3; 4, 5, 6") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Vector A; Vector B (x,y,z)") }, minLines = 2)
        if (values.size != 6) Text("Introduce seis valores: x,y,z; x,y,z.", color = Color.Gray)
        else {
            val ax = values[0]; val ay = values[1]; val az = values[2]; val bx = values[3]; val by = values[4]; val bz = values[5]
            Text("A · B = ${formatNumber(ax * bx + ay * by + az * bz)}", color = Ink)
            Text("A × B = (${formatNumber(ay * bz - az * by)}, ${formatNumber(az * bx - ax * bz)}, ${formatNumber(ax * by - ay * bx)})", color = Ink)
            Text("|A| = ${formatNumber(sqrt(ax * ax + ay * ay + az * az))}", color = Ink)
            Text("|B| = ${formatNumber(sqrt(bx * bx + by * by + bz * bz))}", color = Ink)
        }
    }
}

@Composable
internal fun MatrixTool() {
    var input by remember { mutableStateOf("1,2,3,4; 5,6,7,8") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Matriz A (4 valores); Matriz B (4 valores)") }, minLines = 2)
        if (values.size != 8) Text("Introduce 8 números para dos matrices 2×2.", color = Color.Gray)
        else {
            val a = values.take(4); val b = values.drop(4)
            val detA = a[0] * a[3] - a[1] * a[2]
            val detB = b[0] * b[3] - b[1] * b[2]
            Text("det(A) = ${formatNumber(detA)}", color = Ink)
            Text("det(B) = ${formatNumber(detB)}", color = Ink)
            Text("A × B", color = Ink, fontWeight = FontWeight.SemiBold)
            Text("${formatNumber(a[0]*b[0]+a[1]*b[2])}, ${formatNumber(a[0]*b[1]+a[1]*b[3])}\n${formatNumber(a[2]*b[0]+a[3]*b[2])}, ${formatNumber(a[2]*b[1]+a[3]*b[3])}", color = Ink)
        }
    }
}

@Composable
internal fun FactorialTool() {
    var input by remember { mutableStateOf("10") }
    val n = input.toIntOrNull()
    val result = remember(n) {
        if (n == null || n !in 0..20) null else (1L..n.toLong()).fold(1L) { acc, value -> acc * value }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entero de 0 a 20") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(result?.let { "$n! = $it" } ?: "Introduce un entero entre 0 y 20.", color = Ink, fontSize = 20.sp)
    }
}

@Composable
internal fun FibonacciTool() {
    var input by remember { mutableStateOf("20") }
    val n = input.toIntOrNull()
    val result = remember(n) {
        if (n == null || n !in 0..100) null else {
            var a = BigInteger.ZERO
            var b = BigInteger.ONE
            repeat(n) { val next = a + b; a = b; b = next }
            a
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Posición (0 a 100)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(result?.let { "F($n) = $it" } ?: "Introduce una posición entre 0 y 100.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun DerivativeTool() {
    var expression by remember { mutableStateOf("x^2 + 3*x") }
    var point by remember { mutableStateOf("2") }
    val result = remember(expression, point) {
        val x = point.toDoubleOrNull()
        if (x == null || !x.isFinite()) null else try {
            val h = 0.00001
            val plus = ExpressionParser(expression, mapOf("x" to x + h)).parse()
            val minus = ExpressionParser(expression, mapOf("x" to x - h)).parse()
            formatNumber((plus - minus) / (2 * h))
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(expression, { expression = it }, Modifier.fillMaxWidth(), label = { Text("f(x)") })
        OutlinedTextField(point, { point = it }, Modifier.fillMaxWidth(), label = { Text("Punto x") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text("f'(x) ≈ ${result ?: "Expresión no válida."}", color = Ink, fontSize = 19.sp)
        Text("Aproximación numérica por diferencias centrales.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
internal fun IntegralTool() {
    var expression by remember { mutableStateOf("x^2") }
    var lower by remember { mutableStateOf("0") }
    var upper by remember { mutableStateOf("3") }
    val result = remember(expression, lower, upper) {
        val a = lower.toDoubleOrNull()
        val b = upper.toDoubleOrNull()
        if (a == null || b == null || !a.isFinite() || !b.isFinite() || a == b) null else try {
            val n = 200
            val h = (b - a) / n
            var sum = ExpressionParser(expression, mapOf("x" to a)).parse() + ExpressionParser(expression, mapOf("x" to b)).parse()
            for (i in 1 until n) {
                val x = a + i * h
                val y = ExpressionParser(expression, mapOf("x" to x)).parse()
                sum += if (i % 2 == 0) 2 * y else 4 * y
            }
            formatNumber(sum * h / 3.0)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(expression, { expression = it }, Modifier.fillMaxWidth(), label = { Text("f(x)") })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(lower, { lower = it }, Modifier.weight(1f), label = { Text("Límite inferior") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(upper, { upper = it }, Modifier.weight(1f), label = { Text("Límite superior") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        Text("Integral ≈ ${result ?: "Expresión o límites no válidos."}", color = Ink, fontSize = 19.sp)
        Text("Regla de Simpson compuesta con 200 subintervalos.", color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun OhmTool() {
    var voltage by remember { mutableStateOf("12") }
    var current by remember { mutableStateOf("2") }
    val v = voltage.toDoubleOrNull()?.takeIf { it.isFinite() }
    val i = current.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(voltage, { voltage = it }, Modifier.fillMaxWidth(), label = { Text("Voltaje (V)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(current, { current = it }, Modifier.fillMaxWidth(), label = { Text("Corriente (A)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (v == null || i == null || i == 0.0) Text("Introduce valores válidos y una corriente distinta de cero.", color = Color.Gray)
        else {
            Text("Resistencia: ${formatNumber(v / i)} Ω", color = Ink)
            Text("Potencia: ${formatNumber(v * i)} W", color = Ink)
        }
        Text("Cálculo teórico mediante V = I × R y P = V × I.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
internal fun DensityTool() {
    var mass by remember { mutableStateOf("100") }
    var volume by remember { mutableStateOf("20") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() }
    val v = volume.toDoubleOrNull()?.takeIf { it.isFinite() && it != 0.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa (g)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(volume, { volume = it }, Modifier.fillMaxWidth(), label = { Text("Volumen (cm³)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && v != null) "Densidad: ${formatNumber(m / v)} g/cm³" else "Introduce una masa y un volumen válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun MotionTool() {
    var distance by remember { mutableStateOf("100") }
    var time by remember { mutableStateOf("10") }
    val d = distance.toDoubleOrNull()?.takeIf { it.isFinite() }
    val t = time.toDoubleOrNull()?.takeIf { it.isFinite() && it != 0.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(distance, { distance = it }, Modifier.fillMaxWidth(), label = { Text("Distancia (metros)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(time, { time = it }, Modifier.fillMaxWidth(), label = { Text("Tiempo (segundos)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (d != null && t != null) {
            Text("Velocidad media: ${formatNumber(d / t)} m/s", color = Ink, fontSize = 19.sp)
            Text("Equivalente: ${formatNumber(d / t * 3.6)} km/h", color = Ink)
        } else Text("Introduce distancia y tiempo válidos.", color = Color.Gray)
    }
}

@Composable
internal fun EnergyTool() {
    var mass by remember { mutableStateOf("2") }
    var speed by remember { mutableStateOf("5") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val v = speed.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(speed, { speed = it }, Modifier.fillMaxWidth(), label = { Text("Velocidad (m/s)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && v != null) "Energía cinética: ${formatNumber(0.5 * m * v * v)} J" else "Introduce valores válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun CountdownTool() {
    var secondsInput by remember { mutableStateOf("60") }
    var remaining by remember { mutableLongStateOf(60L) }
    var running by remember { mutableStateOf(false) }
    var endAt by remember { mutableLongStateOf(0L) }
    LaunchedEffect(running) {
        while (running) {
            remaining = ((endAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L) + 999L) / 1000L
            if (remaining == 0L) running = false else delay(100)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(secondsInput, {
            secondsInput = it
            if (!running) remaining = it.toLongOrNull()?.coerceIn(1L, 86_400L) ?: 0L
        }, Modifier.fillMaxWidth(), label = { Text("Duración en segundos") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text("$remaining s", color = Ink, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (running) running = false
                else {
                    if (remaining <= 0L) remaining = secondsInput.toLongOrNull()?.coerceIn(1L, 86_400L) ?: 60L
                    endAt = SystemClock.elapsedRealtime() + remaining * 1000L
                    running = true
                }
            }, enabled = running || secondsInput.toLongOrNull()?.let { it in 1L..86_400L } == true) { Text(if (running) "Pausar" else "Iniciar") }
            OutlinedButton(onClick = {
                running = false
                remaining = secondsInput.toLongOrNull()?.coerceIn(1L, 86_400L) ?: 60L
            }) { Text("Reiniciar") }
        }
        if (!running && remaining == 0L) Text("Tiempo terminado.", color = Color(0xFFB8756E), fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun DateDifferenceTool() {
    var start by remember { mutableStateOf("2026-01-01") }
    var end by remember { mutableStateOf("2026-12-31") }
    val days = remember(start, end) {
        try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false; timeZone = TimeZone.getTimeZone("UTC") }
            val a = format.parse(start)?.time ?: return@remember null
            val b = format.parse(end)?.time ?: return@remember null
            kotlin.math.abs((b - a) / 86_400_000L)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(start, { start = it }, Modifier.fillMaxWidth(), label = { Text("Fecha inicial (AAAA-MM-DD)") })
        OutlinedTextField(end, { end = it }, Modifier.fillMaxWidth(), label = { Text("Fecha final (AAAA-MM-DD)") })
        Text(days?.let { "Diferencia: $it días" } ?: "Formato de fecha no válido.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun TimestampTool() {
    var input by remember { mutableStateOf("0") }
    var milliseconds by remember { mutableStateOf(false) }
    val date = remember(input, milliseconds) {
        input.toLongOrNull()?.let {
            if (!milliseconds && (it > Long.MAX_VALUE / 1000L || it < Long.MIN_VALUE / 1000L)) null
            else try {
                val value = if (milliseconds) it else it * 1000L
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.getDefault()).format(Date(value))
            } catch (_: Exception) { null }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Marca de tiempo Unix") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = milliseconds, onCheckedChange = { milliseconds = it })
            Text("La entrada está en milisegundos", color = Ink, fontSize = 13.sp)
        }
        Text(date ?: "Marca de tiempo no válida.", color = Ink, fontSize = 17.sp)
    }
}

@Composable
internal fun TransferTimeTool() {
    var megabytes by remember { mutableStateOf("100") }
    var megabits by remember { mutableStateOf("20") }
    val size = megabytes.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val speed = megabits.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(megabytes, { megabytes = it }, Modifier.fillMaxWidth(), label = { Text("Tamaño del archivo (MB)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(megabits, { megabits = it }, Modifier.fillMaxWidth(), label = { Text("Velocidad (Mbps)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (size != null && speed != null) {
            val seconds = size * 8 / speed
            Text("Tiempo teórico: ${formatNumber(seconds)} segundos", color = Ink, fontSize = 19.sp)
            Text("No incluye latencia ni pérdidas de red.", color = Color.Gray, fontSize = 12.sp)
        } else Text("Introduce valores válidos.", color = Color.Gray)
    }
}


@Composable
internal fun UuidTool() {
    var value by remember { mutableStateOf(UUID.randomUUID().toString()) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Identificador único universal (UUID v4)", color = Color.Gray, fontSize = 12.sp)
        Text(value, color = Ink, fontSize = 17.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { value = UUID.randomUUID().toString() }) { Text("Generar otro") }
            CopyTextButton(value)
        }
    }
}

@Composable
internal fun RandomNumberTool() {
    var minimum by remember { mutableStateOf("1") }
    var maximum by remember { mutableStateOf("100") }
    var result by remember { mutableStateOf<Long?>(null) }
    val min = minimum.toLongOrNull()
    val max = maximum.toLongOrNull()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(minimum, { minimum = it; result = null }, Modifier.fillMaxWidth(), label = { Text("Mínimo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(maximum, { maximum = it; result = null }, Modifier.fillMaxWidth(), label = { Text("Máximo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Button(onClick = {
            if (min != null && max != null && max >= min && min >= Int.MIN_VALUE.toLong() && max <= Int.MAX_VALUE.toLong() && max - min < Int.MAX_VALUE) {
                result = min + SecureRandom().nextInt((max - min + 1).toInt())
            }
        }, enabled = min != null && max != null && max >= min && max - min < Int.MAX_VALUE) { Text("Generar") }
        result?.let { Text("Resultado: $it", color = Ink, fontSize = 23.sp) }
    }
}

@Composable
internal fun SlugTool() {
    var input by remember { mutableStateOf("") }
    val slug = remember(input) {
        Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{M}+"), "")
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto original") }, minLines = 3)
        Text("Slug", color = Color.Gray, fontSize = 12.sp)
        Text(slug, color = Ink, fontSize = 17.sp)
        if (slug.isNotEmpty()) CopyTextButton(slug)
    }
}

@Composable
internal fun TextSortTool() {
    var input by remember { mutableStateOf("") }
    var descending by remember { mutableStateOf(false) }
    var unique by remember { mutableStateOf(false) }
    val lines = remember(input, descending, unique) {
        val list = input.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val prepared = if (unique) list.distinct() else list
        if (descending) prepared.sortedDescending() else prepared.sorted()
    }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Una entrada por línea") }, minLines = 5)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(descending, { descending = it }); Text("Z → A", color = Ink)
            Spacer(Modifier.width(12.dp))
            Checkbox(unique, { unique = it }); Text("Quitar duplicados", color = Ink, fontSize = 12.sp)
        }
        Text(lines.joinToString("\n"), color = Ink)
        if (lines.isNotEmpty()) CopyTextButton(lines.joinToString("\n"))
    }
}

@Composable
internal fun RegexTool() {
    var pattern by remember { mutableStateOf("[A-Z]+") }
    var input by remember { mutableStateOf("ABC 123 DEF") }
    val matches = remember(pattern, input) {
        try {
            require(pattern.length <= 128 && input.length <= 2000) { "Limita el patrón a 128 caracteres y el texto a 2000." }
            Regex(pattern).findAll(input).take(100).map { it.value }.toList() to ""
        }
        catch (e: Exception) { emptyList<String>() to (e.message ?: "Patrón inválido") }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(pattern, { pattern = it }, Modifier.fillMaxWidth(), label = { Text("Expresión regular") }, singleLine = true)
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto de prueba") }, minLines = 3)
        if (matches.second.isNotEmpty()) Text("Error: ${matches.second}", color = Color(0xFFB04D45))
        else {
            Text("Coincidencias: ${matches.first.size}", color = Ink, fontWeight = FontWeight.SemiBold)
            Text(matches.first.joinToString("\n").ifEmpty { "Sin coincidencias." }, color = Ink)
        }
    }
}

@Composable
internal fun ContrastTool() {
    var foreground by remember { mutableStateOf("#34383E") }
    var background by remember { mutableStateOf("#FFFFFF") }
    val ratio = remember(foreground, background) {
        try {
            fun luminance(hex: String): Double {
                val color = AndroidColor.parseColor(hex)
                val channels = listOf((color shr 16 and 255), (color shr 8 and 255), (color and 255)).map { channel ->
                    val value = channel / 255.0
                    if (value <= .04045) value / 12.92 else ((value + .055) / 1.055).pow(2.4)
                }
                return .2126 * channels[0] + .7152 * channels[1] + .0722 * channels[2]
            }
            val a = luminance(foreground); val b = luminance(background)
            val high = maxOf(a, b); val low = minOf(a, b)
            (high + .05) / (low + .05)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(foreground, { foreground = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color de texto HEX") })
        OutlinedTextField(background, { background = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color de fondo HEX") })
        Text(ratio?.let { "Contraste: ${String.format(Locale.US, "%.2f:1", it)}" } ?: "Uno de los colores no es válido.", color = Ink, fontSize = 19.sp)
        ratio?.let {
            Text(if (it >= 7.0) "Cumple AAA para texto normal." else if (it >= 4.5) "Cumple AA para texto normal." else "No alcanza AA para texto normal.", color = Ink)
        }
    }
}

@Composable
internal fun JsonMinifyTool() {
    var source by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(source, { source = it }, Modifier.fillMaxWidth(), label = { Text("JSON") }, minLines = 5)
        Button(onClick = {
            try {
                val trimmed = source.trim()
                result = when {
                    trimmed.startsWith("{") -> org.json.JSONObject(trimmed).toString()
                    trimmed.startsWith("[") -> org.json.JSONArray(trimmed).toString()
                    else -> error("El JSON debe comenzar con { o [")
                }
                error = ""
            } catch (e: Exception) { result = ""; error = e.message ?: "JSON inválido" }
        }, enabled = source.isNotBlank()) { Text("Minificar") }
        if (error.isNotEmpty()) Text(error, color = Color(0xFFB04D45))
        if (result.isNotEmpty()) { Text(result, color = Ink, fontSize = 12.sp); CopyTextButton(result) }
    }
}

@Composable
internal fun PasswordTool() {
    var length by remember { mutableIntStateOf(16) }
    var includeSymbols by remember { mutableStateOf(true) }
    var generated by remember { mutableStateOf("") }
    val upper = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    val lower = "abcdefghijkmnopqrstuvwxyz"
    val digits = "23456789"
    val symbols = "!@#$%&*+-=?_"
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Longitud: $length", color = Ink)
        Slider(value = length.toFloat(), onValueChange = { length = it.toInt(); generated = "" }, valueRange = 8f..64f, steps = 55)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(includeSymbols, { includeSymbols = it; generated = "" })
            Text("Incluir símbolos", color = Ink)
        }
        Button(onClick = {
            val pool = upper + lower + digits + (if (includeSymbols) symbols else "")
            val random = SecureRandom()
            generated = buildString { repeat(length) { append(pool[random.nextInt(pool.length)]) } }
        }) { Text("Generar contraseña") }
        if (generated.isNotEmpty()) {
            Text(generated, color = Ink, fontSize = 17.sp)
            CopyTextButton(generated)
        }
        Text("No se guarda en la aplicación. Cópiala solo en un lugar seguro.", color = Color.Gray, fontSize = 12.sp)
    }
}


private val morseAlphabet = mapOf(
    'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".", 'F' to "..-.",
    'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---", 'K' to "-.-", 'L' to ".-..",
    'M' to "--", 'N' to "-.", 'O' to "---", 'P' to ".--.", 'Q' to "--.-", 'R' to ".-.",
    'S' to "...", 'T' to "-", 'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-",
    'Y' to "-.--", 'Z' to "--..", '0' to "-----", '1' to ".----", '2' to "..---",
    '3' to "...--", '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...",
    '8' to "---..", '9' to "----."
)

@Composable
internal fun MorseTool() {
    var input by remember { mutableStateOf("HOLA MUNDO") }
    var decode by remember { mutableStateOf(false) }
    val reverse = remember { morseAlphabet.entries.associate { it.value to it.key } }
    val result = remember(input, decode) {
        if (!decode) {
            Normalizer.normalize(input.uppercase(), Normalizer.Form.NFD).filter { it.code !in 0x300..0x36F }
                .map { char -> if (char == ' ') "/" else morseAlphabet[char] ?: "?" }.joinToString(" ")
        } else if (input.isBlank()) "" else {
            input.trim().split(Regex("\\s+")).joinToString("") { token ->
                if (token == "/") " " else reverse[token]?.toString() ?: "?"
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Texto a Morse") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Morse a texto") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entrada") }, minLines = 3)
        Text(result, color = Ink, fontSize = 16.sp)
        CopyTextButton(result)
    }
}

@Composable
internal fun CaesarTool() {
    var input by remember { mutableStateOf("PIXELBOX LITE") }
    var shift by remember { mutableIntStateOf(3) }
    var decode by remember { mutableStateOf(false) }
    val output = remember(input, shift, decode) {
        val amount = if (decode) -shift else shift
        input.map { ch ->
            when {
                ch in 'A'..'Z' -> 'A' + (ch - 'A' + amount).mod(26)
                ch in 'a'..'z' -> 'a' + (ch - 'a' + amount).mod(26)
                else -> ch
            }
        }.joinToString("")
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Cifrar") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Descifrar") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 3)
        Text("Desplazamiento: $shift", color = Ink)
        Slider(value = shift.toFloat(), onValueChange = { shift = it.toInt() }, valueRange = 1f..25f, steps = 23)
        Text(output, color = Ink, fontSize = 16.sp)
        CopyTextButton(output)
        Text("César es un cifrado educativo y no protege información sensible.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
internal fun CharacterFrequencyTool() {
    var input by remember { mutableStateOf("") }
    val counts = remember(input) { input.filterNot { it.isWhitespace() }.groupingBy { it.lowercaseChar() }.eachCount().entries.sortedByDescending { it.value }.take(40) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text("Frecuencia de caracteres", color = Ink, fontWeight = FontWeight.SemiBold)
        counts.forEach { Text("${it.key}: ${it.value}", color = Ink) }
    }
}

@Composable
internal fun DedupeLinesTool() {
    var input by remember { mutableStateOf("") }
    val output = remember(input) { input.lines().distinct().joinToString("\n") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto con líneas repetidas") }, minLines = 5)
        Text("Resultado", color = Color.Gray, fontSize = 12.sp)
        Text(output, color = Ink)
        if (output.isNotEmpty()) CopyTextButton(output)
    }
}

@Composable
internal fun TextBinaryTool() {
    var input by remember { mutableStateOf("Hola") }
    val output = remember(input) { input.toByteArray(Charsets.UTF_8).joinToString(" ") { byte -> (byte.toInt() and 255).toString(2).padStart(8, '0') } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto UTF-8") }, minLines = 3)
        Text(output, color = Ink, fontSize = 13.sp)
        if (output.isNotEmpty()) CopyTextButton(output)
    }
}

@Composable
internal fun BinaryTextTool() {
    var input by remember { mutableStateOf("01001000 01101111 01101100 01100001") }
    val result = remember(input) {
        try {
            val tokens = input.trim().split(Regex("\\s+"))
            require(tokens.all { it.length == 8 && it.all { bit -> bit == '0' || bit == '1' } })
            String(tokens.map { it.toInt(2).toByte() }.toByteArray(), Charsets.UTF_8)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Bytes binarios separados por espacios") }, minLines = 3)
        Text(result ?: "Entrada binaria no válida.", color = if (result == null) Color(0xFFB04D45) else Ink)
        result?.let { CopyTextButton(it) }
    }
}


@Composable
internal fun HexTool() {
    var input by remember { mutableStateOf("Pixelbox Lite") }
    var decode by remember { mutableStateOf(false) }
    val result = remember(input, decode) {
        try {
            if (!decode) input.toByteArray(Charsets.UTF_8).joinToString("") { "%02X".format(it) }
            else {
                val clean = input.replace(" ", "").removePrefix("0x").removePrefix("0X")
                require(clean.length % 2 == 0 && clean.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' })
                String(clean.chunked(2).map { it.toInt(16).toByte() }.toByteArray(), Charsets.UTF_8)
            }
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Texto a HEX") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("HEX a texto") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entrada") }, minLines = 3)
        Text(result ?: "Entrada hexadecimal no válida.", color = if (result == null) Color(0xFFB04D45) else Ink)
        result?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun HtmlEntitiesTool() {
    var input by remember { mutableStateOf("<Pixelbox & Lite>") }
    var decode by remember { mutableStateOf(false) }
    val output = remember(input, decode) {
        if (decode) {
            if (Build.VERSION.SDK_INT >= 24) Html.fromHtml(input, Html.FROM_HTML_MODE_LEGACY).toString()
            else Html.fromHtml(input).toString()
        } else input.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&#39;")
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Codificar") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Decodificar") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entrada") }, minLines = 3)
        Text(output, color = Ink)
        CopyTextButton(output)
    }
}

@Composable
internal fun UriParserTool() {
    var input by remember { mutableStateOf("https://example.com/path?name=pixelbox#top") }
    val parts = remember(input) {
        try {
            val uri = URI(input.trim())
            listOf(
                "Esquema" to (uri.scheme ?: "—"),
                "Host" to (uri.host ?: "—"),
                "Puerto" to (if (uri.port == -1) "—" else uri.port.toString()),
                "Ruta" to (uri.path ?: "—"),
                "Consulta" to (uri.rawQuery ?: "—"),
                "Fragmento" to (uri.fragment ?: "—")
            ) to ""
        } catch (e: Exception) { emptyList<Pair<String, String>>() to (e.message ?: "URL no válida") }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("URL") }, singleLine = true)
        if (parts.second.isNotEmpty()) Text("URL no válida: ${parts.second}", color = Color(0xFFB04D45))
        parts.first.forEach { (key, value) -> Text("$key: $value", color = Ink, fontSize = 13.sp) }
    }
}

@Composable
internal fun FileSizeTool() {
    var input by remember { mutableStateOf("1048576") }
    val bytes = input.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Cantidad en bytes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (bytes == null) Text("Introduce un valor válido.", color = Color.Gray)
        else listOf(
            "Bits" to bytes * 8,
            "Kilobytes (SI)" to bytes / 1000,
            "Megabytes (SI)" to bytes / 1_000_000,
            "Kibibytes (IEC)" to bytes / 1024,
            "Mebibytes (IEC)" to bytes / 1_048_576,
            "Gibibytes (IEC)" to bytes / 1_073_741_824
        ).forEach { (label, value) -> Text("$label: ${formatNumber(value)}", color = Ink) }
    }
}

@Composable
internal fun AspectRatioTool() {
    var width by remember { mutableStateOf("1920") }
    var height by remember { mutableStateOf("1080") }
    val w = width.toLongOrNull()
    val h = height.toLongOrNull()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(width, { width = it }, Modifier.fillMaxWidth(), label = { Text("Ancho") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(height, { height = it }, Modifier.fillMaxWidth(), label = { Text("Alto") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (w != null && h != null && w > 0 && h > 0 && w != Long.MIN_VALUE && h != Long.MIN_VALUE) {
            val divisor = gcdLong(w, h).coerceAtLeast(1)
            Text("Relación: ${w / divisor} : ${h / divisor}", color = Ink, fontSize = 22.sp)
            Text("Decimal: ${formatNumber(w.toDouble() / h)}", color = Ink)
        } else Text("Introduce dos dimensiones positivas.", color = Color.Gray)
    }
}

@Composable
internal fun PaletteTool() {
    var base by remember { mutableStateOf("#B8756E") }
    val colors = remember(base) {
        try {
            val parsed = AndroidColor.parseColor(base)
            val r = parsed shr 16 and 255
            val g = parsed shr 8 and 255
            val b = parsed and 255
            listOf(
                Color(parsed),
                Color(AndroidColor.rgb((r * .75).toInt(), (g * .75).toInt(), (b * .75).toInt())),
                Color(AndroidColor.rgb((r + 255) / 2, (g + 255) / 2, (b + 255) / 2)),
                Color(AndroidColor.rgb(255 - r, 255 - g, 255 - b))
            )
        } catch (_: Exception) { emptyList() }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(base, { base = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color base HEX") })
        if (colors.isEmpty()) Text("Color no válido.", color = Color(0xFFB04D45))
        else colors.forEachIndexed { index, color ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(color, RoundedCornerShape(8.dp)))
                Spacer(Modifier.width(10.dp))
                val hex = "#${String.format(Locale.US, "%02X%02X%02X", (color.red * 255).toInt(), (color.green * 255).toInt(), (color.blue * 255).toInt())}"
                Text(if (index == 0) "Base $hex" else "Variación $index $hex", color = Ink)
            }
        }
    }
}


@Composable
internal fun AesTool() {
    var input by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var decrypt by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decrypt, onClick = { decrypt = false; result = ""; error = "" }, label = { Text("Cifrar") })
            FilterChip(selected = decrypt, onClick = { decrypt = true; result = ""; error = "" }, label = { Text("Descifrar") })
        }
        OutlinedTextField(input, { input = it; result = ""; error = "" }, Modifier.fillMaxWidth(), label = { Text(if (decrypt) "Texto cifrado Base64" else "Texto que quieres cifrar") }, minLines = 4)
        OutlinedTextField(password, { password = it; result = ""; error = "" }, Modifier.fillMaxWidth(), label = { Text("Contraseña") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
        Button(onClick = {
            try {
                require(password.length >= 8) { "Usa una contraseña de al menos 8 caracteres." }
                if (!decrypt) {
                    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
                    val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
                    val spec = PBEKeySpec(password.toCharArray(), salt, 150_000, 256)
                    val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
                    spec.clearPassword()
                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
                    val encrypted = cipher.doFinal(input.toByteArray(Charsets.UTF_8))
                    result = Base64.encodeToString(salt + iv + encrypted, Base64.NO_WRAP)
                } else {
                    val packed = Base64.decode(input.trim(), Base64.DEFAULT)
                    require(packed.size >= 44) { "El contenido cifrado está incompleto." }
                    val salt = packed.copyOfRange(0, 16)
                    val iv = packed.copyOfRange(16, 28)
                    val encrypted = packed.copyOfRange(28, packed.size)
                    val spec = PBEKeySpec(password.toCharArray(), salt, 150_000, 256)
                    val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded
                    spec.clearPassword()
                    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                    cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv))
                    result = String(cipher.doFinal(encrypted), Charsets.UTF_8)
                }
                error = ""
            } catch (e: Exception) {
                result = ""
                error = if (decrypt) "No se pudo descifrar: contraseña incorrecta o contenido dañado." else (e.message ?: "Error al cifrar.")
            }
        }, enabled = input.isNotEmpty() && password.length >= 8) { Text(if (decrypt) "Descifrar" else "Cifrar") }
        if (error.isNotEmpty()) Text(error, color = Color(0xFFB04D45), fontSize = 12.sp)
        if (result.isNotEmpty()) {
            Text(result, color = Ink, fontSize = 13.sp)
            CopyTextButton(result)
        }
        Text("AES-GCM con derivación PBKDF2. Guarda la contraseña: sin ella no podrás recuperar el texto.", color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun CidrTool() {
    var address by remember { mutableStateOf("192.168.1.10") }
    var prefix by remember { mutableStateOf("24") }
    val result = remember(address, prefix) {
        val octets = address.split(".").map { it.toIntOrNull() }
        val bits = prefix.toIntOrNull()
        if (octets.size != 4 || octets.any { part -> part == null || part < 0 || part > 255 } || bits == null || bits !in 0..32) null
        else {
            val ip = octets.fold(0L) { acc, part -> (acc shl 8) or part!!.toLong() }
            val mask = if (bits == 0) 0L else (0xFFFFFFFFL shl (32 - bits)) and 0xFFFFFFFFL
            val network = ip and mask
            val broadcast = network or (0xFFFFFFFFL xor mask)
            val total = 1L shl (32 - bits)
            val usable = when { bits <= 30 -> (total - 2).coerceAtLeast(0); bits == 31 -> 2; else -> 1 }
            fun ipText(value: Long) = listOf(24, 16, 8, 0).joinToString(".") { ((value shr it) and 255).toString() }
            listOf(
                "Máscara" to ipText(mask),
                "Red" to ipText(network),
                "Broadcast" to ipText(broadcast),
                "Direcciones totales" to total.toString(),
                "Hosts utilizables (convención)" to usable.toString()
            )
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth(), label = { Text("Dirección IPv4") })
        OutlinedTextField(prefix, { prefix = it }, Modifier.fillMaxWidth(), label = { Text("Prefijo CIDR (0–32)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (result == null) Text("Dirección o prefijo no válido.", color = Color(0xFFB04D45))
        else result.forEach { (label, value) -> Text("$label: $value", color = Ink) }
    }
}

private fun parseCsv(input: String): List<List<String>> {
    val rows = mutableListOf<List<String>>()
    var row = mutableListOf<String>()
    val field = StringBuilder()
    var quoted = false
    var index = 0
    while (index < input.length) {
        val ch = input[index]
        when {
            ch == '"' && quoted && index + 1 < input.length && input[index + 1] == '"' -> { field.append('"'); index++ }
            ch == '"' -> quoted = !quoted
            ch == ',' && !quoted -> { row.add(field.toString()); field.setLength(0) }
            (ch == '\n' || ch == '\r') && !quoted -> {
                if (ch == '\r' && index + 1 < input.length && input[index + 1] == '\n') index++
                row.add(field.toString()); field.setLength(0)
                if (row.any { it.isNotEmpty() }) rows.add(row)
                row = mutableListOf()
            }
            else -> field.append(ch)
        }
        index++
    }
    row.add(field.toString())
    if (row.any { it.isNotEmpty() }) rows.add(row)
    require(!quoted) { "Hay comillas sin cerrar." }
    return rows
}

@Composable
internal fun CsvToJsonTool() {
    var input by remember { mutableStateOf("nombre,edad\nAna,12\nLuis,13") }
    var result by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("CSV: primera fila como encabezados") }, minLines = 5)
        Button(onClick = {
            try {
                val rows = parseCsv(input)
                require(rows.isNotEmpty()) { "El CSV está vacío." }
                val headers = rows.first()
                require(headers.isNotEmpty() && headers.all { it.isNotBlank() } && headers.distinct().size == headers.size) { "Los encabezados deben ser únicos y no vacíos." }
                val json = org.json.JSONArray()
                rows.drop(1).forEach { row ->
                    require(row.size == headers.size) { "Todas las filas deben tener el mismo número de columnas." }
                    val objectRow = org.json.JSONObject()
                    headers.forEachIndexed { i, header -> objectRow.put(header, row[i]) }
                    json.put(objectRow)
                }
                result = json.toString(2)
                error = ""
            } catch (e: Exception) { result = ""; error = e.message ?: "CSV no válido." }
        }) { Text("Convertir a JSON") }
        if (error.isNotEmpty()) Text(error, color = Color(0xFFB04D45))
        if (result.isNotEmpty()) { Text(result, color = Ink, fontSize = 12.sp); CopyTextButton(result) }
    }
}

@Composable
internal fun JwtDecoderTool() {
    var token by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(token, { token = it }, Modifier.fillMaxWidth(), label = { Text("JWT") }, minLines = 3)
        Button(onClick = {
            try {
                val parts = token.trim().split(".")
                require(parts.size == 3) { "Un JWT debe tener tres partes." }
                fun decode(part: String): String {
                    val bytes = Base64.decode(part, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
                    val raw = String(bytes, Charsets.UTF_8)
                    return try {
                        if (raw.trim().startsWith("{")) org.json.JSONObject(raw).toString(2) else raw
                    } catch (_: Exception) { raw }
                }
                output = "HEADER\n${decode(parts[0])}\n\nPAYLOAD\n${decode(parts[1])}"
                error = ""
            } catch (e: Exception) { output = ""; error = e.message ?: "JWT no válido." }
        }, enabled = token.isNotBlank()) { Text("Decodificar") }
        if (error.isNotEmpty()) Text(error, color = Color(0xFFB04D45))
        if (output.isNotEmpty()) {
            Text(output, color = Ink, fontSize = 12.sp)
            CopyTextButton(output)
        }
        Text("Solo decodifica el encabezado y el contenido. No verifica la firma ni autentica el token.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
internal fun Crc32Tool() {
    var input by remember { mutableStateOf("") }
    val checksum = remember(input) {
        if (input.isEmpty()) "" else CRC32().apply { update(input.toByteArray(Charsets.UTF_8)) }.value.toString(16).uppercase().padStart(8, '0')
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto de entrada") }, minLines = 3)
        Text("CRC32: ${checksum.ifEmpty { "—" }}", color = Ink, fontSize = 19.sp)
        if (checksum.isNotEmpty()) CopyTextButton(checksum)
    }
}

@Composable
internal fun Sha512Tool() {
    var input by remember { mutableStateOf("") }
    val digest = remember(input) {
        if (input.isEmpty()) "" else MessageDigest.getInstance("SHA-512").digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 3)
        Text(digest.ifEmpty { "El hash aparecerá aquí." }, color = Ink, fontSize = 12.sp)
        if (digest.isNotEmpty()) CopyTextButton(digest)
    }
}

@Composable
internal fun CmykTool() {
    var hex by remember { mutableStateOf("#B8756E") }
    val values = remember(hex) {
        try {
            val color = AndroidColor.parseColor(hex)
            val r = (color shr 16 and 255) / 255.0
            val g = (color shr 8 and 255) / 255.0
            val b = (color and 255) / 255.0
            val k = 1.0 - maxOf(r, g, b)
            val c = if (k == 1.0) 0.0 else (1.0 - r - k) / (1.0 - k)
            val m = if (k == 1.0) 0.0 else (1.0 - g - k) / (1.0 - k)
            val y = if (k == 1.0) 0.0 else (1.0 - b - k) / (1.0 - k)
            listOf(c, m, y, k).map { (it * 100).roundToInt() }
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(hex, { hex = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color RGB HEX") })
        if (values == null) Text("Color no válido.", color = Color(0xFFB04D45))
        else Text("C: ${values[0]}%   M: ${values[1]}%\nY: ${values[2]}%   K: ${values[3]}%", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun HslTool() {
    var hue by remember { mutableFloatStateOf(210f) }
    var saturation by remember { mutableFloatStateOf(35f) }
    var lightness by remember { mutableFloatStateOf(85f) }
    val rgb = remember(hue, saturation, lightness) { hslToRgb(hue.toDouble(), saturation / 100.0, lightness / 100.0) }
    val hex = "#${String.format(Locale.US, "%02X%02X%02X", rgb[0], rgb[1], rgb[2])}"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tono: ${hue.toInt()}°", color = Ink)
        Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
        Text("Saturación: ${saturation.toInt()}%", color = Ink)
        Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..100f)
        Text("Luminosidad: ${lightness.toInt()}%", color = Ink)
        Slider(value = lightness, onValueChange = { lightness = it }, valueRange = 0f..100f)
        Box(Modifier.fillMaxWidth().height(90.dp).background(Color(AndroidColor.rgb(rgb[0], rgb[1], rgb[2])), RoundedCornerShape(12.dp)))
        Text(hex, color = Ink, fontSize = 18.sp)
        CopyTextButton(hex)
    }
}

private fun hslToRgb(hue: Double, saturation: Double, lightness: Double): List<Int> {
    val chroma = (1 - abs(2 * lightness - 1)) * saturation
    val x = chroma * (1 - abs((hue / 60) % 2 - 1))
    val m = lightness - chroma / 2
    val (r, g, b) = when {
        hue < 60 -> Triple(chroma, x, 0.0)
        hue < 120 -> Triple(x, chroma, 0.0)
        hue < 180 -> Triple(0.0, chroma, x)
        hue < 240 -> Triple(0.0, x, chroma)
        hue < 300 -> Triple(x, 0.0, chroma)
        else -> Triple(chroma, 0.0, x)
    }
    return listOf(((r + m) * 255).roundToInt(), ((g + m) * 255).roundToInt(), ((b + m) * 255).roundToInt())
}

@Composable
internal fun CssShadowTool() {
    var x by remember { mutableIntStateOf(0) }
    var y by remember { mutableIntStateOf(4) }
    var blur by remember { mutableIntStateOf(12) }
    var spread by remember { mutableIntStateOf(0) }
    var color by remember { mutableStateOf("#00000033") }
    val css = "box-shadow: ${x}px ${y}px ${blur}px ${spread}px $color;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Desplazamiento X: $x px", color = Ink); Slider(value = x.toFloat(), onValueChange = { x = it.toInt() }, valueRange = -30f..30f)
        Text("Desplazamiento Y: $y px", color = Ink); Slider(value = y.toFloat(), onValueChange = { y = it.toInt() }, valueRange = -30f..30f)
        Text("Desenfoque: $blur px", color = Ink); Slider(value = blur.toFloat(), onValueChange = { blur = it.toInt() }, valueRange = 0f..60f)
        Text("Expansión: $spread px", color = Ink); Slider(value = spread.toFloat(), onValueChange = { spread = it.toInt() }, valueRange = -20f..20f)
        OutlinedTextField(color, { color = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color CSS") })
        Text(css, color = Ink, fontSize = 14.sp)
        CopyTextButton(css)
    }
}


@Composable
internal fun ComplexTool() {
    var ar by remember { mutableStateOf("3") }
    var ai by remember { mutableStateOf("2") }
    var br by remember { mutableStateOf("1") }
    var bi by remember { mutableStateOf("-4") }
    var operation by remember { mutableStateOf("+") }
    val values = listOf(ar, ai, br, bi).map { it.toDoubleOrNull()?.takeIf { n -> n.isFinite() } }
    val result = remember(ar, ai, br, bi, operation) {
        if (values.any { it == null }) null else {
            val (a, b, c, d) = values.map { it!! }
            when (operation) {
                "+" -> Pair(a + c, b + d)
                "-" -> Pair(a - c, b - d)
                "×" -> Pair(a * c - b * d, a * d + b * c)
                else -> {
                    val denominator = c * c + d * d
                    if (denominator == 0.0) null else Pair((a * c + b * d) / denominator, (b * c - a * d) / denominator)
                }
            }
        }
    }
    fun complexString(real: Double, imaginary: Double): String {
        val sign = if (imaginary < 0) "−" else "+"
        return "${formatNumber(real)} $sign ${formatNumber(abs(imaginary))}i"
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("A = a + bi", color = Ink, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(ar, { ar = it }, Modifier.weight(1f), label = { Text("Parte real A") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(ai, { ai = it }, Modifier.weight(1f), label = { Text("Parte imaginaria A") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        Text("B = c + di", color = Ink, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(br, { br = it }, Modifier.weight(1f), label = { Text("Parte real B") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            OutlinedTextField(bi, { bi = it }, Modifier.weight(1f), label = { Text("Parte imaginaria B") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("+", "-", "×", "÷").forEach { op -> FilterChip(selected = operation == op, onClick = { operation = op }, label = { Text(op) }) }
        }
        Text(result?.let { complexString(it.first, it.second) } ?: "Revisa los valores o evita dividir por cero.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun Matrix3Tool() {
    var input by remember { mutableStateOf("1,2,3,4,5,6,7,8,9") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Nueve valores de la matriz 3×3") }, minLines = 3)
        if (values.size != 9) Text("Introduce exactamente nueve números.", color = Color.Gray)
        else {
            val a = values
            val determinant = a[0] * (a[4] * a[8] - a[5] * a[7]) -
                a[1] * (a[3] * a[8] - a[5] * a[6]) +
                a[2] * (a[3] * a[7] - a[4] * a[6])
            Text("Determinante: ${formatNumber(determinant)}", color = Ink, fontSize = 20.sp)
            Text("Matriz:", color = Ink, fontWeight = FontWeight.SemiBold)
            Text("${a[0]}, ${a[1]}, ${a[2]}\n${a[3]}, ${a[4]}, ${a[5]}\n${a[6]}, ${a[7]}, ${a[8]}", color = Ink)
        }
    }
}

@Composable
internal fun GraphTool() {
    var expression by remember { mutableStateOf("sin(x)") }
    val points = remember(expression) {
        (0..400).map { index ->
            val x = index / 20.0 - 10.0
            try { x to ExpressionParser(expression, mapOf("x" to x)).parse().takeIf { it.isFinite() && abs(it) <= 100 } }
            catch (_: Exception) { x to null }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(expression, { expression = it }, Modifier.fillMaxWidth(), label = { Text("Función f(x)") }, singleLine = true)
        Text("Rango horizontal: −10 a 10", color = Color.Gray, fontSize = 12.sp)
        Canvas(Modifier.fillMaxWidth().height(280.dp).background(Color.White, RoundedCornerShape(12.dp))) {
            val centerY = size.height / 2f
            val centerX = size.width / 2f
            drawLine(Color.LightGray, Offset(0f, centerY), Offset(size.width, centerY), 1.dp.toPx())
            drawLine(Color.LightGray, Offset(centerX, 0f), Offset(centerX, size.height), 1.dp.toPx())
            val path = Path()
            var started = false
            points.forEach { (x, y) ->
                if (y == null) started = false
                else {
                    val px = ((x + 10.0) / 20.0 * size.width).toFloat()
                    val py = (centerY - y.toFloat() * size.height / 20f)
                    if (!started) { path.moveTo(px, py); started = true } else path.lineTo(px, py)
                }
            }
            drawPath(path, color = Color(0xFF718CA8), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
        }
        Text("Las funciones admitidas son las de la calculadora científica. El gráfico limita los valores verticales extremos.", color = Color.Gray, fontSize = 12.sp)
    }
}


private fun readLimitedBytes(input: java.io.InputStream, limit: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        require(output.size() + count <= limit) { "El archivo supera el límite de lectura." }
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}

private fun readZipEntryLimited(zip: ZipInputStream, limit: Int): ByteArray {
    require(limit >= 0) { "El proyecto supera 5 MB." }
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(8192)
    while (true) {
        val count = zip.read(buffer)
        if (count < 0) break
        require(output.size() + count <= limit) { "El proyecto supera 5 MB." }
        output.write(buffer, 0, count)
    }
    return output.toByteArray()
}


@Composable
internal fun ArchiveTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var pendingArchiveUri by remember { mutableStateOf<Uri?>(null) }
    var status by remember { mutableStateOf("Crea o extrae archivos ZIP localmente.") }
    val selectFiles = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        selectedUris = uris
        status = if (uris.isEmpty()) "No se seleccionaron archivos." else "${uris.size} archivos seleccionados."
    }
    val createZip = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { destination ->
        if (destination != null && selectedUris.isNotEmpty()) {
            scope.launch {
                status = "Comprimiendo archivos..."
                status = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(destination)?.use { output ->
                            ZipOutputStream(output).use { zip ->
                                val used = mutableSetOf<String>()
                                selectedUris.forEachIndexed { index, uri ->
                                    val displayName = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                                        if (cursor.moveToFirst()) cursor.getString(0) else null
                                    } ?: "archivo_$index"
                                    var safeName = displayName.substringAfterLast('/').substringAfterLast('\\').replace("..", "_")
                                    if (safeName.isBlank()) safeName = "archivo_$index"
                                    var unique = safeName
                                    var suffix = 1
                                    while (!used.add(unique)) { unique = "$suffix-$safeName"; suffix++ }
                                    zip.putNextEntry(ZipEntry(unique))
                                    context.contentResolver.openInputStream(uri)?.use { it.copyTo(zip) }
                                        ?: error("No se pudo leer $safeName.")
                                    zip.closeEntry()
                                }
                            }
                        } ?: error("No se pudo crear el ZIP.")
                        "Archivo ZIP creado con ${selectedUris.size} elementos."
                    } catch (e: Exception) { "Error al comprimir: " + (e.message ?: "desconocido") }
                }
            }
        }
    }
    val zipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { archiveUri ->
        if (archiveUri != null) {
            pendingArchiveUri = archiveUri
            status = "ZIP seleccionado. Elige una carpeta de destino."
        }
    }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { folderUri ->
        val archiveUri = pendingArchiveUri
        if (folderUri != null && archiveUri != null) {
            scope.launch {
                status = "Extrayendo archivo..."
                status = withContext(Dispatchers.IO) {
                    try {
                        val root = DocumentFile.fromTreeUri(context, folderUri) ?: error("Carpeta no disponible.")
                        context.contentResolver.openInputStream(archiveUri)?.use { input ->
                            ZipInputStream(input).use { zip ->
                                var extracted = 0
                                while (true) {
                                    val entry = zip.nextEntry ?: break
                                    if (!entry.isDirectory) {
                                        val filename = entry.name.substringAfterLast('/').substringAfterLast('\\')
                                            .replace("..", "_").takeIf { it.isNotBlank() } ?: "archivo_$extracted"
                                        val file = root.createFile("application/octet-stream", filename)
                                            ?: error("No se pudo crear $filename.")
                                        context.contentResolver.openOutputStream(file.uri)?.use { output ->
                                            zip.copyTo(output)
                                        } ?: error("No se pudo escribir $filename.")
                                        extracted++
                                    }
                                    zip.closeEntry()
                                }
                                "Extracción terminada: $extracted archivos."
                            }
                        } ?: error("No se pudo leer el ZIP.")
                    } catch (e: Exception) { "Error al extraer: " + (e.message ?: "archivo dañado") }
                }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Crear archivo ZIP", color = Ink, fontWeight = FontWeight.SemiBold)
        Button(onClick = { selectFiles.launch(arrayOf("*/*")) }) { Text("Seleccionar archivos") }
        if (selectedUris.isNotEmpty()) {
            Text("${selectedUris.size} archivos listos para comprimir.", color = Ink)
            Button(onClick = { createZip.launch("Pixelbox-archivo.zip") }) { Text("Crear ZIP") }
        }
        Divider()
        Text("Extraer archivo ZIP", color = Ink, fontWeight = FontWeight.SemiBold)
        OutlinedButton(onClick = { zipPicker.launch(arrayOf("application/zip", "application/octet-stream")) }) { Text("Elegir ZIP") }
        if (pendingArchiveUri != null) {
            Button(onClick = { folderPicker.launch(null) }) { Text("Elegir carpeta de destino") }
        }
        Text(status, color = Color.Gray, fontSize = 12.sp)
        Text("La extracción aplana las subcarpetas del ZIP para evitar rutas peligrosas.", color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun AngleTool() {
    var value by remember { mutableStateOf("180") }
    var radiansMode by remember { mutableStateOf(false) }
    val number = value.replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !radiansMode, onClick = { radiansMode = false }, label = { Text("Grados → radianes") })
            FilterChip(selected = radiansMode, onClick = { radiansMode = true }, label = { Text("Radianes → grados") })
        }
        OutlinedTextField(value, { value = it }, Modifier.fillMaxWidth(), label = { Text("Ángulo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(number?.let { if (radiansMode) "${formatNumber(Math.toDegrees(it))}°" else "${formatNumber(Math.toRadians(it))} rad" } ?: "Valor no válido.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun PythagorasTool() {
    var a by remember { mutableStateOf("3") }
    var b by remember { mutableStateOf("4") }
    var findHypotenuse by remember { mutableStateOf(true) }
    val x = a.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val y = b.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = findHypotenuse, onClick = { findHypotenuse = true }, label = { Text("Calcular hipotenusa") })
            FilterChip(selected = !findHypotenuse, onClick = { findHypotenuse = false }, label = { Text("Calcular cateto") })
        }
        OutlinedTextField(a, { a = it }, Modifier.fillMaxWidth(), label = { Text(if (findHypotenuse) "Cateto A" else "Hipotenusa") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(b, { b = it }, Modifier.fillMaxWidth(), label = { Text(if (findHypotenuse) "Cateto B" else "Cateto conocido") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        val result = if (x == null || y == null || (!findHypotenuse && y > x)) null
            else if (findHypotenuse) sqrt(x * x + y * y) else sqrt(x * x - y * y)
        Text(result?.let { "Resultado: ${formatNumber(it)}" } ?: "Introduce longitudes válidas.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun PrimeCheckTool() {
    var input by remember { mutableStateOf("97") }
    val n = input.toLongOrNull()
    val prime = remember(n) {
        if (n == null || n < 1 || n > 1_000_000_000_000L) null
        else if (n < 2) false
        else if (n == 2L) true
        else if (n % 2L == 0L) false
        else {
            var divisor = 3L
            var isPrime = true
            while (divisor <= n / divisor) {
                if (n % divisor == 0L) { isPrime = false; break }
                divisor += 2L
            }
            isPrime
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entero entre 2 y 1 billón") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(prime?.let { if (it) "$n es primo." else "$n no es primo." } ?: "Número fuera del rango.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun DivisorsTool() {
    var input by remember { mutableStateOf("36") }
    val n = input.toLongOrNull()
    val divisors = remember(n) {
        if (n == null || n < 1 || n > 1_000_000_000_000L) null else {
            val result = sortedSetOf<Long>()
            var d = 1L
            while (d <= n / d) {
                if (n % d == 0L) { result.add(d); result.add(n / d) }
                d++
            }
            result.toList()
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entero positivo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(divisors?.let { "Divisores (${it.size}):\n" + it.take(200).joinToString(", ") } ?: "Introduce un número entre 1 y 1 billón.", color = Ink)
    }
}

@Composable
internal fun BinaryCalculatorTool() {
    var first by remember { mutableStateOf("1010") }
    var second by remember { mutableStateOf("11") }
    var operation by remember { mutableStateOf("+") }
    val result = remember(first, second, operation) {
        try {
            require(first.isNotEmpty() && second.isNotEmpty() && first.all { it == '0' || it == '1' } && second.all { it == '0' || it == '1' })
            val a = BigInteger(first, 2)
            val b = BigInteger(second, 2)
            val value = when (operation) { "+" -> a + b; "-" -> a - b; "×" -> a * b; else -> if (b == BigInteger.ZERO) null else a / b }
            value?.let { it.toString(2) to it.toString() }
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Primer número binario") })
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("+", "-", "×", "÷").forEach { op -> FilterChip(selected = operation == op, onClick = { operation = op }, label = { Text(op) }) }
        }
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Segundo número binario") })
        Text(result?.let { "Binario: ${it.first}\nDecimal: ${it.second}" } ?: "Binario no válido o división por cero.", color = Ink)
    }
}

@Composable
internal fun DateAddTool() {
    var date by remember { mutableStateOf("2026-01-01") }
    var days by remember { mutableStateOf("30") }
    val result = remember(date, days) {
        try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false; timeZone = TimeZone.getTimeZone("UTC") }
            val parsed = format.parse(date) ?: return@remember null
            val amount = days.toIntOrNull() ?: return@remember null
            val calendar = java.util.Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { time = parsed; add(java.util.Calendar.DAY_OF_YEAR, amount) }
            format.format(calendar.time)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(date, { date = it }, Modifier.fillMaxWidth(), label = { Text("Fecha (AAAA-MM-DD)") })
        OutlinedTextField(days, { days = it }, Modifier.fillMaxWidth(), label = { Text("Días a sumar o restar") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(result ?: "Fecha o cantidad no válida.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun WeekdayTool() {
    var date by remember { mutableStateOf("2026-12-31") }
    val day = remember(date) {
        try {
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false; timeZone = TimeZone.getTimeZone("UTC") }
            format.parse(date)?.let { SimpleDateFormat("EEEE", Locale("es", "ES")).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(it) }
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(date, { date = it }, Modifier.fillMaxWidth(), label = { Text("Fecha (AAAA-MM-DD)") })
        Text(day?.replaceFirstChar { it.uppercase() } ?: "Fecha no válida.", color = Ink, fontSize = 20.sp)
    }
}

@Composable
internal fun SqlFormatterTool() {
    var input by remember { mutableStateOf("select id, name from users where active = 1 order by name") }
    val output = remember(input) {
        val keywords = listOf("SELECT", "FROM", "WHERE", "GROUP BY", "ORDER BY", "HAVING", "LIMIT", "INSERT INTO", "VALUES", "UPDATE", "SET", "DELETE", "LEFT JOIN", "RIGHT JOIN", "INNER JOIN", "JOIN", "ON")
        var text = input.trim().replace(Regex("\\s+"), " ")
        keywords.sortedByDescending { it.length }.forEach { keyword ->
            text = text.replace(Regex("(?i)\\b" + Regex.escape(keyword) + "\\b"), "\n" + keyword)
        }
        text.trim()
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Consulta SQL") }, minLines = 5)
        Text(output, color = Ink, fontSize = 13.sp)
        if (output.isNotEmpty()) CopyTextButton(output)
    }
}

@Composable
internal fun HmacTool() {
    var message by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    val output = remember(message, key) {
        if (message.isEmpty() || key.isEmpty()) "" else try {
            val mac = Mac.getInstance("HmacSHA256")
            mac.init(SecretKeySpec(key.toByteArray(Charsets.UTF_8), "HmacSHA256"))
            mac.doFinal(message.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
        } catch (_: Exception) { "" }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(message, { message = it }, Modifier.fillMaxWidth(), label = { Text("Mensaje") }, minLines = 3)
        OutlinedTextField(key, { key = it }, Modifier.fillMaxWidth(), label = { Text("Clave secreta") }, singleLine = true, visualTransformation = PasswordVisualTransformation())
        Text(output.ifEmpty { "El HMAC aparecerá aquí." }, color = Ink, fontSize = 12.sp)
        if (output.isNotEmpty()) CopyTextButton(output)
    }
}

private val base32Alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

private fun base32Encode(bytes: ByteArray): String {
    var buffer = 0
    var bits = 0
    val out = StringBuilder()
    bytes.forEach { byte ->
        buffer = (buffer shl 8) or (byte.toInt() and 255)
        bits += 8
        while (bits >= 5) {
            out.append(base32Alphabet[(buffer shr (bits - 5)) and 31])
            bits -= 5
        }
    }
    if (bits > 0) out.append(base32Alphabet[(buffer shl (5 - bits)) and 31])
    while (out.length % 8 != 0) out.append('=')
    return out.toString()
}

private fun base32Decode(text: String): ByteArray {
    var buffer = 0
    var bits = 0
    val out = java.io.ByteArrayOutputStream()
    text.uppercase().filterNot { it == '=' || it.isWhitespace() }.forEach { char ->
        val value = base32Alphabet.indexOf(char)
        require(value >= 0) { "Carácter Base32 no válido." }
        buffer = (buffer shl 5) or value
        bits += 5
        if (bits >= 8) {
            out.write((buffer shr (bits - 8)) and 255)
            bits -= 8
        }
    }
    return out.toByteArray()
}

@Composable
internal fun Base32Tool() {
    var input by remember { mutableStateOf("Pixelbox") }
    var decode by remember { mutableStateOf(false) }
    val result = remember(input, decode) {
        try {
            if (decode) String(base32Decode(input), Charsets.UTF_8)
            else base32Encode(input.toByteArray(Charsets.UTF_8))
        } catch (e: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Codificar") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Decodificar") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entrada") }, minLines = 3)
        Text(result ?: "Entrada Base32 no válida.", color = Ink)
        result?.let { CopyTextButton(it) }
    }
}


@Composable
internal fun VideoPlayerTool() {
    val context = LocalContext.current
    var uri by remember { mutableStateOf<Uri?>(null) }
    var videoView by remember { mutableStateOf<VideoView?>(null) }
    var status by remember { mutableStateOf("Selecciona un vídeo almacenado en el dispositivo.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { selected ->
        if (selected != null) {
            uri = selected
            status = "Vídeo seleccionado."
        }
    }
    AndroidView(
        modifier = Modifier.fillMaxWidth().height(280.dp).background(Color.Black, RoundedCornerShape(10.dp)),
        factory = { viewContext ->
            VideoView(viewContext).apply {
                val controller = MediaController(viewContext)
                controller.setAnchorView(this)
                setMediaController(controller)
                videoView = this
                setOnPreparedListener { status = "Vídeo listo." }
                setOnErrorListener { _, _, _ -> status = "No se pudo reproducir este formato."; true }
            }
        },
        update = { view ->
            val selected = uri
            if (selected != null && view.tag != selected.toString()) {
                view.tag = selected.toString()
                view.setVideoURI(selected)
                view.start()
            }
        }
    )
    DisposableEffect(videoView) {
        onDispose { videoView?.stopPlayback() }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("video/*")) }) { Text("Seleccionar vídeo") }
        Text(status, color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun QrReaderTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Selecciona una imagen que contenga un código QR.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                result = ""
                status = "Analizando imagen..."
                val decoded = withContext(Dispatchers.IO) {
                    try {
                        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                        var sample = 1
                        while (options.outWidth / sample > 1600 || options.outHeight / sample > 1600) sample *= 2
                        val bitmap = context.contentResolver.openInputStream(uri)?.use {
                            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
                        } ?: error("No se pudo leer la imagen.")
                        val text = try {
                            val pixels = IntArray(bitmap.width * bitmap.height)
                            bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                            val source = RGBLuminanceSource(bitmap.width, bitmap.height, pixels)
                            MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source))).text
                        } finally { bitmap.recycle() }
                        Pair(text, "Código QR leído.")
                    } catch (e: Exception) {
                        Pair("", "No se pudo detectar un QR: " + (e.message ?: "imagen no compatible"))
                    }
                }
                result = decoded.first
                status = decoded.second
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Seleccionar imagen") }
        Text(status, color = Color.Gray, fontSize = 12.sp)
        if (result.isNotEmpty()) { Text(result, color = Ink); CopyTextButton(result) }
    }
}

@Composable
internal fun DataUriTool() {
    var input by remember { mutableStateOf("Pixelbox Lite") }
    var decode by remember { mutableStateOf(false) }
    val output = remember(input, decode) {
        try {
            if (!decode) "data:text/plain;base64," + Base64.encodeToString(input.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            else {
                val comma = input.indexOf(',')
                require(input.startsWith("data:") && comma >= 0)
                val metadata = input.substring(0, comma)
                val data = input.substring(comma + 1)
                if (metadata.endsWith(";base64")) String(Base64.decode(data, Base64.DEFAULT), Charsets.UTF_8)
                else URLDecoder.decode(data, "UTF-8")
            }
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Crear Data URI") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Leer Data URI") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entrada") }, minLines = 4)
        Text(output ?: "Data URI no válida.", color = if (output == null) Color(0xFFB04D45) else Ink, fontSize = 12.sp)
        output?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun XmlValidatorTool() {
    var input by remember { mutableStateOf("<root>\n  <item>Pixelbox</item>\n</root>") }
    var status by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it; status = "" }, Modifier.fillMaxWidth().heightIn(min = 190.dp), label = { Text("XML") }, minLines = 7)
        Button(onClick = {
            status = try {
                require(!input.contains("<!DOCTYPE", true) && !input.contains("<!ENTITY", true)) { "No se permite DTD ni entidades externas." }
                val parser = Xml.newPullParser()
                parser.setInput(StringReader(input))
                var root = ""
                while (parser.next() != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                    if (parser.eventType == org.xmlpull.v1.XmlPullParser.START_TAG && root.isEmpty()) root = parser.name
                }
                require(root.isNotEmpty()) { "No se encontró un elemento raíz." }
                "XML válido. Elemento raíz: $root"
            } catch (e: Exception) { "XML no válido: " + (e.message ?: "error de sintaxis") }
        }, enabled = input.isNotBlank()) { Text("Validar XML") }
        if (status.isNotEmpty()) Text(status, color = Ink, fontSize = 13.sp)
    }
}

@Composable
internal fun TextCompareTool() {
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    val lines = remember(first, second) {
        val a = first.lines()
        val b = second.lines()
        val max = maxOf(a.size, b.size)
        (0 until max).mapNotNull { index ->
            val left = a.getOrNull(index)
            val right = b.getOrNull(index)
            when {
                left == right -> null
                left == null -> "+ $right"
                right == null -> "− $left"
                else -> "− $left\n+ $right"
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Texto A") }, minLines = 3)
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Texto B") }, minLines = 3)
        Text("Diferencias por línea", color = Ink, fontWeight = FontWeight.SemiBold)
        Text(lines.joinToString("\n").ifEmpty { "No se detectaron diferencias." }, color = Ink, fontSize = 12.sp)
    }
}

@Composable
internal fun CssGradientTool() {
    var first by remember { mutableStateOf("#B8756E") }
    var second by remember { mutableStateOf("#718CA8") }
    var angle by remember { mutableIntStateOf(135) }
    val css = "background: linear-gradient(${angle}deg, $first, $second);"
    val colors = try { Color(AndroidColor.parseColor(first)) to Color(AndroidColor.parseColor(second)) } catch (_: Exception) { null }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, { first = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color 1") })
        OutlinedTextField(second, { second = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color 2") })
        Text("Ángulo: $angle°", color = Ink)
        Slider(value = angle.toFloat(), onValueChange = { angle = it.toInt() }, valueRange = 0f..360f)
        if (colors == null) Text("Uno de los colores no es válido.", color = Color(0xFFB04D45))
        else Box(Modifier.fillMaxWidth().height(100.dp).background(Brush.horizontalGradient(listOf(colors.first, colors.second)), RoundedCornerShape(10.dp)))
        Text(css, color = Ink, fontSize = 13.sp)
        CopyTextButton(css)
    }
}

@Composable
internal fun MimeTool() {
    var extension by remember { mutableStateOf("png") }
    val mime = remember(extension) { MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.trim().removePrefix(".").lowercase()) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(extension, { extension = it }, Modifier.fillMaxWidth(), label = { Text("Extensión de archivo") }, singleLine = true)
        Text(mime ?: "Tipo MIME desconocido.", color = Ink, fontSize = 18.sp)
        mime?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun GzipTool() {
    var input by remember { mutableStateOf("") }
    var decode by remember { mutableStateOf(false) }
    var output by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false; output = ""; error = "" }, label = { Text("Comprimir") })
            FilterChip(selected = decode, onClick = { decode = true; output = ""; error = "" }, label = { Text("Descomprimir") })
        }
        OutlinedTextField(input, { input = it; output = ""; error = "" }, Modifier.fillMaxWidth(), label = { Text(if (decode) "GZIP en Base64" else "Texto") }, minLines = 4)
        Button(onClick = {
            try {
                if (!decode) {
                    val bytes = ByteArrayOutputStream().use { buffer ->
                        GZIPOutputStream(buffer).use { it.write(input.toByteArray(Charsets.UTF_8)) }
                        buffer.toByteArray()
                    }
                    output = Base64.encodeToString(bytes, Base64.NO_WRAP)
                } else {
                    val compressed = Base64.decode(input, Base64.DEFAULT)
                    output = GZIPInputStream(compressed.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
                }
                error = ""
            } catch (e: Exception) { output = ""; error = e.message ?: "Datos no válidos." }
        }, enabled = input.isNotBlank()) { Text(if (decode) "Descomprimir" else "Comprimir") }
        if (error.isNotEmpty()) Text(error, color = Color(0xFFB04D45))
        if (output.isNotEmpty()) { Text(output, color = Ink, fontSize = 12.sp); CopyTextButton(output) }
    }
}

@Composable
internal fun ColorMixTool() {
    var first by remember { mutableStateOf("#B8756E") }
    var second by remember { mutableStateOf("#718CA8") }
    var ratio by remember { mutableFloatStateOf(50f) }
    val mixed = remember(first, second, ratio) {
        try {
            val a = AndroidColor.parseColor(first)
            val b = AndroidColor.parseColor(second)
            val t = ratio / 100f
            val r = ((a shr 16 and 255) * (1 - t) + (b shr 16 and 255) * t).toInt()
            val g = ((a shr 8 and 255) * (1 - t) + (b shr 8 and 255) * t).toInt()
            val blue = ((a and 255) * (1 - t) + (b and 255) * t).toInt()
            "#${String.format(Locale.US, "%02X%02X%02X", r, g, blue)}"
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, { first = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color A") })
        OutlinedTextField(second, { second = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color B") })
        Text("Mezcla: ${ratio.toInt()}% de B", color = Ink)
        Slider(value = ratio, onValueChange = { ratio = it }, valueRange = 0f..100f)
        if (mixed == null) Text("Color no válido.", color = Color(0xFFB04D45))
        else {
            Box(Modifier.fillMaxWidth().height(80.dp).background(Color(AndroidColor.parseColor(mixed)), RoundedCornerShape(10.dp)))
            Text(mixed, color = Ink, fontSize = 18.sp)
            CopyTextButton(mixed)
        }
    }
}

@Composable
internal fun CssRadiusTool() {
    var topLeft by remember { mutableIntStateOf(12) }
    var topRight by remember { mutableIntStateOf(12) }
    var bottomRight by remember { mutableIntStateOf(12) }
    var bottomLeft by remember { mutableIntStateOf(12) }
    val css = "border-radius: ${topLeft}px ${topRight}px ${bottomRight}px ${bottomLeft}px;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Esquina superior izquierda: $topLeft px", color = Ink); Slider(value = topLeft.toFloat(), onValueChange = { topLeft = it.toInt() }, valueRange = 0f..80f)
        Text("Esquina superior derecha: $topRight px", color = Ink); Slider(value = topRight.toFloat(), onValueChange = { topRight = it.toInt() }, valueRange = 0f..80f)
        Text("Esquina inferior derecha: $bottomRight px", color = Ink); Slider(value = bottomRight.toFloat(), onValueChange = { bottomRight = it.toInt() }, valueRange = 0f..80f)
        Text("Esquina inferior izquierda: $bottomLeft px", color = Ink); Slider(value = bottomLeft.toFloat(), onValueChange = { bottomLeft = it.toInt() }, valueRange = 0f..80f)
        Box(Modifier.fillMaxWidth().height(80.dp).background(SoftBlue, RoundedCornerShape(topStart = topLeft.dp, topEnd = topRight.dp, bottomEnd = bottomRight.dp, bottomStart = bottomLeft.dp)))
        Text(css, color = Ink)
        CopyTextButton(css)
    }
}

@Composable
internal fun LineNumberTool() {
    var input by remember { mutableStateOf("") }
    val output = remember(input) { input.lines().mapIndexed { index, line -> "${index + 1}. $line" }.joinToString("\n") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text(output, color = Ink, fontSize = 12.sp)
        if (input.isNotEmpty()) CopyTextButton(output)
    }
}


@Composable
internal fun ImageInfoTool() {
    val context = LocalContext.current
    var info by remember { mutableStateOf("Selecciona una imagen.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            info = try {
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                val bytes = context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE, OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) "${cursor.getString(1)} — ${cursor.getLong(0)} bytes" else "Archivo seleccionado"
                } ?: "Archivo seleccionado"
                "$bytes\nDimensiones: ${options.outWidth} × ${options.outHeight} px\nFormato: ${options.outMimeType ?: "desconocido"}"
            } catch (e: Exception) { "No se pudo leer la imagen: " + (e.message ?: "error") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Elegir imagen") }
        Text(info, color = Ink, fontSize = 14.sp)
    }
}

@Composable
internal fun PixelateTool() {
    val context = LocalContext.current
    var source by remember { mutableStateOf<Bitmap?>(null) }
    var output by remember { mutableStateOf<Bitmap?>(null) }
    var blockSize by remember { mutableIntStateOf(16) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                source = decodeSampledBitmap(context, uri)
                output = null
            } catch (_: Exception) { source = null }
        }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) output?.let { bitmap ->
            context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Abrir imagen") }
        Text("Tamaño de bloque: $blockSize px", color = Ink)
        Slider(value = blockSize.toFloat(), onValueChange = { blockSize = it.toInt() }, valueRange = 4f..64f, steps = 14)
        Button(onClick = {
            source?.let { original ->
                val smallW = (original.width / blockSize).coerceAtLeast(1)
                val smallH = (original.height / blockSize).coerceAtLeast(1)
                val small = Bitmap.createScaledBitmap(original, smallW, smallH, false)
                output = Bitmap.createScaledBitmap(small, original.width, original.height, false)
                small.recycle()
            }
        }, enabled = source != null) { Text("Pixelar") }
        output?.let {
            Image(it.asImageBitmap(), contentDescription = "Imagen pixelada", modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp))
            Button(onClick = { if (output?.let { saveBitmapInUserDataFolder(context, "Pixelbox-pixelado.png", it) } != true) save.launch("Pixelbox-pixelado.png") }) { Text("Guardar PNG") }
        }
    }
}

@Composable
internal fun ImageFlipTool() {
    val context = LocalContext.current
    var image by remember { mutableStateOf<Bitmap?>(null) }
    var flipHorizontal by remember { mutableStateOf(true) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) image = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) image?.let { bitmap ->
            context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Abrir imagen") }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = flipHorizontal, onClick = { flipHorizontal = true }, label = { Text("Horizontal") })
            FilterChip(selected = !flipHorizontal, onClick = { flipHorizontal = false }, label = { Text("Vertical") })
        }
        Button(onClick = {
            image = image?.let { original ->
                val matrix = Matrix().apply { if (flipHorizontal) postScale(-1f, 1f) else postScale(1f, -1f) }
                Bitmap.createBitmap(original, 0, 0, original.width, original.height, matrix, true)
            }
        }, enabled = image != null) { Text("Voltear") }
        image?.let {
            Image(it.asImageBitmap(), contentDescription = "Vista previa volteada", modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp))
            OutlinedButton(onClick = { if (image?.let { saveBitmapInUserDataFolder(context, "Pixelbox-volteada.png", it) } != true) save.launch("Pixelbox-volteada.png") }) { Text("Guardar PNG") }
        }
    }
}

@Composable
internal fun ImageCropTool() {
    val context = LocalContext.current
    var image by remember { mutableStateOf<Bitmap?>(null) }
    var left by remember { mutableStateOf("0") }
    var top by remember { mutableStateOf("0") }
    var width by remember { mutableStateOf("300") }
    var height by remember { mutableStateOf("300") }
    var result by remember { mutableStateOf<Bitmap?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            image = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            image?.let { width = it.width.toString(); height = it.height.toString() }
            result = null
        }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) result?.let { bitmap ->
            context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Button(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Abrir imagen") }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(left, { left = it }, Modifier.weight(1f), label = { Text("X") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(top, { top = it }, Modifier.weight(1f), label = { Text("Y") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(width, { width = it }, Modifier.weight(1f), label = { Text("Ancho") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            OutlinedTextField(height, { height = it }, Modifier.weight(1f), label = { Text("Alto") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        }
        Button(onClick = {
            val x = left.toIntOrNull(); val y = top.toIntOrNull()
            val w = width.toIntOrNull(); val h = height.toIntOrNull()
            val original = image
            if (original != null && x != null && y != null && w != null && h != null &&
                x >= 0 && y >= 0 && w > 0 && h > 0 && x.toLong() + w <= original.width && y.toLong() + h <= original.height) {
                result = Bitmap.createBitmap(original, x, y, w, h)
            } else result = null
        }, enabled = image != null) { Text("Recortar") }
        result?.let {
            Image(it.asImageBitmap(), contentDescription = "Imagen recortada", modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp))
            OutlinedButton(onClick = { if (result?.let { saveBitmapInUserDataFolder(context, "Pixelbox-recorte.png", it) } != true) save.launch("Pixelbox-recorte.png") }) { Text("Guardar PNG") }
        }
    }
}

@Composable
internal fun BackgroundRemovalTool() {
    val context = LocalContext.current
    var image by remember { mutableStateOf<Bitmap?>(null) }
    var tolerance by remember { mutableIntStateOf(45) }
    var output by remember { mutableStateOf<Bitmap?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            image = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            output = null
        }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if (uri != null) output?.let { bitmap ->
            context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Abrir imagen") }
        Text("Tolerancia: $tolerance", color = Ink)
        Slider(value = tolerance.toFloat(), onValueChange = { tolerance = it.toInt() }, valueRange = 10f..150f)
        Button(onClick = {
            image?.let { source ->
                val pixels = IntArray(source.width * source.height)
                source.getPixels(pixels, 0, source.width, 0, 0, source.width, source.height)
                val bg = pixels.firstOrNull() ?: AndroidColor.WHITE
                val br = bg shr 16 and 255; val bgc = bg shr 8 and 255; val bb = bg and 255
                for (i in pixels.indices) {
                    val pixel = pixels[i]
                    val r = pixel shr 16 and 255; val g = pixel shr 8 and 255; val b = pixel and 255
                    val distance = abs(r - br) + abs(g - bgc) + abs(b - bb)
                    if (distance <= tolerance * 3) pixels[i] = pixel and 0x00FFFFFF
                }
                output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888).apply {
                    setPixels(pixels, 0, source.width, 0, 0, source.width, source.height)
                }
            }
        }, enabled = image != null) { Text("Quitar fondo similar al píxel superior izquierdo") }
        output?.let {
            Image(it.asImageBitmap(), contentDescription = "Fondo uniforme eliminado", modifier = Modifier.fillMaxWidth().heightIn(max = 350.dp))
            OutlinedButton(onClick = { if (output?.let { saveBitmapInUserDataFolder(context, "Pixelbox-sin-fondo.png", it) } != true) save.launch("Pixelbox-sin-fondo.png") }) { Text("Guardar PNG") }
        }
        Text("Funciona con fondos uniformes. No es un recorte inteligente de personas u objetos.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
internal fun MediaInfoTool() {
    val context = LocalContext.current
    var info by remember { mutableStateOf("Selecciona un archivo de audio o vídeo.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val retriever = MediaMetadataRetriever()
            info = try {
                retriever.setDataSource(context, uri)
                val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                val bitrate = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_BITRATE)
                listOfNotNull(
                    "Duración: ${duration ?: "—"} ms",
                    if (width != null && height != null) "Vídeo: $width × $height" else null,
                    "Bitrate: ${bitrate ?: "—"} bps",
                    "MIME: ${retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_MIMETYPE) ?: "desconocido"}"
                ).joinToString("\n")
            } catch (e: Exception) { "No se pudo leer el archivo: " + (e.message ?: "error") }
            finally { retriever.release() }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("audio/*", "video/*")) }) { Text("Seleccionar multimedia") }
        Text(info, color = Ink, fontSize = 13.sp)
    }
}

@Composable
internal fun PdfInfoTool() {
    val context = LocalContext.current
    var info by remember { mutableStateOf("Selecciona un PDF.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            info = try {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { descriptor ->
                    PdfRenderer(descriptor).use { renderer -> "Páginas: ${renderer.pageCount}" }
                } ?: "No se pudo abrir el PDF."
            } catch (e: Exception) { "PDF no válido: " + (e.message ?: "error") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("application/pdf")) }) { Text("Seleccionar PDF") }
        Text(info, color = Ink, fontSize = 16.sp)
    }
}


private fun decodeSampledBitmap(context: Context, uri: Uri, maxDimension: Int = 1800): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > maxDimension || bounds.outHeight / sample > maxDimension) sample *= 2
    val options = BitmapFactory.Options().apply { inSampleSize = sample }
    return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
}


@Composable
internal fun GcdTool() {
    var first by remember { mutableStateOf("48") }
    var second by remember { mutableStateOf("18") }
    val a = first.toLongOrNull()
    val b = second.toLongOrNull()
    val result = remember(a, b) {
        if (a == null || b == null || a == Long.MIN_VALUE || b == Long.MIN_VALUE) null
        else {
            val gcd = gcdLong(abs(a), abs(b))
            val left = if (gcd == 0L) 0L else abs(a) / gcd
            val right = abs(b)
            val lcm = if (gcd == 0L || left == 0L || right == 0L) 0L
                else if (right > Long.MAX_VALUE / left) null else left * right
            gcd to lcm
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Primer entero") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Segundo entero") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (result == null) Text("Introduce enteros válidos.", color = Color.Gray)
        else {
            Text("MCD: ${result.first}", color = Ink, fontSize = 19.sp)
            Text("MCM: ${result.second ?: "Fuera del rango Long"}", color = Ink, fontSize = 19.sp)
        }
    }
}

@Composable
internal fun LinearSystemTool() {
    var input by remember { mutableStateOf("2,1,5; 1,-1,1") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("a₁,b₁,c₁; a₂,b₂,c₂") }, minLines = 2)
        if (values.size != 6) Text("Introduce seis valores para a₁x+b₁y=c₁ y a₂x+b₂y=c₂.", color = Color.Gray)
        else {
            val a = values[0]; val b = values[1]; val c = values[2]; val d = values[3]; val e = values[4]; val f = values[5]
            val determinant = a * e - b * d
            if (abs(determinant) < 1e-12) Text("El sistema no tiene solución única.", color = Ink)
            else {
                val x = (c * e - b * f) / determinant
                val y = (a * f - c * d) / determinant
                Text("x = ${formatNumber(x)}\ny = ${formatNumber(y)}", color = Ink, fontSize = 19.sp)
            }
        }
    }
}

@Composable
internal fun LogarithmTool() {
    var value by remember { mutableStateOf("1000") }
    var base by remember { mutableStateOf("10") }
    val x = value.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val b = base.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 && it != 1.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value, { value = it }, Modifier.fillMaxWidth(), label = { Text("Número") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(base, { base = it }, Modifier.fillMaxWidth(), label = { Text("Base (positiva y distinta de 1)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (x != null && b != null) "log base b = ${formatNumber(ln(x) / ln(b))}" else "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun TrigTriangleTool() {
    var angle by remember { mutableStateOf("30") }
    var hypotenuse by remember { mutableStateOf("10") }
    val degrees = angle.toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..90.0 }
    val hyp = hypotenuse.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(angle, { angle = it }, Modifier.fillMaxWidth(), label = { Text("Ángulo agudo (grados)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(hypotenuse, { hypotenuse = it }, Modifier.fillMaxWidth(), label = { Text("Hipotenusa") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (degrees == null || hyp == null) Text("Valores no válidos.", color = Color.Gray)
        else {
            val radians = Math.toRadians(degrees)
            Text("Cateto opuesto: ${formatNumber(hyp * sin(radians))}", color = Ink)
            Text("Cateto adyacente: ${formatNumber(hyp * cos(radians))}", color = Ink)
        }
    }
}

@Composable
internal fun PolynomialTool() {
    var coefficients by remember { mutableStateOf("1, -2, 3") }
    var xInput by remember { mutableStateOf("2") }
    val result = remember(coefficients, xInput) {
        val values = coefficients.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } }
        val x = xInput.toDoubleOrNull()?.takeIf { it.isFinite() }
        if (values.isEmpty() || x == null) null else values.fold(0.0) { acc, coefficient -> acc * x + coefficient }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(coefficients, { coefficients = it }, Modifier.fillMaxWidth(), label = { Text("Coeficientes desde el mayor grado") })
        OutlinedTextField(xInput, { xInput = it }, Modifier.fillMaxWidth(), label = { Text("Valor de x") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(result?.let { "P(x) = ${formatNumber(it)}" } ?: "Introduce coeficientes y x válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun ArithmeticSumTool() {
    var first by remember { mutableStateOf("2") }
    var difference by remember { mutableStateOf("3") }
    var count by remember { mutableStateOf("10") }
    val a = first.toDoubleOrNull()?.takeIf { it.isFinite() }
    val d = difference.toDoubleOrNull()?.takeIf { it.isFinite() }
    val n = count.toLongOrNull()?.takeIf { it in 1..1_000_000_000L }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Primer término") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(difference, { difference = it }, Modifier.fillMaxWidth(), label = { Text("Diferencia común") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(count, { count = it }, Modifier.fillMaxWidth(), label = { Text("Cantidad de términos") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (a != null && d != null && n != null) {
            val last = a + (n - 1) * d
            Text("Último término: ${formatNumber(last)}", color = Ink)
            Text("Suma: ${formatNumber(n * (a + last) / 2)}", color = Ink, fontSize = 19.sp)
        } else Text("Valores no válidos.", color = Color.Gray)
    }
}

@Composable
internal fun FlexboxTool() {
    var direction by remember { mutableStateOf("row") }
    var justify by remember { mutableStateOf("center") }
    var align by remember { mutableStateOf("center") }
    var gap by remember { mutableIntStateOf(12) }
    val css = "display: flex;\nflex-direction: $direction;\njustify-content: $justify;\nalign-items: $align;\ngap: ${gap}px;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Dirección", color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("row", "column").forEach { FilterChip(selected = direction == it, onClick = { direction = it }, label = { Text(it) }) }
        }
        Text("Justificar", color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("start", "center", "end", "space-between").forEach { FilterChip(selected = justify == it, onClick = { justify = it }, label = { Text(it, fontSize = 10.sp) }) }
        }
        Text("Alinear", color = Ink)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("start", "center", "end", "stretch").forEach { FilterChip(selected = align == it, onClick = { align = it }, label = { Text(it, fontSize = 10.sp) }) }
        }
        Text("Separación: $gap px", color = Ink)
        Slider(value = gap.toFloat(), onValueChange = { gap = it.toInt() }, valueRange = 0f..48f)
        Text(css, color = Ink, fontSize = 13.sp)
        CopyTextButton(css)
    }
}

@Composable
internal fun CssGridTool() {
    var columns by remember { mutableIntStateOf(3) }
    var gap by remember { mutableIntStateOf(12) }
    val css = "display: grid;\ngrid-template-columns: repeat($columns, minmax(0, 1fr));\ngap: ${gap}px;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Columnas: $columns", color = Ink)
        Slider(value = columns.toFloat(), onValueChange = { columns = it.toInt() }, valueRange = 1f..8f, steps = 6)
        Text("Separación: $gap px", color = Ink)
        Slider(value = gap.toFloat(), onValueChange = { gap = it.toInt() }, valueRange = 0f..48f)
        Text(css, color = Ink, fontSize = 13.sp)
        CopyTextButton(css)
    }
}

@Composable
internal fun CssTransformTool() {
    var x by remember { mutableIntStateOf(0) }
    var y by remember { mutableIntStateOf(0) }
    var rotation by remember { mutableIntStateOf(0) }
    var scale by remember { mutableFloatStateOf(1f) }
    val css = "transform: translate(${x}px, ${y}px) rotate(${rotation}deg) scale(${String.format(Locale.US, "%.2f", scale)});"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Mover X: $x px", color = Ink); Slider(value = x.toFloat(), onValueChange = { x = it.toInt() }, valueRange = -100f..100f)
        Text("Mover Y: $y px", color = Ink); Slider(value = y.toFloat(), onValueChange = { y = it.toInt() }, valueRange = -100f..100f)
        Text("Rotación: $rotation°", color = Ink); Slider(value = rotation.toFloat(), onValueChange = { rotation = it.toInt() }, valueRange = -180f..180f)
        Text("Escala: ${String.format(Locale.US, "%.2f", scale)}", color = Ink); Slider(value = scale, onValueChange = { scale = it }, valueRange = .1f..3f)
        Text(css, color = Ink, fontSize = 13.sp)
        CopyTextButton(css)
    }
}

@Composable
internal fun JsonPathTool() {
    var json by remember { mutableStateOf("{\"user\":{\"name\":\"Pixelbox\",\"items\":[1,2,3]}}") }
    var path by remember { mutableStateOf("user.name") }
    val result = remember(json, path) {
        try {
            val root: Any = when (json.trim().firstOrNull()) {
                '{' -> org.json.JSONObject(json)
                '[' -> org.json.JSONArray(json)
                else -> error("JSON debe comenzar con { o [.")
            }
            var current: Any? = root
            val tokens = path.replace("[", ".").replace("]", "").split(".").filter { it.isNotBlank() }
            tokens.forEach { token ->
                current = when (val value = current) {
                    is org.json.JSONObject -> value.get(token)
                    is org.json.JSONArray -> value.get(token.toInt())
                    else -> error("No se puede continuar en $token")
                }
            }
            when (val value = current) {
                is org.json.JSONObject -> value.toString(2)
                is org.json.JSONArray -> value.toString(2)
                else -> value?.toString() ?: "null"
            }
        } catch (e: Exception) { "Error: " + (e.message ?: "ruta no válida") }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(json, { json = it }, Modifier.fillMaxWidth(), label = { Text("JSON") }, minLines = 5)
        OutlinedTextField(path, { path = it }, Modifier.fillMaxWidth(), label = { Text("Ruta, por ejemplo user.name o items[0]") })
        Text(result, color = Ink, fontSize = 12.sp)
        if (!result.startsWith("Error:")) CopyTextButton(result)
    }
}


@Composable
internal fun CombinatoricsTool() {
    var nInput by remember { mutableStateOf("10") }
    var rInput by remember { mutableStateOf("3") }
    val n = nInput.toIntOrNull()
    val r = rInput.toIntOrNull()
    val results = remember(n, r) {
        if (n == null || r == null || n !in 0..100 || r !in 0..n) null
        else {
            fun factorial(value: Int): BigInteger = (2..value).fold(BigInteger.ONE) { acc, x -> acc * BigInteger.valueOf(x.toLong()) }
            val permutations = factorial(n) / factorial(n - r)
            val combinations = permutations / factorial(r)
            permutations to combinations
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(nInput, { nInput = it }, Modifier.fillMaxWidth(), label = { Text("n (0 a 100)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(rInput, { rInput = it }, Modifier.fillMaxWidth(), label = { Text("r (0 a n)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (results == null) Text("Valores no válidos.", color = Color.Gray)
        else {
            Text("Permutaciones P(n,r): ${results.first}", color = Ink)
            Text("Combinaciones C(n,r): ${results.second}", color = Ink)
        }
    }
}

@Composable
internal fun ModularPowerTool() {
    var base by remember { mutableStateOf("7") }
    var exponent by remember { mutableStateOf("128") }
    var modulus by remember { mutableStateOf("13") }
    val result = remember(base, exponent, modulus) {
        try {
            val a = BigInteger(base.trim())
            val e = BigInteger(exponent.trim())
            val m = BigInteger(modulus.trim())
            require(e.signum() >= 0 && m.signum() > 0 && e <= BigInteger.valueOf(1_000_000_000L))
            a.mod(m).modPow(e, m).toString()
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(base, { base = it }, Modifier.fillMaxWidth(), label = { Text("Base") })
        OutlinedTextField(exponent, { exponent = it }, Modifier.fillMaxWidth(), label = { Text("Exponente no negativo") })
        OutlinedTextField(modulus, { modulus = it }, Modifier.fillMaxWidth(), label = { Text("Módulo positivo") })
        Text(result?.let { "Resultado: $it" } ?: "Parámetros no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun PrimeSieveTool() {
    var input by remember { mutableStateOf("100") }
    val n = input.toIntOrNull()
    val primes = remember(n) {
        if (n == null || n !in 2..1_000_000) null
        else {
            val composite = BooleanArray(n + 1)
            var p = 2
            while (p <= n / p) {
                if (!composite[p]) {
                    var multiple = p * p
                    while (multiple <= n) { composite[multiple] = true; multiple += p }
                }
                p++
            }
            (2..n).filter { !composite[it] }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Límite máximo (2 a 1 000 000)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(primes?.let { "${it.size} primos:\n" + it.take(250).joinToString(", ") } ?: "Límite no válido.", color = Ink, fontSize = 13.sp)
    }
}

@Composable
internal fun RemainderTool() {
    var first by remember { mutableStateOf("17") }
    var second by remember { mutableStateOf("5") }
    val a = first.toLongOrNull()
    val b = second.toLongOrNull()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Dividendo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Divisor") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(if (a != null && b != null && b != 0L) "Cociente: ${a / b}\nResto: ${a % b}" else "Introduce enteros y un divisor distinto de cero.", color = Ink)
    }
}

@Composable
internal fun MatrixInverseTool() {
    var input by remember { mutableStateOf("1,2,3,4") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Matriz 2×2: a,b,c,d") })
        if (values.size != 4) Text("Introduce cuatro valores.", color = Color.Gray)
        else {
            val (a, b, c, d) = values
            val determinant = a * d - b * c
            if (abs(determinant) < 1e-12) Text("La matriz no tiene inversa.", color = Ink)
            else Text("A⁻¹ =\n${formatNumber(d / determinant)}, ${formatNumber(-b / determinant)}\n${formatNumber(-c / determinant)}, ${formatNumber(a / determinant)}", color = Ink)
        }
    }
}

@Composable
internal fun VectorAngleTool() {
    var input by remember { mutableStateOf("1,0,0; 0,1,0") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Vector A; Vector B (x,y,z)") })
        if (values.size != 6) Text("Introduce seis valores.", color = Color.Gray)
        else {
            val ax = values[0]; val ay = values[1]; val az = values[2]; val bx = values[3]; val by = values[4]; val bz = values[5]
            val dot = ax * bx + ay * by + az * bz
            val magA = sqrt(ax * ax + ay * ay + az * az)
            val magB = sqrt(bx * bx + by * by + bz * bz)
            if (magA == 0.0 || magB == 0.0) Text("Los vectores deben ser distintos de cero.", color = Ink)
            else {
                val cosine = (dot / (magA * magB)).coerceIn(-1.0, 1.0)
                Text("Ángulo: ${formatNumber(Math.toDegrees(acos(cosine)))}°", color = Ink, fontSize = 19.sp)
            }
        }
    }
}

@Composable
internal fun SectorTool() {
    var radius by remember { mutableStateOf("5") }
    var angle by remember { mutableStateOf("90") }
    val r = radius.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val a = angle.toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..360.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(radius, { radius = it }, Modifier.fillMaxWidth(), label = { Text("Radio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(angle, { angle = it }, Modifier.fillMaxWidth(), label = { Text("Ángulo central (grados)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (r == null || a == null) Text("Valores no válidos.", color = Color.Gray)
        else {
            Text("Área del sector: ${formatNumber(PI * r * r * a / 360)}", color = Ink)
            Text("Longitud del arco: ${formatNumber(2 * PI * r * a / 360)}", color = Ink)
        }
    }
}

@Composable
internal fun HeronTool() {
    var aInput by remember { mutableStateOf("3") }
    var bInput by remember { mutableStateOf("4") }
    var cInput by remember { mutableStateOf("5") }
    val a = aInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val b = bInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val c = cInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(aInput, { aInput = it }, Modifier.fillMaxWidth(), label = { Text("Lado A") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(bInput, { bInput = it }, Modifier.fillMaxWidth(), label = { Text("Lado B") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(cInput, { cInput = it }, Modifier.fillMaxWidth(), label = { Text("Lado C") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (a == null || b == null || c == null || a + b <= c || a + c <= b || b + c <= a) Text("No forman un triángulo válido.", color = Color.Gray)
        else {
            val semi = (a + b + c) / 2
            Text("Área: ${formatNumber(sqrt(semi * (semi - a) * (semi - b) * (semi - c)))}", color = Ink, fontSize = 19.sp)
        }
    }
}


@Composable
internal fun ForceTool() {
    var mass by remember { mutableStateOf("10") }
    var acceleration by remember { mutableStateOf("9.8") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() }
    val a = acceleration.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(acceleration, { acceleration = it }, Modifier.fillMaxWidth(), label = { Text("Aceleración (m/s²)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && a != null) "Fuerza: ${m * a} N" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun WorkTool() {
    var force by remember { mutableStateOf("50") }
    var distance by remember { mutableStateOf("4") }
    var angle by remember { mutableStateOf("0") }
    val f = force.toDoubleOrNull()?.takeIf { it.isFinite() }
    val d = distance.toDoubleOrNull()?.takeIf { it.isFinite() }
    val a = angle.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(force, { force = it }, Modifier.fillMaxWidth(), label = { Text("Fuerza (N)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(distance, { distance = it }, Modifier.fillMaxWidth(), label = { Text("Desplazamiento (m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(angle, { angle = it }, Modifier.fillMaxWidth(), label = { Text("Ángulo fuerza/desplazamiento (°)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (f != null && d != null && a != null) "Trabajo: ${formatNumber(f * d * cos(Math.toRadians(a)))} J" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun PowerTool() {
    var work by remember { mutableStateOf("100") }
    var time by remember { mutableStateOf("5") }
    val w = work.toDoubleOrNull()?.takeIf { it.isFinite() }
    val t = time.toDoubleOrNull()?.takeIf { it.isFinite() && it != 0.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(work, { work = it }, Modifier.fillMaxWidth(), label = { Text("Trabajo o energía (J)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(time, { time = it }, Modifier.fillMaxWidth(), label = { Text("Tiempo (s)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (w != null && t != null) "Potencia: ${formatNumber(w / t)} W" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun MomentumTool() {
    var mass by remember { mutableStateOf("2") }
    var velocity by remember { mutableStateOf("8") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() }
    val v = velocity.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(velocity, { velocity = it }, Modifier.fillMaxWidth(), label = { Text("Velocidad (m/s)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && v != null) "Cantidad de movimiento: ${formatNumber(m * v)} kg·m/s" else "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun WaveTool() {
    var speed by remember { mutableStateOf("343") }
    var frequency by remember { mutableStateOf("440") }
    val v = speed.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val f = frequency.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(speed, { speed = it }, Modifier.fillMaxWidth(), label = { Text("Velocidad de onda (m/s)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(frequency, { frequency = it }, Modifier.fillMaxWidth(), label = { Text("Frecuencia (Hz)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (v != null && f != null) "Longitud de onda: ${formatNumber(v / f)} m" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun SpecificHeatTool() {
    var mass by remember { mutableStateOf("1") }
    var capacity by remember { mutableStateOf("4186") }
    var change by remember { mutableStateOf("10") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() }
    val c = capacity.toDoubleOrNull()?.takeIf { it.isFinite() }
    val delta = change.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(capacity, { capacity = it }, Modifier.fillMaxWidth(), label = { Text("Calor específico (J/kg·°C)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(change, { change = it }, Modifier.fillMaxWidth(), label = { Text("Cambio de temperatura (°C)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && c != null && delta != null) "Calor: ${formatNumber(m * c * delta)} J" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun PomodoroTool() {
    var workMinutes by remember { mutableIntStateOf(25) }
    var breakMinutes by remember { mutableIntStateOf(5) }
    var remaining by remember { mutableLongStateOf(1500L) }
    var running by remember { mutableStateOf(false) }
    var isBreak by remember { mutableStateOf(false) }
    var endAt by remember { mutableLongStateOf(0L) }
    LaunchedEffect(running) {
        while (running) {
            remaining = ((endAt - SystemClock.elapsedRealtime()).coerceAtLeast(0L) + 999L) / 1000L
            if (remaining == 0L) {
                isBreak = !isBreak
                remaining = (if (isBreak) breakMinutes else workMinutes) * 60L
                endAt = SystemClock.elapsedRealtime() + remaining * 1000L
            }
            delay(150)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(if (isBreak) "Descanso" else "Trabajo", color = Ink, fontWeight = FontWeight.SemiBold)
        Text("${remaining / 60}:${(remaining % 60).toString().padStart(2, '0')}", color = Ink, fontSize = 34.sp)
        Text("Trabajo: $workMinutes min", color = Ink)
        Slider(value = workMinutes.toFloat(), onValueChange = { workMinutes = it.toInt() }, valueRange = 5f..60f, steps = 54, enabled = !running)
        Text("Descanso: $breakMinutes min", color = Ink)
        Slider(value = breakMinutes.toFloat(), onValueChange = { breakMinutes = it.toInt() }, valueRange = 1f..20f, steps = 18, enabled = !running)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (running) running = false
                else {
                    remaining = if (remaining <= 0) (if (isBreak) breakMinutes else workMinutes) * 60L else remaining
                    endAt = SystemClock.elapsedRealtime() + remaining * 1000L
                    running = true
                }
            }) { Text(if (running) "Pausar" else "Iniciar") }
            OutlinedButton(onClick = {
                running = false; isBreak = false; remaining = workMinutes * 60L
            }) { Text("Reiniciar") }
        }
    }
}

@Composable
internal fun UnicodeTool() {
    var input by remember { mutableStateOf("Pixelbox") }
    var decode by remember { mutableStateOf(false) }
    val output = remember(input, decode) {
        try {
            if (!decode) {
                val points = mutableListOf<Int>()
                var index = 0
                while (index < input.length) {
                    val cp = input.codePointAt(index)
                    points.add(cp)
                    index += Character.charCount(cp)
                }
                points.joinToString(" ") { "U+" + it.toString(16).uppercase().padStart(4, '0') }
            } else {
                val points = input.split(Regex("[,\\s]+")).filter { it.isNotBlank() }.map {
                    val clean = it.removePrefix("U+").removePrefix("u+")
                    clean.toInt(16).also { cp -> require(Character.isValidCodePoint(cp)) }
                }
                String(points.toIntArray(), 0, points.size)
            }
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Texto a Unicode") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Unicode a texto") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entrada") }, minLines = 3)
        Text(output ?: "Entrada Unicode no válida.", color = if (output == null) Color(0xFFB04D45) else Ink)
        output?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun QueryBuilderTool() {
    var base by remember { mutableStateOf("https://example.com/search") }
    var params by remember { mutableStateOf("q=pixelbox\npage=1") }
    val result = remember(base, params) {
        try {
            val query = params.lines().mapNotNull { line ->
                val index = line.indexOf('=')
                if (index <= 0) null else URLEncoder.encode(line.substring(0, index).trim(), "UTF-8") + "=" +
                    URLEncoder.encode(line.substring(index + 1).trim(), "UTF-8")
            }.joinToString("&")
            base.trim() + if (query.isEmpty()) "" else (if (base.contains("?")) "&" else "?") + query
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(base, { base = it }, Modifier.fillMaxWidth(), label = { Text("URL base") })
        OutlinedTextField(params, { params = it }, Modifier.fillMaxWidth(), label = { Text("Parámetros: clave=valor, uno por línea") }, minLines = 4)
        Text(result ?: "No se pudo construir la URL.", color = Ink, fontSize = 12.sp)
        result?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun CssTransitionTool() {
    var property by remember { mutableStateOf("all") }
    var duration by remember { mutableIntStateOf(300) }
    var easing by remember { mutableStateOf("ease") }
    var delayMs by remember { mutableIntStateOf(0) }
    val css = "transition: $property ${duration}ms $easing ${delayMs}ms;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(property, { property = it }, Modifier.fillMaxWidth(), label = { Text("Propiedad CSS") })
        Text("Duración: $duration ms", color = Ink); Slider(value = duration.toFloat(), onValueChange = { duration = it.toInt() }, valueRange = 0f..2000f)
        Text("Retardo: $delayMs ms", color = Ink); Slider(value = delayMs.toFloat(), onValueChange = { delayMs = it.toInt() }, valueRange = 0f..2000f)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("ease", "linear", "ease-in", "ease-out").forEach { item ->
                FilterChip(selected = easing == item, onClick = { easing = item }, label = { Text(item, fontSize = 10.sp) })
            }
        }
        Text(css, color = Ink, fontSize = 13.sp)
        CopyTextButton(css)
    }
}


@Composable
internal fun RasterToSvgTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var image by remember { mutableStateOf<Bitmap?>(null) }
    var threshold by remember { mutableIntStateOf(128) }
    var svg by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Selecciona una imagen para vectorizar en monocromo.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                status = "Cargando imagen..."
                image = withContext(Dispatchers.IO) { decodeSampledBitmap(context, uri, 64) }
                svg = ""
                status = if (image == null) "No se pudo abrir la imagen." else "Imagen cargada. Ajusta el umbral y genera el SVG."
            }
        }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/svg+xml")) { uri ->
        if (uri != null && svg.isNotEmpty()) {
            status = try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { it.write(svg) }
                    ?: error("No se pudo crear el archivo.")
                "SVG guardado."
            } catch (e: Exception) { "Error al guardar: " + (e.message ?: "desconocido") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("image/*")) }) { Text("Seleccionar PNG o imagen") }
        Text("Umbral: $threshold", color = Ink)
        Slider(value = threshold.toFloat(), onValueChange = { threshold = it.toInt(); svg = "" }, valueRange = 0f..255f)
        Button(onClick = {
            val bitmap = image
            if (bitmap != null) {
                val pixels = IntArray(bitmap.width * bitmap.height)
                bitmap.getPixels(pixels, 0, bitmap.width, 0, 0, bitmap.width, bitmap.height)
                val path = StringBuilder()
                pixels.forEachIndexed { index, pixel ->
                    val alpha = pixel ushr 24 and 255
                    val red = pixel shr 16 and 255
                    val green = pixel shr 8 and 255
                    val blue = pixel and 255
                    val luminance = (red * 299 + green * 587 + blue * 114) / 1000
                    if (alpha > 10 && luminance < threshold) {
                        val x = index % bitmap.width
                        val y = index / bitmap.width
                        path.append("M$x $y h1 v1 h-1 z ")
                    }
                }
                svg = "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"${bitmap.width}\" height=\"${bitmap.height}\" viewBox=\"0 0 ${bitmap.width} ${bitmap.height}\"><path d=\"$path\" fill=\"#000000\"/></svg>"
                status = "SVG generado con ${path.length} caracteres de trazado."
            }
        }, enabled = image != null) { Text("Vectorizar") }
        if (svg.isNotEmpty()) {
            Text("Vista previa monocroma: ${svg.length} caracteres", color = Ink, fontSize = 12.sp)
            Button(onClick = { save.launch("Pixelbox-vectorizado.svg") }) { Text("Guardar SVG") }
            CopyTextButton(svg)
        }
        Text("Conversión por bloques de píxeles en blanco y negro. No realiza trazado curvo ni conserva todos los colores.", color = Color.Gray, fontSize = 12.sp)
        Text(status, color = Color.Gray, fontSize = 12.sp)
    }
}


@Composable
internal fun Distance2dTool() {
    var input by remember { mutableStateOf("0,0; 3,4") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Punto A (x,y); Punto B (x,y)") })
        if (values.size != 4) Text("Introduce cuatro coordenadas.", color = Color.Gray)
        else {
            val (x1, y1, x2, y2) = values
            Text("Distancia: ${formatNumber(sqrt((x2-x1)*(x2-x1)+(y2-y1)*(y2-y1)))}", color = Ink, fontSize = 19.sp)
        }
    }
}

@Composable
internal fun MidpointTool() {
    var input by remember { mutableStateOf("2,4; 8,10") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Punto A (x,y); Punto B (x,y)") })
        if (values.size != 4) Text("Introduce cuatro coordenadas.", color = Color.Gray)
        else {
            val (x1, y1, x2, y2) = values
            Text("Punto medio: (${formatNumber((x1+x2)/2)}, ${formatNumber((y1+y2)/2)})", color = Ink, fontSize = 19.sp)
        }
    }
}

@Composable
internal fun SlopeTool() {
    var input by remember { mutableStateOf("1,2; 4,8") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Punto A (x₁,y₁); Punto B (x₂,y₂)") })
        if (values.size != 4) Text("Introduce cuatro coordenadas.", color = Color.Gray)
        else {
            val (x1, y1, x2, y2) = values
            if (x2 == x1) Text("Recta vertical: pendiente indefinida.", color = Ink)
            else {
                val slope = (y2-y1)/(x2-x1)
                val intercept = y1-slope*x1
                Text("Pendiente: ${formatNumber(slope)}", color = Ink)
                Text("Intersección con Y: ${formatNumber(intercept)}", color = Ink)
                Text("Ecuación: y = ${formatNumber(slope)}x + ${formatNumber(intercept)}", color = Ink)
            }
        }
    }
}

@Composable
internal fun SphereTool() {
    var radius by remember { mutableStateOf("5") }
    val r = radius.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(radius, { radius = it }, Modifier.fillMaxWidth(), label = { Text("Radio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (r == null) Text("Radio no válido.", color = Color.Gray)
        else {
            Text("Volumen: ${formatNumber(4.0 / 3.0 * PI * r * r * r)}", color = Ink)
            Text("Área superficial: ${formatNumber(4 * PI * r * r)}", color = Ink)
        }
    }
}

@Composable
internal fun CylinderTool() {
    var radius by remember { mutableStateOf("3") }
    var height by remember { mutableStateOf("8") }
    val r = radius.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val h = height.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(radius, { radius = it }, Modifier.fillMaxWidth(), label = { Text("Radio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(height, { height = it }, Modifier.fillMaxWidth(), label = { Text("Altura") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (r == null || h == null) Text("Medidas no válidas.", color = Color.Gray)
        else {
            Text("Volumen: ${formatNumber(PI * r * r * h)}", color = Ink)
            Text("Área total: ${formatNumber(2 * PI * r * (r + h))}", color = Ink)
        }
    }
}


@Composable
internal fun TrapezoidTool() {
    var a by remember { mutableStateOf("8") }
    var b by remember { mutableStateOf("5") }
    var h by remember { mutableStateOf("4") }
    val values = listOf(a, b, h).map { it.toDoubleOrNull()?.takeIf { n -> n.isFinite() && n >= 0 } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Base mayor" to a, "Base menor" to b, "Altura" to h).forEach { (label, value) ->
            OutlinedTextField(value, { new -> when(label) { "Base mayor" -> a = new; "Base menor" -> b = new; else -> h = new } }, Modifier.fillMaxWidth(), label = { Text(label) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        if (values.any { it == null }) Text("Medidas no válidas.", color = Color.Gray)
        else Text("Área: ${formatNumber((values[0]!! + values[1]!!) * values[2]!! / 2)}", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun ParallelogramTool() {
    var base by remember { mutableStateOf("8") }
    var height by remember { mutableStateOf("5") }
    val b = base.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val h = height.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(base, { base = it }, Modifier.fillMaxWidth(), label = { Text("Base") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(height, { height = it }, Modifier.fillMaxWidth(), label = { Text("Altura perpendicular") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (b != null && h != null) "Área: ${formatNumber(b * h)}" else "Medidas no válidas.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun PolygonTool() {
    var sides by remember { mutableStateOf("6") }
    var length by remember { mutableStateOf("5") }
    val n = sides.toIntOrNull()?.takeIf { it in 3..10000 }
    val s = length.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(sides, { sides = it }, Modifier.fillMaxWidth(), label = { Text("Cantidad de lados (3 a 10000)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(length, { length = it }, Modifier.fillMaxWidth(), label = { Text("Longitud de cada lado") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (n != null && s != null) "Área: ${formatNumber(n * s * s / (4 * tan(PI / n)))}" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun ConeTool() {
    var radius by remember { mutableStateOf("3") }
    var height by remember { mutableStateOf("8") }
    val r = radius.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val h = height.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(radius, { radius = it }, Modifier.fillMaxWidth(), label = { Text("Radio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(height, { height = it }, Modifier.fillMaxWidth(), label = { Text("Altura") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (r == null || h == null) Text("Medidas no válidas.", color = Color.Gray)
        else {
            val slant = sqrt(r * r + h * h)
            Text("Volumen: ${formatNumber(PI * r * r * h / 3)}", color = Ink)
            Text("Área total: ${formatNumber(PI * r * (r + slant))}", color = Ink)
        }
    }
}

@Composable
internal fun PrismTool() {
    var length by remember { mutableStateOf("4") }
    var width by remember { mutableStateOf("3") }
    var height by remember { mutableStateOf("5") }
    val values = listOf(length, width, height).map { it.toDoubleOrNull()?.takeIf { n -> n.isFinite() && n >= 0 } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Largo" to length, "Ancho" to width, "Alto" to height).forEach { (label, value) ->
            OutlinedTextField(value, { new -> when(label) { "Largo" -> length = new; "Ancho" -> width = new; else -> height = new } }, Modifier.fillMaxWidth(), label = { Text(label) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        }
        if (values.any { it == null }) Text("Medidas no válidas.", color = Color.Gray)
        else {
            val l = values[0]!!; val w = values[1]!!; val h = values[2]!!
            Text("Volumen: ${formatNumber(l * w * h)}", color = Ink)
            Text("Área total: ${formatNumber(2 * (l*w + l*h + w*h))}", color = Ink)
        }
    }
}

@Composable
internal fun Distance3dTool() {
    var input by remember { mutableStateOf("0,0,0; 1,2,2") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Punto A (x,y,z); Punto B (x,y,z)") })
        if (values.size != 6) Text("Introduce seis coordenadas.", color = Color.Gray)
        else {
            val x1 = values[0]; val y1 = values[1]; val z1 = values[2]; val x2 = values[3]; val y2 = values[4]; val z2 = values[5]
            Text("Distancia: ${formatNumber(sqrt((x2-x1).pow(2)+(y2-y1).pow(2)+(z2-z1).pow(2)))}", color = Ink, fontSize = 19.sp)
        }
    }
}

@Composable
internal fun Midpoint3dTool() {
    var input by remember { mutableStateOf("0,0,0; 4,6,8") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Punto A (x,y,z); Punto B (x,y,z)") })
        if (values.size != 6) Text("Introduce seis coordenadas.", color = Color.Gray)
        else {
            val x1 = values[0]; val y1 = values[1]; val z1 = values[2]; val x2 = values[3]; val y2 = values[4]; val z2 = values[5]
            Text("Punto medio: (${formatNumber((x1+x2)/2)}, ${formatNumber((y1+y2)/2)}, ${formatNumber((z1+z2)/2)})", color = Ink)
        }
    }
}

@Composable
internal fun ChordTool() {
    var radius by remember { mutableStateOf("5") }
    var angle by remember { mutableStateOf("60") }
    val r = radius.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val a = angle.toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..180.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(radius, { radius = it }, Modifier.fillMaxWidth(), label = { Text("Radio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(angle, { angle = it }, Modifier.fillMaxWidth(), label = { Text("Ángulo central (0° a 180°)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (r != null && a != null) "Cuerda: ${formatNumber(2 * r * sin(Math.toRadians(a / 2)))}" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun TriangleAltitudeTool() {
    var aInput by remember { mutableStateOf("5") }
    var bInput by remember { mutableStateOf("6") }
    var cInput by remember { mutableStateOf("7") }
    val a = aInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val b = bInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val c = cInput.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(aInput, { aInput = it }, Modifier.fillMaxWidth(), label = { Text("Base A") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(bInput, { bInput = it }, Modifier.fillMaxWidth(), label = { Text("Lado B") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(cInput, { cInput = it }, Modifier.fillMaxWidth(), label = { Text("Lado C") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (a == null || b == null || c == null || a + b <= c || a + c <= b || b + c <= a) Text("No forman un triángulo válido.", color = Color.Gray)
        else {
            val semi = (a + b + c) / 2
            val area = sqrt(semi * (semi-a) * (semi-b) * (semi-c))
            Text("Altura sobre A: ${formatNumber(2 * area / a)}", color = Ink, fontSize = 19.sp)
        }
    }
}


@Composable
internal fun RegexReplaceTool() {
    var input by remember { mutableStateOf("Pixelbox Lite") }
    var pattern by remember { mutableStateOf("Lite") }
    var replacement by remember { mutableStateOf("Pro") }
    var output by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 3)
        OutlinedTextField(pattern, { pattern = it }, Modifier.fillMaxWidth(), label = { Text("Patrón regex") })
        OutlinedTextField(replacement, { replacement = it }, Modifier.fillMaxWidth(), label = { Text("Reemplazo") })
        Button(onClick = {
            try {
                require(pattern.length <= 128 && input.length <= 10000) { "Entrada demasiado larga." }
                output = Regex(pattern).replace(input, replacement)
                error = ""
            } catch (e: Exception) { output = ""; error = e.message ?: "Regex no válida." }
        }) { Text("Reemplazar") }
        if (error.isNotEmpty()) Text(error, color = Color(0xFFB04D45))
        if (output.isNotEmpty()) { Text(output, color = Ink); CopyTextButton(output) }
    }
}

@Composable
internal fun HtmlEscapeTool() {
    var input by remember { mutableStateOf("<h1>Pixelbox & Lite</h1>") }
    var decode by remember { mutableStateOf(false) }
    val output = remember(input, decode) {
        try {
            if (decode) (if (Build.VERSION.SDK_INT >= 24) Html.fromHtml(input, Html.FROM_HTML_MODE_LEGACY) else Html.fromHtml(input)).toString()
            else Html.escapeHtml(input)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Codificar") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Decodificar") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("HTML") }, minLines = 4)
        Text(output ?: "No se pudo convertir.", color = Ink, fontSize = 12.sp)
        output?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun JsonStringTool() {
    var input by remember { mutableStateOf("Texto con \"comillas\" y salto\nde línea") }
    var decode by remember { mutableStateOf(false) }
    val output = remember(input, decode) {
        try {
            if (decode) org.json.JSONArray("[$input]").getString(0)
            else org.json.JSONObject.quote(input)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Escapar") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Desescapar") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Cadena JSON") }, minLines = 3)
        Text(output ?: "Cadena JSON no válida.", color = Ink)
        output?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun QueryParseTool() {
    var input by remember { mutableStateOf("https://example.com/search?q=pixelbox&page=2") }
    val output = remember(input) {
        try {
            val uri = URI(input.trim())
            val query = uri.rawQuery ?: ""
            query.split("&").filter { it.isNotBlank() }.map { pair ->
                val parts = pair.split("=", limit = 2)
                URLDecoder.decode(parts[0], "UTF-8") + " = " + URLDecoder.decode(parts.getOrElse(1) { "" }, "UTF-8")
            }.joinToString("\n").ifEmpty { "La URL no contiene parámetros." }
        } catch (e: Exception) { "URL no válida: " + (e.message ?: "error") }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("URL completa") }, minLines = 2)
        Text(output, color = Ink, fontSize = 13.sp)
        if (!output.startsWith("URL no válida:")) CopyTextButton(output)
    }
}

@Composable
internal fun MarkdownPreviewTool() {
    var markdown by remember { mutableStateOf("# Pixelbox Lite\n\n**Herramientas** sin conexión.\n\n- Matemáticas\n- Diseño\n- Desarrollo") }
    val html = remember(markdown) {
        var safe = Html.escapeHtml(markdown)
        safe = safe.replace(Regex("^### (.+)$", RegexOption.MULTILINE), "<h3>$1</h3>")
            .replace(Regex("^## (.+)$", RegexOption.MULTILINE), "<h2>$1</h2>")
            .replace(Regex("^# (.+)$", RegexOption.MULTILINE), "<h1>$1</h1>")
            .replace(Regex("\\*\\*(.+?)\\*\\*"), "<b>$1</b>")
            .replace(Regex("\\*(.+?)\\*"), "<i>$1</i>")
            .replace(Regex("^- (.+)$", RegexOption.MULTILINE), "• $1")
            .replace("\n", "<br>")
        "<html><meta name='viewport' content='width=device-width, initial-scale=1'><body style='font-family:sans-serif;color:#333;padding:12px'>$safe</body></html>"
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(markdown, { markdown = it }, Modifier.fillMaxWidth().heightIn(min = 150.dp), label = { Text("Markdown") }, minLines = 5)
        AndroidView(
            modifier = Modifier.fillMaxWidth().height(240.dp).background(Color.White, RoundedCornerShape(10.dp)),
            factory = { viewContext -> WebView(viewContext).apply {
                settings.javaScriptEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.blockNetworkLoads = true
            } },
            update = { it.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null) }
        )
    }
}

@Composable
internal fun MediaQueryTool() {
    var minWidth by remember { mutableIntStateOf(600) }
    var maxWidth by remember { mutableIntStateOf(900) }
    val css = "@media screen and (min-width: ${minWidth}px) and (max-width: ${maxWidth}px) {\n  /* Tus estilos */\n}"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Ancho mínimo: $minWidth px", color = Ink)
        Slider(value = minWidth.toFloat(), onValueChange = { minWidth = it.toInt().coerceAtMost(maxWidth) }, valueRange = 320f..1600f)
        Text("Ancho máximo: $maxWidth px", color = Ink)
        Slider(value = maxWidth.toFloat(), onValueChange = { maxWidth = it.toInt().coerceAtLeast(minWidth) }, valueRange = 320f..2000f)
        Text(css, color = Ink, fontSize = 13.sp)
        CopyTextButton(css)
    }
}

@Composable
internal fun FontStackTool() {
    val stacks = listOf(
        "System UI" to "system-ui, -apple-system, BlinkMacSystemFont, \"Segoe UI\", sans-serif",
        "Serif" to "Georgia, \"Times New Roman\", serif",
        "Monospace" to "ui-monospace, SFMono-Regular, Consolas, monospace",
        "Humanist" to "Verdana, Geneva, sans-serif",
        "Rounded" to "\"Trebuchet MS\", Arial, sans-serif"
    )
    var selected by remember { mutableStateOf(stacks.first().first) }
    val value = stacks.first { it.first == selected }.second
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        stacks.forEach { (name, _) -> FilterChip(selected = selected == name, onClick = { selected = name }, label = { Text(name) }) }
        Text("font-family: $value;", color = Ink, fontSize = 13.sp)
        CopyTextButton("font-family: $value;")
    }
}

@Composable
internal fun OpacityTool() {
    var opacity by remember { mutableFloatStateOf(0.75f) }
    val css = "opacity: ${String.format(Locale.US, "%.2f", opacity)};"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Opacidad: ${(opacity * 100).toInt()}%", color = Ink)
        Slider(value = opacity, onValueChange = { opacity = it }, valueRange = 0f..1f)
        Box(Modifier.fillMaxWidth().height(90.dp).background(Color(0xFF718CA8).copy(alpha = opacity), RoundedCornerShape(10.dp)))
        Text(css, color = Ink)
        CopyTextButton(css)
    }
}

@Composable
internal fun CssBorderTool() {
    var width by remember { mutableIntStateOf(2) }
    var style by remember { mutableStateOf("solid") }
    var color by remember { mutableStateOf("#718CA8") }
    val css = "border: ${width}px $style $color;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Grosor: $width px", color = Ink)
        Slider(value = width.toFloat(), onValueChange = { width = it.toInt() }, valueRange = 0f..20f, steps = 19)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("solid", "dashed", "dotted", "double").forEach { item ->
                FilterChip(selected = style == item, onClick = { style = item }, label = { Text(item, fontSize = 10.sp) })
            }
        }
        OutlinedTextField(color, { color = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color") })
        Text(css, color = Ink, fontSize = 13.sp)
        CopyTextButton(css)
    }
}

@Composable
internal fun ColorConvertTool() {
    var hex by remember { mutableStateOf("#718CA8") }
    val values = remember(hex) {
        try {
            val color = AndroidColor.parseColor(hex)
            val r = color shr 16 and 255
            val g = color shr 8 and 255
            val b = color and 255
            Triple(r, g, b)
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(hex, { hex = it.uppercase() }, Modifier.fillMaxWidth(), label = { Text("Color HEX") })
        if (values == null) Text("Color no válido.", color = Color(0xFFB04D45))
        else {
            Box(Modifier.fillMaxWidth().height(90.dp).background(Color(AndroidColor.parseColor(hex)), RoundedCornerShape(10.dp)))
            Text("R: ${values.first}   G: ${values.second}   B: ${values.third}", color = Ink)
            Text("rgb(${values.first}, ${values.second}, ${values.third})", color = Ink)
            CopyTextButton("rgb(${values.first}, ${values.second}, ${values.third})")
        }
    }
}


@Composable
internal fun KineticEnergyTool() {
    var mass by remember { mutableStateOf("2") }
    var velocity by remember { mutableStateOf("10") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val v = velocity.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(velocity, { velocity = it }, Modifier.fillMaxWidth(), label = { Text("Velocidad (m/s)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && v != null) "Energía cinética: ${formatNumber(0.5 * m * v * v)} J" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun PotentialEnergyTool() {
    var mass by remember { mutableStateOf("2") }
    var height by remember { mutableStateOf("5") }
    var gravity by remember { mutableStateOf("9.81") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val h = height.toDoubleOrNull()?.takeIf { it.isFinite() }
    val g = gravity.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(height, { height = it }, Modifier.fillMaxWidth(), label = { Text("Altura (m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(gravity, { gravity = it }, Modifier.fillMaxWidth(), label = { Text("Gravedad (m/s²)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && h != null && g != null) "Energía potencial: ${formatNumber(m * g * h)} J" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun HookeTool() {
    var spring by remember { mutableStateOf("100") }
    var extension by remember { mutableStateOf("0.05") }
    val k = spring.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val x = extension.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(spring, { spring = it }, Modifier.fillMaxWidth(), label = { Text("Constante elástica k (N/m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(extension, { extension = it }, Modifier.fillMaxWidth(), label = { Text("Deformación x (m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (k != null && x != null) "Fuerza restauradora: ${formatNumber(-k * x)} N" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun BuoyancyTool() {
    var density by remember { mutableStateOf("1000") }
    var volume by remember { mutableStateOf("0.02") }
    var gravity by remember { mutableStateOf("9.81") }
    val rho = density.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val v = volume.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val g = gravity.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(density, { density = it }, Modifier.fillMaxWidth(), label = { Text("Densidad del fluido (kg/m³)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(volume, { volume = it }, Modifier.fillMaxWidth(), label = { Text("Volumen desplazado (m³)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(gravity, { gravity = it }, Modifier.fillMaxWidth(), label = { Text("Gravedad (m/s²)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (rho != null && v != null && g != null) "Empuje: ${formatNumber(rho * v * g)} N" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun PressureTool() {
    var force by remember { mutableStateOf("100") }
    var area by remember { mutableStateOf("2") }
    val f = force.toDoubleOrNull()?.takeIf { it.isFinite() }
    val a = area.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(force, { force = it }, Modifier.fillMaxWidth(), label = { Text("Fuerza (N)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(area, { area = it }, Modifier.fillMaxWidth(), label = { Text("Área (m²)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (f != null && a != null) "Presión: ${formatNumber(f / a)} Pa" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun ElectricPowerTool() {
    var voltage by remember { mutableStateOf("12") }
    var current by remember { mutableStateOf("2") }
    val v = voltage.toDoubleOrNull()?.takeIf { it.isFinite() }
    val i = current.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(voltage, { voltage = it }, Modifier.fillMaxWidth(), label = { Text("Voltaje (V)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(current, { current = it }, Modifier.fillMaxWidth(), label = { Text("Corriente (A)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (v != null && i != null) "Potencia: ${formatNumber(v * i)} W" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun ResistorsTool() {
    var input by remember { mutableStateOf("100, 220, 330") }
    var parallel by remember { mutableStateOf(false) }
    val parts = remember(input) { input.split(",", ";", " ").filter { it.isNotBlank() } }
    val values = remember(parts) { parts.mapNotNull { it.toDoubleOrNull()?.takeIf { n -> n.isFinite() && n > 0 } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !parallel, onClick = { parallel = false }, label = { Text("Serie") })
            FilterChip(selected = parallel, onClick = { parallel = true }, label = { Text("Paralelo") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Resistencias en ohmios separadas por coma") })
        if (values.isEmpty() || values.size != parts.size) Text("Introduce solo resistencias positivas.", color = Color.Gray)
        else {
            val equivalent = if (parallel) 1.0 / values.sumOf { 1.0 / it } else values.sum()
            Text("Resistencia equivalente: ${formatNumber(equivalent)} Ω", color = Ink, fontSize = 19.sp)
        }
    }
}

@Composable
internal fun LensTool() {
    var objectDistance by remember { mutableStateOf("30") }
    var focalLength by remember { mutableStateOf("10") }
    val u = objectDistance.toDoubleOrNull()?.takeIf { it.isFinite() && it != 0.0 }
    val f = focalLength.toDoubleOrNull()?.takeIf { it.isFinite() && it != 0.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(objectDistance, { objectDistance = it }, Modifier.fillMaxWidth(), label = { Text("Distancia del objeto (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(focalLength, { focalLength = it }, Modifier.fillMaxWidth(), label = { Text("Distancia focal (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (u == null || f == null || abs(1 / f - 1 / u) < 1e-12) Text("Valores no válidos o imagen en el infinito.", color = Color.Gray)
        else {
            val imageDistance = 1 / (1 / f - 1 / u)
            Text("Distancia de imagen: ${formatNumber(imageDistance)} cm", color = Ink)
        }
    }
}

@Composable
internal fun MagnificationTool() {
    var imageHeight by remember { mutableStateOf("6") }
    var objectHeight by remember { mutableStateOf("3") }
    val hi = imageHeight.toDoubleOrNull()?.takeIf { it.isFinite() }
    val ho = objectHeight.toDoubleOrNull()?.takeIf { it.isFinite() && it != 0.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(imageHeight, { imageHeight = it }, Modifier.fillMaxWidth(), label = { Text("Altura de imagen") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(objectHeight, { objectHeight = it }, Modifier.fillMaxWidth(), label = { Text("Altura de objeto") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (hi != null && ho != null) "Aumento: ${formatNumber(hi / ho)}×" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun HalfLifeTool() {
    var initial by remember { mutableStateOf("100") }
    var halfLife by remember { mutableStateOf("5") }
    var elapsed by remember { mutableStateOf("10") }
    val n0 = initial.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val tHalf = halfLife.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val t = elapsed.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(initial, { initial = it }, Modifier.fillMaxWidth(), label = { Text("Cantidad inicial") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(halfLife, { halfLife = it }, Modifier.fillMaxWidth(), label = { Text("Vida media") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(elapsed, { elapsed = it }, Modifier.fillMaxWidth(), label = { Text("Tiempo transcurrido") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (n0 != null && tHalf != null && t != null) "Cantidad restante: ${formatNumber(n0 * 0.5.pow(t / tHalf))}" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}


@Composable
internal fun SortLinesTool() {
    var input by remember { mutableStateOf("banana\nmanzana\npera") }
    var descending by remember { mutableStateOf(false) }
    val output = remember(input, descending) {
        input.lines().sortedWith(if (descending) compareByDescending<String> { it.lowercase() } else compareBy { it.lowercase() }).joinToString("\n")
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !descending, onClick = { descending = false }, label = { Text("A → Z") })
            FilterChip(selected = descending, onClick = { descending = true }, label = { Text("Z → A") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Una línea por elemento") }, minLines = 4)
        Text(output, color = Ink)
        CopyTextButton(output)
    }
}

@Composable
internal fun ReverseLinesTool() {
    var input by remember { mutableStateOf("Primera\nSegunda\nTercera") }
    val output = remember(input) { input.lines().reversed().joinToString("\n") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text(output, color = Ink)
        CopyTextButton(output)
    }
}

@Composable
internal fun RemoveBlankLinesTool() {
    var input by remember { mutableStateOf("Pixelbox\n\nLite\n\nTools") }
    val output = remember(input) { input.lines().filter { it.isNotBlank() }.joinToString("\n") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text(output, color = Ink)
        CopyTextButton(output)
    }
}

@Composable
internal fun TrimLinesTool() {
    var input by remember { mutableStateOf("  Pixelbox  \n  Lite  \n   Tools") }
    val output = remember(input) { input.lines().joinToString("\n") { it.trim() } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text(output, color = Ink)
        CopyTextButton(output)
    }
}

@Composable
internal fun WordFrequencyTool() {
    var input by remember { mutableStateOf("pixelbox lite pixelbox herramientas lite pixelbox") }
    val frequencies = remember(input) {
        Regex("[\\p{L}\\p{N}]+").findAll(input.lowercase()).map { it.value }
            .groupingBy { it }.eachCount().entries.sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text(frequencies.take(100).joinToString("\n") { "${it.key}: ${it.value}" }.ifEmpty { "Sin palabras." }, color = Ink)
    }
}

@Composable
internal fun UniqueWordsTool() {
    var input by remember { mutableStateOf("pixelbox lite pixelbox herramientas lite") }
    val words = remember(input) { Regex("[\\p{L}\\p{N}]+").findAll(input).map { it.value.lowercase() }.distinct().toList() }
    val output = words.joinToString(", ")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text("${words.size} palabras únicas", color = Ink)
        Text(output, color = Ink)
        CopyTextButton(output)
    }
}

@Composable
internal fun CaseConvertTool() {
    var input by remember { mutableStateOf("pixelbox lite") }
    var mode by remember { mutableStateOf("MAYÚSCULAS") }
    val output = remember(input, mode) {
        when (mode) {
            "MAYÚSCULAS" -> input.uppercase()
            "minúsculas" -> input.lowercase()
            else -> input.split(" ").joinToString(" ") { it.replaceFirstChar { ch -> ch.titlecase() } }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("MAYÚSCULAS", "minúsculas", "Título").forEach { item ->
                FilterChip(selected = mode == item, onClick = { mode = item }, label = { Text(item, fontSize = 10.sp) })
            }
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text(output, color = Ink)
        CopyTextButton(output)
    }
}

private fun normalizeIdentifier(input: String, separator: String): String {
    val normalized = Normalizer.normalize(input, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
    return normalized.lowercase().replace(Regex("[^a-z0-9]+"), separator).trim(separator.first())
}

@Composable
internal fun SnakeCaseTool() {
    var input by remember { mutableStateOf("Pixelbox Lite Project") }
    val output = remember(input) { normalizeIdentifier(input, "_") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Nombre o frase") })
        Text(output, color = Ink, fontSize = 18.sp)
        CopyTextButton(output)
    }
}

@Composable
internal fun KebabCaseTool() {
    var input by remember { mutableStateOf("Pixelbox Lite Project") }
    val output = remember(input) { normalizeIdentifier(input, "-") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Nombre o frase") })
        Text(output, color = Ink, fontSize = 18.sp)
        CopyTextButton(output)
    }
}

@Composable
internal fun PalindromeTool() {
    var input by remember { mutableStateOf("Anita lava la tina") }
    val result = remember(input) {
        val normalized = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("[^\\p{L}\\p{N}]"), "")
        normalized.isNotEmpty() && normalized == normalized.reversed()
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Palabra o frase") })
        Text(if (result) "Es un palíndromo." else "No es un palíndromo.", color = Ink, fontSize = 19.sp)
    }
}


private fun parseIpv4Long(text: String): Long? {
    val parts = text.trim().split(".")
    if (parts.size != 4) return null
    val numbers = parts.map { it.toIntOrNull() }
    if (numbers.any { part -> part == null || part < 0 || part > 255 }) return null
    return numbers.fold(0L) { acc, part -> (acc shl 8) or part!!.toLong() }
}

private fun formatIpv4Long(value: Long): String =
    listOf(24, 16, 8, 0).joinToString(".") { ((value shr it) and 255).toString() }

@Composable
internal fun MacFormatterTool() {
    var input by remember { mutableStateOf("A1:B2:C3:D4:E5:F6") }
    val hex = input.filter { it.isLetterOrDigit() }.uppercase()
    val valid = hex.length == 12 && hex.all { it in "0123456789ABCDEF" }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Dirección MAC") })
        if (!valid) Text("Introduce 12 dígitos hexadecimales.", color = Color.Gray)
        else {
            val colon = hex.chunked(2).joinToString(":")
            Text("Colon: $colon\nGuion: ${hex.chunked(2).joinToString("-")}\nCisco: ${hex.chunked(4).joinToString(".")}", color = Ink)
            CopyTextButton(colon)
        }
    }
}

@Composable
internal fun Ipv4BinaryTool() {
    var input by remember { mutableStateOf("192.168.1.1") }
    val value = remember(input) { parseIpv4Long(input) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Dirección IPv4") })
        if (value == null) Text("IPv4 no válida.", color = Color.Gray)
        else {
            val output = (24 downTo 0 step 8).joinToString(".") { ((value shr it) and 255).toString(2).padStart(8, '0') }
            Text(output, color = Ink, fontSize = 14.sp)
            CopyTextButton(output)
        }
    }
}

@Composable
internal fun Ipv4HexTool() {
    var input by remember { mutableStateOf("192.168.1.1") }
    val value = remember(input) { parseIpv4Long(input) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Dirección IPv4") })
        val output = value?.toString(16)?.uppercase()?.padStart(8, '0')?.chunked(2)?.joinToString(".")
        Text(output ?: "IPv4 no válida.", color = Ink, fontSize = 18.sp)
        output?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun IpClassTool() {
    var input by remember { mutableStateOf("192.168.1.1") }
    val value = remember(input) { parseIpv4Long(input) }
    val first = value?.let { ((it shr 24) and 255).toInt() }
    val category = when (first) {
        null -> null
        in 0..127 -> "Clase A"
        in 128..191 -> "Clase B"
        in 192..223 -> "Clase C"
        in 224..239 -> "Clase D (multicast)"
        else -> "Clase E (reservada)"
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Dirección IPv4") })
        Text(category ?: "IPv4 no válida.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun WildcardTool() {
    var prefix by remember { mutableStateOf("24") }
    val bits = prefix.toIntOrNull()?.takeIf { it in 0..32 }
    val wildcard = bits?.let {
        val mask = if (it == 0) 0L else (0xFFFFFFFFL shl (32-it)) and 0xFFFFFFFFL
        formatIpv4Long(0xFFFFFFFFL xor mask)
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(prefix, { prefix = it }, Modifier.fillMaxWidth(), label = { Text("Prefijo CIDR (0–32)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(wildcard ?: "Prefijo no válido.", color = Ink, fontSize = 18.sp)
        wildcard?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun IpRangeTool() {
    var address by remember { mutableStateOf("192.168.1.0") }
    var prefix by remember { mutableStateOf("24") }
    val result = remember(address, prefix) {
        val ip = parseIpv4Long(address)
        val bits = prefix.toIntOrNull()?.takeIf { it in 0..32 }
        if (ip == null || bits == null) null else {
            val mask = if (bits == 0) 0L else (0xFFFFFFFFL shl (32-bits)) and 0xFFFFFFFFL
            val network = ip and mask
            val broadcast = network or (0xFFFFFFFFL xor mask)
            val first = if (bits <= 30) network + 1 else network
            val last = if (bits <= 30) broadcast - 1 else broadcast
            listOf("Red" to formatIpv4Long(network), "Primer host" to formatIpv4Long(first), "Último host" to formatIpv4Long(last), "Broadcast" to formatIpv4Long(broadcast))
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(address, { address = it }, Modifier.fillMaxWidth(), label = { Text("IPv4") })
        OutlinedTextField(prefix, { prefix = it }, Modifier.fillMaxWidth(), label = { Text("Prefijo CIDR") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (result == null) Text("Dirección o prefijo no válido.", color = Color.Gray)
        else result.forEach { (label, value) -> Text("$label: $value", color = Ink) }
    }
}

@Composable
internal fun UrlPartsTool() {
    var input by remember { mutableStateOf("https://example.com:8080/path?q=test#section") }
    val parts = remember(input) {
        try {
            val uri = URI(input.trim())
            listOf(
                "Esquema" to (uri.scheme ?: "—"),
                "Host" to (uri.host ?: "—"),
                "Puerto" to uri.port.toString(),
                "Ruta" to (uri.path ?: "—"),
                "Consulta" to (uri.rawQuery ?: "—"),
                "Fragmento" to (uri.fragment ?: "—")
            )
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("URL") })
        if (parts == null) Text("URL no válida.", color = Color.Gray)
        else parts.forEach { (label, value) -> Text("$label: $value", color = Ink) }
    }
}

@Composable
internal fun PortRangeTool() {
    var start by remember { mutableStateOf("8000") }
    var end by remember { mutableStateOf("8080") }
    val a = start.toIntOrNull()?.takeIf { it in 1..65535 }
    val b = end.toIntOrNull()?.takeIf { it in 1..65535 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(start, { start = it }, Modifier.fillMaxWidth(), label = { Text("Puerto inicial") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(end, { end = it }, Modifier.fillMaxWidth(), label = { Text("Puerto final") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(if (a != null && b != null && b >= a) "Puertos incluidos: ${b - a + 1}" else "Rango no válido.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun BandwidthTool() {
    var size by remember { mutableStateOf("100") }
    var speed by remember { mutableStateOf("20") }
    val mb = size.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val mbps = speed.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(size, { size = it }, Modifier.fillMaxWidth(), label = { Text("Tamaño del archivo (MB)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(speed, { speed = it }, Modifier.fillMaxWidth(), label = { Text("Velocidad (Mbps)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (mb == null || mbps == null) Text("Valores no válidos.", color = Color.Gray)
        else {
            val seconds = mb * 8 / mbps
            Text("Tiempo teórico: ${formatNumber(seconds)} s", color = Ink, fontSize = 19.sp)
        }
        Text("No incluye pérdidas, latencia ni sobrecarga de protocolo.", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
internal fun UrlCodecTool() {
    var input by remember { mutableStateOf("Pixelbox Lite & tools") }
    var decode by remember { mutableStateOf(false) }
    val output = remember(input, decode) {
        try {
            if (decode) URLDecoder.decode(input, "UTF-8") else URLEncoder.encode(input, "UTF-8")
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Codificar") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Decodificar") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto o URL") }, minLines = 3)
        Text(output ?: "No se pudo convertir.", color = Ink)
        output?.let { CopyTextButton(it) }
    }
}


@Composable
internal fun ExtensionTool() {
    var input by remember { mutableStateOf("/storage/emulated/0/Download/picture.final.png") }
    val name = input.trim().substringAfterLast('/').substringAfterLast('\\')
    val extension = name.substringAfterLast('.', "").lowercase()
    val stem = if (extension.isEmpty()) name else name.removeSuffix(".$extension")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Nombre o ruta de archivo") })
        Text("Nombre: $name\nNombre base: $stem\nExtensión: ${extension.ifEmpty { "sin extensión" }}", color = Ink)
    }
}

@Composable
internal fun FilenameTool() {
    var input by remember { mutableStateOf("Mi archivo: versión 1?.png") }
    val output = remember(input) {
        Normalizer.normalize(input, Normalizer.Form.NFKC)
            .replace(Regex("""[\\/:*?"<>|\p{Cntrl}]"""), "_")
            .replace(Regex("\\s+"), "_")
            .trim('_', '.')
            .take(180)
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Nombre de archivo") })
        Text(output, color = Ink, fontSize = 16.sp)
        CopyTextButton(output)
    }
}

@Composable
internal fun FileSizeUnitsTool() {
    var input by remember { mutableStateOf("1048576") }
    val bytes = input.toLongOrNull()?.takeIf { it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Tamaño en bytes") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (bytes == null) Text("Tamaño no válido.", color = Color.Gray)
        else {
            Text("Bytes: $bytes B", color = Ink)
            Text("KiB: ${formatNumber(bytes / 1024.0)}", color = Ink)
            Text("MiB: ${formatNumber(bytes / (1024.0 * 1024.0))}", color = Ink)
            Text("GiB: ${formatNumber(bytes / (1024.0 * 1024.0 * 1024.0))}", color = Ink)
        }
    }
}

@Composable
internal fun FileMetaTool() {
    val context = LocalContext.current
    var info by remember { mutableStateOf("Selecciona un archivo.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            info = try {
                val data = context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) to cursor.getLong(1) else null
                }
                val mime = context.contentResolver.getType(uri) ?: "desconocido"
                if (data == null) "No se pudo leer la información." else "Nombre: ${data.first}\nTamaño: ${data.second} bytes\nMIME: $mime\nURI: $uri"
            } catch (e: Exception) { "Error: " + (e.message ?: "no disponible") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Seleccionar archivo") }
        Text(info, color = Ink, fontSize = 12.sp)
        if (info.startsWith("Nombre:")) CopyTextButton(info)
    }
}

@Composable
internal fun TextViewerTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var content by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Selecciona un archivo de texto.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                status = "Leyendo archivo..."
                val loaded = withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            val bytes = readLimitedBytes(stream, 2_000_000)
                            String(bytes, Charsets.UTF_8)
                        } ?: error("No se pudo abrir el archivo.")
                    } catch (e: Exception) { "ERROR: " + (e.message ?: "lectura fallida") }
                }
                if (loaded.startsWith("ERROR:")) { content = ""; status = loaded.removePrefix("ERROR: ") }
                else { content = loaded; status = "Archivo cargado." }
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("text/*", "application/json", "application/xml")) }) { Text("Abrir archivo de texto") }
        Text(status, color = Color.Gray, fontSize = 12.sp)
        if (content.isNotEmpty()) {
            OutlinedTextField(content, {}, Modifier.fillMaxWidth().heightIn(min = 180.dp), readOnly = true, label = { Text("Contenido UTF-8") })
            CopyTextButton(content)
        }
    }
}

@Composable
internal fun TextStatsFileTool() {
    val context = LocalContext.current
    var stats by remember { mutableStateOf("Selecciona un archivo de texto.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            stats = try {
                val content = context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bytes = readLimitedBytes(stream, 2_000_000)
                    String(bytes, Charsets.UTF_8)
                } ?: error("No se pudo abrir.")
                "Caracteres: ${content.length}\nBytes UTF-8: ${content.toByteArray(Charsets.UTF_8).size}\nPalabras: ${Regex("[\\p{L}\\p{N}]+").findAll(content).count()}\nLíneas: ${content.lines().size}"
            } catch (e: Exception) { "Error: " + (e.message ?: "no se pudo leer") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("text/*", "application/json", "application/xml")) }) { Text("Seleccionar texto") }
        Text(stats, color = Ink)
    }
}

@Composable
internal fun ZipListTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("Selecciona un archivo ZIP.") }
    var entries by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                status = "Leyendo ZIP..."
                val result = withContext(Dispatchers.IO) {
                    try {
                        val list = mutableListOf<String>()
                        context.contentResolver.openInputStream(uri)?.use { input ->
                            ZipInputStream(input).use { zip ->
                                while (true) {
                                    val entry = zip.nextEntry ?: break
                                    list.add((if (entry.isDirectory) "[DIR] " else "") + entry.name + " — " + if (entry.size >= 0) "${entry.size} bytes" else "tamaño desconocido")
                                    zip.closeEntry()
                                }
                            }
                        } ?: error("No se pudo abrir el ZIP.")
                        Pair(list.take(500).joinToString("\n"), "Entradas encontradas: ${list.size}")
                    } catch (e: Exception) { Pair("", "Error: " + (e.message ?: "ZIP no válido")) }
                }
                entries = result.first
                status = result.second
            }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("application/zip", "application/octet-stream")) }) { Text("Abrir ZIP") }
        Text(status, color = Color.Gray, fontSize = 12.sp)
        if (entries.isNotEmpty()) { Text(entries, color = Ink, fontSize = 12.sp); CopyTextButton(entries) }
    }
}

@Composable
internal fun Base64FileTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var decode by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                status = "Codificando archivo..."
                val encoded = withContext(Dispatchers.IO) {
                    try {
                        val bytes = context.contentResolver.openInputStream(uri)?.use { readLimitedBytes(it, 5_000_000) } ?: error("No se pudo leer.")
                        Base64.encodeToString(bytes, Base64.NO_WRAP)
                    } catch (e: Exception) { "ERROR: " + (e.message ?: "falló") }
                }
                if (encoded.startsWith("ERROR:")) { status = encoded; output = "" }
                else { output = encoded; status = "Archivo codificado." }
            }
        }
    }
    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) {
            try {
                require(input.length <= 7_000_000) { "La entrada supera el límite permitido." }
                val bytes = Base64.decode(input.trim(), Base64.DEFAULT)
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
                status = "Archivo decodificado y guardado."
            } catch (e: Exception) { status = "Error: " + (e.message ?: "Base64 no válido") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !decode, onClick = { decode = false }, label = { Text("Archivo a Base64") })
            FilterChip(selected = decode, onClick = { decode = true }, label = { Text("Base64 a archivo") })
        }
        if (!decode) Button(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Seleccionar archivo") }
        else {
            OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Base64") }, minLines = 4)
            Button(onClick = { save.launch("Pixelbox-decodificado.bin") }, enabled = input.isNotBlank()) { Text("Decodificar y guardar") }
        }
        if (output.isNotEmpty()) { Text(output, color = Ink, fontSize = 11.sp); CopyTextButton(output) }
        if (status.isNotEmpty()) Text(status, color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
internal fun TextFileCompareTool() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var result by remember { mutableStateOf("Selecciona dos archivos de texto.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.size == 2) {
            scope.launch {
                result = "Comparando..."
                result = withContext(Dispatchers.IO) {
                    try {
                        val texts = uris.map { uri ->
                            context.contentResolver.openInputStream(uri)?.use { stream ->
                                val bytes = readLimitedBytes(stream, 1_000_000)
                                String(bytes, Charsets.UTF_8)
                            } ?: error("No se pudo leer un archivo.")
                        }
                        val a = texts[0].lines()
                        val b = texts[1].lines()
                        val differences = maxOf(a.size, b.size)
                        val lines = (0 until differences).mapNotNull { index ->
                            val left = a.getOrNull(index); val right = b.getOrNull(index)
                            if (left == right) null else "Línea ${index+1}:\nA: ${left ?: "(sin línea)"}\nB: ${right ?: "(sin línea)"}"
                        }
                        "Diferencias: ${lines.size}\n" + lines.take(100).joinToString("\n\n")
                    } catch (e: Exception) { "Error: " + (e.message ?: "no se pudieron comparar") }
                }
            }
        } else result = "Selecciona exactamente dos archivos."
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("text/*", "application/json", "application/xml")) }) { Text("Seleccionar dos archivos") }
        Text(result, color = Ink, fontSize = 12.sp)
        if (result.startsWith("Diferencias:")) CopyTextButton(result)
    }
}

@Composable
internal fun FileSignatureTool() {
    val context = LocalContext.current
    var result by remember { mutableStateOf("Selecciona un archivo.") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            result = try {
                val bytes = context.contentResolver.openInputStream(uri)?.use { stream -> ByteArray(16).also { stream.read(it) } }
                    ?: error("No se pudo leer.")
                val hex = bytes.joinToString(" ") { "%02X".format(it) }
                val type = when {
                    bytes.size >= 8 && bytes.take(8).map { it.toInt() and 255 } == listOf(137,80,78,71,13,10,26,10) -> "PNG"
                    bytes.size >= 3 && bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() -> "JPEG"
                    bytes.size >= 4 && String(bytes, 0, 4, Charsets.US_ASCII) == "%PDF" -> "PDF"
                    bytes.size >= 4 && String(bytes, 0, 2, Charsets.US_ASCII) == "PK" -> "ZIP"
                    bytes.size >= 6 && (String(bytes, 0, 6, Charsets.US_ASCII) == "GIF87a" || String(bytes, 0, 6, Charsets.US_ASCII) == "GIF89a") -> "GIF"
                    else -> "Desconocido"
                }
                "Firma: $type\nPrimeros bytes: $hex"
            } catch (e: Exception) { "Error: " + (e.message ?: "no se pudo leer") }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { picker.launch(arrayOf("*/*")) }) { Text("Analizar archivo") }
        Text(result, color = Ink, fontSize = 13.sp)
        if (result.startsWith("Firma:")) CopyTextButton(result)
    }
}


@Composable
internal fun DotProductTool() {
    var input by remember { mutableStateOf("1,2,3; 4,5,6") }
    val v = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Vector A; Vector B (x,y,z)") })
        if (v.size != 6) Text("Introduce seis componentes.", color = Color.Gray)
        else Text("A · B = ${formatNumber(v[0]*v[3] + v[1]*v[4] + v[2]*v[5])}", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun CrossProductTool() {
    var input by remember { mutableStateOf("1,0,0; 0,1,0") }
    val v = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Vector A; Vector B (x,y,z)") })
        if (v.size != 6) Text("Introduce seis componentes.", color = Color.Gray)
        else {
            val a = v[0]; val b = v[1]; val c = v[2]; val d = v[3]; val e = v[4]; val f = v[5]
            Text("A × B = (${formatNumber(b*f-c*e)}, ${formatNumber(c*d-a*f)}, ${formatNumber(a*e-b*d)})", color = Ink, fontSize = 17.sp)
        }
    }
}

@Composable
internal fun VectorNormalizeTool() {
    var input by remember { mutableStateOf("3,4,0") }
    val v = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Vector (x,y,z)") })
        if (v.size != 3) Text("Introduce tres componentes.", color = Color.Gray)
        else {
            val magnitude = sqrt(v.sumOf { it * it })
            if (magnitude == 0.0) Text("El vector cero no se puede normalizar.", color = Ink)
            else Text("Vector unitario: (${v.joinToString(", ") { formatNumber(it / magnitude) }})", color = Ink)
        }
    }
}

@Composable
internal fun VectorProjectionTool() {
    var input by remember { mutableStateOf("3,4,0; 1,0,0") }
    val v = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Vector A; Vector B (x,y,z)") })
        if (v.size != 6) Text("Introduce seis componentes.", color = Color.Gray)
        else {
            val a = v[0]; val b = v[1]; val c = v[2]; val d = v[3]; val e = v[4]; val f = v[5]
            val denominator = d*d + e*e + f*f
            if (denominator == 0.0) Text("El vector B no puede ser cero.", color = Ink)
            else {
                val factor = (a*d+b*e+c*f)/denominator
                Text("Proyección de A sobre B: (${formatNumber(factor*d)}, ${formatNumber(factor*e)}, ${formatNumber(factor*f)})", color = Ink)
            }
        }
    }
}

@Composable
internal fun TriangleAnglesTool() {
    var input by remember { mutableStateOf("5,6,7") }
    val sides = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() && n > 0 } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Lados a,b,c") })
        if (sides.size != 3 || sides[0]+sides[1] <= sides[2] || sides[0]+sides[2] <= sides[1] || sides[1]+sides[2] <= sides[0]) Text("Lados no válidos.", color = Color.Gray)
        else {
            val (a,b,c) = sides
            fun angle(opposite: Double, side1: Double, side2: Double) =
                Math.toDegrees(acos(((side1*side1+side2*side2-opposite*opposite)/(2*side1*side2)).coerceIn(-1.0,1.0)))
            Text("Ángulo A: ${formatNumber(angle(a,b,c))}°\nÁngulo B: ${formatNumber(angle(b,a,c))}°\nÁngulo C: ${formatNumber(angle(c,a,b))}°", color = Ink)
        }
    }
}

@Composable
internal fun CosineLawTool() {
    var b by remember { mutableStateOf("5") }
    var c by remember { mutableStateOf("7") }
    var angle by remember { mutableStateOf("60") }
    val x = b.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val y = c.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val a = angle.toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..180.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(b, { b = it }, Modifier.fillMaxWidth(), label = { Text("Lado b") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(c, { c = it }, Modifier.fillMaxWidth(), label = { Text("Lado c") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(angle, { angle = it }, Modifier.fillMaxWidth(), label = { Text("Ángulo incluido A (°)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (x != null && y != null && a != null) "Lado a: ${formatNumber(sqrt(x*x+y*y-2*x*y*cos(Math.toRadians(a))))}" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun SineLawTool() {
    var side by remember { mutableStateOf("10") }
    var angleA by remember { mutableStateOf("30") }
    var angleB by remember { mutableStateOf("45") }
    val a = side.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val aa = angleA.toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..180.0 }
    val ab = angleB.toDoubleOrNull()?.takeIf { it.isFinite() && it in 0.0..180.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(side, { side = it }, Modifier.fillMaxWidth(), label = { Text("Lado a") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(angleA, { angleA = it }, Modifier.fillMaxWidth(), label = { Text("Ángulo A (°)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(angleB, { angleB = it }, Modifier.fillMaxWidth(), label = { Text("Ángulo B (°)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (a == null || aa == null || ab == null || aa <= 0 || ab <= 0 || aa + ab >= 180) Text("Ángulos o lado no válidos.", color = Color.Gray)
        else Text("Lado b: ${formatNumber(a * sin(Math.toRadians(ab)) / sin(Math.toRadians(aa)))}", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun CircleTool() {
    var radius by remember { mutableStateOf("5") }
    val r = radius.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(radius, { radius = it }, Modifier.fillMaxWidth(), label = { Text("Radio") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (r == null) Text("Radio no válido.", color = Color.Gray)
        else {
            Text("Diámetro: ${formatNumber(2*r)}", color = Ink)
            Text("Circunferencia: ${formatNumber(2*PI*r)}", color = Ink)
            Text("Área: ${formatNumber(PI*r*r)}", color = Ink)
        }
    }
}

@Composable
internal fun RectangleDiagonalTool() {
    var width by remember { mutableStateOf("3") }
    var height by remember { mutableStateOf("4") }
    val w = width.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val h = height.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(width, { width = it }, Modifier.fillMaxWidth(), label = { Text("Ancho") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(height, { height = it }, Modifier.fillMaxWidth(), label = { Text("Alto") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (w != null && h != null) "Diagonal: ${formatNumber(sqrt(w*w+h*h))}" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun DistancePointLineTool() {
    var input by remember { mutableStateOf("2,3; 1,-1,0") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Punto (x,y); recta ax+by+c=0") })
        if (values.size != 5) Text("Introduce x,y,a,b,c.", color = Color.Gray)
        else {
            val (x,y,a,b,c) = values
            val denominator = sqrt(a*a+b*b)
            if (denominator == 0.0) Text("Los coeficientes a y b no pueden ser ambos cero.", color = Ink)
            else Text("Distancia: ${formatNumber(abs(a*x+b*y+c)/denominator)}", color = Ink, fontSize = 19.sp)
        }
    }
}


@Composable
internal fun VectorAngle2dTool() {
    var input by remember { mutableStateOf("1,0; 0,1") }
    val v = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Vector A (x,y); Vector B (x,y)") })
        if (v.size != 4) Text("Introduce cuatro componentes.", color = Color.Gray)
        else {
            val (ax, ay, bx, by) = v
            val ma = sqrt(ax*ax + ay*ay)
            val mb = sqrt(bx*bx + by*by)
            if (ma == 0.0 || mb == 0.0) Text("Los vectores deben ser distintos de cero.", color = Ink)
            else {
                val cosine = ((ax*bx + ay*by)/(ma*mb)).coerceIn(-1.0,1.0)
                Text("Ángulo: ${formatNumber(Math.toDegrees(acos(cosine)))}°", color = Ink, fontSize = 19.sp)
            }
        }
    }
}

@Composable
internal fun TrianglePerimeterTool() {
    var input by remember { mutableStateOf("3,4,5") }
    val sides = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() && n > 0 } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Lados a,b,c") })
        if (sides.size != 3 || sides[0]+sides[1] <= sides[2] || sides[0]+sides[2] <= sides[1] || sides[1]+sides[2] <= sides[0]) Text("Lados no válidos.", color = Color.Gray)
        else Text("Perímetro: ${formatNumber(sides.sum())}\nSemiperímetro: ${formatNumber(sides.sum()/2)}", color = Ink, fontSize = 18.sp)
    }
}


@Composable
internal fun GradientTool() {
    var first by remember { mutableStateOf("#718CA8") }
    var second by remember { mutableStateOf("#D8A4A0") }
    var angle by remember { mutableIntStateOf(135) }
    val css = "background: linear-gradient(${angle}deg, $first, $second);"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Color inicial") })
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Color final") })
        Text("Ángulo: $angle°", color = Ink)
        Slider(value = angle.toFloat(), onValueChange = { angle = it.toInt() }, valueRange = 0f..360f)
        Text(css, color = Ink, fontSize = 13.sp)
        CopyTextButton(css)
    }
}

@Composable
internal fun BoxShadowTool() {
    var x by remember { mutableIntStateOf(0) }
    var y by remember { mutableIntStateOf(4) }
    var blur by remember { mutableIntStateOf(12) }
    var spread by remember { mutableIntStateOf(0) }
    var color by remember { mutableStateOf("rgba(0,0,0,0.18)") }
    var inset by remember { mutableStateOf(false) }
    val css = "box-shadow: ${if (inset) "inset " else ""}${x}px ${y}px ${blur}px ${spread}px $color;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("X: $x px", color = Ink); Slider(value = x.toFloat(), onValueChange = { x = it.toInt() }, valueRange = -30f..30f)
        Text("Y: $y px", color = Ink); Slider(value = y.toFloat(), onValueChange = { y = it.toInt() }, valueRange = -30f..30f)
        Text("Blur: $blur px", color = Ink); Slider(value = blur.toFloat(), onValueChange = { blur = it.toInt() }, valueRange = 0f..50f)
        Text("Spread: $spread px", color = Ink); Slider(value = spread.toFloat(), onValueChange = { spread = it.toInt() }, valueRange = -20f..20f)
        OutlinedTextField(color, { color = it }, Modifier.fillMaxWidth(), label = { Text("Color CSS") })
        FilterChip(selected = inset, onClick = { inset = !inset }, label = { Text("Inset") })
        Text(css, color = Ink, fontSize = 12.sp); CopyTextButton(css)
    }
}

@Composable
internal fun TextShadowTool() {
    var x by remember { mutableIntStateOf(1) }
    var y by remember { mutableIntStateOf(2) }
    var blur by remember { mutableIntStateOf(3) }
    var color by remember { mutableStateOf("#888888") }
    val css = "text-shadow: ${x}px ${y}px ${blur}px $color;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("X: $x px", color = Ink); Slider(value = x.toFloat(), onValueChange = { x = it.toInt() }, valueRange = -20f..20f)
        Text("Y: $y px", color = Ink); Slider(value = y.toFloat(), onValueChange = { y = it.toInt() }, valueRange = -20f..20f)
        Text("Blur: $blur px", color = Ink); Slider(value = blur.toFloat(), onValueChange = { blur = it.toInt() }, valueRange = 0f..30f)
        OutlinedTextField(color, { color = it }, Modifier.fillMaxWidth(), label = { Text("Color") })
        Text(css, color = Ink); CopyTextButton(css)
    }
}

@Composable
internal fun OutlineTool() {
    var width by remember { mutableIntStateOf(2) }
    var offset by remember { mutableIntStateOf(2) }
    var style by remember { mutableStateOf("solid") }
    var color by remember { mutableStateOf("#718CA8") }
    val css = "outline: ${width}px $style $color;\noutline-offset: ${offset}px;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Grosor: $width px", color = Ink); Slider(value = width.toFloat(), onValueChange = { width = it.toInt() }, valueRange = 0f..16f)
        Text("Separación: $offset px", color = Ink); Slider(value = offset.toFloat(), onValueChange = { offset = it.toInt() }, valueRange = -10f..20f)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("solid", "dashed", "dotted", "double").forEach { item -> FilterChip(selected = style == item, onClick = { style = item }, label = { Text(item, fontSize = 10.sp) }) }
        }
        OutlinedTextField(color, { color = it }, Modifier.fillMaxWidth(), label = { Text("Color") })
        Text(css, color = Ink, fontSize = 12.sp); CopyTextButton(css)
    }
}

@Composable
internal fun CssFilterTool() {
    var brightness by remember { mutableIntStateOf(100) }
    var contrast by remember { mutableIntStateOf(100) }
    var saturation by remember { mutableIntStateOf(100) }
    var blur by remember { mutableIntStateOf(0) }
    val css = "filter: brightness($brightness%) contrast($contrast%) saturate($saturation%) blur(${blur}px);"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Brillo: $brightness%", color = Ink); Slider(value = brightness.toFloat(), onValueChange = { brightness = it.toInt() }, valueRange = 0f..200f)
        Text("Contraste: $contrast%", color = Ink); Slider(value = contrast.toFloat(), onValueChange = { contrast = it.toInt() }, valueRange = 0f..200f)
        Text("Saturación: $saturation%", color = Ink); Slider(value = saturation.toFloat(), onValueChange = { saturation = it.toInt() }, valueRange = 0f..200f)
        Text("Desenfoque: $blur px", color = Ink); Slider(value = blur.toFloat(), onValueChange = { blur = it.toInt() }, valueRange = 0f..20f)
        Text(css, color = Ink, fontSize = 12.sp); CopyTextButton(css)
    }
}

@Composable
internal fun ObjectFitTool() {
    var fit by remember { mutableStateOf("cover") }
    val css = "object-fit: $fit;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("cover", "contain", "fill", "none", "scale-down").forEach { item ->
            FilterChip(selected = fit == item, onClick = { fit = item }, label = { Text(item) })
        }
        Text(css, color = Ink); CopyTextButton(css)
    }
}

@Composable
internal fun CssGapTool() {
    var row by remember { mutableIntStateOf(12) }
    var column by remember { mutableIntStateOf(12) }
    val css = "row-gap: ${row}px;\ncolumn-gap: ${column}px;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Separación vertical: $row px", color = Ink); Slider(value = row.toFloat(), onValueChange = { row = it.toInt() }, valueRange = 0f..64f)
        Text("Separación horizontal: $column px", color = Ink); Slider(value = column.toFloat(), onValueChange = { column = it.toInt() }, valueRange = 0f..64f)
        Text(css, color = Ink); CopyTextButton(css)
    }
}

@Composable
internal fun ZIndexTool() {
    var index by remember { mutableIntStateOf(1) }
    val css = "z-index: $index;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Nivel: $index", color = Ink, fontSize = 18.sp)
        Slider(value = index.toFloat(), onValueChange = { index = it.toInt() }, valueRange = -100f..100f)
        Text(css, color = Ink); CopyTextButton(css)
    }
}

@Composable
internal fun CssPositionTool() {
    var position by remember { mutableStateOf("relative") }
    var top by remember { mutableIntStateOf(0) }
    var left by remember { mutableIntStateOf(0) }
    val css = "position: $position;\ntop: ${top}px;\nleft: ${left}px;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("static", "relative", "absolute", "fixed", "sticky").forEach { item ->
            FilterChip(selected = position == item, onClick = { position = item }, label = { Text(item) })
        }
        Text("Top: $top px", color = Ink); Slider(value = top.toFloat(), onValueChange = { top = it.toInt() }, valueRange = -100f..100f)
        Text("Left: $left px", color = Ink); Slider(value = left.toFloat(), onValueChange = { left = it.toInt() }, valueRange = -100f..100f)
        Text(css, color = Ink, fontSize = 12.sp); CopyTextButton(css)
    }
}


@Composable
internal fun CssVariablesTool() {
    var primary by remember { mutableStateOf("#718CA8") }
    var secondary by remember { mutableStateOf("#D8A4A0") }
    var radius by remember { mutableIntStateOf(12) }
    var spacing by remember { mutableIntStateOf(8) }
    val css = ":root {\n  --color-primary: $primary;\n  --color-secondary: $secondary;\n  --radius: ${radius}px;\n  --spacing: ${spacing}px;\n}"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(primary, { primary = it }, Modifier.fillMaxWidth(), label = { Text("Color principal") })
        OutlinedTextField(secondary, { secondary = it }, Modifier.fillMaxWidth(), label = { Text("Color secundario") })
        Text("Radio: $radius px", color = Ink); Slider(value = radius.toFloat(), onValueChange = { radius = it.toInt() }, valueRange = 0f..32f)
        Text("Espaciado: $spacing px", color = Ink); Slider(value = spacing.toFloat(), onValueChange = { spacing = it.toInt() }, valueRange = 0f..40f)
        Text(css, color = Ink, fontSize = 12.sp)
        CopyTextButton(css)
    }
}


@Composable
internal fun VoltageDividerTool() {
    var input by remember { mutableStateOf("12,1000,1000") }
    val values = remember(input) { input.split(",", ";", " ").mapNotNull { it.trim().toDoubleOrNull()?.takeIf { n -> n.isFinite() } } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Vin (V), R1 (Ω), R2 (Ω)") })
        if (values.size != 3 || values[1] <= 0 || values[2] <= 0) Text("Valores no válidos.", color = Color.Gray)
        else Text("Voltaje de salida: ${formatNumber(values[0] * values[2] / (values[1] + values[2]))} V", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun FrequencyPeriodTool() {
    var input by remember { mutableStateOf("440") }
    var mode by remember { mutableStateOf(false) }
    val value = input.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !mode, onClick = { mode = false }, label = { Text("Frecuencia → período") })
            FilterChip(selected = mode, onClick = { mode = true }, label = { Text("Período → frecuencia") })
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text(if (mode) "Período (s)" else "Frecuencia (Hz)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (value == null) "Valor no válido." else if (mode) "Frecuencia: ${formatNumber(1 / value)} Hz" else "Período: ${formatNumber(1 / value)} s", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun DecibelTool() {
    var ratio by remember { mutableStateOf("10") }
    var power by remember { mutableStateOf(true) }
    val value = ratio.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FilterChip(selected = power, onClick = { power = true }, label = { Text("Potencia (10 log)") })
        FilterChip(selected = !power, onClick = { power = false }, label = { Text("Amplitud (20 log)") })
        OutlinedTextField(ratio, { ratio = it }, Modifier.fillMaxWidth(), label = { Text("Relación (mayor que cero)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (value != null) "Nivel: ${formatNumber((if (power) 10 else 20) * log10(value))} dB" else "Relación no válida.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun ThermalExpansionTool() {
    var length by remember { mutableStateOf("2") }
    var coefficient by remember { mutableStateOf("0.000012") }
    var delta by remember { mutableStateOf("50") }
    val l = length.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val a = coefficient.toDoubleOrNull()?.takeIf { it.isFinite() }
    val t = delta.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(length, { length = it }, Modifier.fillMaxWidth(), label = { Text("Longitud inicial (m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(coefficient, { coefficient = it }, Modifier.fillMaxWidth(), label = { Text("Coeficiente α (1/°C)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(delta, { delta = it }, Modifier.fillMaxWidth(), label = { Text("Cambio de temperatura (°C)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (l != null && a != null && t != null) "Cambio de longitud: ${formatNumber(l * a * t)} m" else "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun RcTimeTool() {
    var resistance by remember { mutableStateOf("1000") }
    var capacitance by remember { mutableStateOf("0.000001") }
    val r = resistance.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val c = capacitance.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(resistance, { resistance = it }, Modifier.fillMaxWidth(), label = { Text("Resistencia (Ω)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(capacitance, { capacitance = it }, Modifier.fillMaxWidth(), label = { Text("Capacitancia (F)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (r != null && c != null) "Constante de tiempo: ${formatNumber(r*c)} s" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun CapacitorEnergyTool() {
    var capacitance by remember { mutableStateOf("0.001") }
    var voltage by remember { mutableStateOf("12") }
    val c = capacitance.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val v = voltage.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(capacitance, { capacitance = it }, Modifier.fillMaxWidth(), label = { Text("Capacitancia (F)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(voltage, { voltage = it }, Modifier.fillMaxWidth(), label = { Text("Voltaje (V)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (c != null && v != null) "Energía: ${formatNumber(0.5*c*v*v)} J" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun SpringEnergyTool() {
    var spring by remember { mutableStateOf("100") }
    var extension by remember { mutableStateOf("0.05") }
    val k = spring.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 }
    val x = extension.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(spring, { spring = it }, Modifier.fillMaxWidth(), label = { Text("Constante k (N/m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(extension, { extension = it }, Modifier.fillMaxWidth(), label = { Text("Deformación x (m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (k != null && x != null) "Energía: ${formatNumber(0.5*k*x*x)} J" else "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun GravityFieldTool() {
    var mass by remember { mutableStateOf("5.972e24") }
    var radius by remember { mutableStateOf("6371000") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val r = radius.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa central (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(radius, { radius = it }, Modifier.fillMaxWidth(), label = { Text("Distancia al centro (m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && r != null) "Campo gravitatorio: ${formatNumber(6.67430e-11 * m / (r*r))} m/s²" else "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun EscapeVelocityTool() {
    var mass by remember { mutableStateOf("5.972e24") }
    var radius by remember { mutableStateOf("6371000") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val r = radius.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa del cuerpo (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(radius, { radius = it }, Modifier.fillMaxWidth(), label = { Text("Radio desde el centro (m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && r != null) "Velocidad de escape: ${formatNumber(sqrt(2 * 6.67430e-11 * m / r))} m/s" else "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun OrbitalSpeedTool() {
    var mass by remember { mutableStateOf("5.972e24") }
    var radius by remember { mutableStateOf("7000000") }
    val m = mass.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val r = radius.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(mass, { mass = it }, Modifier.fillMaxWidth(), label = { Text("Masa central (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(radius, { radius = it }, Modifier.fillMaxWidth(), label = { Text("Radio orbital desde el centro (m)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (m != null && r != null) "Velocidad orbital: ${formatNumber(sqrt(6.67430e-11 * m / r))} m/s" else "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}


private fun parseIsoDate(value: String): Date? =
    try { SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(value.trim()) } catch (_: Exception) { null }

@Composable
internal fun DayOfYearTool() {
    var input by remember { mutableStateOf("2026-12-31") }
    val date = remember(input) { parseIsoDate(input) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Fecha yyyy-MM-dd") })
        val output = date?.let { Calendar.getInstance().apply { time = it }.get(Calendar.DAY_OF_YEAR) }
        Text(output?.let { "Día del año: $it" } ?: "Fecha no válida.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun WeekNumberTool() {
    var input by remember { mutableStateOf("2026-12-31") }
    val date = remember(input) { parseIsoDate(input) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Fecha yyyy-MM-dd") })
        val output = date?.let { Calendar.getInstance().apply { firstDayOfWeek = Calendar.MONDAY; minimalDaysInFirstWeek = 4; time = it }.get(Calendar.WEEK_OF_YEAR) }
        Text(output?.let { "Semana ISO aproximada: $it" } ?: "Fecha no válida.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun LeapYearTool() {
    var input by remember { mutableStateOf("2028") }
    val year = input.toIntOrNull()?.takeIf { it in 1..9999 }
    val leap = year?.let { it % 400 == 0 || (it % 4 == 0 && it % 100 != 0) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Año") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(if (leap == null) "Año no válido." else if (leap) "$year es bisiesto." else "$year no es bisiesto.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun DurationFormatTool() {
    var input by remember { mutableStateOf("3661") }
    val seconds = input.toLongOrNull()?.takeIf { it >= 0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Duración en segundos") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(seconds?.let { "%02d:%02d:%02d".format(it/3600, (it%3600)/60, it%60) } ?: "Duración no válida.", color = Ink, fontSize = 24.sp)
    }
}

@Composable
internal fun BusinessDaysTool() {
    var input by remember { mutableStateOf("2026-01-01") }
    var count by remember { mutableStateOf("10") }
    val date = remember(input) { parseIsoDate(input) }
    val days = count.toIntOrNull()?.takeIf { it in -100000..100000 }
    val output = remember(date, days) {
        if (date == null || days == null) null
        else {
            val cal = Calendar.getInstance().apply { time = date }
            var remaining = abs(days)
            val direction = if (days < 0) -1 else 1
            while (remaining > 0) {
                cal.add(Calendar.DAY_OF_MONTH, direction)
                if (cal.get(Calendar.DAY_OF_WEEK) !in listOf(Calendar.SATURDAY, Calendar.SUNDAY)) remaining--
            }
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Fecha inicial yyyy-MM-dd") })
        OutlinedTextField(count, { count = it }, Modifier.fillMaxWidth(), label = { Text("Días hábiles a sumar (puede ser negativo)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(output ?: "Valores no válidos.", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun TimeZoneTool() {
    var timestamp by remember { mutableStateOf("1767225600") }
    var zone by remember { mutableStateOf("America/Asuncion") }
    val seconds = timestamp.toLongOrNull()
    val output = remember(seconds, zone) {
        try {
            val value = seconds ?: error("Timestamp no válido.")
            require(value <= Long.MAX_VALUE / 1000L && value >= Long.MIN_VALUE / 1000L) { "Timestamp fuera de rango." }
            val tz = TimeZone.getTimeZone(zone.trim())
            require(zone.trim().isNotEmpty() && (tz.id == zone.trim() || zone.trim() == "GMT")) { "Zona horaria no reconocida." }
            SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US).apply { timeZone = tz }.format(Date(value * 1000L))
        } catch (e: Exception) { "Error: " + (e.message ?: "zona no válida") }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(timestamp, { timestamp = it }, Modifier.fillMaxWidth(), label = { Text("Timestamp Unix en segundos") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(zone, { zone = it }, Modifier.fillMaxWidth(), label = { Text("Zona, ej. America/Asuncion") })
        Text(output, color = Ink, fontSize = 15.sp)
    }
}

@Composable
internal fun DateFormatTool() {
    var input by remember { mutableStateOf("2026-12-31") }
    var format by remember { mutableStateOf("dd/MM/yyyy") }
    val date = remember(input) { parseIsoDate(input) }
    val output = remember(date, format) {
        try { date?.let { SimpleDateFormat(format, Locale.getDefault()).format(it) } ?: "Fecha no válida." }
        catch (_: Exception) { "Formato no válido." }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Fecha ISO yyyy-MM-dd") })
        OutlinedTextField(format, { format = it }, Modifier.fillMaxWidth(), label = { Text("Formato de salida") })
        Text(output, color = Ink, fontSize = 18.sp)
        if (date != null) CopyTextButton(output)
    }
}

@Composable
internal fun DateAddMonthsTool() {
    var input by remember { mutableStateOf("2026-01-31") }
    var months by remember { mutableStateOf("1") }
    val date = remember(input) { parseIsoDate(input) }
    val count = months.toIntOrNull()?.takeIf { it in -1200..1200 }
    val output = remember(date, count) {
        if (date == null || count == null) null
        else SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().apply { time = date; add(Calendar.MONTH, count) }.time)
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Fecha yyyy-MM-dd") })
        OutlinedTextField(months, { months = it }, Modifier.fillMaxWidth(), label = { Text("Meses a sumar (negativo para restar)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(output ?: "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun WorkDaysCountTool() {
    var start by remember { mutableStateOf("2026-01-01") }
    var end by remember { mutableStateOf("2026-01-31") }
    val first = remember(start) { parseIsoDate(start) }
    val last = remember(end) { parseIsoDate(end) }
    val count = remember(first, last) {
        if (first == null || last == null || last.before(first) || (last.time - first.time) / 86_400_000L > 100_000L) null
        else {
            val cal = Calendar.getInstance().apply { time = first }
            var total = 0
            while (!cal.time.after(last)) {
                if (cal.get(Calendar.DAY_OF_WEEK) !in listOf(Calendar.SATURDAY, Calendar.SUNDAY)) total++
                cal.add(Calendar.DAY_OF_MONTH, 1)
            }
            total
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(start, { start = it }, Modifier.fillMaxWidth(), label = { Text("Desde yyyy-MM-dd") })
        OutlinedTextField(end, { end = it }, Modifier.fillMaxWidth(), label = { Text("Hasta yyyy-MM-dd") })
        Text(count?.let { "Días hábiles incluidos: $it" } ?: "Rango no válido.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun CountdownDateTool() {
    var input by remember { mutableStateOf("2027-01-01 00:00") }
    val target = remember(input) {
        try { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { isLenient = false }.parse(input) } catch (_: Exception) { null }
    }
    val remaining = target?.time?.minus(System.currentTimeMillis())
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Fecha y hora yyyy-MM-dd HH:mm") })
        Text(remaining?.let {
            val seconds = abs(it / 1000)
            val text = "${seconds / 86400} días, ${(seconds % 86400) / 3600} h, ${(seconds % 3600) / 60} min"
            if (it >= 0) "Faltan $text" else "Pasó hace $text"
        } ?: "Fecha no válida.", color = Ink, fontSize = 18.sp)
    }
}


@Composable
internal fun TextRepeatTool() {
    var input by remember { mutableStateOf("Pixelbox") }
    var count by remember { mutableStateOf("3") }
    val n = count.toIntOrNull()?.takeIf { it in 1..1000 }
    val output = remember(input, n) { if (n != null && input.length.toLong() * n <= 100_000) input.repeat(n) else null }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") })
        OutlinedTextField(count, { count = it }, Modifier.fillMaxWidth(), label = { Text("Repeticiones (1 a 1000)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (output == null) Text("Entrada demasiado grande o cantidad no válida.", color = Color.Gray)
        else { Text(output, color = Ink, fontSize = 12.sp); CopyTextButton(output) }
    }
}

@Composable
internal fun LinePrefixTool() {
    var input by remember { mutableStateOf("Primera\nSegunda\nTercera") }
    var prefix by remember { mutableStateOf("> ") }
    var suffix by remember { mutableStateOf("") }
    val output = remember(input, prefix, suffix) { input.lines().joinToString("\n") { prefix + it + suffix } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        OutlinedTextField(prefix, { prefix = it }, Modifier.fillMaxWidth(), label = { Text("Prefijo") })
        OutlinedTextField(suffix, { suffix = it }, Modifier.fillMaxWidth(), label = { Text("Sufijo") })
        Text(output, color = Ink, fontSize = 12.sp); CopyTextButton(output)
    }
}

@Composable
internal fun ExtractEmailTool() {
    var input by remember { mutableStateOf("Contacta con soporte@example.com o info@pixelbox.app") }
    val emails = remember(input) { Regex("[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}").findAll(input).map { it.value }.distinct().toList() }
    val output = emails.joinToString("\n")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text(if (emails.isEmpty()) "No se encontraron correos." else "${emails.size} correos:\n$output", color = Ink)
        if (output.isNotEmpty()) CopyTextButton(output)
    }
}

@Composable
internal fun ExtractUrlTool() {
    var input by remember { mutableStateOf("Visita https://example.com o https://pixelbox.app/tools") }
    val urls = remember(input) { Regex("https?://[^\\s<>\\\"]+").findAll(input).map { it.value.trimEnd('.', ',', ')', ']') }.distinct().toList() }
    val output = urls.joinToString("\n")
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text(if (urls.isEmpty()) "No se encontraron enlaces." else "${urls.size} enlaces:\n$output", color = Ink)
        if (output.isNotEmpty()) CopyTextButton(output)
    }
}

@Composable
internal fun SentenceCountTool() {
    var input by remember { mutableStateOf("Pixelbox Lite es una caja de herramientas. Funciona sin conexión. Y sigue creciendo.") }
    val sentences = remember(input) { input.trim().split(Regex("[.!?]+")).count { it.isNotBlank() } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text("Oraciones detectadas: $sentences", color = Ink, fontSize = 19.sp)
    }
}

@Composable
internal fun TextWrapTool() {
    var input by remember { mutableStateOf("Pixelbox Lite organiza herramientas locales para trabajar sin depender de servicios externos.") }
    var width by remember { mutableIntStateOf(40) }
    val output = remember(input, width) {
        input.lines().joinToString("\n") { line ->
            line.split(Regex("\\s+")).fold(mutableListOf<String>()) { lines, word ->
                if (lines.isEmpty() || lines.last().length + word.length + 1 > width) lines.add(word)
                else lines[lines.lastIndex] = lines.last() + " " + word
                lines
            }.joinToString("\n")
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text("Ancho: $width caracteres", color = Ink)
        Slider(value = width.toFloat(), onValueChange = { width = it.toInt() }, valueRange = 10f..120f, steps = 109)
        Text(output, color = Ink, fontSize = 12.sp); CopyTextButton(output)
    }
}

@Composable
internal fun SpacesTool() {
    var input by remember { mutableStateOf("  Pixelbox    Lite\n\n  herramientas   offline ") }
    val output = remember(input) { input.lines().map { it.trim().replace(Regex("\\s+"), " ") }.filter { it.isNotEmpty() }.joinToString("\n") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 4)
        Text(output, color = Ink); CopyTextButton(output)
    }
}

@Composable
internal fun RemoveAccentsTool() {
    var input by remember { mutableStateOf("Información, matemáticas y tecnología") }
    val output = remember(input) { Normalizer.normalize(input, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") })
        Text(output, color = Ink); CopyTextButton(output)
    }
}

@Composable
internal fun Rot13Tool() {
    var input by remember { mutableStateOf("Pixelbox Lite") }
    val output = remember(input) {
        input.map { ch ->
            when (ch) {
                in 'a'..'z' -> 'a' + (ch - 'a' + 13) % 26
                in 'A'..'Z' -> 'A' + (ch - 'A' + 13) % 26
                else -> ch
            }
        }.joinToString("")
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") })
        Text(output, color = Ink); CopyTextButton(output)
    }
}

@Composable
internal fun TextShaTool() {
    var input by remember { mutableStateOf("Pixelbox Lite") }
    val digest = remember(input) { MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) } }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Texto") }, minLines = 3)
        Text(digest, color = Ink, fontSize = 12.sp); CopyTextButton(digest)
    }
}


@Composable
internal fun FontStyleTool() {
    var size by remember { mutableIntStateOf(16) }
    var weight by remember { mutableIntStateOf(400) }
    var family by remember { mutableStateOf("sans-serif") }
    val css = "font-size: ${size}px;\nfont-weight: $weight;\nfont-family: $family;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Tamaño: $size px", color = Ink); Slider(value = size.toFloat(), onValueChange = { size = it.toInt() }, valueRange = 8f..72f)
        Text("Peso: $weight", color = Ink); Slider(value = weight.toFloat(), onValueChange = { weight = it.toInt() }, valueRange = 100f..900f, steps = 7)
        listOf("sans-serif", "serif", "monospace", "cursive").forEach { item -> FilterChip(selected = family == item, onClick = { family = item }, label = { Text(item) }) }
        Text(css, color = Ink, fontSize = 12.sp); CopyTextButton(css)
    }
}

@Composable
internal fun LineHeightTool() {
    var value by remember { mutableFloatStateOf(1.5f) }
    val css = "line-height: ${String.format(Locale.US, "%.2f", value)};"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Interlineado: ${String.format(Locale.US, "%.2f", value)}", color = Ink)
        Slider(value = value, onValueChange = { value = it }, valueRange = 0.8f..3f)
        Text(css, color = Ink); CopyTextButton(css)
    }
}

@Composable
internal fun LetterSpacingTool() {
    var value by remember { mutableFloatStateOf(0f) }
    val css = "letter-spacing: ${String.format(Locale.US, "%.1f", value)}px;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Espaciado: ${String.format(Locale.US, "%.1f", value)} px", color = Ink)
        Slider(value = value, onValueChange = { value = it }, valueRange = -5f..20f)
        Text(css, color = Ink); CopyTextButton(css)
    }
}

@Composable
internal fun TextDecorationTool() {
    var decoration by remember { mutableStateOf("underline") }
    var style by remember { mutableStateOf("solid") }
    val css = "text-decoration-line: $decoration;\ntext-decoration-style: $style;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("none", "underline", "overline", "line-through").forEach { item ->
            FilterChip(selected = decoration == item, onClick = { decoration = item }, label = { Text(item) })
        }
        listOf("solid", "double", "dotted", "dashed", "wavy").forEach { item ->
            FilterChip(selected = style == item, onClick = { style = item }, label = { Text(item) })
        }
        Text(css, color = Ink, fontSize = 12.sp); CopyTextButton(css)
    }
}

@Composable
internal fun BorderRadiusTool() {
    var tl by remember { mutableIntStateOf(12) }
    var tr by remember { mutableIntStateOf(12) }
    var br by remember { mutableIntStateOf(12) }
    var bl by remember { mutableIntStateOf(12) }
    val css = "border-radius: ${tl}px ${tr}px ${br}px ${bl}px;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Superior izquierdo" to tl, "Superior derecho" to tr, "Inferior derecho" to br, "Inferior izquierdo" to bl).forEach { (label, v) ->
            Text("$label: $v px", color = Ink)
            Slider(value = v.toFloat(), onValueChange = { n -> when(label) { "Superior izquierdo" -> tl=n.toInt(); "Superior derecho" -> tr=n.toInt(); "Inferior derecho" -> br=n.toInt(); else -> bl=n.toInt() } }, valueRange = 0f..64f)
        }
        Text(css, color = Ink, fontSize = 12.sp); CopyTextButton(css)
    }
}

@Composable
internal fun SpacingCssTool() {
    var margin by remember { mutableIntStateOf(8) }
    var padding by remember { mutableIntStateOf(12) }
    val css = "margin: ${margin}px;\npadding: ${padding}px;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Margin: $margin px", color = Ink); Slider(value = margin.toFloat(), onValueChange = { margin = it.toInt() }, valueRange = 0f..80f)
        Text("Padding: $padding px", color = Ink); Slider(value = padding.toFloat(), onValueChange = { padding = it.toInt() }, valueRange = 0f..80f)
        Text(css, color = Ink); CopyTextButton(css)
    }
}

@Composable
internal fun DimensionsCssTool() {
    var width by remember { mutableStateOf("100%") }
    var height by remember { mutableStateOf("auto") }
    var maxWidth by remember { mutableStateOf("1200px") }
    val css = "width: $width;\nheight: $height;\nmax-width: $maxWidth;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(width, { width = it }, Modifier.fillMaxWidth(), label = { Text("Width") })
        OutlinedTextField(height, { height = it }, Modifier.fillMaxWidth(), label = { Text("Height") })
        OutlinedTextField(maxWidth, { maxWidth = it }, Modifier.fillMaxWidth(), label = { Text("Max-width") })
        Text(css, color = Ink, fontSize = 12.sp); CopyTextButton(css)
    }
}

@Composable
internal fun FlexGrowTool() {
    var grow by remember { mutableIntStateOf(1) }
    var shrink by remember { mutableIntStateOf(1) }
    var basis by remember { mutableStateOf("auto") }
    val css = "flex: $grow $shrink $basis;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Grow: $grow", color = Ink); Slider(value = grow.toFloat(), onValueChange = { grow = it.toInt() }, valueRange = 0f..10f, steps = 9)
        Text("Shrink: $shrink", color = Ink); Slider(value = shrink.toFloat(), onValueChange = { shrink = it.toInt() }, valueRange = 0f..10f, steps = 9)
        OutlinedTextField(basis, { basis = it }, Modifier.fillMaxWidth(), label = { Text("Flex-basis") })
        Text(css, color = Ink); CopyTextButton(css)
    }
}

@Composable
internal fun GridAreasTool() {
    var rows by remember { mutableStateOf("header header\nmenu main\nfooter footer") }
    val areas = remember(rows) {
        val names = rows.lines().filter { it.isNotBlank() }.map { row -> row.trim().split(Regex("\\s+")).joinToString(" ") { "\"$it\"" } }
        "grid-template-areas: " + names.joinToString(" ") + ";"
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(rows, { rows = it }, Modifier.fillMaxWidth(), label = { Text("Nombres por celda, una fila por línea") }, minLines = 4)
        Text(areas, color = Ink, fontSize = 12.sp); CopyTextButton(areas)
    }
}

@Composable
internal fun CursorCssTool() {
    var cursor by remember { mutableStateOf("pointer") }
    val options = listOf("auto", "default", "pointer", "wait", "text", "move", "not-allowed", "grab", "crosshair", "zoom-in")
    val css = "cursor: $cursor;"
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { item -> FilterChip(selected = cursor == item, onClick = { cursor = item }, label = { Text(item) }) }
        Text(css, color = Ink); CopyTextButton(css)
    }
}


private fun hexColor(value: String): Int? =
    try { AndroidColor.parseColor(value.trim()) } catch (_: Exception) { null }

private fun rgbHex(r: Int, g: Int, b: Int): String = "#%02X%02X%02X".format(r.coerceIn(0,255), g.coerceIn(0,255), b.coerceIn(0,255))

@Composable
internal fun ColorBlendTool() {
    var first by remember { mutableStateOf("#718CA8") }
    var second by remember { mutableStateOf("#D8A4A0") }
    var ratio by remember { mutableFloatStateOf(0.5f) }
    val c1 = remember(first) { hexColor(first) }
    val c2 = remember(second) { hexColor(second) }
    val result = if (c1 != null && c2 != null) {
        val r = (((c1 shr 16 and 255) * (1-ratio)) + ((c2 shr 16 and 255) * ratio)).toInt()
        val g = (((c1 shr 8 and 255) * (1-ratio)) + ((c2 shr 8 and 255) * ratio)).toInt()
        val b = (((c1 and 255) * (1-ratio)) + ((c2 and 255) * ratio)).toInt()
        rgbHex(r,g,b)
    } else null
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Color A") })
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Color B") })
        Text("Mezcla: ${(ratio*100).toInt()}% B", color = Ink)
        Slider(value = ratio, onValueChange = { ratio = it })
        if (result == null) Text("Colores no válidos.", color = Color.Gray)
        else {
            Box(Modifier.fillMaxWidth().height(80.dp).background(Color(AndroidColor.parseColor(result)), RoundedCornerShape(10.dp)))
            Text(result, color = Ink); CopyTextButton(result)
        }
    }
}

@Composable
internal fun ComplementaryTool() {
    var input by remember { mutableStateOf("#718CA8") }
    val color = remember(input) { hexColor(input) }
    val output = color?.let { rgbHex(255-(it shr 16 and 255),255-(it shr 8 and 255),255-(it and 255)) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Color HEX") })
        if (output == null) Text("Color no válido.", color = Color.Gray)
        else {
            Box(Modifier.fillMaxWidth().height(90.dp).background(Color(AndroidColor.parseColor(output)), RoundedCornerShape(10.dp)))
            Text("Complementario: $output", color = Ink); CopyTextButton(output)
        }
    }
}

@Composable
internal fun LuminanceTool() {
    var input by remember { mutableStateOf("#718CA8") }
    val color = remember(input) { hexColor(input) }
    val luminance = color?.let { value ->
        fun channel(c: Int): Double {
            val s = c / 255.0
            return if (s <= 0.04045) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        0.2126*channel(value shr 16 and 255)+0.7152*channel(value shr 8 and 255)+0.0722*channel(value and 255)
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Color HEX") })
        Text(luminance?.let { "Luminancia relativa: ${String.format(Locale.US, "%.4f", it)}" } ?: "Color no válido.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun TemperatureColorTool() {
    var input by remember { mutableStateOf("6500") }
    val kelvin = input.toDoubleOrNull()?.takeIf { it.isFinite() && it in 1000.0..40000.0 }
    val output = kelvin?.let { k ->
        val temp = k / 100.0
        val red = if (temp <= 66) 255.0 else 329.698727446 * (temp - 60).pow(-0.1332047592)
        val green = if (temp <= 66) 99.4708025861 * ln(temp) - 161.1195681661 else 288.1221695283 * (temp - 60).pow(-0.0755148492)
        val blue = when {
            temp >= 66 -> 255.0
            temp <= 19 -> 0.0
            else -> 138.5177312231 * ln(temp - 10) - 305.0447927307
        }
        rgbHex(red.toInt(), green.toInt(), blue.toInt())
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Temperatura Kelvin (1000–40000)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        if (output == null) Text("Temperatura no válida.", color = Color.Gray)
        else {
            Box(Modifier.fillMaxWidth().height(90.dp).background(Color(AndroidColor.parseColor(output)), RoundedCornerShape(10.dp)))
            Text("RGB aproximado: $output", color = Ink); CopyTextButton(output)
        }
    }
}

@Composable
internal fun TintShadeTool() {
    var input by remember { mutableStateOf("#718CA8") }
    var amount by remember { mutableFloatStateOf(0.25f) }
    var tint by remember { mutableStateOf(true) }
    val color = remember(input) { hexColor(input) }
    val output = color?.let { base ->
        val target = if (tint) 255 else 0
        val r = ((base shr 16 and 255) * (1-amount) + target*amount).toInt()
        val g = ((base shr 8 and 255) * (1-amount) + target*amount).toInt()
        val b = ((base and 255) * (1-amount) + target*amount).toInt()
        rgbHex(r,g,b)
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Color base") })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = tint, onClick = { tint = true }, label = { Text("Tinte") })
            FilterChip(selected = !tint, onClick = { tint = false }, label = { Text("Sombra") })
        }
        Text("Intensidad: ${(amount*100).toInt()}%", color = Ink)
        Slider(value = amount, onValueChange = { amount = it }, valueRange = 0f..1f)
        if (output == null) Text("Color no válido.", color = Color.Gray)
        else {
            Box(Modifier.fillMaxWidth().height(80.dp).background(Color(AndroidColor.parseColor(output)), RoundedCornerShape(10.dp)))
            Text(output, color = Ink); CopyTextButton(output)
        }
    }
}

@Composable
internal fun RandomColorTool() {
    var color by remember { mutableStateOf("#718CA8") }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(onClick = { color = rgbHex(kotlin.random.Random.nextInt(256), kotlin.random.Random.nextInt(256), kotlin.random.Random.nextInt(256)) }) { Text("Generar color") }
        Box(Modifier.fillMaxWidth().height(100.dp).background(Color(AndroidColor.parseColor(color)), RoundedCornerShape(10.dp)))
        Text(color, color = Ink, fontSize = 18.sp); CopyTextButton(color)
    }
}

@Composable
internal fun ColorAlphaTool() {
    var input by remember { mutableStateOf("#718CA8") }
    var alpha by remember { mutableIntStateOf(75) }
    val color = remember(input) { hexColor(input) }
    val output = color?.let { "#%02X%02X%02X%02X".format(alpha*255/100, it shr 16 and 255, it shr 8 and 255, it and 255) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Color HEX") })
        Text("Opacidad: $alpha%", color = Ink)
        Slider(value = alpha.toFloat(), onValueChange = { alpha = it.toInt() }, valueRange = 0f..100f)
        if (output == null) Text("Color no válido.", color = Color.Gray)
        else { Text("HEX ARGB: $output", color = Ink); CopyTextButton(output) }
    }
}

@Composable
internal fun TextContrastTool() {
    var input by remember { mutableStateOf("#718CA8") }
    val color = remember(input) { hexColor(input) }
    val result = color?.let { value ->
        fun channel(c: Int): Double {
            val s = c / 255.0
            return if (s <= 0.04045) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        val lum = 0.2126*channel(value shr 16 and 255)+0.7152*channel(value shr 8 and 255)+0.0722*channel(value and 255)
        val black = (lum + 0.05) / 0.05
        val white = 1.05 / (lum + 0.05)
        if (black >= white) "Texto negro (ratio ${formatNumber(black)}:1)" else "Texto blanco (ratio ${formatNumber(white)}:1)"
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Color de fondo HEX") })
        Text(result ?: "Color no válido.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun ColorChannelsTool() {
    var input by remember { mutableStateOf("#718CA8") }
    val color = remember(input) { hexColor(input) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Color HEX") })
        if (color == null) Text("Color no válido.", color = Color.Gray)
        else {
            val r = color shr 16 and 255; val g = color shr 8 and 255; val b = color and 255
            Text("Rojo: $r\nVerde: $g\nAzul: $b", color = Ink)
            CopyTextButton("$r, $g, $b")
        }
    }
}

@Composable
internal fun HexAlphaTool() {
    var input by remember { mutableStateOf("#718CA8") }
    var alpha by remember { mutableIntStateOf(255) }
    val color = remember(input) { hexColor(input) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Color HEX") })
        Text("Alfa: $alpha / 255", color = Ink)
        Slider(value = alpha.toFloat(), onValueChange = { alpha = it.toInt() }, valueRange = 0f..255f, steps = 254)
        val output = color?.let { "#%02X%02X%02X%02X".format(it shr 16 and 255, it shr 8 and 255, it and 255, alpha) }
        Text(output ?: "Color no válido.", color = Ink)
        output?.let { CopyTextButton(it) }
    }
}


private fun csvCell(value: String): String =
    if (value.contains(",") || value.contains("\"") || value.contains("\n")) "\"" + value.replace("\"", "\"\"") + "\"" else value

@Composable
internal fun JsonToCsvTool() {
    var input by remember { mutableStateOf("[{\"name\":\"Ana\",\"age\":12},{\"name\":\"Luis\",\"age\":13}]") }
    val output = remember(input) {
        try {
            val array = org.json.JSONArray(input)
            require(array.length() > 0) { "El array está vacío." }
            val first = array.getJSONObject(0)
            val keys = first.keys().asSequence().toList()
            val rows = (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                keys.joinToString(",") { key -> csvCell(if (item.isNull(key)) "" else item.get(key).toString()) }
            }
            (keys.joinToString(",") { csvCell(it) } + "\n" + rows.joinToString("\n"))
        } catch (e: Exception) { "Error: " + (e.message ?: "JSON no válido") }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Array JSON de objetos") }, minLines = 5)
        Text(output, color = Ink, fontSize = 12.sp)
        if (!output.startsWith("Error:")) CopyTextButton(output)
    }
}

private fun convertCsvDelimiter(input: String, from: Char, to: Char): String {
    val out = StringBuilder()
    var quoted = false
    input.forEach { ch ->
        if (ch == '"') quoted = !quoted
        out.append(if (ch == from && !quoted) to else ch)
    }
    return out.toString()
}

@Composable
internal fun CsvDelimiterTool() {
    var input by remember { mutableStateOf("name,age\nAna,12\nLuis,13") }
    var from by remember { mutableStateOf(",") }
    var to by remember { mutableStateOf(";") }
    val output = remember(input, from, to) { convertCsvDelimiter(input, from.first(), to.first()) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("," to "Coma", ";" to "Punto y coma", "\t" to "Tab").forEach { (symbol, label) ->
                FilterChip(selected = from == symbol, onClick = { from = symbol }, label = { Text("Origen $label", fontSize = 9.sp) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("," to "Coma", ";" to "Punto y coma", "\t" to "Tab").forEach { (symbol, label) ->
                FilterChip(selected = to == symbol, onClick = { to = symbol }, label = { Text("Destino $label", fontSize = 9.sp) })
            }
        }
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("CSV") }, minLines = 4)
        Text(output, color = Ink, fontSize = 12.sp); CopyTextButton(output)
    }
}

@Composable
internal fun MarkdownTableTool() {
    var input by remember { mutableStateOf("Nombre,Edad\nAna,12\nLuis,13") }
    val output = remember(input) {
        val rows = input.lines().filter { it.isNotBlank() }.map { it.split(",").map { cell -> cell.trim() } }
        if (rows.isEmpty()) "" else {
            val width = rows.maxOf { it.size }
            val normalized = rows.map { it + List(width-it.size) { "" } }
            val header = normalized.first().joinToString(" | ")
            val separator = List(width) { "---" }.joinToString(" | ")
            "| $header |\n| $separator |\n" + normalized.drop(1).joinToString("\n") { "| " + it.joinToString(" | ") + " |" }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Filas y columnas separadas por coma") }, minLines = 4)
        Text(output, color = Ink, fontSize = 12.sp); CopyTextButton(output)
    }
}

@Composable
internal fun HtmlMinifyTool() {
    var input by remember { mutableStateOf("<div>\n  <h1>Pixelbox</h1>\n  <p> Lite </p>\n</div>") }
    val output = remember(input) {
        input.replace(Regex("<!--.*?-->", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex(">\\s+<"), "><")
            .replace(Regex("\\s{2,}"), " ")
            .trim()
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("HTML") }, minLines = 5)
        Text(output, color = Ink, fontSize = 12.sp); CopyTextButton(output)
        Text("Minificación básica. No analiza JavaScript ni contenido sensible a espacios.", color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
internal fun CssMinifyTool() {
    var input by remember { mutableStateOf(".card {\n  padding: 12px;\n  color: #333;\n}") }
    val output = remember(input) {
        input.replace(Regex("/\\*.*?\\*/", RegexOption.DOT_MATCHES_ALL), "")
            .replace(Regex("\\s*([{}:;,])\\s*")) { it.groupValues[1] }
            .replace(Regex("\\s+"), " ")
            .trim()
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("CSS") }, minLines = 5)
        Text(output, color = Ink, fontSize = 12.sp); CopyTextButton(output)
    }
}

@Composable
internal fun JsonPointerTool() {
    var input by remember { mutableStateOf("{\"user\":{\"name\":\"Ana\",\"scores\":[7,9]}}") }
    var pointer by remember { mutableStateOf("/user/scores/1") }
    val result = remember(input, pointer) {
        try {
            var current: Any = org.json.JSONTokener(input).nextValue()
            pointer.split("/").drop(1).forEach { raw ->
                val key = raw.replace("~1", "/").replace("~0", "~")
                current = when (current) {
                    is org.json.JSONObject -> (current as org.json.JSONObject).get(key)
                    is org.json.JSONArray -> (current as org.json.JSONArray).get(key.toInt())
                    else -> error("El puntero atraviesa un valor escalar.")
                }
            }
            current.toString()
        } catch (e: Exception) { "Error: " + (e.message ?: "puntero no válido") }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("JSON") }, minLines = 4)
        OutlinedTextField(pointer, { pointer = it }, Modifier.fillMaxWidth(), label = { Text("JSON Pointer RFC 6901") })
        Text(result, color = Ink); if (!result.startsWith("Error:")) CopyTextButton(result)
    }
}

@Composable
internal fun JsonDiffTool() {
    var first by remember { mutableStateOf("{\"name\":\"Ana\",\"age\":12}") }
    var second by remember { mutableStateOf("{\"name\":\"Ana\",\"age\":13}") }
    val result = remember(first, second) {
        try {
            val a = org.json.JSONObject(first)
            val b = org.json.JSONObject(second)
            val keys = (a.keys().asSequence() + b.keys().asSequence()).toSet().sorted()
            keys.mapNotNull { key ->
                val av = if (a.has(key)) a.get(key).toString() else "(ausente)"
                val bv = if (b.has(key)) b.get(key).toString() else "(ausente)"
                if (av == bv) null else "$key: $av → $bv"
            }.joinToString("\n").ifEmpty { "Los objetos son iguales en sus claves principales." }
        } catch (e: Exception) { "Error: " + (e.message ?: "JSON no válido") }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("JSON A") }, minLines = 3)
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("JSON B") }, minLines = 3)
        Text(result, color = Ink, fontSize = 12.sp)
    }
}

@Composable
internal fun CsvStatsTool() {
    var input by remember { mutableStateOf("name,age\nAna,12\nLuis,13") }
    val rows = remember(input) { input.lines().filter { it.isNotBlank() } }
    val columns = remember(rows) { rows.map { it.count { ch -> ch == ',' } + 1 } }
    val consistent = columns.distinct().size <= 1
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("CSV separado por comas") }, minLines = 4)
        Text("Filas: ${rows.size}\nColumnas detectadas por fila: ${columns.joinToString(", ")}\nEstructura: ${if (consistent) "uniforme" else "irregular"}", color = Ink)
    }
}

@Composable
internal fun CsvTransposeTool() {
    var input by remember { mutableStateOf("a,b,c\n1,2,3\nx,y,z") }
    val output = remember(input) {
        val rows = input.lines().filter { it.isNotBlank() }.map { it.split(",") }
        if (rows.isEmpty()) "" else {
            val width = rows.maxOf { it.size }
            (0 until width).joinToString("\n") { col -> rows.joinToString(",") { it.getOrElse(col) { "" } } }
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("CSV") }, minLines = 4)
        Text(output, color = Ink, fontSize = 12.sp); CopyTextButton(output)
    }
}

@Composable
internal fun JsonFlattenTool() {
    var input by remember { mutableStateOf("{\"user\":{\"name\":\"Ana\",\"active\":true},\"count\":2}") }
    val output = remember(input) {
        try {
            val root = org.json.JSONObject(input)
            val lines = mutableListOf<String>()
            fun walk(value: Any, path: String) {
                when (value) {
                    is org.json.JSONObject -> value.keys().forEach { key -> walk(value.get(key), if (path.isEmpty()) key else "$path.$key") }
                    is org.json.JSONArray -> for (i in 0 until value.length()) walk(value.get(i), "$path[$i]")
                    else -> lines.add("$path = $value")
                }
            }
            walk(root, "")
            lines.joinToString("\n")
        } catch (e: Exception) { "Error: " + (e.message ?: "JSON no válido") }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("JSON") }, minLines = 4)
        Text(output, color = Ink, fontSize = 12.sp); if (!output.startsWith("Error:")) CopyTextButton(output)
    }
}


@Composable
internal fun LogBaseTool() {
    var value by remember { mutableStateOf("100") }
    var base by remember { mutableStateOf("10") }
    val x = value.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
    val b = base.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 && it != 1.0 }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value, { value = it }, Modifier.fillMaxWidth(), label = { Text("Número x") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(base, { base = it }, Modifier.fillMaxWidth(), label = { Text("Base b (positiva y distinta de 1)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(if (x != null && b != null) "log base $b de $x = ${formatNumber(ln(x)/ln(b))}" else "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun ScientificNotationTool() {
    var input by remember { mutableStateOf("1234567.89") }
    val value = input.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Número decimal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        val output = value?.let { if (it == 0.0) "0 × 10⁰" else String.format(Locale.US, "%.8e", it) }
        Text(output ?: "Número no válido.", color = Ink, fontSize = 18.sp)
        output?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun BinaryArithmeticTool() {
    var first by remember { mutableStateOf("1010") }
    var second by remember { mutableStateOf("11") }
    var operation by remember { mutableStateOf("+") }
    val a = try { BigInteger(first, 2) } catch (_: Exception) { null }
    val b = try { BigInteger(second, 2) } catch (_: Exception) { null }
    val output = if (a == null || b == null) null else when (operation) {
        "+" -> a.add(b).toString(2)
        "-" -> a.subtract(b).toString(2)
        "*" -> a.multiply(b).toString(2)
        else -> null
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Primer binario") })
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Segundo binario") })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("+", "-", "*").forEach { op -> FilterChip(selected = operation == op, onClick = { operation = op }, label = { Text(op) }) }
        }
        Text(output ?: "Binarios no válidos o desbordamiento.", color = Ink, fontSize = 18.sp)
        output?.let { CopyTextButton(it) }
    }
}

@Composable
internal fun BitwiseTool() {
    var first by remember { mutableStateOf("12") }
    var second by remember { mutableStateOf("10") }
    var operation by remember { mutableStateOf("AND") }
    val a = first.toLongOrNull()
    val b = second.toLongOrNull()
    val result = if (a == null || b == null) null else when(operation) {
        "AND" -> a and b
        "OR" -> a or b
        "XOR" -> a xor b
        else -> a.inv()
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(first, { first = it }, Modifier.fillMaxWidth(), label = { Text("Entero A") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(second, { second = it }, Modifier.fillMaxWidth(), label = { Text("Entero B") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), enabled = operation != "NOT")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("AND", "OR", "XOR", "NOT").forEach { op -> FilterChip(selected = operation == op, onClick = { operation = op }, label = { Text(op) }) }
        }
        Text(result?.toString() ?: "Enteros no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun PrimeRangeTool() {
    var start by remember { mutableStateOf("1") }
    var end by remember { mutableStateOf("100") }
    val a = start.toIntOrNull()?.takeIf { it >= 0 }
    val b = end.toIntOrNull()?.takeIf { it >= 0 }
    val output = remember(a,b) {
        if (a == null || b == null || b < a || b-a > 100000) null
        else (maxOf(2,a)..b).filter { n -> (2..sqrt(n.toDouble()).toInt()).none { n % it == 0 } }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(start, { start = it }, Modifier.fillMaxWidth(), label = { Text("Desde") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(end, { end = it }, Modifier.fillMaxWidth(), label = { Text("Hasta (máximo 100000 de rango)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(output?.joinToString(", ") ?: "Rango no válido.", color = Ink, fontSize = 12.sp)
        output?.let { Text("Primos encontrados: ${it.size}", color = Ink) }
    }
}

@Composable
internal fun LcmTool() {
    var input by remember { mutableStateOf("12,18,30") }
    val values = remember(input) { input.split(",", ";", " ").filter { it.isNotBlank() }.map { it.toLongOrNull() } }
    val result = remember(values) {
        if (values.isEmpty() || values.any { it == null } || values.any { it == 0L }) null
        else try {
            values.filterNotNull().map { BigInteger.valueOf(it).abs() }.fold(BigInteger.ONE) { acc, n ->
                acc.divide(acc.gcd(n)).multiply(n)
            }
        } catch (_: Exception) { null }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Enteros separados por coma") })
        Text(result?.toString() ?: "Valores no válidos o resultado desbordado.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun PermutationTool() {
    var nInput by remember { mutableStateOf("8") }
    var rInput by remember { mutableStateOf("3") }
    val n = nInput.toIntOrNull()?.takeIf { it in 0..1000 }
    val r = rInput.toIntOrNull()?.takeIf { it in 0..1000 }
    val result = if (n != null && r != null && r <= n) (n-r+1..n).fold(BigInteger.ONE) { acc, value -> acc * BigInteger.valueOf(value.toLong()) } else null
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(nInput, { nInput = it }, Modifier.fillMaxWidth(), label = { Text("n") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        OutlinedTextField(rInput, { rInput = it }, Modifier.fillMaxWidth(), label = { Text("r") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(result?.toString() ?: "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun PolynomialValueTool() {
    var coefficients by remember { mutableStateOf("1,-2,3") }
    var xInput by remember { mutableStateOf("2") }
    val values = remember(coefficients) { coefficients.split(",", ";", " ").filter { it.isNotBlank() }.map { it.toDoubleOrNull() } }
    val x = xInput.toDoubleOrNull()?.takeIf { it.isFinite() }
    val output = if (values.isNotEmpty() && values.all { it != null } && x != null) {
        values.filterNotNull().fold(0.0) { acc, coefficient -> acc*x + coefficient }
    } else null
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(coefficients, { coefficients = it }, Modifier.fillMaxWidth(), label = { Text("Coeficientes desde el mayor grado") })
        OutlinedTextField(xInput, { xInput = it }, Modifier.fillMaxWidth(), label = { Text("Valor de x") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        Text(output?.let { "P(x) = ${formatNumber(it)}" } ?: "Valores no válidos.", color = Ink, fontSize = 18.sp)
    }
}

@Composable
internal fun QuadraticRootsTool() {
    var aInput by remember { mutableStateOf("1") }
    var bInput by remember { mutableStateOf("-3") }
    var cInput by remember { mutableStateOf("2") }
    val a = aInput.toDoubleOrNull()?.takeIf { it.isFinite() && it != 0.0 }
    val b = bInput.toDoubleOrNull()?.takeIf { it.isFinite() }
    val c = cInput.toDoubleOrNull()?.takeIf { it.isFinite() }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(aInput, { aInput = it }, Modifier.fillMaxWidth(), label = { Text("a") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(bInput, { bInput = it }, Modifier.fillMaxWidth(), label = { Text("b") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        OutlinedTextField(cInput, { cInput = it }, Modifier.fillMaxWidth(), label = { Text("c") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
        if (a == null || b == null || c == null) Text("Coeficientes no válidos.", color = Color.Gray)
        else {
            val discriminant = b*b - 4*a*c
            Text("Discriminante: ${formatNumber(discriminant)}", color = Ink)
            if (discriminant >= 0) {
                Text("x₁: ${formatNumber((-b + sqrt(discriminant))/(2*a))}", color = Ink)
                Text("x₂: ${formatNumber((-b - sqrt(discriminant))/(2*a))}", color = Ink)
            } else {
                val real = -b/(2*a); val imaginary = sqrt(-discriminant)/(2*a)
                Text("x₁: ${formatNumber(real)} + ${formatNumber(imaginary)}i", color = Ink)
                Text("x₂: ${formatNumber(real)} - ${formatNumber(imaginary)}i", color = Ink)
            }
        }
    }
}

@Composable
internal fun IntegerFactorTool() {
    var input by remember { mutableStateOf("360") }
    val number = input.toLongOrNull()?.takeIf { it > 0 }
    val factors = remember(number) {
        if (number == null) null else {
            if (number == 1L) return@remember "1"
            var n = number
            val result = mutableListOf<String>()
            var p = 2L
            while (p <= n / p && p <= 1_000_000L) {
                var count = 0
                while (n % p == 0L) { n /= p; count++ }
                if (count > 0) result.add(if (count == 1) "$p" else "$p^$count")
                p = if (p == 2L) 3L else p + 2
            }
            if (n > 1) result.add(n.toString())
            result.joinToString(" × ")
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entero positivo") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Text(factors ?: "Número no válido.", color = Ink, fontSize = 18.sp)
    }
}
