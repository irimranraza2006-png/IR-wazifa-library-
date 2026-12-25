package com.example.data.repository

import com.example.data.local.CustomTasbihEntity
import com.example.data.local.TasbihDao
import com.example.data.local.TasbihDailyLogEntity
import com.example.data.local.TasbihHistoryEntity
import com.example.util.ArabicTextValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class TasbihPeriodReport(
    val todayCount: Int,
    val weekCount: Int,
    val monthCount: Int,
    val lifetimeCount: Long,
    val completedSessionsToday: Int,
    val activeDaysThisMonth: Int
)

data class TasbihIncrementResult(
    val reachedTarget: Boolean,
    val currentCount: Int,
    val totalLifetimeCount: Long,
    val targetCount: Int
)

/**
 * Offline-first Tasbih repository backed by Room (v3).
 * Features:
 *  - Built-in Fatimi, Durood, Istighfar, and Tawhid presets with full diacritic Arabic & NO Bangla transliteration.
 *  - Full Custom Tasbih CRUD validated by ArabicTextValidator.
 *  - Independent persistent counter per Tasbih with fast-tap safety.
 *  - Daily / Weekly / Monthly reporting, editable History log, Favorite, Search/Filter, and Backup/Restore JSON.
 */
class TasbihRepository(
    private val dao: TasbihDao
) {
    private val counterMutex = Mutex()
    val builtInPresets: List<CustomTasbihEntity> = listOf(
        CustomTasbihEntity(
            id = "preset_subhanallah",
            title = "তাসবীহ (পবিত্রতা)",
            arabicText = "سُبْحَانَ اللّٰهِ",
            meaningBn = "আল্লাহ তাআলা সকল ত্রুটি থেকে পবিত্র।",
            category = "zikr",
            targetCount = 33,
            isBuiltIn = true,
            sortOrder = 1
        ),
        CustomTasbihEntity(
            id = "preset_alhamdulillah",
            title = "তাহমীদ (প্রশংসা)",
            arabicText = "الْحَمْدُ لِلّٰهِ",
            meaningBn = "সকল প্রশংসা একমাত্র আল্লাহ তাআলার জন্য।",
            category = "zikr",
            targetCount = 33,
            isBuiltIn = true,
            sortOrder = 2
        ),
        CustomTasbihEntity(
            id = "preset_allahuakbar",
            title = "তাকবীর (মহত্ত্ব)",
            arabicText = "اللّٰهُ أَكْبَرُ",
            meaningBn = "আল্লাহ তাআলা সর্বশ্রেষ্ঠ।",
            category = "zikr",
            targetCount = 34,
            isBuiltIn = true,
            sortOrder = 3
        ),
        CustomTasbihEntity(
            id = "preset_istighfar",
            title = "ইস্তিগফার (ক্ষমা প্রার্থনা)",
            arabicText = "أَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ",
            meaningBn = "আমি মহান আল্লাহ তাআলার কাছে ক্ষমা প্রার্থনা করছি।",
            category = "istighfar",
            targetCount = 100,
            isBuiltIn = true,
            sortOrder = 4
        ),
        CustomTasbihEntity(
            id = "preset_durood",
            title = "দরূদ শরীফ",
            arabicText = com.example.util.ArabicTextValidator.FULL_SAW,
            meaningBn = "তাঁর ওপর আল্লাহ তাআলার রহমত ও শান্তি বর্ষিত হোক।",
            category = "durood",
            targetCount = 100,
            isBuiltIn = true,
            sortOrder = 5
        ),
        CustomTasbihEntity(
            id = "preset_tahlil",
            title = "তাহলীল (তাওহীদ)",
            arabicText = "لَا إِلٰهَ إِلَّا اللّٰهُ",
            meaningBn = "আল্লাহ তাআলা ব্যতীত কোনো সত্য উপাস্য নেই।",
            category = "zikr",
            targetCount = 100,
            isBuiltIn = true,
            sortOrder = 6
        ),
        CustomTasbihEntity(
            id = "preset_lahawla",
            title = "লা হাওলা (শক্তি ও সাহায্য)",
            arabicText = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ",
            meaningBn = "আল্লাহ তাআলার সাহায্য ব্যতীত কোনো শক্তি বা ক্ষমতা নেই।",
            category = "dua",
            targetCount = 33,
            isBuiltIn = true,
            sortOrder = 7
        )
    )

    fun observeAllTasbihs(): Flow<List<CustomTasbihEntity>> = dao.observeAllTasbihs()
    fun observeAllDailyLogs(): Flow<List<TasbihDailyLogEntity>> = dao.observeAllDailyLogs()
    fun observeHistory(): Flow<List<TasbihHistoryEntity>> = dao.observeHistory()

    suspend fun ensureBuiltInsSeeded() = withContext(Dispatchers.IO) {
        builtInPresets.forEach { dao.insertTasbihIfAbsent(it) }
    }

    suspend fun createCustomTasbih(
        title: String,
        arabicText: String,
        meaningBn: String,
        category: String,
        targetCount: Int
    ): Result<CustomTasbihEntity> = withContext(Dispatchers.IO) {
        val cleanTitle = ArabicTextValidator.normalizeHonorifics(title.trim())
        if (cleanTitle.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("তাসবীহের নাম লিখুন।"))
        }
        val validation = ArabicTextValidator.validateCustomTasbihArabic(arabicText)
        if (!validation.isValid) {
            return@withContext Result.failure(IllegalArgumentException(validation.errorMessageBn ?: "অবৈধ আরবি লেখা।"))
        }
        val now = System.currentTimeMillis()
        val entity = CustomTasbihEntity(
            id = "custom_${UUID.randomUUID().toString().take(12)}",
            title = cleanTitle,
            arabicText = arabicText.trim(),
            meaningBn = ArabicTextValidator.normalizeHonorifics(meaningBn.trim()),
            category = category.ifBlank { "custom" },
            targetCount = targetCount.coerceAtLeast(0),
            currentCount = 0,
            totalLifetimeCount = 0L,
            isFavorite = false,
            isBuiltIn = false,
            sortOrder = 50,
            createdAt = now,
            updatedAt = now
        )
        dao.upsertTasbih(entity)
        Result.success(entity)
    }

    suspend fun updateCustomTasbih(
        id: String,
        title: String,
        arabicText: String,
        meaningBn: String,
        category: String,
        targetCount: Int
    ): Result<CustomTasbihEntity> = withContext(Dispatchers.IO) {
        val existing = dao.getTasbihById(id)
            ?: return@withContext Result.failure(IllegalArgumentException("তাসবীহটি পাওয়া যায়নি।"))
        val cleanTitle = ArabicTextValidator.normalizeHonorifics(title.trim())
        if (cleanTitle.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("তাসবীহের নাম লিখুন।"))
        }
        val validation = ArabicTextValidator.validateCustomTasbihArabic(arabicText)
        if (!validation.isValid) {
            return@withContext Result.failure(IllegalArgumentException(validation.errorMessageBn ?: "অবৈধ আরবি লেখা।"))
        }
        val updated = existing.copy(
            title = cleanTitle,
            arabicText = arabicText.trim(),
            meaningBn = ArabicTextValidator.normalizeHonorifics(meaningBn.trim()),
            category = category.ifBlank { existing.category },
            targetCount = targetCount.coerceAtLeast(0),
            updatedAt = System.currentTimeMillis()
        )
        dao.upsertTasbih(updated)
        Result.success(updated)
    }

    suspend fun deleteCustomTasbih(id: String) = withContext(Dispatchers.IO) {
        dao.deleteCustomTasbih(id)
        dao.deleteLogsForTasbih(id)
        dao.deleteHistoryForTasbih(id)
    }

    suspend fun toggleFavorite(id: String) = withContext(Dispatchers.IO) {
        val existing = dao.getTasbihById(id) ?: return@withContext
        dao.updateFavorite(id, !existing.isFavorite)
    }

    suspend fun incrementCountWithResult(id: String, delta: Int = 1, dateKey: String = todayDateKey()): TasbihIncrementResult =
        withContext(Dispatchers.IO) {
            counterMutex.withLock {
                val existing = dao.getTasbihById(id)
                    ?: return@withLock TasbihIncrementResult(false, 0, 0L, 0)
                if (delta <= 0) {
                    return@withLock TasbihIncrementResult(false, existing.currentCount, existing.totalLifetimeCount, existing.targetCount)
                }
                val nextCount = existing.currentCount + delta
                val nextTotal = existing.totalLifetimeCount + delta
                val reachedTarget = existing.targetCount > 0 && existing.currentCount < existing.targetCount && nextCount >= existing.targetCount
                dao.updateCounters(id, nextCount, nextTotal)

                val prevLog = dao.getDailyLog(id, dateKey)
                dao.upsertDailyLog(
                    TasbihDailyLogEntity(
                        tasbihId = id,
                        dateKey = dateKey,
                        count = (prevLog?.count ?: 0) + delta,
                        completedSessions = (prevLog?.completedSessions ?: 0) + if (reachedTarget) 1 else 0,
                        updatedAt = System.currentTimeMillis()
                    )
                )
                if (reachedTarget) {
                    dao.upsertHistory(
                        TasbihHistoryEntity(
                            id = "hist_${UUID.randomUUID().toString().take(12)}",
                            tasbihId = id,
                            tasbihTitle = existing.title,
                            dateKey = dateKey,
                            countDelta = existing.targetCount,
                            action = "COMPLETED",
                            note = "লক্ষ্যমাত্রা পূর্ণ হয়েছে"
                        )
                    )
                }
                TasbihIncrementResult(
                    reachedTarget = reachedTarget,
                    currentCount = nextCount,
                    totalLifetimeCount = nextTotal,
                    targetCount = existing.targetCount
                )
            }
        }

    suspend fun incrementCount(id: String, delta: Int = 1, dateKey: String = todayDateKey()): Boolean =
        incrementCountWithResult(id, delta, dateKey).reachedTarget

    suspend fun decrementCount(id: String, dateKey: String = todayDateKey()) =
        withContext(Dispatchers.IO) {
            counterMutex.withLock {
                val existing = dao.getTasbihById(id) ?: return@withLock
                if (existing.currentCount <= 0) return@withLock
                val nextCount = (existing.currentCount - 1).coerceAtLeast(0)
                val nextTotal = (existing.totalLifetimeCount - 1L).coerceAtLeast(0L)
                dao.updateCounters(id, nextCount, nextTotal)

                val prevLog = dao.getDailyLog(id, dateKey)
                if (prevLog != null && prevLog.count > 0) {
                    dao.upsertDailyLog(
                        prevLog.copy(
                            count = (prevLog.count - 1).coerceAtLeast(0),
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
        }

    suspend fun resetCurrentCount(id: String, dateKey: String = todayDateKey()) =
        withContext(Dispatchers.IO) {
            counterMutex.withLock {
                val existing = dao.getTasbihById(id) ?: return@withLock
                if (existing.currentCount > 0) {
                    dao.upsertHistory(
                        TasbihHistoryEntity(
                            id = "hist_${UUID.randomUUID().toString().take(12)}",
                            tasbihId = id,
                            tasbihTitle = existing.title,
                            dateKey = dateKey,
                            countDelta = existing.currentCount,
                            action = "RESET",
                            note = "কাউন্টার রিসেট করা হয়েছে"
                        )
                    )
                }
                dao.updateCounters(id, 0, existing.totalLifetimeCount)
            }
        }

    suspend fun updateHistoryEntry(id: String, newCount: Int, note: String) =
        withContext(Dispatchers.IO) {
            dao.updateHistoryEntry(id, newCount.coerceAtLeast(0), note.trim())
        }

    suspend fun deleteHistoryEntry(id: String) = withContext(Dispatchers.IO) {
        dao.deleteHistoryEntry(id)
    }

    suspend fun updateTarget(id: String, newTarget: Int) = withContext(Dispatchers.IO) {
        val existing = dao.getTasbihById(id) ?: return@withContext
        dao.upsertTasbih(existing.copy(targetCount = newTarget.coerceAtLeast(0), updatedAt = System.currentTimeMillis()))
    }

    fun computePeriodReport(
        tasbihs: List<CustomTasbihEntity>,
        logs: List<TasbihDailyLogEntity>,
        todayKey: String = todayDateKey()
    ): TasbihPeriodReport {
        val weekStart = offsetDateKey(todayKey, -6)
        val monthStart = offsetDateKey(todayKey, -29)
        val todayLogs = logs.filter { it.dateKey == todayKey }
        val weekLogs = logs.filter { it.dateKey >= weekStart && it.dateKey <= todayKey }
        val monthLogs = logs.filter { it.dateKey >= monthStart && it.dateKey <= todayKey }
        return TasbihPeriodReport(
            todayCount = todayLogs.sumOf { it.count },
            weekCount = weekLogs.sumOf { it.count },
            monthCount = monthLogs.sumOf { it.count },
            lifetimeCount = tasbihs.sumOf { it.totalLifetimeCount },
            completedSessionsToday = todayLogs.sumOf { it.completedSessions },
            activeDaysThisMonth = monthLogs.filter { it.count > 0 }.map { it.dateKey }.distinct().size
        )
    }

    suspend fun exportBackupJsonObject(): JSONObject = withContext(Dispatchers.IO) {
        val tasbihs = dao.getAllTasbihsOnce()
        val logs = dao.getAllDailyLogsOnce()
        val history = dao.getAllHistoryOnce()
        JSONObject().apply {
            put("tasbihItems", JSONArray().apply {
                tasbihs.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("arabicText", t.arabicText)
                        put("meaningBn", t.meaningBn)
                        put("category", t.category)
                        put("targetCount", t.targetCount)
                        put("currentCount", t.currentCount)
                        put("totalLifetimeCount", t.totalLifetimeCount)
                        put("isFavorite", t.isFavorite)
                        put("isBuiltIn", t.isBuiltIn)
                        put("sortOrder", t.sortOrder)
                        put("createdAt", t.createdAt)
                        put("updatedAt", t.updatedAt)
                    })
                }
            })
            put("tasbihDailyLogs", JSONArray().apply {
                logs.forEach { l ->
                    put(JSONObject().apply {
                        put("tasbihId", l.tasbihId)
                        put("dateKey", l.dateKey)
                        put("count", l.count)
                        put("completedSessions", l.completedSessions)
                        put("updatedAt", l.updatedAt)
                    })
                }
            })
            put("tasbihHistory", JSONArray().apply {
                history.forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id)
                        put("tasbihId", h.tasbihId)
                        put("tasbihTitle", h.tasbihTitle)
                        put("dateKey", h.dateKey)
                        put("countDelta", h.countDelta)
                        put("action", h.action)
                        put("note", h.note)
                        put("timestamp", h.timestamp)
                    })
                }
            })
        }
    }

    suspend fun importBackupJsonObject(obj: JSONObject) = withContext(Dispatchers.IO) {
        obj.optJSONArray("tasbihItems")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.optString("id", "")
                if (id.isBlank()) continue
                dao.upsertTasbih(
                    CustomTasbihEntity(
                        id = id,
                        title = ArabicTextValidator.normalizeHonorifics(o.optString("title", "")),
                        arabicText = o.optString("arabicText", ""),
                        meaningBn = ArabicTextValidator.normalizeHonorifics(o.optString("meaningBn", "")),
                        category = o.optString("category", "zikr"),
                        targetCount = o.optInt("targetCount", 33).coerceAtLeast(0),
                        currentCount = o.optInt("currentCount", 0).coerceAtLeast(0),
                        totalLifetimeCount = o.optLong("totalLifetimeCount", 0L).coerceAtLeast(0L),
                        isFavorite = o.optBoolean("isFavorite", false),
                        isBuiltIn = o.optBoolean("isBuiltIn", false),
                        sortOrder = o.optInt("sortOrder", 100),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }
        obj.optJSONArray("tasbihDailyLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val tid = o.optString("tasbihId", "")
                val dk = o.optString("dateKey", "")
                if (tid.isBlank() || dk.isBlank()) continue
                dao.upsertDailyLog(
                    TasbihDailyLogEntity(
                        tasbihId = tid,
                        dateKey = dk,
                        count = o.optInt("count", 0).coerceAtLeast(0),
                        completedSessions = o.optInt("completedSessions", 0).coerceAtLeast(0),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }
        obj.optJSONArray("tasbihHistory")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val id = o.optString("id", "")
                if (id.isBlank()) continue
                dao.upsertHistory(
                    TasbihHistoryEntity(
                        id = id,
                        tasbihId = o.optString("tasbihId", ""),
                        tasbihTitle = o.optString("tasbihTitle", ""),
                        dateKey = o.optString("dateKey", ""),
                        countDelta = o.optInt("countDelta", 0).coerceAtLeast(0),
                        action = o.optString("action", "COMPLETED"),
                        note = o.optString("note", ""),
                        timestamp = o.optLong("timestamp", System.currentTimeMillis())
                    )
                )
            }
        }
    }

    companion object {
        fun todayDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun offsetDateKey(baseDateKey: String, daysOffset: Int): String {
            return runCatching {
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val date = fmt.parse(baseDateKey) ?: return baseDateKey
                val cal = Calendar.getInstance()
                cal.time = date
                cal.add(Calendar.DAY_OF_YEAR, daysOffset)
                fmt.format(cal.time)
            }.getOrDefault(baseDateKey)
        }
    }
}
