package com.darlan.chinesewithori.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.datos.Ajustes
import com.darlan.chinesewithori.datos.Dia
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.datos.Respaldo
import com.darlan.chinesewithori.ori.OriFigura
import com.darlan.chinesewithori.ori.Pose
import com.darlan.chinesewithori.ori.objetivo
import com.darlan.chinesewithori.voz.Voz

val NIVELES = listOf("Empiezo de cero", "Sé lo básico", "Ya leo textos")
/** Metas diarias (respuestas por día) con su nombre. */
val METAS_DIARIAS = listOf(10 to "Relajada", 20 to "Normal", 30 to "Seria", 50 to "Intensa")

/** Ajustes: perfil, chino y lectura, recordatorio, ORI, tus datos (respaldo) y acerca de. */
@Composable
fun AjustesPantalla(
    ajustes: Ajustes, progreso: Progreso, voz: Voz, volver: () -> Unit, verRecorrido: () -> Unit, preguntar: () -> Unit, acerca: () -> Unit,
) {
    val sistema = rememberSistema()
    val dondeSeGuarda = if (sistema.esWeb) "este navegador" else "este teléfono"
    var confirmaBorrar by remember { mutableStateOf(false) }
    var aImportar by remember { mutableStateOf<Respaldo?>(null) }

    LazyColumn(Modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Encabezado("Ajustes", volver) }

        item {
            Tarjeta("Tu perfil") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OriFigura(Pose.Normal, Modifier.width(56.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Todo se guarda en $dondeSeGuarda: no hace falta cuenta.", fontSize = 13.sp, color = TextoSuave, modifier = Modifier.weight(1f))
                }
                var nombre by remember { mutableStateOf(ajustes.nombre.value) }
                OutlinedTextField(nombre, { nombre = it.take(24); ajustes.ponNombre(nombre) }, Modifier.fillMaxWidth().padding(top = 10.dp),
                    label = { Text("¿Cómo te llamo?") }, singleLine = true, shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Vino, unfocusedBorderColor = Oro, focusedLabelColor = Vino))
                Etiqueta("Tu nivel de chino")
                Opciones(NIVELES.indices.toList(), ajustes.nivel.intValue, { NIVELES[it] }, ajustes::ponNivel)
                Etiqueta("Meta diaria (ejercicios al día)")
                Opciones(METAS_DIARIAS.map { it.first }, ajustes.metaDiaria.intValue, { n -> "$n · " + METAS_DIARIAS.first { it.first == n }.second }, ajustes::ponMetaDiaria)
                Etiqueta("Meta semanal (capítulos por semana)")
                Opciones(listOf(2, 3, 5, 7), ajustes.metaSemanal.intValue, { "$it" }, ajustes::ponMeta)
            }
        }

        item {
            Tarjeta("Chino y lectura") {
                SelectorEscritura(Modifier.fillMaxWidth())
                val l = ajustes.lector
                Interruptor("Mostrar pinyin al leer", l.pinyin.valor) { l.pinyin.pon(it) }
                Interruptor("Pinyin solo en los caracteres difíciles", l.pinyinDificiles.valor, enabled = l.pinyin.valor) { l.pinyinDificiles.pon(it) }
                Interruptor("Lector en modo oscuro", l.oscuro.valor) { l.oscuro.pon(it) }
                Interruptor("Mantener la pantalla encendida al leer", l.pantallaEncendida.valor) { l.pantallaEncendida.pon(it) }
                Etiqueta("Tamaño de letra al leer")
                Slider(l.letra.value, { ajustes.ponLetra(it) }, valueRange = 0.85f..1.4f,
                    colors = SliderDefaults.colors(thumbColor = Vino, activeTrackColor = Vino, inactiveTrackColor = OroClaro))
                Text("汉字 Hànzì", fontSize = (20 * l.letra.value).sp, color = Tinta)
                Etiqueta("Velocidad de la voz al leer")
                Opciones(listOf(1f, 0.75f, 0.5f), l.velocidad.value, { if (it == 1f) "Normal" else if (it == 0.75f) "Lenta" else "Muy lenta" }) {
                    ajustes.ponVelocidad(it); voz.di("你好，我是ORI。", velocidad = it)
                }
                Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(when (voz.lista.value) { true -> "Voz en chino: lista"; false -> "Voz en chino: falta instalarla"; null -> "Voz en chino: revisando…" },
                        Modifier.weight(1f), fontSize = 14.sp, color = if (voz.lista.value == false) Alerta else TextoSuave)
                    sistema.abreAjustesVoz?.let { abre -> TextButton(onClick = abre) { Text("Ajustes de voz", color = Vino) } }
                }
            }
        }

        if (sistema.conRecordatorio) item {
            Tarjeta("Recordatorio diario") {
                Interruptor("Que ORI me recuerde estudiar", ajustes.recordatorio.valor) { si ->
                    if (!si) { ajustes.recordatorio.pon(false); sistema.cancelaRecordatorio() }
                    else sistema.activaRecordatorio(ajustes.horaAviso.intValue) { ok -> ajustes.recordatorio.pon(ok) }
                }
                if (ajustes.recordatorio.valor) {
                    Etiqueta("Hora")
                    Opciones(listOf(7, 9, 12, 15, 18, 20, 22), ajustes.horaAviso.intValue, { "$it:00" }) { h ->
                        ajustes.ponHoraAviso(h); sistema.programaRecordatorio(h)
                    }
                    Text("Si ese día ya estudiaste, no te aviso.", fontSize = 13.sp, color = TextoSuave, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }

        item {
            Tarjeta("ORI") {
                Interruptor("Voz de pitidos cuando ORI habla", ajustes.pitidos.valor) { ajustes.pitidos.pon(it) }
                Fila(Icons.Filled.School, "Ver el recorrido de la app", verRecorrido)
                Fila(Icons.AutoMirrored.Filled.HelpOutline, "Pregúntale a ORI", preguntar)
            }
        }

        item {
            Tarjeta("Tus datos") {
                Text("Tu progreso se guarda solo en $dondeSeGuarda. Con una copia lo pasas a otro teléfono o lo recuperas si reinstalas la app.",
                    fontSize = 13.sp, color = TextoSuave)
                Fila(Icons.Filled.Download, "Exportar progreso") {
                    val hoy = Dia.hoy().toString()
                    sistema.exporta("chinesewithori-$hoy.json") { Respaldo.crea(progreso, ajustes, hoy) }
                }
                Fila(Icons.Filled.Upload, "Importar progreso") {
                    sistema.importa { texto ->
                        runCatching { Respaldo.lee(texto) }.onSuccess { aImportar = it }
                            .onFailure { sistema.aviso(it.message ?: "No se pudo leer el archivo", true) }
                    }
                }
                Fila(Icons.Filled.DeleteForever, "Borrar todo el progreso", color = Alerta) { confirmaBorrar = true }
            }
        }

        item {
            Tarjeta("Acerca de") {
                Fila(Icons.Filled.Info, "Créditos, licencias y privacidad", acerca)
                Fila(Icons.Filled.RecordVoiceOver, "Probar la voz en chino") { voz.di("加油！") }
            }
        }
    }

    if (confirmaBorrar) AlertDialog(onDismissRequest = { confirmaBorrar = false },
        title = { Text("¿Borrar todo el progreso?") },
        text = { Text("Se borran tus repasos, la racha, las lecturas marcadas y tus ajustes. No se puede deshacer; si quieres, exporta antes una copia.") },
        confirmButton = { TextButton(onClick = { confirmaBorrar = false; progreso.borraTodo(); ajustes.borraTodo(); sistema.cancelaRecordatorio(); sistema.reinicia() }) {
            Text("Borrar", color = Alerta) } },
        dismissButton = { TextButton(onClick = { confirmaBorrar = false }) { Text("Cancelar", color = Vino) } })

    aImportar?.let { r ->
        AlertDialog(onDismissRequest = { aImportar = null },
            title = { Text("¿Importar esta copia?") },
            text = { Text("Copia del ${r.fecha.ifBlank { "(sin fecha)" }}. Reemplaza tu progreso y tus ajustes actuales por los de la copia.") },
            confirmButton = { TextButton(onClick = {
                aImportar = null
                runCatching { Respaldo.restaura(r, progreso, ajustes) }
                    .onSuccess { sistema.aviso("Progreso importado", false); sistema.reinicia() }
                    .onFailure { sistema.aviso("La copia está dañada: no se cambió nada", true) }
            }) { Text("Importar", color = Vino) } },
            dismissButton = { TextButton(onClick = { aImportar = null }) { Text("Cancelar", color = Vino) } })
    }
}

/** Créditos, licencias (los textos completos van en la app) y la política de privacidad. */
@Composable
fun AcercaPantalla(volver: () -> Unit) {
    val sistema = rememberSistema()
    val version = sistema.version
    fun asset(n: String) = sistema.archivo(n)
    LazyColumn(Modifier.fillMaxWidth(), contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Encabezado("Ajustes", volver, titulo = "Acerca de") }
        item {
            Tarjeta("ChineseWithOri $version") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OriFigura(Pose.Feliz, Modifier.width(64.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Hecha por Darlan Garcés para estudiar chino a su ritmo. ORI es su mascota, aquí con traje Tang.",
                        fontSize = 14.sp, color = Tinta, modifier = Modifier.weight(1f))
                }
            }
        }
        item {
            Tarjeta("Privacidad") {
                Text("La app no recopila ni comparte datos. No tiene permiso de internet, no usa cuentas, anuncios ni análisis. " +
                    "Tu progreso, tu perfil y tus ajustes se guardan solo en tu teléfono; las copias que exportas quedan donde tú las guardes. " +
                    "La voz usa el motor de texto a voz de tu teléfono.", fontSize = 14.sp, color = Tinta, lineHeight = 20.sp)
            }
        }
        item {
            Tarjeta("Créditos") {
                for ((t, d) in listOf(
                    "Trazos de los caracteres" to "Make Me a Hanzi (github.com/skishore/makemeahanzi), Arphic Public License y LGPL.",
                    "Frases y formas tradicionales" to "Tatoeba (CC BY 2.0 FR) y CC-CEDICT (CC BY-SA 4.0).",
                    "Letra de los títulos" to "Playfair Display, SIL Open Font License 1.1.",
                    "Íconos" to "Material Design Icons de Google, Apache 2.0.",
                )) {
                    Text(t, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Tinta, modifier = Modifier.padding(top = 8.dp))
                    Text(d, fontSize = 13.sp, color = TextoSuave)
                }
            }
        }
        for ((titulo, archivo) in listOf("Licencia de los trazos" to "TRAZOS-LICENCIA.txt", "Otras licencias" to "OTRAS-LICENCIAS.txt", "Licencia de la letra" to "FUENTE-LICENCIA.txt")) {
            val texto = asset(archivo) ?: continue
            item {
                var abierta by remember { mutableStateOf(false) }
                Tarjeta(titulo) {
                    Text(if (abierta) texto else texto.take(220) + if (texto.length > 220) "…" else "", fontSize = 12.sp, color = TextoSuave, lineHeight = 16.sp)
                    if (texto.length > 220) TextButton(onClick = { abierta = !abierta }) { Text(if (abierta) "Ver menos" else "Ver completa", color = Vino) }
                }
            }
        }
    }
}

// ---------- piezas de la pantalla de ajustes ----------

@Composable
private fun Tarjeta(titulo: String, contenido: @Composable () -> Unit) {
    TarjetaBlanca {
        Column(Modifier.padding(16.dp)) {
            Text(titulo, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Vino, fontFamily = Playfair)
            Spacer(Modifier.height(8.dp))
            contenido()
        }
    }
}

@Composable
private fun Etiqueta(texto: String) = Text(texto, Modifier.padding(top = 12.dp, bottom = 4.dp), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Tinta)

@Composable
private fun Interruptor(texto: String, valor: Boolean, enabled: Boolean = true, cambia: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable(enabled = enabled) { cambia(!valor) }.padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(texto, Modifier.weight(1f), fontSize = 15.sp, color = if (enabled) Tinta else TextoSuave)
        Switch(valor, cambia, enabled = enabled, colors = SwitchDefaults.colors(checkedTrackColor = Vino, checkedThumbColor = Color.White,
            uncheckedTrackColor = OroClaro, uncheckedBorderColor = Oro, uncheckedThumbColor = Oro))
    }
}

/** Chips de una sola opción (la elegida en dorado claro). */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun <T> Opciones(valores: List<T>, actual: T, nombre: (T) -> String, elige: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (v in valores) {
            val si = v == actual
            Text(nombre(v), Modifier.clip(RoundedCornerShape(14.dp)).background(if (si) OroClaro else Crema).clickable { elige(v) }
                .padding(horizontal = 14.dp, vertical = 9.dp), fontSize = 14.sp, color = if (si) Vino else Tinta,
                fontWeight = if (si) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

@Composable
private fun Fila(icono: ImageVector, texto: String, alTocar: () -> Unit) = Fila(icono, texto, Vino, alTocar)

@Composable
private fun Fila(icono: ImageVector, texto: String, color: Color, alTocar: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = alTocar).padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, Modifier.size(22.dp), tint = color)
        Spacer(Modifier.width(12.dp))
        Text(texto, fontSize = 15.sp, color = if (color == Vino) Tinta else color)
    }
}
