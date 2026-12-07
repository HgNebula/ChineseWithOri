package com.darlan.chinesewithori

import com.darlan.chinesewithori.datos.carga
import androidx.test.core.app.ApplicationProvider
import com.darlan.chinesewithori.datos.Clave
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.practica.Ejercicio
import com.darlan.chinesewithori.practica.Generador
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/**
 * Genera sesiones de práctica de todas las lecciones y lecturas, con muchas semillas y en varios estados de progreso,
 * y revisa que cada ejercicio sea válido. Aquí se habría visto el cierre de «Practicar» en la lección 1.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GeneradorTest {
    private val ctx get() = ApplicationProvider.getApplicationContext<android.app.Application>()

    private fun valida(e: Ejercicio, contenido: Contenido, donde: String) {
        when (e) {
            is Ejercicio.Elige -> {
                assertTrue("$donde: ${e.palabra.hanzi} ${e.tipo} sin opciones suficientes ${e.opciones}", e.opciones.size >= 2)
                assertTrue("$donde: respuesta fuera de rango", e.correcta in e.opciones.indices)
                assertTrue("$donde: opciones repetidas ${e.opciones}", e.opciones.distinct().size == e.opciones.size)
            }
            is Ejercicio.Arma -> assertTrue("$donde: faltan fichas para ${e.palabra.hanzi}", e.palabra.caracteres.all { it in e.fichas })
            is Ejercicio.Escribe -> assertTrue("$donde: sin trazos ${e.caracteres}", e.caracteres.isNotEmpty() && e.caracteres.all { it in contenido.trazos })
            is Ejercicio.Presenta -> Unit
            is Ejercicio.Ordena -> {
                assertTrue("$donde: piezas no cuadran", e.piezas.sorted() == e.correcto.sorted() && e.piezas != e.correcto)
            }
            is Ejercicio.Completa -> {
                assertTrue("$donde: hueco con pronombre personal ${e.palabra.hanzi}", !Generador.esPersonal(e.palabra))
                assertTrue("$donde: hueco inválido", e.frase.tokens.getOrNull(e.hueco)?.esPalabra == true)
                assertTrue("$donde: respuesta fuera de rango", e.correcta in e.opciones.indices && e.opciones[e.correcta] == e.frase.tokens[e.hueco].t)
                assertTrue("$donde: opciones repetidas ${e.opciones}", e.opciones.size >= 3 && e.opciones.distinct().size == e.opciones.size)
            }
        }
    }

    private fun recorre(contenido: Contenido) {
        val progreso = Progreso(ctx)
        // tres estados: nada visto, a medias y casi todo dominado
        for (estado in 0..2) {
            if (estado >= 1) contenido.palabras.forEachIndexed { i, p -> if (estado == 2 || i % 2 == 0) repeat(estado * 2) { progreso.responde(Clave.significado(p), true) } }
            for (semilla in 0 until 60) {
                val g = Generador(contenido, progreso, conVoz = semilla % 2 == 0, r = Random(semilla))
                for (l in contenido.curso.lecciones) {
                    g.leccion(l.palabras).forEach { valida(it, contenido, "lección ${l.numero} (estado $estado, semilla $semilla)") }
                    g.escritura(l.palabras).forEach { valida(it, contenido, "escritura ${l.numero}") }
                    val gram = g.gramatica(l.numero)
                    assertTrue("gramática ${l.numero}: muy pocos ejercicios (${gram.size})", gram.size >= 6)
                    gram.forEach { valida(it, contenido, "gramática ${l.numero} (semilla $semilla)") }
                }
                for (lec in contenido.lecturas.lecturas) {
                    val ps = lec.palabras.mapNotNull { contenido.palabra(it) }
                    if (ps.isNotEmpty()) g.leccion(ps).forEach { valida(it, contenido, "lectura ${lec.id}") }
                }
                g.repaso().forEach { valida(it, contenido, "repaso") }
            }
        }
    }

    @Test fun todasLasSesionesSonValidas() = recorre(Contenido.carga(ctx))

    @Test fun tambienEnTradicional() = recorre(Contenido.carga(ctx).enTradicional())
}
