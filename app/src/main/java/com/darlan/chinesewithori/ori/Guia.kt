package com.darlan.chinesewithori.ori

import com.darlan.chinesewithori.plataforma.AlVolver
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.ui.Oro
import com.darlan.chinesewithori.ui.OroClaro
import com.darlan.chinesewithori.ui.Tinta
import com.darlan.chinesewithori.ui.TextoSuave
import com.darlan.chinesewithori.ui.Vino
import kotlinx.coroutines.delay

/**
 * Un paso del recorrido guiado.
 * - [texto]: lo que dice ORI (admite **negrita**; «{nombre}» se cambia por el nombre del perfil).
 * - [objetivo]: qué resaltar (el id que la pantalla marcó con Modifier.objetivo); null = ORI habla sin resaltar nada.
 * - [antes]: prepara la pantalla (por ejemplo, ir al curso). Se llama al llegar al paso, también al volver atrás.
 * - [alTocar]: si no es null, el paso pide tocar lo resaltado: al tocarlo (o «Siguiente») se hace esto y se avanza.
 */
class Paso(
    val texto: String,
    val objetivo: String? = null,
    val pose: Pose = if (objetivo != null) Pose.Senala else Pose.Normal,
    val antes: (() -> Unit)? = null,
    val alTocar: (() -> Unit)? = null,
)

/** Estado del recorrido: los pasos, en cuál va, y dónde está cada parte de la pantalla que se puede resaltar. */
class Guia {
    /** Posición en pantalla (coordenadas de la raíz) de cada parte marcada con Modifier.objetivo. */
    val objetivos = mutableStateMapOf<String, Rect>()
    var pasos by mutableStateOf<List<Paso>>(emptyList()); private set
    var indice by mutableIntStateOf(-1); private set
    val activa get() = indice in pasos.indices
    val paso get() = pasos.getOrNull(indice)
    /** El objetivo del paso actual (las pantallas lo miran para desplazarse hasta él). */
    val objetivoActual get() = paso?.objetivo
    /** Se llama al terminar: completo = llegó al final (false = lo cerró antes). */
    var alTerminar: (Boolean) -> Unit = {}

    fun empieza(pasos: List<Paso>, desde: Int = 0) { this.pasos = pasos; ir(desde) }
    fun ir(i: Int) {
        if (i !in pasos.indices) { termina(i >= pasos.size); return }
        indice = i; pasos[i].antes?.invoke()
    }
    fun siguiente() { val p = paso ?: return; p.alTocar?.invoke(); ir(indice + 1) }
    fun atras() { if (indice > 0) ir(indice - 1) }
    fun termina(completo: Boolean) { if (indice == -1) return; indice = -1; alTerminar(completo) }
}

val LocalGuia = staticCompositionLocalOf { Guia() }

/** El velo oscuro del recorrido. */
private val Sombra = Color(0xB8180A10)

/** Marca una parte de la pantalla para que el recorrido pueda resaltarla. */
fun Modifier.objetivo(id: String): Modifier = composed {
    val guia = LocalGuia.current
    DisposableEffect(id) { onDispose { guia.objetivos.remove(id) } }
    onGloballyPositioned { guia.objetivos[id] = it.boundsInRoot() }
}

/** **negrita** a AnnotatedString; desde [visibles] en adelante el texto va transparente (así el globo no cambia de tamaño al escribir). */
internal fun conNegritas(texto: String, visibles: Int = Int.MAX_VALUE): AnnotatedString = buildAnnotatedString {
    var negrita = false; var n = 0
    for (parte in texto.split("**")) {
        for (c in parte) {
            val estilo = SpanStyle(fontWeight = if (negrita) FontWeight.Bold else null, color = if (n >= visibles) Color.Transparent else Color.Unspecified)
            withStyle(estilo) { append(c) }; n++
        }
        negrita = !negrita
    }
}
internal fun largoSinMarcas(texto: String) = texto.replace("**", "").length

/**
 * La capa del recorrido, encima de toda la app: oscurece la pantalla menos lo resaltado (con borde dorado) y pone a ORI con su
 * globo de texto en la mitad con más espacio libre. Tapa los toques al resto de la app; en un paso de «toca aquí», tocar lo
 * resaltado avanza.
 */
@Composable
fun CapaGuia(guia: Guia, nombre: String, pitidos: Pitidos?) {
    val paso = guia.paso ?: return
    AlVolver { guia.termina(false) }
    val texto = paso.texto.replace("{nombre}", nombre.ifBlank { "" }).replace(" ,", ",").replace("  ", " ").replace(", !", "!")
    val largo = largoSinMarcas(texto)
    val rapido = sinMovimiento()
    var visibles by remember(guia.indice) { mutableIntStateOf(if (rapido) Int.MAX_VALUE else 0) }
    LaunchedEffect(guia.indice) {
        val limpio = texto.replace("**", "")
        while (visibles < largo) {
            delay(24); visibles++
            if (visibles % 3 == 0 && limpio.getOrNull(visibles - 1)?.isLetter() == true) pitidos?.pita()
        }
    }
    val hablando = visibles < largo

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val densidad = androidx.compose.ui.platform.LocalDensity.current
        val alto = with(densidad) { maxHeight.toPx() }; val ancho = with(densidad) { maxWidth.toPx() }
        val margen = with(densidad) { 8.dp.toPx() }
        val radio = with(densidad) { 18.dp.toPx() }
        val grosor = with(densidad) { 3.dp.toPx() }
        val hueco = paso.objetivo?.let { guia.objetivos[it] }?.inflate(margen)
            ?.let { Rect(it.left.coerceAtLeast(margen / 2), it.top.coerceAtLeast(margen / 2), it.right.coerceAtMost(ancho - margen / 2), it.bottom.coerceAtMost(alto - margen / 2)) }
        val centro = Rect(ancho / 2, alto / 2, ancho / 2, alto / 2)
        val rect by animateRectAsState(hueco ?: (centro), label = "hueco")
        val visible by animateFloatAsState(if (hueco != null) 1f else 0f, label = "visible")
        Canvas(Modifier.fillMaxSize()
            .pointerInput(paso, hueco) { detectTapGestures { p -> if (paso.alTocar != null && hueco?.contains(p) == true) guia.siguiente() } }) {
            // la pantalla oscurecida con el hueco recortado (par-impar). Sin BlendMode.Clear ni capa aparte: en la versión web
            // con GPU eso borraba también lo que va encima (el texto del globo).
            if (visible > 0.01f) {
                val sombra = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(Offset.Zero, size))
                    addRoundRect(RoundRect(rect, CornerRadius(radio)))
                }
                if (visible < 1f) drawRect(Sombra, alpha = 1f - visible)
                drawPath(sombra, Sombra, alpha = visible)
                drawRoundRect(Oro, rect.topLeft, rect.size, CornerRadius(radio), style = Stroke(grosor), alpha = visible)
            } else drawRect(Sombra)
        }
        // ORI y el globo van en la mitad con más espacio libre (arriba si lo resaltado está abajo)
        val arriba = hueco != null && hueco.top > alto - hueco.bottom
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp), contentAlignment = if (arriba) Alignment.TopCenter else Alignment.BottomCenter) {
            Row(verticalAlignment = Alignment.Bottom) {
                OriFigura(paso.pose, Modifier.width(78.dp), hablando = hablando, salto = guia.indice + 1)
                Spacer(Modifier.width(4.dp))
                Globo(Modifier.weight(1f).padding(bottom = 18.dp), texto, visibles, alCompletar = { visibles = Int.MAX_VALUE }) {
                    Column {
                        if (paso.alTocar != null) Text("Toca lo resaltado o pulsa «Siguiente».", fontSize = 12.sp, color = TextoSuave,
                            modifier = Modifier.padding(top = 6.dp))
                        // dos filas: en una sola, en pantallas angostas «Siguiente» se quedaba sin espacio (botón vacío)
                        Row(Modifier.fillMaxWidth().padding(top = 6.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { guia.termina(false) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) { Text("Saltar", color = TextoSuave, fontSize = 14.sp) }
                            Spacer(Modifier.weight(1f))
                            Text("${guia.indice + 1}/${guia.pasos.size}", fontSize = 12.sp, color = TextoSuave)
                        }
                        Row(Modifier.fillMaxWidth().padding(end = 6.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (guia.indice > 0) TextButton(onClick = { guia.atras() }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 8.dp)) { Text("Atrás", color = Vino, fontSize = 14.sp) }
                            Spacer(Modifier.width(6.dp))
                            Button(onClick = { if (hablando) visibles = Int.MAX_VALUE else guia.siguiente() }, Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Vino, contentColor = OroClaro),
                                shape = RoundedCornerShape(14.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                                Text(if (guia.indice == guia.pasos.lastIndex) "Listo" else "Siguiente", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Globo de diálogo blanco con borde dorado; tocarlo muestra el texto completo de una vez. */
@Composable
fun Globo(modifier: Modifier, texto: String, visibles: Int, alCompletar: () -> Unit, abajo: @Composable () -> Unit = {}) {
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(Color.White).border(BorderStroke(2.dp, Oro), RoundedCornerShape(18.dp))
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = alCompletar)
        .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 4.dp).heightIn(min = 60.dp)) {
        Text(conNegritas(texto, visibles), Modifier.padding(end = 6.dp).semantics { liveRegion = LiveRegionMode.Polite },
            fontSize = 16.sp, lineHeight = 22.sp, color = Tinta)
        abajo()
    }
}

/**
 * Cuando alguien vuelve a la demo (ya pasó la bienvenida), ORI pregunta si quiere el recorrido otra vez.
 * responde(true) = sí, guíame; responde(false) = no, gracias (o tocar fuera / atrás).
 */
@Composable
fun CapaVuelta(nombre: String, pitidos: Pitidos?, responde: (Boolean) -> Unit) {
    AlVolver { responde(false) }
    val quien = nombre.trim().let { if (it.isEmpty()) "" else ", $it" }
    val texto = "¡Veo que has vuelto$quien! ¿Quieres que te guíe otra vez por la app?"
    val largo = largoSinMarcas(texto)
    val rapido = sinMovimiento()
    var visibles by remember { mutableIntStateOf(if (rapido) Int.MAX_VALUE else 0) }
    LaunchedEffect(Unit) {
        delay(350)
        while (visibles < largo) { delay(24); visibles++; if (visibles % 3 == 0 && texto.getOrNull(visibles - 1)?.isLetter() == true) pitidos?.pita() }
    }
    Box(Modifier.fillMaxSize().background(Sombra)
        .pointerInput(Unit) { detectTapGestures { responde(false) } }) {
        Box(Modifier.fillMaxSize().safeDrawingPadding().padding(12.dp), contentAlignment = Alignment.BottomCenter) {
            Row(verticalAlignment = Alignment.Bottom) {
                OriFigura(Pose.Feliz, Modifier.width(78.dp), hablando = visibles < largo, salto = 1)
                Spacer(Modifier.width(4.dp))
                Globo(Modifier.weight(1f).padding(bottom = 18.dp), texto, visibles, alCompletar = { visibles = Int.MAX_VALUE }) {
                    // uno debajo del otro: en pantallas angostas, lado a lado se cortaba «Sí, guíame»
                    Column(Modifier.fillMaxWidth().padding(top = 8.dp, end = 6.dp, bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(onClick = { responde(true) }, Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Vino, contentColor = OroClaro),
                            shape = RoundedCornerShape(14.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 14.dp, vertical = 6.dp)) {
                            Text("Sí, guíame", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(onClick = { responde(false) }) { Text("No, gracias", color = TextoSuave, fontSize = 14.sp) }
                    }
                }
            }
        }
    }
}
