package com.darlan.chinesewithori.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.R
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.voz.Voz

/** Forma de escritura elegida (simplificado o tradicional) y cómo cambiarla; la da MainActivity a todas las pantallas. */
class Escritura(val tradicional: Boolean, val cambia: (Boolean) -> Unit)
val LocalEscritura = compositionLocalOf { Escritura(false) {} }

fun nombreCurso(contenido: Contenido) = contenido.curso.libro.ifBlank { "Mi curso de chino" }

/** La cara de ORI en un círculo rojo con borde dorado. */
@Composable
fun CaraOri(tamano: androidx.compose.ui.unit.Dp) {
    Box(Modifier.size(tamano).clip(CircleShape).background(Color(0xFFB71C1C)).border(2.dp, Oro, CircleShape), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.icono_ori), contentDescription = "ORI", Modifier.requiredSize(tamano * 2.27f).offset(y = tamano * -0.135f))
    }
}

/** ORI (la mascota) en un círculo, con la racha de días al lado. */
@Composable
private fun OriConRacha(racha: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Racha de días", Modifier.size(24.dp), tint = Color(0xFFD9822B))
        Text("$racha", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Tinta)
        Spacer(Modifier.width(10.dp))
        Box(Modifier.size(52.dp).clip(CircleShape).background(Color(0xFFB71C1C)).border(2.dp, Oro, CircleShape), contentAlignment = Alignment.Center) {
            Image(painterResource(R.drawable.icono_ori), contentDescription = "ORI", Modifier.requiredSize(118.dp).offset(y = (-7).dp))
        }
    }
}

/** Tarjeta de curso: banner arriba y resumen abajo. Se toca entera para entrar. */
@Composable
private fun TarjetaCurso(titulo: String, subtitulo: String, tono: TonoBanner, detalle: String, avance: Float?, aviso: String?, abrir: () -> Unit) {
    TarjetaBlanca(alTocar = abrir) {
        BannerMuralla(titulo, subtitulo, tono = tono, alto = 130.dp)
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            if (avance != null) {
                Anillo(avance, 52.dp) { Text("${(avance * 100).toInt()}%", fontSize = 12.sp, color = Tinta) }
                Spacer(Modifier.width(14.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(detalle, fontSize = 15.sp, color = Tinta)
                if (aviso != null) Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, Modifier.size(16.dp), tint = Vino)
                    Text(" $aviso", color = Vino, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }
        }
    }
}

/**
 * Una almena de la muralla: el muro con sus merlones arriba y un farol colgado. Estudiado = muro vino y farol encendido
 * con su halo; hoy = borde dorado; días por venir = muro pálido.
 */
@Composable
private fun Almena(hecho: Boolean, futuro: Boolean, hoy: Boolean, modifier: Modifier) {
    androidx.compose.foundation.Canvas(modifier) {
        val w = size.width; val h = size.height
        val muro = when { hecho -> Vino; futuro -> Color(0xFFF1EADF); else -> OroClaro }
        val top = h * 0.52f
        // muro (sin hueco entre almenas, para que se vea un tramo seguido) y dos merlones
        drawRect(muro, androidx.compose.ui.geometry.Offset(0f, top), androidx.compose.ui.geometry.Size(w, h - top))
        val m = w * 0.26f
        for (x in listOf(w * 0.12f, w * 0.62f)) drawRect(muro, androidx.compose.ui.geometry.Offset(x, top - h * 0.12f), androidx.compose.ui.geometry.Size(m, h * 0.12f))
        // juntas de los ladrillos
        val junta = if (hecho) Color(0x33FFFFFF) else Color(0x22000000)
        for (k in 1..2) { val y = top + (h - top) * k / 3f; drawLine(junta, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(w, y), 1.dp.toPx()) }
        if (hoy) drawRect(Oro, androidx.compose.ui.geometry.Offset(1.dp.toPx(), top), androidx.compose.ui.geometry.Size(w - 2.dp.toPx(), h - top - 1.dp.toPx()),
            style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
        // farol: cordel y cuerpo; encendido brilla en dorado
        val cx = w / 2; val cy = h * 0.22f; val r = h * 0.12f
        drawLine(if (hecho) Oro else Linea, androidx.compose.ui.geometry.Offset(cx, 0f), androidx.compose.ui.geometry.Offset(cx, cy - r), 1.5.dp.toPx())
        if (hecho) drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0x88F3C05A), Color.Transparent),
            center = androidx.compose.ui.geometry.Offset(cx, cy), radius = r * 2.6f), r * 2.6f, androidx.compose.ui.geometry.Offset(cx, cy))
        drawOval(if (hecho) Color(0xFFD9412E) else Color(0xFFE6DCCB), androidx.compose.ui.geometry.Offset(cx - r * 0.9f, cy - r),
            androidx.compose.ui.geometry.Size(r * 1.8f, r * 2f))
        drawRect(if (hecho) Oro else Linea, androidx.compose.ui.geometry.Offset(cx - r * 0.5f, cy + r * 0.85f), androidx.compose.ui.geometry.Size(r, r * 0.3f))
    }
}

/**
 * Tu semana: los siete días (los estudiados con marca, hoy con borde dorado), la meta de capítulos de la semana y tres
 * contadores (lecturas, palabras y caracteres).
 */
@Composable
private fun TarjetaSemana(progreso: Progreso, meta: Int, cambiaMeta: (Int) -> Unit) {
    val hoy = java.time.LocalDate.now()
    val leidas = progreso.leidasSemana()
    TarjetaBlanca {
        Column(Modifier.padding(16.dp)) {
            Text("Tu semana", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Tinta, fontFamily = Playfair)
            Text("Cada día que estudias se enciende un farol en tu tramo de muralla.", fontSize = 13.sp, color = TextoSuave)
            // un tramo de muralla de siete almenas (lunes a domingo); los días estudiados llevan el farol encendido
            Row(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)) {
                progreso.semana().forEachIndexed { i, d ->
                    val hecho = progreso.estudio(d)
                    val futuro = d.isAfter(hoy)
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Almena(hecho, futuro, d == hoy, Modifier.fillMaxWidth().height(64.dp))
                        Text(listOf("L", "M", "X", "J", "V", "S", "D")[i], Modifier.padding(top = 4.dp), fontSize = 13.sp,
                            color = if (d == hoy) Vino else TextoSuave, fontWeight = if (d == hoy) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Anillo(leidas.toFloat() / meta, 56.dp, color = Vino) { Text("$leidas/$meta", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Tinta) }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(if (leidas >= meta) "Meta de la semana cumplida" else "Meta: leer $meta capítulos esta semana",
                        fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (leidas >= meta) Verde else Tinta)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Cambiar meta: ", fontSize = 13.sp, color = TextoSuave)
                        for (n in listOf(2, 3, 5, 7)) Text("$n", Modifier.clip(CircleShape).clickable { cambiaMeta(n) }
                            .background(if (n == meta) OroClaro else Color.Transparent).padding(horizontal = 10.dp, vertical = 4.dp),
                            fontSize = 14.sp, color = if (n == meta) Vino else TextoSuave, fontWeight = if (n == meta) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                for ((n, texto) in listOf(progreso.lecturasLeidas() to "lecturas", progreso.palabrasVistas() to "palabras", progreso.caracteresLeidos() to "caracteres leídos")) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("$n", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Vino, fontFamily = Playfair)
                        Text(texto, fontSize = 12.sp, color = TextoSuave)
                    }
                }
            }
        }
    }
}

/** Pantalla de inicio: tu semana, los cursos y las lecturas, cada uno en su tarjeta. */
@Composable
fun MisCursosPantalla(
    contenido: Contenido, progreso: Progreso, voz: Voz, abrirCurso: () -> Unit, abrirBiblioteca: () -> Unit,
    metaSemanal: Int = 3, cambiaMeta: (Int) -> Unit = {},
) {
    progreso.cambios.intValue
    val lecciones = contenido.curso.lecciones
    val delCurso = contenido.lecturas.lecturas.filter { it.tipo != "biblioteca" }
    val todas = contenido.lecturas.lecturas
    val pendientes = contenido.pendientes(progreso).size
    LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("ChineseWithOri", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Vino, fontFamily = Playfair)
                    Text("Mis cursos", fontSize = 16.sp, color = TextoSuave)
                }
                OriConRacha(progreso.racha())
            }
            SelectorEscritura(Modifier.fillMaxWidth().padding(top = 10.dp))
        }
        item { TarjetaSemana(progreso, metaSemanal, cambiaMeta) }
        if (voz.lista.value == false) item {
            TarjetaBlanca {
                Text("No hay voz en chino en este teléfono. Para escuchar la pronunciación: Ajustes > Sistema > Idioma > Texto a voz > " +
                    "Motor preferido de Google > instalar «Chino (China continental)». Es gratis y funciona sin internet.",
                    Modifier.padding(16.dp), fontSize = 14.sp, color = Vino)
            }
        }
        item {
            TarjetaCurso(
                titulo = nombreCurso(contenido),
                subtitulo = "Curso actual · Lección ${lecciones.maxOfOrNull { it.numero } ?: 0}",
                tono = TonoCurso,
                detalle = "${lecciones.size} lecciones · ${lecciones.sumOf { it.palabras.size }} palabras · ${delCurso.size} lecturas",
                avance = avanceCurso(contenido, progreso),
                aviso = if (pendientes > 0) "$pendientes cosas por repasar hoy" else null,
                abrir = abrirCurso,
            )
        }
        if (todas.isNotEmpty()) item {
            val leidas = todas.count { progreso.leida(it.id) }
            val obras = contenido.obras
            TarjetaCurso(
                titulo = "Lecturas",
                subtitulo = "Novelas, artículos y cursos",
                tono = TonoBiblioteca,
                detalle = "${obras.count { it.seccion == "novela" }} novelas · ${obras.count { it.seccion == "articulo" }} artículos · " +
                    "${obras.count { it.seccion == "curso" }} cursos · $leidas de ${todas.size} leídas",
                avance = null, aviso = null, abrir = abrirBiblioteca,
            )
        }
    }
}
