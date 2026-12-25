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
    val isSpecialOccasion: Boolean = false,
    val suggestedBookQuery: String = "",
    val linkedBookIds: List<String> = emptyList(),
    val isFatihaDay: Boolean = false,
    val fatihaNote: String = ""
) {
    val stamp: String
        get() = "${hijriDate.year}-${hijriDate.month}-${hijriDate.day}"

    fun notificationBody(lang: AppLanguage, isExcusedPause: Boolean = false): String {
        val topTitles = recommendedItems.take(3).mapIndexed { idx, item ->
            "${formatDigits(idx + 1, lang)}. ${item.title}"
        }
        return buildString {
            append(summary)
            if (fatihaNote.isNotBlank()) {
                append("\n")
                append(fatihaNote)
            } else if (isExcusedPause) {
                append("\n")
                append(
                    when (lang) {
                        AppLanguage.BANGLA -> "এই দিনে দরূদ শরীফ, যিকির, ইস্তিগফার ও নেক কিতাব পাঠের আমল করুন।"
                        AppLanguage.URDU -> "اس دن درود شریف، ذکر، استغفار اور دینی کتب کا مطالعہ کریں۔"
                        AppLanguage.ENGLISH -> "Focus on Durood, Zikr, Istighfar, and beneficial Islamic reading today."
                    }
                )
            }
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

    private data class SpecialDayEntry(
        val bn: String,
        val ur: String,
        val en: String,
        val bookQuery: String = "",
        val linkedBookIds: List<String> = emptyList(),
        val isFatihaDay: Boolean = false,
        val fatihaHonoreeBn: String = "",
        val fatihaHonoreeUr: String = "",
        val fatihaHonoreeEn: String = ""
    ) {
        fun forLang(language: AppLanguage): String = when (language) {
            AppLanguage.BANGLA -> bn
            AppLanguage.URDU -> ur
            AppLanguage.ENGLISH -> en
        }

        fun fatihaGuidanceFor(language: AppLanguage): String {
            if (!isFatihaDay) return ""
            val who = when (language) {
                AppLanguage.BANGLA -> fatihaHonoreeBn.ifBlank { bn.substringBefore(":") }
                AppLanguage.URDU -> fatihaHonoreeUr.ifBlank { ur.substringBefore(":") }
                AppLanguage.ENGLISH -> fatihaHonoreeEn.ifBlank { en.substringBefore(":") }
            }
            return when (language) {
                AppLanguage.BANGLA -> "ফাতিহা ও ঈসালে সওয়াব ($who): দরূদ শরীফ ৩×, সূরা কাফিরূন ১×, সূরা ইখলাস ৩×, সূরা ফালাক–নাস ১× ও সূরা ফাতিহা পাঠ করে ঈসালে সওয়াব করুন।"
                AppLanguage.URDU -> "فاتحہ و ایصالِ ثواب ($who): درود شریف ۳×، سورۂ کافرون ۱×، سورۂ اخلاص ۳×، معوذتین اور سورۂ فاتحہ پڑھ کر ایصالِ ثواب کریں۔"
                AppLanguage.ENGLISH -> "Fatiha & Isal-e-Sawab ($who): Recite 3× Durood, Surah Kafirun, 3× Ikhlas, Falaq, Nas & Fatihah and gift the reward."
            }
        }
    }

    private data class MonthFocus(
        val collectionPrefixes: List<String>,
        val keywords: List<String>,
        val specialDays: Map<Int, SpecialDayEntry>,
        val defaultMonthNoteBn: String,
        val defaultMonthNoteUr: String,
        val defaultMonthNoteEn: String,
        val defaultWaqtId: String
    ) {
        val specialDaysHeadlineBn: Map<Int, String>
            get() = specialDays.mapValues { it.value.bn }
    }

    private val monthFocusMap: Map<Int, MonthFocus> = mapOf(
        1 to MonthFocus(
            collectionPrefixes = listOf("muharram_", "islami_mahino_fazail"),
            keywords = listOf("মুহাররম", "মহরম", "আশুরা", "হুসাইন", "কারবালা", "উমর", "তাওবা"),
            specialDays = mapOf(
                1 to SpecialDayEntry(
                    bn = "পবিত্র মুহাররম, হিজরি নববর্ষ ও শাহাদাতে হযরত উমর ফারূক رَضِيَ اللّٰهُ تَعَالَى عَنْهُ",
                    ur = "یکم محرم: اسلامی نیا سال اور یومِ شہادت حضرت عمر فاروق رَضِيَ اللّٰهُ تَعَالَى عَنْهُ",
                    en = "1 Muharram: Hijri New Year & Martyrdom of Hazrat Umar Farooq رَضِيَ اللّٰهُ تَعَالَى عَنْهُ",
                    bookQuery = "মুহাররম",
                    linkedBookIds = listOf("muharram_farooq_azam", "muharram_fazail", "islami_mahino_fazail"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত উমর ফারূক رَضِيَ اللّٰهُ تَعَالَى عَنْهُ"
                ),
                2 to SpecialDayEntry(
                    bn = "২রা মুহাররম (উরস): হযরত শায়খ মা'রূফ কারখী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ঈসালে সওয়াব ও ফাতিহা",
                    ur = "2 محرم: عرس حضرت معروف کرخی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "2 Muharram: Urs of Hazrat Ma'ruf Karkhi رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "মা'রূফ",
                    linkedBookIds = listOf("muharram_mahnama_special", "muharram_fazail"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত মা'রূফ কারখী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                5 to SpecialDayEntry(
                    bn = "৫ই মুহাররম (উরস): হযরত বাবা ফরীদুদ্দীন মাসঊদ গঞ্জে শকর رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ফাতিহা ও ঈসালে সওয়াব",
                    ur = "5 محرم: عرس حضرت بابا فرید الدین مسعود گنج شکر رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "5 Muharram: Urs of Hazrat Baba Fariduddin Ganj-e-Shakar رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "ফরীদ",
                    linkedBookIds = listOf("muharram_mahnama_special", "islami_mahino_fazail"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত বাবা ফরীদ গঞ্জে শকর رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                9 to SpecialDayEntry(
                    bn = "৯ই মুহাররম (তাসুআ): সুন্নাত রোযা ও ইবাদতের বিশেষ দিন",
                    ur = "9 محرم (تاسوعاء): نفلی روزہ اور عبادت کا خاص دن",
                    en = "9 Muharram (Tasua): Recommended fast & worship",
                    bookQuery = "আশুরা",
                    linkedBookIds = listOf("muharram_ashura", "muharram_fazail")
                ),
                10 to SpecialDayEntry(
                    bn = "১০ই মুহাররম (আশুরা) ও শাহাদাতে ইমাম হুসাইন رَضِيَ اللّٰهُ تَعَالَى عَنْهُ: রোযা, রিযিকের প্রশস্ততা ও ঈসালে সওয়াব",
                    ur = "10 محرم (عاشوراء) اور شہادتِ امام حسین رَضِيَ اللّٰهُ تَعَالَى عَنْهُ: روزہ، ایصالِ ثواب اور دعا",
                    en = "10 Muharram (Ashura) & Martyrdom of Imam Husain رَضِيَ اللّٰهُ تَعَالَى عَنْهُ",
                    bookQuery = "হুসাইন",
                    linkedBookIds = listOf(
                        "muharram_ashura",
                        "muharram_imam_hussain",
                        "muharram_sawaneh_karbala",
                        "muharram_karbala_manzar",
                        "muharram_hussain_karamaat",
                        "muharram_hussaini_dulha",
                        "muharram_shane_hasanain"
                    ),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "শহীদানে কারবালা ও ইমাম হুসাইন رَضِيَ اللّٰهُ تَعَالَى عَنْهُ"
                ),
                14 to SpecialDayEntry(
                    bn = "১৪ই মুহাররম (উরস): মুফতীয়ে আ'যম হিন্দ মাওলানা মুস্তাফা রেযা খান رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    ur = "14 محرم: عرس مفتی اعظم ہند مولانا مصطفی رضا خان نوری رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "14 Muharram: Urs of Mufti-e-Azam Hind Maulana Mustafa Raza Khan رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "মুস্তফা রেযা",
                    linkedBookIds = listOf("muharram_mahnama_special", "safar_tazkira_imam_ahmad"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "মুফতীয়ে আ'যম হিন্দ رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                )
            ),
            defaultMonthNoteBn = "মুহাররম হলো আল্লাহর সম্মানিত মাস। বেশি করে তাওবা-ইস্তিগফার, নফল রোযা, দরূদ শরীফ ও দান-সদকার আমল করুন।",
            defaultMonthNoteUr = "محرم الحرام حرمت والا مہینہ ہے، توبہ، استغفار، نفلی روزے اور درود شریف کی کثرت کریں۔",
            defaultMonthNoteEn = "Sacred month of Muharram: focus on repentance, voluntary fasting, charity, and Durood.",
            defaultWaqtId = "fajr"
        ),
        2 to MonthFocus(
            collectionPrefixes = listOf("safar_", "islami_mahino_fazail"),
            keywords = listOf("সফর", "আ'লা হযরত", "আহমদ রেযা", "দাতা", "বালা", "সালাম", "ঈমান"),
            specialDays = mapOf(
                7 to SpecialDayEntry(
                    bn = "৭ই সফর (উরস): গাউসুল আলম হযরত বাহাউদ্দীন যাকারিয়া মুলতানী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ঈসালে সওয়াব",
                    ur = "7 صفر: عرس حضرت بہاؤ الدین زکریا ملتانی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "7 Safar: Urs of Hazrat Bahauddin Zakariya Multani رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "বাহাউদ্দীন",
                    linkedBookIds = listOf("safar_faizan_e_baha_uddin_zakariya_multani", "safar_mahnama_faizan_madina_safar_ul_muzafar_1440"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত বাহাউদ্দীন যাকারিয়া মুলতানী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                20 to SpecialDayEntry(
                    bn = "২০শে সফর (উরস): হযরত দাতা গঞ্জে বখশ আলী হুজভীরী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ফাতিহা ও কিতাব পাঠ",
                    ur = "20 صفر: عرس حضرت داتا گنج بخش علی ہجویری رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "20 Safar: Urs of Hazrat Data Ganj Bakhsh Ali Hujwiri رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "দাতা",
                    linkedBookIds = listOf("safar_faizan_e_data_ali_hajveri", "safar_mahnama_faizan_madina_safar_ul_muzafar_1440"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত দাতা গঞ্জে বখশ রَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                25 to SpecialDayEntry(
                    bn = "২৫শে সফর (উরসে আ'লা হযরত ইমাম আহমদ রেযা খান رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ): ফাতিহা, ঈসালে সওয়াব ও কুরআন খতম",
                    ur = "25 صفر (عرسِ اعلیٰ حضرت امام احمد رضا خان رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ): ایصالِ ثواب اور فاتحہ",
                    en = "25 Safar: Urs of Ala Hazrat Imam Ahmad Raza Khan رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "আ'লা হযরত",
                    linkedBookIds = listOf(
                        "safar_aashiqon_ke_imam_seerat_e_aala_hazrat",
                        "safar_faizan_imam_ahle_sunnat",
                        "safar_imam_ahmad_25",
                        "safar_shan_imam_ahmad",
                        "safar_tazkira_imam_ahmad",
                        "safar_aala_hazrat_say_sawal_jawab"
                    ),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "আ'লা হযরত ইমাম আহমদ রেযা খান رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                28 to SpecialDayEntry(
                    bn = "সফরের শেষ বুধবার: শুকরিয়া, দরূদ ও নিরাপত্তার দোয়ার আমল",
                    ur = "آخری چہارشنبہ: شکر، درود اور سلامتی کی دعا",
                    en = "Last Wednesday of Safar: gratitude, Durood & protection duas",
                    bookQuery = "সফর",
                    linkedBookIds = listOf("safar_bad_shuguni", "safar_safar_ul_muzaffar_ke_24_bayanat")
                )
            ),
            defaultMonthNoteBn = "সফর মাসে কুসংস্কার বর্জন করে কুরআন তিলাওয়াত, বালা-মুসিবত থেকে হেফাজতের দোয়া ও দরূদে পাক পাঠ করুন।",
            defaultMonthNoteUr = "ماہِ صفر میں توہمات سے بچیں اور قرآن کی تلاوت، دعا اور درودِ پاک پڑھیں۔",
            defaultMonthNoteEn = "Month of Safar: reject superstitions and engage in Quran recitation, protection duas, and Durood.",
            defaultWaqtId = "maghrib"
        ),
        3 to MonthFocus(
            collectionPrefixes = listOf("rabiul_awwal_", "rabi_awwal_", "islami_mahino_fazail"),
            keywords = listOf("রবিউল আউয়াল", "রবিউল আউয়াল", "মিলাদ", "দরূদ", "সালাম", "সীরাত", "মুস্তাফা"),
            specialDays = mapOf(
                12 to SpecialDayEntry(
                    bn = "১২ই রবিউল আউয়াল (ঈদে মিলাদুন্নবী صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ): দরূদ ও সালাম, সীরাত পাঠ ও সদকা",
                    ur = "12 ربیع الاول (عید میلاد النبی صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ): درود و سلام، سیرت اور صدقہ",
                    en = "12 Rabi al-Awwal: Mawlid al-Nabi صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ — Durood, Seerah & charity",
                    bookQuery = "মিলাদ",
                    linkedBookIds = listOf(
                        "rabiul_awwal_milad_un_nabi_quran_o_hadees_ki_roshni_mein",
                        "rabiul_awwal_aakhri_nabi_ki_piyari_seerat",
                        "rabiul_awwal_faizan_e_aamad_e_mustafa",
                        "rabiul_awwal_jashn_e_wiladat_manane_ke_26_munfarid_tariqe",
                        "rabiul_awwal_subh_e_baharan"
                    )
                )
            ),
            defaultMonthNoteBn = "পবিত্র রবিউল আউয়াল মাসে প্রিয় নবী صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ-এর শানে বেশি বেশি দরূদ ও সালাম, সীরাত পাঠ এবং নফল ইবাদত করুন।",
            defaultMonthNoteUr = "ربیع الاول میں حضور صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ پر کثرت سے درود و سلام بھیجیں اور سیرت کا مطالعہ کریں۔",
            defaultMonthNoteEn = "Blessed Rabi al-Awwal: recite abundant Durood & Salam and read the Prophetic Seerah.",
            defaultWaqtId = "anytime"
        ),
        4 to MonthFocus(
            collectionPrefixes = listOf("rabiul_akhir_", "rabi_akhir_", "islami_mahino_fazail"),
            keywords = listOf("রবিউস সানি", "গাউসুল আযম", "বড়পীর", "জিলানী", "গিয়ারভী", "যিকির"),
            specialDays = mapOf(
                11 to SpecialDayEntry(
                    bn = "১১ই রবিউস সানি (ফাতেহা-ই-ইয়াযদাহম / গিয়ারভী শরীফ): গাউসুল আযম আব্দুল কাদির জিলানী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ-এর উরস ও ফাতিহা",
                    ur = "11 ربیع الثانی (گیارہویں شریف): عرسِ غوثِ اعظم عبد القادر جیلانی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "11 Rabi al-Thani: Urs & Fatiha of Ghaus-e-Azam Abdul Qadir Jilani رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "গাউসুল আযম",
                    linkedBookIds = listOf(
                        "rabiul_akhir_ghaus_e_pak_kay_halaat",
                        "rabiul_akhir_faizan_e_ghous_e_azam",
                        "rabiul_akhir_shan_e_ghous_e_azam",
                        "rabiul_akhir_25_irshadat_e_ghous_e_azam",
                        "rabiul_akhir_ghous_e_azam_ka_maqam_o_martaba",
                        "rabiul_akhir_bayanaat_e_ghous_e_azam"
                    ),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "গাউসুল আযম বড়পীর আব্দুল কাদির জিলানী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                15 to SpecialDayEntry(
                    bn = "১৫ই রবিউস সানি (উরস): হযরত আলেমে রব্বানী শায়খ কাছৌছভী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ঈসালে সওয়াব ও ফাতিহা",
                    ur = "15 ربیع الثانی: عرس حضرت عالمِ ربانی کچھوچھوی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "15 Rabi al-Thani: Urs of Hazrat Alim-e-Rabbani Kichhauchhavi رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "কাছৌছভী",
                    linkedBookIds = listOf("rabiul_akhir_faizan_e_alam_rabani_khachucvi", "panj_surah"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত আলেমে রব্বানী কাছৌছভী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                )
            ),
            defaultMonthNoteBn = "রবিউস সানি মাসে আওলিয়ায়ে কিরামের পথ অনুসরণ, দরূদ শরীফ ও সালাতুল হাজতের আমল করুন।",
            defaultMonthNoteUr = "ربیع الثانی میں اولیاء اللہ کی تعلیمات، درود شریف اور ذکرِ الٰہی کا اہتمام کریں۔",
            defaultMonthNoteEn = "Rabi al-Thani: maintain daily Dhikr, Durood, and pious remembrance.",
            defaultWaqtId = "isha"
        ),
        5 to MonthFocus(
            collectionPrefixes = listOf("jamadi_awwal_", "jamadi_ula_", "islami_mahino_fazail"),
            keywords = listOf("জমাদিউল আউয়াল", "জমাদিউল আউয়াল", "জুমাদা", "নিরবতা", "তাওয়াক্কুল", "সবর"),
            specialDays = mapOf(
                1 to SpecialDayEntry(
                    bn = "১লা জমাদিউল আউয়াল: জুমাদাল ঊলার প্রথম রাতের নফল (১২ রাকাত ও সূরা ইউসুফ — জাওয়াহেরে খামসা সূত্রে) ও বরকতময় আমল",
                    ur = "یکم جمادی الاول: ماہِ جمادی الاولیٰ کے نوافل (جواہرِ خمسہ) اور ذکرِ الٰہی",
                    en = "1 Jumada al-Ula: First-night Nafl & Surah Yusuf amal for year-long Barakah",
                    bookQuery = "জুমাদিউল উলা",
                    linkedBookIds = listOf("jamadi_awwal_faizan_e_jumada_al_ula_wa_jumada_al_ukhra", "islami_mahino_fazail")
                )
            ),
            defaultMonthNoteBn = "জমাদিউল আউয়াল মাসে জবান ও অন্তরের পবিত্রতা, খামোশী ও যিকিরুল্লাহর আমল বাড়িয়ে দিন।",
            defaultMonthNoteUr = "جمادی الاول میں زبان کی حفاظت، خاموشی اور ذکرِ الٰہی کا خاص اہتمام کریں۔",
            defaultMonthNoteEn = "Jumada al-Ula: guard the tongue, cultivate patience, and increase Dhikr.",
            defaultWaqtId = "asr"
        ),
        6 to MonthFocus(
            collectionPrefixes = listOf("jamadi_ukhra_", "jamadi_awwal_", "islami_mahino_fazail"),
            keywords = listOf("জমাদিউস সানি", "জুমাদা", "সুলতান বাহু", "আবু বকর", "সিদ্দীক", "দোয়া"),
            specialDays = mapOf(
                1 to SpecialDayEntry(
                    bn = "১লা জমাদিউস সানি (উরস): সুলতানুল আরেফীন হযরত সুলতান বাহু رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ঈসালে সওয়াব ও ফাতিহা",
                    ur = "یکم جمادی الثانی: عرس سلطان العارفین حضرت سلطان باہو رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "1 Jumada al-Thani: Urs of Sultan-ul-Arifeen Hazrat Sultan Bahoo رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "সুলতান বাহু",
                    linkedBookIds = listOf("jamadi_ukhra_faizan_e_sultan_bahoo", "islami_mahino_fazail"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত সুলতান বাহু رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                22 to SpecialDayEntry(
                    bn = "২২শে জমাদিউস সানি: ওফায়ে হযরত সাইয়্যিদুনা আবু বকর সিদ্দীক رَضِيَ اللّٰهُ تَعَالَى عَنْهُ — ঈসালে সওয়াব ও ফাতিহা",
                    ur = "22 جمادی الثانی: یومِ وصال حضرت سیدنا ابو بکر صدیق رَضِيَ اللّٰهُ تَعَالَى عَنْهُ",
                    en = "22 Jumada al-Thani: Wisal of Hazrat Abu Bakr Siddiq رَضِيَ اللّٰهُ تَعَالَى عَنْهُ",
                    bookQuery = "আবু বকর",
                    linkedBookIds = listOf(
                        "jamadi_ukhra_shan_e_siddiq_e_akbar",
                        "jamadi_ukhra_aqwal_e_siddiq_e_akbar",
                        "jamadi_ukhra_arbaeen_e_siddique"
                    ),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত আবু বকর সিদ্দীক رَضِيَ اللّٰهُ تَعَالَى عَنْهُ"
                )
            ),
            defaultMonthNoteBn = "জমাদিউস সানি মাসে নফল নামায, ইস্তিগফার ও ইসলামী মহীয়সী ব্যক্তিত্বদের জীবনী অনুসরণ করুন।",
            defaultMonthNoteUr = "جمادی الثانی میں نوافل، استغفار اور اکابرین کی سیرت پر عمل کریں۔",
            defaultMonthNoteEn = "Jumada al-Thani: stay steady on Nawafil, Istighfar, and good deeds.",
            defaultWaqtId = "zuhr"
        ),
        7 to MonthFocus(
            collectionPrefixes = listOf("rajab_", "faislon_wali_raat", "islami_mahino_fazail"),
            keywords = listOf("রজব", "জাফর সাদিক", "কুন্ড", "আলী", "মেরাজ", "ইস্তিগফার", "খাজা", "আমীরে মুআবিয়া"),
            specialDays = mapOf(
                6 to SpecialDayEntry(
                    bn = "৬ই রজব (উরস): হযরত খাজা গরীব নওয়ায মুঈনুদ্দীন চিশতী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ঈসালে সওয়াব ও ফাতিহা",
                    ur = "6 رجب: عرسِ خواجہ غریب نواز معین الدین چشتی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "6 Rajab: Urs of Khwaja Gharib Nawaz Mu'inuddin Chishti رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "খাজা",
                    linkedBookIds = listOf("rajab_faizan_e_khwaja_ghareeb_nawaz", "rajab_karamat_e_khuwaja", "panj_surah"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত খাজা গরীব নওয়ায رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                11 to SpecialDayEntry(
                    bn = "১১ই রজব (উরস): ইমামুল আরেফীন সায়্যিদ আবুল হুসাইন আহমদ নূরী ও শাবিহে গাউসে আযম আশরাফী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    ur = "11 رجب: عرس حضرت ابوالحسین احمد نوری و شبیہِ غوثِ اعظم اشرفی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "11 Rajab: Urs of Hazrat Abul Husain Ahmad Nuri & Ali Husain Ashrafi رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "রজব",
                    linkedBookIds = listOf("rajab_mahnama_april_2017_rajjab_ul_murajjab_1438", "rajab_faizan_e_rajab"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "সায়্যিদ আবুল হুসাইন নূরী ও আলী হুসাইন আশরাফী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                13 to SpecialDayEntry(
                    bn = "১৩ই রজব (বিলাদত): হযরত মওলা আলী كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم ও আইয়ামে বীয — দরূদ ও ফাতিহা",
                    ur = "13 رجب: ولادتِ باسعادت حضرت مولا علی كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم — ایامِ بیض کا روزہ اور فاتحہ",
                    en = "13 Rajab: Wiladat of Hazrat Maula Ali كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم — Ayyam al-Beed & Fatiha",
                    bookQuery = "আলী",
                    linkedBookIds = listOf("ramadan_karamaat_e_sher_e_khuda", "rajab_faizan_e_rajab"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত মওলা আলী كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم"
                ),
                14 to SpecialDayEntry(
                    bn = "১৪ই রজব (ওফাত ও আইয়ামে বীয): হযরত সায়্যিদুনা আব্বাস ইবনে আব্দুল মুত্তালিব رَضِيَ اللّٰهُ تَعَالَى عَنْهُ — ঈসালে সওয়াব",
                    ur = "14 رجب: وصال حضرت سیدنا عباس بن عبد المطلب رَضِيَ اللّٰهُ تَعَالَى عَنْهُ اور ایامِ بیض",
                    en = "14 Rajab: Wisal of Hazrat Abbas ibn Abd al-Muttalib رَضِيَ اللّٰهُ تَعَالَى عَنْهُ & Ayyam al-Beed",
                    bookQuery = "আব্বাস",
                    linkedBookIds = listOf("rajab_mahnama_april_2017_rajjab_ul_murajjab_1438", "rajab_faizan_e_rajab"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত আব্বাস ইবনে আব্দুল মুত্তালিব رَضِيَ اللّٰهُ تَعَالَى عَنْهُ"
                ),
                15 to SpecialDayEntry(
                    bn = "১৫ই রজব (উরস ও ফাতিহা): হযরত ইমাম জাফর সাদিক رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ ও আইয়ামে বীয — ঈসালে সওয়াব ও কুন্ডের নিয়ায",
                    ur = "15 رجب: عرس و فاتحہ حضرت امام جعفر صادق رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ اور ایامِ بیض",
                    en = "15 Rajab: Urs & Fatiha of Imam Ja'far al-Sadiq رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ & Ayyam al-Beed",
                    bookQuery = "কুন্ড",
                    linkedBookIds = listOf("rajab_kondon_ki_niyaz", "rajab_faizan_e_rajab", "islami_mahino_fazail", "panj_surah"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত ইমাম জাফর সাদিক رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                22 to SpecialDayEntry(
                    bn = "২২শে রজব (রজবী শরীফ ও কুন্ডোর ফাতিহা): ইমাম জাফর সাদিক رَحْمَةُ اللّٰهِ عَلَيْهِ, হযরত আমীরে মুআবিয়া رَضِيَ اللّٰهُ عَنْهُ ও সুলতান সাখী সরওয়ার رَحْمَةُ اللّٰهِ عَلَيْهِ",
                    ur = "22 رجب (رجبی شریف / کونڈوں کی فاتحہ): امام جعفر صادق، حضرت امیر معاویہؓ اور سخی سرورؒ",
                    en = "22 Rajab (Rajabi Sharif / Koondon ki Fatiha): Imam Ja'far al-Sadiq, Hazrat Ameer Muawiya & Sakhi Sarwar",
                    bookQuery = "কুন্ড",
                    linkedBookIds = listOf("rajab_kondon_ki_niyaz", "rajab_hazrat_ameer_e_muawiya", "rajab_faizan_e_sultan_sakhi_sarwar", "panj_surah"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "ইমাম জাফর সাদিক রহ., আমীরে মুআবিয়া রা. ও সাখী সরওয়ার রহ."
                ),
                25 to SpecialDayEntry(
                    bn = "২৫শে রজব (উরস): হযরত ইমাম মূসা কাযিম رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ঈসালে সওয়াব ও ফাতিহা",
                    ur = "25 رجب: عرس حضرت امام موسیٰ کاظم رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "25 Rajab: Urs of Hazrat Imam Musa Kazim رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "মূসা কাযিম",
                    linkedBookIds = listOf("rajab_mahnama_april_2017_rajjab_ul_murajjab_1438", "rajab_faizan_e_rajab"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত ইমাম মূসা কাযিম رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                27 to SpecialDayEntry(
                    bn = "২৭শে রজব (পবিত্র শবে মিরাজ ও উরসে হযরত জুনায়েদ বাগদাদী رَحْمَةُ اللّٰهِ عَلَيْهِ): রাত্রিজাগরণ, নফল নামায, দরূদ ও ২৭শে রজবের রোযা",
                    ur = "27 رجب (شبِ معراج اور عرسِ جنید بغدادیؒ): نفلی عبادت، درود شریف اور 27 رجب کا روزہ",
                    en = "27 Rajab (Shab-e-Mi'raj & Urs of Junayd Baghdadi): night worship, Durood & fast",
                    bookQuery = "মেরাজ",
                    linkedBookIds = listOf("rajab_faizan_e_meraj", "faislon_wali_raat", "rajab_faizan_e_rajab", "rajab_mahnama_april_2017_rajjab_ul_murajjab_1438"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত সাইয়্যিদুনা জুনায়েদ বাগদাদী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                )
            ),
            defaultMonthNoteBn = "পবিত্র রজব মাসে বেশি বেশি তাসবীহ-ইস্তিগফার, নফল রোযা ও اللَّهُمَّ بَارِكْ لَنَا فِي رَجَبَ وَشَعْبَانَ وَبَلِّغْنَا رَمَضَانَ দোয়া পাঠ করুন।",
            defaultMonthNoteUr = "ماہِ رجب میں کثرت سے استغفار، نفلی روزے اور رجب و شعبان میں برکت کی دعا پڑھیں۔",
            defaultMonthNoteEn = "Sacred month of Rajab: recite Istighfar abundantly and ask Allah for blessings in Rajab & Sha'ban.",
            defaultWaqtId = "isha"
        ),
        8 to MonthFocus(
            collectionPrefixes = listOf("shaban_", "faislon_wali_raat", "islami_mahino_fazail"),
            keywords = listOf("শাবান", "শবে বরাত", "বরাত", "ক্ষমা", "মাগফিরাত", "নফল"),
            specialDays = mapOf(
                15 to SpecialDayEntry(
                    bn = "১৫ই শাবান (পবিত্র শবে বরাত): মাগফিরাত, সালাতুত তাসবীহ, কবর জিয়ারত, ঈসালে সওয়াব ও ১৫ই শাবানের রোযা",
                    ur = "15 شعبان (شبِ برات): مغفرت کی دعا، نوافل، زیارتِ قبور، فاتحہ اور 15 شعبان کا روزہ",
                    en = "15 Sha'ban (Shab-e-Baraat): forgiveness, Nafl prayers, graveyard visit, Fatiha & fast",
                    bookQuery = "শবে বরাত",
                    linkedBookIds = listOf("faislon_wali_raat", "shaban_faizan_e_shaban", "panj_surah"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "সকল মরহুম মুমিনীন ও আওলিয়ায়ে কিরাম"
                ),
                21 to SpecialDayEntry(
                    bn = "২১শে শাবান (উরস): হযরত উসমান মারওয়ান্দী লাল শাহবায কালান্দার رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ঈসালে সওয়াব",
                    ur = "21 شعبان: عرس حضرت عثمان مروندی لعل شہباز قلندر رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "21 Sha'ban: Urs of Hazrat Usman Marwandi Lal Shahbaz Qalandar رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "লাল শাহবায",
                    linkedBookIds = listOf("shaban_faizan_e_usman_marwandi_lal_shahbaz_qalandar", "shaban_faizan_e_shaban"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত লাল শাহবায কালান্দার رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                )
            ),
            defaultMonthNoteBn = "শাবান প্রিয় নবী صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ-এর মাস। শবে বরাতের ফজিলত, বেশি বেশি দরূদ শরীফ ও নফল রোযার প্রস্তুতি নিন।",
            defaultMonthNoteUr = "شعبان المعظم نبی کریم صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ کا مہینہ ہے، درود شریف، استغفار اور نفلی روزوں کا اہتمام کریں۔",
            defaultMonthNoteEn = "Month of Sha'ban: prepare for Ramadan with Istighfar, Durood, and optional fasts.",
            defaultWaqtId = "isha"
        ),
        9 to MonthFocus(
            collectionPrefixes = listOf("ramadan_", "faislon_wali_raat", "islami_mahino_fazail", "panj_surah"),
            keywords = listOf("রমযান", "রমজান", "রোযা", "কদর", "শবে কদর", "ইতিকাফ", "তাহাজ্জুদ", "তারাবীহ", "ফাতিমা", "খাদীজা"),
            specialDays = mapOf(
                1 to SpecialDayEntry(
                    bn = "১লা রমযান: পবিত্র মাহে রমযানের সূচনা, তারাবীহ ও সাহরি-ইফতারের আমল",
                    ur = "یکم رمضان: ماہِ رمضان کا آغاز، تراویح اور سحر و افطار کے اعمال",
                    en = "1 Ramadan: Start of blessed Ramadan, Taraweeh & fasting",
                    bookQuery = "রমযান",
                    linkedBookIds = listOf("ramadan_ramzan_ki_shan", "ramadan_ramazan_ul_mubarak_k_80_mazameen")
                ),
                3 to SpecialDayEntry(
                    bn = "৩রা রমযান: ওফায়ে সাইয়্যিদাতুনা ফাতিমাতুয যাহরা رَضِيَ اللّٰهُ تَعَالَى عَنْهَا — ঈসালে সওয়াব ও ফাতিহা",
                    ur = "3 رمضان: یومِ وصال سیدہ فاطمۃ الزہراء رَضِيَ اللّٰهُ تَعَالَى عَنْهَا",
                    en = "3 Ramadan: Wisal of Sayyidatuna Fatima az-Zahra رَضِيَ اللّٰهُ تَعَالَى عَنْهَا",
                    bookQuery = "ফাতিমা",
                    linkedBookIds = listOf("ramadan_faizan_e_syeda_fatima_tuz_zahra", "panj_surah"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "সাইয়্যিদাতুনা ফাতিমাতুয যাহরা رَضِيَ اللّٰهُ تَعَالَى عَنْهَا"
                ),
                10 to SpecialDayEntry(
                    bn = "১০ই রমযান: ওফায়ে উম্মুল মু'মিনীন হযরত খাদীজাতুল কুবরা رَضِيَ اللّٰهُ تَعَالَى عَنْهَا — ঈসালে সওয়াব",
                    ur = "10 رمضان: یومِ وصال ام المؤمنین حضرت خدیجۃ الکبریٰ رَضِيَ اللّٰهُ تَعَالَى عَنْهَا",
                    en = "10 Ramadan: Wisal of Sayyidatuna Khadija al-Kubra رَضِيَ اللّٰهُ تَعَالَى عَنْهَا",
                    bookQuery = "খাদীজা",
                    linkedBookIds = listOf("ramadan_faizan_e_khadija_tul_kubra", "panj_surah"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "উম্মুল মু'মিনীন হযরত খাদীজাতুল কুবরা رَضِيَ اللّٰهُ تَعَالَى عَنْهَا"
                ),
                17 to SpecialDayEntry(
                    bn = "১৭ই রমযান (ইয়াওমে বদর ও ওফায়ে সিদ্দিকা আয়েশা رَضِيَ اللّٰهُ تَعَالَى عَنْهَا): ঈসালে সওয়াব ও ফাতিহা",
                    ur = "17 رمضان: یومِ بدر اور وصال ام المؤمنین حضرت عائشہ صدیقہ رَضِيَ اللّٰهُ تَعَالَى عَنْهَا",
                    en = "17 Ramadan: Day of Badr & Wisal of Sayyidatuna Aisha Siddiqa رَضِيَ اللّٰهُ تَعَالَى عَنْهَا",
                    bookQuery = "আয়েশা",
                    linkedBookIds = listOf("ramadan_ramzan_ki_shan", "ramadan_faizan_e_hazrat_owais_qarni", "panj_surah"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "শুহাদায়ে বদর ও হযরত আয়েশা সিদ্দীকা رَضِيَ اللّٰهُ تَعَالَى عَنْهَا"
                ),
                21 to SpecialDayEntry(
                    bn = "২১শে রমযান: শাহাদাতে হযরত মওলা আলী كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم ও শবে কদরের তলব",
                    ur = "21 رمضان: شہادتِ حضرت مولا علی كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم اور طاق رات",
                    en = "21 Ramadan: Martyrdom of Hazrat Maula Ali كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم & Odd Night of Qadr",
                    bookQuery = "আলী",
                    linkedBookIds = listOf("ramadan_karamaat_e_sher_e_khuda", "ramadan_faizan_e_laylatul_qadr"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত মওলা আলী كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم"
                ),
                23 to SpecialDayEntry(
                    bn = "২৩শে রমযান: শবে কদরের বিশেষ ইবাদত ও তাওবা",
                    ur = "23 رمضان: شبِ قدر کی تلاش، عبادت اور توبہ",
                    en = "23 Ramadan: Odd Night seeking Laylat-ul-Qadr",
                    bookQuery = "কদর",
                    linkedBookIds = listOf("ramadan_faizan_e_laylatul_qadr", "ramadan_shab_e_qadar_kay_baray_main_maloomat")
                ),
                25 to SpecialDayEntry(
                    bn = "২৫শে রমযান: শবে কদরের তলব ও কুরআন খতম",
                    ur = "25 رمضان: شبِ قدر کی تلاش اور تلاوتِ قرآن",
                    en = "25 Ramadan: Odd Night seeking Laylat-ul-Qadr",
                    bookQuery = "কদর",
                    linkedBookIds = listOf("ramadan_faizan_e_laylatul_qadr", "ramadan_shab_e_qadar_kay_baray_main_maloomat")
                ),
                27 to SpecialDayEntry(
                    bn = "২৭শে রমযান (সম্ভাব্য শবে কদর): রাতভর ইবাদত, কুরআন তিলাওয়াত ও ক্ষমার দোয়া",
                    ur = "27 رمضان (ممکنہ شبِ قدر): رات بھر عبادت، تلاوت اور مغفرت کی دعا",
                    en = "27 Ramadan (likely Laylat-ul-Qadr): night worship, Quran & forgiveness",
                    bookQuery = "কদর",
                    linkedBookIds = listOf("ramadan_faizan_e_laylatul_qadr", "ramadan_shab_e_qadar_kay_baray_main_maloomat")
                ),
                29 to SpecialDayEntry(
                    bn = "২৯শে রমযান: শবে কদর ও রমযানের বিদায়ী তাওবা",
                    ur = "29 رمضان: آخری طاق رات اور الوداعی توبہ",
                    en = "29 Ramadan: Final odd night & sincere repentance",
                    bookQuery = "রমযান",
                    linkedBookIds = listOf("ramadan_alwada_mah_e_ramzan", "ramadan_ramzan_ki_shan")
                )
            ),
            defaultMonthNoteBn = "মাহে রমযানে কুরআন তিলাওয়াত, তারাবীহ, সাহরি-ইফতারের দোয়া ও দান-সদকা বহুগুণ বাড়িয়ে দিন।",
            defaultMonthNoteUr = "ماہِ رمضان میں تلاوتِ قرآن، تراویح، دعا اور صدقہ و خیرات کا خاص اہتمام کریں۔",
            defaultMonthNoteEn = "Blessed Ramadan: immerse in Quran, Taraweeh, Tahajjud, and generous charity.",
            defaultWaqtId = "fajr"
        ),
        10 to MonthFocus(
            collectionPrefixes = listOf("shawwal_", "islami_mahino_fazail"),
            keywords = listOf("শাওয়াল", "শাওয়াল", "ঈদ", "ছয় রোযা", "রোযা", "কাযমী"),
            specialDays = mapOf(
                1 to SpecialDayEntry(
                    bn = "১লা শাওয়াল (ঈদুল ফিতর): তাকবীরে তাশরীক, সদকাতুল ফিতর ও শুকরিয়ার আমল",
                    ur = "یکم شوال (عید الفطر): صدقہ فطر اور شکر کے اعمال",
                    en = "1 Shawwal (Eid-ul-Fitr): Sadaqat-ul-Fitr, Eid prayer & gratitude",
                    bookQuery = "শাওয়াল",
                    linkedBookIds = listOf("shawwal_sayyidi_qutb_e_madina", "islami_mahino_fazail")
                ),
                2 to SpecialDayEntry(
                    bn = "২রা শাওয়াল (শশ ঈদ): শাওয়ালের ৬টি সুন্নাত রোযার সূচনা",
                    ur = "2 شوال: شوال کے ۶ نفلی روزوں کا آغاز",
                    en = "2 Shawwal: Beginning of the 6 Sunnah fasts of Shawwal",
                    bookQuery = "শাওয়াল",
                    linkedBookIds = listOf("islami_mahino_fazail", "nafil_roza")
                ),
                4 to SpecialDayEntry(
                    bn = "৪ঠা শাওয়াল (উরস): গাযালীয়ে যামান হযরত আল্লামা সাইয়্যিদ আহমদ সাঈদ কাযমী ও হযরত আশরাফী বুযুর্গ রَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    ur = "4 شوال: عرس غزالی زماں سید احمد سعید کاظمی و اکابرینِ اہلِ سنت رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "4 Shawwal: Urs of Ghazali-e-Zaman Allama Ahmad Saeed Kazmi رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "কাযমী",
                    linkedBookIds = listOf("shawwal_faizan_e_allama_kazmi", "rabiul_akhir_faizan_e_alam_rabani_khachucvi"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত আল্লামা আহমদ সাঈদ কাযমী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                10 to SpecialDayEntry(
                    bn = "১০ই শাওয়াল (বিলাদত): মুজাদ্দিদে দ্বীন ও মিল্লাত ইমাম আহমদ রেযা খান رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ (১২৭২ হি.) — দরূদ ও ফাতিহা",
                    ur = "10 شوال: یومِ ولادت اعلیٰ حضرت امام احمد رضا خان رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "10 Shawwal: Wiladat of Ala Hazrat Imam Ahmad Raza Khan رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "আ'লা হযরত",
                    linkedBookIds = listOf("safar_aashiqon_ke_imam_seerat_e_aala_hazrat", "safar_tazkira_imam_ahmad"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "আ'লা হযরত ইমাম আহমদ রেযা খান رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                )
            ),
            defaultMonthNoteBn = "শাওয়াল মাসে সুন্নাত অনুযায়ী ৬টি নফল রোযা ও রমযানের নেক আমলগুলোর ধারাবাহিকতা বজায় রাখুন।",
            defaultMonthNoteUr = "شوال المکرم میں شوال کے 6 نفلی روزے اور نیکیوں پر استقامت اختیار کریں۔",
            defaultMonthNoteEn = "Shawwal: observe the 6 recommended fasts of Shawwal and stay consistent in good deeds.",
            defaultWaqtId = "fajr"
        ),
        11 to MonthFocus(
            collectionPrefixes = listOf("zilqad_", "islami_mahino_fazail", "bahar_e_shariat"),
            keywords = listOf("জিলকদ", "সদরুশ শরীআহ", "আমজাদ আলী", "হজ", "সফর", "তাওবা"),
            specialDays = mapOf(
                2 to SpecialDayEntry(
                    bn = "২রা জিলকদ (উরস): সদরুশ শরীআহ মুফতী আমজাদ আলী আ'যমী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ (‘বাহারে শরীয়ত’ রচয়িতা) — ফাতিহা ও ঈসালে সওয়াব",
                    ur = "2 ذوالقعدہ: عرس صدر الشریعہ مفتی امجد علی اعظمی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ (مصنفِ بہارِ شریعت)",
                    en = "2 Dhul Qi'dah: Urs of Sadrush Shariah Mufti Amjad Ali Azami (Author of Bahar-e-Shariat)",
                    bookQuery = "বাহারে শরীয়ত",
                    linkedBookIds = listOf("bahar_e_shariat_bn_vol1", "zilqad_mahnama_zul_qadah_1441_july_2020"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "সদরুশ শরীআহ মুফতী আমজাদ আলী আ'যমী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                12 to SpecialDayEntry(
                    bn = "১২ই জিলকদ (উরস): হযরত শায়খ নিযামুদ্দীন আওরঙ্গাবাদী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ঈসালে সওয়াব ও ফাতিহা",
                    ur = "12 ذوالقعدہ: عرس حضرت شیخ نظام الدین اورنگ آبادی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "12 Dhul Qi'dah: Urs of Hazrat Shaikh Nizamuddin Aurangabadi رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "জিলকদ",
                    linkedBookIds = listOf("zilqad_mahnama_zul_qadah_1441_july_2020", "islami_mahino_fazail"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত শায়খ নিযামুদ্দীন আওরঙ্গাবাদী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                ),
                30 to SpecialDayEntry(
                    bn = "৩০শে জিলকদ (উরস): রঈসুল মুতাকাল্লিমীন হযরত মাওলানা নকী আলী খান رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — ঈসালে সওয়াব",
                    ur = "30 ذوالقعدہ: عرس رئیس المتکلمین مولانا نقی علی خان رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    en = "30 Dhul Qi'dah: Urs of Allama Naqi Ali Khan رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                    bookQuery = "জিলকদ",
                    linkedBookIds = listOf("zilqad_mahnama_zul_qadah_1441_july_2020", "safar_tazkira_imam_ahmad"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত মাওলানা নকী আলী খান رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
                )
            ),
            defaultMonthNoteBn = "জিলকদ সম্মানিত হারাম মাসসমূহের একটি। গুনাহ থেকে বেঁচে থেকে তাওবা ও যিকিরে মন দিন।",
            defaultMonthNoteUr = "ذوالقعدہ حرمت والا مہینہ ہے، گناہوں سے بچیں اور توبہ و ذکر میں مشغول رہیں۔",
            defaultMonthNoteEn = "Sacred month of Dhul Qi'dah: guard against sins and keep heart busy in Dhikr.",
            defaultWaqtId = "zuhr"
        ),
        12 to MonthFocus(
            collectionPrefixes = listOf("zilhajj_", "faislon_wali_raat", "islami_mahino_fazail"),
            keywords = listOf("জিলহজ", "আরাফা", "কুরবানি", "কোরবানি", "তাকবীর", "হজ", "উসমান"),
            specialDays = mapOf(
                1 to SpecialDayEntry(
                    bn = "১লা জিলহজ: ফযীলতপূর্ণ দশকের সূচনা, তাকবীর ও নফল রোযার আমল",
                    ur = "یکم ذوالحجہ: عشرہ ذوالحجہ کا آغاز، تکبیر اور نفلی روزے",
                    en = "1 Dhul Hijjah: Beginning of the 10 blessed days, Takbir & fasting",
                    bookQuery = "জিলহজ",
                    linkedBookIds = listOf("zilhajj_zul_hijjah_tul_haram_kay_65_mazameen", "islami_mahino_fazail")
                ),
                8 to SpecialDayEntry(
                    bn = "৮ই জিলহজ (ইয়াওমে তারবিয়াহ): তাকবীর, রোযা ও জিকির",
                    ur = "8 ذوالحجہ (یومِ ترویہ): تکبیر، روزہ اور ذکر",
                    en = "8 Dhul Hijjah (Yaum-e-Tarwiyah): Takbir, fasting & Dhikr",
                    bookQuery = "হজ",
                    linkedBookIds = listOf("zilhajj_aasan_hajj", "zilhajj_hajj_o_umrah_aik_nazar_main")
                ),
                9 to SpecialDayEntry(
                    bn = "৯ই জিলহজ (ইয়াওমে আরাফা): আরাফার নফল রোযা, তাকবীরে তাশরীক ও কাবুলিয়াতের দোয়া",
                    ur = "9 ذوالحجہ (یومِ عرفہ): عرفہ کا روزہ اور تکبیراتِ تشریق",
                    en = "9 Dhul Hijjah (Day of Arafah): recommended fast & Takbir-e-Tashriq",
                    bookQuery = "আরাফা",
                    linkedBookIds = listOf("zilhajj_aasan_hajj", "zilhajj_zul_hijjah_tul_haram_kay_65_mazameen")
                ),
                10 to SpecialDayEntry(
                    bn = "১০ই জিলহজ (ঈদুল আযহা): তাকবীর, কুরবানী ও শুকরিয়ার আমল",
                    ur = "10 ذوالحجہ (عید الاضحیٰ): تکبیر، قربانی اور شکر",
                    en = "10 Dhul Hijjah (Eid-ul-Adha): Takbir, Qurbani & gratitude",
                    bookQuery = "কুরবানি",
                    linkedBookIds = listOf("zilhajj_qurbani_kay_fatawa", "zilhajj_qurbani_kiyon_kartay_hain")
                ),
                18 to SpecialDayEntry(
                    bn = "১৮ই জিলহজ: শাহাদাতে হযরত সাইয়্যিদুনা উসমান গণী رَضِيَ اللّٰهُ تَعَالَى عَنْهُ — ঈসালে সওয়াব ও ফাতিহা",
                    ur = "18 ذوالحجہ: یومِ شہادت حضرت سیدنا عثمان غنی رَضِيَ اللّٰهُ تَعَالَى عَنْهُ",
                    en = "18 Dhul Hijjah: Martyrdom of Hazrat Usman Ghani رَضِيَ اللّٰهُ تَعَالَى عَنْهُ",
                    bookQuery = "উসমান",
                    linkedBookIds = listOf("zilhajj_hazrat_e_usman_bhi_jannati_jannati", "panj_surah"),
                    isFatihaDay = true,
                    fatihaHonoreeBn = "হযরত উসমান গণী رَضِيَ اللّٰهُ تَعَالَى عَنْهُ"
                )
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

    data class HijriOccasionRecord(
        val month: Int,
        val day: Int,
        val headlineBn: String,
        val headlineUr: String,
        val headlineEn: String,
        val bookQuery: String,
        val linkedBookIds: List<String> = emptyList(),
        val isFatihaDay: Boolean = false,
        val fatihaNoteBn: String = "",
        val fatihaNoteUr: String = "",
        val fatihaNoteEn: String = ""
    ) {
        fun headlineFor(lang: AppLanguage): String = when (lang) {
            AppLanguage.URDU -> headlineUr
            AppLanguage.ENGLISH -> headlineEn
            AppLanguage.BANGLA -> headlineBn
        }

        fun fatihaFor(lang: AppLanguage): String = when (lang) {
            AppLanguage.URDU -> fatihaNoteUr
            AppLanguage.ENGLISH -> fatihaNoteEn
            AppLanguage.BANGLA -> fatihaNoteBn
        }

        fun dateLabel(lang: AppLanguage): String {
            val d = HijriDate(year = 1447, month = month.coerceIn(1, 12), day = day)
            return "${formatDigits(day, lang)} ${d.monthName(lang)}"
        }
    }

    fun specialBannerForDate(hijri: HijriDate, lang: AppLanguage): String? {
        val entry = monthFocusMap[hijri.month]?.specialDays?.get(hijri.day)
        if (entry != null) return entry.forLang(lang)
        return HijriDateHelper.specialIslamicDayNote(hijri, lang)
    }

    data class ShajraLinkedBookRef(
        val collectionId: String,
        val labelBn: String,
        val labelUr: String,
        val labelEn: String
    ) {
        fun labelFor(lang: AppLanguage): String = when (lang) {
            AppLanguage.URDU -> labelUr
            AppLanguage.ENGLISH -> labelEn
            AppLanguage.BANGLA -> labelBn
        }
    }

    val shajraLinkedBooks: List<ShajraLinkedBookRef> = listOf(
        ShajraLinkedBookRef(
            collectionId = "ramadan_karamaat_e_sher_e_khuda",
            labelBn = "হযরত মওলা আলী رَضِيَ اللّٰهُ تَعَالَى عَنْهُ — কারামাতে শেরে খোদা",
            labelUr = "حضرت مولا علی رَضِيَ اللّٰهُ تَعَالَى عَنْهُ — کراماتِ شیرِ خدا",
            labelEn = "Hazrat Maula Ali — Karamaat-e-Sher-e-Khuda"
        ),
        ShajraLinkedBookRef(
            collectionId = "muharram_imam_hussain",
            labelBn = "ইমাম হুসাইন رَضِيَ اللّٰهُ تَعَالَى عَنْهُ — কারবালার ঘটনাবলী",
            labelUr = "امام حسین رَضِيَ اللّٰهُ تَعَالَى عَنْهُ — واقعاتِ کربلا",
            labelEn = "Imam Husain — Events of Karbala"
        ),
        ShajraLinkedBookRef(
            collectionId = "rabiul_akhir_ghaus_e_pak_kay_halaat",
            labelBn = "গাউসুল আযম বড়পীর رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — জীবনী ও হালত",
            labelUr = "غوثِ اعظم دستگیر رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — حالات و مناقب",
            labelEn = "Ghaus-e-Azam — Biography & Virtues"
        ),
        ShajraLinkedBookRef(
            collectionId = "rabiul_akhir_faizan_e_ghous_e_azam",
            labelBn = "ফয়যানে গাউসুল আযম رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
            labelUr = "فیضانِ غوثِ اعظم رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
            labelEn = "Faizan-e-Ghaus-e-Azam"
        ),
        ShajraLinkedBookRef(
            collectionId = "safar_aashiqon_ke_imam_seerat_e_aala_hazrat",
            labelBn = "আ'লা হযরত ইমাম আহমদ রেযা رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — সীরাত",
            labelUr = "اعلیٰ حضرت امام احمد رضا رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ — سیرت",
            labelEn = "Ala Hazrat Imam Ahmad Raza — Seerah"
        ),
        ShajraLinkedBookRef(
            collectionId = "shawwal_sayyidi_qutb_e_madina",
            labelBn = "সাইয়্যিদী কুতবে মদীনা رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
            labelUr = "سیدی قطبِ مدینہ رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
            labelEn = "Sayyidi Qutb-e-Madina"
        ),
        ShajraLinkedBookRef(
            collectionId = "ramadan_taruf_e_ameer_e_ahlesunnat",
            labelBn = "আমীরে আহলে সুন্নাত — পরিচিতি ও খেদমত",
            labelUr = "امیرِ اہلِ سنت — تعارف اور خدمات",
            labelEn = "Ameer-e-Ahl-e-Sunnat — Introduction"
        )
    )

    fun allYearOccasions(): List<HijriOccasionRecord> = buildList {
        for (m in 1..12) {
            val focus = monthFocusMap[m] ?: continue
            focus.specialDays.entries.sortedBy { it.key }.forEach { (day, entry) ->
                add(
                    HijriOccasionRecord(
                        month = m,
                        day = day,
                        headlineBn = entry.bn,
                        headlineUr = entry.ur,
                        headlineEn = entry.en,
                        bookQuery = entry.bookQuery.ifBlank { focus.keywords.firstOrNull().orEmpty() },
                        linkedBookIds = entry.linkedBookIds,
                        isFatihaDay = entry.isFatihaDay,
                        fatihaNoteBn = entry.fatihaGuidanceFor(AppLanguage.BANGLA),
                        fatihaNoteUr = entry.fatihaGuidanceFor(AppLanguage.URDU),
                        fatihaNoteEn = entry.fatihaGuidanceFor(AppLanguage.ENGLISH)
                    )
                )
            }
        }
    }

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
        candidateItems: List<RuhaniIlajItem> = catalog.items,
        isExcusedPause: Boolean = settings.userGenderMode == com.example.data.model.UserGenderMode.FEMALE &&
            settings.sistersPrivateLog.pauseActive
    ): HijriDateAmalPlan {
        val hijri = HijriDateHelper.fromSettings(settings, calendar)
        return buildPlanForHijriDate(
            hijri = hijri,
            catalog = catalog,
            language = language,
            calendar = calendar,
            isTomorrow = isTomorrow,
            candidateItems = candidateItems,
            isExcusedPause = isExcusedPause
        )
    }

    fun buildPlanForHijriDate(
        hijri: HijriDate,
        catalog: RuhaniIlajCatalog,
        language: AppLanguage,
        calendar: Calendar = Calendar.getInstance(),
        isTomorrow: Boolean = false,
        candidateItems: List<RuhaniIlajItem> = catalog.items,
        isExcusedPause: Boolean = false
    ): HijriDateAmalPlan {
        val focus = monthFocusMap[hijri.month] ?: monthFocusMap.getValue(1)
        val formattedDate = hijri.formatted(language)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val isAyyamBeed = hijri.day in 13..15
        val isFriday = dayOfWeek == Calendar.FRIDAY
        val isMonOrThu = dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY
        val specialEntry = focus.specialDays[hijri.day]
        val isSpecialOccasion = specialEntry != null || (hijri.day in 13..15)
        val fatihaNote = specialEntry?.fatihaGuidanceFor(language).orEmpty()

        val headline = buildString {
            val prefix = when (language) {
                AppLanguage.BANGLA -> if (isTomorrow) "আগামীকাল ($formattedDate)" else "আজ ($formattedDate)"
                AppLanguage.URDU -> if (isTomorrow) "کل ($formattedDate)" else "آج ($formattedDate)"
                AppLanguage.ENGLISH -> if (isTomorrow) "Tomorrow ($formattedDate)" else "Today ($formattedDate)"
            }
            append(prefix)
            when {
                specialEntry != null -> append(": ").append(specialEntry.forLang(language))
                isAyyamBeed && !isExcusedPause -> append(
                    when (language) {
                        AppLanguage.BANGLA -> ": আইয়ামে বীয, সুন্নাত রোযা ও দোয়ার দিন"
                        AppLanguage.URDU -> ": ایامِ بیض، نفلی روزے اور دعا کا دن"
                        AppLanguage.ENGLISH -> ": Ayyam al-Beed recommended fast & dua"
                    }
                )
                isAyyamBeed && isExcusedPause -> append(
                    when (language) {
                        AppLanguage.BANGLA -> ": আইয়ামে বীয — যিকির, দরূদ ও দোয়ার দিন"
                        AppLanguage.URDU -> ": ایامِ بیض — ذکر، درود اور دعا کا دن"
                        AppLanguage.ENGLISH -> ": Ayyam al-Beed — Zikr, Durood & Dua"
                    }
                )
                isFriday -> append(
                    when (language) {
                        AppLanguage.BANGLA -> ": পবিত্র জুমআবার, দরূদ ও সূরা কাহাফ"
                        AppLanguage.URDU -> ": جمعۃ المبارک، درود شریف اور سورۂ کہف"
                        AppLanguage.ENGLISH -> ": Blessed Jumu'ah — Durood & Surah Al-Kahf"
                    }
                )
                isMonOrThu && !isExcusedPause -> append(
                    when (language) {
                        AppLanguage.BANGLA -> ": সুন্নাত আমল ও নফল রোযার বরকতময় দিন"
                        AppLanguage.URDU -> ": مسنون عمل اور نفلی روزے کا بابرکت دن"
                        AppLanguage.ENGLISH -> ": Sunnah deeds & optional fasting day"
                    }
                )
                isMonOrThu -> append(
                    when (language) {
                        AppLanguage.BANGLA -> ": দরূদ, যিকির ও বরকতময় সুন্নাত দিন"
                        AppLanguage.URDU -> ": درود، ذکر اور بابرکت مسنون دن"
                        AppLanguage.ENGLISH -> ": Blessed Sunnah day — Zikr & Durood"
                    }
                )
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
            if (isAyyamBeed && !isExcusedPause) {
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
            isAyyamBeed = isAyyamBeed,
            linkedBookIds = specialEntry?.linkedBookIds.orEmpty()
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

        val bookQuery = specialEntry?.bookQuery?.takeIf { it.isNotBlank() }
            ?: focus.keywords.firstOrNull().orEmpty()

        return HijriDateAmalPlan(
            hijriDate = hijri,
            isTomorrow = isTomorrow,
            formattedDate = formattedDate,
            headline = headline,
            summary = summary,
            recommendedItems = matchedItems,
            suggestedWaqtId = waqt,
            sourceBooksLabel = distinctSources,
            isSpecialOccasion = isSpecialOccasion,
            suggestedBookQuery = bookQuery,
            linkedBookIds = specialEntry?.linkedBookIds.orEmpty(),
            isFatihaDay = specialEntry?.isFatihaDay == true,
            fatihaNote = fatihaNote
        )
    }

    private fun pickBookAmals(
        candidateItems: List<RuhaniIlajItem>,
        hijri: HijriDate,
        focus: MonthFocus,
        isFriday: Boolean,
        isAyyamBeed: Boolean,
        linkedBookIds: List<String> = emptyList()
    ): List<RuhaniIlajItem> {
        if (candidateItems.isEmpty()) return emptyList()

        val monthNameBn = hijri.monthName(AppLanguage.BANGLA)
        val dayStrBn = formatDigits(hijri.day, AppLanguage.BANGLA)
        val dayStrAscii = hijri.day.toString()
        val linkedSet = linkedBookIds.toSet()

        val scored = candidateItems.mapNotNull { item ->
            var score = 0
            val cid = item.collectionId.lowercase()

            // Direct exact occasion book boost
            if (cid in linkedSet) {
                score += 90
            }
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
