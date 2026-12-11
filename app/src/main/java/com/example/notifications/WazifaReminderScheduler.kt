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
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.i18n.AppStrings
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

            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val appContext = context.applicationContext
                    val language = runCatching {
                        SettingsStore(appContext).settingsFlow.first().language
                    }.getOrDefault(AppLanguage.BANGLA)

                    showReminderNotification(appContext, waqtId, language)
                    WazifaReminderScheduler.scheduleWaqtAlarm(
                        context = appContext,
                        waqtId = waqtId,
                        hour = hour,
                        minute = minute
                    )
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    private fun showReminderNotification(
        context: Context,
        waqtId: String,
        language: AppLanguage
    ) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val strings = AppStrings.forLanguage(language)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                WazifaReminderScheduler.CHANNEL_ID,
                strings.reminderNotificationChannelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = strings.reminderNotificationChannelDesc
            }
            notificationManager.createNotificationChannel(channel)
        }

        val (title, body, notificationId) = when (waqtId) {
            "zuhr" -> Triple(strings.reminderZuhrTitle, strings.reminderZuhrNotifBody, 2004)
            "asr" -> Triple(strings.reminderAsrTitle, strings.reminderAsrNotifBody, 2005)
            "maghrib" -> Triple(strings.reminderMaghribTitle, strings.reminderMaghribNotifBody, 2002)
            "isha" -> Triple(strings.reminderIshaTitle, strings.reminderIshaNotifBody, 2003)
            "juma" -> Triple(strings.reminderJumaTitle, strings.reminderJumaNotifBody, 2006)
            else -> Triple(strings.reminderFajrTitle, strings.reminderFajrNotifBody, 2001)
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
            waqtId = "zuhr",
            enabled = settings.zuhrReminderEnabled,
            hour = settings.zuhrReminderHour,
            minute = settings.zuhrReminderMinute
        )
        updateSingleReminder(
            context = context,
            waqtId = "asr",
            enabled = settings.asrReminderEnabled,
            hour = settings.asrReminderHour,
            minute = settings.asrReminderMinute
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
        updateSingleReminder(
            context = context,
            waqtId = "juma",
            enabled = settings.jumaReminderEnabled,
            hour = settings.jumaReminderHour,
            minute = settings.jumaReminderMinute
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
            scheduleWaqtAlarm(context, waqtId, hour, minute)
        } else {
            cancelAlarm(context, waqtId)
        }
    }

    fun scheduleWaqtAlarm(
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
            if (waqtId == "juma") {
                val daysUntilFriday =
                    (Calendar.FRIDAY - get(Calendar.DAY_OF_WEEK) + 7) % 7
                add(Calendar.DAY_OF_YEAR, daysUntilFriday)
                if (!after(now)) {
                    add(Calendar.DAY_OF_YEAR, 7)
                }
            } else if (!after(now)) {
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
            "zuhr" -> 1004
            "asr" -> 1005
            "juma" -> 1006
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
