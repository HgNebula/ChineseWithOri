package com.darlan.chinesewithori

import com.darlan.chinesewithori.datos.carga
import androidx.test.core.app.ApplicationProvider
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.ui.paginas
import com.darlan.chinesewithori.ui.parrafos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Obras, párrafos y páginas de las lecturas (en simplificado y tradicional). */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LecturasTest {
    private val simplificado = Contenido.carga(ApplicationProvider.getApplicationContext())

    @Test fun cadaLecturaEstaEnUnaObra() {
        for (c in listOf(simplificado, simplificado.enTradicional())) {
            assertTrue("no hay obras", c.obras.isNotEmpty())
            for (l in c.lecturas.lecturas) assertTrue("${l.id} sin obra", c.obraDe(l) != null)
            for (o in c.obras) {
                assertTrue("${o.id}: sección rara ${o.seccion}", o.seccion in setOf("novela", "articulo", "curso"))
                assertEquals("${o.id}: capítulos que no existen", o.capitulos.size, c.capitulosDe(o).size)
            }
        }
    }

    @Test fun lasPaginasTienenTodasLasFrasesEnOrden() {
        for (l in simplificado.lecturas.lecturas) {
            val pgs = paginas(parrafos(l))
            assertEquals(l.id, l.frases.indices.toList(), pgs.flatten().flatten())
            assertTrue("${l.id}: página vacía", pgs.all { it.isNotEmpty() })
        }
    }
}
