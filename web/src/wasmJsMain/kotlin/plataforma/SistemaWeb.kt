package com.darlan.chinesewithori.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.darlan.chinesewithori.plataforma.abreArchivoJs
import com.darlan.chinesewithori.plataforma.avisoJs
import com.darlan.chinesewithori.plataforma.descargaJs
import com.darlan.chinesewithori.plataforma.recargaJs
import web.Recursos

/** Gemelo web de plataforma/SistemaAndroid.kt: avisos en la página, descargar y abrir archivos, sin recordatorio. */
@Composable
fun rememberSistema(): Sistema = remember {
    fun aviso(t: String, largo: Boolean) = runCatching { avisoJs(t, if (largo) 3500 else 2000) }.let { }
    Sistema(
        aviso = ::aviso,
        exporta = { nombre, texto -> descargaJs(nombre, texto()); aviso("Progreso descargado", false) },
        importa = { alLeer -> abreArchivoJs(alLeer) { aviso("No se pudo leer el archivo", true) } },
        reinicia = { recargaJs() },
        conRecordatorio = false,
        activaRecordatorio = { _, listo -> listo(false) },
        programaRecordatorio = {},
        cancelaRecordatorio = {},
        abreAjustesVoz = null,
        version = "· demo web",
        archivo = { Recursos.licencias[it] },
        esWeb = true,
    )
}
