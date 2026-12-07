package com.darlan.chinesewithori.datos

import androidx.compose.runtime.mutableIntStateOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Repaso espaciado tipo Leitner: cada cosa que se aprende (el significado de una palabra, o escribir un carácter) está en una
 * «caja». Acertar la sube de caja y la próxima vez llega más tarde; fallar la devuelve a la caja 0 (repasar hoy mismo).
 * Se guarda en un archivo JSON dentro de la app; no sale del teléfono.
 */
@Serializable
data class Estado(val caja: Int = 0, val proximo: Long = 0, val aciertos: Int = 0, val fallos: Int = 0)

object Clave {
    fun significado(p: Palabra) = "s:" + p.id
    fun escritura(caracter: String) = "e:$caracter"
}

class Progreso(private val archivo: ArchivoTexto) {
    private val json = Json { ignoreUnknownKeys = true }
    private val estados: MutableMap<String, Estado> =
        runCatching { json.decodeFromString<Map<String, Estado>>(archivo.lee()).toMutableMap() }.getOrElse { mutableMapOf() }

    /** Cambia cada vez que se guarda algo, para que la pantalla se vuelva a dibujar. */
    val cambios = mutableIntStateOf(0)

    private fun hoy() = Dia.hoy().epoch

    fun estado(clave: String): Estado? = estados[clave]
    fun visto(clave: String) = clave in estados
    fun toca(clave: String) = estados[clave]?.let { it.proximo <= hoy() } ?: false
    /** Qué tan aprendida está (0 = nada, 1 = dominada) según la caja. */
    fun dominio(clave: String) = ((estados[clave]?.caja ?: 0).toFloat() / CAJA_DOMINADA).coerceAtMost(1f)

    fun responde(clave: String, bien: Boolean) {
        val e = estados[clave] ?: Estado()
        val caja = if (bien) (e.caja + 1).coerceAtMost(DIAS.lastIndex) else 0
        estados[clave] = Estado(
            caja = caja,
            proximo = hoy() + DIAS[caja],
            aciertos = e.aciertos + if (bien) 1 else 0,
            fallos = e.fallos + if (bien) 0 else 1,
        )
        val d = estados[HOY]
        estados[HOY] = if (d != null && d.proximo == hoy()) d.copy(aciertos = d.aciertos + 1) else Estado(proximo = hoy(), aciertos = 1)
        val a = estados[dia(hoy())] ?: Estado(proximo = hoy())
        estados[dia(hoy())] = a.copy(aciertos = a.aciertos + 1)
        guarda()
    }

    /** Palabra consultada al leer: si no se sabía, pasa al repaso de hoy (sin perder su caja). */
    fun consulta(clave: String) {
        val e = estados[clave] ?: Estado()
        estados[clave] = e.copy(proximo = hoy())
        guarda()
    }

    fun leida(lectura: String) = "#leida:$lectura" in estados
    fun marcaLeida(lectura: String, caracteres: Int) {
        if (leida(lectura)) return
        estados["#leida:$lectura"] = Estado(proximo = hoy())
        val a = estados[dia(hoy())] ?: Estado(proximo = hoy())
        estados[dia(hoy())] = a.copy(caja = a.caja + 1)
        val c = estados[CARACTERES] ?: Estado()
        estados[CARACTERES] = c.copy(aciertos = c.aciertos + caracteres)
        guarda()
    }
    /** Quitar la marca de leída (no resta los caracteres contados). */
    fun desmarcaLeida(lectura: String) { if (estados.remove("#leida:$lectura") != null) guarda() }

    /** Obras guardadas en «Mi biblioteca». */
    fun guardada(obra: String) = "#guardada:$obra" in estados
    fun cambiaGuardada(obra: String) {
        if (estados.remove("#guardada:$obra") == null) estados["#guardada:$obra"] = Estado(proximo = hoy())
        guarda()
    }
    fun guardadas() = estados.keys.filter { it.startsWith("#guardada:") }.map { it.removePrefix("#guardada:") }

    fun lecturasLeidas() = estados.keys.count { it.startsWith("#leida:") }
    fun caracteresLeidos() = estados[CARACTERES]?.aciertos ?: 0

    // historial por día: "#dia:<día>" guarda cuántas respuestas se dieron (aciertos) y cuántas lecturas se terminaron (caja)
    private fun dia(d: Long) = "#dia:$d"
    /** Lo hecho un día (null = no se estudió). */
    fun actividad(d: Dia): Estado? = estados[dia(d.toEpochDay())]
    /** Lunes a domingo de esta semana. */
    fun semana(): List<Dia> { val lunes = Dia.hoy().lunes(); return (0L..6L).map { lunes.plusDays(it) } }
    /** ¿Se estudió ese día? Usa el historial y, para los días anteriores a él, la racha guardada. */
    fun estudio(d: Dia): Boolean {
        if (actividad(d) != null) return true
        val r = estados[RACHA] ?: return false
        val e = d.toEpochDay()
        return e <= r.proximo && e > r.proximo - r.caja
    }
    fun leidasSemana() = semana().sumOf { actividad(it)?.caja ?: 0 }
    fun palabrasVistas() = estados.keys.count { it.startsWith("s:") }
    fun palabrasDominadas() = estados.count { it.key.startsWith("s:") && it.value.caja >= CAJA_DOMINADA }

    fun pendientes(): List<String> = estados.filter { !it.key.startsWith("#") && it.value.proximo <= hoy() }.keys.toList()

    /** Cuántas respuestas (de ejercicios o repasos) se dieron hoy. */
    fun hechosHoy(): Int = estados[HOY]?.takeIf { it.proximo == hoy() }?.aciertos ?: 0

    /** Días seguidos estudiando (racha). */
    fun racha(): Int = rachaGuardada()

    /** Todo el progreso como JSON (para el respaldo). */
    fun exporta(): String = json.encodeToString(estados.toMap())
    /** Reemplaza el progreso por el de un respaldo. Lanza un error si el texto no es un progreso válido. */
    fun importa(texto: String) {
        val nuevos = json.decodeFromString<Map<String, Estado>>(texto)
        estados.clear(); estados.putAll(nuevos)
        archivo.escribe(json.encodeToString(estados.toMap())); cambios.intValue++
    }
    fun borraTodo() { estados.clear(); archivo.borra(); cambios.intValue++ }

    private fun guarda() {
        marcaDia()
        archivo.escribe(json.encodeToString(estados.toMap()))
        cambios.intValue++
    }

    // racha: se guarda aparte, en el mismo mapa con una clave especial, para no tener otro archivo
    private fun marcaDia() {
        val r = estados[RACHA] ?: Estado()
        val ultimo = r.proximo
        estados[RACHA] = when {
            ultimo == hoy() -> r
            ultimo == hoy() - 1 -> Estado(caja = r.caja + 1, proximo = hoy())
            else -> Estado(caja = 1, proximo = hoy())
        }
    }
    private fun rachaGuardada(): Int {
        val r = estados[RACHA] ?: return 0
        return if (r.proximo >= hoy() - 1) r.caja else 0
    }

    companion object {
        /** Días hasta el próximo repaso según la caja. */
        val DIAS = longArrayOf(0, 1, 2, 4, 8, 16, 32, 64)
        const val CAJA_DOMINADA = 4
        private const val RACHA = "#racha"
        private const val CARACTERES = "#caracteres"
        private const val HOY = "#hoy"
    }
}
