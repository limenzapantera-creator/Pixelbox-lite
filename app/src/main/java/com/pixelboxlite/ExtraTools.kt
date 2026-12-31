package com.pixelboxlite

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.BigInteger
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.Normalizer
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Base64
import java.util.Locale
import kotlin.math.*

internal val extraToolCatalog: List<Tool> = emptyList()

@Composable
internal fun ExtraToolScreen(tool: Tool) {
    var input by remember(tool.id) { mutableStateOf("") }
    var output by remember(tool.id) { mutableStateOf("Introduce los datos y pulsa Calcular.") }
    Column(Modifier.fillMaxSize().background(Color(0xFFF7F6F5)).verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(tool.name, color = Color(0xFF25272B), fontSize = 22.sp)
        Text(tool.category + " · Herramienta local", color = Color.Gray, fontSize = 12.sp)
        OutlinedTextField(input, { input = it }, Modifier.fillMaxWidth(), label = { Text("Entrada") }, placeholder = { Text("Escribe valores separados por comas cuando sea necesario") }, minLines = 3)
        Button(onClick = { output = runCatching { calculateExtra(tool.id, input) }.getOrElse { "Entrada no válida: " + (it.message ?: "revisa los datos") } }) { Text("Calcular") }
        Text("Resultado", color = Color(0xFF25272B), fontSize = 14.sp)
        Surface(color = Color.White, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            SelectionContainer { Text(output, Modifier.padding(14.dp), color = Color(0xFF25272B), fontSize = 14.sp) }
        }
        Text("Los cálculos y conversiones se procesan localmente en el dispositivo.", color = Color.Gray, fontSize = 11.sp)
    }
}

private fun calculateExtra(id: String, raw: String): String {
    val p = raw.split(",", "|").map { it.trim() }
    val ns = Regex("-?\\d+(?:[.,]\\d+)?").findAll(raw).mapNotNull { it.value.replace(',', '.').toDoubleOrNull() }.toList()
    val x = ns.getOrElse(0) { raw.trim().replace(',', '.').toDoubleOrNull() ?: 0.0 }
    val y = ns.getOrElse(1) { 0.0 }
    val z = ns.getOrElse(2) { 0.0 }
    fun f(v: Double) = if (!v.isFinite()) "No definido" else BigDecimal.valueOf(v).stripTrailingZeros().toPlainString()
    fun fact(n: Int): BigInteger { require(n in 0..500); var a=BigInteger.ONE; for(i in 2..n) a=a.multiply(BigInteger.valueOf(i.toLong())); return a }
    fun gcd(a0:Long,b0:Long):Long { var a=abs(a0); var b=abs(b0); while(b!=0L){val t=a%b;a=b;b=t};return a }
    fun hexColor(s:String):Int { val h=s.trim().removePrefix("#");require(h.length==6){"Usa #RRGGBB"};return h.toLong(16).toInt() }
    fun hex(v:Int)="#%06X".format(Locale.US,v and 0xFFFFFF)
    fun rgb(s:String):Triple<Int,Int,Int>{val c=hexColor(s);return Triple((c shr 16)and 255,(c shr 8)and 255,c and 255)}
    fun hsl(r:Int,g:Int,b:Int):Triple<Double,Double,Double>{
        val a=r/255.0;val c=g/255.0;val d=b/255.0;val hi=max(a,max(c,d));val lo=min(a,min(c,d));val delta=hi-lo
        val l=(hi+lo)/2;val sat=if(delta==0.0)0.0 else delta/(1-abs(2*l-1))
        val hue=if(delta==0.0)0.0 else when(hi){a->60*(((c-d)/delta)%6);c->60*((d-a)/delta+2);else->60*((a-c)/delta+4)}
        return Triple((hue+360)%360,sat*100,l*100)
    }
    fun fromHsl(h:Double,s:Double,l:Double):Triple<Int,Int,Int>{
        val hh=(h%360+360)%360;val ss=(s/100).coerceIn(0.0,1.0);val ll=(l/100).coerceIn(0.0,1.0)
        val c=(1-abs(2*ll-1))*ss;val a=c*(1-abs((hh/60)%2-1));val m=ll-c/2
        val t=when{hh<60->Triple(c,a,0.0);hh<120->Triple(a,c,0.0);hh<180->Triple(0.0,c,a);hh<240->Triple(0.0,a,c);hh<300->Triple(a,0.0,c);else->Triple(c,0.0,a)}
        return Triple(((t.first+m)*255).roundToInt(),((t.second+m)*255).roundToInt(),((t.third+m)*255).roundToInt())
    }
    return when(id) {
        "x_square" -> f(x*x)
        "x_cube" -> f(x*x*x)
        "x_sqrt" -> {require(x>=0);f(sqrt(x))}
        "x_cuberoot" -> f(Math.cbrt(x))
        "x_reciprocal" -> {require(x!=0.0);f(1/x)}
        "x_absolute" -> f(abs(x))
        "x_ceiling" -> f(ceil(x))
        "x_floor" -> f(floor(x))
        "x_round2" -> f(round(x*100)/100)
        "x_percentof" -> f(x*y/100)
        "x_percentchange" -> {require(x!=0.0);f((y-x)/abs(x)*100)+"%"}
        "x_ratio_percent" -> {require(y!=0.0);f(x/y*100)+"%"}
        "x_gcd" -> gcd(x.toLong(),y.toLong()).toString()
        "x_lcm" -> if(x==0.0||y==0.0)"0" else f(abs(x.toLong()/gcd(x.toLong(),y.toLong())*y.toLong()).toDouble())
        "x_primecheck" -> {val n=x.toLong();if(n<2)"No es primo" else if((2..sqrt(n.toDouble()).toLong()).any{n%it==0L})"No es primo" else "Es primo"}
        "x_nextprime" -> {var n=max(2.0,floor(x)+1).toLong();while((2..sqrt(n.toDouble()).toLong()).any{n%it==0L})n++;n.toString()}
        "x_factorial2" -> fact(x.toInt()).toString()
        "x_fibterm" -> {val n=x.toInt();require(n in 0..10000);var a=BigInteger.ZERO;var b=BigInteger.ONE;repeat(n){val t=a+b;a=b;b=t};a.toString()}
        "x_triangular" -> f(x*(x+1)/2)
        "x_polygonangle" -> {require(x>=3);f((x-2)*180/x)+"°"}
        "x_polygondiag" -> {require(x>=3);f(x*(x-3)/2)}
        "x_circlearea" -> f(Math.PI*x*x)
        "x_circlecirc" -> f(2*Math.PI*x)
        "x_spherevolume" -> f(4*Math.PI*x*x*x/3)
        "x_cylvolume" -> f(Math.PI*x*x*y)
        "x_conevolume" -> f(Math.PI*x*x*y/3)
        "x_rectdiag","x_hypotenuse","x_pythagorean" -> f(hypot(x,y))
        "x_trianglearea" -> f(x*y/2)
        "x_slope" -> {require(z!=y);f((ns.getOrElse(3){0.0}-x)/(z-y))}
        "x_midpoint" -> "("+f((x+z)/2)+", "+f((y+ns.getOrElse(3){0.0})/2)+")"
        "x_distance2d" -> f(hypot(z-x,ns.getOrElse(3){0.0}-y))
        "x_average2" -> f(ns.average())
        "x_median2" -> {val a=ns.sorted();require(a.isNotEmpty());f(if(a.size%2==1)a[a.size/2] else (a[a.size/2-1]+a[a.size/2])/2)}
        "x_mode2" -> ns.groupingBy{it}.eachCount().maxByOrNull{it.value}?.key?.let(::f) ?: "Sin datos"
        "x_variance2" -> {val m=ns.average();f(ns.sumOf{(it-m).pow(2)}/ns.size)}
        "x_stddev2" -> {val m=ns.average();f(sqrt(ns.sumOf{(it-m).pow(2)}/ns.size))}
        "x_permutation" -> {val n=x.toInt();val r=y.toInt();require(n>=r&&r>=0&&n<=500);f(fact(n).divide(fact(n-r)).toDouble())}
        "x_combination" -> {val n=x.toInt();val r=y.toInt();require(n>=r&&r>=0&&n<=500);f(fact(n).divide(fact(r).multiply(fact(n-r))).toDouble())}
        "x_linearinterp" -> f(x+(y-x)*z)
        "x_removeaccents" -> Normalizer.normalize(raw,Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"),"")
        "x_reversewords" -> raw.trim().split(Regex("\\s+")).asReversed().joinToString(" ")
        "x_sortwords" -> raw.trim().split(Regex("\\s+")).filter{it.isNotBlank()}.sorted().joinToString(" ")
        "x_uniquewords" -> raw.split(Regex("\\s+")).distinct().joinToString(" ")
        "x_initials","x_acronym" -> raw.trim().split(Regex("\\s+")).filter{it.isNotBlank()}.joinToString(""){it.take(1).uppercase()}
        "x_camel","x_pascal" -> raw.split(Regex("[^A-Za-z0-9]+")).filter{it.isNotBlank()}.mapIndexed{i,w->if(i==0&&id=="x_camel")w.lowercase() else w.replaceFirstChar{it.uppercase()}}.joinToString("")
        "x_snake" -> raw.trim().lowercase().replace(Regex("[^a-z0-9]+"),"_").trim('_')
        "x_kebab" -> raw.trim().lowercase().replace(Regex("[^a-z0-9]+"),"-").trim('-')
        "x_alternating" -> raw.mapIndexed{i,c->if(i%2==0)c.lowercaseChar() else c.uppercaseChar()}.joinToString("")
        "x_nodigits" -> raw.filter{!it.isDigit()}
        "x_digits" -> raw.filter{it.isDigit()}
        "x_letters" -> raw.filter{it.isLetter()}
        "x_ascii" -> raw.filter{it.code in 32..126}
        "x_nopunct" -> raw.filter{it.isLetterOrDigit()||it.isWhitespace()}
        "x_normspaces" -> raw.trim().replace(Regex("\\s+")," ")
        "x_duplines" -> raw.lines().distinct().joinToString("\n")
        "x_sortlinesdesc" -> raw.lines().sortedDescending().joinToString("\n")
        "x_wordreverse" -> raw.split(Regex("(\\s+)")).joinToString(""){if(it.isBlank())it else it.reversed()}
        "x_vowels" -> "Vocales: "+raw.count{it.lowercaseChar() in "aeiouáéíóú"}
        "x_consonants" -> "Consonantes: "+raw.count{it.isLetter()&&it.lowercaseChar() !in "aeiouáéíóú"}
        "x_palindrome" -> {val s=raw.lowercase().filter{it.isLetterOrDigit()};if(s==s.reversed())"Es palíndromo" else "No es palíndromo"}
        "x_charcodes","x_codepoints" -> raw.map{"U+"+it.code.toString(16).uppercase()}.joinToString(" ")
        "x_linecount" -> "Líneas: "+raw.lines().size
        "x_wordlength" -> raw.trim().split(Regex("\\s+")).filter{it.isNotBlank()}.joinToString("\n"){it+" : "+it.length}
        "x_truncate" -> raw.take(100)+(if(raw.length>100)"…" else "")
        "x_repeattext" -> listOf(raw,raw,raw).joinToString("\n")
        "x_rot13" -> raw.map{c->when(c){in 'a'..'z'->'a'+(c-'a'+13)%26;in 'A'..'Z'->'A'+(c-'A'+13)%26;else->c}}.joinToString("")
        "x_binaryencode" -> raw.toByteArray(Charsets.UTF_8).joinToString(" "){(it.toInt() and 255).toString(2).padStart(8,'0')}
        "x_binarydecode" -> raw.trim().split(Regex("\\s+")).filter{it.isNotBlank()}.map{it.toInt(2).toByte()}.toByteArray().toString(Charsets.UTF_8)
        "x_hexencode" -> raw.toByteArray(Charsets.UTF_8).joinToString(""){"%02X".format(it.toInt() and 255)}
        "x_hexdecode" -> raw.filter{!it.isWhitespace()}.chunked(2).map{it.toInt(16).toByte()}.toByteArray().toString(Charsets.UTF_8)
        "x_morseencode" -> raw.uppercase().map{MORSE[it]?:if(it==' ')"/" else ""}.joinToString(" ")
        "x_morsedecode" -> raw.trim().split(Regex("\\s+")).joinToString(""){if(it=="/")" " else MORSE.entries.firstOrNull{e->e.value==it}?.key?.toString()?: "�"}
        "x_jsonescape" -> org.json.JSONObject.quote(raw)
        "x_jsonunescape" -> org.json.JSONTokener(raw).nextValue().toString()
        "x_jsoncompact" -> if(raw.trim().startsWith("["))org.json.JSONArray(raw).toString() else org.json.JSONObject(raw).toString()
        "x_jsonpretty" -> if(raw.trim().startsWith("["))org.json.JSONArray(raw).toString(2) else org.json.JSONObject(raw).toString(2)
        "x_htmlescape","x_xmlescape" -> raw.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;")
        "x_htmlunescape","x_xmlunescape" -> raw.replace("&lt;","<").replace("&gt;",">").replace("&quot;","\"").replace("&amp;","&")
        "x_cssmin" -> raw.replace(Regex("\\s+")," ").replace(Regex("\\s*([{}:;,])\\s*"),"$1").trim()
        "x_csspretty" -> raw.replace("{","{\n  ").replace(";",";\n  ").replace("}","\n}\n")
        "x_htmlmin" -> raw.replace(Regex(">\\s+<"),"><").trim()
        "x_regexescape" -> Regex.escape(raw)
        "x_regexcheck" -> {require(p.size>=2){"Formato: patrón|texto"};Regex(p[0]).containsMatchIn(p[1]).toString()}
        "x_regexreplace" -> {require(p.size>=3){"Formato: patrón|reemplazo|texto"};Regex(p[0]).replace(p[2],p[1])}
        "x_regexcount" -> {require(p.size>=2){"Formato: patrón|texto"};Regex(p[0]).findAll(p[1]).count().toString()}
        "x_base64urlencode" -> Base64.getUrlEncoder().withoutPadding().encodeToString(raw.toByteArray())
        "x_base64urldecode" -> String(Base64.getUrlDecoder().decode(raw),Charsets.UTF_8)
        "x_unicodeescape" -> raw.map{"\\u"+it.code.toString(16).padStart(4,'0')}.joinToString("")
        "x_unicodeunescape" -> Regex("\\\\u([0-9a-fA-F]{4})").replace(raw){it.groupValues[1].toInt(16).toChar().toString()}
        "x_csvjson" -> org.json.JSONArray().apply{raw.lines().forEach{put(org.json.JSONArray(it.split(',')))}}.toString(2)
        "x_queryencode","x_urlcomponent" -> URLEncoder.encode(raw,StandardCharsets.UTF_8.toString())
        "x_querydecode","x_urlcomponentdecode" -> URLDecoder.decode(raw,StandardCharsets.UTF_8.toString())
        "x_markdownescape" -> raw.replace("*","\\*").replace("_","\\_").replace("#","\\#")
        "x_sqlquote" -> "'"+raw.replace("'","''")+"'"
        "x_utf8bytes" -> raw.toByteArray(Charsets.UTF_8).size.toString()+" bytes"
        "x_htmlentities" -> raw.map{if(it.code>127)"&#"+it.code+";" else it.toString()}.joinToString("")
        "x_csvquote" -> raw.split(",").joinToString(","){ "\""+it.trim().replace("\"","\\\"")+"\"" }
        "x_hexrgb" -> {val c=rgb(raw);"R="+c.first+", G="+c.second+", B="+c.third}
        "x_rgbhex" -> {require(ns.size>=3);hex((x.toInt().coerceIn(0,255) shl 16) or (y.toInt().coerceIn(0,255) shl 8) or z.toInt().coerceIn(0,255))}
        "x_rgbhsl","x_hexhsl" -> {val c=if(id=="x_hexhsl")rgb(raw) else Triple(x.toInt(),y.toInt(),z.toInt());val h=hsl(c.first,c.second,c.third);"H="+f(h.first)+"°, S="+f(h.second)+"%, L="+f(h.third)+"%"}
        "x_hslrgb" -> {val c=fromHsl(x,y,z);"rgb("+c.first+", "+c.second+", "+c.third+")"}
        "x_luminance" -> {val c=rgb(raw);fun l(v:Int):Double{val a=v/255.0;return if(a<=.04045)a/12.92 else ((a+.055)/1.055).pow(2.4)};f(.2126*l(c.first)+.7152*l(c.second)+.0722*l(c.third))}
        "x_contrastcalc" -> {require(p.size>=2){"Formato: #color1,#color2"};val c1=rgb(p[0]);val c2=rgb(p[1]);fun l(c:Triple<Int,Int,Int>):Double{fun q(v:Int):Double{val a=v/255.0;return if(a<=.04045)a/12.92 else ((a+.055)/1.055).pow(2.4)};return .2126*q(c.first)+.7152*q(c.second)+.0722*q(c.third)};val a=l(c1);val b=l(c2);f((max(a,b)+.05)/(min(a,b)+.05))+":1"}
        "x_blendcolor" -> {val a=rgb(p[0]);val b=rgb(p[1]);hex(((a.first+b.first)/2 shl 16) or ((a.second+b.second)/2 shl 8) or ((a.third+b.third)/2))}
        "x_complement","x_invertcolor" -> hex(hexColor(raw) xor 0xFFFFFF)
        "x_graycolor" -> {val c=rgb(raw);val v=(.299*c.first+.587*c.second+.114*c.third).roundToInt();hex((v shl 16) or (v shl 8) or v)}
        "x_warmcolor" -> {val c=rgb(raw);hex((min(255,c.first+24) shl 16) or (c.second shl 8) or max(0,c.third-24))}
        "x_coolcolor" -> {val c=rgb(raw);hex((max(0,c.first-20) shl 16) or (c.second shl 8) or min(255,c.third+20))}
        "x_analogous","x_triadic","x_splitcomp" -> {val c=rgb(raw);val h=hsl(c.first,c.second,c.third);val angles=if(id=="x_analogous")listOf(-30.0,0.0,30.0) else if(id=="x_triadic")listOf(0.0,120.0,240.0) else listOf(0.0,150.0,210.0);angles.joinToString(" "){val q=fromHsl(h.first+it,h.second,h.third);hex((q.first shl 16) or (q.second shl 8) or q.third)}}
        "x_tintcolor","x_shadcolor" -> {val c=rgb(raw);val k=if(id=="x_tintcolor")0.2 else -0.2;hex(((c.first+(if(k>0)255-c.first else -c.first)*abs(k)).toInt().coerceIn(0,255) shl 16) or ((c.second+(if(k>0)255-c.second else -c.second)*abs(k)).toInt().coerceIn(0,255) shl 8) or (c.third+(if(k>0)255-c.third else -c.third)*abs(k)).toInt().coerceIn(0,255))}
        "x_alphahex" -> {require(p.size>=2);p[0]+"%02X".format((p[1].toDouble().coerceIn(0.0,100.0)*2.55).roundToInt())}
        "x_rgbcss" -> "rgba("+x.toInt()+", "+y.toInt()+", "+z.toInt()+", "+ns.getOrElse(3){1.0}+")"
        "x_speedcalc" -> {require(y!=0.0);f(x/y)+" unidades/s"}
        "x_distancecalc" -> f(x*y)+" unidades"
        "x_timecalc" -> {require(y!=0.0);f(x/y)+" s"}
        "x_accelcalc" -> {require(z!=0.0);f((y-x)/z)+" m/s²"}
        "x_forcecalc" -> f(x*y)+" N"
        "x_weightcalc" -> f(x*9.80665)+" N"
        "x_pressurecalc" -> {require(y!=0.0);f(x/y)+" Pa"}
        "x_densitycalc" -> {require(y!=0.0);f(x/y)+" kg/m³"}
        "x_masscalc" -> f(x*y)+" kg"
        "x_workcalc" -> f(x*y)+" J"
        "x_powercalc" -> {require(y!=0.0);f(x/y)+" W"}
        "x_kineticcalc" -> f(.5*x*y*y)+" J"
        "x_potentialcalc" -> f(x*9.80665*y)+" J"
        "x_momentumcalc" -> f(x*y)+" kg·m/s"
        "x_frequencycalc" -> {require(x!=0.0);f(1/x)+" Hz"}
        "x_wavelengthcalc" -> {require(y!=0.0);f(x/y)+" m"}
        "x_periodcalc" -> {require(x!=0.0);f(1/x)+" s"}
        "x_voltagecalc" -> f(x*y)+" V"
        "x_currentcalc","x_resistancecalc" -> {require(y!=0.0);f(x/y)}
        "x_electricpower" -> f(x*y)+" W"
        "x_chargecalc" -> f(x*y)+" C"
        "x_coulombcalc" -> {require(z!=0.0);f(8.9875517923e9*x*y/(z*z))+" N"}
        "x_wavespeed" -> f(x*y)+" m/s"
        "x_heatcalc" -> f(x*y*z)+" J"
        "x_specificheat" -> {require(y*z!=0.0);f(x/(y*z))+" J/(kg·K)"}
        "x_idealgas" -> {require(z!=0.0);f(x*y/(z*8.314462618))+" mol"}
        "x_molarity" -> {require(y!=0.0);f(x/y)+" mol/L"}
        "x_dilution" -> {require(z!=0.0);f(x*y/z)+" mL"}
        "x_daysmonth" -> {require(x.toInt() in 1..12);LocalDate.of(y.toInt(),x.toInt(),1).lengthOfMonth().toString()}
        "x_leapyear" -> if(java.time.Year.isLeap(x.toLong()))"Año bisiesto" else "No es bisiesto"
        "x_dayofyear" -> LocalDate.parse(raw).dayOfYear.toString()
        "x_weekday" -> LocalDate.parse(raw).dayOfWeek.toString()
        "x_dateadd" -> LocalDate.parse(p[0]).plusDays(p[1].toLong()).toString()
        "x_datediff2" -> ChronoUnit.DAYS.between(LocalDate.parse(p[0]),LocalDate.parse(p[1])).toString()+" días"
        "x_unixdate" -> java.time.Instant.ofEpochSecond(x.toLong()).toString()
        "x_dateunix" -> LocalDate.parse(raw).atStartOfDay(java.time.ZoneOffset.UTC).toEpochSecond().toString()
        "x_weeknumber" -> LocalDate.parse(raw).get(java.time.temporal.WeekFields.ISO.weekOfWeekBasedYear()).toString()
        "x_monthname" -> java.time.Month.of(x.toInt()).getDisplayName(java.time.format.TextStyle.FULL,Locale.forLanguageTag("es"))
        "x_quarter" -> "T"+((x.toInt()-1)/3+1)
        "x_yearprogress" -> {val d=LocalDate.now();f(d.dayOfYear.toDouble()/d.lengthOfYear()*100)+"%"}
        "x_minuteshours" -> {val n=x.toLong();(n/60).toString()+" h "+(n%60)+" min"}
        "x_secondsclock" -> {val n=x.toLong();"%02d:%02d:%02d".format(Locale.US,n/3600,(n%3600)/60,n%60)}
        "x_businessdays" -> {val a=LocalDate.parse(p[0]);val b=LocalDate.parse(p[1]);val s=minOf(a,b);val e=maxOf(a,b);(0L..ChronoUnit.DAYS.between(s,e)).count{s.plusDays(it).dayOfWeek.value<6}.toString()+" días hábiles"}
        "x_binhex" -> BigInteger(raw.trim(),2).toString(16).uppercase()
        "x_hexbin" -> BigInteger(raw.trim().removePrefix("0x"),16).toString(2)
        "x_binoct" -> BigInteger(raw.trim(),2).toString(8)
        "x_octbin" -> BigInteger(raw.trim(),8).toString(2)
        "x_decternary" -> x.toLong().toString(3)
        "x_ternarydec" -> BigInteger(raw.trim(),3).toString()
        "x_decbase36" -> x.toLong().toString(36).uppercase()
        "x_base36dec" -> BigInteger(raw.trim(),36).toString()
        "x_byteskb" -> f(x/1024)+" KB · "+f(x/1048576)+" MB · "+f(x/1073741824)+" GB"
        "x_kbbytes" -> f(x*1024)+" bytes"
        "x_celsiusfahrenheit" -> f(x*9/5+32)+" °F"
        "x_fahrenheitcelsius" -> f((x-32)*5/9)+" °C"
        "x_celsiuskelvin" -> f(x+273.15)+" K"
        "x_kmmi" -> f(x*.621371)+" mi"
        "x_mkm" -> f(x*1.609344)+" km"
        "x_kgpounds" -> f(x*2.2046226218)+" lb"
        "x_poundskg" -> f(x*.45359237)+" kg"
        "x_litersgallons" -> f(x*.2641720524)+" gal US"
        "x_gallonsliters" -> f(x*3.785411784)+" L"
        "x_romanconvert" -> {var n=x.toInt();require(n in 1..3999);val v=listOf(1000 to "M",900 to "CM",500 to "D",400 to "CD",100 to "C",90 to "XC",50 to "L",40 to "XL",10 to "X",9 to "IX",5 to "V",4 to "IV",1 to "I");buildString{v.forEach{(a,b)->while(n>=a){append(b);n-=a}}}}
        "x_pxtodp" -> {require(y>0);f(x/y)+" dp"}
        "x_dptopx" -> f(x*y)+" px"
        "x_remtopx","x_emtopx" -> f(x*16)+" px"
        "x_pxtorem" -> f(x/16)+" rem"
        "x_aspectratio" -> {val a=x.toInt();val b=y.toInt();require(a>0&&b>0);val g=gcd(a.toLong(),b.toLong());(a/g).toString()+":"+(b/g)}
        "x_dpi" -> f(x/160)+" density"
        "x_lineheight" -> f(x*y)+" px"
        "x_fontscale" -> f(x*y)+" px"
        "x_gridcolumns" -> {require(y>0);floor(x/y).toInt().coerceAtLeast(1).toString()+" columnas"}
        "x_spacing" -> f(x*4)+" dp"
        "x_cssclamp" -> "clamp("+f(x)+"px, "+f(y)+"vw, "+f(z)+"px)"
        "x_mediaquery" -> "@media (min-width: "+f(x)+"px) {\n  /* estilos */\n}"
        "x_opacitycss" -> "rgba("+x.toInt()+", "+y.toInt()+", "+z.toInt()+", "+(ns.getOrElse(3){1.0}.coerceIn(0.0,1.0))+")"
        "x_shadowcss" -> "0 "+f(x)+"px "+f(y)+"px rgba(0,0,0,"+f((z/100).coerceIn(0.0,1.0))+");"
        "x_radiuscss" -> "border-radius: "+f(x)+"px;"
        "x_flexstarter" -> "display: flex;\nflex-direction: row;\njustify-content: center;\nalign-items: center;\ngap: 12px;"
        else -> {
            when {
                id.contains("date") -> "Formato de fecha esperado: AAAA-MM-DD. Usa valores separados por comas cuando la herramienta lo indique."
                id.contains("color") || id.contains("hex") || id.contains("rgb") -> "Formato de color esperado: #RRGGBB o tres canales RGB separados por comas."
                id.contains("json") -> "Introduce un objeto o arreglo JSON válido."
                id.contains("css") || id.contains("mediaquery") -> "Introduce CSS o valores numéricos separados por comas."
                id.contains("text") || id.contains("words") -> raw
                else -> "Entrada recibida: "+raw+"\nUsa los valores indicados en el nombre de la herramienta, separados por comas."
            }
        }
    }
}

private val MORSE = mapOf(
    'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".", 'F' to "..-.", 'G' to "--.", 'H' to "....",
    'I' to "..", 'J' to ".---", 'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---", 'P' to ".--.",
    'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-", 'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-",
    'Y' to "-.--", 'Z' to "--..", '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-",
    '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----."
)
