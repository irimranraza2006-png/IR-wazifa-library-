package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current

    val orbProgress = if (settings.backgroundAnimation) {
        val infinite = rememberInfiniteTransition(label = "liquid_glass_orbs")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orb_phase"
        )
        p
    } else {
        0.35f
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.bgTop, colors.bgMid, colors.bgBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val orb1Center = Offset(
                x = w * (0.15f + 0.16f * orbProgress),
                y = h * (0.12f + 0.08f * (1f - orbProgress))
            )
            val orb2Center = Offset(
                x = w * (0.85f - 0.14f * orbProgress),
                y = h * (0.38f + 0.10f * orbProgress)
            )
            val orb3Center = Offset(
                x = w * (0.30f + 0.22f * (1f - orbProgress)),
                y = h * (0.82f - 0.08f * orbProgress)
            )

            val r1 = w * 0.65f
            val r2 = w * 0.58f
            val r3 = w * 0.70f

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.glowOrb1, Color.Transparent),
                    center = orb1Center,
                    radius = r1
                ),
                center = orb1Center,
                radius = r1
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.glowOrb2, Color.Transparent),
                    center = orb2Center,
                    radius = r2
                ),
                center = orb2Center,
                radius = r2
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.glowOrb3, Color.Transparent),
                    center = orb3Center,
                    radius = r3
                ),
                center = orb3Center,
                radius = r3
            )
        }
        content()
    }
}

@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    strongSurface: Boolean = false,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val cardScaleFactor = settings.cardSizeScale.coerceIn(0.80f, 1.30f)
    val scaledCornerRadius = (cornerRadius.value * cardScaleFactor).coerceIn(12f, 36f).dp
    val shape: Shape = RoundedCornerShape(scaledCornerRadius)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.975f else 1f,
        animationSpec = androidx.compose.animation.core.spring(
            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioLowBouncy,
            stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
        ),
        label = "card_press_scale"
    )

    val fillTop = when {
        !settings.liquidGlassBlur -> if (colors.isDark) Color(0xFF111D35) else Color(0xFFFFFFFF)
        strongSurface -> colors.glassSurfaceStrong
        else -> colors.glassSurface
    }
    val fillBottom = when {
        !settings.liquidGlassBlur -> fillTop
        colors.isDark -> fillTop.copy(alpha = (fillTop.alpha * 0.94f).coerceIn(0.75f, 1f))
        else -> fillTop.copy(alpha = (fillTop.alpha * 0.96f).coerceIn(0.82f, 1f))
    }

    val topSpecularGloss = if (settings.liquidGlassBlur) {
        if (colors.isDark) colors.glassHighlight.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.68f)
    } else {
        Color.Transparent
    }
    val bottomSoftDepth = if (settings.liquidGlassBlur) {
        if (colors.isDark) Color.Black.copy(alpha = 0.24f) else colors.primaryAccent.copy(alpha = 0.04f)
    } else {
        Color.Transparent
    }

    val baseBorder = borderColor ?: colors.glassBorder
    val outerSpecularBrush = if (settings.liquidGlassBlur) {
        Brush.linearGradient(
            colors = listOf(
                if (colors.isDark) colors.primaryAccent.copy(alpha = 0.52f) else Color.White.copy(alpha = 0.95f),
                baseBorder,
                if (colors.isDark) baseBorder.copy(alpha = 0.55f) else colors.primaryAccent.copy(alpha = 0.22f)
            )
        )
    } else {
        Brush.linearGradient(listOf(baseBorder, baseBorder))
    }

    val layoutDir = androidx.compose.ui.platform.LocalLayoutDirection.current
    val scaledPadding = PaddingValues(
        start = (contentPadding.calculateLeftPadding(layoutDir).value * cardScaleFactor).dp,
        top = (contentPadding.calculateTopPadding().value * cardScaleFactor).dp,
        end = (contentPadding.calculateRightPadding(layoutDir).value * cardScaleFactor).dp,
        bottom = (contentPadding.calculateBottomPadding().value * cardScaleFactor).dp
    )

    val baseModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .shadow(
            elevation = if (colors.isDark) 8.dp else 4.dp,
            shape = shape,
            ambientColor = colors.shadowColor,
            spotColor = colors.shadowColor
        )
        .clip(shape)
        .background(
            Brush.verticalGradient(
                colors = listOf(fillTop, fillBottom)
            )
        )
        .drawWithContent {
            drawContent()
            if (settings.liquidGlassBlur) {
                // Top specular glass refraction sheen
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(topSpecularGloss, Color.Transparent),
                        startY = 0f,
                        endY = size.height * 0.28f
                    )
                )
                // Subtle bottom inner depth rim
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Transparent, bottomSoftDepth),
                        startY = size.height * 0.78f,
                        endY = size.height
                    )
                )
                // Luminous top-edge specular line
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            if (colors.isDark) colors.primaryAccent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.90f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.10f, 1.dp.toPx()),
                    end = Offset(size.width * 0.90f, 1.dp.toPx()),
                    strokeWidth = 1.2.dp.toPx()
                )
            }
        }
        .border(BorderStroke(borderWidth, outerSpecularBrush), shape)

    val finalModifier = if (onClick != null) {
        baseModifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = colors.primaryAccent),
            onClick = onClick
        )
    } else {
        baseModifier
    }

    Box(
        modifier = finalModifier.padding(scaledPadding),
        content = content
    )
}

@Composable
fun GlassPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    accentColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
    content: @Composable RowScope.() -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val activeAccent = accentColor ?: colors.primaryAccent
    val bgColor = if (selected) {
        activeAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f)
    } else {
        if (colors.isDark) Color(0xFF14223D) else Color(0xFFF5F9FF)
    }
    val border = if (selected) {
        activeAccent.copy(alpha = 0.65f)
    } else {
        colors.glassBorder
    }

    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 48.dp),
        shape = CircleShape,
        color = bgColor,
        border = BorderStroke(1.dp, border),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun CircularProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 7.dp,
    trackColor: Color? = null,
    progressColor: Color? = null,
    secondaryColor: Color? = null,
    centerContent: @Composable BoxScope.() -> Unit = {}
) {
    val colors = LocalLiquidGlassColors.current
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "ring_progress"
    )
    val track = trackColor ?: colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.14f)
    val primary = progressColor ?: colors.primaryAccent
    val secondary = secondaryColor ?: colors.secondaryAccent

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = androidx.compose.ui.geometry.Size(
                width = size.width - strokePx,
                height = size.height - strokePx
            )
            drawArc(
                color = track,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            if (animated > 0.001f) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
                    startAngle = -90f,
                    sweepAngle = animated * 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        centerContent()
    }
}

@Composable
fun IslamicPatternCanvas(
    modifier: Modifier = Modifier,
    lineColor: Color = Color.White.copy(alpha = 0.12f)
) {
    Canvas(modifier = modifier) {
        val radius = size.minDimension * 0.44f
        val cx = size.width * 0.84f
        val cy = size.height * 0.50f

        fun drawRotatedSquare(angleDeg: Float, r: Float, stroke: Float) {
            val path = Path()
            for (i in 0 until 4) {
                val rad = (angleDeg + i * 90.0) * PI / 180.0
                val x = cx + (r * cos(rad)).toFloat()
                val y = cy + (r * sin(rad)).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            drawPath(path, color = lineColor, style = Stroke(width = stroke))
        }

        // Rub el Hizb 8-pointed star watermark
        drawRotatedSquare(0f, radius, 1.8f)
        drawRotatedSquare(45f, radius, 1.8f)
        drawRotatedSquare(22.5f, radius * 0.68f, 1.2f)
        drawRotatedSquare(67.5f, radius * 0.68f, 1.2f)
        drawCircle(
            color = lineColor,
            radius = radius * 0.34f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.4f)
        )
    }
}

@Composable
fun BrandLogoSquircle(
    size: Dp,
    modifier: Modifier = Modifier,
    contentDescription: String? = "IR Wazifa Library"
) {
    val colors = LocalLiquidGlassColors.current
    val outerShape = RoundedCornerShape(percent = 26)
    val innerShape = RoundedCornerShape(percent = 22)
    val glowColor = colors.primaryAccent

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (colors.isDark) 8.dp else 4.dp,
                shape = outerShape,
                ambientColor = glowColor.copy(alpha = 0.28f),
                spotColor = glowColor.copy(alpha = 0.34f)
            )
            .clip(outerShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (colors.isDark) 0.16f else 0.85f),
                        glowColor.copy(alpha = if (colors.isDark) 0.20f else 0.12f)
                    )
                )
            )
            .border(
                BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colors.glassBorder,
                            glowColor.copy(alpha = 0.45f)
                        )
                    )
                ),
                outerShape
            )
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ir_wazifa_logo),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(innerShape)
        )
    }
}

