package com.darlan.chinesewithori.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

// Componentes del diseño: tarjetas blancas, botones vino y dorados, anillos de avance y el banner con montañas de tinta.

val Forma = RoundedCornerShape(20.dp)

/** Tarjeta blanca de esquinas redondeadas y sombra suave. */
@Composable
fun TarjetaBlanca(modifier: Modifier = Modifier, alTocar: (() -> Unit)? = null, contenido: @Composable () -> Unit) {
    Card(modifier.fillMaxWidth().then(if (alTocar != null) Modifier.clip(Forma).clickable(onClick = alTocar) else Modifier),
        shape = Forma, colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) { contenido() }
}

/** Botón principal: vino con letras doradas claras. */
@Composable
fun BotonVino(texto: String, modifier: Modifier = Modifier, icono: ImageVector? = null, enabled: Boolean = true, alTocar: () -> Unit) {
    Button(onClick = alTocar, modifier.heightIn(min = 54.dp), enabled = enabled, shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Vino, contentColor = OroClaro),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)) {
        if (icono != null) { Icon(icono, contentDescription = null, Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)) }
        Text(texto, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

/** Botón de contorno (dorado o vino) sobre fondo crema. */
@Composable
fun BotonContorno(texto: String, modifier: Modifier = Modifier, color: Color = Oro, icono: ImageVector? = null, enabled: Boolean = true, alTocar: () -> Unit) {
    OutlinedButton(onClick = alTocar, modifier.heightIn(min = 50.dp), enabled = enabled, shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.6.dp, if (enabled) color else Linea),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Tinta)) {
        if (icono != null) { Icon(icono, contentDescription = null, Modifier.size(18.dp), tint = if (enabled) color else Linea); Spacer(Modifier.width(6.dp)) }
        Text(texto, fontSize = 15.sp, textAlign = TextAlign.Center, maxLines = 2)
    }
}

/** Anillo de avance (0..1) con algo en el centro. */
@Composable
fun Anillo(avance: Float, tamano: Dp, grosor: Dp = 5.dp, color: Color = Verde, fondo: Color = Color(0xFFE8E2DA), centro: @Composable () -> Unit = {}) {
    Box(Modifier.size(tamano), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val g = grosor.toPx()
            val tl = Offset(g / 2, g / 2); val s = Size(size.width - g, size.height - g)
            drawArc(fondo, -90f, 360f, false, tl, s, style = Stroke(g, cap = StrokeCap.Round))
            if (avance > 0f) drawArc(color, -90f, 360f * avance.coerceIn(0f, 1f), false, tl, s, style = Stroke(g, cap = StrokeCap.Round))
        }
        centro()
    }
}

/** Barra de avance dorada con el porcentaje a la izquierda. */
@Composable
fun BarraAvance(avance: Float, modifier: Modifier = Modifier, color: Color = Oro, conTexto: Boolean = true) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (conTexto) Text("${(avance * 100).toInt()}%", Modifier.width(44.dp), color = color, fontSize = 14.sp)
        Box(Modifier.weight(1f).height(10.dp).clip(CircleShape).background(OroClaro)) {
            Box(Modifier.fillMaxWidth(avance.coerceIn(0f, 1f)).height(10.dp).clip(CircleShape).background(color))
        }
    }
}

/** Cabecera de pantalla: flecha y texto para volver; título centrado opcional. */
@Composable
fun Encabezado(volverTexto: String, volver: () -> Unit, titulo: String? = null, derecha: @Composable () -> Unit = {}) {
    Box(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        TextButton(onClick = volver, Modifier.align(Alignment.CenterStart)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, Modifier.size(22.dp), tint = Vino)
            Spacer(Modifier.width(8.dp))
            Text(volverTexto, color = Vino, fontSize = 18.sp, fontWeight = if (titulo == null) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (titulo != null) Text(titulo, Modifier.align(Alignment.Center), color = Vino, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Box(Modifier.align(Alignment.CenterEnd)) { derecha() }
    }
}

/** Título de sección. */
@Composable
fun Seccion(texto: String, modifier: Modifier = Modifier, color: Color = Tinta) {
    Text(texto, modifier.padding(top = 6.dp), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = color)
}

/** Interruptor Simplificado | Tradicional: cambia toda la app entre chino simplificado y tradicional. */
@Composable
fun SelectorEscritura(modifier: Modifier = Modifier) {
    val e = LocalEscritura.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        Switch(checked = e.tradicional, onCheckedChange = { e.cambia(it) },
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Vino, uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Vino, uncheckedBorderColor = Vino, checkedBorderColor = Vino))
        Spacer(Modifier.width(10.dp))
        Text("简体 Simplificado", Modifier.clickable { e.cambia(false) }, color = if (!e.tradicional) Tinta else Oro,
            fontWeight = if (!e.tradicional) FontWeight.SemiBold else FontWeight.Normal, fontSize = 14.sp, maxLines = 1, softWrap = false)
        Text(" | ", color = TextoSuave, softWrap = false)
        Text("繁體 Tradicional", Modifier.clickable { e.cambia(true) }, color = if (e.tradicional) Tinta else Oro,
            fontWeight = if (e.tradicional) FontWeight.SemiBold else FontWeight.Normal, fontSize = 14.sp, maxLines = 1, softWrap = false)
    }
}

/** Colores de un banner: el tono de la izquierda (donde va el título) y el papel de la derecha (donde están las montañas). */
class TonoBanner(val base: Color, val papel: Color)
val TonoCurso = TonoBanner(Color(0xFF5E1627), Color(0xFFEFE4D3))
val TonoBiblioteca = TonoBanner(Color(0xFF1E4A43), Color(0xFFE6EBE2))

/** Banner con el título en letras doradas y un paisaje de montañas a la tinta a la derecha. */
@Composable
fun BannerMuralla(titulo: String, subtitulo: String, modifier: Modifier = Modifier, tono: TonoBanner = TonoCurso, alto: Dp = 150.dp) {
    Box(modifier.fillMaxWidth().height(alto).clip(RoundedCornerShape(22.dp))
        .background(Brush.horizontalGradient(0f to tono.base, 0.42f to tono.base.copy(alpha = 0.92f), 1f to tono.papel))) {
        Canvas(Modifier.fillMaxSize()) { montanas(tono) }
        // el degradado vuelve a cubrir el arranque de las montañas para que el título se lea bien
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(0f to tono.base, 0.38f to tono.base.copy(alpha = 0.85f), 0.62f to Color.Transparent)))
        Column(Modifier.align(Alignment.CenterStart).padding(horizontal = 22.dp).fillMaxWidth(0.95f)) {
            Text(titulo, color = Color(0xFFE2C27A), fontSize = 30.sp, fontFamily = Playfair, fontStyle = FontStyle.Italic,
                fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitulo, Modifier.fillMaxWidth(0.8f), color = Color.White.copy(alpha = 0.95f), fontSize = 16.sp, lineHeight = 21.sp)
        }
    }
}

/** Cordilleras a la tinta: tres capas, de la más lejana (clara) a la más cercana (oscura), con un sol dorado y niebla. */
internal fun androidx.compose.ui.graphics.drawscope.DrawScope.montanas(tono: TonoBanner) {
    val w = size.width; val h = size.height
    drawCircle(Color(0x55E2C27A), radius = h * 0.16f, center = Offset(w * 0.80f, h * 0.26f))
    fun cordillera(base: Float, alto: Float, picos: List<Pair<Float, Float>>, color: Color, desde: Float) {
        val p = Path(); p.moveTo(w * desde, h)
        p.lineTo(w * desde, h * base)
        var x = desde
        while (x <= 1.0001f) {
            // suma de picos (cada uno con su posición y altura) más una ondulación suave
            var y = 0f
            for ((cx, a) in picos) { val d = (x - cx) / 0.075f; y = maxOf(y, a * (1f / (1f + d * d))) }
            y += 0.03f * sin(x * 60f)
            p.lineTo(w * x, h * (base - alto * y))
            x += 0.004f
        }
        p.lineTo(w, h); p.close()
        drawPath(p, Brush.verticalGradient(0f to color, 1f to color.copy(alpha = 0f), startY = h * (base - alto), endY = h))
    }
    cordillera(0.72f, 0.62f, listOf(0.58f to 0.7f, 0.70f to 1f, 0.86f to 0.8f, 0.97f to 0.9f), Color(0x667A7672), 0.42f)
    cordillera(0.86f, 0.55f, listOf(0.52f to 0.6f, 0.66f to 0.85f, 0.78f to 0.6f, 0.92f to 1f), Color(0x99C29A45), 0.40f)
    cordillera(1.02f, 0.55f, listOf(0.60f to 0.7f, 0.74f to 1f, 0.88f to 0.75f, 1.0f to 0.6f), Color(0xCC2E2A28), 0.45f)
    drawRect(Brush.verticalGradient(0.55f to Color.Transparent, 1f to tono.papel.copy(alpha = 0.55f)))
}

/** Punto de color pequeño (estado de una lección). */
@Composable
fun Punto(color: Color, tamano: Dp = 12.dp) { Box(Modifier.size(tamano).clip(CircleShape).background(color)) }

/** Círculo con el número de la lección, borde dorado. */
@Composable
fun CirculoNumero(numero: Int, tamano: Dp = 52.dp) {
    Box(Modifier.size(tamano).clip(CircleShape).background(Crema).border(3.dp, Oro, CircleShape), contentAlignment = Alignment.Center) {
        Text("$numero", color = Vino, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = Playfair)
    }
}
