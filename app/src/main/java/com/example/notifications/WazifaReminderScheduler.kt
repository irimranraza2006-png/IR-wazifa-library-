package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.BuildConfig
import com.example.MainActivity
import com.example.R
import com.example.data.local.NaykAamalStore
import com.example.i18n.formatDigits
import com.example.i18n.formatDigits
import com.example.data.local.SettingsStore
import com.example.data.local.ShajrahDatabase
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AzanSoundMode
import com.example.data.model.AppUpdateInfo
import com.example.data.model.HanafiPrayerSpecs
import com.example.data.model.NaykAamalWaqt
import com.example.data.model.PrayerFardStatus
import com.example.data.model.UserGenderMode
import com.example.data.repository.NamazTrackingRepository
import com.example.data.repository.RuhaniIlajRepository
import com.example.i18n.AppStrings
import com.example.i18n.Strings
import com.example.util.HijriDateAmalEngine
import com.example.util.HijriDateHelper
import com.example.util.PrayerTimeCalculator
import com.example.widget.TasbihQuickTileService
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

        if (action == WazifaReminderScheduler.ACTION_MARK_WAQT_PRAYED) {
            val waqtId = intent.getStringExtra(WazifaReminderScheduler.EXTRA_WAQT_ID) ?: return
            val notifId = intent.getIntExtra(WazifaReminderScheduler.EXTRA_NOTIFICATION_ID, -1)
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val appContext = context.applicationContext
                    if (waqtId in setOf("fajr", "zuhr", "asr", "maghrib", "isha")) {
                        val db = ShajrahDatabase.getInstance(appContext)
                        val repo = NamazTrackingRepository(db.namazTrackingDao())
                        val targetDateKey = intent.getStringExtra(WazifaReminderScheduler.EXTRA_WAQT_DATE_KEY)
                            ?.takeIf { it.isNotBlank() }
                            ?: HanafiPrayerSpecs.dateKeyOffset(0)
                        repo.setFardStatus(targetDateKey, waqtId, PrayerFardStatus.PRAYED, recordAudit = true)
                    }
                    if (notifId > 0) {
                        val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                        nm?.cancel(notifId)
                    }
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }

        if (action == WazifaReminderScheduler.ACTION_SNOOZE_WAQT) {
            val waqtId = intent.getStringExtra(WazifaReminderScheduler.EXTRA_WAQT_ID) ?: "fajr"
            val notifId = intent.getIntExtra(WazifaReminderScheduler.EXTRA_NOTIFICATION_ID, -1)
            val appContext = context.applicationContext
            if (notifId > 0) {
                val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                nm?.cancel(notifId)
            }
            WazifaReminderScheduler.scheduleSnoozeAlarm(appContext, waqtId, delayMinutes = 15)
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
                    }.onFailure { err ->
                        Log.w("WazifaReminder", "Failed to read settings in receiver", err)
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
                            if (settings.postPrayerZikrReminderEnabled) {
                                showSmartFollowUpNotification(appContext, baseWaqt, settings, isExcusedPause)
                            }
                        }
                        waqtId == WazifaReminderScheduler.WAQT_NEW_MOON_SIGHTING -> {
                            showNewMoonSightingNotification(appContext, settings)
                        }
                        waqtId == WazifaReminderScheduler.WAQT_HIJRI_TODAY ||
                            waqtId == WazifaReminderScheduler.WAQT_HIJRI_TOMORROW -> {
                            if (settings.hijriAmalReminderEnabled) {
                                showHijriAmalNotification(
                                    context = appContext,
                                    settings = settings,
                                    isTomorrow = waqtId == WazifaReminderScheduler.WAQT_HIJRI_TOMORROW,
                                    isExcusedPause = isExcusedPause
                                )
                            }
                        }
                        waqtId == WazifaReminderScheduler.WAQT_TAHAJJUD -> {
                            if (settings.tahajjudReminderEnabled) {
                                showRoutineNotification(appContext, waqtId, settings, isExcusedPause)
                            }
                        }
                        waqtId == WazifaReminderScheduler.WAQT_MAKRUH_SUNRISE ||
                            waqtId == WazifaReminderScheduler.WAQT_MAKRUH_ZAWAL ||
                            waqtId == WazifaReminderScheduler.WAQT_MAKRUH_SUNSET -> {
                            if (settings.makruhAlertEnabled) {
                                showRoutineNotification(appContext, waqtId, settings, isExcusedPause)
                            }
                        }
                        waqtId == WazifaReminderScheduler.WAQT_NIGHT_SURAHS -> {
                            if (settings.nightSurahsReminderEnabled) {
                                showRoutineNotification(appContext, waqtId, settings, isExcusedPause)
                            }
                        }
                        waqtId == WazifaReminderScheduler.WAQT_EARLY_SLEEP -> {
                            if (settings.earlySleepReminderEnabled) {
                                showRoutineNotification(appContext, waqtId, settings, isExcusedPause)
                            }
                        }
                        waqtId.startsWith(WazifaReminderScheduler.WAQT_END_PREFIX) -> {
                            val baseWaqt = waqtId.removePrefix(WazifaReminderScheduler.WAQT_END_PREFIX)
                            if (settings.waqtEndWarningEnabled && !isExcusedPause) {
                                showWaqtEndNotification(appContext, baseWaqt, settings)
                            }
                        }
                        waqtId == WazifaReminderScheduler.WAQT_PRE_SUNRISE -> {
                            if (settings.preSunriseAlertEnabled && !isExcusedPause) {
                                showPreSunriseNotification(appContext, settings)
                            }
                        }
                        waqtId == WazifaReminderScheduler.WAQT_ISHRAQ -> {
                            if (settings.ishraqAlertEnabled) {
                                showIshraqNotification(appContext, settings)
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
        isTomorrow: Boolean,
        isExcusedPause: Boolean
    ) {
        HijriDateHelper.ensureLoaded(context)
        val ruhaniRepo = RuhaniIlajRepository(context)
        runCatching { ruhaniRepo.loadCatalog() }
            .onFailure { err -> Log.w("WazifaReminder", "Failed to load Ruhani catalog for reminder", err) }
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
            candidateItems = candidates,
            isExcusedPause = isExcusedPause
        )

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val strings = AppStrings.forLanguage(lang)
        ensureChannel(nm, strings)

        val notificationId = if (isTomorrow) 2008 else 2007
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_HIJRI_POPUP, true)
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_HIJRI_TOMORROW, isTomorrow)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val priority = if (plan.isSpecialOccasion || plan.isFatihaDay) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }
        val contentPreview = if (plan.isFatihaDay && plan.fatihaNote.isNotBlank()) {
            plan.fatihaNote
        } else {
            plan.summary
        }

        notifySafe(
            nm,
            notificationId,
            NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(plan.headline)
                .setContentText(contentPreview)
                .setStyle(NotificationCompat.BigTextStyle().bigText(plan.notificationBody(lang, isExcusedPause)))
                .setPriority(priority)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()
        )
    }

    private suspend fun showNewMoonSightingNotification(
        context: Context,
        settings: AppSettings
    ) {
        HijriDateHelper.ensureLoaded(context)
        val now = Calendar.getInstance()
        val postMaghribHijri = HijriDateHelper.fromSettings(settings, now)
        val preMaghribHijri = HijriDateHelper.fromSettings(
            settings.copy(hijriNewDayAtMaghrib = false),
            now
        )
        val isSightingEvening = postMaghribHijri.day == 1 ||
            preMaghribHijri.day in listOf(29, 30) ||
            postMaghribHijri.day in listOf(29, 30)
        if (!isSightingEvening) return

        val lang = settings.language
        val isNewMonth = postMaghribHijri.day == 1
        val monthName = (if (isNewMonth) postMaghribHijri else preMaghribHijri).monthName(lang)
        val activeMonth = if (isNewMonth) postMaghribHijri.month else ((preMaghribHijri.month % 12) + 1)

        val title = if (isNewMonth) {
            when (lang) {
                AppLanguage.BANGLA -> "নতুন চাঁদ উঠেছে — $monthName শুরু"
                AppLanguage.URDU -> "نیا چاند طلوع ہوگیا — $monthName شروع"
                AppLanguage.ENGLISH -> "New Moon Sighted — $monthName Begins"
            }
        } else {
            when (lang) {
                AppLanguage.BANGLA -> "নতুন চাঁদ দেখার সময় (মাগরিবের পর)"
                AppLanguage.URDU -> "رویتِ ہلال کا وقت (مغرب کے بعد)"
                AppLanguage.ENGLISH -> "New Moon Sighting Window (After Maghrib)"
            }
        }

        val monthExtra = if (activeMonth == 7 || activeMonth == 8) {
            when (lang) {
                AppLanguage.BANGLA -> " ও রজব-শাবানের বিশেষ দোয়া"
                AppLanguage.URDU -> " اور رجب و شعبان کی خاص دعا"
                AppLanguage.ENGLISH -> " & special Rajab-Sha'ban dua"
            }
        } else {
            ""
        }
        val body = when (lang) {
            AppLanguage.BANGLA -> if (isNewMonth) {
                "নতুন চাঁদ দেখার দোয়া$monthExtra পড়ে নিন। এটি আগামীকাল মাগরিব পর্যন্ত হোম স্ক্রিনে থাকবে।"
            } else {
                "আজ ২৯/৩০ তারিখ — নতুন চাঁদ দেখা গেলে দোয়া$monthExtra পড়ে নিন। পড়তে ট্যাপ করুন।"
            }
            AppLanguage.URDU -> if (isNewMonth) {
                "نیا چاند دیکھنے کی مسنون دعا$monthExtra پڑھ لیں۔ کل مغرب تک ہوم اسکرین پر موجود رہے گی۔"
            } else {
                "آج ۲۹/۳۰ تاریخ ہے — نیا چاند نظر آئے تو مسنون دعا$monthExtra پڑھ لیں۔"
            }
            AppLanguage.ENGLISH -> if (isNewMonth) {
                "Read the New Moon sighting dua$monthExtra. Visible on Home until tomorrow's Maghrib."
            } else {
                "29th/30th evening — if the crescent is sighted, tap to read the New Moon dua$monthExtra."
            }
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val strings = AppStrings.forLanguage(lang)
        ensureChannel(nm, strings)

        val notificationId = 2029
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_NEW_MOON_DUA, true)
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
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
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
        WazifaReminderScheduler.ensureAllChannels(context, language)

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
            }.onFailure { err ->
                Log.w("WazifaReminder", "Failed to read pending Nayk Aamal items", err)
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

        val isFemale = settings.userGenderMode == UserGenderMode.FEMALE
        val coreBody = when {
            isExcusedPause -> when (language) {
                AppLanguage.BANGLA -> "এই ওয়াক্তে শান্তভাবে যিকির, দরূদ শরীফ (ﷺ), أَسْتَغْفِرُ اللَّه বা দ্বীনি পাঠের মাধ্যমে সময়টুকু কাজে লাগান।"
                AppLanguage.URDU -> "اس وقت ذکر، درود شریف، استغفار اور دینی مطالعہ کے ذریعے وقت کو بابرکت بنائیں۔"
                AppLanguage.ENGLISH -> "Spend this prayer duration in Zikr, Durood Sharif, Istighfar, and beneficial reading."
            }
            isFemale && waqtId == "juma" -> when (language) {
                AppLanguage.BANGLA -> "পবিত্র জুমআর দিন! পুরুষদের জুমআ শেষে ঘরে যোহর আদায়, সূরা আল-কাহফ তিলাওয়াত ও বেশি করে দরূদ শরীফ পাঠ করুন।"
                AppLanguage.URDU -> "جمعۃ المبارک! گھر میں ظہر کی نماز، سورۂ کہف کی تلاوت اور کثرت سے درود شریف کا اہتمام کریں۔"
                AppLanguage.ENGLISH -> "Blessed Friday! Pray Zuhr at home after local Jummah, recite Surah Al-Kahf, and send abundant Durood."
            }
            else -> baseBody
        }
        val body = coreBody + summarySuffix

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE, waqtId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prayerChannelId = WazifaReminderScheduler.activePrayerChannelId(settings.azanSoundMode)
        val builder = NotificationCompat.Builder(context, prayerChannelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(coreBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        WazifaReminderScheduler.soundUriForMode(context, settings.azanSoundMode)?.let {
            builder.setSound(it)
        }

        // Actionable buttons: Mark Prayed (only when Fard waqt and NOT in excused pause)
        if (!isExcusedPause && waqtId in setOf("fajr", "zuhr", "asr", "maghrib", "isha")) {
            val markPrayedIntent = Intent(context, WazifaReminderReceiver::class.java).apply {
                action = WazifaReminderScheduler.ACTION_MARK_WAQT_PRAYED
                putExtra(WazifaReminderScheduler.EXTRA_WAQT_ID, waqtId)
                putExtra(WazifaReminderScheduler.EXTRA_WAQT_DATE_KEY, HanafiPrayerSpecs.dateKeyOffset(0))
                putExtra(WazifaReminderScheduler.EXTRA_NOTIFICATION_ID, notificationId)
            }
            val markPrayedPi = PendingIntent.getBroadcast(
                context,
                3000 + notificationId,
                markPrayedIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val markLabel = when (language) {
                AppLanguage.URDU -> "پڑھ لی"
                AppLanguage.ENGLISH -> "Prayed"
                AppLanguage.BANGLA -> "পড়েছি"
            }
            builder.addAction(0, markLabel, markPrayedPi)
        }

        // Action: Snooze 15 min
        val snoozeIntent = Intent(context, WazifaReminderReceiver::class.java).apply {
            action = WazifaReminderScheduler.ACTION_SNOOZE_WAQT
            putExtra(WazifaReminderScheduler.EXTRA_WAQT_ID, waqtId)
            putExtra(WazifaReminderScheduler.EXTRA_NOTIFICATION_ID, notificationId)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context,
            4000 + notificationId,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeLabel = when (language) {
            AppLanguage.URDU -> "۱۵ منٹ بعد"
            AppLanguage.ENGLISH -> "15m later"
            AppLanguage.BANGLA -> "১৫ মিনিট পর"
        }
        builder.addAction(0, snoozeLabel, snoozePi)

        // Action: Open Tasbih Hub
        val tasbihIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(TasbihQuickTileService.EXTRA_OPEN_TASBIH, true)
        }
        val tasbihPi = PendingIntent.getActivity(
            context,
            5000 + notificationId,
            tasbihIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val tasbihLabel = when (language) {
            AppLanguage.URDU -> "تسبیح کھولیں"
            AppLanguage.ENGLISH -> "Open Tasbih"
            AppLanguage.BANGLA -> "তাসবীহ খুলুন"
        }
        builder.addAction(0, tasbihLabel, tasbihPi)

        notifySafe(nm, notificationId, builder.build())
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
        }.onFailure { err ->
            Log.w("WazifaReminder", "Failed to read pending items for waqt $waqtId", err)
        }.getOrDefault(emptyList())

        // Smart auto-silence: if Nayk Aamal reminders are enabled and already completed, skip only if there is nothing pending
        val lang = settings.language
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ensureChannel(nm, AppStrings.forLanguage(lang))

        val pendingSuffix = if (pending.isNotEmpty() && settings.naykAamalReminderEnabled) {
            val sample = pending.take(2).joinToString(" • ") { it.text.trim().take(36) }
            when (lang) {
                AppLanguage.BANGLA -> "\nবাকি নেক আমল (${pending.size}টি): $sample"
                AppLanguage.URDU -> "\nباقی نیک اعمال (${pending.size}): $sample"
                AppLanguage.ENGLISH -> "\nPending Nayk Aamal (${pending.size}): $sample"
            }
        } else {
            ""
        }

        val title = when (lang) {
            AppLanguage.BANGLA -> "${naykWaqt.shortBn} পরের যিকির ও ওযিফার সময়"
            AppLanguage.URDU -> "${naykWaqt.shortBn} کے بعد ذکر و وظیفہ کا وقت"
            AppLanguage.ENGLISH -> "Post-${naykWaqt.shortBn} Zikr & Wazifa Check-In"
        }
        val baseBody = if (isExcusedPause) {
            when (lang) {
                AppLanguage.BANGLA -> "নীরব বিরতিতেও শান্তভাবে তাসবীহ, দরূদ শরীফ ও ইস্তিগফারের মাধ্যমে ওয়াক্তের বরকত নিন।"
                AppLanguage.URDU -> "وقفہ کے دوران بھی تسبیح، درود شریف اور استغفار سے وقت کو بابرکت بنائیں۔"
                AppLanguage.ENGLISH -> "Spend a quiet moment in Tasbih, Durood Sharif, and Istighfar."
            }
        } else {
            when (lang) {
                AppLanguage.BANGLA -> "${naykWaqt.shortBn} নামাযের ৩৫ মিনিট হয়েছে — নামাযের পরের তাসবীহ, দরূদ ও মাসনূন ওযিফা পড়ে নিন।"
                AppLanguage.URDU -> "${naykWaqt.shortBn} کے ۳۵ منٹ ہو چکے — تسبیحات، درود اور مسنون وظائف پڑھ لیں۔"
                AppLanguage.ENGLISH -> "35 minutes after ${naykWaqt.shortBn} — recite your post-salah Tasbih, Durood, and daily wazifa."
            }
        }
        val body = baseBody + pendingSuffix

        val notifId = 2020 + naykWaqt.ordinal
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE, waqtId)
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
            NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_WAZIFA_QUIET_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_LOW)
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
        }.onFailure { err ->
            Log.w("WazifaReminder", "Failed to read unanswered yesterday count", err)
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
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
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
        val store = NaykAamalStore(context)
        val (pendingCount, totalCount) = runCatching {
            store.getUnansweredTodayCount(settings.userGenderMode)
        }.onFailure { err ->
            Log.w("WazifaReminder", "Failed to read today's unanswered Nayk Aamal count", err)
        }.getOrDefault(0 to 0)

        // Stay silently peaceful when the user has already completed all daily Nayk Aamal check-ins
        if (totalCount > 0 && pendingCount <= 0) return

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val lang = settings.language
        ensureChannel(nm, AppStrings.forLanguage(lang))

        val title = when (lang) {
            AppLanguage.BANGLA -> "আজকের নেক আমলের হিসাব করুন"
            AppLanguage.URDU -> "آج کے نیک اعمال کا جائزہ لے لیں"
            AppLanguage.ENGLISH -> "Review today's Nayk Aamal"
        }
        val body = if (pendingCount > 0) {
            val countStr = formatDigits(pendingCount, lang)
            if (isExcusedPause) {
                when (lang) {
                    AppLanguage.BANGLA -> "আজকের যিকির, দরূদ ও নেক আমলের আর $countStr টি হিসাব বাকি — ঘুমানোর আগে ২ মিনিটে সেরে নিন।"
                    AppLanguage.URDU -> "آج کے ذکر، درود اور نیک اعمال کے $countStr سوالات باقی ہیں — سونے سے پہلے مکمل کر لیں۔"
                    AppLanguage.ENGLISH -> "$pendingCount daily Nayk Aamal check-ins left today — finish in 2 calm minutes before sleep."
                }
            } else {
                when (lang) {
                    AppLanguage.BANGLA -> "আজকের নেক আমলের আর $countStr টি হিসাব বাকি আছে — ঘুমানোর আগে ২ মিনিটে সেরে নিন।"
                    AppLanguage.URDU -> "آج کے نیک اعمال کے $countStr سوالات باقی ہیں — سونے سے پہلے مختصر جائزہ لے لیں۔"
                    AppLanguage.ENGLISH -> "$pendingCount Nayk Aamal items remain for today — wrap up in 2 calm minutes before sleep."
                }
            }
        } else {
            when (lang) {
                AppLanguage.BANGLA -> "ঘুমানোর আগে আজকের নেক আমলের সংক্ষিপ্ত হিসাবটি ২ মিনিটে সেরে নিন।"
                AppLanguage.URDU -> "سونے سے پہلے آج کے نیک اعمال کا مختصر جائزہ لے لیں۔"
                AppLanguage.ENGLISH -> "Take 2 calm minutes before sleep to review today's Nayk Aamal."
            }
        }
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_NAYK_AAMAL, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            2010,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeIntent = Intent(context, WazifaReminderReceiver::class.java).apply {
            action = WazifaReminderScheduler.ACTION_SNOOZE_WAQT
            putExtra(WazifaReminderScheduler.EXTRA_WAQT_ID, WazifaReminderScheduler.WAQT_NAYK_AAMAL)
            putExtra(WazifaReminderScheduler.EXTRA_NOTIFICATION_ID, 2010)
        }
        val snoozePi = PendingIntent.getBroadcast(
            context,
            2015,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeLabel = when (lang) {
            AppLanguage.BANGLA -> "১৫ মিনিট পরে"
            AppLanguage.URDU -> "15 منٹ بعد"
            AppLanguage.ENGLISH -> "Snooze 15m"
        }
        val openLabel = when (lang) {
            AppLanguage.BANGLA -> "এখন হিসাব করুন"
            AppLanguage.URDU -> "ابھی دیکھیں"
            AppLanguage.ENGLISH -> "Review now"
        }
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
                .addAction(0, openLabel, pendingIntent)
                .addAction(0, snoozeLabel, snoozePi)
                .build()
        )
    }

    private fun showRoutineNotification(
        context: Context,
        waqtId: String,
        settings: AppSettings,
        isExcusedPause: Boolean
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val lang = settings.language
        ensureChannel(nm, AppStrings.forLanguage(lang))

        val (notifId, title, body) = when (waqtId) {
            WazifaReminderScheduler.WAQT_TAHAJJUD -> Triple(
                2031,
                when (lang) {
                    AppLanguage.BANGLA -> "তাহাজ্জুদ ও রাতের শেষ ভাগের মুবারক সময়"
                    AppLanguage.URDU -> "تہجد اور رات کے آخری حصے کا بابرکت وقت"
                    AppLanguage.ENGLISH -> "Blessed Tahajjud Time"
                },
                if (isExcusedPause) {
                    when (lang) {
                        AppLanguage.BANGLA -> "শেষ রাতে আল্লাহর রহমত বর্ষিত হয় — শান্তভাবে যিকির, দরূদ ও মনের দোয়া করুন।"
                        AppLanguage.URDU -> "رات کے آخری حصے میں ذکر، درود اور دعا کے ذریعے اللہ کا قرب حاصل کریں۔"
                        AppLanguage.ENGLISH -> "Allah's mercy descends in the last third of the night — engage in Zikr and heartfelt Dua."
                    }
                } else {
                    when (lang) {
                        AppLanguage.BANGLA -> "সুবহে সাদিকের আগে তাহাজ্জুদ, ইস্তিগফার ও কবুলিয়াতের দোয়ার উত্তম সময় এখন।"
                        AppLanguage.URDU -> "فجر سے پہلے تہجد، استغفار اور قبولیتِ دعا کا بہترین وقت ہے۔"
                        AppLanguage.ENGLISH -> "Pre-dawn hours — rise for Tahajjud, Istighfar, and accepted Dua before Fajr."
                    }
                }
            )
            WazifaReminderScheduler.WAQT_MAKRUH_SUNRISE -> Triple(
                2032,
                when (lang) {
                    AppLanguage.BANGLA -> "নিষিদ্ধ/মাকরূহ সময়: সূর্যোদয় (~১৫ মিনিট)"
                    AppLanguage.URDU -> "مکروہ وقت: طلوعِ آفتاب (~۱۵ منٹ)"
                    AppLanguage.ENGLISH -> "Forbidden Prayer Time: Sunrise (~15 min)"
                },
                when (lang) {
                    AppLanguage.BANGLA -> "এখন সূর্যোদয়ের মাকরূহ সময় চলছে — নামায ও সিজদা থেকে বিরত থাকুন, যিকির ও দরূদ পড়ুন। ইশরাকের পর নফল পড়বেন।"
                    AppLanguage.URDU -> "طلوعِ آفتاب کا مکروہ وقت ہے — نماز سے رکیں اور ذکر و درود میں مشغول رہیں۔"
                    AppLanguage.ENGLISH -> "Sunrise forbidden window (~15 min) — pause salah; keep reciting Zikr & Durood until Ishraq."
                }
            )
            WazifaReminderScheduler.WAQT_MAKRUH_ZAWAL -> Triple(
                2033,
                when (lang) {
                    AppLanguage.BANGLA -> "নিষিদ্ধ/মাকরূহ সময়: দ্বিপ্রহর / যাওয়াল"
                    AppLanguage.URDU -> "مکروہ وقت: نصف النہار / زوال"
                    AppLanguage.ENGLISH -> "Forbidden Prayer Time: Solar Noon (Zawal)"
                },
                when (lang) {
                    AppLanguage.BANGLA -> "সূর্য ঠিক মাথার উপরে — যাওয়ালের এই সামান্য সময়ে নামায মাকরূহ। যিকির ও দরূদে থাকুন, যাওয়ালের পর যোহর পড়ুন।"
                    AppLanguage.URDU -> "زوال کا وقت شروع ہے — اس مختصر وقت میں نماز مکروہ ہے۔ ذکر و درود پڑھیں۔"
                    AppLanguage.ENGLISH -> "Solar zenith (Zawal) window — avoid salah briefly until Zuhr enters."
                }
            )
            WazifaReminderScheduler.WAQT_MAKRUH_SUNSET -> Triple(
                2034,
                when (lang) {
                    AppLanguage.BANGLA -> "মাকরূহ সময়: সূর্যাস্তের পূর্ব (~১৫ মিনিট)"
                    AppLanguage.URDU -> "مکروہ وقت: غروبِ آفتاب سے پہلے (~۱۵ منٹ)"
                    AppLanguage.ENGLISH -> "Makruh Time: Pre-Sunset (~15 min)"
                },
                when (lang) {
                    AppLanguage.BANGLA -> "সূর্য হলুদ বর্ণ ধারণ করে অস্ত যাচ্ছে — এ সময় নফল বা পূর্বের কাযা পড়া মাকরূহ (কেবল ঐ দিনের আসর বাকি থাকলে আদায়যোগ্য)। তাসবীহ ও দরূদে থাকুন।"
                    AppLanguage.URDU -> "غروبِ آفتاب سے پہلے کا مکروہ وقت ہے — نفل و قضا سے رکیں؛ ذکر و درود میں رہیں۔"
                    AppLanguage.ENGLISH -> "Pre-sunset Makruh window — avoid optional/Qaza prayers (only today's Asr if missed); stay in Zikr."
                }
            )
            WazifaReminderScheduler.WAQT_NIGHT_SURAHS -> Triple(
                2035,
                when (lang) {
                    AppLanguage.BANGLA -> "রাতের মাসনূন সূরাসমূহ তিলাওয়াতের সময়"
                    AppLanguage.URDU -> "رات کی مسنون سورتوں کی تلاوت کا وقت"
                    AppLanguage.ENGLISH -> "Night Sunnah Surahs Reminder"
                },
                if (isExcusedPause) {
                    when (lang) {
                        AppLanguage.BANGLA -> "ঘুমানোর আগে মাসনূন যিকির, তিন কুল (দোয়ার নিয়তে) ও আয়াতুল কুরসী শুনে/স্মরণ করে দরূদ পড়ুন।"
                        AppLanguage.URDU -> "سونے سے پہلے مسنون اذکار، درود شریف اور استغفار کا اہتمام کریں۔"
                        AppLanguage.ENGLISH -> "Before sleep, recite bedtime Zikr, Istighfar, and Durood Sharif."
                    }
                } else {
                    when (lang) {
                        AppLanguage.BANGLA -> "ঘুমানোর আগে সূরা মুলক (কবরের আযাব থেকে রক্ষা), সূরা ওয়াক্বিয়াহ (রিযিক) ও সূরা বাকারার শেষ ২ আয়াত তিলাওয়াত করুন।"
                        AppLanguage.URDU -> "سونے سے پہلے سورہ ملک، سورہ واقعہ اور سورہ بقرہ کی آخری دو آیات کی تلاوت فرمائیں۔"
                        AppLanguage.ENGLISH -> "Before sleep, recite Surah Al-Mulk, Surah Al-Waqiah, and the last 2 ayahs of Al-Baqarah."
                    }
                }
            )
            else -> Triple(
                2036,
                when (lang) {
                    AppLanguage.BANGLA -> "সুন্নাত অনুযায়ী তাড়াতাড়ি ঘুমানোর সময়"
                    AppLanguage.URDU -> "سنت کے مطابق جلدی سونے کا وقت"
                    AppLanguage.ENGLISH -> "Early Sunnah Sleep Reminder"
                },
                when (lang) {
                    AppLanguage.BANGLA -> "অযু করে, বিছানা ঝেড়ে, মাসনূন দোয়া ও তাসবীহে ফাতিমী পড়ে এখনই বিশ্রামে যান — তাহাজ্জুদ ও ফজরে সতেজ উঠতে পারবেন ইনশাআল্লাহ।"
                    AppLanguage.URDU -> "وضو کر کے، تسبیح فاطمی اور سونے کی دعا پڑھ کر آرام فرمائیں تاکہ فجر و تہجد میں آسانی ہو۔"
                    AppLanguage.ENGLISH -> "Make Wudu, recite Tasbih Fatimi & sleep Dua, and rest early so you wake refreshed for Tahajjud & Fajr."
                }
            )
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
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

    private fun showWaqtEndNotification(
        context: Context,
        waqtId: String,
        settings: AppSettings
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val lang = settings.language
        WazifaReminderScheduler.ensureAllChannels(context, lang)

        val waqtName = when (waqtId) {
            "zuhr" -> if (lang == AppLanguage.URDU) "ظہر" else if (lang == AppLanguage.ENGLISH) "Zuhr" else "যোহর"
            "asr" -> if (lang == AppLanguage.URDU) "عصر" else if (lang == AppLanguage.ENGLISH) "Asr" else "আসর"
            "maghrib" -> if (lang == AppLanguage.URDU) "مغرب" else if (lang == AppLanguage.ENGLISH) "Maghrib" else "মাগরিব"
            "isha" -> if (lang == AppLanguage.URDU) "عشاء" else if (lang == AppLanguage.ENGLISH) "Isha" else "এশা"
            else -> if (lang == AppLanguage.URDU) "فجر" else if (lang == AppLanguage.ENGLISH) "Fajr" else "ফজর"
        }

        val title = when (lang) {
            AppLanguage.BANGLA -> "$waqtName ওয়াক্ত শেষ হতে আর ১৫ মিনিট বাকি!"
            AppLanguage.URDU -> "$waqtName کا وقت ختم ہونے میں صرف ۱۵ منٹ باقی ہیں!"
            AppLanguage.ENGLISH -> "$waqtName prayer time ends in 15 minutes!"
        }
        val body = when (lang) {
            AppLanguage.BANGLA -> "যদি এখনও $waqtName নামায আদায় না করে থাকেন, তবে ওয়াক্ত অতিক্রান্ত হওয়ার আগেই দ্রুত নামায পড়ে নিন।"
            AppLanguage.URDU -> "اگر ابھی تک $waqtName نماز ادا نہیں فرمائی تو وقت کے اندر جلد ادا فرما لیں۔"
            AppLanguage.ENGLISH -> "If you have not performed $waqtName prayer yet, please hurry and pray before the waqt expires."
        }

        val notifId = 2040 + waqtId.hashCode().and(0x0F)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE, waqtId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_QAZA_GENTLE_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val markPrayedIntent = Intent(context, WazifaReminderReceiver::class.java).apply {
            action = WazifaReminderScheduler.ACTION_MARK_WAQT_PRAYED
            putExtra(WazifaReminderScheduler.EXTRA_WAQT_ID, waqtId)
            putExtra(WazifaReminderScheduler.EXTRA_WAQT_DATE_KEY, HanafiPrayerSpecs.dateKeyOffset(0))
            putExtra(WazifaReminderScheduler.EXTRA_NOTIFICATION_ID, notifId)
        }
        val markPrayedPi = PendingIntent.getBroadcast(
            context,
            3500 + notifId,
            markPrayedIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val markLabel = when (lang) {
            AppLanguage.URDU -> "پڑھ لی"
            AppLanguage.ENGLISH -> "Prayed"
            AppLanguage.BANGLA -> "পড়েছি"
        }
        builder.addAction(0, markLabel, markPrayedPi)

        notifySafe(nm, notifId, builder.build())
    }

    private fun showPreSunriseNotification(
        context: Context,
        settings: AppSettings
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val lang = settings.language
        WazifaReminderScheduler.ensureAllChannels(context, lang)

        val title = when (lang) {
            AppLanguage.BANGLA -> "সূর্যোদয় আসন্ন — ফজরের ওয়াক্ত শেষ হতে চলেছে"
            AppLanguage.URDU -> "طلوعِ آفتاب قریب — فجر کا وقت ختم ہونے والا ہے"
            AppLanguage.ENGLISH -> "Sunrise Approaching — Fajr Waqt Ending Soon"
        }
        val body = when (lang) {
            AppLanguage.BANGLA -> "সূর্যোদয়ের সাথে সাথে ফজরের ওয়াক্ত শেষ হয়ে যায়। যদি এখনও ফজরের নামায না পড়ে থাকেন, তবে এখনই দ্রুত আদায় করে নিন।"
            AppLanguage.URDU -> "طلوعِ آفتاب کے ساتھ فجر کا وقت ختم ہو جاتا ہے۔ اگر فجر نہیں پڑھی تو فوری طور پر ادا فرما لیں۔"
            AppLanguage.ENGLISH -> "Sunrise will end the Fajr prayer window. Please perform your Fajr prayer immediately if not yet done."
        }

        val notifId = 2050
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE, "fajr")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_QAZA_GENTLE_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val markPrayedIntent = Intent(context, WazifaReminderReceiver::class.java).apply {
            action = WazifaReminderScheduler.ACTION_MARK_WAQT_PRAYED
            putExtra(WazifaReminderScheduler.EXTRA_WAQT_ID, "fajr")
            putExtra(WazifaReminderScheduler.EXTRA_WAQT_DATE_KEY, HanafiPrayerSpecs.dateKeyOffset(0))
            putExtra(WazifaReminderScheduler.EXTRA_NOTIFICATION_ID, notifId)
        }
        val markPrayedPi = PendingIntent.getBroadcast(
            context,
            3550,
            markPrayedIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val markLabel = when (lang) {
            AppLanguage.URDU -> "پڑھ لی"
            AppLanguage.ENGLISH -> "Prayed"
            AppLanguage.BANGLA -> "পড়েছি"
        }
        builder.addAction(0, markLabel, markPrayedPi)

        notifySafe(nm, notifId, builder.build())
    }

    private fun showIshraqNotification(
        context: Context,
        settings: AppSettings
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val lang = settings.language
        WazifaReminderScheduler.ensureAllChannels(context, lang)

        val title = when (lang) {
            AppLanguage.BANGLA -> "ইশরাক নামাযের মুবারক সময়"
            AppLanguage.URDU -> "نمازِ اشراق کا بابرکت وقت"
            AppLanguage.ENGLISH -> "Blessed Ishraq Prayer Time"
        }
        val body = when (lang) {
            AppLanguage.BANGLA -> "সূর্যোদয়ের মাকরূহ সময় পার হয়েছে। এখন ২ বা ৪ রাকাত ইশরাকের নফল নামায আদায় করে পূর্ণ হজ্ব ও উমরার সাওয়াব অর্জন করুন।"
            AppLanguage.URDU -> "طلوع کا مکروہ وقت ختم ہو چکا ہے۔ اشراق کی ۲ یا ۴ رکعت نفل ادا فرما کر حج و عمرہ کا ثواب حاصل فرمائیں۔"
            AppLanguage.ENGLISH -> "Forbidden sunrise time has passed. Offer 2 or 4 rakats of Ishraq prayer for the reward of a complete Hajj and Umrah."
        }

        val notifId = 2051
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, WazifaReminderScheduler.CHANNEL_WAZIFA_QUIET_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        notifySafe(nm, notifId, builder.build())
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
            val prayerChannel = NotificationChannel(
                WazifaReminderScheduler.CHANNEL_ID,
                strings.reminderNotificationChannelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = strings.reminderNotificationChannelDesc
            }
            val quietWazifaChannel = NotificationChannel(
                WazifaReminderScheduler.CHANNEL_WAZIFA_QUIET_ID,
                "শান্ত ওযীফা ও যিকির রিমাইন্ডার",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "নামাযের পরের তাসবীহ, নেক আমল ও রাতের মাসনূন ওযীফার শান্ত রিমাইন্ডার"
                enableVibration(false)
            }
            val gentleQazaChannel = NotificationChannel(
                WazifaReminderScheduler.CHANNEL_QAZA_GENTLE_ID,
                "কাজা নামাজ ও সতর্কবার্তা",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "পূর্ববর্তী ওয়াক্তের নামাজ বাকি থাকলে মার্জিত রিমাইন্ডার"
            }
            notificationManager.createNotificationChannel(prayerChannel)
            notificationManager.createNotificationChannel(quietWazifaChannel)
            notificationManager.createNotificationChannel(gentleQazaChannel)
        }
    }
}

object WazifaReminderScheduler {
    fun activePrayerChannelId(mode: AzanSoundMode): String = when (mode) {
        AzanSoundMode.FULL_AZAN -> CHANNEL_AZAN_FULL
        AzanSoundMode.HAYYA_ALAL_FALAH -> CHANNEL_AZAN_FALAH
        AzanSoundMode.TONE_ONLY -> CHANNEL_AZAN_TONE
        AzanSoundMode.SILENT -> CHANNEL_AZAN_SILENT
    }

    fun soundUriForMode(context: Context, mode: AzanSoundMode): Uri? = when (mode) {
        AzanSoundMode.FULL_AZAN -> Uri.parse("${android.content.ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.azan_full_call}")
        AzanSoundMode.HAYYA_ALAL_FALAH -> Uri.parse("${android.content.ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.azan_hayya_falah}")
        AzanSoundMode.TONE_ONLY -> Uri.parse("${android.content.ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.wazifa_soft_tone}")
        AzanSoundMode.SILENT -> null
    }

    const val CHANNEL_ID = "wazifa_daily_reminders"
    const val CHANNEL_WAZIFA_QUIET_ID = "wazifa_quiet_reminders"
    const val CHANNEL_QAZA_GENTLE_ID = "prayer_qaza_gentle_reminders"
    const val CHANNEL_AZAN_FULL = "wazifa_azan_makkah_full_v2"
    const val CHANNEL_AZAN_FALAH = "wazifa_azan_makkah_falah_v2"
    const val CHANNEL_AZAN_TONE = "wazifa_azan_soft_tone"
    const val CHANNEL_AZAN_SILENT = "wazifa_azan_silent"
    const val WAQT_END_PREFIX = "waqt_end_"
    const val WAQT_PRE_SUNRISE = "pre_sunrise"
    const val WAQT_ISHRAQ = "ishraq_morning"
    const val ACTION_WAZIFA_REMINDER = "com.example.ACTION_WAZIFA_REMINDER"
    const val ACTION_MARK_WAQT_PRAYED = "com.example.ACTION_MARK_WAQT_PRAYED"
    const val ACTION_SNOOZE_WAQT = "com.example.ACTION_SNOOZE_WAQT"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    const val EXTRA_WAQT_ID = "extra_waqt_id"
    const val EXTRA_WAQT_DATE_KEY = "extra_waqt_date_key"
    const val EXTRA_HOUR = "extra_hour"
    const val EXTRA_MINUTE = "extra_minute"
    const val WAQT_HIJRI_TODAY = "hijri_today"
    const val WAQT_HIJRI_TOMORROW = "hijri_tomorrow"
    const val WAQT_NAYK_AAMAL = "nayk_aamal_night"
    const val WAQT_NAYK_AAMAL_YESTERDAY = "nayk_aamal_yesterday"
    const val WAQT_TAHAJJUD = "tahajjud"
    const val WAQT_MAKRUH_SUNRISE = "makruh_sunrise"
    const val WAQT_MAKRUH_ZAWAL = "makruh_zawal"
    const val WAQT_MAKRUH_SUNSET = "makruh_sunset"
    const val WAQT_NIGHT_SURAHS = "night_surahs"
    const val WAQT_EARLY_SLEEP = "early_sleep"
    const val FOLLOWUP_PREFIX = "followup_"
    const val EXTRA_OPEN_WAQT_PROFILE = "extra_open_waqt_profile"
    const val EXTRA_OPEN_NAYK_AAMAL = "extra_open_nayk_aamal"
    const val EXTRA_NAYK_AAMAL_DATE = "extra_nayk_aamal_date"
    const val EXTRA_NAYK_AAMAL_WAQT = "extra_nayk_aamal_waqt"
    const val EXTRA_OPEN_HIJRI_POPUP = "extra_open_hijri_popup"
    const val EXTRA_OPEN_HIJRI_TOMORROW = "extra_open_hijri_tomorrow"
    const val WAQT_NEW_MOON_SIGHTING = "new_moon_sighting"
    const val EXTRA_OPEN_NEW_MOON_DUA = "extra_open_new_moon_dua"

    fun ensureAllChannels(context: Context, language: AppLanguage) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val strings = AppStrings.forLanguage(language)
            val audioAttrs = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .build()

            // Delete legacy synthetic-tone v1 channels so Android 8+ plays the real Makkah Azan MP3
            runCatching { nm.deleteNotificationChannel("wazifa_azan_full_call") }
                .onFailure { err -> Log.w("WazifaReminder", "Failed to delete legacy channel wazifa_azan_full_call", err) }
            runCatching { nm.deleteNotificationChannel("wazifa_azan_hayya_falah") }
                .onFailure { err -> Log.w("WazifaReminder", "Failed to delete legacy channel wazifa_azan_hayya_falah", err) }

            // 1. Real Makkah Azan Full Call Channel
            val fullSound = soundUriForMode(context, AzanSoundMode.FULL_AZAN)
            val fullChan = NotificationChannel(
                CHANNEL_AZAN_FULL,
                "নামাযের আযান (মক্কা - পূর্ণ আযান)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "মসজিদুল হারাম (মক্কা)-এর আসল সুমধুর পূর্ণ আযান"
                if (fullSound != null) setSound(fullSound, audioAttrs)
                enableVibration(true)
            }
            nm.createNotificationChannel(fullChan)

            // 2. Real Makkah Azan Hayya 'alal-Falah Channel
            val falahSound = soundUriForMode(context, AzanSoundMode.HAYYA_ALAL_FALAH)
            val falahChan = NotificationChannel(
                CHANNEL_AZAN_FALAH,
                "নামাযের আযান (হাইয়া আলাল ফালাহ - আসল)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "মক্কার আসল আযান থেকে সংক্ষিপ্ত হাইয়া আলাল ফালাহ কল"
                if (falahSound != null) setSound(falahSound, audioAttrs)
                enableVibration(true)
            }
            nm.createNotificationChannel(falahChan)

            // 3. Soft Tone Channel
            val toneSound = soundUriForMode(context, AzanSoundMode.TONE_ONLY)
            val toneChan = NotificationChannel(
                CHANNEL_AZAN_TONE,
                "নামাযের অ্যালার্ট (কোমল সুর)",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "শান্ত ও কোমল সংকেত সুর"
                if (toneSound != null) setSound(toneSound, audioAttrs)
            }
            nm.createNotificationChannel(toneChan)

            // 4. Silent Channel
            val silentChan = NotificationChannel(
                CHANNEL_AZAN_SILENT,
                "নামাযের রিমাইন্ডার (নীরব)",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "শব্দহীন ও নীরব নোটিফিকেশন"
                setSound(null, null)
                enableVibration(false)
            }
            nm.createNotificationChannel(silentChan)

            val prayerChannel = NotificationChannel(
                CHANNEL_ID,
                strings.reminderNotificationChannelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = strings.reminderNotificationChannelDesc
            }
            val quietName = when (language) {
                AppLanguage.URDU -> "پرسکون وظیفہ اور ذکر"
                AppLanguage.ENGLISH -> "Quiet Wazifa & Zikr Reminders"
                else -> "শান্ত ওযীফা ও যিকির রিমাইন্ডার"
            }
            val quietDesc = when (language) {
                AppLanguage.URDU -> "نماز کے بعد تسبیحات اور رات کے مسنون وظائف کی پرسکون یاددہانی"
                AppLanguage.ENGLISH -> "Gentle follow-up reminders for post-salah Tasbih & daily wazifa"
                else -> "নামাযের পরের তাসবীহ, নেক আমল ও রাতের মাসনূন ওযীফার শান্ত রিমাইন্ডার"
            }
            val quietWazifaChannel = NotificationChannel(
                CHANNEL_WAZIFA_QUIET_ID,
                quietName,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = quietDesc
                enableVibration(false)
            }
            val qazaName = when (language) {
                AppLanguage.URDU -> "قضا نماز یاددہانی"
                AppLanguage.ENGLISH -> "Gentle Qaza Prayer Reminders"
                else -> "কাজা নামাজ ও সতর্কবার্তা"
            }
            val qazaDesc = when (language) {
                AppLanguage.URDU -> "پچھلی نماز باقی رہنے پر نرمی سے یاددہانی"
                AppLanguage.ENGLISH -> "Polite reminder when a previous waqt prayer remains unlogged"
                else -> "পূর্ববর্তী ওয়াক্তের নামাজ বাকি থাকলে মার্জিত রিমাইন্ডার"
            }
            val gentleQazaChannel = NotificationChannel(
                CHANNEL_QAZA_GENTLE_ID,
                qazaName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = qazaDesc
            }
            nm.createNotificationChannel(prayerChannel)
            nm.createNotificationChannel(quietWazifaChannel)
            nm.createNotificationChannel(gentleQazaChannel)
        }
    }

    fun scheduleSnoozeAlarm(
        context: Context,
        waqtId: String,
        delayMinutes: Int = 15
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAt = System.currentTimeMillis() + delayMinutes * 60_000L
        val cal = Calendar.getInstance().apply { timeInMillis = triggerAt }
        val intent = Intent(context, WazifaReminderReceiver::class.java).apply {
            action = ACTION_WAZIFA_REMINDER
            putExtra(EXTRA_WAQT_ID, waqtId)
            putExtra(EXTRA_HOUR, cal.get(Calendar.HOUR_OF_DAY))
            putExtra(EXTRA_MINUTE, cal.get(Calendar.MINUTE))
        }
        val requestCode = 6000 + waqtId.hashCode().and(0xFF)
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        } else {
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pi)
        }
    }

    fun syncAllReminders(context: Context, settings: AppSettings) {
        val city = PrayerTimeCalculator.cityById(settings.prayerCityId)
        val lat = settings.gpsLatitude ?: city.latitude
        val lng = settings.gpsLongitude ?: city.longitude
        val times = PrayerTimeCalculator.calculate(lat, lng, Calendar.getInstance())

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
                val followMin = (time.first * 60 + time.second + 35).coerceAtMost(23 * 60 + 50)
                updateSingleReminder(
                    context = context,
                    waqtId = "$FOLLOWUP_PREFIX$waqtId",
                    enabled = enabled && settings.postPrayerZikrReminderEnabled,
                    hour = followMin / 60,
                    minute = followMin % 60
                )
            }
        }
        // Daily Hijri Today (07:30) and Tomorrow Preview (18:45) book-amal reminders
        updateSingleReminder(context, WAQT_HIJRI_TODAY, settings.hijriAmalReminderEnabled, 7, 30)
        updateSingleReminder(context, WAQT_HIJRI_TOMORROW, settings.hijriAmalReminderEnabled, 18, 45)
        // New Moon sighting check right after Maghrib (fires only on 29th, 30th, and 1st of the Hijri month)
        val moonAlertMin = (times.maghribMinutes + 5).coerceAtMost(23 * 60 + 45)
        updateSingleReminder(
            context = context,
            waqtId = WAQT_NEW_MOON_SIGHTING,
            enabled = true,
            hour = moonAlertMin / 60,
            minute = moonAlertMin % 60
        )
        // Morning "Yesterday's Pending Nayk Aamal" check at 08:30
        updateSingleReminder(context, WAQT_NAYK_AAMAL_YESTERDAY, settings.naykAamalReminderEnabled, 8, 30)

        // Tahajjud last-third start alert
        val tahajjudMin = ((times.tahajjudStartMinutes % 1440) + 1440) % 1440
        updateSingleReminder(
            context = context,
            waqtId = WAQT_TAHAJJUD,
            enabled = settings.tahajjudReminderEnabled,
            hour = tahajjudMin / 60,
            minute = tahajjudMin % 60
        )

        // 3 Makruh / Forbidden Prayer Time alerts (Sunrise, Zawal, Pre-Sunset)
        val sunriseMakruhMin = times.sunriseMinutes.coerceIn(0, 23 * 60 + 59)
        val zawalMakruhMin = (times.zuhrMinutes - 8).coerceIn(0, 23 * 60 + 59)
        val sunsetMakruhMin = (times.maghribMinutes - 15).coerceIn(0, 23 * 60 + 59)
        updateSingleReminder(context, WAQT_MAKRUH_SUNRISE, settings.makruhAlertEnabled, sunriseMakruhMin / 60, sunriseMakruhMin % 60)
        updateSingleReminder(context, WAQT_MAKRUH_ZAWAL, settings.makruhAlertEnabled, zawalMakruhMin / 60, zawalMakruhMin % 60)
        updateSingleReminder(context, WAQT_MAKRUH_SUNSET, settings.makruhAlertEnabled, sunsetMakruhMin / 60, sunsetMakruhMin % 60)

        // Night Surahs (Isha + 25 min) & Early Sunnah Sleep (Isha + 120 min, capped before midnight)
        val nightSurahMin = (times.ishaMinutes + 25).coerceAtMost(23 * 60 + 40)
        val earlySleepMin = (times.ishaMinutes + 120).coerceAtMost(23 * 60 + 50)
        updateSingleReminder(context, WAQT_NIGHT_SURAHS, settings.nightSurahsReminderEnabled, nightSurahMin / 60, nightSurahMin % 60)
        updateSingleReminder(context, WAQT_EARLY_SLEEP, settings.earlySleepReminderEnabled, earlySleepMin / 60, earlySleepMin % 60)

        // Nightly Nayk Aamal self-accountability reminder (at least 9:00 PM / Isha + 60 min, or user custom time)
        val (nightHour, nightMinute) = if (settings.naykAamalUseIshaOffset) {
            val targetMin = maxOf(times.ishaMinutes + 60, 21 * 60).coerceAtMost(23 * 60 + 45)
            (targetMin / 60) to (targetMin % 60)
        } else {
            settings.naykAamalReminderHour to settings.naykAamalReminderMinute
        }
        updateSingleReminder(context, WAQT_NAYK_AAMAL, settings.naykAamalReminderEnabled, nightHour, nightMinute)

        // Waqt End Warnings (15 min before the end of each waqt):
        val zuhrEndMin = (times.asrMinutes - 15).coerceIn(0, 1439)
        updateSingleReminder(context, "${WAQT_END_PREFIX}zuhr", settings.waqtEndWarningEnabled, zuhrEndMin / 60, zuhrEndMin % 60)
        val asrEndMin = (times.maghribMinutes - 15).coerceIn(0, 1439)
        updateSingleReminder(context, "${WAQT_END_PREFIX}asr", settings.waqtEndWarningEnabled, asrEndMin / 60, asrEndMin % 60)
        val maghribEndMin = (times.ishaMinutes - 15).coerceIn(0, 1439)
        updateSingleReminder(context, "${WAQT_END_PREFIX}maghrib", settings.waqtEndWarningEnabled, maghribEndMin / 60, maghribEndMin % 60)
        val ishaEndMin = (times.fajrMinutes - 15 + 1440) % 1440
        updateSingleReminder(context, "${WAQT_END_PREFIX}isha", settings.waqtEndWarningEnabled, ishaEndMin / 60, ishaEndMin % 60)

        // Pre-Sunrise Fajr warning (15 min before sunrise)
        val preSunriseMin = (times.sunriseMinutes - 15).coerceIn(0, 1439)
        updateSingleReminder(context, WAQT_PRE_SUNRISE, settings.preSunriseAlertEnabled, preSunriseMin / 60, preSunriseMin % 60)

        // Ishraq prayer alert (20 min after sunrise)
        val ishraqMin = (times.sunriseMinutes + 20).coerceIn(0, 1439)
        updateSingleReminder(context, WAQT_ISHRAQ, settings.ishraqAlertEnabled, ishraqMin / 60, ishraqMin % 60)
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
            WAQT_TAHAJJUD -> 1031
            WAQT_MAKRUH_SUNRISE -> 1032
            WAQT_MAKRUH_ZAWAL -> 1033
            WAQT_MAKRUH_SUNSET -> 1034
            WAQT_NIGHT_SURAHS -> 1035
            WAQT_EARLY_SLEEP -> 1036
            "${WAQT_END_PREFIX}fajr" -> 1041
            "${WAQT_END_PREFIX}zuhr" -> 1042
            "${WAQT_END_PREFIX}asr" -> 1043
            "${WAQT_END_PREFIX}maghrib" -> 1044
            "${WAQT_END_PREFIX}isha" -> 1045
            WAQT_PRE_SUNRISE -> 1046
            WAQT_ISHRAQ -> 1047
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
    private const val UPDATE_CHANNEL_ID = "ir_wazifa_app_updates"
    private const val NOTIFICATION_ID_UPDATE = 2099

    /**
     * Fires a local update notification ONCE per release code, STRICTLY on older installs.
     * Users already on the latest versionCode or matching versionName never receive this alert.
     * Uses its own dedicated channel so muting daily reminders never blocks update alerts.
     */
    fun showUpdateAvailableNotification(
        context: Context,
        updateInfo: AppUpdateInfo,
        language: AppLanguage
    ) {
        if (updateInfo.latestVersionCode <= BuildConfig.VERSION_CODE) return
        if (updateInfo.latestVersionName.trim().equals(BuildConfig.VERSION_NAME.trim(), ignoreCase = true)) return

        // On Android 13+, never burn KEY_LAST_NOTIFIED_UPDATE_CODE if notifications are blocked.
        val enabled = androidx.core.app.NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!enabled) return

        val prefs = context.getSharedPreferences(UPDATE_PREFS, Context.MODE_PRIVATE)
        val lastNotified = prefs.getInt(KEY_LAST_NOTIFIED_UPDATE_CODE, 0)
        if (lastNotified >= updateInfo.latestVersionCode) return

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = when (language) {
                AppLanguage.BANGLA -> "অ্যাপ আপডেট"
                AppLanguage.URDU -> "ایپ اپ ڈیٹس"
                AppLanguage.ENGLISH -> "App Updates"
            }
            val channelDesc = when (language) {
                AppLanguage.BANGLA -> "নতুন ভার্সন ও গুরুত্বপূর্ণ আপডেটের বিজ্ঞপ্তি"
                AppLanguage.URDU -> "نئے ورژن اور اہم اپ ڈیٹس کی اطلاعات"
                AppLanguage.ENGLISH -> "Alerts when a new APK version is released"
            }
            val channel = NotificationChannel(
                UPDATE_CHANNEL_ID,
                channelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = channelDesc
                enableVibration(true)
            }
            nm.createNotificationChannel(channel)
            if (nm.getNotificationChannel(UPDATE_CHANNEL_ID)?.importance == NotificationManager.IMPORTANCE_NONE) {
                return
            }
        }

        val title = when (language) {
            AppLanguage.BANGLA -> "নতুন আপডেট পাওয়া গেছে (v${updateInfo.latestVersionName})"
            AppLanguage.URDU -> "نیا اپ ڈیٹ دستیاب ہے (v${updateInfo.latestVersionName})"
            AppLanguage.ENGLISH -> "Update Available (v${updateInfo.latestVersionName})"
        }
        val notes = updateInfo.releaseNotes.get(language).take(600)
        val body = if (notes.isNotBlank()) notes else when (language) {
            AppLanguage.BANGLA -> "নতুন ফিচার ও উন্নতি পেতে অ্যাপটি আপডেট করুন।"
            AppLanguage.URDU -> "نئے فیچرز کے لیے ایپ اپ ڈیٹ کریں۔"
            AppLanguage.ENGLISH -> "Tap to open the app and install the latest update."
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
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
                NotificationCompat.Builder(context, UPDATE_CHANNEL_ID)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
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
