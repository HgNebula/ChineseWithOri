package com.darlan.chinesewithori.datos

import android.content.Context
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

/** Preferencias de la app (se guardan en el teléfono). */
class Ajustes(ctx: Context) {
    private val prefs = ctx.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    /** Chino tradicional (繁體) en vez de simplificado (简体) en toda la app: leer, practicar y escribir. */
    val tradicional = mutableStateOf(prefs.getBoolean("tradicional", false))

    fun ponTradicional(si: Boolean) {
        tradicional.value = si
        prefs.edit().putBoolean("tradicional", si).apply()
    }

    /** Última lectura abierta, para «Seguir leyendo». */
    val ultimaLectura = mutableStateOf(prefs.getString("ultimaLectura", null))
    fun ponUltimaLectura(id: String) {
        ultimaLectura.value = id
        prefs.edit().putString("ultimaLectura", id).apply()
    }

    /** Meta semanal: cuántos capítulos leer por semana. */
    val metaSemanal = androidx.compose.runtime.mutableIntStateOf(prefs.getInt("metaSemanal", 3))
    fun ponMeta(n: Int) { metaSemanal.intValue = n; prefs.edit().putInt("metaSemanal", n).apply() }

    val lector = PrefsLector(
        oscuro = si("lector.oscuro", false),
        letra = mutableStateOf(prefs.getFloat("lector.letra", 1f)),
        traduccion = si("lector.traduccion", true),
        claves = si("lector.claves", true),
        gramatica = si("lector.gramatica", false),
        pinyin = si("lector.pinyin", true),
        pinyinDificiles = si("lector.pinyinDificiles", false),
        pantallaEncendida = si("lector.pantalla", true),
        velocidad = mutableStateOf(prefs.getFloat("lector.velocidad", 1f)),
    )

    private fun si(clave: String, porDefecto: Boolean) = Pref(clave, mutableStateOf(prefs.getBoolean(clave, porDefecto)))

    inner class Pref(private val clave: String, private val estado: MutableState<Boolean>) {
        val valor: Boolean get() = estado.value
        fun pon(v: Boolean) { estado.value = v; prefs.edit().putBoolean(clave, v).apply() }
    }

    fun ponLetra(v: Float) { lector.letra.value = v; prefs.edit().putFloat("lector.letra", v).apply() }
    fun ponVelocidad(v: Float) { lector.velocidad.value = v; prefs.edit().putFloat("lector.velocidad", v).apply() }
}

/** Preferencias del lector (como en las apps de lectura graduada). */
class PrefsLector(
    val oscuro: Ajustes.Pref,
    /** Tamaño de letra: 0.85 a 1.4 veces el normal. */
    val letra: MutableState<Float>,
    /** Mostrar la traducción de la frase elegida. */
    val traduccion: Ajustes.Pref,
    /** Resaltar palabras clave (las nuevas del texto). */
    val claves: Ajustes.Pref,
    /** Resaltar puntos de gramática. */
    val gramatica: Ajustes.Pref,
    val pinyin: Ajustes.Pref,
    /** Pinyin solo sobre los caracteres difíciles (los que no están dominados). */
    val pinyinDificiles: Ajustes.Pref,
    val pantallaEncendida: Ajustes.Pref,
    /** Velocidad del audio: 1, 0.75 o 0.5. */
    val velocidad: MutableState<Float>,
)
