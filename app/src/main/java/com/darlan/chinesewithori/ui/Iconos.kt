package com.darlan.chinesewithori.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp

// En la app no se usan emojis: los íconos son los de Material Design (androidx.compose.material:material-icons-extended).

/** Ícono seguido de un texto, para usar dentro de un botón (o de una fila). */
@Composable
fun ConIcono(icono: ImageVector, texto: String, tamano: Dp = 18.dp, fontSize: TextUnit = TextUnit.Unspecified, color: Color? = null) {
    if (color != null) Icon(icono, contentDescription = null, Modifier.size(tamano), tint = color)
    else Icon(icono, contentDescription = null, Modifier.size(tamano))
    Spacer(Modifier.width(6.dp))
    Text(texto, fontSize = fontSize)
}

/** Botón «volver» con flecha. */
@Composable
fun BotonVolver(texto: String, alTocar: () -> Unit) {
    TextButton(onClick = alTocar) { ConIcono(Icons.AutoMirrored.Filled.ArrowBack, texto) }
}

/** Solo ícono (con descripción para lectores de pantalla). */
@Composable
fun BotonIcono(icono: ImageVector, descripcion: String, tamano: Dp = 24.dp, alTocar: () -> Unit) {
    TextButton(onClick = alTocar) { Icon(icono, contentDescription = descripcion, Modifier.size(tamano)) }
}
