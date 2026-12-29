package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiUserMemoryItem
import com.example.data.model.AppLanguage
import com.example.data.model.QuranReference
import kotlinx.coroutines.delay
import com.example.data.model.QuranReferenceExtractor
import com.example.data.model.RuhaniAiChatUiState
import com.example.data.model.RuhaniAiResponseStyle
import com.example.data.model.RuhaniChatMessage
import com.example.data.model.RuhaniChatRole
import com.example.data.model.RuhaniChatSessionSummary
import com.example.data.model.RuhaniChatSourceMode
import com.example.data.model.RuhaniCollectionMeta
import com.example.data.model.RuhaniIlajItem
import com.example.data.repository.AiSourceVerifier
import com.example.data.repository.SourceVerificationReport
import com.example.data.repository.SourceVerificationStatus
import com.example.data.repository.VerifiedCitation
import com.example.i18n.formatDigits
import com.example.ui.components.IslamicRichText
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranDeepLinkRow
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import com.example.ui.theme.LocalStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun starterPromptsFor(lang: AppLanguage, settings: com.example.data.model.AppSettings): List<String> {
    val now = java.util.Calendar.getInstance()
    val isFriday = now.get(java.util.Calendar.DAY_OF_WEEK) == java.util.Calendar.FRIDAY
    val isFemale = settings.userGenderMode == com.example.data.model.UserGenderMode.FEMALE
    val hijri = com.example.util.HijriDateHelper.fromSettings(settings, now)
    val monthName = hijri.monthName(lang)
    return when (lang) {
        AppLanguage.URDU -> listOf(
            "فاتحہ اور ایصالِ ثواب کا صحیح طریقہ (اعلیٰ حضرت و مروج)",
            "قضا نماز اور فجر کی قضا کا حنفی مسئلہ بتائیں",
            "ایامِ بیض کے سنت روزے کی نیت اور وقت کیا ہے؟",
            if (isFriday) "آج جمعہ کے خاص اعمال، درود شریف ﷺ اور سورہ کہف کی فضیلت"
            else "آج ${hijri.day} $monthName کی تاریخ اور اس ماہ کے خاص اعمال",
            if (isFemale) "خواتین کی نماز، پردہ، وضو غسل اور زیورات کے حنفی مسائل"
            else "فجر سے عشاء تک میرا روزانہ روحانی معمول بنا دیں"
        )
        AppLanguage.ENGLISH -> listOf(
            "Authentic Fatiha & Isal-e-Sawab method (A'la Hazrat & conventional)",
            "Hanafi ruling on Qaza Salah and missed Fajr prayer",
            "Ayyam-e-Beed Sunnah fast niyyah & timing rules",
            if (isFriday) "Special Jummah amals, Surah Al-Kahf & Durood Sharif ﷺ"
            else "Special amals for today (${hijri.day} $monthName)",
            if (isFemale) "Hanafi rulings for sisters on Salah, hijab, wudu, ghusl & jewelry"
            else "Build a daily Fajr-to-Isha spiritual routine for me"
        )
        AppLanguage.BANGLA -> listOf(
            "ফাতিহা ও ঈসালে সাওয়াবের সঠিক পদ্ধতি (আ'লা হযরত ও প্রচলিত)",
            "কাজা নামায ও ফজরের কাজা আদায়ের হানাফী নিয়ম কী?",
            "আইয়ামে বীজ ও সুন্নাত রোযার নিয়ত ও সময়সীমা কী?",
            if (isFriday) "আজ জুমার দিনের বিশেষ আমল, সূরা কাহফ ও দরূদ শরীফ ﷺ"
            else "আজকের ${formatDigits(hijri.day, lang)} $monthName-এর বিশেষ আমল",
            if (isFemale) "মহিলাদের পর্দা, নামায, ওযু-গোসল ও অলংকারের হানাফী মাসআলা"
            else "ফজর থেকে এশা পর্যন্ত দৈনিক রুটিন সাজিয়ে দিন"
        )
    }
}

private fun responseStyleLabel(style: RuhaniAiResponseStyle, lang: AppLanguage): String = when (style) {
    RuhaniAiResponseStyle.BALANCED -> when (lang) {
        AppLanguage.BANGLA -> "সহজ ও গোছানো"
        AppLanguage.URDU -> "متوازن انداز"
        AppLanguage.ENGLISH -> "Balanced"
    }
    RuhaniAiResponseStyle.CONCISE -> when (lang) {
        AppLanguage.BANGLA -> "সংক্ষিপ্ত"
        AppLanguage.URDU -> "مختصر"
        AppLanguage.ENGLISH -> "Concise"
    }
    RuhaniAiResponseStyle.DETAILED -> when (lang) {
        AppLanguage.BANGLA -> "বিস্তারিত"
        AppLanguage.URDU -> "تفصیلی"
        AppLanguage.ENGLISH -> "Detailed"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuhaniAiChatPane(
    chatState: RuhaniAiChatUiState,
    itemById: Map<String, RuhaniIlajItem>,
    assignedCountByItemId: Map<String, Int>,
    totalLibraryCount: Int,
    totalBooksCount: Int = 119,
    showLibrarySwitch: Boolean = true,
    scopeTitle: String? = null,
    scopeSubtitle: String? = null,
    customStarterPrompts: List<String>? = null,
    hideDrawerAndLibrary: Boolean = false,
    onOpenLibrary: () -> Unit = {},
    onBack: (() -> Unit)? = null,
    onSendMessage: (String) -> Unit,
    onSendImageMessage: (Uri, String) -> Unit = { _, _ -> },
    onStopGenerating: () -> Unit,
    onRetryLast: () -> Unit,
    onSelectResponseStyle: (RuhaniAiResponseStyle) -> Unit = {},
    onStartNewChat: () -> Unit = {},
    onSwitchSession: (String) -> Unit = {},
    onRenameSession: (String, String) -> Unit = { _, _ -> },
    onDeleteSession: (String) -> Unit = {},
    onAddMemory: (String) -> Unit = {},
    onDeleteMemory: (String) -> Unit = {},
    onClearMemories: () -> Unit = {},
    onQuickAddToSpecificWaqt: (RuhaniIlajItem, String) -> Unit = { _, _ -> },
    onApplyBatchRoutine: (List<RuhaniIlajItem>, Map<String, List<String>>) -> Unit = { _, _ -> },
    onAddToWaqt: (RuhaniIlajItem) -> Unit,
    onOpenCounter: (RuhaniIlajItem) -> Unit,
    onOpenBookItem: (RuhaniIlajItem) -> Unit = {},
    catalogCollections: List<RuhaniCollectionMeta> = emptyList(),
    onOpenBookBySource: (collectionId: String, serial: Int?) -> Unit = { _, _ -> },
    onOpenQuranReference: (QuranReference) -> Unit = {},
    onToggleStrictSourceLock: (Boolean) -> Unit = {},
    onShowMessage: (String) -> Unit,
    bottomNavClearance: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val lang = settings.language
    val context = LocalContext.current

    var draftInput by rememberSaveable { mutableStateOf("") }
    var showDrawer by remember { mutableStateOf(false) }
    var showMemorySheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    BackHandler(enabled = showDrawer) {
        showDrawer = false
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && !chatState.isGenerating) {
            val note = draftInput.trim()
            draftInput = ""
            onSendImageMessage(uri, note)
        }
    }

    val voiceInputLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                if (!chatState.isGenerating) {
                    onSendMessage(spoken)
                } else {
                    draftInput = spoken
                }
            }
        }
    }

    fun launchVoiceQuestion() {
        val localeTag = when (lang) {
            AppLanguage.BANGLA -> "bn-BD"
            AppLanguage.URDU -> "ur-PK"
            AppLanguage.ENGLISH -> "en-US"
        }
        val promptLabel = when (lang) {
            AppLanguage.BANGLA -> "আপনার প্রশ্ন বা সমস্যার কথা বলুন..."
            AppLanguage.URDU -> "اپنا سوال یا مسئلہ بولیں..."
            AppLanguage.ENGLISH -> "Speak your question..."
        }
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, localeTag)
            putExtra(RecognizerIntent.EXTRA_PROMPT, promptLabel)
        }
        runCatching { voiceInputLauncher.launch(intent) }.onFailure {
            onShowMessage(
                when (lang) {
                    AppLanguage.BANGLA -> "এই ফোনে গুগল ভয়েস ইনপুট পাওয়া যায়নি"
                    AppLanguage.URDU -> "اس فون میں وائس ان پٹ دستیاب نہیں"
                    AppLanguage.ENGLISH -> "Voice input is not available on this device"
                }
            )
        }
    }

    val lastMsgLength = chatState.messages.lastOrNull()?.text?.length ?: 0
    LaunchedEffect(chatState.messages.size, lastMsgLength) {
        if (chatState.messages.isNotEmpty()) {
            listState.animateScrollToItem(chatState.messages.lastIndex)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("ruhani_ai_chat_pane")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sleek ChatGPT-style single top bar: Left menu/drawer circle, Book pill, Right new chat circle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onBack != null) {
                    Surface(
                        onClick = onBack,
                        shape = CircleShape,
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_overlay_back_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.backDesc,
                                tint = colors.titleText,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (!hideDrawerAndLibrary) {
                    Surface(
                        onClick = { showDrawer = !showDrawer },
                        shape = CircleShape,
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_drawer_menu_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = when (lang) {
                                    AppLanguage.BANGLA -> "মেনু ও ইতিহাস"
                                    AppLanguage.URDU -> "مینو اور ہسٹری"
                                    AppLanguage.ENGLISH -> "Menu and History"
                                },
                                tint = colors.titleText,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                if (!scopeTitle.isNullOrBlank()) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        Text(
                            text = scopeTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!scopeSubtitle.isNullOrBlank()) {
                            Text(
                                text = scopeSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else if (showLibrarySwitch && !hideDrawerAndLibrary) {
                    Surface(
                        onClick = onOpenLibrary,
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ruhani_mode_library_tab")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "কিতাব (${formatDigits(totalBooksCount, lang)})"
                                    AppLanguage.URDU -> "کتابیں (${formatDigits(totalBooksCount, lang)})"
                                    AppLanguage.ENGLISH -> "Books ($totalBooksCount)"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.weight(1f))
                } else {
                    Text(
                        text = strings.ruhaniModeAiChat,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    onClick = onStartNewChat,
                    shape = CircleShape,
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_top_new_chat_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = strings.ruhaniAiNewChatDesc,
                            tint = colors.titleText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            // Compact Source-Lock & Scoped-History status strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val strictActive = settings.aiStrictSourceLock
                val strictAccent = if (strictActive) colors.doneAccent else colors.mutedText
                Surface(
                    onClick = { onToggleStrictSourceLock(!strictActive) },
                    shape = CircleShape,
                    color = if (strictActive) colors.doneAccent.copy(alpha = 0.14f) else colors.glassSurface,
                    border = BorderStroke(
                        1.dp,
                        if (strictActive) colors.doneAccent.copy(alpha = 0.50f) else colors.glassBorder
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ai_strict_source_lock_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (strictActive) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
                            contentDescription = null,
                            tint = strictAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> if (strictActive) "دلیل پر مبنی موڈ: آن" else "دلیل پر مبنی موڈ: آف"
                                AppLanguage.ENGLISH -> if (strictActive) "Strict Source Lock: ON" else "Strict Source Lock: OFF"
                                AppLanguage.BANGLA -> if (strictActive) "দলীল-ভিত্তিক মোড: চালু" else "দলীল-ভিত্তিক মোড"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (strictActive) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (strictActive) colors.doneAccent else colors.titleText
                        )
                    }
                }

                if (hideDrawerAndLibrary && chatState.messages.isNotEmpty()) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.History,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "چیٹ محفوظ ہے"
                                    AppLanguage.ENGLISH -> "History saved"
                                    AppLanguage.BANGLA -> "আলাপ সংরক্ষিত"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent
                            )
                        }
                    }
                }
            }

            // Fresh Message Thread or Airy Empty Welcome State
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (chatState.messages.isEmpty()) {
                    item(key = "ai_welcome_hero") {
                        AiWelcomeSection(
                            isOnline = chatState.isOnlineAvailable,
                            totalLibraryCount = totalLibraryCount,
                            scopeTitle = scopeTitle,
                            scopeSubtitle = scopeSubtitle,
                            starters = if (!customStarterPrompts.isNullOrEmpty()) customStarterPrompts else starterPromptsFor(lang, settings),
                            onPickStarter = { prompt -> onSendMessage(prompt) }
                        )
                    }
                } else {
                    val lastCompletedAssistantId = chatState.messages.lastOrNull {
                        it.role == RuhaniChatRole.ASSISTANT && !it.isStreaming && it.text.isNotBlank()
                    }?.id

                    items(chatState.messages, key = { it.id }) { msg ->
                        if (msg.role == RuhaniChatRole.USER) {
                            UserChatBubble(message = msg)
                        } else {
                            val recommendedItems = remember(msg.recommendedItemIds, itemById) {
                                msg.recommendedItemIds.mapNotNull { itemById[it] }
                            }
                            val precedingUserQuery = remember(msg.id, chatState.messages) {
                                val idx = chatState.messages.indexOfFirst { it.id == msg.id }
                                if (idx > 0) {
                                    chatState.messages.take(idx).lastOrNull { it.role == RuhaniChatRole.USER }?.text
                                } else null
                            }
                            AssistantChatBubble(
                                message = msg,
                                userQuery = precedingUserQuery,
                                recommendedItems = recommendedItems,
                                assignedCountByItemId = assignedCountByItemId,
                                showQuickFollowUps = !chatState.isGenerating && msg.id == lastCompletedAssistantId,
                                onSendFollowUp = onSendMessage,
                                onCopyText = { copied ->
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText(strings.ruhaniModeAiChat, copied))
                                    onShowMessage(strings.copiedToClipboardMsg)
                                },
                                onShareText = { shared ->
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shared)
                                    }
                                    runCatching {
                                        context.startActivity(Intent.createChooser(sendIntent, strings.shareBtnLabel))
                                    }.onFailure { err ->
                                        Log.w("RuhaniAiChatPane", "Failed to share AI response", err)
                                    }
                                },
                                onSaveInsight = { insight ->
                                    val snippet = insight.replace(Regex("\\s+"), " ").trim().take(240)
                                    if (snippet.isNotBlank()) {
                                        onAddMemory(snippet)
                                        onShowMessage(
                                            when (lang) {
                                                AppLanguage.BANGLA -> "মূল সারাংশ সংরক্ষিত হয়েছে"
                                                AppLanguage.URDU -> "اہم خلاصہ محفوظ ہوگیا"
                                                AppLanguage.ENGLISH -> "Insight saved to memory"
                                            }
                                        )
                                    }
                                },
                                onRetry = onRetryLast,
                                onOpenLibrary = if (showLibrarySwitch) onOpenLibrary else null,
                                onApplyBatchRoutine = {
                                    onApplyBatchRoutine(recommendedItems, msg.recommendedWaqts)
                                },
                                onAddToWaqt = onAddToWaqt,
                                onOpenCounter = onOpenCounter,
                                onOpenBookItem = onOpenBookItem,
                                catalogCollections = catalogCollections,
                                onOpenBookBySource = onOpenBookBySource,
                                onOpenQuranReference = onOpenQuranReference
                            )
                        }
                    }
                    item(key = "ai_bottom_spacer") {
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }

            // Anchored Bottom Composer Pill
            val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                    .padding(
                        start = 12.dp,
                        end = 12.dp,
                        top = 4.dp,
                        bottom = if (isImeVisible) 8.dp else bottomNavClearance + 8.dp
                    ),
                shape = RoundedCornerShape(28.dp),
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, colors.glassBorder),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (!chatState.isGenerating) {
                        IconButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ruhani_ai_vision_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = when (lang) {
                                    AppLanguage.BANGLA -> "ছবি থেকে দোয়া/পাতা পড়ুন"
                                    AppLanguage.URDU -> "تصویر سے دعا پڑھیں"
                                    AppLanguage.ENGLISH -> "Read Dua from Photo"
                                },
                                tint = colors.mutedText,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = draftInput,
                        onValueChange = { draftInput = it },
                        placeholder = {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "প্রশ্ন লিখুন..."
                                    AppLanguage.URDU -> "سوال لکھیں..."
                                    AppLanguage.ENGLISH -> "Ask anything..."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                val trimmed = draftInput.trim()
                                if (trimmed.isNotEmpty() && !chatState.isGenerating) {
                                    draftInput = ""
                                    onSendMessage(trimmed)
                                }
                            }
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedTextColor = colors.titleText,
                            unfocusedTextColor = colors.titleText
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ruhani_ai_chat_input")
                    )

                    val canSend = draftInput.trim().isNotEmpty()

                    IconButton(
                        onClick = {
                            if (chatState.isGenerating) {
                                onStopGenerating()
                            } else if (canSend) {
                                val textToSend = draftInput.trim()
                                draftInput = ""
                                onSendMessage(textToSend)
                            } else {
                                launchVoiceQuestion()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag(
                                when {
                                    chatState.isGenerating -> "ruhani_ai_stop_btn"
                                    canSend -> "ruhani_ai_send_btn"
                                    else -> "ruhani_ai_voice_btn"
                                }
                            )
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        chatState.isGenerating -> colors.secondaryAccent
                                        canSend -> colors.primaryAccent
                                        else -> colors.primaryAccent.copy(alpha = 0.90f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    chatState.isGenerating -> Icons.Filled.Stop
                                    canSend -> Icons.AutoMirrored.Filled.Send
                                    else -> Icons.Filled.Mic
                                },
                                contentDescription = when {
                                    chatState.isGenerating -> "Stop"
                                    canSend -> "Send"
                                    else -> when (lang) {
                                        AppLanguage.BANGLA -> "কণ্ঠস্বরে প্রশ্ন করুন"
                                        AppLanguage.URDU -> "آواز سے سوال کریں"
                                        AppLanguage.ENGLISH -> "Ask by Voice"
                                    }
                                },
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }

        // ChatGPT-style Slide-Out Left Navigation Drawer for Features & Chat History
        AnimatedVisibility(
            visible = showDrawer,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.48f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showDrawer = false }
            )
        }

        AnimatedVisibility(
            visible = showDrawer,
            enter = slideInHorizontally { -it } + fadeIn(),
            exit = slideOutHorizontally { -it } + fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            AiNavigationDrawerPanel(
                sessions = chatState.sessions,
                activeSessionId = chatState.activeSessionId,
                selectedStyle = chatState.responseStyle,
                memoriesCount = chatState.userMemories.size,
                totalBooksCount = totalBooksCount,
                showLibrarySwitch = showLibrarySwitch,
                lang = lang,
                onDismiss = { showDrawer = false },
                onOpenLibrary = {
                    showDrawer = false
                    onOpenLibrary()
                },
                onPickPhoto = {
                    showDrawer = false
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onSelectStyle = onSelectResponseStyle,
                onOpenMemory = {
                    showDrawer = false
                    showMemorySheet = true
                },
                onNewChat = {
                    onStartNewChat()
                    showDrawer = false
                },
                onSelectSession = { sid ->
                    onSwitchSession(sid)
                    showDrawer = false
                },
                onRenameSession = onRenameSession,
                onDeleteSession = onDeleteSession
            )
        }
    }

    if (showMemorySheet) {
        AiUserMemorySheet(
            memories = chatState.userMemories,
            lang = lang,
            onAddMemory = onAddMemory,
            onDeleteMemory = onDeleteMemory,
            onClearAll = onClearMemories,
            onDismiss = { showMemorySheet = false }
        )
    }
}

@Composable
private fun AiNavigationDrawerPanel(
    sessions: List<RuhaniChatSessionSummary>,
    activeSessionId: String,
    selectedStyle: RuhaniAiResponseStyle,
    memoriesCount: Int,
    totalBooksCount: Int,
    showLibrarySwitch: Boolean,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onOpenLibrary: () -> Unit,
    onPickPhoto: () -> Unit,
    onSelectStyle: (RuhaniAiResponseStyle) -> Unit,
    onOpenMemory: () -> Unit,
    onNewChat: () -> Unit,
    onSelectSession: (String) -> Unit,
    onRenameSession: (String, String) -> Unit,
    onDeleteSession: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    var editingSession by remember { mutableStateOf<RuhaniChatSessionSummary?>(null) }
    var renameInput by remember { mutableStateOf("") }
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val visibleSessions = remember(sessions, activeSessionId) {
        sessions.filter { it.messageCount > 0 || it.id == activeSessionId }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .widthIn(min = 272.dp, max = 312.dp)
                .fillMaxHeight()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { /* absorb clicks inside drawer */ }
                .testTag("ai_navigation_drawer"),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.glassBorder),
            shadowElevation = 14.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Drawer Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = strings.ruhaniModeAiChat,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_drawer_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = strings.close,
                            tint = colors.mutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Clean Features Section (inside drawer)
                if (showLibrarySwitch) {
                    DrawerFeatureRow(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        label = "${strings.ruhaniModeLibrary} (${formatDigits(totalBooksCount, lang)})",
                        tint = colors.primaryAccent,
                        onClick = onOpenLibrary,
                        testTag = "drawer_books_btn"
                    )
                }

                DrawerFeatureRow(
                    icon = Icons.Filled.ImageSearch,
                    label = when (lang) {
                        AppLanguage.BANGLA -> "ছবি থেকে দোয়া পড়ুন"
                        AppLanguage.URDU -> "تصویر سے دعا پڑھیں"
                        AppLanguage.ENGLISH -> "Read Dua from Photo"
                    },
                    tint = colors.secondaryAccent,
                    onClick = onPickPhoto,
                    testTag = "drawer_photo_btn"
                )

                DrawerFeatureRow(
                    icon = Icons.Filled.Psychology,
                    label = when (lang) {
                        AppLanguage.BANGLA -> "ব্যক্তিগত মেমোরি (${formatDigits(memoriesCount, lang)})"
                        AppLanguage.URDU -> "ذاتی میموری (${formatDigits(memoriesCount, lang)})"
                        AppLanguage.ENGLISH -> "Memory ($memoriesCount)"
                    },
                    tint = colors.doneAccent,
                    onClick = onOpenMemory,
                    testTag = "ai_memory_pill"
                )

                // Response Style Selector inside drawer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RuhaniAiResponseStyle.entries.forEach { style ->
                        val selected = style == selectedStyle
                        Surface(
                            onClick = { onSelectStyle(style) },
                            shape = CircleShape,
                            color = if (selected) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("ai_style_${style.name.lowercase()}")
                        ) {
                            Text(
                                text = responseStyleLabel(style, lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (selected) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = colors.glassBorder, modifier = Modifier.padding(vertical = 4.dp))

                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "পূর্বের চ্যাট"
                        AppLanguage.URDU -> "پچھلی گفتگو"
                        AppLanguage.ENGLISH -> "Chat History"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )

                // Chat History List inside Drawer
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (visibleSessions.isEmpty()) {
                        item {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "এখনো কোনো পুরাতন চ্যাট নেই।"
                                    AppLanguage.URDU -> "ابھی کوئی پرانی چیٹ محفوظ نہیں ہے۔"
                                    AppLanguage.ENGLISH -> "No saved chats yet."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                            )
                        }
                    } else {
                        items(visibleSessions, key = { it.id }) { session ->
                            val isActive = session.id == activeSessionId
                            Surface(
                                onClick = { onSelectSession(session.id) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isActive) {
                                    colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                                } else {
                                    Color.Transparent
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 10.dp, end = 2.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = session.title.ifBlank {
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "নতুন কথোপকথন"
                                                    AppLanguage.URDU -> "نئی گفتگو"
                                                    AppLanguage.ENGLISH -> "New Conversation"
                                                }
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isActive) colors.primaryAccent else colors.titleText,
                                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "${formatDigits(session.messageCount, lang)} پیغامات، ${dateFmt.format(Date(session.updatedAtMs))}"
                                                AppLanguage.ENGLISH -> "${session.messageCount} messages, ${dateFmt.format(Date(session.updatedAtMs))}"
                                                AppLanguage.BANGLA -> "${formatDigits(session.messageCount, lang)} মেসেজ, ${dateFmt.format(Date(session.updatedAtMs))}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            editingSession = session
                                            renameInput = session.title
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Edit,
                                            contentDescription = "Rename",
                                            tint = colors.mutedText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteSession(session.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Delete",
                                            tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom New Chat Pill inside Drawer
                Surface(
                    onClick = onNewChat,
                    shape = CircleShape,
                    color = colors.primaryAccent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ai_new_session_pill")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddComment,
                            contentDescription = null,
                            tint = colors.primaryAccent.contrastOnAccent(),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "নতুন চ্যাট"
                                AppLanguage.URDU -> "نئی چیٹ"
                                AppLanguage.ENGLISH -> "New Chat"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryAccent.contrastOnAccent(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    editingSession?.let { target ->
        AlertDialog(
            onDismissRequest = { editingSession = null },
            title = {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "চ্যাটের নাম পরিবর্তন করুন"
                        AppLanguage.URDU -> "چیٹ کا نام تبدیل کریں"
                        AppLanguage.ENGLISH -> "Rename Chat"
                    }
                )
            },
            text = {
                OutlinedTextField(
                    value = renameInput,
                    onValueChange = { renameInput = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameSession(target.id, renameInput)
                        editingSession = null
                    }
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.BANGLA -> "সংরক্ষণ"
                            AppLanguage.URDU -> "محفوظ کریں"
                            AppLanguage.ENGLISH -> "Save"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { editingSession = null }) {
                    Text(
                        when (lang) {
                            AppLanguage.BANGLA -> "বাতিল"
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                        }
                    )
                }
            }
        )
    }
}

@Composable
private fun DrawerFeatureRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.titleText,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AiUserMemorySheet(
    memories: List<AiUserMemoryItem>,
    lang: AppLanguage,
    onAddMemory: (String) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var newFact by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.glassSurfaceStrong
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "এআই ব্যক্তিগত মেমোরি"
                            AppLanguage.URDU -> "AI ذاتی میموری"
                            AppLanguage.ENGLISH -> "AI Personal Memory"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "এখানে সংরক্ষিত তথ্য এআই মনে রেখে আপনার রুটিন ও আমল সাজাবে।"
                            AppLanguage.URDU -> "یہ معلومات یاد رکھ کر AI آپ کے مطابق جواب دے گا۔"
                            AppLanguage.ENGLISH -> "AI remembers these facts across chats to personalize your guidance."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                if (memories.isNotEmpty()) {
                    TextButton(onClick = onClearAll) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "সব মুছুন"
                                AppLanguage.URDU -> "سب صاف کریں"
                                AppLanguage.ENGLISH -> "Clear All"
                            },
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newFact,
                    onValueChange = { newFact = it },
                    placeholder = {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "যেমন: আমি শিক্ষার্থী / সকালে অফিসে যাই / সংক্ষিপ্ত উত্তর চাই..."
                                AppLanguage.URDU -> "مثلاً: میں طالب علم ہوں..."
                                AppLanguage.ENGLISH -> "e.g., I work 9-5 / prefer concise answers..."
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    onClick = {
                        if (newFact.trim().length >= 3) {
                            onAddMemory(newFact)
                            newFact = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = colors.primaryAccent,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "যোগ করুন"
                                AppLanguage.URDU -> "شامل"
                                AppLanguage.ENGLISH -> "Add"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryAccent.contrastOnAccent(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (memories.isEmpty()) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "এখনো কোনো মেমোরি যোগ করা হয়নি। আপনি চ্যাটে নিজের সম্পর্কে কিছু বললে অথবা উপরে লিখে যোগ করলে এআই তা মনে রাখবে।"
                        AppLanguage.URDU -> "ابھی کوئی میموری محفوظ نہیں ہے۔"
                        AppLanguage.ENGLISH -> "No memories saved yet. Tell AI about your routine or add a note above."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    items(memories, key = { it.id }) { mem ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.glassSurfaceStrong,
                            border = BorderStroke(0.9.dp, colors.glassBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Psychology,
                                    contentDescription = null,
                                    tint = colors.doneAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = mem.fact,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.titleText,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { onDeleteMemory(mem.id) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteOutline,
                                        contentDescription = "Delete memory",
                                        tint = colors.mutedText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun AiWelcomeSection(
    isOnline: Boolean,
    totalLibraryCount: Int,
    scopeTitle: String? = null,
    scopeSubtitle: String? = null,
    starters: List<String>,
    onPickStarter: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Layered radiant AI emblem
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(76.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f))
            )
            Surface(
                shape = CircleShape,
                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                border = BorderStroke(1.2.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = strings.ruhaniModeAiChat,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (!scopeTitle.isNullOrBlank()) scopeTitle else strings.ruhaniAiWelcomeTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.titleText,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            val badgeColor = if (isOnline) colors.doneAccent else colors.secondaryAccent
            Surface(
                shape = CircleShape,
                color = badgeColor.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                border = BorderStroke(0.8.dp, badgeColor.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (!scopeSubtitle.isNullOrBlank()) {
                            scopeSubtitle
                        } else {
                            "${if (isOnline) strings.ruhaniAiOnlineBadge else strings.ruhaniAiOfflineBadge} • ${formatDigits(totalLibraryCount, lang)} ${strings.amalsCountSuffix}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Indexed knowledge base pills
        if (scopeTitle.isNullOrBlank()) {
            val knowledgeTags = when (lang) {
                AppLanguage.BANGLA -> listOf("বাহারে শরীয়ত ১ম খণ্ড", "১২ মাসের কিতাব", "নামায ও তাহারাত", "ঘরোয়া ও রূহানী চিকিৎসা")
                AppLanguage.URDU -> listOf("بہارِ شریعت جلد ۱", "۱۲ ماہ کی کتب", "نماز و طہارت", "گھریلو و روحانی علاج")
                AppLanguage.ENGLISH -> listOf("Bahar-e-Shariat Vol 1", "12 Months", "Namaz & Taharah", "Remedies & Guidance")
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                knowledgeTags.forEach { tag ->
                    Surface(
                        shape = CircleShape,
                        color = colors.glassSurface,
                        border = BorderStroke(0.8.dp, colors.glassBorder)
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.bodyText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // 2x2 Modern Starter Prompt Cards
        val starterIcons = listOf(
            Icons.AutoMirrored.Filled.MenuBook,
            Icons.Filled.History,
            Icons.Filled.Schedule,
            Icons.Filled.Spa
        )
        val starterLabels = when (lang) {
            AppLanguage.BANGLA -> listOf("বাহারে শরীয়ত", "হিজরি আমল", "দৈনিক রুটিন", "ঘরোয়া সমাধান")
            AppLanguage.URDU -> listOf("بہارِ شریعت", "ہجری اعمال", "روزانہ معمول", "گھریلو حل")
            AppLanguage.ENGLISH -> listOf("Bahar-e-Shariat", "Hijri Amals", "Daily Routine", "Life Guidance")
        }
        val pairs = starters.mapIndexed { idx, prompt -> idx to prompt }.chunked(2)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            pairs.forEach { rowPairs ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowPairs.forEach { (idx, prompt) ->
                        Surface(
                            onClick = { onPickStarter(prompt) },
                            shape = RoundedCornerShape(18.dp),
                            color = colors.glassSurfaceStrong,
                            border = BorderStroke(0.9.dp, colors.primaryAccent.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 96.dp)
                                .testTag("ruhani_ai_starter_$idx")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = starterIcons.getOrElse(idx) { Icons.Filled.AutoAwesome },
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = starterLabels.getOrElse(idx) { "" },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = prompt,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (rowPairs.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun UserChatBubble(message: RuhaniChatMessage) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = 20.dp,
                bottomEnd = 6.dp
            ),
            color = colors.primaryAccent,
            modifier = Modifier
                .widthIn(max = 310.dp)
                .testTag("chat_user_bubble_${message.id}")
        ) {
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = colors.primaryAccent.contrastOnAccent(),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

private val ARABIC_CHAR_REGEX = Regex("[\\u0600-\\u06FF]")
private val NON_ARABIC_WORD_REGEX = Regex("[\\u0980-\\u09FFa-zA-Z]")
private val NUMBERED_STEP_REGEX = Regex("^([০-৯0-9]{1,2}[\\.)]|\\([০-৯0-9]{1,2}\\))\\s+(.*)$")
private val STRUCTURED_SECTION_PREFIXES = listOf(
    "মূল উত্তর:", "মূল বিষয়:", "আরবি দোয়া:", "আরবি দোয়া / আয়াত:",
    "অর্থ:", "অনুবাদ:", "আমলের নিয়ম:", "মাসআলা:", "বিস্তারিত নিয়ম ও মাসআলা:",
    "বুজুর্গদের উদাহরণ ও ঘটনা:", "সতর্কতা:",
    "اصل جواب:", "بنیادی بات:", "عربی دعا:", "عربی دعا / آیت:",
    "معنی:", "ترجمہ:", "عمل کا طریقہ:", "طریقہ:", "مسئلہ:",
    "وضاحت:", "خلاصہ:", "اہم نوٹ:", "تنبیہ:", "حوالہ:",
    "Summary:", "Answer:", "Arabic Dua:", "Meaning:", "Translation:",
    "Method:", "Ruling:", "Note:", "Warning:", "Source:"
)

private fun isStandaloneArabicLine(line: String, activeLanguage: AppLanguage = AppLanguage.BANGLA): Boolean {
    return com.example.util.MixedScriptBidiHelper.isPureStandaloneArabicBlock(line, activeLanguage)
}

private fun isSourceCitationLine(line: String): Boolean {
    val t = line.trim()
    return t.startsWith("সূত্র:") ||
        t.startsWith("নির্দেশনা সূত্র:") ||
        t.startsWith("নির্ভরযোগ্য সূত্র:") ||
        t.startsWith("حوالہ:") ||
        t.startsWith("Source:")
}

private data class ParsedSourceChip(
    val label: String,
    val collectionId: String?,
    val serial: Int?
)

private val SOURCE_SERIAL_REGEX = Regex("(?:নং|نمبر|No\\.?|#)\\s*([০-৯٠-٩0-9]+)")

private fun normalizeDigitsToAscii(raw: String): String = buildString(raw.length) {
    for (ch in raw) {
        when (ch) {
            in '০'..'৯' -> append(('0' + (ch - '০')))
            in '٠'..'٩' -> append(('0' + (ch - '٠')))
            else -> append(ch)
        }
    }
}

private fun parseSourceCitationChips(
    line: String,
    catalogCollections: List<RuhaniCollectionMeta>
): List<ParsedSourceChip> {
    val body = line.removePrefix("📚")
        .replace(Regex("^(নির্দেশনা সূত্র|নির্ভরযোগ্য সূত্র|সূত্র|حوالہ|Source)\\s*:\\s*"), "")
        .trim()
    if (body.isBlank()) return emptyList()
    val segments = body.split(';', '।', '|', '\n')
        .map { it.trim().trimEnd(',', '.', ' ') }
        .filter { it.isNotBlank() }

    return segments.map { seg ->
        val serial = SOURCE_SERIAL_REGEX.find(seg)?.groupValues?.getOrNull(1)
            ?.let { normalizeDigitsToAscii(it).toIntOrNull() }
        val segClean = seg.replace(Regex("[,()\\[\\]«»\"']+"), " ").trim().lowercase()
        val matched = if (catalogCollections.isEmpty()) {
            null
        } else {
            catalogCollections.firstOrNull { col ->
                val t = col.title.trim().lowercase()
                t.length >= 4 && segClean.contains(t)
            } ?: catalogCollections.firstOrNull { col ->
                val t = col.title.trim().lowercase()
                val shortTitle = t.substringBefore("(").substringBefore("—").substringBefore("-").trim()
                shortTitle.length >= 6 && segClean.contains(shortTitle)
            } ?: run {
                // Token overlap fallback for slight Bangla spelling variants
                val segTokens = segClean.split(Regex("\\s+")).filter { it.length >= 3 }.toSet()
                catalogCollections.maxByOrNull { col ->
                    val colTokens = col.title.lowercase()
                        .replace(Regex("[,()\\[\\]—–-]+"), " ")
                        .split(Regex("\\s+"))
                        .filter { it.length >= 3 }
                    if (colTokens.isEmpty()) 0
                    else {
                        val hits = colTokens.count { ct -> segTokens.any { st -> st.contains(ct) || ct.contains(st) } }
                        if (hits >= 2 || (colTokens.size == 1 && hits == 1)) hits else 0
                    }
                }?.takeIf { col ->
                    val colTokens = col.title.lowercase()
                        .replace(Regex("[,()\\[\\]—–-]+"), " ")
                        .split(Regex("\\s+"))
                        .filter { it.length >= 3 }
                    val hits = colTokens.count { ct -> segTokens.any { st -> st.contains(ct) || ct.contains(st) } }
                    hits >= 2 || (colTokens.size == 1 && hits == 1)
                }
            }
        }
        ParsedSourceChip(
            label = seg,
            collectionId = matched?.id,
            serial = serial
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StructuredAiReplyBody(
    text: String,
    catalogCollections: List<RuhaniCollectionMeta> = emptyList(),
    onOpenBookBySource: (collectionId: String, serial: Int?) -> Unit = { _, _ -> },
    onCopyArabic: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val strings = LocalStrings.current

    val bodyStyle = MaterialTheme.typography.bodyMedium.copy(
        fontSize = settings.bodyFontSizeSp.sp,
        lineHeight = (settings.bodyFontSizeSp * 1.54f).sp
    )

    val rawLines = remember(text) {
        text.lines().map { it.trim() }.filter { it.isNotEmpty() }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        rawLines.forEach { line ->
            when {
                isStandaloneArabicLine(line, settings.language) -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.arabicSurface,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = line,
                                    fontFamily = fonts.arabic,
                                    fontSize = (settings.arabicFontSizeSp - 2f).coerceIn(20f, 30f).sp,
                                    lineHeight = ((settings.arabicFontSizeSp - 2f).coerceIn(20f, 30f) * 1.90f).sp,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                IconButton(
                                    onClick = { onCopyArabic(line) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = strings.copyBtnLabel,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                isSourceCitationLine(line) -> {
                    val parsedChips = remember(line, catalogCollections) {
                        parseSourceCitationChips(line, catalogCollections)
                    }
                    val hasClickable = parsedChips.any { it.collectionId != null }
                    if (hasClickable) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            parsedChips.forEachIndexed { idx, chip ->
                                val colId = chip.collectionId
                                if (colId != null) {
                                    Surface(
                                        onClick = { onOpenBookBySource(colId, chip.serial) },
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                                        border = BorderStroke(0.9.dp, colors.primaryAccent.copy(alpha = 0.40f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("chat_source_chip_${colId}_$idx")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                contentDescription = null,
                                                tint = colors.primaryAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = chip.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.primaryAccent,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.08f),
                                        border = BorderStroke(0.8.dp, colors.secondaryAccent.copy(alpha = 0.30f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                contentDescription = null,
                                                tint = colors.secondaryAccent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            IslamicRichText(
                                                text = chip.label,
                                                style = MaterialTheme.typography.labelMedium.copy(lineHeight = 18.sp),
                                                color = colors.titleText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.08f),
                            border = BorderStroke(0.8.dp, colors.secondaryAccent.copy(alpha = 0.30f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = colors.secondaryAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                IslamicRichText(
                                    text = line.removePrefix("📚").trim(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        lineHeight = 19.sp
                                    ),
                                    color = colors.titleText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                STRUCTURED_SECTION_PREFIXES.any { line.startsWith(it) } -> {
                    val colonIdx = line.indexOf(':')
                    if (colonIdx in 2..28) {
                        val headingPart = line.substring(0, colonIdx + 1)
                        val bodyPart = line.substring(colonIdx + 1).trim()
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = headingPart,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            if (bodyPart.isNotEmpty()) {
                                IslamicRichText(
                                    text = bodyPart,
                                    style = bodyStyle,
                                    color = colors.bodyText,
                                    arabicColor = colors.primaryAccent
                                )
                            }
                        }
                    } else {
                        Text(
                            text = line,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                line.startsWith("•") || line.startsWith("- ") -> {
                    val contentText = line.removePrefix("•").removePrefix("-").trim()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(colors.primaryAccent)
                        )
                        IslamicRichText(
                            text = contentText,
                            style = bodyStyle,
                            color = colors.bodyText,
                            arabicColor = colors.primaryAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                NUMBERED_STEP_REGEX.matches(line) -> {
                    val m = NUMBERED_STEP_REGEX.find(line)
                    val stepMarker = m?.groupValues?.getOrNull(1) ?: "•"
                    val stepBody = m?.groupValues?.getOrNull(2) ?: line
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                        ) {
                            Text(
                                text = stepMarker.trimEnd('.', ')', ' '),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                        IslamicRichText(
                            text = stepBody,
                            style = bodyStyle,
                            color = colors.bodyText,
                            arabicColor = colors.primaryAccent,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                else -> {
                    IslamicRichText(
                        text = line,
                        style = bodyStyle,
                        color = colors.bodyText,
                        arabicColor = colors.primaryAccent
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantChatBubble(
    message: RuhaniChatMessage,
    userQuery: String? = null,
    recommendedItems: List<RuhaniIlajItem>,
    assignedCountByItemId: Map<String, Int>,
    showQuickFollowUps: Boolean,
    onSendFollowUp: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String) -> Unit,
    onSaveInsight: ((String) -> Unit)? = null,
    onRetry: () -> Unit,
    onOpenLibrary: (() -> Unit)? = null,
    onApplyBatchRoutine: () -> Unit,
    onAddToWaqt: (RuhaniIlajItem) -> Unit,
    onOpenCounter: (RuhaniIlajItem) -> Unit,
    onOpenBookItem: (RuhaniIlajItem) -> Unit,
    catalogCollections: List<RuhaniCollectionMeta> = emptyList(),
    onOpenBookBySource: (collectionId: String, serial: Int?) -> Unit = { _, _ -> },
    onOpenQuranReference: (QuranReference) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val lang = settings.language

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_assistant_bubble_${message.id}"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LiquidGlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp,
            borderColor = when (message.sourceMode) {
                RuhaniChatSourceMode.ONLINE_AI -> colors.primaryAccent.copy(alpha = 0.30f)
                RuhaniChatSourceMode.OFFLINE_LIBRARY -> colors.secondaryAccent.copy(alpha = 0.32f)
                RuhaniChatSourceMode.ERROR_WITH_FALLBACK -> MaterialTheme.colorScheme.error.copy(alpha = 0.40f)
            },
            contentPadding = PaddingValues(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Header strip: Assistant label + mode chip + Listen + Copy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(14.dp)
                        )
                    }

                    Text(
                        text = strings.ruhaniModeAiChat,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )

                    val modeColor = when (message.sourceMode) {
                        RuhaniChatSourceMode.ONLINE_AI -> colors.doneAccent
                        RuhaniChatSourceMode.OFFLINE_LIBRARY -> colors.secondaryAccent
                        RuhaniChatSourceMode.ERROR_WITH_FALLBACK -> MaterialTheme.colorScheme.error
                    }
                    Surface(
                        shape = CircleShape,
                        color = modeColor.copy(alpha = if (colors.isDark) 0.18f else 0.10f)
                    ) {
                        Text(
                            text = when (message.sourceMode) {
                                RuhaniChatSourceMode.ONLINE_AI -> strings.ruhaniAiOnlineBadge
                                RuhaniChatSourceMode.OFFLINE_LIBRARY -> strings.ruhaniAiOfflineBadge
                                RuhaniChatSourceMode.ERROR_WITH_FALLBACK -> strings.ruhaniAiOfflineBadge
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = modeColor,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (!message.isStreaming && message.text.isNotBlank()) {
                        if (onSaveInsight != null) {
                            IconButton(
                                onClick = { onSaveInsight(message.text) },
                                modifier = Modifier.testTag("chat_save_insight_${message.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.BookmarkAdd,
                                    contentDescription = when (lang) {
                                        AppLanguage.BANGLA -> "সংরক্ষণ করুন"
                                        AppLanguage.URDU -> "محفوظ کریں"
                                        AppLanguage.ENGLISH -> "Save insight"
                                    },
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = { onCopyText(message.text) },
                            modifier = Modifier.testTag("chat_copy_${message.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = strings.copyBtnLabel,
                                tint = colors.mutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onShareText(message.text) },
                            modifier = Modifier.testTag("chat_share_${message.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = strings.shareBtnLabel,
                                tint = colors.mutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Error notice banner (honest diagnostic + Retry + offline Library shortcut when online AI fails)
                if (message.errorDetail != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = if (colors.isDark) 0.16f else 0.08f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                val friendlyError = remember(message.errorDetail, lang) {
                                    formatFriendlyAiError(message.errorDetail.orEmpty(), lang)
                                }
                                Text(
                                    text = friendlyError,
                                    style = MaterialTheme.typography.labelSmall.copy(lineHeight = 17.sp),
                                    color = colors.titleText,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = onRetry,
                                    modifier = Modifier.testTag("chat_retry_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Retry",
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            if (onOpenLibrary != null) {
                                TextButton(
                                    onClick = onOpenLibrary,
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("chat_error_search_library_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "অফলাইন লাইব্রেরিতে খুঁজুন"
                                            AppLanguage.URDU -> "آف لائن لائبریری میں تلاش کریں"
                                            AppLanguage.ENGLISH -> "Search offline library"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Streaming placeholder — refined animated Durood Sharif card
                if (message.isStreaming && message.text.isBlank()) {
                    val fonts = LocalAppFonts.current
                    val duroodLines = remember {
                        listOf(
                            "صَلَّی اللّٰہُ عَلٰی حَبِیْبِہٖ سَیِّدِنَا مُحَمَّدٍ وَّعَلٰی آلِہٖ وَسَلَّمَ",
                            "صَلَّی اللّٰہُ عَلٰی مُحَمَّد ﷺ",
                            "اَللّٰھُمَّ صَلِّ عَلٰی سَیِّدِنَا مُحَمَّدٍ وَّعَلٰی آلِہٖ وَبَارِکْ وَسَلِّمْ"
                        )
                    }
                    var duroodIndex by remember { mutableStateOf(0) }
                    LaunchedEffect(Unit) {
                        while (true) {
                            delay(2800L)
                            duroodIndex = (duroodIndex + 1) % duroodLines.size
                        }
                    }
                    val pulseTransition = rememberInfiniteTransition(label = "durood_badge_pulse")
                    val badgeAlpha by pulseTransition.animateFloat(
                        initialValue = 0.55f,
                        targetValue = 1.0f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 1200),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "durood_badge_alpha"
                    )

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.13f else 0.07f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f * badgeAlpha)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .testTag("chat_durood_loading")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.primaryAccent.copy(alpha = (if (colors.isDark) 0.22f else 0.12f) * badgeAlpha),
                                border = BorderStroke(0.8.dp, colors.primaryAccent.copy(alpha = 0.30f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = colors.primaryAccent.copy(alpha = badgeAlpha),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "দরূদ শরীফ পাঠ করুন"
                                            AppLanguage.URDU -> "درودِ پاک پڑھیں"
                                            AppLanguage.ENGLISH -> "Recite Durood Sharif"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            AnimatedContent(
                                targetState = duroodLines[duroodIndex],
                                transitionSpec = {
                                    (fadeIn(tween(380)) + slideInVertically(tween(380)) { it / 3 }) togetherWith
                                        (fadeOut(tween(260)) + slideOutVertically(tween(260)) { -it / 3 })
                                },
                                label = "durood_text_rotation"
                            ) { currentArabic ->
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = currentArabic,
                                        fontFamily = fonts.arabic,
                                        fontSize = if (currentArabic.length > 36) 20.sp else 23.sp,
                                        lineHeight = 38.sp,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            LinearProgressIndicator(
                                color = colors.primaryAccent,
                                trackColor = colors.primaryAccent.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth(0.68f)
                                    .height(3.dp)
                                    .clip(CircleShape)
                            )

                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "কিতাব থেকে তথ্য যাচাই ও উত্তর প্রস্তুত হচ্ছে..."
                                    AppLanguage.URDU -> "کتب سے تصدیق اور جواب کی تیاری جاری ہے..."
                                    AppLanguage.ENGLISH -> "Verifying books and preparing reply..."
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.mutedText,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (message.text.isNotBlank()) {
                    StructuredAiReplyBody(
                        text = message.text,
                        catalogCollections = catalogCollections,
                        onOpenBookBySource = onOpenBookBySource,
                        onCopyArabic = onCopyText
                    )
                    if (!message.isStreaming) {
                        val replyQuranRefs = remember(message.id, message.text) {
                            val extracted = QuranReferenceExtractor.extractReferences(message.text).toMutableList()
                            val mentionsFatiha = message.text.contains("ফাতিহা") ||
                                message.text.contains("ফাতেহা") ||
                                message.text.contains("ইছালে সওয়াব") ||
                                message.text.contains("ইছালে সাওয়াব") ||
                                message.text.contains("فاتحہ") ||
                                message.text.contains("ایصال ثواب")
                            if (mentionsFatiha && extracted.any { it.surahId == 112 } && extracted.none { it.surahId == 1 }) {
                                extracted.add(
                                    0,
                                    QuranReference(
                                        surahId = 1,
                                        surahNameBn = "সূরা ফাতিহা",
                                        surahNameEn = "Al-Fatihah",
                                        ayahStart = 1
                                    )
                                )
                            }
                            extracted.take(4)
                        }
                        if (replyQuranRefs.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            QuranDeepLinkRow(
                                references = replyQuranRefs,
                                onOpenQuranReference = onOpenQuranReference,
                                compactLabel = true
                            )
                        }

                        // Source Verification Panel: separates AI synthesis from exact original book quotes
                        val verificationReport = remember(message.id, message.text, recommendedItems, catalogCollections) {
                            AiSourceVerifier.verifyReply(
                                replyText = message.text,
                                recommendedItems = recommendedItems,
                                collections = catalogCollections
                            )
                        }
                        if (message.text.length >= 24) {
                            SourceVerificationPanel(
                                report = verificationReport,
                                lang = lang,
                                onOpenBookBySource = onOpenBookBySource
                            )
                        }
                        val matchedGuide = remember(message.id, message.text, userQuery, settings.userGenderMode) {
                            if (message.isStreaming) null
                            else com.example.ui.components.VisualGuideTopic.detectForText(
                                text = message.text,
                                gender = settings.userGenderMode,
                                userQuery = userQuery
                            )
                        }
                        if (matchedGuide != null) {
                            com.example.ui.components.VisualGuideInlineCard(
                                topic = matchedGuide,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }

                if (message.isStreaming && message.text.isNotBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colors.primaryAccent,
                            strokeWidth = 1.8.dp,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "...",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText
                        )
                    }
                }
            }
        }

        // Embedded Interactive Remedy Cards grounded from the books
        if (recommendedItems.isNotEmpty() && !message.isStreaming) {
            val actionableCount = remember(recommendedItems) {
                recommendedItems.count { it.isActionableAmal }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.ruhaniAiRecommendedLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                if (actionableCount >= 2) {
                    Surface(
                        onClick = onApplyBatchRoutine,
                        shape = RoundedCornerShape(14.dp),
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.48f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("chat_batch_routine_${message.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlaylistAddCheck,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "এই রুটিনের আমলগুলো (${formatDigits(actionableCount, lang)}টি) ওয়াক্তে যুক্ত করুন"
                                    AppLanguage.URDU -> "اس روٹین کے تمام اعمال (${actionableCount}) شامل کریں"
                                    AppLanguage.ENGLISH -> "Add all $actionableCount routine amals to daily Waqts"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                recommendedItems.forEach { item ->
                    ChatRecommendedRemedyCard(
                        item = item,
                        assignedWaqtCount = assignedCountByItemId[item.id] ?: 0,
                        onAddToWaqt = { onAddToWaqt(item) },
                        onOpenCounter = { onOpenCounter(item) },
                        onOpenBook = { onOpenBookItem(item) },
                        onOpenQuranReference = onOpenQuranReference
                    )
                }
            }
        }

        // Context-Aware 1-Tap Follow-Up Question Chips (max 2 clean pills)
        if (showQuickFollowUps) {
            val followUps = remember(message.id, message.followUpSuggestions, settings.language) {
                message.followUpSuggestions.ifEmpty {
                    when (settings.language) {
                        AppLanguage.BANGLA -> listOf(
                            "আরও সংক্ষেপে বলুন",
                            "সূত্র ও দলিল দিন"
                        )
                        AppLanguage.URDU -> listOf(
                            "مزید مختصر بتائیں",
                            "حوالہ دیں"
                        )
                        AppLanguage.ENGLISH -> listOf(
                            "Summarize briefly",
                            "Share sources"
                        )
                    }
                }.take(2)
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                followUps.forEachIndexed { idx, prompt ->
                    Surface(
                        onClick = { onSendFollowUp(prompt) },
                        shape = CircleShape,
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(0.9.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chat_followup_chip_$idx")
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatRecommendedRemedyCard(
    item: RuhaniIlajItem,
    assignedWaqtCount: Int,
    onAddToWaqt: () -> Unit,
    onOpenCounter: () -> Unit,
    onOpenBook: () -> Unit,
    onOpenQuranReference: (QuranReference) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val lang = settings.language
    var expanded by remember(item.id) { mutableStateOf(false) }

    val isAssigned = assignedWaqtCount > 0
    val waqtBtnColor = if (isAssigned) colors.doneAccent else colors.primaryAccent

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(
            1.dp,
            if (isAssigned) colors.doneAccent.copy(alpha = 0.50f) else colors.glassBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("chat_remedy_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "${item.source}، نمبر ${formatDigits(item.serial, lang)}"
                            AppLanguage.ENGLISH -> "${item.source}, No. ${formatDigits(item.serial, lang)}"
                            AppLanguage.BANGLA -> "${item.source}, নং ${formatDigits(item.serial, lang)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (item.countTarget > 1) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.10f)
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "${formatDigits(item.countTarget, lang)} بار"
                                AppLanguage.ENGLISH -> "${formatDigits(item.countTarget, lang)}x"
                                AppLanguage.BANGLA -> "${formatDigits(item.countTarget, lang)} বার"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = colors.mutedText,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (item.arabic.isNotBlank()) {
                val cardScriptKind = remember(item.arabic, lang) {
                    com.example.util.MixedScriptBidiHelper.detectScriptKind(item.arabic, lang)
                }
                val bodySp = (settings.bodyFontSizeSp + 0.5f).coerceIn(14.5f, 22f)
                val arabicSp = (settings.arabicFontSizeSp - 3f).coerceIn(19f, 28f)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.arabicSurface,
                    border = BorderStroke(0.7.dp, colors.glassBorder.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    when (cardScriptKind) {
                        com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE -> {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = com.example.util.MixedScriptBidiHelper.isolateMixedScriptForBidi(item.arabic, primaryIsRtl = true),
                                    fontFamily = fonts.arabic,
                                    fontSize = arabicSp.sp,
                                    lineHeight = (arabicSp * 2.05f).sp,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 10.dp)
                                )
                            }
                        }
                        com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE -> {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = com.example.util.MixedScriptBidiHelper.isolateMixedScriptForBidi(item.arabic, primaryIsRtl = true),
                                    fontFamily = fonts.urdu,
                                    fontSize = bodySp.sp,
                                    lineHeight = (bodySp * 2.25f).sp,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Normal,
                                    textAlign = TextAlign.Start,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 10.dp)
                                )
                            }
                        }
                        else -> {
                            IslamicRichText(
                                text = item.arabic,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = bodySp.sp,
                                    lineHeight = (bodySp * 1.92f).sp
                                ),
                                color = colors.titleText,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                IslamicRichText(
                    text = item.body,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = (settings.bodyFontSizeSp - 0.5f).coerceAtLeast(13f).sp,
                        lineHeight = (settings.bodyFontSizeSp * 1.48f).sp
                    ),
                    color = colors.bodyText
                )
            }

            if (!expanded) {
                IslamicRichText(
                    text = item.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val cardQuranRefs = remember(item.id) {
                QuranReferenceExtractor.extractReferences("${item.title}\n${item.body}").take(2)
            }
            if (cardQuranRefs.isNotEmpty()) {
                QuranDeepLinkRow(
                    references = cardQuranRefs,
                    onOpenQuranReference = onOpenQuranReference,
                    compactLabel = true
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    onClick = onOpenBook,
                    shape = CircleShape,
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("chat_open_book_${item.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "কিতাব খুলুন"
                                AppLanguage.URDU -> "کتاب کھولیں"
                                AppLanguage.ENGLISH -> "Open Book"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (item.isActionableAmal) {
                    Surface(
                        onClick = onAddToWaqt,
                        shape = CircleShape,
                        color = waqtBtnColor.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                        border = BorderStroke(1.dp, waqtBtnColor.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chat_add_waqt_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isAssigned) Icons.Filled.CheckCircle else Icons.Filled.AddTask,
                                contentDescription = null,
                                tint = waqtBtnColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isAssigned) {
                                    "${strings.ruhaniAddedBadgePrefix} (${formatDigits(assignedWaqtCount, lang)})"
                                } else {
                                    strings.ruhaniAddToWaqtBtn
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = waqtBtnColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (item.countTarget > 1) {
                    Surface(
                        onClick = onOpenCounter,
                        shape = CircleShape,
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("chat_counter_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = strings.counterBtn,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = strings.counterBtn,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceVerificationPanel(
    report: SourceVerificationReport,
    lang: AppLanguage,
    onOpenBookBySource: (collectionId: String, serial: Int?) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    var showQuotes by remember { mutableStateOf(false) }

    val cautionAmber = Color(0xFFD97706)
    val hasUnverifiedNumbers = report.unverifiedNumericCitations.isNotEmpty()
    val statusColor = when (report.status) {
        SourceVerificationStatus.VERIFIED_EXACT -> if (hasUnverifiedNumbers) cautionAmber else colors.doneAccent
        SourceVerificationStatus.VERIFIED_SUMMARY -> colors.secondaryAccent
        SourceVerificationStatus.PARTIAL_SUPPORT -> colors.primaryAccent
        SourceVerificationStatus.UNVERIFIED_CAUTION -> cautionAmber
    }
    val statusIcon = if (report.status == SourceVerificationStatus.UNVERIFIED_CAUTION || hasUnverifiedNumbers) {
        Icons.Filled.ErrorOutline
    } else {
        Icons.Filled.CheckCircle
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = statusColor.copy(alpha = if (colors.isDark) 0.13f else 0.08f),
        border = BorderStroke(0.9.dp, statusColor.copy(alpha = 0.38f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp)
            .testTag("ai_source_verification_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = report.badgeLabel(lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (report.citations.isNotEmpty()) {
                    TextButton(
                        onClick = { showQuotes = !showQuotes },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("ai_source_toggle_quotes_btn")
                    ) {
                        Text(
                            text = if (showQuotes) {
                                when (lang) {
                                    AppLanguage.BANGLA -> "সূত্র লুকান"
                                    AppLanguage.URDU -> "حوالے چھپائیں"
                                    AppLanguage.ENGLISH -> "Hide Sources"
                                }
                            } else {
                                when (lang) {
                                    AppLanguage.BANGLA -> "উৎস দেখুন (${formatDigits(report.citations.size, lang)})"
                                    AppLanguage.URDU -> "حوالے دیکھیں (${formatDigits(report.citations.size, lang)})"
                                    AppLanguage.ENGLISH -> "View Sources (${report.citations.size})"
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = report.cautionNote(lang),
                style = MaterialTheme.typography.bodySmall,
                color = if (report.status == SourceVerificationStatus.UNVERIFIED_CAUTION) colors.titleText else colors.mutedText
            )

            if (hasUnverifiedNumbers) {
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "نوٹ: یہ حوالہ نمبر (${report.unverifiedNumericCitations.joinToString("، ")}) مقامی کتاب سے براہِ راست تصدیق نہیں ہو سکا۔"
                        AppLanguage.ENGLISH -> "Note: Citation numbers (${report.unverifiedNumericCitations.joinToString(", ")}) were not directly matched in local books."
                        AppLanguage.BANGLA -> "সতর্কতা: উল্লিখিত নম্বর (${report.unverifiedNumericCitations.joinToString(", ")}) স্থানীয় কিতাবে সরাসরি যাচাই হয়নি — মূল কিতাবে মিলিয়ে নিন।"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = cautionAmber
                )
            }

            AnimatedVisibility(visible = showQuotes && report.citations.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(color = statusColor.copy(alpha = 0.22f))
                    val anySummary = report.citations.any { it.isTranslatedSummary }
                    Text(
                        text = when {
                            anySummary -> when (lang) {
                                AppLanguage.BANGLA -> "কিতাব থেকে প্রাপ্ত উৎস ও অনুবাদ/সারাংশ (এআই ব্যাখ্যা থেকে আলাদা)"
                                AppLanguage.URDU -> "کتاب کے حوالے اور ترجمہ/خلاصہ (اے آئی وضاحت سے الگ)"
                                AppLanguage.ENGLISH -> "Source References & Translated Summaries (Separated from AI Explanation)"
                            }
                            else -> when (lang) {
                                AppLanguage.BANGLA -> "কিতাব থেকে প্রাপ্ত অংশ (এআই ব্যাখ্যা থেকে আলাদা)"
                                AppLanguage.URDU -> "اصل کتاب سے اقتباس (اے آئی وضاحت سے الگ)"
                                AppLanguage.ENGLISH -> "Source Book Excerpts (Separated from AI Explanation)"
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    report.citations.forEach { citation ->
                        VerifiedQuoteCard(
                            citation = citation,
                            lang = lang,
                            arabicFont = fonts.arabic,
                            urduFont = fonts.urdu,
                            onOpen = { onOpenBookBySource(citation.collectionId, citation.serial) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerifiedQuoteCard(
    citation: VerifiedCitation,
    lang: AppLanguage,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    urduFont: androidx.compose.ui.text.font.FontFamily = arabicFont,
    onOpen: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(10.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(0.8.dp, colors.glassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_verified_quote_card_${citation.itemId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = citation.bookTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "#${formatDigits(citation.serial, lang)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )
            }
            if (citation.isTranslatedSummary) {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "অনুবাদ ও সহজ সারাংশ (মূল কিতাবের হুবহু অনুলিপি নয়)"
                        AppLanguage.URDU -> "ترجمہ و آسان خلاصہ (حرف بہ حرف نقل نہیں)"
                        AppLanguage.ENGLISH -> "Translated Summary (not a verbatim copy)"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.secondaryAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (citation.sectionTitle.isNotBlank()) {
                Text(
                    text = citation.sectionTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (citation.originalArabicOrUrduSnippet.isNotBlank()) {
                val snippetKind = remember(citation.originalArabicOrUrduSnippet, lang) {
                    com.example.util.MixedScriptBidiHelper.detectScriptKind(citation.originalArabicOrUrduSnippet, lang)
                }
                when (snippetKind) {
                    com.example.util.MixedScriptBidiHelper.ScriptKind.ARABIC_VERSE -> {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = com.example.util.MixedScriptBidiHelper.isolateMixedScriptForBidi(
                                    citation.originalArabicOrUrduSnippet,
                                    primaryIsRtl = true
                                ),
                                fontFamily = arabicFont,
                                fontSize = 15.sp,
                                lineHeight = 31.sp,
                                color = colors.titleText,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    com.example.util.MixedScriptBidiHelper.ScriptKind.URDU_PROSE -> {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = com.example.util.MixedScriptBidiHelper.isolateMixedScriptForBidi(
                                    citation.originalArabicOrUrduSnippet,
                                    primaryIsRtl = true
                                ),
                                fontFamily = urduFont,
                                fontSize = 14.sp,
                                lineHeight = 32.sp,
                                color = colors.titleText,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    else -> {
                        com.example.ui.components.IslamicRichText(
                            text = citation.originalArabicOrUrduSnippet,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 13.5.sp,
                                lineHeight = 25.sp
                            ),
                            color = colors.titleText,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            if (citation.originalTextSnippet.isNotBlank()) {
                com.example.ui.components.IslamicRichText(
                    text = citation.originalTextSnippet,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = when (lang) {
                    AppLanguage.BANGLA -> "কিতাবে খুলুন ->"
                    AppLanguage.URDU -> "کتاب میں کھولیں <-"
                    AppLanguage.ENGLISH -> "Open in book ->"
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.primaryAccent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun formatFriendlyAiError(raw: String, lang: AppLanguage): String {
    val low = raw.lowercase()
    val isOffline = "unknownhost" in low ||
        "unable to resolve host" in low ||
        "network" in low ||
        "no address" in low ||
        "offline" in low ||
        "socket" in low ||
        "timeout" in low ||
        "connect" in low
    val isRateLimit = "429" in low || "quota" in low || "rate" in low || "resource" in low
    return when {
        isOffline -> when (lang) {
            AppLanguage.BANGLA -> "ইন্টারনেট সংযোগ নেই। অফলাইন লাইব্রেরি থেকে নিচে প্রাসঙ্গিক তথ্য দেওয়া হয়েছে — সংযোগ চালু হলে আবার চেষ্টা করুন।"
            AppLanguage.URDU -> "انٹرنیٹ کنکشن دستیاب نہیں۔ نیچے آف لائن لائبریری سے معلومات دی گئی ہیں — انٹرنیٹ آن کر کے دوبارہ کوشش کریں۔"
            AppLanguage.ENGLISH -> "No internet connection. Offline library results are shown below — reconnect and tap retry for online AI."
        }
        isRateLimit -> when (lang) {
            AppLanguage.BANGLA -> "এখন অনেক অনুরোধ চলছে। অনুগ্রহ করে কিছুক্ষণ পর আবার চেষ্টা করুন।"
            AppLanguage.URDU -> "اس وقت بہت زیادہ درخواستیں ہیں۔ برائے مہربانی کچھ دیر بعد دوبارہ کوشش کریں۔"
            AppLanguage.ENGLISH -> "Service is temporarily busy. Please try again shortly."
        }
        else -> when (lang) {
            AppLanguage.BANGLA -> "অনলাইন এআই-তে সাময়িকভাবে সংযোগ পাওয়া যায়নি। নিচে অফলাইন লাইব্রেরির তথ্য দেখুন অথবা আবার চেষ্টা করুন।"
            AppLanguage.URDU -> "آن لائن AI سے عارضی طور پر رابطہ نہ ہو سکا۔ نیچے آف لائن لائبریری کی معلومات دیکھیں یا دوبارہ کوشش کریں۔"
            AppLanguage.ENGLISH -> "Could not reach online AI right now. Check offline results below or tap retry."
        }
    }
}
