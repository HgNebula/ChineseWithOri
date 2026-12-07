package com.darlan.chinesewithori.ori

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Las imágenes de la app. Salen de herramientas/ori-dibujo.js (`node herramientas/ori-poses.mjs`): el mismo dibujo del
 * portafolio y de las demos, con ropa tradicional china. Cada plataforma las carga a su modo con [pintor]
 * (plataforma/OriAndroid.kt en el teléfono, su gemelo en la versión web).
 */
enum class Dibujo { OriQuieto, OriHabla, OriParpadea, OriSenala, OriSenalaHabla, OriFeliz, OriPiensa, IconoOri }

/** ORI, la mascota, con su traje Tang vino (唐装). */
enum class Pose(val quieto: Dibujo, val habla: Dibujo) {
    Normal(Dibujo.OriQuieto, Dibujo.OriHabla),
    /** Con el brazo arriba, señalando. */
    Senala(Dibujo.OriSenala, Dibujo.OriSenalaHabla),
    /** Celebra con los dos brazos arriba. */
    Feliz(Dibujo.OriFeliz, Dibujo.OriFeliz),
    Piensa(Dibujo.OriPiensa, Dibujo.OriPiensa),
}

/**
 * ORI de cuerpo entero (proporción 4:5). Respira, parpadea de vez en cuando, mueve la boca mientras [hablando] y da un saltito
 * cada vez que cambia [salto]. [espejo] lo voltea (para que señale hacia el otro lado).
 */
@Composable
fun OriFigura(pose: Pose, modifier: Modifier = Modifier, hablando: Boolean = false, espejo: Boolean = false, salto: Int = 0) {
    val quieto = sinMovimiento()
    val densidad = LocalDensity.current
    var bocaAbierta by remember { mutableStateOf(false) }
    var parpadea by remember { mutableStateOf(false) }
    LaunchedEffect(hablando) {
        bocaAbierta = false
        while (hablando) { delay(120); bocaAbierta = !bocaAbierta }
        bocaAbierta = false
    }
    LaunchedEffect(Unit) {
        while (true) { delay(2600L + Random.nextLong(2200)); parpadea = true; delay(140); parpadea = false }
    }
    val respira = if (quieto) 0f else rememberInfiniteTransition(label = "respira")
        .animateFloat(0f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "respira").value
    val brinco = remember { Animatable(0f) }
    LaunchedEffect(salto) {
        if (salto == 0 || quieto) return@LaunchedEffect
        brinco.animateTo(-14f, tween(130)); brinco.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
    }
    val imagen = when {
        bocaAbierta -> pose.habla
        parpadea && pose == Pose.Normal && !hablando -> Dibujo.OriParpadea
        else -> pose.quieto
    }
    Image(pintor(imagen), contentDescription = "ORI", modifier = modifier.aspectRatio(4f / 5f).graphicsLayer {
        translationY = with(densidad) { (brinco.value - respira * 1.5f).dp.toPx() }
        scaleY = 1f + respira * 0.012f
        if (espejo) scaleX = -1f
        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0.95f)
    })
}
