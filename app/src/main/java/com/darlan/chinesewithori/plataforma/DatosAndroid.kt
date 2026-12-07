package com.darlan.chinesewithori.datos

import android.content.Context
import android.content.SharedPreferences
import java.io.File

/** Dónde se guardan los ajustes: en Android, las SharedPreferences de siempre (en la web, localStorage). */
typealias Preferencias = SharedPreferences

/** Un archivo de texto de la app (en la web, una clave de localStorage). */
class ArchivoTexto(private val archivo: File) {
    fun lee(): String = archivo.readText()
    fun escribe(texto: String) = archivo.writeText(texto)
    fun borra() { archivo.delete() }
}

fun Ajustes(ctx: Context) = Ajustes(ctx.getSharedPreferences("ajustes", Context.MODE_PRIVATE))

fun Progreso(ctx: Context) = Progreso(ArchivoTexto(File(ctx.filesDir, "progreso.json")))

/** Lee el contenido de assets/ (el del club o el de ejemplo, según la edición). */
fun Contenido.Companion.carga(ctx: Context): Contenido {
    fun lee(n: String) = ctx.assets.open(n).bufferedReader().use { it.readText() }
    return desde(curso = lee("curso.json"), trazos = lee("trazos.json"), lecturas = runCatching { lee("lecturas.json") }.getOrNull())
}
