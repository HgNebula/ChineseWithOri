package com.darlan.chinesewithori.escritura

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import com.darlan.chinesewithori.datos.Trazo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

/**
 * Mirar   = se anima el carácter trazo a trazo (toca para repetir).
 * Guiado  = se ve el carácter en gris y se repasa encima; al fallar se muestra cómo va el trazo.
 * Memoria = cuadrícula vacía; después de 2 fallos en un trazo se muestra la pista.
 */
enum class Modo { Mirar, Guiado, Memoria }

private val TINTA = Color(0xFF2B2B2B)
private val GUIA = Color(0xFFDDD6CC)
private val PISTA = Color(0xFFE57373)
private val BIEN = Color(0xFF2E7D32)
private val REJILLA = Color(0xFFE8B4B0)
private val USUARIO = Color(0xFF1565C0)

@Composable
fun LienzoCaracter(
    trazo: Trazo,
    modo: Modo,
    modifier: Modifier = Modifier,
    /** Se llama al completar el último trazo, con cuántos trazos se fallaron. */
    onTermina: (fallos: Int) -> Unit = {},
    /** Se llama en cada trazo, bien o mal (para sonidos o contadores). */
    onTrazo: (bien: Boolean) -> Unit = {},
) {
    val caminos = remember(trazo) { trazo.s.map { PathParser().parsePathString(it).toPath() } }
    val n = trazo.s.size
    var hechos by remember(trazo, modo) { mutableIntStateOf(0) }
    var fallosTrazo by remember(trazo, modo) { mutableIntStateOf(0) }
    var fallos by remember(trazo, modo) { mutableIntStateOf(0) }
    val tinta = remember(trazo, modo) { mutableStateListOf<Offset>() }
    val relleno = remember(trazo, modo) { Animatable(1f) }
    val pista = remember(trazo, modo) { Animatable(0f) }
    val demo = remember(trazo, modo) { Animatable(0f) }
    var repeticion by remember(trazo, modo) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val termina by rememberUpdatedState(onTermina)
    val avisa by rememberUpdatedState(onTrazo)

    LaunchedEffect(trazo, modo, repeticion) {
        if (modo == Modo.Mirar) {
            demo.snapTo(0f)
            delay(250)
            for (i in 0 until n) {
                demo.animateTo(i + 1f, tween(550, easing = LinearEasing))
                delay(120)
            }
        }
    }

    val gestos = if (modo == Modo.Mirar) Modifier.pointerInput(trazo) { detectTapGestures { repeticion++ } }
    else Modifier.pointerInput(trazo, modo) {
        awaitEachGesture {
            val abajo = awaitFirstDown()
            if (hechos >= n) return@awaitEachGesture
            tinta.clear(); tinta += abajo.position; abajo.consume()
            while (true) {
                val ev = awaitPointerEvent()
                val c = ev.changes.firstOrNull { it.id == abajo.id } ?: break
                if (!c.pressed) break
                tinta += c.position; c.consume()
            }
            val s = size.width / 1024f
            val puntos = tinta.map { P(it.x / s, 900f - it.y / s) }
            val r = Reconoce.compara(puntos, trazo.m[hechos], tolerancia = if (modo == Modo.Guiado) 1.15f else 1f)
            tinta.clear()
            if (r.bien) {
                hechos++; fallosTrazo = 0
                avisa(true)
                scope.launch { relleno.snapTo(0f); relleno.animateTo(1f, tween(260)) }
                if (hechos == n) termina(fallos)
            } else {
                fallosTrazo++; fallos++
                avisa(false)
                if (fallosTrazo >= (if (modo == Modo.Guiado) 1 else 2)) scope.launch {
                    pista.snapTo(0f); pista.animateTo(1f, tween(700, easing = LinearEasing)); delay(400); pista.snapTo(0f)
                }
            }
        }
    }

    Canvas(modifier.aspectRatio(1f).then(gestos)) {
        rejilla()
        val s = size.width / 1024f
        withTransform({ translate(top = 900f * s); scale(s, -s, pivot = Offset.Zero) }) {
            if (modo == Modo.Mirar) {
                caminos.forEach { drawPath(it, GUIA) }
                for (i in 0 until n) {
                    val f = (demo.value - i).coerceIn(0f, 1f)
                    if (f >= 1f) drawPath(caminos[i], TINTA) else if (f > 0f) barrido(caminos[i], trazo.m[i], f, TINTA)
                }
            } else {
                val completo = hechos == n
                if (modo == Modo.Guiado || completo) caminos.forEach { drawPath(it, GUIA) }
                val color = if (completo) (if (fallos == 0) BIEN else TINTA) else TINTA
                for (i in 0 until hechos) {
                    if (i == hechos - 1 && relleno.value < 1f) barrido(caminos[i], trazo.m[i], relleno.value, color)
                    else drawPath(caminos[i], color)
                }
                if (!completo && pista.value > 0f) barrido(caminos[hechos], trazo.m[hechos], pista.value, PISTA)
            }
        }
        if (tinta.size > 1) {
            val p = Path().apply { moveTo(tinta[0].x, tinta[0].y); for (j in 1 until tinta.size) lineTo(tinta[j].x, tinta[j].y) }
            drawPath(p, USUARIO, style = Stroke(width = size.width * 0.035f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        } else if (tinta.size == 1) drawCircle(USUARIO, size.width * 0.018f, tinta[0])
    }
}

/** Cuadrícula 米 de práctica: borde, cruz y diagonales punteadas. */
private fun DrawScope.rejilla() {
    val w = size.width; val g = w * 0.006f
    val punteado = PathEffect.dashPathEffect(floatArrayOf(w * 0.02f, w * 0.015f))
    drawRect(REJILLA, style = Stroke(width = g * 1.5f))
    drawLine(REJILLA, Offset(w / 2, 0f), Offset(w / 2, w), g, pathEffect = punteado)
    drawLine(REJILLA, Offset(0f, w / 2), Offset(w, w / 2), g, pathEffect = punteado)
    drawLine(REJILLA.copy(alpha = .5f), Offset(0f, 0f), Offset(w, w), g, pathEffect = punteado)
    drawLine(REJILLA.copy(alpha = .5f), Offset(w, 0f), Offset(0f, w), g, pathEffect = punteado)
}

/** Pinta una fracción del trazo siguiendo su línea media (como si el pincel avanzara), recortado a la forma del trazo. */
private fun DrawScope.barrido(forma: Path, mediana: List<List<Int>>, fraccion: Float, color: Color) {
    val pts = mediana.map { Offset(it[0].toFloat(), it[1].toFloat()) }
    val tramos = pts.zipWithNext { a, b -> hypot(b.x - a.x, b.y - a.y) }
    var falta = tramos.sum() * fraccion
    val p = Path().apply { moveTo(pts[0].x, pts[0].y) }
    for (i in tramos.indices) {
        if (falta <= 0f) break
        val t = (falta / tramos[i]).coerceAtMost(1f)
        p.lineTo(pts[i].x + (pts[i + 1].x - pts[i].x) * t, pts[i].y + (pts[i + 1].y - pts[i].y) * t)
        falta -= tramos[i]
    }
    clipPath(forma) { drawPath(p, color, style = Stroke(width = 280f, cap = StrokeCap.Round, join = StrokeJoin.Round)) }
}
