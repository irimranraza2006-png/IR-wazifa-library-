package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.SettingsStore
import com.example.data.model.AppSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar

class WazifaReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val settingsStore = SettingsStore(context.applicationContext)
                    val settings = settingsStore.settingsFlow.first()
                    WazifaReminderScheduler.syncAllReminders(context.applicationContext, settings)
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }

        if (action == WazifaReminderScheduler.ACTION_WAZIFA_REMINDER) {
            val waqtId = intent.getStringExtra(WazifaReminderScheduler.EXTRA_WAQT_ID) ?: "fajr"
            val hour = intent.getIntExtra(WazifaReminderScheduler.EXTRA_HOUR, 5)
            val minute = intent.getIntExtra(WazifaReminderScheduler.EXTRA_MINUTE, 30)

            showReminderNotification(context, waqtId)
            WazifaReminderScheduler.scheduleDailyAlarm(
                context = context,
                waqtId = waqtId,
                hour = hour,
                minute = minute
            )
        }
    }

    private fun showReminderNotification(context: Context, waqtId: String) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                WazifaReminderScheduler.CHANNEL_ID,
                "দৈনিক অজিফা রিমাইন্ডার",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "ফজর, মাগরিব ও এশার অজিফা এবং শাজরাহ শরীফ পাঠের রিমাইন্ডার"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val (title, body, notificationId) = when (waqtId) {
            "maghrib" -> Triple(
                "মাগরিবের অজিফার সময় হয়েছে",
                "মাগরিবের নামাজের পরের অজিফা ও দরূদ শরীফ পাঠ করার কথা স্মরণ করুন।",
                2002
            )
            "isha" -> Triple(
                "এশার অজিফার সময় হয়েছে",
                "ঘুমানোর পূর্বে এশার অজিফা ও সূরা মুলক তিলাওয়াত করার কথা স্মরণ করুন।",
                2003
            )
            else -> Triple(
                "ফজরের অজিফার সময় হয়েছে",
                "ফজরের নামাজের পরের অজিফা ও শাজরাহ শরীফ পাঠ করার কথা স্মরণ করুন।",
                2001
            )
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            notificationManager.notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked by user
        }
    }
}

object WazifaReminderScheduler {
    const val CHANNEL_ID = "wazifa_daily_reminders"
    const val ACTION_WAZIFA_REMINDER = "com.example.ACTION_WAZIFA_REMINDER"
    const val EXTRA_WAQT_ID = "extra_waqt_id"
    const val EXTRA_HOUR = "extra_hour"
    const val EXTRA_MINUTE = "extra_minute"

    fun syncAllReminders(context: Context, settings: AppSettings) {
        updateSingleReminder(
            context = context,
            waqtId = "fajr",
            enabled = settings.fajrReminderEnabled,
            hour = settings.fajrReminderHour,
            minute = settings.fajrReminderMinute
        )
        updateSingleReminder(
            context = context,
            waqtId = "maghrib",
            enabled = settings.maghribReminderEnabled,
            hour = settings.maghribReminderHour,
            minute = settings.maghribReminderMinute
        )
        updateSingleReminder(
            context = context,
            waqtId = "isha",
            enabled = settings.ishaReminderEnabled,
            hour = settings.ishaReminderHour,
            minute = settings.ishaReminderMinute
        )
    }

    private fun updateSingleReminder(
        context: Context,
        waqtId: String,
        enabled: Boolean,
        hour: Int,
        minute: Int
    ) {
        if (enabled) {
            scheduleDailyAlarm(context, waqtId, hour, minute)
        } else {
            cancelAlarm(context, waqtId)
        }
    }

    fun scheduleDailyAlarm(
        context: Context,
        waqtId: String,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildPendingIntent(context, waqtId, hour, minute)

        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelAlarm(context: Context, waqtId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = buildPendingIntent(context, waqtId, 0, 0)
        alarmManager.cancel(pendingIntent)
    }

    private fun buildPendingIntent(
        context: Context,
        waqtId: String,
        hour: Int,
        minute: Int
    ): PendingIntent {
        val requestCode = when (waqtId) {
            "maghrib" -> 1002
            "isha" -> 1003
            else -> 1001
        }
        val intent = Intent(context, WazifaReminderReceiver::class.java).apply {
            action = ACTION_WAZIFA_REMINDER
            putExtra(EXTRA_WAQT_ID, waqtId)
            putExtra(EXTRA_HOUR, hour)
            putExtra(EXTRA_MINUTE, minute)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
