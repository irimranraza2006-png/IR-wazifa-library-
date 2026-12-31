package com.example.ui.components

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalItem
import com.example.data.model.AmalProgress
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.util.AmalStepHelper
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private const val PREF_FLOATING_TASBIH = "floating_tasbih_position_prefs"
private const val KEY_OFFSET_X = "offset_x_px"
private const val KEY_OFFSET_Y = "offset_y_px"

/**
 * Freely draggable, non-blocking floating Tasbih counter orb.
 * - Supports full 2D dragging anywhere on screen (persisted across amal switches & sessions).
 * - Supports multi-step amals (e.g., 4 surahs/duas inside one card) with auto step reset.
 * - Never vanishes upon completion; auto-advances to the next incomplete sibling amal cleanly.
 */
@Composable
fun FloatingThumbTasbihCounter(
    amal: AmalItem,
    progress: AmalProgress?,
    onUpdateCount: (count: Int, target: Int) -> Unit,
    onExpandSheet: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    siblingAmals: List<AmalItem> = emptyList(),
    progressMap: Map<String, AmalProgress> = emptyMap(),
    onSwitchAmal: ((AmalItem) -> Unit)? = null,
    containerWidth: Dp = 360.dp,
    containerHeight: Dp = 760.dp
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val language = settings.language
    val context = LocalContext.current
    val density = LocalDensity.current

    val stepSpecs = remember(amal.id, language) {
        AmalStepHelper.resolveSteps(amal, language)
    }
    val isMultiStep = stepSpecs.size > 1

    val initialTarget = remember(amal.id, isMultiStep, progress?.targetCount) {
        if (isMultiStep) {
            stepSpecs.sumOf { it.target }.coerceAtLeast(1)
        } else {
            progress?.targetCount?.takeIf { it > 0 }
                ?: amal.counterPresets.firstOrNull()?.target
                ?: amal.countTarget.coerceAtLeast(1)
        }
    }

    var targetCount by remember(amal.id, isMultiStep, initialTarget) { mutableIntStateOf(initialTarget) }
    var currentCount by remember(amal.id, progress?.currentCount) {
        mutableIntStateOf(progress?.currentCount ?: 0)
    }
    var showTools by remember { mutableStateOf(false) }

    // Global persisted 2D drag position (does NOT reset when switching amals!)
    val prefs = remember(context) {
        context.getSharedPreferences(PREF_FLOATING_TASBIH, Context.MODE_PRIVATE)
    }
    val minX = remember(containerWidth, density) {
        with(density) { -(containerWidth - 130.dp).coerceAtLeast(120.dp).toPx() }
    }
    val maxX = remember(density) { with(density) { 8.dp.toPx() } }
    val minY = remember(containerHeight, density) {
        with(density) { -(containerHeight - 210.dp).coerceAtLeast(180.dp).toPx() }
    }
    val maxY = remember(density) { with(density) { 8.dp.toPx() } }

    var offsetXPx by remember {
        mutableFloatStateOf(prefs.getFloat(KEY_OFFSET_X, 0f).coerceIn(minX, maxX))
    }
    var offsetYPx by remember {
        mutableFloatStateOf(prefs.getFloat(KEY_OFFSET_Y, 0f).coerceIn(minY, maxY))
    }

    LaunchedEffect(minX, maxX, minY, maxY) {
        offsetXPx = offsetXPx.coerceIn(minX, maxX)
        offsetYPx = offsetYPx.coerceIn(minY, maxY)
    }

    fun persistPosition() {
        prefs.edit()
            .putFloat(KEY_OFFSET_X, offsetXPx)
            .putFloat(KEY_OFFSET_Y, offsetYPx)
            .apply()
    }

    var justCompletedAll by remember(amal.id) { mutableStateOf(false) }
    var stepFlashDone by remember(amal.id) { mutableStateOf(false) }

    val activeStepState = remember(stepSpecs, currentCount) {
        if (isMultiStep) AmalStepHelper.computeState(stepSpecs, currentCount) else null
    }
    val reached = currentCount >= targetCount

    val displayCount = when {
        isMultiStep && activeStepState != null && !reached -> activeStepState.activeStepCurrent
        isMultiStep && activeStepState != null && reached -> activeStepState.activeStepTarget
        else -> currentCount.coerceAtMost(targetCount)
    }
    val displayTarget = when {
        isMultiStep && activeStepState != null -> activeStepState.activeStepTarget.coerceAtLeast(1)
        else -> targetCount.coerceAtLeast(1)
    }
    val ratio = (displayCount.toFloat() / displayTarget.toFloat()).coerceIn(0f, 1f)

    val currentIdx = remember(amal.id, siblingAmals) {
        siblingAmals.indexOfFirst { it.id == amal.id }
    }
    val canSwitchAmals = siblingAmals.size > 1 && currentIdx >= 0 && onSwitchAmal != null
    val prevSibling = if (canSwitchAmals && currentIdx > 0) siblingAmals[currentIdx - 1] else null
    val nextSibling = if (canSwitchAmals && currentIdx < siblingAmals.lastIndex) siblingAmals[currentIdx + 1] else null

    // Brief visual pulse when completing a single step inside a multi-step card
    LaunchedEffect(stepFlashDone) {
        if (stepFlashDone) {
            delay(420L)
            stepFlashDone = false
        }
    }

    // NEVER dismiss on completion! Instead auto-advance to the next incomplete sibling amal
    // and reset cleanly so the counter always stays available.
    LaunchedEffect(justCompletedAll, amal.id) {
        if (justCompletedAll) {
            delay(600L)
            justCompletedAll = false
            if (canSwitchAmals) {
                val nextIncomplete = ((currentIdx + 1)..siblingAmals.lastIndex)
                    .map { siblingAmals[it] }
                    .firstOrNull { sib -> progressMap[sib.id]?.completed != true }
                    ?: (0 until currentIdx)
                        .map { siblingAmals[it] }
                        .firstOrNull { sib -> progressMap[sib.id]?.completed != true }
                if (nextIncomplete != null) {
                    onSwitchAmal?.invoke(nextIncomplete)
                }
            }
        }
    }

    fun handleIncrement() {
        if (currentCount >= targetCount) return
        val prevState = activeStepState
        val next = if (isMultiStep) {
            AmalStepHelper.incrementStepCumulative(stepSpecs, currentCount)
        } else {
            (currentCount + 1).coerceAtMost(targetCount)
        }
        currentCount = next
        onUpdateCount(next, targetCount)

        val isComplete = next >= targetCount
        val nextState = if (isMultiStep) AmalStepHelper.computeState(stepSpecs, next) else null
        val stepFinished = prevState != null && nextState != null && !isComplete &&
            nextState.activeStepIndex > prevState.activeStepIndex

        if (stepFinished) {
            stepFlashDone = true
        }
        if (settings.hapticEnabled) {
            val isMilestone = !isComplete && (stepFinished || (displayTarget >= 50 && (displayCount + 1) % 33 == 0))
            performHapticTap(context, isComplete = isComplete, isMilestone = isMilestone)
        }
        if (isComplete) {
            justCompletedAll = true
        }
    }

    fun handleDecrement() {
        if (currentCount > 0) {
            val next = currentCount - 1
            currentCount = next
            justCompletedAll = false
            stepFlashDone = false
            onUpdateCount(next, targetCount)
        }
    }

    fun handleReset() {
        currentCount = 0
        justCompletedAll = false
        stepFlashDone = false
        onUpdateCount(0, targetCount)
    }

    val tapInteraction = remember { MutableInteractionSource() }
    val isPressed by tapInteraction.collectIsPressedAsState()
    val orbScale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else if (stepFlashDone) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "thumb_orb_scale"
    )

    val accent = when {
        reached || stepFlashDone -> colors.doneAccent
        else -> colors.primaryAccent
    }

    // Force LTR layout direction for the floating dock so offsets map consistently to physical screen coords
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .navigationBarsPadding()
                .padding(end = 14.dp, bottom = 22.dp)
                .offset { IntOffset(offsetXPx.roundToInt(), offsetYPx.roundToInt()) }
                .pointerInput(minX, maxX, minY, maxY) {
                    detectDragGestures(
                        onDragEnd = { persistPosition() },
                        onDragCancel = { persistPosition() }
                    ) { change, dragAmount ->
                        change.consume()
                        offsetXPx = (offsetXPx + dragAmount.x).coerceIn(minX, maxX)
                        offsetYPx = (offsetYPx + dragAmount.y).coerceIn(minY, maxY)
                    }
                }
                .testTag("floating_thumb_tasbih"),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Optional collapsible mini utility bar (-1, Reset, Preset cycle, Prev/Next amal, Expand)
            AnimatedVisibility(
                visible = showTools,
                enter = fadeIn() + scaleIn(initialScale = 0.88f),
                exit = fadeOut() + scaleOut(targetScale = 0.88f)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    shadowElevation = if (colors.isDark) 10.dp else 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 240.dp)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isMultiStep && activeStepState != null) {
                                "${amal.title.get(language)} • ${activeStepState.activeStep.label}"
                            } else {
                                amal.title.get(language)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (!isMultiStep && amal.counterPresets.isNotEmpty()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                amal.counterPresets.take(3).forEachIndexed { idx, preset ->
                                    val isSel = targetCount == preset.target
                                    Surface(
                                        onClick = {
                                            targetCount = preset.target.coerceAtLeast(1)
                                            currentCount = 0
                                            justCompletedAll = false
                                            onUpdateCount(0, targetCount)
                                        },
                                        shape = CircleShape,
                                        color = if (isSel) accent.copy(alpha = 0.16f) else colors.glassSurface,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSel) accent.copy(alpha = 0.6f) else colors.glassBorder
                                        ),
                                        modifier = Modifier.testTag("thumb_preset_$idx")
                                    ) {
                                        Text(
                                            text = formatDigits(preset.target, language),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSel) accent else colors.bodyText,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (canSwitchAmals && prevSibling != null) {
                                MiniThumbActionChip(
                                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = if (language == AppLanguage.ENGLISH) "Previous Amal" else "পূর্ববর্তী আমল",
                                    tint = colors.primaryAccent,
                                    onClick = { onSwitchAmal?.invoke(prevSibling) },
                                    testTag = "thumb_prev_amal_btn"
                                )
                            }
                            MiniThumbActionChip(
                                icon = Icons.Filled.Remove,
                                contentDescription = strings.minusOne,
                                tint = colors.bodyText,
                                onClick = ::handleDecrement,
                                testTag = "thumb_minus_btn"
                            )
                            MiniThumbActionChip(
                                icon = Icons.Filled.Refresh,
                                contentDescription = strings.reset,
                                tint = colors.bodyText,
                                onClick = ::handleReset,
                                testTag = "thumb_reset_btn"
                            )
                            MiniThumbActionChip(
                                icon = Icons.Filled.OpenInFull,
                                contentDescription = strings.fullScreenCounterBtn,
                                tint = colors.primaryAccent,
                                onClick = onExpandSheet,
                                testTag = "thumb_expand_btn"
                            )
                            if (canSwitchAmals && nextSibling != null) {
                                MiniThumbActionChip(
                                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = if (language == AppLanguage.ENGLISH) "Next Amal" else "পরবর্তী আমল",
                                    tint = colors.primaryAccent,
                                    onClick = { onSwitchAmal?.invoke(nextSibling) },
                                    testTag = "thumb_next_amal_btn"
                                )
                            }
                        }
                    }
                }
            }

            // Compact step badge when counting a multi-step amal card (e.g., 4 surahs/duas inside 1 card)
            if (isMultiStep && activeStepState != null) {
                Surface(
                    shape = CircleShape,
                    color = accent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                    border = BorderStroke(0.9.dp, accent.copy(alpha = 0.55f)),
                    shadowElevation = 4.dp,
                    modifier = Modifier.testTag("floating_thumb_step_badge")
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "ধাপ ${formatDigits(activeStepState.activeStepIndex + 1, language)}/${formatDigits(activeStepState.steps.size, language)}"
                            AppLanguage.URDU -> "مرحلہ ${formatDigits(activeStepState.activeStepIndex + 1, language)}/${formatDigits(activeStepState.steps.size, language)}"
                            AppLanguage.ENGLISH -> "Step ${activeStepState.activeStepIndex + 1}/${activeStepState.steps.size}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Slim floating control strip: 2D Drag Handle + Tools toggle + Close
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.glassSurfaceStrong.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, colors.glassBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .pointerInput(minX, maxX, minY, maxY) {
                            detectDragGestures(
                                onDragEnd = { persistPosition() },
                                onDragCancel = { persistPosition() }
                            ) { change, dragAmount ->
                                change.consume()
                                offsetXPx = (offsetXPx + dragAmount.x).coerceIn(minX, maxX)
                                offsetYPx = (offsetYPx + dragAmount.y).coerceIn(minY, maxY)
                            }
                        }
                        .testTag("thumb_drag_handle")
                ) {
                    Box(
                        modifier = Modifier.size(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DragIndicator,
                            contentDescription = when (language) {
                                AppLanguage.BANGLA -> "যেকোনো জায়গায় সরান"
                                AppLanguage.URDU -> "کہیں بھی لے جائیں"
                                AppLanguage.ENGLISH -> "Drag anywhere"
                            },
                            tint = colors.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    onClick = { showTools = !showTools },
                    shape = CircleShape,
                    color = if (showTools) accent.copy(alpha = 0.20f) else colors.glassSurfaceStrong.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, if (showTools) accent.copy(alpha = 0.65f) else colors.glassBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("thumb_tools_toggle")
                ) {
                    Box(
                        modifier = Modifier.size(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = strings.tasbihTitle,
                            tint = if (showTools) accent else colors.bodyText,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = colors.glassSurfaceStrong.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, colors.glassBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("thumb_close_btn")
                ) {
                    Box(
                        modifier = Modifier.size(36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.close,
                            tint = colors.mutedText,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            // Primary Floating Tap Orb (86.dp — animates smoothly across step resets & amal switches)
            AnimatedContent(
                targetState = "${amal.id}_${activeStepState?.activeStepIndex ?: 0}",
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInHorizontally(tween(220)) { it / 3 }) togetherWith
                        (fadeOut(tween(140)) + slideOutHorizontally(tween(180)) { -it / 3 })
                },
                label = "floating_orb_slide"
            ) { _ ->
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .graphicsLayer {
                            scaleX = orbScale
                            scaleY = orbScale
                        }
                        .shadow(
                            elevation = if (colors.isDark) 14.dp else 10.dp,
                            shape = CircleShape,
                            ambientColor = accent.copy(alpha = 0.35f),
                            spotColor = accent.copy(alpha = 0.45f)
                        )
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    colors.glassSurfaceStrong,
                                    accent.copy(alpha = if (colors.isDark) 0.26f else 0.14f)
                                )
                            )
                        )
                        .border(
                            width = 1.25.dp,
                            color = accent.copy(alpha = 0.55f),
                            shape = CircleShape
                        )
                        .clickable(
                            enabled = !reached,
                            interactionSource = tapInteraction,
                            indication = ripple(color = accent),
                            onClick = ::handleIncrement
                        )
                        .testTag("floating_thumb_tap_orb"),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressRing(
                        progress = if (stepFlashDone) 1f else ratio,
                        strokeWidth = 5.5.dp,
                        progressColor = accent,
                        secondaryColor = if (reached || stepFlashDone) colors.doneAccent else colors.secondaryAccent,
                        modifier = Modifier
                            .size(78.dp)
                            .padding(2.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            if (reached || stepFlashDone) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = strings.targetReached,
                                    tint = colors.doneAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = formatDigits(displayCount, language),
                                fontSize = if (displayCount >= 100) 20.sp else 24.sp,
                                lineHeight = 25.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (reached || stepFlashDone) colors.doneAccent else colors.titleText
                            )
                            Text(
                                text = "/${formatDigits(displayTarget, language)}",
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.mutedText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniThumbActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = colors.glassSurface,
        border = BorderStroke(1.dp, colors.glassBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(40.dp)
            .testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
