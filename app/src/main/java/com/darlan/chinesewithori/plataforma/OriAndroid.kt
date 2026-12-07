package com.darlan.chinesewithori.ori

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.darlan.chinesewithori.R
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** La imagen de cada dibujo (en Android, de res/drawable). */
@Composable
fun pintor(d: Dibujo): Painter = painterResource(
    when (d) {
        Dibujo.OriQuieto -> R.drawable.ori_quieto
        Dibujo.OriHabla -> R.drawable.ori_habla
        Dibujo.OriParpadea -> R.drawable.ori_parpadea
        Dibujo.OriSenala -> R.drawable.ori_senala
        Dibujo.OriSenalaHabla -> R.drawable.ori_senala_habla
        Dibujo.OriFeliz -> R.drawable.ori_feliz
        Dibujo.OriPiensa -> R.drawable.ori_piensa
        Dibujo.IconoOri -> R.drawable.icono_ori
    }
)

/** ¿El sistema pide quitar las animaciones? (Ajustes > Accesibilidad > Quitar animaciones). */
@Composable
fun sinMovimiento(): Boolean {
    val ctx = LocalContext.current
    return remember { runCatching { Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }.getOrDefault(false) }
}

/**
 * La voz de ORI: pitidos cortos con tono variable (como en los juegos retro), igual que en las demos web.
 * Se genera una onda cuadrada suave una sola vez y se reproduce a distintas velocidades para cambiar el tono.
 */
class Pitidos {
    private val tasa = 22050
    private val muestras = ShortArray(tasa * 45 / 1000).also { s ->
        for (i in s.indices) {
            val t = i / tasa.toDouble()
            val onda = if (sin(2 * PI * 520 * t) >= 0) 1.0 else -1.0
            val envolvente = (1.0 - i / s.size.toDouble()).let { it * it }
            s[i] = (onda * envolvente * 0.16 * Short.MAX_VALUE).toInt().toShort()
        }
    }
    private val pista: AudioTrack? = runCatching {
        AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(tasa)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(muestras.size * 2).setTransferMode(AudioTrack.MODE_STATIC).build()
            .also { it.write(muestras, 0, muestras.size) }
    }.getOrNull()

    /** Un pitido; tono 1 = normal, más alto = más agudo. */
    fun pita(tono: Float = 0.9f + Random.nextFloat() * 0.35f) {
        val p = pista ?: return
        runCatching {
            if (p.playState == AudioTrack.PLAYSTATE_PLAYING) p.stop()
            p.reloadStaticData(); p.playbackRate = (tasa * tono).toInt(); p.play()
        }
    }

    fun cierra() { runCatching { pista?.release() } }
}
