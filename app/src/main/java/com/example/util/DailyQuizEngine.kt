package com.example.util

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
     * Builds a deterministic daily quiz set that rotates automatically every calendar day.
     * Any live admin-published quizzes for [dateKey] are placed FIRST, followed by
     * date-seeded questions from the built-in Hanafi fiqh quiz bank (respecting gender mode).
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
        val shuffledBuiltIn = eligibleBuiltIn.shuffled(Random(seed))

        val combined = mutableListOf<Pair<IslamicQuizQuestion, Boolean>>()
        val usedIds = mutableSetOf<String>()
        todayAdmin.forEach { pair ->
            if (usedIds.add(pair.first.id)) combined.add(pair)
        }
        val desiredTotal = maxOf(targetCount, todayAdmin.size)
        for (q in shuffledBuiltIn) {
            if (combined.size >= desiredTotal) break
            if (usedIds.add(q.id)) combined.add(q to false)
        }
        return combined
    }
}
