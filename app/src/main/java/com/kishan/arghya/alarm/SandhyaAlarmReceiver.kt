package com.kishan.arghya.alarm

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.kishan.arghya.MainActivity
import com.kishan.arghya.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Fires for Trikala Sandhya, Brahma Muhurta, Abhijit Muhurta, Rahu Kaal, and Vrata alarms,
 * posts a serene temple-bell notification (respecting system Do Not Disturb), and immediately
 * reschedules the next upcoming occurrences via [SandhyaAlarmScheduler.syncFromSavedPreferences].
 */
class SandhyaAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val kindName = intent.getStringExtra(SandhyaAlarmScheduler.EXTRA_ALARM_KIND)
        val kind = AlarmKind.entries.firstOrNull { it.name == kindName } ?: AlarmKind.PRATAH
        val title = intent.getStringExtra(SandhyaAlarmScheduler.EXTRA_TITLE)
            ?.takeIf { it.isNotBlank() }
            ?: "अर्घ्य · Sandhya Reminder"
        val body = intent.getStringExtra(SandhyaAlarmScheduler.EXTRA_BODY)
            ?.takeIf { it.isNotBlank() }
            ?: "Time for your daily Vedic observance."

        SandhyaAlarmScheduler.ensureNotificationChannel(context)
        postNotificationIfPermitted(context, kind, title, body)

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
        kind: AlarmKind,
        title: String,
        body: String
    ) {
        if (!SandhyaAlarmScheduler.hasNotificationPermission(context)) return

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            kind.ordinal + 500,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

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
        nm.notify(5100 + kind.ordinal, notification)
    }
}
