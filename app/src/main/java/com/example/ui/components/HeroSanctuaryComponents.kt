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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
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
 * that keeps the Hero header clean and compact on a single line.
 */
@Composable
fun HeroRotatingDateTicker(
    entries: List<RotatingDateEntry>,
    accentColor: Color,
    textColor: Color,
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
    Surface(
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.26f),
        border = BorderStroke(0.8.dp, accentColor.copy(alpha = 0.42f)),
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag("home_rotating_date_ticker")
    ) {
        AnimatedContent(
            targetState = entries[safeIndex],
            transitionSpec = {
                (slideInVertically(initialOffsetY = { it / 2 }) + fadeIn())
                    .togetherWith(slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut())
            },
            label = "hero_date_ticker"
        ) { entry ->
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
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

/**
 * Signature Haramain Dual-Sanctuary Showcase featuring BOTH the Holy Kaaba (Makkah)
 * and Masjid an-Nabawi's Green Dome (Madinah Sharif) in twin arched frames.
 */
@Composable
fun HaramainDualShowcase(
    fold: Float,
    goldAccent: Color,
    cyanGleam: Color,
    language: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPreview = LocalInspectionMode.current
    val kaabaPreview = if (isPreview) painterResource(R.drawable.img_hero_kaaba) else null
    val madinahPreview = if (isPreview) painterResource(R.drawable.img_hero_madinah) else null

    val cardWidth = lerp(112.dp, 84.dp, fold)
    val cardHeight = lerp(84.dp, 58.dp, fold)
    val archShape = RoundedCornerShape(
        topStart = lerp(22.dp, 16.dp, fold),
        topEnd = lerp(22.dp, 16.dp, fold),
        bottomStart = 12.dp,
        bottomEnd = 12.dp
    )

    Box(
        modifier = modifier
            .width(cardWidth)
            .height(cardHeight)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0A1622).copy(alpha = 0.72f),
                        Color(0xFF0D2020).copy(alpha = 0.78f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        goldAccent.copy(alpha = 0.65f),
                        cyanGleam.copy(alpha = 0.45f)
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(4.dp)
            .testTag("home_haramain_showcase")
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Makkah — Holy Kaaba
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(archShape)
                    .border(0.7.dp, goldAccent.copy(alpha = 0.45f), archShape)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_kaaba,
                    contentDescription = when (language) {
                        AppLanguage.BANGLA -> "পবিত্র কাবা শরীফ"
                        AppLanguage.URDU -> "خانہ کعبہ"
                        AppLanguage.ENGLISH -> "Holy Kaaba"
                    },
                    placeholder = kaabaPreview,
                    error = kaabaPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.68f)
                                )
                            )
                        )
                )
                if (fold < 0.75f) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "মক্কা"
                            AppLanguage.URDU -> "مکہ"
                            AppLanguage.ENGLISH -> "Makkah"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = goldAccent,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp)
                    )
                }
            }

            // Madinah — Masjid an-Nabawi Green Dome
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(archShape)
                    .border(0.7.dp, cyanGleam.copy(alpha = 0.42f), archShape)
            ) {
                AsyncImage(
                    model = R.drawable.img_hero_madinah,
                    contentDescription = when (language) {
                        AppLanguage.BANGLA -> "মদিনা শরীফ — সবুজ গম্বুজ"
                        AppLanguage.URDU -> "مسجد نبویؐ — گنبدِ خضرا"
                        AppLanguage.ENGLISH -> "Masjid an-Nabawi Madinah"
                    },
                    placeholder = madinahPreview,
                    error = madinahPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.68f)
                                )
                            )
                        )
                )
                if (fold < 0.75f) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "মদিনা"
                            AppLanguage.URDU -> "مدینہ"
                            AppLanguage.ENGLISH -> "Madinah"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = cyanGleam,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

/**
 * Isolated 1-second countdown widget so ticking every second does not recompose HomeScreen's feed.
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
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = when (language) {
                AppLanguage.BANGLA -> "$waqtTitle-এর বাকি ($startsAt)"
                AppLanguage.URDU -> "$waqtTitle شروع ہونے میں ($startsAt)"
                AppLanguage.ENGLISH -> "$waqtTitle in ($startsAt)"
            },
            style = MaterialTheme.typography.labelSmall.copy(fontSize = lerp(11.sp, 10.sp, fold)),
            color = goldAccent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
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
                    fontSize = lerp(20.sp, 16.sp, fold),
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
                    fontSize = lerp(20.sp, 16.sp, fold),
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
                fontSize = lerp(21.sp, 16.sp, fold),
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
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                color = unitColor.copy(alpha = (1f - fold * 1.4f).coerceIn(0f, 1f)),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private fun lerp(a: androidx.compose.ui.unit.TextUnit, b: androidx.compose.ui.unit.TextUnit, fraction: Float): androidx.compose.ui.unit.TextUnit {
    val t = fraction.coerceIn(0f, 1f)
    return (a.value + (b.value - a.value) * t).sp
}
