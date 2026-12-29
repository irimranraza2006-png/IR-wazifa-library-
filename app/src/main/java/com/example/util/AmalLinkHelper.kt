package com.example.util

import com.example.data.model.AmalItem
import com.example.data.model.AppLanguage
import com.example.data.model.ProfileData
import com.example.data.model.UserGenderMode

data class DuplicateAmalMatch(
    val incomingTitle: String,
    val existingAmalId: String,
    val existingTitle: String,
    val existingProfileId: String,
    val existingProfileTitle: String,
    val sameTargetWaqt: Boolean
)

object AmalLinkHelper {

    /**
     * Maps a completed Daily Waqt amal (and its count, when tapped in a counter) to matching
     * Nayk Aamal daily checklist item number(s) for the selected gender deck.
     * Only triggers on reliable, faithful matches so nothing is falsely ticked.
     */
    fun matchedNaykAamalNumbers(
        gender: UserGenderMode,
        amal: AmalItem,
        completedCount: Int
    ): List<Int> {
        val id = amal.id.lowercase()
        val titleNorm = normalizeText(amal.title.bn + " " + amal.title.en)
        val arabicNorm = normalizeArabic(amal.arabicBlocks.joinToString(" ") { it.arabic })
        val effectiveCount = maxOf(completedCount, amal.countTarget)

        val result = linkedSetOf<Int>()

        val isFemale = gender == UserGenderMode.FEMALE
        val numAyatKursiTasbihIkhlas = if (isFemale) 3 else 5
        val numSurahMulk = if (isFemale) 4 else 4
        val numQuranTilawat = if (isFemale) 5 else 6
        val numShajraWazifa = if (isFemale) 6 else 7
        val numDurood313 = if (isFemale) 7 else 8
        val numIstighfar70 = if (isFemale) 26 else 28
        val numTahajjud = if (isFemale) 30 else 33
        val numIshraqAwwabin = if (isFemale) 31 else 34

        // Ayatul Kursi / Tasbih Fatimi / Surah Ikhlas
        if (
            id.endsWith("_pp4") || id.endsWith("_pp6") ||
            id == "isha_bed_1" || id == "isha_bed_2" || id == "isha_bed_3" ||
            id == "fajr_s3_2" ||
            titleNorm.contains("আয়াতুল কুরসি") || titleNorm.contains("ayatul kursi") ||
            titleNorm.contains("তাসবিহে ফাতিমা") || titleNorm.contains("tasbih fatima") ||
            titleNorm.contains("সুরা ইখলাস") || titleNorm.contains("surah ikhlas")
        ) {
            result.add(numAyatKursiTasbihIkhlas)
        }

        // Nightly Surah Mulk
        if (
            id == "isha_surah_mulk" || id == "maghrib_s3_1" ||
            titleNorm.contains("মুলক") || titleNorm.contains("mulk") ||
            arabicNorm.contains("تباركالذيبييدهالملك") || arabicNorm.contains("تباركالذيبيدهالملك")
        ) {
            result.add(numSurahMulk)
            result.add(numQuranTilawat)
        }

        // Daily Quran recitation / major Surahs
        if (
            id == "fajr_s3_5" || id == "any_s4_1" ||
            id == "isha_surah_yaseen" || id == "isha_surah_waqiah" || id == "isha_surah_dukhan" ||
            id == "fajr_m10_3" || id == "fajr_m10_4" || id == "asr_e10_4" ||
            id == "isha_bed_4" || id == "isha_bed_5" ||
            titleNorm.contains("কুরআন তিলাওয়াত") || titleNorm.contains("কুরআন মাজিদ তিলাওয়াত") ||
            titleNorm.contains("খতমে কুরআন") || titleNorm.contains("surah yaseen") ||
            titleNorm.contains("সুরা ইয়াসিন") || titleNorm.contains("সুরা ওয়াকিয়া") ||
            titleNorm.contains("সুরা দুখান") || titleNorm.contains("সুরা কাহাফ")
        ) {
            result.add(numQuranTilawat)
        }

        // Shajra-e-Aaliya / Panj Ganj Qadiriya / Fatiha Silsila
        if (
            id.endsWith("_pp3") || id == "fajr_s2_5" || id == "juma_s3_1" ||
            titleNorm.contains("শাজারা") || titleNorm.contains("শাজরা") ||
            titleNorm.contains("পাঞ্জ গঞ্জ") || titleNorm.contains("ফাতিহায়ে সিলসিলা") ||
            titleNorm.contains("shajra") || titleNorm.contains("panj ganj")
        ) {
            result.add(numShajraWazifa)
        }

        // Durood 313+ (only when user actually reaches 313+)
        val isDurood = id == "any_s1_4" || id == "juma_s2_1" || id == "zuhr_s2_2" ||
            titleNorm.contains("দরুদ") || titleNorm.contains("durood") || titleNorm.contains("salawat")
        if (isDurood && completedCount >= 313) {
            result.add(numDurood313)
        }

        // Istighfar 70+ (any_s1_1 has target 70, or any Istighfar with count >= 70)
        val isIstighfar = id == "any_s1_1" ||
            titleNorm.contains("ইস্তিগফার") || titleNorm.contains("ইস্তেগফার") ||
            titleNorm.contains("istighfar") || arabicNorm.contains("استغفرالله")
        if (isIstighfar && (id == "any_s1_1" || effectiveCount >= 70 || completedCount >= 70)) {
            if (id == "any_s1_1" || completedCount >= 70) {
                result.add(numIstighfar70)
            }
        }

        // Tahajjud (located exclusively in Fajr)
        if (
            id == "fajr_s1_2" ||
            titleNorm.contains("তাহাজ্জুদ") || titleNorm.contains("tahajjud")
        ) {
            result.add(numTahajjud)
        }

        // Ishraq / Awwabin / Chasht
        if (
            id == "fajr_s4_1" ||
            titleNorm.contains("ইশরাক") || titleNorm.contains("আওয়াবিন") ||
            titleNorm.contains("চাশত") || titleNorm.contains("ishraq") ||
            titleNorm.contains("awwabin") || titleNorm.contains("chasht")
        ) {
            result.add(numIshraqAwwabin)
        }

        return result.toList()
    }

    /**
     * Checks if an incoming amal already exists in the selected target profile(s) OR anywhere
     * in the user's daily/waqt profiles so duplicates are blocked with a clear alert.
     */
    fun findDuplicateAmal(
        profiles: List<ProfileData>,
        incomingTitle: String,
        incomingArabic: String,
        targetProfileIds: Set<String>,
        lang: AppLanguage,
        ignoreAmalId: String? = null,
        ignoreIdPrefix: String? = null
    ): DuplicateAmalMatch? {
        val normTitle = normalizeText(incomingTitle)
        val normArabic = normalizeArabic(incomingArabic)
        val incomingKeys = extractCanonicalKeys(normTitle, normArabic)

        if (normTitle.length < 3 && normArabic.length < 6 && incomingKeys.isEmpty()) {
            return null
        }

        // Check target profile(s) first so message prioritizes the exact Waqt being added to.
        val orderedProfiles = profiles.sortedByDescending { it.id in targetProfileIds }

        for (profile in orderedProfiles) {
            val isSameWaqt = profile.id in targetProfileIds
            for (existing in profile.allAmals) {
                if (existing.isInfoOnly) continue
                if (ignoreAmalId != null && existing.id == ignoreAmalId) continue
                if (ignoreIdPrefix != null && existing.id.startsWith(ignoreIdPrefix)) continue

                val existingTitleRaw = existing.title.get(lang).ifBlank { existing.title.bn }
                val exNormTitle = normalizeText(
                    existing.title.bn + " " + existing.title.en + " " + existing.title.ur
                )
                val exNormTitleSingle = normalizeText(existing.title.bn)
                val exNormArabic = normalizeArabic(existing.arabicBlocks.joinToString(" ") { it.arabic })
                val exKeys = extractCanonicalKeys(exNormTitle, exNormArabic)

                val matched = when {
                    // Canonical core amal match (e.g., Istighfar, Ayatul Kursi, Tasbih Fatimi, Surah Mulk)
                    incomingKeys.isNotEmpty() && incomingKeys.intersect(exKeys).isNotEmpty() -> true
                    // Exact title match (Bangla/English normalized)
                    normTitle.length >= 4 && (
                        normTitle == exNormTitleSingle ||
                            normTitle == normalizeText(existing.title.en) ||
                            (exNormTitleSingle.length >= 6 &&
                                (exNormTitleSingle == normTitle ||
                                    (normTitle.length >= 8 && exNormTitleSingle.contains(normTitle))))
                        ) -> true
                    // Strong Arabic script match (skip ultra-short generic phrases like bare Bismillah)
                    normArabic.length >= 12 &&
                        !isGenericShortArabic(normArabic) &&
                        exNormArabic.length >= 12 &&
                        (exNormArabic == normArabic ||
                            exNormArabic.contains(normArabic) ||
                            normArabic.contains(exNormArabic)) -> true
                    else -> false
                }

                if (matched) {
                    return DuplicateAmalMatch(
                        incomingTitle = incomingTitle.trim().ifBlank { existingTitleRaw },
                        existingAmalId = existing.id,
                        existingTitle = existingTitleRaw.ifBlank { incomingTitle.trim() },
                        existingProfileId = profile.id,
                        existingProfileTitle = profile.title.get(lang).ifBlank { profile.title.bn },
                        sameTargetWaqt = isSameWaqt
                    )
                }
            }
        }
        return null
    }

    private fun isGenericShortArabic(normAr: String): Boolean {
        return normAr == "بسماللهالرحمنالرحيم" || normAr == "بسمالله" || normAr == "امين"
    }

    private fun extractCanonicalKeys(normTitle: String, normArabic: String): Set<String> {
        val keys = mutableSetOf<String>()

        // Distinguish Sayyidul Istighfar vs general Istighfar
        val isSayyidulIstighfar =
            normTitle.contains("সাইয়্যিদুল ইস্তিগফার") ||
                normTitle.contains("সাইয়্যিদুল ইস্তেগফার") ||
                normTitle.contains("sayyidul istighfar") ||
                normArabic.contains("اللهمانت ربيلاالهالاانت") ||
                normArabic.contains("اللهمانتربيلاالهالاانت")
        if (isSayyidulIstighfar) {
            keys.add("sayyidul_istighfar")
        } else if (
            normTitle == "ইস্তিগফার" ||
            normTitle == "ইস্তেগফার" ||
            normTitle == "istighfar" ||
            normTitle.startsWith("ইস্তিগফার ") ||
            normTitle.startsWith("ইস্তেগফার ") ||
            normArabic == "استغفرالله" ||
            normArabic == "استغفراللهالعظيم" ||
            normArabic == "استغفراللهربيمنكلذنبواتوباليه" ||
            (normArabic.startsWith("استغفرالله") && normArabic.length <= 28)
        ) {
            keys.add("istighfar")
        }

        if (
            normTitle.contains("আয়াতুল কুরসি") ||
            normTitle.contains("ayatul kursi") ||
            normTitle.contains("ayat al kursi") ||
            normArabic.contains("اللهلاالهالاهوالحيالقيوم")
        ) {
            keys.add("ayatul_kursi")
        }

        if (
            normTitle.contains("তাসবিহে ফাতিমা") ||
            normTitle.contains("tasbih fatima") ||
            normTitle.contains("tasbih e fatima")
        ) {
            keys.add("tasbih_fatimi")
        }

        if (
            normTitle.contains("সুরা মুলক") ||
            normTitle.contains("সুরা আল মুলক") ||
            normTitle.contains("surah mulk") ||
            normArabic.contains("تباركالذيبيدهالملك")
        ) {
            keys.add("surah_mulk")
        }

        if (
            normTitle.contains("সুরা ইয়াসিন") ||
            normTitle.contains("surah yaseen") ||
            normTitle.contains("surah yasin")
        ) {
            keys.add("surah_yaseen")
        }

        if (
            normTitle.contains("সুরা ওয়াকিয়া") ||
            normTitle.contains("surah waqiah") ||
            normTitle.contains("surah waqia")
        ) {
            keys.add("surah_waqiah")
        }

        if (
            normTitle.contains("সুরা দুখান") ||
            normTitle.contains("surah dukhan")
        ) {
            keys.add("surah_dukhan")
        }

        if (
            normTitle.contains("তিন কুল") ||
            normTitle.contains("three qul") ||
            normTitle.contains("3 qul")
        ) {
            keys.add("three_quls")
        }

        if (
            normTitle.contains("পাঞ্জ গঞ্জ") ||
            normTitle.contains("panj ganj")
        ) {
            keys.add("panj_ganj")
        }

        if (
            normTitle.contains("দরুদে রজভিয়া") ||
            normTitle.contains("দরুদে রজবীয়") ||
            normTitle.contains("durood razvia")
        ) {
            keys.add("durood_razvia")
        }

        if (
            normTitle.contains("তাহাজ্জুদ") ||
            normTitle.contains("tahajjud")
        ) {
            keys.add("tahajjud")
        }

        if (
            normTitle.contains("ইশরাক") ||
            normTitle.contains("ishraq")
        ) {
            keys.add("ishraq")
        }

        return keys
    }

    fun normalizeText(raw: String): String {
        if (raw.isBlank()) return ""
        return raw.lowercase()
            .replace("য়", "য়")
            .replace("ড়", "ড়")
            .replace("ঢ়", "ঢ়")
            .replace("ী", "ি")
            .replace("ূ", "ু")
            .replace("ইস্তেগফার", "ইস্তিগফার")
            .replace("ফাতেমা", "ফাতিমা")
            .replace("দরূদ", "দরুদ")
            .replace("সূরা", "সুরা")
            .replace("ক্বুল", "কুল")
            .replace("জিকির", "যিকির")
            .replace("কোরআন", "কুরআন")
            .replace("ওয়া", "ওয়া")
            .replace("য়", "য়")
            .replace("য়ে", "য়ে")
            .replace(Regex("[^\\p{L}\\p{M}\\p{N}\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun normalizeArabic(raw: String): String {
        if (raw.isBlank()) return ""
        return raw
            .replace(Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640]"), "")
            .replace(Regex("[أإآٱ]"), "ا")
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace('ؤ', 'و')
            .replace('ئ', 'ي')
            .replace(Regex("[^\\u0600-\\u06FF0-9]"), "")
            .trim()
    }
}
