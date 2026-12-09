package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalProgress
import com.example.data.model.AppLanguage
import com.example.data.model.ProfileData
import com.example.i18n.detectCurrentWaqt
import com.example.i18n.formatDigits
import com.example.i18n.formatLocalizedTime
import com.example.i18n.isFriday
import com.example.ui.ShajrahUiState
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.IslamicPatternCanvas
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HomeScreen(
    uiState: ShajrahUiState,
    onOpenProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val fonts = com.example.ui.theme.LocalAppFonts.current
    val language = uiState.settings.language

    var nowCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowCalendar = Calendar.getInstance()
            delay(30_000L)
        }
    }

    val currentWaqt = remember(nowCalendar) { detectCurrentWaqt(nowCalendar) }
    val fridayNow = remember(nowCalendar) { isFriday(nowCalendar) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Minimalist top-left corner brand lockup (Logo + subtle bold English title only)
            item(key = "minimal_brand_header") {
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.ui.platform.LocalLayoutDirection provides androidx.compose.ui.unit.LayoutDirection.Ltr
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp)
                            .testTag("home_minimal_brand_header"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Start
                    ) {
                        BrandLogoSquircle(
                            size = 34.dp,
                            modifier = Modifier.testTag("hero_brand_logo")
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "IR Wazifa Library",
                            fontFamily = fonts.english,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.titleText.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            item(key = "section_label") {
                Text(
                    text = strings.dailyRoutineHeading,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            items(uiState.profiles, key = { it.id }) { profile ->
                val isCurrentWaqt = profile.id == currentWaqt || (profile.id == "juma" && fridayNow && currentWaqt == "zuhr")
                PrayerProfileGlassCard(
                    profile = profile,
                    progressMap = uiState.progressMap,
                    language = language,
                    isActiveWaqt = isCurrentWaqt,
                    onClick = { onOpenProfile(profile.id) }
                )
            }
        }
    }
}

@Composable
private fun PrayerProfileGlassCard(
    profile: ProfileData,
    progressMap: Map<String, AmalProgress>,
    language: AppLanguage,
    isActiveWaqt: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current

    val total = profile.trackableAmals.size.coerceAtLeast(1)
    val completed = profile.trackableAmals.count { progressMap[it.id]?.completed == true }
    val ratio = completed.toFloat() / total.toFloat()

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "profile_card_scale"
    )

    val visual = remember(profile.id) { profileVisualSpec(profile.id) }
    val shape = RoundedCornerShape(24.dp)
    val borderStroke = if (isActiveWaqt) {
        BorderStroke(2.dp, Color(0xFF38BDF8))
    } else {
        BorderStroke(1.dp, Color.White.copy(alpha = 0.28f))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isActiveWaqt) 16.dp else 9.dp,
                shape = shape,
                ambientColor = if (isActiveWaqt) Color(0x6606B6D4) else colors.shadowColor,
                spotColor = if (isActiveWaqt) Color(0x8806B6D4) else colors.shadowColor
            )
            .clip(shape)
            .border(borderStroke, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick
            )
            .testTag("profile_card_${profile.id}")
    ) {
        // Atmospheric prayer-time scene Canvas
        Canvas(modifier = Modifier.matchParentSize()) {
            drawProfileAtmosphere(profile.id, visual)
        }

        // Subtle Islamic geometric filigree watermark
        IslamicPatternCanvas(
            modifier = Modifier.matchParentSize(),
            lineColor = Color.White.copy(alpha = 0.14f)
        )

        // Contrast scrim ensuring crisp WCAG AAA text readability
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xA6031222),
                            Color(0x66041B2E),
                            Color(0x4506253E)
                        )
                    )
                )
        )

        // Top glass specular line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.20f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(Color.White.copy(alpha = 0.20f))
                            .border(1.dp, Color.White.copy(alpha = 0.40f), RoundedCornerShape(15.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = visual.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = profile.title.get(language),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = profile.subtitle.get(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE0F2FE),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (isActiveWaqt) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF06B6D4))
                            .border(1.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = strings.currentWaqtBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Progress Bar + Counts Footer
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${formatDigits(profile.allAmals.size, language)} ${strings.amalsCountSuffix}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFBAE6FD),
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${formatDigits(completed, language)} / ${formatDigits(total, language)} ${strings.completedLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                LinearProgressIndicator(
                    progress = { ratio.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = Color(0xFF38BDF8),
                    trackColor = Color.White.copy(alpha = 0.24f),
                    strokeCap = StrokeCap.Round
                )
            }
        }
    }
}

private data class ProfileVisualSpec(
    val startColor: Color,
    val midColor: Color,
    val endColor: Color,
    val glowColor: Color,
    val icon: ImageVector
)

private fun profileVisualSpec(profileId: String): ProfileVisualSpec = when (profileId) {
    "fajr" -> ProfileVisualSpec(
        startColor = Color(0xFF0C4A6E),
        midColor = Color(0xFF0284C7),
        endColor = Color(0xFF38BDF8),
        glowColor = Color(0xFFFDE68A),
        icon = Icons.Filled.WbTwilight
    )
    "zuhr" -> ProfileVisualSpec(
        startColor = Color(0xFF0369A1),
        midColor = Color(0xFF0EA5E9),
        endColor = Color(0xFF06B6D4),
        glowColor = Color(0xFFE0F2FE),
        icon = Icons.Filled.WbSunny
    )
    "asr" -> ProfileVisualSpec(
        startColor = Color(0xFF075985),
        midColor = Color(0xFF0891B2),
        endColor = Color(0xFF22D3EE),
        glowColor = Color(0xFFFECDD3),
        icon = Icons.Filled.WbTwilight
    )
    "maghrib" -> ProfileVisualSpec(
        startColor = Color(0xFF0F172A),
        midColor = Color(0xFF155E75),
        endColor = Color(0xFF0284C7),
        glowColor = Color(0xFFFB923C),
        icon = Icons.Filled.NightsStay
    )
    "isha" -> ProfileVisualSpec(
        startColor = Color(0xFF040C18),
        midColor = Color(0xFF0B2545),
        endColor = Color(0xFF0E3A5C),
        glowColor = Color(0xFF67E8F9),
        icon = Icons.Filled.Bedtime
    )
    "anytime" -> ProfileVisualSpec(
        startColor = Color(0xFF0E7490),
        midColor = Color(0xFF06B6D4),
        endColor = Color(0xFF0284C7),
        glowColor = Color(0xFFA5F3FC),
        icon = Icons.Filled.AllInclusive
    )
    else -> ProfileVisualSpec(
        startColor = Color(0xFF064E3B),
        midColor = Color(0xFF0F766E),
        endColor = Color(0xFF0284C7),
        glowColor = Color(0xFF5EEAD4),
        icon = Icons.Filled.Mosque
    )
}

private fun DrawScope.drawProfileAtmosphere(profileId: String, spec: ProfileVisualSpec) {
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(spec.startColor, spec.midColor, spec.endColor),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
    )

    // Luminous celestial orb or horizon glow
    val glowCenter = when (profileId) {
        "fajr" -> Offset(size.width * 0.80f, size.height * 0.85f)
        "zuhr" -> Offset(size.width * 0.82f, size.height * 0.20f)
        "asr" -> Offset(size.width * 0.84f, size.height * 0.62f)
        "maghrib" -> Offset(size.width * 0.78f, size.height * 0.75f)
        "isha" -> Offset(size.width * 0.82f, size.height * 0.28f)
        "anytime" -> Offset(size.width * 0.75f, size.height * 0.35f)
        else -> Offset(size.width * 0.80f, size.height * 0.30f)
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(spec.glowColor.copy(alpha = 0.42f), Color.Transparent),
            center = glowCenter,
            radius = size.width * 0.42f
        ),
        center = glowCenter,
        radius = size.width * 0.42f
    )

    // Profile-specific celestial/architectural motifs
    when (profileId) {
        "isha", "maghrib" -> {
            // Subtle twinkling star field
            val stars = listOf(
                0.56f to 0.22f, 0.65f to 0.16f, 0.72f to 0.34f,
                0.88f to 0.20f, 0.92f to 0.48f, 0.61f to 0.50f,
                0.76f to 0.14f, 0.84f to 0.62f
            )
            stars.forEachIndexed { idx, (fx, fy) ->
                drawCircle(
                    color = Color.White.copy(alpha = if (idx % 2 == 0) 0.55f else 0.30f),
                    radius = if (idx % 3 == 0) 3.2f else 2f,
                    center = Offset(size.width * fx, size.height * fy)
                )
            }
        }
        "anytime" -> {
            // Flowing crystal water/light waves
            val wavePath = Path().apply {
                moveTo(0f, size.height * 0.78f)
                cubicTo(
                    size.width * 0.30f, size.height * 0.58f,
                    size.width * 0.62f, size.height * 0.95f,
                    size.width, size.height * 0.68f
                )
            }
            drawPath(
                path = wavePath,
                color = Color.White.copy(alpha = 0.18f),
                style = Stroke(width = 3f)
            )
        }
        "juma" -> {
            // Subtle Islamic arch silhouette
            val archW = size.width * 0.26f
            val baseX = size.width * 0.70f
            val baseY = size.height
            val arch = Path().apply {
                moveTo(baseX, baseY)
                lineTo(baseX, size.height * 0.45f)
                quadraticTo(baseX + archW / 2f, size.height * 0.10f, baseX + archW, size.height * 0.45f)
                lineTo(baseX + archW, baseY)
            }
            drawPath(
                path = arch,
                color = Color.White.copy(alpha = 0.15f),
                style = Stroke(width = 2.4f)
            )
        }
        "zuhr" -> {
            // Radiant midday sunbeams
            val origin = Offset(size.width * 0.88f, size.height * 0.12f)
            for (i in 0..6) {
                val rad = (110 + i * 14) * PI / 180.0
                drawLine(
                    color = Color.White.copy(alpha = 0.13f),
                    start = origin,
                    end = Offset(
                        origin.x + (size.width * 0.55f * cos(rad)).toFloat(),
                        origin.y + (size.width * 0.55f * sin(rad)).toFloat()
                    ),
                    strokeWidth = 2.2f
                )
            }
        }
    }
}
