package com.example.util

import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.RuhaniIlajCatalog
import com.example.data.model.RuhaniIlajItem
import com.example.i18n.formatDigits
import java.util.Calendar

data class HijriDateAmalPlan(
    val hijriDate: HijriDate,
    val isTomorrow: Boolean,
    val formattedDate: String,
    val headline: String,
    val summary: String,
    val recommendedItems: List<RuhaniIlajItem>,
    val suggestedWaqtId: String,
    val sourceBooksLabel: String,
    val isSpecialOccasion: Boolean = false
) {
    val stamp: String
        get() = "${hijriDate.year}-${hijriDate.month}-${hijriDate.day}"

    fun notificationBody(lang: AppLanguage): String {
        val topTitles = recommendedItems.take(3).mapIndexed { idx, item ->
            "${formatDigits(idx + 1, lang)}. ${item.title}"
        }
        return buildString {
            append(summary)
            if (topTitles.isNotEmpty()) {
                append("\n")
                append(topTitles.joinToString("\n"))
            }
            if (sourceBooksLabel.isNotBlank()) {
                append("\n")
                append(
                    when (lang) {
                        AppLanguage.BANGLA -> "সূত্র: $sourceBooksLabel"
                        AppLanguage.URDU -> "ماخذ: $sourceBooksLabel"
                        AppLanguage.ENGLISH -> "Source: $sourceBooksLabel"
                    }
                )
            }
        }
    }
}

object HijriDateAmalEngine {

    private data class MonthFocus(
        val collectionPrefixes: List<String>,
        val keywords: List<String>,
        val specialDaysHeadlineBn: Map<Int, String>,
        val defaultMonthNoteBn: String,
        val defaultMonthNoteUr: String,
        val defaultMonthNoteEn: String,
        val defaultWaqtId: String
    )

    private val monthFocusMap: Map<Int, MonthFocus> = mapOf(
        1 to MonthFocus(
            collectionPrefixes = listOf("muharram_", "islami_mahino_fazail"),
            keywords = listOf("মুহাররম", "মহরম", "আশুরা", "হুসাইন", "কারবালা", "তাওবা", "আশুরা"),
            specialDaysHeadlineBn = mapOf(
                1 to "পবিত্র মুহাররম ও হিজরি নববর্ষের ১ম দিন: তাওবা, নফল নামায ও কল্যাণের দোয়ার আমল",
                9 to "৯ই মুহাররম (তাসুআ): সুন্নাত রোযা ও ইবাদতের বিশেষ দিন",
                10 to "১০ই মুহাররম (পবিত্র আশুরা): আশুরার রোযা, পরিবারের প্রশস্ত রিযিক, দোয়া ও দরূদের আমল"
            ),
            defaultMonthNoteBn = "মুহাররম হলো আল্লাহর সম্মানিত মাস। বেশি করে তাওবা-ইস্তিগফার, নফল রোযা, দরূদ শরীফ ও দান-সদকার আমল করুন।",
            defaultMonthNoteUr = "محرم الحرام حرمت والا مہینہ ہے، توبہ، استغفار، نفلی روزے اور درود شریف کی کثرت کریں۔",
            defaultMonthNoteEn = "Sacred month of Muharram: focus on repentance, voluntary fasting, charity, and Durood.",
            defaultWaqtId = "fajr"
        ),
        2 to MonthFocus(
            collectionPrefixes = listOf("safar_", "islami_mahino_fazail"),
            keywords = listOf("সফর", "আ'লা হযরত", "হযরত", "বিপদ", "বালা", "সালাম", "ঈমান"),
            specialDaysHeadlineBn = mapOf(
                25 to "২৫শে সফর (ওরসে আ'লা হযরত রহ.): ঈসালে সওয়াব, কুরআন খতম ও ফাতিহা",
                28 to "সফরের শেষ বুধবার: শুকরিয়া, দরূদ ও নিরাপত্তার দোয়ার আমল"
            ),
            defaultMonthNoteBn = "সফর মাসে কুসংস্কার বর্জন করে কুরআন তিলাওয়াত, বালা-মুসিবত থেকে হেফাজতের দোয়া ও দরূদে পাক পাঠ করুন।",
            defaultMonthNoteUr = "ماہِ صفر میں توہمات سے بچیں اور قرآن کی تلاوت، دعا اور درودِ پاک پڑھیں۔",
            defaultMonthNoteEn = "Month of Safar: reject superstitions and engage in Quran recitation, protection duas, and Durood.",
            defaultWaqtId = "maghrib"
        ),
        3 to MonthFocus(
            collectionPrefixes = listOf("rabiul_awwal_", "rabi_awwal_", "islami_mahino_fazail"),
            keywords = listOf("রবিউল আউয়াল", "রবিউল আউয়াল", "মিলাদ", "দরূদ", "সালাম", "সীরাত", "মুস্তাফা"),
            specialDaysHeadlineBn = mapOf(
                12 to "১২ই রবিউল আউয়াল (ঈদে মিলাদুন্নবী صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ): বেশি বেশি দরূদ ও সালাম, সীরাত পাঠ ও সদকা"
            ),
            defaultMonthNoteBn = "পবিত্র রবিউল আউয়াল মাসে প্রিয় নবী صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ-এর শানে বেশি বেশি দরূদ ও সালাম, সীরাত পাঠ এবং নফল ইবাদত করুন।",
            defaultMonthNoteUr = "ربیع الاول میں حضور صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ پر کثرت سے درود و سلام بھیجیں اور سیرت کا مطالعہ کریں۔",
            defaultMonthNoteEn = "Blessed Rabi al-Awwal: recite abundant Durood & Salam and read the Prophetic Seerah.",
            defaultWaqtId = "anytime"
        ),
        4 to MonthFocus(
            collectionPrefixes = listOf("rabiul_akhir_", "rabi_akhir_", "islami_mahino_fazail"),
            keywords = listOf("রবিউস সানি", "গাউসুল আযম", "বড়পীর", "জিলানী", "গিয়ারভী", "যিকির"),
            specialDaysHeadlineBn = mapOf(
                11 to "১১ই রবিউস সানি (ফাতেহা-ই-ইয়াযদাহম): বড়পীর আব্দুল কাদির জিলানী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ-এর ঈসালে সওয়াব ও দরূদ"
            ),
            defaultMonthNoteBn = "রবিউস সানি মাসে আওলিয়ায়ে কিরামের পথ অনুসরণ, দরূদ শরীফ ও সালাতুল হাজতের আমল করুন।",
            defaultMonthNoteUr = "ربیع الثانی میں اولیاء اللہ کی تعلیمات، درود شریف اور ذکرِ الٰہی کا اہتمام کریں۔",
            defaultMonthNoteEn = "Rabi al-Thani: maintain daily Dhikr, Durood, and pious remembrance.",
            defaultWaqtId = "isha"
        ),
        5 to MonthFocus(
            collectionPrefixes = listOf("jamadi_awwal_", "jamadi_ula_", "islami_mahino_fazail"),
            keywords = listOf("জমাদিউল আউয়াল", "জমাদিউল আউয়াল", "জুমাদা", "নিরবতা", "তাওয়াক্কুল", "সবর"),
            specialDaysHeadlineBn = emptyMap(),
            defaultMonthNoteBn = "জমাদিউল আউয়াল মাসে জবান ও অন্তরের পবিত্রতা, খামোশী ও যিকিরুল্লাহর আমল বাড়িয়ে দিন।",
            defaultMonthNoteUr = "جمادی الاول میں زبان کی حفاظت، خاموشی اور ذکرِ الٰہی کا خاص اہتمام کریں۔",
            defaultMonthNoteEn = "Jumada al-Ula: guard the tongue, cultivate patience, and increase Dhikr.",
            defaultWaqtId = "asr"
        ),
        6 to MonthFocus(
            collectionPrefixes = listOf("jamadi_ukhra_", "jamadi_awwal_", "islami_mahino_fazail"),
            keywords = listOf("জমাদিউস সানি", "জুমাদা", "ফাতিমা", "আবু বকর", "সিদ্দীক", "দোয়া"),
            specialDaysHeadlineBn = emptyMap(),
            defaultMonthNoteBn = "জমাদিউস সানি মাসে নফল নামায, ইস্তিগফার ও ইসলামী মহীয়সী ব্যক্তিত্বদের জীবনী অনুসরণ করুন।",
            defaultMonthNoteUr = "جمادی الثانی میں نوافل، استغفار اور اکابرین کی سیرت پر عمل کریں۔",
            defaultMonthNoteEn = "Jumada al-Thani: stay steady on Nawafil, Istighfar, and good deeds.",
            defaultWaqtId = "zuhr"
        ),
        7 to MonthFocus(
            collectionPrefixes = listOf("rajab_", "faislon_wali_raat", "islami_mahino_fazail"),
            keywords = listOf("রজব", "মেরাজ", "শবে মিরাজ", "ইস্তিগফার", "খাজা", "গরীব"),
            specialDaysHeadlineBn = mapOf(
                6 to "৬ই রজব (খাজা গরীব নওয়ায রহ. উরস ও ফাতিহা): ঈসালে সওয়াব, দরূদ ও নফল ইবাদত",
                27 to "২৭শে রজব (পবিত্র শবে মিরাজ): রাত্রিজাগরণ, নফল নামায, দরূদ ও ২৭শে রজবের রোযা"
            ),
            defaultMonthNoteBn = "পবিত্র রজব মাসে বেশি বেশি তাসবীহ-ইস্তিগফার, নফল রোযা ও اللَّهُمَّ بَارِكْ لَنَا فِي رَجَبَ وَشَعْبَانَ وَبَلِّغْنَا رَمَضَانَ দোয়া পাঠ করুন।",
            defaultMonthNoteUr = "ماہِ رجب میں کثرت سے استغفار، نفلی روزے اور رجب و شعبان میں برکت کی دعا پڑھیں۔",
            defaultMonthNoteEn = "Sacred month of Rajab: recite Istighfar abundantly and ask Allah for blessings in Rajab & Sha'ban.",
            defaultWaqtId = "isha"
        ),
        8 to MonthFocus(
            collectionPrefixes = listOf("shaban_", "faislon_wali_raat", "islami_mahino_fazail"),
            keywords = listOf("শাবান", "শবে বরাত", "বরাত", "ক্ষমা", "মাগফিরাত", "নফল"),
            specialDaysHeadlineBn = mapOf(
                15 to "১৫ই শাবান (পবিত্র শবে বরাত): মাগফিরাত, সালাতুত তাসবীহ, কবর জিয়ারত ও ১৫ই শাবানের রোযা"
            ),
            defaultMonthNoteBn = "শাবান প্রিয় নবী صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ-এর মাস। শবে বরাতের ফজিলত, বেশি বেশি দরূদ শরীফ ও নফল রোযার প্রস্তুতি নিন।",
            defaultMonthNoteUr = "شعبان المعظم نبی کریم صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ کا مہینہ ہے، درود شریف، استغفار اور نفلی روزوں کا اہتمام کریں۔",
            defaultMonthNoteEn = "Month of Sha'ban: prepare for Ramadan with Istighfar, Durood, and optional fasts.",
            defaultWaqtId = "isha"
        ),
        9 to MonthFocus(
            collectionPrefixes = listOf("ramadan_", "faislon_wali_raat", "islami_mahino_fazail", "panj_surah"),
            keywords = listOf("রমযান", "রমজান", "রোযা", "কদর", "শবে কদর", "ইতিকাফ", "তাহাজ্জুদ", "তারাবীহ"),
            specialDaysHeadlineBn = mapOf(
                1 to "১লা রমযান: পবিত্র মাহে রমযানের সূচনা, তারাবীহ ও সাহরি-ইফতারের আমল",
                17 to "১৭ই রমযান (ইয়াওমে বদর ও ওফায়ে সিদ্দিকা رَضِيَ اللّٰهُ تَعَالَى عَنْهَا): ঈসালে সওয়াব, তিলাওয়াত ও দোয়া",
                21 to "রমযানের শেষ দশকের বিজোড় রাত: শবে কদরের তলব ও বিশেষ দোয়া",
                23 to "২৩শে রমযান: শবে কদরের বিশেষ ইবাদত ও তাওবা",
                25 to "২৫শে রমযান: শবে কদরের তলব ও কুরআন খতম",
                27 to "২৭শে রমযান (সম্ভাব্য শবে কদর): রাতভর ইবাদত, কুরআন তিলাওয়াত ও ক্ষমার দোয়া",
                29 to "২৯শে রমযান: শবে কদর ও রমযানের বিদায়ী তাওবা"
            ),
            defaultMonthNoteBn = "মাহে রমযানে কুরআন তিলাওয়াত, তারাবীহ, সাহরি-ইফতারের দোয়া ও দান-সদকা বহুগুণ বাড়িয়ে দিন।",
            defaultMonthNoteUr = "ماہِ رمضان میں تلاوتِ قرآن، تراویح، دعا اور صدقہ و خیرات کا خاص اہتمام کریں۔",
            defaultMonthNoteEn = "Blessed Ramadan: immerse in Quran, Taraweeh, Tahajjud, and generous charity.",
            defaultWaqtId = "fajr"
        ),
        10 to MonthFocus(
            collectionPrefixes = listOf("shawwal_", "islami_mahino_fazail"),
            keywords = listOf("শাওয়াল", "শাওয়াল", "ঈদ", "ছয় রোযা", "রোযা"),
            specialDaysHeadlineBn = mapOf(
                1 to "১লা শাওয়াল (ঈদুল ফিতর): তাকবীরে তাশরীক, সদকাতুল ফিতর ও শুকরিয়ার আমল"
            ),
            defaultMonthNoteBn = "শাওয়াল মাসে সুন্নাত অনুযায়ী ৬টি নফল রোযা ও রমযানের নেক আমলগুলোর ধারাবাহিকতা বজায় রাখুন।",
            defaultMonthNoteUr = "شوال المکرم میں شوال کے 6 نفلی روزے اور نیکیوں پر استقامت اختیار کریں۔",
            defaultMonthNoteEn = "Shawwal: observe the 6 recommended fasts of Shawwal and stay consistent in good deeds.",
            defaultWaqtId = "fajr"
        ),
        11 to MonthFocus(
            collectionPrefixes = listOf("zilqad_", "islami_mahino_fazail"),
            keywords = listOf("জিলকদ", "হজ", "সফর", "তাওবা"),
            specialDaysHeadlineBn = emptyMap(),
            defaultMonthNoteBn = "জিলকদ সম্মানিত হারাম মাসসমূহের একটি। গুনাহ থেকে বেঁচে থেকে তাওবা ও যিকিরে মন দিন।",
            defaultMonthNoteUr = "ذوالقعدہ حرمت والا مہینہ ہے، گناہوں سے بچیں اور توبہ و ذکر میں مشغول رہیں۔",
            defaultMonthNoteEn = "Sacred month of Dhul Qi'dah: guard against sins and keep heart busy in Dhikr.",
            defaultWaqtId = "zuhr"
        ),
        12 to MonthFocus(
            collectionPrefixes = listOf("zilhajj_", "faislon_wali_raat", "islami_mahino_fazail"),
            keywords = listOf("জিলহজ", "আরাফা", "কুরবানি", "কোরবানি", "তাকবীর", "হজ"),
            specialDaysHeadlineBn = mapOf(
                1 to "১লা জিলহজ: ফযীলতপূর্ণ দশকের সূচনা, তাকবীর ও নফল রোযার আমল",
                8 to "৮ই জিলহজ (ইয়াওমে তারবিয়াহ): তাকবীর, রোযা ও জিকির",
                9 to "৯ই জিলহজ (ইয়াওমে আরাফা): আরাফার নফল রোযা, তাকবীরে তাশরীক ও কাবুলিয়াতের দোয়া",
                10 to "১০ই জিলহজ (ঈদুল আযহা): তাকবীর, কুরবানী ও শুকরিয়ার আমল"
            ),
            defaultMonthNoteBn = "জিলহজের প্রথম ১০ দিন বছরের শ্রেষ্ঠ দিন। বেশি করে তাহলীল, তাকবীর, তাহমীদ ও নফল রোযার আমল করুন।",
            defaultMonthNoteUr = "ذوالحجہ کا عشرہ افضل ترین ایام ہیں، تکبیر، تہلیل، تحمید اور روزوں کا اہتمام کریں۔",
            defaultMonthNoteEn = "Dhul Hijjah: engage in Takbir, Tahmid, Tahlil, and recommended fasts during the first 10 days.",
            defaultWaqtId = "fajr"
        )
    )

    data class HijriMonthGuide(
        val month: Int,
        val titleBn: String,
        val titleUr: String,
        val titleEn: String,
        val noteBn: String,
        val noteUr: String,
        val noteEn: String,
        val collectionPrefixes: List<String>,
        val specialDaysBn: Map<Int, String>,
        val defaultWaqtId: String
    )

    fun queryHintsForMonth(month: Int): Pair<List<String>, List<String>> {
        val focus = monthFocusMap[month] ?: monthFocusMap.getValue(1)
        return focus.collectionPrefixes to focus.keywords
    }

    fun guideForMonth(month: Int): HijriMonthGuide {
        val focus = monthFocusMap[month] ?: monthFocusMap.getValue(1)
        val dummyDate = HijriDate(year = 1447, month = month.coerceIn(1, 12), day = 1)
        return HijriMonthGuide(
            month = month.coerceIn(1, 12),
            titleBn = dummyDate.monthName(AppLanguage.BANGLA),
            titleUr = dummyDate.monthName(AppLanguage.URDU),
            titleEn = dummyDate.monthName(AppLanguage.ENGLISH),
            noteBn = focus.defaultMonthNoteBn,
            noteUr = focus.defaultMonthNoteUr,
            noteEn = focus.defaultMonthNoteEn,
            collectionPrefixes = focus.collectionPrefixes,
            specialDaysBn = focus.specialDaysHeadlineBn,
            defaultWaqtId = focus.defaultWaqtId
        )
    }

    fun forTodayAndTomorrow(
        settings: AppSettings,
        catalog: RuhaniIlajCatalog,
        language: AppLanguage = settings.language,
        nowCalendar: Calendar = Calendar.getInstance(),
        candidateItems: List<RuhaniIlajItem> = catalog.items
    ): Pair<HijriDateAmalPlan, HijriDateAmalPlan> {
        val todayCal = nowCalendar.clone() as Calendar
        val tomorrowCal = (nowCalendar.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }
        val todayPlan = buildPlanForCalendar(settings, catalog, language, todayCal, isTomorrow = false, candidateItems = candidateItems)
        val tomorrowPlan = buildPlanForCalendar(settings, catalog, language, tomorrowCal, isTomorrow = true, candidateItems = candidateItems)
        return todayPlan to tomorrowPlan
    }

    fun buildPlanForCalendar(
        settings: AppSettings,
        catalog: RuhaniIlajCatalog,
        language: AppLanguage,
        calendar: Calendar,
        isTomorrow: Boolean,
        candidateItems: List<RuhaniIlajItem> = catalog.items
    ): HijriDateAmalPlan {
        val hijri = HijriDateHelper.fromSettings(settings, calendar)
        return buildPlanForHijriDate(hijri, catalog, language, calendar, isTomorrow, candidateItems)
    }

    fun buildPlanForHijriDate(
        hijri: HijriDate,
        catalog: RuhaniIlajCatalog,
        language: AppLanguage,
        calendar: Calendar = Calendar.getInstance(),
        isTomorrow: Boolean = false,
        candidateItems: List<RuhaniIlajItem> = catalog.items
    ): HijriDateAmalPlan {
        val focus = monthFocusMap[hijri.month] ?: monthFocusMap.getValue(1)
        val formattedDate = hijri.formatted(language)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val isAyyamBeed = hijri.day in 13..15
        val isFriday = dayOfWeek == Calendar.FRIDAY
        val isMonOrThu = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
        val isSpecialOccasion = focus.specialDaysHeadlineBn.containsKey(hijri.day) || (hijri.day == 13)

        val headline = buildString {
            val prefix = when (language) {
                AppLanguage.BANGLA -> if (isTomorrow) "আগামীকাল ($formattedDate)" else "আজ ($formattedDate)"
                AppLanguage.URDU -> if (isTomorrow) "کل ($formattedDate)" else "آج ($formattedDate)"
                AppLanguage.ENGLISH -> if (isTomorrow) "Tomorrow ($formattedDate)" else "Today ($formattedDate)"
            }
            append(prefix)
            val special = focus.specialDaysHeadlineBn[hijri.day]
            when {
                special != null && language == AppLanguage.BANGLA -> append(": ").append(special)
                isAyyamBeed && language == AppLanguage.BANGLA -> append(": আইয়ামে বীয, সুন্নাত রোযা ও দোয়ার দিন")
                isFriday && language == AppLanguage.BANGLA -> append(": পবিত্র জুমআবার, দরূদ ও সূরা কাহাফ")
                isMonOrThu && language == AppLanguage.BANGLA -> append(": সুন্নাত আমল ও নফল রোযার বরকতময় দিন")
            }
        }

        val summary = buildString {
            append(
                when (language) {
                    AppLanguage.BANGLA -> focus.defaultMonthNoteBn
                    AppLanguage.URDU -> focus.defaultMonthNoteUr
                    AppLanguage.ENGLISH -> focus.defaultMonthNoteEn
                }
            )
            if (isAyyamBeed) {
                append(
                    when (language) {
                        AppLanguage.BANGLA -> " চাঁদের ${formatDigits(hijri.day, language)} তারিখ হওয়ায় আইয়ামে বীযের সুন্নাত রোযার আমলও রয়েছে।"
                        AppLanguage.URDU -> " چاند کی ${hijri.day} تاریخ ایامِ بیض کے نفلی روزے کا دن ہے۔"
                        AppLanguage.ENGLISH -> " Day ${hijri.day} is also part of Ayyam al-Beed recommended fasting."
                    }
                )
            } else if (isFriday) {
                append(
                    when (language) {
                        AppLanguage.BANGLA -> " আজ জুমআর দিন: সূরা কাহাফ তিলাওয়াত ও বেশি করে দরূদ শরীফ পাঠ করুন।"
                        AppLanguage.URDU -> " جمعہ کے دن سورۂ کہف اور درودِ پاک کی کثرت کریں۔"
                        AppLanguage.ENGLISH -> " On Jummah, recite Surah Al-Kahf and abundant Durood."
                    }
                )
            }
        }

        val matchedItems = pickBookAmals(
            candidateItems = if (candidateItems.isNotEmpty()) candidateItems else catalog.items,
            hijri = hijri,
            focus = focus,
            isFriday = isFriday,
            isAyyamBeed = isAyyamBeed
        )

        val colTitleMap = catalog.collections.associate { it.id to it.title }
        val distinctSources = matchedItems
            .mapNotNull { item ->
                val src = item.source.trim().ifBlank { colTitleMap[item.collectionId].orEmpty() }
                src.takeIf { it.isNotBlank() }
            }
            .distinct()
            .take(2)
            .joinToString(", ")

        val waqt = focus.defaultWaqtId

        return HijriDateAmalPlan(
            hijriDate = hijri,
            isTomorrow = isTomorrow,
            formattedDate = formattedDate,
            headline = headline,
            summary = summary,
            recommendedItems = matchedItems,
            suggestedWaqtId = waqt,
            sourceBooksLabel = distinctSources,
            isSpecialOccasion = isSpecialOccasion
        )
    }

    private fun pickBookAmals(
        candidateItems: List<RuhaniIlajItem>,
        hijri: HijriDate,
        focus: MonthFocus,
        isFriday: Boolean,
        isAyyamBeed: Boolean
    ): List<RuhaniIlajItem> {
        if (candidateItems.isEmpty()) return emptyList()

        val monthNameBn = hijri.monthName(AppLanguage.BANGLA)
        val dayStrBn = formatDigits(hijri.day, AppLanguage.BANGLA)
        val dayStrAscii = hijri.day.toString()

        val scored = candidateItems.mapNotNull { item ->
            var score = 0
            val cid = item.collectionId.lowercase()

            // Direct monthly book prefix boost
            if (focus.collectionPrefixes.any { cid.startsWith(it) || cid == it }) {
                score += 65
            }
            if (cid == "islami_mahino_fazail") score += 48
            if (cid == "faislon_wali_raat" && hijri.month in setOf(7, 8, 9, 12)) score += 52

            // Keyword matches across title/body/keywords
            val combined = "${item.title} ${item.body.take(400)} ${item.keywords.joinToString(" ")}"
            if (combined.contains(monthNameBn, ignoreCase = true)) score += 40
            focus.keywords.forEach { kw ->
                if (item.title.contains(kw, ignoreCase = true)) score += 28
                else if (combined.contains(kw, ignoreCase = true)) score += 12
            }

            // Specific lunar day mention boost (e.g. "১০ মুহাররম" or "১৫ শাবান")
            if ((combined.contains(dayStrBn) || combined.contains(dayStrAscii)) &&
                combined.contains(monthNameBn, ignoreCase = true)
            ) {
                score += 45
            }

            if (isFriday && (combined.contains("জুমআ") || combined.contains("কাহাফ") || combined.contains("দরূদ"))) {
                score += 32
            }
            if (isAyyamBeed && (combined.contains("আইয়ামে বীয") || combined.contains("রোযা") || combined.contains("নফল"))) {
                score += 24
            }

            // Prefer actionable items that actually have arabic dua or wazifa guidance rather than plain narrative text
            if (score > 0) {
                if (item.arabic.isNotBlank()) score += 18
                if (item.countTarget > 1) score += 10
                if (item.title.length in 6..90 && !item.title.contains("ফরিয়াদ") && !item.title.contains("জেপে্ড")) {
                    score += 8
                }
                item to score
            } else {
                null
            }
        }

        val picked = mutableListOf<RuhaniIlajItem>()
        val usedCollections = mutableSetOf<String>()
        val sorted = scored.sortedByDescending { it.second }

        // First pass: ensure variety across collections
        for ((item, _) in sorted) {
            if (picked.size >= 5) break
            if (usedCollections.add(item.collectionId) || picked.size < 2) {
                picked.add(item)
            }
        }
        // Second pass: fill up to 5 items if needed
        if (picked.size < 5) {
            val pickedIds = picked.map { it.id }.toSet()
            for ((item, _) in sorted) {
                if (picked.size >= 5) break
                if (item.id !in pickedIds) picked.add(item)
            }
        }
        // Final fallback from general Quran/Hadith duas or Asma Wazaif if candidateItems had sparse month matches
        if (picked.size < 3) {
            val pickedIds = picked.map { it.id }.toSet()
            val fallbackItems = candidateItems.filter {
                it.id !in pickedIds &&
                    (it.collectionId in setOf("quran_hadith_duas", "panj_surah", "asma_wazaif", "islami_mahino_fazail")) &&
                    it.arabic.isNotBlank()
            }.take(5 - picked.size)
            picked.addAll(fallbackItems)
        }
        return picked
    }
}
