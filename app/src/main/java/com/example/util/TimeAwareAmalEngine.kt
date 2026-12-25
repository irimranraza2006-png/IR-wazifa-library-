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

data class JummahFazilatEntry(
    val id: String,
    val badgeBn: String,
    val badgeUr: String,
    val badgeEn: String,
    val rewardBn: String,
    val rewardUr: String,
    val rewardEn: String,
    val sourceBn: String,
    val sourceUr: String,
    val sourceEn: String,
    val tasbihTarget: Int? = null,
    val openSurahKahf: Boolean = false
) {
    fun badge(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> badgeUr
        AppLanguage.ENGLISH -> badgeEn
        AppLanguage.BANGLA -> badgeBn
    }

    fun reward(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> rewardUr
        AppLanguage.ENGLISH -> rewardEn
        AppLanguage.BANGLA -> rewardBn
    }

    fun source(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> sourceUr
        AppLanguage.ENGLISH -> sourceEn
        AppLanguage.BANGLA -> sourceBn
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
    val checklist: List<JummahChecklistEntry>,
    val fazilatHighlights: List<JummahFazilatEntry> = emptyList()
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

    private val durood80UmmiEntry = JummahFazilatEntry(
        id = "fazilat_durood_80_ummi",
        badgeBn = "৮০× দরূদে উম্মী",
        badgeUr = "۸۰× درودِ امی",
        badgeEn = "80× Durood-e-Ummi",
        rewardBn = "জুমআয় আসরের পর জায়নামাযে বসে ৮০ বার দরূদে উম্মী পাঠে ৮০ বছরের গুনাহ মাফ ও ৮০ বছরের ইবাদতের সওয়াব লিখিত হয়।",
        rewardUr = "جمعہ کے دن عصر کے بعد مصلیٰ پر ۸۰ بار درودِ امی پڑھنے سے ۸۰ سال کے گناہ معاف اور ۸۰ سال کی عبادت کا ثواب ملتا ہے۔",
        rewardEn = "Reciting Durood-e-Ummi 80× after Friday Asr brings forgiveness of 80 years of sins and reward of 80 years of worship.",
        sourceBn = "আফযালুস সালাওয়াত / আল-কাওলুল বাদী",
        sourceUr = "افضل الصلوات / القول البدیع",
        sourceEn = "Al-Qawl al-Badi'",
        tasbihTarget = 80
    )

    private val durood100Entry = JummahFazilatEntry(
        id = "fazilat_durood_100",
        badgeBn = "১০০× দরূদ শরীফ",
        badgeUr = "۱۰۰× درود شریف",
        badgeEn = "100× Durood Sharif",
        rewardBn = "জুমআর দিনে ও রাতে কমপক্ষে ১০০ বার দরূদ পাঠে প্রিয়নবী ﷺ-এর খেদমতে সরাসরি সালাম পেশ করা হয় ও দোয়া কবুলের আশা বাড়ে।",
        rewardUr = "جمعہ کے دن و رات میں کم از کم ۱۰۰ مرتبہ درود پڑھنے سے حضور ﷺ کی بارگاہ میں سلام پیش ہوتا ہے۔",
        rewardEn = "Sending at least 100× Durood on Jummah reaches the Noble Prophet ﷺ directly and draws immense mercy.",
        sourceBn = "সুনানে আবু দাউদ ও ইবনে মাজাহ",
        sourceUr = "سنن ابی داؤد و ابن ماجہ",
        sourceEn = "Sunan Abu Dawud & Ibn Majah",
        tasbihTarget = 100
    )

    private val durood300Entry = JummahFazilatEntry(
        id = "fazilat_durood_300",
        badgeBn = "৩০০× দরূদে রযভীয়া",
        badgeUr = "۳۰۰× درودِ رضویہ",
        badgeEn = "300× Durood Sharif",
        rewardBn = "বেশি বেশি দরূদ (৩০০/১০০০×) কিয়ামতের দিন নবী কারীম ﷺ-এর সবচেয়ে নৈকট্য লাভ ও পেরেশানি দূর হওয়ার ওয়াসিলা।",
        rewardUr = "کثرتِ درود (۳۰۰/۱۰۰۰×) قیامت کے دن قربِ مصطفیٰ ﷺ اور مشکلات کے حل کا عظیم ذریعہ ہے۔",
        rewardEn = "Abundant Durood (300×/1000×) brings nearness to the Prophet ﷺ on Judgment Day and relieves hardships.",
        sourceBn = "জামে তিরমিযী • হাদীস ৪৮৪",
        sourceUr = "جامع ترمذی • حدیث ۴۸۴",
        sourceEn = "Jami' at-Tirmidhi 484",
        tasbihTarget = 300
    )

    private val durood1000Entry = JummahFazilatEntry(
        id = "fazilat_durood_1000",
        badgeBn = "১০০০× দরূদে পাক",
        badgeUr = "۱۰۰۰× درودِ پاک",
        badgeEn = "1000× Durood Sharif",
        rewardBn = "হাদীসের বর্ণনানুযায়ী দৈনিক ১,০০০ বার দরূদ শরীফ পাঠকারী জান্নাতে নিজ ঠিকানা না দেখা পর্যন্ত ইন্তেকাল করেন না।",
        rewardUr = "بشارتِ نبوی کے مطابق کثرتِ درود (۱۰۰۰×) پڑھنے والے کو جنت کی بشارت و سکونِ قلب عطا ہوتا ہے۔",
        rewardEn = "Sending 1000× Durood brings glad tidings of Paradise and extraordinary spiritual tranquility.",
        sourceBn = "তারগীব ও ফাযায়েলে দরূদ",
        sourceUr = "الترغیب و فضائلِ درود",
        sourceEn = "Al-Targhib / Fazail-e-Durood",
        tasbihTarget = 1000
    )

    private val kahfFazilatEntry = JummahFazilatEntry(
        id = "fazilat_kahf",
        badgeBn = "সূরা আল-কাহফ",
        badgeUr = "سورۃ الکہف",
        badgeEn = "Surah Al-Kahf",
        rewardBn = "জুমআর দিনে সূরা কাহফ তিলাওয়াত করলে এক জুমআ থেকে পরবর্তী জুমআ পর্যন্ত নূর দ্বারা আলোকিত রাখা হয়।",
        rewardUr = "جمعہ کے دن سورۃ الکہف کی تلاوت سے دو جمعوں کے درمیان نور روشن رہتا ہے۔",
        rewardEn = "Reciting Surah Al-Kahf on Friday illuminates the believer with light from one Jummah to the next.",
        sourceBn = "সুনানুল কুবরা বাইহাকী ও মুসতাদরাক হাকিম",
        sourceUr = "سنن الکبریٰ بیہقی و مستدرک حاکم",
        sourceEn = "Al-Bayhaqi & Al-Hakim",
        openSurahKahf = true
    )

    private val sevenFatihaFazilatEntry = JummahFazilatEntry(
        id = "fazilat_7x_fatiha",
        badgeBn = "৭× ফাতিহা ও কুল সূরা",
        badgeUr = "۷× فاتحہ و معوذتین",
        badgeEn = "7× Fatihah & Quls",
        rewardBn = "সালামের পর কথা না বলে ৭ বার সূরা ফাতিহা, ইখলাস, ফালাক ও নাস পড়লে পরবর্তী জুমআ পর্যন্ত দ্বীন-দুনিয়া নিরাপদ থাকে।",
        rewardUr = "نماز کے فوراً بعد کلام کیے بغیر ۷ بار فاتحہ، اخلاص، فلق اور ناس پڑھنے سے آئندہ جمعہ تک حفاظت رہتی ہے۔",
        rewardEn = "Reciting 7× Fatihah, Ikhlas, Falaq & Nas immediately after prayer protects one until the next Friday.",
        sourceBn = "দুর্‌রে মানসূর ও তাফসীরে রূহুল বয়ান",
        sourceUr = "درِ منثور و روح البیان",
        sourceEn = "Ad-Durr al-Manthur"
    )

    private val saatulIjabahEntry = JummahFazilatEntry(
        id = "fazilat_saatul_ijabah",
        badgeBn = "দোয়া কবুলের মুহূর্ত",
        badgeUr = "ساعتِ اجابت",
        badgeEn = "Hour of Acceptance",
        rewardBn = "জুমআর দিনে আসর থেকে মাগরিবের শেষ ভাগে এমন এক মুহূর্ত রয়েছে যাতে যেকোনো জায়েয দোয়া কবুল হয়।",
        rewardUr = "جمعہ کے دن عصر تا مغرب قبولیتِ دعا کی خاص گھڑی ہے جس میں دعا رد نہیں ہوتی۔",
        rewardEn = "Between Asr and Maghrib on Friday is a special moment when sincere supplications are answered.",
        sourceBn = "সহীহ বুখারী ও সুনানে আবু দাউদ",
        sourceUr = "صحیح بخاری و سنن ابی داؤد",
        sourceEn = "Sahih al-Bukhari & Abu Dawud"
    )

    fun buildJummahPhaseUi(
        phase: JummahPhase,
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes,
        dayOfWeek: Int,
        isFemale: Boolean = false,
        isExcusedPause: Boolean = false
    ): JummahPhaseUi? {
        if (phase == JummahPhase.NONE) return null
        val rem = jummahPhaseRemainingMinutes(phase, nowMinutes, prayerTimes, dayOfWeek)
        val pauseSisters = isFemale && isExcusedPause
        return when (phase) {
            JummahPhase.SHAB_E_JUMMAH -> JummahPhaseUi(
                phase = phase,
                titleBn = "শবে জুমআ • দরূদ ও ইস্তিগফার",
                titleUr = "شبِ جمعہ • درود و استغفار",
                titleEn = "Shab-e-Jummah • Durood & Istighfar",
                subtitleBn = if (pauseSisters) {
                    "বৃহস্পতিবার মাগরিব থেকে ফজর — নফল সালাতের বদলে বেশি বেশি দরূদ শরীফ, যিকির ও ইস্তিগফার পড়ুন"
                } else {
                    "বৃহস্পতিবার মাগরিব থেকে ফজর পর্যন্ত — বেশি বেশি দুরূদ শরীফ ও নফল ইবাদত করুন। (গোসল/প্রস্তুতি ফজরের পর)"
                },
                subtitleUr = if (pauseSisters) {
                    "جمعرات مغرب سے فجر تک — کثرت سے درود شریف، ذکر اور استغفار پڑھیں۔"
                } else {
                    "جمعرات مغرب سے فجر تک — کثرت سے درود شریف اور نوافل پڑھیں۔ (غسل اور تیاری فجر کے بعد)"
                },
                subtitleEn = if (pauseSisters) {
                    "Thu Maghrib to Fri Fajr — abundant Durood, Zikr & Istighfar."
                } else {
                    "Thu Maghrib to Fri Fajr — abundant Durood & night prayers."
                },
                badgeBn = "ধাপ ১/৪",
                badgeUr = "مرحلہ ۱/۴",
                badgeEn = "Phase 1/4",
                showSurahKahfPrimary = false,
                remainingMinutes = rem,
                checklist = buildList {
                    add(
                        JummahChecklistEntry(
                            "juma_durood",
                            "শবে জুমআয় কমপক্ষে ১০০ বার দুরূদ শরীফ",
                            "شبِ جمعہ کم از کم ۱۰۰ مرتبہ درود شریف",
                            "At least 100× Durood tonight"
                        )
                    )
                    if (!pauseSisters) {
                        add(
                            JummahChecklistEntry(
                                "juma_shab_nafl",
                                "নফল নামায, তওবা ও ইস্তিগফার",
                                "نوافل، توبہ اور استغفار",
                                "Nafl salah, Tawbah & Istighfar"
                            )
                        )
                    } else {
                        add(
                            JummahChecklistEntry(
                                "juma_shab_nafl",
                                "তওবা, ইস্তিগফার ও খাস মুনাজাত",
                                "توبہ، استغفار اور مناجات",
                                "Tawbah, Istighfar & heartfelt Dua"
                            )
                        )
                    }
                    add(
                        JummahChecklistEntry(
                            "juma_kahf",
                            "সূরা আল-কাহফ (রাতের অগ্রিম পাঠ)",
                            "سورۃ الکہف (رات میں تلاوت)",
                            "Surah Al-Kahf (optional tonight)"
                        )
                    )
                },
                fazilatHighlights = listOf(durood100Entry, durood300Entry, durood80UmmiEntry)
            )
            JummahPhase.FRIDAY_MORNING -> JummahPhaseUi(
                phase = phase,
                titleBn = if (isFemale) "জুমআর সকালের বরকত ও প্রস্তুতি" else "জুমআর সকালের প্রস্তুতি",
                titleUr = if (isFemale) "جمعہ کی صبح کے اعمال" else "جمعہ کی صبح کی تیاری",
                titleEn = if (isFemale) "Friday Morning Blessings" else "Friday Morning Prep",
                subtitleBn = when {
                    pauseSisters -> "সুন্নাত গোসল ও পরিচ্ছন্নতা, বেশি বেশি দরূদ শরীফ এবং সূরা কাহাফের ফযীলত স্মরণ করুন"
                    isFemale -> "জুমআর দিন গোসল, নখ কাটা, সূরা কাহফ তিলাওয়াত এবং দরূদ শরীফ পাঠের উত্তম সময়"
                    else -> "সুন্নাত গোসল, মিসওয়াক, সুগন্ধি, সূরা কাহফ ও আগে আগে মসজিদে যাওয়ার উত্তম সময়"
                },
                subtitleUr = when {
                    pauseSisters -> "صفائی، کثرتِ درود شریف اور دعا کا بہترین وقت"
                    isFemale -> "غسلِ جمعہ، سورۃ الکہف کی تلاوت اور کثرتِ درود شریف کا بہترین وقت"
                    else -> "سنت غسل، مسواک، خوشبو، سورۃ الکہف اور مسجد میں جلد حاضری کا بہترین وقت"
                },
                subtitleEn = when {
                    pauseSisters -> "Cleanliness, abundant Durood & peaceful remembrance"
                    isFemale -> "Friday Ghusl, clean dress, Surah Al-Kahf & abundant Durood"
                    else -> "Ghusl, miswak, perfume, Surah Al-Kahf & arriving early to Masjid"
                },
                badgeBn = "ধাপ ২/৪",
                badgeUr = "مرحلہ ۲/৪",
                badgeEn = "Phase 2/4",
                showSurahKahfPrimary = !pauseSisters,
                remainingMinutes = rem,
                checklist = buildList {
                    add(
                        JummahChecklistEntry(
                            "juma_ghusl",
                            "গোসল, নখ কাটা, মিসওয়াক ও পরিষ্কার পোশাক",
                            "غسل، ناخن کاٹنا، مسواک اور صاف لباس",
                            "Ghusl, nails, miswak & clean clothes"
                        )
                    )
                    if (!pauseSisters) {
                        add(
                            JummahChecklistEntry(
                                "juma_kahf",
                                "সূরা আল-কাহফ তিলাওয়াত করুন",
                                "سورۃ الکہف کی تلاوت",
                                "Recite Surah Al-Kahf"
                            )
                        )
                    }
                    if (!isFemale) {
                        add(
                            JummahChecklistEntry(
                                "juma_early",
                                "সুগন্ধি লাগিয়ে আগেই মসজিদে উপস্থিত হওয়া",
                                "خوشبو لگا کر جلد مسجد جائیں",
                                "Apply perfume & go early to Masjid"
                            )
                        )
                    }
                    add(
                        JummahChecklistEntry(
                            "juma_durood",
                            "বেশি বেশি দুরূদ শরীফ পাঠ",
                            "کثرت سے درود شریف",
                            "Send abundant Durood"
                        )
                    )
                },
                fazilatHighlights = listOf(kahfFazilatEntry, durood100Entry, durood80UmmiEntry)
            )
            JummahPhase.JUMMAH_WINDOW -> JummahPhaseUi(
                phase = phase,
                titleBn = when {
                    pauseSisters -> "জুমআর ওয়াক্ত • দরূদ ও যিকির"
                    isFemale -> "জুমআর ওয়াক্ত • ঘরে যোহর ও আমল"
                    else -> "জুমআর ওয়াক্ত • খুতবা ও নামায"
                },
                titleUr = when {
                    pauseSisters -> "وقتِ جمعہ • درود و ذکر"
                    isFemale -> "وقتِ جمعہ • گھر میں ظہر و اعمال"
                    else -> "وقتِ جمعہ • خطبہ اور نماز"
                },
                titleEn = when {
                    pauseSisters -> "Jummah Hour • Durood & Zikr"
                    isFemale -> "Jummah Hour • Zuhr & Amals at Home"
                    else -> "Jummah Window • Khutbah & Salah"
                },
                subtitleBn = when {
                    pauseSisters -> "এই মুবারক সময়ে মন দিয়ে দরূদ শরীফ, ৭ বার দোয়া ও যিকির পাঠ করুন"
                    isFemale -> "মসজিদে জুমআর জামাত শেষ হলে ঘরে যোহর আদায় করে ৭ বার সূরা ফাতিহা ও কুল সূরা পাঠ করুন"
                    else -> "মনোযোগ দিয়ে খুতবা শুনুন, জুমআ আদায় করুন এবং সালামের পর ৭ বার ফাতিহা ও কুল সূরাসমূহ পাঠ করুন"
                },
                subtitleUr = when {
                    pauseSisters -> "اس بابرکت گھڑی میں درود شریف، ذکر اور دعا میں مشغول رہیں۔"
                    isFemale -> "مسجد میں جمعہ کے بعد گھر میں ظہر ادا کر کے ۷ بار فاتحہ اور معوذتین پڑھیں۔"
                    else -> "توجہ سے خطبہ سنیں، نمازِ جمعہ ادا کریں اور سلام کے بعد ۷ بار فاتحہ و معوذتین پڑھیں"
                },
                subtitleEn = when {
                    pauseSisters -> "Spend this blessed Jummah hour in abundant Durood, Zikr & Dua."
                    isFemale -> "Pray Zuhr at home after local Jummah finishes & recite 7× Fatihah and Quls."
                    else -> "Listen attentively to Khutbah, pray Jummah & recite 7× Fatihah/Ikhlas/Falaq/Nas after salam"
                },
                badgeBn = "ধাপ ৩/৪",
                badgeUr = "مرحلہ ۳/৪",
                badgeEn = "Phase 3/4",
                showSurahKahfPrimary = !pauseSisters,
                remainingMinutes = rem,
                checklist = buildList {
                    when {
                        pauseSisters -> {
                            add(
                                JummahChecklistEntry(
                                    "juma_durood",
                                    "কমপক্ষে ১০০/৩০০ বার দরূদ শরীফ",
                                    "کم از کم ۱۰۰/۳۰۰ بار درود شریف",
                                    "100/300× Durood Sharif"
                                )
                            )
                            add(
                                JummahChecklistEntry(
                                    "juma_dua",
                                    "রহমত ও মাগফিরাতের বিশেষ দোয়া",
                                    "رحمت و مغفرت کی دعا",
                                    "Sincere Dua for mercy"
                                )
                            )
                        }
                        isFemale -> {
                            add(
                                JummahChecklistEntry(
                                    "juma_zuhr_home",
                                    "পুরুষদের জুমআর জামাত শেষে ঘরে যোহর আদায়",
                                    "مسجد میں جمعہ کے بعد گھر میں ظہر",
                                    "Pray Zuhr at home after Jummah"
                                )
                            )
                            add(
                                JummahChecklistEntry(
                                    "juma_7x_surah",
                                    "সালামের পর ৭× ফাতিহা, ইখলাস, ফালাক, নাস",
                                    "سلام کے بعد ۷× فاتحہ، اخلاص، فلق، ناس",
                                    "7× Fatihah, Ikhlas, Falaq & Nas post-salam"
                                )
                            )
                            add(
                                JummahChecklistEntry(
                                    "juma_kahf",
                                    "সূরা কাহফ বাকি থাকলে এখনই পড়ুন",
                                    "سورۃ الکہف باقی ہو تو پڑھیں",
                                    "Read Surah Kahf if unread"
                                )
                            )
                        }
                        else -> {
                            add(
                                JummahChecklistEntry(
                                    "juma_khutbah",
                                    "নীরব ও মনোযোগী হয়ে খুতবা ও জুমআ আদায়",
                                    "خاموشی سے خطبہ سننا اور نمازِ جمعہ",
                                    "Attentive Khutbah & Jummah Salah"
                                )
                            )
                            add(
                                JummahChecklistEntry(
                                    "juma_7x_surah",
                                    "সালামের পর ৭× ফাতিহা, ইখলাস, ফালাক, নাস",
                                    "سلام کے بعد ۷× فاتحہ، اخلاص، فلق، ناس",
                                    "7× Fatihah, Ikhlas, Falaq & Nas post-salam"
                                )
                            )
                            add(
                                JummahChecklistEntry(
                                    "juma_kahf",
                                    "সূরা কাহফ বাকি থাকলে এখনই পড়ুন",
                                    "سورۃ الکہف باقی ہو تو پڑھیں",
                                    "Read Surah Kahf if unread"
                                )
                            )
                        }
                    }
                },
                fazilatHighlights = listOf(sevenFatihaFazilatEntry, kahfFazilatEntry, durood80UmmiEntry)
            )
            JummahPhase.SAAT_UL_IJABAH -> JummahPhaseUi(
                phase = phase,
                titleBn = "সাআতুল ইজাবাহ • দোয়া ও ৮০× দরূদে উম্মী",
                titleUr = "ساعتِ اجابت • دعا اور ۸۰× درودِ امی",
                titleEn = "Sa'at-ul-Ijabah • Dua & 80× Durood-e-Ummi",
                subtitleBn = if (pauseSisters) {
                    "আসর থেকে মাগরিবের আগে দোয়া কবুলের বিশেষ সময় — দরূদে উম্মী (৮০×) ও মুনাজাতে মশগুল থাকুন"
                } else {
                    "আসর থেকে মাগরিবের আগে দোয়া কবুলের বিশেষ সময় — আসরের পর ৮০× দরূদে উম্মী ও খাস মুনাজাত করুন"
                },
                subtitleUr = "عصر سے مغرب تک قبولیتِ دعا کا خاص وقت — ۸۰× درودِ امی اور مناجات میں مشغول رہیں",
                subtitleEn = "Special window from Asr to Maghrib — recite 80× Durood-e-Ummi & heartfelt Dua",
                badgeBn = "ধাপ ৪/৪",
                badgeUr = "مرحلہ ۴/۴",
                badgeEn = "Phase 4/4",
                showSurahKahfPrimary = !pauseSisters,
                remainingMinutes = rem,
                checklist = buildList {
                    add(
                        JummahChecklistEntry(
                            "juma_80x_ummi",
                            "আসরের পর ৮০ বার দরূদে উম্মী পাঠ",
                            "عصر کے بعد ۸۰ بار درودِ امی",
                            "80× Durood-e-Ummi after Asr"
                        )
                    )
                    add(
                        JummahChecklistEntry(
                            "juma_dua",
                            "মাগরিবের আগে বিশেষ দোয়া ও মুনাজাত",
                            "مغرب سے پہلے خصوصی دعا و مناجات",
                            "Special Dua before Maghrib"
                        )
                    )
                    add(
                        JummahChecklistEntry(
                            "juma_durood",
                            "বেশি বেশি দুরূদ ও সালাম পাঠ",
                            "کثرت سے درود و سلام",
                            "Abundant Durood & Salam"
                        )
                    )
                    if (!pauseSisters) {
                        add(
                            JummahChecklistEntry(
                                "juma_kahf",
                                "সূরা কাহফ বাকি থাকলে মাগরিবের আগে সম্পন্ন করুন",
                                "سورۃ الکہف باقی ہو تو مغرب سے پہلے مکمل کریں",
                                "Finish Surah Kahf before Maghrib"
                            )
                        )
                    }
                },
                fazilatHighlights = listOf(durood80UmmiEntry, saatulIjabahEntry, durood1000Entry)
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

    enum class AmalTimeExpiry {
        ACTIVE,
        EXPIRED_WAZIFA,
        AUTO_SKIP_TAHAJJUD
    }

    /**
     * Classifies whether a time-sensitive amal should be shown as active, expired (soft red badge),
     * or auto-skipped (e.g., Tahajjud once Fajr has started).
     */
    fun classifyAmalTimeStatus(
        amalId: String,
        titleText: String,
        profileId: String,
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes
    ): AmalTimeExpiry {
        val m = nowMinutes.coerceIn(0, 1439)
        val combined = "$amalId $titleText".lowercase()
        val isTahajjud = combined.contains("tahajjud") || combined.contains("তাহাজ্জুদ") || combined.contains("تہجد")
        if (isTahajjud && m in prayerTimes.fajrMinutes until prayerTimes.ishaMinutes) {
            return AmalTimeExpiry.AUTO_SKIP_TAHAJJUD
        }
        val isPreSunriseOnly = profileId.equals("fajr", ignoreCase = true) && (
            combined.contains("pre_sunrise") ||
                combined.contains("before_sunrise") ||
                combined.contains("সূর্যোদয়ের আগে") ||
                combined.contains("সূর্যোদয়ের আগে") ||
                combined.contains("সুবহে সাদিক") ||
                combined.contains("طلوع آفتاب سے پہلے")
            )
        if (isPreSunriseOnly && m >= prayerTimes.sunriseMinutes && m < prayerTimes.maghribMinutes) {
            return AmalTimeExpiry.EXPIRED_WAZIFA
        }
        return AmalTimeExpiry.ACTIVE
    }

    /**
     * Detects sunnah fasting reminders respecting the Islamic day starting at Maghrib:
     * Shown ONLY from Maghrib until Fajr (Subh-e-Sadiq) — disappears once Fajr begins.
     * - Mon / Thu sunnah fast (Sunday/Wednesday Maghrib -> Monday/Thursday Fajr)
     * - Ayyam-e-Beed (13, 14, 15 Hijri) fasting (12/13/14 Maghrib -> 13/14/15 Fajr)
     */
    fun detectFastingReminder(
        dayOfWeek: Int,
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes,
        hijriDay: Int
    ): FastingReminder? {
        val m = nowMinutes.coerceIn(0, 1439)
        val afterMaghrib = m >= prayerTimes.maghribMinutes
        val beforeFajr = m < prayerTimes.fajrMinutes
        if (!afterMaghrib && !beforeFajr) {
            // Fasting prep reminders hide after Subh-e-Sadiq (Fajr) until next Maghrib
            return null
        }

        val effectiveHijriDay = if (afterMaghrib) hijriDay + 1 else hijriDay

        if (effectiveHijriDay in 13..15) {
            return if (afterMaghrib) {
                FastingReminder(
                    id = "ayyam_beed_eve",
                    labelBn = "আগামীকাল আইয়ামে বীজের (${formatDigits(effectiveHijriDay, AppLanguage.BANGLA)}) নফল রোযার নিয়ত (সুবহে সাদিক পর্যন্ত)",
                    labelUr = "کل ایامِ بیض (${formatDigits(effectiveHijriDay, AppLanguage.URDU)}) کے نفل روزے کی نیت (صبح صادق تک)",
                    labelEn = "Prepare for Ayyam-e-Beed (Day $effectiveHijriDay) Sunnah fast before Fajr"
                )
            } else {
                FastingReminder(
                    id = "ayyam_beed_sahri",
                    labelBn = "সাহরীর শেষ সময় পর্যন্ত আইয়ামে বীজের (${formatDigits(effectiveHijriDay, AppLanguage.BANGLA)}) রোযার নিয়ত করুন",
                    labelUr = "سحری ختم ہونے سے پہلے ایامِ بیض (${formatDigits(effectiveHijriDay, AppLanguage.URDU)}) کے روزے کی نیت کریں",
                    labelEn = "Intention window for Ayyam-e-Beed (Day $effectiveHijriDay) fast until Fajr"
                )
            }
        }

        val isMonEve = dayOfWeek == Calendar.SUNDAY && afterMaghrib
        val isMonPreFajr = dayOfWeek == Calendar.MONDAY && beforeFajr
        val isThuEve = dayOfWeek == Calendar.WEDNESDAY && afterMaghrib
        val isThuPreFajr = dayOfWeek == Calendar.THURSDAY && beforeFajr

        return when {
            isMonEve -> FastingReminder(
                "sunnah_fast_mon_eve",
                "আগামীকাল সোমবারের সুন্নাত রোযার প্রস্তুতি ও সাহরীর নিয়ত",
                "کل پیر کے سنت روزے کی تیاری اور سحری کی نیت",
                "Prepare for Monday's Sunnah fast (until Fajr)"
            )
            isThuEve -> FastingReminder(
                "sunnah_fast_thu_eve",
                "আগামীকাল বৃহস্পতিবারের সুন্নাত রোযার প্রস্তুতি ও সাহরীর নিয়ত",
                "کل جمعرات کے سنت روزے کی تیاری اور سحری کی نیت",
                "Prepare for Thursday's Sunnah fast (until Fajr)"
            )
            isMonPreFajr -> FastingReminder(
                "sunnah_fast_mon_sahri",
                "আজ সোমবারের সুন্নাত রোযা — সুবহে সাদিকের আগে সাহরী ও নিয়ত করুন",
                "آج پیر کا سنت روزہ — صبح صادق سے پہلے سحری و نیت کریں",
                "Monday Sunnah fast — finish Suhoor & niyyah before Fajr"
            )
            isThuPreFajr -> FastingReminder(
                "sunnah_fast_thu_sahri",
                "আজ বৃহস্পতিবারের সুন্নাত রোযা — সুবহে সাদিকের আগে সাহরী ও নিয়ত করুন",
                "آج جمعرات کا سنت روزہ — صبح صادق سے پہلے سحری و نیت کریں",
                "Thursday Sunnah fast — finish Suhoor & niyyah before Fajr"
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
        specialDayHeadline: String? = null,
        isFemale: Boolean = false,
        isExcusedPause: Boolean = false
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

        if (activeMakruh != null && !isExcusedPause) {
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
                detailBn = "মাগরিবের ${formatDigits(rem, AppLanguage.BANGLA)} মি. বাকি — ৮০× দরূদে উম্মী ও বিশেষ দোয়া পড়ুন",
                detailUr = "مغرب میں ${formatDigits(rem, AppLanguage.URDU)} منٹ باقی — ۸۰× درودِ امی اور دعا میں مشغول رہیں",
                detailEn = "$rem min until Maghrib — recite 80× Durood-e-Ummi & Dua",
                remainingMinutes = rem,
                jummahPhase = jummahPhase
            )
        }

        if (jummahPhase != JummahPhase.NONE) {
            val ui = buildJummahPhaseUi(
                phase = jummahPhase,
                nowMinutes = nowMinutes,
                prayerTimes = prayerTimes,
                dayOfWeek = dayOfWeek,
                isFemale = isFemale,
                isExcusedPause = isExcusedPause
            )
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

        val nafl = if (isExcusedPause) NaflWindow.NONE else resolveActiveNaflWindow(nowMinutes, prayerTimes, activeMakruh = null)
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

        val fasting = if (isExcusedPause) null else detectFastingReminder(dayOfWeek, nowMinutes, prayerTimes, hijriDay)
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
