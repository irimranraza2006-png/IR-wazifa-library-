package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject

enum class UserGenderMode(val key: String) {
    MALE("male"),
    FEMALE("female");

    companion object {
        fun fromKey(key: String?): UserGenderMode =
            entries.firstOrNull { it.key == key } ?: MALE
    }
}

enum class NaykAamalFrequency(val key: String) {
    DAILY("daily"),
    WEEKLY("weekly"),
    MONTHLY("monthly"),
    YEARLY("yearly"),
    LIFETIME("lifetime");

    companion object {
        fun fromKey(key: String?): NaykAamalFrequency =
            entries.firstOrNull { it.key == key } ?: DAILY
    }
}

enum class NaykAamalAnswer(val key: String) {
    DONE("done"),
    MISSED("missed"),
    EXCUSED("excused");

    companion object {
        fun fromKey(key: String?): NaykAamalAnswer? =
            entries.firstOrNull { it.key == key }
    }
}

data class NaykAamalItem(
    val number: Int,
    val text: String,
    val stage: String,
    val frequency: NaykAamalFrequency,
    val excuseExempt: Boolean = false,
    val textUr: String = "",
    val textEn: String = "",
    val stageUr: String = "",
    val stageEn: String = ""
) {
    fun localizedText(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> textUr.ifBlank { text }
        AppLanguage.ENGLISH -> textEn.ifBlank { text }
        AppLanguage.BANGLA -> text
    }

    fun localizedStage(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> stageUr.ifBlank { stage }
        AppLanguage.ENGLISH -> stageEn.ifBlank { stage }
        AppLanguage.BANGLA -> stage
    }
}

data class NaykAamalDeck(
    val gender: UserGenderMode,
    val title: String,
    val items: List<NaykAamalItem>,
    val bonusTitle: String,
    val bonusIntro: String,
    val bonusRules: List<String>,
    val titleUr: String = "",
    val titleEn: String = "",
    val bonusTitleUr: String = "",
    val bonusTitleEn: String = "",
    val bonusIntroUr: String = "",
    val bonusIntroEn: String = "",
    val bonusRulesUr: List<String> = emptyList(),
    val bonusRulesEn: List<String> = emptyList()
) {
    fun itemsByFrequency(freq: NaykAamalFrequency): List<NaykAamalItem> =
        items.filter { it.frequency == freq }

    fun localizedTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr.ifBlank { title }
        AppLanguage.ENGLISH -> titleEn.ifBlank { title }
        AppLanguage.BANGLA -> title
    }

    fun localizedBonusTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> bonusTitleUr.ifBlank { bonusTitle }
        AppLanguage.ENGLISH -> bonusTitleEn.ifBlank { bonusTitle }
        AppLanguage.BANGLA -> bonusTitle
    }

    fun localizedBonusIntro(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> bonusIntroUr.ifBlank { bonusIntro }
        AppLanguage.ENGLISH -> bonusIntroEn.ifBlank { bonusIntro }
        AppLanguage.BANGLA -> bonusIntro
    }

    fun localizedBonusRules(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.URDU -> bonusRulesUr.ifEmpty { bonusRules }
        AppLanguage.ENGLISH -> bonusRulesEn.ifEmpty { bonusRules }
        AppLanguage.BANGLA -> bonusRules
    }
}

data class NaykAamalCatalog(
    val male: NaykAamalDeck,
    val female: NaykAamalDeck
) {
    fun deckFor(gender: UserGenderMode): NaykAamalDeck =
        if (gender == UserGenderMode.FEMALE) female else male
}

enum class NaykAamalWaqt(val key: String, val labelBn: String, val shortBn: String) {
    FAJR("fajr", "ফজর ও সকাল", "ফজর"),
    ZUHR("zuhr", "যোহর", "যোহর"),
    ASR("asr", "আসর", "আসর"),
    MAGHRIB("maghrib", "মাগরিব", "মাগরিব"),
    ISHA("isha", "এশা ও রাত", "এশা"),
    ALL_WAQT("all_waqt", "প্রতি ওয়াক্ত", "৫ ওয়াক্ত"),
    MONDAY("monday", "সোমবার", "সোমবার"),
    WEEKLY("weekly", "সাপ্তাহিক", "সাপ্তাহিক"),
    MONTHLY("monthly", "মাসিক", "মাসিক"),
    ANYTIME("anytime", "যেকোনো সময়", "যেকোনো");

    companion object {
        val PINNABLE_WAQTS: List<NaykAamalWaqt> = listOf(FAJR, ZUHR, ASR, MAGHRIB, ISHA)

        fun fromKey(key: String?): NaykAamalWaqt? =
            entries.firstOrNull { it.key == key }

        fun fromReminderWaqtId(waqtId: String): NaykAamalWaqt? = when (waqtId) {
            "fajr" -> FAJR
            "zuhr", "juma" -> ZUHR
            "asr" -> ASR
            "maghrib" -> MAGHRIB
            "isha" -> ISHA
            else -> null
        }
    }
}

object NaykAamalWaqtMapper {
    fun defaultTagsFor(gender: UserGenderMode, item: NaykAamalItem): Set<NaykAamalWaqt> {
        when (item.frequency) {
            NaykAamalFrequency.WEEKLY -> return buildSet {
                add(NaykAamalWaqt.WEEKLY)
                if ((gender == UserGenderMode.MALE && item.number == 62) ||
                    (gender == UserGenderMode.FEMALE && item.number == 52)
                ) {
                    add(NaykAamalWaqt.MONDAY)
                }
            }
            NaykAamalFrequency.MONTHLY -> return setOf(NaykAamalWaqt.MONTHLY)
            NaykAamalFrequency.YEARLY, NaykAamalFrequency.LIFETIME -> return setOf(NaykAamalWaqt.ANYTIME)
            NaykAamalFrequency.DAILY -> Unit
        }
        val n = item.number
        return if (gender == UserGenderMode.FEMALE) {
            when (n) {
                2, 12 -> setOf(NaykAamalWaqt.ALL_WAQT)
                3 -> setOf(NaykAamalWaqt.ALL_WAQT, NaykAamalWaqt.ISHA)
                4, 14 -> setOf(NaykAamalWaqt.ISHA)
                30, 31 -> setOf(NaykAamalWaqt.FAJR)
                32 -> setOf(NaykAamalWaqt.ZUHR, NaykAamalWaqt.ASR, NaykAamalWaqt.MAGHRIB, NaykAamalWaqt.ISHA)
                else -> emptySet()
            }
        } else {
            when (n) {
                2, 3, 5, 13 -> setOf(NaykAamalWaqt.ALL_WAQT)
                4, 15, 19 -> setOf(NaykAamalWaqt.ISHA)
                21, 33, 34 -> setOf(NaykAamalWaqt.FAJR)
                32 -> setOf(NaykAamalWaqt.ZUHR)
                35 -> setOf(NaykAamalWaqt.ZUHR, NaykAamalWaqt.ASR, NaykAamalWaqt.MAGHRIB, NaykAamalWaqt.ISHA)
                else -> emptySet()
            }
        }
    }

    fun effectiveWaqtsFor(
        gender: UserGenderMode,
        item: NaykAamalItem,
        pinnedForItem: Set<NaykAamalWaqt>
    ): Set<NaykAamalWaqt> {
        val defaults = defaultTagsFor(gender, item)
        return (defaults + pinnedForItem).ifEmpty { setOf(NaykAamalWaqt.ANYTIME) }
    }

    fun matchesWaqt(
        gender: UserGenderMode,
        item: NaykAamalItem,
        pinnedForItem: Set<NaykAamalWaqt>,
        targetWaqt: NaykAamalWaqt
    ): Boolean {
        val effective = effectiveWaqtsFor(gender, item, pinnedForItem)
        return when (targetWaqt) {
            NaykAamalWaqt.ANYTIME -> true
            in NaykAamalWaqt.PINNABLE_WAQTS -> targetWaqt in effective || NaykAamalWaqt.ALL_WAQT in effective
            else -> targetWaqt in effective
        }
    }
}

enum class MissedReasonType(val key: String) {
    BUSY("busy"),
    SICK("sick"),
    TRAVEL("travel"),
    FORGOT("forgot"),
    EXCUSE("excuse"), // Discreetly shown ONLY in female mode
    OTHER("other");

    fun label(lang: AppLanguage): String = when (this) {
        BUSY -> when (lang) {
            AppLanguage.BANGLA -> "ব্যস্ততা / সময় হয়নি"
            AppLanguage.URDU -> "مصروفیت / وقت نہیں ملا"
            AppLanguage.ENGLISH -> "Busy / No time"
        }
        SICK -> when (lang) {
            AppLanguage.BANGLA -> "অসুস্থতা"
            AppLanguage.URDU -> "بیماری / طبیعت ناساز"
            AppLanguage.ENGLISH -> "Unwell / Sick"
        }
        TRAVEL -> when (lang) {
            AppLanguage.BANGLA -> "সফরে আছি (মুসাফির)"
            AppLanguage.URDU -> "سفر میں ہوں"
            AppLanguage.ENGLISH -> "Traveling"
        }
        FORGOT -> when (lang) {
            AppLanguage.BANGLA -> "মনে ছিল না / আলস্য"
            AppLanguage.URDU -> "بھول گیا / سستی"
            AppLanguage.ENGLISH -> "Forgot / Low energy"
        }
        EXCUSE -> when (lang) {
            AppLanguage.BANGLA -> "বিশেষ ওজর / শরঈ বিরতি"
            AppLanguage.URDU -> "خاص عذر / شرعی وقفہ"
            AppLanguage.ENGLISH -> "Excused pause"
        }
        OTHER -> when (lang) {
            AppLanguage.BANGLA -> "অন্য কারণ"
            AppLanguage.URDU -> "دوسری وجہ"
            AppLanguage.ENGLISH -> "Other reason"
        }
    }

    val preservesStreak: Boolean
        get() = this == SICK || this == TRAVEL || this == EXCUSE

    companion object {
        fun fromKey(key: String?): MissedReasonType =
            entries.firstOrNull { it.key == key } ?: OTHER
    }
}

data class MissedAmalCheckIn(
    val dateKey: String,
    val reason: MissedReasonType,
    val note: String = "",
    val createdAtMs: Long = System.currentTimeMillis()
) {
    companion object {
        fun parseList(rawJson: String): List<MissedAmalCheckIn> {
            if (rawJson.isBlank()) return emptyList()
            return runCatching {
                val arr = JSONArray(rawJson)
                buildList {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val dk = o.optString("dateKey")
                        if (dk.isBlank()) continue
                        add(
                            MissedAmalCheckIn(
                                dateKey = dk,
                                reason = MissedReasonType.fromKey(o.optString("reason")),
                                note = o.optString("note"),
                                createdAtMs = o.optLong("createdAtMs", 0L)
                            )
                        )
                    }
                }
            }.getOrDefault(emptyList())
        }

        fun serializeList(list: List<MissedAmalCheckIn>): String {
            val arr = JSONArray()
            list.takeLast(90).forEach { item ->
                arr.put(
                    JSONObject().apply {
                        put("dateKey", item.dateKey)
                        put("reason", item.reason.key)
                        put("note", item.note)
                        put("createdAtMs", item.createdAtMs)
                    }
                )
            }
            return arr.toString()
        }
    }
}

data class SistersPrivateLog(
    val pauseActive: Boolean = false,
    val pauseStartDate: String = "",
    val pausedDates: Set<String> = emptySet(),
    val ramadanQazaFastsTotal: Int = 0,
    val ramadanQazaFastsCompleted: Int = 0,
    val ghuslReminderPending: Boolean = false,
    val lastEndDate: String = "",
    val ghuslChecklistDone: Set<String> = emptySet()
) {
    val ramadanQazaRemaining: Int
        get() = (ramadanQazaFastsTotal - ramadanQazaFastsCompleted).coerceAtLeast(0)

    fun toJson(): String = JSONObject().apply {
        put("pauseActive", pauseActive)
        put("pauseStartDate", pauseStartDate)
        put("pausedDates", JSONArray(pausedDates.toList()))
        put("ramadanQazaFastsTotal", ramadanQazaFastsTotal.coerceAtLeast(0))
        put("ramadanQazaFastsCompleted", ramadanQazaFastsCompleted.coerceIn(0, ramadanQazaFastsTotal.coerceAtLeast(0)))
        put("ghuslReminderPending", ghuslReminderPending)
        put("lastEndDate", lastEndDate)
        put("ghuslChecklistDone", JSONArray(ghuslChecklistDone.toList()))
    }.toString()

    companion object {
        fun fromJson(raw: String): SistersPrivateLog {
            if (raw.isBlank()) return SistersPrivateLog()
            return runCatching {
                val o = JSONObject(raw)
                val arr = o.optJSONArray("pausedDates")
                val dates = mutableSetOf<String>()
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val d = arr.optString(i)
                        if (d.isNotBlank()) dates.add(d)
                    }
                }
                val ghuslArr = o.optJSONArray("ghuslChecklistDone")
                val ghuslDone = mutableSetOf<String>()
                if (ghuslArr != null) {
                    for (i in 0 until ghuslArr.length()) {
                        val id = ghuslArr.optString(i)
                        if (id.isNotBlank()) ghuslDone.add(id)
                    }
                }
                val total = o.optInt("ramadanQazaFastsTotal", 0).coerceAtLeast(0)
                val completed = o.optInt("ramadanQazaFastsCompleted", 0).coerceIn(0, total)
                SistersPrivateLog(
                    pauseActive = o.optBoolean("pauseActive", false),
                    pauseStartDate = o.optString("pauseStartDate"),
                    pausedDates = dates,
                    ramadanQazaFastsTotal = total,
                    ramadanQazaFastsCompleted = completed,
                    ghuslReminderPending = o.optBoolean("ghuslReminderPending", false),
                    lastEndDate = o.optString("lastEndDate"),
                    ghuslChecklistDone = ghuslDone
                )
            }.getOrDefault(SistersPrivateLog())
        }
    }
}

data class NaykAamalMonthlyStats(
    val monthKey: String,
    val daysRecorded: Int,
    val totalDone: Int,
    val totalMissed: Int,
    val topConsistentItems: List<Pair<NaykAamalItem, Int>>,
    val reasonBreakdown: Map<MissedReasonType, Int>
)
