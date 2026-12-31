package com.example.data.local

import android.content.Context
import android.util.Log
import com.example.data.model.MissedAmalCheckIn
import com.example.data.model.MissedReasonType
import com.example.data.model.NaykAamalAnswer
import com.example.data.model.NaykAamalCatalog
import com.example.data.model.NaykAamalDeck
import com.example.data.model.NaykAamalFrequency
import com.example.data.model.NaykAamalItem
import com.example.data.model.NaykAamalMonthlyStats
import com.example.data.model.NaykAamalWaqt
import com.example.data.model.NaykAamalWaqtMapper
import com.example.data.model.UserGenderMode
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NaykAamalStore(private val context: Context) {

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    @Volatile
    private var cachedCatalog: NaykAamalCatalog? = null

    fun loadCatalog(): NaykAamalCatalog {
        cachedCatalog?.let { return it }
        val jsonText = com.example.util.CompressedStreamHelper.openAssetText(context, ASSET_PATH)
            ?: throw java.io.FileNotFoundException("Asset not found: $ASSET_PATH(.xz|.gz)")
        val root = JSONObject(jsonText)
        val parsed = NaykAamalCatalog(
            male = parseDeck(root.getJSONObject("male"), UserGenderMode.MALE),
            female = parseDeck(root.getJSONObject("female"), UserGenderMode.FEMALE)
        )
        cachedCatalog = parsed
        return parsed
    }

    private fun parseDeck(obj: JSONObject, gender: UserGenderMode): NaykAamalDeck {
        val itemsArr = obj.getJSONArray("items")
        val items = buildList {
            for (i in 0 until itemsArr.length()) {
                val it = itemsArr.getJSONObject(i)
                add(
                    NaykAamalItem(
                        number = it.getInt("number"),
                        text = it.getString("text"),
                        stage = it.optString("stage"),
                        frequency = NaykAamalFrequency.fromKey(it.optString("frequency")),
                        excuseExempt = it.optBoolean("excuseExempt", false),
                        textUr = it.optString("textUr", ""),
                        textEn = it.optString("textEn", ""),
                        stageUr = it.optString("stageUr", ""),
                        stageEn = it.optString("stageEn", "")
                    )
                )
            }
        }
        fun parseRules(key: String): List<String> {
            val rulesArr = obj.optJSONArray(key) ?: return emptyList()
            return buildList {
                for (i in 0 until rulesArr.length()) {
                    val r = rulesArr.optString(i)
                    if (r.isNotBlank()) add(r)
                }
            }
        }
        return NaykAamalDeck(
            gender = gender,
            title = obj.optString("title"),
            items = items,
            bonusTitle = obj.optString("bonusTitle"),
            bonusIntro = obj.optString("bonusIntro"),
            bonusRules = parseRules("bonusRules"),
            titleUr = obj.optString("titleUr", ""),
            titleEn = obj.optString("titleEn", ""),
            bonusTitleUr = obj.optString("bonusTitleUr", ""),
            bonusTitleEn = obj.optString("bonusTitleEn", ""),
            bonusIntroUr = obj.optString("bonusIntroUr", ""),
            bonusIntroEn = obj.optString("bonusIntroEn", ""),
            bonusRulesUr = parseRules("bonusRulesUr"),
            bonusRulesEn = parseRules("bonusRulesEn")
        )
    }

    fun getAnswers(
        gender: UserGenderMode,
        frequency: NaykAamalFrequency,
        periodKey: String = periodKeyFor(frequency)
    ): Map<Int, NaykAamalAnswer> {
        val storageKey = buildKey(gender, frequency, periodKey)
        val raw = prefs.getString(storageKey, null) ?: return emptyMap()
        return runCatching {
            val o = JSONObject(raw)
            val result = mutableMapOf<Int, NaykAamalAnswer>()
            val keys = o.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val num = k.toIntOrNull() ?: continue
                val ans = NaykAamalAnswer.fromKey(o.optString(k)) ?: continue
                result[num] = ans
            }
            result
        }.onFailure { err ->
            Log.w("NaykAamalStore", "Failed to parse answers for $storageKey", err)
        }.getOrDefault(emptyMap())
    }

    fun setAnswer(
        gender: UserGenderMode,
        frequency: NaykAamalFrequency,
        itemNumber: Int,
        answer: NaykAamalAnswer?,
        periodKey: String = periodKeyFor(frequency)
    ) {
        val storageKey = buildKey(gender, frequency, periodKey)
        val current = getAnswers(gender, frequency, periodKey).toMutableMap()
        if (answer == null) {
            current.remove(itemNumber)
        } else {
            current[itemNumber] = answer
        }
        val obj = JSONObject()
        current.forEach { (k, v) -> obj.put(k.toString(), v.key) }
        prefs.edit().putString(storageKey, obj.toString()).apply()
    }

    fun getAllAnswersForToday(gender: UserGenderMode, cal: Calendar = Calendar.getInstance()): Map<Int, NaykAamalAnswer> {
        val merged = mutableMapOf<Int, NaykAamalAnswer>()
        NaykAamalFrequency.entries.forEach { freq ->
            merged.putAll(getAnswers(gender, freq, periodKeyFor(freq, cal)))
        }
        return merged
    }

    fun computeMonthlyStats(
        gender: UserGenderMode,
        checkIns: List<MissedAmalCheckIn>,
        cal: Calendar = Calendar.getInstance()
    ): NaykAamalMonthlyStats {
        val deck = loadCatalog().deckFor(gender)
        val dailyItemsByNum = deck.itemsByFrequency(NaykAamalFrequency.DAILY).associateBy { it.number }
        val monthKey = SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
        val prefix = "${gender.key}_${NaykAamalFrequency.DAILY.key}_${monthKey}"
        val allEntries = prefs.all

        var daysRecorded = 0
        var totalDone = 0
        var totalMissed = 0
        val perItemDoneCount = mutableMapOf<Int, Int>()

        allEntries.forEach { (k, v) ->
            if (k.startsWith(prefix) && v is String) {
                runCatching {
                    val o = JSONObject(v)
                    if (o.length() > 0) {
                        daysRecorded++
                        val iter = o.keys()
                        while (iter.hasNext()) {
                            val numStr = iter.next()
                            val num = numStr.toIntOrNull() ?: continue
                            when (NaykAamalAnswer.fromKey(o.optString(numStr))) {
                                NaykAamalAnswer.DONE -> {
                                    totalDone++
                                    perItemDoneCount[num] = (perItemDoneCount[num] ?: 0) + 1
                                }
                                NaykAamalAnswer.MISSED -> totalMissed++
                                else -> Unit
                            }
                        }
                    }
                }.onFailure { err ->
                    Log.w("NaykAamalStore", "Skipping corrupted monthly entry $k", err)
                }
            }
        }

        val topItems = perItemDoneCount.entries
            .sortedByDescending { it.value }
            .mapNotNull { (num, count) ->
                dailyItemsByNum[num]?.let { it to count }
            }
            .take(8)

        val reasonBreakdown = mutableMapOf<MissedReasonType, Int>()
        checkIns
            .filter { it.dateKey.startsWith(monthKey) }
            .forEach { reasonBreakdown[it.reason] = (reasonBreakdown[it.reason] ?: 0) + 1 }

        return NaykAamalMonthlyStats(
            monthKey = monthKey,
            daysRecorded = daysRecorded,
            totalDone = totalDone,
            totalMissed = totalMissed,
            topConsistentItems = topItems,
            reasonBreakdown = reasonBreakdown
        )
    }

    // Uses English (Gregorian) calendar date strictly (never Hijri lunar date)
    fun isMonthlyWindowOpen(cal: Calendar = Calendar.getInstance()): Boolean {
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return day >= 29 || day == maxDay
    }

    fun isFriday(cal: Calendar = Calendar.getInstance()): Boolean =
        cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    fun yesterdayDateKey(cal: Calendar = Calendar.getInstance()): String {
        val y = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(y.time)
    }

    fun getUnansweredYesterdayCount(gender: UserGenderMode, cal: Calendar = Calendar.getInstance()): Int {
        val deck = loadCatalog().deckFor(gender)
        val dailyItems = deck.itemsByFrequency(NaykAamalFrequency.DAILY)
        if (dailyItems.isEmpty()) return 0
        val yKey = yesterdayDateKey(cal)
        val answers = getAnswers(gender, NaykAamalFrequency.DAILY, yKey)
        return (dailyItems.size - answers.size).coerceAtLeast(0)
    }

    fun getUnansweredTodayCount(gender: UserGenderMode, cal: Calendar = Calendar.getInstance()): Pair<Int, Int> {
        val deck = loadCatalog().deckFor(gender)
        val dailyItems = deck.itemsByFrequency(NaykAamalFrequency.DAILY)
        if (dailyItems.isEmpty()) return 0 to 0
        val tKey = periodKeyFor(NaykAamalFrequency.DAILY, cal)
        val answers = getAnswers(gender, NaykAamalFrequency.DAILY, tKey)
        val pending = (dailyItems.size - answers.size).coerceAtLeast(0)
        return pending to dailyItems.size
    }

    fun getPinnedWaqtsMap(gender: UserGenderMode): Map<Int, Set<NaykAamalWaqt>> {
        val raw = prefs.getString("pinned_waqts_${gender.key}", null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            val map = mutableMapOf<Int, Set<NaykAamalWaqt>>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val num = k.toIntOrNull() ?: continue
                val arr = obj.optJSONArray(k) ?: continue
                val set = buildSet {
                    for (i in 0 until arr.length()) {
                        NaykAamalWaqt.fromKey(arr.optString(i))?.let { add(it) }
                    }
                }
                if (set.isNotEmpty()) map[num] = set
            }
            map
        }.onFailure { err ->
            Log.w("NaykAamalStore", "Failed to parse pinned waqts for ${gender.key}", err)
        }.getOrDefault(emptyMap())
    }

    fun togglePinnedWaqt(gender: UserGenderMode, itemNumber: Int, waqt: NaykAamalWaqt): Set<NaykAamalWaqt> {
        val all = getPinnedWaqtsMap(gender).toMutableMap()
        val cur = (all[itemNumber] ?: emptySet()).toMutableSet()
        if (waqt in cur) cur.remove(waqt) else cur.add(waqt)
        if (cur.isEmpty()) all.remove(itemNumber) else all[itemNumber] = cur
        val root = JSONObject()
        all.forEach { (num, set) ->
            root.put(num.toString(), JSONArray(set.map { it.key }))
        }
        prefs.edit().putString("pinned_waqts_${gender.key}", root.toString()).apply()
        return cur
    }

    fun getHiddenItemsSet(gender: UserGenderMode): Set<Int> {
        val raw = prefs.getString("hidden_items_${gender.key}", null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) {
                    arr.optInt(i, -1).takeIf { it > 0 }?.let { add(it) }
                }
            }
        }.getOrDefault(emptySet())
    }

    fun hideItem(gender: UserGenderMode, itemNumber: Int): Set<Int> {
        val current = getHiddenItemsSet(gender).toMutableSet()
        current.add(itemNumber)
        val arr = JSONArray(current.toList())
        prefs.edit().putString("hidden_items_${gender.key}", arr.toString()).apply()
        return current
    }

    fun restoreHiddenItems(gender: UserGenderMode) {
        prefs.edit().remove("hidden_items_${gender.key}").apply()
    }

    fun getPendingDailyItemsForWaqt(
        gender: UserGenderMode,
        waqt: NaykAamalWaqt,
        cal: Calendar = Calendar.getInstance(),
        onlyIncomplete: Boolean = true
    ): List<NaykAamalItem> {
        val deck = loadCatalog().deckFor(gender)
        val pinned = getPinnedWaqtsMap(gender)
        val dateKey = periodKeyFor(NaykAamalFrequency.DAILY, cal)
        val answers = getAnswers(gender, NaykAamalFrequency.DAILY, dateKey)
        return deck.itemsByFrequency(NaykAamalFrequency.DAILY).filter { item ->
            val matches = NaykAamalWaqtMapper.matchesWaqt(gender, item, pinned[item.number].orEmpty(), waqt)
            matches && (!onlyIncomplete || answers[item.number] == null)
        }
    }

    fun exportAllJson(): JSONObject {
        val root = JSONObject()
        prefs.all.forEach { (k, v) ->
            if (v is String) {
                root.put(k, v)
            }
        }
        return root
    }

    fun importAllJson(obj: JSONObject) {
        val editor = prefs.edit()
        val iter = obj.keys()
        while (iter.hasNext()) {
            val k = iter.next()
            val v = obj.optString(k, "")
            if (v.isNotBlank()) editor.putString(k, v)
        }
        editor.apply()
    }

    fun periodKeyFor(frequency: NaykAamalFrequency, cal: Calendar = Calendar.getInstance()): String =
        when (frequency) {
            NaykAamalFrequency.DAILY -> SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
            NaykAamalFrequency.WEEKLY -> {
                val yr = cal.get(Calendar.YEAR)
                val wk = cal.get(Calendar.WEEK_OF_YEAR)
                String.format(Locale.US, "%04d-W%02d", yr, wk)
            }
            NaykAamalFrequency.MONTHLY -> SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
            NaykAamalFrequency.YEARLY -> SimpleDateFormat("yyyy", Locale.US).format(cal.time)
            NaykAamalFrequency.LIFETIME -> "lifetime"
        }

    private fun buildKey(gender: UserGenderMode, freq: NaykAamalFrequency, periodKey: String): String =
        "${gender.key}_${freq.key}_$periodKey"

    companion object {
        private const val PREFS_NAME = "nayk_aamal_answers_store"
        private const val ASSET_PATH = "data/nayk_aamal.json"
    }
}
