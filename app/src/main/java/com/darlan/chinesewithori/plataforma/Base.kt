package com.darlan.chinesewithori.plataforma

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import java.time.LocalDate

// La carpeta plataforma/ tiene lo único que cambia entre el teléfono y la versión web (web/src/wasmJsMain/kotlin/plataforma/):
// el resto del código es el mismo en las dos. Cada archivo de aquí tiene su gemelo web con los mismos nombres.

/** Hoy (fecha del teléfono), en días desde el 1 de enero de 1970. */
fun hoyEpoch(): Long = LocalDate.now().toEpochDay()

/** El botón o gesto «atrás» del sistema. */
@Composable
fun AlVolver(activo: Boolean = true, accion: () -> Unit) = BackHandler(activo, accion)

/** Mantiene la pantalla encendida mientras se lee (si la persona lo pidió). */
@Composable
fun PantallaEncendida(si: Boolean) {
    val vista = LocalView.current
    DisposableEffect(si) { vista.keepScreenOn = si; onDispose { vista.keepScreenOn = false } }
}
