package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.screens.waqtDisplayName
import com.example.util.DailyPrayerTimes
import com.example.util.PrayerTimeCalculator
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import kotlinx.coroutines.delay
import java.util.Calendar

data class RotatingDateEntry(
    val tag: String,
    val formattedDate: String,
    val fullCalendarLabel: String
)

/**
 * Highly professional, fluidly-animated 3-calendar date ticker (Hijri -> Gregorian -> Bangla)
 * spanning full width so the complete date is always 100% visible and beautifully sliding.
 */
@Composable
fun HeaderAnimatedDateTicker(
    entries: List<RotatingDateEntry>,
    accentColor: Color,
    secondaryColor: Color,
    textColor: Color,
    mutedColor: Color,
    containerColor: Color,
    borderColor: Color,
    calendarContentDescription: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (entries.isEmpty()) return
    var activeIndex by remember(entries.size) { mutableIntStateOf(0) }
    LaunchedEffect(entries.size) {
        if (entries.size <= 1) return@LaunchedEffect
        while (true) {
            delay(3200L)
            activeIndex = (activeIndex + 1) % entries.size
        }
    }

    val safeIndex = activeIndex.coerceIn(0, entries.lastIndex)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(0.9.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag("home_animated_date_ticker")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = calendarContentDescription,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }

                AnimatedContent(
                    targetState = entries[safeIndex],
                    transitionSpec = {
                        (slideInVertically(initialOffsetY = { it }) + fadeIn())
                            .togetherWith(slideOutVertically(targetOffsetY = { -it }) + fadeOut())
                    },
                    label = "header_animated_date"
                ) { entry ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = accentColor.copy(alpha = 0.18f),
                            border = BorderStroke(0.7.dp, accentColor.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = entry.tag,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = accentColor,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = entry.formattedDate,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = mutedColor,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Symmetrical 3-Column Haramain Hero Stage:
 * - Left: Transparent Holy Kaaba (Makkah) cutout with warm golden glow
 * - Center: Translucent Liquid Glass core card with live prayer telemetry & countdown
 * - Right: Transparent Masjid an-Nabawi Green Dome (Madinah) cutout with emerald-cyan glow
 */
@Composable
fun HaramainThreeColumnHeroStage(
    fold: Float,
    goldAccent: Color,
    cyanGleam: Color,
    language: AppLanguage,
    onSanctuaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    centerContent: @Composable ColumnScope.() -> Unit
) {
    val isPreview = LocalInspectionMode.current
    val kaabaPreview = if (isPreview) painterResource(R.drawable.img_hero_kaaba) else null
    val madinahPreview = if (isPreview) painterResource(R.drawable.img_hero_madinah) else null

    val sanctuaryWidth = lerp(74.dp, 50.dp, fold)
    val sanctuaryHeight = lerp(106.dp, 64.dp, fold)
    val glassShape = RoundedCornerShape(lerp(18.dp, 14.dp, fold))

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_haramain_showcase"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(lerp(7.dp, 5.dp, fold))
    ) {
        // LEFT: Holy Kaaba (Makkah) seamlessly blended into hero atmosphere
        Box(
            modifier = Modifier
                .width(sanctuaryWidth)
                .height(sanctuaryHeight)
                .clickable(onClick = onSanctuaryClick)
                .drawBehind {
                    val center = Offset(size.width * 0.5f, size.height * 0.68f)
                    val radius = size.width * 0.68f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                goldAccent.copy(alpha = 0.24f),
                                Color(0xFFB5892E).copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            AsyncImage(
                model = R.drawable.img_hero_kaaba,
                contentDescription = when (language) {
                    AppLanguage.BANGLA -> "পবিত্র কাবা শরীফ (মক্কা)"
                    AppLanguage.URDU -> "خانہ کعبہ (مکہ مکرمہ)"
                    AppLanguage.ENGLISH -> "Holy Kaaba (Makkah)"
                },
                placeholder = kaabaPreview,
                error = kaabaPreview,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        // Soft multi-stop bottom fade matched to Kaaba base bounds (y=0.84..0.92)
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.00f to Color.White,
                                0.58f to Color.White,
                                0.70f to Color.White.copy(alpha = 0.72f),
                                0.79f to Color.White.copy(alpha = 0.34f),
                                0.86f to Color.White.copy(alpha = 0.08f),
                                0.93f to Color.Transparent,
                                1.00f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                        // Subtle left/right edge feathering to match Madinah dome softness
                        drawRect(
                            brush = Brush.horizontalGradient(
                                0.00f to Color.Transparent,
                                0.10f to Color.White,
                                0.90f to Color.White,
                                1.00f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
            )
        }

        // CENTER: Authentic Liquid Glass Info Core
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(glassShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.16f),
                            Color.White.copy(alpha = 0.06f),
                            Color.Black.copy(alpha = 0.18f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.54f),
                            cyanGleam.copy(alpha = 0.28f),
                            goldAccent.copy(alpha = 0.42f)
                        )
                    ),
                    shape = glassShape
                )
                .drawBehind {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = size.height * 0.34f
                        )
                    )
                }
                .clickable(onClick = onSanctuaryClick)
                .padding(
                    horizontal = lerp(10.dp, 8.dp, fold),
                    vertical = lerp(10.dp, 6.dp, fold)
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(lerp(3.dp, 1.dp, fold)),
            content = centerContent
        )

        // RIGHT: Masjid an-Nabawi Green Dome (Madinah) seamlessly blended into hero atmosphere
        Box(
            modifier = Modifier
                .width(sanctuaryWidth)
                .height(sanctuaryHeight)
                .clickable(onClick = onSanctuaryClick)
                .drawBehind {
                    val center = Offset(size.width * 0.5f, size.height * 0.68f)
                    val radius = size.width * 0.68f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                cyanGleam.copy(alpha = 0.22f),
                                Color(0xFF0E6B50).copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                },
            contentAlignment = Alignment.BottomCenter
        ) {
            AsyncImage(
                model = R.drawable.img_hero_madinah,
                contentDescription = when (language) {
                    AppLanguage.BANGLA -> "মদিনা শরীফ — সবুজ গম্বুজ"
                    AppLanguage.URDU -> "مسجد نبویؐ — گنبدِ خضرا"
                    AppLanguage.ENGLISH -> "Masjid an-Nabawi (Madinah)"
                },
                placeholder = madinahPreview,
                error = madinahPreview,
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .drawWithContent {
                        drawContent()
                        // Smooth multi-stop bottom fade removes the hard base & pale marble ledge
                        drawRect(
                            brush = Brush.verticalGradient(
                                0.00f to Color.White,
                                0.68f to Color.White,
                                0.78f to Color.White.copy(alpha = 0.86f),
                                0.86f to Color.White.copy(alpha = 0.46f),
                                0.93f to Color.White.copy(alpha = 0.12f),
                                1.00f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                        // Subtle left/right edge feathering so the lower wall never clips harshly
                        drawRect(
                            brush = Brush.horizontalGradient(
                                0.00f to Color.Transparent,
                                0.08f to Color.White,
                                0.92f to Color.White,
                                1.00f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
            )
        }
    }
}

/**
 * Isolated 1-second countdown widget centered inside the Hero Liquid Glass card.
 */
@Composable
fun HeroLiveCountdownBlock(
    prayerTimes: DailyPrayerTimes,
    language: AppLanguage,
    fold: Float,
    cyanGleam: Color,
    goldAccent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var secTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(prayerTimes) {
        while (true) {
            delay(1000L)
            secTick++
        }
    }

    val (activeInfo, nextPair) = remember(prayerTimes, secTick) {
        val now = Calendar.getInstance()
        prayerTimes.activeWaqtRemainingInfo(now) to prayerTimes.nextWaqtRemainingSeconds(now)
    }
    val (nextWaqt, totalRemSec) = nextPair
    val hours = totalRemSec / 3600
    val minutes = (totalRemSec % 3600) / 60
    val seconds = totalRemSec % 60

    val hh = formatDigits(hours.toString().padStart(2, '0'), language)
    val mm = formatDigits(minutes.toString().padStart(2, '0'), language)
    val ss = formatDigits(seconds.toString().padStart(2, '0'), language)

    val waqtTitle = waqtDisplayName(nextWaqt.waqtId, language)
    val activeStartsAt = PrayerTimeCalculator.formatMinutes12Hour(activeInfo.startsAtMinutes, language)
    val activeEndsAt = PrayerTimeCalculator.formatMinutes12Hour(activeInfo.endsAtMinutes, language)
    val activeRemText = PrayerTimeCalculator.formatCountdown(activeInfo.remainingMinutes, language)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        if (fold < 0.65f) {
            Text(
                text = when (language) {
                    AppLanguage.BANGLA -> "শুরু $activeStartsAt  •  শেষ $activeEndsAt"
                    AppLanguage.URDU -> "شروع $activeStartsAt  •  اختتام $activeEndsAt"
                    AppLanguage.ENGLISH -> "Start $activeStartsAt  •  End $activeEndsAt"
                },
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                color = Color.White.copy(alpha = 0.88f),
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = when (language) {
                AppLanguage.BANGLA -> "বাকি $activeRemText • পরেরটি $waqtTitle"
                AppLanguage.URDU -> "باقی $activeRemText • اگلا $waqtTitle"
                AppLanguage.ENGLISH -> "$activeRemText left • Next: $waqtTitle"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontSize = lerp(10.2.sp, 9.2.sp, fold)),
            color = goldAccent,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            CountdownDigitUnit(
                digits = hh,
                unitLabel = when (language) {
                    AppLanguage.BANGLA -> "ঘণ্টা"
                    AppLanguage.URDU -> "گھنٹہ"
                    AppLanguage.ENGLISH -> "HR"
                },
                fold = fold,
                digitColor = Color.White,
                unitColor = cyanGleam
            )
            Text(
                text = ":",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = lerp(19.sp, 15.sp, fold),
                    fontWeight = FontWeight.ExtraBold
                ),
                color = goldAccent,
                modifier = Modifier.padding(bottom = if (fold < 0.65f) 10.dp else 0.dp)
            )
            CountdownDigitUnit(
                digits = mm,
                unitLabel = when (language) {
                    AppLanguage.BANGLA -> "মিনিট"
                    AppLanguage.URDU -> "منٹ"
                    AppLanguage.ENGLISH -> "MIN"
                },
                fold = fold,
                digitColor = Color.White,
                unitColor = cyanGleam
            )
            Text(
                text = ":",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = lerp(19.sp, 15.sp, fold),
                    fontWeight = FontWeight.ExtraBold
                ),
                color = goldAccent,
                modifier = Modifier.padding(bottom = if (fold < 0.65f) 10.dp else 0.dp)
            )
            CountdownDigitUnit(
                digits = ss,
                unitLabel = when (language) {
                    AppLanguage.BANGLA -> "সেকেন্ড"
                    AppLanguage.URDU -> "سیکنڈ"
                    AppLanguage.ENGLISH -> "SEC"
                },
                fold = fold,
                digitColor = cyanGleam,
                unitColor = goldAccent
            )
        }
    }
}

@Composable
private fun CountdownDigitUnit(
    digits: String,
    unitLabel: String,
    fold: Float,
    digitColor: Color,
    unitColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = digits,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = lerp(20.sp, 15.5.sp, fold),
                fontWeight = FontWeight.ExtraBold,
                fontFeatureSettings = "tnum"
            ),
            color = digitColor,
            maxLines = 1,
            softWrap = false
        )
        if (fold < 0.65f) {
            Text(
                text = unitLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = unitColor.copy(alpha = (1f - fold * 1.4f).coerceIn(0f, 1f)),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private fun lerp(
    a: androidx.compose.ui.unit.TextUnit,
    b: androidx.compose.ui.unit.TextUnit,
    fraction: Float
): androidx.compose.ui.unit.TextUnit {
    val t = fraction.coerceIn(0f, 1f)
    return (a.value + (b.value - a.value) * t).sp
}
