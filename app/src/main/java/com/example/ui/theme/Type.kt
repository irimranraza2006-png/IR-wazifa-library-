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
    @FontRes val resId: Int
)

object FontCatalog {
    val arabicPresets = listOf(
        FontPreset("amiri", "Amiri", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.amiri),
        FontPreset("scheherazade_new", "Scheherazade New", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.scheherazade_new),
        FontPreset("noto_naskh_arabic", "Noto Naskh Arabic", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.noto_naskh_arabic),
        FontPreset("lateef", "Lateef", "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ", R.font.lateef)
    )

    val banglaPresets = listOf(
        FontPreset("hind_siliguri", "Hind Siliguri", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.hind_siliguri),
        FontPreset("noto_sans_bengali", "Noto Sans Bengali", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.noto_sans_bengali),
        FontPreset("noto_serif_bengali", "Noto Serif Bengali", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.noto_serif_bengali),
        FontPreset("baloo_da_2", "Baloo Da 2", "শাজারায়ে আলীয়া কাদেরীয়া রযবীয়া", R.font.baloo_da_2)
    )

    val englishPresets = listOf(
        FontPreset("plus_jakarta_sans", "Plus Jakarta Sans", "Shajra-e-Aaliya Qadiriya", R.font.plus_jakarta_sans),
        FontPreset("inter", "Inter", "Shajra-e-Aaliya Qadiriya", R.font.inter),
        FontPreset("outfit", "Outfit", "Shajra-e-Aaliya Qadiriya", R.font.outfit)
    )

    val urduPresets = listOf(
        FontPreset("noto_nastaliq_urdu", "Noto Nastaliq Urdu", "شجرۂ عالیہ قادریہ رضویہ عطاریہ", R.font.noto_nastaliq_urdu),
        FontPreset("gulzar", "Gulzar", "شجرۂ عالیہ قادریہ رضویہ عطاریہ", R.font.gulzar),
        FontPreset("amiri", "Amiri", "شجرۂ عالیہ قادریہ رضویہ عطاریہ", R.font.amiri)
    )

    fun presetsFor(slot: FontSlot): List<FontPreset> = when (slot) {
        FontSlot.ARABIC -> arabicPresets
        FontSlot.BANGLA -> banglaPresets
        FontSlot.ENGLISH -> englishPresets
        FontSlot.URDU -> urduPresets
    }

    private val customCache = mutableMapOf<String, FontFamily>()
    private val presetCache = mutableMapOf<Int, FontFamily>()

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
        return presetCache.getOrPut(preset.resId) { FontFamily(Font(preset.resId)) }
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
    val lineBoost = if (isUrdu) 1.38f else 1.22f
    return Typography(
        headlineMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = (24 * lineBoost).sp
        ),
        headlineSmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = (20 * lineBoost).sp
        ),
        titleLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = (18 * lineBoost).sp
        ),
        titleMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = (16 * lineBoost).sp
        ),
        titleSmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = (14 * lineBoost).sp
        ),
        bodyLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = (16 * lineBoost).sp
        ),
        bodyMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = (14 * lineBoost).sp
        ),
        bodySmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = (12 * lineBoost).sp
        ),
        labelLarge = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = (14 * lineBoost).sp
        ),
        labelMedium = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = (12 * lineBoost).sp
        ),
        labelSmall = TextStyle(
            fontFamily = uiFont,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = (11 * lineBoost).sp
        )
    )
}
