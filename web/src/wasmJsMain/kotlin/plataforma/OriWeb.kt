package com.darlan.chinesewithori.ori

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import com.darlan.chinesewithori.plataforma.pideMenosMovimiento
import com.darlan.chinesewithori.plataforma.pitaJs
import org.jetbrains.compose.resources.painterResource
import web.recursos.Res
import web.recursos.icono_ori
import web.recursos.ori_feliz
import web.recursos.ori_habla
import web.recursos.ori_parpadea
import web.recursos.ori_piensa
import web.recursos.ori_quieto
import web.recursos.ori_senala
import web.recursos.ori_senala_habla
import kotlin.random.Random

// Gemelo web de plataforma/OriAndroid.kt: las mismas imágenes (copiadas de res/ al compilar) y la misma voz de pitidos.

@Composable
fun pintor(d: Dibujo): Painter = painterResource(
    when (d) {
        Dibujo.OriQuieto -> Res.drawable.ori_quieto
        Dibujo.OriHabla -> Res.drawable.ori_habla
        Dibujo.OriParpadea -> Res.drawable.ori_parpadea
        Dibujo.OriSenala -> Res.drawable.ori_senala
        Dibujo.OriSenalaHabla -> Res.drawable.ori_senala_habla
        Dibujo.OriFeliz -> Res.drawable.ori_feliz
        Dibujo.OriPiensa -> Res.drawable.ori_piensa
        Dibujo.IconoOri -> Res.drawable.icono_ori
    }
)

/** ¿El sistema pide menos movimiento? (prefers-reduced-motion). */
@Composable
fun sinMovimiento(): Boolean = remember { runCatching { pideMenosMovimiento() }.getOrDefault(false) }

/** La voz de ORI: pitidos cortos con tono variable, con Web Audio. */
class Pitidos {
    fun pita(tono: Float = 0.9f + Random.nextFloat() * 0.35f) { runCatching { pitaJs(tono.toDouble()) } }
    fun cierra() {}
}
