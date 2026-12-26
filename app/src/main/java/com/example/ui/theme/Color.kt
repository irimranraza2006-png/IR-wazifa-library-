package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

/**
 * Returns a high-contrast foreground color (dark slate or pure white) for text/icons
 * placed directly on top of filled accent buttons, chips, or FABs across all themes.
 */
fun Color.contrastOnAccent(): Color =
    if (luminance() > 0.20f) Color(0xFF0F172A) else Color.White

// Crystal Sky & Royal Cyan-Sapphire Liquid Glass (Light Mode — Pure Crisp Sky-White, Zero Off-White, Zero Green)
val SkyBgTop = Color(0xFFF5F9FF)
val SkyBgMid = Color(0xFFEDF4FF)
val SkyBgBottom = Color(0xFFE4EEFC)

val LightGlassSurface = Color(0xFAFFFFFF)         // Crisp translucent crystal-white glass card
val LightGlassSurfaceStrong = Color(0xFFFFFFFF)   // Pure snow-white elevated surface
val LightGlassBorder = Color(0xFFD6E3F3)          // Crisp ice-blue glass border
val LightGlassHighlight = Color(0x99FFFFFF)       // Luminous specular top edge
val LightPrimaryCyan = Color(0xFF0284C7)          // Royal Sky-Cyan Sapphire (high contrast)
val LightAccentCyan = Color(0xFF2563EB)           // Vibrant Royal Cobalt-Indigo Accent
val LightTitleInk = Color(0xFF0F172A)             // Crisp Deep Navy-Slate Ink
val LightBodyInk = Color(0xFF1E293B)              // Refined Slate Body Ink
val LightMutedInk = Color(0xFF475569)             // Cool Muted Slate
val LightArabicBoxBg = Color(0xFFF0F6FF)          // Pure Ice-Sky Arabic surface
val LightEmeraldDone = Color(0xFF0369A1)          // Deep Ocean Sapphire Done Accent
val LightGlowOrb1 = Color(0x160284C7)
val LightGlowOrb2 = Color(0x122563EB)
val LightGlowOrb3 = Color(0x0E38BDF8)

// Midnight Sapphire-Navy & Luminous Sky-Cyan (Dark Mode — Deep Cosmic Glass, Zero Green)
val NightBgTop = Color(0xFF060B16)
val NightBgMid = Color(0xFF0A1224)
val NightBgBottom = Color(0xFF0E1930)

val DarkGlassSurface = Color(0xF0111D35)          // Deep frosted sapphire-navy glass card
val DarkGlassSurfaceStrong = Color(0xFA162442)    // Elevated midnight sapphire surface
val DarkGlassBorder = Color(0xFF233862)           // Luminous sapphire-slate glass border
val DarkGlassHighlight = Color(0x2438BDF8)        // Cyan specular top edge gleam
val DarkPrimaryCyan = Color(0xFF38BDF8)           // Luminous Crystal Sky-Cyan (AAA on dark)
val DarkAccentCyan = Color(0xFF60A5FA)            // Luminous Royal Azure Accent
val DarkTitleInk = Color(0xFFF8FAFC)              // Pure Ice-White Title Ink
val DarkBodyInk = Color(0xFFE2E8F0)               // Crisp Silver-Slate Body Ink
val DarkMutedInk = Color(0xFFA8B7CB)              // Crisp Muted Silver-Slate (>= 6.5:1 on dark)
val DarkArabicBoxBg = Color(0xFF0C1528)           // Deep midnight sapphire Arabic panel
val DarkEmeraldDone = Color(0xFF22D3EE)           // Electric Cyan Done Accent
val DarkGlowOrb1 = Color(0x180284C7)
val DarkGlowOrb2 = Color(0x143B82F6)
val DarkGlowOrb3 = Color(0x1238BDF8)

@Immutable
data class LiquidGlassColors(
    val isDark: Boolean,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val glassHighlight: Color,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val titleText: Color,
    val bodyText: Color,
    val mutedText: Color,
    val arabicSurface: Color,
    val doneAccent: Color,
    val glowOrb1: Color,
    val glowOrb2: Color,
    val glowOrb3: Color,
    val navBarSurface: Color,
    val navBarActivePill: Color,
    val shadowColor: Color
)

val LightLiquidGlassColors = LiquidGlassColors(
    isDark = false,
    bgTop = SkyBgTop,
    bgMid = SkyBgMid,
    bgBottom = SkyBgBottom,
    glassSurface = LightGlassSurface,
    glassSurfaceStrong = LightGlassSurfaceStrong,
    glassBorder = LightGlassBorder,
    glassHighlight = LightGlassHighlight,
    primaryAccent = LightPrimaryCyan,
    secondaryAccent = LightAccentCyan,
    titleText = LightTitleInk,
    bodyText = LightBodyInk,
    mutedText = LightMutedInk,
    arabicSurface = LightArabicBoxBg,
    doneAccent = LightEmeraldDone,
    glowOrb1 = LightGlowOrb1,
    glowOrb2 = LightGlowOrb2,
    glowOrb3 = LightGlowOrb3,
    navBarSurface = Color(0xF7FFFFFF),
    navBarActivePill = Color(0x1F0284C7),
    shadowColor = Color(0x160284C7)
)

val DarkLiquidGlassColors = LiquidGlassColors(
    isDark = true,
    bgTop = NightBgTop,
    bgMid = NightBgMid,
    bgBottom = NightBgBottom,
    glassSurface = DarkGlassSurface,
    glassSurfaceStrong = DarkGlassSurfaceStrong,
    glassBorder = DarkGlassBorder,
    glassHighlight = DarkGlassHighlight,
    primaryAccent = DarkPrimaryCyan,
    secondaryAccent = DarkAccentCyan,
    titleText = DarkTitleInk,
    bodyText = DarkBodyInk,
    mutedText = DarkMutedInk,
    arabicSurface = DarkArabicBoxBg,
    doneAccent = DarkEmeraldDone,
    glowOrb1 = DarkGlowOrb1,
    glowOrb2 = DarkGlowOrb2,
    glowOrb3 = DarkGlowOrb3,
    navBarSurface = Color(0xF50E182C),
    navBarActivePill = Color(0x2838BDF8),
    shadowColor = Color(0x66000000)
)

// Eye-Comfort Warm Sepia (Light Parchment Glass — eliminates harsh blue light)
val WarmSepiaLightLiquidGlassColors = LiquidGlassColors(
    isDark = false,
    bgTop = Color(0xFFFBF6EC),
    bgMid = Color(0xFFF6EFE0),
    bgBottom = Color(0xFFEFE6D2),
    glassSurface = Color(0xF7FFFDF7),
    glassSurfaceStrong = Color(0xFFFFFEF9),
    glassBorder = Color(0xFFE2D3B5),
    glassHighlight = Color(0xB3FFFFFF),
    primaryAccent = Color(0xFF9A5B13),
    secondaryAccent = Color(0xFFB46917),
    titleText = Color(0xFF2B1D0E),
    bodyText = Color(0xFF43301B),
    mutedText = Color(0xFF6B5338),
    arabicSurface = Color(0xFFF5ECD9),
    doneAccent = Color(0xFF8C5312),
    glowOrb1 = Color(0x16B46917),
    glowOrb2 = Color(0x12D97706),
    glowOrb3 = Color(0x0EF59E0B),
    navBarSurface = Color(0xF7FFFDF7),
    navBarActivePill = Color(0x24B46917),
    shadowColor = Color(0x1A784812)
)

// Eye-Comfort Warm Sepia (Night Warm Amber Glass — cozy low-blue-light night reading)
val WarmSepiaDarkLiquidGlassColors = LiquidGlassColors(
    isDark = true,
    bgTop = Color(0xFF14100B),
    bgMid = Color(0xFF1B150E),
    bgBottom = Color(0xFF221A11),
    glassSurface = Color(0xF0251C13),
    glassSurfaceStrong = Color(0xFA2D2217),
    glassBorder = Color(0xFF4A3825),
    glassHighlight = Color(0x2EF59E0B),
    primaryAccent = Color(0xFFF5B041),
    secondaryAccent = Color(0xFFFBBF24),
    titleText = Color(0xFFFDF6E9),
    bodyText = Color(0xFFEADBC4),
    mutedText = Color(0xFFB8A284),
    arabicSurface = Color(0xFF1C150E),
    doneAccent = Color(0xFFF5B041),
    glowOrb1 = Color(0x18D97706),
    glowOrb2 = Color(0x14F59E0B),
    glowOrb3 = Color(0x10FBBF24),
    navBarSurface = Color(0xF5211910),
    navBarActivePill = Color(0x28F5B041),
    shadowColor = Color(0x77000000)
)

// Eye-Comfort OLED Pure Black Glass (True #000000 pitch-black background with translucent dark crystal glass)
val OledLiquidGlassColors = LiquidGlassColors(
    isDark = true,
    bgTop = Color(0xFF000000),
    bgMid = Color(0xFF020409),
    bgBottom = Color(0xFF040812),
    glassSurface = Color(0xEC0A101D),
    glassSurfaceStrong = Color(0xF80F1728),
    glassBorder = Color(0xFF1E3254),
    glassHighlight = Color(0x2A38BDF8),
    primaryAccent = Color(0xFF38BDF8),
    secondaryAccent = Color(0xFF60A5FA),
    titleText = Color(0xFFF1F5F9),
    bodyText = Color(0xFFCBD5E1),
    mutedText = Color(0xFF9FB0C7),
    arabicSurface = Color(0xFF060A13),
    doneAccent = Color(0xFF22D3EE),
    glowOrb1 = Color(0x120284C7),
    glowOrb2 = Color(0x0E3B82F6),
    glowOrb3 = Color(0x0C38BDF8),
    navBarSurface = Color(0xF5080D18),
    navBarActivePill = Color(0x2A38BDF8),
    shadowColor = Color(0x88000000)
)

fun applyAccentPalette(
    base: LiquidGlassColors,
    palette: com.example.data.model.AppAccentPalette
): LiquidGlassColors {
    if (palette == com.example.data.model.AppAccentPalette.SAPPHIRE) return base
    return if (base.isDark) {
        when (palette) {
            com.example.data.model.AppAccentPalette.SAPPHIRE -> base
            com.example.data.model.AppAccentPalette.EMERALD -> base.copy(
                primaryAccent = Color(0xFF34D399),
                secondaryAccent = Color(0xFF10B981),
                doneAccent = Color(0xFF6EE7B7),
                arabicSurface = Color(0xFF081F19),
                navBarSurface = Color(0xF5071B16),
                navBarActivePill = Color(0x2834D399),
                glowOrb1 = Color(0x1610B981),
                glowOrb2 = Color(0x12059669)
            )
            com.example.data.model.AppAccentPalette.TEAL -> base.copy(
                primaryAccent = Color(0xFF2DD4BF),
                secondaryAccent = Color(0xFF14B8A6),
                doneAccent = Color(0xFF5EEAD4),
                arabicSurface = Color(0xFF081D20),
                navBarSurface = Color(0xF507191C),
                navBarActivePill = Color(0x282DD4BF),
                glowOrb1 = Color(0x1614B8A6),
                glowOrb2 = Color(0x120D9488)
            )
            com.example.data.model.AppAccentPalette.GOLD -> base.copy(
                primaryAccent = Color(0xFFFBBF24),
                secondaryAccent = Color(0xFFF59E0B),
                doneAccent = Color(0xFFFCD34D),
                arabicSurface = Color(0xFF1A140B),
                navBarSurface = Color(0xF518120A),
                navBarActivePill = Color(0x28FBBF24),
                glowOrb1 = Color(0x16D97706),
                glowOrb2 = Color(0x12B45309)
            )
            com.example.data.model.AppAccentPalette.ROSE -> base.copy(
                bgTop = Color(0xFF171014),
                bgMid = Color(0xFF1F161B),
                bgBottom = Color(0xFF271B22),
                glassSurface = Color(0xEE261B21),
                glassSurfaceStrong = Color(0xF82E2028),
                glassBorder = Color(0xFF563B46),
                glassHighlight = Color(0x28DDA0B2),
                primaryAccent = Color(0xFFDDA0B2),
                secondaryAccent = Color(0xFFC0788D),
                titleText = Color(0xFFFAF3F5),
                bodyText = Color(0xFFEBDAE0),
                mutedText = Color(0xFFC1A1AD),
                arabicSurface = Color(0xFF1E1419),
                doneAccent = Color(0xFFE7BAC8),
                navBarSurface = Color(0xF51D1318),
                navBarActivePill = Color(0x28DDA0B2),
                glowOrb1 = Color(0x16C0788D),
                glowOrb2 = Color(0x12984B62),
                glowOrb3 = Color(0x0DDDA0B2)
            )
        }
    } else {
        when (palette) {
            com.example.data.model.AppAccentPalette.SAPPHIRE -> base
            com.example.data.model.AppAccentPalette.EMERALD -> base.copy(
                primaryAccent = Color(0xFF047857),
                secondaryAccent = Color(0xFF059669),
                doneAccent = Color(0xFF065F46),
                arabicSurface = Color(0xFFECFDF5),
                navBarActivePill = Color(0x1F047857),
                glowOrb1 = Color(0x14047857),
                glowOrb2 = Color(0x1010B981),
                shadowColor = Color(0x16047857)
            )
            com.example.data.model.AppAccentPalette.TEAL -> base.copy(
                primaryAccent = Color(0xFF0F766E),
                secondaryAccent = Color(0xFF0D9488),
                doneAccent = Color(0xFF115E59),
                arabicSurface = Color(0xFFF0FDFA),
                navBarActivePill = Color(0x1F0F766E),
                glowOrb1 = Color(0x140F766E),
                glowOrb2 = Color(0x1014B8A6),
                shadowColor = Color(0x160F766E)
            )
            com.example.data.model.AppAccentPalette.GOLD -> base.copy(
                primaryAccent = Color(0xFFA16207),
                secondaryAccent = Color(0xFFB45309),
                doneAccent = Color(0xFF854D0E),
                arabicSurface = Color(0xFFFFFBEB),
                navBarActivePill = Color(0x1FA16207),
                glowOrb1 = Color(0x14A16207),
                glowOrb2 = Color(0x10D97706),
                shadowColor = Color(0x16A16207)
            )
            com.example.data.model.AppAccentPalette.ROSE -> base.copy(
                bgTop = Color(0xFFFDF9FA),
                bgMid = Color(0xFFF9F1F3),
                bgBottom = Color(0xFFF4E8EC),
                glassSurface = Color(0xF6FEFAFB),
                glassSurfaceStrong = Color(0xFFFFFCFD),
                glassBorder = Color(0xFFE4CBD3),
                primaryAccent = Color(0xFF984B62),
                secondaryAccent = Color(0xFFAE6077),
                titleText = Color(0xFF2B1820),
                bodyText = Color(0xFF472C37),
                mutedText = Color(0xFF7A5664),
                arabicSurface = Color(0xFFFAF2F5),
                doneAccent = Color(0xFF7D3A4E),
                navBarSurface = Color(0xF7FEFAFB),
                navBarActivePill = Color(0x1F984B62),
                glowOrb1 = Color(0x14AE6077),
                glowOrb2 = Color(0x10DDA0B2),
                glowOrb3 = Color(0x0C984B62),
                shadowColor = Color(0x14984B62)
            )
        }
    }
}

