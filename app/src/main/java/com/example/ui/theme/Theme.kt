package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.i18n.AppStrings

val LocalLiquidGlassColors = staticCompositionLocalOf { LightLiquidGlassColors }
val LocalAppFonts = staticCompositionLocalOf { resolveAppFonts(AppSettings()) }
val LocalStrings = staticCompositionLocalOf { AppStrings.forLanguage(AppLanguage.BANGLA) }
val LocalAppSettings = staticCompositionLocalOf { AppSettings() }

private val ShajrahLightColorScheme = lightColorScheme(
    primary = LightPrimaryCyan,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF075985),
    secondary = LightAccentCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1E40AF),
    background = SkyBgTop,
    onBackground = LightTitleInk,
    surface = LightGlassSurfaceStrong,
    onSurface = LightTitleInk,
    surfaceVariant = Color(0xFFEEF5FF),
    onSurfaceVariant = LightBodyInk,
    outline = LightGlassBorder,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val ShajrahDarkColorScheme = darkColorScheme(
    primary = DarkPrimaryCyan,
    onPrimary = Color(0xFF082F49),
    primaryContainer = Color(0xFF0C4A6E),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = DarkAccentCyan,
    onSecondary = Color(0xFF0F172A),
    secondaryContainer = Color(0xFF1E3A8A),
    onSecondaryContainer = Color(0xFFDBEAFE),
    background = NightBgTop,
    onBackground = DarkTitleInk,
    surface = DarkGlassSurfaceStrong,
    onSurface = DarkTitleInk,
    surfaceVariant = Color(0xFF162442),
    onSurfaceVariant = DarkBodyInk,
    outline = DarkGlassBorder,
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

@Composable
fun ShajrahLiquidGlassTheme(
    settings: AppSettings,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val baseDark = when (settings.themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> systemDark
    }
    var nightCheckMinute by remember { mutableLongStateOf(System.currentTimeMillis() / 60_000L) }
    LaunchedEffect(settings.autoNightThemeEnabled) {
        if (settings.autoNightThemeEnabled) {
            while (true) {
                nightCheckMinute = System.currentTimeMillis() / 60_000L
                delay(60_000L)
            }
        }
    }
    val autoNightActive = remember(
        settings.autoNightThemeEnabled,
        settings.prayerCityId,
        settings.gpsLatitude,
        settings.gpsLongitude,
        nightCheckMinute
    ) {
        if (!settings.autoNightThemeEnabled) false
        else {
            val city = com.example.util.PrayerTimeCalculator.cityById(settings.prayerCityId)
            val now = java.util.Calendar.getInstance()
            val times = com.example.util.PrayerTimeCalculator.calculate(
                settings.gpsLatitude ?: city.latitude,
                settings.gpsLongitude ?: city.longitude,
                now
            )
            val nowMins = now.get(java.util.Calendar.HOUR_OF_DAY) * 60 + now.get(java.util.Calendar.MINUTE)
            nowMins >= times.maghribMinutes || nowMins < times.fajrMinutes
        }
    }
    val useDark = when (settings.eyeComfortMode) {
        com.example.data.model.EyeComfortMode.OLED_GLASS -> true
        com.example.data.model.EyeComfortMode.WARM_SEPIA -> baseDark || autoNightActive
        com.example.data.model.EyeComfortMode.OFF -> baseDark || autoNightActive
    }

    val baseGlassColors = when (settings.eyeComfortMode) {
        com.example.data.model.EyeComfortMode.OLED_GLASS -> OledLiquidGlassColors
        com.example.data.model.EyeComfortMode.WARM_SEPIA -> {
            if (useDark) WarmSepiaDarkLiquidGlassColors else WarmSepiaLightLiquidGlassColors
        }
        com.example.data.model.EyeComfortMode.OFF -> {
            if (autoNightActive && !baseDark) WarmSepiaDarkLiquidGlassColors
            else if (useDark) DarkLiquidGlassColors
            else LightLiquidGlassColors
        }
    }
    val glassColors = remember(baseGlassColors, settings.accentPalette) {
        applyAccentPalette(baseGlassColors, settings.accentPalette)
    }
    val m3Scheme = if (useDark) {
        ShajrahDarkColorScheme.copy(
            primary = glassColors.primaryAccent,
            onPrimary = glassColors.primaryAccent.contrastOnAccent(),
            primaryContainer = glassColors.primaryAccent.copy(alpha = 0.24f),
            onPrimaryContainer = glassColors.titleText,
            secondary = glassColors.secondaryAccent,
            onSecondary = glassColors.secondaryAccent.contrastOnAccent(),
            secondaryContainer = glassColors.secondaryAccent.copy(alpha = 0.20f),
            onSecondaryContainer = glassColors.titleText,
            background = glassColors.bgTop,
            surface = glassColors.glassSurfaceStrong,
            surfaceVariant = glassColors.glassSurface,
            onBackground = glassColors.titleText,
            onSurface = glassColors.titleText,
            onSurfaceVariant = glassColors.bodyText,
            outline = glassColors.glassBorder
        )
    } else {
        ShajrahLightColorScheme.copy(
            primary = glassColors.primaryAccent,
            onPrimary = glassColors.primaryAccent.contrastOnAccent(),
            primaryContainer = glassColors.primaryAccent.copy(alpha = 0.14f),
            onPrimaryContainer = glassColors.titleText,
            secondary = glassColors.secondaryAccent,
            onSecondary = glassColors.secondaryAccent.contrastOnAccent(),
            secondaryContainer = glassColors.secondaryAccent.copy(alpha = 0.12f),
            onSecondaryContainer = glassColors.titleText,
            background = glassColors.bgTop,
            surface = glassColors.glassSurfaceStrong,
            surfaceVariant = glassColors.bgMid,
            onBackground = glassColors.titleText,
            onSurface = glassColors.titleText,
            onSurfaceVariant = glassColors.bodyText,
            outline = glassColors.glassBorder
        )
    }
    val fonts = remember(
        settings.language,
        settings.arabicFontKey,
        settings.banglaFontKey,
        settings.englishFontKey,
        settings.urduFontKey,
        settings.customArabicFontPath,
        settings.customBanglaFontPath,
        settings.customEnglishFontPath,
        settings.customUrduFontPath,
        settings.uploadedFonts
    ) {
        resolveAppFonts(settings)
    }
    val typography = remember(fonts.activeUi, settings.language) {
        buildAppTypography(fonts.activeUi, isUrdu = settings.language == AppLanguage.URDU)
    }
    val strings = remember(settings.language) {
        AppStrings.forLanguage(settings.language)
    }
    val layoutDirection = if (settings.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalLiquidGlassColors provides glassColors,
        LocalAppFonts provides fonts,
        LocalStrings provides strings,
        LocalAppSettings provides settings,
        LocalLayoutDirection provides layoutDirection
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = typography
        ) {
            ProvideTextStyle(value = typography.bodyLarge) {
                content()
            }
        }
    }
}
