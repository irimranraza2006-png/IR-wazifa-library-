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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalProgress
import com.example.data.model.AppLanguage
import com.example.data.model.ProfileData
import com.example.data.model.QuranLastRead
import com.example.i18n.detectCurrentWaqt
import com.example.i18n.formatDigits
import com.example.i18n.isFriday
import com.example.ui.ShajrahUiState
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.IslamicPatternCanvas
import com.example.ui.components.IslamicRichText
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.formatSurahLabelWithoutTransliteration
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HomeScreen(
    uiState: ShajrahUiState,
    onOpenProfile: (String) -> Unit,
    onOpenShajra: () -> Unit,
    onOpenRuhaniIlaj: () -> Unit = {},
    onOpenRuhaniAiChat: () -> Unit = {},
    onOpenFreeTasbih: () -> Unit = {},
    onResumeQuran: (QuranLastRead) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val fonts = LocalAppFonts.current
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
    val activeWaqtText = remember(currentWaqt, fridayNow, strings) {
        when {
            fridayNow && currentWaqt == "zuhr" -> strings.activeWaqtJuma
            currentWaqt == "fajr" -> strings.activeWaqtFajr
            currentWaqt == "zuhr" -> strings.activeWaqtZuhr
            currentWaqt == "asr" -> strings.activeWaqtAsr
            currentWaqt == "maghrib" -> strings.activeWaqtMaghrib
            else -> strings.activeWaqtIsha
        }
    }

    val dailyProfiles = remember(uiState.profiles) {
        uiState.profiles.filter { it.id != "juma" }
    }
    val dailyRows = remember(dailyProfiles) { dailyProfiles.chunked(2) }
    val jumaProfile = remember(uiState.profiles) {
        uiState.profiles.firstOrNull { it.id == "juma" }
    }
    val chapterMap = remember(uiState.quran.chapters) {
        uiState.quran.chapters.associateBy { it.id }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Minimal single-line top bar: Brand logo + active Waqt pill
            item(key = "minimal_brand_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp, vertical = 2.dp)
                        .testTag("home_minimal_brand_header"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BrandLogoSquircle(
                                size = 28.dp,
                                modifier = Modifier.testTag("hero_brand_logo")
                            )
                            Text(
                                text = "IR Wazifa Library",
                                fontFamily = fonts.english,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.titleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = activeWaqtText,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // Slim 1-line Quick Resume Quran bar when lastRead exists
            uiState.quran.lastRead?.let { lastRead ->
                item(key = "home_continue_quran_pill") {
                    val lastChapter = chapterMap[lastRead.surahNumber]
                    val title = if (lastChapter != null) {
                        formatSurahLabelWithoutTransliteration(
                            chapter = lastChapter,
                            lang = language,
                            formattedNumber = formatDigits(lastChapter.id, language)
                        )
                    } else {
                        "${strings.quranParaPrefix} ${formatDigits(lastRead.juzNumber, language)}"
                    }
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_continue_quran_card"),
                        cornerRadius = 16.dp,
                        strongSurface = true,
                        borderColor = colors.primaryAccent.copy(alpha = 0.28f),
                        onClick = { onResumeQuran(lastRead) },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = strings.quranContinueReading,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.quranContinueReading,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val resumeSubtitle = if (lastRead.withTranslation && lastRead.pageNumber <= 0) {
                                    "$title • ${strings.quranTranslationModeTag} • ${strings.ayahLabel} ${formatDigits(lastRead.ayahNumber, language)}"
                                } else {
                                    "$title • ${strings.quranPagePrefix} ${formatDigits(lastRead.pageNumber, language)}"
                                }
                                IslamicRichText(
                                    text = resumeSubtitle,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = colors.titleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = colors.mutedText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            item(key = "section_label") {
                Text(
                    text = strings.dailyRoutineHeading,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.mutedText,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            // 2-Column Editorial Compact Grid for the 6 Daily Waqt Profiles
            items(dailyRows, key = { row -> row.joinToString("_") { it.id } }) { rowProfiles ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowProfiles.forEach { profile ->
                        val isCurrentWaqt = profile.id == currentWaqt
                        CompactWaqtGridCard(
                            profile = profile,
                            progressMap = uiState.progressMap,
                            language = language,
                            isActiveWaqt = isCurrentWaqt,
                            onClick = { onOpenProfile(profile.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowProfiles.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Dedicated Friday Deeds (Juma) Card
            if (jumaProfile != null) {
                item(key = "home_juma_card") {
                    CompactJumaWideCard(
                        profile = jumaProfile,
                        progressMap = uiState.progressMap,
                        language = language,
                        isActiveWaqt = fridayNow,
                        onClick = { onOpenProfile(jumaProfile.id) }
                    )
                }
            }

            // Dedicated Ruhani Ilaj & Symptom Search Card
            if (uiState.ruhaniCatalog.items.isNotEmpty()) {
                item(key = "home_ruhani_ilaj_card") {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_ruhani_ilaj_card"),
                        cornerRadius = 18.dp,
                        strongSurface = true,
                        borderColor = colors.doneAccent.copy(alpha = 0.42f),
                        onClick = onOpenRuhaniIlaj,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.doneAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HealthAndSafety,
                                    contentDescription = strings.ruhaniTitle,
                                    tint = colors.doneAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.ruhaniTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.ruhaniSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Surface(
                                onClick = onOpenRuhaniAiChat,
                                shape = CircleShape,
                                color = colors.primaryAccent,
                                modifier = Modifier.testTag("home_ruhani_ai_chat_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = strings.ruhaniModeAiChat,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = strings.ruhaniAiOpenChatShortcut,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Standalone Free Tasbih Quick Card
            item(key = "home_free_tasbih_card") {
                val tasbihCount = uiState.settings.freeTasbihCount
                val tasbihTarget = uiState.settings.freeTasbihTarget
                val counterBadge = if (tasbihTarget > 0) {
                    "${formatDigits(tasbihCount, language)} / ${formatDigits(tasbihTarget, language)}"
                } else {
                    formatDigits(tasbihCount, language)
                }
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_free_tasbih_card"),
                    cornerRadius = 18.dp,
                    borderColor = colors.primaryAccent.copy(alpha = 0.30f),
                    onClick = onOpenFreeTasbih,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = strings.freeTasbihTitle,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.freeTasbihTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = strings.freeTasbihSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)
                        ) {
                            Text(
                                text = counterBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            // Dedicated Shajra-e-Aaliya Qadiriya Card
            if (uiState.shajraDocument != null) {
                item(key = "home_shajra_aaliya_card") {
                    ShajraAaliyaHomeCard(
                        title = uiState.shajraDocument.title.get(language).ifBlank { strings.shajraCardTitle },
                        subtitle = uiState.shajraDocument.subtitle.get(language).ifBlank { strings.shajraCardSubtitle },
                        coupletCount = uiState.shajraDocument.couplets.size,
                        language = language,
                        onClick = onOpenShajra
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactWaqtGridCard(
    profile: ProfileData,
    progressMap: Map<String, AmalProgress>,
    language: AppLanguage,
    isActiveWaqt: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current

    val total = profile.trackableAmals.size.coerceAtLeast(1)
    val completed = profile.trackableAmals.count { progressMap[it.id]?.completed == true }
    val ratio = completed.toFloat() / total.toFloat()
    val visual = remember(profile.id) { profileVisualSpec(profile.id, colors.isDark) }

    LiquidGlassCard(
        modifier = modifier.testTag("profile_card_${profile.id}"),
        cornerRadius = 18.dp,
        strongSurface = isActiveWaqt,
        borderColor = if (isActiveWaqt) colors.primaryAccent else colors.glassBorder,
        borderWidth = if (isActiveWaqt) 1.5.dp else 1.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 13.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(visual.tint.copy(alpha = if (colors.isDark) 0.18f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = visual.icon,
                        contentDescription = null,
                        tint = visual.tint,
                        modifier = Modifier.size(20.dp)
                    )
                }

                if (isActiveWaqt) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                    ) {
                        Text(
                            text = strings.currentWaqtBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Text(
                        text = "${formatDigits(profile.allAmals.size, language)} ${strings.amalsCountSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        maxLines = 1
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = profile.title.get(language),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatDigits(completed, language)} / ${formatDigits(total, language)} ${strings.completedLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (completed >= total) colors.doneAccent else colors.mutedText,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            LinearProgressIndicator(
                progress = { ratio.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = if (completed >= total) colors.doneAccent else colors.primaryAccent,
                trackColor = colors.glassBorder.copy(alpha = 0.7f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun CompactJumaWideCard(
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

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_card_${profile.id}"),
        cornerRadius = 18.dp,
        strongSurface = isActiveWaqt,
        borderColor = if (isActiveWaqt) colors.secondaryAccent else colors.glassBorder,
        borderWidth = if (isActiveWaqt) 1.5.dp else 1.dp,
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mosque,
                        contentDescription = null,
                        tint = colors.secondaryAccent,
                        modifier = Modifier.size(21.dp)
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
                        color = colors.primaryAccent,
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
                progress = { ratio.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(CircleShape),
                color = colors.secondaryAccent,
                trackColor = colors.glassBorder.copy(alpha = 0.7f),
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun ShajraAaliyaHomeCard(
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
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .border(BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.48f)), shape)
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
                    colors = listOf(
                        Color(0xFF0B1938),
                        Color(0xFF075985),
                        Color(0xFF0284C7)
                    ),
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
                color = Color(0xFFBAE6FD).copy(alpha = 0.22f),
                style = Stroke(width = 2f)
            )
        }

        IslamicPatternCanvas(
            modifier = Modifier.matchParentSize(),
            lineColor = Color(0xFFBAE6FD).copy(alpha = 0.10f)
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
                    .background(Color(0xFFBAE6FD).copy(alpha = 0.18f))
                    .border(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.50f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFFE0F2FE),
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
                    color = Color(0xFFE0F2FE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = CircleShape,
                color = Color(0xFFBAE6FD).copy(alpha = 0.20f),
                border = BorderStroke(1.dp, Color(0xFF7DD3FC).copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = Color(0xFFE0F2FE),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${formatDigits(coupletCount, language)} • ${strings.shajraReadBtn}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFF0F9FF),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private data class ProfileVisualSpec(
    val tint: Color,
    val icon: ImageVector
)

private fun profileVisualSpec(profileId: String, isDark: Boolean): ProfileVisualSpec = when (profileId) {
    "fajr" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
        icon = Icons.Filled.WbTwilight
    )
    "zuhr" -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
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
        tint = if (isDark) Color(0xFF22D3EE) else Color(0xFF0369A1),
        icon = Icons.Filled.AllInclusive
    )
    else -> ProfileVisualSpec(
        tint = if (isDark) Color(0xFF38BDF8) else Color(0xFF0284C7),
        icon = Icons.Filled.Mosque
    )
}
