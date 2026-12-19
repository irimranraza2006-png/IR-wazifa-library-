package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.util.ArabicAudioPlayer
import com.example.util.QuranAudioPlayer
import com.example.data.model.AppLanguage
import com.example.data.model.QuranChapter
import com.example.data.model.QuranSurahTafsirIntro
import com.example.data.model.QuranTafsirEntry
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

fun copyTextToClipboard(
    context: Context,
    label: String,
    text: String,
    toastMsg: String
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
}

fun shareTextChooser(
    context: Context,
    title: String,
    text: String
) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(sendIntent, title).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(chooser)
}

data class TafsirSheetRequest(
    val surahNumber: Int,
    val ayahNumber: Int? = null, // null when viewing Surah-level Tafsir Introduction
    val arabicAyahText: String = "",
    val ayahEntry: QuranTafsirEntry? = null,
    val surahIntro: QuranSurahTafsirIntro? = null
)

private val ANY_BRACE_CLAUSE_REGEX = Regex("""\{([^}]+)\}""")

private data class ParsedTafsirBlock(
    val clauseHeader: String? = null,
    val body: String = ""
)

private fun parseTafsirBlocks(rawText: String): List<ParsedTafsirBlock> {
    if (rawText.isBlank()) return emptyList()
    val rawParagraphs = rawText.split(Regex("""\n{2,}"""))
    val result = mutableListOf<ParsedTafsirBlock>()
    for (rawPara in rawParagraphs) {
        val trimmed = rawPara.trim()
        if (trimmed.isEmpty()) continue
        val matches = ANY_BRACE_CLAUSE_REGEX.findAll(trimmed).toList()
        if (matches.isEmpty()) {
            val cleaned = cleanDisplayProse(trimmed)
            if (cleaned.isNotBlank()) {
                result.add(ParsedTafsirBlock(body = cleaned))
            }
        } else {
            val preface = cleanDisplayProse(trimmed.substring(0, matches.first().range.first))
            if (preface.isNotBlank()) {
                result.add(ParsedTafsirBlock(body = preface))
            }
            matches.forEachIndexed { idx, match ->
                val clauseContent = cleanDisplayProse(match.groupValues[1])
                val nextStart = match.range.last + 1
                val nextEnd = if (idx < matches.lastIndex) matches[idx + 1].range.first else trimmed.length
                val after = cleanDisplayProse(trimmed.substring(nextStart, nextEnd))
                if (clauseContent.isNotBlank() || after.isNotBlank()) {
                    result.add(
                        ParsedTafsirBlock(
                            clauseHeader = clauseContent.takeIf { it.isNotBlank() },
                            body = after
                        )
                    )
                }
            }
        }
    }
    return result
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranTafsirModalSheet(
    request: TafsirSheetRequest,
    chapter: QuranChapter?,
    useStandardHafsNumbering: Boolean = true,
    onPrevAyah: (() -> Unit)? = null,
    onNextAyah: (() -> Unit)? = null,
    canPrevAyah: Boolean = false,
    canNextAyah: Boolean = false,
    onAskAiAboutAyah: ((String) -> Unit)? = null,
    onSelectTafsirLanguage: ((AppLanguage) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val audioState by QuranAudioPlayer.state.collectAsStateWithLifecycle()
    val ttsPlayingId by ArabicAudioPlayer.playingId.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { ArabicAudioPlayer.stop() }
    }

    val hasBangla = remember(request) {
        (request.ayahEntry?.resolveForDisplay(AppLanguage.BANGLA) != null) ||
            (request.surahIntro?.resolveForDisplay(AppLanguage.BANGLA) != null)
    }
    val hasUrdu = remember(request) {
        (request.ayahEntry?.resolveForDisplay(AppLanguage.URDU) != null) ||
            (request.surahIntro?.resolveForDisplay(AppLanguage.URDU) != null)
    }
    val hasEnglish = remember(request) {
        (request.ayahEntry?.resolveForDisplay(AppLanguage.ENGLISH) != null) ||
            (request.surahIntro?.resolveForDisplay(AppLanguage.ENGLISH) != null)
    }
    val availableTafsirLangs = remember(hasBangla, hasUrdu, hasEnglish) {
        buildList {
            if (hasBangla) add(AppLanguage.BANGLA)
            if (hasUrdu) add(AppLanguage.URDU)
            if (hasEnglish) add(AppLanguage.ENGLISH)
        }
    }

    val preferredLang = settings.tafsirLanguage
    val resolved: Pair<String, AppLanguage>? = remember(request, preferredLang) {
        request.ayahEntry?.resolveForDisplay(preferredLang)
            ?: request.surahIntro?.resolveForDisplay(preferredLang)
    }
    val rawTafsirText = resolved?.first ?: ""
    val tafsirLang = resolved?.second ?: preferredLang
    androidx.compose.runtime.LaunchedEffect(resolved) {
        if (resolved == null) {
            onDismiss()
        }
    }
    if (resolved == null) return

    val isTafsirRtl = tafsirLang == AppLanguage.URDU
    val tafsirFont = when (tafsirLang) {
        AppLanguage.URDU -> fonts.urdu
        AppLanguage.BANGLA -> fonts.bangla
        AppLanguage.ENGLISH -> fonts.english
    }
    val sourceLabel = remember(request, tafsirLang) {
        val src = request.ayahEntry?.source ?: request.surahIntro?.source
        src?.get(tafsirLang)?.takeIf { it.isNotBlank() }
            ?: strings.quranTafsirTitle
    }

    val surahLabel = remember(request.surahNumber, chapter, tafsirLang) {
        formatSurahLabelWithoutTransliteration(
            chapter = chapter,
            lang = tafsirLang,
            formattedNumber = formatDigits(request.surahNumber, tafsirLang)
        )
    }

    val referenceBadge = remember(request, tafsirLang, strings) {
        val entry = request.ayahEntry
        val range = entry?.rangeFor(tafsirLang)
        when {
            entry == null || request.ayahNumber == null || range == null || range.first <= 0 -> {
                strings.quranSurahTafsirIntroBtn
            }
            entry.isGroupedFor(tafsirLang) -> {
                val sFmt = formatDigits(entry.surahNumber, tafsirLang)
                val fromFmt = formatDigits(range.first, tafsirLang)
                val toFmt = formatDigits(range.last, tafsirLang)
                "${strings.quranCombinedAyahsPrefix} $sFmt:$fromFmt–$toFmt"
            }
            else -> {
                val sFmt = formatDigits(entry.surahNumber, tafsirLang)
                val aFmt = formatDigits(range.first, tafsirLang)
                "${strings.ayahLabel} $sFmt:$aFmt"
            }
        }
    }

    val parsedBlocks = remember(rawTafsirText) { parseTafsirBlocks(rawTafsirText) }

    // Dedicated reading size for Tafsir (Urdu Nastaliq needs comfortable sizing & generous line-height)
    var tafsirFontSizeSp by remember(settings.bodyFontSizeSp, tafsirLang) {
        mutableFloatStateOf(
            if (tafsirLang == AppLanguage.URDU) {
                (settings.bodyFontSizeSp + 2f).coerceIn(16f, 28f)
            } else {
                settings.bodyFontSizeSp.coerceIn(14f, 26f)
            }
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassSurfaceStrong,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier
            .fillMaxHeight(0.90f)
            .testTag("quran_tafsir_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // Sticky Header Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = strings.quranTafsirTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IslamicRichText(
                        text = "$surahLabel, $referenceBadge",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tafsir_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = strings.close,
                        tint = colors.titleText,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            // Source Badge Strip + Inline Single-Language Tafsir Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.11f),
                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    IslamicRichText(
                        text = sourceLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.primaryAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                if (onSelectTafsirLanguage != null && availableTafsirLangs.size > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 8.dp)
                    ) {
                        availableTafsirLangs.forEach { option ->
                            val isSelected = tafsirLang == option
                            Surface(
                                onClick = { onSelectTafsirLanguage(option) },
                                shape = CircleShape,
                                color = if (isSelected) colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.18f) else colors.glassSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) colors.primaryAccent else colors.glassBorder
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("tafsir_lang_chip_${option.code}")
                            ) {
                                Text(
                                    text = if (option == AppLanguage.ENGLISH) "EN" else option.nativeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) colors.primaryAccent else colors.bodyText,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)
                                )
                            }
                        }
                    }
                }
            }

            val context = LocalContext.current
            val shareFormattedText = remember(surahLabel, referenceBadge, request.arabicAyahText, rawTafsirText, sourceLabel) {
                buildString {
                    append(surahLabel)
                    append(", ")
                    append(referenceBadge)
                    append("\n")
                    if (request.arabicAyahText.isNotBlank()) {
                        append("\n")
                        append(request.arabicAyahText.trim())
                        append("\n")
                    }
                    append("\n[")
                    append(sourceLabel)
                    append("]\n")
                    append(rawTafsirText.trim())
                }
            }

            // Audio & Ask-AI row inside Tafsir modal
            val targetAyahNum = request.ayahNumber
            val audioKey = targetAyahNum?.let { "${request.surahNumber}:$it" }
            val isAyahPlaying = audioKey != null && audioState.activeKey == audioKey && audioState.isPlaying
            val isAyahPreparing = audioKey != null && audioState.activeKey == audioKey && audioState.isPreparing
            val tafsirTtsId = "tafsir_${request.surahNumber}_${request.ayahNumber ?: 0}"
            val isTafsirSpeaking = ttsPlayingId == tafsirTtsId

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (targetAyahNum != null && targetAyahNum > 0) {
                    Surface(
                        onClick = {
                            ArabicAudioPlayer.stop()
                            QuranAudioPlayer.togglePlayAyah(
                                context = context,
                                surahId = request.surahNumber,
                                ayahNumber = targetAyahNum,
                                qariId = settings.selectedQariId,
                                useStandardHafsNumbering = useStandardHafsNumbering
                            )
                        },
                        shape = CircleShape,
                        color = if (isAyahPlaying) colors.doneAccent.copy(alpha = 0.22f) else colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.11f),
                        border = BorderStroke(
                            1.dp,
                            if (isAyahPlaying) colors.doneAccent else colors.primaryAccent.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tafsir_play_ayah_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isAyahPreparing) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = colors.primaryAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (isAyahPlaying) Icons.Filled.StopCircle else Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isAyahPlaying) colors.doneAccent else colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = when (settings.language) {
                                    AppLanguage.BANGLA -> if (isAyahPlaying) " থামান" else " আয়াত শুনুন"
                                    AppLanguage.URDU -> if (isAyahPlaying) " روکیں" else " تلاوت سنیں"
                                    AppLanguage.ENGLISH -> if (isAyahPlaying) " Stop" else " Listen Ayah"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isAyahPlaying) colors.doneAccent else colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                Surface(
                    onClick = {
                        QuranAudioPlayer.stop()
                        ArabicAudioPlayer.toggleSpeak(
                            context = context,
                            id = tafsirTtsId,
                            arabicText = "",
                            fallbackText = rawTafsirText,
                            appLanguage = tafsirLang,
                            onError = { msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        )
                    },
                    shape = CircleShape,
                    color = if (isTafsirSpeaking) colors.secondaryAccent.copy(alpha = 0.22f) else colors.glassSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isTafsirSpeaking) colors.secondaryAccent else colors.glassBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("tafsir_tts_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = if (isTafsirSpeaking) Icons.Filled.StopCircle else Icons.Filled.VolumeUp,
                            contentDescription = null,
                            tint = if (isTafsirSpeaking) colors.secondaryAccent else colors.titleText,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = when (settings.language) {
                                AppLanguage.BANGLA -> if (isTafsirSpeaking) " থামান" else " তাফসীর শুনুন"
                                AppLanguage.URDU -> if (isTafsirSpeaking) " روکیں" else " تفسیر سنیں"
                                AppLanguage.ENGLISH -> if (isTafsirSpeaking) " Stop" else " Read Tafsir"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isTafsirSpeaking) colors.secondaryAccent else colors.titleText,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = {
                        copyTextToClipboard(
                            context = context,
                            label = "$surahLabel, $referenceBadge",
                            text = shareFormattedText,
                            toastMsg = strings.copiedToClipboardMsg
                        )
                    },
                    shape = CircleShape,
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tafsir_copy_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ContentCopy,
                            contentDescription = strings.copyBtnLabel,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.copyBtnLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Surface(
                    onClick = {
                        shareTextChooser(
                            context = context,
                            title = "$surahLabel, $referenceBadge",
                            text = shareFormattedText
                        )
                    },
                    shape = CircleShape,
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("tafsir_share_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = strings.shareBtnLabel,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = strings.shareBtnLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (onAskAiAboutAyah != null) {
                    val askPrompt = remember(surahLabel, referenceBadge, request.arabicAyahText, settings.language) {
                        when (settings.language) {
                            AppLanguage.BANGLA -> "$surahLabel ($referenceBadge) আয়াতটির সহজ শিক্ষা, শানে নুযূল ও আমাদের দৈনন্দিন আমলি দিক কী?"
                            AppLanguage.URDU -> "$surahLabel ($referenceBadge) کی آیت کا خلاصہ، شانِ نزول اور عملی پیغام بیان کریں۔"
                            AppLanguage.ENGLISH -> "Explain the key lessons, context (Shan-e-Nuzul), and practical guidance of $surahLabel ($referenceBadge)."
                        }
                    }
                    Surface(
                        onClick = { onAskAiAboutAyah(askPrompt) },
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.13f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tafsir_ask_ai_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = when (settings.language) {
                                    AppLanguage.BANGLA -> " এআই প্রশ্ন"
                                    AppLanguage.URDU -> " AI سوال"
                                    AppLanguage.ENGLISH -> " Ask AI"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (onPrevAyah != null || onNextAyah != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { if (canPrevAyah) onPrevAyah?.invoke() },
                        enabled = canPrevAyah,
                        shape = CircleShape,
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tafsir_prev_ayah_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = if (canPrevAyah) colors.primaryAccent else colors.mutedText.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = when (settings.language) {
                                    AppLanguage.BANGLA -> "আগের আয়াত"
                                    AppLanguage.URDU -> "پچھلی آیت"
                                    AppLanguage.ENGLISH -> "Prev Ayah"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (canPrevAyah) colors.titleText else colors.mutedText.copy(alpha = 0.45f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Surface(
                        onClick = { if (canNextAyah) onNextAyah?.invoke() },
                        enabled = canNextAyah,
                        shape = CircleShape,
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("tafsir_next_ayah_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = when (settings.language) {
                                    AppLanguage.BANGLA -> "পরের আয়াত"
                                    AppLanguage.URDU -> "اگلی آیت"
                                    AppLanguage.ENGLISH -> "Next Ayah"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (canNextAyah) colors.titleText else colors.mutedText.copy(alpha = 0.45f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = if (canNextAyah) colors.primaryAccent else colors.mutedText.copy(alpha = 0.45f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(
                color = colors.glassBorder.copy(alpha = 0.65f),
                modifier = Modifier.padding(top = 6.dp)
            )

            // Scrollable Tafsir Content (LazyColumn for smooth performance on long Tafsir entries)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Contextual Arabic Ayah card at top when viewing an ayah's Tafsir (always pure Arabic)
                val activeAyahNum = request.ayahNumber
                val boxScale = settings.textBoxSizeScale
                if (activeAyahNum != null && activeAyahNum > 0 && request.arabicAyahText.isNotBlank()) {
                    item(key = "tafsir_context_arabic") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape((16f * boxScale).dp),
                            color = colors.arabicSurface,
                            border = BorderStroke(1.dp, colors.glassBorder)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                ArabicAyahWithCircleMarker(
                                    arabicText = request.arabicAyahText,
                                    ayahNumber = activeAyahNum,
                                    fontSizeSp = (settings.arabicFontSizeSp - 2f).coerceAtLeast(20f),
                                    lineHeightMultiplier = settings.arabicLineHeightMultiplier,
                                    textColor = colors.titleText,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = (14f * boxScale).dp,
                                            vertical = (12f * boxScale).dp
                                        )
                                )
                            }
                        }
                    }
                }

                itemsIndexed(
                    items = parsedBlocks,
                    key = { idx, _ -> "tafsir_p_$idx" }
                ) { idx, block ->
                    TafsirParagraphItem(
                        block = block,
                        isFirst = idx == 0,
                        isRtl = isTafsirRtl,
                        bodyFont = tafsirFont,
                        arabicFont = fonts.arabic,
                        fontSizeSp = tafsirFontSizeSp,
                        boxScale = boxScale,
                        titleColor = colors.titleText,
                        bodyColor = colors.bodyText,
                        accentColor = colors.primaryAccent,
                        mutedColor = colors.mutedText,
                        surfaceColor = colors.glassSurface,
                        borderColor = colors.glassBorder
                    )
                }

                item(key = "tafsir_bottom_spacer") {
                    Spacer(modifier = Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun TafsirParagraphItem(
    block: ParsedTafsirBlock,
    isFirst: Boolean,
    isRtl: Boolean,
    bodyFont: FontFamily,
    arabicFont: FontFamily,
    fontSizeSp: Float,
    boxScale: Float,
    titleColor: Color,
    bodyColor: Color,
    accentColor: Color,
    mutedColor: Color,
    surfaceColor: Color,
    borderColor: Color
) {
    val lineHeightSp = if (isRtl) (fontSizeSp * 2.05f).sp else (fontSizeSp * 1.56f).sp
    val headerContent = block.clauseHeader
    val bodyRemainder = block.body

    CompositionLocalProvider(
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        if (!headerContent.isNullOrBlank()) {
            val colonIndex = headerContent.indexOf(':').takeIf { it >= 0 }
                ?: headerContent.indexOf('：')

            val formattedHeader: AnnotatedString = remember(
                headerContent,
                colonIndex,
                arabicFont,
                bodyFont,
                accentColor,
                titleColor,
                fontSizeSp
            ) {
                buildAnnotatedString {
                    if (colonIndex >= 0) {
                        val arabicPhrase = headerContent.substring(0, colonIndex).trim()
                        val meaningPhrase = headerContent.substring(colonIndex + 1).trim()
                        withStyle(
                            SpanStyle(
                                fontFamily = arabicFont,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                fontSize = (fontSizeSp + 2.5f).sp
                            )
                        ) {
                            append(arabicPhrase)
                        }
                        if (meaningPhrase.isNotBlank()) {
                            withStyle(
                                SpanStyle(
                                    fontFamily = bodyFont,
                                    fontWeight = FontWeight.SemiBold,
                                    color = titleColor,
                                    fontSize = fontSizeSp.sp
                                )
                            ) {
                                append(" : ")
                                append(meaningPhrase)
                            }
                        }
                    } else {
                        withStyle(
                            SpanStyle(
                                fontFamily = arabicFont,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                fontSize = (fontSizeSp + 2.5f).sp
                            )
                        ) {
                            append(headerContent)
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape((14f * boxScale).dp),
                color = surfaceColor.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, borderColor.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = (13f * boxScale).dp,
                            vertical = (10f * boxScale).dp
                        ),
                    verticalArrangement = Arrangement.spacedBy((7f * boxScale).dp)
                ) {
                    Text(
                        text = formattedHeader,
                        lineHeight = if (isRtl) (fontSizeSp * 2.1f).sp else (fontSizeSp * 1.55f).sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (bodyRemainder.isNotBlank()) {
                        HorizontalDivider(color = borderColor.copy(alpha = 0.40f))
                        if (isRtl) {
                            Text(
                                text = bodyRemainder,
                                fontFamily = bodyFont,
                                fontSize = fontSizeSp.sp,
                                lineHeight = lineHeightSp,
                                color = bodyColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            StructuredProseView(
                                text = bodyRemainder,
                                bodyStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = bodyFont,
                                    fontSize = fontSizeSp.sp,
                                    lineHeight = lineHeightSp
                                ),
                                bodyColor = bodyColor,
                                accentColor = accentColor,
                                mutedColor = mutedColor,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        } else if (bodyRemainder.isNotBlank()) {
            val isStructuredHeading = listOf(
                "মূল বিষয়", "শানে নুযূল", "শানে নুযুল", "ব্যাখ্যা", "তাফসীর", "আমলি শিক্ষা", "শিক্ষা",
                "خلاصہ", "شان نزول", "تفسیر", "Summary", "Context", "Lesson"
            ).any { key -> bodyRemainder.startsWith(key, ignoreCase = true) }
            val isHeadingLine = isStructuredHeading || (bodyRemainder.length <= 75 &&
                (bodyRemainder.endsWith(":") || bodyRemainder.endsWith("؟") || isFirst))
            if (isStructuredHeading) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentColor.copy(alpha = 0.12f),
                    border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IslamicRichText(
                        text = bodyRemainder,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = bodyFont,
                            fontSize = (fontSizeSp + 1f).sp,
                            lineHeight = lineHeightSp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = accentColor,
                        arabicColor = titleColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            } else if (isRtl) {
                Text(
                    text = bodyRemainder,
                    fontFamily = bodyFont,
                    fontSize = if (isHeadingLine) (fontSizeSp + 1.5f).sp else fontSizeSp.sp,
                    lineHeight = lineHeightSp,
                    fontWeight = if (isHeadingLine) FontWeight.Bold else FontWeight.Normal,
                    color = if (isHeadingLine) accentColor else bodyColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                )
            } else if (isHeadingLine) {
                IslamicRichText(
                    text = bodyRemainder,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = bodyFont,
                        fontSize = (fontSizeSp + 1.5f).sp,
                        lineHeight = lineHeightSp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = accentColor,
                    arabicColor = titleColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                )
            } else {
                StructuredProseView(
                    text = bodyRemainder,
                    bodyStyle = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = bodyFont,
                        fontSize = fontSizeSp.sp,
                        lineHeight = lineHeightSp
                    ),
                    bodyColor = bodyColor,
                    accentColor = accentColor,
                    mutedColor = mutedColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp)
                )
            }
        }
    }
}
