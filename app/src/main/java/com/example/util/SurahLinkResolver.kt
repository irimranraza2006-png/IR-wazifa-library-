package com.example.util

import com.example.data.model.AppLanguage

data class SurahQuickLink(
    val surahNumber: Int,
    val labelBn: String,
    val labelUr: String,
    val labelEn: String,
    val startAyah: Int? = null
) {
    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> labelBn
        AppLanguage.URDU -> labelUr
        AppLanguage.ENGLISH -> labelEn
    }
}

object SurahLinkResolver {

    private val MULK = SurahQuickLink(67, "সূরা মুলক", "سورہ ملک", "Al-Mulk")
    private val YASEEN = SurahQuickLink(36, "সূরা ইয়াসীন", "سورہ یٰس", "Ya-Sin")
    private val WAQIAH = SurahQuickLink(56, "সূরা ওয়াকিয়া", "سورہ واقعہ", "Al-Waqiah")
    private val DUKHAN = SurahQuickLink(44, "সূরা দুখান", "سورہ دخان", "Ad-Dukhan")
    private val FATIHA = SurahQuickLink(1, "সূরা ফাতিহা", "سورہ فاتحہ", "Al-Fatihah")
    private val BAQARAH_START = SurahQuickLink(2, "সূরা বাকারা", "سورہ بقرہ", "Al-Baqarah", startAyah = 1)
    private val ARAF_54 = SurahQuickLink(7, "আ'রাফ ৫৪", "اعراف ۵۴", "Al-A'raf 54", startAyah = 54)
    private val KAHF_END = SurahQuickLink(18, "কাহফ ১০৭–১১০", "کہف ۱۰۷–۱۱۰", "Al-Kahf 107–110", startAyah = 107)
    private val RUM_17 = SurahQuickLink(30, "রূম ১৭–১৯", "روم ۱۷–۱۹", "Ar-Rum 17–19", startAyah = 17)
    private val HASHR_END = SurahQuickLink(59, "হাশর ২২–২৪", "حشر ۲۲–۲۴", "Al-Hashr 22–24", startAyah = 22)
    private val KAFIRUN = SurahQuickLink(109, "সূরা কাফিরূন", "سورہ کافرون", "Al-Kafirun")
    private val IKHLAS = SurahQuickLink(112, "সূরা ইখলাস", "سورہ اخلاص", "Al-Ikhlas")
    private val FALAQ = SurahQuickLink(113, "সূরা ফালাক", "سورہ فلق", "Al-Falaq")
    private val NAS = SurahQuickLink(114, "সূরা নাস", "سورہ ناس", "An-Nas")

    private val THREE_QULS = listOf(IKHLAS, FALAQ, NAS)
    private val NIGHT_FOUR_SURAHS = listOf(MULK, YASEEN, WAQIAH, DUKHAN)

    private val mapById: Map<String, List<SurahQuickLink>> = mapOf(
        // Maghrib
        "maghrib_s3_1" to NIGHT_FOUR_SURAHS,
        "maghrib_s2_pp1" to listOf(ARAF_54),
        // Isha
        "isha_s1_pp1" to listOf(ARAF_54),
        "isha_surah_mulk" to listOf(MULK),
        "isha_surah_yaseen" to listOf(YASEEN),
        "isha_surah_waqiah" to listOf(WAQIAH),
        "isha_surah_dukhan" to listOf(DUKHAN),
        "isha_bed_3" to listOf(FATIHA, IKHLAS),
        "isha_bed_4" to listOf(BAQARAH_START),
        "isha_bed_5" to listOf(KAHF_END),
        "isha_bed_6" to THREE_QULS,
        "isha_bed_7" to listOf(KAFIRUN),
        // Fajr
        "fajr_s2_pp1" to listOf(ARAF_54),
        "fajr_s3_2" to listOf(IKHLAS),
        "fajr_m10_1" to THREE_QULS,
        "fajr_m10_3" to listOf(RUM_17),
        "fajr_m10_4" to listOf(HASHR_END),
        // Zuhr
        "zuhr_s1_pp1" to listOf(ARAF_54),
        // Asr
        "asr_s1_pp1" to listOf(ARAF_54),
        "asr_e10_1" to THREE_QULS,
        "asr_e10_3" to listOf(RUM_17),
        "asr_e10_4" to listOf(HASHR_END)
    )

    fun linksFor(amalId: String): List<SurahQuickLink> = mapById[amalId].orEmpty()

    fun shortSurahName(surahNumber: Int, lang: AppLanguage): String = when (surahNumber) {
        1 -> when (lang) { AppLanguage.BANGLA -> "সূরা ফাতিহা"; AppLanguage.URDU -> "سورہ فاتحہ"; AppLanguage.ENGLISH -> "Al-Fatihah" }
        2 -> when (lang) { AppLanguage.BANGLA -> "সূরা বাকারা"; AppLanguage.URDU -> "سورہ بقرہ"; AppLanguage.ENGLISH -> "Al-Baqarah" }
        7 -> when (lang) { AppLanguage.BANGLA -> "সূরা আ'রাফ"; AppLanguage.URDU -> "سورہ اعراف"; AppLanguage.ENGLISH -> "Al-A'raf" }
        18 -> when (lang) { AppLanguage.BANGLA -> "সূরা কাহফ"; AppLanguage.URDU -> "سورہ کہف"; AppLanguage.ENGLISH -> "Al-Kahf" }
        30 -> when (lang) { AppLanguage.BANGLA -> "সূরা রূম"; AppLanguage.URDU -> "سورہ روم"; AppLanguage.ENGLISH -> "Ar-Rum" }
        36 -> when (lang) { AppLanguage.BANGLA -> "সূরা ইয়াসীন"; AppLanguage.URDU -> "سورہ یٰس"; AppLanguage.ENGLISH -> "Ya-Sin" }
        44 -> when (lang) { AppLanguage.BANGLA -> "সূরা দুখান"; AppLanguage.URDU -> "سورہ دخان"; AppLanguage.ENGLISH -> "Ad-Dukhan" }
        56 -> when (lang) { AppLanguage.BANGLA -> "সূরা ওয়াকিয়া"; AppLanguage.URDU -> "سورہ واقعہ"; AppLanguage.ENGLISH -> "Al-Waqiah" }
        59 -> when (lang) { AppLanguage.BANGLA -> "সূরা হাশর"; AppLanguage.URDU -> "سورہ حشر"; AppLanguage.ENGLISH -> "Al-Hashr" }
        67 -> when (lang) { AppLanguage.BANGLA -> "সূরা মুলক"; AppLanguage.URDU -> "سورہ ملک"; AppLanguage.ENGLISH -> "Al-Mulk" }
        109 -> when (lang) { AppLanguage.BANGLA -> "সূরা কাফিরূন"; AppLanguage.URDU -> "سورہ کافرون"; AppLanguage.ENGLISH -> "Al-Kafirun" }
        112 -> when (lang) { AppLanguage.BANGLA -> "সূরা ইখলাস"; AppLanguage.URDU -> "سورہ اخلاص"; AppLanguage.ENGLISH -> "Al-Ikhlas" }
        113 -> when (lang) { AppLanguage.BANGLA -> "সূরা ফালাক"; AppLanguage.URDU -> "سورہ فلق"; AppLanguage.ENGLISH -> "Al-Falaq" }
        114 -> when (lang) { AppLanguage.BANGLA -> "সূরা নাস"; AppLanguage.URDU -> "سورہ ناس"; AppLanguage.ENGLISH -> "An-Nas" }
        else -> when (lang) { AppLanguage.BANGLA -> "সূরা $surahNumber"; AppLanguage.URDU -> "سورہ $surahNumber"; AppLanguage.ENGLISH -> "Surah $surahNumber" }
    }
}
