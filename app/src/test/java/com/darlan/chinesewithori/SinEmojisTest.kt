package com.darlan.chinesewithori

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** La interfaz no usa emojis (se usan íconos de Material Design). Esta prueba falla si aparece alguno en el código. */
class SinEmojisTest {
    // emojis y símbolos gráficos: pictogramas, misceláneos, dingbats, flechas, figuras geométricas, ✓ ✕ ‹ ›
    private val emoji = Regex("[\\x{1F300}-\\x{1FAFF}\\x{2600}-\\x{27BF}\\x{2190}-\\x{21FF}\\x{25A0}-\\x{25FF}\\x{2713}\\x{2715}\\x{2039}\\x{203A}\\x{2B50}]")

    @Test fun elCodigoNoTieneEmojis() {
        val raiz = listOf(File("src/main/java"), File("app/src/main/java")).first { it.exists() }
        val hallados = raiz.walkTopDown().filter { it.extension == "kt" }.flatMap { f ->
            f.readLines().withIndex()
                .filter { (_, l) -> emoji.containsMatchIn(l) && !l.trimStart().startsWith("//") && !l.trimStart().startsWith("*") && !l.trimStart().startsWith("/*") }
                .map { (i, l) -> "${f.name}:${i + 1}: ${l.trim()}" }
        }.toList()
        assertTrue("Emojis en la interfaz:\n" + hallados.joinToString("\n"), hallados.isEmpty())
    }
}
