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

        private val DAILY_DUAS: List<Pair<String, String>> = listOf(
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ" to
                "হে আমাদের রব! আমাদের দুনিয়া ও আখিরাতে কল্যাণ দিন এবং জাহান্নামের আযাব থেকে রক্ষা করুন। (সূরা বাকারা ২০১)",
            "رَبِّ زِدْنِي عِلْمًا" to
                "হে আমার রব! আমার জ্ঞান বৃদ্ধি করে দিন। (সূরা ত্বহা ১১৪)",
            "لَا إِلَهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ" to
                "আপনি ব্যতীত কোনো উপাস্য নেই, আপনি পবিত্র; নিশ্চয় আমি অপরাধীদের অন্তর্ভুক্ত। (সূরা আম্বিয়া ৮৭)",
            "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ" to
                "আল্লাহই আমাদের জন্য যথেষ্ট এবং তিনি কত উত্তম কর্মবিধায়ক। (সূরা আলে ইমরান ১৭৩)",
            "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَى دِينِكَ" to
                "হে অন্তরসমূহের পরিবর্তনকারী! আমার অন্তরকে আপনার দ্বীনের ওপর অবিচল রাখুন। (তিরমিযী)",
            "اللَّهُمَّ إِنِّي أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ" to
                "হে আল্লাহ! আমি আপনার নিকট দুনিয়া ও আখিরাতের ক্ষমা ও নিরাপদ সুস্থতা কামনা করছি। (ইবনে মাজাহ)",
            "رَبِّ اشْرَحْ لِي صَدْرِي وَيَسِّرْ لِي أَمْرِي" to
                "হে আমার রব! আমার বক্ষ প্রশস্ত করে দিন এবং আমার কাজ সহজ করে দিন। (সূরা ত্বহা ২৫-২৬)"
        )

        fun saveSnapshotAndRefresh(
            context: Context,
            todayCompleted: Int,
            todayTotal: Int,
            streak: Int,
            cityId: String
        ) {
            runCatching {
                context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putInt(KEY_COMPLETED, todayCompleted)
                    .putInt(KEY_TOTAL, todayTotal)
                    .putInt(KEY_STREAK, streak)
                    .putString(KEY_CITY_ID, cityId)
                    .apply()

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

            val now = Calendar.getInstance()
            val bdStatus = HijriDateHelper.ensureLoaded(context)
            val isBd = HijriDateHelper.isBangladeshLocation(cityId, null, null)
            val hijri = HijriDateHelper.fromGregorian(
                calendar = now,
                dayOffset = if (isBd) bdStatus.dayOffset else 0
            ).formatted(AppLanguage.BANGLA)
            val city = PrayerTimeCalculator.cityById(cityId)
            val times = PrayerTimeCalculator.calculate(city.latitude, city.longitude, now)
            val next = times.nextWaqtInfo(now)
            val nextLabel = waqtDisplayName(next.waqtId, AppLanguage.BANGLA)
            val nextTime = PrayerTimeCalculator.formatMinutes12Hour(next.targetMinutes, AppLanguage.BANGLA)

            val progressSummary = buildString {
                append("$nextLabel: $nextTime")
                if (total > 0) {
                    append(", আমল ${formatDigits(completed, AppLanguage.BANGLA)}/${formatDigits(total, AppLanguage.BANGLA)}")
                }
                if (streak > 0) {
                    append(", ${formatDigits(streak, AppLanguage.BANGLA)} দিন")
                }
            }

            val dayIdx = (now.get(Calendar.DAY_OF_YEAR) - 1).coerceAtLeast(0) % DAILY_DUAS.size
            val (duaArabic, duaMeaning) = DAILY_DUAS[dayIdx]

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val views = RemoteViews(context.packageName, R.layout.widget_wazifa_today).apply {
                setTextViewText(R.id.widget_hijri, hijri)
                setTextViewText(R.id.widget_progress_line, progressSummary)
                setTextViewText(R.id.widget_dua_arabic, duaArabic)
                setTextViewText(R.id.widget_dua_meaning, duaMeaning)
                setOnClickPendingIntent(R.id.widget_root, pendingIntent)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
