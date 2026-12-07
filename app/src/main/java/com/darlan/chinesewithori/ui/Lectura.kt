package com.darlan.chinesewithori.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Tune
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.datos.Ajustes
import com.darlan.chinesewithori.datos.Clave
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Gramatica
import com.darlan.chinesewithori.datos.Lectura
import com.darlan.chinesewithori.datos.Palabra
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.datos.Token
import com.darlan.chinesewithori.datos.tipoEnEspanol
import com.darlan.chinesewithori.voz.Voz

private fun esNombre(p: Palabra) = "(nombre" in p.es || "(apellido" in p.es
/** Palabra realmente nueva: no es un nombre propio y trae algún carácter que no sale en el curso. */
private fun esNueva(p: Palabra, contenido: Contenido): Boolean {
    if (!p.id.startsWith("g-") || esNombre(p)) return false
    return p.caracteres.any { it !in contenido.caracteresCurso }
}

/**
 * Párrafos (listas de índices de frases). Si la fuente marca dónde empieza cada párrafo se respeta; si no, se agrupan de
 * a tres frases. Cada línea de diálogo (con quién habla) va aparte, y en las listas de frases sueltas cada frase va sola.
 */
internal fun parrafos(l: Lectura): List<List<Int>> {
    val res = mutableListOf<MutableList<Int>>()
    val conMarcas = l.frases.any { it.par }
    l.frases.forEachIndexed { i, f ->
        val nuevo = res.isEmpty() || l.tipo == "frases" || f.q != null || l.frases[i - 1].q != null ||
            (if (conMarcas) f.par else res.last().size >= 3)
        if (nuevo) res += mutableListOf(i) else res.last() += i
    }
    return res
}

/** Páginas de unas diez frases, sin partir párrafos. */
internal fun paginas(ps: List<List<Int>>, porPagina: Int = 10): List<List<List<Int>>> {
    val res = mutableListOf<MutableList<List<Int>>>()
    var cuenta = porPagina
    for (p in ps) {
        if (cuenta >= porPagina) { res += mutableListOf<List<Int>>(); cuenta = 0 }
        res.last() += p; cuenta += p.size
    }
    return res
}

/** Colores del lector (claro u oscuro). */
private class ColoresLector(oscuro: Boolean) {
    val fondo = if (oscuro) Color(0xFF1C1718) else Crema
    val tinta = if (oscuro) Color(0xFFEDE3D6) else Tinta
    val suave = if (oscuro) Color(0xFFA8999B) else TextoSuave
    val barra = if (oscuro) Color(0xFF2A2224) else OroClaro
    val capsula = if (oscuro) Color(0xFF2E2628) else Color.White
    val elegida = if (oscuro) Color(0xFF4A3A22) else Color(0xFFF6E7C1)
    val sonando = if (oscuro) Color(0xFF5A4520) else Color(0xFFFFF0C2)
    val clave = if (oscuro) Color(0xFF2E4A36) else VerdeClaro
    val nueva = if (oscuro) Color(0xFF5A4A1A) else Color(0xFFFFE082)
    val acento = if (oscuro) Color(0xFFE2C27A) else Vino
}

/**
 * Lector al estilo de las apps de lectura graduada: el texto en párrafos y páginas, con pinyin encima. Tocar una frase la
 * elige y muestra su traducción arriba; tocar una palabra de la frase elegida (o mantenerla pulsada) abre su ficha.
 * Abajo: páginas, velocidad del audio, escuchar, pinyin y el menú (palabras clave, gramática, notas y preferencias).
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LectorPantalla(
    lectura: Lectura, contenido: Contenido, progreso: Progreso, voz: Voz, ajustes: Ajustes,
    volver: () -> Unit, practicar: (List<Palabra>) -> Unit, escribir: (Palabra) -> Unit, siguiente: (() -> Unit)? = null,
) {
    progreso.cambios.intValue
    val prefs = ajustes.lector
    val c = ColoresLector(prefs.oscuro.valor)
    val obra = contenido.obraDe(lectura)
    val paginas = remember(lectura) { paginas(parrafos(lectura)) }
    var pagina by remember(lectura.id) { mutableIntStateOf(0) }
    var elegida by remember(lectura.id) { mutableStateOf<Int?>(null) }
    var verTraduccion by remember { mutableStateOf(false) }
    var sonando by remember(lectura.id) { mutableStateOf<Int?>(null) }
    var ficha by remember { mutableStateOf<Palabra?>(null) }
    var menu by remember { mutableStateOf(false) }
    val lista = rememberLazyListState()
    val paginaDe = remember(lectura) { paginas.flatMapIndexed { n, pg -> pg.flatten().map { it to n } }.toMap() }

    DisposableEffect(lectura.id) { onDispose { voz.calla() } }
    val vista = LocalView.current
    val encendida = prefs.pantallaEncendida.valor
    DisposableEffect(encendida) { vista.keepScreenOn = encendida; onDispose { vista.keepScreenOn = false } }

    fun leeDesde(i: Int) {
        if (i >= lectura.frases.size) { sonando = null; return }
        sonando = i
        paginaDe[i]?.let { if (it != pagina) pagina = it }
        voz.di(lectura.frases[i].texto, velocidad = prefs.velocidad.value) { if (sonando == i) leeDesde(i + 1) }
    }
    fun abreFicha(p: Palabra) { ficha = p; voz.di(p.texto) }
    // al sonar una frase, se desplaza hasta su párrafo; al cambiar de página, arriba
    LaunchedEffect(sonando, pagina) {
        val s = sonando
        val idx = if (s != null) paginas[pagina].indexOfFirst { s in it } else -1
        lista.animateScrollToItem(if (idx >= 0) idx + 1 else 0)
    }

    Column(Modifier.fillMaxSize().background(c.fondo)) {
        // barra superior
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = volver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = c.acento) }
            Column(Modifier.weight(1f)) {
                Text(obra?.tituloEs ?: "Lectura", fontSize = 13.sp, color = c.suave, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(if (obra != null) "Capítulo ${obra.capitulos.indexOf(lectura.id) + 1} de ${obra.capitulos.size}" else lectura.tituloEs,
                    fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = c.tinta, maxLines = 1)
            }
            if (progreso.leida(lectura.id)) Icon(Icons.Filled.CheckCircle, contentDescription = "Leída", Modifier.padding(end = 12.dp), tint = Verde)
        }
        // traducción de la frase elegida, fija arriba
        elegida?.let { i ->
            val f = lectura.frases[i]
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp).clip(RoundedCornerShape(4.dp)).background(c.barra)
                .drawBehind { drawRect(Oro, size = androidx.compose.ui.geometry.Size(4.dp.toPx(), size.height)) }.padding(start = 16.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    if (prefs.traduccion.valor || verTraduccion) Text((f.q?.let { "$it: " } ?: "") + f.es, fontSize = 16.sp, color = c.tinta, lineHeight = 21.sp)
                    else TextButton(onClick = { verTraduccion = true }, contentPadding = PaddingValues(0.dp)) { Text("Ver traducción", color = c.acento) }
                }
                IconButton(onClick = { sonando = null; voz.di(f.texto, lento = true, velocidad = prefs.velocidad.value) }) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Escuchar la frase", tint = c.acento)
                }
                IconButton(onClick = { elegida = null; verTraduccion = false }) { Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = c.suave) }
            }
        }
        val escala = prefs.letra.value
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = lista, contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item(key = "cabecera-$pagina") {
                if (pagina == 0) Column {
                    Nivel(lectura.nivel6)
                    Text(lectura.titulo, fontSize = (30 * escala).sp, color = c.tinta, fontWeight = FontWeight.Bold)
                    Text(lectura.tituloEs, fontSize = 18.sp, color = c.suave)
                    Text("Toca una frase para ver su traducción. Toca otra vez una palabra (o mantenla pulsada) para ver su ficha.",
                        Modifier.padding(top = 6.dp), fontSize = 12.sp, color = c.suave)
                }
            }
            paginas[pagina].forEachIndexed { n, parrafo ->
                item(key = "p$pagina-$n") {
                    Parrafo(lectura, parrafo, contenido, progreso, ajustes, c, elegida, sonando,
                        elegir = { i -> elegida = i; verTraduccion = false },
                        abrirFicha = ::abreFicha)
                }
            }
            if (pagina == paginas.lastIndex) item(key = "fin") {
                FinCapitulo(lectura, contenido, progreso, c, siguiente,
                    otraVez = { pagina = 0; elegida = null },
                    practicar = { practicar(lectura.palabras.mapNotNull { contenido.palabra(it) }) })
            }
        }
        // controles en una cápsula flotante: páginas como gotas de tinta, velocidad con palabras, escuchar, pinyin y ajustes
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp).shadow(6.dp, RoundedCornerShape(30.dp))
            .clip(RoundedCornerShape(30.dp)).background(c.capsula).padding(horizontal = 6.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { pagina--; elegida = null }, enabled = pagina > 0) { Icon(Icons.Filled.ChevronLeft, contentDescription = "Página anterior", tint = if (pagina > 0) c.acento else c.suave.copy(alpha = 0.3f)) }
            if (paginas.size <= 6) Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(paginas.size) { n -> Box(Modifier.size(if (n == pagina) 10.dp else 7.dp).clip(RoundedCornerShape(50)).background(if (n == pagina) c.acento else c.suave.copy(alpha = 0.35f))) }
            } else Text("${pagina + 1}/${paginas.size}", color = c.tinta, fontSize = 13.sp)
            IconButton(onClick = { pagina++; elegida = null }, enabled = pagina < paginas.lastIndex) { Icon(Icons.Filled.ChevronRight, contentDescription = "Página siguiente", tint = if (pagina < paginas.lastIndex) c.acento else c.suave.copy(alpha = 0.3f)) }
            Spacer(Modifier.weight(1f))
            val v = prefs.velocidad.value
            TextButton(onClick = { ajustes.ponVelocidad(when (v) { 1f -> 0.75f; 0.75f -> 0.5f; else -> 1f }) }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                Text(when (v) { 1f -> "Normal"; 0.75f -> "Lento"; else -> "Muy lento" }, color = c.tinta, fontSize = 13.sp)
            }
            FilledIconButton(onClick = {
                if (sonando != null) { sonando = null; voz.calla() } else leeDesde(elegida ?: paginas[pagina].first().first())
            }, Modifier.size(50.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = Vino, contentColor = OroClaro)) {
                Icon(if (sonando != null) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = if (sonando != null) "Detener" else "Escuchar")
            }
            TextButton(onClick = { prefs.pinyin.pon(!prefs.pinyin.valor) }, contentPadding = PaddingValues(horizontal = 6.dp)) {
                Text("pīnyīn", fontSize = 13.sp, color = if (prefs.pinyin.valor) c.acento else c.suave.copy(alpha = 0.6f),
                    fontWeight = if (prefs.pinyin.valor) FontWeight.Bold else FontWeight.Normal,
                    textDecoration = if (prefs.pinyin.valor) null else androidx.compose.ui.text.style.TextDecoration.LineThrough)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { menu = true }) { Icon(Icons.Filled.Tune, contentDescription = "Palabras, gramática y ajustes", tint = c.acento) }
        }
    }

    ficha?.let { p ->
        ModalBottomSheet(onDismissRequest = { ficha = null }, containerColor = Crema) {
            FichaPalabra(p, contenido, progreso, voz, escribir = { ficha = null; escribir(p) })
        }
    }
    if (menu) ModalBottomSheet(onDismissRequest = { menu = false }, containerColor = Crema) {
        MenuLectura(lectura, contenido, progreso, ajustes,
            abrirFicha = { menu = false; abreFicha(it) },
            practicar = { menu = false; practicar(lectura.palabras.mapNotNull { contenido.palabra(it) }) })
    }
}

/** Un párrafo: las palabras de varias frases seguidas, con la frase elegida (o la que suena) resaltada. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Parrafo(
    lectura: Lectura, frases: List<Int>, contenido: Contenido, progreso: Progreso, ajustes: Ajustes, c: ColoresLector,
    elegida: Int?, sonando: Int?, elegir: (Int) -> Unit, abrirFicha: (Palabra) -> Unit,
) {
    val prefs = ajustes.lector
    val escala = prefs.letra.value
    Column(Modifier.fillMaxWidth()) {
        if (lectura.tipo == "frases") Text("${frases.first() + 1}.", fontSize = 13.sp, color = c.suave)
        lectura.frases[frases.first()].q?.let { q ->
            val f = lectura.frases[frases.first()]
            Text(q + if (prefs.pinyin.valor && f.qp != null) "  ${f.qp}" else "", color = c.acento, fontWeight = FontWeight.Bold, fontSize = (15 * escala).sp)
        }
        // la puntuación va pegada a la palabra anterior, para que nunca quede sola al empezar una línea
        val grupos = remember(lectura.id, frases) {
            val g = mutableListOf<MutableList<Pair<Int, Token>>>()
            for (i in frases) for (t in lectura.frases[i].tokens) if (!t.esPalabra && g.isNotEmpty()) g.last() += i to t else g += mutableListOf(i to t)
            g
        }
        FlowRow(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            for (grupo in grupos) Row {
                for ((i, t) in grupo) {
                    val p = t.id?.let { contenido.palabra(it) }
                    val resalte = when {
                        i == sonando -> c.sonando
                        i == elegida -> c.elegida
                        else -> null
                    }
                    val clave = when {
                        p == null || !prefs.claves.valor -> null
                        esNueva(p, contenido) -> c.nueva
                        p.id.startsWith("g-") -> null
                        // en verde: las que ya empezaste a aprender pero aún no dominas
                        progreso.visto(Clave.significado(p)) && progreso.dominio(Clave.significado(p)) < 0.5f -> c.clave
                        else -> null
                    }
                    val conPinyin = prefs.pinyin.valor && (!prefs.pinyinDificiles.valor || p == null || p.id.startsWith("g-") || progreso.dominio(Clave.significado(p)) < 0.5f)
                    val gramatica = prefs.gramatica.valor && Gramatica.de(t) != null
                    TokenVista(t, prefs.pinyin.valor, conPinyin, escala, c, resalte, clave, gramatica,
                        alTocar = { if (i == elegida && p != null) abrirFicha(p) else elegir(i) },
                        alMantener = { if (p != null) { elegir(i); abrirFicha(p) } else elegir(i) })
                }
            }
        }
    }
}

/** Una palabra: cada carácter con su pinyin encima. La puntuación ocupa el mismo alto para que las líneas queden parejas. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TokenVista(
    t: Token, lineaPinyin: Boolean, conPinyin: Boolean, escala: Float, c: ColoresLector,
    resalte: Color?, clave: Color?, gramatica: Boolean, alTocar: () -> Unit, alMantener: () -> Unit,
) {
    val tam = (26 * escala).sp
    val tamP = (12 * escala).sp
    val mod = Modifier
        .then(if (resalte != null) Modifier.background(resalte) else Modifier)
        .padding(horizontal = 1.dp)
        .clip(RoundedCornerShape(6.dp))
        .then(if (clave != null) Modifier.background(clave) else Modifier)
        .then(if (gramatica) Modifier.drawBehind {
            val y = size.height - 1.5.dp.toPx()
            drawLine(Oro, Offset(0f, y), Offset(size.width, y), strokeWidth = 2.dp.toPx())
        } else Modifier)
        .combinedClickable(onClick = alTocar, onLongClick = alMantener)
        .padding(horizontal = 1.dp)
    Row(mod) {
        if (t.p.isEmpty()) Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (lineaPinyin) Text(" ", fontSize = tamP)
            Text(t.t, fontSize = tam, color = c.tinta)
        } else t.t.forEachIndexed { i, ch ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (lineaPinyin) Text(if (conPinyin) t.p.getOrElse(i) { "" } else " ", fontSize = tamP, color = c.suave)
                Text(ch.toString(), fontSize = tam, color = c.tinta)
            }
        }
    }
}

/** Final del capítulo: leer otra vez, marcar como leída, siguiente capítulo y practicar las palabras. */
@Composable
private fun FinCapitulo(lectura: Lectura, contenido: Contenido, progreso: Progreso, c: ColoresLector, siguiente: (() -> Unit)?, otraVez: () -> Unit, practicar: () -> Unit) {
    val leida = progreso.leida(lectura.id)
    Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("· 完 ·", fontSize = 22.sp, color = Oro)
        Text("Fin del capítulo", fontSize = 24.sp, fontFamily = Playfair, fontWeight = FontWeight.SemiBold, color = c.acento)
        if (lectura.tipo == "frases") Text("Frases de tatoeba.org (CC BY 2.0 FR). Cada frase tiene su autor en tatoeba.org.", fontSize = 12.sp, color = c.suave, textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BotonContorno("Leer otra vez", Modifier.weight(1f), icono = Icons.Filled.Replay, alTocar = otraVez)
            if (leida) BotonContorno("Leída", Modifier.weight(1f), color = Verde, icono = Icons.Filled.CheckCircle) { progreso.desmarcaLeida(lectura.id) }
            else BotonVino("Marcar como leída", Modifier.weight(1f)) { progreso.marcaLeida(lectura.id, lectura.caracteres) }
        }
        if (siguiente != null) BotonVino("Siguiente capítulo", Modifier.fillMaxWidth(), icono = Icons.Filled.ChevronRight) {
            progreso.marcaLeida(lectura.id, lectura.caracteres); siguiente()
        }
        if (lectura.palabras.isNotEmpty()) BotonContorno("Practicar las palabras de esta lectura", Modifier.fillMaxWidth(), color = Vino, alTocar = practicar)
    }
}

/** Menú de la lectura: palabras clave, gramática, notas y preferencias del lector. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MenuLectura(lectura: Lectura, contenido: Contenido, progreso: Progreso, ajustes: Ajustes, abrirFicha: (Palabra) -> Unit, practicar: () -> Unit) {
    var pestana by remember { mutableIntStateOf(0) }
    val obra = contenido.obraDe(lectura)
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Palabras", "Gramática", "Notas", "Ajustes").forEachIndexed { i, n -> FilterChip(pestana == i, { pestana = i }, label = { Text(n) }) }
        }
        Column(Modifier.fillMaxWidth().height(460.dp).verticalScroll(rememberScrollState()).padding(top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (pestana) {
                0 -> {
                    // primero las nuevas (fuera del curso), después las del curso
                    val nuevas = lectura.frases.flatMap { f -> f.tokens.mapNotNull { t -> t.id?.let { contenido.palabra(it) } } }
                        .filter { esNueva(it, contenido) }.distinctBy { it.id }
                    val delCurso = lectura.palabras.mapNotNull { contenido.palabra(it) }
                    if (nuevas.isNotEmpty()) { Text("Palabras nuevas", fontWeight = FontWeight.Bold, color = Vino); for (p in nuevas) FilaPalabra(p, progreso) { abrirFicha(p) } }
                    Text("Palabras del curso (${delCurso.size})", fontWeight = FontWeight.Bold, color = Vino)
                    for (p in delCurso) FilaPalabra(p, progreso) { abrirFicha(p) }
                    if (delCurso.isNotEmpty()) BotonVino("Practicar estas palabras", Modifier.fillMaxWidth(), alTocar = practicar)
                }
                1 -> {
                    val puntos = Gramatica.en(lectura)
                    if (puntos.isEmpty()) Text("No se encontraron puntos de gramática en este texto.", color = TextoSuave)
                    else Text("En el texto, con «Resaltar gramática» activado, estas palabras salen subrayadas en dorado.", fontSize = 13.sp, color = TextoSuave)
                    for (g in puntos) TarjetaBlanca {
                        Column(Modifier.padding(14.dp)) {
                            Text(g.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Tinta)
                            Text(g.explicacion, fontSize = 14.sp, color = Tinta, lineHeight = 20.sp)
                            Gramatica.ejemplo(lectura, g)?.let { f ->
                                Text(f.texto, Modifier.padding(top = 6.dp), fontSize = 18.sp, color = Vino)
                                Text(f.es, fontSize = 13.sp, color = TextoSuave)
                            }
                        }
                    }
                }
                2 -> {
                    if (lectura.descripcion.isNotBlank()) { Text("Sobre este capítulo", fontWeight = FontWeight.Bold, color = Vino); Text(lectura.descripcion, color = Tinta) }
                    if (obra != null) { Text(obra.tituloEs, fontWeight = FontWeight.Bold, color = Vino); Text(obra.descripcion, color = Tinta) }
                    obra?.notas?.let { Text("Nota cultural", fontWeight = FontWeight.Bold, color = Vino); Text(it, color = Tinta, lineHeight = 21.sp) }
                    Text("${lectura.frases.size} frases · ${lectura.caracteres} caracteres · ${lectura.nuevas} palabras fuera del curso", fontSize = 13.sp, color = TextoSuave)
                    if (lectura.tipo == "frases") Text("Frases de tatoeba.org, licencia CC BY 2.0 FR.", fontSize = 13.sp, color = TextoSuave)
                }
                else -> PreferenciasLector(ajustes)
            }
        }
    }
}

@Composable
private fun FilaPalabra(p: Palabra, progreso: Progreso, alTocar: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White).clickable(onClick = alTocar).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(p.texto, fontSize = 24.sp, color = Tinta)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(p.pinyin, fontSize = 14.sp, color = Vino)
            Text(p.es, fontSize = 14.sp, color = Tinta, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        if (progreso.dominio(Clave.significado(p)) >= 0.5f) Icon(Icons.Filled.CheckCircle, contentDescription = "Dominada", Modifier.size(18.dp), tint = Verde)
    }
}

@Composable
private fun PreferenciasLector(ajustes: Ajustes) {
    val p = ajustes.lector
    @Composable fun Opcion(texto: String, pref: Ajustes.Pref, detalle: String? = null) {
        Row(Modifier.fillMaxWidth().clickable { pref.pon(!pref.valor) }, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(texto, color = Tinta, fontSize = 16.sp)
                if (detalle != null) Text(detalle, color = TextoSuave, fontSize = 12.sp)
            }
            Switch(pref.valor, { pref.pon(it) }, colors = SwitchDefaults.colors(checkedTrackColor = Vino))
        }
    }
    Text("Escritura", fontWeight = FontWeight.Bold, color = Vino)
    SelectorEscritura()
    Text("Tamaño de letra", fontWeight = FontWeight.Bold, color = Vino)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("字", fontSize = 16.sp, color = Tinta)
        Slider(p.letra.value, { ajustes.ponLetra(it) }, Modifier.weight(1f).padding(horizontal = 10.dp), valueRange = 0.85f..1.4f,
            colors = SliderDefaults.colors(thumbColor = Vino, activeTrackColor = Vino))
        Text("字", fontSize = 28.sp, color = Tinta)
    }
    Text("Lectura", fontWeight = FontWeight.Bold, color = Vino)
    Opcion("Mostrar pinyin", p.pinyin)
    Opcion("Pinyin solo en lo difícil", p.pinyinDificiles, "Oculta el pinyin de las palabras que ya dominas")
    Opcion("Mostrar la traducción al tocar una frase", p.traduccion)
    Opcion("Resaltar palabras clave", p.claves, "En amarillo las nuevas; en verde las que estás aprendiendo y aún no dominas")
    Opcion("Resaltar gramática", p.gramatica, "Subraya en dorado las palabras de los puntos de gramática")
    Text("Pantalla", fontWeight = FontWeight.Bold, color = Vino)
    Opcion("Modo oscuro", p.oscuro)
    Opcion("Mantener la pantalla encendida", p.pantallaEncendida)
}

/** Ficha de una palabra: significado, lección y botones para escucharla, escribirla o añadirla al repaso. */
@Composable
fun FichaPalabra(p: Palabra, contenido: Contenido, progreso: Progreso, voz: Voz, escribir: () -> Unit) {
    val leccion = contenido.leccionDe(p)
    var enRepaso by remember(p.id) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(p.texto, fontSize = 56.sp, color = Tinta)
        Text(p.pinyin, fontSize = 24.sp, color = Vino)
        Text(p.es, fontSize = 20.sp, color = Tinta, textAlign = TextAlign.Center)
        Text(listOf(tipoEnEspanol(p.tipo), p.en).filter { it.isNotBlank() }.joinToString(" · "), fontSize = 14.sp, color = TextoSuave)
        Text(if (leccion != null) "Lección ${leccion.numero}" else "Palabra fuera de tus lecciones", fontSize = 13.sp, color = if (leccion != null) Oro else TextoSuave)
        p.nota?.let { Row { Icon(Icons.Filled.WarningAmber, contentDescription = "Ojo", Modifier.size(16.dp), tint = Vino); Text(" $it", fontSize = 13.sp, color = Vino) } }
        Row(Modifier.padding(vertical = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonContorno("Escuchar", Modifier.weight(1f), color = Vino, icono = Icons.AutoMirrored.Filled.VolumeUp) { voz.di(p.texto, lento = true) }
            if (p.caracteres.isNotEmpty() && p.caracteres.all { it in contenido.trazos })
                BotonContorno("Escribir", Modifier.weight(1f), color = Vino, icono = Icons.Filled.Draw, alTocar = escribir)
            BotonContorno(if (enRepaso) "En el repaso" else "Al repaso", Modifier.weight(1f), color = if (enRepaso) Verde else Vino,
                icono = if (enRepaso) Icons.Filled.CheckCircle else Icons.Filled.PlaylistAdd, enabled = !enRepaso) {
                progreso.consulta(Clave.significado(p)); enRepaso = true
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

