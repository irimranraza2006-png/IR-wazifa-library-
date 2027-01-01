package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalItem
import com.example.i18n.formatDigits
import com.example.ui.components.ArabicAyahWithCircleMarker
import com.example.ui.components.IslamicRichText
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranAyahMedallion
import com.example.ui.components.normalizeQuranSukunForFont
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.contrastOnAccent

@Composable
fun SurahFocusOverlay(
    amal: AmalItem,
    isCompleted: Boolean,
    onToggleComplete: () -> Unit,
    onStepArabicSize: (Float) -> Unit,
    onClose: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val language = settings.wazifaLanguage

    var showTranslations by remember(amal.id, settings.defaultShowTranslation) {
        mutableStateOf(settings.defaultShowTranslation)
    }
    var controlsVisible by remember(amal.id) { mutableStateOf(true) }
    var autoScrollEnabled by remember(amal.id) { mutableStateOf(false) }
    var autoScrollHudVisible by remember(amal.id) { mutableStateOf(false) }
    var autoScrollSpeed by remember(amal.id) { mutableFloatStateOf(1.0f) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(autoScrollEnabled, autoScrollSpeed, amal.id) {
        if (!autoScrollEnabled) return@LaunchedEffect
        var lastNanos = 0L
        while (autoScrollEnabled) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.06f)
                    val deltaPx = dtSec * 44f * autoScrollSpeed
                    coroutineScope.launch {
                        if (listState.canScrollForward) {
                            listState.scrollBy(deltaPx)
                        } else {
                            autoScrollEnabled = false
                        }
                    }
                }
                lastNanos = frameNanos
            }
        }
    }

    BackHandler {
        if (!controlsVisible) {
            controlsVisible = true
        } else {
            onClose()
        }
    }

    LiquidGlassBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Collapsible Focus Mode Sticky Glass Top Bar (1-tap hide for pure distraction-free reading)
                AnimatedVisibility(
                    visible = controlsVisible,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    LiquidGlassCard(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        cornerRadius = 22.dp,
                        strongSurface = true,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onClose,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("focus_mode_back_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = strings.exitFocusMode,
                                        tint = colors.titleText
                                    )
                                }
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    IslamicRichText(
                                        text = amal.title.get(language),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = colors.titleText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f)
                                    ) {
                                        Text(
                                            text = "${formatDigits(amal.ayahs.size, language)} ${strings.totalAyahsSuffix}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = colors.primaryAccent,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        if (!autoScrollHudVisible) {
                                            autoScrollHudVisible = true
                                            autoScrollEnabled = true
                                        } else {
                                            autoScrollEnabled = !autoScrollEnabled
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("focus_autoscroll_btn")
                                ) {
                                    Icon(
                                        imageVector = if (autoScrollEnabled) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (autoScrollEnabled) "Pause auto-scroll" else "Start auto-scroll",
                                        tint = if (autoScrollEnabled) colors.doneAccent else colors.primaryAccent
                                    )
                                }
                                IconButton(
                                    onClick = { showTranslations = !showTranslations },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("focus_toggle_translation")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Translate,
                                        contentDescription = strings.showTranslationInFocus,
                                        tint = if (showTranslations) colors.primaryAccent else colors.mutedText
                                    )
                                }
                                IconButton(
                                    onClick = { controlsVisible = false },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("focus_hide_bars_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Fullscreen,
                                        contentDescription = strings.hideBarsDesc,
                                        tint = colors.primaryAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // Ayah-by-Ayah Distraction-Free Reader (1-tap anywhere toggles chrome visibility)
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            controlsVisible = !controlsVisible
                        },
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = if (autoScrollHudVisible) 84.dp else 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (controlsVisible) {
                        item(key = "focus_hint_pill") {
                            Text(
                                text = strings.focusTapToToggleBars,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    val bismillah = amal.bismillah
                    if (!bismillah.isNullOrBlank() && !com.example.ui.components.isHaizModeActive(settings)) {
                        item(key = "focus_bismillah") {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(colors.arabicSurface)
                                        .border(1.dp, colors.glassBorder, RoundedCornerShape(20.dp))
                                        .padding(vertical = 16.dp, horizontal = 18.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = normalizeQuranSukunForFont(bismillah, settings.arabicFontKey),
                                        fontFamily = fonts.arabic,
                                        fontSize = settings.quranArabicFontSizeSp.coerceIn(18f, 32f).sp,
                                        lineHeight = (settings.quranArabicFontSizeSp.coerceIn(18f, 32f) * maxOf(settings.arabicLineHeightMultiplier, 1.95f)).sp,
                                        color = colors.primaryAccent,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    if (com.example.ui.components.isHaizModeActive(settings)) {
                        item(key = "${amal.id}_haiz_guard") {
                            com.example.ui.components.HaizQuranAdabCard(
                                lang = language,
                                compact = false,
                                onDismissToAllowed = onClose,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    } else if (!showTranslations && amal.ayahs.isNotEmpty()) {
                        item(key = "${amal.id}_continuous_mushaf") {
                            val density = LocalDensity.current
                            val arSizeSp = settings.quranArabicFontSizeSp.coerceIn(18f, 34f)
                            val arLineHeightSp = arSizeSp * maxOf(settings.arabicLineHeightMultiplier, 2.08f)
                            val medallionSizeSp = (arSizeSp * 1.36f).coerceIn(26f, 48f)
                            val placeholderWidthSp = medallionSizeSp * 1.28f
                            val medallionDp = remember(medallionSizeSp, density) {
                                with(density) { (medallionSizeSp * 0.88f).sp.toDp() }
                            }
                            val ringColor = colors.primaryAccent
                            val fillColor = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.09f)
                            val inlineMarkers = remember(amal.ayahs, medallionSizeSp, placeholderWidthSp, medallionDp, ringColor, fillColor) {
                                buildMap<String, InlineTextContent> {
                                    amal.ayahs.forEach { ayah ->
                                        val key = "fc_m_${amal.id}_${ayah.number}"
                                        put(
                                            key,
                                            InlineTextContent(
                                                placeholder = Placeholder(
                                                    width = placeholderWidthSp.sp,
                                                    height = medallionSizeSp.sp,
                                                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                                                )
                                            ) {
                                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                    QuranAyahMedallion(
                                                        numberText = com.example.ui.components.toArabicIndicDigits(ayah.number),
                                                        size = medallionDp,
                                                        ringColor = ringColor,
                                                        fillColor = fillColor,
                                                        textColor = ringColor
                                                    )
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                            val annotatedArabic = remember(amal.ayahs, amal.id, settings.arabicFontKey) {
                                buildAnnotatedString {
                                    amal.ayahs.forEachIndexed { idx, ayah ->
                                        if (idx > 0) append("  ")
                                        append(normalizeQuranSukunForFont(ayah.arabic.trim(), settings.arabicFontKey))
                                        append("\u200F\u00A0")
                                        appendInlineContent("fc_m_${amal.id}_${ayah.number}", "۝")
                                        append("\u00A0\u200F")
                                    }
                                }
                            }
                            SelectionContainer {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = annotatedArabic,
                                        inlineContent = inlineMarkers,
                                        fontFamily = fonts.arabic,
                                        fontSize = arSizeSp.sp,
                                        lineHeight = arLineHeightSp.sp,
                                        color = colors.titleText,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 10.dp)
                                            .testTag("focus_continuous_arabic_text")
                                    )
                                }
                            }
                        }
                    } else {
                        items(amal.ayahs, key = { "${amal.id}_focus_${it.number}" }) { ayah ->
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 22.dp,
                                contentPadding = PaddingValues(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.Start,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        QuranAyahMedallion(
                                            numberText = formatDigits(ayah.number, language),
                                            size = 42.dp
                                        )
                                    }

                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        ArabicAyahWithCircleMarker(
                                            arabicText = ayah.arabic,
                                            ayahNumber = ayah.number,
                                            fontSizeSp = settings.arabicFontSizeSp + 2f,
                                            lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                                            textColor = colors.titleText,
                                            textAlign = TextAlign.Start,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    val tr = ayah.translation.get(language)
                                    if (tr.isNotBlank()) {
                                        IslamicRichText(
                                            text = tr,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontSize = settings.bodyFontSizeSp.sp,
                                                lineHeight = (settings.bodyFontSizeSp * 1.55f).sp
                                            ),
                                            color = colors.bodyText,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "focus_footer_complete") {
                        AnimatedVisibility(visible = controlsVisible) {
                            Column {
                                Spacer(modifier = Modifier.height(6.dp))
                                Button(
                                    onClick = onToggleComplete,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 54.dp)
                                        .testTag("focus_mark_complete_btn"),
                                    shape = RoundedCornerShape(18.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isCompleted) colors.doneAccent else colors.primaryAccent,
                                        contentColor = (if (isCompleted) colors.doneAccent else colors.primaryAccent).contrastOnAccent()
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isCompleted) strings.completedBadge else strings.markDone,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }
                    }
                }
            }

            // Subtle floating restore button when chrome is hidden
            AnimatedVisibility(
                visible = !controlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp)
            ) {
                Surface(
                    onClick = { controlsVisible = true },
                    shape = CircleShape,
                    color = colors.glassSurfaceStrong.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("focus_show_bars_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.FullscreenExit,
                            contentDescription = strings.showBarsDesc,
                            tint = colors.primaryAccent
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = autoScrollHudVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                com.example.ui.components.QuranAutoScrollHud(
                    isRunning = autoScrollEnabled,
                    speed = autoScrollSpeed,
                    fontSizeSp = settings.quranArabicFontSizeSp.coerceIn(16f, 34f).toInt(),
                    onToggleRunning = { autoScrollEnabled = !autoScrollEnabled },
                    onStepSpeed = { delta ->
                        autoScrollSpeed = (autoScrollSpeed + delta).coerceIn(0.5f, 3.0f)
                    },
                    onStepFontSize = onStepArabicSize,
                    onDismiss = {
                        autoScrollEnabled = false
                        autoScrollHudVisible = false
                    },
                    showFontControls = true,
                    testTagPrefix = "focus_autoscroll_hud"
                )
            }
        }
    }
}
