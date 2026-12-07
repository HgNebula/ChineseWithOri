package com.darlan.chinesewithori.voz

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.mutableStateOf
import java.util.Locale

/**
 * Pronunciación con el texto a voz del propio teléfono (gratis y sin internet si la voz china está descargada:
 * Ajustes → Idioma → Texto a voz → Motor de Google → instalar «Chino (China continental)»).
 */
class Voz(ctx: Context) {
    /** null = todavía arrancando; true = hay voz china; false = falta instalarla. */
    val lista = mutableStateOf<Boolean?>(null)
    private var tts: TextToSpeech? = null
    private val principal = Handler(Looper.getMainLooper())
    private var alTerminar: (() -> Unit)? = null
    private var turno = 0

    init {
        tts = TextToSpeech(ctx.applicationContext) { estado ->
            val t = tts
            lista.value = if (estado == TextToSpeech.SUCCESS && t != null) {
                val r = t.setLanguage(Locale.SIMPLIFIED_CHINESE)
                r != TextToSpeech.LANG_MISSING_DATA && r != TextToSpeech.LANG_NOT_SUPPORTED
            } else false
            t?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onDone(id: String?) = termina(id)
                @Deprecated("Deprecated in Java") override fun onError(id: String?) = termina(id)
                override fun onError(id: String?, codigo: Int) = termina(id)
            })
        }
    }

    /**
     * lento = para escuchar bien cada tono; velocidad = 1 normal, 0.75 o 0.5 más despacio (el lector la elige).
     * alTerminar se llama al acabar de hablar (no si otra frase la interrumpe).
     */
    fun di(texto: String, lento: Boolean = false, velocidad: Float = 1f, alTerminar: (() -> Unit)? = null) {
        val t = tts ?: run { alTerminar?.invoke(); return }
        t.setSpeechRate((if (lento) 0.6f else 0.9f) * velocidad)
        this.alTerminar = alTerminar
        t.speak(texto.replace("...", "，"), TextToSpeech.QUEUE_FLUSH, null, "f" + (++turno))
    }

    fun calla() { alTerminar = null; tts?.stop() }

    private fun termina(id: String?) {
        if (id != "f$turno") return
        val f = alTerminar ?: return
        alTerminar = null
        principal.post(f)
    }

    fun cierra() { tts?.shutdown(); tts = null }
}
