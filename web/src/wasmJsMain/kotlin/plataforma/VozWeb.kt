package com.darlan.chinesewithori.voz

import androidx.compose.runtime.mutableStateOf
import com.darlan.chinesewithori.plataforma.buscaVozChinaJs
import com.darlan.chinesewithori.plataforma.callaJs
import com.darlan.chinesewithori.plataforma.hablaJs

/**
 * Gemelo web de voz/Voz.kt: en vez del texto a voz del teléfono usa el del navegador (Web Speech API).
 * Chrome y Edge traen voces chinas; si no hay ninguna, la app lo dice igual que en el teléfono.
 */
class Voz {
    /** null = todavía buscando; true = hay voz china; false = no hay. */
    val lista = mutableStateOf<Boolean?>(null)
    private var alTerminar: (() -> Unit)? = null
    private var turno = 0

    init { runCatching { buscaVozChinaJs { hay -> lista.value = hay } }.onFailure { lista.value = false } }

    fun di(texto: String, lento: Boolean = false, velocidad: Float = 1f, alTerminar: (() -> Unit)? = null) {
        val mio = ++turno
        this.alTerminar = alTerminar
        val ok = runCatching { hablaJs(texto.replace("...", "，"), ((if (lento) 0.6f else 0.9f) * velocidad).toDouble()) { termina(mio) } }.isSuccess
        if (!ok) termina(mio)
    }

    fun calla() { alTerminar = null; runCatching { callaJs() } }

    private fun termina(id: Int) {
        if (id != turno) return
        val f = alTerminar ?: return
        alTerminar = null
        f()
    }

    fun cierra() = calla()
}
