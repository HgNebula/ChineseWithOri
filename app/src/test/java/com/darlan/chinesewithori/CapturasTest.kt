package com.darlan.chinesewithori

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.platform.testTag
import androidx.test.core.app.ApplicationProvider
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.carga
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.escritura.LienzoCaracter
import com.darlan.chinesewithori.escritura.Modo
import com.darlan.chinesewithori.practica.Generador
import com.darlan.chinesewithori.ui.EscrituraPantalla
import com.darlan.chinesewithori.ui.CursoPantalla
import com.darlan.chinesewithori.ui.MisCursosPantalla
import com.darlan.chinesewithori.ui.LeccionPantalla
import com.darlan.chinesewithori.ui.SesionPantalla
import com.darlan.chinesewithori.ui.Tema
import com.darlan.chinesewithori.voz.Voz
import androidx.compose.runtime.Composable
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.random.Random

/** Capturas de las pantallas, sin emulador. Salen en app/build/capturas/. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w400dp-h860dp-xxhdpi")
class CapturasTest {
    @get:Rule val regla = createAndroidComposeRule<androidx.activity.ComponentActivity>()
    private val ctx get() = ApplicationProvider.getApplicationContext<android.app.Application>()

    private fun guarda(nombre: String) {
        regla.waitForIdle()
        val v = regla.activity.window.decorView
        val bmp = Bitmap.createBitmap(v.width, v.height, Bitmap.Config.ARGB_8888)
        regla.runOnUiThread { v.draw(android.graphics.Canvas(bmp)) }
        val dir = File("build/capturas").apply { mkdirs() }
        File(dir, "$nombre.png").outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
        // copia liviana para la web (portafolio): 480 px de ancho, WebP
        val chica = Bitmap.createScaledBitmap(bmp, 480, bmp.height * 480 / bmp.width, true)
        File(File(dir, "web").apply { mkdirs() }, "$nombre.webp").outputStream().use { chica.compress(Bitmap.CompressFormat.WEBP_LOSSY, 82, it) }
    }
    private fun pinta(c: @Composable () -> Unit) = regla.setContent { Tema { Surface(Modifier.fillMaxSize()) { Box { c() } } } }

    @Test fun inicio() {
        val contenido = Contenido.carga(ctx); val progreso = Progreso(ctx)
        // un poco de progreso para que se vea
        contenido.curso.lecciones.take(2).flatMap { it.palabras }.forEach { progreso.responde("s:" + it.id, true) }
        pinta { MisCursosPantalla(contenido, progreso, Voz(ctx), {}, {}) }
        guarda("1-inicio")
    }

    @Test fun leccion() {
        val contenido = Contenido.carga(ctx)
        val l = contenido.curso.lecciones.last()
        pinta { LeccionPantalla(l, contenido, Progreso(ctx), Voz(ctx), {}, {}, {}, {}) }
        guarda("2-leccion")
    }

    @Test fun escrituraAnimacion() {
        val contenido = Contenido.carga(ctx)
        val l = contenido.curso.lecciones.last()
        pinta { EscrituraPantalla("Lección ${l.numero}", com.darlan.chinesewithori.ui.caracteresDe(l, contenido), l.palabras, 0, contenido, Progreso(ctx), Voz(ctx)) {} }
        regla.mainClock.advanceTimeBy(1500)
        guarda("3-escritura-animacion")
    }

    /** Dibuja con el «dedo» los primeros trazos de 跑 siguiendo sus líneas medias, y uno mal (al revés). */
    @Test fun escrituraTrazando() {
        val contenido = Contenido.carga(ctx)
        val c = contenido.trazos.keys.firstOrNull { it == "跑" } ?: contenido.trazos.entries.first { it.value.m.size >= 4 }.key
        val t = contenido.trazos.getValue(c)
        pinta { LienzoCaracter(t, Modo.Guiado, Modifier.testTag("lienzo")) }
        fun traza(m: List<List<Int>>, alReves: Boolean = false) {
            regla.onNodeWithTag("lienzo").performTouchInput {
                val s = width / 1024f
                val pts = m.map { Offset(it[0] * s, (900 - it[1]) * s) }.let { if (alReves) it.reversed() else it }
                down(pts.first()); pts.drop(1).forEach { moveTo(it) }; up()
            }
            regla.waitForIdle(); regla.mainClock.advanceTimeBy(400)
        }
        val n = (t.m.size * 2 / 3).coerceAtLeast(1)
        for (i in 0 until n) traza(t.m[i])
        traza(t.m[n], alReves = true) // este debe rechazarse y mostrar la pista en rojo
        regla.mainClock.autoAdvance = false
        regla.mainClock.advanceTimeBy(350)
        guarda("4-escritura-trazando")
    }

    @Test fun ejercicios() {
        val contenido = Contenido.carga(ctx); val progreso = Progreso(ctx)
        val l = contenido.curso.lecciones.last()
        val g = Generador(contenido, progreso, conVoz = true, r = Random(3))
        val lista = listOf(
            com.darlan.chinesewithori.practica.Ejercicio.Presenta(l.palabras[0]),
            g.elige(l.palabras[1], com.darlan.chinesewithori.practica.TipoElige.Pinyin, l.palabras),
        )
        pinta { SesionPantalla("Lección ${l.numero}", lista, contenido, progreso, Voz(ctx)) {} }
        regla.mainClock.advanceTimeBy(3000)
        guarda("5-palabra-nueva")
    }

    @Test fun tonos() {
        val contenido = Contenido.carga(ctx); val progreso = Progreso(ctx)
        val l = contenido.curso.lecciones.last()
        val g = Generador(contenido, progreso, conVoz = true, r = Random(3))
        val e = g.elige(l.palabras.firstOrNull { it.hanzi == "游泳" } ?: l.palabras.first(), com.darlan.chinesewithori.practica.TipoElige.Pinyin, l.palabras)
        pinta { SesionPantalla("Lección ${l.numero}", listOf(e), contenido, progreso, Voz(ctx)) {} }
        guarda("6-tonos")
    }

    @Test fun arma() {
        val contenido = Contenido.carga(ctx); val progreso = Progreso(ctx)
        val l = contenido.curso.lecciones.last()
        val g = Generador(contenido, progreso, conVoz = true, r = Random(5))
        val e = g.leccion(l.palabras).filterIsInstance<com.darlan.chinesewithori.practica.Ejercicio.Arma>().first()
        pinta { SesionPantalla("Lección ${l.numero}", listOf(e), contenido, progreso, Voz(ctx)) {} }
        guarda("7-arma")
    }

    @Test fun lecturas() {
        val contenido = Contenido.carga(ctx)
        pinta { com.darlan.chinesewithori.ui.LeerPantalla(contenido, Progreso(ctx), null, "Mis cursos", {}, {}, {}, {}) }
        guarda("8-lecturas")
    }

    @Test fun lector() {
        val contenido = Contenido.carga(ctx)
        val l = contenido.lectura("historia-zhoumo") ?: contenido.lecturas.lecturas.first()
        pinta { com.darlan.chinesewithori.ui.LectorPantalla(l, contenido, Progreso(ctx), Voz(ctx), com.darlan.chinesewithori.datos.Ajustes(ctx), {}, {}, {}) }
        guarda("9-lector")
    }

    @Test fun lectorLibro() {
        val contenido = Contenido.carga(ctx)
        val l = contenido.lectura("libro-8") ?: contenido.lecturas.lecturas.first()
        pinta { com.darlan.chinesewithori.ui.LectorPantalla(l, contenido, Progreso(ctx), Voz(ctx), com.darlan.chinesewithori.datos.Ajustes(ctx), {}, {}, {}) }
        guarda("10-lector-libro")
    }

    @Test fun curso() {
        val contenido = Contenido.carga(ctx)
        pinta { CursoPantalla(contenido, Progreso(ctx), {}, {}, {}, {}) }
        guarda("11-curso")
    }

    @Test fun biblioteca() {
        val contenido = Contenido.carga(ctx)
        pinta { com.darlan.chinesewithori.ui.ObraPantalla(contenido, Progreso(ctx), contenido.obras.first { it.seccion == "novela" }, {}, {}) }
        guarda("12-obra")
    }

    @Test fun lectorBiblioteca() {
        val contenido = Contenido.carga(ctx)
        val l = contenido.lectura("bib-yu") ?: contenido.lecturas.lecturas.first()
        pinta { com.darlan.chinesewithori.ui.LectorPantalla(l, contenido, Progreso(ctx), Voz(ctx), com.darlan.chinesewithori.datos.Ajustes(ctx), {}, {}, {}) }
        guarda("13-lector-biblioteca")
    }

    @Test fun gramatica() {
        val contenido = Contenido.carga(ctx)
        val g = Generador(contenido, Progreso(ctx), conVoz = false, r = Random(3))
        val ej = g.gramatica(6)
        ej.filterIsInstance<com.darlan.chinesewithori.practica.Ejercicio.Completa>().firstOrNull()?.let { e ->
            pinta { SesionPantalla("Gramática · Lección 6", listOf(e), contenido, Progreso(ctx), Voz(ctx)) {} }
            guarda("14-completa")
        }
    }

    @Test fun gramaticaOrdena() {
        val contenido = Contenido.carga(ctx)
        val g = Generador(contenido, Progreso(ctx), conVoz = false, r = Random(5))
        g.gramatica(5).filterIsInstance<com.darlan.chinesewithori.practica.Ejercicio.Ordena>().firstOrNull()?.let { e ->
            pinta { SesionPantalla("Gramática · Lección 5", listOf(e), contenido, Progreso(ctx), Voz(ctx)) {} }
            guarda("15-ordena")
        }
    }

    private fun pintaTradicional(c: @Composable () -> Unit) = pinta {
        androidx.compose.runtime.CompositionLocalProvider(com.darlan.chinesewithori.ui.LocalEscritura provides com.darlan.chinesewithori.ui.Escritura(true) {}) { c() }
    }

    @Test fun leccionTradicional() {
        val contenido = Contenido.carga(ctx).enTradicional()
        val l = contenido.curso.lecciones.first { it.numero == 2 }
        pintaTradicional { LeccionPantalla(l, contenido, Progreso(ctx), Voz(ctx), {}, {}, {}, {}) }
        guarda("16-leccion-tradicional")
    }

    @Test fun lectorTradicional() {
        val contenido = Contenido.carga(ctx).enTradicional()
        val l = contenido.lectura("libro-3") ?: contenido.lecturas.lecturas.first()
        pintaTradicional { com.darlan.chinesewithori.ui.LectorPantalla(l, contenido, Progreso(ctx), Voz(ctx), com.darlan.chinesewithori.datos.Ajustes(ctx), {}, {}, {}) }
        guarda("17-lector-tradicional")
    }

    @Test fun escrituraTradicional() {
        val contenido = Contenido.carga(ctx).enTradicional()
        val l = contenido.curso.lecciones.first { it.numero == 1 }
        val cs = com.darlan.chinesewithori.ui.caracteresDe(l, contenido)
        pintaTradicional { EscrituraPantalla("Lección 1", cs, l.palabras, cs.indexOf("們").coerceAtLeast(0), contenido, Progreso(ctx), Voz(ctx)) {} }
        guarda("18-escritura-tradicional")
    }

    @Test fun frasesTatoeba() {
        val contenido = Contenido.carga(ctx)
        val l = contenido.lectura("tatoeba-6") ?: return
        pinta { com.darlan.chinesewithori.ui.LectorPantalla(l, contenido, Progreso(ctx), Voz(ctx), com.darlan.chinesewithori.datos.Ajustes(ctx), {}, {}, {}) }
        guarda("19-frases-tatoeba")
    }
    @Test fun seccionNovelas() {
        val contenido = Contenido.carga(ctx)
        pinta { com.darlan.chinesewithori.ui.SeccionPantalla(contenido, Progreso(ctx), "novela", {}, {}, {}) }
        guarda("20-seccion-novelas")
    }

    /** Lector en modo oscuro, con la gramática resaltada y la letra más grande. */
    @Test fun lectorOscuro() {
        val contenido = Contenido.carga(ctx)
        val a = com.darlan.chinesewithori.datos.Ajustes(ctx)
        a.lector.oscuro.pon(true); a.lector.gramatica.pon(true); a.ponLetra(1.2f)
        val l = contenido.lectura("bib-fanguan") ?: contenido.lecturas.lecturas.first()
        pinta { com.darlan.chinesewithori.ui.LectorPantalla(l, contenido, Progreso(ctx), Voz(ctx), a, {}, {}, {}) }
        guarda("21-lector-oscuro")
        a.lector.oscuro.pon(false); a.lector.gramatica.pon(false); a.ponLetra(1f)
    }

    // ---------- ORI: bienvenida, recorrido guiado y ajustes ----------

    @Test fun bienvenida() {
        pinta { com.darlan.chinesewithori.ui.BienvenidaPantalla(com.darlan.chinesewithori.datos.Ajustes(ctx), null) {} }
        regla.mainClock.advanceTimeBy(6000)
        guarda("22-bienvenida")
    }

    /** El recorrido de ORI sobre el inicio: un paso con lo resaltado (la semana) y otro abajo (el curso). */
    @Test fun recorridoOri() {
        val contenido = Contenido.carga(ctx); val progreso = Progreso(ctx)
        val guia = com.darlan.chinesewithori.ori.Guia()
        pinta {
            androidx.compose.runtime.CompositionLocalProvider(com.darlan.chinesewithori.ori.LocalGuia provides guia) {
                Box(Modifier.fillMaxSize()) {
                    MisCursosPantalla(contenido, progreso, Voz(ctx), {}, {}, nombre = "Darlan", metaDiaria = 20)
                    com.darlan.chinesewithori.ori.CapaGuia(guia, "Darlan", null)
                }
            }
        }
        val pasos = recorrido {}
        regla.runOnUiThread { guia.empieza(pasos, desde = 3) }
        regla.mainClock.advanceTimeBy(8000)
        guarda("23-recorrido-semana")
        regla.runOnUiThread { guia.empieza(pasos, desde = 8) }
        regla.mainClock.advanceTimeBy(8000)
        guarda("24-recorrido-ajustes")
        regla.runOnUiThread { guia.empieza(pasos, desde = 0) }
        regla.mainClock.advanceTimeBy(8000)
        guarda("25-recorrido-hola")
    }

    @Test fun ajustes() {
        val a = com.darlan.chinesewithori.datos.Ajustes(ctx); a.ponNombre("Darlan")
        pinta { com.darlan.chinesewithori.ui.AjustesPantalla(a, Progreso(ctx), Voz(ctx), {}, {}, {}, {}) }
        guarda("26-ajustes")
    }

    @Test fun acerca() {
        pinta { com.darlan.chinesewithori.ui.AcercaPantalla {} }
        guarda("27-acerca")
    }
}
