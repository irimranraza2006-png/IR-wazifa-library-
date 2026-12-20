package com.example.data.repository

import com.example.data.local.NamazAuditLogEntity
import com.example.data.local.NamazDailyLogEntity
import com.example.data.local.NamazTrackingDao
import com.example.data.local.NaflDailyLogEntity
import com.example.data.local.QazaTransactionEntity
import com.example.data.local.SettingsStore
import com.example.data.model.DailyNamazSummary
import com.example.data.model.HanafiPrayerSpecs
import com.example.data.model.MonthlyNamazReport
import com.example.data.model.PrayerFardStatus
import com.example.data.model.QazaNamazCounts
import com.example.data.model.WeeklyNamazReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

class NamazTrackingRepository(
    private val dao: NamazTrackingDao,
    private val settingsStore: SettingsStore? = null
) {
    fun observeLogsForDate(dateKey: String): Flow<List<NamazDailyLogEntity>> =
        dao.observeLogsForDate(dateKey)

    fun observeLogsBetween(startDate: String, endDate: String): Flow<List<NamazDailyLogEntity>> =
        dao.observeLogsBetween(startDate, endDate)

    fun observeNaflForDate(dateKey: String): Flow<NaflDailyLogEntity?> =
        dao.observeNaflForDate(dateKey)

    fun observeNaflBetween(startDate: String, endDate: String): Flow<List<NaflDailyLogEntity>> =
        dao.observeNaflBetween(startDate, endDate)

    fun observeQazaTransactions(): Flow<List<QazaTransactionEntity>> =
        dao.observeQazaTransactions()

    fun observeAuditLogsForDate(dateKey: String): Flow<List<NamazAuditLogEntity>> =
        dao.observeAuditLogsForDate(dateKey)

    fun observeDailySummary(dateKey: String, defaultNaflGoal: Int): Flow<DailyNamazSummary> =
        combine(
            dao.observeLogsForDate(dateKey),
            dao.observeNaflForDate(dateKey)
        ) { logs, nafl ->
            buildDailySummary(dateKey, logs, nafl, defaultNaflGoal)
        }

    fun observeWeeklyReport(
        defaultNaflGoal: Int,
        referenceCalendar: Calendar = Calendar.getInstance()
    ): Flow<WeeklyNamazReport> {
        val keys = HanafiPrayerSpecs.saturdayToFridayKeys(referenceCalendar)
        return combine(
            dao.observeLogsBetween(keys.first(), keys.last()),
            dao.observeNaflBetween(keys.first(), keys.last())
        ) { logs, nafls ->
            buildWeeklyReport(keys, logs, nafls, defaultNaflGoal)
        }
    }

    fun observeMonthlyReport(
        year: Int,
        monthZeroBased: Int,
        defaultNaflGoal: Int
    ): Flow<MonthlyNamazReport> {
        val keys = HanafiPrayerSpecs.monthDayKeys(year, monthZeroBased)
        return combine(
            dao.observeLogsBetween(keys.first(), keys.last()),
            dao.observeNaflBetween(keys.first(), keys.last())
        ) { logs, nafls ->
            buildMonthlyReport(year, monthZeroBased, keys, logs, nafls, defaultNaflGoal)
        }
    }

    suspend fun getAllAuditLogsOnce(): List<NamazAuditLogEntity> = withContext(Dispatchers.IO) {
        dao.getAllAuditLogsOnce()
    }

    /**
     * Marks a waqt's Fard status. Strictly separate from Nayk Amal / Wazifa completion.
     * Never silently decrements Qaza counts — use [confirmQazaPrayed] for QAZA_CONFIRMED.
     */
    suspend fun setFardStatus(
        dateKey: String,
        waqtId: String,
        status: PrayerFardStatus,
        recordAudit: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getLog(dateKey, waqtId) ?: NamazDailyLogEntity(
            dateKey = dateKey,
            waqtId = waqtId
        )
        if (recordAudit && existing.fardStatus != status.key) {
            dao.insertAuditLog(
                NamazAuditLogEntity(
                    dateKey = dateKey,
                    waqtId = waqtId,
                    fieldChanged = "fardStatus",
                    oldValue = existing.fardStatus,
                    newValue = status.key
                )
            )
        }
        dao.upsertLog(
            existing.copy(
                fardStatus = status.key,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleSunnahCategory(
        dateKey: String,
        waqtId: String,
        isMuakkadah: Boolean,
        rakats: Int,
        done: Boolean,
        recordAudit: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getLog(dateKey, waqtId) ?: NamazDailyLogEntity(
            dateKey = dateKey,
            waqtId = waqtId
        )
        val safeRakats = if (done) rakats.coerceAtLeast(0) else 0
        val updated = if (isMuakkadah) {
            if (recordAudit && existing.sunnahMuakkadahDone != done) {
                dao.insertAuditLog(
                    NamazAuditLogEntity(
                        dateKey = dateKey,
                        waqtId = waqtId,
                        fieldChanged = "sunnahMuakkadah",
                        oldValue = if (existing.sunnahMuakkadahDone) "${existing.sunnahMuakkadahRakats}" else "0",
                        newValue = "$safeRakats"
                    )
                )
            }
            existing.copy(
                sunnahMuakkadahDone = done,
                sunnahMuakkadahRakats = safeRakats,
                updatedAt = System.currentTimeMillis()
            )
        } else {
            if (recordAudit && existing.sunnahGhairMuakkadahDone != done) {
                dao.insertAuditLog(
                    NamazAuditLogEntity(
                        dateKey = dateKey,
                        waqtId = waqtId,
                        fieldChanged = "sunnahGhairMuakkadah",
                        oldValue = if (existing.sunnahGhairMuakkadahDone) "${existing.sunnahGhairMuakkadahRakats}" else "0",
                        newValue = "$safeRakats"
                    )
                )
            }
            existing.copy(
                sunnahGhairMuakkadahDone = done,
                sunnahGhairMuakkadahRakats = safeRakats,
                updatedAt = System.currentTimeMillis()
            )
        }
        dao.upsertLog(updated)
    }

    suspend fun setWitrStatus(
        dateKey: String,
        status: PrayerFardStatus,
        recordAudit: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getLog(dateKey, "isha") ?: NamazDailyLogEntity(
            dateKey = dateKey,
            waqtId = "isha"
        )
        if (recordAudit && existing.witrStatus != status.key) {
            dao.insertAuditLog(
                NamazAuditLogEntity(
                    dateKey = dateKey,
                    waqtId = "witr",
                    fieldChanged = "witrStatus",
                    oldValue = existing.witrStatus,
                    newValue = status.key
                )
            )
        }
        dao.upsertLog(
            existing.copy(
                witrStatus = status.key,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun adjustNaflForDate(
        dateKey: String,
        deltaRakats: Int,
        deltaPrayers: Int,
        defaultGoalRakats: Int
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getNafl(dateKey) ?: NaflDailyLogEntity(
            dateKey = dateKey,
            targetRakats = defaultGoalRakats.coerceAtLeast(0)
        )
        val newRakats = (existing.completedRakats + deltaRakats).coerceAtLeast(0)
        val newPrayers = if (newRakats == 0) 0 else (existing.prayerCount + deltaPrayers).coerceAtLeast(0)
        dao.upsertNafl(
            existing.copy(
                targetRakats = defaultGoalRakats.coerceAtLeast(0),
                completedRakats = newRakats,
                prayerCount = newPrayers,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun setNaflForDate(
        dateKey: String,
        completedRakats: Int,
        prayerCount: Int,
        targetRakats: Int,
        recordAudit: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getNafl(dateKey)
        val safeRakats = completedRakats.coerceAtLeast(0)
        val safePrayers = if (safeRakats == 0) 0 else prayerCount.coerceAtLeast(1)
        if (recordAudit && (existing?.completedRakats ?: 0) != safeRakats) {
            dao.insertAuditLog(
                NamazAuditLogEntity(
                    dateKey = dateKey,
                    waqtId = "nafl",
                    fieldChanged = "naflRakats",
                    oldValue = "${existing?.completedRakats ?: 0}",
                    newValue = "$safeRakats"
                )
            )
        }
        dao.upsertNafl(
            NaflDailyLogEntity(
                dateKey = dateKey,
                targetRakats = targetRakats.coerceAtLeast(0),
                completedRakats = safeRakats,
                prayerCount = safePrayers,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    /**
     * Automatically marks ended waqts as MISSED when their status is still PENDING.
     * NEVER auto-confirms Qaza and NEVER modifies Qaza balance.
     */
    suspend fun autoMarkEndedWaqtsAsMissed(
        dateKey: String,
        currentMinuteOfDay: Int,
        waqtEndMinutes: Map<String, Int>
    ): Int = withContext(Dispatchers.IO) {
        var markedCount = 0
        for (waqtId in HanafiPrayerSpecs.DAILY_WAQT_IDS) {
            val endMin = waqtEndMinutes[waqtId] ?: continue
            if (currentMinuteOfDay < endMin) continue
            val existing = dao.getLog(dateKey, waqtId)
            val currentStatus = PrayerFardStatus.fromKey(existing?.fardStatus)
            if (currentStatus == PrayerFardStatus.PENDING) {
                val updated = (existing ?: NamazDailyLogEntity(dateKey = dateKey, waqtId = waqtId)).copy(
                    fardStatus = PrayerFardStatus.MISSED.key,
                    updatedAt = System.currentTimeMillis()
                )
                dao.upsertLog(updated)
                markedCount++
            }
        }
        markedCount
    }

    /**
     * Idempotent Qaza confirmation: duplicate txId is ignored so balance is never double-decremented.
     * Returns true if a new transaction was applied, false if ignored (duplicate txId).
     */
    suspend fun confirmQazaPrayed(
        waqtId: String,
        txId: String = "qaza_${waqtId}_${UUID.randomUUID().toString().take(12)}",
        dateKey: String = HanafiPrayerSpecs.todayKey(),
        source: String = "qaza_manager",
        note: String = "",
        markDailyLogConfirmed: Boolean = false,
        logDateKey: String = dateKey
    ): Boolean = withContext(Dispatchers.IO) {
        if (waqtId !in HanafiPrayerSpecs.QAZA_WAQT_IDS) return@withContext false
        val rowId = dao.insertQazaTransactionIfAbsent(
            QazaTransactionEntity(
                txId = txId,
                waqtId = waqtId,
                delta = -1,
                dateKey = dateKey,
                source = source,
                note = note.trim().take(160)
            )
        )
        if (rowId == -1L) return@withContext false

        settingsStore?.let { store ->
            val current = store.currentSettings().qazaCounts
            store.updateQazaCounts(decrementCount(current, waqtId, 1))
        }

        if (markDailyLogConfirmed) {
            if (waqtId == "witr") {
                val existing = dao.getLog(logDateKey, "isha") ?: NamazDailyLogEntity(
                    dateKey = logDateKey,
                    waqtId = "isha"
                )
                if (existing.witrStatus != PrayerFardStatus.QAZA_CONFIRMED.key) {
                    dao.insertAuditLog(
                        NamazAuditLogEntity(
                            dateKey = logDateKey,
                            waqtId = "witr",
                            fieldChanged = "witrStatus",
                            oldValue = existing.witrStatus,
                            newValue = PrayerFardStatus.QAZA_CONFIRMED.key
                        )
                    )
                }
                dao.upsertLog(
                    existing.copy(
                        witrStatus = PrayerFardStatus.QAZA_CONFIRMED.key,
                        witrQazaTxId = txId,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            } else {
                val existing = dao.getLog(logDateKey, waqtId) ?: NamazDailyLogEntity(
                    dateKey = logDateKey,
                    waqtId = waqtId
                )
                if (existing.fardStatus != PrayerFardStatus.QAZA_CONFIRMED.key) {
                    dao.insertAuditLog(
                        NamazAuditLogEntity(
                            dateKey = logDateKey,
                            waqtId = waqtId,
                            fieldChanged = "fardStatus",
                            oldValue = existing.fardStatus,
                            newValue = PrayerFardStatus.QAZA_CONFIRMED.key
                        )
                    )
                }
                dao.upsertLog(
                    existing.copy(
                        fardStatus = PrayerFardStatus.QAZA_CONFIRMED.key,
                        qazaConfirmedAt = System.currentTimeMillis(),
                        qazaTxId = txId,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
        true
    }

    suspend fun addQazaBalance(
        waqtId: String,
        delta: Int,
        txId: String = "adj_${waqtId}_${UUID.randomUUID().toString().take(12)}",
        dateKey: String = HanafiPrayerSpecs.todayKey(),
        source: String = "manual_adjust",
        note: String = ""
    ): Boolean = withContext(Dispatchers.IO) {
        if (waqtId !in HanafiPrayerSpecs.QAZA_WAQT_IDS || delta == 0) return@withContext false
        val rowId = dao.insertQazaTransactionIfAbsent(
            QazaTransactionEntity(
                txId = txId,
                waqtId = waqtId,
                delta = delta,
                dateKey = dateKey,
                source = source,
                note = note.trim().take(160)
            )
        )
        if (rowId == -1L) return@withContext false

        settingsStore?.let { store ->
            val current = store.currentSettings().qazaCounts
            val updated = if (delta > 0) incrementCount(current, waqtId, delta)
            else decrementCount(current, waqtId, -delta)
            store.updateQazaCounts(updated)
        }
        true
    }

    suspend fun setInitialQazaBalance(
        newCounts: QazaNamazCounts,
        note: String = "প্রাথমিক ব্যালেন্স হালনাগাদ"
    ) = withContext(Dispatchers.IO) {
        val store = settingsStore ?: return@withContext
        val old = store.currentSettings().qazaCounts
        val sanitized = QazaNamazCounts(
            fajr = newCounts.fajr.coerceAtLeast(0),
            zuhr = newCounts.zuhr.coerceAtLeast(0),
            asr = newCounts.asr.coerceAtLeast(0),
            maghrib = newCounts.maghrib.coerceAtLeast(0),
            isha = newCounts.isha.coerceAtLeast(0),
            witr = newCounts.witr.coerceAtLeast(0)
        )
        val today = HanafiPrayerSpecs.todayKey()
        val diffs = listOf(
            "fajr" to (sanitized.fajr - old.fajr),
            "zuhr" to (sanitized.zuhr - old.zuhr),
            "asr" to (sanitized.asr - old.asr),
            "maghrib" to (sanitized.maghrib - old.maghrib),
            "isha" to (sanitized.isha - old.isha),
            "witr" to (sanitized.witr - old.witr)
        )
        diffs.filter { it.second != 0 }.forEach { (waqt, diff) ->
            dao.insertQazaTransactionIfAbsent(
                QazaTransactionEntity(
                    txId = "init_${waqt}_${UUID.randomUUID().toString().take(10)}",
                    waqtId = waqt,
                    delta = diff,
                    dateKey = today,
                    source = "manual_balance",
                    note = note
                )
            )
        }
        store.updateQazaCounts(sanitized)
    }

    suspend fun exportBackupJsonObject(): JSONObject = withContext(Dispatchers.IO) {
        val logs = dao.getAllLogsOnce()
        val nafls = dao.getAllNaflOnce()
        val txs = dao.getAllQazaTransactionsOnce()
        val audits = dao.getAllAuditLogsOnce()

        JSONObject().apply {
            put("namazDailyLogs", JSONArray().apply {
                logs.forEach { l ->
                    put(JSONObject().apply {
                        put("dateKey", l.dateKey)
                        put("waqtId", l.waqtId)
                        put("fardStatus", l.fardStatus)
                        put("qazaConfirmedAt", l.qazaConfirmedAt)
                        put("qazaTxId", l.qazaTxId)
                        put("sunnahMuakkadahRakats", l.sunnahMuakkadahRakats)
                        put("sunnahMuakkadahDone", l.sunnahMuakkadahDone)
                        put("sunnahGhairMuakkadahRakats", l.sunnahGhairMuakkadahRakats)
                        put("sunnahGhairMuakkadahDone", l.sunnahGhairMuakkadahDone)
                        put("witrStatus", l.witrStatus)
                        put("witrQazaTxId", l.witrQazaTxId)
                        put("note", l.note)
                        put("updatedAt", l.updatedAt)
                    })
                }
            })
            put("naflDailyLogs", JSONArray().apply {
                nafls.forEach { n ->
                    put(JSONObject().apply {
                        put("dateKey", n.dateKey)
                        put("targetRakats", n.targetRakats)
                        put("completedRakats", n.completedRakats)
                        put("prayerCount", n.prayerCount)
                        put("updatedAt", n.updatedAt)
                    })
                }
            })
            put("qazaTransactions", JSONArray().apply {
                txs.forEach { t ->
                    put(JSONObject().apply {
                        put("txId", t.txId)
                        put("waqtId", t.waqtId)
                        put("delta", t.delta)
                        put("dateKey", t.dateKey)
                        put("source", t.source)
                        put("note", t.note)
                        put("createdAt", t.createdAt)
                    })
                }
            })
            put("namazAuditLogs", JSONArray().apply {
                audits.forEach { a ->
                    put(JSONObject().apply {
                        put("dateKey", a.dateKey)
                        put("waqtId", a.waqtId)
                        put("fieldChanged", a.fieldChanged)
                        put("oldValue", a.oldValue)
                        put("newValue", a.newValue)
                        put("changedAt", a.changedAt)
                    })
                }
            })
        }
    }

    /**
     * Backward-compatible, deduplicating restore. Restoring the same backup twice produces zero duplicate rows.
     */
    suspend fun importBackupJsonObject(obj: JSONObject) = withContext(Dispatchers.IO) {
        obj.optJSONArray("namazDailyLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val dateKey = o.optString("dateKey", "")
                val waqtId = o.optString("waqtId", "")
                if (dateKey.isBlank() || waqtId.isBlank()) continue
                dao.upsertLog(
                    NamazDailyLogEntity(
                        dateKey = dateKey,
                        waqtId = waqtId,
                        fardStatus = o.optString("fardStatus", PrayerFardStatus.PENDING.key),
                        qazaConfirmedAt = o.optLong("qazaConfirmedAt", 0L),
                        qazaTxId = o.optString("qazaTxId", ""),
                        sunnahMuakkadahRakats = o.optInt("sunnahMuakkadahRakats", 0).coerceAtLeast(0),
                        sunnahMuakkadahDone = o.optBoolean("sunnahMuakkadahDone", false),
                        sunnahGhairMuakkadahRakats = o.optInt("sunnahGhairMuakkadahRakats", 0).coerceAtLeast(0),
                        sunnahGhairMuakkadahDone = o.optBoolean("sunnahGhairMuakkadahDone", false),
                        witrStatus = o.optString("witrStatus", PrayerFardStatus.PENDING.key),
                        witrQazaTxId = o.optString("witrQazaTxId", ""),
                        note = o.optString("note", ""),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }
        obj.optJSONArray("naflDailyLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val dateKey = o.optString("dateKey", "")
                if (dateKey.isBlank()) continue
                dao.upsertNafl(
                    NaflDailyLogEntity(
                        dateKey = dateKey,
                        targetRakats = o.optInt("targetRakats", 4).coerceAtLeast(0),
                        completedRakats = o.optInt("completedRakats", 0).coerceAtLeast(0),
                        prayerCount = o.optInt("prayerCount", 0).coerceAtLeast(0),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }
        obj.optJSONArray("qazaTransactions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val txId = o.optString("txId", "")
                val waqtId = o.optString("waqtId", "")
                if (txId.isBlank() || waqtId.isBlank()) continue
                // IGNORE strategy on PrimaryKey(txId) guarantees zero duplicate transactions
                dao.insertQazaTransactionIfAbsent(
                    QazaTransactionEntity(
                        txId = txId,
                        waqtId = waqtId,
                        delta = o.optInt("delta", 0),
                        dateKey = o.optString("dateKey", HanafiPrayerSpecs.todayKey()),
                        source = o.optString("source", "backup_restore"),
                        note = o.optString("note", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }
        obj.optJSONArray("namazAuditLogs")?.let { arr ->
            val existingKeys = dao.getAllAuditLogsOnce().map {
                "${it.dateKey}|${it.waqtId}|${it.fieldChanged}|${it.oldValue}|${it.newValue}|${it.changedAt}"
            }.toMutableSet()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val dateKey = o.optString("dateKey", "")
                val waqtId = o.optString("waqtId", "")
                val field = o.optString("fieldChanged", "")
                val oldVal = o.optString("oldValue", "")
                val newVal = o.optString("newValue", "")
                val changedAt = o.optLong("changedAt", 0L)
                if (dateKey.isBlank() || waqtId.isBlank() || field.isBlank()) continue
                val key = "$dateKey|$waqtId|$field|$oldVal|$newVal|$changedAt"
                if (existingKeys.add(key)) {
                    dao.insertAuditLog(
                        NamazAuditLogEntity(
                            dateKey = dateKey,
                            waqtId = waqtId,
                            fieldChanged = field,
                            oldValue = oldVal,
                            newValue = newVal,
                            changedAt = changedAt
                        )
                    )
                }
            }
        }
    }

    companion object {
        fun decrementCount(counts: QazaNamazCounts, waqtId: String, amount: Int): QazaNamazCounts =
            when (waqtId) {
                "fajr" -> counts.copy(fajr = (counts.fajr - amount).coerceAtLeast(0))
                "zuhr" -> counts.copy(zuhr = (counts.zuhr - amount).coerceAtLeast(0))
                "asr" -> counts.copy(asr = (counts.asr - amount).coerceAtLeast(0))
                "maghrib" -> counts.copy(maghrib = (counts.maghrib - amount).coerceAtLeast(0))
                "isha" -> counts.copy(isha = (counts.isha - amount).coerceAtLeast(0))
                "witr" -> counts.copy(witr = (counts.witr - amount).coerceAtLeast(0))
                else -> counts
            }

        fun incrementCount(counts: QazaNamazCounts, waqtId: String, amount: Int): QazaNamazCounts =
            when (waqtId) {
                "fajr" -> counts.copy(fajr = (counts.fajr + amount).coerceAtLeast(0))
                "zuhr" -> counts.copy(zuhr = (counts.zuhr + amount).coerceAtLeast(0))
                "asr" -> counts.copy(asr = (counts.asr + amount).coerceAtLeast(0))
                "maghrib" -> counts.copy(maghrib = (counts.maghrib + amount).coerceAtLeast(0))
                "isha" -> counts.copy(isha = (counts.isha + amount).coerceAtLeast(0))
                "witr" -> counts.copy(witr = (counts.witr + amount).coerceAtLeast(0))
                else -> counts
            }

        fun buildDailySummary(
            dateKey: String,
            logs: List<NamazDailyLogEntity>,
            nafl: NaflDailyLogEntity?,
            defaultNaflGoal: Int
        ): DailyNamazSummary {
            val dailyLogs = logs.filter { it.waqtId in HanafiPrayerSpecs.DAILY_WAQT_IDS }
            val byWaqt = dailyLogs.associateBy { it.waqtId }

            var fardPrayed = 0
            var fardQazaConfirmed = 0
            var fardMissed = 0
            var fardRakats = 0
            var sunnahPrayerCount = 0
            var sunnahMuakkadahRakats = 0
            var sunnahGhairMuakkadahRakats = 0

            for (waqtId in HanafiPrayerSpecs.DAILY_WAQT_IDS) {
                val spec = HanafiPrayerSpecs.specFor(waqtId)
                val log = byWaqt[waqtId] ?: continue
                when (PrayerFardStatus.fromKey(log.fardStatus)) {
                    PrayerFardStatus.PRAYED -> {
                        fardPrayed++
                        fardRakats += spec.fardRakats
                    }
                    PrayerFardStatus.QAZA_CONFIRMED -> {
                        fardQazaConfirmed++
                        fardRakats += spec.fardRakats
                    }
                    PrayerFardStatus.MISSED -> fardMissed++
                    PrayerFardStatus.PENDING -> Unit
                }
                if (log.sunnahMuakkadahDone && log.sunnahMuakkadahRakats > 0) {
                    sunnahMuakkadahRakats += log.sunnahMuakkadahRakats
                    sunnahPrayerCount += if (waqtId == "zuhr") 2 else 1
                }
                if (log.sunnahGhairMuakkadahDone && log.sunnahGhairMuakkadahRakats > 0) {
                    sunnahGhairMuakkadahRakats += log.sunnahGhairMuakkadahRakats
                    sunnahPrayerCount += 1
                }
            }

            val ishaLog = byWaqt["isha"]
            val witrStatus = PrayerFardStatus.fromKey(ishaLog?.witrStatus)
            val witrRakats = if (witrStatus == PrayerFardStatus.PRAYED || witrStatus == PrayerFardStatus.QAZA_CONFIRMED) {
                HanafiPrayerSpecs.ISHA.witrRakats
            } else {
                0
            }

            val naflGoal = nafl?.targetRakats ?: defaultNaflGoal.coerceAtLeast(0)
            val naflCompleted = nafl?.completedRakats ?: 0
            val naflCount = nafl?.prayerCount ?: 0

            val isTracked = dailyLogs.any {
                it.fardStatus != PrayerFardStatus.PENDING.key ||
                    it.sunnahMuakkadahDone ||
                    it.sunnahGhairMuakkadahDone ||
                    it.witrStatus != PrayerFardStatus.PENDING.key
            } || naflCompleted > 0

            return DailyNamazSummary(
                dateKey = dateKey,
                fardPrayedCount = fardPrayed,
                fardQazaConfirmedCount = fardQazaConfirmed,
                fardMissedCount = fardMissed,
                fardPlannedCount = HanafiPrayerSpecs.dailyPlannedFardCount(),
                fardRakats = fardRakats,
                fardPlannedRakats = HanafiPrayerSpecs.dailyPlannedFardRakats(),
                sunnahCompletedPrayerCount = sunnahPrayerCount,
                sunnahMuakkadahRakats = sunnahMuakkadahRakats,
                sunnahGhairMuakkadahRakats = sunnahGhairMuakkadahRakats,
                sunnahPlannedMuakkadahRakats = HanafiPrayerSpecs.dailyPlannedSunnahMuakkadahRakats(),
                sunnahPlannedGhairMuakkadahRakats = HanafiPrayerSpecs.dailyPlannedSunnahGhairMuakkadahRakats(),
                witrStatus = witrStatus,
                witrRakats = witrRakats,
                naflGoalRakats = naflGoal,
                naflCompletedRakats = naflCompleted,
                naflPrayerCount = naflCount,
                isTracked = isTracked
            )
        }

        fun buildWeeklyReport(
            satToFriKeys: List<String>,
            logs: List<NamazDailyLogEntity>,
            nafls: List<NaflDailyLogEntity>,
            defaultNaflGoal: Int
        ): WeeklyNamazReport {
            val logsByDate = logs.groupBy { it.dateKey }
            val naflByDate = nafls.associateBy { it.dateKey }
            val days = satToFriKeys.map { key ->
                buildDailySummary(key, logsByDate[key].orEmpty(), naflByDate[key], defaultNaflGoal)
            }
            return WeeklyNamazReport(
                startDateKey = satToFriKeys.firstOrNull().orEmpty(),
                endDateKey = satToFriKeys.lastOrNull().orEmpty(),
                days = days,
                totalPrayersCompleted = days.sumOf { it.totalPrayersCompleted },
                totalFardPrayed = days.sumOf { it.fardPrayedCount + it.fardQazaConfirmedCount },
                totalSunnahPrayers = days.sumOf { it.sunnahCompletedPrayerCount },
                totalNaflPrayers = days.sumOf { it.naflPrayerCount },
                totalWitrPrayed = days.count {
                    it.witrStatus == PrayerFardStatus.PRAYED || it.witrStatus == PrayerFardStatus.QAZA_CONFIRMED
                },
                totalRakats = days.sumOf { it.totalRakats },
                trackedDays = days.count { it.isTracked },
                plannedFardTotal = days.sumOf { it.fardPlannedCount },
                plannedNaflRakatsTotal = days.sumOf { it.naflGoalRakats },
                completedNaflRakatsTotal = days.sumOf { it.naflCompletedRakats }
            )
        }

        fun buildMonthlyReport(
            year: Int,
            monthZeroBased: Int,
            monthKeys: List<String>,
            logs: List<NamazDailyLogEntity>,
            nafls: List<NaflDailyLogEntity>,
            defaultNaflGoal: Int
        ): MonthlyNamazReport {
            val logsByDate = logs.groupBy { it.dateKey }
            val naflByDate = nafls.associateBy { it.dateKey }
            val days = monthKeys.map { key ->
                buildDailySummary(key, logsByDate[key].orEmpty(), naflByDate[key], defaultNaflGoal)
            }
            return MonthlyNamazReport(
                year = year,
                monthZeroBased = monthZeroBased,
                days = days,
                totalPrayersCompleted = days.sumOf { it.totalPrayersCompleted },
                totalRakats = days.sumOf { it.totalRakats },
                fardPrayedTotal = days.sumOf { it.fardPrayedCount },
                fardMissedTotal = days.sumOf { it.fardMissedCount },
                fardQazaConfirmedTotal = days.sumOf { it.fardQazaConfirmedCount },
                totalSunnahRakats = days.sumOf { it.totalSunnahRakats },
                totalNaflRakats = days.sumOf { it.naflCompletedRakats },
                totalWitrPrayed = days.count {
                    it.witrStatus == PrayerFardStatus.PRAYED || it.witrStatus == PrayerFardStatus.QAZA_CONFIRMED
                },
                trackedDays = days.count { it.isTracked }
            )
        }
    }
}
