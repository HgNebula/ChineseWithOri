package com.darlan.chinesewithori

import com.darlan.chinesewithori.ori.Faq
import com.darlan.chinesewithori.ori.PREGUNTAS_APP
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** El bot de preguntas de ORI responde lo esperado a preguntas escritas de distintas formas, y no inventa. */
class PreguntasTest {
    private fun responde(pregunta: String): String? {
        val r = Faq.busca(PREGUNTAS_APP, pregunta)
        return if (r.puntaje >= Faq.UMBRAL) r.mejor?.preguntas?.first() else null
    }

    @Test fun preguntasDeLaApp() {
        val casos = mapOf(
            "no me suena el audio" to "No se escucha la voz",
            "como paso el progreso a mi celular nuevo" to "¿Cómo no pierdo mi progreso?",
            "quien es ori" to "¿Quién es ORI?",
            "puedo iniciar sesion con google?" to "¿Necesito una cuenta?",
            "que son las cajas" to "¿Cómo funciona el repaso?",
            "como escribo los trazos" to "¿Cómo practico la escritura?",
            "quiero que me recuerde estudiar" to "¿Cómo pongo un recordatorio?",
            "funciona sin internet" to "¿Funciona sin internet?",
            "como cambio a tradicional" to "¿Cómo cambio a chino tradicional?",
            "racha" to "¿Qué es la racha?",
            "ver el tutorial otra vez" to "¿Cómo vuelvo a ver el tutorial?",
        )
        val fallos = casos.filter { (q, esperada) -> responde(q) != esperada }.map { (q, e) -> "«$q»: esperaba «$e», respondió «${responde(q)}»" }
        assertTrue(fallos.joinToString("\n"), fallos.isEmpty())
    }

    @Test fun noInventa() {
        assertEquals(null, responde("cuál es la capital de Francia"))
        assertEquals(null, responde("asdfgh"))
    }

    @Test fun normalizaTildesYSignos() {
        assertEquals("como funciona el repaso", Faq.normaliza("¿Cómo   funciona el REPASO?"))
    }
}
