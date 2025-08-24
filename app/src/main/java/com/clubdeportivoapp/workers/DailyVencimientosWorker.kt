package com.clubdeportivoapp.workers

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.clubdeportivoapp.MainActivity
import com.clubdeportivoapp.R
import com.clubdeportivoapp.data.repository.SocioRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate

@HiltWorker
class DailyVencimientosWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repo: SocioRepository
) : CoroutineWorker(appContext, params) {

    companion object {
        const val CHANNEL_ID = "vencimientos_channel"
        const val NOTIF_ID = 1001
        const val EXTRA_DEST = "dest" // deep-link a la pantalla
    }

    override suspend fun doWork(): Result {
        val hoy = LocalDate.now()
        val socios = repo.sociosQueVencen(hoy)
        if (socios.isEmpty()) return Result.success()

        val count = socios.size
        val title = "Vencimientos de hoy"
        val text = if (count == 1) "1 socio vence hoy" else "$count socios vencen hoy"

        // Deep link a la pantalla de Vencimientos
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_DEST, "vencimientos")
        }
        val pi = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            // Si tenés un vector propio: .setSmallIcon(R.drawable.ic_notification)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()

        val nm = NotificationManagerCompat.from(applicationContext)

        // Android 13+ requiere POST_NOTIFICATIONS concedido
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                // Sin permiso → no notificamos (evita SecurityException)
                return Result.success()
            }
        }

        // Usuario deshabilitó notificaciones para la app
        if (!nm.areNotificationsEnabled()) {
            return Result.success()
        }

        try {
            nm.notify(NOTIF_ID, notif)
        } catch (_: SecurityException) {
            // Estado de permiso cambió entre chequeo y notify → evitamos crash
        }

        return Result.success()
    }
}
