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
import android.webkit.WebView
import android.webkit.WebViewClient
import android.graphics.Color as AndroidColor
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.os.Bundle
import android.os.Build
import android.os.SystemClock
import android.util.Base64
import android.util.Xml
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.UUID
import java.text.Normalizer
import java.io.StringReader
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.TimeZone
import java.math.BigInteger
import kotlin.math.*

internal val Ink = Color(0xFF34383E)
internal val Page = Color(0xFFF8F5F1)
internal val SoftRed = Color(0xFFEBCFC8)
internal val SoftBlue = Color(0xFFD5E1ED)

data class Tool(val id: String, val name: String, val category: String, val glyph: String, val implemented: Boolean, val tags: List<String> = listOf(name, category))

internal val catalog = listOf(
    Tool("timer", "Cronómetro", "Utilidades", "00", true),
    Tool("units", "Conversor de unidades", "Conversores", "↔", true),
    Tool("text", "Analizador de texto", "Texto", "Aa", true),
    Tool("textcase", "Mayúsculas y minúsculas", "Texto", "Aa", true),
    Tool("reverse", "Invertir texto", "Texto", "↶", true),
    Tool("wordfreq", "Frecuencia de palabras", "Texto", "W", true),
    Tool("base", "Conversor de bases", "Matemáticas", "010", true),
    Tool("calc", "Calculadora científica", "Special", "∑", true),
    Tool("audioeditor", "Editor de audio", "Special", "AU+", true),
    Tool("videoeditor", "Editor de vídeo", "Special", "VID+", true),
    Tool("translator", "Traductor", "Special", "TR", true),
    Tool("percent", "Calculadora de porcentajes", "Matemáticas", "%", true),
    Tool("ratio", "Simplificador de razones", "Matemáticas", "a:b", true),
    Tool("roman", "Números romanos", "Matemáticas", "IV", true),
    Tool("prime", "Factorización prima", "Matemáticas", "P", true),
    Tool("fraction", "Calculadora de fracciones", "Matemáticas", "½", true),
    Tool("equation", "Solucionador de ecuaciones", "Matemáticas", "x²", true),
    Tool("geometry", "Calculadora geométrica", "Ciencia", "△", true),
    Tool("ohm", "Ley de Ohm", "Ciencia", "Ω", true),
    Tool("density", "Calculadora de densidad", "Ciencia", "ρ", true),
    Tool("motion", "Velocidad y movimiento", "Ciencia", "v", true),
    Tool("energy", "Energía cinética", "Ciencia", "E", true),
    Tool("pressure", "Calculadora de presión", "Ciencia", "Pa", true),
    Tool("countdown", "Cuenta regresiva", "Productividad", "T-", true),
    Tool("datediff", "Días entre fechas", "Productividad", "D", true),
    Tool("timestamp", "Conversor Unix", "Desarrollo", "TS", true),
    Tool("transfer", "Tiempo de transferencia", "Redes", "MB", true),
    Tool("uuid", "Generador UUID", "Desarrollo", "ID", true),
    Tool("random", "Número aleatorio", "Matemáticas", "RND", true),
    Tool("slug", "Generador de slug", "Texto", "SL", true),
    Tool("textsort", "Ordenador de líneas", "Texto", "AZ", true),
    Tool("regex", "Probador de expresiones regulares", "Desarrollo", ".*", true),
    Tool("contrast", "Comprobador de contraste", "Diseño", "WC", true),
    Tool("jsonminify", "Minificador JSON", "Desarrollo", "J", true),
    Tool("password", "Generador de contraseñas", "Seguridad", "KEY", true),
    Tool("aes", "Cifrado AES-GCM", "Seguridad", "AES", true),
    Tool("morse", "Traductor Morse", "Cifrados", "SOS", true),
    Tool("caesar", "Cifrado César", "Cifrados", "C", true),
    Tool("charfreq", "Frecuencia de caracteres", "Texto", "ƒ", true),
    Tool("dedupe", "Quitar líneas duplicadas", "Texto", "≡", true),
    Tool("textbinary", "Texto a binario", "Cifrados", "01", true),
    Tool("binarytext", "Binario a texto", "Cifrados", "10", true),
    Tool("hex", "Codificador hexadecimal", "Cifrados", "0x", true),
    Tool("entities", "Entidades HTML", "Desarrollo", "&;", true),
    Tool("uriparse", "Analizador de URL", "Desarrollo", "URI", true),
    Tool("filesize", "Conversor de tamaño", "Conversores", "KB", true),
    Tool("aspect", "Relación de aspecto", "Diseño", "16:9", true),
    Tool("palette", "Paleta de colores", "Diseño", "COL", true),
    Tool("cidr", "Calculadora IPv4 CIDR", "Redes", "IP", true),
    Tool("csv", "Conversor CSV a JSON", "Desarrollo", "CSV", true),
    Tool("jwt", "Decodificador JWT", "Seguridad", "JWT", true),
    Tool("crc", "Checksum CRC32", "Seguridad", "CRC", true),
    Tool("sha512", "Hash SHA-512", "Seguridad", "512", true),
    Tool("cmyk", "Conversor RGB a CMYK", "Diseño", "CMYK", true),
    Tool("hsl", "Conversor HSL a HEX", "Diseño", "HSL", true),
    Tool("shadow", "Generador CSS shadow", "Desarrollo", "CSS", true),
    Tool("stats", "Estadística descriptiva", "Matemáticas", "μ", true),
    Tool("vector", "Calculadora de vectores 3D", "Matemáticas", "V", true),
    Tool("matrix", "Matrices 2×2", "Matemáticas", "M", true),
    Tool("factorial", "Factorial", "Matemáticas", "n!", true),
    Tool("fibonacci", "Sucesión de Fibonacci", "Matemáticas", "F", true),
    Tool("derivative", "Derivada numérica", "Matemáticas", "dy", true),
    Tool("integral", "Integral numérica", "Matemáticas", "∫", true),
    Tool("complex", "Calculadora compleja", "Matemáticas", "i", true),
    Tool("graph", "Graficador de funciones", "Matemáticas", "ƒx", true),
    Tool("matrix3", "Matrices 3×3", "Matemáticas", "3×3", true),
    Tool("gcd", "MCD y MCM", "Matemáticas", "MCD", true),
    Tool("linear", "Sistema lineal 2×2", "Matemáticas", "2=2", true),
    Tool("logarithm", "Calculadora logarítmica", "Matemáticas", "LOG", true),
    Tool("trigtriangle", "Triángulo trigonométrico", "Matemáticas", "SIN", true),
    Tool("polynomial", "Evaluador de polinomios", "Matemáticas", "P(x)", true),
    Tool("arithsum", "Suma de progresión", "Matemáticas", "Σ", true),
    Tool("flexbox", "Generador CSS Flexbox", "Desarrollo", "FLEX", true),
    Tool("cssgrid", "Generador CSS Grid", "Desarrollo", "GRID", true),
    Tool("transform", "Generador CSS Transform", "Desarrollo", "TR", true),
    Tool("jsonpath", "Consultor JSON Path", "Desarrollo", "$.", true),
    Tool("combinatorics", "Combinaciones y permutaciones", "Matemáticas", "nCr", true),
    Tool("modpow", "Potencia modular", "Matemáticas", "a^n", true),
    Tool("sieve", "Criba de Eratóstenes", "Matemáticas", "PR", true),
    Tool("remainder", "Calculadora de restos", "Matemáticas", "%", true),
    Tool("matrixinverse", "Inversa de matriz 2×2", "Matemáticas", "A⁻¹", true),
    Tool("vectorangle", "Ángulo entre vectores", "Matemáticas", "∠", true),
    Tool("sector", "Área y arco de sector", "Matemáticas", "◔", true),
    Tool("heron", "Área por fórmula de Herón", "Matemáticas", "△", true),
    Tool("distance2d", "Distancia entre puntos 2D", "Matemáticas", "d", true),
    Tool("midpoint", "Punto medio 2D", "Matemáticas", "M", true),
    Tool("slope", "Pendiente de una recta", "Matemáticas", "m", true),
    Tool("sphere", "Esfera: volumen y área", "Matemáticas", "SPH", true),
    Tool("cylinder", "Cilindro: volumen y área", "Matemáticas", "CYL", true),
    Tool("trapezoid", "Área de trapecio", "Matemáticas", "TRAP", true),
    Tool("parallelogram", "Área de paralelogramo", "Matemáticas", "PAR", true),
    Tool("polygon", "Área de polígono regular", "Matemáticas", "POL", true),
    Tool("cone", "Cono: volumen y área", "Matemáticas", "CONE", true),
    Tool("prism", "Prisma rectangular", "Matemáticas", "PRISM", true),
    Tool("distance3d", "Distancia entre puntos 3D", "Matemáticas", "3D", true),
    Tool("midpoint3d", "Punto medio 3D", "Matemáticas", "M3", true),
    Tool("chord", "Longitud de cuerda", "Matemáticas", "CH", true),
    Tool("trianglealtitude", "Altura de triángulo", "Matemáticas", "H", true),
    Tool("dotproduct", "Producto escalar 3D", "Matemáticas", "A·B", true),
    Tool("crossproduct", "Producto vectorial 3D", "Matemáticas", "A×B", true),
    Tool("vectornormalize", "Normalizador de vector 3D", "Matemáticas", "V̂", true),
    Tool("vectorprojection", "Proyección vectorial 3D", "Matemáticas", "Proj", true),
    Tool("triangleangles", "Ángulos de triángulo", "Matemáticas", "∠△", true),
    Tool("cosinelaw", "Ley de cosenos", "Matemáticas", "cos", true),
    Tool("sinelaw", "Ley de senos", "Matemáticas", "sin", true),
    Tool("circle", "Circunferencia y círculo", "Matemáticas", "○", true),
    Tool("rectdiag", "Diagonal de rectángulo", "Matemáticas", "D", true),
    Tool("distancepointline", "Distancia punto-recta", "Matemáticas", "d⊥", true),
    Tool("logbase", "Logaritmo de cualquier base", "Matemáticas", "log", true),
    Tool("scientificnotation", "Notación científica", "Matemáticas", "10ⁿ", true),
    Tool("binaryarith", "Operaciones binarias", "Matemáticas", "BIN", true),
    Tool("bitwise", "Operaciones bit a bit", "Matemáticas", "BIT", true),
    Tool("primerange", "Primos en un intervalo", "Matemáticas", "PR", true),
    Tool("lcm", "Mínimo común múltiplo", "Matemáticas", "MCM", true),
    Tool("permutation", "Permutaciones nPr", "Matemáticas", "nPr", true),
    Tool("polynomialvalue", "Evaluador de polinomios", "Matemáticas", "P(x)", true),
    Tool("quadraticroots", "Raíces cuadráticas", "Matemáticas", "x²", true),
    Tool("integerfactor", "Descomposición en factores primos", "Matemáticas", "FACT", true),
    Tool("vectorangle2d", "Ángulo entre vectores 2D", "Matemáticas", "∠2", true),
    Tool("triangleperimeter", "Perímetro de triángulo", "Matemáticas", "P△", true),
    Tool("force", "Calculadora de fuerza", "Ciencia", "F=ma", true),
    Tool("work", "Calculadora de trabajo", "Ciencia", "W", true),
    Tool("power", "Calculadora de potencia", "Ciencia", "P", true),
    Tool("momentum", "Cantidad de movimiento", "Ciencia", "p", true),
    Tool("wave", "Calculadora de ondas", "Ciencia", "λ", true),
    Tool("heat", "Calor específico", "Ciencia", "Q", true),
    Tool("kinetic", "Energía cinética", "Ciencia", "Ec", true),
    Tool("potential", "Energía potencial", "Ciencia", "Ep", true),
    Tool("hooke", "Ley de Hooke", "Ciencia", "F=kx", true),
    Tool("buoyancy", "Principio de Arquímedes", "Ciencia", "FA", true),
    Tool("electricpower", "Potencia eléctrica", "Ciencia", "VI", true),
    Tool("resistors", "Resistencias en serie/paralelo", "Ciencia", "Ω", true),
    Tool("lens", "Ecuación de lentes", "Ciencia", "1/f", true),
    Tool("magnification", "Aumento óptico", "Ciencia", "M", true),
    Tool("halflife", "Vida media radiactiva", "Ciencia", "½", true),
    Tool("divider", "Divisor de voltaje", "Ciencia", "Vout", true),
    Tool("frequencyperiod", "Frecuencia y período", "Ciencia", "Hz", true),
    Tool("decibel", "Conversor de decibelios", "Ciencia", "dB", true),
    Tool("thermalexpansion", "Expansión térmica", "Ciencia", "ΔL", true),
    Tool("rctime", "Constante de tiempo RC", "Ciencia", "RC", true),
    Tool("capacitorenergy", "Energía de condensador", "Ciencia", "½CV²", true),
    Tool("springenergy", "Energía elástica", "Ciencia", "½kx²", true),
    Tool("gravityfield", "Campo gravitatorio", "Ciencia", "g", true),
    Tool("escapevelocity", "Velocidad de escape", "Ciencia", "Ve", true),
    Tool("orbitalspeed", "Velocidad orbital circular", "Ciencia", "Vo", true),
    Tool("dayofyear", "Día del año", "Productividad", "DOY", true),
    Tool("weeknumber", "Número de semana", "Productividad", "WK", true),
    Tool("leapyear", "Comprobador de año bisiesto", "Productividad", "LY", true),
    Tool("durationformat", "Formato de duración", "Productividad", "HMS", true),
    Tool("businessdays", "Sumador de días hábiles", "Productividad", "BD", true),
    Tool("timezone", "Conversor de zona horaria", "Productividad", "TZ", true),
    Tool("dateformat", "Conversor de formato de fecha", "Productividad", "DATE", true),
    Tool("dateaddmonths", "Sumador de meses", "Productividad", "M+", true),
    Tool("workdayscount", "Contador de días hábiles", "Productividad", "WD", true),
    Tool("countdowndate", "Cuenta atrás hasta una fecha", "Productividad", "CD", true),
    Tool("pomodoro", "Temporizador Pomodoro", "Productividad", "25", true),
    Tool("unicode", "Conversor Unicode", "Texto", "U+", true),
    Tool("querybuilder", "Constructor de query URL", "Desarrollo", "?", true),
    Tool("transition", "Generador CSS transition", "Desarrollo", "T", true),
    Tool("regexreplace", "Reemplazo con expresiones regulares", "Desarrollo", "RPL", true),
    Tool("htmlescape", "Codificador HTML", "Desarrollo", "HTML", true),
    Tool("jsonstring", "Codificador de cadenas JSON", "Desarrollo", "JS", true),
    Tool("queryparse", "Analizador de query URL", "Desarrollo", "URL", true),
    Tool("markdown", "Vista previa Markdown", "Desarrollo", "MD", true),
    Tool("mediaquery", "Generador CSS media query", "Desarrollo", "@", true),
    Tool("fontstack", "Selector de fuentes CSS", "Diseño", "FONT", true),
    Tool("opacity", "Generador CSS opacity", "Diseño", "OP", true),
    Tool("cssborder", "Generador CSS border", "Diseño", "BD", true),
    Tool("colorconvert", "Conversor de color HEX/RGB", "Diseño", "RGB", true),
    Tool("colorblend", "Mezclador de colores", "Diseño", "MIX", true),
    Tool("complementary", "Color complementario", "Diseño", "COMP", true),
    Tool("luminance", "Luminancia relativa", "Diseño", "LUM", true),
    Tool("temperaturecolor", "Temperatura a color RGB", "Diseño", "K", true),
    Tool("tintshade", "Generador de tintes y sombras", "Diseño", "TS", true),
    Tool("randomcolor", "Generador de color aleatorio", "Diseño", "RAND", true),
    Tool("coloralpha", "Conversor de transparencia", "Diseño", "A", true),
    Tool("textcontrast", "Color de texto accesible", "Diseño", "WCAG", true),
    Tool("colorchannels", "Separador RGB", "Diseño", "RGB", true),
    Tool("hexalpha", "HEX con canal alfa", "Diseño", "RGBA", true),
    Tool("gradient", "Generador CSS gradient", "Diseño", "GRAD", true),
    Tool("boxshadow", "Generador CSS box-shadow", "Diseño", "SH", true),
    Tool("textshadow", "Generador CSS text-shadow", "Diseño", "TS", true),
    Tool("outline", "Generador CSS outline", "Diseño", "OL", true),
    Tool("cssfilter", "Generador CSS filter", "Diseño", "FX", true),
    Tool("aspectratio", "Calculadora aspect-ratio", "Diseño", "AR", true),
    Tool("objectfit", "Generador CSS object-fit", "Diseño", "FIT", true),
    Tool("cssgap", "Generador CSS gap", "Diseño", "GAP", true),
    Tool("zindex", "Generador CSS z-index", "Diseño", "Z", true),
    Tool("cssposition", "Generador CSS position", "Diseño", "POS", true),
    Tool("cssvariables", "Generador de variables CSS", "Diseño", "VAR", true),
    Tool("fontstyle", "Generador CSS font", "Diseño", "FNT", true),
    Tool("lineheight", "Generador CSS line-height", "Diseño", "LH", true),
    Tool("letterspacing", "Generador CSS letter-spacing", "Diseño", "LS", true),
    Tool("textdecoration", "Generador CSS text-decoration", "Diseño", "TD", true),
    Tool("borderradius", "Generador CSS border-radius", "Diseño", "BR", true),
    Tool("spacingcss", "Generador CSS margin/padding", "Diseño", "MP", true),
    Tool("dimensionscss", "Generador CSS width/height", "Diseño", "WH", true),
    Tool("flexgrow", "Generador CSS flex-grow/shrink", "Diseño", "FG", true),
    Tool("gridareas", "Generador CSS grid-template-areas", "Diseño", "GA", true),
    Tool("cursorcss", "Generador CSS cursor", "Diseño", "CUR", true),
    Tool("sortlines", "Ordenar líneas", "Texto", "SORT", true),
    Tool("reverselines", "Invertir líneas", "Texto", "REV", true),
    Tool("removeblank", "Eliminar líneas vacías", "Texto", "DEL", true),
    Tool("trimlines", "Limpiar espacios por línea", "Texto", "TRIM", true),
    Tool("uniquewords", "Palabras únicas", "Texto", "UNIQ", true),
    Tool("caseconvert", "Conversor de mayúsculas", "Texto", "Aa", true),
    Tool("snakecase", "Conversor snake_case", "Texto", "S_", true),
    Tool("kebabcase", "Conversor kebab-case", "Texto", "K-", true),
    Tool("palindrome", "Comprobador de palíndromos", "Texto", "PAL", true),
    Tool("textrepeat", "Repetidor de texto", "Texto", "REP", true),
    Tool("lineprefix", "Prefijo y sufijo de líneas", "Texto", "PRE", true),
    Tool("extractemail", "Extractor de correos", "Texto", "@", true),
    Tool("extracturl", "Extractor de enlaces", "Texto", "URL", true),
    Tool("sentencecount", "Contador de oraciones", "Texto", "S", true),
    Tool("textwrap", "Ajustador de ancho de texto", "Texto", "WRAP", true),
    Tool("spaces", "Normalizador de espacios", "Texto", "SP", true),
    Tool("removeaccents", "Eliminador de acentos", "Texto", "ACC", true),
    Tool("rot13", "Cifrado ROT13", "Texto", "13", true),
    Tool("textsha", "Hash SHA-256 de texto", "Texto", "SHA", true),
    Tool("jsontoCsv", "JSON a CSV", "Desarrollo", "J→C", true),
    Tool("csvdelimiter", "Conversor de delimitador CSV", "Desarrollo", "CSV", true),
    Tool("markdowntable", "Generador de tabla Markdown", "Desarrollo", "MD", true),
    Tool("htmlminify", "Minificador HTML básico", "Desarrollo", "HTML", true),
    Tool("cssminify", "Minificador CSS básico", "Desarrollo", "CSS", true),
    Tool("jsonpointer", "Lector JSON Pointer", "Desarrollo", "JP", true),
    Tool("jsondiff", "Comparador JSON", "Desarrollo", "ΔJ", true),
    Tool("csvstats", "Estadísticas CSV", "Desarrollo", "CSV", true),
    Tool("csvtranspose", "Transponer CSV", "Desarrollo", "TR", true),
    Tool("jsonflatten", "Aplanador JSON", "Desarrollo", "FLAT", true),
    Tool("macformat", "Formateador MAC", "Redes", "MAC", true),
    Tool("ipv4binary", "IPv4 a binario", "Redes", "BIN", true),
    Tool("ipv4hex", "IPv4 a hexadecimal", "Redes", "HEX", true),
    Tool("ipclass", "Clase de dirección IPv4", "Redes", "IP", true),
    Tool("wildcard", "Máscara wildcard CIDR", "Redes", "WC", true),
    Tool("iprange", "Rango de hosts CIDR", "Redes", "RNG", true),
    Tool("urlparts", "Analizador de URL", "Redes", "URL", true),
    Tool("portrange", "Calculadora de rango de puertos", "Redes", "PORT", true),
    Tool("bandwidth", "Estimador de transferencia", "Redes", "MBPS", true),
    Tool("urlcodec", "Codificador URL", "Desarrollo", "%", true),
    Tool("extension", "Analizador de extensión", "Archivos", "EXT", true),
    Tool("filename", "Limpiador de nombres", "Archivos", "NAME", true),
    Tool("filesizeunits", "Conversor de tamaño de archivo", "Archivos", "SIZE", true),
    Tool("filemeta", "Metadatos de archivo", "Archivos", "META", true),
    Tool("textviewer", "Visor de texto local", "Archivos", "TXT", true),
    Tool("textstatsfile", "Estadísticas de archivo", "Archivos", "STAT", true),
    Tool("ziplist", "Lista de contenido ZIP", "Archivos", "ZIP", true),
    Tool("base64file", "Codificador Base64 de archivos", "Archivos", "B64", true),
    Tool("textfilecompare", "Comparador de archivos de texto", "Archivos", "CMP", true),
    Tool("filesignature", "Detector de firma de archivo", "Archivos", "SIG", true),
    Tool("angle", "Conversor de ángulos", "Matemáticas", "°", true),
    Tool("pythagoras", "Teorema de Pitágoras", "Matemáticas", "△", true),
    Tool("primecheck", "Comprobador de primalidad", "Matemáticas", "P?", true),
    Tool("divisors", "Lista de divisores", "Matemáticas", "÷", true),
    Tool("binarycalc", "Calculadora binaria", "Matemáticas", "01", true),
    Tool("dateadd", "Sumar días a una fecha", "Productividad", "D+", true),
    Tool("weekday", "Día de la semana", "Productividad", "CAL", true),
    Tool("sql", "Formateador SQL", "Desarrollo", "SQL", true),
    Tool("hmac", "HMAC SHA-256", "Seguridad", "MAC", true),
    Tool("base32", "Codificador Base32", "Cifrados", "32", true),
    Tool("html", "Ejecutor HTML/CSS/JS", "Desarrollo", "HT", true),
    Tool("files", "Explorador de archivos", "Archivos", "FM", true),
    Tool("archive", "Gestor de archivos ZIP", "Archivos", "ZIP", true),
    Tool("pdf", "Visor PDF", "Archivos", "PDF", true),
    Tool("image", "Editor de imágenes", "Imágenes", "IMG", true),
    Tool("layers", "Dibujo por capas", "Imágenes", "LY", true),
    Tool("svg", "Editor y validador SVG", "Imágenes", "SVG", true),
    Tool("audio", "Reproductor de audio", "Audio y vídeo", "AU", true),
    Tool("video", "Reproductor de vídeo", "Audio y vídeo", "VID", true),
    Tool("imageinfo", "Información de imagen", "Imágenes", "INFO", true),
    Tool("pixelate", "Pixelador de imágenes", "Imágenes", "PX", true),
    Tool("flip", "Voltear imagen", "Imágenes", "FLIP", true),
    Tool("crop", "Recortador de imagen", "Imágenes", "CROP", true),
    Tool("bgremove", "Quitar fondo uniforme", "Imágenes", "BG", true),
    Tool("vectorizer", "Vectorizador PNG a SVG", "Imágenes", "SVG", true),
    Tool("mediainfo", "Información multimedia", "Audio y vídeo", "META", true),
    Tool("pdfinfo", "Información PDF", "Archivos", "PDF+", true),
    Tool("network", "Diagnóstico de red", "Redes", "NET", true),
    Tool("hash", "Hash SHA-256", "Seguridad", "#", true),
    Tool("json", "Formateador JSON", "Desarrollo", "{}", true),
    Tool("base64", "Codificador Base64", "Desarrollo", "B64", true),
    Tool("url", "Codificador URL", "Desarrollo", "%", true),
    Tool("color", "Selector de colores", "Diseño", "RGB", true),
    Tool("qr", "Generador QR", "Utilidades", "QR", true),
    Tool("qrread", "Lector QR desde imagen", "Utilidades", "SCAN", true),
    Tool("datauri", "Conversor Data URI", "Desarrollo", "DATA", true),
    Tool("xml", "Validador XML", "Desarrollo", "XML", true),
    Tool("textcompare", "Comparador de textos", "Texto", "DIFF", true),
    Tool("mime", "Buscador MIME", "Desarrollo", "MIME", true),
    Tool("gzip", "Compresor GZIP", "Archivos", "GZ", true),
    Tool("colormix", "Mezclador de colores", "Diseño", "MIX", true),
    Tool("radius", "Generador CSS radius", "Desarrollo", "R", true),
    Tool("linenumber", "Numerador de líneas", "Texto", "123", true),
    Tool("notes", "Bloc de notas", "Productividad", "TXT", true)
) + extraToolCatalog + megaToolCatalog + conversionToolCatalog

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PixelboxApp() }
    }
}

@Composable
private fun PixelboxApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("pixelbox_preferences", 0) }
    val favorites = remember { mutableStateListOf<String>().apply {
        addAll(prefs.getStringSet("favorites", emptySet()) ?: emptySet())
    } }
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<String?>(null) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var opened by remember { mutableStateOf<Tool?>(null) }
    var settingsOpen by remember { mutableStateOf(false) }
    var wikiOpen by remember { mutableStateOf(false) }
    var fontScale by remember { mutableFloatStateOf(prefs.getFloat("font_scale", 1f)) }
    var palette by remember { mutableStateOf(prefs.getString("palette", "soft") ?: "soft") }
    var dataFolder by remember { mutableStateOf(prefs.getString("data_folder_uri", null)) }
    val dataFolderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                dataFolder = uri.toString()
                prefs.edit().putString("data_folder_uri", dataFolder).apply()
            } catch (_: Exception) { }
        }
    }
    val density = LocalDensity.current
    val accent = try {
        if (palette.startsWith("#")) Color(AndroidColor.parseColor(palette))
        else when (palette) {
            "lavender" -> Color(0xFF8B7DAF)
            "sage" -> Color(0xFF718E7A)
            "sand" -> Color(0xFFAD8A68)
            else -> Color(0xFFB8756E)
        }
    } catch (_: Exception) { Color(0xFFB8756E) }

    CompositionLocalProvider(LocalDensity provides Density(density.density, fontScale)) {
    MaterialTheme(colorScheme = lightColorScheme(
        primary = accent, secondary = Color(0xFF718CA8),
        background = Page, surface = Color.White, onSurface = Ink
    )) {
        Surface(Modifier.fillMaxSize(), color = Page) {
            if (opened != null) {
                when (opened!!.id) {
                    "audioeditor" -> AudioEditorScreen(onBack = { opened = null })
                    "videoeditor" -> VideoEditorScreen(onBack = { opened = null })
                    "translator" -> TranslatorScreen(onBack = { opened = null })
                    else -> when {
                        opened!!.id.startsWith("x_") -> ExtraToolScreen(opened!!)
                        opened!!.id.startsWith("m_") -> MegaToolScreen(opened!!) { opened = null }
                        opened!!.id.startsWith("c_") -> ConversionToolScreen(opened!!) { opened = null }
                        else -> ToolPage(tool = opened!!, onBack = { opened = null })
                    }
                }
            } else if (wikiOpen) {
                WikiOfflineScreen(onBack = { wikiOpen = false })
            } else if (settingsOpen) {
                SettingsPage(
                    fontScale = fontScale,
                    onFontScale = { fontScale = it; prefs.edit().putFloat("font_scale", it).apply() },
                    palette = palette,
                    onPalette = { palette = it; prefs.edit().putString("palette", it).apply() },
                    favorites = favorites.toList(),
                    dataFolder = dataFolder,
                    onPickDataFolder = { dataFolderPicker.launch(null) },
                    onImportFavorites = { favorites.clear(); favorites.addAll(it); prefs.edit().putStringSet("favorites", it.toSet()).apply() },
                    onClearData = {
                        favorites.clear()
                        prefs.edit().clear().apply()
                        context.getSharedPreferences("pixelbox_files", 0).edit().clear().apply()
                        dataFolder = null
                        fontScale = 1f
                        palette = "soft"
                    },
                    onBack = { settingsOpen = false }
                )
            } else {
                val categories = catalog.map { it.category }.distinct()
                val shown = catalog.filter {
                    (category == null || it.category == category) &&
                    (!favoritesOnly || it.id in favorites) &&
                    (query.isBlank() || it.name.contains(query, true) || it.category.contains(query, true) || it.tags.any { tag -> tag.contains(query, true) })
                }
                Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
                    Spacer(Modifier.height(22.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Pixelbox Lite", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
                            Text("Herramientas para todo", fontSize = 13.sp, color = Color.Gray)
                        }
                        IconButton(onClick = { favoritesOnly = !favoritesOnly; category = null }) {
                            Icon(Icons.Outlined.Favorite, contentDescription = "Favoritos",
                                tint = if (favoritesOnly) Color(0xFFB8756E) else Ink)
                        }
                        TextButton(onClick = { settingsOpen = true }) { Text("Ajustes") }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = query, onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        placeholder = { Text("Buscar herramientas...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        shape = RoundedCornerShape(15.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val allCategories = listOf("Todas") + categories
                        Surface(
                            modifier = Modifier.clickable { wikiOpen = true; category = null; favoritesOnly = false; query = "" },
                            color = SoftBlue, shape = RoundedCornerShape(18.dp)
                        ) {
                            Text("Wiki offline", Modifier.padding(horizontal = 13.dp, vertical = 9.dp), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Ink)
                        }
                        allCategories.forEachIndexed { index, name ->
                            val selected = if (name == "Todas") category == null && !favoritesOnly else category == name
                            Surface(
                                modifier = Modifier.clickable {
                                    category = if (name == "Todas") null else name
                                    favoritesOnly = false
                                },
                                color = if (selected) SoftRed else if (index % 2 == 0) SoftBlue.copy(alpha = .8f) else Color.White,
                                shape = RoundedCornerShape(18.dp),
                                tonalElevation = if (selected) 2.dp else 0.dp
                            ) {
                                Text(
                                    name,
                                    Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = Ink
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(7.dp))
                    if (favoritesOnly || category != null || query.isNotBlank()) {
                        TextButton(onClick = { category = null; favoritesOnly = false; query = "" }) { Text("Limpiar filtros") }
                    }
                    Text("${shown.size} herramientas", fontSize = 12.sp, color = Color.Gray)
                    Spacer(Modifier.height(6.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(94.dp),
                        contentPadding = PaddingValues(bottom = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(shown, key = { it.id }) { tool ->
                            Surface(
                                Modifier.height(98.dp).clickable { opened = tool },
                                color = Color.White, shape = RoundedCornerShape(13.dp), tonalElevation = 1.dp
                            ) {
                                Box(Modifier.fillMaxSize().padding(7.dp)) {
                                    Column(
                                        Modifier.align(Alignment.Center),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        PixelIcon(
                                            id = tool.id,
                                            background = if (tool.category in listOf("Imágenes", "Matemáticas", "Diseño", "Special")) SoftRed else SoftBlue
                                        )
                                        Text(tool.name, fontSize = 10.sp, maxLines = 2, lineHeight = 11.sp, color = Ink)
                                    }
                                    Text(
                                        if (tool.id in favorites) "♥" else "♡",
                                        Modifier.align(Alignment.TopEnd).clickable {
                                            if (tool.id in favorites) favorites.remove(tool.id) else favorites.add(tool.id)
                                            prefs.edit().putStringSet("favorites", favorites.toSet()).apply()
                                        }.padding(2.dp),
                                        fontSize = 13.sp, color = Color(0xFFB8756E)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }
}

