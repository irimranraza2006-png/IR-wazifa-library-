package com.example.util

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
            questionBn = "ঈদে মিলাদুন্নবী صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ কোন তারিখে পালন করা হয়?",
            optionsBn = listOf("১০ই মুহাররম", "১২ই রবিউল আউয়াল", "১৫ই শাবান", "২৭শে রজব"),
            correctIndex = 1,
            explanationBn = "আহলে সুন্নাত ওয়াল জামাআতের নিকট ১২ই রবিউল আউয়াল প্রিয় নবী صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ-এর পবিত্র বিলাদতের বরকতময় দিন।",
            questionUr = "عید میلاد النبی صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ کس تاریخ کو منائی جاتی ہے؟",
            optionsUr = listOf("10 محرم", "12 ربیع الاول", "15 شعبان", "27 رجب"),
            explanationUr = "اہل سنت و جماعت کے نزدیک 12 ربیع الاول نبی کریم صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ کی ولادت کا بابرکت دن ہے۔",
            questionEn = "On which Hijri date is Eid-e-Milad-un-Nabi صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ observed?",
            optionsEn = listOf("10 Muharram", "12 Rabi al-Awwal", "15 Sha'ban", "27 Rajab"),
            explanationEn = "In Ahl-e-Sunnat tradition, 12 Rabi al-Awwal marks the blessed birth of the Prophet صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ."
        ),
        IslamicQuizQuestion(
            id = "occ_rabi_akhir_11",
            questionBn = "ফাতেহা-ই-ইয়াযদাহম বা গিয়ারভী শরীফ কোন বুযুর্গের স্মরণে পালন করা হয়?",
            optionsBn = listOf("খাজা গরীব নওয়ায রহ.", "ইমাম আযম আবু হানীফা রহ.", "গাউসুল আযম বড়পীর আব্দুল কাদির জিলানী রহ.", "আ'লা হযরত রহ."),
            correctIndex = 2,
            explanationBn = "১১ই রবিউস সানি গাউসুল আযম হযরত শায়খ আব্দুল কাদির জিলানী رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ-এর স্মরণে ঈসালে সওয়াব করা হয়।",
            questionUr = "گیارہویں شریف کس بزرگ کی یاد میں منائی جاتی ہے؟",
            optionsUr = listOf("خواجہ غریب نواز رح.", "امام اعظم ابو حنیفہ رح.", "غوث اعظم عبد القادر جیلانی رح.", "اعلیٰ حضرت رح."),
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
        )
    )

    /**
     * Builds a deterministic daily quiz set that rotates automatically every calendar day.
     * Any live admin-published quizzes for [dateKey] are placed FIRST, followed by a
     * date-seeded rotation combining the authentic Hanafi fiqh bank and Islamic calendar/Seerah bank.
     */
    fun buildDailyQuestions(
        dateKey: String,
        genderMode: UserGenderMode,
        adminQuizzes: List<AdminQuizItem> = emptyList(),
        targetCount: Int = 5
    ): List<Pair<IslamicQuizQuestion, Boolean>> {
        val todayAdmin = adminQuizzes
            .filter { it.dateKey.isBlank() || it.dateKey == dateKey }
            .filter { it.question.isNotBlank() && it.options.size >= 2 }
            .map { it.toIslamicQuizQuestion() to true }

        val eligibleBuiltIn = TaharahKitabBank.FIQH_QUIZ_BANK
            .filter { genderMode == UserGenderMode.FEMALE || it.topic != QuizTopic.WOMEN_FIQH }
            .map { it.question }

        val seed = (dateKey + "|" + genderMode.key).hashCode().toLong()
        val rng = Random(seed)
        val shuffledFiqh = eligibleBuiltIn.shuffled(rng)
        val shuffledOccasion = occasionAndHeritageBank.shuffled(Random(seed xor 0x5A3CL))

        // Interleave so every day has fresh Fiqh + Seerah/Calendar questions
        val rotatedPool = mutableListOf<IslamicQuizQuestion>()
        val maxLen = maxOf(shuffledFiqh.size, shuffledOccasion.size)
        for (i in 0 until maxLen) {
            if (i < shuffledFiqh.size) rotatedPool.add(shuffledFiqh[i])
            if (i < shuffledOccasion.size && i % 2 == 0) rotatedPool.add(shuffledOccasion[i])
        }
        shuffledOccasion.forEach { if (it !in rotatedPool) rotatedPool.add(it) }

        val combined = mutableListOf<Pair<IslamicQuizQuestion, Boolean>>()
        val usedIds = mutableSetOf<String>()
        todayAdmin.forEach { pair ->
            if (usedIds.add(pair.first.id)) combined.add(pair)
        }
        val desiredTotal = maxOf(targetCount, todayAdmin.size)
        for (q in rotatedPool) {
            if (combined.size >= desiredTotal) break
            if (usedIds.add(q.id)) combined.add(q to false)
        }
        return combined
    }
}
