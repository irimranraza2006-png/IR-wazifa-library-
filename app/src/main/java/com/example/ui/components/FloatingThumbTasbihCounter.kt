package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalItem
import com.example.data.model.AmalProgress
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlin.math.roundToInt

/**
 * Compact, non-blocking floating Tasbih counter docked at the bottom-right thumb zone.
 * Keeps the dua 100% visible and scrollable while allowing effortless one-handed right-thumb counting,
 * vertical thumb-height adjustment, quick -1 / Reset / Preset controls, and optional expansion.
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
    onSwitchAmal: ((AmalItem) -> Unit)? = null
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val language = settings.language
    val context = LocalContext.current
    val density = LocalDensity.current

    val initialTarget = remember(amal.id, progress?.targetCount) {
        progress?.targetCount?.takeIf { it > 0 }
            ?: amal.counterPresets.firstOrNull()?.target
            ?: amal.countTarget.coerceAtLeast(1)
    }

    var targetCount by remember(amal.id, initialTarget) { mutableIntStateOf(initialTarget) }
    var currentCount by remember(amal.id, progress?.currentCount) {
        mutableIntStateOf(progress?.currentCount ?: 0)
    }
    var showTools by remember(amal.id) { mutableStateOf(false) }

    // Allow sliding vertically along the right edge so it aligns naturally with the user's right thumb
    val maxUpPx = with(density) { 260.dp.toPx() }
    var offsetYPx by remember(amal.id) { mutableFloatStateOf(0f) }

    var justCompleted by remember(amal.id) { mutableStateOf(false) }

    val ratio = (currentCount.toFloat() / targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val reached = currentCount >= targetCount
    val displayCount = currentCount.coerceAtMost(targetCount)

    LaunchedEffect(justCompleted) {
        if (justCompleted) {
            kotlinx.coroutines.delay(750L)
            onDismiss()
        }
    }

    fun handleIncrement() {
        if (currentCount >= targetCount) return
        val next = (currentCount + 1).coerceAtMost(targetCount)
        currentCount = next
        onUpdateCount(next, targetCount)
        if (settings.hapticEnabled) {
            val isComplete = next == targetCount
            val isMilestone = !isComplete && targetCount >= 50 && (next % 33 == 0 || next % 100 == 0)
            performHapticTap(context, isComplete = isComplete, isMilestone = isMilestone)
        }
        if (next == targetCount) {
            justCompleted = true
        }
    }

    fun handleDecrement() {
        if (currentCount > 0) {
            val next = currentCount - 1
            currentCount = next
            onUpdateCount(next, targetCount)
        }
    }

    fun handleReset() {
        currentCount = 0
        onUpdateCount(0, targetCount)
    }

    val tapInteraction = remember { MutableInteractionSource() }
    val isPressed by tapInteraction.collectIsPressedAsState()
    val orbScale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "thumb_orb_scale"
    )

    val accent = if (reached) colors.doneAccent else colors.primaryAccent

    val currentIdx = remember(amal.id, siblingAmals) {
        siblingAmals.indexOfFirst { it.id == amal.id }
    }
    val canSwitchAmals = siblingAmals.size > 1 && currentIdx >= 0 && onSwitchAmal != null
    val prevSibling = if (canSwitchAmals && currentIdx > 0) siblingAmals[currentIdx - 1] else null
    val nextSibling = if (canSwitchAmals && currentIdx < siblingAmals.lastIndex) siblingAmals[currentIdx + 1] else null

    // Force LTR layout direction for the floating dock so it ALWAYS anchors to the physical right thumb edge
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier = modifier
                .navigationBarsPadding()
                .padding(end = 14.dp, bottom = 22.dp)
                .offset { IntOffset(0, offsetYPx.roundToInt()) }
                .then(
                    if (canSwitchAmals) {
                        Modifier.pointerInput(amal.id, siblingAmals) {
                            var dragDelta = 0f
                            detectHorizontalDragGestures(
                                onDragStart = { dragDelta = 0f },
                                onHorizontalDrag = { _, dragAmount -> dragDelta += dragAmount },
                                onDragEnd = {
                                    if (dragDelta < -96f && nextSibling != null) {
                                        onSwitchAmal?.invoke(nextSibling)
                                    } else if (dragDelta > 96f && prevSibling != null) {
                                        onSwitchAmal?.invoke(prevSibling)
                                    }
                                    dragDelta = 0f
                                }
                            )
                        }
                    } else Modifier
                )
                .testTag("floating_thumb_tasbih"),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Optional collapsible mini utility bar (-1, Reset, Preset cycle, Expand to full sheet)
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
                            .widthIn(max = 228.dp)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = amal.title.get(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (amal.counterPresets.isNotEmpty()) {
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
                                    contentDescription = if (language == com.example.data.model.AppLanguage.ENGLISH) "Previous Amal" else "পূর্ববর্তী আমল",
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
                                    contentDescription = if (language == com.example.data.model.AppLanguage.ENGLISH) "Next Amal" else "পরবর্তী আমল",
                                    tint = colors.primaryAccent,
                                    onClick = { onSwitchAmal?.invoke(nextSibling) },
                                    testTag = "thumb_next_amal_btn"
                                )
                            }
                        }
                    }
                }
            }

            // Slim floating control strip: Drag Handle + Tools toggle + Close
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Vertical drag pill for sliding the thumb orb up/down to match comfortable thumb reach
                Surface(
                    shape = CircleShape,
                    color = colors.glassSurfaceStrong.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, colors.glassBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .draggable(
                            orientation = Orientation.Vertical,
                            state = rememberDraggableState { delta ->
                                offsetYPx = (offsetYPx + delta).coerceIn(-maxUpPx, 0f)
                            }
                        )
                        .testTag("thumb_drag_handle")
                ) {
                    Box(
                        modifier = Modifier.size(34.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DragIndicator,
                            contentDescription = null,
                            tint = colors.mutedText,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                Surface(
                    onClick = { showTools = !showTools },
                    shape = CircleShape,
                    color = if (showTools) accent.copy(alpha = 0.20f) else colors.glassSurfaceStrong.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, if (showTools) accent.copy(alpha = 0.65f) else colors.glassBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier.testTag("thumb_tools_toggle")
                ) {
                    Box(
                        modifier = Modifier.size(34.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Tune,
                            contentDescription = strings.tasbihTitle,
                            tint = if (showTools) accent else colors.bodyText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = colors.glassSurfaceStrong.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, colors.glassBorder),
                    shadowElevation = 4.dp,
                    modifier = Modifier.testTag("thumb_close_btn")
                ) {
                    Box(
                        modifier = Modifier.size(34.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.close,
                            tint = colors.mutedText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Primary Right-Thumb Tap Orb (86.dp — generous, effortless thumb target with live progress ring)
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
                    progress = ratio,
                    strokeWidth = 5.5.dp,
                    progressColor = accent,
                    secondaryColor = if (reached) colors.doneAccent else colors.secondaryAccent,
                    modifier = Modifier
                        .size(78.dp)
                        .padding(2.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (reached) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = strings.targetReached,
                                tint = colors.doneAccent,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = formatDigits(displayCount, language),
                            fontSize = if (displayCount >= 100) 20.sp else 24.sp,
                            lineHeight = 25.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (reached) colors.doneAccent else colors.titleText
                        )
                        Text(
                            text = "/${formatDigits(targetCount, language)}",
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
