package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.screens.waqtDisplayName
import com.example.util.HijriDateHelper
import com.example.util.MultiCalendarHelper
import com.example.util.PrayerTimeCalculator
import java.util.Calendar

class WazifaHomeWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "wazifa_widget_state"
        private const val KEY_COMPLETED = "today_completed"
        private const val KEY_TOTAL = "today_total"
        private const val KEY_STREAK = "current_streak"
        private const val KEY_CITY_ID = "city_id"
        private const val KEY_LANGUAGE = "app_language"

        private data class DailyDuaEntry(
            val arabic: String,
            val bn: String,
            val ur: String,
            val en: String
        ) {
            fun meaningFor(lang: AppLanguage): String = when (lang) {
                AppLanguage.URDU -> ur
                AppLanguage.ENGLISH -> en
                AppLanguage.BANGLA -> bn
            }
        }

        private val DAILY_DUAS: List<DailyDuaEntry> = listOf(
            DailyDuaEntry(
                arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
                bn = "হে আমাদের রব! আমাদের দুনিয়া ও আখিরাতে কল্যাণ দিন। (বাকারা ২০১)",
                ur = "اے ہمارے رب! ہمیں دنیا و آخرت میں بھلائی عطا فرما۔ (البقرہ ۲۰۱)",
                en = "Our Lord, grant us good in this world and the Hereafter. (2:201)"
            ),
            DailyDuaEntry(
                arabic = "رَبِّ زِدْنِي عِلْمًا",
                bn = "হে আমার রব! আমার জ্ঞান বৃদ্ধি করে দিন। (সূরা ত্বহা ১১৪)",
                ur = "اے میرے رب! میرے علم میں اضافہ فرما۔ (طہٰ ۱۱۴)",
                en = "My Lord, increase me in knowledge. (20:114)"
            ),
            DailyDuaEntry(
                arabic = "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ",
                bn = "আপনি ছাড়া কোনো উপাস্য নেই, আপনি পবিত্র। (আম্বিয়া ৮৭)",
                ur = "تیرے سوا کوئی معبود نہیں، تو پاک ہے۔ (الانبیاء ۸۷)",
                en = "There is no deity except You; exalted are You. (21:87)"
            ),
            DailyDuaEntry(
                arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
                bn = "আল্লাহই আমাদের জন্য যথেষ্ট, উত্তম কর্মবিধায়ক। (আলে ইমরান ১৭৩)",
                ur = "اللہ ہمیں کافی ہے اور بہترین کارساز ہے۔ (آل عمران ۱۷۳)",
                en = "Sufficient for us is Allah, the best Disposer of affairs. (3:173)"
            ),
            DailyDuaEntry(
                arabic = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَىٰ دِينِكَ",
                bn = "হে অন্তরসমূহের পরিবর্তনকারী! আমাকে দ্বীনে অবিচল রাখুন। (তিরমিযী)",
                ur = "اے دلوں کے پھیرنے والے! میرے دل کو دین پر ثابت رکھ۔ (ترمذی)",
                en = "O Turner of hearts, keep my heart firm upon Your religion."
            ),
            DailyDuaEntry(
                arabic = "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ",
                bn = "হে আল্লাহ! দুনিয়া ও আখিরাতে ক্ষমা ও নিরাপত্তা চাই। (ইবনে মাজাহ)",
                ur = "اے اللہ! میں دنیا و آخرت میں معافی اور عافیت مانگتا ہوں۔ (ابن ماجہ)",
                en = "O Allah, I ask You for pardon and well-being."
            ),
            DailyDuaEntry(
                arabic = "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي",
                bn = "হে আমার রব! আমার বক্ষ প্রশস্ত ও কাজ সহজ করুন। (ত্বহা ২৫-২৬)",
                ur = "اے میرے رب! میرا سینہ کھول دے اور میرا کام آسان فرما۔ (طہٰ ۲۵)",
                en = "My Lord, expand my chest and ease my task for me. (20:25-26)"
            )
        )

        fun saveSnapshotAndRefresh(
            context: Context,
            todayCompleted: Int,
            todayTotal: Int,
            streak: Int,
            cityId: String,
            language: AppLanguage? = null
        ) {
            runCatching {
                val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_COMPLETED, todayCompleted)
                    .putInt(KEY_TOTAL, todayTotal)
                    .putInt(KEY_STREAK, streak)
                    .putString(KEY_CITY_ID, cityId)
                if (language != null) {
                    editor.putString(KEY_LANGUAGE, language.name)
                }
                editor.apply()

                val mgr = AppWidgetManager.getInstance(context)
                val ids = mgr.getAppWidgetIds(ComponentName(context, WazifaHomeWidgetProvider::class.java))
                if (ids.isNotEmpty()) {
                    ids.forEach { id -> updateSingleWidget(context, mgr, id) }
                }
            }.onFailure { err ->
                Log.w("WazifaHomeWidget", "Failed to save snapshot and refresh widget", err)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val completed = prefs.getInt(KEY_COMPLETED, 0)
            val total = prefs.getInt(KEY_TOTAL, 0)
            val streak = prefs.getInt(KEY_STREAK, 0)
            val cityId = prefs.getString(KEY_CITY_ID, "dhaka") ?: "dhaka"
            val langName = prefs.getString(KEY_LANGUAGE, null)
            val lang = AppLanguage.entries.firstOrNull { it.name == langName } ?: AppLanguage.BANGLA

            val now = Calendar.getInstance()
            val bdStatus = HijriDateHelper.ensureLoaded(context)
            val isBd = HijriDateHelper.isBangladeshLocation(cityId, null, null)
            val hijri = HijriDateHelper.fromGregorian(
                calendar = now,
                dayOffset = if (isBd) bdStatus.dayOffset else 0
            ).formatted(lang)
            val bangla = MultiCalendarHelper.toBanglaSolar(now).formattedShort(lang)
            val greg = MultiCalendarHelper.formatGregorianShort(now, lang)
            val secondaryDates = "$bangla  •  $greg"

            val city = PrayerTimeCalculator.cityById(cityId)
            val times = PrayerTimeCalculator.calculate(city.latitude, city.longitude, now)
            val next = times.nextWaqtInfo(now)
            val nextLabel = waqtDisplayName(next.waqtId, lang)
            val nextTime = PrayerTimeCalculator.formatMinutes12Hour(next.targetMinutes, lang)
            val nowMins = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            val diffMins = if (next.targetMinutes >= nowMins) next.targetMinutes - nowMins else (1440 - nowMins + next.targetMinutes)
            val remHours = diffMins / 60
            val remMins = diffMins % 60
            val countdownLabel = when {
                diffMins == 0 -> when (lang) {
                    AppLanguage.BANGLA -> "এখন ওয়াক্ত"
                    AppLanguage.URDU -> "اب وقت ہے"
                    AppLanguage.ENGLISH -> "Now"
                }
                remHours > 0 && remMins > 0 -> when (lang) {
                    AppLanguage.BANGLA -> "${formatDigits(remHours, lang)}ঘ ${formatDigits(remMins, lang)}মি"
                    AppLanguage.URDU -> "${formatDigits(remHours, lang)}گھنٹہ ${formatDigits(remMins, lang)}منٹ"
                    AppLanguage.ENGLISH -> "${remHours}h ${remMins}m"
                }
                remHours > 0 -> when (lang) {
                    AppLanguage.BANGLA -> "${formatDigits(remHours, lang)}ঘ বাকি"
                    AppLanguage.URDU -> "${formatDigits(remHours, lang)}گھنٹے"
                    AppLanguage.ENGLISH -> "${remHours}h"
                }
                else -> when (lang) {
                    AppLanguage.BANGLA -> "${formatDigits(remMins, lang)}মি বাকি"
                    AppLanguage.URDU -> "${formatDigits(remMins, lang)}منٹ"
                    AppLanguage.ENGLISH -> "${remMins}m"
                }
            }
            val nextPrayerLine = "$nextLabel $nextTime • $countdownLabel"

            val remaining = (total - completed).coerceAtLeast(0)
            val progressPct = if (total > 0) ((completed * 100f) / total).toInt().coerceIn(0, 100) else 0
            val progressSummary = buildString {
                if (total > 0) {
                    if (remaining == 0) {
                        append(
                            when (lang) {
                                AppLanguage.BANGLA -> "সব সম্পন্ন"
                                AppLanguage.URDU -> "سب مکمل"
                                AppLanguage.ENGLISH -> "All done"
                            }
                        )
                    } else {
                        val rStr = formatDigits(remaining, lang)
                        append(
                            when (lang) {
                                AppLanguage.BANGLA -> "বাকি $rStr টি"
                                AppLanguage.URDU -> "باقی $rStr"
                                AppLanguage.ENGLISH -> "$rStr left"
                            }
                        )
                    }
                }
                if (streak > 0) {
                    if (isNotEmpty()) append(" • ")
                    val sStr = formatDigits(streak, lang)
                    append(
                        when (lang) {
                            AppLanguage.BANGLA -> "$sStr দিন"
                            AppLanguage.URDU -> "$sStr دن"
                            AppLanguage.ENGLISH -> "${sStr}d"
                        }
                    )
                }
            }

            val prayerStrip = buildString {
                val f = PrayerTimeCalculator.formatMinutes12Hour(times.fajrMinutes, lang).substringBefore(" ")
                val z = PrayerTimeCalculator.formatMinutes12Hour(times.zuhrMinutes, lang).substringBefore(" ")
                val a = PrayerTimeCalculator.formatMinutes12Hour(times.asrMinutes, lang).substringBefore(" ")
                val m = PrayerTimeCalculator.formatMinutes12Hour(times.maghribMinutes, lang).substringBefore(" ")
                val i = PrayerTimeCalculator.formatMinutes12Hour(times.ishaMinutes, lang).substringBefore(" ")
                when (lang) {
                    AppLanguage.BANGLA -> append("ফজর $f  •  যুহর $z  •  আসর $a  •  মাগরিব $m  •  ইশা $i")
                    AppLanguage.URDU -> append("فجر $f  •  ظہر $z  •  عصر $a  •  مغرب $m  •  عشاء $i")
                    AppLanguage.ENGLISH -> append("F $f • Z $z • A $a • M $m • I $i")
                }
            }

            val dayIdx = (now.get(Calendar.DAY_OF_YEAR) - 1).coerceAtLeast(0) % DAILY_DUAS.size
            val dua = DAILY_DUAS[dayIdx]

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                if (next.waqtId in setOf("fajr", "zuhr", "asr", "maghrib", "isha")) {
                    putExtra(com.example.notifications.WazifaReminderScheduler.EXTRA_OPEN_WAQT_PROFILE, next.waqtId)
                }
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_wazifa_today).apply {
                setTextViewText(R.id.widget_hijri, hijri)
                setTextViewText(R.id.widget_secondary_dates, secondaryDates)
                setTextViewText(R.id.widget_next_prayer, nextPrayerLine)
                setTextViewText(R.id.widget_progress_line, progressSummary)
                setProgressBar(R.id.widget_amal_progress_bar, 100, progressPct, false)
                setTextViewText(R.id.widget_prayer_strip, prayerStrip)
                setTextViewText(R.id.widget_dua_arabic, dua.arabic)
                setTextViewText(R.id.widget_dua_meaning, dua.meaningFor(lang))
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
