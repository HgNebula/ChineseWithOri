package com.darlan.chinesewithori.escritura

import kotlin.math.hypot

/** Punto en coordenadas del carácter (cuadro de 1024, y hacia arriba como en Make Me a Hanzi). */
data class P(val x: Float, val y: Float)

/**
 * ¿El trazo que dibujó el usuario corresponde al trazo esperado? Se compara con la «línea media» del trazo:
 * mismo recorrido (distancia media punto a punto), mismo inicio y final (o sea, la dirección correcta) y un largo parecido.
 */
object Reconoce {
    private const val MUESTRAS = 24

    data class Resultado(val bien: Boolean, val distancia: Float, val inicio: Float, val fin: Float, val proporcion: Float)

    fun compara(usuario: List<P>, mediana: List<List<Int>>, tolerancia: Float = 1f): Resultado {
        val m = mediana.map { P(it[0].toFloat(), it[1].toFloat()) }
        val u = if (usuario.size == 1) listOf(usuario[0], usuario[0]) else usuario
        if (u.isEmpty() || m.isEmpty()) return Resultado(false, Float.MAX_VALUE, 0f, 0f, 0f)
        // el largo del dedo se mide suavizado: el temblor de la mano no debe contar como recorrido
        val lu = largo(suaviza(u)); val lm = largo(m)
        val ru = remuestrea(u); val rm = remuestrea(m)
        val dist = ru.indices.map { d(ru[it], rm[it]) }.average().toFloat()
        val ini = d(u.first(), m.first()); val fin = d(u.last(), m.last())
        val prop = (lu + 1f) / (lm + 1f)
        // trazos cortos (puntos 丶): basta con que caiga cerca, sin exigir largo
        val corto = lm < 180f
        val bien = if (corto)
            dist < 190f * tolerancia && lu < 450f * tolerancia
        else
            dist < 165f * tolerancia && ini < 260f * tolerancia && fin < 260f * tolerancia && prop in (0.35f / tolerancia)..(2.6f * tolerancia)
        return Resultado(bien, dist, ini, fin, prop)
    }

    /** Media móvil de 5 puntos sobre el trazo remuestreado. */
    private fun suaviza(ps: List<P>): List<P> {
        val r = remuestrea(ps)
        return r.indices.map { i -> val v = r.subList((i - 2).coerceAtLeast(0), (i + 3).coerceAtMost(r.size)); P(v.map { it.x }.average().toFloat(), v.map { it.y }.average().toFloat()) }
    }

    private fun d(a: P, b: P) = hypot(a.x - b.x, a.y - b.y)
    private fun largo(ps: List<P>) = ps.zipWithNext { a, b -> d(a, b) }.sum()

    /** Reparte MUESTRAS puntos a igual distancia a lo largo del recorrido. */
    fun remuestrea(ps: List<P>): List<P> {
        val total = largo(ps)
        if (total == 0f) return List(MUESTRAS) { ps.first() }
        val paso = total / (MUESTRAS - 1)
        val out = mutableListOf(ps.first())
        var falta = paso
        for (i in 1 until ps.size) {
            var a = ps[i - 1]; val b = ps[i]
            var seg = d(a, b)
            while (seg >= falta && out.size < MUESTRAS) {
                val t = falta / seg
                a = P(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
                out += a
                seg -= falta
                falta = paso
            }
            falta -= seg
        }
        while (out.size < MUESTRAS) out += ps.last()
        return out
    }
}
