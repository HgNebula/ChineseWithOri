package com.darlan.chinesewithori.plataforma

import androidx.compose.runtime.Composable

// Gemelo web de app/src/main/java/com/darlan/chinesewithori/plataforma/Base.kt (mismos nombres).

/** Hoy (fecha del navegador), en días desde el 1 de enero de 1970. */
fun hoyEpoch(): Long = hoyEpochJs().toLong()

/** En la web no hay botón «atrás» del sistema: se vuelve con los botones de la propia app. */
@Composable
@Suppress("UNUSED_PARAMETER")
fun AlVolver(activo: Boolean = true, accion: () -> Unit) {}

/** El navegador ya mantiene la pantalla encendida mientras se usa la página. */
@Composable
@Suppress("UNUSED_PARAMETER")
fun PantallaEncendida(si: Boolean) {}
