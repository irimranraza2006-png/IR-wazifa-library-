package com.example.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.data.model.AmalItem
import com.example.data.model.AmalProgress
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TasbihCounterSheet(
    amal: AmalItem,
    progress: AmalProgress?,
    onUpdateCount: (count: Int, target: Int) -> Unit,
    onDismiss: () -> Unit,
    siblingAmals: List<AmalItem> = emptyList(),
    onSwitchAmal: ((AmalItem) -> Unit)? = null
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val language = settings.language
    val context = LocalContext.current

    val stepSpecs = remember(amal.id, language) {
        com.example.util.AmalStepHelper.resolveSteps(amal, language)
    }
    val isMultiStep = stepSpecs.size > 1
    val initialTarget = remember(amal.id, isMultiStep) {
        if (isMultiStep) {
            stepSpecs.sumOf { it.target }
        } else {
            progress?.targetCount?.takeIf { it > 0 }
                ?: amal.counterPresets.firstOrNull()?.target
                ?: amal.countTarget.coerceAtLeast(1)
        }
    }

    var selectedPresetIdx by remember(amal.id) {
        val idx = amal.counterPresets.indexOfFirst { it.target == initialTarget }
        mutableIntStateOf(if (idx >= 0) idx else 0)
    }
    var targetCount by remember(amal.id, isMultiStep) { mutableIntStateOf(initialTarget) }
    var currentCount by remember(amal.id, progress?.currentCount) {
        mutableIntStateOf(progress?.currentCount ?: 0)
    }
    var isFullScreenMode by remember(amal.id) { mutableStateOf(false) }
    var stepAdvanceHint by remember(amal.id) { mutableStateOf<String?>(null) }

    val activeStepState = remember(stepSpecs, currentCount) {
        if (isMultiStep) com.example.util.AmalStepHelper.computeState(stepSpecs, currentCount) else null
    }
    val reached = currentCount >= targetCount
    val displayCurrent = if (isMultiStep && activeStepState != null && !reached) {
        activeStepState.activeStepCurrent
    } else if (isMultiStep && activeStepState != null && reached) {
        activeStepState.activeStepTarget
    } else {
        currentCount
    }
    val displayTarget = if (isMultiStep && activeStepState != null) {
        activeStepState.activeStepTarget.coerceAtLeast(1)
    } else {
        targetCount.coerceAtLeast(1)
    }
    val displayRatio = (displayCurrent.toFloat() / displayTarget.toFloat()).coerceIn(0f, 1f)

    fun handleIncrement() {
        if (currentCount >= targetCount) return
        val prevCount = currentCount
        val prevState = activeStepState
        val next = (prevCount + 1).coerceAtMost(targetCount)
        currentCount = next
        onUpdateCount(next, targetCount)

        val isComplete = next == targetCount
        val nextState = if (isMultiStep) com.example.util.AmalStepHelper.computeState(stepSpecs, next) else null
        val stepFinished = prevState != null && nextState != null && !isComplete &&
            nextState.activeStepIndex > prevState.activeStepIndex

        if (stepFinished && prevState != null && nextState != null) {
            stepAdvanceHint = when (language) {
                com.example.data.model.AppLanguage.BANGLA ->
                    "ধাপ ${formatDigits(prevState.activeStepIndex + 1, language)} সম্পন্ন! কাউন্টার রিসেট হয়েছে — এখন ধাপ ${formatDigits(nextState.activeStepIndex + 1, language)} (১ থেকে) শুরু করুন"
                com.example.data.model.AppLanguage.URDU ->
                    "مرحلہ ${formatDigits(prevState.activeStepIndex + 1, language)} مکمل! کاؤنٹر ری سیٹ ہوگیا — اب مرحلہ ${formatDigits(nextState.activeStepIndex + 1, language)} شروع کریں"
                com.example.data.model.AppLanguage.ENGLISH ->
                    "Step ${prevState.activeStepIndex + 1} complete! Counter reset — start Step ${nextState.activeStepIndex + 1} from 1"
            }
        } else if (isComplete || (nextState != null && nextState.activeStepCurrent >= 3)) {
            stepAdvanceHint = null
        }

        if (settings.hapticEnabled) {
            val isMilestone = !isComplete && (stepFinished || (displayTarget >= 50 && (displayCurrent + 1) % 33 == 0))
            performHapticTap(context, isComplete = isComplete, isMilestone = isMilestone)
        }
    }

    fun handleDecrement() {
        if (currentCount > 0) {
            val next = currentCount - 1
            currentCount = next
            stepAdvanceHint = null
            onUpdateCount(next, targetCount)
        }
    }

    fun handleReset() {
        currentCount = 0
        stepAdvanceHint = null
        onUpdateCount(0, targetCount)
    }

    if (isFullScreenMode) {
        val fullTitle = if (isMultiStep && activeStepState != null) {
            "${amal.title.get(language)} • ${activeStepState.activeStep.label}"
        } else {
            amal.title.get(language)
        }
        FullScreenTasbihDialog(
            amalTitle = fullTitle,
            currentCount = displayCurrent,
            targetCount = displayTarget,
            ratio = displayRatio,
            reached = reached,
            onTapIncrement = ::handleIncrement,
            onDecrement = ::handleDecrement,
            onReset = ::handleReset,
            onExitFullScreen = { isFullScreenMode = false }
        )
        return
    }

    val tapInteraction = remember { MutableInteractionSource() }
    val isTapped by tapInteraction.collectIsPressedAsState()
    val bounceScale by animateFloatAsState(
        targetValue = if (isTapped) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "tasbih_tap_bounce"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .statusBarsPadding()
                .padding(top = 40.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.glassSurfaceStrong,
                contentColor = colors.titleText,
                border = BorderStroke(1.dp, colors.glassBorder.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
        val currentIdx = remember(amal.id, siblingAmals) {
            siblingAmals.indexOfFirst { it.id == amal.id }
        }
        val canSwipeAmals = siblingAmals.size > 1 && currentIdx >= 0 && onSwitchAmal != null
        val prevSibling = if (canSwipeAmals && currentIdx > 0) siblingAmals[currentIdx - 1] else null
        val nextSibling = if (canSwipeAmals && currentIdx < siblingAmals.lastIndex) siblingAmals[currentIdx + 1] else null

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (canSwipeAmals) {
                        Modifier.pointerInput(amal.id, siblingAmals) {
                            var dragDelta = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { dragDelta = 0f },
                                onHorizontalDrag = { _, dragAmount -> dragDelta += dragAmount },
                                onDragEnd = {
                                    if (dragDelta < -120f && nextSibling != null) {
                                        onSwitchAmal?.invoke(nextSibling)
                                    } else if (dragDelta > 120f && prevSibling != null) {
                                        onSwitchAmal?.invoke(prevSibling)
                                    }
                                    dragDelta = 0f
                                }
                            )
                        }
                    } else Modifier
                )
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 14.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.tasbihTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = amal.title.get(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tasbih_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.close,
                        tint = colors.mutedText
                    )
                }
            }

            if (canSwipeAmals) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { prevSibling?.let { onSwitchAmal?.invoke(it) } },
                            enabled = prevSibling != null,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tasbih_prev_amal_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = if (language == com.example.data.model.AppLanguage.ENGLISH) "Previous Amal" else "পূর্ববর্তী আমল",
                                tint = if (prevSibling != null) colors.primaryAccent else colors.mutedText.copy(alpha = 0.4f)
                            )
                        }
                        Text(
                            text = when (language) {
                                com.example.data.model.AppLanguage.BANGLA ->
                                    "আমল ${formatDigits(currentIdx + 1, language)} / ${formatDigits(siblingAmals.size, language)}, সোয়াইপ করুন"
                                com.example.data.model.AppLanguage.URDU ->
                                    "عمل ${formatDigits(currentIdx + 1, language)} / ${formatDigits(siblingAmals.size, language)}، سوائپ کریں"
                                com.example.data.model.AppLanguage.ENGLISH ->
                                    "Amal ${currentIdx + 1} / ${siblingAmals.size}, swipe"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(
                            onClick = { nextSibling?.let { onSwitchAmal?.invoke(it) } },
                            enabled = nextSibling != null,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("tasbih_next_amal_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = if (language == com.example.data.model.AppLanguage.ENGLISH) "Next Amal" else "পরবর্তী আমল",
                                tint = if (nextSibling != null) colors.primaryAccent else colors.mutedText.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }

            // Compact scrollable Arabic Dua preview (follows active step in multi-step amals)
            val activeBlockIdx = if (isMultiStep && activeStepState != null && amal.arabicBlocks.size > 1) {
                activeStepState.activeStep.blockIndex
            } else null
            val combinedArabic = remember(amal.id, activeBlockIdx) {
                if (activeBlockIdx != null && activeBlockIdx in amal.arabicBlocks.indices) {
                    amal.arabicBlocks[activeBlockIdx].arabic.trim()
                } else {
                    amal.arabicBlocks.mapNotNull { it.arabic.takeIf(String::isNotBlank) }.joinToString("\n\n")
                }
            }
            if (combinedArabic.isNotBlank()) {
                val fonts = LocalAppFonts.current
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 132.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = colors.arabicSurface,
                    border = BorderStroke(1.dp, colors.glassBorder.copy(alpha = 0.65f))
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = normalizeQuranSukunForFont(combinedArabic, settings.arabicFontKey),
                            fontFamily = fonts.arabic,
                            fontSize = (settings.arabicFontSizeSp - 2f).coerceIn(18f, 28f).sp,
                            lineHeight = ((settings.arabicFontSizeSp - 2f).coerceIn(18f, 28f) * 1.98f).sp,
                            color = colors.titleText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            // Multi-step active step badge OR Optional Presets Selector
            if (isMultiStep && activeStepState != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (language) {
                                    com.example.data.model.AppLanguage.BANGLA ->
                                        "ধাপ ${formatDigits(activeStepState.activeStepIndex + 1, language)}/${formatDigits(activeStepState.steps.size, language)} • ${activeStepState.activeStep.label}"
                                    com.example.data.model.AppLanguage.URDU ->
                                        "مرحلہ ${formatDigits(activeStepState.activeStepIndex + 1, language)}/${formatDigits(activeStepState.steps.size, language)} • ${activeStepState.activeStep.label}"
                                    com.example.data.model.AppLanguage.ENGLISH ->
                                        "Step ${activeStepState.activeStepIndex + 1}/${activeStepState.steps.size} • ${activeStepState.activeStep.label}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatDigits(displayCurrent, language)}/${formatDigits(displayTarget, language)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                AnimatedVisibility(visible = stepAdvanceHint != null) {
                    stepAdvanceHint?.let { hint ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
                            border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tasbih_step_reset_hint")
                        ) {
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.doneAccent,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            } else if (amal.counterPresets.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = strings.selectTargetPreset,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        amal.counterPresets.forEachIndexed { idx, preset ->
                            val selected = idx == selectedPresetIdx
                            GlassPillButton(
                                onClick = {
                                    selectedPresetIdx = idx
                                    targetCount = preset.target.coerceAtLeast(1)
                                    currentCount = 0
                                    onUpdateCount(0, targetCount)
                                },
                                selected = selected,
                                modifier = Modifier.testTag("tasbih_preset_$idx"),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "${preset.label.get(language)} (${formatDigits(preset.target, language)})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) colors.primaryAccent else colors.bodyText,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Completion Banner
            AnimatedVisibility(visible = reached) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.doneAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f))
                        .border(1.dp, colors.doneAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = colors.doneAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.targetReached,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.doneAccent,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Big Circular Tap Zone with Animated Progress Ring
            Box(
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .size(226.dp)
                    .graphicsLayer {
                        scaleX = bounceScale
                        scaleY = bounceScale
                    }
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                (if (reached) colors.doneAccent else colors.primaryAccent)
                                    .copy(alpha = if (colors.isDark) 0.26f else 0.14f),
                                colors.glassSurface
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = (if (reached) colors.doneAccent else colors.primaryAccent).copy(alpha = 0.45f),
                        shape = CircleShape
                    )
                    .clickable(
                        interactionSource = tapInteraction,
                        indication = ripple(color = colors.primaryAccent),
                        onClick = ::handleIncrement
                    )
                    .testTag("tasbih_tap_circle"),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressRing(
                    progress = displayRatio,
                    strokeWidth = 11.dp,
                    progressColor = if (reached) colors.doneAccent else colors.primaryAccent,
                    secondaryColor = if (reached) colors.doneAccent else colors.secondaryAccent,
                    modifier = Modifier
                        .size(210.dp)
                        .padding(4.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = formatDigits(displayCurrent, language),
                            fontSize = 46.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (reached) colors.doneAccent else colors.titleText
                        )
                        Text(
                            text = "/ ${formatDigits(displayTarget, language)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.mutedText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = strings.tapToCount,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent
                            )
                        }
                    }
                }
            }

            // Eyes-Closed Full-Screen Tap Counter Launcher Button
            GlassPillButton(
                onClick = { isFullScreenMode = true },
                selected = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tasbih_fullscreen_btn"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Fullscreen,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.fullScreenCounterBtn,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Bottom Control Buttons (-1 & Reset)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = ::handleDecrement,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("tasbih_minus_btn"),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Remove,
                            contentDescription = null,
                            tint = colors.bodyText,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.minusOne,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.bodyText
                        )
                    }
                }

                Surface(
                    onClick = ::handleReset,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("tasbih_reset_btn"),
                    shape = RoundedCornerShape(18.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.reset,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryAccent
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
            }
        }
    }
}

@Composable
private fun FullScreenTasbihDialog(
    amalTitle: String,
    currentCount: Int,
    targetCount: Int,
    ratio: Float,
    reached: Boolean,
    onTapIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onExitFullScreen: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val language = LocalAppSettings.current.language

    val tapInteraction = remember { MutableInteractionSource() }
    val pressed by tapInteraction.collectIsPressedAsState()
    val pulseScale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "fullscreen_tasbih_pulse"
    )

    Dialog(
        onDismissRequest = onExitFullScreen,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false
        )
    ) {
        // Always keep screen awake during eyes-closed full-screen counting
        val dialogView = LocalView.current
        DisposableEffect(dialogView) {
            val window = (dialogView.parent as? DialogWindowProvider)?.window
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            onDispose {
                window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }

        LiquidGlassBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // Safe top control strip (tucked out of thumb tap area)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassPillButton(
                        onClick = onExitFullScreen,
                        modifier = Modifier.testTag("fullscreen_tasbih_exit_btn"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FullscreenExit,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.exitFullScreenCounter,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            onClick = onDecrement,
                            shape = CircleShape,
                            color = colors.glassSurfaceStrong,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("fullscreen_tasbih_minus")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = strings.minusOne,
                                    tint = colors.bodyText
                                )
                            }
                        }
                        Surface(
                            onClick = onReset,
                            shape = CircleShape,
                            color = colors.glassSurfaceStrong,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("fullscreen_tasbih_reset")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = strings.reset,
                                    tint = colors.primaryAccent
                                )
                            }
                        }
                    }
                }

                // Giant Whole-Screen Eyes-Closed Tap Surface
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = tapInteraction,
                            indication = ripple(color = colors.primaryAccent),
                            onClick = onTapIncrement
                        )
                        .testTag("fullscreen_tasbih_tap_surface")
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Text(
                            text = amalTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Box(
                            modifier = Modifier
                                .size(286.dp)
                                .graphicsLayer {
                                    scaleX = pulseScale
                                    scaleY = pulseScale
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressRing(
                                progress = ratio,
                                strokeWidth = 14.dp,
                                progressColor = if (reached) colors.doneAccent else colors.primaryAccent,
                                secondaryColor = if (reached) colors.doneAccent else colors.secondaryAccent,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = formatDigits(currentCount, language),
                                        fontSize = 66.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (reached) colors.doneAccent else colors.titleText
                                    )
                                    Text(
                                        text = "/ ${formatDigits(targetCount, language)}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = colors.mutedText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (reached) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.doneAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f))
                                    .border(1.dp, colors.doneAccent.copy(alpha = 0.6f), CircleShape)
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.doneAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.targetReached,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.doneAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = strings.fullScreenCounterHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.mutedText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Suppress("DEPRECATION")
internal fun performHapticTap(context: Context, isComplete: Boolean, isMilestone: Boolean = false) {
    runCatching {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = when {
                    isComplete -> VibrationEffect.createWaveform(
                        longArrayOf(0, 120, 80, 220, 80, 320),
                        -1
                    )
                    isMilestone -> VibrationEffect.createWaveform(
                        longArrayOf(0, 45, 45, 55),
                        -1
                    )
                    else -> VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE)
                }
                vibrator.vibrate(effect)
            } else {
                vibrator.vibrate(
                    when {
                        isComplete -> 420L
                        isMilestone -> 85L
                        else -> 18L
                    }
                )
            }
        }
    }
}
