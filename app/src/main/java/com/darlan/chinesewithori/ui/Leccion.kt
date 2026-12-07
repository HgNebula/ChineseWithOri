package com.darlan.chinesewithori.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Leccion
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.datos.tipoEnEspanol
import com.darlan.chinesewithori.voz.Voz

/** Caracteres de la lección (sin repetir y con orden de trazos), en el orden en que aparecen. */
fun caracteresDe(l: Leccion, contenido: Contenido) = l.palabras.flatMap { it.caracteres }.distinct().filter { it in contenido.trazos }

@Composable
fun LeccionPantalla(
    leccion: Leccion, contenido: Contenido, progreso: Progreso, voz: Voz,
    volver: () -> Unit, practicar: () -> Unit, escribir: (desde: Int) -> Unit, examen: () -> Unit,
    /** Ejercicios de gramática y frases (ordenar y completar). */
    gramatica: () -> Unit = {},
    /** Abre el texto de la lección en el lector (null si no está). */
    leer: (() -> Unit)? = null,
) {
    progreso.cambios.intValue
    val caracteres = caracteresDe(leccion, contenido)
    val pinyin = remember(leccion.titulo, contenido) { pinyinDe(leccion.titulo, contenido) }
    LazyColumn(Modifier.fillMaxWidth(), contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Encabezado("Lecciones", volver, titulo = "Lección ${leccion.numero}")
            HorizontalDivider(color = Linea)
            Spacer(Modifier.height(12.dp))
            BarraAvance(avance(leccion, contenido, progreso))
        }
        item {
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(leccion.titulo, fontSize = 36.sp, color = Vino, textAlign = TextAlign.Center, lineHeight = 44.sp)
                if (pinyin != null) Text(pinyin, fontSize = 19.sp, color = Tinta, textAlign = TextAlign.Center)
                Text(leccion.tituloEs, fontSize = 20.sp, color = Oro, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                SelectorEscritura()
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                BotonVino("Practicar (ejercicios variados)", Modifier.fillMaxWidth(), alTocar = practicar)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BotonContorno("Leer el texto", Modifier.weight(1f), Oro, enabled = leer != null) { leer?.invoke() }
                    BotonContorno("Gramática y frases", Modifier.weight(1f), Vino, alTocar = gramatica)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    BotonContorno("Aprender a escribir", Modifier.weight(1f), Oro) { escribir(0) }
                    BotonContorno("Prueba de memoria", Modifier.weight(1f), Vino, alTocar = examen)
                }
                Text("${caracteres.size} caracteres para escribir · ${leccion.palabras.size} palabras", Modifier.fillMaxWidth(),
                    fontSize = 13.sp, color = TextoSuave, textAlign = TextAlign.Center)
            }
        }
        item { Seccion("Vocabulario", color = Vino) }
        items(leccion.palabras, key = { it.id }) { p ->
            TarjetaBlanca {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(p.hanzi, Modifier.widthIn(min = 84.dp), fontSize = 32.sp, color = Vino)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.pinyin, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Tinta)
                        Text(p.es, fontSize = 16.sp, color = Oro)
                        val extra = listOf(tipoEnEspanol(p.tipo), p.en).filter { it.isNotBlank() }.joinToString(" · ")
                        if (extra.isNotBlank()) Text(extra, fontSize = 12.sp, color = TextoSuave)
                        p.nota?.let {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = "Ojo", Modifier.size(14.dp), tint = Vino)
                                Text(" $it", fontSize = 12.sp, color = Vino)
                            }
                        }
                    }
                    IconButton(onClick = { voz.di(p.texto, lento = true) }) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "Escuchar", Modifier.size(28.dp), tint = Vino)
                    }
                    val primero = p.caracteres.firstOrNull { it in contenido.trazos }
                    if (primero != null) IconButton(onClick = { escribir(caracteres.indexOf(primero)) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "Escribir", Modifier.size(26.dp), tint = Oro)
                    }
                }
            }
        }
    }
}
