package com.darlan.chinesewithori.ui

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import web.Recursos

/** Gemelo web de plataforma/Fuentes.kt: la misma Playfair Display, leída al arrancar (Main.kt). */
val Playfair: FontFamily by lazy {
    FontFamily(
        Font("Playfair", Recursos.playfair, FontWeight.Normal, FontStyle.Normal),
        Font("Playfair-Cursiva", Recursos.playfairCursiva, FontWeight.Normal, FontStyle.Italic),
    )
}
