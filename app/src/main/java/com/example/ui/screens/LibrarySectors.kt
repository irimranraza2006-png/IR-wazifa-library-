package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

internal enum class LibrarySector(val key: String) {
    WOMEN("women"),
    NAMAZ_MASALA("namaz_masala"),
    WAZAIF_DUA("wazaif_dua"),
    REMEDIES("remedies"),
    MONTHLY_12("monthly_12"),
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
    "angothay_chomnay", "hajj_ka_sawab", "nafil_roza", "ilm_e_deen",
    "fuzool_baat", "muskurana_sunnat", "miswak_fazilat", "gharelu_masjid",
    "saya_arsh", "tangdasti_nemat", "loh_e_mahfooz", "nasihat_786"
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

internal fun orderedLibrarySectors(genderMode: UserGenderMode): List<LibrarySector> =
    if (genderMode == UserGenderMode.FEMALE) {
        listOf(
            LibrarySector.WOMEN,
            LibrarySector.NAMAZ_MASALA,
            LibrarySector.WAZAIF_DUA,
            LibrarySector.REMEDIES,
            LibrarySector.MONTHLY_12,
            LibrarySector.BAHAR_E_SHARIAT,
            LibrarySector.HADITH_NOTES
        )
    } else {
        listOf(
            LibrarySector.NAMAZ_MASALA,
            LibrarySector.WAZAIF_DUA,
            LibrarySector.REMEDIES,
            LibrarySector.MONTHLY_12,
            LibrarySector.BAHAR_E_SHARIAT,
            LibrarySector.HADITH_NOTES
        )
    }

internal fun isBaharEShariatCollection(col: RuhaniCollectionMeta): Boolean =
    col.id.startsWith("bahar_e_shariat_")

internal fun isHadithNotesCollection(col: RuhaniCollectionMeta): Boolean =
    col.id.startsWith("hadith_note_")

internal fun booksForSector(
    sector: LibrarySector,
    collections: List<RuhaniCollectionMeta>
): List<RuhaniCollectionMeta> = when (sector) {
    LibrarySector.WOMEN -> collections.filter { isWomenCollection(it) }
    LibrarySector.NAMAZ_MASALA -> collections.filter { it.id in NAMAZ_MASALA_IDS }
    LibrarySector.REMEDIES -> collections.filter { it.id in REMEDIES_IDS }
    LibrarySector.WAZAIF_DUA -> {
        val core = coreNonMonthlyBooks(collections)
        core.filter {
            it.id !in NAMAZ_MASALA_IDS &&
                it.id !in REMEDIES_IDS &&
                !isWomenCollection(it) &&
                !isBaharEShariatCollection(it) &&
                !isHadithNotesCollection(it)
        }
    }
    LibrarySector.MONTHLY_12 -> collections.filter { col ->
        ALL_MONTHLY_PREFIXES.any { col.id.startsWith(it) }
    }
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
        AppLanguage.BANGLA -> "নামায ও মাসআলা"
        AppLanguage.URDU -> "نماز و مسائل"
        AppLanguage.ENGLISH -> "Namaz & Masala"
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
    val subtitleEn: String,
    val badgeOverrideBn: String? = null,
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
            subtitleEn = "Khawateen, hijab & namaz"
        )
        LibrarySector.NAMAZ_MASALA -> SectorVisual(
            startColor = if (isRose) Color(0xFF9D174D) else Color(0xFF1D4ED8),
            endColor = if (isRose) Color(0xFF581C3E) else Color(0xFF1E3A8A),
            icon = Icons.Filled.Mosque,
            subtitleBn = "আহকাম ও মাসনূন পদ্ধতি",
            subtitleEn = "Rulings & prayer guide"
        )
        LibrarySector.WAZAIF_DUA -> SectorVisual(
            startColor = if (isRose) Color(0xFF831843) else Color(0xFF047857),
            endColor = if (isRose) Color(0xFF4A1030) else Color(0xFF064E3B),
            icon = Icons.Filled.AutoAwesome,
            subtitleBn = "দরূদ, ইস্তিগফার ও ওযীফা",
            subtitleEn = "Durood, duas & wazaif"
        )
        LibrarySector.REMEDIES -> SectorVisual(
            startColor = if (isRose) Color(0xFFA21CAF) else Color(0xFF0F766E),
            endColor = if (isRose) Color(0xFF581C87) else Color(0xFF115E59),
            icon = Icons.Filled.LocalHospital,
            subtitleBn = "রোগমুক্তি ও ভেষজ উপায়",
            subtitleEn = "Spiritual & herbal care"
        )
        LibrarySector.MONTHLY_12 -> SectorVisual(
            startColor = if (isRose) Color(0xFFB45309) else Color(0xFFB45309),
            endColor = if (isRose) Color(0xFF6B2B1A) else Color(0xFF78350F),
            icon = Icons.Filled.CalendarMonth,
            subtitleBn = "সারা বছরের বিশেষ কিতাব",
            subtitleEn = "Books by Hijri month"
        )
        LibrarySector.BAHAR_E_SHARIAT -> SectorVisual(
            startColor = if (isRose) Color(0xFF7E22CE) else Color(0xFF4338CA),
            endColor = if (isRose) Color(0xFF4A115A) else Color(0xFF312E81),
            icon = Icons.Filled.AutoStories,
            subtitleBn = "খণ্ড ১, ২ ও ৩ (বাংলা ও উর্দু)",
            subtitleEn = "Vol 1, 2 & 3 (BN & UR)",
            badgeOverrideBn = "৩ খণ্ড পূর্ণ",
            badgeOverrideEn = "3 Vols Ready"
        )
        LibrarySector.HADITH_NOTES -> SectorVisual(
            startColor = if (isRose) Color(0xFF0F766E) else Color(0xFF0369A1),
            endColor = if (isRose) Color(0xFF134E4A) else Color(0xFF0C4A6E),
            icon = Icons.Filled.MenuBook,
            subtitleBn = "বাংলা ও উর্দু সারসংক্ষেপ",
            subtitleEn = "Bengali & Urdu notes",
            badgeOverrideBn = "৪টি কিতাব",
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
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { rowSectors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowSectors.forEach { sector ->
                    val vis = visualForSector(sector, accentPalette)
                    val bookCount = booksForSector(sector, collections).size
                    val isTopHighlight = (genderMode == UserGenderMode.FEMALE && sector == LibrarySector.WOMEN) ||
                        (genderMode == UserGenderMode.MALE && sector == LibrarySector.NAMAZ_MASALA)
                    Surface(
                        onClick = { onSelectSector(sector) },
                        shape = RoundedCornerShape(18.dp),
                        color = vis.endColor,
                        border = BorderStroke(
                            if (isTopHighlight) 1.6.dp else 0.9.dp,
                            if (isTopHighlight) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.16f)
                        ),
                        shadowElevation = if (isTopHighlight) 5.dp else 2.dp,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 104.dp)
                            .testTag("library_sector_card_${sector.key}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(vis.startColor, vis.endColor))
                                )
                                .padding(13.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color.White.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = vis.icon,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                    val badgeText = when {
                                        vis.badgeOverrideBn != null -> if (lang == AppLanguage.ENGLISH) vis.badgeOverrideEn.orEmpty() else vis.badgeOverrideBn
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

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = sectorTitleFor(sector, lang),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (lang == AppLanguage.ENGLISH) vis.subtitleEn else vis.subtitleBn,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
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
        shape = RoundedCornerShape(18.dp),
        color = rose.copy(alpha = if (colors.isDark) 0.20f else 0.11f),
        border = BorderStroke(1.2.dp, rose.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("women_namaz_guide_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(rose),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "মহিলাদের নামাযের পদ্ধতি (আহকাম)"
                        AppLanguage.URDU -> "خواتین کی نماز کا طریقہ"
                        AppLanguage.ENGLISH -> "Women's Namaz Guide (Ahkam)"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "অযু, গোসল, পর্দা ও ফরয নামাযের নিয়ম"
                        AppLanguage.URDU -> "وضو، غسل، پردہ اور نماز کے احکام"
                        AppLanguage.ENGLISH -> "Wudu, ghusl, hijab & prayer rulings"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = rose)
        }
    }
}

@Composable
internal fun BaharEShariatVolumesHub(
    lang: AppLanguage,
    bnCount: Int,
    urCount: Int,
    bnVol2Count: Int = 47,
    urVol2Count: Int = 47,
    bnVol3Count: Int = 23,
    urVol3Count: Int = 23,
    onOpenBanglaVol1: () -> Unit,
    onOpenUrduVol1: () -> Unit,
    onOpenVolumeBook: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Volume 1 — Complete Final (Bangla 2-part merged + Urdu single file)
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent,
            shadowElevation = 4.dp,
            border = BorderStroke(1.2.dp, Color(0xFFFDE68A).copy(alpha = 0.40f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("bahar_vol1_hero_card")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF312E81), Color(0xFF4338CA), Color(0xFF5B21B6))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                    AppLanguage.BANGLA -> "সম্পূর্ণ ফাইনাল সংস্করণ"
                                    AppLanguage.URDU -> "مکمل فائنل ایڈیشن"
                                    AppLanguage.ENGLISH -> "Complete Final Edition"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFDE68A),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFA7F3D0),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "AI যুক্ত"
                                        AppLanguage.URDU -> "AI منسلک"
                                        AppLanguage.ENGLISH -> "AI Indexed"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFA7F3D0),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "বাহারে শরীয়ত — ১ম খণ্ড"
                                AppLanguage.URDU -> "بہارِ شریعت — جلد اول"
                                AppLanguage.ENGLISH -> "Bahar-e-Shariat — Volume 1"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "পৃষ্ঠা ১–১২৩৫ • বাংলা (২টি ফাইনাল অংশ একত্রে) এবং উর্দু (সম্পূর্ণ একত্রে)"
                                AppLanguage.URDU -> "صفحات ۱–۱۲۳۵ • مکمل اردو یکجا اور بنگلہ (۲ فائنل حصے یکجا)"
                                AppLanguage.ENGLISH -> "Pages 1–1235 • Merged Final Bangla & Complete Final Urdu"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }

                    // Bangla / Urdu Language Reader Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenBanglaVol1,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF312E81)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                                .testTag("bahar_open_bn_vol1")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "বাংলায় পড়ুন",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${formatDigits(bnCount, lang)}টি অংশ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF4338CA)
                                )
                            }
                        }

                        Button(
                            onClick = onOpenUrduVol1,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFDE68A),
                                contentColor = Color(0xFF1E1B4B)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 54.dp)
                                .testTag("bahar_open_ur_vol1")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "اردو میں پڑھیں",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "${formatDigits(urCount, lang)} حصے",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF312E81)
                                )
                            }
                        }
                    }

                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "উৎস: বাহারে শরীয়ত (১ম খণ্ড, পৃষ্ঠা ১–১২৩৫)। বাংলা অংশটি মূল কিতাবের বক্তব্যের ভিত্তিতে অনুবাদ, সংক্ষিপ্তকরণ ও সহজ ভাষায় ব্যাখ্যা করে উপস্থাপন করা হয়েছে — এটি মূল কিতাবের হুবহু অনুলিপি নয়। উর্দু মূল ফাইলে পৃষ্ঠা ৭৬১–৭৮০ খালি ছিল।"
                            AppLanguage.URDU -> "نوٹ: بنگلہ حصہ اصل کتاب کی روشنی میں ترجمہ، خلاصہ اور آسان وضاحت ہے (حرف بہ حرف نقل نہیں)۔ اصل اردو فائل میں صفحات 761–780 خالی تھے۔"
                            AppLanguage.ENGLISH -> "Source: Bahar-e-Shariat Vol 1 (pp. 1–1235). The Bangla edition is translated, summarized, and simplified from the original book (not a verbatim copy). Source Urdu pages 761–780 were blank."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                }
            }
        }

        // Volumes 2 & 3 — Full Real Content (Bangla & Urdu separate)
        val volCards = listOf(
            Triple(2, Pair("bahar_e_shariat_bn_vol2", bnVol2Count), Pair("bahar_e_shariat_ur_vol2", urVol2Count)),
            Triple(3, Pair("bahar_e_shariat_bn_vol3", bnVol3Count), Pair("bahar_e_shariat_ur_vol3", urVol3Count))
        )
        volCards.forEach { (volNum, bnPair, urPair) ->
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bahar_vol${volNum}_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "বাহারে শরীয়ত — খণ্ড ${formatDigits(volNum, lang)}"
                                    AppLanguage.URDU -> "بہارِ شریعت — جلد ${formatDigits(volNum, lang)}"
                                    AppLanguage.ENGLISH -> "Bahar-e-Shariat — Volume $volNum"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (volNum == 2) {
                                    "পৃষ্ঠা ১–১১৭৪ (বাংলা অনুবাদ/নোট ও উর্দু)"
                                } else {
                                    "পৃষ্ঠা ১–১১৯৬ (বাংলা নোট ও উর্দু নোট)"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.doneAccent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "যুক্ত হয়েছে",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.doneAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onOpenVolumeBook(bnPair.first) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primaryAccent,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("bahar_open_bn_vol$volNum")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("বাংলায় পড়ুন", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text("${formatDigits(bnPair.second, lang)}টি অংশ", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.88f))
                            }
                        }
                        Button(
                            onClick = { onOpenVolumeBook(urPair.first) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFDE68A),
                                contentColor = Color(0xFF1E1B4B)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 50.dp)
                                .testTag("bahar_open_ur_vol$volNum")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("اردو میں پڑھیں", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Text("${formatDigits(urPair.second, lang)} حصے", style = MaterialTheme.typography.labelSmall, color = Color(0xFF312E81))
                            }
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
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
