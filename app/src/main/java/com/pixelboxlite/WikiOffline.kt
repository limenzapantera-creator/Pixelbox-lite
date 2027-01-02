package com.pixelboxlite
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class WikiArticle(val area:String,val title:String,val summary:String,val body:String,val example:String,val art:String)
private val wikiArticles = listOf(
WikiArticle("Matemáticas","Conjuntos numéricos","Los números se agrupan según sus propiedades.","Los naturales sirven para contar; los enteros incluyen cero y negativos. Los racionales pueden escribirse como fracción de enteros con denominador no nulo. Los irracionales tienen decimales infinitos no periódicos. Los reales reúnen racionales e irracionales; los complejos amplían los reales con i, donde i² = −1.","−3 es entero; 1/2 es racional; √2 es irracional; 4+2i es complejo.","line"),
WikiArticle("Matemáticas","Fracciones","Una fracción representa partes iguales de una unidad.","El numerador indica cuántas partes se toman y el denominador en cuántas se divide la unidad. Para sumar se busca denominador común; para multiplicar se multiplican numeradores y denominadores. Para dividir se multiplica por el inverso de la segunda fracción. Simplificar es dividir ambos términos por un factor común.","1/4 + 2/4 = 3/4; 1/2 × 2/3 = 1/3.","fraction"),
WikiArticle("Matemáticas","Porcentajes","Un porcentaje es una razón cuyo total de referencia es 100.","El símbolo % significa por cada cien. Para convertirlo a decimal se divide entre 100. Para hallar p por ciento de una cantidad se multiplica por p/100. Los aumentos y descuentos se calculan respecto del valor de referencia indicado.","15 % de 200 = 0,15 × 200 = 30.","percent"),
WikiArticle("Matemáticas","Razones y proporciones","Una razón compara dos cantidades mediante una división.","La razón a:b equivale a a/b. Dos razones forman una proporción si tienen el mismo cociente. En a/b=c/d se cumple ad=bc. Las proporciones aparecen en escalas, recetas, mapas, mezclas y conversiones.","Si 2 cuadernos cuestan 10, 6 al mismo precio cuestan 30.","ratio"),
WikiArticle("Matemáticas","Potencias y exponentes","Una potencia expresa una multiplicación repetida.","En aⁿ, a es la base y n el exponente. Al multiplicar potencias de igual base se suman exponentes; al dividir se restan. Una potencia de exponente cero vale 1 si la base no es cero. Los exponentes negativos representan inversos.","2⁴=16; 10⁻²=1/100.","power"),
WikiArticle("Matemáticas","Raíces y radicales","La raíz busca un número que elevado a cierta potencia produce otro.","La raíz cuadrada principal de un número no negativo es el valor no negativo cuyo cuadrado da ese número. La raíz cúbica admite radicandos negativos. Simplificar radicales consiste en extraer factores que sean potencias perfectas. No se separan sumas dentro de una raíz.","√49=7; ∛(−8)=−2.","root"),
WikiArticle("Matemáticas","Álgebra y variables","El álgebra representa cantidades y relaciones con símbolos.","Una variable representa un valor desconocido o cambiante. Una expresión combina números, variables y operaciones. Una ecuación afirma que dos expresiones son iguales. Para conservar la igualdad, cualquier operación aplicada a un lado debe aplicarse al otro.","Si x+5=12, restamos 5 a ambos lados: x=7.","equation"),
WikiArticle("Matemáticas","Ecuaciones lineales","Una ecuación lineal tiene la incógnita elevada a la primera potencia.","La forma ax+b=c se resuelve aislando x mediante operaciones inversas. Si a≠0, x=(c−b)/a. En problemas conviene definir la variable, escribir la ecuación y comprobar el resultado en el enunciado.","3x+4=19; entonces 3x=15 y x=5.","equation"),
WikiArticle("Matemáticas","Funciones","Una función asigna exactamente una salida a cada entrada de su dominio.","Se escribe y=f(x). El dominio reúne entradas permitidas y el rango las salidas obtenidas. Puede representarse mediante fórmula, tabla, gráfica o descripción. La gráfica permite estudiar crecimiento, decrecimiento, máximos, mínimos e intersecciones.","En f(x)=2x+1, la entrada 3 produce 7.","graph"),
WikiArticle("Matemáticas","Geometría plana","La geometría estudia formas, tamaños y posiciones.","El perímetro mide la longitud del contorno y el área la superficie interior. La suma de ángulos interiores de un triángulo es 180°. La circunferencia mide 2πr y el área del círculo es πr².","Un rectángulo de 5×3 tiene área 15 y perímetro 16.","triangle"),
WikiArticle("Matemáticas","Teorema de Pitágoras","En un triángulo rectángulo, los cuadrados de los catetos suman el cuadrado de la hipotenusa.","La hipotenusa está frente al ángulo recto y es el lado más largo. Si los catetos miden a y b y la hipotenusa c, entonces a²+b²=c². Sirve para calcular distancias y comprobar si un triángulo es rectángulo.","Con catetos 3 y 4, c=√(9+16)=5.","triangle"),
WikiArticle("Matemáticas","Trigonometría","Relaciona los ángulos de un triángulo con las longitudes de sus lados.","En un triángulo rectángulo, seno es opuesto/hipotenusa, coseno es adyacente/hipotenusa y tangente es opuesto/adyacente. Estas razones dependen del ángulo y se usan en medición, navegación, ondas y movimiento.","Si el cateto opuesto mide 3 y la hipotenusa 5, el seno vale 3/5.","triangle"),
WikiArticle("Matemáticas","Estadística descriptiva","La estadística resume datos para describir patrones y variabilidad.","La media es la suma dividida por la cantidad. La mediana es el valor central al ordenar. La moda es el valor más frecuente. El rango es máximo menos mínimo. La dispersión indica cuánto se separan los datos del centro.","En 2,3,3,8 la media es 4 y la mediana es 3.","chart"),
WikiArticle("Matemáticas","Probabilidad","La probabilidad cuantifica qué tan posible es un resultado.","En un modelo equiprobable, probabilidad = casos favorables/casos posibles. Su valor está entre 0 y 1. Un evento imposible vale 0 y uno seguro vale 1. La frecuencia relativa de muchas repeticiones puede aproximar la probabilidad.","En un dado equilibrado, obtener 6 tiene probabilidad 1/6.","dice"),
WikiArticle("Matemáticas","Introducción al cálculo","El cálculo estudia cambios y acumulaciones.","La derivada describe la tasa de cambio instantánea y la pendiente de la tangente. La integral permite calcular acumulaciones, como áreas bajo curvas en condiciones adecuadas. El teorema fundamental conecta ambas operaciones.","Si la posición es s(t)=t², la velocidad instantánea es 2t.","graph"),
WikiArticle("Biología","La célula","La célula es la unidad básica de los seres vivos.","Todos los organismos tienen una o más células. Las procariotas no poseen núcleo membranoso; las eucariotas sí. Ambas tienen membrana, citoplasma, material genético y ribosomas. Las células pueden especializarse y formar tejidos y órganos.","Las bacterias son procariotas; plantas y animales tienen células eucariotas.","cell"),
WikiArticle("Biología","Membrana plasmática","La membrana delimita la célula y regula el intercambio.","Está formada principalmente por una bicapa de fosfolípidos y proteínas. Es selectivamente permeable. La difusión ocurre a favor de un gradiente; el transporte activo puede mover sustancias contra él utilizando energía.","El oxígeno puede difundirse; ciertos iones necesitan proteínas transportadoras.","membrane"),
WikiArticle("Biología","Orgánulos celulares","Los orgánulos realizan tareas especializadas.","El núcleo guarda la mayor parte del ADN. Las mitocondrias participan en la obtención de ATP. Los ribosomas fabrican proteínas. El retículo y el aparato de Golgi ayudan a producir y distribuir moléculas. Los cloroplastos realizan fotosíntesis en plantas.","Las células musculares suelen tener muchas mitocondrias.","cell"),
WikiArticle("Biología","ADN y ARN","Los ácidos nucleicos almacenan y expresan información genética.","El ADN suele formar doble hélice con bases A,T,C,G. En ARN, U sustituye a T. La secuencia puede copiarse y utilizarse para producir ARN y proteínas. La replicación copia el ADN antes de la división celular.","En ADN, A se empareja con T y C con G.","dna"),
WikiArticle("Biología","Genes y cromosomas","Un gen es una región de ADN que contribuye a un producto funcional.","Los cromosomas son ADN asociado a proteínas. En organismos diploides suelen existir pares de cromosomas homólogos. Las variantes de un gen se llaman alelos. Muchos rasgos dependen de varios genes y del ambiente.","La mayoría de las células somáticas humanas tienen 46 cromosomas.","dna"),
WikiArticle("Biología","Mitosis","La mitosis produce dos núcleos con información genética equivalente.","Antes se duplica el ADN. Luego los cromosomas se condensan, se alinean, las cromátidas hermanas se separan y se forman dos núcleos. La citocinesis divide el citoplasma. Permite crecimiento y renovación en muchos organismos.","Una célula reparte una copia de cada cromosoma a cada núcleo hijo.","mitosis"),
WikiArticle("Biología","Meiosis","La meiosis reduce a la mitad el número de cromosomas.","Incluye dos divisiones después de una sola duplicación del ADN. En la primera se separan homólogos y puede ocurrir recombinación; en la segunda se separan cromátidas. El resultado habitual son cuatro células haploides distintas.","En humanos, los gametos tienen 23 cromosomas.","mitosis"),
WikiArticle("Biología","Fotosíntesis","Las plantas convierten energía luminosa en energía química.","En los cloroplastos, la luz impulsa reacciones que generan moléculas energéticas. El ciclo de Calvin utiliza CO₂ para formar compuestos orgánicos. El proceso global utiliza agua y dióxido de carbono y libera oxígeno. Influyen luz, temperatura, agua y CO₂.","6 CO₂ + 6 H₂O + luz → C₆H₁₂O₆ + 6 O₂.","photosynthesis"),
WikiArticle("Biología","Respiración celular","Las células extraen energía utilizable de moléculas orgánicas.","En respiración aeróbica, la glucosa se degrada mediante glucólisis, ciclo de Krebs y cadena de transporte de electrones. El oxígeno actúa como aceptor final. Parte de la energía se conserva en ATP. No es lo mismo que respirar con pulmones.","Glucosa + oxígeno → dióxido de carbono + agua + energía.","cell"),
WikiArticle("Biología","Evolución por selección natural","Las poblaciones cambian a lo largo de generaciones.","Existe variación heredable. Algunas variantes pueden favorecer la reproducción en un ambiente y volverse más frecuentes. La selección no tiene una meta ni produce organismos perfectos. También influyen mutación, deriva genética y flujo génico.","El camuflaje puede favorecer una variante de color en cierto ambiente.","evolution"),
WikiArticle("Biología","Ecosistemas","Un ecosistema incluye organismos y componentes físicos que interactúan.","Los factores bióticos son seres vivos; los abióticos incluyen luz, agua, temperatura y suelo. La energía fluye entre niveles tróficos y la materia se recicla. Las redes tróficas representan múltiples relaciones alimentarias.","Un bosque incluye árboles, hongos, animales, microbios, agua y clima.","food"),
WikiArticle("Biología","Cadenas alimentarias","Representan rutas de transferencia de materia y energía.","Los productores fabrican materia orgánica. Los consumidores obtienen energía alimentándose de otros organismos. Los descomponedores transforman restos y devuelven nutrientes. En cada transferencia parte de la energía se disipa como calor.","Hierba → saltamontes → rana → serpiente.","food"),
WikiArticle("Biología","Bacterias","Las bacterias son organismos unicelulares procariotas.","No tienen núcleo membranoso. Su ADN está en el citoplasma y pueden presentar pared celular, ribosomas y flagelos. Muchas son beneficiosas en ecosistemas y alimentos; otras causan enfermedades. Los antibióticos actúan contra bacterias sensibles y su uso inadecuado favorece resistencia.","Bacterias del suelo participan en ciclos de nutrientes.","bacteria"),
WikiArticle("Biología","Hongos","Los hongos absorben nutrientes y forman un reino diverso.","Pueden ser unicelulares, como levaduras, o multicelulares, como mohos y setas. Sus paredes contienen quitina. Muchos descomponen materia orgánica; otros forman asociaciones con raíces. Algunas especies son patógenas o producen toxinas.","Las micorrizas son asociaciones entre hongos y raíces.","fungi"),
WikiArticle("Biología","Adaptaciones vegetales","Las plantas presentan estructuras que ayudan a vivir en ambientes distintos.","Las raíces absorben agua y minerales. Los tallos sostienen y transportan sustancias por xilema y floema. Las hojas captan luz e intercambian gases mediante estomas. Las adaptaciones dependen del ambiente y de la historia evolutiva.","Los cactus almacenan agua en tallos y reducen pérdidas mediante hojas transformadas.","plant"),
WikiArticle("Agricultura","El suelo como sistema vivo","El suelo sostiene cultivos y alberga organismos que transforman nutrientes.","Combina minerales, materia orgánica, agua, aire y organismos. Su estructura influye en infiltración, aireación y raíces. La productividad no depende solo de fertilizantes: también requiere estructura estable, actividad biológica y manejo que reduzca erosión.","La cobertura vegetal protege la superficie del impacto de la lluvia.","soil"),
WikiArticle("Agricultura","Textura del suelo","La textura depende de arena, limo y arcilla.","La arena tiene partículas grandes y drena rápido. El limo tiene tamaño intermedio. La arcilla posee partículas finas y puede retener mucha agua y nutrientes, aunque algunos suelos arcillosos drenan lentamente. La textura influye en riego y laboreo.","Un suelo franco combina proporciones equilibradas de partículas.","soil"),
WikiArticle("Agricultura","pH del suelo","El pH indica acidez o alcalinidad.","La escala es logarítmica. El pH afecta disponibilidad de nutrientes y actividad microbiana. Un valor inadecuado puede limitar el crecimiento aunque existan nutrientes. Antes de corregirlo conviene medirlo y considerar cultivo y tipo de suelo.","La disponibilidad de ciertos nutrientes cambia mucho en suelos muy ácidos o alcalinos.","ph"),
WikiArticle("Agricultura","Materia orgánica","Mejora propiedades físicas, químicas y biológicas del suelo.","Procede de restos vegetales, animales y organismos en descomposición. Ayuda a formar agregados, retener agua y nutrientes y alimentar microorganismos. Su contenido cambia lentamente y depende de aportes, clima, suelo y manejo.","Mantener residuos vegetales puede ayudar a conservarla.","soil"),
WikiArticle("Agricultura","Nutrientes esenciales","Las plantas necesitan elementos para completar su ciclo.","Carbono, hidrógeno y oxígeno proceden principalmente del aire y agua. Nitrógeno, fósforo y potasio son macronutrientes minerales importantes; también se requieren calcio, magnesio, azufre y micronutrientes. Tanto deficiencias como excesos perjudican.","El nitrógeno participa en aminoácidos y clorofila; el fósforo en ATP y ADN.","plant"),
WikiArticle("Agricultura","Compostaje","El compostaje transforma residuos orgánicos en una enmienda estable.","Microorganismos descomponen restos en presencia de oxígeno. Se requiere humedad adecuada, aireación y mezcla equilibrada de materiales con carbono y nitrógeno. El compost maduro suele tener olor terroso y aspecto homogéneo.","Hojas secas aportan carbono y restos verdes suelen aportar más nitrógeno.","compost"),
WikiArticle("Agricultura","Germinación","La germinación comienza cuando una semilla viable encuentra condiciones favorables.","La semilla absorbe agua, activa su metabolismo y moviliza reservas. La raíz embrionaria suele emerger primero. Agua, oxígeno y temperatura adecuada son esenciales; algunas especies también necesitan luz o condiciones específicas para salir de dormancia.","El encharcamiento puede reducir el oxígeno disponible para la semilla.","seed"),
WikiArticle("Agricultura","Rotación de cultivos","La rotación alterna especies en una parcela entre temporadas.","Cambiar familias botánicas y tipos de cultivo puede interrumpir ciclos de plagas, diversificar raíces y residuos y distribuir demanda de nutrientes. La planificación depende de clima, suelo, mercado y calendario local. Repetir una especie continuamente puede aumentar problemas.","Alternar una gramínea con una leguminosa diversifica el sistema.","rotation"),
WikiArticle("Agricultura","Cultivos de cobertura","Protegen el suelo entre cultivos comerciales.","Se siembran para cubrir el terreno, no necesariamente para cosechar. Reducen impacto de lluvia, ayudan con malezas, aportan raíces y pueden mejorar materia orgánica. Algunas leguminosas fijan nitrógeno con bacterias. Especie y momento de terminación deben adaptarse.","Una cobertura de gramínea puede producir biomasa y proteger la superficie.","cover"),
WikiArticle("Agricultura","Riego eficiente","El riego aporta agua cuando la lluvia no cubre las necesidades.","La cantidad y frecuencia dependen de cultivo, etapa, suelo, clima y raíces. El goteo aplica agua cerca de la zona radicular y puede reducir pérdidas si está bien diseñado. Regar en exceso provoca falta de oxígeno, lavado de nutrientes y enfermedades.","Comprobar humedad del suelo evita regar por calendario sin necesidad.","irrigation"),
WikiArticle("Agricultura","Drenaje agrícola","El drenaje evacua el exceso de agua del suelo.","El encharcamiento desplaza el aire de los poros y reduce oxígeno para las raíces. El drenaje superficial conduce agua fuera de zonas bajas; el subsuperficial usa estructuras enterradas cuando corresponde. Se deben considerar pendiente, suelo y efectos aguas abajo.","Canales mantenidos pueden evitar acumulaciones, pero deben prevenir erosión.","drainage"),
WikiArticle("Agricultura","Erosión del suelo","La erosión desplaza partículas por agua o viento.","La pérdida de la capa superficial reduce materia orgánica y fertilidad y puede sedimentar cursos de agua. Cobertura vegetal, curvas de nivel y franjas de protección ayudan a reducir el riesgo. Influyen lluvia, pendiente y estructura del suelo.","Los residuos vegetales amortiguan el impacto de la lluvia.","soil"),
WikiArticle("Agricultura","Manejo integrado de plagas","Combina prevención, seguimiento y controles compatibles.","Primero se identifica el organismo y se monitorea. Se consideran prácticas culturales, variedades resistentes, control biológico y métodos físicos. Las intervenciones se deciden según riesgo y umbrales apropiados. El objetivo es reducir daños e impactos sobre personas y ambiente.","Rotar cultivos y conservar enemigos naturales puede formar parte de la estrategia.","ipm"),
WikiArticle("Agricultura","Polinización","La polinización permite la fecundación en muchas plantas con flores.","El polen debe llegar al estigma de una flor compatible. El transporte puede ocurrir por viento, agua o animales, incluidos insectos. Una polinización suficiente mejora la formación de semillas y frutos. Hábitats diversos ayudan a sostener polinizadores.","Abejas y otros insectos pueden transportar polen entre flores.","pollination"),
WikiArticle("Agricultura","Cosecha y poscosecha","La calidad depende también de cómo se cosecha y almacena.","El momento de cosecha depende de madurez y destino. Golpes, cortes, temperatura y humedad inadecuadas aceleran pérdidas. Limpieza, clasificación, ventilación y almacenamiento apropiado reducen deterioro. Cada especie requiere condiciones específicas.","Manipular frutas y hortalizas con cuidado reduce daños y pudriciones.","harvest")
)

@Composable
internal fun WikiOfflineScreen(onBack:()->Unit) {
 var section by remember { mutableStateOf("Todas") }
 var search by remember { mutableStateOf("") }
 var selected by remember { mutableStateOf<WikiArticle?>(null) }
 val sections=listOf("Todas","Matemáticas","Biología","Agricultura")
 val filtered=wikiArticles.filter { (section=="Todas" || it.area==section) && (search.isBlank() || it.title.contains(search,true) || it.summary.contains(search,true) || it.body.contains(search,true)) }
 Column(Modifier.fillMaxSize().background(Page).padding(16.dp)) {
  TextButton(onClick={if(selected!=null) selected=null else onBack()}) { Text(if(selected!=null) "← Wiki offline" else "← Categorías") }
  if(selected==null) {
   Text("Wiki offline",fontSize=26.sp,fontWeight=FontWeight.Bold,color=Ink)
   Text("Biblioteca local · Matemáticas, biología y agricultura",fontSize=12.sp,color=Color.Gray)
   Spacer(Modifier.height(12.dp))
   OutlinedTextField(value=search,onValueChange={search=it},modifier=Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Buscar un tema...")},shape=RoundedCornerShape(14.dp))
   Spacer(Modifier.height(9.dp))
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(5.dp)) {
    sections.forEach { s -> Surface(Modifier.weight(1f).clickable{section=s},color=if(section==s) SoftRed else Color.White,shape=RoundedCornerShape(10.dp)) {
     Text(s,Modifier.padding(vertical=9.dp,horizontal=2.dp),fontSize=9.sp,textAlign=TextAlign.Center,color=Ink)
    } }
   }
   Spacer(Modifier.height(8.dp))
   Text(filtered.size.toString()+" artículos disponibles sin conexión",fontSize=11.sp,color=Color.Gray)
   Text("Referencias de consulta: OpenStax (biología, licencia CC BY 4.0), Khan Academy (temario matemático) y FAO (suelos, cultivos y manejo integrado). Los textos y esquemas de esta biblioteca fueron redactados o dibujados para Pixelbox Lite.",fontSize=10.sp,color=Color.Gray,lineHeight=14.sp)
   Spacer(Modifier.height(8.dp))
   LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp),contentPadding=PaddingValues(bottom=20.dp)) {
    items(filtered) { a -> Surface(Modifier.fillMaxWidth().clickable{selected=a},color=Color.White,shape=RoundedCornerShape(14.dp),tonalElevation=1.dp) {
     Column(Modifier.padding(13.dp)) {
      Text(a.area.uppercase(),fontSize=9.sp,color=Color(0xFF9B6B65),fontWeight=FontWeight.Bold)
      Text(a.title,fontSize=15.sp,color=Ink,fontWeight=FontWeight.SemiBold)
      Text(a.summary,fontSize=11.sp,color=Color.DarkGray,lineHeight=15.sp)
     }
    } }
   }
  } else {
   val a=selected!!
   Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
    Text(a.area.uppercase(),fontSize=10.sp,color=Color(0xFF9B6B65),fontWeight=FontWeight.Bold)
    Text(a.title,fontSize=25.sp,lineHeight=29.sp,color=Ink,fontWeight=FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    WikiDiagram(a.art)
    Spacer(Modifier.height(14.dp))
    Text(a.summary,fontSize=15.sp,color=Ink,fontWeight=FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp))
    Text(a.body,fontSize=14.sp,color=Ink,lineHeight=21.sp)
    Spacer(Modifier.height(14.dp))
    Surface(color=SoftBlue.copy(alpha=.55f),shape=RoundedCornerShape(12.dp)) {
     Column(Modifier.padding(13.dp)) { Text("Ejemplo",fontWeight=FontWeight.Bold,color=Ink,fontSize=13.sp); Text(a.example,color=Ink,fontSize=13.sp,lineHeight=19.sp) }
    }
    Spacer(Modifier.height(18.dp))
    Text("Texto educativo original de Pixelbox Lite. Fuentes de referencia: OpenStax, Khan Academy y FAO.",fontSize=10.sp,color=Color.Gray)
    Spacer(Modifier.height(24.dp))
   }
  }
 }
}

@Composable
private fun WikiDiagram(kind:String) {
 val blue=Color(0xFF7897B5); val red=Color(0xFFC98278); val green=Color(0xFF7D9C82); val dark=Color(0xFF4A535D)
 Canvas(Modifier.fillMaxWidth().height(165.dp).background(Color.White,RoundedCornerShape(16.dp)).padding(12.dp)) {
  val w=size.width; val h=size.height
  fun line(a:Offset,b:Offset,c:Color=dark,t:Float=4f)=drawLine(c,a,b,t,cap=androidx.compose.ui.graphics.StrokeCap.Round)
  when(kind) {
   "triangle" -> { val a=Offset(w*.2f,h*.8f);val b=Offset(w*.8f,h*.8f);val c=Offset(w*.2f,h*.15f);line(a,b,blue,6f);line(a,c,green,6f);line(c,b,red,6f) }
   "cell","plant" -> { drawOval(blue.copy(alpha=.18f),Offset(w*.12f,h*.12f),Size(w*.76f,h*.76f));drawOval(blue,Offset(w*.12f,h*.12f),Size(w*.76f,h*.76f),style=androidx.compose.ui.graphics.drawscope.Stroke(4f));drawCircle(red,h*.14f,Offset(w*.48f,h*.48f));drawCircle(green,h*.055f,Offset(w*.29f,h*.34f));drawCircle(green,h*.06f,Offset(w*.7f,h*.63f)) }
   "dna" -> { val p=Path();val q=Path();for(i in 0..40){val y=h*.1f+h*.8f*i/40f;val x=w*.5f+kotlin.math.sin(i*.22f)*w*.23f;val z=w*.5f-kotlin.math.sin(i*.22f)*w*.23f;if(i==0){p.moveTo(x,y);q.moveTo(z,y)}else{p.lineTo(x,y);q.lineTo(z,y)}};drawPath(p,blue,style=androidx.compose.ui.graphics.drawscope.Stroke(5f));drawPath(q,red,style=androidx.compose.ui.graphics.drawscope.Stroke(5f));for(i in 0..8){val y=h*.15f+h*.7f*i/8f;val x=w*.5f+kotlin.math.sin(i*1.1f)*w*.23f;line(Offset(x,y),Offset(w-x,y),green,2f)} }
   "photosynthesis" -> {drawCircle(Color(0xFFE6B85C),18f,Offset(w*.2f,h*.25f));drawOval(green,Offset(w*.42f,h*.36f),Size(w*.25f,h*.38f));line(Offset(w*.54f,h*.7f),Offset(w*.54f,h*.9f));line(Offset(w*.55f,h*.5f),Offset(w*.83f,h*.25f),blue,3f);line(Offset(w*.48f,h*.6f),Offset(w*.18f,h*.78f),blue,3f)}
   "soil","compost","cover","rotation","drainage","irrigation","ipm","pollination","harvest","ph","seed" -> {drawRect(Color(0xFFE7D3B1),Offset(w*.08f,h*.5f),Size(w*.84f,h*.38f));drawRect(Color(0xFF9B7658),Offset(w*.08f,h*.73f),Size(w*.84f,h*.15f));for(i in 0..7)drawCircle(green,5f,Offset(w*(.13f+i*.1f),h*(.58f+(i%2)*.1f)));if(kind=="seed"||kind=="pollination")line(Offset(w*.5f,h*.58f),Offset(w*.5f,h*.2f),green,4f)}
   else -> {line(Offset(w*.12f,h*.82f),Offset(w*.88f,h*.82f));line(Offset(w*.12f,h*.82f),Offset(w*.12f,h*.15f));val p=Path().apply{moveTo(w*.15f,h*.72f);cubicTo(w*.35f,h*.7f,w*.48f,h*.2f,w*.86f,h*.22f)};drawPath(p,red,style=androidx.compose.ui.graphics.drawscope.Stroke(5f));for(i in 0..4)drawCircle(blue,5f,Offset(w*(.2f+i*.14f),h*(.7f-i*.1f)))}
  }
 }
}
