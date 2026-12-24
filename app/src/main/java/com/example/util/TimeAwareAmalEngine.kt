package com.example.util

import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import java.util.Calendar

enum class JummahPhase {
    NONE,
    SHAB_E_JUMMAH,
    FRIDAY_MORNING,
    JUMMAH_WINDOW,
    SAAT_UL_IJABAH
}

enum class NaflWindow {
    NONE,
    ISHRAQ,
    CHASHT,
    AWWABIN,
    TAHAJJUD
}

enum class RightNowKind {
    MAKRUH,
    JUMMAH,
    NAFL,
    FASTING,
    OCCASION,
    ADHKAR
}

data class JummahChecklistEntry(
    val id: String,
    val labelBn: String,
    val labelUr: String,
    val labelEn: String
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> labelUr
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BANGLA -> labelBn
    }
}

data class JummahPhaseUi(
    val phase: JummahPhase,
    val titleBn: String,
    val titleUr: String,
    val titleEn: String,
    val subtitleBn: String,
    val subtitleUr: String,
    val subtitleEn: String,
    val badgeBn: String,
    val badgeUr: String,
    val badgeEn: String,
    val showSurahKahfPrimary: Boolean,
    val remainingMinutes: Int? = null,
    val checklist: List<JummahChecklistEntry>
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.BANGLA -> titleBn
    }

    fun subtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> subtitleUr
        AppLanguage.ENGLISH -> subtitleEn
        AppLanguage.BANGLA -> subtitleBn
    }

    fun badge(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> badgeUr
        AppLanguage.ENGLISH -> badgeEn
        AppLanguage.BANGLA -> badgeBn
    }
}

data class RightNowRecommendation(
    val kind: RightNowKind,
    val titleBn: String,
    val titleUr: String,
    val titleEn: String,
    val detailBn: String,
    val detailUr: String,
    val detailEn: String,
    val remainingMinutes: Int? = null,
    val jummahPhase: JummahPhase = JummahPhase.NONE,
    val naflWindow: NaflWindow = NaflWindow.NONE,
    val isMakruh: Boolean = false
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.BANGLA -> titleBn
    }

    fun detail(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> detailUr
        AppLanguage.ENGLISH -> detailEn
        AppLanguage.BANGLA -> detailBn
    }
}

data class FastingReminder(
    val id: String,
    val labelBn: String,
    val labelUr: String,
    val labelEn: String
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> labelUr
        AppLanguage.ENGLISH -> labelEn
        AppLanguage.BANGLA -> labelBn
    }
}

/**
 * Pure Kotlin Hanafi time-aware amal resolver.
 * Uses real astronomical prayer times instead of hardcoded clock hours.
 */
object TimeAwareAmalEngine {

    /**
     * Resolves the 4 fiqh-accurate Jummah phases using actual Maghrib, Fajr, Zuhr, Asr times:
     * 1. SHAB_E_JUMMAH: Thu actual Maghrib -> Fri Fajr
     * 2. FRIDAY_MORNING: Fri Fajr -> Pre-Zawal (Zuhr)
     * 3. JUMMAH_WINDOW: Fri Zuhr -> Asr
     * 4. SAAT_UL_IJABAH: Fri Asr -> Maghrib
     * Once Friday Maghrib arrives, Jummah concludes and Saturday night begins (NONE).
     */
    fun resolveJummahPhase(
        dayOfWeek: Int,
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes
    ): JummahPhase {
        val m = nowMinutes.coerceIn(0, 1439)
        return when {
            dayOfWeek == Calendar.THURSDAY && m >= prayerTimes.maghribMinutes ->
                JummahPhase.SHAB_E_JUMMAH
            dayOfWeek == Calendar.FRIDAY && m < prayerTimes.fajrMinutes ->
                JummahPhase.SHAB_E_JUMMAH
            dayOfWeek == Calendar.FRIDAY && m in prayerTimes.fajrMinutes until prayerTimes.zuhrMinutes ->
                JummahPhase.FRIDAY_MORNING
            dayOfWeek == Calendar.FRIDAY && m in prayerTimes.zuhrMinutes until prayerTimes.asrMinutes ->
                JummahPhase.JUMMAH_WINDOW
            dayOfWeek == Calendar.FRIDAY && m in prayerTimes.asrMinutes until prayerTimes.maghribMinutes ->
                JummahPhase.SAAT_UL_IJABAH
            else -> JummahPhase.NONE
        }
    }

    fun jummahPhaseRemainingMinutes(
        phase: JummahPhase,
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes,
        dayOfWeek: Int
    ): Int? {
        val m = nowMinutes.coerceIn(0, 1439)
        return when (phase) {
            JummahPhase.SHAB_E_JUMMAH -> {
                if (dayOfWeek == Calendar.THURSDAY) {
                    ((1440 - m) + prayerTimes.fajrMinutes).coerceAtLeast(1)
                } else {
                    (prayerTimes.fajrMinutes - m).coerceAtLeast(1)
                }
            }
            JummahPhase.FRIDAY_MORNING -> (prayerTimes.zuhrMinutes - m).coerceAtLeast(1)
            JummahPhase.JUMMAH_WINDOW -> (prayerTimes.asrMinutes - m).coerceAtLeast(1)
            JummahPhase.SAAT_UL_IJABAH -> (prayerTimes.maghribMinutes - m).coerceAtLeast(1)
            JummahPhase.NONE -> null
        }
    }

    fun buildJummahPhaseUi(
        phase: JummahPhase,
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes,
        dayOfWeek: Int
    ): JummahPhaseUi? {
        if (phase == JummahPhase.NONE) return null
        val rem = jummahPhaseRemainingMinutes(phase, nowMinutes, prayerTimes, dayOfWeek)
        return when (phase) {
            JummahPhase.SHAB_E_JUMMAH -> JummahPhaseUi(
                phase = phase,
                titleBn = "শবে জুমআ • দুরূদ ও ইস্তিগফার",
                titleUr = "شبِ جمعہ • درود و استغفار",
                titleEn = "Shab-e-Jummah • Durood & Istighfar",
                subtitleBn = "বৃহস্পতিবার মাগরিব থেকে ফজর পর্যন্ত — বেশি বেশি দুরূদ শরীফ ও নফল ইবাদত করুন। (গোসল/খুতবার প্রস্তুতি ফজরের পর)",
                subtitleUr = "جمعرات مغرب سے فجر تک — کثرت سے درود شریف اور نوافل پڑھیں۔ (غسل اور خطبہ کی تیاری فجر کے بعد)",
                subtitleEn = "Thu Maghrib to Fri Fajr — abundant Durood & night prayers (Ghusl/Khutbah checklist opens after Fajr).",
                badgeBn = "ধাপ ১/৪",
                badgeUr = "مرحلہ ۱/۴",
                badgeEn = "Phase 1/4",
                showSurahKahfPrimary = false,
                remainingMinutes = rem,
                checklist = listOf(
                    JummahChecklistEntry(
                        "juma_durood",
                        "শবে জুমআয় কমপক্ষে ১০০ বার দুরূদ শরীফ",
                        "شبِ جمعہ کم از کم ۱۰۰ مرتبہ درود شریف",
                        "At least 100× Durood tonight"
                    ),
                    JummahChecklistEntry(
                        "juma_shab_nafl",
                        "নফল নামায, তওবা ও ইস্তিগফার",
                        "نوافل، توبہ اور استغفار",
                        "Nafl salah, Tawbah & Istighfar"
                    ),
                    JummahChecklistEntry(
                        "juma_kahf",
                        "সূরা আল-কাহফ (ঐচ্ছিক অগ্রিম তিলাওয়াত)",
                        "سورۃ الکہف (رات میں تلاوت)",
                        "Surah Al-Kahf (optional tonight)"
                    )
                )
            )
            JummahPhase.FRIDAY_MORNING -> JummahPhaseUi(
                phase = phase,
                titleBn = "জুমআর সকালের প্রস্তুতি",
                titleUr = "جمعہ کی صبح کی تیاری",
                titleEn = "Friday Morning Prep",
                subtitleBn = "সুন্নাত গোসল, মিসওয়াক, সুগন্ধি, সূরা কাহফ ও আগে আগে মসজিদে যাওয়ার উত্তম সময়",
                subtitleUr = "سنت غسل، مسواک، خوشبو، سورۃ الکہف اور مسجد میں جلد حاضری کا بہترین وقت",
                subtitleEn = "Ghusl, miswak, perfume, Surah Al-Kahf & arriving early to Masjid",
                badgeBn = "ধাপ ২/৪",
                badgeUr = "مرحلہ ۲/۴",
                badgeEn = "Phase 2/4",
                showSurahKahfPrimary = true,
                remainingMinutes = rem,
                checklist = listOf(
                    JummahChecklistEntry(
                        "juma_ghusl",
                        "গোসল, নখ কাটা, মিসওয়াক ও পরিষ্কার পোশাক",
                        "غسل، ناخن کاٹنا، مسواک اور صاف لباس",
                        "Ghusl, nails, miswak & clean clothes"
                    ),
                    JummahChecklistEntry(
                        "juma_kahf",
                        "সূরা আল-কাহফ তিলাওয়াত করুন",
                        "سورۃ الکہف کی تلاوت",
                        "Recite Surah Al-Kahf"
                    ),
                    JummahChecklistEntry(
                        "juma_early",
                        "সুগন্ধি লাগিয়ে আগেই মসজিদে উপস্থিত হওয়া",
                        "خوشبو لگا کر جلد مسجد جائیں",
                        "Apply perfume & go early to Masjid"
                    ),
                    JummahChecklistEntry(
                        "juma_durood",
                        "বেশি বেশি দুরূদ শরীফ পাঠ",
                        "کثرت سے درود شریف",
                        "Send abundant Durood"
                    )
                )
            )
            JummahPhase.JUMMAH_WINDOW -> JummahPhaseUi(
                phase = phase,
                titleBn = "জুমআর ওয়াক্ত • খুতবা ও নামায",
                titleUr = "وقتِ جمعہ • خطبہ اور نماز",
                titleEn = "Jummah Window • Khutbah & Salah",
                subtitleBn = "মনোযোগ দিয়ে খুতবা শুনুন, জুমআ আদায় করুন এবং সালামের পর ৭ বার ফাতিহা ও কুল সূরাসমূহ পাঠ করুন",
                subtitleUr = "توجہ سے خطبہ سنیں، نمازِ جمعہ ادا کریں اور سلام کے بعد ۷ بار فاتحہ و معوذتین پڑھیں",
                subtitleEn = "Listen attentively to Khutbah, pray Jummah & recite 7× Fatihah/Ikhlas/Falaq/Nas after salam",
                badgeBn = "ধাপ ৩/৪",
                badgeUr = "مرحلہ ۳/۴",
                badgeEn = "Phase 3/4",
                showSurahKahfPrimary = true,
                remainingMinutes = rem,
                checklist = listOf(
                    JummahChecklistEntry(
                        "juma_khutbah",
                        "নীরব ও মনোযোগী হয়ে খুতবা ও জুমআ আদায়",
                        "خاموشی سے خطبہ سننا اور نمازِ جمعہ",
                        "Attentive Khutbah & Jummah Salah"
                    ),
                    JummahChecklistEntry(
                        "juma_7x_surah",
                        "সালামের পর ৭× ফাতিহা, ইখলাস, ফালাক, নাস",
                        "سلام کے بعد ۷× فاتحہ، اخلاص، فلق، ناس",
                        "7× Fatihah, Ikhlas, Falaq & Nas post-salam"
                    ),
                    JummahChecklistEntry(
                        "juma_kahf",
                        "সূরা কাহফ বাকি থাকলে এখনই পড়ুন",
                        "سورۃ الکہف باقی ہو تو پڑھیں",
                        "Read Surah Kahf if unread"
                    )
                )
            )
            JummahPhase.SAAT_UL_IJABAH -> JummahPhaseUi(
                phase = phase,
                titleBn = "সাআতুল ইজাবাহ • দোয়া কবুলের মুহূর্ত",
                titleUr = "ساعتِ اجابت • قبولیتِ دعا کا وقت",
                titleEn = "Sa'at-ul-Ijabah • Dua Acceptance Hour",
                subtitleBn = "আসর থেকে মাগরিবের আগে বিশেষ দোয়া কবুলের সময় — দুরূদ শরীফ ও খাস মুনাজাতে মশগুল থাকুন",
                subtitleUr = "عصر سے مغرب تک قبولیتِ دعا کا خاص وقت — درود شریف اور مناجات میں مشغول رہیں",
                subtitleEn = "Special window from Asr to Maghrib — dedicate time to Durood & heartfelt Dua",
                badgeBn = "ধাপ ৪/৪",
                badgeUr = "مرحلہ ۴/۴",
                badgeEn = "Phase 4/4",
                showSurahKahfPrimary = true,
                remainingMinutes = rem,
                checklist = listOf(
                    JummahChecklistEntry(
                        "juma_dua",
                        "মাগরিবের আগে বিশেষ দোয়া ও মুনাজাত",
                        "مغرب سے پہلے خصوصی دعا و مناجات",
                        "Special Dua before Maghrib"
                    ),
                    JummahChecklistEntry(
                        "juma_durood",
                        "বেশি বেশি দুরূদ ও সালাম পাঠ",
                        "کثرت سے درود و سلام",
                        "Abundant Durood & Salam"
                    ),
                    JummahChecklistEntry(
                        "juma_kahf",
                        "সূরা কাহফ বাকি থাকলে মাগরিবের আগে সম্পন্ন করুন",
                        "سورۃ الکہف باقی ہو تو مغرب سے پہلے مکمل کریں",
                        "Finish Surah Kahf before Maghrib"
                    )
                )
            )
            JummahPhase.NONE -> null
        }
    }

    /**
     * Resolves active recommended Hanafi Nafl prayer window.
     * Strictly returns NaflWindow.NONE during any Forbidden (Makruh Tahrimi) period.
     */
    fun resolveActiveNaflWindow(
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes,
        activeMakruh: ActiveForbiddenWindow?
    ): NaflWindow {
        if (activeMakruh != null) return NaflWindow.NONE
        val m = nowMinutes.coerceIn(0, 1439)
        val ishraqStart = (prayerTimes.sunriseForbiddenEnd + 1).coerceAtMost(1439)
        val ishraqEnd = (prayerTimes.sunriseMinutes + 60).coerceAtMost(prayerTimes.zawalForbiddenStart - 1)
        val chashtStart = ishraqEnd + 1
        val awwabinStart = (prayerTimes.maghribMinutes + 5).coerceAtMost(1439)
        val tahajjudStart = prayerTimes.tahajjudStartMinutes

        val isTahajjud = if (tahajjudStart > prayerTimes.fajrMinutes) {
            m >= tahajjudStart || m < prayerTimes.fajrMinutes
        } else {
            m in tahajjudStart until prayerTimes.fajrMinutes
        }

        return when {
            isTahajjud -> NaflWindow.TAHAJJUD
            m in ishraqStart..ishraqEnd && ishraqEnd >= ishraqStart -> NaflWindow.ISHRAQ
            m in chashtStart until prayerTimes.zawalForbiddenStart && chashtStart < prayerTimes.zawalForbiddenStart -> NaflWindow.CHASHT
            m in awwabinStart until prayerTimes.ishaMinutes -> NaflWindow.AWWABIN
            else -> NaflWindow.NONE
        }
    }

    /**
     * Detects sunnah fasting reminders respecting the Islamic day starting at Maghrib:
     * - Mon / Thu sunnah fast (shown from prior evening's Maghrib through the fasting day until Maghrib)
     * - Ayyam-e-Beed (13, 14, 15 Hijri) fasting (also previewed from 12/13/14 Maghrib)
     */
    fun detectFastingReminder(
        dayOfWeek: Int,
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes,
        hijriDay: Int
    ): FastingReminder? {
        val afterMaghrib = nowMinutes >= prayerTimes.maghribMinutes
        val effectiveHijriDay = if (afterMaghrib) hijriDay + 1 else hijriDay

        if (effectiveHijriDay in 13..15) {
            return if (afterMaghrib) {
                FastingReminder(
                    id = "ayyam_beed_eve",
                    labelBn = "আগামীকাল আইয়ামে বীজের (${formatDigits(effectiveHijriDay, AppLanguage.BANGLA)}) নফল রোযার নিয়ত",
                    labelUr = "کل ایامِ بیض (${formatDigits(effectiveHijriDay, AppLanguage.URDU)}) کے نفل روزے کی نیت",
                    labelEn = "Tomorrow is Ayyam-e-Beed (Day $effectiveHijriDay) — Sunnah fast"
                )
            } else {
                FastingReminder(
                    id = "ayyam_beed_today",
                    labelBn = "আজ আইয়ামে বীজের (${formatDigits(effectiveHijriDay, AppLanguage.BANGLA)}) সুন্নাত রোযা",
                    labelUr = "آج ایامِ بیض (${formatDigits(effectiveHijriDay, AppLanguage.URDU)}) کا سنت روزہ",
                    labelEn = "Today is Ayyam-e-Beed (Day $effectiveHijriDay) — Sunnah fast"
                )
            }
        }

        val isMonEve = dayOfWeek == Calendar.SUNDAY && afterMaghrib
        val isMonDay = dayOfWeek == Calendar.MONDAY && !afterMaghrib
        val isThuEve = dayOfWeek == Calendar.WEDNESDAY && afterMaghrib
        val isThuDay = dayOfWeek == Calendar.THURSDAY && !afterMaghrib

        return when {
            isMonEve -> FastingReminder(
                "sunnah_fast_mon_eve",
                "আগামীকাল সোমবারের সুন্নাত রোযার প্রস্তুতি ও সাহরীর নিয়ত",
                "کل پیر کے سنت روزے کی تیاری اور سحری کی نیت",
                "Prepare for Monday's Sunnah fast"
            )
            isThuEve -> FastingReminder(
                "sunnah_fast_thu_eve",
                "আগামীকাল বৃহস্পতিবারের সুন্নাত রোযার প্রস্তুতি ও সাহরীর নিয়ত",
                "کل جمعرات کے سنت روزے کی تیاری اور سحری کی نیت",
                "Prepare for Thursday's Sunnah fast"
            )
            isMonDay -> FastingReminder(
                "sunnah_fast_mon",
                "আজ সোমবার — সুন্নাত নফল রোযার দিন",
                "آج پیر ہے — سنت نفل روزے کا دن",
                "Today is Monday — Sunnah fast day"
            )
            isThuDay -> FastingReminder(
                "sunnah_fast_thu",
                "আজ বৃহস্পতিবার — সুন্নাত নফল রোযার দিন",
                "آج جمعرات ہے — سنت نفل روزے کا دن",
                "Today is Thursday — Sunnah fast day"
            )
            else -> null
        }
    }

    /**
     * Produces the single concise "Right Now / এই মুহূর্তে করণীয়" banner used on Home & Tools.
     * Priority: Makruh caution > Sa'at-ul-Ijabah / Jummah phase > Active Nafl > Fasting > Special Day > Morning/Evening Adhkar.
     */
    fun buildRightNowRecommendation(
        dayOfWeek: Int,
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes,
        hijriDay: Int,
        hijriMonth: Int,
        specialDayHeadline: String? = null
    ): RightNowRecommendation {
        val activeMakruh = run {
            val m = nowMinutes.coerceIn(0, 1439)
            when {
                m in prayerTimes.sunriseForbiddenStart..prayerTimes.sunriseForbiddenEnd ->
                    ActiveForbiddenWindow(
                        ForbiddenTimeType.SUNRISE,
                        prayerTimes.sunriseForbiddenStart,
                        prayerTimes.sunriseForbiddenEnd,
                        (prayerTimes.sunriseForbiddenEnd - m).coerceAtLeast(1)
                    )
                m in prayerTimes.zawalForbiddenStart until prayerTimes.zawalForbiddenEnd ->
                    ActiveForbiddenWindow(
                        ForbiddenTimeType.ZAWAL,
                        prayerTimes.zawalForbiddenStart,
                        prayerTimes.zawalForbiddenEnd,
                        (prayerTimes.zawalForbiddenEnd - m).coerceAtLeast(1)
                    )
                m in prayerTimes.sunsetForbiddenStart until prayerTimes.sunsetForbiddenEnd ->
                    ActiveForbiddenWindow(
                        ForbiddenTimeType.SUNSET,
                        prayerTimes.sunsetForbiddenStart,
                        prayerTimes.sunsetForbiddenEnd,
                        (prayerTimes.sunsetForbiddenEnd - m).coerceAtLeast(1)
                    )
                else -> null
            }
        }

        if (activeMakruh != null) {
            val labelBn = when (activeMakruh.type) {
                ForbiddenTimeType.SUNRISE -> "সূর্যোদয়ের মাকরূহ সময় চলছে — এখন নফল নামায পড়বেন না"
                ForbiddenTimeType.ZAWAL -> "যাওয়ালের মাকরূহ সময় চলছে — এখন নফল নামায বিরত রাখুন"
                ForbiddenTimeType.SUNSET -> "সূর্যাস্তের মাকরূহ সময় চলছে — নফল পড়া থেকে বিরত থাকুন"
            }
            val labelUr = when (activeMakruh.type) {
                ForbiddenTimeType.SUNRISE -> "طلوعِ آفتاب کا مکروہ وقت — ابھی نفل نماز نہ پڑھیں"
                ForbiddenTimeType.ZAWAL -> "زوال کا مکروہ وقت — ابھی نفل نماز سے پرہیز کریں"
                ForbiddenTimeType.SUNSET -> "غروبِ آفتاب کا مکروہ وقت — نفل نماز سے پرہیز کریں"
            }
            val labelEn = when (activeMakruh.type) {
                ForbiddenTimeType.SUNRISE -> "Sunrise Makruh time — pause Nafl prayers"
                ForbiddenTimeType.ZAWAL -> "Zawal Makruh time — pause Nafl prayers"
                ForbiddenTimeType.SUNSET -> "Sunset Makruh time — pause Nafl prayers"
            }
            return RightNowRecommendation(
                kind = RightNowKind.MAKRUH,
                titleBn = "এই মুহূর্তে সতর্কতা",
                titleUr = "اس وقت احتیاط",
                titleEn = "Makruh Caution",
                detailBn = "$labelBn (${formatDigits(activeMakruh.remainingMinutes, AppLanguage.BANGLA)} মি. বাকি)",
                detailUr = "$labelUr (${formatDigits(activeMakruh.remainingMinutes, AppLanguage.URDU)} منٹ باقی)",
                detailEn = "$labelEn (${activeMakruh.remainingMinutes} min left)",
                remainingMinutes = activeMakruh.remainingMinutes,
                isMakruh = true
            )
        }

        val jummahPhase = resolveJummahPhase(dayOfWeek, nowMinutes, prayerTimes)
        if (jummahPhase == JummahPhase.SAAT_UL_IJABAH) {
            val rem = jummahPhaseRemainingMinutes(jummahPhase, nowMinutes, prayerTimes, dayOfWeek) ?: 0
            return RightNowRecommendation(
                kind = RightNowKind.JUMMAH,
                titleBn = "দোয়া কবুলের বিশেষ মুহূর্ত (সাআতুল ইজাবাহ)",
                titleUr = "ساعتِ اجابت (قبولیتِ دعا)",
                titleEn = "Sa'at-ul-Ijabah (Dua Hour)",
                detailBn = "মাগরিবের ${formatDigits(rem, AppLanguage.BANGLA)} মি. বাকি — বিশেষ দোয়া ও দুরূদ পড়ুন",
                detailUr = "مغرب میں ${formatDigits(rem, AppLanguage.URDU)} منٹ باقی — دعا و درود میں مشغول رہیں",
                detailEn = "$rem min until Maghrib — focus on Dua & Durood",
                remainingMinutes = rem,
                jummahPhase = jummahPhase
            )
        }

        if (jummahPhase != JummahPhase.NONE) {
            val ui = buildJummahPhaseUi(jummahPhase, nowMinutes, prayerTimes, dayOfWeek)
            if (ui != null) {
                return RightNowRecommendation(
                    kind = RightNowKind.JUMMAH,
                    titleBn = ui.titleBn,
                    titleUr = ui.titleUr,
                    titleEn = ui.titleEn,
                    detailBn = ui.subtitleBn,
                    detailUr = ui.subtitleUr,
                    detailEn = ui.subtitleEn,
                    remainingMinutes = ui.remainingMinutes,
                    jummahPhase = jummahPhase
                )
            }
        }

        val nafl = resolveActiveNaflWindow(nowMinutes, prayerTimes, activeMakruh = null)
        if (nafl != NaflWindow.NONE) {
            return when (nafl) {
                NaflWindow.ISHRAQ -> RightNowRecommendation(
                    RightNowKind.NAFL,
                    "ইশরাকের নামাযের ওয়াক্ত",
                    "نمازِ اشراق کا وقت",
                    "Ishraq Prayer Window",
                    "এখন ২ থেকে ৪ রাকাত ইশরাক ও সকালের আযকারের উত্তম সময়",
                    "ابھی ۲ تا ۴ رکعت اشراق اور صبح کے اذکار کا بہترین وقت ہے",
                    "Best time for 2–4 rak'at Ishraq & morning adhkar",
                    naflWindow = nafl
                )
                NaflWindow.CHASHT -> RightNowRecommendation(
                    RightNowKind.NAFL,
                    "চাশতের (যুহা) নফল ওয়াক্ত",
                    "نمازِ چاشت کا وقت",
                    "Chasht (Duha) Window",
                    "যাওয়ালের আগে ২ থেকে ১২ রাকাত চাশতের নামায আদায় করতে পারেন",
                    "زوال سے پہلے ۲ تا ۱۲ رکعت چاشت ادا کر سکتے ہیں",
                    "You may pray 2–12 rak'at Chasht before Zawal",
                    naflWindow = nafl
                )
                NaflWindow.AWWABIN -> RightNowRecommendation(
                    RightNowKind.NAFL,
                    "আওয়াবীন নফল ওয়াক্ত",
                    "نمازِ اوابین کا وقت",
                    "Awwabin Prayer Window",
                    "মাগরিবের পর ৬ রাকাত আওয়াবীন ও সন্ধ্যার আযকার পড়ার সময়",
                    "مغرب کے بعد ۶ رکعت اوابین اور شام کے اذکار کا وقت",
                    "Time for 6 rak'at Awwabin & evening adhkar",
                    naflWindow = nafl
                )
                NaflWindow.TAHAJJUD -> RightNowRecommendation(
                    RightNowKind.NAFL,
                    "তাহাজ্জুদ ও কবুলিয়াতের রাত",
                    "وقتِ تہجد اور مناجات",
                    "Tahajjud Night Window",
                    "রাতের শেষ তৃতীয়াংশ চলছে — ২+ রাকাত তাহাজ্জুদ ও ইস্তিগফার পড়ুন",
                    "رات کا آخری تہائی حصہ — تہجد اور استغفار میں مشغول رہیں",
                    "Last third of night — pray Tahajjud & Istighfar",
                    naflWindow = nafl
                )
                NaflWindow.NONE -> error("unreachable")
            }
        }

        val fasting = detectFastingReminder(dayOfWeek, nowMinutes, prayerTimes, hijriDay)
        if (fasting != null) {
            return RightNowRecommendation(
                RightNowKind.FASTING,
                "সুন্নাত রোযার স্মরণ",
                "سنت روزے کی یاددہانی",
                "Sunnah Fast Reminder",
                fasting.labelBn,
                fasting.labelUr,
                fasting.labelEn
            )
        }

        if (!specialDayHeadline.isNullOrBlank()) {
            return RightNowRecommendation(
                RightNowKind.OCCASION,
                "আজকের বিশেষ ইসলামী দিবস",
                "آج کا خاص اسلامی دن",
                "Today's Islamic Occasion",
                specialDayHeadline,
                specialDayHeadline,
                specialDayHeadline
            )
        }

        if (hijriMonth == 8 || hijriMonth == 9) {
            return RightNowRecommendation(
                RightNowKind.OCCASION,
                "মৌসুমি আমল ও যাকাত হিসাব",
                "موسمی اعمال اور زکوٰۃ حساب",
                "Seasonal Amal & Zakat",
                "শা’বান/রমযানের ফযীলত জানুন ও যাকাত ক্যালকুলেটর ব্যবহার করুন",
                "شعبان/رمضان کے فضائل اور زکوٰۃ کیلکولیٹر دیکھیں",
                "Explore seasonal guidance & Zakat calculator"
            )
        }

        val isMorning = nowMinutes in prayerTimes.fajrMinutes until prayerTimes.zuhrMinutes
        return if (isMorning) {
            RightNowRecommendation(
                RightNowKind.ADHKAR,
                "সকালের আযকারের সময়",
                "صبح کے اذکار کا وقت",
                "Morning Adhkar",
                "সকালের মাসনূন দোয়া, আয়াতুল কুরসী ও দুরূদ শরীফ পাঠ করুন",
                "صبح کی مسنون دعائیں، آیت الکرسی اور درود شریف پڑھیں",
                "Recite morning sunnah adhkar, Ayat al-Kursi & Durood"
            )
        } else {
            RightNowRecommendation(
                RightNowKind.ADHKAR,
                "সন্ধ্যার আযকার ও যিকির",
                "شام کے اذکار اور ذکر",
                "Evening Adhkar",
                "মাগরিব/সন্ধ্যার মাসনূন আযকার ও তাসবীহ পাঠ করুন",
                "مغرب/شام کے مسنون اذکار اور تسبیح پڑھیں",
                "Recite evening sunnah adhkar & tasbih"
            )
        }
    }
}
