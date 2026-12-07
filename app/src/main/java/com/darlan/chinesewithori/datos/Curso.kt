package com.darlan.chinesewithori.datos

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Contenido del curso (assets/curso.json), generado fuera del repo con libros-chino/herramientas/contenido.mjs. */
@Serializable
data class Curso(val version: Int = 1, val libro: String = "", val lecciones: List<Leccion>)

@Serializable
data class Leccion(val numero: Int, val titulo: String, val tituloEs: String, val palabras: List<Palabra>, val tituloT: String? = null)

@Serializable
data class Palabra(
    val id: String,
    val hanzi: String,
    val pinyin: String,
    val tipo: String = "",
    val es: String = "",
    val en: String = "",
    /** Dónde la app difiere del libro (errores corregidos). */
    val nota: String? = null,
    /** Forma en chino tradicional, si es distinta (们 → 們). */
    val ht: String? = null,
    /** Explicación y nota con sus ejemplos en chino tradicional (si los tienen). */
    val est: String? = null,
    val notat: String? = null,
) {
    /** Solo los caracteres chinos (sin paréntesis ni «...»), en orden. */
    val caracteres: List<String> get() = Regex("\\p{IsHan}").findAll(hanzi).map { it.value }.toList()
    /** Forma para mostrar y pronunciar: 班(级) → 班级, 从...到... queda igual. */
    val texto: String get() = hanzi.replace("(", "").replace(")", "")
}

/** Orden de trazos de un carácter (Make Me a Hanzi): contornos SVG y líneas medias, en un cuadro de 1024 con la y hacia arriba. */
@Serializable
data class Trazo(val s: List<String>, val m: List<List<List<Int>>>)

/** Nombre en español del tipo de palabra que usa el libro. */
fun tipoEnEspanol(tipo: String): String = tipo.split(',').joinToString(", ") {
    when (it.trim()) {
        "名" -> "sustantivo"; "动" -> "verbo"; "形" -> "adjetivo"; "副" -> "adverbio"
        "连" -> "conjunción"; "助" -> "partícula"; "叹" -> "interjección"; "代" -> "pronombre"
        "数" -> "número"; "量" -> "clasificador"; "介" -> "preposición"; "头" -> "prefijo"
        "尾" -> "sufijo"; "能愿" -> "verbo modal"; "数量" -> "numeral"; else -> it.trim()
    }
}

/** Lecturas (assets/lecturas.json): textos del libro e historias escritas con el vocabulario visto, ya divididos en palabras. */
@Serializable
data class Lecturas(val glosario: List<Palabra> = emptyList(), val lecturas: List<Lectura> = emptyList(), val obras: List<Obra> = emptyList())

/**
 * Obra: grupo de lecturas que se leen en orden (capítulos). sección = "novela" (serie de historias), "articulo" (colección
 * de textos sobre un tema) o "curso" (textos que acompañan a las lecciones).
 */
@Serializable
data class Obra(
    val id: String,
    val seccion: String,
    val titulo: String,
    val tituloEs: String,
    val descripcion: String = "",
    val capitulos: List<String>,
    val coleccion: String? = null,
    /** Nota cultural (en español). */
    val notas: String? = null,
    /** Dificultad de 1 (Inicial) a 6 (Maestro). */
    val nivel6: Int = 1,
    val tituloT: String? = null,
)

/** Los seis niveles de dificultad de las lecturas. */
val NIVELES = listOf("Inicial", "Elemental", "Intermedio", "Intermedio alto", "Avanzado", "Maestro")
fun nombreNivel(n: Int) = NIVELES[(n - 1).coerceIn(0, 5)]

@Serializable
data class Lectura(
    val id: String,
    /** "libro" = texto de una lección; "historia" = escrita con el vocabulario del curso; "biblioteca" = historia graduada aparte del curso. */
    val tipo: String,
    /** Lección más alta cuyo vocabulario hace falta para leerla. */
    val nivel: Int,
    val titulo: String,
    val tituloEs: String,
    val descripcion: String = "",
    /** Palabras del curso que aparecen (ids). */
    val palabras: List<String> = emptyList(),
    /** Palabras que no están en el curso (vienen del glosario). */
    val nuevas: Int = 0,
    val frases: List<Frase>,
    val tituloT: String? = null,
    /** Obra a la que pertenece y número de capítulo dentro de ella. */
    val obra: String? = null,
    val capitulo: Int = 0,
    /** Dificultad de 1 (Inicial) a 6 (Maestro). */
    val nivel6: Int = 1,
) {
    val caracteres: Int get() = frases.sumOf { f -> f.tokens.sumOf { t -> t.p.size } }
}

@Serializable
data class Frase(val tokens: List<Token>, val es: String, val q: String? = null, val qp: String? = null, val qt: String? = null,
    /** Empieza un párrafo nuevo. */
    val par: Boolean = false) {
    val texto: String get() = tokens.joinToString("") { it.t }
}

/** Trozo de una frase: una palabra (con su pinyin carácter por carácter y su id en el vocabulario o el glosario) o puntuación. */
@Serializable
data class Token(val t: String, val p: List<String> = emptyList(), val id: String? = null, val tt: String? = null) {
    val esPalabra: Boolean get() = p.isNotEmpty()
}

class Contenido(val curso: Curso, val trazos: Map<String, Trazo>, val lecturas: Lecturas = Lecturas(), val tradicional: Boolean = false) {
    val palabras: List<Palabra> = curso.lecciones.flatMap { it.palabras }
    private val porId = (palabras + lecturas.glosario).associateBy { it.id }
    /** Palabra del curso o del glosario de las lecturas. */
    fun palabra(id: String) = porId[id]
    fun leccionDe(p: Palabra) = curso.lecciones.firstOrNull { l -> l.palabras.any { it.id == p.id } }
    fun lectura(id: String) = lecturas.lecturas.firstOrNull { it.id == id }

    /**
     * Obras de lectura. Si el contenido no las trae (contenido de ejemplo o versiones viejas), se arman solas: una obra por
     * cada tipo de lectura, con sus lecturas en orden de nivel.
     */
    val obras: List<Obra> by lazy {
        lecturas.obras.ifEmpty {
            lecturas.lecturas.groupBy { it.tipo }.map { (tipo, ls) ->
                val seccion = when (tipo) { "libro", "frases" -> "curso"; "articulo" -> "articulo"; else -> "novela" }
                val nombre = when (tipo) { "libro" -> "Textos de las lecciones"; "frases" -> "Frases reales"; "historia" -> "Historias del curso"; else -> "Biblioteca" }
                Obra("auto-$tipo", seccion, ls.first().titulo, nombre, capitulos = ls.sortedBy { it.nivel }.map { it.id },
                    nivel6 = ls.map { it.nivel6 }.average().toInt().coerceAtLeast(1))
            }
        }
    }
    fun obra(id: String) = obras.firstOrNull { it.id == id }
    /** Obra de una lectura (también cuando las obras se armaron solas). */
    fun obraDe(l: Lectura) = obras.firstOrNull { l.id in it.capitulos }
    fun capitulosDe(o: Obra) = o.capitulos.mapNotNull { lectura(it) }

    private val caracteresUsados by lazy { (palabras + lecturas.glosario).flatMap { it.caracteres }.toSet() }

    /** Caracteres que salen en las lecciones del curso (se calcula una vez). */
    val caracteresCurso: Set<String> by lazy { palabras.flatMap { it.caracteres }.toSet() }

    /** Pinyin de cada palabra conocida (curso y glosario), para armar el pinyin de títulos; se calcula una vez. */
    val pinyinPalabras: Map<String, String> by lazy {
        (palabras + lecturas.glosario).filter { it.caracteres.isNotEmpty() && it.texto == it.caracteres.joinToString("") }
            .groupBy { it.texto }.mapValues { it.value.first().pinyin }
    }

    /** Lo que toca repasar hoy con esta forma de escritura (la escritura de 们 no se repasa mientras estudias en tradicional). */
    fun pendientes(progreso: Progreso) = progreso.pendientes().filter { k ->
        when {
            k.startsWith("s:") -> palabra(k.removePrefix("s:")) != null
            k.startsWith("e:") -> k.removePrefix("e:") in caracteresUsados
            else -> false
        }
    }

    /**
     * El mismo contenido en chino tradicional: palabras, frases, títulos y nombres pasan a su forma tradicional (donde el
     * contenido la trae). El resto de la app no necesita saber nada: muestra, pregunta y pone a escribir lo que hay aquí.
     * El progreso de escritura queda aparte para cada forma (escribir 們 no es lo mismo que escribir 们).
     */
    fun enTradicional(): Contenido {
        fun Palabra.t() = copy(hanzi = ht ?: hanzi, es = est ?: es, nota = notat ?: nota)
        val lecciones = curso.lecciones.map { l -> l.copy(titulo = l.tituloT ?: l.titulo, palabras = l.palabras.map { it.t() }) }
        val lecs = lecturas.lecturas.map { l ->
            l.copy(titulo = l.tituloT ?: l.titulo, frases = l.frases.map { f ->
                f.copy(q = f.qt ?: f.q, tokens = f.tokens.map { tk -> if (tk.tt != null) tk.copy(t = tk.tt) else tk })
            })
        }
        val obs = lecturas.obras.map { it.copy(titulo = it.tituloT ?: it.titulo) }
        return Contenido(curso.copy(lecciones = lecciones), trazos, Lecturas(lecturas.glosario.map { it.t() }, lecs, obs), tradicional = true)
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }
        fun carga(ctx: Context): Contenido {
            val curso = ctx.assets.open("curso.json").bufferedReader().use { json.decodeFromString<Curso>(it.readText()) }
            val trazos = ctx.assets.open("trazos.json").bufferedReader().use { json.decodeFromString<Map<String, Trazo>>(it.readText()) }
            val lecturas = runCatching { ctx.assets.open("lecturas.json").bufferedReader().use { json.decodeFromString<Lecturas>(it.readText()) } }.getOrElse { Lecturas() }
            return Contenido(curso, trazos, lecturas)
        }
    }
}
