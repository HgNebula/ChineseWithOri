package com.darlan.chinesewithori.datos

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement

/**
 * Copia de seguridad en un archivo .json que la persona guarda donde quiera (Descargas, Drive, correo…).
 * Lleva el progreso y los ajustes; sirve para pasar el progreso a otro teléfono sin cuentas ni servidores.
 */
@Serializable
data class Respaldo(
    val app: String = APP,
    val version: Int = 1,
    /** Fecha de la copia (AAAA-MM-DD). */
    val fecha: String = "",
    val progreso: JsonElement,
    val ajustes: List<Valor> = emptyList(),
) {
    /** Una preferencia con su tipo, para restaurarla igual (en JSON un 3 podría ser Int, Long o Float). */
    @Serializable
    data class Valor(val clave: String, val tipo: String, val valor: String)

    companion object {
        const val APP = "ChineseWithOri"
        private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

        fun crea(progreso: Progreso, ajustes: Ajustes, fecha: String): String {
            val valores = ajustes.todas().mapNotNull { (k, v) ->
                when (v) {
                    is Boolean -> Valor(k, "b", v.toString()); is Int -> Valor(k, "i", v.toString())
                    is Float -> Valor(k, "f", v.toString()); is Long -> Valor(k, "l", v.toString())
                    is String -> Valor(k, "s", v); else -> null
                }
            }
            return json.encodeToString(Respaldo(fecha = fecha, progreso = json.parseToJsonElement(progreso.exporta()), ajustes = valores))
        }

        /** Lee un respaldo; lanza IllegalArgumentException con un mensaje para la persona si no sirve. */
        fun lee(texto: String): Respaldo {
            val r = runCatching { json.decodeFromString<Respaldo>(texto) }.getOrElse { throw IllegalArgumentException("El archivo no es una copia de ChineseWithOri.") }
            require(r.app == APP) { "El archivo no es una copia de ChineseWithOri." }
            return r
        }

        /** Restaura el progreso y los ajustes (después hay que reiniciar la pantalla para que se lean los ajustes). */
        fun restaura(r: Respaldo, progreso: Progreso, ajustes: Ajustes) {
            progreso.importa(r.progreso.toString())
            ajustes.reemplaza(r.ajustes.associate { v ->
                v.clave to when (v.tipo) {
                    "b" -> v.valor.toBoolean(); "i" -> v.valor.toIntOrNull(); "f" -> v.valor.toFloatOrNull()
                    "l" -> v.valor.toLongOrNull(); else -> v.valor
                }
            })
        }
    }
}
