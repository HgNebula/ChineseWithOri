package com.darlan.chinesewithori.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.darlan.chinesewithori.R

// Paleta: papel crema, vino y dorado (estilo de las propuestas de diseño del usuario).
val Vino = Color(0xFF6B1D2F)
val VinoOscuro = Color(0xFF4A1120)
val Oro = Color(0xFFC29A45)
val OroClaro = Color(0xFFF1E4C3)
val Crema = Color(0xFFFAF4EC)
val Tinta = Color(0xFF2A1F22)
val TextoSuave = Color(0xFF7A6B6E)
val Linea = Color(0xFFE9DCC8)

/** Color de acento de la app (antes rojo; ahora vino). */
val Rojo = Vino
val Papel = Crema
val Verde = Color(0xFF3E8E5A)
val VerdeClaro = Color(0xFFDDEFD9)
val RojoClaro = Color(0xFFF6DEDC)
val Alerta = Color(0xFFD64545)

/**
 * Playfair Display (SIL OFL, licencia en assets/FUENTE-LICENCIA.txt), incluida en la app: algunos teléfonos (como los TECNO
 * con HiOS) cambian la serif del sistema por su propia letra, y así los títulos se ven igual en todos.
 * Son fuentes variables: cada peso se pide con su ajuste de grosor.
 */
@OptIn(ExperimentalTextApi::class)
val Playfair = FontFamily(
    listOf(400 to FontWeight.Normal, 600 to FontWeight.SemiBold, 700 to FontWeight.Bold).flatMap { (g, peso) ->
        listOf(
            Font(R.font.playfair, weight = peso, style = FontStyle.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(g))),
            Font(R.font.playfair_cursiva, weight = peso, style = FontStyle.Italic, variationSettings = FontVariation.Settings(FontVariation.weight(g))),
        )
    }
)

@Composable
fun Tema(contenido: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Vino, onPrimary = Color.White,
            secondary = Oro, onSecondary = Color.White,
            background = Crema, surface = Crema, onBackground = Tinta, onSurface = Tinta,
            surfaceVariant = Color(0xFFF3E9DA), onSurfaceVariant = TextoSuave,
            outline = Oro, outlineVariant = Linea,
            secondaryContainer = OroClaro, onSecondaryContainer = VinoOscuro,
        ),
        content = contenido,
    )
}
