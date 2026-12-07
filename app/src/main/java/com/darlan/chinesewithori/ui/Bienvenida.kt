package com.darlan.chinesewithori.ui

import com.darlan.chinesewithori.plataforma.AlVolver
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darlan.chinesewithori.datos.Ajustes
import com.darlan.chinesewithori.ori.Globo
import com.darlan.chinesewithori.ori.OriFigura
import com.darlan.chinesewithori.ori.Pitidos
import com.darlan.chinesewithori.ori.Pose
import com.darlan.chinesewithori.ori.largoSinMarcas
import com.darlan.chinesewithori.ori.sinMovimiento
import kotlinx.coroutines.delay

/**
 * La primera vez que se abre la app: ORI saluda, pregunta tu nombre, tu nivel y tu meta diaria, y ofrece el recorrido.
 * terminar(true) = quiere el recorrido.
 */
@Composable
fun BienvenidaPantalla(ajustes: Ajustes, pitidos: Pitidos?, terminar: (recorrido: Boolean) -> Unit) {
    var paso by remember { mutableIntStateOf(0) }
    var nombre by remember { mutableStateOf(ajustes.nombre.value) }
    AlVolver(paso > 0) { paso-- }
    val hola = nombre.trim().let { if (it.isEmpty()) "" else ", $it" }
    val (pose, texto) = when (paso) {
        0 -> Pose.Feliz to "¡你好! Soy **ORI**. Hoy me puse mi traje Tang para acompañarte a aprender chino: lecciones, lecturas, escritura y repaso."
        1 -> Pose.Normal to "Antes de empezar, ¿cómo te llamo?"
        2 -> Pose.Piensa to "¡Mucho gusto$hola! ¿Cuánto chino sabes ya? Y, ¿cuántos ejercicios quieres hacer al día? Lo puedes cambiar cuando quieras en Ajustes."
        else -> Pose.Senala to "¡Todo listo$hola! ¿Te muestro la app en un minuto? Te señalo cada parte y te explico para qué sirve."
    }
    val largo = largoSinMarcas(texto)
    val rapido = sinMovimiento()
    var visibles by remember(paso) { mutableIntStateOf(if (rapido) Int.MAX_VALUE else 0) }
    LaunchedEffect(paso) { while (visibles < largo) { delay(24); visibles++; if (visibles % 3 == 0) pitidos?.pita() } }

    Column(Modifier.fillMaxSize().background(Crema).verticalScroll(rememberScrollState()).imePadding().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.Center) {
            repeat(4) { i -> Box(Modifier.padding(4.dp).size(if (i == paso) 22.dp else 8.dp, 8.dp).clip(CircleShape).background(if (i <= paso) Vino else Linea)) }
        }
        Spacer(Modifier.height(12.dp))
        Text("ChineseWithOri", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Vino, fontFamily = Playfair)
        Spacer(Modifier.height(12.dp))
        OriFigura(pose, Modifier.width(if (paso == 2) 96.dp else 140.dp), hablando = visibles < largo, salto = paso + 1)
        Globo(Modifier.fillMaxWidth().padding(top = 8.dp), texto, visibles, alCompletar = { visibles = Int.MAX_VALUE })
        Spacer(Modifier.height(18.dp))
        AnimatedContent(paso, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "paso") { p ->
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                when (p) {
                    0 -> BotonVino("Empezar", Modifier.fillMaxWidth()) { paso = 1 }
                    1 -> {
                        OutlinedTextField(nombre, { nombre = it.take(24) }, Modifier.fillMaxWidth(), label = { Text("Tu nombre") },
                            singleLine = true, shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Vino, unfocusedBorderColor = Oro, focusedLabelColor = Vino,
                                focusedContainerColor = Color.White, unfocusedContainerColor = Color.White),
                            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onNext = { ajustes.ponNombre(nombre); paso = 2 }))
                        Spacer(Modifier.height(14.dp))
                        BotonVino("Continuar", Modifier.fillMaxWidth()) { ajustes.ponNombre(nombre); paso = 2 }
                        TextButton(onClick = { ajustes.ponNombre(""); nombre = ""; paso = 2 }) { Text("Prefiero no decirlo", color = TextoSuave) }
                    }
                    2 -> {
                        NIVELES.forEachIndexed { i, n -> OpcionGrande(n, listOf("Nunca he estudiado chino", "Conozco algunas palabras y caracteres", "Puedo leer textos sencillos")[i],
                            ajustes.nivel.intValue == i) { ajustes.ponNivel(i) } }
                        Text("Ejercicios al día", Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 6.dp), fontWeight = FontWeight.SemiBold, color = Tinta)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            for ((n, nom) in METAS_DIARIAS) {
                                val si = ajustes.metaDiaria.intValue == n
                                Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(if (si) OroClaro else Color.White)
                                    .border(1.5.dp, if (si) Vino else Linea, RoundedCornerShape(14.dp)).clickable { ajustes.ponMetaDiaria(n) }.padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$n", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Vino, fontFamily = Playfair)
                                    Text(nom, fontSize = 12.sp, color = TextoSuave)
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        BotonVino("Continuar", Modifier.fillMaxWidth()) { paso = 3 }
                    }
                    else -> {
                        BotonVino("Sí, muéstrame la app", Modifier.fillMaxWidth()) { ajustes.ponBienvenidaVista(); terminar(true) }
                        TextButton(onClick = { ajustes.ponBienvenidaVista(); ajustes.ponGuiaVista(true); terminar(false) }) {
                            Text("Ahora no (está en Ajustes > ORI)", color = TextoSuave, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpcionGrande(titulo: String, detalle: String, elegida: Boolean, elige: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(16.dp)).background(if (elegida) OroClaro else Color.White)
        .border(1.5.dp, if (elegida) Vino else Linea, RoundedCornerShape(16.dp)).clickable(onClick = elige).padding(14.dp)) {
        Text(titulo, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = if (elegida) Vino else Tinta)
        Text(detalle, fontSize = 13.sp, color = TextoSuave)
    }
}
