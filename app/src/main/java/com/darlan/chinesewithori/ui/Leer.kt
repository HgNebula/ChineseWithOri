package com.darlan.chinesewithori.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Lectura
import com.darlan.chinesewithori.datos.Obra
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.datos.nombreNivel
import kotlin.math.sin

// Pestaña Leer: novelas (series de historias), artículos (colecciones por tema) y cursos (textos que acompañan las lecciones).

/** Color de cada uno de los seis niveles. */
fun colorNivel(n: Int): Color = when (n.coerceIn(1, 6)) {
    1 -> Color(0xFF3E8E5A); 2 -> Color(0xFF2E7D8C); 3 -> Color(0xFF3D64A8)
    4 -> Color(0xFF7A4BA0); 5 -> Color(0xFFD9822B); else -> Vino
}

fun nombreSeccion(seccion: String) = when (seccion) { "novela" -> "Novelas"; "articulo" -> "Artículos"; else -> "Cursos" }
private fun etiquetaObra(o: Obra) = when (o.seccion) { "novela" -> "Serie"; "articulo" -> "Colección"; else -> "Curso" }
private fun iconoSeccion(seccion: String): ImageVector = when (seccion) {
    "novela" -> Icons.AutoMirrored.Filled.MenuBook; "articulo" -> Icons.Filled.Article; else -> Icons.Filled.School
}

/** Punto de color y nombre del nivel. */
@Composable
fun Nivel(n: Int, tamano: TextUnit = 13.sp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        SelloNivel(n)
        Text("  ${nombreNivel(n)}", fontSize = tamano, color = colorNivel(n), fontWeight = FontWeight.SemiBold)
    }
}

private val NUMEROS = listOf("一", "二", "三", "四", "五", "六")

/** Nivel como sello cuadrado con su número chino (一 a 六). */
@Composable
fun SelloNivel(n: Int, tamano: Dp = 18.dp) {
    Box(Modifier.size(tamano).clip(RoundedCornerShape(3.dp)).background(colorNivel(n)), contentAlignment = Alignment.Center) {
        Text(NUMEROS[(n - 1).coerceIn(0, 5)], color = Color.White, fontSize = (tamano.value * 0.62f).sp, fontWeight = FontWeight.Bold, lineHeight = (tamano.value * 0.62f).sp)
    }
}

/** Sello rojo de tinta con dos caracteres en columna, como los que se estampan en las pinturas chinas. */
@Composable
fun SelloTinta(texto: String, color: Color = Color(0xFFB0302A)) {
    Box(Modifier.size(width = 50.dp, height = 78.dp).clip(RoundedCornerShape(6.dp)).background(color).padding(4.dp)
        .border(1.5.dp, Color.White.copy(alpha = 0.75f), RoundedCornerShape(4.dp)), contentAlignment = Alignment.Center) {
        Text(texto.toList().joinToString("\n"), color = Color.White, fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** Cinta de marcapáginas (para la tarjeta de «Donde lo dejaste»). */
@Composable
private fun Cinta(modifier: Modifier) {
    Canvas(modifier.size(width = 20.dp, height = 36.dp)) {
        val p = Path(); p.moveTo(0f, 0f); p.lineTo(size.width, 0f); p.lineTo(size.width, size.height)
        p.lineTo(size.width / 2, size.height * 0.74f); p.lineTo(0f, size.height); p.close()
        drawPath(p, Vino)
    }
}

/** Tonos de portada: cada obra toma uno fijo según su id. */
private val TonosPortada = listOf(
    TonoBanner(Color(0xFF5E1627), Color(0xFFEFE4D3)), TonoBanner(Color(0xFF1E4A43), Color(0xFFE6EBE2)),
    TonoBanner(Color(0xFF1F3A5F), Color(0xFFE4E8EF)), TonoBanner(Color(0xFF6B4423), Color(0xFFF1E6D6)),
    TonoBanner(Color(0xFF4A2E5C), Color(0xFFEDE5F0)), TonoBanner(Color(0xFF37474F), Color(0xFFE7EBEC)),
)
/** Tono de una obra: según su lugar en la lista de obras, así obras vecinas nunca repiten color. */
fun tonoDe(contenido: Contenido, id: String): TonoBanner {
    val i = contenido.obras.indexOfFirst { it.id == id }
    return TonosPortada[Math.floorMod(if (i >= 0) i else id.hashCode(), TonosPortada.size)]
}

/**
 * Portada dibujada (sin imágenes): degradado del tono de la obra, montañas a la tinta abajo, un sol dorado y el primer
 * carácter del título en grande. Así cada obra se reconoce de un vistazo.
 */
@Composable
fun Portada(titulo: String, tono: TonoBanner, modifier: Modifier = Modifier, letra: TextUnit = 54.sp, esquina: Dp = 16.dp) {
    val caracter = titulo.firstOrNull { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN }?.toString() ?: titulo.take(1)
    Box(modifier.clip(RoundedCornerShape(esquina)).background(Brush.verticalGradient(0f to tono.base, 1f to tono.base.copy(alpha = 0.78f)))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            drawCircle(Color(0x66E2C27A), radius = w * 0.13f, center = Offset(w * 0.76f, h * 0.22f))
            fun cordillera(base: Float, alto: Float, fase: Float, color: Color) {
                val p = Path(); p.moveTo(0f, h); var x = 0f
                while (x <= 1.0001f) {
                    val y = 0.55f + 0.30f * sin(x * 7f + fase) + 0.15f * sin(x * 17f + fase * 2f)
                    p.lineTo(w * x, h * (base - alto * y)); x += 0.01f
                }
                p.lineTo(w, h); p.close()
                drawPath(p, color)
            }
            cordillera(0.86f, 0.22f, 1f, tono.papel.copy(alpha = 0.22f))
            cordillera(0.95f, 0.18f, 3f, Color(0x99C29A45))
            cordillera(1.04f, 0.16f, 5f, Color(0xDD1A1416))
        }
        Text(caracter, Modifier.align(Alignment.Center).padding(bottom = 12.dp), color = Color(0xFFF3DFA8), fontSize = letra, fontWeight = FontWeight.Bold)
    }
}

/** Tarjeta de capítulo para los carruseles: portada, nivel y títulos. */
@Composable
private fun TarjetaCapitulo(contenido: Contenido, l: Lectura, obra: Obra?, leida: Boolean, ancho: Dp = 150.dp, abrir: () -> Unit) {
    Column(Modifier.width(ancho).clickable(onClick = abrir)) {
        Box {
            Portada(l.titulo, tonoDe(contenido, obra?.id ?: l.id), Modifier.fillMaxWidth().aspectRatio(1.25f), letra = 44.sp)
            if (leida) Icon(Icons.Filled.CheckCircle, contentDescription = "Leída", Modifier.align(Alignment.TopStart).padding(6.dp).size(22.dp)
                .clip(CircleShape).background(Color.White), tint = Verde)
        }
        Spacer(Modifier.height(6.dp))
        Nivel(l.nivel6, 12.sp)
        Text(l.titulo, fontSize = 17.sp, color = Tinta, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(l.tituloEs, fontSize = 13.sp, color = TextoSuave, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 16.sp)
    }
}

/** Tarjeta de obra para los carruseles: portada, nivel, títulos y avance. */
@Composable
private fun TarjetaObra(o: Obra, contenido: Contenido, progreso: Progreso, abrir: () -> Unit) {
    val caps = contenido.capitulosDe(o)
    val leidos = caps.count { progreso.leida(it.id) }
    Column(Modifier.width(160.dp).clickable(onClick = abrir)) {
        Portada(o.titulo, tonoDe(contenido, o.id), Modifier.fillMaxWidth().aspectRatio(0.8f))
        Spacer(Modifier.height(6.dp))
        Nivel(o.nivel6, 12.sp)
        Text(o.tituloEs, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Tinta, maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 18.sp)
        Text("$leidos/${caps.size} capítulos", fontSize = 12.sp, color = TextoSuave)
    }
}

@Composable
private fun TituloCarrusel(texto: String, verTodo: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(texto, Modifier.weight(1f), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Tinta, fontFamily = Playfair)
        if (verTodo != null) TextButton(onClick = verTodo) { Text("Ver todo", color = Vino) }
    }
}

/** Busca en títulos (chino y español), descripciones y en el texto de las lecturas. */
fun busca(contenido: Contenido, texto: String): List<Lectura> {
    val q = texto.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    return contenido.lecturas.lecturas.filter { l ->
        q in l.titulo.lowercase() || q in l.tituloEs.lowercase() || q in l.descripcion.lowercase() ||
            l.frases.any { f -> q in f.texto || q in f.es.lowercase() }
    }.sortedBy { it.nivel6 }
}

/** Primera lectura sin leer (en el orden de la obra) o null si ya se leyó todo. */
private fun siguienteDe(o: Obra, contenido: Contenido, progreso: Progreso) = contenido.capitulosDe(o).firstOrNull { !progreso.leida(it.id) }

/** Inicio de la pestaña Leer. */
@Composable
fun LeerPantalla(
    contenido: Contenido, progreso: Progreso, ultima: String?, volverTexto: String, volver: () -> Unit,
    abrirSeccion: (String) -> Unit, abrirObra: (String) -> Unit, abrirLectura: (String) -> Unit,
) {
    progreso.cambios.intValue
    var buscar by rememberSaveable { mutableStateOf("") }
    val todas = contenido.lecturas.lecturas
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Encabezado(volverTexto, volver)
            Text("¿Qué leemos hoy?", fontSize = 30.sp, fontFamily = Playfair, fontStyle = FontStyle.Italic, fontWeight = FontWeight.SemiBold, color = Vino)
            Text("${todas.count { progreso.leida(it.id) }} de ${todas.size} lecturas leídas · ${progreso.caracteresLeidos()} caracteres leídos",
                fontSize = 14.sp, color = TextoSuave)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(buscar, { buscar = it }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(16.dp),
                placeholder = { Text("Buscar títulos, palabras o caracteres") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = Vino) },
                trailingIcon = { if (buscar.isNotEmpty()) IconButton(onClick = { buscar = "" }) { Icon(Icons.Filled.Clear, contentDescription = "Borrar") } },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Vino, unfocusedBorderColor = Linea, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White))
        }
        if (buscar.isNotBlank()) {
            val hallados = busca(contenido, buscar)
            item { Text(if (hallados.isEmpty()) "No hay lecturas con «${buscar.trim()}»." else "${hallados.size} lecturas", color = TextoSuave) }
            items(hallados, key = { it.id }) { l -> FilaCapitulo(contenido, l, contenido.obraDe(l), progreso, mostrarObra = true) { abrirLectura(l.id) } }
            return@LazyColumn
        }
        item {
            // las tres secciones como sellos en una tira de papel, separadas por filetes dorados
            TarjetaBlanca {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).padding(vertical = 14.dp)) {
                    listOf("novela" to "小说", "articulo" to "文章", "curso" to "课程").forEachIndexed { i, (s, sello) ->
                        if (i > 0) Box(Modifier.width(1.dp).fillMaxHeight().background(Linea))
                        val n = contenido.obras.count { it.seccion == s }
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { abrirSeccion(s) }.padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            SelloTinta(sello)
                            Spacer(Modifier.height(8.dp))
                            Text(nombreSeccion(s), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Tinta, fontFamily = Playfair)
                            Text(if (n == 1) "1 obra" else "$n obras", fontSize = 12.sp, color = TextoSuave)
                        }
                    }
                }
            }
        }
        // seguir leyendo: la última abierta si no se terminó; si no, la siguiente sin leer de su obra o la más fácil sin leer
        val ultimaL = ultima?.let { contenido.lectura(it) }
        val seguir = when {
            ultimaL != null && !progreso.leida(ultimaL.id) -> ultimaL
            ultimaL != null -> contenido.obraDe(ultimaL)?.let { siguienteDe(it, contenido, progreso) }
            else -> null
        } ?: todas.filter { !progreso.leida(it.id) }.minByOrNull { it.nivel6 * 100 + it.nivel }
        if (seguir != null) item {
            val obra = contenido.obraDe(seguir)
            TituloCarrusel(if (ultimaL != null) "Donde lo dejaste" else "Empieza por aquí")
            Box { TarjetaBlanca(alTocar = { abrirLectura(seguir.id) }) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Portada(seguir.titulo, tonoDe(contenido, obra?.id ?: seguir.id), Modifier.size(96.dp), letra = 40.sp)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Nivel(seguir.nivel6)
                        Text(seguir.titulo, fontSize = 22.sp, color = Tinta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(seguir.tituloEs, fontSize = 14.sp, color = TextoSuave, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (obra != null) Text("${obra.tituloEs} · Capítulo ${obra.capitulos.indexOf(seguir.id) + 1}", fontSize = 13.sp, color = Oro,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (obra != null) BotonContorno("Ver obra", Modifier.weight(1f)) { abrirObra(obra.id) }
                            BotonVino("Leer", Modifier.weight(1f)) { abrirLectura(seguir.id) }
                        }
                    }
                }
            }
            Cinta(Modifier.align(Alignment.TopEnd).padding(end = 22.dp)) }
        }
        val paraTi = todas.filter { !progreso.leida(it.id) && it.id != seguir?.id }.sortedBy { it.nivel6 * 100 + it.nivel }.take(8)
        if (paraTi.isNotEmpty()) item {
            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                CaraOri(40.dp)
                Spacer(Modifier.width(10.dp))
                Text("ORI te recomienda", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Tinta, fontFamily = Playfair)
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(paraTi, key = { it.id }) { l -> TarjetaCapitulo(contenido, l, contenido.obraDe(l), false) { abrirLectura(l.id) } }
            }
        }
        val guardadas = progreso.guardadas().mapNotNull { contenido.obra(it) }
        if (guardadas.isNotEmpty()) item {
            TituloCarrusel("Mi biblioteca")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(guardadas, key = { it.id }) { o -> TarjetaObra(o, contenido, progreso) { abrirObra(o.id) } }
            }
        }
        for (s in listOf("novela", "articulo", "curso")) {
            val obras = contenido.obras.filter { it.seccion == s }
            if (obras.isEmpty()) continue
            item(key = "sec-$s") {
                TituloCarrusel(nombreSeccion(s)) { abrirSeccion(s) }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(obras, key = { it.id }) { o -> TarjetaObra(o, contenido, progreso) { abrirObra(o.id) } }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

/** Fila de capítulo (en búsquedas y en la página de la obra). */
@Composable
private fun FilaCapitulo(contenido: Contenido, l: Lectura, obra: Obra?, progreso: Progreso, mostrarObra: Boolean, numero: Int? = null, marcar: (() -> Unit)? = null, abrir: () -> Unit) {
    val leida = progreso.leida(l.id)
    TarjetaBlanca(alTocar = abrir) {
        Row(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            if (numero != null) {
                Text("$numero", Modifier.width(34.dp), fontSize = 22.sp, fontFamily = Playfair, fontWeight = FontWeight.Bold, color = Oro)
            } else {
                Portada(l.titulo, tonoDe(contenido, obra?.id ?: l.id), Modifier.size(56.dp), letra = 26.sp, esquina = 12.dp)
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(l.titulo, fontSize = 20.sp, color = Tinta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(l.tituloEs, fontSize = 14.sp, color = TextoSuave, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Nivel(l.nivel6, 12.sp)
                    Text("  ·  ${l.frases.size} frases" + if (mostrarObra && obra != null) "  ·  ${obra.tituloEs}" else "",
                        fontSize = 12.sp, color = TextoSuave, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (marcar != null) IconButton(onClick = marcar) {
                Icon(if (leida) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (leida) "Leída (tocar para desmarcar)" else "Marcar como leída", tint = if (leida) Verde else Linea)
            } else if (leida) Icon(Icons.Filled.CheckCircle, contentDescription = "Leída", tint = Verde)
        }
    }
}

/** Una sección (Novelas, Artículos o Cursos): filtro por nivel y cada obra con sus capítulos en fila. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SeccionPantalla(contenido: Contenido, progreso: Progreso, seccion: String, volver: () -> Unit, abrirObra: (String) -> Unit, abrirLectura: (String) -> Unit) {
    progreso.cambios.intValue
    var nivel by rememberSaveable { mutableStateOf(0) }
    var ocultarLeidas by rememberSaveable { mutableStateOf(false) }
    val obras = contenido.obras.filter { it.seccion == seccion }
    val niveles = obras.flatMap { o -> contenido.capitulosDe(o).map { it.nivel6 } }.distinct().sorted()
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Encabezado("Leer", volver, titulo = nombreSeccion(seccion))
            BannerMuralla(nombreSeccion(seccion), when (seccion) {
                "novela" -> "Series de historias para leer capítulo a capítulo"
                "articulo" -> "Colecciones de textos sobre la vida en China"
                else -> "Textos que acompañan tus lecciones"
            }, tono = if (seccion == "novela") TonoBiblioteca else TonoCurso, alto = 120.dp)
            Text("Niveles", Modifier.padding(top = 12.dp), fontWeight = FontWeight.Bold, color = Tinta)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(nivel == 0, { nivel = 0 }, label = { Text("Todos") })
                for (n in niveles) FilterChip(nivel == n, { nivel = if (nivel == n) 0 else n },
                    label = { Text(nombreNivel(n)) }, leadingIcon = { SelloNivel(n, 16.dp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = OroClaro))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Ocultar las leídas", Modifier.weight(1f), color = Tinta)
                Switch(ocultarLeidas, { ocultarLeidas = it }, colors = SwitchDefaults.colors(checkedTrackColor = Vino))
            }
        }
        var alguna = false
        for (o in obras) {
            val caps = contenido.capitulosDe(o).filter { (nivel == 0 || it.nivel6 == nivel) && !(ocultarLeidas && progreso.leida(it.id)) }
            if (caps.isEmpty()) continue
            alguna = true
            item(key = o.id) {
                Column {
                    Text(etiquetaObra(o).uppercase() + (o.coleccion?.let { " · $it" } ?: ""), fontSize = 12.sp, color = Oro, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(o.tituloEs, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Tinta, fontFamily = Playfair)
                            Text(o.titulo, fontSize = 16.sp, color = TextoSuave)
                        }
                        TextButton(onClick = { abrirObra(o.id) }) { Text("Ver obra", color = Vino) }
                    }
                    if (o.descripcion.isNotBlank()) Text(o.descripcion, fontSize = 14.sp, color = Tinta, maxLines = 3, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(caps, key = { it.id }) { l -> TarjetaCapitulo(contenido, l, o, progreso.leida(l.id), ancho = 140.dp) { abrirLectura(l.id) } }
                    }
                }
            }
        }
        if (!alguna) item { Text("No hay lecturas con este filtro.", color = TextoSuave) }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

/** Página de una obra: portada, avance, descripción, nota cultural y lista de capítulos. */
@Composable
fun ObraPantalla(contenido: Contenido, progreso: Progreso, obra: Obra, volver: () -> Unit, abrirLectura: (String) -> Unit) {
    progreso.cambios.intValue
    val caps = contenido.capitulosDe(obra)
    val leidos = caps.count { progreso.leida(it.id) }
    var leerMas by remember { mutableStateOf(false) }
    var verNota by remember { mutableStateOf(false) }
    val guardada = progreso.guardada(obra.id)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Encabezado(nombreSeccion(obra.seccion), volver) {
                IconButton(onClick = { progreso.cambiaGuardada(obra.id) }) {
                    Icon(if (guardada) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (guardada) "Quitar de mi biblioteca" else "Guardar en mi biblioteca", tint = Vino)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Portada(obra.titulo, tonoDe(contenido, obra.id), Modifier.width(130.dp).aspectRatio(0.78f), letra = 64.sp)
                Spacer(Modifier.width(16.dp))
                Column(Modifier.weight(1f)) {
                    Text(etiquetaObra(obra).uppercase(), fontSize = 12.sp, color = Oro, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text(obra.tituloEs, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Tinta, fontFamily = Playfair, lineHeight = 28.sp)
                    Text(obra.titulo, fontSize = 18.sp, color = TextoSuave)
                    Spacer(Modifier.height(6.dp))
                    Nivel(obra.nivel6)
                }
            }
        }
        item {
            Text("$leidos/${caps.size} capítulos leídos", fontSize = 15.sp, color = Tinta)
            BarraAvance(if (caps.isEmpty()) 0f else leidos / caps.size.toFloat(), color = Verde, conTexto = false, modifier = Modifier.padding(top = 4.dp))
            if (obra.descripcion.isNotBlank()) {
                Text(obra.descripcion, Modifier.padding(top = 10.dp), fontSize = 15.sp, color = Tinta, maxLines = if (leerMas) Int.MAX_VALUE else 3,
                    overflow = TextOverflow.Ellipsis, lineHeight = 21.sp)
                if (obra.descripcion.length > 120) TextButton(onClick = { leerMas = !leerMas }) { Text(if (leerMas) "Leer menos" else "Leer más", color = Vino) }
            }
            Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val siguiente = siguienteDe(obra, contenido, progreso)
                BotonVino(when { leidos == 0 -> "Empezar"; siguiente == null -> "Leer otra vez"; else -> "Continuar" }, Modifier.weight(1f)) {
                    (siguiente ?: caps.firstOrNull())?.let { abrirLectura(it.id) }
                }
                BotonContorno(if (guardada) "Guardada" else "Guardar", Modifier.weight(1f), color = Vino,
                    icono = if (guardada) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder) { progreso.cambiaGuardada(obra.id) }
            }
        }
        if (obra.notas != null) item {
            TarjetaBlanca(alTocar = { verNota = !verNota }) {
                Column(Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = Oro)
                        Text("  Nota cultural", Modifier.weight(1f), fontWeight = FontWeight.Bold, color = Tinta)
                        Text(if (verNota) "Ocultar" else "Ver", color = Vino, fontSize = 14.sp)
                    }
                    if (verNota) Text(obra.notas, Modifier.padding(top = 8.dp), fontSize = 15.sp, color = Tinta, lineHeight = 21.sp)
                }
            }
        }
        item { Text("Capítulos", Modifier.padding(top = 6.dp), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Tinta, fontFamily = Playfair) }
        items(caps.size) { i ->
            val l = caps[i]
            FilaCapitulo(contenido, l, obra, progreso, mostrarObra = false, numero = i + 1,
                marcar = { if (progreso.leida(l.id)) progreso.desmarcaLeida(l.id) else progreso.marcaLeida(l.id, l.caracteres) }) { abrirLectura(l.id) }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

