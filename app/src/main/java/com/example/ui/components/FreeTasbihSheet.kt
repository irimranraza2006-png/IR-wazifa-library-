package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ripple
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import com.example.util.TasbihVolumeBus
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.LocalizedText
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

data class FreeDhikrPreset(
    val arabic: String,
    val label: LocalizedText
)

val FREE_DHIKR_PRESETS: List<FreeDhikrPreset> = listOf(
    FreeDhikrPreset(
        arabic = "سُبْحَانَ اللَّهِ",
        label = LocalizedText(bn = "সুবহানাল্লাহ", ur = "سبحان اللہ", en = "SubhanAllah")
    ),
    FreeDhikrPreset(
        arabic = "الْحَمْدُ لِلَّهِ",
        label = LocalizedText(bn = "আলহামদুলিল্লাহ", ur = "الحمد للہ", en = "Alhamdulillah")
    ),
    FreeDhikrPreset(
        arabic = "اللَّهُ أَكْبَرُ",
        label = LocalizedText(bn = "আল্লাহু আকবার", ur = "اللہ اکبر", en = "Allahu Akbar")
    ),
    FreeDhikrPreset(
        arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ",
        label = LocalizedText(bn = "আস্তাগফিরুল্লাহ", ur = "استغفر اللہ", en = "Astaghfirullah")
    ),
    FreeDhikrPreset(
        arabic = "صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ",
        label = LocalizedText(bn = "দরুদ শরীফ", ur = "درود شریف", en = "Durood Sharif")
    ),
    FreeDhikrPreset(
        arabic = "لَا إِلٰهَ إِلَّا اللَّهُ",
        label = LocalizedText(bn = "লা ইলাহা ইল্লাল্লাহ", ur = "لا الہ الا اللہ", en = "La ilaha illallah")
    )
)

private val FREE_TASBIH_TARGETS = listOf(33, 99, 100, 1000, 0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeTasbihSheet(
    count: Int,
    target: Int,
    dhikrIndex: Int,
    onUpdateState: (count: Int, target: Int, dhikrIndex: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val haptic = LocalHapticFeedback.current
    val lang = settings.language

    val safeIndex = dhikrIndex.coerceIn(0, FREE_DHIKR_PRESETS.lastIndex)
    val activeDhikr = FREE_DHIKR_PRESETS[safeIndex]
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val targetReached = target > 0 && count >= target

    val rawProgress = if (target > 0) (count.toFloat() / target.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(220),
        label = "free_tasbih_ring"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val circleScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "free_tasbih_scale"
    )

    var fatimiAutoMode by remember { mutableStateOf(false) }

    val latestCount by rememberUpdatedState(count)
    val latestTarget by rememberUpdatedState(target)
    val latestIndex by rememberUpdatedState(safeIndex)
    val latestFatimi by rememberUpdatedState(fatimiAutoMode)

    fun performIncrement() {
        val curCount = latestCount
        val curTarget = latestTarget
        val curIdx = latestIndex
        val next = curCount + 1

        if (latestFatimi && curIdx in 0..2) {
            val stageTarget = if (curIdx == 2) 34 else 33
            if (next >= stageTarget) {
                if (settings.hapticEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                if (curIdx < 2) {
                    val nextIdx = curIdx + 1
                    val nextTarget = if (nextIdx == 2) 34 else 33
                    onUpdateState(0, nextTarget, nextIdx)
                } else {
                    onUpdateState(stageTarget, stageTarget, 2)
                }
                return
            }
        }

        if (settings.hapticEnabled) {
            val hitGoal = curTarget > 0 && next == curTarget
            haptic.performHapticFeedback(
                if (hitGoal) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
            )
        }
        onUpdateState(next, curTarget, curIdx)
    }

    DisposableEffect(settings.volumeButtonTasbih) {
        TasbihVolumeBus.setEnabled(settings.volumeButtonTasbih)
        TasbihVolumeBus.setCounterActive(true)
        onDispose { TasbihVolumeBus.setCounterActive(false) }
    }

    LaunchedEffect(Unit) {
        TasbihVolumeBus.incrementEvents.collect {
            performIncrement()
        }
    }

    BackHandler(onBack = onDismiss)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassSurfaceStrong,
        contentColor = colors.titleText,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 22.dp)
                .testTag("free_tasbih_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.freeTasbihTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.freeTasbihSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("free_tasbih_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.close,
                        tint = colors.mutedText
                    )
                }
            }

            // Quick Mode Row: Tasbih-e-Fatimi Auto-Switch (33-33-34) + Volume Key Indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassPillButton(
                    onClick = {
                        fatimiAutoMode = !fatimiAutoMode
                        if (fatimiAutoMode) {
                            onUpdateState(0, 33, 0)
                        }
                    },
                    selected = fatimiAutoMode,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("free_tasbih_fatimi_btn"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoMode,
                        contentDescription = null,
                        tint = if (fatimiAutoMode) colors.primaryAccent else colors.mutedText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "তাসবীহে ফাতেমী (৩৩-৩৩-৩৪)"
                            AppLanguage.URDU -> "تسبیح فاطمی (۳۳-۳۳-۳۴)"
                            AppLanguage.ENGLISH -> "Fatimi Auto (33-33-34)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (fatimiAutoMode) colors.primaryAccent else colors.bodyText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                if (settings.volumeButtonTasbih) {
                    Surface(
                        shape = CircleShape,
                        color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                        border = BorderStroke(0.9.dp, colors.doneAccent.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VolumeUp,
                                contentDescription = null,
                                tint = colors.doneAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "ভলিউম বাটন চালু"
                                    AppLanguage.URDU -> "والیوم بٹن فعال"
                                    AppLanguage.ENGLISH -> "Vol Key On"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.doneAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Dhikr Preset Selector
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(FREE_DHIKR_PRESETS) { idx, preset ->
                    val selected = idx == safeIndex
                    GlassPillButton(
                        onClick = { onUpdateState(count, target, idx) },
                        selected = selected,
                        modifier = Modifier.testTag("free_tasbih_dhikr_$idx"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = preset.label.get(lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.primaryAccent else colors.bodyText,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Active Dhikr Arabic Display
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.arabicSurface,
                border = BorderStroke(1.dp, colors.glassBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = activeDhikr.arabic,
                            fontFamily = fonts.arabic,
                            fontSize = 28.sp,
                            lineHeight = 42.sp,
                            color = colors.titleText,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = activeDhikr.label.get(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Target Selector Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FREE_TASBIH_TARGETS.forEach { presetTarget ->
                    val selected = target == presetTarget
                    val label = if (presetTarget == 0) {
                        strings.freeTasbihUnlimited
                    } else {
                        formatDigits(presetTarget, lang)
                    }
                    GlassPillButton(
                        onClick = { onUpdateState(count, presetTarget, safeIndex) },
                        selected = selected,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("free_tasbih_target_$presetTarget"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) colors.primaryAccent else colors.bodyText,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            // Big Circular Tap Counter
            val ringColor = if (targetReached) colors.doneAccent else colors.primaryAccent
            val trackColor = colors.glassBorder.copy(alpha = 0.65f)
            Box(
                modifier = Modifier
                    .size(216.dp)
                    .graphicsLayer {
                        scaleX = circleScale
                        scaleY = circleScale
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                ringColor.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                                colors.glassSurfaceStrong
                            )
                        )
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(bounded = true, color = ringColor),
                        onClick = { performIncrement() }
                    )
                    .testTag("free_tasbih_tap_circle"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(204.dp)) {
                    val stroke = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke
                    )
                    if (target > 0 && animatedProgress > 0f) {
                        drawArc(
                            color = ringColor,
                            startAngle = -90f,
                            sweepAngle = 360f * animatedProgress,
                            useCenter = false,
                            style = stroke
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (targetReached) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = colors.doneAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Text(
                        text = formatDigits(count, lang),
                        style = MaterialTheme.typography.displayMedium,
                        color = if (targetReached) colors.doneAccent else colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (target > 0) {
                            "/ ${formatDigits(target, lang)}"
                        } else {
                            strings.freeTasbihTapHint
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mutedText
                    )
                }
            }

            // Secondary Controls (-1 and Reset)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassPillButton(
                    onClick = {
                        if (count > 0) {
                            if (settings.hapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                            onUpdateState(count - 1, target, safeIndex)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("free_tasbih_dec_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = null,
                        tint = if (count > 0) colors.titleText else colors.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "-${formatDigits(1, lang)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (count > 0) colors.titleText else colors.mutedText,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                GlassPillButton(
                    onClick = {
                        if (count > 0) {
                            if (settings.hapticEnabled) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            onUpdateState(0, target, safeIndex)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("free_tasbih_reset_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = strings.reset,
                        tint = if (count > 0) colors.primaryAccent else colors.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.reset,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (count > 0) colors.primaryAccent else colors.mutedText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
