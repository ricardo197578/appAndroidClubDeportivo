package com.clubdeportivoapp

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.clubdeportivoapp.data.repository.AuthRepository
import com.clubdeportivoapp.workers.DailyVencimientosWorker
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class App : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var authRepo: AuthRepository

    // ✅ Forma recomendada (propiedad, sin método duplicado)
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        scheduleDailyVencimientosWork()

        // Seed del admin por defecto (admin / admin123)
        CoroutineScope(Dispatchers.IO).launch {
            authRepo.ensureDefaultAdmin()
        }
    }

    private fun scheduleDailyVencimientosWork() {
        // Programa la próxima ejecución a las 09:00 (hora local)
        val now = LocalDateTime.now()
        var next = now.withHour(9).withMinute(0).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val initialDelayMin = Duration.between(now, next).toMinutes()

        val request = PeriodicWorkRequestBuilder<DailyVencimientosWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(initialDelayMin, TimeUnit.MINUTES)
            .addTag("vencimientos_daily")
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "vencimientos_daily",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                DailyVencimientosWorker.CHANNEL_ID,
                "Vencimientos",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Avisos diarios de vencimientos de cuotas"
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(ch)
        }
    }
}



