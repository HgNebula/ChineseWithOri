package com.darlan.chinesewithori.datos

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf

/** Preferencias de la app (se guardan en el teléfono). */
class Ajustes(private val prefs: Preferencias) {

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

    // ---------- perfil (solo en el teléfono, sin cuenta) ----------
    /** Cómo te llama ORI (vacío = no lo dijiste). */
    val nombre = mutableStateOf(prefs.getString("perfil.nombre", "") ?: "")
    fun ponNombre(v: String) { nombre.value = v.trim().take(24); prefs.edit().putString("perfil.nombre", nombre.value).apply() }
    /** Cuánto chino sabes: 0 = empiezo de cero, 1 = lo básico, 2 = ya leo textos. */
    val nivel = androidx.compose.runtime.mutableIntStateOf(prefs.getInt("perfil.nivel", 0))
    fun ponNivel(n: Int) { nivel.intValue = n; prefs.edit().putInt("perfil.nivel", n).apply() }
    /** Meta diaria: cuántas respuestas (ejercicios o repasos) dar cada día. */
    val metaDiaria = androidx.compose.runtime.mutableIntStateOf(prefs.getInt("perfil.metaDiaria", 20))
    fun ponMetaDiaria(n: Int) { metaDiaria.intValue = n; prefs.edit().putInt("perfil.metaDiaria", n).apply() }

    // ---------- ORI ----------
    /** Ya vio la bienvenida (la primera vez que se abre la app). */
    val bienvenidaVista = mutableStateOf(prefs.getBoolean("ori.bienvenida", false))
    fun ponBienvenidaVista() { bienvenidaVista.value = true; prefs.edit().putBoolean("ori.bienvenida", true).apply() }
    /** Ya terminó (o saltó) el recorrido guiado. */
    val guiaVista = mutableStateOf(prefs.getBoolean("ori.guia", false))
    fun ponGuiaVista(v: Boolean) { guiaVista.value = v; prefs.edit().putBoolean("ori.guia", v).apply() }
    /** La voz de pitidos de ORI cuando habla. */
    val pitidos = si("ori.pitidos", true)

    // ---------- recordatorio diario ----------
    val recordatorio = si("aviso.activo", false)
    /** Hora del recordatorio (0..23). */
    val horaAviso = androidx.compose.runtime.mutableIntStateOf(prefs.getInt("aviso.hora", 20))
    fun ponHoraAviso(h: Int) { horaAviso.intValue = h; prefs.edit().putInt("aviso.hora", h).apply() }

    /** Todas las preferencias, para el respaldo. */
    fun todas(): Map<String, Any?> = prefs.all
    /** Reemplaza las preferencias por las de un respaldo (la app se reinicia después para leerlas). */
    fun reemplaza(valores: Map<String, Any?>) {
        val e = prefs.edit().clear()
        for ((k, v) in valores) when (v) {
            is Boolean -> e.putBoolean(k, v); is Int -> e.putInt(k, v); is Float -> e.putFloat(k, v)
            is Long -> e.putLong(k, v); is String -> e.putString(k, v)
        }
        e.commit()
    }
    fun borraTodo() { prefs.edit().clear().commit() }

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
