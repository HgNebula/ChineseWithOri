package com.darlan.chinesewithori.ui

import android.app.Activity
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.darlan.chinesewithori.aviso.Recordatorio

/** El sistema en Android: Toast, selector de archivos del sistema, permiso de notificaciones y AlarmManager. */
@Composable
fun rememberSistema(): Sistema {
    val ctx = LocalContext.current
    fun aviso(texto: String, largo: Boolean = false) = Toast.makeText(ctx, texto, if (largo) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()

    var aEscribir by remember { mutableStateOf<(() -> String)?>(null) }
    val exportar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val texto = aEscribir; aEscribir = null
        if (uri == null || texto == null) return@rememberLauncherForActivityResult
        val ok = runCatching { ctx.contentResolver.openOutputStream(uri)!!.use { it.write(texto().toByteArray()) } }.isSuccess
        aviso(if (ok) "Progreso guardado" else "No se pudo guardar el archivo")
    }
    var alLeer by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val importar = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val f = alLeer; alLeer = null
        if (uri == null || f == null) return@rememberLauncherForActivityResult
        runCatching { ctx.contentResolver.openInputStream(uri)!!.use { it.readBytes().decodeToString() } }
            .onSuccess(f).onFailure { aviso("No se pudo leer el archivo", largo = true) }
    }
    var trasPermiso by remember { mutableStateOf<Pair<Int, (Boolean) -> Unit>?>(null) }
    val pidePermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { si ->
        val (hora, listo) = trasPermiso ?: return@rememberLauncherForActivityResult
        trasPermiso = null
        if (si) Recordatorio.programa(ctx, hora) else aviso("Sin permiso de notificaciones no puedo avisarte", largo = true)
        listo(si)
    }

    return remember {
        Sistema(
            aviso = { t, largo -> aviso(t, largo) },
            exporta = { nombre, texto -> aEscribir = texto; exportar.launch(nombre) },
            importa = { f -> alLeer = f; importar.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) },
            reinicia = { (ctx as? Activity)?.recreate() },
            conRecordatorio = true,
            activaRecordatorio = { hora, listo ->
                if (Build.VERSION.SDK_INT >= 33 && !Recordatorio.permitido(ctx)) {
                    trasPermiso = hora to listo; pidePermiso.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                } else { Recordatorio.programa(ctx, hora); listo(true) }
            },
            programaRecordatorio = { Recordatorio.programa(ctx, it) },
            cancelaRecordatorio = { Recordatorio.cancela(ctx) },
            abreAjustesVoz = {
                runCatching { ctx.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                    .onFailure { ctx.startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }
            },
            version = runCatching { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName }.getOrNull() ?: "",
            archivo = { n -> runCatching { ctx.assets.open(n).use { it.readBytes().decodeToString() } }.getOrNull() },
        )
    }
}
