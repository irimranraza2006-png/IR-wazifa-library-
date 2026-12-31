package com.example.ui.screens

import com.example.ui.theme.contrastOnAccent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AppLanguage
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.UserGenderMode
import com.example.i18n.formatDigits
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.rememberBookCoverBitmap

internal enum class LibrarySector(val key: String) {
    WOMEN("women"),
    NAMAZ_MASALA("namaz_masala"),
    ROZA_ITIKAF("roza_itikaf"),
    ZAKAT_SADAQAH("zakat_sadaqah"),
    HAJJ_QURBANI("hajj_qurbani"),
    NIKAH_FAMILY("nikah_family"),
    WAZAIF_DUA("wazaif_dua"),
    REMEDIES("remedies"),
    MONTHLY_12("monthly_12"),
    MAGAZINES("magazines"),
    BAHAR_E_SHARIAT("bahar_e_shariat"),
    HADITH_NOTES("hadith_notes");

    companion object {
        fun fromKey(key: String?): LibrarySector? =
            entries.firstOrNull { it.key == key }
    }
}

private val WOMEN_KEYWORDS = listOf(
    "khawateen", "aurat", "mahila", "islami_bheno", "jannati_auratein",
    "gharelo_jhagron", "naam_rakhnay", "খাওয়াতীন", "খাওয়াতীন", "মহিলা", "নারী", "পর্দা", "সন্তান"
)

private val NAMAZ_MASALA_IDS = setOf(
    "namaz_ahkam", "namaz_fajar", "namaz_tawajo", "namaz_witr_sawal",
    "angothay_chomnay", "miswak_fazilat", "gharelu_masjid",
    "ramadan_wuzu_ke_aham_masail_hissa_1"
)

private val ROZA_ITIKAF_IDS = setOf(
    "nafil_roza",
    "ramadan_rozay_kay_zarori_masail",
    "ramadan_fatawa_e_ahlesunnat_ahkam_e_roza_o_itikaf_qist_9",
    "ramadan_itikaf_ki_10_madani_baharain",
    "ramadan_yume_tatil_atikaf",
    "ramadan_khawateen_ke_itikaf_ke_masail",
    "ramadan_ramzan_ke_fatawa"
)

private val ZAKAT_SADAQAH_IDS = setOf(
    "ramadan_faizan_e_zakat",
    "ramadan_sadqa_e_fitr_or_zakat_pamphlet",
    "ramadan_zakat",
    "ramadan_ushar_kay_ahkam",
    "ramadan_fitray_kay_zarori_masail",
    "tangdasti_nemat"
)

private val HAJJ_QURBANI_IDS = setOf(
    "hajj_ka_sawab",
    "zilhajj_aasan_hajj",
    "zilhajj_hajj_o_umrah_aik_nazar_main",
    "zilhajj_ahram_aur_khushboo_dar_sabun",
    "zilhajj_qurbani_kay_fatawa",
    "zilhajj_qurbani_kiyon_kartay_hain",
    "zilhajj_safar_e_hajj_ki_ihtiyatain",
    "zilhajj_gosht_ke_wo_hissay_jin_ka_khana_mana_hai",
    "zilhajj_zinda_janwaron_ki_tol_kar_khareed_o_farokht",
    "zilhajj_makkah_mukarrama_ki_masajid"
)

private val NIKAH_FAMILY_IDS = setOf(
    "ramadan_sunnat_e_nikah",
    "gharelo_jhagron",
    "naam_rakhnay",
    "jannati_auratein"
)

private val REMEDIES_IDS = setOf(
    "rog_chikitsa", "osustho_abid", "chalish_rohani_ilaj", "gharelu_ilaj",
    "rohani_tibbi_ilaj", "methi_50", "tandrust_formula", "hafiza_mazboot",
    "bimari_fazail", "mareez_tabib", "mendak_bicho"
)

internal fun isWomenCollection(col: RuhaniCollectionMeta): Boolean {
    val text = (col.id + " " + col.title + " " + col.subtitle).lowercase()
    return WOMEN_KEYWORDS.any { it in text }
}

internal fun isBookAllowedForGender(
    col: RuhaniCollectionMeta,
    genderMode: UserGenderMode
): Boolean = when (genderMode) {
    UserGenderMode.FEMALE -> true
    UserGenderMode.MALE -> !isWomenCollection(col)
}

private val LANG_SUFFIX_RE = Regex("_(bn|ur|en)(_vol(\\d+))?$", RegexOption.IGNORE_CASE)

internal fun canonicalBookGroupKey(id: String): String {
    val trimmed = id.trim().lowercase()
    val m = LANG_SUFFIX_RE.find(trimmed) ?: return trimmed
    val vol = m.groupValues.getOrNull(3).orEmpty()
    return if (vol.isNotEmpty()) trimmed.substring(0, m.range.first) + "_vol$vol"
    else trimmed.substring(0, m.range.first)
}

internal fun effectiveBookLanguageCode(col: RuhaniCollectionMeta): String {
    val explicit = col.language.trim().lowercase()
    if (explicit in setOf("bn", "ur", "en")) return explicit
    val id = col.id.lowercase()
    return when {
        id.contains("_ur_") || id.endsWith("_ur") -> "ur"
        id.contains("_en_") || id.endsWith("_en") -> "en"
        else -> "bn"
    }
}

private val EDITION_LANG_ORDER = mapOf("bn" to 0, "ur" to 1, "en" to 2)

/**
 * Returns all offline sibling editions belonging to the same book group as [bookId],
 * ordered bn -> ur -> en.
 */
internal fun siblingEditionsForBook(
    collections: List<RuhaniCollectionMeta>,
    bookId: String
): List<RuhaniCollectionMeta> {
    val groupKey = canonicalBookGroupKey(bookId)
    return collections
        .filter { canonicalBookGroupKey(it.id) == groupKey }
        .sortedBy { EDITION_LANG_ORDER[effectiveBookLanguageCode(it)] ?: 99 }
}

/**
 * Resolves [bookId] to the offline sibling edition matching [lang] if one exists,
 * otherwise returns [bookId] unchanged.
 */
internal fun resolveCollectionIdForLanguage(
    collections: List<RuhaniCollectionMeta>,
    bookId: String,
    lang: AppLanguage
): String {
    val siblings = siblingEditionsForBook(collections, bookId)
    if (siblings.isEmpty()) return bookId
    val targetCode = lang.code
    return siblings.firstOrNull { effectiveBookLanguageCode(it) == targetCode }?.id ?: bookId
}

/**
 * Prevents duplicate cards for multi-language sibling books:
 * - If a static edition matching [lang] exists for a book group, show ONLY that edition.
 * - Otherwise show the primary fallback edition so no book is hidden in Urdu or English.
 */
internal fun filterCollectionsForLanguage(
    collections: List<RuhaniCollectionMeta>,
    lang: AppLanguage
): List<RuhaniCollectionMeta> {
    val targetCode = when (lang) {
        AppLanguage.BANGLA -> "bn"
        AppLanguage.URDU -> "ur"
        AppLanguage.ENGLISH -> "en"
    }
    val langsByGroup = collections.groupBy(
        keySelector = { canonicalBookGroupKey(it.id) },
        valueTransform = { effectiveBookLanguageCode(it) }
    ).mapValues { it.value.toSet() }

    return collections.filter { col ->
        val groupLangs = langsByGroup[canonicalBookGroupKey(col.id)].orEmpty()
        val colLang = effectiveBookLanguageCode(col)
        when {
            targetCode in groupLangs -> colLang == targetCode
            "bn" in groupLangs -> colLang == "bn"
            "ur" in groupLangs -> colLang == "ur"
            else -> true
        }
    }
}

internal fun isCollectionVisibleForLanguage(
    col: RuhaniCollectionMeta,
    lang: AppLanguage
): Boolean {
    val id = col.id.lowercase()
    val hasUrTag = id.contains("_ur_") || id.endsWith("_ur")
    val hasBnTag = id.contains("_bn_") || id.endsWith("_bn")
    val hasEnTag = id.contains("_en_") || id.endsWith("_en")
    return when (lang) {
        AppLanguage.URDU -> !hasBnTag && !hasEnTag
        AppLanguage.BANGLA -> !hasUrTag && !hasEnTag
        AppLanguage.ENGLISH -> !hasUrTag && !hasBnTag
    }
}

internal fun orderedLibrarySectors(genderMode: UserGenderMode): List<LibrarySector> =
    if (genderMode == UserGenderMode.FEMALE) {
        listOf(
            LibrarySector.WOMEN,
            LibrarySector.BAHAR_E_SHARIAT,
            LibrarySector.NAMAZ_MASALA,
            LibrarySector.ROZA_ITIKAF,
            LibrarySector.ZAKAT_SADAQAH,
            LibrarySector.HAJJ_QURBANI,
            LibrarySector.NIKAH_FAMILY,
            LibrarySector.WAZAIF_DUA,
            LibrarySector.REMEDIES,
            LibrarySector.MONTHLY_12,
            LibrarySector.HADITH_NOTES
        )
    } else {
        listOf(
            LibrarySector.BAHAR_E_SHARIAT,
            LibrarySector.NAMAZ_MASALA,
            LibrarySector.ROZA_ITIKAF,
            LibrarySector.ZAKAT_SADAQAH,
            LibrarySector.HAJJ_QURBANI,
            LibrarySector.NIKAH_FAMILY,
            LibrarySector.WAZAIF_DUA,
            LibrarySector.REMEDIES,
            LibrarySector.MONTHLY_12,
            LibrarySector.HADITH_NOTES
        )
    }

internal fun isBaharEShariatCollection(col: RuhaniCollectionMeta): Boolean =
    col.id.startsWith("bahar_e_shariat_")

internal fun isHadithNotesCollection(col: RuhaniCollectionMeta): Boolean =
    col.id.startsWith("hadith_note_")

internal fun isMagazineCollection(col: RuhaniCollectionMeta): Boolean {
    if (col.category.equals("magazine", ignoreCase = true)) return true
    val id = col.id.lowercase()
    val title = col.title.lowercase()
    return "mahnama" in id || "mahanama" in id || "মাহনামা" in title
}

internal fun booksForSector(
    sector: LibrarySector,
    collections: List<RuhaniCollectionMeta>
): List<RuhaniCollectionMeta> = when (sector) {
    LibrarySector.WOMEN -> collections.filter { isWomenCollection(it) }
    LibrarySector.NAMAZ_MASALA -> collections.filter { canonicalBookGroupKey(it.id) in NAMAZ_MASALA_IDS }
    LibrarySector.ROZA_ITIKAF -> collections.filter { canonicalBookGroupKey(it.id) in ROZA_ITIKAF_IDS }
    LibrarySector.ZAKAT_SADAQAH -> collections.filter { canonicalBookGroupKey(it.id) in ZAKAT_SADAQAH_IDS }
    LibrarySector.HAJJ_QURBANI -> collections.filter { canonicalBookGroupKey(it.id) in HAJJ_QURBANI_IDS }
    LibrarySector.NIKAH_FAMILY -> collections.filter { canonicalBookGroupKey(it.id) in NIKAH_FAMILY_IDS }
    LibrarySector.REMEDIES -> collections.filter { canonicalBookGroupKey(it.id) in REMEDIES_IDS }
    LibrarySector.WAZAIF_DUA -> {
        val core = coreNonMonthlyBooks(collections)
        core.filter {
            val baseId = canonicalBookGroupKey(it.id)
            baseId !in NAMAZ_MASALA_IDS &&
                baseId !in ROZA_ITIKAF_IDS &&
                baseId !in ZAKAT_SADAQAH_IDS &&
                baseId !in HAJJ_QURBANI_IDS &&
                baseId !in NIKAH_FAMILY_IDS &&
                baseId !in REMEDIES_IDS &&
                !isWomenCollection(it) &&
                !isBaharEShariatCollection(it) &&
                !isHadithNotesCollection(it)
        }
    }
    LibrarySector.MONTHLY_12 -> collections.filter { col ->
        ALL_MONTHLY_PREFIXES.any { col.id.startsWith(it) }
    }
    LibrarySector.MAGAZINES -> collections.filter { isMagazineCollection(it) }
    LibrarySector.BAHAR_E_SHARIAT -> collections.filter { isBaharEShariatCollection(it) }
    LibrarySector.HADITH_NOTES -> collections.filter { isHadithNotesCollection(it) }
}

internal fun sectorTitleFor(sector: LibrarySector, lang: AppLanguage): String = when (sector) {
    LibrarySector.WOMEN -> when (lang) {
        AppLanguage.BANGLA -> "মহিলাদের কিতাব"
        AppLanguage.URDU -> "خواتین کی کتب"
        AppLanguage.ENGLISH -> "Women's Books"
    }
    LibrarySector.NAMAZ_MASALA -> when (lang) {
        AppLanguage.BANGLA -> "নামাযের মাসআলা"
        AppLanguage.URDU -> "مسائلِ نماز"
        AppLanguage.ENGLISH -> "Namaz Masala"
    }
    LibrarySector.ROZA_ITIKAF -> when (lang) {
        AppLanguage.BANGLA -> "রোযা ও ইতিকাফ"
        AppLanguage.URDU -> "روزہ و اعتکاف"
        AppLanguage.ENGLISH -> "Roza & Itikaf"
    }
    LibrarySector.ZAKAT_SADAQAH -> when (lang) {
        AppLanguage.BANGLA -> "যাকাত ও সদকা"
        AppLanguage.URDU -> "زکوٰۃ و صدقات"
        AppLanguage.ENGLISH -> "Zakat & Sadaqah"
    }
    LibrarySector.HAJJ_QURBANI -> when (lang) {
        AppLanguage.BANGLA -> "হজ ও কুরবানী"
        AppLanguage.URDU -> "حج و قربانی"
        AppLanguage.ENGLISH -> "Hajj & Qurbani"
    }
    LibrarySector.NIKAH_FAMILY -> when (lang) {
        AppLanguage.BANGLA -> "নিকাহ ও পরিবার"
        AppLanguage.URDU -> "نکاح و عائلی مسائل"
        AppLanguage.ENGLISH -> "Nikah & Family"
    }
    LibrarySector.WAZAIF_DUA -> when (lang) {
        AppLanguage.BANGLA -> "ওযীফা ও দোয়া"
        AppLanguage.URDU -> "وظائف و دعا"
        AppLanguage.ENGLISH -> "Wazaif & Dua"
    }
    LibrarySector.REMEDIES -> when (lang) {
        AppLanguage.BANGLA -> "রূহানী ও ঘরোয়া চিকিৎসা"
        AppLanguage.URDU -> "روحانی و گھریلو علاج"
        AppLanguage.ENGLISH -> "Remedies & Ilaj"
    }
    LibrarySector.MONTHLY_12 -> when (lang) {
        AppLanguage.BANGLA -> "১২ হিজরি মাস"
        AppLanguage.URDU -> "۱۲ ہجری مہینے"
        AppLanguage.ENGLISH -> "12 Hijri Months"
    }
    LibrarySector.MAGAZINES -> when (lang) {
        AppLanguage.BANGLA -> "মাহনামা ম্যাগাজিন"
        AppLanguage.URDU -> "ماہنامہ میگزین"
        AppLanguage.ENGLISH -> "Monthly Magazines"
    }
    LibrarySector.BAHAR_E_SHARIAT -> when (lang) {
        AppLanguage.BANGLA -> "বাহারে শরীয়ত"
        AppLanguage.URDU -> "بہارِ شریعت"
        AppLanguage.ENGLISH -> "Bahar-e-Shariat"
    }
    LibrarySector.HADITH_NOTES -> when (lang) {
        AppLanguage.BANGLA -> "হাদিস নোটস"
        AppLanguage.URDU -> "حدیث نوٹس"
        AppLanguage.ENGLISH -> "Hadith Notes"
    }
}

private data class SectorVisual(
    val startColor: Color,
    val endColor: Color,
    val icon: ImageVector,
    val subtitleBn: String,
    val subtitleUr: String,
    val subtitleEn: String,
    val badgeOverrideBn: String? = null,
    val badgeOverrideUr: String? = null,
    val badgeOverrideEn: String? = null
)

private fun visualForSector(
    sector: LibrarySector,
    palette: com.example.data.model.AppAccentPalette
): SectorVisual {
    val isRose = palette == com.example.data.model.AppAccentPalette.ROSE
    return when (sector) {
        LibrarySector.WOMEN -> SectorVisual(
            startColor = Color(0xFFBE185D),
            endColor = Color(0xFF701A43),
            icon = Icons.Filled.Favorite,
            subtitleBn = "খাওয়াতীন, পর্দা ও নামায",
            subtitleUr = "خواتین، پردہ اور نماز",
            subtitleEn = "Khawateen, hijab & namaz"
        )
        LibrarySector.NAMAZ_MASALA -> SectorVisual(
            startColor = if (isRose) Color(0xFF9D174D) else Color(0xFF1D4ED8),
            endColor = if (isRose) Color(0xFF581C3E) else Color(0xFF1E3A8A),
            icon = Icons.Filled.Mosque,
            subtitleBn = "তাহারাত, অযু ও নামায ফিকহ",
            subtitleUr = "طہارت، وضو اور نماز کے مسائل",
            subtitleEn = "Wudu & Salah jurisprudence"
        )
        LibrarySector.ROZA_ITIKAF -> SectorVisual(
            startColor = if (isRose) Color(0xFF7E22CE) else Color(0xFF0E7490),
            endColor = if (isRose) Color(0xFF4A115A) else Color(0xFF155E75),
            icon = Icons.Filled.Schedule,
            subtitleBn = "সাহরী, ইফতার ও ইতিকাফ বিধান",
            subtitleUr = "سحری، افطار اور اعتکاف کے احکام",
            subtitleEn = "Fasting & Itikaf rulings"
        )
        LibrarySector.ZAKAT_SADAQAH -> SectorVisual(
            startColor = if (isRose) Color(0xFF0F766E) else Color(0xFF047857),
            endColor = if (isRose) Color(0xFF134E4A) else Color(0xFF065F46),
            icon = Icons.Filled.AutoAwesome,
            subtitleBn = "যাকাত, উশর ও ফিতরা ফতোয়া",
            subtitleUr = "زکوٰۃ، عشر اور صدقہ فطر",
            subtitleEn = "Zakat, Ushr & Sadaqah rules"
        )
        LibrarySector.HAJJ_QURBANI -> SectorVisual(
            startColor = if (isRose) Color(0xFFB45309) else Color(0xFF9A3412),
            endColor = if (isRose) Color(0xFF6B2B1A) else Color(0xFF7C2D12),
            icon = Icons.Filled.Mosque,
            subtitleBn = "ইহরাম, উমরাহ ও কুরবানী",
            subtitleUr = "احرام، عمرہ اور قربانی کے مسائل",
            subtitleEn = "Hajj, Umrah & Qurbani guide"
        )
        LibrarySector.NIKAH_FAMILY -> SectorVisual(
            startColor = if (isRose) Color(0xFFBE185D) else Color(0xFF6D28D9),
            endColor = if (isRose) Color(0xFF701A43) else Color(0xFF4C1D95),
            icon = Icons.Filled.Favorite,
            subtitleBn = "বিবাহ, দেনমোহর ও পরিবার",
            subtitleUr = "نکاح، مہر اور عائلی احکام",
            subtitleEn = "Marriage & family fiqh"
        )
        LibrarySector.WAZAIF_DUA -> SectorVisual(
            startColor = if (isRose) Color(0xFF831843) else Color(0xFF047857),
            endColor = if (isRose) Color(0xFF4A1030) else Color(0xFF064E3B),
            icon = Icons.Filled.AutoAwesome,
            subtitleBn = "দরূদ, ইস্তিগফার ও ওযীফা",
            subtitleUr = "درود، استغفار اور وظائف",
            subtitleEn = "Durood, duas & wazaif"
        )
        LibrarySector.REMEDIES -> SectorVisual(
            startColor = if (isRose) Color(0xFFA21CAF) else Color(0xFF0F766E),
            endColor = if (isRose) Color(0xFF581C87) else Color(0xFF115E59),
            icon = Icons.Filled.LocalHospital,
            subtitleBn = "রোগমুক্তি ও ভেষজ উপায়",
            subtitleUr = "روحانی و طبّی علاج",
            subtitleEn = "Spiritual & herbal care"
        )
        LibrarySector.MONTHLY_12 -> SectorVisual(
            startColor = Color(0xFFB45309),
            endColor = if (isRose) Color(0xFF6B2B1A) else Color(0xFF78350F),
            icon = Icons.Filled.CalendarMonth,
            subtitleBn = "সারা বছরের বিশেষ কিতাব",
            subtitleUr = "۱۲ مہینوں کی کتب",
            subtitleEn = "Books by Hijri month"
        )
        LibrarySector.MAGAZINES -> SectorVisual(
            startColor = Color(0xFF0E7490),
            endColor = Color(0xFF164E63),
            icon = Icons.Filled.AutoStories,
            subtitleBn = "ফয়যানে মদীনা ও খাওয়াতীন",
            subtitleUr = "فیضانِ مدینہ اور خواتین شمارے",
            subtitleEn = "Faizan-e-Madina & Khawateen"
        )
        LibrarySector.BAHAR_E_SHARIAT -> SectorVisual(
            startColor = if (isRose) Color(0xFF7E22CE) else Color(0xFF4338CA),
            endColor = if (isRose) Color(0xFF4A115A) else Color(0xFF312E81),
            icon = Icons.Filled.AutoStories,
            subtitleBn = "খণ্ড ১, ২ ও ৩ (সূচিপত্রসহ)",
            subtitleUr = "جلد ۱، ۲ اور ۳ (فہرست ابواب)",
            subtitleEn = "Vol 1, 2 & 3 (Chapter Index)",
            badgeOverrideBn = "৩ খণ্ড পূর্ণ",
            badgeOverrideUr = "۳ جلدیں",
            badgeOverrideEn = "3 Vols Ready"
        )
        LibrarySector.HADITH_NOTES -> SectorVisual(
            startColor = if (isRose) Color(0xFF0F766E) else Color(0xFF0369A1),
            endColor = if (isRose) Color(0xFF134E4A) else Color(0xFF0C4A6E),
            icon = Icons.Filled.MenuBook,
            subtitleBn = "৪০ হাদিস ও অধ্যয়ন নোট",
            subtitleUr = "چہل احادیث اور مطالعہ نوٹس",
            subtitleEn = "40-hadith booklets & notes",
            badgeOverrideBn = "৪টি কিতাব",
            badgeOverrideUr = "۴ کتب",
            badgeOverrideEn = "4 Books"
        )
    }
}

@Composable
internal fun LibrarySectorGrid(
    genderMode: UserGenderMode,
    accentPalette: com.example.data.model.AppAccentPalette = com.example.data.model.AppAccentPalette.SAPPHIRE,
    collections: List<RuhaniCollectionMeta>,
    lang: AppLanguage,
    onSelectSector: (LibrarySector) -> Unit,
    modifier: Modifier = Modifier
) {
    val sectors = orderedLibrarySectors(genderMode)
    val rows = sectors.chunked(2)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rows.forEach { rowSectors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowSectors.forEach { sector ->
                    val vis = visualForSector(sector, accentPalette)
                    val bookCount = booksForSector(sector, collections).size
                    val isTopHighlight = (genderMode == UserGenderMode.FEMALE && sector == LibrarySector.WOMEN) ||
                        (sector == LibrarySector.BAHAR_E_SHARIAT)
                    Surface(
                        onClick = { onSelectSector(sector) },
                        shape = RoundedCornerShape(14.dp),
                        color = vis.endColor,
                        border = BorderStroke(
                            if (isTopHighlight) 1.25.dp else 0.75.dp,
                            if (isTopHighlight) Color.White.copy(alpha = 0.48f) else Color.White.copy(alpha = 0.16f)
                        ),
                        shadowElevation = if (isTopHighlight) 3.dp else 1.5.dp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 72.dp)
                            .testTag("library_sector_card_${sector.key}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(vis.startColor, vis.endColor))
                                )
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = vis.icon,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    val badgeText = when {
                                        vis.badgeOverrideBn != null -> when (lang) {
                                            AppLanguage.URDU -> vis.badgeOverrideUr ?: vis.badgeOverrideBn
                                            AppLanguage.ENGLISH -> vis.badgeOverrideEn.orEmpty()
                                            else -> vis.badgeOverrideBn
                                        }
                                        else -> formatDigits(bookCount, lang)
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = if (vis.badgeOverrideBn != null) {
                                            Color(0xFFFDE68A).copy(alpha = 0.94f)
                                        } else {
                                            Color.White.copy(alpha = 0.18f)
                                        }
                                    ) {
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (vis.badgeOverrideBn != null) Color(0xFF3B1A4E) else Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = sectorTitleFor(sector, lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> vis.subtitleUr
                                            AppLanguage.ENGLISH -> vis.subtitleEn
                                            else -> vis.subtitleBn
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = Color.White.copy(alpha = 0.86f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
                if (rowSectors.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
internal fun WomenNamazGuideBanner(
    lang: AppLanguage,
    onOpenNamazAhkam: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val rose = if (colors.isDark) Color(0xFFF472B6) else Color(0xFFBE185D)
    Surface(
        onClick = onOpenNamazAhkam,
        shape = RoundedCornerShape(16.dp),
        color = rose.copy(alpha = if (colors.isDark) 0.20f else 0.11f),
        border = BorderStroke(1.dp, rose.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 50.dp)
            .testTag("women_namaz_guide_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(rose),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "মহিলাদের নামাযের পদ্ধতি (আহকাম)"
                        AppLanguage.URDU -> "خواتین کی نماز کا طریقہ"
                        AppLanguage.ENGLISH -> "Women's Namaz Guide (Ahkam)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "অযু, গোসল, পর্দা ও ফরয নামাযের নিয়ম"
                        AppLanguage.URDU -> "وضو، غسل، پردہ اور نماز کے احکام"
                        AppLanguage.ENGLISH -> "Wudu, ghusl, hijab & prayer rulings"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = rose, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
internal fun MonthlyMagazinesShelfBanner(
    magazineCount: Int,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val accent = if (colors.isDark) Color(0xFF38BDF8) else Color(0xFF0E7490)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.38f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("library_magazines_shelf_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoStories,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "মাহনামা ম্যাগাজিন"
                            AppLanguage.URDU -> "ماہنامہ میگزین"
                            AppLanguage.ENGLISH -> "Magazines"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = if (colors.isDark) 0.28f else 0.16f)
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "${formatDigits(magazineCount, lang)}টি সংখ্যা"
                                AppLanguage.URDU -> "${formatDigits(magazineCount, lang)} شمارے"
                                AppLanguage.ENGLISH -> "$magazineCount issues"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "মাহনামা ফয়যানে মদীনা ও খাওয়াতীন-এর সব সংখ্যা এক জায়গায়"
                        AppLanguage.URDU -> "ماہنامہ فیضانِ مدینہ اور خواتین کے تمام شمارے ایک جگہ"
                        AppLanguage.ENGLISH -> "All Faizan-e-Madina & Khawateen issues in one place"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = accent
            )
        }
    }
}

private data class BaharVolumeCardSpec(
    val volumeNumber: Int,
    val bnBookId: String,
    val urBookId: String,
    val bnCount: Int,
    val urCount: Int,
    val subtitleBn: String,
    val subtitleUr: String,
    val subtitleEn: String,
    val gradientStart: Color,
    val gradientEnd: Color,
    val enBookId: String? = null,
    val enCount: Int? = null
)

@Composable
internal fun BaharEShariatVolumesHub(
    lang: AppLanguage,
    bnCount: Int,
    urCount: Int,
    enVol1Count: Int = 198,
    bnVol2Count: Int = 40,
    urVol2Count: Int = 42,
    enVol2Count: Int = 40,
    bnVol3Count: Int = 22,
    urVol3Count: Int = 22,
    enVol3Count: Int = 22,
    onOpenBanglaVol1: () -> Unit,
    onOpenUrduVol1: () -> Unit,
    onOpenVolumeBook: (String) -> Unit = {},
    onOpenExactVolumeBook: (String) -> Unit = onOpenVolumeBook,
    modifier: Modifier = Modifier
) {
    val isUrdu = lang == AppLanguage.URDU
    val openTocLabel = when (lang) {
        AppLanguage.BANGLA -> "সূচিপত্র ও পড়ুন"
        AppLanguage.URDU -> "فہرست ابواب و مطالعہ"
        AppLanguage.ENGLISH -> "Index & Read"
    }

    val volumes = listOf(
        BaharVolumeCardSpec(
            volumeNumber = 1,
            bnBookId = "bahar_e_shariat_bn_vol1",
            urBookId = "bahar_e_shariat_ur_vol1",
            bnCount = bnCount,
            urCount = urCount,
            subtitleBn = "আকীদা, ঈমান, তাহারাত ও নামায",
            subtitleUr = "عقائد، ایمان، طہارت اور نماز",
            subtitleEn = "Aqeedah, Taharah, Salah, Zakah & Hajj",
            gradientStart = Color(0xFF312E81),
            gradientEnd = Color(0xFF4338CA),
            enBookId = "bahar_e_shariat_en_vol1",
            enCount = enVol1Count
        ),
        BaharVolumeCardSpec(
            volumeNumber = 2,
            bnBookId = "bahar_e_shariat_bn_vol2",
            urBookId = "bahar_e_shariat_ur_vol2",
            bnCount = bnVol2Count,
            urCount = urVol2Count,
            subtitleBn = "নিকাহ, মুহাররামাত, তালাক ও পরিবার",
            subtitleUr = "نکاح، محرمات اور عائلی مسائل",
            subtitleEn = "Nikah, Mahr & Family Fiqh",
            gradientStart = Color(0xFF0F766E),
            gradientEnd = Color(0xFF115E59),
            enBookId = "bahar_e_shariat_en_vol2",
            enCount = enVol2Count
        ),
        BaharVolumeCardSpec(
            volumeNumber = 3,
            bnBookId = "bahar_e_shariat_bn_vol3",
            urBookId = "bahar_e_shariat_ur_vol3",
            bnCount = bnVol3Count,
            urCount = urVol3Count,
            subtitleBn = "লেনদেন, হিবা, ওয়াকফ ও মুআমালাত",
            subtitleUr = "معاملات، ہبہ اور بیع و شرا",
            subtitleEn = "Transactions, Hiba & Muamalat",
            gradientStart = Color(0xFF6D28D9),
            gradientEnd = Color(0xFF4C1D95),
            enBookId = "bahar_e_shariat_en_vol3",
            enCount = enVol3Count
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        volumes.forEach { spec ->
            val useEnglish = lang == AppLanguage.ENGLISH && spec.enBookId != null
            val primaryBookId = when {
                isUrdu -> spec.urBookId
                lang == AppLanguage.ENGLISH && spec.enBookId != null -> spec.enBookId
                else -> spec.bnBookId
            }
            val primaryCount = when {
                isUrdu -> spec.urCount
                useEnglish -> spec.enCount ?: spec.bnCount
                else -> spec.bnCount
            }
            val countText = when (lang) {
                AppLanguage.BANGLA -> "${formatDigits(primaryCount, lang)}টি বাব"
                AppLanguage.URDU -> "${formatDigits(primaryCount, lang)} ابواب"
                AppLanguage.ENGLISH -> "$primaryCount chapters"
            }
            val sub = when (lang) {
                AppLanguage.BANGLA -> "${spec.subtitleBn} • $countText"
                AppLanguage.URDU -> "${spec.subtitleUr} • $countText"
                AppLanguage.ENGLISH -> "${spec.subtitleEn} • $countText"
            }
            val clickAction = {
                if (spec.volumeNumber == 1) {
                    when (lang) {
                        AppLanguage.URDU -> onOpenUrduVol1()
                        AppLanguage.ENGLISH -> onOpenVolumeBook(primaryBookId)
                        AppLanguage.BANGLA -> onOpenBanglaVol1()
                    }
                } else {
                    onOpenVolumeBook(primaryBookId)
                }
            }
            Surface(
                onClick = clickAction,
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                shadowElevation = 4.dp,
                border = BorderStroke(1.1.dp, Color(0xFFFDE68A).copy(alpha = 0.36f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bahar_vol${spec.volumeNumber}_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(spec.gradientStart, spec.gradientEnd)
                            )
                        )
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFFDE68A).copy(alpha = 0.22f),
                                border = BorderStroke(0.8.dp, Color(0xFFFDE68A).copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "খণ্ড ${formatDigits(spec.volumeNumber, lang)}"
                                        AppLanguage.URDU -> "جلد ${formatDigits(spec.volumeNumber, lang)}"
                                        AppLanguage.ENGLISH -> "Vol ${spec.volumeNumber}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFDE68A),
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }

                            // Compact inline edition chips (small pill visuals, 48dp accessible tap target)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                listOf(
                                    Triple("BN", spec.bnBookId, lang == AppLanguage.BANGLA),
                                    Triple("UR", spec.urBookId, lang == AppLanguage.URDU),
                                    Triple("EN", spec.enBookId ?: spec.bnBookId, lang == AppLanguage.ENGLISH)
                                ).forEach { (shortCode, targetId, isHighlighted) ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(CircleShape)
                                            .clickable { onOpenExactVolumeBook(targetId) }
                                            .testTag("bahar_vol${spec.volumeNumber}_chip_${shortCode.lowercase()}")
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isHighlighted) {
                                                Color(0xFFFDE68A).copy(alpha = 0.30f)
                                            } else {
                                                Color.White.copy(alpha = 0.14f)
                                            },
                                            border = BorderStroke(
                                                0.7.dp,
                                                if (isHighlighted) Color(0xFFFDE68A).copy(alpha = 0.85f)
                                                else Color.White.copy(alpha = 0.30f)
                                            )
                                        ) {
                                            Text(
                                                text = shortCode,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = if (isHighlighted) Color(0xFFFDE68A) else Color.White,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val volCover = rememberBookCoverBitmap(primaryBookId)
                            if (volCover != null) {
                                Surface(
                                    shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp),
                                    shadowElevation = 4.dp,
                                    border = BorderStroke(0.9.dp, Color(0xFFFDE68A).copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .width(58.dp)
                                        .aspectRatio(0.74f)
                                ) {
                                    Image(
                                        bitmap = volCover,
                                        contentDescription = "Bahar-e-Shariat Vol ${spec.volumeNumber}",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "বাহারে শরীয়ত — খণ্ড ${formatDigits(spec.volumeNumber, lang)}"
                                        AppLanguage.URDU -> "بہارِ شریعت — جلد ${formatDigits(spec.volumeNumber, lang)}"
                                        AppLanguage.ENGLISH -> "Bahar-e-Shariat — Volume ${spec.volumeNumber}"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }

                        Button(
                            onClick = clickAction,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = spec.gradientStart
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag(
                                    when {
                                        isUrdu -> "bahar_open_ur_vol${spec.volumeNumber}"
                                        useEnglish -> "bahar_open_en_vol${spec.volumeNumber}"
                                        else -> "bahar_open_bn_vol${spec.volumeNumber}"
                                    }
                                )
                        ) {
                            Text(
                                text = openTocLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BaharEShariatComingSoonDialog(
    lang: AppLanguage,
    volumeNumber: Int? = null,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val volLabelBn = if (volumeNumber != null) "খণ্ড ${formatDigits(volumeNumber, lang)}" else "খণ্ড ২ ও ৩"
    val volLabelUr = if (volumeNumber != null) "جلد ${formatDigits(volumeNumber, lang)}" else "جلد ۲ اور ۳"
    val volLabelEn = if (volumeNumber != null) "Volume $volumeNumber" else "Volumes 2 & 3"

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bahar_e_shariat_coming_soon_dialog"),
            cornerRadius = 26.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.45f),
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF4338CA), Color(0xFF312E81)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = Color(0xFFFDE68A),
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "বাহারে শরীয়ত — $volLabelBn (শীঘ্রই আসছে)"
                        AppLanguage.URDU -> "بہارِ شریعت — $volLabelUr (جلد آرہی ہے)"
                        AppLanguage.ENGLISH -> "Bahar-e-Shariat $volLabelEn (Coming Soon)"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "ইনশাআল্লাহ! $volLabelBn-এর বাংলা ও উর্দু ফাইনাল সংস্করণের কাজ চলমান রয়েছে। এখন আপনি বাহারে শরীয়ত ১ম খণ্ড (পৃষ্ঠা ১–১২৩৫) বাংলা ও উর্দু দুই ভাষাতেই পড়তে ও রূহানী এআই-এ প্রশ্ন করতে পারবেন।"
                        AppLanguage.URDU -> "ان شاء اللہ! $volLabelUr کے اردو اور بنگلہ فائنل ایڈیشن پر کام جاری ہے۔ فی الحال آپ جلد اول (صفحات ۱–۱۲۳۵) مکمل پڑھ سکتے ہیں اور روحانی AI سے سوالات پوچھ سکتے ہیں۔"
                        AppLanguage.ENGLISH -> "InshaAllah, $volLabelEn is currently being prepared in Bangla and Urdu. Right now, Volume 1 (Pages 1–1235) is complete and searchable in Ruhani AI."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.bodyText,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onDismiss,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("bahar_coming_soon_close_btn")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "ঠিক আছে"
                            AppLanguage.URDU -> "ٹھیک ہے"
                            AppLanguage.ENGLISH -> "OK"
                        },
                        color = colors.primaryAccent.contrastOnAccent(),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

internal enum class MagazineBrandFilter(val key: String) {
    ALL("all"),
    FAIZAN_E_MADINA("faizan"),
    KHAWATEEN("khawateen");

    fun label(lang: AppLanguage): String = when (this) {
        ALL -> when (lang) {
            AppLanguage.BANGLA -> "সব পত্রিকা"
            AppLanguage.URDU -> "تمام شمارے"
            AppLanguage.ENGLISH -> "All Issues"
        }
        FAIZAN_E_MADINA -> when (lang) {
            AppLanguage.BANGLA -> "ফয়যানে মদীনা"
            AppLanguage.URDU -> "فیضانِ مدینہ"
            AppLanguage.ENGLISH -> "Faizan-e-Madina"
        }
        KHAWATEEN -> when (lang) {
            AppLanguage.BANGLA -> "খাওয়াতীন"
            AppLanguage.URDU -> "خواتین"
            AppLanguage.ENGLISH -> "Khawateen"
        }
    }
}

internal fun isKhawateenMagazine(col: RuhaniCollectionMeta): Boolean {
    val text = (col.id + " " + col.title).lowercase()
    return "khawateen" in text ||
        "bheno" in text ||
        "behnon" in text ||
        "behno" in text ||
        "খাওয়াতীন" in text ||
        "খাওয়াতীন" in text ||
        "ইসলামী বোনদের" in text
}

internal fun filterMagazinesByBrand(
    magazines: List<RuhaniCollectionMeta>,
    filter: MagazineBrandFilter
): List<RuhaniCollectionMeta> = when (filter) {
    MagazineBrandFilter.ALL -> magazines
    MagazineBrandFilter.FAIZAN_E_MADINA -> magazines.filterNot { isKhawateenMagazine(it) }
    MagazineBrandFilter.KHAWATEEN -> magazines.filter { isKhawateenMagazine(it) }
}

internal fun hijriMonthNumberFor(col: RuhaniCollectionMeta): Int? {
    val id = col.id.lowercase()
    return LIBRARY_MONTHLY_PREFIXES.entries.firstOrNull { (_, prefixes) ->
        prefixes.any { id.startsWith(it) }
    }?.key
}

internal fun orderedHijriMonthsFrom(currentMonth: Int): List<Int> {
    val start = currentMonth.coerceIn(1, 12)
    return (0 until 12).map { ((start - 1 + it) % 12) + 1 }
}

internal enum class SeerahSubGroup(val key: String) {
    ALL("all"),
    PROPHET_SEERAH("prophet_seerah"),
    SAHABA_AHLE_BAIT("sahaba_ahle_bait"),
    AWLIYA_URS("awliya_urs"),
    MONTHLY_OCCASIONS("monthly_occasions");

    fun label(lang: AppLanguage): String = when (this) {
        ALL -> when (lang) {
            AppLanguage.BANGLA -> "সব"
            AppLanguage.URDU -> "تمام"
            AppLanguage.ENGLISH -> "All"
        }
        PROPHET_SEERAH -> when (lang) {
            AppLanguage.BANGLA -> "নবী কারীম ﷺ ও সীরাত"
            AppLanguage.URDU -> "نبی کریم ﷺ و سیرت"
            AppLanguage.ENGLISH -> "Prophet ﷺ & Seerah"
        }
        SAHABA_AHLE_BAIT -> when (lang) {
            AppLanguage.BANGLA -> "সাহাবা ও আহলে বাইত"
            AppLanguage.URDU -> "صحابہ و اہلِ بیت"
            AppLanguage.ENGLISH -> "Sahaba & Ahlul Bayt"
        }
        AWLIYA_URS -> when (lang) {
            AppLanguage.BANGLA -> "আউলিয়া ও উরস"
            AppLanguage.URDU -> "اولیاء و عرس"
            AppLanguage.ENGLISH -> "Awliya & Urs"
        }
        MONTHLY_OCCASIONS -> when (lang) {
            AppLanguage.BANGLA -> "১২ মাসের বিশেষ দিবস"
            AppLanguage.URDU -> "۱۲ مہینوں کے ایام"
            AppLanguage.ENGLISH -> "12-Month Occasions"
        }
    }
}

internal fun classifySeerahSubGroup(col: RuhaniCollectionMeta): SeerahSubGroup {
    val text = (col.id + " " + col.title).lowercase()

    val isProphetSeerah = listOf(
        "rasool", "nabi", "mustafa", "meraj", "mairaj", "wiladat", "milad", "meelad",
        "shafaat", "subh_e_baharan", "bachpan", "sarkar", "muhammad_arabi", "noor_wala",
        "noor_ka_khilona", "naat", "aakhri_nabi", "sab_say_aakhri", "ishq_e_rasool",
        "seerat_e_mustafa", "madina_ki_machli", "শানে মুস্তফা", "নবী", "রাসূল",
        "মি’রাজ", "মীলাদ", "না’ত", "সীরাত", "শবে মেরাজ", "পতাকা লাগানো", "সুবহে বাহারান", "শাফাআত"
    ).any { it in text } &&
        "ahle_bait" !in text &&
        "imam_ahmad" !in text &&
        "aala_hazrat" !in text &&
        "khwaja" !in text &&
        "ghous" !in text &&
        "bemisaal_imam" !in text
    if (isProphetSeerah) return SeerahSubGroup.PROPHET_SEERAH

    val isSahabaAhleBait = listOf(
        "ahle_bait", "hussain", "hasanain", "karbala", "sadaat", "fatima", "ali_",
        "sher_e_khuda", "siddiq", "abu_bakr", "umar", "farooq", "usman", "talha",
        "zubair", "muawiya", "hamza", "bilal", "sahabi", "sahaba", "aisha", "ayesha",
        "khadija", "abbas", "আহলে বাইত", "হোসাইন", "হাসনাইন", "কারবালা", "ফাতিমা",
        "সাদাতে", "ফারুকে আযম", "সিদ্দীক", "আবু বকর", "উসমান", "মুয়াবিয়া",
        "তালহা", "যুবাইর", "সাহাবা", "হযরত উমর", "হযরত আলী", "শের-এ-খুদা",
        "উম্মুল মুমিনীন", "আশূরা"
    ).any { it in text } && "usman_marwandi" !in text
    if (isSahabaAhleBait) return SeerahSubGroup.SAHABA_AHLE_BAIT

    val isAwliyaUrs = listOf(
        "aala_hazrat", "imam_ahmad", "bemisaal_imam", "bareilly", "khutbat_e_razawiyya",
        "tamheed_e_iman", "khwaja", "khuwaja", "ghous", "gaus", "data_ali",
        "baha_uddin", "zakariya", "lal_shahbaz", "usman_marwandi", "sakhi_sarwar",
        "imam_e_azam", "abu_hanifa", "kazmi", "qutb_e_madina", "attar", "mufti_di",
        "tasawwur_e_shaikh", "wilayat", "ameer_e_ahl_e_sunnat", "ahle_sunnat", "urs",
        "karamat", "কারামত", "ফয়যানে খাজা", "ফয়যানে দাতা", "ফয়যানে বাহাউদ্দীন",
        "ফয়যানে উসমান", "আলা হযরত", "ইমাম আহমদ রযা", "অতুলনীয় ইমাম", "ইমামে আযম",
        "ফয়যানে আল্লামা", "কুতুবে মদীনা", "ফয়যানে সুলতান", "আমীরে আহলে সুন্নাত",
        "দাওয়াতে ইসলামী", "ওলী", "উরস", "মুফতী", "আত্তার", "গাউস", "মাশায়েখ"
    ).any { it in text }
    if (isAwliyaUrs) return SeerahSubGroup.AWLIYA_URS

    return SeerahSubGroup.MONTHLY_OCCASIONS
}

