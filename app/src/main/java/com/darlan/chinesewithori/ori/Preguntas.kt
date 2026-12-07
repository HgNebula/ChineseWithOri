package com.darlan.chinesewithori.ori

import com.darlan.chinesewithori.datos.sinTildes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.darlan.chinesewithori.ui.Crema
import com.darlan.chinesewithori.ui.Oro
import com.darlan.chinesewithori.ui.OroClaro
import com.darlan.chinesewithori.ui.Playfair
import com.darlan.chinesewithori.ui.TextoSuave
import com.darlan.chinesewithori.ui.Tinta
import com.darlan.chinesewithori.ui.Vino

/**
 * Preguntas frecuentes SIN inteligencia artificial (el mismo método que ori-guia en las demos web): compara las palabras de la
 * pregunta con las de cada entrada y responde la más parecida. Todo en el teléfono, sin internet, y nunca inventa: si no está
 * seguro, sugiere preguntas parecidas.
 */
class Entrada(val preguntas: List<String>, val respuesta: String, val claves: List<String> = emptyList(), val paso: String? = null)

object Faq {
    // palabras que casi no aportan significado (se ignoran, salvo que la pregunta sea solo eso)
    private val VACIAS = ("a al algo como con cual cuales cuando de del donde el ella en es esa ese eso esta este estos fue ha hay la las " +
        "le lo los me mi mis muy no o para pero por porque puedo puede pueden que quien se si sin sobre son su sus te tu un una uno unos y ya " +
        "yo hace hacer haces puedes podria quiero saber dime explica explicame cuentame oye tiene tienen hago").split(" ").toSet()
    // sinónimos: se cambian por una sola palabra antes de comparar
    private val SINONIMOS = mapOf(
        "app" to "sistema", "aplicacion" to "sistema", "programa" to "sistema", "esto" to "sistema", "chinesewithori" to "sistema",
        "repasar" to "repaso", "repasos" to "repaso", "cajas" to "repaso", "caja" to "repaso", "leitner" to "repaso", "espaciado" to "repaso", "olvido" to "repaso",
        "escritura" to "escribir", "trazos" to "escribir", "trazo" to "escribir", "trazar" to "escribir", "dibujar" to "escribir",
        "audio" to "voz", "sonido" to "voz", "suena" to "voz", "escucha" to "voz", "escuchar" to "voz", "habla" to "voz", "oigo" to "voz",
        "copia" to "respaldo", "backup" to "respaldo", "exportar" to "respaldo", "importar" to "respaldo", "perder" to "respaldo", "pierdo" to "respaldo", "celular" to "respaldo", "telefono" to "respaldo",
        "llama" to "racha", "fuego" to "racha", "seguidos" to "racha",
        "farolito" to "farol", "faroles" to "farol", "muralla" to "farol",
        "recordatorio" to "aviso", "notificacion" to "aviso", "notificaciones" to "aviso", "alarma" to "aviso", "recuerde" to "aviso", "recordar" to "aviso",
        "login" to "cuenta", "sesion" to "cuenta", "registrarme" to "cuenta", "registro" to "cuenta", "google" to "cuenta", "usuario" to "cuenta",
        "privado" to "privacidad", "datos" to "privacidad", "informacion" to "privacidad",
        "lectura" to "leer", "lecturas" to "leer", "novela" to "leer", "novelas" to "leer", "articulos" to "leer", "articulo" to "leer", "cuentos" to "leer",
        "objetivo" to "meta", "metas" to "meta",
        "tutorial" to "recorrido", "guia" to "recorrido", "ayuda" to "recorrido",
        "internet" to "conexion", "offline" to "conexion", "datos moviles" to "conexion", "wifi" to "conexion",
        "simplificado" to "tradicional",
    )

    fun normaliza(t: String) = sinTildes(t)
        .replace(Regex("[^a-z0-9ñ\\s]"), " ").replace(Regex("\\s+"), " ").trim()

    private fun palabras(t: String): List<String> {
        val todas = normaliza(t).split(" ").filter { it.isNotEmpty() }.map { SINONIMOS[it] ?: it }
        val utiles = todas.filter { it !in VACIAS }
        return utiles.ifEmpty { todas }
    }
    /** ¿Son la misma palabra? «estado/estados», «escribo/escribir» sí (prefijo largo en común). */
    private fun igual(a: String, b: String): Boolean {
        if (a == b) return true
        var cp = 0; while (cp < a.length && cp < b.length && a[cp] == b[cp]) cp++
        return cp >= 5 || (cp >= 4 && minOf(a.length, b.length) <= 6) || (cp >= 3 && maxOf(a.length, b.length) <= 5)
    }
    private fun comunes(q: List<String>, c: List<String>) = q.count { p -> c.any { igual(p, it) } }

    class Resultado(val mejor: Entrada?, val puntaje: Float, val parecidas: List<Entrada>)
    const val UMBRAL = 0.34f

    fun busca(entradas: List<Entrada>, pregunta: String): Resultado {
        val q = palabras(pregunta).distinct()
        if (q.isEmpty() || entradas.isEmpty()) return Resultado(null, 0f, emptyList())
        fun puntua(e: Entrada): Float {
            var max = 0f
            for (c in e.preguntas.map(::palabras)) max = maxOf(max, 2f * comunes(q, c) / (q.size + c.size))
            return minOf(1f, max + comunes(q, e.claves.flatMap(::palabras)) * 0.35f)
        }
        val orden = entradas.map { it to puntua(it) }.sortedByDescending { it.second }
        return Resultado(orden[0].first, orden[0].second, orden.filter { it.second > 0.15f }.take(3).map { it.first })
    }
}

/** Lo que ORI sabe responder sobre la app. paso = id del objetivo del recorrido que lo muestra («Muéstramelo»). */
val PREGUNTAS_APP = listOf(
    Entrada(listOf("¿Qué es ChineseWithOri?", "¿Para qué sirve la app?", "¿Qué hace esto?"),
        "Es una app para estudiar chino a tu ritmo: **lecciones** con sus palabras, **práctica** con ejercicios, **escritura** de caracteres trazo a trazo, **lecturas** graduadas y un **repaso** que te recuerda lo que estás por olvidar.", listOf("sistema")),
    Entrada(listOf("¿Cómo funciona el repaso?", "¿Qué son las cajas?", "¿Por qué me pide repasar?"),
        "Cada palabra y cada carácter está en una **caja**. Si aciertas, sube de caja y vuelve más tarde (1, 2, 4, 8… días). Si fallas, vuelve a la primera y la repasas hoy. Así repasas justo antes de olvidar.", listOf("repaso"), paso = "resumen"),
    Entrada(listOf("¿Qué es la racha?", "¿Por qué se apagó mi llama?", "¿Qué significa el número del fuego?"),
        "La **racha** cuenta los días seguidos que estudias. Con una sola respuesta al día ya cuenta. Si pasa un día entero sin estudiar, vuelve a empezar.", listOf("racha"), paso = "racha"),
    Entrada(listOf("¿Qué son los faroles?", "¿Cómo cambio la meta semanal?", "¿Qué es la muralla?"),
        "En **Tu semana** cada día que estudias se enciende un farol en tu tramo de muralla. Debajo eliges cuántos capítulos leer por semana: 2, 3, 5 o 7.", listOf("farol", "meta"), paso = "semana"),
    Entrada(listOf("¿Cómo practico la escritura?", "¿Cómo escribo caracteres?", "¿Cómo aprendo los trazos?"),
        "Abre una lección y toca **Escribir**. Primero ves la animación del carácter, luego lo trazas con el dedo siguiendo la guía, y al final de memoria. Si haces un trazo al revés o en otro orden, te lo marco.", listOf("escribir")),
    Entrada(listOf("No se escucha la voz", "¿Por qué no suena la pronunciación?", "No hay audio en chino"),
        "La voz es la del propio teléfono. Ve a **Ajustes del teléfono > Sistema > Idioma > Texto a voz**, elige el motor de Google e instala **Chino (China continental)**. Es gratis y funciona sin internet. En Ajustes de la app hay un botón que te lleva ahí.", listOf("voz")),
    Entrada(listOf("¿Cómo cambio a chino tradicional?", "¿Qué es simplificado y tradicional?"),
        "El interruptor de arriba cambia **toda la app** entre chino simplificado (简体, el de China continental) y tradicional (繁體, el de Taiwán y Hong Kong).", listOf("tradicional"), paso = "escritura"),
    Entrada(listOf("¿Cómo leo las novelas?", "¿Qué hago si no entiendo una palabra al leer?", "¿Dónde están las lecturas?"),
        "En **Lecturas** hay novelas cortas y artículos por nivel. Al leer, **toca cualquier palabra** para ver su pinyin y significado y escucharla; las que consultas pasan a tu repaso.", listOf("leer"), paso = "lecturas"),
    Entrada(listOf("¿Cómo quito el pinyin?", "¿Cómo cambio el tamaño de la letra?", "¿Puedo leer en modo oscuro?"),
        "En **Ajustes > Lectura** eliges si ver el pinyin (siempre o solo en los caracteres difíciles), el tamaño de letra, el modo oscuro y la velocidad de la voz. También desde el botón Aa dentro del lector.", listOf("pinyin")),
    Entrada(listOf("¿Cómo no pierdo mi progreso?", "¿Cómo paso mi progreso a otro teléfono?", "¿Puedo hacer una copia de seguridad?"),
        "En **Ajustes > Tus datos > Exportar progreso** guardas un archivo con todo (en Descargas, Drive o donde quieras) y en el otro teléfono lo **importas**. Además Android incluye la app en la copia de seguridad de tu cuenta de Google, si la tienes activada.", listOf("respaldo")),
    Entrada(listOf("¿Necesito una cuenta?", "¿Cómo inicio sesión?", "¿Me puedo registrar con Google?"),
        "No hace falta cuenta: abres la app y estudias. Tu perfil (nombre, nivel y metas) se guarda en el teléfono, y para pasarlo a otro usas **Exportar progreso** en Ajustes.", listOf("cuenta")),
    Entrada(listOf("¿Qué datos guardan de mí?", "¿Es privada la app?", "¿Venden mis datos?"),
        "Ninguno sale del teléfono: la app **no tiene permiso de internet**, no usa cuentas ni anuncios. Tu progreso y tus ajustes se quedan en tu teléfono.", listOf("privacidad")),
    Entrada(listOf("¿Funciona sin internet?", "¿Gasta datos móviles?"),
        "Sí, todo funciona **sin internet**: las lecciones, las lecturas, la escritura y la voz (si el motor de voz en chino está instalado).", listOf("conexion")),
    Entrada(listOf("¿Cómo pongo un recordatorio?", "¿Me puede avisar para estudiar?", "Quiero una notificación diaria"),
        "En **Ajustes > Recordatorio diario** lo activas y eliges la hora. Si ese día ya estudiaste, no te molesto.", listOf("aviso")),
    Entrada(listOf("¿Cómo cambio mi nombre?", "¿Cómo cambio mi meta diaria?", "¿Dónde está mi perfil?"),
        "En **Ajustes > Tu perfil** cambias cómo te llamo, tu nivel y cuántos ejercicios quieres hacer al día.", listOf("perfil", "nombre"), paso = "ajustes"),
    Entrada(listOf("¿Quién es ORI?", "¿Quién eres?", "¿Por qué ORI usa ese traje?"),
        "¡Soy yo! ORI, la mascota de los proyectos de Darlan Garcés. Para esta app me puse un **traje Tang** (唐装): cuello mandarín y botones de nudo (盘扣). El gorro, los lentes y los audífonos no me los quito nunca.", listOf("ori", "eres", "traje")),
    Entrada(listOf("¿Cómo vuelvo a ver el tutorial?", "Muéstrame la app otra vez", "¿Me guías de nuevo?"),
        "Claro: en **Ajustes > ORI > Ver el recorrido** te muestro la app otra vez, paso a paso.", listOf("recorrido")),
    Entrada(listOf("¿Qué significa jiayou?", "¿Qué es 加油?"),
        "**加油** (jiāyóu) literalmente es «echar aceite», y se usa para dar ánimo: ¡vamos, tú puedes!", listOf("jiayou")),
    Entrada(listOf("¿De dónde salen los trazos?", "¿Quién hizo el contenido?", "Licencias y créditos"),
        "Los trazos vienen de **Make Me a Hanzi** (licencia Arphic) y las frases de ejemplo de Tatoeba y CC-CEDICT. Todo está en **Ajustes > Acerca de**.", listOf("licencia", "creditos")),
)

val SUGERENCIAS = listOf("¿Cómo funciona el repaso?", "No se escucha la voz", "¿Cómo no pierdo mi progreso?", "¿Quién es ORI?")

private class Mensaje(val deOri: Boolean, val texto: String, val opciones: List<Entrada> = emptyList(), val paso: String? = null)

/**
 * Chat con ORI: escribes una pregunta (o tocas una sugerencia) y te responde. Si la respuesta tiene un paso del recorrido,
 * ofrece «Muéstramelo», que cierra el chat y resalta esa parte de la app.
 */
@Composable
fun PreguntasOri(nombre: String, pitidos: Pitidos?, cerrar: () -> Unit, mostrar: (String) -> Unit) {
    val mensajes = remember {
        mutableStateListOf(Mensaje(true, (if (nombre.isBlank()) "¡Hola!" else "¡Hola, $nombre!") + " Pregúntame lo que quieras sobre la app. Si no sé la respuesta, te lo digo."))
    }
    var texto by remember { mutableStateOf("") }
    val lista = rememberLazyListState()
    LaunchedEffect(mensajes.size) { lista.animateScrollToItem(mensajes.lastIndex); if (mensajes.last().deOri) pitidos?.pita(1.1f) }
    fun responde(entrada: Entrada) { mensajes += Mensaje(true, entrada.respuesta, paso = entrada.paso) }
    fun pregunta(q: String) {
        if (q.isBlank()) return
        mensajes += Mensaje(false, q.trim())
        val r = Faq.busca(PREGUNTAS_APP, q)
        if (r.mejor != null && r.puntaje >= Faq.UMBRAL) responde(r.mejor)
        else if (r.parecidas.isNotEmpty()) mensajes += Mensaje(true, "No estoy seguro de haber entendido. ¿Querías preguntar alguna de estas?", r.parecidas)
        else mensajes += Mensaje(true, "Eso no lo sé todavía. Prueba con otras palabras o toca una de las sugerencias de abajo.")
    }
    Dialog(onDismissRequest = cerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.86f).clip(RoundedCornerShape(24.dp)).background(Crema).imePadding()) {
            Row(Modifier.fillMaxWidth().background(Vino).padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OriFigura(Pose.Normal, Modifier.width(40.dp))
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("Pregúntale a ORI", color = OroClaro, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = Playfair)
                    Text("Responde sin internet, sobre la app", color = OroClaro.copy(alpha = 0.8f), fontSize = 12.sp)
                }
                IconButton(onClick = cerrar) { Icon(Icons.Filled.Close, contentDescription = "Cerrar", tint = OroClaro) }
            }
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = lista, contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(mensajes) { m ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (m.deOri) Arrangement.Start else Arrangement.End) {
                        Column(Modifier.fillMaxWidth(0.86f).clip(RoundedCornerShape(16.dp))
                            .background(if (m.deOri) Color.White else OroClaro).padding(12.dp)) {
                            Text(conNegritas(m.texto), fontSize = 15.sp, lineHeight = 21.sp, color = Tinta)
                            for (o in m.opciones) Text(o.preguntas.first(), Modifier.padding(top = 8.dp).clip(RoundedCornerShape(12.dp))
                                .background(Crema).clickable { mensajes += Mensaje(false, o.preguntas.first()); responde(o) }.padding(horizontal = 12.dp, vertical = 8.dp),
                                color = Vino, fontSize = 14.sp)
                            if (m.paso != null) TextButton(onClick = { mostrar(m.paso) }) { Text("Muéstramelo", color = Vino, fontWeight = FontWeight.SemiBold) }
                        }
                    }
                }
            }
            LazyRow(Modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SUGERENCIAS) { s ->
                    Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Color.White).clickable { pregunta(s) }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        Text(s, fontSize = 13.sp, color = Vino)
                    }
                }
            }
            Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(texto, { texto = it }, Modifier.weight(1f), placeholder = { Text("Escribe tu pregunta", color = TextoSuave) },
                    singleLine = true, shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Vino, unfocusedBorderColor = Oro, focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send), keyboardActions = KeyboardActions(onSend = { pregunta(texto); texto = "" }))
                IconButton(onClick = { pregunta(texto); texto = "" }) { Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar", tint = Vino) }
            }
        }
    }
}
