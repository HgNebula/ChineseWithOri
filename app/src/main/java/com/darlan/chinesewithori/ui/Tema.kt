package com.darlan.chinesewithori.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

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
