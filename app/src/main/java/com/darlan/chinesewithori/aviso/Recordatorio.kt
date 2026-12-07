package com.darlan.chinesewithori.aviso

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.darlan.chinesewithori.MainActivity
import com.darlan.chinesewithori.R
import com.darlan.chinesewithori.datos.Progreso
import java.util.Calendar

/**
 * Recordatorio diario para estudiar: una alarma inexacta (no pide permisos especiales) a la hora elegida. Al sonar, si ese día
 * todavía no estudiaste, muestra una notificación de ORI. Se vuelve a programar al reiniciar el teléfono.
 */
object Recordatorio {
    private const val CANAL = "recordatorio"
    private const val ID = 1

    fun programa(ctx: Context, hora: Int) {
        val c = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hora); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        alarmas(ctx).setInexactRepeating(AlarmManager.RTC_WAKEUP, c.timeInMillis, AlarmManager.INTERVAL_DAY, intento(ctx))
    }

    fun cancela(ctx: Context) = alarmas(ctx).cancel(intento(ctx))

    /** ¿Se pueden mostrar notificaciones? (desde Android 13 hay que pedir permiso). */
    fun permitido(ctx: Context) = Build.VERSION.SDK_INT < 33 ||
        ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    private fun alarmas(ctx: Context) = ctx.getSystemService(AlarmManager::class.java)
    private fun intento(ctx: Context) = PendingIntent.getBroadcast(ctx, 0, Intent(ctx, AvisoReceptor::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    internal fun muestra(ctx: Context) {
        if (!permitido(ctx)) return
        val progreso = Progreso(ctx)
        if (progreso.hechosHoy() > 0) return // hoy ya estudió: no molestar
        val nm = ctx.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CANAL, "Recordatorio diario", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Un aviso de ORI a la hora que elijas, si ese día todavía no estudiaste"
        })
        val pendientes = progreso.pendientes().size
        val racha = progreso.racha()
        val texto = when {
            racha > 1 -> "Llevas $racha días seguidos. ¡No pierdas la racha! 加油"
            pendientes > 0 -> "Tienes $pendientes cosas por repasar hoy. Son unos minutos. 加油"
            else -> "Unos minutos de chino hoy y se enciende otro farol en tu muralla. 加油"
        }
        val abrir = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, CANAL).setSmallIcon(R.drawable.ic_aviso).setContentTitle("ORI te espera")
            .setContentText(texto).setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setContentIntent(abrir).setAutoCancel(true).build()
        runCatching { NotificationManagerCompat.from(ctx).notify(ID, n) }
    }
}

/** Recibe la alarma diaria (muestra el aviso) y el reinicio del teléfono (vuelve a programarla). */
class AvisoReceptor : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val prefs = ctx.getSharedPreferences("ajustes", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("aviso.activo", false)) return
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) Recordatorio.programa(ctx, prefs.getInt("aviso.hora", 20))
        else Recordatorio.muestra(ctx)
    }
}
