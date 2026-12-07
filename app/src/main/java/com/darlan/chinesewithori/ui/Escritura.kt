package com.darlan.chinesewithori.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.key
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.datos.Clave
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Palabra
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.escritura.LienzoCaracter
import com.darlan.chinesewithori.escritura.Modo
import com.darlan.chinesewithori.voz.Voz

/** Pasos para aprender un carácter: verlo, repasarlo encima dos veces y escribirlo de memoria. */
private val PASOS = listOf(
    Modo.Mirar to "Mira el orden de los trazos (toca para repetir)",
    Modo.Guiado to "Repasa encima, trazo a trazo",
    Modo.Guiado to "Otra vez, repasa encima",
    Modo.Memoria to "Ahora de memoria",
)

@Composable
fun EscrituraPantalla(
    titulo: String, caracteres: List<String>, palabrasDe: List<Palabra>, desde: Int,
    contenido: Contenido, progreso: Progreso, voz: Voz, salir: () -> Unit,
) {
    var i by remember { mutableIntStateOf(desde.coerceIn(0, (caracteres.size - 1).coerceAtLeast(0))) }
    var paso by remember(i) { mutableIntStateOf(0) }
    var terminado by remember(i, paso) { mutableStateOf<Int?>(null) } // fallos al terminar el paso
    if (caracteres.isEmpty()) { LaunchedEffect(Unit) { salir() }; return }
    val c = caracteres[i.coerceAtMost(caracteres.size - 1)]
    val trazo = contenido.trazos.getValue(c)
    val palabras = palabrasDe.filter { c in it.caracteres }
    val (modo, instruccion) = PASOS[paso]

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Encabezado(titulo, salir, derecha = { Text("${i + 1} / ${caracteres.size}", color = Oro, fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp)) })
        SelectorEscritura(Modifier.fillMaxWidth())
        Spacer(Modifier.padding(4.dp))
        BarraAvance((i + paso / PASOS.size.toFloat()) / caracteres.size, color = Vino)
        Spacer(Modifier.padding(6.dp))
        // palabras de la lección que lo usan (en el modo de memoria no se muestra el carácter)
        for (p in palabras.take(3)) {
            val visible = if (modo == Modo.Memoria && terminado == null) p.texto.replace(c, "＿") else p.texto
            Text("$visible  ${p.pinyin} — ${p.es}", style = MaterialTheme.typography.bodyLarge)
        }
        Text("${trazo.s.size} trazos", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.padding(4.dp))
        Text("Paso ${paso + 1} de ${PASOS.size}: $instruccion", fontWeight = FontWeight.Bold, color = Vino, fontSize = 17.sp)
        Spacer(Modifier.padding(4.dp))
        // lienzo nuevo en cada paso: los pasos 2 y 3 usan el mismo modo (Guiado) y, sin esto, el 3 empezaba ya terminado
        key(i, paso) {
            LienzoCaracter(trazo, modo, Modifier.fillMaxWidth().widthIn(max = 420.dp),
                onTermina = { fallos ->
                    terminado = fallos
                    if (modo == Modo.Memoria) progreso.responde(Clave.escritura(c), bien = fallos <= 1)
                })
        }
        Spacer(Modifier.padding(6.dp))
        val fallos = terminado
        if (fallos != null) Text(
            when {
                fallos == 0 -> "¡Perfecto! 完美"
                fallos <= 1 -> "¡Bien! Un solo error."
                else -> "Lo lograste con $fallos errores. Practícalo otra vez."
            },
            color = if (fallos <= 1) Verde else Alerta, fontWeight = FontWeight.Bold,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            BotonIcono(Icons.AutoMirrored.Filled.VolumeUp, "Escuchar") { voz.di(palabras.firstOrNull()?.texto ?: c, lento = true) }
            if (paso > 0) OutlinedButton(onClick = { paso-- }) { Text("Atrás") }
            val ultimo = paso == PASOS.lastIndex
            val puedeSeguir = modo == Modo.Mirar || fallos != null
            Button(enabled = puedeSeguir, onClick = {
                when {
                    !ultimo -> paso++
                    i < caracteres.lastIndex -> i++
                    else -> salir()
                }
            }) { Text(if (!ultimo) "Siguiente paso" else if (i < caracteres.lastIndex) "Siguiente carácter" else "Terminar") }
        }
        if (paso == PASOS.lastIndex && fallos != null && fallos > 1) TextButton(onClick = { paso = 1 }) { Text("Repasar este carácter otra vez") }
        Row {
            if (i > 0) TextButton(onClick = { i-- }) { ConIcono(Icons.AutoMirrored.Filled.NavigateBefore, "Anterior") }
            if (i < caracteres.lastIndex) TextButton(onClick = { i++ }) { Text("Saltar"); Icon(Icons.AutoMirrored.Filled.NavigateNext, contentDescription = null, Modifier.size(18.dp)) }
        }
    }
}
