package com.darlan.chinesewithori.datos

import com.darlan.chinesewithori.plataforma.lsBorra
import com.darlan.chinesewithori.plataforma.lsClaves
import com.darlan.chinesewithori.plataforma.lsGuarda
import com.darlan.chinesewithori.plataforma.lsLee

// Gemelo web de plataforma/DatosAndroid.kt: todo se guarda en el localStorage del navegador.

/** Prefijo de todo lo que guarda la demo (así «Restablecer demo» borra solo lo suyo). */
const val PREFIJO = "cwo."

/**
 * Las mismas funciones que SharedPreferences, sobre localStorage. Cada valor se guarda con su tipo delante
 * («b:true», «i:3», «f:1.0», «l:5», «s:texto») para devolverlo igual en [all] (lo usa el respaldo).
 */
class Preferencias(nombre: String) {
    private val prefijo = "$PREFIJO$nombre."
    private fun crudo(k: String) = lsLee(prefijo + k)

    fun getBoolean(k: String, d: Boolean) = crudo(k)?.takeIf { it.startsWith("b:") }?.let { it.drop(2) == "true" } ?: d
    fun getInt(k: String, d: Int) = crudo(k)?.takeIf { it.startsWith("i:") }?.drop(2)?.toIntOrNull() ?: d
    fun getFloat(k: String, d: Float) = crudo(k)?.takeIf { it.startsWith("f:") }?.drop(2)?.toFloatOrNull() ?: d
    fun getLong(k: String, d: Long) = crudo(k)?.takeIf { it.startsWith("l:") }?.drop(2)?.toLongOrNull() ?: d
    fun getString(k: String, d: String?): String? = crudo(k)?.takeIf { it.startsWith("s:") }?.drop(2) ?: d

    val all: Map<String, Any?>
        get() = claves().associate { k ->
            val v = crudo(k) ?: ""
            k to when (v.take(2)) {
                "b:" -> v.drop(2) == "true"; "i:" -> v.drop(2).toIntOrNull(); "f:" -> v.drop(2).toFloatOrNull()
                "l:" -> v.drop(2).toLongOrNull(); else -> v.drop(2)
            }
        }

    private fun claves() = lsClaves(prefijo).split('\u0001').filter { it.isNotEmpty() }.map { it.removePrefix(prefijo) }

    fun edit() = Editor()

    inner class Editor {
        private val cambios = LinkedHashMap<String, String?>()
        private var limpia = false
        fun putBoolean(k: String, v: Boolean): Editor { cambios[k] = "b:$v"; return this }
        fun putInt(k: String, v: Int): Editor { cambios[k] = "i:$v"; return this }
        fun putFloat(k: String, v: Float): Editor { cambios[k] = "f:$v"; return this }
        fun putLong(k: String, v: Long): Editor { cambios[k] = "l:$v"; return this }
        fun putString(k: String, v: String?): Editor { cambios[k] = v?.let { "s:$it" }; return this }
        fun clear(): Editor { limpia = true; return this }
        fun apply() {
            if (limpia) for (k in claves()) lsBorra(prefijo + k)
            for ((k, v) in cambios) if (v == null) lsBorra(prefijo + k) else lsGuarda(prefijo + k, v)
        }
        fun commit(): Boolean { apply(); return true }
    }
}

/** Un «archivo» de texto: una clave de localStorage. */
class ArchivoTexto(nombre: String) {
    private val clave = PREFIJO + nombre
    fun lee(): String = lsLee(clave) ?: error("no existe")
    fun escribe(texto: String) = lsGuarda(clave, texto)
    fun borra() = lsBorra(clave)
}
