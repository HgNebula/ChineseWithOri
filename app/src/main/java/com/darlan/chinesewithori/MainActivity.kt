package com.darlan.chinesewithori

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.darlan.chinesewithori.aviso.Recordatorio
import com.darlan.chinesewithori.datos.Ajustes
import com.darlan.chinesewithori.datos.Contenido
import com.darlan.chinesewithori.datos.Progreso
import com.darlan.chinesewithori.datos.carga
import com.darlan.chinesewithori.ori.Pitidos
import com.darlan.chinesewithori.voz.Voz

/** La app en el teléfono: prepara lo propio de Android y dibuja [App], que es la misma que en la versión web. */
class MainActivity : ComponentActivity() {
    private lateinit var voz: Voz
    private val pitidos by lazy { Pitidos() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // barras del sistema con íconos oscuros (el fondo de la app es claro)
        val claro = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = claro, navigationBarStyle = claro)
        val simplificado = Contenido.carga(this)
        val ajustes = Ajustes(this)
        val progreso = Progreso(this)
        voz = Voz(this)
        // el recordatorio se vuelve a programar al abrir (por si se actualizó la app o cambió la hora del teléfono)
        if (ajustes.recordatorio.valor && Recordatorio.permitido(this)) Recordatorio.programa(this, ajustes.horaAviso.intValue)
        setContent { App(simplificado, ajustes, progreso, voz, pitidos) }
    }

    override fun onDestroy() {
        pitidos.cierra()
        voz.cierra()
        super.onDestroy()
    }
}
