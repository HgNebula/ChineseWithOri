package com.darlan.chinesewithori.ui

import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.darlan.chinesewithori.R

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
