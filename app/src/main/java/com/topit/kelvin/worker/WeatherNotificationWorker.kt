package com.topit.kelvin.worker

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.topit.kelvin.MainActivity
import com.topit.kelvin.R
import com.topit.kelvin.domain.usecase.GetSavedLocationUseCase
import com.topit.kelvin.domain.usecase.ObserveForecastUseCase
import com.topit.kelvin.domain.usecase.RefreshForecastUseCase
import com.topit.kelvin.ui.emoji
import com.topit.kelvin.ui.labelRes
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Locale

const val NOTIFICATION_CHANNEL_ID = "kelvin_weather"
private const val NOTIFICATION_ID = 1001
private const val PREFS_NAME = "kelvin_settings"
private const val KEY_LANGUAGE = "language"

@HiltWorker
class WeatherNotificationWorker @AssistedInject constructor(
    @Assisted private val appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val getSavedLocation: GetSavedLocationUseCase,
    private val refreshForecast: RefreshForecastUseCase,
    private val observeForecast: ObserveForecastUseCase,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val location = getSavedLocation().first() ?: return Result.success()

        // Best-effort refresh; ignore failure — show cached data if available
        refreshForecast(location.coords)

        val snapshot = runCatching { observeForecast(location.coords).first() }
            .getOrNull() ?: return Result.success()

        val ctx = localizedContext()
        val current = snapshot.current
        val conditionLabel = ctx.getString(current.condition.labelRes())
        val emoji = current.condition.emoji()

        val title = ctx.getString(
            R.string.notification_title,
            "$emoji $conditionLabel",
            current.temperature.toInt(),
        )
        val body = ctx.getString(
            R.string.notification_body,
            current.feelsLike.toInt(),
            current.windSpeedMs.toInt(),
            current.humidityPct,
        )

        postNotification(ctx, title, body)
        return Result.success()
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun localizedContext(): Context {
        val lang = appContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, "") ?: ""
        return if (lang.isNotBlank()) {
            val locale = Locale.forLanguageTag(lang)
            val config = Configuration(appContext.resources.configuration)
            config.setLocale(locale)
            appContext.createConfigurationContext(config)
        } else {
            appContext
        }
    }

    private fun postNotification(ctx: Context, title: String, body: String) {
        val tapIntent = PendingIntent.getActivity(
            appContext,
            0,
            Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(appContext, NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(tapIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        if (NotificationManagerCompat.from(appContext).areNotificationsEnabled()) {
            NotificationManagerCompat.from(appContext).notify(NOTIFICATION_ID, notification)
        }
    }
}
