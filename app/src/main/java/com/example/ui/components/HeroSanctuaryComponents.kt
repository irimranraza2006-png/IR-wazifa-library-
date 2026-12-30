package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import kotlinx.coroutines.delay
import java.util.Calendar

data class RotatingDateEntry(
    val tag: String,
    val formattedDate: String
)

/**
 * Vertically-sliding 3-calendar date ticker (Hijri -> English -> Bangla)
 * styled for the top header bar so dates never duplicate inside the Hero panel.
 */
@Composable
fun HeroRotatingDateTicker(
    entries: List<RotatingDateEntry>,
    accentColor: Color,
    textColor: Color,
    containerColor: Color = Color.Black.copy(alpha = 0.26f),
    borderColor: Color = accentColor.copy(alpha = 0.42f),
    calendarContentDescription: String? = null,
    showCalendarIcon: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (entries.isEmpty()) return
    var activeIndex by remember(entries.size) { mutableIntStateOf(0) }
    LaunchedEffect(entries.size) {
        if (entries.size <= 1) return@LaunchedEffect
        while (true) {
            delay(2800L)
            activeIndex = (activeIndex + 1) % entries.size
        }
    }

    val safeIndex = activeIndex.coerceIn(0, entries.lastIndex)
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("home_rotating_date_ticker"),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            shape = CircleShape,
            color = containerColor,
            border = BorderStroke(0.8.dp, borderColor)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (showCalendarIcon) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = calendarContentDescription,
                        tint = accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
                AnimatedContent(
                    targetState = entries[safeIndex],
                    transitionSpec = {
                        (slideInVertically(initialOffsetY = { it / 2 }) + fadeIn())
                            .togetherWith(slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut())
                    },
                    label = "hero_date_ticker"
                ) { entry ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = entry.tag,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                            color = accentColor,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = entry.formattedDate,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = textColor,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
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
        // LEFT: Holy Kaaba (Makkah) transparent PNG with warm aura
        Box(
            modifier = Modifier
                .width(sanctuaryWidth)
                .height(sanctuaryHeight)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onSanctuaryClick)
                .drawBehind {
                    val center = Offset(size.width * 0.5f, size.height * 0.62f)
                    val radius = size.width * 0.62f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(goldAccent.copy(alpha = 0.28f), Color.Transparent),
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
                modifier = Modifier.fillMaxSize()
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

        // RIGHT: Masjid an-Nabawi Green Dome (Madinah) transparent PNG with cyan-emerald aura
        Box(
            modifier = Modifier
                .width(sanctuaryWidth)
                .height(sanctuaryHeight)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onSanctuaryClick)
                .drawBehind {
                    val center = Offset(size.width * 0.5f, size.height * 0.62f)
                    val radius = size.width * 0.62f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(cyanGleam.copy(alpha = 0.26f), Color.Transparent),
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
                modifier = Modifier.fillMaxSize()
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

    val (nextWaqt, totalRemSec) = remember(prayerTimes, secTick) {
        prayerTimes.nextWaqtRemainingSeconds(Calendar.getInstance())
    }
    val hours = totalRemSec / 3600
    val minutes = (totalRemSec % 3600) / 60
    val seconds = totalRemSec % 60

    val hh = formatDigits(hours.toString().padStart(2, '0'), language)
    val mm = formatDigits(minutes.toString().padStart(2, '0'), language)
    val ss = formatDigits(seconds.toString().padStart(2, '0'), language)

    val waqtTitle = waqtDisplayName(nextWaqt.waqtId, language)
    val startsAt = PrayerTimeCalculator.formatMinutes12Hour(nextWaqt.targetMinutes, language)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = when (language) {
                AppLanguage.BANGLA -> "$waqtTitle-এর বাকি ($startsAt)"
                AppLanguage.URDU -> "$waqtTitle شروع ہونے میں ($startsAt)"
                AppLanguage.ENGLISH -> "$waqtTitle in ($startsAt)"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontSize = lerp(10.5.sp, 9.5.sp, fold)),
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
