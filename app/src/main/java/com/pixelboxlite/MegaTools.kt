package com.pixelboxlite

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigInteger
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.LocalDate
import java.time.YearMonth
import java.time.Instant
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.Locale
import java.util.UUID
import java.util.zip.CRC32
import kotlin.math.*

private data class MegaSpec(
    val id: String,
    val name: String,
    val category: String,
    val glyph: String,
    val hint: String,
    val run: (String) -> String
)

private data class MegaUnit(val id: String, val label: String, val factor: Double)
private data class MegaDomain(val id: String, val label: String, val glyph: String, val units: List<MegaUnit>)

private fun megaNumbers(raw: String): List<Double> {
    val values = raw.trim().split(Regex("[,;\\s]+")).filter { it.isNotBlank() }
    require(values.isNotEmpty()) { "Escribe al menos un número." }
    return values.map {
        val number = it.replace(',', '.').toDoubleOrNull()
            ?: throw IllegalArgumentException("«$it» no es un número válido.")
        require(number.isFinite()) { "Usa números finitos." }
        number
    }
}

private fun megaNumber(raw: String, index: Int = 0): Double =
    megaNumbers(raw).getOrElse(index) { throw IllegalArgumentException("Falta el valor ${index + 1}.") }

private fun megaInteger(raw: String, index: Int = 0): Long {
    val token = raw.trim().split(Regex("[,;\\s]+")).getOrNull(index)
        ?: throw IllegalArgumentException("Falta el entero ${index + 1}.")
    return token.toLongOrNull() ?: throw IllegalArgumentException("«$token» debe ser un número entero.")
}

private fun megaInt(raw: String, index: Int = 0): Int {
    val value = megaInteger(raw, index)
    require(value in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) { "El entero está fuera del rango permitido." }
    return value.toInt()
}

private fun megaFormat(value: Double): String {
    require(value.isFinite()) { "El resultado queda fuera del rango numérico." }
    return String.format(Locale.US, "%.10g", value)
}

private fun megaGcd(a: Long, b: Long): BigInteger =
    BigInteger.valueOf(a).abs().gcd(BigInteger.valueOf(b).abs())

private fun megaFactorial(n: Int): BigInteger {
    require(n in 0..5000) { "El factorial admite enteros de 0 a 5000." }
    var result = BigInteger.ONE
    for (i in 2..n) result = result.multiply(BigInteger.valueOf(i.toLong()))
    return result
}

private fun megaPrime(n: Long): Boolean {
    if (n < 2) return false
    if (n % 2L == 0L) return n == 2L
    var divisor = 3L
    while (divisor <= n / divisor) {
        if (n % divisor == 0L) return false
        divisor += 2L
    }
    return true
}

private fun megaChoose(n: Int, r: Int): BigInteger {
    require(n in 0..5000 && r in 0..n) { "Se necesita 0 ≤ r ≤ n ≤ 5000." }
    val k = minOf(r, n - r)
    var result = BigInteger.ONE
    for (i in 1..k) {
        result = result.multiply(BigInteger.valueOf((n - k + i).toLong()))
            .divide(BigInteger.valueOf(i.toLong()))
    }
    return result
}

private fun megaText(raw: String, id: String): String = when (id) {
    "text_upper" -> raw.uppercase(Locale.ROOT)
    "text_lower" -> raw.lowercase(Locale.ROOT)
    "text_title" -> raw.lowercase(Locale.ROOT).split(Regex("\\s+")).joinToString(" ") {
        it.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase(Locale.ROOT) else c.toString() }
    }
    "text_sentence" -> raw.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
    "text_reverse" -> raw.reversed()
    "text_reversewords" -> raw.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.reversed().joinToString(" ")
    "text_reverselines" -> raw.lines().reversed().joinToString("\n")
    "text_charcount" -> "Caracteres: ${raw.length}\nSin espacios: ${raw.count { !it.isWhitespace() }}"
    "text_wordcount" -> "Palabras: ${Regex("\\S+").findAll(raw).count()}"
    "text_linecount" -> "Líneas: ${if (raw.isEmpty()) 0 else raw.lines().size}"
    "text_accents" -> java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
    "text_nodigits" -> raw.filterNot { it.isDigit() }
    "text_digits" -> raw.filter { it.isDigit() }
    "text_letters" -> raw.filter { it.isLetter() || it.isWhitespace() }
    "text_nopunct" -> raw.filter { it.isLetterOrDigit() || it.isWhitespace() }
    "text_spaces" -> raw.trim().replace(Regex("\\s+"), " ")
    "text_uniqlines" -> raw.lines().distinct().joinToString("\n")
    "text_sortlines" -> raw.lines().sortedWith(String.CASE_INSENSITIVE_ORDER).joinToString("\n")
    "text_snake" -> java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "").replace(Regex("([a-z0-9])([A-Z])"), "$1_$2")
        .lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "_").trim('_')
    "text_kebab" -> java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "").replace(Regex("([a-z0-9])([A-Z])"), "$1-$2")
        .lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]+"), "-").trim('-')
    else -> raw
}

private fun megaDeveloper(raw: String, id: String): String = when (id) {
    "dev_urlencode" -> URLEncoder.encode(raw, StandardCharsets.UTF_8.toString())
    "dev_urldecode" -> URLDecoder.decode(raw, StandardCharsets.UTF_8.toString())
    "dev_b64encode" -> android.util.Base64.encodeToString(raw.toByteArray(Charsets.UTF_8), android.util.Base64.NO_WRAP)
    "dev_b64decode" -> String(android.util.Base64.decode(raw.trim(), android.util.Base64.DEFAULT), Charsets.UTF_8)
    "dev_htmlescape" -> raw.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        .replace("\"", "&quot;").replace("'", "&#39;")
    "dev_htmlunescape" -> raw.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
        .replace("&#39;", "'").replace("&amp;", "&")
    "dev_jsonpretty" -> if (raw.trim().startsWith("[")) org.json.JSONArray(raw).toString(2) else org.json.JSONObject(raw).toString(2)
    "dev_jsoncompact" -> if (raw.trim().startsWith("[")) org.json.JSONArray(raw).toString() else org.json.JSONObject(raw).toString()
    "dev_jsonvalidate" -> {
        if (raw.trim().startsWith("[")) org.json.JSONArray(raw) else org.json.JSONObject(raw)
        "JSON válido."
    }
    "dev_regexescape" -> Regex.escape(raw)
    "dev_slug" -> java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "").lowercase(Locale.ROOT)
        .replace(Regex("[^a-z0-9]+"), "-").trim('-')
    "dev_sha256" -> MessageDigest.getInstance("SHA-256").digest(raw.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
    "dev_sha512" -> MessageDigest.getInstance("SHA-512").digest(raw.toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
    "dev_crc32" -> CRC32().run { update(raw.toByteArray(Charsets.UTF_8)); value.toString(16).padStart(8, '0') }
    "dev_binary" -> raw.toByteArray(Charsets.UTF_8).joinToString(" ") { (it.toInt() and 255).toString(2).padStart(8, '0') }
    "dev_binarydecode" -> raw.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        .map { it.toInt(2).also { n -> require(n in 0..255) }.toByte() }.toByteArray().toString(Charsets.UTF_8)
    "dev_hex" -> raw.toByteArray(Charsets.UTF_8).joinToString("") { "%02X".format(it.toInt() and 255) }
    "dev_hexdecode" -> {
        val hex = raw.filterNot { it.isWhitespace() }
        require(hex.length % 2 == 0 && hex.all { it.digitToIntOrNull(16) != null }) { "HEX inválido: usa pares de dígitos." }
        hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray().toString(Charsets.UTF_8)
    }
    "dev_codepoints" -> raw.codePoints().toArray().joinToString(" ") { "U+" + it.toString(16).uppercase(Locale.ROOT) }
    "dev_uuid" -> UUID.randomUUID().toString()
    else -> raw
}

private fun megaDate(raw: String, id: String): String {
    val p = raw.trim().split(Regex("[,;\\s]+")).filter { it.isNotBlank() }
    fun date(i: Int = 0) = LocalDate.parse(p.getOrNull(i) ?: throw IllegalArgumentException("Formato requerido: AAAA-MM-DD."))
    return when (id) {
        "date_weekday" -> date().dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, Locale.forLanguageTag("es"))
        "date_monthdays" -> {
            val ym = YearMonth.parse(p.firstOrNull() ?: throw IllegalArgumentException("Formato: AAAA-MM."))
            ym.lengthOfMonth().toString() + " días"
        }
        "date_leap" -> {
            val year = p.firstOrNull()?.toIntOrNull() ?: throw IllegalArgumentException("Escribe un año entero.")
            if (java.time.Year.isLeap(year.toLong())) "Año bisiesto" else "No es bisiesto"
        }
        "date_dayofyear" -> date().dayOfYear.toString()
        "date_weeknumber" -> date().get(WeekFields.ISO.weekOfWeekBasedYear()).toString()
        "date_adddays" -> date(0).plusDays((p.getOrNull(1) ?: throw IllegalArgumentException("Formato: fecha,días.")).toLong()).toString()
        "date_diff" -> ChronoUnit.DAYS.between(date(0), date(1)).toString() + " días"
        "date_addmonths" -> date(0).plusMonths((p.getOrNull(1) ?: throw IllegalArgumentException("Formato: fecha,meses.")).toLong()).toString()
        "date_addyears" -> date(0).plusYears((p.getOrNull(1) ?: throw IllegalArgumentException("Formato: fecha,años.")).toLong()).toString()
        "date_firstmonth" -> date().withDayOfMonth(1).toString()
        "date_lastmonth" -> date().withDayOfMonth(date().lengthOfMonth()).toString()
        "date_nextyear" -> {
            val d = date()
            ChronoUnit.DAYS.between(d, LocalDate.of(d.year + 1, 1, 1)).toString() + " días"
        }
        "date_unix" -> date().atStartOfDay(ZoneOffset.UTC).toEpochSecond().toString()
        "date_fromunix" -> Instant.ofEpochSecond((p.firstOrNull() ?: throw IllegalArgumentException("Escribe segundos Unix.")).toLong()).atZone(ZoneOffset.UTC).toLocalDate().toString()
        "date_quarter" -> "Trimestre " + ((date().monthValue - 1) / 3 + 1)
        "date_monthname" -> date().month.getDisplayName(java.time.format.TextStyle.FULL, Locale.forLanguageTag("es"))
        "date_daysyear" -> date().lengthOfYear().toString() + " días"
        "date_ageindays" -> ChronoUnit.DAYS.between(date(), LocalDate.now()).toString() + " días"
        else -> date().toString()
    }
}

private val megaSpecs: List<MegaSpec> = buildList {
    fun addSpec(id: String, name: String, category: String, glyph: String, hint: String, run: (String) -> String) {
        add(MegaSpec(id, name, category, glyph, hint, run))
    }

    val domains = listOf(
        MegaDomain("length", "Longitud", "↔", listOf(
            MegaUnit("m", "Metros", 1.0), MegaUnit("km", "Kilómetros", 1000.0),
            MegaUnit("cm", "Centímetros", .01), MegaUnit("mm", "Milímetros", .001),
            MegaUnit("mi", "Millas", 1609.344), MegaUnit("ft", "Pies", .3048),
            MegaUnit("in", "Pulgadas", .0254), MegaUnit("yd", "Yardas", .9144)
        )),
        MegaDomain("mass", "Masa", "kg", listOf(
            MegaUnit("kg", "Kilogramos", 1.0), MegaUnit("g", "Gramos", .001),
            MegaUnit("mg", "Miligramos", .000001), MegaUnit("ug", "Microgramos", .000000001),
            MegaUnit("lb", "Libras", .45359237), MegaUnit("oz", "Onzas", .028349523125),
            MegaUnit("t", "Toneladas métricas", 1000.0), MegaUnit("st", "Stones", 6.35029318)
        )),
        MegaDomain("time", "Tiempo", "◷", listOf(
            MegaUnit("s", "Segundos", 1.0), MegaUnit("ms", "Milisegundos", .001),
            MegaUnit("min", "Minutos", 60.0), MegaUnit("h", "Horas", 3600.0),
            MegaUnit("day", "Días", 86400.0), MegaUnit("week", "Semanas", 604800.0),
            MegaUnit("month", "Meses medios", 2629800.0), MegaUnit("year", "Años medios", 31557600.0)
        )),
        MegaDomain("speed", "Velocidad", "v", listOf(
            MegaUnit("ms", "m/s", 1.0), MegaUnit("kmh", "km/h", 1.0 / 3.6),
            MegaUnit("mph", "Millas por hora", .44704), MegaUnit("knot", "Nudos", .514444),
            MegaUnit("fts", "Pies por segundo", .3048), MegaUnit("cms", "cm/s", .01),
            MegaUnit("kms", "km/s", 1000.0), MegaUnit("mach", "Mach (aire, aprox.)", 343.0)
        )),
        MegaDomain("area", "Área", "□", listOf(
            MegaUnit("m2", "m²", 1.0), MegaUnit("km2", "km²", 1000000.0),
            MegaUnit("cm2", "cm²", .0001), MegaUnit("mm2", "mm²", .000001),
            MegaUnit("ha", "Hectáreas", 10000.0), MegaUnit("acre", "Acres", 4046.8564224),
            MegaUnit("ft2", "Pies²", .09290304), MegaUnit("in2", "Pulgadas²", .00064516)
        )),
        MegaDomain("volume", "Volumen", "◫", listOf(
            MegaUnit("m3", "m³", 1.0), MegaUnit("l", "Litros", .001),
            MegaUnit("ml", "Mililitros", .000001), MegaUnit("cm3", "cm³", .000001),
            MegaUnit("galus", "Galones US", .003785411784), MegaUnit("galuk", "Galones UK", .00454609),
            MegaUnit("floz", "Onzas líquidas US", .0000295735295625), MegaUnit("cup", "Tazas US", .0002365882365)
        )),
        MegaDomain("data", "Datos digitales", "B", listOf(
            MegaUnit("bit", "Bits", .125), MegaUnit("byte", "Bytes", 1.0),
            MegaUnit("kb", "Kilobytes", 1000.0), MegaUnit("kib", "Kibibytes", 1024.0),
            MegaUnit("mb", "Megabytes", 1000000.0), MegaUnit("mib", "Mebibytes", 1048576.0),
            MegaUnit("gb", "Gigabytes", 1000000000.0), MegaUnit("gib", "Gibibytes", 1073741824.0)
        ))
    )

    for (domain in domains) {
        for (from in domain.units) for (to in domain.units) {
            if (from.id != to.id) {
                addSpec(
                    "conv_${domain.id}_${from.id}_${to.id}",
                    "${from.label} a ${to.label}",
                    "Conversores · ${domain.label}",
                    domain.glyph,
                    "Escribe una cantidad. Ejemplo: 12.5"
                ) { raw ->
                    val amount = megaNumber(raw)
                    megaFormat(amount * from.factor / to.factor) + " ${to.label}"
                }
            }
        }
    }

    val math = "Matemáticas"
    addSpec("math_square", "Cuadrado de un número", math, "x²", "Un número") { megaFormat(megaNumber(it).pow(2.0)) }
    addSpec("math_cube", "Cubo de un número", math, "x³", "Un número") { megaFormat(megaNumber(it).pow(3.0)) }
    addSpec("math_sqrt", "Raíz cuadrada", math, "√", "Un número mayor o igual a cero") { megaFormat(sqrt(megaNumber(it).also { n -> require(n >= 0) })) }
    addSpec("math_cuberoot", "Raíz cúbica", math, "∛", "Un número") { megaFormat(cbrt(megaNumber(it))) }
    addSpec("math_nthroot", "Raíz n-ésima", math, "ⁿ√", "Número, índice. Ejemplo: 81,4") { raw ->
        val n = megaNumbers(raw); require(n.size >= 2 && n[1] % 1.0 == 0.0 && abs(n[1]) >= 1)
        require(n[0] >= 0 || abs(n[1]) % 2.0 == 1.0) { "Una raíz par real no admite radicando negativo." }
        megaFormat(if (n[0] < 0) -((-n[0]).pow(1.0 / n[1])) else n[0].pow(1.0 / n[1]))
    }
    addSpec("math_percentof", "Porcentaje de una cantidad", math, "%", "Porcentaje, cantidad. Ejemplo: 15,200") { raw -> val n=megaNumbers(raw); require(n.size>=2); megaFormat(n[0]*n[1]/100) }
    addSpec("math_percentchange", "Cambio porcentual", math, "Δ%", "Valor inicial, valor final") { raw -> val n=megaNumbers(raw); require(n.size>=2 && n[0] != 0.0); megaFormat((n[1]-n[0])/abs(n[0])*100) + "%" }
    addSpec("math_simpleinterest", "Interés simple", math, "I", "Capital, tasa anual %, años") { raw -> val n=megaNumbers(raw); require(n.size>=3); megaFormat(n[0]*n[1]/100*n[2]) }
    addSpec("math_compoundinterest", "Interés compuesto", math, "A", "Capital, tasa anual %, años, períodos/año (opcional)") { raw -> val n=megaNumbers(raw); require(n.size>=3); val periods=n.getOrElse(3){1.0}; require(periods>0); megaFormat(n[0]*(1+n[1]/100/periods).pow(periods*n[2])-n[0]) }
    addSpec("math_average", "Media aritmética", math, "x̄", "Lista de números separados por comas") { raw -> val n=megaNumbers(raw); megaFormat(n.average()) }
    addSpec("math_median", "Mediana", math, "Me", "Lista de números separados por comas") { raw -> val n=megaNumbers(raw).sorted(); megaFormat(if(n.size%2==1)n[n.size/2] else (n[n.size/2-1]+n[n.size/2])/2) }
    addSpec("math_range", "Rango estadístico", math, "↕", "Lista de números separados por comas") { raw -> val n=megaNumbers(raw); megaFormat(n.max()-n.min()) }
    addSpec("math_gcd", "Máximo común divisor", math, "MCD", "Dos enteros") { raw -> megaGcd(megaInteger(raw,0),megaInteger(raw,1)).toString() }
    addSpec("math_lcm", "Mínimo común múltiplo", math, "MCM", "Dos enteros") { raw -> val a=BigInteger.valueOf(megaInteger(raw,0));val b=BigInteger.valueOf(megaInteger(raw,1));if(a==BigInteger.ZERO||b==BigInteger.ZERO)"0" else a.divide(a.gcd(b)).multiply(b).abs().toString() }
    addSpec("math_factorial", "Factorial", math, "n!", "Entero entre 0 y 5000") { megaFactorial(megaInt(it)).toString() }
    addSpec("math_combinations", "Combinaciones nCr", math, "nCr", "n,r. Ejemplo: 10,3") { megaChoose(megaInt(it,0),megaInt(it,1)).toString() }
    addSpec("math_permutations", "Permutaciones nPr", math, "nPr", "n,r. Ejemplo: 10,3") { val n=megaInt(it,0);val r=megaInt(it,1);require(n in 0..5000&&r in 0..n);(megaFactorial(n).divide(megaFactorial(n-r))).toString() }
    addSpec("math_prime", "Comprobador de números primos", math, "P?", "Un entero") { if(megaPrime(megaInteger(it)))"Es primo" else "No es primo" }
    addSpec("math_divisors", "Lista de divisores positivos", math, "÷", "Entero entre 1 y 1000000") { raw -> val n=megaInteger(raw);require(n in 1..1000000);(1L..n).filter{n%it==0L}.joinToString(", ") }
    addSpec("math_triangular", "Número triangular n", math, "△", "Índice entero n ≥ 0") { val n=megaInteger(it);require(n>=0);(BigInteger.valueOf(n).multiply(BigInteger.valueOf(n).add(BigInteger.ONE)).divide(BigInteger.valueOf(2))).toString() }
    addSpec("math_polygonangle", "Ángulo interior de polígono regular", math, "∠", "Número de lados n ≥ 3") { val n=megaNumber(it);require(n>=3&&n%1.0==0.0);megaFormat((n-2)*180/n)+"°" }
    addSpec("math_polygondiag", "Diagonales de un polígono", math, "D", "Número de lados n ≥ 3") { val n=megaInteger(it);require(n>=3);(BigInteger.valueOf(n)*BigInteger.valueOf(n-3)/BigInteger.TWO).toString() }
    addSpec("math_hypotenuse", "Hipotenusa", math, "c", "Cateto a, cateto b") { val n=megaNumbers(it);require(n.size>=2);megaFormat(hypot(n[0],n[1])) }
    addSpec("math_distance2d", "Distancia entre dos puntos 2D", math, "d", "x1,y1,x2,y2") { val n=megaNumbers(it);require(n.size>=4);megaFormat(hypot(n[2]-n[0],n[3]-n[1])) }
    addSpec("math_midpoint", "Punto medio 2D", math, "M", "x1,y1,x2,y2") { val n=megaNumbers(it);require(n.size>=4);"(${megaFormat((n[0]+n[2])/2)}, ${megaFormat((n[1]+n[3])/2)})" }
    addSpec("math_slope", "Pendiente de una recta", math, "m", "x1,y1,x2,y2") { val n=megaNumbers(it);require(n.size>=4&&n[2]!=n[0]);megaFormat((n[3]-n[1])/(n[2]-n[0])) }
    addSpec("math_circlearea", "Área de un círculo", math, "πr²", "Radio") { val r=megaNumber(it);require(r>=0);megaFormat(PI*r*r) }
    addSpec("math_circlecircumference", "Circunferencia de un círculo", math, "2πr", "Radio") { val r=megaNumber(it);require(r>=0);megaFormat(2*PI*r) }
    addSpec("math_spherevolume", "Volumen de una esfera", math, "4/3π", "Radio") { val r=megaNumber(it);require(r>=0);megaFormat(4.0/3.0*PI*r.pow(3)) }
    addSpec("math_cylindervolume", "Volumen de un cilindro", math, "πr²h", "Radio, altura") { val n=megaNumbers(it);require(n.size>=2&&n[0]>=0&&n[1]>=0);megaFormat(PI*n[0]*n[0]*n[1]) }

    val science = "Ciencia"
    addSpec("sci_force", "Fuerza F = m·a", science, "F", "Masa kg, aceleración m/s²") { val n=megaNumbers(it);require(n.size>=2);megaFormat(n[0]*n[1])+" N" }
    addSpec("sci_weight", "Peso gravitatorio", science, "W", "Masa en kg") { megaFormat(megaNumber(it)*9.80665)+" N" }
    addSpec("sci_pressure", "Presión P = F/A", science, "Pa", "Fuerza N, área m²") { val n=megaNumbers(it);require(n.size>=2&&n[1]>0);megaFormat(n[0]/n[1])+" Pa" }
    addSpec("sci_density", "Densidad ρ = m/V", science, "ρ", "Masa kg, volumen m³") { val n=megaNumbers(it);require(n.size>=2&&n[1]>0);megaFormat(n[0]/n[1])+" kg/m³" }
    addSpec("sci_work", "Trabajo mecánico", science, "J", "Fuerza N, desplazamiento m") { val n=megaNumbers(it);require(n.size>=2);megaFormat(n[0]*n[1])+" J" }
    addSpec("sci_power", "Potencia media", science, "W", "Trabajo J, tiempo s") { val n=megaNumbers(it);require(n.size>=2&&n[1]>0);megaFormat(n[0]/n[1])+" W" }
    addSpec("sci_momentum", "Cantidad de movimiento", science, "p", "Masa kg, velocidad m/s") { val n=megaNumbers(it);require(n.size>=2);megaFormat(n[0]*n[1])+" kg·m/s" }
    addSpec("sci_kinetic", "Energía cinética", science, "Ec", "Masa kg, velocidad m/s") { val n=megaNumbers(it);require(n.size>=2);megaFormat(.5*n[0]*n[1]*n[1])+" J" }
    addSpec("sci_potential", "Energía potencial gravitatoria", science, "Ep", "Masa kg, altura m") { val n=megaNumbers(it);require(n.size>=2);megaFormat(n[0]*9.80665*n[1])+" J" }
    addSpec("sci_springforce", "Fuerza de un resorte", science, "F=kx", "Constante k N/m, elongación m") { val n=megaNumbers(it);require(n.size>=2);megaFormat(n[0]*n[1])+" N" }
    addSpec("sci_springenergy", "Energía elástica", science, "½kx²", "Constante k N/m, elongación m") { val n=megaNumbers(it);require(n.size>=2);megaFormat(.5*n[0]*n[1]*n[1])+" J" }
    addSpec("sci_charge", "Carga eléctrica Q = I·t", science, "Q", "Corriente A, tiempo s") { val n=megaNumbers(it);require(n.size>=2);megaFormat(n[0]*n[1])+" C" }
    addSpec("sci_coulomb", "Ley de Coulomb", science, "Fc", "Cargas C,C y distancia m") { val n=megaNumbers(it);require(n.size>=3&&n[2]!=0.0);megaFormat(8.9875517923e9*abs(n[0]*n[1])/(n[2]*n[2]))+" N" }
    addSpec("sci_wavespeed", "Velocidad de onda", science, "v=λf", "Longitud de onda m, frecuencia Hz") { val n=megaNumbers(it);require(n.size>=2);megaFormat(n[0]*n[1])+" m/s" }
    addSpec("sci_frequency", "Frecuencia a partir del período", science, "Hz", "Período en segundos > 0") { val t=megaNumber(it);require(t>0);megaFormat(1/t)+" Hz" }
    addSpec("sci_period", "Período a partir de frecuencia", science, "T", "Frecuencia en Hz > 0") { val f=megaNumber(it);require(f>0);megaFormat(1/f)+" s" }
    addSpec("sci_wavelength", "Longitud de onda", science, "λ", "Velocidad m/s, frecuencia Hz") { val n=megaNumbers(it);require(n.size>=2&&n[1]>0);megaFormat(n[0]/n[1])+" m" }
    addSpec("sci_ideal_gas", "Gas ideal: cantidad de sustancia", science, "PV=nRT", "Presión Pa, volumen m³, temperatura K") { val n=megaNumbers(it);require(n.size>=3&&n[2]>0);megaFormat(n[0]*n[1]/(8.314462618*n[2]))+" mol" }
    addSpec("sci_heat", "Calor sensible Q=mcΔT", science, "Q", "Masa kg, calor específico J/kg·K, ΔT K") { val n=megaNumbers(it);require(n.size>=3);megaFormat(n[0]*n[1]*n[2])+" J" }
    addSpec("sci_electricpower", "Potencia eléctrica", science, "P=VI", "Voltaje V, corriente A") { val n=megaNumbers(it);require(n.size>=2);megaFormat(n[0]*n[1])+" W" }

    val text = "Texto"
    val textIds = listOf(
        "text_upper" to "Convertir a MAYÚSCULAS", "text_lower" to "Convertir a minúsculas",
        "text_title" to "Convertir a formato título", "text_sentence" to "Formato de oración",
        "text_reverse" to "Invertir texto", "text_reversewords" to "Invertir orden de palabras",
        "text_reverselines" to "Invertir orden de líneas", "text_charcount" to "Contar caracteres",
        "text_wordcount" to "Contar palabras", "text_linecount" to "Contar líneas",
        "text_accents" to "Eliminar acentos", "text_nodigits" to "Eliminar números",
        "text_digits" to "Extraer solo números", "text_letters" to "Conservar letras",
        "text_nopunct" to "Eliminar puntuación", "text_spaces" to "Normalizar espacios",
        "text_uniqlines" to "Eliminar líneas duplicadas", "text_sortlines" to "Ordenar líneas A-Z",
        "text_snake" to "Convertir a snake_case", "text_kebab" to "Convertir a kebab-case"
    )
    textIds.forEach { (id, name) ->
        addSpec(id, name, text, "Aa", "Escribe o pega el texto") { megaText(it, id) }
    }

    val dev = "Desarrollo"
    val devIds = listOf(
        "dev_urlencode" to "Codificar URL", "dev_urldecode" to "Decodificar URL",
        "dev_b64encode" to "Codificar Base64", "dev_b64decode" to "Decodificar Base64",
        "dev_htmlescape" to "Escapar HTML", "dev_htmlunescape" to "Desescapar HTML",
        "dev_jsonpretty" to "Embellecer JSON", "dev_jsoncompact" to "Compactar JSON",
        "dev_jsonvalidate" to "Validar JSON", "dev_regexescape" to "Escapar regex",
        "dev_slug" to "Crear slug URL", "dev_sha256" to "Hash SHA-256",
        "dev_sha512" to "Hash SHA-512", "dev_crc32" to "Checksum CRC32",
        "dev_binary" to "Texto a binario", "dev_binarydecode" to "Binario a texto",
        "dev_hex" to "Texto a hexadecimal", "dev_hexdecode" to "Hexadecimal a texto",
        "dev_codepoints" to "Mostrar puntos Unicode", "dev_uuid" to "Generar UUID"
    )
    devIds.forEach { (id, name) ->
        addSpec(id, name, dev, "DEV", if (id == "dev_uuid") "Pulsa calcular para crear un UUID" else "Escribe o pega el contenido") { megaDeveloper(it, id) }
    }

    val dates = listOf(
        "date_weekday" to "Día de la semana", "date_monthdays" to "Días de un mes",
        "date_leap" to "Comprobar año bisiesto", "date_dayofyear" to "Día del año",
        "date_weeknumber" to "Número de semana ISO", "date_adddays" to "Sumar días a fecha",
        "date_diff" to "Días entre dos fechas", "date_addmonths" to "Sumar meses a fecha",
        "date_addyears" to "Sumar años a fecha", "date_firstmonth" to "Primer día del mes",
        "date_lastmonth" to "Último día del mes", "date_nextyear" to "Días hasta el próximo año",
        "date_unix" to "Fecha a timestamp Unix", "date_fromunix" to "Timestamp Unix a fecha",
        "date_quarter" to "Trimestre de una fecha", "date_monthname" to "Nombre del mes",
        "date_daysyear" to "Días del año", "date_ageindays" to "Días desde una fecha"
    )
    dates.forEach { (id, name) ->
        val hint = when (id) {
            "date_monthdays" -> "Formato: AAAA-MM"
            "date_leap" -> "Escribe un año, por ejemplo 2027"
            "date_adddays", "date_addmonths", "date_addyears" -> "Formato: AAAA-MM-DD, cantidad"
            "date_diff" -> "Formato: AAAA-MM-DD, AAAA-MM-DD"
            "date_fromunix" -> "Segundos Unix"
            else -> "Fecha en formato AAAA-MM-DD"
        }
        addSpec(id, name, "Fechas y tiempo", "CAL", hint) { megaDate(it, id) }
    }
}

internal val megaToolCatalog: List<Tool> = megaSpecs.map { spec ->
    Tool("m_" + spec.id, spec.name, spec.category, spec.glyph, true, listOf(spec.name, spec.category, spec.hint))
}

@Composable
internal fun MegaToolScreen(tool: Tool, onBack: () -> Unit) {
    val spec = remember(tool.id) { megaSpecs.firstOrNull { "m_" + it.id == tool.id } }
    var input by remember(tool.id) { mutableStateOf("") }
    var output by remember(tool.id) { mutableStateOf<String?>(null) }
    var error by remember(tool.id) { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onBack) { Text("← Herramientas") }
        Text(tool.name, color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text(tool.category, color = Color.Gray, fontSize = 13.sp)
        Text(spec?.hint ?: "Introduce los datos solicitados.", color = Ink, fontSize = 14.sp)
        OutlinedTextField(
            value = input,
            onValueChange = { input = it; output = null; error = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Entrada") },
            minLines = if (tool.category == "Texto" || tool.category == "Desarrollo") 4 else 1,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
        )
        Button(
            onClick = {
                try {
                    output = requireNotNull(spec) { "No se encontró la operación de esta herramienta." }.run(input)
                    error = null
                } catch (e: Exception) {
                    output = null
                    error = e.message ?: "No se pudo procesar la entrada."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Calcular") }

        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
        }
        if (output != null) {
            Text("Resultado", color = Color.Gray, fontSize = 13.sp)
            Surface(color = Color.White, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                SelectionContainer {
                    Text(output!!, color = Ink, modifier = Modifier.padding(14.dp), fontSize = 15.sp)
                }
            }
        }
    }
}
