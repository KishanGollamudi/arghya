package com.kishan.arghya.alarm

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.kishan.arghya.MainActivity
import com.kishan.arghya.R
import com.kishan.arghya.data.model.SandhyaPeriod
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires 10 minutes before each Trikala Sandhya window, posts a serene temple-bell notification
 * (respecting system Do Not Disturb), and immediately reschedules the next day's shifting alarms.
 */
class SandhyaAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val periodName = intent.getStringExtra(SandhyaAlarmScheduler.EXTRA_PERIOD_NAME)
        val period = SandhyaPeriod.entries.firstOrNull { it.name == periodName } ?: SandhyaPeriod.PRATAH
        val startText = intent.getStringExtra(SandhyaAlarmScheduler.EXTRA_WINDOW_START_TEXT).orEmpty()
        val endText = intent.getStringExtra(SandhyaAlarmScheduler.EXTRA_WINDOW_END_TEXT).orEmpty()
        val cityName = intent.getStringExtra(SandhyaAlarmScheduler.EXTRA_CITY_NAME).orEmpty()

        SandhyaAlarmScheduler.ensureNotificationChannel(context)
        postNotificationIfPermitted(context, period, startText, endText, cityName)

        // Reschedule next day's alarms asynchronously
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                SandhyaAlarmScheduler.syncFromSavedPreferences(
                    context = context.applicationContext,
                    nowMillis = System.currentTimeMillis()
                )
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun postNotificationIfPermitted(
        context: Context,
        period: SandhyaPeriod,
        startText: String,
        endText: String,
        cityName: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            period.ordinal + 500,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "${period.titleDevanagari} · ${period.titleIast}"
        val body = buildString {
            append("Begins in 10 minutes")
            if (startText.isNotBlank() && endText.isNotBlank()) {
                append(" ($startText – $endText)")
            }
            if (cityName.isNotBlank()) {
                append(" · $cityName")
            }
        }

        val notification = NotificationCompat.Builder(context, SandhyaAlarmScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(5100 + period.ordinal, notification)
    }
}
