package com.darlan.chinesewithori

import com.darlan.chinesewithori.datos.Trazo
import com.darlan.chinesewithori.escritura.P
import com.darlan.chinesewithori.escritura.Reconoce
import com.darlan.chinesewithori.practica.Generador
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

/** Prueba el reconocimiento de trazos con todos los caracteres del contenido (privado si existe, si no el de ejemplo). */
class ReconoceTest {
    private val trazos: Map<String, Trazo> by lazy {
        val privado = File("../../libros-chino/app-contenido/trazos.json")
        val f = if (privado.exists()) privado else File("../contenido-ejemplo/trazos.json")
        Json.decodeFromString(f.readText())
    }
    private fun pts(m: List<List<Int>>) = m.map { P(it[0].toFloat(), it[1].toFloat()) }
    /** Trazo «a mano»: la línea media desplazada, algo más grande o pequeña, con una ondulación suave y un temblor leve. */
    private fun mano(m: List<List<Int>>, r: Random): List<P> {
        val dx = (r.nextFloat() * 2 - 1) * 60f; val dy = (r.nextFloat() * 2 - 1) * 60f
        val escala = 0.85f + r.nextFloat() * 0.3f
        val fase = r.nextFloat() * 6.28f; val amp = 25f + r.nextFloat() * 30f
        val base = Reconoce.remuestrea(pts(m)); val cx = base.map { it.x }.average().toFloat(); val cy = base.map { it.y }.average().toFloat()
        return base.mapIndexed { i, p ->
            val o = amp * kotlin.math.sin(fase + i * 0.35f)
            P(cx + (p.x - cx) * escala + dx + o + (r.nextFloat() * 2 - 1) * 8f, cy + (p.y - cy) * escala + dy - o + (r.nextFloat() * 2 - 1) * 8f)
        }
    }

    @Test fun aceptaTrazosCorrectos() {
        val r = Random(1); var total = 0; var bien = 0
        for ((_, t) in trazos) for (m in t.m) repeat(3) { total++; val x = Reconoce.compara(mano(m, r), m); if (x.bien) bien++ else if (total % 40 == 0) println("  falla: $x") }
        println("correctos aceptados: $bien / $total")
        assertTrue(bien >= total * 0.97)
    }

    @Test fun rechazaAlReves() {
        var total = 0; var rechazados = 0
        for ((_, t) in trazos) for (m in t.m) {
            if (Reconoce.remuestrea(pts(m)).let { it.first().let { a -> it.last().let { b -> Math.hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble()) } } } < 250) continue
            total++; if (!Reconoce.compara(pts(m).reversed(), m).bien) rechazados++
        }
        println("al revés rechazados: $rechazados / $total")
        assertTrue(rechazados >= total * 0.97)
    }

    @Test fun rechazaOtroTrazo() {
        var total = 0; var rechazados = 0
        for ((_, t) in trazos) for (i in t.m.indices) for (j in t.m.indices) if (i != j) {
            total++; if (!Reconoce.compara(pts(t.m[j]), t.m[i]).bien) rechazados++
        }
        println("otro trazo del mismo carácter rechazado: $rechazados / $total")
        assertTrue(rechazados >= total * 0.85)
    }

    @Test fun variantesDeTono() {
        assertEquals(listOf("nī hǎo", "ní hǎo", "nì hǎo", "nǐ hāo", "nǐ háo", "nǐ hào"), Generador.variantesDeTono("nǐ hǎo"))
    }
}
