package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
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
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = LightAccentCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = Color(0xFF78350F),
    background = SkyBgTop,
    onBackground = LightTitleInk,
    surface = LightGlassSurfaceStrong,
    onSurface = LightTitleInk,
    surfaceVariant = Color(0xFFF3EFE6),
    onSurfaceVariant = LightBodyInk,
    outline = LightGlassBorder,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val ShajrahDarkColorScheme = darkColorScheme(
    primary = DarkPrimaryCyan,
    onPrimary = Color(0xFF042F2E),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = DarkAccentCyan,
    onSecondary = Color(0xFF451A03),
    secondaryContainer = Color(0xFF1F3834),
    onSecondaryContainer = Color(0xFFFEF3C7),
    background = NightBgTop,
    onBackground = DarkTitleInk,
    surface = DarkGlassSurfaceStrong,
    onSurface = DarkTitleInk,
    surfaceVariant = Color(0xFF162925),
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
    val useDark = when (settings.themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> systemDark
    }

    val glassColors = if (useDark) DarkLiquidGlassColors else LightLiquidGlassColors
    val m3Scheme = if (useDark) ShajrahDarkColorScheme else ShajrahLightColorScheme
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
            typography = typography,
            content = content
        )
    }
}
