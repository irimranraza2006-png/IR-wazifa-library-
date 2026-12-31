package com.example.data.repository

import android.content.Context
import com.example.data.local.AmalProgressEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CustomAmalEntity
import com.example.data.local.HadithLibraryDao
import com.example.data.local.NamazTrackingDao
import com.example.data.local.SettingsStore
import com.example.data.local.ShajrahDao
import com.example.data.local.TasbihDao
import com.example.data.model.AmalItem
import com.example.data.model.AmalProgress
import com.example.data.model.AmalSection
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.ArabicBlock
import com.example.data.model.CardDensity
import com.example.data.model.ChillaTrackerItem
import com.example.data.model.CounterPreset
import com.example.data.model.DailyResetMode
import com.example.data.model.LocalizedText
import com.example.data.model.PersonalDuaItem
import com.example.data.model.ProfileData
import com.example.data.model.QazaNamazCounts
import com.example.data.model.QuranReadingMode
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.ShajraCouplet
import com.example.data.model.ShajraDocument
import com.example.data.model.SurahAyah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

class ShajrahRepository(
    private val context: Context,
    private val dao: ShajrahDao,
    val settingsStore: SettingsStore,
    private val namazTrackingDao: NamazTrackingDao? = null,
    private val hadithLibraryDao: HadithLibraryDao? = null,
    private val tasbihDao: TasbihDao? = null
) {
    private val builtInProfilesFlow = MutableStateFlow<List<ProfileData>>(emptyList())
    private val _shajraFlow = MutableStateFlow<ShajraDocument?>(null)
    val shajraFlow: StateFlow<ShajraDocument?> = _shajraFlow.asStateFlow()

    val profilesFlow: Flow<List<ProfileData>> = combine(
        builtInProfilesFlow,
        dao.observeCustomAmals()
    ) { builtIn, customs ->
        mergeCustomAmals(builtIn, customs)
    }

    val progressMapFlow: Flow<Map<String, AmalProgress>> = dao.observeProgress().map { list ->
        list.associate { entity ->
            entity.amalId to AmalProgress(
                amalId = entity.amalId,
                completed = entity.completed,
                currentCount = entity.currentCount,
                targetCount = entity.targetCount
            )
        }
    }

    val bookmarkIdsFlow: Flow<Set<String>> = dao.observeBookmarks().map { list ->
        list.map { it.amalId }.toSet()
    }

    val customAmalsFlow: Flow<List<CustomAmalEntity>> = dao.observeCustomAmals()

    val settingsFlow: Flow<AppSettings> = settingsStore.settingsFlow

    suspend fun loadBuiltInProfiles() = withContext(Dispatchers.IO) {
        com.example.util.HijriDateHelper.ensureLoaded(context)
        if (builtInProfilesFlow.value.isNotEmpty()) return@withContext
        val fileNames = listOf(
            "fajr.json",
            "zuhr.json",
            "asr.json",
            "maghrib.json",
            "isha.json",
            "anytime.json",
            "juma.json"
        )
        val loaded = fileNames.map { name ->
            val raw = com.example.util.CompressedStreamHelper.openAssetText(context, "data/$name")
                ?: throw java.io.FileNotFoundException("Asset not found: data/$name(.xz|.gz)")
            parseProfile(JSONObject(raw))
        }.sortedBy { it.order }
        builtInProfilesFlow.value = loaded
        if (_shajraFlow.value == null) {
            _shajraFlow.value = runCatching {
                val raw = com.example.util.CompressedStreamHelper.openAssetText(context, "data/shajra_aaliya.json")
                    ?: return@runCatching null
                parseShajraDocument(JSONObject(raw))
            }.getOrNull()
        }
    }

    private fun parseShajraDocument(obj: JSONObject): ShajraDocument {
        val coupletsArr = obj.optJSONArray("couplets")
        val couplets = buildList {
            if (coupletsArr != null) {
                for (i in 0 until coupletsArr.length()) {
                    val c = coupletsArr.getJSONObject(i)
                    add(
                        ShajraCouplet(
                            number = c.optInt("number", i + 1),
                            ur = c.optString("ur", ""),
                            bn = c.optString("bn", ""),
                            en = c.optString("en", "")
                        )
                    )
                }
            }
        }
        val notesArr = obj.optJSONArray("notes")
        val notes = buildList {
            if (notesArr != null) {
                for (i in 0 until notesArr.length()) {
                    val text = notesArr.optString(i, "").trim()
                    if (text.isNotBlank()) add(text)
                }
            }
        }
        return ShajraDocument(
            id = obj.optString("id", "shajra_e_aaliya_qadiriya"),
            title = parseLocalized(obj.optJSONObject("title")),
            fullTitle = parseLocalized(obj.optJSONObject("fullTitle")),
            subtitle = parseLocalized(obj.optJSONObject("subtitle")),
            bismillah = obj.optString("bismillah", ""),
            couplets = couplets,
            notes = notes
        )
    }

    suspend fun checkAndApplyDailyAutoReset(fajrMinutes: Int = 300) {
        val settings = settingsStore.currentSettings()
        if (settings.dailyResetMode == DailyResetMode.MANUAL) return

        val currentNonIshaStamp = computeResetStamp(settings.dailyResetMode, fajrMinutes)
        if (settings.lastResetStamp.isEmpty()) {
            settingsStore.updateLastResetStamp(currentNonIshaStamp)
        } else if (settings.lastResetStamp != currentNonIshaStamp) {
            dao.clearNonIshaProgress()
            settingsStore.updateLastResetStamp(currentNonIshaStamp)
        }

        // Isha wazaif/amals remain active past midnight until Fajr begins, so always reset Isha at Fajr.
        val currentIshaStamp = computeResetStamp(DailyResetMode.FAJR, fajrMinutes)
        if (settings.lastIshaResetStamp.isEmpty()) {
            settingsStore.updateLastIshaResetStamp(currentIshaStamp)
        } else if (settings.lastIshaResetStamp != currentIshaStamp) {
            dao.clearIshaProgress()
            settingsStore.updateLastIshaResetStamp(currentIshaStamp)
        }
    }

    private fun computeResetStamp(mode: DailyResetMode, fajrMinutes: Int = 300): String {
        val cal = Calendar.getInstance()
        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        if (mode == DailyResetMode.FAJR && nowMinutes < fajrMinutes.coerceIn(180, 480)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}-${cal.get(Calendar.DAY_OF_MONTH)}-${mode.key}"
    }

    suspend fun toggleCompleted(
        amal: AmalItem,
        current: AmalProgress?,
        targetOverride: Int? = null
    ) {
        val target = targetOverride?.takeIf { it > 0 }
            ?: current?.targetCount?.takeIf { it > 0 }
            ?: amal.countTarget.coerceAtLeast(1)
        val currentlyDone = if (targetOverride != null && targetOverride > amal.countTarget) {
            (current?.completed == true) && ((current.currentCount) >= target)
        } else {
            current?.completed ?: false
        }
        val nowDone = !currentlyDone
        val newCount = if (nowDone) target else 0
        dao.upsertProgress(
            AmalProgressEntity(
                amalId = amal.id,
                completed = nowDone,
                currentCount = newCount,
                targetCount = target
            )
        )
    }

    suspend fun updateCounter(amalId: String, count: Int, target: Int, autoComplete: Boolean) {
        val safeCount = count.coerceAtLeast(0)
        val safeTarget = target.coerceAtLeast(1)
        val done = autoComplete && safeCount >= safeTarget
        dao.upsertProgress(
            AmalProgressEntity(
                amalId = amalId,
                completed = done,
                currentCount = safeCount,
                targetCount = safeTarget
            )
        )
    }

    suspend fun resetTodayProgress() {
        dao.clearAllProgress()
        val settings = settingsStore.currentSettings()
        val city = com.example.util.PrayerTimeCalculator.cityById(settings.prayerCityId)
        val lat = settings.gpsLatitude ?: city.latitude
        val lng = settings.gpsLongitude ?: city.longitude
        val fajrMin = com.example.util.PrayerTimeCalculator.calculate(lat, lng, Calendar.getInstance()).fajrMinutes
        settingsStore.updateLastResetStamp(computeResetStamp(settings.dailyResetMode, fajrMin))
        settingsStore.updateLastIshaResetStamp(computeResetStamp(DailyResetMode.FAJR, fajrMin))
    }

    suspend fun toggleBookmark(amalId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            dao.deleteBookmark(amalId)
        } else {
            dao.upsertBookmark(BookmarkEntity(amalId = amalId))
        }
    }

    suspend fun saveCustomAmal(
        existingId: String?,
        profileId: String,
        sectionId: String,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int
    ) {
        val id = existingId ?: "custom_${UUID.randomUUID().toString().take(8)}"
        dao.upsertCustomAmal(
            CustomAmalEntity(
                id = id,
                profileId = profileId,
                sectionId = sectionId,
                title = title.trim(),
                arabic = arabic.trim(),
                translation = translation.trim(),
                virtue = virtue.trim(),
                countTarget = countTarget.coerceAtLeast(1)
            )
        )
    }

    suspend fun saveCustomAmalToTargets(
        targets: List<Pair<String, String>>,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int
    ) {
        val safeTargetCount = countTarget.coerceAtLeast(1)
        val cleanTitle = title.trim()
        val cleanArabic = arabic.trim()
        val cleanTranslation = translation.trim()
        val cleanVirtue = virtue.trim()
        val baseTime = System.currentTimeMillis()
        targets.distinct().forEachIndexed { idx, (profileId, sectionId) ->
            val id = "custom_${UUID.randomUUID().toString().take(8)}"
            dao.upsertCustomAmal(
                CustomAmalEntity(
                    id = id,
                    profileId = profileId,
                    sectionId = sectionId,
                    title = cleanTitle,
                    arabic = cleanArabic,
                    translation = cleanTranslation,
                    virtue = cleanVirtue,
                    countTarget = safeTargetCount,
                    createdAt = baseTime + idx
                )
            )
        }
    }

    /**
     * Syncs a single Ruhani Ilaj item across one or multiple (profileId, sectionId) Waqt slots
     * in 1 click without creating duplicates. Checking adds it; unchecking removes it from that Waqt.
     */
    suspend fun syncRuhaniItemToTargets(
        item: RuhaniIlajItem,
        selectedTargets: List<Pair<String, String>>,
        countTarget: Int
    ): Int {
        val prefix = "ruhani_${item.id}_"
        val existing = dao.getAllCustomAmalsOnce().filter { it.id.startsWith(prefix) }
        val selectedIds = selectedTargets.distinct().map { (p, s) -> "${prefix}${p}__${s}" }.toSet()

        // Remove deselected targets cleanly
        existing.filter { it.id !in selectedIds }.forEach { old ->
            dao.deleteCustomAmal(old.id)
        }

        val safeCount = countTarget.coerceAtLeast(1)
        val cleanTitle = if (item.arabic.isNotBlank() && !item.title.contains(item.arabic)) {
            "${item.title} (${item.arabic})"
        } else {
            item.title
        }
        val cleanVirtue = buildString {
            append(item.body.trim())
            if (item.source.isNotBlank()) {
                append("\n\nসূত্র: ")
                append(item.source)
            }
        }
        val existingMap = existing.associateBy { it.id }
        val baseTime = System.currentTimeMillis()

        selectedTargets.distinct().forEachIndexed { idx, (profileId, sectionId) ->
            val id = "${prefix}${profileId}__${sectionId}"
            val preservedCreatedAt = existingMap[id]?.createdAt ?: (baseTime + idx)
            dao.upsertCustomAmal(
                CustomAmalEntity(
                    id = id,
                    profileId = profileId,
                    sectionId = sectionId,
                    title = cleanTitle,
                    arabic = item.arabic.trim(),
                    translation = "",
                    virtue = cleanVirtue,
                    countTarget = safeCount,
                    createdAt = preservedCreatedAt
                )
            )
        }
        return selectedTargets.distinct().size
    }

    /**
     * Batch-assigns multiple Ruhani Ilaj items in their exact serial order into all selected
     * (profileId, sectionId) Waqt slots in one click.
     */
    suspend fun assignRuhaniBatchToTargets(
        items: List<RuhaniIlajItem>,
        targets: List<Pair<String, String>>
    ): Int {
        val uniqueTargets = targets.distinct()
        if (items.isEmpty() || uniqueTargets.isEmpty()) return 0
        val pairs = buildList {
            items.forEach { item ->
                uniqueTargets.forEach { target ->
                    add(item to target)
                }
            }
        }
        return assignRuhaniBatchPairs(pairs)
    }

    /**
     * Inserts exact (item, (profileId, sectionId)) pairs in serial order while preserving
     * existing rows' createdAt and customized countTarget.
     */
    suspend fun assignRuhaniBatchPairs(
        pairs: List<Pair<RuhaniIlajItem, Pair<String, String>>>
    ): Int {
        val uniquePairs = pairs.distinctBy { (item, target) ->
            "ruhani_${item.id}_${target.first}__${target.second}"
        }
        if (uniquePairs.isEmpty()) return 0
        val existingMap = dao.getAllCustomAmalsOnce().associateBy { it.id }
        val baseTime = System.currentTimeMillis()
        var orderCounter = 0L
        var totalUpserts = 0

        uniquePairs.forEach { (item, target) ->
            val (profileId, sectionId) = target
            val id = "ruhani_${item.id}_${profileId}__${sectionId}"
            val existing = existingMap[id]
            val cleanTitle = if (item.arabic.isNotBlank() && !item.title.contains(item.arabic)) {
                "${item.title} (${item.arabic})"
            } else {
                item.title
            }
            val cleanVirtue = buildString {
                append(item.body.trim())
                if (item.source.isNotBlank()) {
                    append("\n\nসূত্র: ")
                    append(item.source)
                }
            }
            dao.upsertCustomAmal(
                CustomAmalEntity(
                    id = id,
                    profileId = profileId,
                    sectionId = sectionId,
                    title = cleanTitle,
                    arabic = item.arabic.trim(),
                    translation = "",
                    virtue = cleanVirtue,
                    countTarget = existing?.countTarget ?: item.countTarget.coerceAtLeast(1),
                    createdAt = existing?.createdAt ?: (baseTime + (orderCounter++))
                )
            )
            totalUpserts++
        }
        return totalUpserts
    }

    suspend fun deleteCustomAmal(id: String) {
        dao.deleteCustomAmal(id)
        dao.deleteBookmark(id)
    }

    suspend fun exportBackupJson(
        quranState: JSONObject? = null,
        naykAamalState: JSONObject? = null
    ): String = withContext(Dispatchers.IO) {
        val settings = settingsStore.currentSettings()
        val customs = dao.getAllCustomAmalsOnce()
        val progress = dao.getAllProgressOnce()
        val bookmarks = dao.getAllBookmarksOnce()

        val root = JSONObject().apply {
            put("version", 3)
            put("exportedAt", System.currentTimeMillis())
            put("settings", JSONObject().apply {
                put("themeMode", settings.themeMode.key)
                put("eyeComfortMode", settings.eyeComfortMode.key)
                put("language", settings.language.code)
                put("shajraLanguage", settings.shajraLanguage.code)
                put("quranLanguage", settings.quranLanguage.code)
                put("tafsirLanguage", settings.tafsirLanguage.code)
                put("wazifaLanguage", settings.wazifaLanguage.code)
                put("accentPalette", settings.accentPalette.key)
                put("homeWaqtCardStyle", settings.homeWaqtCardStyle.key)
                put("showHomeStreak", settings.showHomeStreak)
                put("showHomeSehriIftar", settings.showHomeSehriIftar)
                put("showHomeQuickTools", settings.showHomeQuickTools)
                put("dynamicWaqtAtmosphere", settings.dynamicWaqtAtmosphere)
                put("liquidGlassBlur", settings.liquidGlassBlur)
                put("backgroundAnimation", settings.backgroundAnimation)
                put("arabicFontSizeSp", settings.arabicFontSizeSp.toDouble())
                put("quranArabicFontSizeSp", settings.quranArabicFontSizeSp.toDouble())
                put("quranPinchZoomEnabled", settings.quranPinchZoomEnabled)
                put("bodyFontSizeSp", settings.bodyFontSizeSp.toDouble())
                put("arabicLineHeightMultiplier", settings.arabicLineHeightMultiplier.toDouble())
                put("cardDensity", settings.cardDensity.key)
                put("cardSizeScale", settings.cardSizeScale.toDouble())
                put("textBoxSizeScale", settings.textBoxSizeScale.toDouble())
                put("defaultShowTranslation", settings.defaultShowTranslation)
                put("defaultShowVirtue", settings.defaultShowVirtue)
                put("arabicFontKey", settings.arabicFontKey)
                put("banglaFontKey", settings.banglaFontKey)
                put("englishFontKey", settings.englishFontKey)
                put("urduFontKey", settings.urduFontKey)
                put("hapticEnabled", settings.hapticEnabled)
                put("keepScreenAwake", settings.keepScreenAwake)
                put("tapToTranslateQuran", settings.tapToTranslateQuran)
                put("quranReadingMode", settings.quranReadingMode.key)
                put("dailyResetMode", settings.dailyResetMode.key)
                put("fajrReminderEnabled", settings.fajrReminderEnabled)
                put("fajrReminderHour", settings.fajrReminderHour)
                put("fajrReminderMinute", settings.fajrReminderMinute)
                put("zuhrReminderEnabled", settings.zuhrReminderEnabled)
                put("zuhrReminderHour", settings.zuhrReminderHour)
                put("zuhrReminderMinute", settings.zuhrReminderMinute)
                put("asrReminderEnabled", settings.asrReminderEnabled)
                put("asrReminderHour", settings.asrReminderHour)
                put("asrReminderMinute", settings.asrReminderMinute)
                put("maghribReminderEnabled", settings.maghribReminderEnabled)
                put("maghribReminderHour", settings.maghribReminderHour)
                put("maghribReminderMinute", settings.maghribReminderMinute)
                put("ishaReminderEnabled", settings.ishaReminderEnabled)
                put("ishaReminderHour", settings.ishaReminderHour)
                put("ishaReminderMinute", settings.ishaReminderMinute)
                put("jumaReminderEnabled", settings.jumaReminderEnabled)
                put("jumaReminderHour", settings.jumaReminderHour)
                put("jumaReminderMinute", settings.jumaReminderMinute)
                put("freeTasbihCount", settings.freeTasbihCount)
                put("freeTasbihTarget", settings.freeTasbihTarget)
                put("freeTasbihDhikrIndex", settings.freeTasbihDhikrIndex)
                put("socialMediaHandle", settings.socialMediaHandle)
                put("hijriAmalReminderEnabled", settings.hijriAmalReminderEnabled)
                put("userDisplayName", settings.userDisplayName)
                put("userGenderMode", settings.userGenderMode.key)
                put("userPhoneNumber", settings.userPhoneNumber)
                put("userEmail", settings.userEmail)
                put("userBirthDate", settings.userBirthDate)
                put("userCity", settings.userCity)
                put("userProfession", settings.userProfession)
                put("userBio", settings.userBio)
                put("postPrayerZikrReminderEnabled", settings.postPrayerZikrReminderEnabled)
                put("tahajjudReminderEnabled", settings.tahajjudReminderEnabled)
                put("makruhAlertEnabled", settings.makruhAlertEnabled)
                put("nightSurahsReminderEnabled", settings.nightSurahsReminderEnabled)
                put("earlySleepReminderEnabled", settings.earlySleepReminderEnabled)
                put("naykAamalReminderEnabled", settings.naykAamalReminderEnabled)
                put("naykAamalReminderHour", settings.naykAamalReminderHour)
                put("naykAamalReminderMinute", settings.naykAamalReminderMinute)
                put("naykAamalUseIshaOffset", settings.naykAamalUseIshaOffset)
                put("missedReasonHistoryJson", settings.missedReasonHistoryJson)
                put("sistersPrivateLogJson", settings.sistersPrivateLogJson)
                put("appLockEnabled", settings.appLockEnabled)
                put("aiCloudEnabled", settings.aiCloudEnabled)
                put("aiIncludeProfileMemory", settings.aiIncludeProfileMemory)
                put("aiAllowHistoryContext", settings.aiAllowHistoryContext)
                put("namazSunnahTrackingEnabled", settings.namazSunnahTrackingEnabled)
                put("naflDailyGoalRakats", settings.naflDailyGoalRakats)
                put("namazReportDefaultView", settings.namazReportDefaultView)
                put("hadithTranslationLang", settings.hadithTranslationLang.takeIf { it in setOf("bn", "ur", "en") } ?: "bn")
                put("hadithArabicFontSizeSp", settings.hadithArabicFontSizeSp.toDouble())
                put("hadithTranslationFontSizeSp", settings.hadithTranslationFontSizeSp.toDouble())
                put("hadithShowBothTranslations", settings.hadithShowBothTranslations)
            })
            if (quranState != null) {
                put("quranState", quranState)
            }
            if (naykAamalState != null) {
                put("naykAamalState", naykAamalState)
            }
            namazTrackingDao?.let { nDao ->
                val namazRepo = NamazTrackingRepository(nDao, settingsStore)
                put("namazTracking", namazRepo.exportBackupJsonObject())
            }
            hadithLibraryDao?.let { hDao ->
                val hadithRepo = HadithLibraryRepository(hDao)
                put("hadithLibrary", hadithRepo.exportBackupJsonObject())
            }
            tasbihDao?.let { tDao ->
                val tasbihRepo = TasbihRepository(tDao)
                put("tasbihData", tasbihRepo.exportBackupJsonObject())
            }
            put("customAmals", JSONArray().apply {
                customs.forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id)
                        put("profileId", c.profileId)
                        put("sectionId", c.sectionId)
                        put("title", c.title)
                        put("arabic", c.arabic)
                        put("translation", c.translation)
                        put("virtue", c.virtue)
                        put("countTarget", c.countTarget)
                        put("createdAt", c.createdAt)
                    })
                }
            })
            put("progress", JSONArray().apply {
                progress.forEach { p ->
                    put(JSONObject().apply {
                        put("amalId", p.amalId)
                        put("completed", p.completed)
                        put("currentCount", p.currentCount)
                        put("targetCount", p.targetCount)
                    })
                }
            })
            put("bookmarks", JSONArray().apply {
                bookmarks.forEach { b -> put(b.amalId) }
            })
            put("ruhaniBookmarks", JSONArray().apply {
                settings.ruhaniBookmarks.forEach { put(it) }
            })
            put("ruhaniNotes", JSONObject().apply {
                settings.ruhaniNotes.forEach { (k, v) -> put(k, v) }
            })
            put("studyNotes", JSONObject().apply {
                settings.studyNotes.forEach { (k, v) -> put(k, v) }
            })
            put("ruhaniBookLastRead", JSONObject().apply {
                settings.ruhaniBookLastRead.forEach { (k, v) -> put(k, v) }
            })
            put("dailyAmalHistory", JSONObject().apply {
                settings.dailyAmalHistory.forEach { (k, v) -> put(k, v) }
            })
            put("jummahChecklistDone", JSONArray().apply {
                settings.jummahChecklistDone.forEach { put(it) }
            })
            put("qazaCounts", JSONObject().apply {
                put("fajr", settings.qazaCounts.fajr)
                put("zuhr", settings.qazaCounts.zuhr)
                put("asr", settings.qazaCounts.asr)
                put("maghrib", settings.qazaCounts.maghrib)
                put("isha", settings.qazaCounts.isha)
                put("witr", settings.qazaCounts.witr)
            })
            put("chillaItems", JSONArray().apply {
                settings.chillaItems.forEach { item ->
                    put(JSONObject().apply {
                        put("id", item.id)
                        put("title", item.title)
                        put("days", item.totalDays)
                        put("count", item.targetCountPerDay)
                        put("note", item.note)
                        put("dates", JSONArray().apply { item.completedDates.forEach { put(it) } })
                    })
                }
            })
            put("personalDuas", JSONArray().apply {
                settings.personalDuas.forEach { d ->
                    put(JSONObject().apply {
                        put("id", d.id)
                        put("title", d.title)
                        put("forWhom", d.forWhom)
                        put("note", d.note)
                        put("prayed", d.prayedToday)
                    })
                }
            })
        }
        root.toString(2)
    }

    suspend fun importBackupJson(
        rawJson: String,
        onRestoreQuranState: (suspend (JSONObject) -> Unit)? = null,
        onRestoreNaykAamalState: (suspend (JSONObject) -> Unit)? = null
    ): Result<AppSettings?> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(rawJson)
            var restoredSettings: AppSettings? = null
            if (root.has("settings")) {
                val s = root.getJSONObject("settings")
                val existingSettings = runCatching { settingsStore.settingsFlow.first() }.getOrDefault(AppSettings())
                val restoredLang = AppLanguage.fromCode(s.optString("language", "bn"))
                val restored = AppSettings(
                    themeMode = AppThemeMode.fromKey(s.optString("themeMode", "light")),
                    eyeComfortMode = com.example.data.model.EyeComfortMode.fromKey(s.optString("eyeComfortMode", "off")),
                    language = restoredLang,
                    shajraLanguage = AppLanguage.fromCode(s.optString("shajraLanguage", restoredLang.code)),
                    quranLanguage = AppLanguage.fromCode(s.optString("quranLanguage", restoredLang.code)),
                    tafsirLanguage = AppLanguage.fromCode(s.optString("tafsirLanguage", restoredLang.code)),
                    wazifaLanguage = AppLanguage.fromCode(s.optString("wazifaLanguage", restoredLang.code)),
                    accentPalette = com.example.data.model.AppAccentPalette.fromKey(s.optString("accentPalette", "sapphire")),
                    homeWaqtCardStyle = com.example.data.model.HomeWaqtCardStyle.fromKey(s.optString("homeWaqtCardStyle", "grid")),
                    showHomeStreak = s.optBoolean("showHomeStreak", true),
                    showHomeSehriIftar = s.optBoolean("showHomeSehriIftar", true),
                    showHomeQuickTools = s.optBoolean("showHomeQuickTools", true),
                    dynamicWaqtAtmosphere = s.optBoolean("dynamicWaqtAtmosphere", true),
                    liquidGlassBlur = s.optBoolean("liquidGlassBlur", true),
                    backgroundAnimation = s.optBoolean("backgroundAnimation", true),
                    arabicFontSizeSp = s.optDouble("arabicFontSizeSp", 26.0).toFloat(),
                    quranArabicFontSizeSp = s.optDouble("quranArabicFontSizeSp", 20.0).toFloat().coerceIn(16f, 34f),
                    quranPinchZoomEnabled = s.optBoolean("quranPinchZoomEnabled", false),
                    bodyFontSizeSp = s.optDouble("bodyFontSizeSp", 15.5).toFloat(),
                    arabicLineHeightMultiplier = s.optDouble("arabicLineHeightMultiplier", 1.75).toFloat(),
                    cardDensity = CardDensity.fromKey(s.optString("cardDensity", "standard")),
                    cardSizeScale = s.optDouble("cardSizeScale", 1.0).toFloat().coerceIn(0.80f, 1.30f),
                    textBoxSizeScale = s.optDouble("textBoxSizeScale", 1.0).toFloat().coerceIn(0.80f, 1.35f),
                    defaultShowTranslation = s.optBoolean("defaultShowTranslation", false),
                    defaultShowVirtue = s.optBoolean("defaultShowVirtue", false),
                    arabicFontKey = s.optString("arabicFontKey", "naskh_nastaleeq_indopak"),
                    banglaFontKey = s.optString("banglaFontKey", "hind_siliguri"),
                    englishFontKey = s.optString("englishFontKey", "plus_jakarta_sans"),
                    urduFontKey = s.optString("urduFontKey", "noto_nastaliq_urdu"),
                    hapticEnabled = s.optBoolean("hapticEnabled", true),
                    keepScreenAwake = s.optBoolean("keepScreenAwake", true),
                    tapToTranslateQuran = s.optBoolean("tapToTranslateQuran", false),
                    quranReadingMode = QuranReadingMode.fromKey(s.optString("quranReadingMode", "slide")),
                    dailyResetMode = DailyResetMode.fromKey(s.optString("dailyResetMode", "midnight")),
                    fajrReminderEnabled = s.optBoolean("fajrReminderEnabled", false),
                    fajrReminderHour = s.optInt("fajrReminderHour", 5).coerceIn(0, 23),
                    fajrReminderMinute = s.optInt("fajrReminderMinute", 30).coerceIn(0, 59),
                    zuhrReminderEnabled = s.optBoolean("zuhrReminderEnabled", false),
                    zuhrReminderHour = s.optInt("zuhrReminderHour", 13).coerceIn(0, 23),
                    zuhrReminderMinute = s.optInt("zuhrReminderMinute", 30).coerceIn(0, 59),
                    asrReminderEnabled = s.optBoolean("asrReminderEnabled", false),
                    asrReminderHour = s.optInt("asrReminderHour", 17).coerceIn(0, 23),
                    asrReminderMinute = s.optInt("asrReminderMinute", 0).coerceIn(0, 59),
                    maghribReminderEnabled = s.optBoolean("maghribReminderEnabled", false),
                    maghribReminderHour = s.optInt("maghribReminderHour", 18).coerceIn(0, 23),
                    maghribReminderMinute = s.optInt("maghribReminderMinute", 15).coerceIn(0, 59),
                    ishaReminderEnabled = s.optBoolean("ishaReminderEnabled", false),
                    ishaReminderHour = s.optInt("ishaReminderHour", 20).coerceIn(0, 23),
                    ishaReminderMinute = s.optInt("ishaReminderMinute", 30).coerceIn(0, 59),
                    jumaReminderEnabled = s.optBoolean("jumaReminderEnabled", false),
                    jumaReminderHour = s.optInt("jumaReminderHour", 10).coerceIn(0, 23),
                    jumaReminderMinute = s.optInt("jumaReminderMinute", 0).coerceIn(0, 59),
                    freeTasbihCount = s.optInt("freeTasbihCount", 0).coerceAtLeast(0),
                    freeTasbihTarget = s.optInt("freeTasbihTarget", 33).coerceAtLeast(0),
                    freeTasbihDhikrIndex = s.optInt("freeTasbihDhikrIndex", 0).coerceAtLeast(0),
                    socialMediaHandle = s.optString("socialMediaHandle", ""),
                    hijriAmalReminderEnabled = s.optBoolean("hijriAmalReminderEnabled", true),
                    userDisplayName = s.optString("userDisplayName", ""),
                    userGenderMode = com.example.data.model.UserGenderMode.fromKey(s.optString("userGenderMode", "male")),
                    userPhoneNumber = s.optString("userPhoneNumber", ""),
                    userEmail = s.optString("userEmail", ""),
                    userBirthDate = s.optString("userBirthDate", existingSettings.userBirthDate),
                    userCity = s.optString("userCity", existingSettings.userCity),
                    userProfession = s.optString("userProfession", existingSettings.userProfession),
                    userBio = s.optString("userBio", existingSettings.userBio),
                    postPrayerZikrReminderEnabled = s.optBoolean("postPrayerZikrReminderEnabled", true),
                    tahajjudReminderEnabled = s.optBoolean("tahajjudReminderEnabled", false),
                    makruhAlertEnabled = s.optBoolean("makruhAlertEnabled", false),
                    nightSurahsReminderEnabled = s.optBoolean("nightSurahsReminderEnabled", true),
                    earlySleepReminderEnabled = s.optBoolean("earlySleepReminderEnabled", false),
                    naykAamalReminderEnabled = s.optBoolean("naykAamalReminderEnabled", true),
                    naykAamalReminderHour = s.optInt("naykAamalReminderHour", 21).coerceIn(0, 23),
                    naykAamalReminderMinute = s.optInt("naykAamalReminderMinute", 0).coerceIn(0, 59),
                    naykAamalUseIshaOffset = s.optBoolean("naykAamalUseIshaOffset", true),
                    missedReasonHistoryJson = s.optString("missedReasonHistoryJson", "[]"),
                    sistersPrivateLogJson = s.optString("sistersPrivateLogJson", "{}"),
                    appLockEnabled = if (s.has("appLockEnabled")) {
                        s.optBoolean("appLockEnabled", existingSettings.appLockEnabled)
                    } else existingSettings.appLockEnabled,
                    aiCloudEnabled = if (s.has("aiCloudEnabled")) {
                        s.optBoolean("aiCloudEnabled", existingSettings.aiCloudEnabled)
                    } else existingSettings.aiCloudEnabled,
                    aiIncludeProfileMemory = if (s.has("aiIncludeProfileMemory")) {
                        s.optBoolean("aiIncludeProfileMemory", existingSettings.aiIncludeProfileMemory)
                    } else existingSettings.aiIncludeProfileMemory,
                    aiAllowHistoryContext = if (s.has("aiAllowHistoryContext")) {
                        s.optBoolean("aiAllowHistoryContext", existingSettings.aiAllowHistoryContext)
                    } else existingSettings.aiAllowHistoryContext,
                    namazSunnahTrackingEnabled = if (s.has("namazSunnahTrackingEnabled")) {
                        s.optBoolean("namazSunnahTrackingEnabled", existingSettings.namazSunnahTrackingEnabled)
                    } else existingSettings.namazSunnahTrackingEnabled,
                    naflDailyGoalRakats = if (s.has("naflDailyGoalRakats")) {
                        s.optInt("naflDailyGoalRakats", existingSettings.naflDailyGoalRakats).coerceIn(0, 40)
                    } else existingSettings.naflDailyGoalRakats,
                    namazReportDefaultView = if (s.has("namazReportDefaultView")) {
                        s.optString("namazReportDefaultView", existingSettings.namazReportDefaultView)
                            .takeIf { it in setOf("daily", "weekly", "monthly") } ?: "daily"
                    } else existingSettings.namazReportDefaultView,
                    hadithTranslationLang = if (s.has("hadithTranslationLang")) {
                        s.optString("hadithTranslationLang", "bn").takeIf { it in setOf("bn", "ur", "en") } ?: "bn"
                    } else existingSettings.hadithTranslationLang,
                    hadithArabicFontSizeSp = if (s.has("hadithArabicFontSizeSp")) {
                        s.optDouble("hadithArabicFontSizeSp", existingSettings.hadithArabicFontSizeSp.toDouble()).toFloat().coerceIn(18f, 40f)
                    } else existingSettings.hadithArabicFontSizeSp,
                    hadithTranslationFontSizeSp = if (s.has("hadithTranslationFontSizeSp")) {
                        s.optDouble("hadithTranslationFontSizeSp", existingSettings.hadithTranslationFontSizeSp.toDouble()).toFloat().coerceIn(12f, 24f)
                    } else existingSettings.hadithTranslationFontSizeSp,
                    hadithShowBothTranslations = if (s.has("hadithShowBothTranslations")) {
                        s.optBoolean("hadithShowBothTranslations", existingSettings.hadithShowBothTranslations)
                    } else existingSettings.hadithShowBothTranslations
                )
                settingsStore.applyRestoredSettings(restored)
                settingsStore.updateUserProfile(
                    displayName = restored.userDisplayName,
                    genderMode = restored.userGenderMode,
                    phoneNumber = restored.userPhoneNumber,
                    email = restored.userEmail,
                    birthDate = restored.userBirthDate,
                    city = restored.userCity,
                    profession = restored.userProfession,
                    bio = restored.userBio
                )
                settingsStore.updateNaykAamalReminder(
                    enabled = restored.naykAamalReminderEnabled,
                    hour = restored.naykAamalReminderHour,
                    minute = restored.naykAamalReminderMinute,
                    useIshaOffset = restored.naykAamalUseIshaOffset
                )
                settingsStore.restorePrivateHistoryAndLog(
                    missedJson = restored.missedReasonHistoryJson,
                    sistersJson = restored.sistersPrivateLogJson
                )
                restoredSettings = restored
            }
            if (root.has("quranState") && onRestoreQuranState != null) {
                root.optJSONObject("quranState")?.let { onRestoreQuranState(it) }
            }
            if (root.has("naykAamalState") && onRestoreNaykAamalState != null) {
                root.optJSONObject("naykAamalState")?.let { onRestoreNaykAamalState(it) }
            }
            if (root.has("namazTracking") && namazTrackingDao != null) {
                root.optJSONObject("namazTracking")?.let { obj ->
                    NamazTrackingRepository(namazTrackingDao, settingsStore).importBackupJsonObject(obj)
                }
            }
            if (root.has("hadithLibrary") && hadithLibraryDao != null) {
                root.optJSONObject("hadithLibrary")?.let { obj ->
                    HadithLibraryRepository(hadithLibraryDao).importBackupJsonObject(obj)
                }
            }
            if (root.has("tasbihData") && tasbihDao != null) {
                root.optJSONObject("tasbihData")?.let { obj ->
                    TasbihRepository(tasbihDao).importBackupJsonObject(obj)
                }
            }
            if (root.has("customAmals")) {
                dao.clearCustomAmals()
                val arr = root.getJSONArray("customAmals")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.upsertCustomAmal(
                        CustomAmalEntity(
                            id = o.getString("id"),
                            profileId = o.getString("profileId"),
                            sectionId = o.getString("sectionId"),
                            title = o.getString("title"),
                            arabic = o.optString("arabic", ""),
                            translation = o.optString("translation", ""),
                            virtue = o.optString("virtue", ""),
                            countTarget = o.optInt("countTarget", 1),
                            createdAt = o.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }
            if (root.has("progress")) {
                dao.clearAllProgress()
                val arr = root.getJSONArray("progress")
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    dao.upsertProgress(
                        AmalProgressEntity(
                            amalId = o.getString("amalId"),
                            completed = o.optBoolean("completed", false),
                            currentCount = o.optInt("currentCount", 0),
                            targetCount = o.optInt("targetCount", 1)
                        )
                    )
                }
            }
            if (root.has("bookmarks")) {
                dao.clearBookmarks()
                val arr = root.getJSONArray("bookmarks")
                for (i in 0 until arr.length()) {
                    dao.upsertBookmark(BookmarkEntity(amalId = arr.getString(i)))
                }
            }
            val rBookmarks = root.optJSONArray("ruhaniBookmarks")?.let { arr ->
                buildSet<String> {
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i, "")
                        if (s.isNotBlank()) add(s)
                    }
                }
            }
            val rNotes = root.optJSONObject("ruhaniNotes")?.let { obj ->
                buildMap<String, String> {
                    obj.keys().forEach { k ->
                        val v = obj.optString(k, "")
                        if (v.isNotBlank()) put(k, v)
                    }
                }
            }
            val sNotes = root.optJSONObject("studyNotes")?.let { obj ->
                buildMap<String, String> {
                    obj.keys().forEach { k ->
                        val v = obj.optString(k, "")
                        if (v.isNotBlank()) put(k, v)
                    }
                }
            }
            val rLastRead = root.optJSONObject("ruhaniBookLastRead")?.let { obj ->
                buildMap<String, String> {
                    obj.keys().forEach { k ->
                        val v = obj.optString(k, "")
                        if (v.isNotBlank()) put(k, v)
                    }
                }
            }
            val rHistory = root.optJSONObject("dailyAmalHistory")?.let { obj ->
                buildMap<String, Int> {
                    obj.keys().forEach { k -> put(k, obj.optInt(k, 0)) }
                }
            }
            val rJummah = root.optJSONArray("jummahChecklistDone")?.let { arr ->
                buildSet<String> {
                    for (i in 0 until arr.length()) {
                        val s = arr.optString(i, "")
                        if (s.isNotBlank()) add(s)
                    }
                }
            }
            val rQaza = root.optJSONObject("qazaCounts")?.let { q ->
                QazaNamazCounts(
                    fajr = q.optInt("fajr", 0).coerceAtLeast(0),
                    zuhr = q.optInt("zuhr", 0).coerceAtLeast(0),
                    asr = q.optInt("asr", 0).coerceAtLeast(0),
                    maghrib = q.optInt("maghrib", 0).coerceAtLeast(0),
                    isha = q.optInt("isha", 0).coerceAtLeast(0),
                    witr = q.optInt("witr", 0).coerceAtLeast(0)
                )
            }
            val rChillas = root.optJSONArray("chillaItems")?.let { arr ->
                buildList<ChillaTrackerItem> {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        val datesArr = o.optJSONArray("dates")
                        val dates = buildSet<String> {
                            if (datesArr != null) {
                                for (j in 0 until datesArr.length()) {
                                    val d = datesArr.optString(j, "")
                                    if (d.isNotBlank()) add(d)
                                }
                            }
                        }
                        add(
                            ChillaTrackerItem(
                                id = o.optString("id", "chilla_$i"),
                                title = o.optString("title", ""),
                                totalDays = o.optInt("days", 40),
                                completedDates = dates,
                                targetCountPerDay = o.optInt("count", 1),
                                note = o.optString("note", "")
                            )
                        )
                    }
                }
            }
            val rDuas = root.optJSONArray("personalDuas")?.let { arr ->
                buildList<PersonalDuaItem> {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        add(
                            PersonalDuaItem(
                                id = o.optString("id", "dua_$i"),
                                title = o.optString("title", ""),
                                forWhom = o.optString("forWhom", ""),
                                note = o.optString("note", ""),
                                prayedToday = o.optBoolean("prayed", false)
                            )
                        )
                    }
                }
            }

            settingsStore.applyRestoredExtendedState(
                ruhaniBookmarks = rBookmarks,
                ruhaniNotes = rNotes,
                studyNotes = sNotes,
                ruhaniBookLastRead = rLastRead,
                dailyAmalHistory = rHistory,
                jummahChecklistDone = rJummah,
                qazaCounts = rQaza,
                chillaItems = rChillas,
                personalDuas = rDuas
            )
            restoredSettings
        }
    }

    private fun mergeCustomAmals(
        builtIn: List<ProfileData>,
        customs: List<CustomAmalEntity>
    ): List<ProfileData> {
        if (customs.isEmpty()) return builtIn
        val byProfile = customs.groupBy { it.profileId }
        return builtIn.map { profile ->
            val profileCustoms = byProfile[profile.id].orEmpty()
            if (profileCustoms.isEmpty()) {
                profile
            } else {
                val updatedSections = profile.sections.map { section ->
                    val sectionCustoms = profileCustoms.filter { it.sectionId == section.id }
                    if (sectionCustoms.isEmpty()) {
                        section
                    } else {
                        val existingCount = section.amals.size
                        val mapped = sectionCustoms
                            .sortedBy { it.createdAt }
                            .mapIndexed { idx, c ->
                                AmalItem(
                                    id = c.id,
                                    profileId = c.profileId,
                                    sectionId = c.sectionId,
                                    serial = "${existingCount + idx + 1}",
                                    title = LocalizedText.uniform(c.title),
                                    countTarget = c.countTarget,
                                    countLabel = LocalizedText(
                                        bn = "${c.countTarget} বার",
                                        ur = "${c.countTarget} بار",
                                        en = "${c.countTarget} times"
                                    ),
                                    arabicBlocks = if (c.arabic.isNotBlank()) {
                                        listOf(
                                            ArabicBlock(
                                                arabic = c.arabic,
                                                translation = LocalizedText.uniform(c.translation)
                                            )
                                        )
                                    } else emptyList(),
                                    translation = LocalizedText.uniform(c.translation),
                                    virtue = LocalizedText.uniform(c.virtue),
                                    isInfoOnly = false,
                                    isCustom = true
                                )
                            }
                        section.copy(amals = section.amals + mapped)
                    }
                }
                profile.copy(sections = updatedSections)
            }
        }
    }

    private fun parseProfile(obj: JSONObject): ProfileData {
        val profileId = obj.getString("id")
        val sectionsArr = obj.getJSONArray("sections")
        val sections = buildList {
            for (i in 0 until sectionsArr.length()) {
                val sObj = sectionsArr.getJSONObject(i)
                val sectionId = sObj.getString("id")
                val amalsArr = sObj.getJSONArray("amals")
                val amals = buildList {
                    for (j in 0 until amalsArr.length()) {
                        add(parseAmal(amalsArr.getJSONObject(j), profileId, sectionId))
                    }
                }
                add(
                    AmalSection(
                        id = sectionId,
                        serial = sObj.optString("serial", "${i + 1}"),
                        title = parseLocalized(sObj.optJSONObject("title")),
                        note = parseLocalized(sObj.optJSONObject("note")),
                        amals = amals
                    )
                )
            }
        }
        return ProfileData(
            id = profileId,
            order = obj.optInt("order", 0),
            title = parseLocalized(obj.optJSONObject("title")),
            subtitle = parseLocalized(obj.optJSONObject("subtitle")),
            guidelines = parseLocalized(obj.optJSONObject("guidelines")),
            sections = sections
        )
    }

    private fun parseAmal(obj: JSONObject, profileId: String, sectionId: String): AmalItem {
        val presetsArr = obj.optJSONArray("counterPresets")
        val presets = buildList {
            if (presetsArr != null) {
                for (i in 0 until presetsArr.length()) {
                    val p = presetsArr.getJSONObject(i)
                    add(CounterPreset(parseLocalized(p.optJSONObject("label")), p.optInt("target", 1)))
                }
            }
        }
        val blocksArr = obj.optJSONArray("arabicBlocks")
        val blocks = buildList {
            if (blocksArr != null) {
                for (i in 0 until blocksArr.length()) {
                    val b = blocksArr.getJSONObject(i)
                    add(
                        ArabicBlock(
                            subTitle = if (b.has("subTitle")) parseLocalized(b.optJSONObject("subTitle")) else null,
                            bismillah = b.optString("bismillah", "").takeIf { it.isNotBlank() },
                            arabic = b.optString("arabic", ""),
                            translation = parseLocalized(b.optJSONObject("translation")),
                            isPoetry = b.optBoolean("isPoetry", false)
                        )
                    )
                }
            }
        }
        val ayahsArr = obj.optJSONArray("ayahs")
        val ayahs = buildList {
            if (ayahsArr != null) {
                for (i in 0 until ayahsArr.length()) {
                    val a = ayahsArr.getJSONObject(i)
                    add(
                        SurahAyah(
                            number = a.optInt("number", i + 1),
                            arabic = a.optString("arabic", ""),
                            translation = parseLocalized(a.optJSONObject("translation"))
                        )
                    )
                }
            }
        }
        return AmalItem(
            id = obj.getString("id"),
            profileId = profileId,
            sectionId = sectionId,
            serial = obj.optString("serial", ""),
            title = parseLocalized(obj.optJSONObject("title")),
            countTarget = obj.optInt("countTarget", 1),
            countLabel = parseLocalized(obj.optJSONObject("countLabel")),
            counterPresets = presets,
            bismillah = obj.optString("bismillah", "").takeIf { it.isNotBlank() },
            arabicBlocks = blocks,
            isLongSurah = obj.optBoolean("isLongSurah", false),
            ayahs = ayahs,
            translation = parseLocalized(obj.optJSONObject("translation")),
            virtue = parseLocalized(obj.optJSONObject("virtue")),
            isInfoOnly = obj.optBoolean("isInfoOnly", false),
            isCustom = false
        )
    }

    private fun parseLocalized(obj: JSONObject?): LocalizedText {
        if (obj == null) return LocalizedText.Empty
        return LocalizedText(
            bn = obj.optString("bn", ""),
            ur = obj.optString("ur", ""),
            en = obj.optString("en", "")
        )
    }
}
