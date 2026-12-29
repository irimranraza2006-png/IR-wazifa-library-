package com.example.util

import android.content.Context
import android.util.Log

import com.example.data.model.IslamicQuizQuestion
import com.example.data.model.QuizTopic
import com.example.data.model.TaharahKitabBank
import com.example.data.model.UserGenderMode
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class AdminQuizItem(
    val id: String,
    val dateKey: String,
    val topic: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val createdBy: String = "",
    val createdAt: String = ""
) {
    fun toIslamicQuizQuestion(): IslamicQuizQuestion = IslamicQuizQuestion(
        id = id,
        questionBn = question,
        optionsBn = options,
        correctIndex = correctIndex.coerceIn(0, (options.size - 1).coerceAtLeast(0)),
        explanationBn = explanation
    )
}

data class QuizSubmissionItem(
    val timestamp: String,
    val name: String,
    val email: String,
    val districtThana: String,
    val quizDate: String,
    val score: Int,
    val totalQuestions: Int,
    val answersSummary: String
)

data class QuizSourceReference(
    val bookCitation: String,
    val searchQuery: String
)

data class AmalPeriodStats(
    val today: Int = 0,
    val weekly: Int = 0,
    val monthly: Int = 0,
    val allTime: Int = 0
)

object DailyQuizEngine {
    fun todayDateKey(nowMs: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(nowMs))

    fun currentMonthKey(nowMs: Long = System.currentTimeMillis()): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date(nowMs))

    /**
     * Computes exact Daily, Weekly (last 7 days inclusive), Monthly (current yyyy-MM), and All-Time Amal totals
     * from the stored dailyAmalHistory map ("yyyy-MM-dd" -> completedCount).
     */
    fun computePeriodAmalScores(
        history: Map<String, Int>,
        todayKey: String = todayDateKey()
    ): AmalPeriodStats {
        if (history.isEmpty()) return AmalPeriodStats()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        runCatching { sdf.parse(todayKey)?.let { cal.time = it } }
            .onFailure { err -> Log.w("DailyQuizEngine", "Failed to parse date key: $todayKey", err) }
        val weekKeys = buildSet {
            for (offset in 0..6) {
                val c = cal.clone() as Calendar
                c.add(Calendar.DAY_OF_YEAR, -offset)
                add(sdf.format(c.time))
            }
        }
        val monthPrefix = todayKey.take(7)
        val today = history[todayKey]?.coerceAtLeast(0) ?: 0
        val weekly = weekKeys.sumOf { history[it]?.coerceAtLeast(0) ?: 0 }
        val monthly = history.entries
            .filter { it.key.startsWith(monthPrefix) }
            .sumOf { it.value.coerceAtLeast(0) }
        val allTime = history.values.sumOf { it.coerceAtLeast(0) }
        return AmalPeriodStats(
            today = today,
            weekly = weekly,
            monthly = monthly,
            allTime = allTime
        )
    }

    /**
     * Authentic Ahl-e-Sunnat wal Jamaat daily occasion & Seerah knowledge bank
     * complementing the Hanafi fiqh bank so daily quizzes feel fresh and rich every day.
     */
    private val occasionAndHeritageBank: List<IslamicQuizQuestion> = listOf(
        IslamicQuizQuestion(
            id = "occ_rajab_13_ali",
            questionBn = "হযরত সাইয়্যিদুনা মওলা আলী كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم-এর পবিত্র বিলাদত কোন হিজরি তারিখে?",
            optionsBn = listOf("১৩ই রজব", "১২ই রবিউল আউয়াল", "১১ই রবিউস সানি", "১০ই মুহাররম"),
            correctIndex = 0,
            explanationBn = "হযরত মওলা আলী كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم ১৩ই রজব পবিত্র কাবা শরীফের অভ্যন্তরে জন্মগ্রহণ করেন।",
            questionUr = "حضرت سیدنا مولا علی كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم کی ولادتِ باسعادت کس ہجری تاریخ کو ہوئی؟",
            optionsUr = listOf("13 رجب", "12 ربیع الاول", "11 ربیع الثانی", "10 محرم"),
            explanationUr = "حضرت مولا علی كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم کی ولادت 13 رجب کو خانہ کعبہ کے اندر ہوئی۔",
            questionEn = "On which Hijri date was Hazrat Maula Ali كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم born?",
            optionsEn = listOf("13 Rajab", "12 Rabi al-Awwal", "11 Rabi al-Thani", "10 Muharram"),
            explanationEn = "Hazrat Maula Ali كَرَّمَ اللّٰهُ وَجْهَهُ الْكَرِيْم was born on 13 Rajab inside the Holy Kaaba."
        ),
        IslamicQuizQuestion(
            id = "occ_rabi_awwal_12",
            questionBn = "ঈদে মিলাদুন্নবী ﷺ কোন তারিখে পালন করা হয়?",
            optionsBn = listOf("১০ই মুহাররম", "১২ই রবিউল আউয়াল", "১৫ই শাবান", "২৭শে রজব"),
            correctIndex = 1,
            explanationBn = "আহলে সুন্নাত ওয়াল জামাআতের নিকট ১২ই রবিউল আউয়াল প্রিয় নবী ﷺ-এর পবিত্র বিলাদতের বরকতময় দিন।",
            questionUr = "عید میلاد النبی ﷺ کس تاریخ کو منائی جاتی ہے؟",
            optionsUr = listOf("10 محرم", "12 ربیع الاول", "15 شعبان", "27 رجب"),
            explanationUr = "اہل سنت و جماعت کے نزدیک 12 ربیع الاول نبی کریم ﷺ کی ولادت کا بابرکت دن ہے۔",
            questionEn = "On which Hijri date is Eid-e-Milad-un-Nabi ﷺ observed?",
            optionsEn = listOf("10 Muharram", "12 Rabi al-Awwal", "15 Sha'ban", "27 Rajab"),
            explanationEn = "In Ahl-e-Sunnat tradition, 12 Rabi al-Awwal marks the blessed birth of the Prophet ﷺ."
        ),
        IslamicQuizQuestion(
            id = "occ_rabi_akhir_11",
            questionBn = "ফাতেহা-ই-ইয়াযদাহম বা গিয়ারভী শরীফ কোন বুযুর্গের স্মরণে পালন করা হয়?",
            optionsBn = listOf(
                "খাজা গরীব নওয়ায رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                "ইমাম আযম আবু হানীফা رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                "গাউসুল আযম বড়পীর আব্দুল কাদির জিলানী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                "আ'লা হযরত رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
            ),
            correctIndex = 2,
            explanationBn = "১১ই রবিউস সানি গাউসুল আযম হযরত শায়খ আব্দুল কাদির জিলানী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ-এর স্মরণে ঈসালে সওয়াব করা হয়।",
            questionUr = "گیارہویں شریف کس بزرگ کی یاد میں منائی جاتی ہے؟",
            optionsUr = listOf(
                "خواجہ غریب نواز رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                "امام اعظم ابو حنیفہ رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                "غوث اعظم عبد القادر جیلانی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ",
                "اعلیٰ حضرت رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ"
            ),
            explanationUr = "11 ربیع الثانی کو غوثِ اعظم حضرت شیخ عبد القادر جیلانی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ کے لیے ایصالِ ثواب کیا جاتا ہے۔",
            questionEn = "Gyarween Sharif (Fatihah-e-Yazdaham) honors which great scholar and saint?",
            optionsEn = listOf("Khwaja Gharib Nawaz", "Imam Abu Hanifa", "Ghaus-e-Azam Abdul Qadir Jilani", "Ala Hazrat"),
            explanationEn = "On 11 Rabi al-Thani, Isal-e-Sawab is offered in remembrance of Shaykh Abdul Qadir Jilani رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ."
        ),
        IslamicQuizQuestion(
            id = "occ_safar_25_ala_hazrat",
            questionBn = "আ'লা হযরত ইমাম আহমদ রেযা খান বেরলভী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ-এর পবিত্র ওরস কবে?",
            optionsBn = listOf("৬ই রজব", "২৫শে সফর", "১লা শাওয়াল", "১৮ই জিলহজ"),
            correctIndex = 1,
            explanationBn = "মুজাদ্দিদে দ্বীন ও মিল্লাত আ'লা হযরত ইমাম আহমদ রেযা খান رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ-এর ওরস ২৫শে সফর।",
            questionUr = "اعلیٰ حضرت امام احمد رضا خان بریلوی رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ کا عرس کب ہوتا ہے؟",
            optionsUr = listOf("6 رجب", "25 صفر", "یکم شوال", "18 ذوالحجہ"),
            explanationUr = "مجددِ دین و ملت اعلیٰ حضرت امام احمد رضا خان رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ کا عرس 25 صفر کو ہے۔",
            questionEn = "When is the Urs of Ala Hazrat Imam Ahmad Raza Khan رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ?",
            optionsEn = listOf("6 Rajab", "25 Safar", "1 Shawwal", "18 Dhul Hijjah"),
            explanationEn = "The Urs of Ala Hazrat Imam Ahmad Raza Khan رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ is observed on 25 Safar."
        ),
        IslamicQuizQuestion(
            id = "occ_rajab_6_khwaja",
            questionBn = "খাজা গরীব নওয়ায হযরত মুঈনুদ্দীন চিশতী আজমেরী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ-এর ওরস কোন তারিখে?",
            optionsBn = listOf("৬ই রজব", "১৩ই রজব", "২৫শে সফর", "১৫ই শাবান"),
            correctIndex = 0,
            explanationBn = "সুলতানুল হিন্দ খাজা গরীব নওয়ায رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ-এর পবিত্র ওরস ৬ই রজব অনুষ্ঠিত হয়।",
            questionUr = "خواجہ غریب نواز معین الدین چشتی اجمیری رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ کا عرس کس تاریخ کو ہے؟",
            optionsUr = listOf("6 رجب", "13 رجب", "25 صفر", "15 شعبان"),
            explanationUr = "سلطان الہند خواجہ غریب نواز رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ کا عرس مبارک 6 رجب کو ہوتا ہے۔",
            questionEn = "On which date is the Urs of Khwaja Gharib Nawaz Mu'inuddin Chishti رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ?",
            optionsEn = listOf("6 Rajab", "13 Rajab", "25 Safar", "15 Sha'ban"),
            explanationEn = "The Urs of Khwaja Gharib Nawaz رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ is observed on 6 Rajab."
        ),
        IslamicQuizQuestion(
            id = "occ_muharram_10_ashura",
            questionBn = "১০ই মুহাররম (আশুরার দিন) নিচের কোন রোযা সুন্নাত?",
            optionsBn = listOf("শুধু ১০ই মুহাররম", "৯ ও ১০ই অথবা ১০ ও ১১ই মুহাররম", "পুরো মুহাররম মাস", "কোনো রোযা নেই"),
            correctIndex = 1,
            explanationBn = "আশুরার রোযার সাথে ৯ই বা ১১ই মুহাররম মিলিয়ে মোট দুটি রোযা রাখা সুন্নাত।",
            questionUr = "عاشورہ کے موقع پر کون سا روزہ رکھنا مسنون ہے؟",
            optionsUr = listOf("صرف 10 محرم", "9 اور 10 یا 10 اور 11 محرم", "پورا محرم", "کوئی روزہ نہیں"),
            explanationUr = "10 محرم کے ساتھ 9 یا 11 محرم کا روزہ ملا کر کل دو روزے رکھنا سنت ہے۔",
            questionEn = "Which fasting combination is Sunnah for Ashura (10 Muharram)?",
            optionsEn = listOf("Only 10 Muharram", "9 & 10, or 10 & 11 Muharram", "The entire month", "No fast"),
            explanationEn = "It is Sunnah to pair the fast of 10 Muharram with either the 9th or 11th of Muharram."
        ),
        IslamicQuizQuestion(
            id = "occ_ayyam_beed",
            questionBn = "প্রতি হিজরি মাসে 'আইয়ামে বীয'-এর সুন্নাত রোযা কোন তিন তারিখে?",
            optionsBn = listOf("১, ২, ৩ তারিখ", "১০, ১১, ১২ তারিখ", "১৩, ১৪, ১৫ তারিখ", "২৭, ২৮, ২৯ তারিখ"),
            correctIndex = 2,
            explanationBn = "প্রতি চান্দ্র মাসের ১৩, ১৪ ও ১৫ তারিখকে আইয়ামে বীয বলা হয়; এ তিন দিন নফল রোযা রাখা মুস্তাহাব ও সুন্নাত।",
            questionUr = "ہر قمری مہینے میں ایامِ بیض کے نفلی روزے کن تین تاریخوں کو ہوتے ہیں؟",
            optionsUr = listOf("1، 2، 3", "10، 11، 12", "13، 14، 15", "27، 28، 29"),
            explanationUr = "ہر قمری مہینے کی 13، 14 اور 15 تاریخ کو ایامِ بیض کہا جاتا ہے، جن کے روزے مستحب ہیں۔",
            questionEn = "Which three days of every Hijri month are Ayyam al-Beed recommended fasts?",
            optionsEn = listOf("1st, 2nd, 3rd", "10th, 11th, 12th", "13th, 14th, 15th", "27th, 28th, 29th"),
            explanationEn = "The 13th, 14th, and 15th of each lunar month are Ayyam al-Beed, recommended for voluntary fasting."
        ),
        IslamicQuizQuestion(
            id = "occ_juma_kahf",
            questionBn = "পবিত্র জুমুআর দিনে কোন সূরা তিলাওয়াত করলে দুই জুমুআর মধ্যবর্তী সময় নূর দ্বারা আলোকিত হয়?",
            optionsBn = listOf("সূরা ইয়াসীন", "সূরা কাহাফ", "সূরা মুলক", "সূরা ওয়াকিয়া"),
            correctIndex = 1,
            explanationBn = "হাদীস শরীফে রয়েছে, যে ব্যক্তি জুমুআর দিনে সূরা কাহাফ তিলাওয়াত করবে তার জন্য দুই জুমুআর মাঝে নূর চমকাবে।",
            questionUr = "جمعہ کے دن کون سی سورہ پڑھنے سے دو جمعوں کے درمیان نور روشن ہوتا ہے؟",
            optionsUr = listOf("سورہ یٰسین", "سورہ کہف", "سورہ ملک", "سورہ واقعہ"),
            explanationUr = "حدیث میں ہے کہ جمعہ کے دن سورہ کہف پڑھنے والے کے لیے دو جمعوں کے درمیان نور رہتا ہے۔",
            questionEn = "Which Surah recited on Friday illuminates the time between two Fridays?",
            optionsEn = listOf("Surah Yasin", "Surah Al-Kahf", "Surah Al-Mulk", "Surah Al-Waqiah"),
            explanationEn = "Reciting Surah Al-Kahf on Friday brings spiritual light until the next Friday."
        ),
        IslamicQuizQuestion(
            id = "occ_shaban_15_barat",
            questionBn = "১৫ই শাবান দিবাগত রাতকে কী বলা হয়?",
            optionsBn = listOf("লাইলাতুল কদর", "শবে মিরাজ", "শবে বরাত (লাইলাতুল বারাআত)", "শবে জুমআ"),
            correctIndex = 2,
            explanationBn = "১৪ই শাবান সূর্যাস্তের পর ১৫ই শাবানের রাত হলো বরকতময় শবে বরাত, ক্ষমা ও দোয়া কবুলের বিশেষ রাত।",
            questionUr = "15 شعبان کی رات کو کیا کہا جاتا ہے؟",
            optionsUr = listOf("لیلۃ القدر", "شب معراج", "شب برات", "شب جمعہ"),
            explanationUr = "15 شعبان کی رات مغفرت اور دعاؤں کی قبولیت کی بابرکت رات ہے۔",
            questionEn = "What is the blessed night preceding 15 Sha'ban known as?",
            optionsEn = listOf("Laylatul Qadr", "Shab-e-Miraj", "Shab-e-Barat", "Shab-e-Jumuah"),
            explanationEn = "The night of 15 Sha'ban is Shab-e-Barat, a night of mercy, forgiveness, and supplication."
        ),
        IslamicQuizQuestion(
            id = "occ_rajab_27_meraj",
            questionBn = "প্রিয় নবী ﷺ-এর পবিত্র ইসরা ও মিরাজ কোন হিজরি তারিখে সংঘটিত হয়?",
            optionsBn = listOf("২৭শে রজব", "১৫ই শাবান", "২৭শে রমযান", "১২ই রবিউল আউয়াল"),
            correctIndex = 0,
            explanationBn = "প্রসিদ্ধ বর্ণনা অনুযায়ী ২৭শে রজব দিবাগত রাতে প্রিয় নবী ﷺ মিরাজে গমন করেন এবং পাঁচ ওয়াক্ত নামাজ ফরয হয়।",
            questionUr = "واقعہ معراج شریف کس ہجری تاریخ کو پیش آیا؟",
            optionsUr = listOf("27 رجب", "15 شعبان", "27 رمضان", "12 ربیع الاول"),
            explanationUr = "مشہور روایت کے مطابق 27 رجب کی شب معراج شریف پیش آئی اور پانچ نمازیں فرض ہوئیں۔",
            questionEn = "On which Hijri date is Shab-e-Miraj commemorated?",
            optionsEn = listOf("27 Rajab", "15 Sha'ban", "27 Ramadan", "12 Rabi al-Awwal"),
            explanationEn = "Shab-e-Miraj is commemorated on the night of 27 Rajab, when the five daily prayers were gifted."
        ),
        IslamicQuizQuestion(
            id = "occ_monday_thursday_fast",
            questionBn = "সপ্তাহের কোন দুটি দিনে নফল রোযা রাখা নবী কারীম ﷺ-এর প্রিয় সুন্নাত?",
            optionsBn = listOf("রবি ও মঙ্গলবার", "সোম ও বৃহস্পতিবার", "মঙ্গল ও শুক্রবার", "শনি ও রবিবার"),
            correctIndex = 1,
            explanationBn = "প্রতি সপ্তাহের সোমবার ও বৃহস্পতিবার বান্দার আমল আল্লাহর দরবারে পেশ করা হয়, তাই এই দুদিন রোযা রাখা সুন্নাত।",
            questionUr = "ہفتے کے کن دو دنوں میں نفلی روزہ رکھنا سنت ہے؟",
            optionsUr = listOf("اتوار اور منگل", "پیر اور جمعرات", "منگل اور جمعہ", "ہفتہ اور اتوار"),
            explanationUr = "پیر اور جمعرات کو بندے کے اعمال اللہ تعالیٰ کے حضور پیش کیے جاتے ہیں۔",
            questionEn = "Which two weekdays are Sunnah for voluntary fasting?",
            optionsEn = listOf("Sunday & Tuesday", "Monday & Thursday", "Tuesday & Friday", "Saturday & Sunday"),
            explanationEn = "Deeds are presented on Mondays and Thursdays, making fasting on these two days Sunnah."
        ),
        IslamicQuizQuestion(
            id = "occ_zilhajj_arafah",
            questionBn = "হাজি নন এমন ব্যক্তিদের জন্য কোন তারিখের রোযা এক বছর পূর্বের ও এক বছর পরের গুনাহ মাফের কারণ?",
            optionsBn = listOf("৯ই জিলহজ (আরাফার দিন)", "১লা শাওয়াল", "১১ই জিলহজ", "১৩ই জিলহজ"),
            correctIndex = 0,
            explanationBn = "হাদীস শরীফে এসেছে, ৯ই জিলহজের রোযা (যারা হজে নেই তাদের জন্য) পূর্বের ও পরের এক বছরের গুনাহের কাফফারা।",
            questionUr = "غیر حاجیوں کے لیے کس دن کا روزہ دو سال کے گناہوں کا کفارہ ہے؟",
            optionsUr = listOf("9 ذوالحجہ (یومِ عرفہ)", "یکم شوال", "11 ذوالحجہ", "13 ذوالحجہ"),
            explanationUr = "یوم عرفہ (9 ذوالحجہ) کا روزہ ایک سال پہلے اور ایک سال بعد کے گناہوں کا کفارہ ہے۔",
            questionEn = "For non-pilgrims, fasting on which date expiates two years of minor sins?",
            optionsEn = listOf("9 Dhul Hijjah (Day of Arafah)", "1 Shawwal", "11 Dhul Hijjah", "13 Dhul Hijjah"),
            explanationEn = "Fasting on the Day of Arafah (9 Dhul Hijjah) expiates sins of the previous and coming year."
        ),
        IslamicQuizQuestion(
            id = "occ_shawwal_six",
            questionBn = "রমযানের ফরয রোযার পর শাওয়াল মাসে কয়টি নফল রোযা রাখলে সারাবছর রোযা রাখার সওয়াব পাওয়া যায়?",
            optionsBn = listOf("৩টি", "৬টি", "১০টি", "১২টি"),
            correctIndex = 1,
            explanationBn = "হাদীস শরীফে এসেছে, রমযানের রোযার পর শাওয়ালের ৬টি রোযা রাখা সারা বছর রোযা রাখার সমান সওয়াব।",
            questionUr = "رمضان کے بعد شوال کے کتنے نفلی روزے سال بھر کے روزوں کا ثواب رکھتے ہیں؟",
            optionsUr = listOf("3 روزے", "6 روزے", "10 روزے", "12 روزے"),
            explanationUr = "رمضان کے بعد شوال کے 6 روزے رکھنا سال بھر روزے رکھنے کے برابر ہے۔",
            questionEn = "Fasting how many voluntary days in Shawwal after Ramadan equals a full year of fasting?",
            optionsEn = listOf("3 days", "6 days", "10 days", "12 days"),
            explanationEn = "Pairing Ramadan with 6 fasts of Shawwal carries the reward of fasting the entire year."
        ),
        IslamicQuizQuestion(
            id = "occ_surah_mulk_night",
            questionBn = "প্রতিদিন রাতে ঘুমানোর আগে কোন সূরা পাঠ করলে কবরের আযাব থেকে নিরাপত্তা মেলে?",
            optionsBn = listOf("সূরা মুলক", "সূরা কাউসার", "সূরা ফীল", "সূরা কদর"),
            correctIndex = 0,
            explanationBn = "হাদীস শরীফে সূরা মুলককে 'মানিআহ' (কবরের আযাব থেকে প্রতিরোধকারী) বলা হয়েছে।",
            questionUr = "رات کو سونے سے پہلے کون سی سورہ پڑھنا عذابِ قبر سے بچاؤ کا ذریعہ ہے؟",
            optionsUr = listOf("سورہ ملک", "سورہ کوثر", "سورہ فیل", "سورہ قدر"),
            explanationUr = "حدیث میں سورہ ملک کو عذابِ قبر سے روکنے والی سورہ فرمایا گیا ہے۔",
            questionEn = "Which Surah recited nightly protects against the punishment of the grave?",
            optionsEn = listOf("Surah Al-Mulk", "Surah Al-Kawthar", "Surah Al-Fil", "Surah Al-Qadr"),
            explanationEn = "Surah Al-Mulk intercedes for its reader and protects from the punishment of the grave."
        ),
        IslamicQuizQuestion(
            id = "occ_tahajjud_virtue",
            questionBn = "ফরয নামাজের পর সর্বোত্তম নামাজ কোনটি?",
            optionsBn = listOf("ইশরাক", "চাশত", "তাহাজ্জুদ (রাতের নামাজ)", "আওয়াবীন"),
            correctIndex = 2,
            explanationBn = "সহীহ হাদীসে রয়েছে: ফরয নামাজের পর সর্বোত্তম নামাজ হলো রাতের শেষাংশের তাহাজ্জুদ নামাজ।",
            questionUr = "فرض نمازوں کے بعد سب سے افضل نماز کون سی ہے؟",
            optionsUr = listOf("اشراق", "چاشت", "تہجد (رات کی نماز)", "اوابین"),
            explanationUr = "صحیح حدیث کے مطابق فرائض کے بعد سب سے افضل نماز تہجد ہے۔",
            questionEn = "Which prayer is the most virtuous after the obligatory daily prayers?",
            optionsEn = listOf("Ishraq", "Duha (Chasht)", "Tahajjud (Night prayer)", "Awwabin"),
            explanationEn = "Authentic Hadith affirms that the night prayer (Tahajjud) is the best prayer after Fard."
        ),
        IslamicQuizQuestion(
            id = "occ_ramadan_qadr",
            questionBn = "পবিত্র লাইলাতুল কদর সাধারণত রমযানের কোন রাতগুলোতে অনুসন্ধান করতে বলা হয়েছে?",
            optionsBn = listOf("প্রথম ১০ দিনের জোড় রাত", "শেষ ১০ দিনের বেজোড় রাত", "মাঝের ১০ দিনের সব রাত", "শুধু ১ম রাত"),
            correctIndex = 1,
            explanationBn = "রমযানের শেষ দশকের বেজোড় রাতসমূহে (২১, ২৩, ২৫, ২৭, ২৯) লাইলাতুল কদর তালাশ করার নির্দেশ রয়েছে।",
            questionUr = "لیلۃ القدر کو رمضان کے کن راتوں میں تلاش کرنے کا حکم ہے؟",
            optionsUr = listOf("پہلے عشرے کی جفت راتیں", "آخری عشرے کی طاق راتیں", "درمیانی عشرہ", "صرف پہلی رات"),
            explanationUr = "رمضان کے آخری عشرے کی طاق راتوں میں لیلۃ القدر تلاش کرنی چاہیے۔",
            questionEn = "When are believers instructed to seek Laylatul Qadr in Ramadan?",
            optionsEn = listOf("Even nights of first 10", "Odd nights of last 10", "All nights of middle 10", "Only the 1st night"),
            explanationEn = "Seek Laylatul Qadr in the odd nights of the last ten days of Ramadan."
        ),
        IslamicQuizQuestion(
            id = "occ_durood_reward",
            questionBn = "নবী কারীম ﷺ-এর উপর একবার দরূদ শরীফ পাঠ করলে আল্লাহ তাআলা কয়টি রহমত নাযিল করেন?",
            optionsBn = listOf("৩টি", "৭টি", "১০টি", "৫টি"),
            correctIndex = 2,
            explanationBn = "সহীহ মুসলিমের হাদীস: যে আমার উপর একবার দরূদ পাঠ করে, আল্লাহ তাআলা তার উপর ১০টি রহমত নাযিল করেন।",
            questionUr = "نبی کریم ﷺ پر ایک بار درود پڑھنے سے اللہ تعالیٰ کتنی رحمتیں نازل فرماتا ہے؟",
            optionsUr = listOf("3", "7", "10", "5"),
            explanationUr = "صحیح مسلم میں ہے کہ ایک درود کے بدلے دس رحمتیں نازل ہوتی ہیں۔",
            questionEn = "How many mercies does Allah send down for reciting Durood once upon the Prophet ﷺ?",
            optionsEn = listOf("3", "7", "10", "5"),
            explanationEn = "Sahih Muslim narrates that Allah sends ten blessings for each single Durood recited."
        ),
        IslamicQuizQuestion(
            id = "occ_ayat_kursi_prayer",
            questionBn = "প্রতিটি ফরয নামাজের পর কোন আয়াতটি পাঠ করলে মৃত্যু ছাড়া জান্নাতে প্রবেশে কোনো বাধা থাকে না?",
            optionsBn = listOf("আয়াতুল কুরসি", "সূরা কাউসার", "সূরা নাসর", "সূরা কুরাইশ"),
            correctIndex = 0,
            explanationBn = "হাদীস শরীফে রয়েছে: যে ব্যক্তি প্রত্যেক ফরয নামাজের পর আয়াতুল কুরসি পাঠ করে, মৃত্যু ব্যতীত জান্নাতে প্রবেশে তার আর কোনো বাধা থাকে না।",
            questionUr = "ہر فرض نماز کے بعد کون سی آیت پڑھنے سے جنت اور بندے کے درمیان صرف موت حائل رہتی ہے؟",
            optionsUr = listOf("آیت الکرسی", "سورہ کوثر", "سورہ نصر", "سورہ قریش"),
            explanationUr = "حدیث میں ہے کہ ہر فرض نماز کے بعد آیت الکرسی پڑھنے والے اور جنت کے درمیان صرف موت حائل ہوتی ہے۔",
            questionEn = "Reciting which verse after every Fard prayer leaves only death between the believer and Paradise?",
            optionsEn = listOf("Ayat al-Kursi", "Surah Al-Kawthar", "Surah An-Nasr", "Surah Quraysh"),
            explanationEn = "Authentic Hadith affirms that whoever recites Ayat al-Kursi after each obligatory prayer enters Paradise upon death."
        ),
        IslamicQuizQuestion(
            id = "occ_salam_reward",
            questionBn = "'আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু' বললে কতটি নেকি লাভ হয়?",
            optionsBn = listOf("১০টি", "২০টি", "৩০টি", "৪০টি"),
            correctIndex = 2,
            explanationBn = "হাদীস শরীফ অনুযায়ী 'আসসালামু আলাইকুম' বললে ১০, 'ওয়া রাহমাতুল্লাহ' সহ ২০ এবং 'ওয়া বারাকাতুহু' সহ ৩০টি নেকি লেখা হয়।",
            questionUr = "مکمل سلام (السلام علیکم ورحمۃ اللہ وبرکاتہ) کہنے پر کتنی نیکیاں ملتی ہیں؟",
            optionsUr = listOf("10", "20", "30", "40"),
            explanationUr = "حدیث کے مطابق مکمل سلام کہنے پر 30 نیکیاں لکھی جاتی ہیں۔",
            questionEn = "How many rewards are recorded for giving the complete Salam with 'wa barakatuh'?",
            optionsEn = listOf("10", "20", "30", "40"),
            explanationEn = "Hadith explains that saying the full greeting earns 30 good deeds."
        ),
        IslamicQuizQuestion(
            id = "occ_miswak_virtue",
            questionBn = "মেসওয়াক করে নামাজ আদায় করলে সাধারণ নামাজের তুলনায় সওয়াব কত গুণ বৃদ্ধি পায়?",
            optionsBn = listOf("৭ গুণ", "২৫ গুণ", "৭০ গুণ", "১০ গুণ"),
            correctIndex = 2,
            explanationBn = "হাদীস শরীফে এসেছে, মেসওয়াকসহ আদায়কৃত নামাজ মেসওয়াকবিহীন নামাজের চেয়ে ৭০ গুণ বেশি মর্যাদাসম্পন্ন।",
            questionUr = "مسواک کر کے پڑھی جانے والی نماز کا ثواب عام نماز سے کتنے گنا بڑھ جاتا ہے؟",
            optionsUr = listOf("7 گنا", "25 گنا", "70 گنا", "10 گنا"),
            explanationUr = "حدیث میں ہے کہ مسواک کے ساتھ نماز بغیر مسواک کے 70 نمازوں سے افضل ہے۔",
            questionEn = "By how much does using a Miswak before prayer multiply its reward according to narration?",
            optionsEn = listOf("7 times", "25 times", "70 times", "10 times"),
            explanationEn = "Prayer performed after using a Miswak carries seventy times greater reward than one without."
        ),
        IslamicQuizQuestion(
            id = "occ_parents_pleasure",
            questionBn = "হাদীস শরীফ অনুযায়ী আল্লাহ তাআলার সন্তুষ্টি কার সন্তুষ্টির মধ্যে নিহিত?",
            optionsBn = listOf("বন্ধুদের", "পিতা-মাতার", "প্রতিবেশীর", "ব্যবসায়ীর"),
            correctIndex = 1,
            explanationBn = "তিরমিযী শরীফের হাদীস: আল্লাহর সন্তুষ্টি পিতা-মাতার সন্তুষ্টিতে এবং আল্লাহর অসন্তুষ্টি পিতা-মাতার অসন্তুষ্টিতে।",
            questionUr = "حدیث کے مطابق اللہ تعالیٰ کی رضا کس کی رضا میں ہے؟",
            optionsUr = listOf("دوستوں کی", "والدین کی", "پڑوسیوں کی", "تاجروں کی"),
            explanationUr = "اللہ کی رضا والدین کی رضا میں اور اللہ کی ناراضگی والدین کی ناراضگی میں ہے۔",
            questionEn = "According to Hadith, Allah's pleasure lies in the pleasure of whom?",
            optionsEn = listOf("Friends", "Parents", "Neighbors", "Merchants"),
            explanationEn = "The Prophet ﷺ taught that Allah's pleasure is in the pleasure of the parents."
        ),
        IslamicQuizQuestion(
            id = "occ_sadaqah_wealth",
            questionBn = "আল্লাহর পথে সদকা করলে সম্পদের কী হয়?",
            optionsBn = listOf("কমে যায়", "কোনোদিন কমে না বরং বরকত বাড়ে", "নষ্ট হয়ে যায়", "অন্যের হয়ে যায়"),
            correctIndex = 1,
            explanationBn = "সহীহ মুসলিমের হাদীস: সদকা করার দ্বারা সম্পদ কখনো হ্রাস পায় না, বরং আল্লাহ তাতে বরকত দান করেন।",
            questionUr = "اللہ کی راہ میں صدقہ کرنے سے مال میں کیا ہوتا ہے؟",
            optionsUr = listOf("کم ہو جاتا ہے", "کبھی کم نہیں ہوتا بلکہ برکت بڑھتی ہے", "ضائع ہو جاتا ہے", "ختم ہو جاتا ہے"),
            explanationUr = "صحیح مسلم کی حدیث ہے کہ صدقہ مال کو کم نہیں کرتا۔",
            questionEn = "What does charity (Sadaqah) do to a believer's wealth according to Sahih Muslim?",
            optionsEn = listOf("Decreases it", "Never decreases it and brings barakah", "Wastes it", "Removes it"),
            explanationEn = "The Prophet ﷺ assured that charity never decreases wealth; Allah only increases it in blessing."
        ),
        IslamicQuizQuestion(
            id = "occ_ghibat_definition",
            questionBn = "কারো অনুপস্থিতিতে তার এমন সত্য দোষ বর্ণনা করা যা সে শুনলে কষ্ট পাবে—একে কী বলে?",
            optionsBn = listOf("তোহমত (অপবাদ)", "গীবত (পরনিন্দা)", "নসীহত", "হাসাদ (হিংসা)"),
            correctIndex = 1,
            explanationBn = "সত্য দোষ আড়ালে বললে তা গীবত (কবিরা গুনাহ) এবং মিথ্যা দোষ বললে তা বোহ্তান বা অপবাদ।",
            questionUr = "کسی کی غیر موجودگی میں اس کی ایسی سچی برائی بیان کرنا جو اسے ناگوار ہو، کیا کہلاتا ہے؟",
            optionsUr = listOf("بہتان", "غیبت", "نصیحت", "حسد"),
            explanationUr = "پیٹھ پیچھے سچا عیب بیان کرنا غیبت اور جھوٹا عیب بیان کرنا بہتان کہلاتا ہے۔",
            questionEn = "Mentioning a true fault about someone in their absence that they would dislike is called?",
            optionsEn = listOf("Slander (Buhtan)", "Backbiting (Ghibah)", "Advice (Nasiha)", "Envy (Hasad)"),
            explanationEn = "Stating a true fault behind someone's back is Ghibah, while fabricating one is Buhtan."
        ),
        IslamicQuizQuestion(
            id = "occ_istighfar_rizq",
            questionBn = "নিয়মিত ইস্তিগফার (ক্ষমা প্রার্থনা) করলে বান্দা কী লাভ করে?",
            optionsBn = listOf("দুশ্চিন্তা থেকে মুক্তি ও রিযিকে বরকত", "অলসতা", "ভ্রমণ", "কোনো পরিবর্তন নয়"),
            correctIndex = 0,
            explanationBn = "হাদীস শরীফে এসেছে: যে নিয়মিত ইস্তিগফার করে, আল্লাহ তাকে প্রতিটি সংকট থেকে মুক্তির পথ দেন ও অকল্পনীয় রিযিক দান করেন।",
            questionUr = "پابندی سے استغفار کرنے والے کو اللہ تعالیٰ کیا عطا فرماتا ہے؟",
            optionsUr = listOf("پریشانی سے نجات اور رزق میں برکت", "سستی", "سفر", "کوئی فائدہ نہیں"),
            explanationUr = "حدیث میں ہے کہ استغفار کو لازم پکڑنے والے کے لیے ہر تنگی سے نکلنے کا راستہ بنتا ہے۔",
            questionEn = "What blessing is promised to one who keeps up constant Istighfar?",
            optionsEn = listOf("Relief from distress & blessed rizq", "Laziness", "Travel", "No change"),
            explanationEn = "Constant Istighfar opens relief from every hardship and brings provision from unexpected ways."
        ),
        IslamicQuizQuestion(
            id = "occ_subhanallah_weight",
            questionBn = "কোন দুটি বাক্য জিহ্বায় উচ্চারণে সহজ, কিন্তু মীযানের পাল্লায় অত্যন্ত ভারী?",
            optionsBn = listOf("সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম", "আলহামদুলিল্লাহ শুধু", "লা ইলাহা শুধু", "আল্লাহু আকবার শুধু"),
            correctIndex = 0,
            explanationBn = "সহীহ বুখারী: 'সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম'—মুখে হালকা, মীযানে ভারী ও দয়াময় আল্লাহর নিকট অতি প্রিয়।",
            questionUr = "کون سے دو کلمات زبان پر ہلکے اور میزان پر بہت بھاری ہیں؟",
            optionsUr = listOf("سُبْحَانَ اللّٰهِ وَبِحَمْدِهٖ، سُبْحَانَ اللّٰهِ الْعَظِيْم", "صرف الحمد للہ", "صرف لا الہ", "صرف اللہ اکبر"),
            explanationUr = "صحیح بخاری میں ہے کہ یہ دو کلمات رحمٰن کو بہت محبوب اور میزان میں بہت بھاری ہیں۔",
            questionEn = "Which two phrases are light on the tongue yet heavy on the Scale of deeds?",
            optionsEn = listOf("SubhanAllahi wa bihamdihi, SubhanAllahil Azim", "Only Alhamdulillah", "Only La ilaha", "Only Allahu Akbar"),
            explanationEn = "Sahih al-Bukhari narrates these two phrases are beloved to the Most Merciful and heavy on the Scale."
        ),
        IslamicQuizQuestion(
            id = "occ_zamzam_drink",
            questionBn = "পবিত্র যমযম পানি পান করার উত্তম আদব কী?",
            optionsBn = listOf("কিবলামুখী হয়ে বসে বা দাঁড়িয়ে বিসমিল্লাহ বলে ৩ শ্বাসে পান করা", "শুয়ে পান করা", "এক নিঃশ্বাসে শেষ করা", "কথা বলতে বলতে পান করা"),
            correctIndex = 0,
            explanationBn = "যমযম পানি কিবলামুখী হয়ে বিসমিল্লাহ বলে, তিন শ্বাসে পান করে আলহামদুলিল্লাহ বলা ও দোয়া করা মুস্তাহাব ও সুন্নাত।",
            questionUr = "آبِ زمزم پینے کا بہترین ادب کیا ہے؟",
            optionsUr = listOf("قبلہ رخ ہو کر بسم اللہ کے ساتھ تین سانس میں پینا", "لیٹ کر پینا", "ایک سانس میں پینا", "باتیں کرتے ہوئے پینا"),
            explanationUr = "زمزم شریف قبلہ رخ ہو کر تین سانسوں میں بسم اللہ اور دعا کے ساتھ پینا مستحب ہے۔",
            questionEn = "What is the best etiquette for drinking Zamzam water?",
            optionsEn = listOf("Facing Qibla, saying Bismillah, in 3 sips with dua", "Lying down", "In a single breath", "While talking"),
            explanationEn = "It is recommended to face the Qibla, say Bismillah, drink in three sips, praise Allah, and supplicate."
        ),
        IslamicQuizQuestion(
            id = "occ_quran_letter_reward",
            questionBn = "পবিত্র কুরআন শরীফের একটি হরফ তিলাওয়াত করলে কমপক্ষে কতটি নেকি পাওয়া যায়?",
            optionsBn = listOf("১টি", "৫টি", "১০টি", "২টি"),
            correctIndex = 2,
            explanationBn = "তিরমিযী শরীফের হাদীস: কুরআনের প্রতিটি হরফে ১টি নেকি, আর প্রতিটি নেকিকে ১০ গুণ করে দেওয়া হয়।",
            questionUr = "قرآن کریم کا ایک حرف پڑھنے پر کم از کم کتنی نیکیاں ملتی ہیں؟",
            optionsUr = listOf("1", "5", "10", "2"),
            explanationUr = "حدیث میں ہے کہ قرآن کے ہر حرف پر دس نیکیاں ملتی ہیں۔",
            questionEn = "At least how many rewards are earned for reciting one letter of the Holy Quran?",
            optionsEn = listOf("1", "5", "10", "2"),
            explanationEn = "Narrated in Tirmidhi: every single letter recited from the Quran counts as ten good deeds."
        ),
        IslamicQuizQuestion(
            id = "occ_wudu_before_sleep",
            questionBn = "ঘুমানোর আগে ওযু করে ডান কাতে শোয়া এবং দোয়া পড়া কী?",
            optionsBn = listOf("ফরয", "সুন্নাত ও অত্যন্ত বরকতময়", "মাকরূহ", "নিষিদ্ধ"),
            correctIndex = 1,
            explanationBn = "ওযু করে ডান কাতে শুয়ে মাসনূন দোয়া পড়ে ঘুমানো প্রিয় নবী ﷺ-এর বরকতময় সুন্নাত; এতে ফেরেশতাগণ ক্ষমার দোয়া করেন।",
            questionUr = "سونے سے پہلے وضو کر کے دائیں کروٹ لیٹنا اور دعا پڑھنا کیا ہے؟",
            optionsUr = listOf("فرض", "سنت اور بابرکت عمل", "مکروہ", "ممنوع"),
            explanationUr = "باوضو ہو کر دائیں کروٹ سونا نبی کریم ﷺ کی بابرکت سنت ہے۔",
            questionEn = "What is the status of performing Wudu, lying on the right side, and reciting dua before sleep?",
            optionsEn = listOf("Fard", "Blessed Sunnah", "Makruh", "Forbidden"),
            explanationEn = "Sleeping with Wudu on the right side with Prophetic duas is a blessed Sunnah inviting angels' prayers."
        ),
        IslamicQuizQuestion(
            id = "occ_anger_control",
            questionBn = "প্রিয় নবী ﷺ প্রকৃত বীর বা শক্তিশালী কাকে বলেছেন?",
            optionsBn = listOf("যে বেশি লড়াই করে", "যে রাগের সময় নিজেকে নিয়ন্ত্রণ করে", "যে বেশি ধনী", "যে দ্রুত দৌড়ায়"),
            correctIndex = 1,
            explanationBn = "সহীহ বুখারী ও মুসলিম: প্রকৃত শক্তিশালী সে নয় যে কুস্তিতে অন্যকে হারিয়ে দেয়; বরং সে-ই যে রাগের সময় নিজেকে সংবরণ করে।",
            questionUr = "نبی کریم ﷺ نے اصل پہلوان اور طاقتور کسے قرار دیا ہے؟",
            optionsUr = listOf("جو زیادہ لڑے", "جو غصے کے وقت اپنے آپ پر قابو رکھے", "جو زیادہ مالدار ہو", "جو تیز دوڑے"),
            explanationUr = "صحیح بخاری میں ہے کہ اصل طاقتور وہ ہے جو غصے کے وقت خود کو سنبھالے۔",
            questionEn = "Whom did the Prophet ﷺ define as truly strong?",
            optionsEn = listOf("One who fights well", "One who controls himself in anger", "One who is wealthy", "One who runs fast"),
            explanationEn = "True strength is mastering oneself when overcome with anger (Sahih al-Bukhari & Muslim)."
        )
    )

    private const val PREF_NAME = "daily_quiz_history_prefs"
    private const val KEY_SEEN_IDS = "seen_ids_csv"
    private const val KEY_TODAY_DATE = "today_date_key"
    private const val KEY_TODAY_IDS = "today_ids_csv"
    private const val KEY_WRONG_IDS = "wrong_ids_csv"
    private const val KEY_ANSWERS_DATE = "locked_answers_date"
    private const val KEY_ANSWERS_JSON = "locked_answers_json"
    private const val MAX_SEEN_HISTORY = 45
    private const val MAX_WRONG_HISTORY = 30

    private fun readCsv(prefs: android.content.SharedPreferences, key: String): List<String> =
        prefs.getString(key, "").orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }

    fun getSavedAnswersForDate(context: Context, dateKey: String): Map<String, Int> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        if (prefs.getString(KEY_ANSWERS_DATE, "") != dateKey) return emptyMap()
        val raw = prefs.getString(KEY_ANSWERS_JSON, "{}").orEmpty()
        return runCatching {
            val obj = org.json.JSONObject(raw)
            buildMap {
                obj.keys().forEach { k -> put(k, obj.optInt(k, -1)) }
            }.filterValues { it >= 0 }
        }.getOrDefault(emptyMap())
    }

    fun saveAnswerForDate(context: Context, dateKey: String, questionId: String, chosenIndex: Int) {
        if (questionId.isBlank() || chosenIndex < 0) return
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val existingDate = prefs.getString(KEY_ANSWERS_DATE, "")
        val currentMap = if (existingDate == dateKey) {
            getSavedAnswersForDate(context, dateKey).toMutableMap()
        } else {
            mutableMapOf()
        }
        // Strict 1-time lock: ignore subsequent taps for an already-answered question
        if (questionId in currentMap) return
        currentMap[questionId] = chosenIndex
        val obj = org.json.JSONObject()
        currentMap.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit()
            .putString(KEY_ANSWERS_DATE, dateKey)
            .putString(KEY_ANSWERS_JSON, obj.toString())
            .apply()
    }

    fun resolveSourceReference(question: IslamicQuizQuestion, lang: com.example.data.model.AppLanguage): QuizSourceReference {
        val explicitRef = question.referenceFor(lang).trim()
        val explicitQuery = question.sourceQuery.trim()
        if (explicitRef.isNotBlank() && explicitQuery.isNotBlank()) {
            return QuizSourceReference(explicitRef, explicitQuery)
        }
        val (bnRef, urRef, enRef, query) = when (question.id) {
            "q1" -> Quad("বাহারে শরীয়ত (খণ্ড ১, ওযু অধ্যায়) • ওযুর ৪ ফরয ও দলীল (সূরা মায়িদা আয়াত ৬)", "بہارِ شریعت (حصہ ۱، بیانِ وضو)", "Bahar-e-Shariat Vol. 1 • Faraiz of Wudu (Qur'an 5:6)", "ওযু")
            "q2" -> Quad("বাহারে শরীয়ত (খণ্ড ১, গোসল অধ্যায়) • ফরয গোসলের ৩ ফরয", "بہارِ شریعت (حصہ ۱، بیانِ غسل)", "Bahar-e-Shariat Vol. 1 • Faraiz of Ghusl", "গোসল")
            "q3" -> Quad("বাহারে শরীয়ত (খণ্ড ১, নামায অধ্যায়) • নামাযের ফরায়েয ও ওয়াজিবাত", "بہارِ شریعت (حصہ ۱، شرائطِ نماز)", "Bahar-e-Shariat Vol. 1 • Essentials of Salah", "নামাযের")
            "q4" -> Quad("বাহারে শরীয়ত (খণ্ড ১, যাকাত অধ্যায়) • নেসাব ও যাকাতের হার (২.৫%)", "بہارِ شریعت (حصہ ۱، بیانِ زکوٰۃ)", "Bahar-e-Shariat Vol. 1 • Nisab & Zakat Rate", "যাকাত")
            "q5" -> Quad("বাহারে শরীয়ত (খণ্ড ১, ওযু ভঙ্গের কারণসমূহ)", "بہارِ شریعت (نواقضِ وضو)", "Bahar-e-Shariat Vol. 1 • Nullifiers of Wudu", "ওযু")
            "q6" -> Quad("বাহারে শরীয়ত (খণ্ড ১, নামাযের মাকরূহ ও নিষিদ্ধ ওয়াক্তসমূহ)", "بہارِ شریعت (مکروہ اوقات)", "Bahar-e-Shariat Vol. 1 • Makruh Prayer Windows", "মাকরূহ")
            "q7" -> Quad("বাহারে শরীয়ত (খণ্ড ১, জুমুআহ ও ঈদ অধ্যায়)", "بہارِ شریعت (بیانِ جمعہ)", "Bahar-e-Shariat Vol. 1 • Friday Prayer Rules", "জুমুআ")
            "q8" -> Quad("বাহারে শরীয়ত (খণ্ড ১, তায়াম্মুম অধ্যায়)", "بہارِ شریعت (بیانِ تیمم)", "Bahar-e-Shariat Vol. 1 • Chapter on Tayammum", "তায়াম্মুম")
            "q9" -> Quad("বাহারে শরীয়ত (খণ্ড ১, কসর ও মুসাফিরের নামায অধ্যায়)", "بہارِ شریعت (مسافر کی نماز)", "Bahar-e-Shariat Vol. 1 • Traveler's Prayer", "মুসাফির")
            "q10" -> Quad("বাহারে শরীয়ত (খণ্ড ১, সাহু সিজদা অধ্যায়)", "بہارِ شریعت (سجدۂ سہو)", "Bahar-e-Shariat Vol. 1 • Sajdah Sahw", "সিজদা")
            "fq11" -> Quad("বাহারে শরীয়ত (খণ্ড ১, নাজাসাত অধ্যায়) • অদৃশ্য নাপাকি ৩ বার ধোয়া ও নিংড়ানোর মাসআলা", "بہارِ شریعت (نجاست دھونے کا بیان)", "Bahar-e-Shariat Vol. 1 • Purifying Invisible Impurity (3 washes)", "অদৃশ্য নাপাকি")
            "fq12" -> Quad("বাহারে শরীয়ত (খণ্ড ১, তাহারাত) • ব্যবহৃত ও আমদানিকৃত কাপড় পাক থাকার হুকুম", "بہارِ شریعت (پرانے کپڑوں کا حکم)", "Bahar-e-Shariat Vol. 1 • Ruling on Used Garments", "ব্যবহৃত")
            "fq13" -> Quad("ফাতাওয়া রযভীয়্যা ও বাহারে শরীয়ত • নখে পানি-অভেদ্য আবরণ (নেইলপলিশ) ও মেহেদীর পার্থক্য", "فتاویٰ رضویہ و بہارِ شریعت", "Fatawa Razawiyya & Bahar-e-Shariat • Waterproof Nail Barrier", "নেইলপলিশ")
            "fq14" -> Quad("বাহারে শরীয়ত (খণ্ড ১, নাজাসাত) • প্রবাহিত পানি বা মেশিনে কাপড় পাক করার পদ্ধতি", "بہارِ شریعت (ٹب یا مشین میں دھونا)", "Bahar-e-Shariat Vol. 1 • Washing in Flowing Water / Tub", "মেশিন")
            "fq15", "fq16", "fq17", "fq18", "fq19", "fq20", "fq21", "fq22", "fq23", "fq24" ->
                Quad("খাওয়াতীন ফিকহ ও বাহারে শরীয়ত • মা-বোনদের পবিত্রতা, গোসল ও নামাযের মাসআলা", "خواتین فقہ و بہارِ شریعت", "Khawateen Fiqh & Bahar-e-Shariat • Sisters' Fiqh Rulings", "খাওয়াতীন")
            "occ_rajab_13_ali" -> Quad("শওয়াহিদুন নুবুওয়াহ ও সীরাতে সাহাবা • ১৩ই রজব হযরত আলী رَضِيَ اللّٰهُ عَنْهُ-এর বিলাদত", "شواہد النبوۃ • ولادتِ مولا علی", "Shawahid al-Nubuwwah • Birth of Maula Ali (13 Rajab)", "রজব")
            "occ_rabi_awwal_12" -> Quad("মাদারেজুন নুবুওয়াত ও সীরাতুন্নবী ﷺ • ১২ই রবিউল আউয়াল বিলাদতে মোস্তফা ﷺ", "مدارج النبوۃ • عید میلاد النبی ﷺ", "Madarij al-Nubuwwah • Blessed Mawlid (12 Rabi al-Awwal)", "মিলাদ")
            "occ_rabi_akhir_11" -> Quad("বাহজাতুল আসরার • ১১ই রবিউস সানি গাউসুল আযম বড়পীর رَحْمَةُ اللّٰهِ عَلَيْهِ-এর ওফাত ও ঈসালে সওয়াব", "بہجۃ الاسرار • گیارہویں شریف", "Bahjat al-Asrar • Gyarween Sharif (11 Rabi al-Thani)", "গাউসুল আযম")
            "occ_safar_25_ala_hazrat" -> Quad("হায়াতে আ'লা হযরত ও খুতবাতে রযভীয়্যা • ২৫শে সফর ইমাম আহমদ রেযা খান رَحْمَةُ اللّٰهِ عَلَيْهِ", "حیاتِ اعلیٰ حضرت • ۲۵ صفر", "Hayat-e-Ala Hazrat • Urs of Ala Hazrat (25 Safar)", "আহমদ রেযা")
            "occ_rajab_6_khwaja" -> Quad("সিয়ারুল আউলিয়া ও আখবারুল আখইয়ার • ৬ই রজব খাজা গরীব নওয়ায رَحْمَةُ اللّٰهِ عَلَيْهِ", "سیر الاولیاء • عرس خواجہ غریب نواز", "Siyar al-Awliya • Urs of Khwaja Gharib Nawaz (6 Rajab)", "খাজা গরীব")
            "occ_muharram_10_ashura" -> Quad("সহীহ মুসলিম (কিতাবুস সিয়াম, হাদীস ১১৩৪) ও বাহারে শরীয়ত • আশুরার রোযা", "صحیح مسلم و بہارِ شریعت • عاشورہ", "Sahih Muslim #1134 & Bahar-e-Shariat • Fast of Ashura", "আশুরা")
            "occ_ayyam_beed" -> Quad("সুনানে নাসাঈ (হাদীস ২৪২২) ও তিরমিযী • চান্দ্র মাসের ১৩, ১৪, ১৫ তারিখের রোযা", "سنن نسائی و ترمذی • ایامِ بیض", "Sunan al-Nasa'i #2422 • Ayyam al-Beed Fasts", "রোযা")
            "occ_juma_kahf" -> Quad("মুসতাদরাকে হাকিম ও বায়হাকী • জুমুআর দিনে সূরা কাহাফ তিলাওয়াতের ফযীলত", "مستدرک حاکم و بیہقی • سورہ کہف", "Mustadrak al-Hakim • Virtue of Surah Al-Kahf on Friday", "জুমুআ")
            "occ_shaban_15_barat" -> Quad("সুনানে ইবনে মাজাহ (হাদীস ১৩৮৮) ও বায়হাকী • ১৫ই শাবান শবে বরাতের ফযীলত ও ইবাদত", "سنن ابن ماجہ • شب برات", "Sunan Ibn Majah #1388 • Night of 15 Sha'ban", "শাবান")
            "occ_rajab_27_meraj" -> Quad("সহীহ বুখারী ও মুসলিম (কিতাবুল ঈমান) • ২৭শে রজব শবে মিরাজ ও পাঁচ ওয়াক্ত নামায", "صحیح بخاری و مسلم • معراج النبی ﷺ", "Sahih Bukhari & Muslim • Isra & Mi'raj (27 Rajab)", "মিরাজ")
            "occ_monday_thursday_fast" -> Quad("জামে তিরমিযী (হাদীস ৭৪৭) • সোম ও বৃহস্পতিবার রোযার ফযীলত", "جامع ترمذی (حدیث ۷۴۷) • پیر و جمعرات", "Jami at-Tirmidhi #747 • Mon & Thu Fasting", "রোযা")
            "occ_zilhajj_arafah" -> Quad("সহীহ মুসলিম (কিতাবুস সিয়াম, হাদীস ১১৬২) • ৯ই জিলহজ আরাফার রোযা", "صحیح مسلم (حدیث ۱۱۶۲) • یومِ عرفہ", "Sahih Muslim #1162 • Fast of Arafah (9 Dhul Hijjah)", "আরাফা")
            "occ_shawwal_six" -> Quad("সহীহ মুসলিম (হাদীস ১১৬৪) • রমযানের পর শাওয়ালের ৬ রোযা", "صحیح مسلم (حدیث ۱۱۶۴) • شوال کے ۶ روزے", "Sahih Muslim #1164 • 6 Fasts of Shawwal", "শাওয়াল")
            "occ_surah_mulk_night" -> Quad("জামে তিরমিযী (হাদীস ২৮৯১) ও আল-অযীফাতুল কারীমা • রাতে সূরা মুলক", "جامع ترمذی (حدیث ۲۸۹۱) • سورہ ملک", "Jami at-Tirmidhi #2891 • Surah Al-Mulk at Night", "মুলক")
            "occ_tahajjud_virtue" -> Quad("সহীহ মুসলিম (হাদীস ১১৬৩) • ফরযের পর শ্রেষ্ঠ নামায তাহাজ্জুদ", "صحیح مسلم (حدیث ۱۱۶۳) • نمازِ تہجد", "Sahih Muslim #1163 • Excellence of Tahajjud", "তাহাজ্জুদ")
            "occ_ramadan_qadr" -> Quad("সহীহ বুখারী (হাদীস ২০১৭) • শেষ দশকের বেজোড় রাতে লাইলাতুল কদর", "صحیح بخاری (حدیث ۲۰۱۷) • لیلۃ القدر", "Sahih Bukhari #2017 • Seeking Laylatul Qadr", "কদর")
            "occ_durood_reward" -> Quad("সহীহ মুসলিম (হাদীস ৪০৮) • একবার দরূদে ১০টি রহমত", "صحیح مسلم (حدیث ۴۰۸) • فضیلتِ درود", "Sahih Muslim #408 • Blessing of Durood Sharif", "দরূদ")
            "occ_ayat_kursi_prayer" -> Quad("সুনানে নাসাঈ আল-কুবরা (হাদীস ৯৯২৮) • ফরয নামাযের পর আয়াতুল কুরসী", "سنن نسائی کبریٰ • آیت الکرسی", "Sunan al-Nasa'i al-Kubra #9928 • Ayat al-Kursi", "আয়াতুল কুরসি")
            "occ_salam_reward" -> Quad("জামে তিরমিযী (হাদীস ২৬৮৯) ও আবু দাউদ • সালামের ৩০ নেকি", "جامع ترمذی (حدیث ۲۶۸۹) • فضیلتِ سلام", "Jami at-Tirmidhi #2689 • Reward of Full Salam", "সালাম")
            "occ_miswak_virtue" -> Quad("মুসনাদে আহমদ ও শুআবুল ঈমান (বায়হাকী) • মেসওয়াকসহ নামাযে ৭০ গুণ সওয়াব", "مسند احمد و شعب الایمان • مسواک", "Musnad Ahmad • 70x Virtue of Miswak Before Salah", "মেসওয়াক")
            "occ_parents_pleasure" -> Quad("জামে তিরমিযী (হাদীস ১৮৯৯) • পিতা-মাতার সন্তুষ্টিতে আল্লাহর সন্তুষ্টি", "جامع ترمذی (حدیث ۱۸۹۹) • والدین کی رضا", "Jami at-Tirmidhi #1899 • Pleasure of Parents", "পিতা-মাতা")
            "occ_sadaqah_wealth" -> Quad("সহীহ মুসলিম (হাদীস ২৫৮৮) • সদকায় সম্পদ কমে না", "صحیح مسلم (حدیث ۲۵۸۸) • صدقہ و خیرات", "Sahih Muslim #2588 • Charity Increases Barakah", "সদকা")
            "occ_ghibat_definition" -> Quad("সহীহ মুসলিম (হাদীস ২৫৮৯) ও বাহারে শরীয়ত • গীবত ও তোহমতের পার্থক্য", "صحیح مسلم (حدیث ۲۵۸۹) • غیبت کا بیان", "Sahih Muslim #2589 • Definition of Ghibah", "গীবত")
            "occ_istighfar_rizq" -> Quad("সুনানে আবু দাউদ (হাদীস ১৫১৮) ও ইবনে মাজাহ • ইস্তিগফারের বরকত", "سنن ابو داؤد (حدیث ۱۵۱۸) • استغفار", "Sunan Abu Dawud #1518 • Relief via Constant Istighfar", "ইস্তিগফার")
            "occ_subhanallah_weight" -> Quad("সহীহ বুখারী (হাদীস ৬৪০৬) ও মুসলিম • জিহ্বায় হালকা মীযানে ভারী তাসবীহ", "صحیح بخاری (حدیث ۶۴۰۶) • تسبیح کی فضیلت", "Sahih Bukhari #6406 • Two Beloved Phrases on the Scale", "তাসবীহ")
            "occ_zamzam_drink" -> Quad("সহীহ বুখারী ও ইবনে মাজাহ • যমযম পানি পানের আদব ও দোয়া", "صحیح بخاری و ابن ماجہ • آبِ زمزم", "Sahih Bukhari • Etiquettes of Zamzam", "যমযম")
            "occ_quran_letter_reward" -> Quad("জামে তিরমিযী (হাদীস ২৯১০) • কুরআন তিলাওয়াতে প্রতি হরফে ১০ নেকি", "جامع ترمذی (حدیث ۲۹۱۰) • تلاوتِ قرآن", "Jami at-Tirmidhi #2910 • Ten Rewards Per Letter", "কুরআন")
            "occ_wudu_before_sleep" -> Quad("সহীহ বুখারী (হাদীস ২৪৭) ও আল-অযীফাতুল কারীমা • ঘুমানোর সুন্নাত", "صحیح بخاری (حدیث ۲۴۷) • سونے کی سنتیں", "Sahih Bukhari #247 • Wudu & Dua Before Sleep", "ঘুমানোর")
            "occ_anger_control" -> Quad("সহীহ বুখারী (হাদীস ৬১১৪) ও মুসলিম • রাগ সংবরণের ফযীলত", "صحیح بخاری (حدیث ۶۱۱۴) • غصہ ضبط کرنا", "Sahih Bukhari #6114 • Controlling Anger", "রাগ")
            else -> Quad(
                "বাহারে শরীয়ত ও ইসলামী জ্ঞানভাণ্ডার • দৈনিক মাসআলা ও সীরাত অধ্যায়",
                "بہارِ شریعت و اسلامی معلومات",
                "Bahar-e-Shariat & Ahl-e-Sunnat Knowledge Bank",
                "বাহারে শরীয়ত"
            )
        }
        val text = when (lang) {
            com.example.data.model.AppLanguage.BANGLA -> bnRef
            com.example.data.model.AppLanguage.URDU -> urRef
            com.example.data.model.AppLanguage.ENGLISH -> enRef
        }
        return QuizSourceReference(
            bookCitation = explicitRef.ifBlank { text },
            searchQuery = explicitQuery.ifBlank { query }
        )
    }

    private data class Quad(val a: String, val b: String, val c: String, val d: String)

    fun getWrongQuestionIds(context: Context): List<String> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return readCsv(prefs, KEY_WRONG_IDS)
    }

    fun recordWrongQuestion(context: Context, questionId: String) {
        if (questionId.isBlank()) return
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val updated = (readCsv(prefs, KEY_WRONG_IDS).filter { it != questionId } + questionId)
            .takeLast(MAX_WRONG_HISTORY)
        prefs.edit().putString(KEY_WRONG_IDS, updated.joinToString(",")).apply()
    }

    fun clearWrongQuestion(context: Context, questionId: String) {
        if (questionId.isBlank()) return
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val updated = readCsv(prefs, KEY_WRONG_IDS).filter { it != questionId }
        prefs.edit().putString(KEY_WRONG_IDS, updated.joinToString(",")).apply()
    }

    fun findQuestionsByIds(
        ids: List<String>,
        genderMode: UserGenderMode,
        adminQuizzes: List<AdminQuizItem> = emptyList()
    ): List<Pair<IslamicQuizQuestion, Boolean>> {
        if (ids.isEmpty()) return emptyList()
        val eligibleBuiltIn = TaharahKitabBank.FIQH_QUIZ_BANK
            .filter { genderMode == UserGenderMode.FEMALE || it.topic != QuizTopic.WOMEN_FIQH }
            .map { it.question to false }
        val pool = (eligibleBuiltIn + occasionAndHeritageBank.map { it to false } + adminQuizzes.map { it.toIslamicQuizQuestion() to true })
            .associateBy { it.first.id }
        return ids.distinct().mapNotNull { pool[it] }
    }

    /**
     * Loads previously seen question IDs and returns a stable daily set for [dateKey]
     * while aggressively avoiding repeating questions from prior days.
     */
    fun buildDailyQuestions(
        dateKey: String,
        genderMode: UserGenderMode,
        adminQuizzes: List<AdminQuizItem> = emptyList(),
        targetCount: Int = 5,
        context: Context? = null,
        hijriMonth: Int = 0,
        dayOfWeek: Int = 0
    ): List<Pair<IslamicQuizQuestion, Boolean>> {
        val todayAdmin = adminQuizzes
            .filter { it.dateKey.isBlank() || it.dateKey == dateKey }
            .filter { it.question.isNotBlank() && it.options.size >= 2 }
            .map { it.toIslamicQuizQuestion() to true }

        val eligibleBuiltIn = TaharahKitabBank.FIQH_QUIZ_BANK
            .filter { genderMode == UserGenderMode.FEMALE || it.topic != QuizTopic.WOMEN_FIQH }
            .map { it.question }

        val prefs = context?.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val cachedTodayDate = prefs?.getString(KEY_TODAY_DATE, "")
        val cachedTodayIds = if (prefs != null && cachedTodayDate == dateKey) readCsv(prefs, KEY_TODAY_IDS) else emptyList()
        val seenBefore = if (prefs != null) readCsv(prefs, KEY_SEEN_IDS).toMutableSet() else mutableSetOf()

        val allBuiltInPool = (eligibleBuiltIn + occasionAndHeritageBank).associateBy { it.id }

        // If today's exact set is already drawn, keep it stable for the whole calendar day
        if (cachedTodayIds.size >= targetCount && todayAdmin.isEmpty()) {
            val restored = cachedTodayIds.mapNotNull { allBuiltInPool[it]?.let { q -> q to false } }
            if (restored.size >= targetCount) return restored.take(targetCount)
        }

        // Prioritize Hijri-month & weekday-relevant occasion questions first!
        val relevantOccasionIds = buildSet {
            if (dayOfWeek == Calendar.FRIDAY) add("occ_juma_kahf")
            if (dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY) add("occ_monday_thursday_fast")
            when (hijriMonth) {
                1 -> add("occ_muharram_10_ashura")
                2 -> add("occ_safar_25_ala_hazrat")
                3 -> add("occ_rabi_awwal_12")
                4 -> add("occ_rabi_akhir_11")
                7 -> { add("occ_rajab_6_khwaja"); add("occ_rajab_13_ali"); add("occ_rajab_27_meraj") }
                8 -> add("occ_shaban_15_barat")
                9 -> add("occ_ramadan_qadr")
                10 -> add("occ_shawwal_six")
                12 -> add("occ_zilhajj_arafah")
            }
        }

        val seed = (dateKey + "|" + genderMode.key).hashCode().toLong()
        val rng = Random(seed)
        val shuffledFiqh = eligibleBuiltIn.shuffled(rng)
        val shuffledOccasion = occasionAndHeritageBank.shuffled(Random(seed xor 0x5A3CL))

        // Build ordered pool: (1) Relevant unseen occasion -> (2) Unseen mixed pool -> (3) Fallback seen pool
        val relevantUnseen = shuffledOccasion.filter { it.id in relevantOccasionIds && it.id !in seenBefore }
        val otherUnseen = mutableListOf<IslamicQuizQuestion>()
        val seenFallback = mutableListOf<IslamicQuizQuestion>()
        val maxLen = maxOf(shuffledFiqh.size, shuffledOccasion.size)
        for (i in 0 until maxLen) {
            if (i < shuffledFiqh.size) {
                val q = shuffledFiqh[i]
                if (q.id !in seenBefore) otherUnseen.add(q) else seenFallback.add(q)
            }
            if (i < shuffledOccasion.size && shuffledOccasion[i].id !in relevantOccasionIds) {
                val q = shuffledOccasion[i]
                if (q.id !in seenBefore) otherUnseen.add(q) else seenFallback.add(q)
            }
        }

        val combined = mutableListOf<Pair<IslamicQuizQuestion, Boolean>>()
        val usedIds = mutableSetOf<String>()
        todayAdmin.forEach { pair ->
            if (usedIds.add(pair.first.id)) combined.add(pair)
        }
        val desiredTotal = maxOf(targetCount, todayAdmin.size)

        for (list in listOf(relevantUnseen, otherUnseen, seenFallback)) {
            for (q in list) {
                if (combined.size >= desiredTotal) break
                if (usedIds.add(q.id)) combined.add(q to false)
            }
            if (combined.size >= desiredTotal) break
        }

        // Persist today's drawn IDs and rolling anti-repeat history
        if (prefs != null) {
            val builtInChosen = combined.filter { !it.second }.map { it.first.id }
            val updatedSeen = (readCsv(prefs, KEY_SEEN_IDS).filter { it !in builtInChosen } + builtInChosen)
                .takeLast(MAX_SEEN_HISTORY)
            prefs.edit()
                .putString(KEY_TODAY_DATE, dateKey)
                .putString(KEY_TODAY_IDS, builtInChosen.joinToString(","))
                .putString(KEY_SEEN_IDS, updatedSeen.joinToString(","))
                .apply()
        }
        return combined
    }
}
