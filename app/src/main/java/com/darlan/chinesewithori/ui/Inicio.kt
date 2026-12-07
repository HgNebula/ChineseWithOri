package com.darlan.chinesewithori.ui

import com.darlan.chinesewithori.datos.esHan
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.darlan.chinesewithori.ori.objetivo
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.datos.Clave
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Leccion
import com.darlan.chinesewithori.datos.Progreso

/** Avance de una lección: promedio de lo aprendido en significados y en escritura. */
fun avance(l: Leccion, contenido: Contenido, progreso: Progreso): Float {
    val claves = clavesDe(l, contenido)
    return if (claves.isEmpty()) 0f else claves.map { progreso.dominio(it) }.average().toFloat()
}

private fun clavesDe(l: Leccion, contenido: Contenido) = l.palabras.map { Clave.significado(it) } +
    l.palabras.flatMap { it.caracteres }.distinct().filter { it in contenido.trazos }.map { Clave.escritura(it) }

/** Avance del curso entero (promedio de sus lecciones). */
fun avanceCurso(contenido: Contenido, progreso: Progreso): Float =
    contenido.curso.lecciones.map { avance(it, contenido, progreso) }.ifEmpty { listOf(0f) }.average().toFloat()

/**
 * Pinyin de un texto armado con las palabras conocidas (curso y glosario), tomando siempre la palabra más larga que encaja.
 * Devuelve null si algún carácter no se encuentra (mejor no mostrar nada que mostrar algo a medias).
 */
fun pinyinDe(texto: String, contenido: Contenido): String? {
    val dic = contenido.pinyinPalabras
    val largo = dic.keys.maxOfOrNull { it.length } ?: return null
    val partes = mutableListOf<String>()
    var i = 0
    while (i < texto.length) {
        val c = texto[i]
        if (!esHan(c.code)) { i++; continue }
        val n = (minOf(largo, texto.length - i) downTo 1).firstOrNull { texto.substring(i, i + it) in dic } ?: return null
        partes += dic.getValue(texto.substring(i, i + n)); i += n
    }
    return partes.joinToString(" ").ifBlank { null }
}

/** Estado de una lección para el punto de color de la lista. */
private enum class EstadoLeccion(val color: Color, val nombre: String) {
    Repasar(Alerta, "por repasar"), EnCurso(Color(0xFFE8A33D), "en curso"), SinEmpezar(Color(0xFFB9B1AA), "sin empezar"), Dominada(Verde, "dominada")
}

/** Dentro del curso: resumen (repaso del día y lecturas), y las lecciones en línea de tiempo. */
@Composable
fun CursoPantalla(
    contenido: Contenido, progreso: Progreso, abrir: (Int) -> Unit, repasar: () -> Unit, leer: () -> Unit, volver: () -> Unit,
    /** Abre una lectura concreta (desde las fichas del resumen). */
    abrirLectura: (String) -> Unit = { leer() },
) {
    progreso.cambios.intValue // redibujar al cambiar el progreso
    val pendientesLista = contenido.pendientes(progreso)
    val pendientes = pendientesLista.size
    val pendientesSet = pendientesLista.toSet()
    val lecciones = contenido.curso.lecciones
    val avances = lecciones.associate { it.numero to avance(it, contenido, progreso) }
    val lista = androidx.compose.foundation.lazy.rememberLazyListState()
    val guia = com.darlan.chinesewithori.ori.LocalGuia.current
    androidx.compose.runtime.LaunchedEffect(guia.objetivoActual) {
        when (guia.objetivoActual) { "resumen" -> lista.animateScrollToItem(2); "leccion" -> lista.animateScrollToItem(3) }
    }
    LazyColumn(Modifier.fillMaxWidth(), state = lista, contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Encabezado("Mis cursos", volver) }
        item { BannerMuralla(nombreCurso(contenido), "Tu camino en el chino, lección por lección") }
        item {
            Resumen(contenido, progreso, pendientes, abrirLectura, leer) {
                if (pendientes > 0) repasar()
                else abrir((lecciones.firstOrNull { (avances[it.numero] ?: 0f) < 0.8f } ?: lecciones.last()).numero)
            }
        }
        item {
            Seccion("Lecciones")
            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                for (e in listOf(EstadoLeccion.Repasar, EstadoLeccion.EnCurso, EstadoLeccion.SinEmpezar)) {
                    Punto(e.color, 9.dp); Text(" ${e.nombre}   ", fontSize = 12.sp, color = TextoSuave)
                }
            }
        }
        itemsIndexed(lecciones, key = { _, l -> l.numero }) { i, l ->
            val a = avances[l.numero] ?: 0f
            val estado = when {
                clavesDe(l, contenido).any { it in pendientesSet } -> EstadoLeccion.Repasar
                a >= 0.8f -> EstadoLeccion.Dominada
                a > 0f -> EstadoLeccion.EnCurso
                else -> EstadoLeccion.SinEmpezar
            }
            FilaLeccion(l, a, estado, contenido, primera = i == 0, ultima = i == lecciones.lastIndex) { abrir(l.numero) }
        }
    }
}

/** Tarjeta con borde dorado: anillo del repaso de hoy, lecturas del curso y el botón para seguir. */
@Composable
private fun Resumen(contenido: Contenido, progreso: Progreso, pendientes: Int, abrirLectura: (String) -> Unit, leer: () -> Unit, continuar: () -> Unit) {
    val hechos = progreso.hechosHoy()
    val total = hechos + pendientes
    val lecturas = contenido.lecturas.lecturas.filter { it.tipo != "biblioteca" }
    val leidas = lecturas.count { progreso.leida(it.id) }
    val porLeer = lecturas.filter { !progreso.leida(it.id) }.sortedBy { it.nivel }.take(6)
    Box(Modifier.objetivo("resumen").fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.verticalGradient(listOf(Color(0xFFE9D3A0), Color(0xFFD7B56E))))
        .padding(5.dp)) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFFFFFBF4)).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Anillo(if (total == 0) 1f else hechos / total.toFloat(), 104.dp, grosor = 9.dp) {
                        Text(if (total == 0) "Al día" else "$hechos de $total", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Tinta)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Repaso del día", color = Vino, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1.15f).clickable(onClick = leer)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, Modifier.size(30.dp), tint = Oro)
                        Spacer(Modifier.width(8.dp))
                        Text("Lecturas del curso", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Tinta, lineHeight = 19.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$leidas de ${lecturas.size}  ", fontSize = 17.sp, color = Tinta)
                        BarraAvance(if (lecturas.isEmpty()) 0f else leidas / lecturas.size.toFloat(), conTexto = false, color = Verde)
                    }
                }
            }
            if (porLeer.isNotEmpty()) LazyRow(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(porLeer, key = { it.id }) { l ->
                    Text(l.titulo, Modifier.clip(RoundedCornerShape(12.dp)).background(Color(0xFFF4EADB)).clickable { abrirLectura(l.id) }
                        .padding(horizontal = 14.dp, vertical = 8.dp), fontSize = 16.sp, color = Tinta, maxLines = 1)
                }
            }
            Spacer(Modifier.height(14.dp))
            BotonVino(if (pendientes > 0) "Repasar ahora" else "Continuar aprendiendo", Modifier.fillMaxWidth(0.8f), alTocar = continuar)
        }
    }
}

/** Una lección en la línea de tiempo: círculo con el número unido a los demás por una línea, y su tarjeta. */
@Composable
private fun FilaLeccion(l: Leccion, a: Float, estado: EstadoLeccion, contenido: Contenido, primera: Boolean, ultima: Boolean, abrir: () -> Unit) {
    val pinyin = remember(l.titulo, contenido) { pinyinDe(l.titulo, contenido) }
    val caracteres = caracteresDe(l, contenido).size
    Row((if (primera) Modifier.objetivo("leccion") else Modifier).fillMaxWidth().height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(60.dp).fillMaxHeight().drawBehind {
            // la línea pasa por detrás de los círculos y se extiende hasta la tarjeta siguiente (el hueco entre filas es de 14 dp)
            val x = size.width / 2; val extra = 14.dp.toPx()
            drawLine(Linea, Offset(x, if (primera) size.height / 2 else -extra), Offset(x, if (ultima) size.height / 2 else size.height + extra), 4.dp.toPx())
        }, contentAlignment = Alignment.Center) { CirculoNumero(l.numero) }
        Spacer(Modifier.width(8.dp))
        TarjetaBlanca(Modifier.weight(1f), alTocar = abrir) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(l.titulo, fontSize = 24.sp, color = Tinta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(l.tituloEs, fontSize = 16.sp, color = Tinta)
                    if (pinyin != null) Text(pinyin, fontSize = 14.sp, color = Oro, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Anillo(a, 34.dp, grosor = 4.dp) { Text("${(a * 100).toInt()}%", fontSize = 9.sp, color = Tinta) }
                        Text("  ${l.palabras.size} palabras  |  $caracteres caracteres", fontSize = 13.sp, color = TextoSuave)
                    }
                }
                if (estado == EstadoLeccion.Dominada) Icon(Icons.Filled.CheckCircle, contentDescription = estado.nombre, Modifier.size(22.dp), tint = Verde)
                else Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) { Punto(estado.color, 13.dp) }
            }
        }
    }
}
