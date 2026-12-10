package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Editorial Warm Ivory & Emerald (Light Mode — Serene, Book-like, WCAG-AAA)
val SkyBgTop = Color(0xFFFAF8F3)
val SkyBgMid = Color(0xFFF5F1E8)
val SkyBgBottom = Color(0xFFEEE8DC)

val LightGlassSurface = Color(0xFCFFFFFF)         // Clean alabaster card
val LightGlassSurfaceStrong = Color(0xFFFFFFFF)   // Crisp paper surface
val LightGlassBorder = Color(0xFFE3DCCE)          // Subtle warm parchment border
val LightGlassHighlight = Color(0x80FFFFFF)       // Gentle soft top edge
val LightPrimaryCyan = Color(0xFF0F5132)          // Deep Emerald Green (high contrast)
val LightAccentCyan = Color(0xFFB7791F)           // Warm Antique Gold
val LightTitleInk = Color(0xFF111827)             // Crisp Charcoal Ink
val LightBodyInk = Color(0xFF2D3748)              // Deep Slate Body
val LightMutedInk = Color(0xFF5A6577)             // Refined Muted Ink
val LightArabicBoxBg = Color(0xFFF6F3EB)          // Soft Parchment Arabic panel
val LightEmeraldDone = Color(0xFF0F766E)          // Deep Teal-Emerald Done
val LightGlowOrb1 = Color(0x0D0F5132)
val LightGlowOrb2 = Color(0x0BB7791F)
val LightGlowOrb3 = Color(0x080F766E)

// Obsidian Night-Green & Sage Emerald (Dark Mode — Eye-friendly, High Contrast)
val NightBgTop = Color(0xFF07110F)
val NightBgMid = Color(0xFF0B1916)
val NightBgBottom = Color(0xFF0E201C)

val DarkGlassSurface = Color(0xF012221F)          // Deep calm night-green card
val DarkGlassSurfaceStrong = Color(0xFA162925)    // Elevated slate-emerald surface
val DarkGlassBorder = Color(0xFF243D37)           // Crisp subtle emerald-slate border
val DarkGlassHighlight = Color(0x1F34D399)        // Very soft top edge gleam
val DarkPrimaryCyan = Color(0xFF34D399)           // Luminous Sage Emerald (AAA on dark)
val DarkAccentCyan = Color(0xFFFBBF24)            // Warm Gold Accent
val DarkTitleInk = Color(0xFFF3F4F6)              // Soft Ivory White
val DarkBodyInk = Color(0xFFD1D5DB)               // Crisp Light Gray
val DarkMutedInk = Color(0xFF9CA3AF)              // Balanced Slate Gray
val DarkArabicBoxBg = Color(0xFF0D1B18)           // Quiet deep night-green Arabic panel
val DarkEmeraldDone = Color(0xFF2DD4BF)           // Mint Teal Done
val DarkGlowOrb1 = Color(0x12059669)
val DarkGlowOrb2 = Color(0x0DFBBF24)
val DarkGlowOrb3 = Color(0x0A10B981)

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
    navBarActivePill = Color(0x1F0F5132),
    shadowColor = Color(0x140F5132)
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
    navBarSurface = Color(0xF510201D),
    navBarActivePill = Color(0x2634D399),
    shadowColor = Color(0x55000000)
)
