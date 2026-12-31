package com.example.ui.screens

import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalItem
import com.example.data.model.AmalProgress
import com.example.data.model.AmalStreakCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.IslamicContentBank
import com.example.data.model.MoodDuaGroup
import com.example.data.model.ProfileData
import com.example.data.model.QuranLastRead
import com.example.data.model.RuhaniIlajCatalog
import com.example.i18n.detectCurrentWaqt
import com.example.i18n.formatDigits
import com.example.i18n.isFriday
import com.example.ui.ShajrahUiState
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.IslamicPatternCanvas
import com.example.ui.components.IslamicRichText
import com.example.ui.components.IslamicShareCardDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.ShareCardPayload
import com.example.ui.components.formatSurahLabelWithoutTransliteration
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import com.example.ui.theme.contrastOnAccent
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.WarningAmber
import com.example.data.model.RuhaniIlajItem
import com.example.data.model.UserGenderMode
import com.example.util.UserAvatarCircle
import com.example.util.ForbiddenTimeType
import com.example.util.HijriDate
import com.example.util.HijriDateAmalEngine
import com.example.util.HijriDateAmalPlan
import com.example.util.HijriDateHelper
import com.example.util.PrayerTimeCalculator
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import com.example.util.ClipboardHelper
import com.example.ui.components.DailyHadithCard
import com.example.ui.components.PreviousWaqtQazaAlertCard
import com.example.util.PrayerQazaMotivationHelper
import com.example.util.JummahPhase
import com.example.util.RightNowKind
import com.example.util.TimeAwareAmalEngine
import kotlinx.coroutines.delay
import java.util.Calendar


@Composable
internal fun HijriDateBookAmalsCard(
    plan: HijriDateAmalPlan,
    showTomorrow: Boolean,
    language: AppLanguage,
    onSelectDay: (Boolean) -> Unit,
    onOpenPopup: () -> Unit,
    onOpenItem: (RuhaniIlajItem) -> Unit,
    onOpenShareCard: (HijriDateAmalPlan) -> Unit,
    onOpenInBooks: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_hijri_book_amals_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        tint = colors.secondaryAccent,
                        modifier = Modifier.size(19.dp)
                    )
                    Column {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "চাঁদের তারিখের আমল (${plan.formattedDate})"
                                AppLanguage.URDU -> "چاند کی تاریخ کے اعمال (${plan.formattedDate})"
                                AppLanguage.ENGLISH -> "Lunar Date Amals (${plan.formattedDate})"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (plan.sourceBooksLabel.isNotBlank()) {
                            Text(
                                text = plan.sourceBooksLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { onOpenShareCard(plan) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hijri_card_share_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Share,
                        contentDescription = "Share Hijri Amal Card",
                        tint = colors.primaryAccent
                    )
                }
            }

            // Today / Tomorrow Selector Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { onSelectDay(false) },
                    shape = CircleShape,
                    color = if (!showTomorrow) colors.primaryAccent else colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, if (!showTomorrow) colors.primaryAccent else colors.glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "আজকের আমল"
                                AppLanguage.URDU -> "آج کے اعمال"
                                AppLanguage.ENGLISH -> "Today"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (!showTomorrow) Color.White else colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    onClick = { onSelectDay(true) },
                    shape = CircleShape,
                    color = if (showTomorrow) colors.secondaryAccent else colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, if (showTomorrow) colors.secondaryAccent else colors.glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 7.dp)) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "আগামীকালের প্রস্তুতি"
                                AppLanguage.URDU -> "کل کے اعمال"
                                AppLanguage.ENGLISH -> "Tomorrow"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showTomorrow) Color.White else colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (plan.headline.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (plan.isSpecialOccasion) {
                        colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                    } else {
                        colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.08f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (plan.isSpecialOccasion) colors.secondaryAccent.copy(alpha = 0.50f)
                        else colors.primaryAccent.copy(alpha = 0.25f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hijri_special_headline_banner")
                ) {
                    Text(
                        text = plan.headline,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (plan.isSpecialOccasion) colors.secondaryAccent else colors.primaryAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Text(
                text = plan.summary,
                style = MaterialTheme.typography.bodySmall,
                color = colors.bodyText
            )

            // Top 2 matched book amals — tapping opens the item in Books
            plan.recommendedItems.take(2).forEach { item ->
                Surface(
                    onClick = { onOpenItem(item) },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(0.9.dp, colors.glassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title.trimStart('•', '·', '-', '–', '—', ' '),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.source.ifBlank { plan.sourceBooksLabel },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Open in Books",
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onOpenInBooks,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "বইয়ে আরও আমল দেখুন"
                            AppLanguage.URDU -> "کتابوں میں مزید اعمال دیکھیں"
                            AppLanguage.ENGLISH -> "Explore in Books"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(
                    onClick = onOpenPopup,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "পূর্ণ তালিকা"
                            AppLanguage.URDU -> "مکمل فہرست"
                            AppLanguage.ENGLISH -> "Full View"
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun HeroQuickActionTile(
    icon: ImageVector,
    label: String,
    iconTint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(1.dp, iconTint.copy(alpha = if (colors.isDark) 0.34f else 0.28f)),
        modifier = modifier
            .heightIn(min = 68.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = if (colors.isDark) 0.20f else 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = colors.titleText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
internal fun CompactWaqtGridCard(
    profile: ProfileData,
    progressMap: Map<String, AmalProgress>,
    language: AppLanguage,
    isActiveWaqt: Boolean,
    windowStatus: com.example.util.WaqtWindowStatus = com.example.util.WaqtWindowStatus.ACTIVE,
    fardStatus: com.example.data.model.PrayerFardStatus? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current

    val hiddenIds = LocalAppSettings.current.hiddenAmalIds
    val visibleAmals = remember(profile.trackableAmals, hiddenIds) { profile.trackableAmals.filter { it.id !in hiddenIds } }
    val total = visibleAmals.size.coerceAtLeast(1)
    val completed = visibleAmals.count { progressMap[it.id]?.completed == true }
    val ratio = (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val isAllDone = completed >= total
    val visual = remember(profile.id, colors.isDark) { profileVisualSpec(profile.id, colors.isDark) }
    val shape = RoundedCornerShape(20.dp)

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(120),
        label = "waqt_card_press"
    )

    val isWindowActive = windowStatus == com.example.util.WaqtWindowStatus.ACTIVE
    val borderCol = when {
        !isWindowActive -> colors.glassBorder.copy(alpha = 0.55f)
        isActiveWaqt -> visual.tint
        isAllDone -> colors.doneAccent.copy(alpha = 0.50f)
        else -> colors.glassBorder
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = if (isWindowActive) pressScale else 1f
                scaleY = if (isWindowActive) pressScale else 1f
                alpha = if (isWindowActive) 1f else 0.50f
            }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        visual.tint.copy(alpha = if (!isWindowActive) 0.04f else if (colors.isDark) (if (isActiveWaqt) 0.20f else 0.11f) else (if (isActiveWaqt) 0.13f else 0.06f)),
                        colors.glassSurfaceStrong
                    )
                )
            )
            .border(BorderStroke(if (isActiveWaqt && isWindowActive) 1.6.dp else 1.dp, borderCol), shape)
            .clickable(
                enabled = isWindowActive,
                interactionSource = interactionSource,
                indication = ripple(color = visual.tint),
                onClick = onClick
            )
            .testTag("profile_card_${profile.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 13.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(visual.tint.copy(alpha = if (colors.isDark) 0.24f else 0.15f))
                        .border(0.8.dp, visual.tint.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.tint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (!isWindowActive) {
                    Surface(
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(0.75.dp, colors.glassBorder.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = when (windowStatus) {
                                com.example.util.WaqtWindowStatus.ENDED -> when (language) {
                                    AppLanguage.BANGLA -> "শেষ"
                                    AppLanguage.URDU -> "ختم"
                                    AppLanguage.ENGLISH -> "Ended"
                                }
                                else -> when (language) {
                                    AppLanguage.BANGLA -> "আসন্ন"
                                    AppLanguage.URDU -> "آنے والا"
                                    AppLanguage.ENGLISH -> "Soon"
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                } else if (isActiveWaqt) {
                    Surface(
                        shape = CircleShape,
                        color = visual.tint.copy(alpha = if (colors.isDark) 0.26f else 0.15f),
                        border = BorderStroke(0.8.dp, visual.tint.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(visual.tint)
                            )
                            Text(
                                text = strings.currentWaqtBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = visual.tint,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    CircularProgressRing(
                        progress = ratio,
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 3.2.dp,
                        trackColor = visual.tint.copy(alpha = 0.16f),
                        progressColor = if (isAllDone) colors.doneAccent else visual.tint,
                        secondaryColor = if (isAllDone) colors.doneAccent else colors.secondaryAccent
                    ) {
                        Text(
                            text = formatDigits(completed, language),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = if (isAllDone) colors.doneAccent else colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = profile.title.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${formatDigits(completed, language)} / ${formatDigits(total, language)} ${strings.completedLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isAllDone) colors.doneAccent else colors.mutedText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    if (fardStatus != null && fardStatus != com.example.data.model.PrayerFardStatus.PENDING) {
                        com.example.ui.components.FardStatusBadge(status = fardStatus)
                    }
                }
            }

            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.5.dp)
                    .clip(CircleShape),
                color = if (isAllDone) colors.doneAccent else visual.tint,
                trackColor = colors.glassBorder.copy(alpha = 0.65f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
internal fun CompactJumaWideCard(
    profile: ProfileData,
    progressMap: Map<String, AmalProgress>,
    language: AppLanguage,
    isActiveWaqt: Boolean,
    isHighlighted: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val hiddenIds = LocalAppSettings.current.hiddenAmalIds
    val visibleAmals = remember(profile.trackableAmals, hiddenIds) { profile.trackableAmals.filter { it.id !in hiddenIds } }
    val total = visibleAmals.size.coerceAtLeast(1)
    val completed = visibleAmals.count { progressMap[it.id]?.completed == true }
    val ratio = (completed.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    val highlightAccent = if (colors.isDark) Color(0xFFFCD34D) else colors.secondaryAccent

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_card_${profile.id}"),
        cornerRadius = 20.dp,
        strongSurface = true,
        borderColor = when {
            isHighlighted -> highlightAccent.copy(alpha = 0.85f)
            isActiveWaqt -> colors.secondaryAccent
            else -> colors.secondaryAccent.copy(alpha = 0.35f)
        },
        borderWidth = when {
            isHighlighted -> 1.85.dp
            isActiveWaqt -> 1.6.dp
            else -> 1.dp
        },
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 13.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            if (isHighlighted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = highlightAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                        border = BorderStroke(0.75.dp, highlightAccent.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "আজ পবিত্র জুমুআর দিন • বিশেষ আমল"
                                AppLanguage.URDU -> "آج جمعۃ المبارک • خاص اعمال"
                                AppLanguage.ENGLISH -> "Blessed Friday • Priority Amals"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = highlightAccent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            (if (isHighlighted) highlightAccent else colors.secondaryAccent)
                                .copy(alpha = if (colors.isDark) 0.24f else 0.14f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mosque,
                        contentDescription = null,
                        tint = if (isHighlighted) highlightAccent else colors.secondaryAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile.title.get(language),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = profile.subtitle.get(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${formatDigits(completed, language)}/${formatDigits(total, language)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isHighlighted) highlightAccent else colors.secondaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${formatDigits(profile.allAmals.size, language)} ${strings.amalsCountSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
            }
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.5.dp)
                    .clip(CircleShape),
                color = if (isHighlighted) highlightAccent else colors.secondaryAccent,
                trackColor = colors.glassBorder.copy(alpha = 0.65f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
internal fun ShajraAaliyaHomeCard(
    title: String,
    subtitle: String,
    coupletCount: Int,
    language: AppLanguage,
    onClick: () -> Unit
) {
    val strings = LocalStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(120),
        label = "shajra_card_scale"
    )
    val shape = RoundedCornerShape(22.dp)

    val colors = LocalLiquidGlassColors.current
    val settings = com.example.ui.theme.LocalAppSettings.current
    val shajraGrad = when (settings.accentPalette) {
        com.example.data.model.AppAccentPalette.ROSE -> listOf(Color(0xFF4A1030), Color(0xFF831843), Color(0xFFBE185D))
        com.example.data.model.AppAccentPalette.EMERALD -> listOf(Color(0xFF04261E), Color(0xFF065F46), Color(0xFF059669))
        com.example.data.model.AppAccentPalette.TEAL -> listOf(Color(0xFF042429), Color(0xFF115E59), Color(0xFF0D9488))
        com.example.data.model.AppAccentPalette.GOLD -> listOf(Color(0xFF291B07), Color(0xFF78350F), Color(0xFFB45309))
        com.example.data.model.AppAccentPalette.SAPPHIRE -> listOf(Color(0xFF0B1938), Color(0xFF075985), Color(0xFF0284C7))
    }
    val softTint = when (settings.accentPalette) {
        com.example.data.model.AppAccentPalette.ROSE -> Color(0xFFFCE7F3)
        com.example.data.model.AppAccentPalette.EMERALD -> Color(0xFFD1FAE5)
        com.example.data.model.AppAccentPalette.TEAL -> Color(0xFFCCFBF1)
        com.example.data.model.AppAccentPalette.GOLD -> Color(0xFFFEF3C7)
        com.example.data.model.AppAccentPalette.SAPPHIRE -> Color(0xFFE0F2FE)
    }
    val edgeGlow = when (settings.accentPalette) {
        com.example.data.model.AppAccentPalette.ROSE -> Color(0xFFF472B6)
        com.example.data.model.AppAccentPalette.EMERALD -> Color(0xFF34D399)
        com.example.data.model.AppAccentPalette.TEAL -> Color(0xFF2DD4BF)
        com.example.data.model.AppAccentPalette.GOLD -> Color(0xFFFBBF24)
        com.example.data.model.AppAccentPalette.SAPPHIRE -> Color(0xFF38BDF8)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .border(BorderStroke(1.1.dp, edgeGlow.copy(alpha = 0.50f)), shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                onClick = onClick
            )
            .testTag("home_shajra_card")
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.linearGradient(
                    colors = shajraGrad,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
            val archW = size.width * 0.24f
            val baseX = size.width * 0.72f
            val arch = Path().apply {
                moveTo(baseX, size.height)
                lineTo(baseX, size.height * 0.44f)
                quadraticTo(baseX + archW / 2f, size.height * 0.12f, baseX + archW, size.height * 0.44f)
                lineTo(baseX + archW, size.height)
            }
            drawPath(
                path = arch,
                color = softTint.copy(alpha = 0.22f),
                style = Stroke(width = 2f)
            )
        }

        IslamicPatternCanvas(
            modifier = Modifier.matchParentSize(),
            lineColor = softTint.copy(alpha = 0.10f)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(softTint.copy(alpha = 0.18f))
                    .border(1.dp, edgeGlow.copy(alpha = 0.50f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = softTint,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = softTint,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = softTint.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, edgeGlow.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = softTint,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${formatDigits(coupletCount, language)} ${strings.shajraReadBtn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

internal data class ProfileVisualSpec(
    val tint: Color,
    val icon: ImageVector
)

internal fun profileVisualSpec(profileId: String, isDark: Boolean): ProfileVisualSpec = when (profileId) {
    "fajr" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
        icon = Icons.Filled.WbTwilight
    )
    "zuhr" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309),
        icon = Icons.Filled.WbSunny
    )
    "asr" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFFF59E0B) else Color(0xFFB45309),
        icon = Icons.Filled.WbTwilight
    )
    "maghrib" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
        icon = Icons.Filled.NightsStay
    )
    "isha" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF60A5FA) else Color(0xFF1D4ED8),
        icon = Icons.Filled.Bedtime
    )
    "anytime" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF22D3EE) else Color(0xFF0E7490),
        icon = Icons.Filled.AllInclusive
    )
    else -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
        icon = Icons.Filled.Mosque
    )
}
