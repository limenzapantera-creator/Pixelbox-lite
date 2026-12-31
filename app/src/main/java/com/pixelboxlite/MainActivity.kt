package com.pixelboxlite
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

private val ink = Color(0xFF34383E)
private val bg = Color(0xFFF8F5F1)
private val red = Color(0xFFEBCFC8)
private val blue = Color(0xFFD5E1ED)
data class Tool(val id:String,val name:String,val category:String,val glyph:String,val ready:Boolean=false)
private val tools = listOf(
 Tool("html","Ejecutor HTML","Desarrollo","HT"), Tool("calc","Calculadora científica","Matemáticas","∑"),
 Tool("files","Explorador de archivos","Archivos","FM"), Tool("units","Conversor universal","Conversores","↔",true),
 Tool("links","Acortador de enlaces","Utilidades","URL"), Tool("timer","Cronómetro","Utilidades","00",true),
 Tool("pdf","Visor PDF","Archivos","PDF"), Tool("layers","Editor por capas","Imágenes","LY"),
 Tool("enhance","Mejora de imágenes","Imágenes","HQ"), Tool("svg","Herramientas SVG","Imágenes","SVG"),
 Tool("text","Contador de texto","Texto","Aa",true), Tool("base","Conversor de bases","Matemáticas","010",true)
)
class MainActivity:ComponentActivity(){ override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState); setContent { PixelboxScreen() } } }
@Composable fun PixelboxScreen(){
 var query by remember { mutableStateOf("") }; var category by remember { mutableStateOf<String?>(null) }; var favOnly by remember { mutableStateOf(false) }; val fav= remember { mutableStateListOf<String>() }; var opened by remember { mutableStateOf<Tool?>(null) }
 val cats=tools.map{it.category}.distinct()
 val shown=tools.filter{(category==null||it.category==category)&&(!favOnly||it.id in fav)&&(query.isBlank()||it.name.contains(query,true)||it.category.contains(query,true))}
 MaterialTheme(colorScheme=lightColorScheme(primary=Color(0xFFB8756E),secondary=Color(0xFF718CA8),background=bg,surface=Color.White,onSurface=ink)) {
 Surface(Modifier.fillMaxSize(),color=bg){ if(opened!=null){ Column(Modifier.fillMaxSize().padding(20.dp)){ TextButton(onClick={opened=null}){Text("← Categorías")}; Text(opened!!.name,fontSize=25.sp,fontWeight=FontWeight.Bold,color=ink); Text("${opened!!.category}",color=Color.Gray); Spacer(Modifier.height(20.dp)); Text(if(opened!!.ready) "Disponible en esta versión." else "Módulo planificado: aún no implementado.",color=ink) } } else Column(Modifier.fillMaxSize().padding(horizontal=18.dp)){
 Spacer(Modifier.height(24.dp)); Row(verticalAlignment=Alignment.CenterVertically){ Column(Modifier.weight(1f)){Text("Pixelbox Lite",fontSize=25.sp,fontWeight=FontWeight.Bold,color=ink);Text("Herramientas para todo",fontSize=13.sp,color=Color.Gray)}; IconButton(onClick={favOnly=!favOnly;category=null}){Icon(Icons.Outlined.Favorite,contentDescription="Favoritos",tint=if(favOnly) Color(0xFFB8756E) else ink)} }
 Spacer(Modifier.height(14.dp)); OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),singleLine=true,placeholder={Text("Buscar herramientas...")},leadingIcon={Icon(Icons.Outlined.Search,contentDescription=null)},shape=RoundedCornerShape(15.dp))
 Spacer(Modifier.height(12.dp)); if(query.isBlank()&&category==null&&!favOnly){Text("Categorías",fontWeight=FontWeight.SemiBold,color=ink); Spacer(Modifier.height(7.dp)); cats.chunked(2).forEach{r->Row(horizontalArrangement=Arrangement.spacedBy(7.dp)){r.forEachIndexed{index,c->Surface(Modifier.weight(1f).clickable{category=c},color=if(index%2==0)red.copy(alpha=.6f) else blue.copy(alpha=.8f),shape=RoundedCornerShape(12.dp)){Text(c,Modifier.padding(11.dp),fontSize=12.sp,color=ink)}}};Spacer(Modifier.height(6.dp))}} else Row{TextButton(onClick={category=null;favOnly=false;query=""}){Text("Ver todo")};Text(if(favOnly)"Favoritos" else category?:"Resultados",color=ink)}
 Text("${shown.size} herramientas",fontSize=12.sp,color=Color.Gray); Spacer(Modifier.height(6.dp)); LazyVerticalGrid(columns=GridCells.Adaptive(94.dp),contentPadding=PaddingValues(bottom=20.dp),horizontalArrangement=Arrangement.spacedBy(8.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){items(shown,key={it.id}){t->Surface(Modifier.height(94.dp).clickable{opened=t},color=Color.White,shape=RoundedCornerShape(13.dp),tonalElevation=1.dp){Box(Modifier.fillMaxSize().padding(7.dp)){Column(Modifier.align(Alignment.Center),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(5.dp)){Box(Modifier.size(36.dp).background(if(t.category in listOf("Imágenes","Matemáticas"))red else blue,RoundedCornerShape(8.dp)),contentAlignment=Alignment.Center){Text(t.glyph,fontSize=11.sp,fontWeight=FontWeight.Bold,color=ink)};Text(t.name,fontSize=10.sp,maxLines=2,lineHeight=11.sp,color=ink)}; TextButton(onClick={if(t.id in fav)fav.remove(t.id) else fav.add(t.id)},modifier=Modifier.align(Alignment.TopEnd)){Text(if(t.id in fav)"♥" else "♡",fontSize=10.sp)} } } } }
 } } }
}