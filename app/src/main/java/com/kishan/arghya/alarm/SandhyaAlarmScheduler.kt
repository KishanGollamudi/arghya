package com.kishan.arghya.alarm

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import com.kishan.arghya.R
import com.kishan.arghya.data.local.UserProfileStore
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.domain.PanchangEngine
import kotlinx.coroutines.flow.first

/**
 * Schedules daily shifting Trikala Sandhya reminders 10 minutes before each computed window
 * (Pratah, Madhyahnika, and Sayam) using [PanchangEngine] offline solar ephemeris math.
 *
 * Uses [AlarmManager.setExactAndAllowWhileIdle] when [AlarmManager.canScheduleExactAlarms] is granted,
 * gracefully falling back to [AlarmManager.setAndAllowWhileIdle] otherwise.
 */
object SandhyaAlarmScheduler {

    const val CHANNEL_ID = "arghya_sandhya_reminders_v1"
    const val EXTRA_PERIOD_NAME = "extra_sandhya_period_name"
    const val EXTRA_WINDOW_START_TEXT = "extra_window_start_text"
    const val EXTRA_WINDOW_END_TEXT = "extra_window_end_text"
    const val EXTRA_CITY_NAME = "extra_city_name"

    private const val LEAD_TIME_MILLIS = 10L * 60_000L // 10 minutes before Sandhya start
    private const val ONE_DAY_MILLIS = 86_400_000L

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (notificationManager.getNotificationChannel(CHANNEL_ID) != null) return

        val bellSoundUri = Uri.parse("android.resource://${context.packageName}/${R.raw.temple_bell}")
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        // Standard notification channel: respects system Do Not Disturb unless overridden by user
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_sandhya_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.notification_channel_sandhya_desc)
            setSound(bellSoundUri, audioAttributes)
            enableVibration(false)
            setBypassDnd(false)
        }
        notificationManager.createNotificationChannel(channel)
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
    }

    /**
     * Reads saved profile preferences and either schedules or cancels all 3 Trikala Sandhya alarms.
     */
    suspend fun syncFromSavedPreferences(context: Context, nowMillis: Long = System.currentTimeMillis()) {
        val store = UserProfileStore(context)
        val profile = store.profileFlow.first()
        if (!profile.sandhyaRemindersEnabled) {
            cancelAll(context)
            return
        }
        val city = store.readLastResolvedCityOrManual(profile)
        scheduleAllForCity(context, city, nowMillis)
    }

    /**
     * Schedules the next upcoming alarm for each of Pratah, Madhyahnika, and Sayam Sandhya
     * (10 minutes prior to the window start). If today's trigger has already passed, computes
     * tomorrow's shifting Sunrise / Solar Noon / Sunset via [PanchangEngine] and schedules tomorrow.
     */
    fun scheduleAllForCity(
        context: Context,
        city: CityKshetra,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val todayInfo = PanchangEngine.compute(city, nowMillis)
        val tomorrowInfo = PanchangEngine.compute(city, nowMillis + ONE_DAY_MILLIS)

        SandhyaPeriod.entries.forEach { period ->
            val todayWindow = todayInfo.sandhyaWindows.first { it.period == period }
            val tomorrowWindow = tomorrowInfo.sandhyaWindows.first { it.period == period }

            val todayTrigger = todayWindow.startEpochMillis - LEAD_TIME_MILLIS
            val (triggerAtMillis, targetWindow) = if (todayTrigger > nowMillis + 15_000L) {
                todayTrigger to todayWindow
            } else {
                (tomorrowWindow.startEpochMillis - LEAD_TIME_MILLIS) to tomorrowWindow
            }

            val pendingIntent = buildAlarmPendingIntent(
                context = context,
                period = period,
                windowStartText = targetWindow.formattedStart,
                windowEndText = targetWindow.formattedEnd,
                cityName = city.displayName
            )

            scheduleSafely(alarmManager, context, triggerAtMillis, pendingIntent)
        }
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        SandhyaPeriod.entries.forEach { period ->
            val intent = Intent(context, SandhyaAlarmReceiver::class.java)
            val pi = PendingIntent.getBroadcast(
                context,
                requestCodeFor(period),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pi != null) {
                alarmManager.cancel(pi)
                pi.cancel()
            }
        }
    }

    private fun scheduleSafely(
        alarmManager: AlarmManager,
        context: Context,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent
    ) {
        try {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        period: SandhyaPeriod,
        windowStartText: String,
        windowEndText: String,
        cityName: String
    ): PendingIntent {
        val intent = Intent(context, SandhyaAlarmReceiver::class.java).apply {
            putExtra(EXTRA_PERIOD_NAME, period.name)
            putExtra(EXTRA_WINDOW_START_TEXT, windowStartText)
            putExtra(EXTRA_WINDOW_END_TEXT, windowEndText)
            putExtra(EXTRA_CITY_NAME, cityName)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCodeFor(period),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun requestCodeFor(period: SandhyaPeriod): Int = when (period) {
        SandhyaPeriod.PRATAH -> 4101
        SandhyaPeriod.MADHYAHNIKA -> 4102
        SandhyaPeriod.SAYAM -> 4103
    }
}
