package com.example.ui.screens

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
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
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ImageSearch
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.data.model.AppLanguage
import com.example.data.model.QuranReference
import com.example.data.model.QuranReferenceExtractor
import com.example.data.model.RuhaniAiChatUiState
import com.example.data.model.RuhaniAiResponseStyle
import com.example.data.model.RuhaniChatMessage
import com.example.data.model.RuhaniChatRole
import com.example.data.model.RuhaniChatSourceMode
import com.example.data.model.RuhaniIlajItem
import com.example.i18n.formatDigits
import com.example.ui.components.IslamicRichText
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.QuranDeepLinkRow
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

private fun starterPromptsFor(lang: AppLanguage): List<String> = when (lang) {
    AppLanguage.URDU -> listOf(
        "مجھے شدید سر درد ہے، کوئی مستند روحانی عمل بتائیں",
        "وضو اور نماز کا مسنون حنفی طریقہ بتائیں",
        "جنازے کی نماز کا طریقہ اور بالغ میت کی دعا کیا ہے؟",
        "رات کو نیند نہیں آتی اور برے خواب آتے ہیں",
        "رزق میں برکت اور قرض سے نجات کا وظیفہ کیا ہے؟",
        "جمعہ اور عید کی نماز کے اہم مسائل و سنتیں"
    )
    AppLanguage.ENGLISH -> listOf(
        "I have a severe headache, what Ruhani amal can I recite?",
        "Explain the complete Hanafi method of Wudu and Namaz",
        "How do I pray Namaz-e-Janaza and what dua is recited?",
        "I struggle to sleep at night and get bad dreams",
        "What wazifa helps with rizq barakah and paying off debt?",
        "How to make up missed prayers (Qaza-e-Umri) and Musafir Qasr?"
    )
    AppLanguage.BANGLA -> listOf(
        "হানাফী মতে অযু ও নামাযের সঠিক নিয়ম কী?",
        "আমার প্রচণ্ড মাথা ব্যথা করছে, কোনো রূহানী আমল আছে?",
        "জানাযার নামাযের নিয়ম ও প্রাপ্তবয়স্কের দোয়া বলুন",
        "কাযায়ে ওমরী বা ছুটে যাওয়া নামাযের কাযা কীভাবে পড়ব?",
        "ঋণ মুক্তি ও রিজিকে বরকতের ওযীফা বলুন",
        "মুসাফিরের নামায (কসর) ও জুমার দিনের বিশেষ আমল"
    )
}

private fun responseStyleLabel(style: RuhaniAiResponseStyle, lang: AppLanguage): String = when (style) {
    RuhaniAiResponseStyle.BALANCED -> when (lang) {
        AppLanguage.BANGLA -> "সহজ ও গোছানো"
        AppLanguage.URDU -> "متوازن انداز"
        AppLanguage.ENGLISH -> "Balanced Card"
    }
    RuhaniAiResponseStyle.CONCISE -> when (lang) {
        AppLanguage.BANGLA -> "সংক্ষিপ্ত"
        AppLanguage.URDU -> "مختصر"
        AppLanguage.ENGLISH -> "Concise"
    }
    RuhaniAiResponseStyle.DETAILED -> when (lang) {
        AppLanguage.BANGLA -> "বিস্তারিত মাসআলা"
        AppLanguage.URDU -> "تفصیلی مسائل"
        AppLanguage.ENGLISH -> "Detailed Fiqh"
    }
}

@Composable
fun RuhaniAiChatPane(
    chatState: RuhaniAiChatUiState,
    itemById: Map<String, RuhaniIlajItem>,
    assignedCountByItemId: Map<String, Int>,
    totalLibraryCount: Int,
    onSendMessage: (String) -> Unit,
    onSendImageMessage: (Uri, String) -> Unit = { _, _ -> },
    onStopGenerating: () -> Unit,
    onRetryLast: () -> Unit,
    onSelectResponseStyle: (RuhaniAiResponseStyle) -> Unit = {},
    onAddToWaqt: (RuhaniIlajItem) -> Unit,
    onOpenCounter: (RuhaniIlajItem) -> Unit,
    onOpenQuranReference: (QuranReference) -> Unit = {},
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
    val listState = rememberLazyListState()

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

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("ruhani_ai_chat_pane")
    ) {
        // Response Style Selector Strip
        ResponseStyleBar(
            selectedStyle = chatState.responseStyle,
            lang = lang,
            onSelectStyle = onSelectResponseStyle
        )

        // Message Thread or Empty Welcome State
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (chatState.messages.isEmpty()) {
                item(key = "ai_welcome_hero") {
                    AiWelcomeSection(
                        isOnline = chatState.isOnlineAvailable,
                        totalLibraryCount = totalLibraryCount,
                        starters = starterPromptsFor(lang),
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
                        AssistantChatBubble(
                            message = msg,
                            recommendedItems = recommendedItems,
                            assignedCountByItemId = assignedCountByItemId,
                            showQuickFollowUps = !chatState.isGenerating && msg.id == lastCompletedAssistantId,
                            onSendFollowUp = onSendMessage,
                            onCopyText = { copied ->
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText(strings.ruhaniModeAiChat, copied))
                                onShowMessage(strings.copiedToClipboardMsg)
                            },
                            onRetry = onRetryLast,
                            onAddToWaqt = onAddToWaqt,
                            onOpenCounter = onOpenCounter,
                            onOpenQuranReference = onOpenQuranReference
                        )
                    }
                }
                item(key = "ai_bottom_spacer") {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }

        // Anchored Bottom Input Bar: uses single unified IME/NavigationBar window insets so it stays pinned cleanly above keyboard
        val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 6.dp,
                    bottom = if (isImeVisible) 8.dp else bottomNavClearance + 8.dp
                ),
            shape = RoundedCornerShape(26.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.glassBorder),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedTextField(
                    value = draftInput,
                    onValueChange = { draftInput = it },
                    placeholder = {
                        Text(
                            text = strings.ruhaniAiInputPlaceholder,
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

                if (!chatState.isGenerating) {
                    IconButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .padding(bottom = 2.dp)
                            .testTag("ruhani_ai_vision_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ImageSearch,
                                contentDescription = when (lang) {
                                    AppLanguage.BANGLA -> "ছবি থেকে দোয়া/পাতা পড়ুন"
                                    AppLanguage.URDU -> "تصویر سے دعا پڑھیں"
                                    AppLanguage.ENGLISH -> "Read Dua from Photo"
                                },
                                tint = colors.secondaryAccent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { launchVoiceQuestion() },
                        modifier = Modifier
                            .padding(bottom = 2.dp)
                            .testTag("ruhani_ai_voice_btn")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = when (lang) {
                                    AppLanguage.BANGLA -> "কণ্ঠস্বরে প্রশ্ন করুন"
                                    AppLanguage.URDU -> "آواز سے سوال کریں"
                                    AppLanguage.ENGLISH -> "Ask by Voice"
                                },
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                IconButton(
                    onClick = {
                        if (chatState.isGenerating) {
                            onStopGenerating()
                        } else if (canSend) {
                            val textToSend = draftInput.trim()
                            draftInput = ""
                            onSendMessage(textToSend)
                        }
                    },
                    modifier = Modifier
                        .padding(bottom = 2.dp)
                        .testTag(if (chatState.isGenerating) "ruhani_ai_stop_btn" else "ruhani_ai_send_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    chatState.isGenerating -> colors.secondaryAccent
                                    canSend -> colors.primaryAccent
                                    else -> colors.glassBorder.copy(alpha = 0.5f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (chatState.isGenerating) Icons.Filled.Stop else Icons.AutoMirrored.Filled.Send,
                            contentDescription = if (chatState.isGenerating) "Stop" else "Send",
                            tint = if (chatState.isGenerating || canSend) Color.White else colors.mutedText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ResponseStyleBar(
    selectedStyle: RuhaniAiResponseStyle,
    lang: AppLanguage,
    onSelectStyle: (RuhaniAiResponseStyle) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RuhaniAiResponseStyle.entries.forEach { style ->
            val selected = style == selectedStyle
            Surface(
                onClick = { onSelectStyle(style) },
                shape = CircleShape,
                color = if (selected) {
                    colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.14f)
                } else {
                    colors.glassSurface
                },
                border = BorderStroke(
                    1.dp,
                    if (selected) colors.primaryAccent.copy(alpha = 0.55f) else colors.glassBorder
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("ai_style_${style.name.lowercase()}")
            ) {
                Text(
                    text = responseStyleLabel(style, lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selected) colors.primaryAccent else colors.mutedText,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun AiWelcomeSection(
    isOnline: Boolean,
    totalLibraryCount: Int,
    starters: List<String>,
    onPickStarter: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = LocalAppSettings.current.language

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
            border = BorderStroke(1.2.dp, colors.primaryAccent.copy(alpha = 0.45f)),
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = strings.ruhaniModeAiChat,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        val badgeColor = if (isOnline) colors.doneAccent else colors.secondaryAccent
        Surface(
            shape = CircleShape,
            color = badgeColor.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
            border = BorderStroke(0.9.dp, badgeColor.copy(alpha = 0.45f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (isOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                    contentDescription = null,
                    tint = badgeColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "${if (isOnline) strings.ruhaniAiOnlineBadge else strings.ruhaniAiOfflineBadge} • ${formatDigits(totalLibraryCount, lang)} ${strings.amalsCountSuffix}",
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = strings.ruhaniAiWelcomeTitle,
            style = MaterialTheme.typography.titleLarge,
            color = colors.titleText,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Text(
            text = strings.ruhaniAiWelcomeSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.mutedText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        Spacer(modifier = Modifier.height(2.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            starters.forEachIndexed { idx, prompt ->
                Surface(
                    onClick = { onPickStarter(prompt) },
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(0.9.dp, colors.glassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("ruhani_ai_starter_$idx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = colors.primaryAccent.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.titleText,
                            modifier = Modifier.weight(1f)
                        )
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
                color = Color.White,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

private val ARABIC_CHAR_REGEX = Regex("[\\u0600-\\u06FF]")
private val NON_ARABIC_WORD_REGEX = Regex("[\\u0980-\\u09FFa-zA-Z]")
private val NUMBERED_STEP_REGEX = Regex("^([০-৯0-9]{1,2}[\\.)]|\\([০-৯0-9]{1,2}\\))\\s+(.*)$")
private val STRUCTURED_SECTION_PREFIXES = listOf(
    "🎯", "📖", "📿", "📚", "💡", "🕌", "🤲",
    "মূল উত্তর:", "মূল বিষয়:", "আরবি দোয়া:", "উচ্চারণ:", "বাংলা উচ্চারণ:", "অর্থ:", "অনুবাদ:",
    "আমলের নিয়ম:", "মাসআলা:", "বিস্তারিত নিয়ম ও মাসআলা:", "সতর্কতা:"
)

private fun isStandaloneArabicLine(line: String): Boolean {
    val trimmed = line.trim()
    if (trimmed.length < 8) return false
    val arabicCount = ARABIC_CHAR_REGEX.findAll(trimmed).count()
    if (arabicCount < 6) return false
    // Ensure it isn't mostly Bangla/English with a short Arabic phrase inside parentheses
    return NON_ARABIC_WORD_REGEX.findAll(trimmed).count() <= 2
}

private fun isSourceCitationLine(line: String): Boolean {
    val t = line.trim()
    return t.startsWith("📚") ||
        t.startsWith("সূত্র:") ||
        t.startsWith("নির্দেশনা সূত্র:") ||
        t.startsWith("নির্ভরযোগ্য সূত্র:") ||
        t.startsWith("حوالہ:") ||
        t.startsWith("Source:")
}

@Composable
private fun StructuredAiReplyBody(
    text: String,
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
                isStandaloneArabicLine(line) -> {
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
                                    lineHeight = ((settings.arabicFontSizeSp - 2f).coerceIn(20f, 30f) * 1.55f).sp,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.SemiBold,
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
                        Text(
                            text = "•",
                            style = bodyStyle.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent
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
                    val m = NUMBERED_STEP_REGEX.find(line)!!
                    val stepMarker = m.groupValues[1]
                    val stepBody = m.groupValues[2]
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
    recommendedItems: List<RuhaniIlajItem>,
    assignedCountByItemId: Map<String, Int>,
    showQuickFollowUps: Boolean,
    onSendFollowUp: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onRetry: () -> Unit,
    onAddToWaqt: (RuhaniIlajItem) -> Unit,
    onOpenCounter: (RuhaniIlajItem) -> Unit,
    onOpenQuranReference: (QuranReference) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val settings = LocalAppSettings.current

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
                // Header strip: Assistant label + mode chip + Copy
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
                        IconButton(
                            onClick = { onCopyText(message.text) }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = strings.copyBtnLabel,
                                tint = colors.mutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Error notice banner (honest diagnostic + Retry when online AI fails)
                if (message.errorDetail != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.error.copy(alpha = if (colors.isDark) 0.16f else 0.08f),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${strings.ruhaniAiErrorPrefix}: ${message.errorDetail}",
                                style = MaterialTheme.typography.labelSmall,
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
                    }
                }

                // Streaming placeholder or structured reply body
                if (message.isStreaming && message.text.isBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        CircularProgressIndicator(
                            color = colors.primaryAccent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = strings.ruhaniAiThinkingText,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                } else if (message.text.isNotBlank()) {
                    StructuredAiReplyBody(
                        text = message.text,
                        onCopyArabic = onCopyText
                    )
                    if (!message.isStreaming) {
                        val replyQuranRefs = remember(message.id, message.text) {
                            QuranReferenceExtractor.extractReferences(message.text)
                        }
                        if (replyQuranRefs.isNotEmpty()) {
                            QuranDeepLinkRow(
                                references = replyQuranRefs,
                                onOpenQuranReference = onOpenQuranReference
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
                recommendedItems.forEach { item ->
                    ChatRecommendedRemedyCard(
                        item = item,
                        assignedWaqtCount = assignedCountByItemId[item.id] ?: 0,
                        onAddToWaqt = { onAddToWaqt(item) },
                        onOpenCounter = { onOpenCounter(item) },
                        onOpenQuranReference = onOpenQuranReference
                    )
                }
            }
        }

        // Context-Aware 1-Tap Follow-Up Question Chips
        if (showQuickFollowUps) {
            val followUps = remember(message.id, message.followUpSuggestions, settings.language) {
                message.followUpSuggestions.ifEmpty {
                    when (settings.language) {
                        AppLanguage.BANGLA -> listOf(
                            "আরও সংক্ষেপে বলুন",
                            "কুরআন ও হাদীসের সূত্র দিন",
                            "বাংলা উচ্চারণসহ লিখুন"
                        )
                        AppLanguage.URDU -> listOf(
                            "مزید مختصر بتائیں",
                            "قرآن و حدیث کا حوالہ دیں",
                            "آسان عمل بتائیں"
                        )
                        AppLanguage.ENGLISH -> listOf(
                            "Summarize briefly",
                            "Give Quran & Hadith sources",
                            "Include transliteration"
                        )
                    }
                }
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

@Composable
private fun ChatRecommendedRemedyCard(
    item: RuhaniIlajItem,
    assignedWaqtCount: Int,
    onAddToWaqt: () -> Unit,
    onOpenCounter: () -> Unit,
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
                        text = item.source,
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
                            text = "${formatDigits(item.countTarget, lang)} বার",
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
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.arabicSurface,
                    border = BorderStroke(0.7.dp, colors.glassBorder.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = item.arabic,
                            fontFamily = fonts.arabic,
                            fontSize = (settings.arabicFontSizeSp - 3f).coerceIn(19f, 28f).sp,
                            lineHeight = ((settings.arabicFontSizeSp - 3f).coerceIn(19f, 28f) * 1.5f).sp,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        )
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
                Text(
                    text = item.body,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable { expanded = true }
                )
            }

            val cardQuranRefs = remember(item.id) {
                QuranReferenceExtractor.extractReferences("${item.title}\n${item.body}")
            }
            if (cardQuranRefs.isNotEmpty()) {
                QuranDeepLinkRow(
                    references = cardQuranRefs,
                    onOpenQuranReference = onOpenQuranReference
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
