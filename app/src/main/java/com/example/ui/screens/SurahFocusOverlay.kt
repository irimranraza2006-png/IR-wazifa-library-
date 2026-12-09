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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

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
    val language = settings.language

    var showTranslations by remember(amal.id, settings.defaultShowTranslation) {
        mutableStateOf(settings.defaultShowTranslation)
    }
    var controlsVisible by remember(amal.id) { mutableStateOf(true) }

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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = amal.title.get(language),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatDigits(amal.ayahs.size, language)} ${strings.totalAyahsSuffix}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Surface(
                                    onClick = { onStepArabicSize(-2f) },
                                    shape = CircleShape,
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("focus_font_minus")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "A-",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { onStepArabicSize(2f) },
                                    shape = CircleShape,
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("focus_font_plus")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "A+",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { showTranslations = !showTranslations },
                                    modifier = Modifier
                                        .size(42.dp)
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
                                        .size(42.dp)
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
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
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
                    if (!bismillah.isNullOrBlank()) {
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
                                        text = bismillah,
                                        fontFamily = fonts.arabic,
                                        fontSize = (settings.arabicFontSizeSp + 2f).sp,
                                        lineHeight = ((settings.arabicFontSizeSp + 2f) * settings.arabicLineHeightMultiplier).sp,
                                        color = colors.primaryAccent,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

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
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f))
                                            .border(1.dp, colors.primaryAccent.copy(alpha = 0.45f), CircleShape)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${strings.ayahLabel} ${formatDigits(ayah.number, language)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = ayah.arabic,
                                        fontFamily = fonts.arabic,
                                        fontSize = (settings.arabicFontSizeSp + 2f).sp,
                                        lineHeight = ((settings.arabicFontSizeSp + 2f) * settings.arabicLineHeightMultiplier).sp,
                                        color = colors.titleText,
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                if (showTranslations) {
                                    val tr = ayah.translation.get(language)
                                    if (tr.isNotBlank()) {
                                        Text(
                                            text = tr,
                                            fontSize = settings.bodyFontSizeSp.sp,
                                            lineHeight = (settings.bodyFontSizeSp * 1.55f).sp,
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
                                        contentColor = Color.White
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
        }
    }
}
