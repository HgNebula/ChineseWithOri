package com.darlan.chinesewithori.datos

import com.darlan.chinesewithori.plataforma.hoyEpoch

/**
 * Un día del calendario, guardado como días desde el 1 de enero de 1970. Reemplaza a java.time.LocalDate para que el mismo
 * código sirva en la versión web; los nombres de los métodos son los de LocalDate.
 */
data class Dia(val epoch: Long) : Comparable<Dia> {
    fun toEpochDay(): Long = epoch
    fun plusDays(n: Long) = Dia(epoch + n)
    fun isAfter(otro: Dia) = epoch > otro.epoch
    /** 0 = lunes … 6 = domingo (el 1-1-1970 fue jueves). */
    val diaSemana: Int get() = (((epoch + 3) % 7 + 7) % 7).toInt()
    /** El lunes de su semana. */
    fun lunes() = Dia(epoch - diaSemana)
    override fun compareTo(other: Dia) = epoch.compareTo(other.epoch)

    /** AAAA-MM-DD (algoritmo de calendario civil de Howard Hinnant). */
    override fun toString(): String {
        val z = epoch + 719468
        val era = (if (z >= 0) z else z - 146096) / 146097
        val doe = z - era * 146097
        val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
        val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
        val mp = (5 * doy + 2) / 153
        val d = doy - (153 * mp + 2) / 5 + 1
        val m = if (mp < 10) mp + 3 else mp - 9
        val y = yoe + era * 400 + if (m <= 2) 1 else 0
        return "$y-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
    }

    companion object {
        fun hoy() = Dia(hoyEpoch())
    }
}
