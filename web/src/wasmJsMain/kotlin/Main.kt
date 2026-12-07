package web

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.platform.Font
import androidx.compose.ui.window.ComposeViewport
import com.darlan.chinesewithori.App
import com.darlan.chinesewithori.datos.Ajustes
import com.darlan.chinesewithori.datos.ArchivoTexto
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Preferencias
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.ori.Pitidos
import com.darlan.chinesewithori.voz.Voz
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import web.recursos.Res

/** Lo que se lee al arrancar y luego se usa sin esperar (las letras y las licencias). */
object Recursos {
    lateinit var playfair: ByteArray
    lateinit var playfairCursiva: ByteArray
    var licencias: Map<String, String> = emptyMap()
}

private fun listoJs(): Unit = js("{ const c = document.getElementById('cargando'); if (c) c.remove() }")

// true solo la primera vez que se abre la demo en esta pestaña/sesión del navegador (para el «¿te guío otra vez?» de ORI)
private fun primeraEnSesion(): Boolean = js("{ try { if (sessionStorage.getItem('cwo.vuelta')) return false; sessionStorage.setItem('cwo.vuelta', '1') } catch (e) {} return true }")

/** La demo web: lee el contenido de ejemplo y las letras, y dibuja la misma [App] que en el teléfono. */
@OptIn(ExperimentalComposeUiApi::class, ExperimentalResourceApi::class)
fun main() {
    MainScope().launch {
        suspend fun archivo(n: String) = Res.readBytes("files/$n")
        suspend fun texto(n: String) = archivo(n).decodeToString()
        val contenido = Contenido.desde(texto("curso.json"), texto("trazos.json"), runCatching { texto("lecturas.json") }.getOrNull())
        Recursos.playfair = archivo("playfair.ttf")
        Recursos.playfairCursiva = archivo("playfair_cursiva.ttf")
        Recursos.licencias = listOf("TRAZOS-LICENCIA.txt", "OTRAS-LICENCIAS.txt", "FUENTE-LICENCIA.txt")
            .mapNotNull { n -> runCatching { n to texto(n) }.getOrNull() }.toMap()
        // en el navegador no hay letras del sistema: la china (recortada a lo que usa la app) queda de respaldo para todo el texto
        val chino = archivo("chino-sc.ttf")

        val ajustes = Ajustes(Preferencias("ajustes"))
        val progreso = Progreso(ArchivoTexto("progreso.json"))
        val voz = Voz()
        val pitidos = Pitidos()
        val vuelta = primeraEnSesion()

        ComposeViewport("telefono") {
            val letras = LocalFontFamilyResolver.current
            var listo by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                letras.preload(FontFamily(Font("NotoSansSC", chino)))
                listo = true
                listoJs()
            }
            if (listo) App(contenido, ajustes, progreso, voz, pitidos, ofreceVuelta = vuelta)
        }
    }
}
