package com.darlan.chinesewithori.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.datos.Clave
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.datos.tipoEnEspanol
import com.darlan.chinesewithori.escritura.LienzoCaracter
import com.darlan.chinesewithori.escritura.Modo
import com.darlan.chinesewithori.practica.Ejercicio
import com.darlan.chinesewithori.practica.TipoElige
import com.darlan.chinesewithori.voz.Voz

/**
 * Resultado de un ejercicio: si salió bien y qué mostrar como respuesta correcta.
 * [casi]: en la escritura de memoria, el carácter quedó escrito pero con varios trazos fallados (o con ayuda): no es un error
 * (se muestra en dorado, no en rojo con una X), aunque cuenta como "a repasar" y vuelve al final de la sesión.
 */
private data class Resultado(val bien: Boolean, val respuesta: String, val casi: String? = null)

private val FormaFicha = RoundedCornerShape(16.dp)

@Composable
fun SesionPantalla(titulo: String, ejercicios: List<Ejercicio>, contenido: Contenido, progreso: Progreso, voz: Voz, salir: () -> Unit) {
    val cola = remember { mutableStateListOf<Ejercicio>().apply { addAll(ejercicios) } }
    val repetidos = remember { mutableSetOf<Int>() }
    var idx by remember { mutableIntStateOf(0) }
    var bien by remember { mutableIntStateOf(0) }
    var mal by remember { mutableIntStateOf(0) }
    var resultado by remember { mutableStateOf<Resultado?>(null) }

    if (cola.isEmpty()) { Final(titulo, "No hay ejercicios para hacer ahora.", salir); return }
    if (idx >= cola.size) { Final(titulo, "Aciertos: $bien · Errores: $mal", salir); return }
    val e = cola[idx]

    fun responde(ok: Boolean, respuesta: String, casi: String? = null) {
        if (resultado != null) return
        resultado = Resultado(ok, respuesta, casi)
        if (ok) bien++ else {
            mal++
            // lo fallado vuelve al final una vez, como en Duolingo
            if (idx !in repetidos) { repetidos += cola.size; cola += e }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = salir) { Icon(Icons.Filled.Close, contentDescription = "Salir", tint = Vino) }
            BarraAvance(idx / cola.size.toFloat(), Modifier.weight(1f), color = Vino, conTexto = false)
            Text("  ${idx * 100 / cola.size}%  ", color = TextoSuave, fontSize = 15.sp)
        }
        Text(titulo, Modifier.fillMaxWidth(), color = Oro, fontSize = 13.sp, textAlign = TextAlign.Center)
        Box(Modifier.weight(1f).fillMaxWidth()) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                when (e) {
                    is Ejercicio.Presenta -> Presenta(e, contenido, voz)
                    is Ejercicio.Elige -> Elige(e, idx, resultado, voz) { i ->
                        val ok = i == e.correcta
                        progreso.responde(Clave.significado(e.palabra), ok)
                        if (e.tipo != TipoElige.Audio) voz.di(e.palabra.texto)
                        responde(ok, e.opciones[e.correcta])
                    }
                    is Ejercicio.Arma -> Arma(e, idx, resultado) { ok ->
                        progreso.responde(Clave.significado(e.palabra), ok)
                        voz.di(e.palabra.texto)
                        responde(ok, e.palabra.texto)
                    }
                    is Ejercicio.Ordena -> Ordena(e, idx, resultado) { ok ->
                        voz.di(e.frase.texto)
                        responde(ok, e.correcto.joinToString(" "))
                    }
                    is Ejercicio.Completa -> Completa(e, idx, resultado) { i ->
                        val ok = i == e.correcta
                        progreso.responde(Clave.significado(e.palabra), ok)
                        voz.di(e.frase.texto)
                        responde(ok, e.opciones[e.correcta])
                    }
                    is Ejercicio.Escribe -> Escribe(e, idx, contenido, voz) { fallosPorCaracter ->
                        fallosPorCaracter.forEach { (c, f) -> progreso.responde(Clave.escritura(c), f <= 1) }
                        val ok = fallosPorCaracter.values.all { it <= 1 }
                        val n = fallosPorCaracter.values.sum()
                        responde(ok, e.caracteres.joinToString(""),
                            casi = if (ok) null else "Lo escribiste, con $n ${if (n == 1) "fallo" else "fallos"} de trazo. Lo repasas otra vez al final.")
                    }
                }
            }
        }
        // abajo: el resultado en un recuadro y el botón para seguir
        val r = resultado
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            if (r != null) {
                val casi = r.casi
                val color = if (r.bien) Verde else if (casi != null) Oro else Alerta
                Column(Modifier.fillMaxWidth().clip(FormaFicha).background(if (r.bien) VerdeClaro else if (casi != null) OroClaro else RojoClaro)
                    .border(1.5.dp, color.copy(alpha = 0.6f), FormaFicha).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val frase = (e as? Ejercicio.Ordena)?.frase ?: (e as? Ejercicio.Completa)?.frase
                    if (frase != null) {
                        Text(frase.texto, fontSize = 24.sp, color = Tinta, textAlign = TextAlign.Center)
                        Text(frase.tokens.flatMap { it.p }.joinToString(" "), color = Oro, textAlign = TextAlign.Center)
                    } else Text("${e.palabra.texto} · ${e.palabra.pinyin} · ${e.palabra.es}", color = Tinta, textAlign = TextAlign.Center)
                    if (casi != null) Text(casi, Modifier.padding(top = 4.dp), color = Tinta, fontSize = 15.sp, textAlign = TextAlign.Center)
                    else Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(if (r.bien) Icons.Filled.Check else Icons.Filled.Close, contentDescription = null, Modifier.size(20.dp), tint = color)
                        Text(if (r.bien) " ¡Correcto!" else " Respuesta correcta: ${r.respuesta}", color = color, fontWeight = FontWeight.Bold,
                            fontSize = 17.sp, textAlign = TextAlign.Center)
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            val puede = e is Ejercicio.Presenta || r != null
            BotonVino("Continuar", Modifier.fillMaxWidth(), enabled = puede) { resultado = null; idx++ }
        }
    }
}

@Composable
private fun Final(titulo: String, texto: String, salir: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("太好了!", fontSize = 56.sp, color = Vino, fontFamily = Playfair)
        Text("$titulo terminado", fontSize = 22.sp, color = Tinta, textAlign = TextAlign.Center)
        Text(texto, Modifier.padding(10.dp), color = Oro, fontSize = 17.sp)
        BotonVino("Volver", Modifier.fillMaxWidth(0.7f), alTocar = salir)
    }
}

/** Título del ejercicio. */
@Composable
private fun Pregunta(texto: String) {
    Text(texto, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Vino, textAlign = TextAlign.Center)
}

/** Opción de respuesta: tarjeta blanca que se pinta de verde (correcta) o rojo (la que elegiste mal). */
@Composable
private fun Opcion(texto: String, tamano: TextUnit, correcta: Boolean, elegidaMal: Boolean, alTocar: () -> Unit) {
    val fondo = when { correcta -> VerdeClaro; elegidaMal -> RojoClaro; else -> Color.White }
    val borde = when { correcta -> Verde; elegidaMal -> Alerta; else -> Linea }
    Box(Modifier.fillMaxWidth().padding(vertical = 5.dp).heightIn(min = 58.dp).clip(FormaFicha).background(fondo)
        .border(1.5.dp, borde, FormaFicha).clickable(onClick = alTocar).padding(horizontal = 14.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
        Text(texto, fontSize = tamano, color = Tinta, textAlign = TextAlign.Center)
    }
}

/** Ficha para armar: carácter o palabra (con su pinyin debajo, si se da). Llena = ya colocada (vino). */
@Composable
private fun Ficha(texto: String, pinyin: String?, llena: Boolean, usada: Boolean = false, tamano: TextUnit = 26.sp, alTocar: () -> Unit) {
    Column(Modifier.padding(4.dp).alpha(if (usada) 0.3f else 1f).clip(FormaFicha).background(if (llena) Vino else Color.White)
        .border(1.5.dp, if (llena) Vino else Linea, FormaFicha).clickable(enabled = !usada, onClick = alTocar)
        .padding(horizontal = 14.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(texto, fontSize = tamano, color = if (llena) Color.White else Tinta)
        if (pinyin != null) Text(pinyin, fontSize = 13.sp, color = if (llena) OroClaro else TextoSuave)
    }
}

@Composable
private fun Presenta(e: Ejercicio.Presenta, contenido: Contenido, voz: Voz) {
    val p = e.palabra
    LaunchedEffect(p.id) { voz.di(p.texto) }
    Text("Palabra nueva", Modifier.clip(RoundedCornerShape(12.dp)).background(OroClaro).padding(horizontal = 12.dp, vertical = 4.dp),
        color = Vino, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    Spacer(Modifier.height(10.dp))
    Text(p.pinyin, fontSize = 28.sp, color = Oro)
    Text(p.hanzi, fontSize = 84.sp, color = Tinta)
    Text(p.es, fontSize = 22.sp, color = Tinta, textAlign = TextAlign.Center)
    Text(listOf(tipoEnEspanol(p.tipo), p.en).filter { it.isNotBlank() }.joinToString(" · "), fontSize = 14.sp, color = TextoSuave, textAlign = TextAlign.Center)
    p.nota?.let { Row { Icon(Icons.Filled.WarningAmber, contentDescription = "Ojo", Modifier.size(16.dp), tint = Vino); Text(" $it", color = Vino, fontSize = 13.sp) } }
    IconButton(onClick = { voz.di(p.texto, lento = true) }, Modifier.size(56.dp)) {
        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Escuchar despacio", Modifier.size(36.dp), tint = Vino)
    }
    // orden de trazos de cada carácter
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        for (c in p.caracteres.filter { it in contenido.trazos }.take(4))
            LienzoCaracter(contenido.trazos.getValue(c), Modo.Mirar, Modifier.widthIn(max = 150.dp).weight(1f, fill = false))
    }
}

@Composable
private fun Elige(e: Ejercicio.Elige, clave: Int, resultado: Resultado?, voz: Voz, alElegir: (Int) -> Unit) {
    var elegida by remember(clave) { mutableStateOf<Int?>(null) }
    val p = e.palabra
    if (e.tipo == TipoElige.Audio) LaunchedEffect(clave) { voz.di(p.texto) }
    Pregunta(e.tipo.pregunta)
    Spacer(Modifier.height(10.dp))
    when (e.tipo) {
        TipoElige.Significado, TipoElige.Pinyin -> {
            Text(p.hanzi, fontSize = 72.sp, color = Tinta)
            if (e.tipo == TipoElige.Significado) IconButton(onClick = { voz.di(p.texto) }) {
                Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Escuchar", Modifier.size(30.dp), tint = Vino)
            }
        }
        TipoElige.Hanzi -> Text(p.es, fontSize = 24.sp, color = Tinta, textAlign = TextAlign.Center)
        TipoElige.Audio -> {
            BotonVino("Escuchar", icono = Icons.AutoMirrored.Filled.VolumeUp) { voz.di(p.texto) }
            TextButton(onClick = { voz.di(p.texto, lento = true) }) { ConIcono(Icons.Filled.SlowMotionVideo, "Despacio", color = Vino) }
        }
    }
    Spacer(Modifier.height(10.dp))
    val grande = e.tipo == TipoElige.Hanzi || e.tipo == TipoElige.Audio
    e.opciones.forEachIndexed { i, o ->
        Opcion(o, if (grande) 30.sp else 18.sp, correcta = resultado != null && i == e.correcta, elegidaMal = resultado != null && i == elegida && i != e.correcta) {
            if (resultado == null) { elegida = i; alElegir(i) }
        }
    }
}

/** Lo ya colocado, con el número de su lugar delante (1, 2, 3...). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Colocadas(textos: List<String>, vacio: String, tamano: TextUnit, quitar: (Int) -> Unit) {
    FlowRow(Modifier.fillMaxWidth().heightIn(min = 76.dp).clip(FormaFicha).background(Color(0xFFF6EEE2)).padding(8.dp),
        horizontalArrangement = Arrangement.Center, verticalArrangement = Arrangement.Center) {
        textos.forEachIndexed { n, t ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${n + 1}", color = Oro, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp))
                Ficha(t, null, llena = true, tamano = tamano) { quitar(n) }
            }
        }
        if (textos.isEmpty()) Text(vacio, Modifier.padding(16.dp), color = TextoSuave, fontSize = 15.sp)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Arma(e: Ejercicio.Arma, clave: Int, resultado: Resultado?, alComprobar: (Boolean) -> Unit) {
    val usadas = remember(clave) { mutableStateListOf<Int>() }
    val p = e.palabra
    Pregunta("Arma la palabra")
    Text(p.es, fontSize = 22.sp, color = Tinta, textAlign = TextAlign.Center)
    Text(p.pinyin, fontSize = 20.sp, color = Oro)
    Spacer(Modifier.height(12.dp))
    Colocadas(usadas.map { e.fichas[it] }, "Toca los caracteres en orden", 30.sp) { n -> if (resultado == null) usadas.removeAt(n) }
    Spacer(Modifier.height(12.dp))
    FlowRow(horizontalArrangement = Arrangement.Center) {
        e.fichas.forEachIndexed { k, f ->
            Ficha(f, null, llena = false, usada = k in usadas, tamano = 30.sp) { if (resultado == null && k !in usadas) usadas += k }
        }
    }
    Spacer(Modifier.height(12.dp))
    if (resultado == null) BotonVino("Comprobar", Modifier.fillMaxWidth(0.7f), enabled = usadas.size == p.caracteres.size) {
        alComprobar(usadas.joinToString("") { e.fichas[it] } == p.caracteres.joinToString(""))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Ordena(e: Ejercicio.Ordena, clave: Int, resultado: Resultado?, alComprobar: (Boolean) -> Unit) {
    val usadas = remember(clave) { mutableStateListOf<Int>() }
    val pinyin = remember(e) { e.frase.tokens.filter { it.esPalabra }.associate { it.t to it.p.joinToString("") } }
    Pregunta("Ordena la frase")
    Text(e.frase.es, fontSize = 18.sp, color = Tinta, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
    Colocadas(usadas.map { e.piezas[it] }, "Toca las palabras en orden", 24.sp) { n -> if (resultado == null) usadas.removeAt(n) }
    Spacer(Modifier.height(12.dp))
    FlowRow(horizontalArrangement = Arrangement.Center) {
        e.piezas.forEachIndexed { k, f ->
            Ficha(f, pinyin[f], llena = false, usada = k in usadas, tamano = 24.sp) { if (resultado == null && k !in usadas) usadas += k }
        }
    }
    Spacer(Modifier.height(12.dp))
    if (resultado == null) BotonVino("Comprobar", Modifier.fillMaxWidth(0.7f), enabled = usadas.size == e.piezas.size) {
        alComprobar(usadas.map { e.piezas[it] } == e.correcto)
    }
}

@Composable
private fun Completa(e: Ejercicio.Completa, clave: Int, resultado: Resultado?, alElegir: (Int) -> Unit) {
    var elegida by remember(clave) { mutableStateOf<Int?>(null) }
    Pregunta("Completa la frase")
    Text(e.frase.es, fontSize = 18.sp, color = Tinta, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
    val hueco = if (resultado == null) "＿＿" else e.opciones[e.correcta]
    Text(e.frase.tokens.mapIndexed { i, t -> if (i == e.hueco) hueco else t.t }.joinToString(""), fontSize = 30.sp, color = Tinta,
        textAlign = TextAlign.Center, lineHeight = 42.sp)
    Spacer(Modifier.height(10.dp))
    e.opciones.forEachIndexed { i, o ->
        Opcion(o, 28.sp, correcta = resultado != null && i == e.correcta, elegidaMal = resultado != null && i == elegida && i != e.correcta) {
            if (resultado == null) { elegida = i; alElegir(i) }
        }
    }
}

@Composable
private fun Escribe(e: Ejercicio.Escribe, clave: Int, contenido: Contenido, voz: Voz, alTerminar: (Map<String, Int>) -> Unit) {
    val p = e.palabra
    val pedidos = e.caracteres
    var k by remember(clave) { mutableIntStateOf(0) }
    var verAyuda by remember(clave, k) { mutableStateOf(false) }
    val fallos = remember(clave) { mutableMapOf<String, Int>() }
    val terminado = k >= pedidos.size
    // la palabra con los caracteres que faltan escribir tapados
    val tapada = p.texto.map { ch -> val s = ch.toString(); if (s in pedidos && (terminado || pedidos.indexOf(s) >= k)) "＿" else s }.joinToString("")
    Pregunta("Escribe de memoria")
    Text(if (terminado) p.texto else tapada, fontSize = 38.sp, color = Tinta)
    Text("${p.pinyin} — ${p.es}", fontSize = 17.sp, color = Oro, textAlign = TextAlign.Center)
    IconButton(onClick = { voz.di(p.texto) }) { Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Escuchar", tint = Vino) }
    if (!terminado) {
        val c = pedidos[k]
        val trazo = contenido.trazos.getValue(c)
        Text("Carácter ${k + 1} de ${pedidos.size} · ${trazo.s.size} trazos", fontSize = 13.sp, color = TextoSuave)
        // lienzo nuevo por carácter: en palabras como 妈妈 el segundo es el mismo trazo y empezaba ya terminado
        key(clave, k) {
            LienzoCaracter(trazo, if (verAyuda) Modo.Mirar else Modo.Memoria, Modifier.fillMaxWidth().widthIn(max = 380.dp),
                onTermina = { f ->
                    fallos[c] = (fallos[c] ?: 0) + f
                    k++
                    if (k >= pedidos.size) alTerminar(fallos.toMap())
                })
        }
        if (verAyuda) BotonVino("Ya lo vi, ahora yo") { verAyuda = false }
        else TextButton(onClick = { verAyuda = true; fallos[c] = (fallos[c] ?: 0) + 2 }) { Text("No me acuerdo, muéstramelo", color = Vino) }
    }
}
