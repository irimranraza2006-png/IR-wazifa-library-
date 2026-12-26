package com.example.ui.theme

import android.graphics.Typeface
import androidx.annotation.FontRes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SettingsStore
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.FontSlot
import java.io.File

data class FontPreset(
    val key: String,
    val displayName: String,
    val sampleText: String,
    @FontRes val resId: Int,
    @FontRes val boldResId: Int = resId
)

object FontCatalog {
    val arabicPresets = listOf(
        FontPreset("naskh_nastaleeq_indopak", "AlQuran IndoPak", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.naskh_nastaleeq_indopak, R.font.muhammadi_bold),
        FontPreset("pdms_saleem_quran", "PDMS Saleem Quran", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.pdms_saleem_quran, R.font.pdms_saleem_quran),
        FontPreset("uthmanic_hafs", "Uthmanic Hafs (Madinah)", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.uthmanic_hafs, R.font.uthmanic_hafs),
        FontPreset("muhammadi_bold", "Muhammadi Bold", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.muhammadi_bold, R.font.muhammadi_bold),
        FontPreset("amiri", "Amiri", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.amiri, R.font.amiri_bold),
        FontPreset("scheherazade_new", "Scheherazade New", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.scheherazade_new, R.font.scheherazade_new_bold),
        FontPreset("noto_naskh_arabic", "Noto Naskh Arabic", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.noto_naskh_arabic, R.font.noto_naskh_arabic_bold),
        FontPreset("lateef", "Lateef", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.lateef, R.font.lateef_bold)
    )

    val banglaPresets = listOf(
        FontPreset("hind_siliguri", "Hind Siliguri", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.hind_siliguri, R.font.hind_siliguri_bold),
        FontPreset("noto_serif_bengali", "Noto Serif Bengali", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.noto_serif_bengali, R.font.noto_serif_bengali_bold),
        FontPreset("baloo_da_2", "Baloo Da 2", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.baloo_da_2, R.font.baloo_da_2_bold),
        FontPreset("tiro_bangla", "Tiro Bangla", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.tiro_bangla, R.font.tiro_bangla),
        FontPreset("galada", "Galada", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.galada, R.font.galada),
        FontPreset("noto_sans_bengali", "Noto Sans Bengali", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.noto_sans_bengali, R.font.noto_sans_bengali_bold)
    )

    val englishPresets = listOf(
        FontPreset("plus_jakarta_sans", "Plus Jakarta Sans", "Shajra-e-Aaliya Qadiriya", R.font.plus_jakarta_sans, R.font.plus_jakarta_sans_bold),
        FontPreset("inter", "Inter", "Shajra-e-Aaliya Qadiriya", R.font.inter, R.font.inter_bold),
        FontPreset("outfit", "Outfit", "Shajra-e-Aaliya Qadiriya", R.font.outfit, R.font.outfit_bold)
    )

    val urduPresets = listOf(
        FontPreset("noto_nastaliq_urdu", "Noto Nastaliq Urdu", "شجرۂ عالیہ قادریہ رضویہ عطاریہ", R.font.noto_nastaliq_urdu, R.font.noto_nastaliq_urdu_bold),
        FontPreset("gulzar", "Gulzar", "شجرۂ عالیہ قادریہ رضویہ عطاریہ", R.font.gulzar, R.font.gulzar),
        FontPreset("amiri", "Amiri", "شجرۂ عالیہ قادریہ رضویہ عطاریہ", R.font.amiri, R.font.amiri_bold)
    )

    fun presetsFor(slot: FontSlot): List<FontPreset> = when (slot) {
        FontSlot.ARABIC -> arabicPresets
        FontSlot.BANGLA -> banglaPresets
        FontSlot.ENGLISH -> englishPresets
        FontSlot.URDU -> urduPresets
    }

    private val customCache = mutableMapOf<String, FontFamily>()
    private val presetCache = mutableMapOf<String, FontFamily>()

    fun loadCustomFontFile(path: String): FontFamily? {
        if (path.isBlank()) return null
        customCache[path]?.let { return it }
        val file = File(path)
        if (!file.exists()) return null
        val loaded = runCatching { FontFamily(Typeface.createFromFile(file)) }.getOrNull()
        if (loaded != null) {
            customCache[path] = loaded
        }
        return loaded
    }

    fun resolvePresetFamily(slot: FontSlot, key: String): FontFamily {
        val preset = presetsFor(slot).firstOrNull { it.key == key } ?: presetsFor(slot).first()
        val cacheKey = "${preset.resId}_${preset.boldResId}"
        return presetCache.getOrPut(cacheKey) {
            FontFamily(
                Font(preset.resId, FontWeight.Light),
                Font(preset.resId, FontWeight.Normal),
                Font(preset.resId, FontWeight.Medium),
                Font(preset.resId, FontWeight.SemiBold),
                Font(preset.boldResId, FontWeight.Bold),
                Font(preset.boldResId, FontWeight.ExtraBold)
            )
        }
    }

    fun resolveSlotFont(slot: FontSlot, settings: AppSettings): FontFamily {
        val key = settings.selectedFontKey(slot)
        if (key.startsWith(SettingsStore.UPLOADED_PREFIX)) {
            val fontId = key.removePrefix(SettingsStore.UPLOADED_PREFIX)
            val uploaded = settings.uploadedFonts.firstOrNull { it.id == fontId }
            if (uploaded != null) {
                loadCustomFontFile(uploaded.path)?.let { return it }
            }
        }
        if (key == "custom") {
            val legacyPath = settings.customFontPath(slot)
            loadCustomFontFile(legacyPath)?.let { return it }
        }
        return resolvePresetFamily(slot, key)
    }

    val honorificSymbolFont: FontFamily by lazy {
        resolvePresetFamily(FontSlot.ARABIC, "amiri")
    }
}

@Immutable
data class AppFonts(
    val arabic: FontFamily,
    val bangla: FontFamily,
    val english: FontFamily,
    val urdu: FontFamily,
    val activeUi: FontFamily
)

/**
 * Resolves each script's font independently so an Arabic Quran font NEVER overwrites Bangla/English/Urdu
 * and a Bangla/English/Urdu font NEVER corrupts Quranic Arabic glyphs.
 */
fun resolveAppFonts(settings: AppSettings): AppFonts {
    val arabic = FontCatalog.resolveSlotFont(FontSlot.ARABIC, settings)
    val bangla = FontCatalog.resolveSlotFont(FontSlot.BANGLA, settings)
    val english = FontCatalog.resolveSlotFont(FontSlot.ENGLISH, settings)
    val urdu = FontCatalog.resolveSlotFont(FontSlot.URDU, settings)
    val ui = when (settings.language) {
        AppLanguage.BANGLA -> bangla
        AppLanguage.URDU -> urdu
        AppLanguage.ENGLISH -> english
    }
    return AppFonts(
        arabic = arabic,
        bangla = bangla,
        english = english,
        urdu = urdu,
        activeUi = ui
    )
}

fun buildAppTypography(uiFont: FontFamily, isUrdu: Boolean): Typography {
    val bodyBoost = if (isUrdu) 1.44f else 1.32f
    val titleBoost = if (isUrdu) 1.38f else 1.24f
    val labelBoost = if (isUrdu) 1.28f else 1.20f
    return Typography(
        displayLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 44.sp,
            lineHeight = (44 * titleBoost).sp,
            letterSpacing = (-0.3).sp
        ),
        displayMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            lineHeight = (36 * titleBoost).sp,
            letterSpacing = (-0.25).sp
        ),
        displaySmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = (30 * titleBoost).sp,
            letterSpacing = (-0.2).sp
        ),
        headlineLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = (28 * titleBoost).sp,
            letterSpacing = (-0.15).sp
        ),
        headlineMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = (24 * titleBoost).sp,
            letterSpacing = (-0.1).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = (20 * titleBoost).sp
        ),
        titleLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = (18 * titleBoost).sp
        ),
        titleMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = (16 * titleBoost).sp
        ),
        titleSmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = (14 * titleBoost).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Normal,
            fontSize = 15.5.sp,
            lineHeight = (15.5f * bodyBoost).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = (14 * bodyBoost).sp
        ),
        bodySmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = (12 * bodyBoost).sp
        ),
        labelLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = (14 * labelBoost).sp,
            letterSpacing = 0.1.sp
        ),
        labelMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = (12 * labelBoost).sp,
            letterSpacing = 0.15.sp
        ),
        labelSmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = (11 * labelBoost).sp,
            letterSpacing = 0.2.sp
        )
    )
}
