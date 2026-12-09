package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Crystal Sky Glass (Light Mode)
val SkyBgTop = Color(0xFFF0F9FF)
val SkyBgMid = Color(0xFFE0F7FA)
val SkyBgBottom = Color(0xFFECFEFF)

val LightGlassSurface = Color(0xC2FFFFFF)         // rgba(255,255,255,0.76)
val LightGlassSurfaceStrong = Color(0xE0FFFFFF)   // rgba(255,255,255,0.88)
val LightGlassBorder = Color(0x400EA5E9)          // rgba(14,165,233,0.25)
val LightGlassHighlight = Color(0xCCFFFFFF)       // top specular gleam
val LightPrimaryCyan = Color(0xFF0284C7)          // Deep Sky Cyan
val LightAccentCyan = Color(0xFF06B6D4)           // Luminous Aqua Cyan
val LightTitleInk = Color(0xFF0F172A)             // Deep Slate Navy (AAA)
val LightBodyInk = Color(0xFF334155)              // Slate 700
val LightMutedInk = Color(0xFF475569)             // Slate 600
val LightArabicBoxBg = Color(0x66E0F2FE)          // Subtle crystal sky tint
val LightEmeraldDone = Color(0xFF0D9488)          // Serene Teal-Emerald
val LightGlowOrb1 = Color(0x4D38BDF8)
val LightGlowOrb2 = Color(0x4522D3EE)
val LightGlowOrb3 = Color(0x380EA5E9)

// Midnight Cyan Glass (Dark Mode)
val NightBgTop = Color(0xFF040B14)
val NightBgMid = Color(0xFF081829)
val NightBgBottom = Color(0xFF061A2B)

val DarkGlassSurface = Color(0xB80C1C2E)          // rgba(12,28,46,0.72)
val DarkGlassSurfaceStrong = Color(0xDE0E233A)    // rgba(14,35,58,0.87)
val DarkGlassBorder = Color(0x3D22D3EE)           // rgba(34,211,238,0.24)
val DarkGlassHighlight = Color(0x40BAE6FD)        // soft icy top gleam
val DarkPrimaryCyan = Color(0xFF22D3EE)           // Luminous Cyan
val DarkAccentCyan = Color(0xFF38BDF8)            // Ice Sky Blue
val DarkTitleInk = Color(0xFFF8FAFC)              // Crisp Snow White
val DarkBodyInk = Color(0xFFCBD5E1)               // Slate 300
val DarkMutedInk = Color(0xFF94A3B8)              // Slate 400
val DarkArabicBoxBg = Color(0x520B2540)           // Deep ocean glass tint
val DarkEmeraldDone = Color(0xFF2DD4BF)           // Bright Mint Teal
val DarkGlowOrb1 = Color(0x3306B6D4)
val DarkGlowOrb2 = Color(0x2B0284C7)
val DarkGlowOrb3 = Color(0x2822D3EE)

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
    navBarSurface = Color(0xDBFFFFFF),
    navBarActivePill = Color(0x290284C7),
    shadowColor = Color(0x1F0284C7)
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
    navBarSurface = Color(0xE00A192A),
    navBarActivePill = Color(0x2E22D3EE),
    shadowColor = Color(0x55000000)
)
