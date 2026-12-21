package com.kishan.arghya.alarm

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.kishan.arghya.MainActivity
import com.kishan.arghya.R
import com.kishan.arghya.data.local.UserProfileStore
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.PanchangEngine
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.TimeZone

enum class AlarmKind(val requestCode: Int) {
    PRATAH(4101),
    MADHYAHNIKA(4102),
    SAYAM(4103),
    BRAHMA_MUHURTA(4104),
    ABHIJIT_MUHURTA(4105),
    RAHU_KAAL(4106),
    VRATA_EVENING(4107),
    VRATA_MORNING(4108)
}

/**
 * Schedules daily shifting Trikala Sandhya, Brahma Muhurta, Abhijit Muhurta, Rahu Kaal,
 * and Vrata / Ekadashi / Pradosham / Sankashti alerts using [PanchangEngine] offline ephemeris math.
 *
 * Uses [AlarmManager.setExactAndAllowWhileIdle] when permitted, falling back cleanly to
 * [AlarmManager.setAndAllowWhileIdle] otherwise.
 */
object SandhyaAlarmScheduler {

    const val CHANNEL_ID = "arghya_sandhya_reminders_v1"
    const val EXTRA_ALARM_KIND = "extra_alarm_kind"
    const val EXTRA_TITLE = "extra_alarm_title"
    const val EXTRA_BODY = "extra_alarm_body"
    const val EXTRA_PERIOD_NAME = "extra_sandhya_period_name"
    const val EXTRA_WINDOW_START_TEXT = "extra_window_start_text"
    const val EXTRA_WINDOW_END_TEXT = "extra_window_end_text"
    const val EXTRA_CITY_NAME = "extra_city_name"
    const val EXTRA_LEAD_MINUTES = "extra_lead_minutes"

    private const val ONE_MINUTE_MILLIS = 60_000L
    private const val ONE_DAY_MILLIS = 86_400_000L
    private const val TEST_NOTIFICATION_ID = 5999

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

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Posts a real local test notification immediately using the temple-bell notification channel.
     * Returns false if notification permission is denied on Android 13+.
     */
    fun sendTestNotification(context: Context, cityName: String = ""): Boolean {
        ensureNotificationChannel(context)
        if (!hasNotificationPermission(context)) return false

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            TEST_NOTIFICATION_ID,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val body = buildString {
            append("Arghya temple bell reminder is active.")
            if (cityName.isNotBlank()) append(" Panchangam location: $cityName.")
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("अर्घ्य · Arghya Reminder Test")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(TEST_NOTIFICATION_ID, notification)
        return true
    }

    suspend fun syncFromSavedPreferences(context: Context, nowMillis: Long = System.currentTimeMillis()) {
        val store = UserProfileStore(context)
        val profile = store.profileFlow.first()
        if (!profile.hasAnyReminderEnabled) {
            cancelAll(context)
            return
        }
        val city = store.readLastResolvedCityOrManual(profile)
        scheduleFromProfile(context, city, profile, nowMillis)
    }

    fun scheduleFromProfile(
        context: Context,
        city: CityKshetra,
        profile: UserProfile,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val todayInfo = PanchangEngine.compute(city, nowMillis)
        val tomorrowInfo = PanchangEngine.compute(city, nowMillis + ONE_DAY_MILLIS)

        // 1. Trikala Sandhya (Pratah, Madhyahnika, Sayam)
        if (profile.sandhyaRemindersEnabled) {
            val leadMin = profile.sandhyaLeadMinutes.coerceIn(0, 30)
            val leadMs = leadMin * ONE_MINUTE_MILLIS
            listOf(
                SandhyaPeriod.PRATAH to AlarmKind.PRATAH,
                SandhyaPeriod.MADHYAHNIKA to AlarmKind.MADHYAHNIKA,
                SandhyaPeriod.SAYAM to AlarmKind.SAYAM
            ).forEach { (period, kind) ->
                val todayWin = todayInfo.sandhyaWindows.first { it.period == period }
                val tomorrowWin = tomorrowInfo.sandhyaWindows.first { it.period == period }
                val todayTrigger = todayWin.startEpochMillis - leadMs
                val (triggerAt, targetWin) = if (todayTrigger > nowMillis + 15_000L) {
                    todayTrigger to todayWin
                } else {
                    (tomorrowWin.startEpochMillis - leadMs) to tomorrowWin
                }
                val leadText = if (leadMin == 0) "Begins now" else "Begins in $leadMin minutes"
                scheduleAlarm(
                    alarmManager = alarmManager,
                    context = context,
                    kind = kind,
                    triggerAtMillis = triggerAt,
                    title = "${period.titleDevanagari} · ${period.titleIast}",
                    body = "$leadText (${targetWin.formattedStart} – ${targetWin.formattedEnd}) · ${city.displayName}",
                    leadMin = leadMin,
                    cityName = city.displayName
                )
            }
        } else {
            cancelKind(context, alarmManager, AlarmKind.PRATAH)
            cancelKind(context, alarmManager, AlarmKind.MADHYAHNIKA)
            cancelKind(context, alarmManager, AlarmKind.SAYAM)
        }

        // 2. Brahma Muhurta (96 min to 48 min before sunrise)
        if (profile.brahmaMuhurtaEnabled) {
            val leadMin = profile.brahmaMuhurtaLeadMinutes.coerceIn(0, 30)
            val leadMs = leadMin * ONE_MINUTE_MILLIS
            val todayWin = todayInfo.muhurtaKaala.brahmaMuhurta
            val tomorrowWin = tomorrowInfo.muhurtaKaala.brahmaMuhurta
            val todayTrigger = todayWin.startEpochMillis - leadMs
            val (triggerAt, targetWin) = if (todayTrigger > nowMillis + 15_000L) {
                todayTrigger to todayWin
            } else {
                (tomorrowWin.startEpochMillis - leadMs) to tomorrowWin
            }
            val leadText = if (leadMin == 0) "Begins now" else "Begins in $leadMin minutes"
            scheduleAlarm(
                alarmManager, context, AlarmKind.BRAHMA_MUHURTA, triggerAt,
                title = "ब्राह्म मुहूर्त · Brahma Muhurta",
                body = "$leadText (${targetWin.formattedStart} – ${targetWin.formattedEnd}) · ${city.displayName}",
                leadMin = leadMin, cityName = city.displayName
            )
        } else {
            cancelKind(context, alarmManager, AlarmKind.BRAHMA_MUHURTA)
        }

        // 3. Abhijit Muhurta
        if (profile.abhijitMuhurtaEnabled) {
            val leadMin = profile.abhijitLeadMinutes.coerceIn(0, 30)
            val leadMs = leadMin * ONE_MINUTE_MILLIS
            val todayWin = todayInfo.muhurtaKaala.abhijitMuhurta
            val tomorrowWin = tomorrowInfo.muhurtaKaala.abhijitMuhurta
            val todayTrigger = todayWin.startEpochMillis - leadMs
            val (triggerAt, targetWin) = if (todayTrigger > nowMillis + 15_000L) {
                todayTrigger to todayWin
            } else {
                (tomorrowWin.startEpochMillis - leadMs) to tomorrowWin
            }
            val leadText = if (leadMin == 0) "Begins now" else "Begins in $leadMin minutes"
            scheduleAlarm(
                alarmManager, context, AlarmKind.ABHIJIT_MUHURTA, triggerAt,
                title = "अभिजित् मुहूर्त · Abhijit Muhurta",
                body = "$leadText (${targetWin.formattedStart} – ${targetWin.formattedEnd}) · Auspicious midday window",
                leadMin = leadMin, cityName = city.displayName
            )
        } else {
            cancelKind(context, alarmManager, AlarmKind.ABHIJIT_MUHURTA)
        }

        // 4. Rahu Kaal (optional heads-up)
        if (profile.rahuKaalEnabled) {
            val leadMin = profile.rahuKaalLeadMinutes.coerceIn(0, 30)
            val leadMs = leadMin * ONE_MINUTE_MILLIS
            val todayWin = todayInfo.muhurtaKaala.rahuKaal
            val tomorrowWin = tomorrowInfo.muhurtaKaala.rahuKaal
            val todayTrigger = todayWin.startEpochMillis - leadMs
            val (triggerAt, targetWin) = if (todayTrigger > nowMillis + 15_000L) {
                todayTrigger to todayWin
            } else {
                (tomorrowWin.startEpochMillis - leadMs) to tomorrowWin
            }
            val leadText = if (leadMin == 0) "Starts now" else "Starts in $leadMin minutes"
            scheduleAlarm(
                alarmManager, context, AlarmKind.RAHU_KAAL, triggerAt,
                title = "राहु काल · Rahu Kaal",
                body = "$leadText (${targetWin.formattedStart} – ${targetWin.formattedEnd}) · Avoid new beginnings",
                leadMin = leadMin, cityName = city.displayName
            )
        } else {
            cancelKind(context, alarmManager, AlarmKind.RAHU_KAAL)
        }

        // 5. Vrata / Ekadashi / Pradosham / Sankashti alerts (evening before & morning of)
        if (profile.vrataAlertsEnabled) {
            val tz = TimeZone.getTimeZone(city.timeZoneId)
            if (profile.vrataEveningAlertEnabled) {
                val upcomingEvening = findNextVrataEvening(city, tz, nowMillis)
                if (upcomingEvening != null) {
                    val (triggerAt, vrataName, detail) = upcomingEvening
                    scheduleAlarm(
                        alarmManager, context, AlarmKind.VRATA_EVENING, triggerAt,
                        title = "व्रत सूचना · Tomorrow: $vrataName",
                        body = "$detail tomorrow · Prepare for observance",
                        leadMin = 0, cityName = city.displayName
                    )
                } else {
                    cancelKind(context, alarmManager, AlarmKind.VRATA_EVENING)
                }
            } else {
                cancelKind(context, alarmManager, AlarmKind.VRATA_EVENING)
            }

            if (profile.vrataMorningAlertEnabled) {
                val upcomingMorning = findNextVrataMorning(city, tz, nowMillis)
                if (upcomingMorning != null) {
                    val (triggerAt, vrataName, detail) = upcomingMorning
                    scheduleAlarm(
                        alarmManager, context, AlarmKind.VRATA_MORNING, triggerAt,
                        title = "व्रत स्मरण · Today: $vrataName",
                        body = "$detail · ${city.displayName}",
                        leadMin = 0, cityName = city.displayName
                    )
                } else {
                    cancelKind(context, alarmManager, AlarmKind.VRATA_MORNING)
                }
            } else {
                cancelKind(context, alarmManager, AlarmKind.VRATA_MORNING)
            }
        } else {
            cancelKind(context, alarmManager, AlarmKind.VRATA_EVENING)
            cancelKind(context, alarmManager, AlarmKind.VRATA_MORNING)
        }
    }

    private fun findNextVrataEvening(city: CityKshetra, tz: TimeZone, nowMillis: Long): Triple<Long, String, String>? {
        for (dayOffset in 0..16) {
            val targetDayMs = nowMillis + dayOffset * ONE_DAY_MILLIS
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = targetDayMs
                set(Calendar.HOUR_OF_DAY, 18)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val triggerAt = cal.timeInMillis
            if (triggerAt <= nowMillis + 15_000L) continue

            val nextDayInfo = PanchangEngine.compute(city, triggerAt + ONE_DAY_MILLIS)
            val vrata = nextDayInfo.vrataAlert ?: continue
            return Triple(triggerAt, "${vrata.nameDevanagari} (${vrata.nameIast})", vrata.detailIast)
        }
        return null
    }

    private fun findNextVrataMorning(city: CityKshetra, tz: TimeZone, nowMillis: Long): Triple<Long, String, String>? {
        for (dayOffset in 0..16) {
            val targetDayMs = nowMillis + dayOffset * ONE_DAY_MILLIS
            val cal = Calendar.getInstance(tz).apply {
                timeInMillis = targetDayMs
                set(Calendar.HOUR_OF_DAY, 6)
                set(Calendar.MINUTE, 30)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val triggerAt = cal.timeInMillis
            if (triggerAt <= nowMillis + 15_000L) continue

            val info = PanchangEngine.compute(city, triggerAt)
            val vrata = info.vrataAlert ?: continue
            return Triple(triggerAt, "${vrata.nameDevanagari} (${vrata.nameIast})", vrata.detailIast)
        }
        return null
    }

    fun scheduleAllForCity(
        context: Context,
        city: CityKshetra,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        scheduleFromProfile(
            context = context,
            city = city,
            profile = UserProfile(sandhyaRemindersEnabled = true),
            nowMillis = nowMillis
        )
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        AlarmKind.entries.forEach { cancelKind(context, alarmManager, it) }
    }

    private fun cancelKind(context: Context, alarmManager: AlarmManager, kind: AlarmKind) {
        val intent = Intent(context, SandhyaAlarmReceiver::class.java)
        val pi = PendingIntent.getBroadcast(
            context,
            kind.requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun scheduleAlarm(
        alarmManager: AlarmManager,
        context: Context,
        kind: AlarmKind,
        triggerAtMillis: Long,
        title: String,
        body: String,
        leadMin: Int,
        cityName: String
    ) {
        val intent = Intent(context, SandhyaAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ALARM_KIND, kind.name)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_LEAD_MINUTES, leadMin)
            putExtra(EXTRA_CITY_NAME, cityName)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            kind.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleSafely(alarmManager, context, triggerAtMillis, pendingIntent)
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
}
