package com.darlan.chinesewithori.practica

import com.darlan.chinesewithori.datos.Clave
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Frase
import com.darlan.chinesewithori.datos.Lectura
import com.darlan.chinesewithori.datos.Palabra
import com.darlan.chinesewithori.datos.Progreso
import kotlin.random.Random

/** Un paso de una sesión de práctica. Se generan al momento a partir del vocabulario y del progreso (nunca son iguales). */
sealed interface Ejercicio {
    val palabra: Palabra

    /** Palabra nueva: se presenta (caracteres, pinyin, significado, voz y orden de trazos) antes de preguntarla. */
    data class Presenta(override val palabra: Palabra) : Ejercicio

    /** Pregunta de opción múltiple. */
    data class Elige(
        override val palabra: Palabra,
        val tipo: TipoElige,
        val opciones: List<String>,
        val correcta: Int,
    ) : Ejercicio

    /** Armar la palabra tocando sus caracteres en orden (entre otros que sobran). */
    data class Arma(override val palabra: Palabra, val fichas: List<String>) : Ejercicio

    /** Escribir de memoria, trazo a trazo, los caracteres pedidos de la palabra (por defecto todos). */
    data class Escribe(override val palabra: Palabra, val solo: String? = null) : Ejercicio {
        val caracteres: List<String> get() = solo?.let { listOf(it) } ?: palabra.caracteres
    }

    /** Ordenar las palabras de una frase (de los textos y lecturas del curso). palabra = la más avanzada de la frase. */
    data class Ordena(override val palabra: Palabra, val frase: Frase, val piezas: List<String>, val correcto: List<String>) : Ejercicio

    /** Completar el hueco de una frase con la palabra gramatical que falta (partícula, preposición, adverbio…). */
    data class Completa(override val palabra: Palabra, val frase: Frase, val hueco: Int, val opciones: List<String>, val correcta: Int) : Ejercicio
}

/**
 * Ordena de menor a mayor «valor + algo de azar». El azar se sortea UNA vez por elemento antes de ordenar: si se sorteara
 * dentro del comparador, el orden se contradice y Android cierra la app («Comparison method violates its general contract»).
 */
fun <T> List<T>.ordenaConAzar(r: Random, ruido: Float = 0.3f, valor: (T) -> Float): List<T> =
    map { it to valor(it) + r.nextFloat() * ruido }.sortedBy { it.second }.map { it.first }

enum class TipoElige(val pregunta: String) {
    Significado("¿Qué significa?"),
    Hanzi("¿Cómo se escribe?"),
    Audio("¿Qué escuchaste?"),
    Pinyin("¿Cómo se pronuncia?"),
}

class Generador(private val contenido: Contenido, private val progreso: Progreso, private val conVoz: Boolean, private val r: Random = Random.Default) {

    /** Sesión de una lección: palabras nuevas primero presentadas, luego preguntas variadas y escritura. */
    fun leccion(palabras: List<Palabra>, cuantas: Int = 7): List<Ejercicio> {
        val elegidas = palabras.ordenaConAzar(r) { progreso.dominio(Clave.significado(it)) }.take(cuantas)
        val (nuevas, conocidas) = elegidas.partition { !progreso.visto(Clave.significado(it)) }
        val out = mutableListOf<Ejercicio>()
        // presentar de 2 en 2 y preguntar enseguida, como en las apps de idiomas
        nuevas.chunked(2).forEach { grupo ->
            grupo.forEach { out += Ejercicio.Presenta(it) }
            grupo.shuffled(r).forEach { out += elige(it, TipoElige.Significado, palabras) }
        }
        val resto = mutableListOf<Ejercicio>()
        for (p in elegidas) {
            val tipos = buildList {
                add(TipoElige.Hanzi); add(TipoElige.Pinyin)
                if (conVoz) add(TipoElige.Audio)
                if (p in conocidas) add(TipoElige.Significado)
            }
            resto += elige(p, tipos.random(r), palabras)
            if (p.caracteres.size >= 2 && r.nextFloat() < 0.6f) resto += arma(p, palabras)
            if (p.caracteres.isNotEmpty() && p.caracteres.all { it in contenido.trazos } && (p in conocidas || r.nextFloat() < 0.5f)) resto += Ejercicio.Escribe(p)
        }
        return out + resto.shuffled(r)
    }

    /** Repaso del día: lo que toca según el repaso espaciado (significados y escritura). */
    fun repaso(maximo: Int = 15): List<Ejercicio> {
        val claves = contenido.pendientes(progreso).shuffled(r).take(maximo)
        val todas = contenido.palabras
        return claves.mapNotNull { k ->
            when {
                k.startsWith("s:") -> contenido.palabra(k.removePrefix("s:"))?.let { p ->
                    elige(p, listOfNotNull(TipoElige.Significado, TipoElige.Hanzi, TipoElige.Pinyin, if (conVoz) TipoElige.Audio else null).random(r), todas)
                }
                k.startsWith("e:") -> {
                    val c = k.removePrefix("e:")
                    // una palabra que tenga ese carácter (mejor si es de un solo carácter)
                    todas.filter { c in it.caracteres }.minByOrNull { it.caracteres.size }?.let { Ejercicio.Escribe(it, solo = c) }
                }
                else -> null
            }
        }
    }

    /**
     * Gramática y frases de una lección: frases de los textos del libro, de las historias y de las frases reales hasta esa
     * lección (primero las de esa misma lección), alternando «ordena la frase» y «completa la frase».
     */
    fun gramatica(nivel: Int, cuantas: Int = 10): List<Ejercicio> {
        val frases = contenido.lecturas.lecturas.filter { it.tipo != "biblioteca" && it.nivel <= nivel }
            .flatMap { l -> l.frases.map { l to it } }
            .filter { (_, f) -> f.tokens.count { it.esPalabra } in 3..9 && f.tokens.all { !it.esPalabra || it.id != null } }
        val orden = frases.ordenaConAzar(r, ruido = 1f) { (l, _) -> if (l.nivel == nivel) 0f else 0.7f }
        val out = mutableListOf<Ejercicio>()
        for ((i, par) in orden.withIndex()) {
            if (out.size >= cuantas) break
            val (l, f) = par
            val e = if (i % 2 == 0) completa(f, nivel) ?: ordena(f, l) else ordena(f, l) ?: completa(f, nivel)
            if (e != null) out += e
        }
        return out
    }

    private fun palabrasDe(f: Frase) = f.tokens.filter { it.esPalabra }.mapNotNull { t -> t.id?.let { contenido.palabra(it) } }

    fun ordena(f: Frase, l: Lectura): Ejercicio.Ordena? {
        val piezas = f.tokens.filter { it.esPalabra }.map { it.t }
        if (piezas.size < 3) return null
        var mezcla = piezas.shuffled(r)
        repeat(10) { if (mezcla == piezas) mezcla = piezas.shuffled(r) }
        if (mezcla == piezas) return null
        val clave = palabrasDe(f).filter { !it.id.startsWith("g-") }.maxByOrNull { contenido.leccionDe(it)?.numero ?: 0 }
            ?: palabrasDe(f).firstOrNull() ?: return null
        return Ejercicio.Ordena(clave, f, mezcla, piezas)
    }

    fun completa(f: Frase, nivel: Int): Ejercicio.Completa? {
        val candidatos = f.tokens.withIndex().filter { (_, t) ->
            t.esPalabra && t.id?.let { contenido.palabra(it) }?.let { esGramatical(it) && !esPersonal(it) } == true
        }
        if (candidatos.isEmpty()) return null
        val (hueco, tk) = candidatos.random(r)
        val p = contenido.palabra(tk.id!!)!!
        val posibles = contenido.palabras.filter {
            esGramatical(it) && !esPersonal(it) && (contenido.leccionDe(it)?.numero ?: 99) <= maxOf(nivel, 2) && it.texto != tk.t && "..." !in it.texto
        }
        val otros = (posibles.filter { it.tipo == p.tipo }.shuffled(r) + posibles.shuffled(r)).map { it.texto }.distinct().take(3)
        if (otros.size < 2) return null
        val opciones = (otros + tk.t).shuffled(r)
        return Ejercicio.Completa(p, f, hueco, opciones, opciones.indexOf(tk.t))
    }

    /** Solo escritura: cada carácter de las palabras dadas. */
    fun escritura(palabras: List<Palabra>, cuantas: Int = 8): List<Ejercicio> =
        palabras.filter { it.caracteres.isNotEmpty() && it.caracteres.all { c -> c in contenido.trazos } }
            .ordenaConAzar(r) { p -> p.caracteres.map { progreso.dominio(Clave.escritura(it)) }.average().toFloat() }
            .take(cuantas).map { Ejercicio.Escribe(it) }

    fun elige(p: Palabra, tipo: TipoElige, grupo: List<Palabra>): Ejercicio.Elige {
        val correcta = when (tipo) {
            TipoElige.Significado -> p.es
            TipoElige.Hanzi, TipoElige.Audio -> p.texto
            TipoElige.Pinyin -> p.pinyin
        }
        val distractores = when (tipo) {
            TipoElige.Pinyin -> (variantesDeTono(p.pinyin).shuffled(r) + otras(p, grupo).map { it.pinyin }).distinct()
            TipoElige.Significado -> otras(p, grupo).map { it.es }
            else -> parecidas(p, grupo).map { it.texto }
        }.filter { it != correcta && it.isNotBlank() }.distinct().take(3)
        val opciones = (distractores + correcta).shuffled(r)
        return Ejercicio.Elige(p, tipo, opciones, opciones.indexOf(correcta))
    }

    private fun arma(p: Palabra, grupo: List<Palabra>): Ejercicio.Arma {
        val sobran = otras(p, grupo).flatMap { it.caracteres }.filter { it !in p.caracteres }.distinct().shuffled(r).take(3)
        return Ejercicio.Arma(p, (p.caracteres + sobran).shuffled(r))
    }

    /** Otras palabras para usar como opciones incorrectas: de la misma lección y, si faltan, del resto del curso. */
    private fun otras(p: Palabra, grupo: List<Palabra>) =
        (grupo.filter { it.id != p.id }.shuffled(r) + contenido.palabras.filter { it.id != p.id }.shuffled(r)).distinctBy { it.texto }

    /** Distractores que confunden de verdad: mismo número de caracteres, o que comparten alguno. */
    private fun parecidas(p: Palabra, grupo: List<Palabra>) =
        otras(p, grupo).ordenaConAzar(r, ruido = 1f) { o -> -((if (o.caracteres.size == p.caracteres.size) 2 else 0) + o.caracteres.count { it in p.caracteres }).toFloat() }

    companion object {
        /** Tipos de palabra «gramaticales» según el libro: partícula, preposición, adverbio, conjunción, pronombre, verbo modal. */
        private val GRAMATICALES = setOf("助", "介", "副", "连", "代", "能愿")
        fun esGramatical(p: Palabra) = p.tipo.split(',').any { it.trim() in GRAMATICALES }
        /** Pronombres personales (我, 她, 咱们…): en un hueco casi siempre cabe más de uno, así que no se preguntan. */
        private val PERSONALES = Regex("^(yo|tú|él|ella|usted|nosotros|nosotras|ustedes|vosotros|ellos|ellas)\\b", RegexOption.IGNORE_CASE)
        fun esPersonal(p: Palabra) = p.tipo.contains("代") && PERSONALES.containsMatchIn(p.es.trim())

        private val TONOS = listOf("āáǎàa", "ēéěèe", "īíǐìi", "ōóǒòo", "ūúǔùu", "ǖǘǚǜü")

        /** «nǐ hǎo» → [«ní hǎo», «nì hǎo», «nǐ háo», …]: cambia el tono de una sílaba (para practicar tonos). */
        fun variantesDeTono(pinyin: String): List<String> {
            val out = mutableListOf<String>()
            pinyin.forEachIndexed { i, ch ->
                val fila = TONOS.firstOrNull { ch in it.dropLast(1) } ?: return@forEachIndexed
                for (otro in fila.dropLast(1)) if (otro != ch) out += pinyin.substring(0, i) + otro + pinyin.substring(i + 1)
            }
            return out
        }
    }
}
