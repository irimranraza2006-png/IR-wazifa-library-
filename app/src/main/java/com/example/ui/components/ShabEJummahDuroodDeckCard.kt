package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.ShabEJummahDuroodBank
import com.example.data.model.ShabEJummahItem
import com.example.data.model.ShabEJummahItemKind
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

private const val PREF_SHAB_DUROOD = "shab_e_jummah_durood_prefs"

private fun loadCompletedIds(context: Context, sessionKey: String): Set<String> {
    val prefs = context.getSharedPreferences(PREF_SHAB_DUROOD, Context.MODE_PRIVATE)
    if (prefs.getString("session_key", "") != sessionKey) return emptySet()
    return prefs.getString("done_csv", "")
        .orEmpty()
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toSet()
}

private fun loadItemCounts(context: Context, sessionKey: String): Map<String, Int> {
    val prefs = context.getSharedPreferences(PREF_SHAB_DUROOD, Context.MODE_PRIVATE)
    if (prefs.getString("session_key", "") != sessionKey) return emptyMap()
    return prefs.getString("counts_csv", "")
        .orEmpty()
        .split(',')
        .mapNotNull { token ->
            val parts = token.split(':')
            if (parts.size == 2) {
                val id = parts[0].trim()
                val cnt = parts[1].trim().toIntOrNull()
                if (id.isNotEmpty() && cnt != null && cnt > 0) id to cnt else null
            } else null
        }
        .toMap()
}

private fun saveShabProgress(
    context: Context,
    sessionKey: String,
    ids: Set<String>,
    counts: Map<String, Int>
) {
    val countsCsv = counts.entries
        .filter { it.value > 0 }
        .joinToString(",") { "${it.key}:${it.value}" }
    context.getSharedPreferences(PREF_SHAB_DUROOD, Context.MODE_PRIVATE)
        .edit()
        .putString("session_key", sessionKey)
        .putString("done_csv", ids.joinToString(","))
        .putString("counts_csv", countsCsv)
        .apply()
}

/**
 * Wide, sleek Liquid Glass horizontal swipeable card deck visible ONLY during Shab-e-Jummah
 * (Thursday Maghrib -> before Friday Fajr), placed directly above the 6 daily prayer/amal cards.
 */
@Composable
fun ShabEJummahDuroodDeckCard(
    language: AppLanguage,
    sessionKey: String,
    remainingMinutesToFajr: Int?,
    onOpenTasbih: (tasbihId: String, target: Int) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var completedIds by remember(sessionKey) {
        mutableStateOf(loadCompletedIds(context, sessionKey))
    }
    var itemCounts by remember(sessionKey) {
        mutableStateOf(loadItemCounts(context, sessionKey))
    }
    var selectedKind by remember(sessionKey) {
        val allDuroodsDone = ShabEJummahDuroodBank.duroods.all { it.id in completedIds }
        mutableStateOf(if (allDuroodsDone) ShabEJummahItemKind.DUA else ShabEJummahItemKind.DUROOD)
    }
    var fullscreenItem by remember { mutableStateOf<ShabEJummahItem?>(null) }

    val activeItems = remember(selectedKind) {
        if (selectedKind == ShabEJummahItemKind.DUROOD) {
            ShabEJummahDuroodBank.duroods
        } else {
            ShabEJummahDuroodBank.duas
        }
    }
    val doneInTab = activeItems.count { it.id in completedIds }

    val goldAccent = if (colors.isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
    val accent = colors.primaryAccent
    val cardBorder = if (colors.isDark) {
        Color(0xFFFCD34D).copy(alpha = 0.34f)
    } else {
        accent.copy(alpha = 0.38f)
    }

    val remainingText = remember(remainingMinutesToFajr, language) {
        val rem = remainingMinutesToFajr ?: return@remember null
        val h = rem / 60
        val m = rem % 60
        when (language) {
            AppLanguage.BANGLA -> if (h > 0) {
                "ফজর বাকি ${formatDigits(h, language)} ঘ. ${formatDigits(m, language)} মি."
            } else {
                "ফজর বাকি ${formatDigits(m, language)} মি."
            }
            AppLanguage.URDU -> if (h > 0) {
                "فجر تک ${formatDigits(h, language)} گھنٹہ ${formatDigits(m, language)} منٹ"
            } else {
                "فجر تک ${formatDigits(m, language)} منٹ"
            }
            AppLanguage.ENGLISH -> if (h > 0) {
                "${h}h ${m}m until Fajr"
            } else {
                "${m}m until Fajr"
            }
        }
    }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("shab_e_jummah_durood_deck_card"),
        cornerRadius = 22.dp,
        strongSurface = true,
        borderColor = cardBorder,
        borderWidth = 1.15.dp,
        contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Header row: Badge + title + Fajr countdown + Durood/Dua toggle pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    accent.copy(alpha = if (colors.isDark) 0.28f else 0.16f),
                                    goldAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.NightsStay,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "শবে জুমআর দরূদ শরীফ"
                            AppLanguage.URDU -> "شبِ جمعہ کے دُرودِ پاک"
                            AppLanguage.ENGLISH -> "Shab-e-Jummah Durood"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.titleText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${formatDigits(doneInTab, language)}/${formatDigits(activeItems.size, language)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (doneInTab == activeItems.size) colors.doneAccent else accent
                        )
                        if (remainingText != null) {
                            Text(
                                text = "•",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                            Text(
                                text = remainingText,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Compact Segmented Pill Switch: 6 Durood | 2 Duas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ShabDeckSegmentPill(
                    label = when (language) {
                        AppLanguage.BANGLA -> "৬টি দরূদ"
                        AppLanguage.URDU -> "۶ دُرود"
                        AppLanguage.ENGLISH -> "6 Durood"
                    },
                    selected = selectedKind == ShabEJummahItemKind.DUROOD,
                    accent = accent,
                    onClick = { selectedKind = ShabEJummahItemKind.DUROOD },
                    testTag = "shab_deck_tab_durood",
                    modifier = Modifier.weight(1f)
                )
                ShabDeckSegmentPill(
                    label = when (language) {
                        AppLanguage.BANGLA -> "২টি দোয়া"
                        AppLanguage.URDU -> "۲ دُعائیں"
                        AppLanguage.ENGLISH -> "2 Duas"
                    },
                    selected = selectedKind == ShabEJummahItemKind.DUA,
                    accent = accent,
                    onClick = { selectedKind = ShabEJummahItemKind.DUA },
                    testTag = "shab_deck_tab_dua",
                    modifier = Modifier.weight(1f)
                )
            }

            // Horizontal swipeable Liquid Glass deck
            AnimatedContent(
                targetState = selectedKind,
                transitionSpec = {
                    fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                },
                label = "shab_deck_kind_switch"
            ) { kind ->
                val items = remember(kind) {
                    if (kind == ShabEJummahItemKind.DUROOD) ShabEJummahDuroodBank.duroods
                    else ShabEJummahDuroodBank.duas
                }
                val pagerState = rememberPagerState(
                    initialPage = remember(items, completedIds) {
                        items.indexOfFirst { it.id !in completedIds }.coerceAtLeast(0)
                    },
                    pageCount = { items.size }
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalPager(
                        state = pagerState,
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        pageSpacing = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("shab_durood_pager")
                    ) { pageIndex ->
                        val item = items[pageIndex]
                        val isDone = item.id in completedIds
                        val targetCount = item.tasbihTarget.coerceAtLeast(1)
                        val currentCount = if (isDone) targetCount else (itemCounts[item.id] ?: 0).coerceIn(0, targetCount)
                        val pageOffset = ((pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction).absoluteValue

                        fun advanceAfterComplete(nextCompleted: Set<String>) {
                            val nextIncompleteAfter = ((pageIndex + 1)..items.lastIndex).firstOrNull { items[it].id !in nextCompleted }
                                ?: (0 until pageIndex).firstOrNull { items[it].id !in nextCompleted }
                            if (nextIncompleteAfter != null) {
                                scope.launch {
                                    delay(300)
                                    pagerState.animateScrollToPage(
                                        page = nextIncompleteAfter,
                                        animationSpec = tween(durationMillis = 380)
                                    )
                                }
                            } else if (kind == ShabEJummahItemKind.DUROOD) {
                                scope.launch {
                                    delay(380)
                                    selectedKind = ShabEJummahItemKind.DUA
                                    onShowMessage(
                                        when (language) {
                                            AppLanguage.BANGLA -> "মাশাআল্লাহ! ৬টি দরূদ সম্পন্ন হয়েছে — এখন ২টি দোয়া পড়ুন"
                                            AppLanguage.URDU -> "ماشاء اللہ! ۶ دُرود مکمل — اب ۲ دُعائیں پڑھیں"
                                            AppLanguage.ENGLISH -> "MashaAllah! All 6 Duroods done — now read the 2 Duas"
                                        }
                                    )
                                }
                            } else {
                                onShowMessage(
                                    when (language) {
                                        AppLanguage.BANGLA -> "মাশাআল্লাহ! শবে জুমআর ৬টি দরূদ ও ২টি দোয়া সম্পন্ন হয়েছে"
                                        AppLanguage.URDU -> "ماشاء اللہ! شبِ جمعہ کے تمام ۶ دُرود اور ۲ دُعائیں مکمل"
                                        AppLanguage.ENGLISH -> "MashaAllah! All 6 Duroods and 2 Duas completed"
                                    }
                                )
                            }
                        }

                        ShabEJummahSlideCard(
                            item = item,
                            totalInDeck = items.size,
                            language = language,
                            isDone = isDone,
                            currentCount = currentCount,
                            targetCount = targetCount,
                            goldAccent = goldAccent,
                            accent = accent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    val clamped = pageOffset.coerceIn(0f, 1f)
                                    val scale = lerp(1f, 0.94f, clamped)
                                    scaleX = scale
                                    scaleY = scale
                                    alpha = lerp(1f, 0.72f, clamped)
                                },
                            onToggleDone = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val nextSet = completedIds.toMutableSet()
                                val nextCounts = itemCounts.toMutableMap()
                                val markedNow = if (isDone) {
                                    nextSet.remove(item.id)
                                    nextCounts.remove(item.id)
                                    false
                                } else {
                                    nextSet.add(item.id)
                                    nextCounts[item.id] = targetCount
                                    true
                                }
                                completedIds = nextSet
                                itemCounts = nextCounts
                                saveShabProgress(context, sessionKey, nextSet, nextCounts)
                                if (markedNow) {
                                    advanceAfterComplete(nextSet)
                                }
                            },
                            onCountTap = {
                                if (isDone) return@ShabEJummahSlideCard
                                val nextVal = (currentCount + 1).coerceAtMost(targetCount)
                                val nextCounts = itemCounts.toMutableMap().apply { put(item.id, nextVal) }
                                val nextSet = completedIds.toMutableSet()
                                val finishedNow = nextVal >= targetCount
                                if (finishedNow) {
                                    nextSet.add(item.id)
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                } else {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                itemCounts = nextCounts
                                completedIds = nextSet
                                saveShabProgress(context, sessionKey, nextSet, nextCounts)
                                if (finishedNow) {
                                    advanceAfterComplete(nextSet)
                                }
                            },
                            onResetCount = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                val nextCounts = itemCounts.toMutableMap().apply { remove(item.id) }
                                val nextSet = completedIds.toMutableSet().apply { remove(item.id) }
                                itemCounts = nextCounts
                                completedIds = nextSet
                                saveShabProgress(context, sessionKey, nextSet, nextCounts)
                            },
                            onCopy = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                val textToCopy = buildString {
                                    append(item.title(language))
                                    append("\n\n")
                                    append(item.arabicText)
                                    val tr = item.translation(language)
                                    if (tr.isNotBlank()) {
                                        append("\n\n")
                                        append(tr)
                                    }
                                    append("\n\n")
                                    append(item.fazilat(language))
                                    append("\n")
                                    append(item.reference(language))
                                }
                                cm?.setPrimaryClip(ClipData.newPlainText(item.title(language), textToCopy))
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onShowMessage(
                                    when (language) {
                                        AppLanguage.BANGLA -> "দরূদ শরীফ কপি হয়েছে"
                                        AppLanguage.URDU -> "دُرود شریف کاپی ہو گیا"
                                        AppLanguage.ENGLISH -> "Copied to clipboard"
                                    }
                                )
                            },
                            onOpenFullscreen = {
                                fullscreenItem = item
                            }
                        )
                    }

                    // Bottom pager dots & subtle swipe hint
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            repeat(items.size) { dotIdx ->
                                val isSelected = pagerState.currentPage == dotIdx
                                val dotDone = items[dotIdx].id in completedIds
                                val dotColor by animateColorAsState(
                                    targetValue = when {
                                        isSelected -> accent
                                        dotDone -> colors.doneAccent.copy(alpha = 0.72f)
                                        else -> colors.mutedText.copy(alpha = 0.30f)
                                    },
                                    label = "shab_dot_color"
                                )
                                Box(
                                    modifier = Modifier
                                        .height(6.dp)
                                        .width(if (isSelected) 18.dp else 6.dp)
                                        .clip(CircleShape)
                                        .background(dotColor)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> if (pagerState.currentPage < items.lastIndex) "পরবর্তী স্লাইড" else "সবগুলো দেখেছেন"
                                    AppLanguage.URDU -> if (pagerState.currentPage < items.lastIndex) "سوائپ کریں" else "مکمل"
                                    AppLanguage.ENGLISH -> if (pagerState.currentPage < items.lastIndex) "Swipe next" else "All viewed"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = colors.mutedText
                            )
                            if (pagerState.currentPage < items.lastIndex) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = colors.mutedText,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fullscreenItem?.let { item ->
        val isDone = item.id in completedIds
        val targetCount = item.tasbihTarget.coerceAtLeast(1)
        val currentCount = if (isDone) targetCount else (itemCounts[item.id] ?: 0).coerceIn(0, targetCount)
        val deckForItem = if (item.kind == ShabEJummahItemKind.DUROOD) {
            ShabEJummahDuroodBank.duroods
        } else {
            ShabEJummahDuroodBank.duas
        }

        fun advanceFullscreen(nextCompleted: Set<String>) {
            val curIdx = deckForItem.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
            val nextInDeck = ((curIdx + 1)..deckForItem.lastIndex).firstOrNull { deckForItem[it].id !in nextCompleted }
                ?: (0 until curIdx).firstOrNull { deckForItem[it].id !in nextCompleted }
            if (nextInDeck != null) {
                scope.launch {
                    delay(260)
                    fullscreenItem = deckForItem[nextInDeck]
                }
            } else if (item.kind == ShabEJummahItemKind.DUROOD) {
                scope.launch {
                    delay(320)
                    selectedKind = ShabEJummahItemKind.DUA
                    val nextDua = ShabEJummahDuroodBank.duas.firstOrNull { it.id !in nextCompleted }
                        ?: ShabEJummahDuroodBank.duas.firstOrNull()
                    fullscreenItem = nextDua
                    onShowMessage(
                        when (language) {
                            AppLanguage.BANGLA -> "মাশাআল্লাহ! ৬টি দরূদ সম্পন্ন হয়েছে — এখন ২টি দোয়া পড়ুন"
                            AppLanguage.URDU -> "ماشاء اللہ! ۶ دُرود مکمل — اب ۲ دُعائیں پڑھیں"
                            AppLanguage.ENGLISH -> "MashaAllah! All 6 Duroods done — now read the 2 Duas"
                        }
                    )
                }
            }
        }

        ShabEJummahFullscreenDialog(
            item = item,
            totalInDeck = deckForItem.size,
            language = language,
            isDone = isDone,
            currentCount = currentCount,
            targetCount = targetCount,
            goldAccent = goldAccent,
            accent = accent,
            onDismiss = { fullscreenItem = null },
            onToggleDone = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                val nextSet = completedIds.toMutableSet()
                val nextCounts = itemCounts.toMutableMap()
                val markedNow = if (isDone) {
                    nextSet.remove(item.id)
                    nextCounts.remove(item.id)
                    false
                } else {
                    nextSet.add(item.id)
                    nextCounts[item.id] = targetCount
                    true
                }
                completedIds = nextSet
                itemCounts = nextCounts
                saveShabProgress(context, sessionKey, nextSet, nextCounts)
                if (markedNow) advanceFullscreen(nextSet)
            },
            onCountTap = {
                if (isDone) return@ShabEJummahFullscreenDialog
                val nextVal = (currentCount + 1).coerceAtMost(targetCount)
                val nextCounts = itemCounts.toMutableMap().apply { put(item.id, nextVal) }
                val nextSet = completedIds.toMutableSet()
                val finishedNow = nextVal >= targetCount
                if (finishedNow) {
                    nextSet.add(item.id)
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                } else {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                itemCounts = nextCounts
                completedIds = nextSet
                saveShabProgress(context, sessionKey, nextSet, nextCounts)
                if (finishedNow) advanceFullscreen(nextSet)
            },
            onCopy = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                val textToCopy = buildString {
                    append(item.title(language))
                    append("\n\n")
                    append(item.arabicText)
                    val tr = item.translation(language)
                    if (tr.isNotBlank()) {
                        append("\n\n")
                        append(tr)
                    }
                    append("\n\n")
                    append(item.fazilat(language))
                    append("\n")
                    append(item.reference(language))
                }
                cm?.setPrimaryClip(ClipData.newPlainText(item.title(language), textToCopy))
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onShowMessage(
                    when (language) {
                        AppLanguage.BANGLA -> "দরূদ শরীফ কপি হয়েছে"
                        AppLanguage.URDU -> "دُرود شریف کاپی ہو گیا"
                        AppLanguage.ENGLISH -> "Copied to clipboard"
                    }
                )
            }
        )
    }
}

@Composable
private fun ShabDeckSegmentPill(
    label: String,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)
        else colors.glassSurface.copy(alpha = if (colors.isDark) 0.40f else 0.55f),
        border = BorderStroke(
            width = if (selected) 1.dp else 0.7.dp,
            color = if (selected) accent.copy(alpha = 0.58f) else colors.glassBorder.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                ),
                color = if (selected) accent else colors.bodyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ShabEJummahSlideCard(
    item: ShabEJummahItem,
    totalInDeck: Int,
    language: AppLanguage,
    isDone: Boolean,
    currentCount: Int,
    targetCount: Int,
    goldAccent: Color,
    accent: Color,
    onToggleDone: () -> Unit,
    onCountTap: () -> Unit,
    onResetCount: () -> Unit,
    onCopy: () -> Unit,
    onOpenFullscreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val surfaceBg = if (colors.isDark) {
        if (isDone) colors.doneAccent.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.055f)
    } else {
        if (isDone) colors.doneAccent.copy(alpha = 0.07f) else Color.White.copy(alpha = 0.72f)
    }
    val innerBorder = if (isDone) colors.doneAccent.copy(alpha = 0.45f) else colors.glassBorder.copy(alpha = 0.75f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = surfaceBg,
        border = BorderStroke(0.95.dp, innerBorder),
        modifier = modifier.testTag("shab_slide_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Top Row: Index badge + Title + Mark Read chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                    border = BorderStroke(0.7.dp, accent.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "${formatDigits(item.index, language)}/${formatDigits(totalInDeck, language)}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = item.title(language),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.titleText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    onClick = onToggleDone,
                    shape = CircleShape,
                    color = if (isDone) colors.doneAccent.copy(alpha = 0.18f) else accent.copy(alpha = 0.12f),
                    border = BorderStroke(
                        0.8.dp,
                        if (isDone) colors.doneAccent.copy(alpha = 0.55f) else accent.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("shab_done_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (isDone) colors.doneAccent else accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> if (isDone) "পড়েছি" else "পড়ুন"
                                AppLanguage.URDU -> if (isDone) "پڑھ لیا" else "پڑھا"
                                AppLanguage.ENGLISH -> if (isDone) "Done" else "Read"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (isDone) colors.doneAccent else accent
                        )
                    }
                }
            }

            // Highlighted Arabic Durood / Dua Container
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = goldAccent.copy(alpha = if (colors.isDark) 0.10f else 0.08f),
                border = BorderStroke(0.85.dp, goldAccent.copy(alpha = if (colors.isDark) 0.28f else 0.26f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = item.arabicText,
                        fontFamily = fonts.arabic,
                        fontSize = 19.sp,
                        lineHeight = 35.sp,
                        color = colors.titleText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            // Localized meaning/translation preview (full text in fullscreen reader)
            val trText = item.translation(language)
            if (trText.isNotBlank()) {
                Text(
                    text = trText,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                    color = colors.bodyText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Count + How-to-read concise badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accent.copy(alpha = if (colors.isDark) 0.14f else 0.09f),
                    border = BorderStroke(0.6.dp, accent.copy(alpha = 0.25f)),
                    modifier = Modifier.weight(0.44f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Repeat,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = item.countLabel(language),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = goldAccent.copy(alpha = if (colors.isDark) 0.13f else 0.08f),
                    border = BorderStroke(0.6.dp, goldAccent.copy(alpha = 0.24f)),
                    modifier = Modifier.weight(0.56f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = goldAccent,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(14.dp)
                        )
                        Text(
                            text = item.howToRead(language),
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.titleText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Fazilat (Virtue) block
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = goldAccent,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(14.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "ফযীলত: ${item.fazilat(language)}"
                            AppLanguage.URDU -> "فضیلت: ${item.fazilat(language)}"
                            AppLanguage.ENGLISH -> "Virtue: ${item.fazilat(language)}"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                        color = colors.bodyText
                    )
                    Text(
                        text = item.reference(language),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = colors.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Bottom quick action strip: Inline progress counter + Reset + Fullscreen + Copy
            val fillRatio by animateFloatAsState(
                targetValue = (currentCount.toFloat() / targetCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                animationSpec = tween(durationMillis = 220),
                label = "shab_inline_fill"
            )
            val counterColor = if (isDone) colors.doneAccent else accent
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onCountTap,
                    shape = CircleShape,
                    color = counterColor.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                    border = BorderStroke(
                        if (isDone) 1.dp else 0.85.dp,
                        counterColor.copy(alpha = if (isDone) 0.62f else 0.36f)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("shab_tasbih_${item.id}")
                ) {
                    Box {
                        // Animated inline progress fill
                        Box(modifier = Modifier.matchParentSize()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(fillRatio)
                                    .background(counterColor.copy(alpha = if (colors.isDark) 0.28f else 0.18f))
                            )
                        }
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = counterColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> if (isDone) {
                                        "পড়া হয়েছে • ${formatDigits(targetCount, language)}/${formatDigits(targetCount, language)}"
                                    } else {
                                        "পাঠ করুন • ${formatDigits(currentCount, language)}/${formatDigits(targetCount, language)}"
                                    }
                                    AppLanguage.URDU -> if (isDone) {
                                        "مکمل • ${formatDigits(targetCount, language)}/${formatDigits(targetCount, language)}"
                                    } else {
                                        "پڑھیں • ${formatDigits(currentCount, language)}/${formatDigits(targetCount, language)}"
                                    }
                                    AppLanguage.ENGLISH -> if (isDone) {
                                        "Done • $targetCount/$targetCount"
                                    } else {
                                        "Count • $currentCount/$targetCount"
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = counterColor,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                if (currentCount > 0 && !isDone) {
                    IconButton(
                        onClick = onResetCount,
                        modifier = Modifier.testTag("shab_reset_${item.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = when (language) {
                                AppLanguage.BANGLA -> "রিসেট করুন"
                                AppLanguage.URDU -> "ری سیٹ"
                                AppLanguage.ENGLISH -> "Reset count"
                            },
                            tint = colors.mutedText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = onOpenFullscreen,
                    modifier = Modifier.testTag("shab_fullscreen_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.OpenInFull,
                        contentDescription = when (language) {
                            AppLanguage.BANGLA -> "বড় করে পড়ুন"
                            AppLanguage.URDU -> "بڑے حروف میں پڑھیں"
                            AppLanguage.ENGLISH -> "Read fullscreen"
                        },
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("shab_copy_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = when (language) {
                            AppLanguage.BANGLA -> "কপি করুন"
                            AppLanguage.URDU -> "کاپی کریں"
                            AppLanguage.ENGLISH -> "Copy"
                        },
                        tint = colors.mutedText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ShabEJummahFullscreenDialog(
    item: ShabEJummahItem,
    totalInDeck: Int,
    language: AppLanguage,
    isDone: Boolean,
    currentCount: Int,
    targetCount: Int,
    goldAccent: Color,
    accent: Color,
    onDismiss: () -> Unit,
    onToggleDone: () -> Unit,
    onCountTap: () -> Unit,
    onCopy: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val dialogBg = if (colors.isDark) Color(0xFF0A1416) else Color(0xFFF7FBF9)
    val surfaceCard = if (colors.isDark) Color(0xFF102023) else Color.White

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 20.dp)
                .testTag("shab_fullscreen_dialog"),
            shape = RoundedCornerShape(26.dp),
            color = dialogBg,
            border = BorderStroke(1.dp, goldAccent.copy(alpha = if (colors.isDark) 0.36f else 0.30f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                    ) {
                        Text(
                            text = "${formatDigits(item.index, language)}/${formatDigits(totalInDeck, language)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = item.title(language),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.titleText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("shab_fullscreen_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = when (language) {
                                AppLanguage.BANGLA -> "বন্ধ করুন"
                                AppLanguage.URDU -> "بند کریں"
                                AppLanguage.ENGLISH -> "Close"
                            },
                            tint = colors.titleText
                        )
                    }
                }

                // Scrollable serene content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Large Arabic RTL display
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = goldAccent.copy(alpha = if (colors.isDark) 0.11f else 0.08f),
                        border = BorderStroke(1.dp, goldAccent.copy(alpha = if (colors.isDark) 0.34f else 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = item.arabicText,
                                fontFamily = fonts.arabic,
                                fontSize = 27.sp,
                                lineHeight = 48.sp,
                                color = colors.titleText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 20.dp)
                            )
                        }
                    }

                    // Meaning / translation
                    val trText = item.translation(language)
                    if (trText.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = surfaceCard,
                            border = BorderStroke(0.8.dp, colors.glassBorder.copy(alpha = 0.65f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "অর্থ"
                                        AppLanguage.URDU -> "ترجمہ"
                                        AppLanguage.ENGLISH -> "Meaning"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = accent
                                )
                                Text(
                                    text = trText,
                                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 25.sp),
                                    color = colors.titleText
                                )
                            }
                        }
                    }

                    // Count & How to read
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = accent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                            modifier = Modifier.weight(0.45f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Repeat,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = item.countLabel(language),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.titleText
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = goldAccent.copy(alpha = if (colors.isDark) 0.15f else 0.09f),
                            modifier = Modifier.weight(0.55f)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Schedule,
                                    contentDescription = null,
                                    tint = goldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = item.howToRead(language),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.titleText
                                )
                            }
                        }
                    }

                    // Virtue & Reference
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = surfaceCard,
                        border = BorderStroke(0.8.dp, colors.glassBorder.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = goldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.BANGLA -> "ফযীলত ও তথ্যসূত্র"
                                        AppLanguage.URDU -> "فضیلت اور حوالہ"
                                        AppLanguage.ENGLISH -> "Virtue & Reference"
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = goldAccent
                                )
                            }
                            Text(
                                text = item.fazilat(language),
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 23.sp),
                                color = colors.bodyText
                            )
                            Text(
                                text = item.reference(language),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                    }
                }

                // Bottom action strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onToggleDone,
                        shape = CircleShape,
                        color = if (isDone) colors.doneAccent.copy(alpha = 0.20f) else accent.copy(alpha = 0.14f),
                        border = BorderStroke(
                            1.dp,
                            if (isDone) colors.doneAccent.copy(alpha = 0.60f) else accent.copy(alpha = 0.42f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("shab_fullscreen_done_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isDone) colors.doneAccent else accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> if (isDone) "পড়েছি" else "পড়া হয়েছে"
                                    AppLanguage.URDU -> if (isDone) "پڑھ لیا" else "پڑھا"
                                    AppLanguage.ENGLISH -> if (isDone) "Done" else "Mark Read"
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isDone) colors.doneAccent else accent
                            )
                        }
                    }

                    Surface(
                        onClick = onCountTap,
                        shape = CircleShape,
                        color = if (isDone) colors.doneAccent else accent,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("shab_fullscreen_tasbih_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> if (isDone) {
                                        "সম্পন্ন ${formatDigits(targetCount, language)}/${formatDigits(targetCount, language)}"
                                    } else {
                                        "গণনা ${formatDigits(currentCount, language)}/${formatDigits(targetCount, language)}"
                                    }
                                    AppLanguage.URDU -> if (isDone) {
                                        "مکمل ${formatDigits(targetCount, language)}/${formatDigits(targetCount, language)}"
                                    } else {
                                        "گنیں ${formatDigits(currentCount, language)}/${formatDigits(targetCount, language)}"
                                    }
                                    AppLanguage.ENGLISH -> if (isDone) {
                                        "Done $targetCount/$targetCount"
                                    } else {
                                        "Count $currentCount/$targetCount"
                                    }
                                },
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }

                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("shab_fullscreen_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = when (language) {
                                AppLanguage.BANGLA -> "কপি করুন"
                                AppLanguage.URDU -> "کاپی کریں"
                                AppLanguage.ENGLISH -> "Copy"
                            },
                            tint = colors.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
