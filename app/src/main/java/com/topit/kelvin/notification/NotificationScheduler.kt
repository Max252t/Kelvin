package com.topit.kelvin.notification

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.topit.kelvin.worker.WeatherNotificationWorker
import java.util.concurrent.TimeUnit

private const val WORK_NAME = "kelvin_weather_notification"

object NotificationScheduler {

    fun schedule(context: Context, intervalHours: Int) {
        val request = PeriodicWorkRequestBuilder<WeatherNotificationWorker>(
            intervalHours.toLong(), TimeUnit.HOURS,
            15L, TimeUnit.MINUTES,          // flex window
        ).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
