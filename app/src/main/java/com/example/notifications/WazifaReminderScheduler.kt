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
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import com.example.data.local.NaykAamalStore
import com.example.data.local.SettingsStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppUpdateInfo
import com.example.data.model.NaykAamalWaqt
import com.example.data.model.UserGenderMode
import com.example.data.repository.RuhaniIlajRepository
import com.example.i18n.AppStrings
import com.example.i18n.Strings
import com.example.util.HijriDateAmalEngine
import com.example.util.HijriDateHelper
import com.example.util.PrayerTimeCalculator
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
                    val settings = runCatching {
                        SettingsStore(appContext).settingsFlow.first()
                    }.getOrDefault(AppSettings())

                    val isExcusedPause = settings.userGenderMode == UserGenderMode.FEMALE &&
                        settings.sistersPrivateLog.pauseActive

                    when {
                        waqtId == WazifaReminderScheduler.WAQT_NAYK_AAMAL -> {
                            if (settings.naykAamalReminderEnabled) {
                                showNaykAamalNightNotification(appContext, settings, isExcusedPause)
                            }
                        }
                        waqtId == WazifaReminderScheduler.WAQT_NAYK_AAMAL_YESTERDAY -> {
                            if (settings.naykAamalReminderEnabled) {
                                showYesterdayPendingNotification(appContext, settings)
                            }
                        }
                        waqtId.startsWith(WazifaReminderScheduler.FOLLOWUP_PREFIX) -> {
                            val baseWaqt = waqtId.removePrefix(WazifaReminderScheduler.FOLLOWUP_PREFIX)
                            showSmartFollowUpNotification(appContext, baseWaqt, settings, isExcusedPause)
                        }
                        waqtId == WazifaReminderScheduler.WAQT_HIJRI_TODAY ||
                            waqtId == WazifaReminderScheduler.WAQT_HIJRI_TOMORROW -> {
                            if (settings.hijriAmalReminderEnabled) {
                                showHijriAmalNotification(
                                    context = appContext,
                                    settings = settings,
                                    isTomorrow = waqtId == WazifaReminderScheduler.WAQT_HIJRI_TOMORROW
                                )
                            }
                        }
                        else -> {
                            // Keep ALL notifications ON even during excused pause (switch copy to Zikr/Durood/Nayk Aamal!)
                            showReminderNotification(appContext, waqtId, settings, isExcusedPause)
                        }
                    }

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

    private suspend fun showHijriAmalNotification(
        context: Context,
        settings: AppSettings,
        isTomorrow: Boolean
    ) {
        HijriDateHelper.ensureLoaded(context)
        val ruhaniRepo = RuhaniIlajRepository(context)
        runCatching { ruhaniRepo.loadCatalog() }
        val catalog = ruhaniRepo.catalogFlow.value
        val lang = settings.language
        val cal = Calendar.getInstance().apply {
            if (isTomorrow) add(Calendar.DAY_OF_YEAR, 1)
        }
        val targetHijri = HijriDateHelper.fromSettings(settings, cal)
        val (prefixes, keywords) = HijriDateAmalEngine.queryHintsForMonth(targetHijri.month)
        val candidates = ruhaniRepo.getItemsForHijriMonth(prefixes, keywords, limit = 60)
        val plan = HijriDateAmalEngine.buildPlanForCalendar(
            settings = settings,
            catalog = catalog,
            language = lang,
            calendar = cal,
            isTomorrow = isTomorrow,
            candidateItems = candidates
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val strings = AppStrings.forLanguage(lang)
        ensureChannel(nm, strings)

        val notificationId = if (isTomorrow) 2008 else 2007
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        notifySafe(
            nm,
            notificationId,
            NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(plan.headline)
                .setContentText(plan.summary)
                .setStyle(NotificationCompat.BigTextStyle().bigText(plan.notificationBody(lang)))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
        )
    }

    private fun showReminderNotification(
        context: Context,
        waqtId: String,
        settings: AppSettings,
        isExcusedPause: Boolean
    ) {
        val language = settings.language
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val strings = AppStrings.forLanguage(language)
        ensureChannel(nm, strings)

        val (baseTitle, baseBody, notificationId) = when (waqtId) {
            "zuhr" -> Triple(strings.reminderZuhrTitle, strings.reminderZuhrNotifBody, 2004)
            "asr" -> Triple(strings.reminderAsrTitle, strings.reminderAsrNotifBody, 2005)
            "maghrib" -> Triple(strings.reminderMaghribTitle, strings.reminderMaghribNotifBody, 2002)
            "isha" -> Triple(strings.reminderIshaTitle, strings.reminderIshaNotifBody, 2003)
            "juma" -> Triple(strings.reminderJumaTitle, strings.reminderJumaNotifBody, 2006)
            else -> Triple(strings.reminderFajrTitle, strings.reminderFajrNotifBody, 2001)
        }

        val naykWaqt = NaykAamalWaqt.fromReminderWaqtId(waqtId)
        val pendingItems = if (naykWaqt != null) {
            runCatching {
                NaykAamalStore(context).getPendingDailyItemsForWaqt(
                    gender = settings.userGenderMode,
                    waqt = naykWaqt,
                    onlyIncomplete = true
                )
            }.getOrDefault(emptyList())
        } else {
            emptyList()
        }

        val title = if (isExcusedPause && naykWaqt != null) {
            when (language) {
                AppLanguage.BANGLA -> "${naykWaqt.shortBn} ওয়াক্ত: যিকির, দরূদ ও নেক আমলের সময়"
                AppLanguage.URDU -> "${naykWaqt.shortBn} کا وقت: ذکر، درود اور نیک اعمال"
                AppLanguage.ENGLISH -> "${naykWaqt.shortBn}: Time for Zikr, Durood & Nayk Aamal"
            }
        } else {
            baseTitle
        }

        val summarySuffix = if (pendingItems.isNotEmpty()) {
            val preview = pendingItems.take(2).joinToString(" • ") {
                it.text.trim().take(42)
            }
            when (language) {
                AppLanguage.BANGLA -> "\n\nএই ওয়াক্তে বাকি নেক আমল (${pendingItems.size}টি): $preview"
                AppLanguage.URDU -> "\n\nاس وقت کے باقی نیک اعمال (${pendingItems.size}): $preview"
                AppLanguage.ENGLISH -> "\n\nPending Nayk Aamal (${pendingItems.size}): $preview"
            }
        } else {
            ""
        }

        val coreBody = if (isExcusedPause) {
            when (language) {
                AppLanguage.BANGLA -> "এই ওয়াক্তে শান্তভাবে যিকির, দরূদ শরীফ (صَلَّى اللَّهُ عَلَيْهِ وَآلِهِ وَسَلَّمَ), أَسْتَغْفِرُ اللَّه বা দ্বীনি পাঠের মাধ্যমে সময়টুকু কাজে লাগান।"
                AppLanguage.URDU -> "اس وقت ذکر، درود شریف، استغفار اور دینی مطالعہ کے ذریعے وقت کو بابرکت بنائیں۔"
                AppLanguage.ENGLISH -> "Spend this prayer duration in Zikr, Durood Sharif, Istighfar, and beneficial reading."
            }
        } else {
            baseBody
        }
        val body = coreBody + summarySuffix

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (naykWaqt != null && pendingItems.isNotEmpty()) {
                putExtra(WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL, true)
                putExtra(WazifaReminderScheduler.EXTRA_NAYK_AAMAL_WAQT, naykWaqt.key)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        notifySafe(
            nm,
            notificationId,
            NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(coreBody)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
        )
    }

    private fun showSmartFollowUpNotification(
        context: Context,
        waqtId: String,
        settings: AppSettings,
        isExcusedPause: Boolean
    ) {
        val naykWaqt = NaykAamalWaqt.fromReminderWaqtId(waqtId) ?: return
        val pending = runCatching {
            NaykAamalStore(context).getPendingDailyItemsForWaqt(
                gender = settings.userGenderMode,
                waqt = naykWaqt,
                onlyIncomplete = true
            )
        }.getOrDefault(emptyList())

        // Smart auto-silence: if already completed, do NOT disturb the user!
        if (pending.isEmpty()) return

        val lang = settings.language
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(nm, AppStrings.forLanguage(lang))

        val title = when (lang) {
            AppLanguage.BANGLA -> "${naykWaqt.shortBn} ওয়াক্তের ${pending.size}টি আমল এখনো বাকি"
            AppLanguage.URDU -> "${naykWaqt.shortBn} کے ${pending.size} اعمال ابھی باقی ہیں"
            AppLanguage.ENGLISH -> "${pending.size} Nayk Aamal items still pending for ${naykWaqt.shortBn}"
        }
        val body = if (isExcusedPause) {
            when (lang) {
                AppLanguage.BANGLA -> "সময় করে যিকির, দরূদ ও এই ওয়াক্তের নেক আমলগুলো দেখে পূরণ করে নিন।"
                AppLanguage.URDU -> "وقت نکال کر ذکر، درود اور اس وقت کے نیک اعمال درج کر لیں۔"
                AppLanguage.ENGLISH -> "When ready, spend a quiet moment in Zikr/Durood and check off your items."
            }
        } else {
            val sample = pending.take(2).joinToString(" • ") { it.text.trim().take(38) }
            when (lang) {
                AppLanguage.BANGLA -> "ওয়াক্ত শেষ হওয়ার আগে টুকে নিন: $sample"
                AppLanguage.URDU -> "وقت ختم ہونے سے پہلے مکمل کر لیں: $sample"
                AppLanguage.ENGLISH -> "Complete before Waqt ends: $sample"
            }
        }

        val notifId = 2020 + naykWaqt.ordinal
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL, true)
            putExtra(WazifaReminderScheduler.EXTRA_NAYK_AAMAL_WAQT, naykWaqt.key)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        notifySafe(
            nm,
            notifId,
            NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
        )
    }

    private fun showYesterdayPendingNotification(
        context: Context,
        settings: AppSettings
    ) {
        val store = NaykAamalStore(context)
        val pendingCount = runCatching {
            store.getUnansweredYesterdayCount(settings.userGenderMode)
        }.getOrDefault(0)
        if (pendingCount <= 0) return

        val yKey = store.yesterdayDateKey()
        val lang = settings.language
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(nm, AppStrings.forLanguage(lang))

        val title = when (lang) {
            AppLanguage.BANGLA -> "গতকালের নেক আমল পূরণ বাকি আছে"
            AppLanguage.URDU -> "کل کے نیک اعمال مکمل کرنا باقی ہیں"
            AppLanguage.ENGLISH -> "Yesterday's Nayk Aamal is still pending"
        }
        val body = when (lang) {
            AppLanguage.BANGLA -> "গতকালের ($yKey) $pendingCount টি প্রশ্ন এখনো পূরণ করা হয়নি। ট্যাপ করে এক মিনিটে হিসাব সম্পন্ন করুন।"
            AppLanguage.URDU -> "کل ($yKey) کے $pendingCount سوالات باقی ہیں۔ ٹیپ کر کے مکمل کر لیں۔"
            AppLanguage.ENGLISH -> "$pendingCount items from yesterday ($yKey) remain unchecked. Tap to complete in a minute."
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL, true)
            putExtra(WazifaReminderScheduler.EXTRA_NAYK_AAMAL_DATE, yKey)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            2011,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        notifySafe(
            nm,
            2011,
            NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
        )
    }

    private fun showNaykAamalNightNotification(
        context: Context,
        settings: AppSettings,
        isExcusedPause: Boolean
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val lang = settings.language
        ensureChannel(nm, AppStrings.forLanguage(lang))

        val title = when (lang) {
            AppLanguage.BANGLA -> "আজকের নেক আমলের হিসাব করে নিন"
            AppLanguage.URDU -> "آج کے نیک اعمال کا جائزہ لے لیں"
            AppLanguage.ENGLISH -> "Time for your nightly Nayk Aamal check-in"
        }
        val body = if (isExcusedPause) {
            when (lang) {
                AppLanguage.BANGLA -> "আজকের যিকির, দরূদ শরীফ ও নেক আমলগুলো (✓ / ✕) টুকে নিন এবং শান্ত মনে দোয়া করুন।"
                AppLanguage.URDU -> "آج کے ذکر، درود اور نیک اعمال (✓ / ✕) درج کر لیں اور دعا کریں۔"
                AppLanguage.ENGLISH -> "Check off today's Zikr, Durood, and daily Nayk Aamal before sleeping."
            }
        } else {
            when (lang) {
                AppLanguage.BANGLA -> "ঘুমানোর আগে শান্ত মনে আজকের নেক আমলগুলো (✓ / ✕) টুকে নিন ও দোয়া করুন।"
                AppLanguage.URDU -> "سونے سے پہلے آج کے نیک اعمال (✓ / ✕) درج کر لیں اور دعا کریں۔"
                AppLanguage.ENGLISH -> "Before sleeping, review today's Nayk Aamal checklist and make Dua."
            }
        }
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            2010,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        notifySafe(
            nm,
            2010,
            NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
        )
    }

    private fun notifySafe(nm: NotificationManager, id: Int, notification: android.app.Notification) {
        try {
            nm.notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked by user
        }
    }

    private fun ensureChannel(notificationManager: NotificationManager, strings: Strings) {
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
    }
}

object WazifaReminderScheduler {
    const val CHANNEL_ID = "wazifa_daily_reminders"
    const val ACTION_WAZIFA_REMINDER = "com.example.ACTION_WAZIFA_REMINDER"
    const val EXTRA_WAQT_ID = "extra_waqt_id"
    const val EXTRA_HOUR = "extra_hour"
    const val EXTRA_MINUTE = "extra_minute"
    const val WAQT_HIJRI_TODAY = "hijri_today"
    const val WAQT_HIJRI_TOMORROW = "hijri_tomorrow"
    const val WAQT_NAYK_AAMAL = "nayk_aamal_night"
    const val WAQT_NAYK_AAMAL_YESTERDAY = "nayk_aamal_yesterday"
    const val FOLLOWUP_PREFIX = "followup_"
    const val EXTRA_OPEN_NAYK_AAMAL = "extra_open_nayk_aamal"
    const val EXTRA_NAYK_AAMAL_DATE = "extra_nayk_aamal_date"
    const val EXTRA_NAYK_AAMAL_WAQT = "extra_nayk_aamal_waqt"

    fun syncAllReminders(context: Context, settings: AppSettings) {
        val waqtEntries = listOf(
            Triple("fajr", settings.fajrReminderEnabled, settings.fajrReminderHour to settings.fajrReminderMinute),
            Triple("zuhr", settings.zuhrReminderEnabled, settings.zuhrReminderHour to settings.zuhrReminderMinute),
            Triple("asr", settings.asrReminderEnabled, settings.asrReminderHour to settings.asrReminderMinute),
            Triple("maghrib", settings.maghribReminderEnabled, settings.maghribReminderHour to settings.maghribReminderMinute),
            Triple("isha", settings.ishaReminderEnabled, settings.ishaReminderHour to settings.ishaReminderMinute),
            Triple("juma", settings.jumaReminderEnabled, settings.jumaReminderHour to settings.jumaReminderMinute)
        )
        waqtEntries.forEach { (waqtId, enabled, time) ->
            updateSingleReminder(context, waqtId, enabled, time.first, time.second)
            if (waqtId != "juma") {
                val followMin = (time.first * 60 + time.second + 45).coerceAtMost(23 * 60 + 50)
                updateSingleReminder(
                    context = context,
                    waqtId = "$FOLLOWUP_PREFIX$waqtId",
                    enabled = enabled && settings.naykAamalReminderEnabled,
                    hour = followMin / 60,
                    minute = followMin % 60
                )
            }
        }
        // Daily Hijri Today (07:30) and Tomorrow Preview (18:45) book-amal reminders
        updateSingleReminder(context, WAQT_HIJRI_TODAY, settings.hijriAmalReminderEnabled, 7, 30)
        updateSingleReminder(context, WAQT_HIJRI_TOMORROW, settings.hijriAmalReminderEnabled, 18, 45)
        // Morning "Yesterday's Pending Nayk Aamal" check at 08:30
        updateSingleReminder(context, WAQT_NAYK_AAMAL_YESTERDAY, settings.naykAamalReminderEnabled, 8, 30)

        // Nightly Nayk Aamal self-accountability reminder (Isha + 60 min or user custom time)
        val (nightHour, nightMinute) = if (settings.naykAamalUseIshaOffset) {
            val city = PrayerTimeCalculator.cityById(settings.prayerCityId)
            val lat = settings.gpsLatitude ?: city.latitude
            val lng = settings.gpsLongitude ?: city.longitude
            val times = PrayerTimeCalculator.calculate(lat, lng, Calendar.getInstance())
            val targetMin = (times.ishaMinutes + 60).coerceAtMost(23 * 60 + 45)
            (targetMin / 60) to (targetMin % 60)
        } else {
            settings.naykAamalReminderHour to settings.naykAamalReminderMinute
        }
        updateSingleReminder(context, WAQT_NAYK_AAMAL, settings.naykAamalReminderEnabled, nightHour, nightMinute)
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
                val daysUntilFriday = (Calendar.FRIDAY - get(Calendar.DAY_OF_WEEK) + 7) % 7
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
            WAQT_HIJRI_TODAY -> 1007
            WAQT_HIJRI_TOMORROW -> 1008
            WAQT_NAYK_AAMAL -> 1010
            WAQT_NAYK_AAMAL_YESTERDAY -> 1011
            "${FOLLOWUP_PREFIX}fajr" -> 1021
            "${FOLLOWUP_PREFIX}zuhr" -> 1022
            "${FOLLOWUP_PREFIX}asr" -> 1023
            "${FOLLOWUP_PREFIX}maghrib" -> 1024
            "${FOLLOWUP_PREFIX}isha" -> 1025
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

    private const val UPDATE_PREFS = "ir_wazifa_update_prefs"
    private const val KEY_LAST_NOTIFIED_UPDATE_CODE = "last_notified_update_code"
    private const val NOTIFICATION_ID_UPDATE = 2099

    /**
     * Fires a local update notification ONCE per release code, STRICTLY on older installs.
     * Users already on the latest versionCode or matching versionName never receive this alert.
     */
    fun showUpdateAvailableNotification(
        context: Context,
        updateInfo: AppUpdateInfo,
        language: AppLanguage
    ) {
        if (updateInfo.latestVersionCode <= BuildConfig.VERSION_CODE) return
        if (updateInfo.latestVersionName.trim().equals(BuildConfig.VERSION_NAME.trim(), ignoreCase = true)) return

        val prefs = context.getSharedPreferences(UPDATE_PREFS, Context.MODE_PRIVATE)
        val lastNotified = prefs.getInt(KEY_LAST_NOTIFIED_UPDATE_CODE, 0)
        if (lastNotified >= updateInfo.latestVersionCode) return

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val strings = AppStrings.forLanguage(language)
            val channel = NotificationChannel(
                CHANNEL_ID,
                strings.reminderNotificationChannelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply { description = strings.reminderNotificationChannelDesc }
            nm.createNotificationChannel(channel)
        }

        val title = when (language) {
            AppLanguage.BANGLA -> "নতুন আপডেট পাওয়া গেছে (v${updateInfo.latestVersionName})"
            AppLanguage.URDU -> "نیا اپ ڈیٹ دستیاب ہے (v${updateInfo.latestVersionName})"
            AppLanguage.ENGLISH -> "Update Available (v${updateInfo.latestVersionName})"
        }
        val notes = updateInfo.releaseNotes.get(language).take(140)
        val body = if (notes.isNotBlank()) notes else when (language) {
            AppLanguage.BANGLA -> "নতুন ফিচার ও উন্নতি পেতে অ্যাপটি আপডেট করুন।"
            AppLanguage.URDU -> "نئے فیچرز کے لیے ایپ اپ ڈیٹ کریں۔"
            AppLanguage.ENGLISH -> "Tap to open the app and install the latest update."
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID_UPDATE,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notified = runCatching {
            nm.notify(
                NOTIFICATION_ID_UPDATE,
                NotificationCompat.Builder(context, CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setContentIntent(pendingIntent)
                    .build()
            )
            true
        }.getOrDefault(false)

        if (notified) {
            prefs.edit().putInt(KEY_LAST_NOTIFIED_UPDATE_CODE, updateInfo.latestVersionCode).apply()
        }
    }
}
