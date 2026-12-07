package com.darlan.chinesewithori

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.darlan.chinesewithori.datos.Ajustes
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Palabra
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.practica.Ejercicio
import com.darlan.chinesewithori.practica.Generador
import com.darlan.chinesewithori.ui.EscrituraPantalla
import com.darlan.chinesewithori.ui.CursoPantalla
import com.darlan.chinesewithori.ui.Escritura
import com.darlan.chinesewithori.ui.LocalEscritura
import com.darlan.chinesewithori.ui.MisCursosPantalla
import com.darlan.chinesewithori.ui.LeccionPantalla
import com.darlan.chinesewithori.ui.LeerPantalla
import com.darlan.chinesewithori.ui.ObraPantalla
import com.darlan.chinesewithori.ui.SeccionPantalla
import com.darlan.chinesewithori.ui.LectorPantalla
import com.darlan.chinesewithori.ui.caracteresDe
import com.darlan.chinesewithori.ui.SesionPantalla
import com.darlan.chinesewithori.ui.Tema
import com.darlan.chinesewithori.voz.Voz

/** Pantallas de la app (navegación sencilla con estado, sin librería de navegación). */
sealed interface Pantalla {
    /** Mis cursos (tarjetas al estilo Classroom). */
    data object Inicio : Pantalla
    /** Dentro del curso del libro. */
    data object Curso : Pantalla
    data class Leccion(val numero: Int) : Pantalla
    data class Sesion(val titulo: String, val ejercicios: List<Ejercicio>, val volver: Pantalla) : Pantalla
    data class Escritura(val titulo: String, val caracteres: List<String>, val palabras: List<Palabra>, val desde: Int, val volver: Pantalla) : Pantalla
    /** Pestaña Leer (novelas, artículos y cursos); volver = de dónde se vino (inicio o curso). */
    data class Leer(val volver: Pantalla) : Pantalla
    data class Seccion(val seccion: String, val volver: Pantalla) : Pantalla
    data class Obra(val id: String, val volver: Pantalla) : Pantalla
    data class Lector(val id: String, val volver: Pantalla) : Pantalla
}

class MainActivity : ComponentActivity() {
    private lateinit var voz: Voz

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // barras del sistema con íconos oscuros (el fondo de la app es claro)
        val claro = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = claro, navigationBarStyle = claro)
        val simplificado = Contenido.carga(this)
        val tradicional by lazy { simplificado.enTradicional() }
        val ajustes = Ajustes(this)
        val progreso = Progreso(this)
        voz = Voz(this)
        setContent {
            Tema {
                Surface(Modifier.fillMaxSize()) {
                    val enTradicional = ajustes.tradicional.value
                    val contenido = if (enTradicional) tradicional else simplificado
                    CompositionLocalProvider(LocalEscritura provides Escritura(enTradicional, ajustes::ponTradicional)) {
                    Box(Modifier.safeDrawingPadding()) {
                        var pantalla by remember { mutableStateOf<Pantalla>(Pantalla.Inicio) }
                        // al cambiar de simplificado a tradicional (o al revés) en la práctica de escritura, cambian sus caracteres
                        LaunchedEffect(enTradicional) {
                            val p = pantalla
                            if (p is Pantalla.Escritura) {
                                val ps = p.palabras.map { contenido.palabra(it.id) ?: it }
                                val cs = ps.flatMap { it.caracteres }.distinct().filter { it in contenido.trazos }
                                if (cs.isNotEmpty()) pantalla = p.copy(caracteres = cs, palabras = ps)
                            }
                        }
                        val generador = Generador(contenido, progreso, conVoz = voz.lista.value == true)
                        BackHandler(pantalla != Pantalla.Inicio) {
                            pantalla = when (val p = pantalla) {
                                is Pantalla.Sesion -> p.volver
                                is Pantalla.Escritura -> p.volver
                                is Pantalla.Lector -> p.volver
                                is Pantalla.Leccion -> Pantalla.Curso
                                is Pantalla.Leer -> p.volver
                                is Pantalla.Seccion -> p.volver
                                is Pantalla.Obra -> p.volver
                                else -> Pantalla.Inicio
                            }
                        }
                        when (val p = pantalla) {
                            Pantalla.Inicio -> MisCursosPantalla(contenido, progreso, voz,
                                abrirCurso = { pantalla = Pantalla.Curso },
                                abrirBiblioteca = { pantalla = Pantalla.Leer(Pantalla.Inicio) },
                                metaSemanal = ajustes.metaSemanal.intValue, cambiaMeta = ajustes::ponMeta)
                            Pantalla.Curso -> CursoPantalla(contenido, progreso,
                                abrir = { pantalla = Pantalla.Leccion(it) },
                                leer = { pantalla = Pantalla.Leer(Pantalla.Curso) },
                                repasar = { pantalla = Pantalla.Sesion("Repaso del día", generador.repaso(), Pantalla.Curso) },
                                volver = { pantalla = Pantalla.Inicio },
                                abrirLectura = { id -> pantalla = Pantalla.Lector(id, Pantalla.Curso) })
                            is Pantalla.Leccion -> {
                                val leccion = contenido.curso.lecciones.first { it.numero == p.numero }
                                LeccionPantalla(leccion, contenido, progreso, voz,
                                    volver = { pantalla = Pantalla.Curso },
                                    practicar = { pantalla = Pantalla.Sesion("Lección ${leccion.numero}", generador.leccion(leccion.palabras), p) },
                                    escribir = { desde -> pantalla = Pantalla.Escritura("Lección ${leccion.numero}", caracteresDe(leccion, contenido), leccion.palabras, desde, p) },
                                    leer = contenido.lectura("libro-${leccion.numero}")?.let { l -> { pantalla = Pantalla.Lector(l.id, p) } },
                                    examen = { pantalla = Pantalla.Sesion("Escritura de memoria", generador.escritura(leccion.palabras), p) },
                                    gramatica = { pantalla = Pantalla.Sesion("Gramática · Lección ${leccion.numero}", generador.gramatica(leccion.numero), p) })
                            }
                            is Pantalla.Sesion -> SesionPantalla(p.titulo, p.ejercicios, contenido, progreso, voz,
                                salir = { pantalla = p.volver })
                            is Pantalla.Escritura -> EscrituraPantalla(p.titulo, p.caracteres, p.palabras, p.desde, contenido, progreso, voz,
                                salir = { pantalla = p.volver })
                            is Pantalla.Leer -> LeerPantalla(contenido, progreso, ajustes.ultimaLectura.value,
                                volverTexto = if (p.volver == Pantalla.Curso) "Curso" else "Mis cursos",
                                volver = { pantalla = p.volver },
                                abrirSeccion = { pantalla = Pantalla.Seccion(it, p) },
                                abrirObra = { pantalla = Pantalla.Obra(it, p) },
                                abrirLectura = { pantalla = Pantalla.Lector(it, p) })
                            is Pantalla.Seccion -> SeccionPantalla(contenido, progreso, p.seccion,
                                volver = { pantalla = p.volver },
                                abrirObra = { pantalla = Pantalla.Obra(it, p) },
                                abrirLectura = { pantalla = Pantalla.Lector(it, p) })
                            is Pantalla.Obra -> {
                                val obra = contenido.obra(p.id)
                                if (obra == null) LaunchedEffect(p) { pantalla = p.volver }
                                else ObraPantalla(contenido, progreso, obra,
                                    volver = { pantalla = p.volver },
                                    abrirLectura = { pantalla = Pantalla.Lector(it, p) })
                            }
                            is Pantalla.Lector -> {
                                val lectura = contenido.lectura(p.id)!!
                                LaunchedEffect(p.id) { ajustes.ponUltimaLectura(p.id) }
                                // siguiente capítulo de la misma obra (si hay)
                                val sig = contenido.obraDe(lectura)?.let { o -> o.capitulos.getOrNull(o.capitulos.indexOf(lectura.id) + 1) }
                                LectorPantalla(lectura, contenido, progreso, voz, ajustes,
                                    siguiente = sig?.let { id -> { pantalla = p.copy(id = id) } },
                                    volver = { pantalla = p.volver },
                                    practicar = { ps -> pantalla = Pantalla.Sesion(lectura.titulo, generador.leccion(ps), p) },
                                    escribir = { w -> pantalla = Pantalla.Escritura(lectura.titulo, w.caracteres.filter { it in contenido.trazos }, listOf(w), 0, p) })
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        voz.cierra()
        super.onDestroy()
    }
}
