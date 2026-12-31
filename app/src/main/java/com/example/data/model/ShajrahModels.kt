package com.example.data.model

enum class AppLanguage(val code: String, val nativeLabel: String, val isRtl: Boolean) {
    BANGLA("bn", "বাংলা", false),
    URDU("ur", "اردو", true),
    ENGLISH("en", "EN", false);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: BANGLA
    }
}

enum class AppThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class AppAccentPalette(val key: String) {
    SAPPHIRE("sapphire"),
    EMERALD("emerald"),
    TEAL("teal"),
    GOLD("gold"),
    ROSE("rose");

    companion object {
        fun fromKey(key: String?): AppAccentPalette =
            entries.firstOrNull { it.key == key } ?: SAPPHIRE
    }
}

enum class HomeWaqtCardStyle(val key: String) {
    GRID("grid"),
    COMPACT_LIST("compact_list"),
    MINIMAL("minimal");

    companion object {
        fun fromKey(key: String?): HomeWaqtCardStyle =
            entries.firstOrNull { it.key == key } ?: GRID
    }
}

enum class CardDensity(val key: String, val horizontalDp: Int, val verticalDp: Int, val spacingDp: Int) {
    COMPACT("compact", 12, 10, 8),
    STANDARD("standard", 16, 14, 12),
    COMFORTABLE("comfortable", 20, 18, 16);

    companion object {
        fun fromKey(key: String?): CardDensity =
            entries.firstOrNull { it.key == key } ?: STANDARD
    }
}

enum class DailyResetMode(val key: String) {
    MIDNIGHT("midnight"),
    FAJR("fajr"),
    MANUAL("manual");

    companion object {
        fun fromKey(key: String?): DailyResetMode =
            entries.firstOrNull { it.key == key } ?: MIDNIGHT
    }
}

enum class QuranReadingMode(val key: String) {
    PAGE_SLIDE("slide"),
    VERTICAL_SCROLL("scroll"),
    SURAH_CONTINUOUS("continuous");

    companion object {
        fun fromKey(key: String?): QuranReadingMode =
            entries.firstOrNull { it.key == key } ?: PAGE_SLIDE
    }
}

enum class FontSlot(val key: String) {
    BANGLA("bangla"),
    ARABIC("arabic"),
    ENGLISH("english"),
    URDU("urdu");

    fun defaultPresetKey(): String = when (this) {
        ARABIC -> "naskh_nastaleeq_indopak"
        BANGLA -> "hind_siliguri"
        ENGLISH -> "plus_jakarta_sans"
        URDU -> "noto_nastaliq_urdu"
    }

    companion object {
        fun fromKey(key: String?): FontSlot =
            entries.firstOrNull { it.key == key } ?: ARABIC
    }
}

enum class AzanSoundMode(val key: String) {
    FULL_AZAN("full_azan"),
    HAYYA_ALAL_FALAH("hayya_falah"),
    TONE_ONLY("tone_only"),
    SILENT("silent");

    companion object {
        fun fromKey(key: String?): AzanSoundMode =
            entries.firstOrNull { it.key == key } ?: TONE_ONLY
    }
}

data class LocalizedText(
    val bn: String,
    val ur: String,
    val en: String
) {
    fun get(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> bn
        AppLanguage.URDU -> ur
        AppLanguage.ENGLISH -> en
    }

    fun matchesQuery(query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return bn.contains(q, ignoreCase = true) ||
            ur.contains(q, ignoreCase = true) ||
            en.contains(q, ignoreCase = true)
    }

    companion object {
        val Empty = LocalizedText("", "", "")
        fun uniform(value: String) = LocalizedText(value, value, value)
    }
}

data class CounterPreset(
    val label: LocalizedText,
    val target: Int
)

data class ArabicBlock(
    val subTitle: LocalizedText? = null,
    val bismillah: String? = null,
    val arabic: String,
    val translation: LocalizedText = LocalizedText.Empty,
    val isPoetry: Boolean = false
)

data class SurahAyah(
    val number: Int,
    val arabic: String,
    val translation: LocalizedText
)

data class AmalItem(
    val id: String,
    val profileId: String,
    val sectionId: String,
    val serial: String,
    val title: LocalizedText,
    val countTarget: Int = 1,
    val countLabel: LocalizedText = LocalizedText.Empty,
    val counterPresets: List<CounterPreset> = emptyList(),
    val bismillah: String? = null,
    val arabicBlocks: List<ArabicBlock> = emptyList(),
    val isLongSurah: Boolean = false,
    val ayahs: List<SurahAyah> = emptyList(),
    val translation: LocalizedText = LocalizedText.Empty,
    val virtue: LocalizedText = LocalizedText.Empty,
    val isInfoOnly: Boolean = false,
    val isCustom: Boolean = false
) {
    val hasCounter: Boolean
        get() = countTarget > 1 || counterPresets.isNotEmpty()
}

data class AmalSection(
    val id: String,
    val serial: String,
    val title: LocalizedText,
    val note: LocalizedText = LocalizedText.Empty,
    val amals: List<AmalItem> = emptyList()
)

data class ProfileData(
    val id: String,
    val order: Int,
    val title: LocalizedText,
    val subtitle: LocalizedText,
    val guidelines: LocalizedText,
    val sections: List<AmalSection>
) {
    val allAmals: List<AmalItem>
        get() = sections.flatMap { it.amals }

    val trackableAmals: List<AmalItem>
        get() = allAmals.filter { !it.isInfoOnly || it.countTarget > 0 }
}

data class AmalProgress(
    val amalId: String,
    val completed: Boolean = false,
    val currentCount: Int = 0,
    val targetCount: Int = 1
)

enum class EyeComfortMode(val key: String) {
    OFF("off"),
    WARM_SEPIA("sepia"),
    OLED_GLASS("oled");

    companion object {
        fun fromKey(key: String?): EyeComfortMode =
            entries.firstOrNull { it.key == key } ?: OFF
    }
}

data class AppSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val eyeComfortMode: EyeComfortMode = EyeComfortMode.OFF,
    val accentPalette: AppAccentPalette = AppAccentPalette.SAPPHIRE,
    val homeWaqtCardStyle: HomeWaqtCardStyle = HomeWaqtCardStyle.GRID,
    val showHomeStreak: Boolean = true,
    val showHomeSehriIftar: Boolean = true,
    val showHomeQuickTools: Boolean = true,
    val dynamicWaqtAtmosphere: Boolean = true,
    val pinnedAmalIds: Set<String> = emptySet(),
    val hiddenAmalIds: Set<String> = emptySet(),
    val language: AppLanguage = AppLanguage.BANGLA,
    val shajraLanguage: AppLanguage = AppLanguage.BANGLA,
    val quranLanguage: AppLanguage = AppLanguage.BANGLA,
    val tafsirLanguage: AppLanguage = AppLanguage.BANGLA,
    val wazifaLanguage: AppLanguage = AppLanguage.BANGLA,
    val libraryLanguage: AppLanguage = AppLanguage.BANGLA,
    val autoTranslateBooksToAppLang: Boolean = true,
    val liquidGlassBlur: Boolean = true,
    val backgroundAnimation: Boolean = true,
    val arabicFontSizeSp: Float = 26f,
    val quranArabicFontSizeSp: Float = 20f,
    val quranPinchZoomEnabled: Boolean = false,
    val bodyFontSizeSp: Float = 15.5f,
    val arabicLineHeightMultiplier: Float = 1.75f,
    val cardDensity: CardDensity = CardDensity.STANDARD,
    val cardSizeScale: Float = 1.0f,
    val textBoxSizeScale: Float = 1.0f,
    val defaultShowTranslation: Boolean = false,
    val defaultShowVirtue: Boolean = false,
    val arabicFontKey: String = "naskh_nastaleeq_indopak",
    val banglaFontKey: String = "hind_siliguri",
    val englishFontKey: String = "plus_jakarta_sans",
    val urduFontKey: String = "noto_nastaliq_urdu",
    val customArabicFontPath: String = "",
    val customArabicFontName: String = "",
    val customBanglaFontPath: String = "",
    val customBanglaFontName: String = "",
    val customEnglishFontPath: String = "",
    val customEnglishFontName: String = "",
    val customUrduFontPath: String = "",
    val customUrduFontName: String = "",
    val uploadedFonts: List<UploadedFont> = emptyList(),
    val activeCustomFontId: String = "",
    val dismissedUpdateVersionCode: Int = 0,
    val hapticEnabled: Boolean = true,
    val keepScreenAwake: Boolean = true,
    val tapToTranslateQuran: Boolean = false,
    val quranReadingMode: QuranReadingMode = QuranReadingMode.PAGE_SLIDE,
    val dailyResetMode: DailyResetMode = DailyResetMode.MIDNIGHT,
    val lastResetStamp: String = "",
    val lastIshaResetStamp: String = "",
    val fajrReminderEnabled: Boolean = false,
    val fajrReminderHour: Int = 5,
    val fajrReminderMinute: Int = 30,
    val zuhrReminderEnabled: Boolean = false,
    val zuhrReminderHour: Int = 13,
    val zuhrReminderMinute: Int = 30,
    val asrReminderEnabled: Boolean = false,
    val asrReminderHour: Int = 17,
    val asrReminderMinute: Int = 0,
    val maghribReminderEnabled: Boolean = false,
    val maghribReminderHour: Int = 18,
    val maghribReminderMinute: Int = 15,
    val ishaReminderEnabled: Boolean = false,
    val ishaReminderHour: Int = 20,
    val ishaReminderMinute: Int = 30,
    val jumaReminderEnabled: Boolean = false,
    val jumaReminderHour: Int = 10,
    val jumaReminderMinute: Int = 0,
    val freeTasbihCount: Int = 0,
    val freeTasbihTarget: Int = 33,
    val freeTasbihDhikrIndex: Int = 0,
    val prayerCityId: String = "dhaka",
    val gpsLatitude: Double? = null,
    val gpsLongitude: Double? = null,
    val gpsLocationLabel: String = "",
    val dailyAmalHistory: Map<String, Int> = emptyMap(),
    val ruhaniBookmarks: Set<String> = emptySet(),
    val ruhaniNotes: Map<String, String> = emptyMap(),
    val studyNotes: Map<String, String> = emptyMap(),
    val ruhaniBookLastRead: Map<String, String> = emptyMap(),
    val onboardingCompleted: Boolean = false,
    val elderFriendlyMode: Boolean = false,
    val volumeButtonTasbih: Boolean = false,
    val safarModeEnabled: Boolean = false,
    val chillaItems: List<ChillaTrackerItem> = emptyList(),
    val personalDuas: List<PersonalDuaItem> = emptyList(),
    val qazaCounts: QazaNamazCounts = QazaNamazCounts(),
    val khatamGoalDays: Int = 30,
    val selectedQariId: String = "ar.alafasy",
    val quizBestScore: Int = 0,
    val quizTotalAnswered: Int = 0,
    val quizTotalCorrect: Int = 0,
    val quizCompletedDate: String = "",
    val quizCompletedScore: Int = 0,
    val quizCompletedTotal: Int = 0,
    val termsConsentAccepted: Boolean = false,
    val jummahChecklistDone: Set<String> = emptySet(),
    val hijriDayOffset: Int = 0,
    val hijriNewDayAtMaghrib: Boolean = true,
    val autoBangladeshMoonSync: Boolean = true,
    val amalSwipeAutoReset: Boolean = true,
    val amalCompletionAlertEnabled: Boolean = true,
    val socialMediaHandle: String = "",
    val hijriAmalReminderEnabled: Boolean = true,
    val lastShownHijriPopupStamp: String = "",
    val lastCloudSyncAtMs: Long = 0L,
    val userDisplayName: String = "",
    val userAvatarPath: String = "",
    val userGenderMode: UserGenderMode = UserGenderMode.MALE,
    val userPhoneNumber: String = "",
    val userEmail: String = "",
    val userBirthDate: String = "",
    val userCity: String = "",
    val userProfession: String = "",
    val userBio: String = "",
    val postPrayerZikrReminderEnabled: Boolean = true,
    val tahajjudReminderEnabled: Boolean = false,
    val makruhAlertEnabled: Boolean = false,
    val nightSurahsReminderEnabled: Boolean = true,
    val earlySleepReminderEnabled: Boolean = false,
    val naykAamalReminderEnabled: Boolean = true,
    val naykAamalReminderHour: Int = 21,
    val naykAamalReminderMinute: Int = 0,
    val naykAamalUseIshaOffset: Boolean = true,
    val lastCheckInPromptDate: String = "",
    val missedReasonHistoryJson: String = "[]",
    val sistersPrivateLogJson: String = "{}",
    val lastOnboardingVersion: Int = 0,
    val lastCoachTourVersion: Int = 0,
    val lastSeenWhatsNewVersionCode: Int = 0,
    val appLockEnabled: Boolean = false,
    val aiCloudEnabled: Boolean = true,
    val aiIncludeProfileMemory: Boolean = true,
    val aiAllowHistoryContext: Boolean = true,
    val aiStrictSourceLock: Boolean = false,
    val lastContentUpdateCheckMs: Long = 0L,
    val namazSunnahTrackingEnabled: Boolean = true,
    val naflDailyGoalRakats: Int = 4,
    val namazReportDefaultView: String = "daily",
    val hadithTranslationLang: String = "bn",
    val hadithArabicFontSizeSp: Float = 24f,
    val hadithTranslationFontSizeSp: Float = 15f,
    val hadithShowBothTranslations: Boolean = false,
    val azanSoundMode: AzanSoundMode = AzanSoundMode.TONE_ONLY,
    val waqtEndWarningEnabled: Boolean = true,
    val preSunriseAlertEnabled: Boolean = true,
    val ishraqAlertEnabled: Boolean = true,
    val ramadanFastsDone: Set<Int> = emptySet(),
    val ramadanTaraweehCount: Int = 0,
    val ramadanQuranJuzDone: Set<Int> = emptySet(),
    val dismissedAdminNoticeId: String = "",
    val autoNightThemeEnabled: Boolean = false
) {
    companion object {
        const val CURRENT_ONBOARDING_VERSION = 26
        const val CURRENT_COACH_TOUR_VERSION = 26
    }

    val sistersPrivateLog: SistersPrivateLog
        get() = SistersPrivateLog.fromJson(sistersPrivateLogJson)

    val missedCheckIns: List<MissedAmalCheckIn>
        get() = MissedAmalCheckIn.parseList(missedReasonHistoryJson)

    val excusedDatesForStreak: Set<String>
        get() = buildSet {
            addAll(sistersPrivateLog.pausedDates)
            missedCheckIns.filter { it.reason.preservesStreak }.forEach { add(it.dateKey) }
            if (safarModeEnabled) add(AmalStreakCalculator.todayDateKey())
        }
    fun uploadedFontsFor(slot: FontSlot): List<UploadedFont> =
        uploadedFonts.filter { it.slot == slot }

    fun customFontPath(slot: FontSlot): String = when (slot) {
        FontSlot.ARABIC -> customArabicFontPath
        FontSlot.BANGLA -> customBanglaFontPath
        FontSlot.ENGLISH -> customEnglishFontPath
        FontSlot.URDU -> customUrduFontPath
    }

    fun customFontName(slot: FontSlot): String = when (slot) {
        FontSlot.ARABIC -> customArabicFontName
        FontSlot.BANGLA -> customBanglaFontName
        FontSlot.ENGLISH -> customEnglishFontName
        FontSlot.URDU -> customUrduFontName
    }

    fun selectedFontKey(slot: FontSlot): String = when (slot) {
        FontSlot.ARABIC -> arabicFontKey
        FontSlot.BANGLA -> banglaFontKey
        FontSlot.ENGLISH -> englishFontKey
        FontSlot.URDU -> urduFontKey
    }
}

data class AmalStreakSummary(
    val currentStreak: Int,
    val bestStreak: Int,
    val activeDaysCount: Int,
    val totalCompletedLogged: Int
)

object AmalStreakCalculator {
    fun compute(
        history: Map<String, Int>,
        todayKey: String,
        excusedDates: Set<String> = emptySet()
    ): AmalStreakSummary {
        val activeDates = history.filterValues { it > 0 }.keys.sorted()
        if (activeDates.isEmpty()) {
            return AmalStreakSummary(0, 0, 0, 0)
        }
        val activeSet = activeDates.toSet()
        val cal = java.util.Calendar.getInstance()
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)

        // Compute current streak ending today (or yesterday if not logged today); excused days bridge cleanly
        var currentStreak = 0
        val startOffset = if (todayKey in activeSet || todayKey in excusedDates) 0 else -1
        cal.add(java.util.Calendar.DAY_OF_YEAR, startOffset)
        var safety = 0
        while (safety < 400) {
            val k = fmt.format(cal.time)
            when {
                k in activeSet -> currentStreak++
                k in excusedDates -> Unit // keep streak alive without adding artificial completion
                else -> break
            }
            cal.add(java.util.Calendar.DAY_OF_YEAR, -1)
            safety++
        }

        // Compute best historical streak (bridging excused days)
        val combinedDates = (activeSet + excusedDates).sorted()
        var bestStreak = 0
        var run = 0
        var prevMillis: Long? = null
        for (dateStr in combinedDates) {
            val parsed = runCatching { fmt.parse(dateStr)?.time }.getOrNull() ?: continue
            if (prevMillis != null) {
                val diffDays = ((parsed - prevMillis) / 86_400_000L).toInt()
                if (diffDays != 1) run = 0
            }
            if (dateStr in activeSet) {
                run++
                if (run > bestStreak) bestStreak = run
            }
            prevMillis = parsed
        }

        return AmalStreakSummary(
            currentStreak = currentStreak,
            bestStreak = maxOf(bestStreak, currentStreak),
            activeDaysCount = activeSet.size,
            totalCompletedLogged = history.values.sum()
        )
    }

    fun todayDateKey(): String =
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
}

data class ChillaTrackerItem(
    val id: String,
    val title: String,
    val totalDays: Int = 40,
    val completedDates: Set<String> = emptySet(),
    val targetCountPerDay: Int = 1,
    val note: String = "",
    val dayNotes: Map<Int, String> = emptyMap()
) {
    val completedDaysCount: Int get() = completedDates.size
    val remainingDays: Int get() = (totalDays - completedDaysCount).coerceAtLeast(0)
    val isFinished: Boolean get() = completedDaysCount >= totalDays
}

data class PersonalDuaItem(
    val id: String,
    val title: String,
    val forWhom: String = "",
    val note: String = "",
    val prayedToday: Boolean = false
)

data class QazaNamazCounts(
    val fajr: Int = 0,
    val zuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0,
    val witr: Int = 0
) {
    val total: Int get() = fajr + zuhr + asr + maghrib + isha + witr
}

