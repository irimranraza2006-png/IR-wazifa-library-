package com.example.ui.components

import com.example.ui.theme.contrastOnAccent

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.IslamicShareCardGenerator
import com.example.util.ShareCardAspectRatio
import com.example.util.ShareCardFontPreset
import com.example.util.ShareCardTemplate
import com.example.util.ShareCardTheme
import com.example.util.SocialShareTarget

data class ShareCardPayload(
    val title: String,
    val arabic: String,
    val body: String,
    val source: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IslamicShareCardDialog(
    payload: ShareCardPayload,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit = {},
    initialSocialHandle: String = LocalAppSettings.current.socialMediaHandle,
    onSaveSocialHandle: (String) -> Unit = {}
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val context = LocalContext.current

    var selectedTheme by remember { mutableStateOf(ShareCardTheme.EMERALD_MOSQUE) }
    var selectedTemplate by remember { mutableStateOf(ShareCardTemplate.PARCHMENT_BOOK) }
    var selectedFont by remember { mutableStateOf(ShareCardFontPreset.HIND_SILIGURI) }
    var selectedRatio by remember { mutableStateOf(ShareCardAspectRatio.PORTRAIT_4_5) }
    var socialHandle by remember(initialSocialHandle) { mutableStateOf(initialSocialHandle) }

    val previewBitmap: Bitmap = remember(payload, selectedTheme, selectedTemplate, selectedFont, selectedRatio, socialHandle) {
        IslamicShareCardGenerator.renderCardBitmap(
            context = context,
            title = payload.title,
            arabic = payload.arabic,
            body = payload.body,
            source = payload.source,
            theme = selectedTheme,
            fontPreset = selectedFont,
            aspectRatio = selectedRatio,
            socialHandle = socialHandle,
            template = selectedTemplate
        )
    }
    DisposableEffect(previewBitmap) {
        onDispose {
            if (!previewBitmap.isRecycled) previewBitmap.recycle()
        }
    }

    fun triggerPlatformShare(target: SocialShareTarget) {
        onSaveSocialHandle(socialHandle.trim())
        val res = IslamicShareCardGenerator.shareToPlatform(
            context = context,
            target = target,
            title = payload.title,
            arabic = payload.arabic,
            body = payload.body,
            source = payload.source,
            theme = selectedTheme,
            fontPreset = selectedFont,
            aspectRatio = selectedRatio,
            socialHandle = socialHandle,
            template = selectedTemplate
        )
        res.onSuccess { openedDirectly ->
            if (!openedDirectly && target != SocialShareTarget.SYSTEM) {
                onShowMessage(
                    when (lang) {
                        AppLanguage.BANGLA -> "${target.labelBn} না থাকায় সিস্টেম শেয়ার খোলা হয়েছে"
                        AppLanguage.URDU -> "${target.labelEn} انسٹال نہ ہونے پر شیئر مینو کھولا گیا"
                        AppLanguage.ENGLISH -> "${target.labelEn} not found, opened system share sheet"
                    }
                )
            }
            onDismiss()
        }.onFailure {
            onShowMessage(
                when (lang) {
                    AppLanguage.BANGLA -> "ছবি শেয়ার করা যায়নি"
                    AppLanguage.URDU -> "تصویر شیئر نہیں ہو سکی"
                    AppLanguage.ENGLISH -> "Could not share card image"
                }
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.glassBorder),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 18.dp)
                .heightIn(max = 760.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "সোশ্যাল শেয়ার কার্ড স্টুডিও"
                                    AppLanguage.URDU -> "سوشل شیئر کارڈ اسٹوڈیو"
                                    AppLanguage.ENGLISH -> "Social Share Card Studio"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "ডিজাইন, ফন্ট ও হ্যান্ডেল যুক্ত করে ১ ক্লিকে শেয়ার করুন"
                                    AppLanguage.URDU -> "ڈیزائن، فونٹ اور ہینڈل کے ساتھ ایک کلک میں شیئر کریں"
                                    AppLanguage.ENGLISH -> "Customize theme, font & @handle, share in 1 tap"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = colors.mutedText
                        )
                    }
                }

                // Live Preview
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = payload.title,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth(
                                when (selectedRatio) {
                                    ShareCardAspectRatio.STORY_9_16 -> 0.56f
                                    ShareCardAspectRatio.SQUARE_1_1 -> 0.78f
                                    ShareCardAspectRatio.PORTRAIT_4_5 -> 0.72f
                                }
                            )
                            .aspectRatio(selectedRatio.widthPx.toFloat() / selectedRatio.heightPx.toFloat())
                            .clip(RoundedCornerShape(16.dp))
                            .testTag("share_card_preview_img")
                    )
                }

                // 0. Layout Templates (5 distinct visual layouts)
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "লেআউট টেমপ্লেট"
                        AppLanguage.URDU -> "لے آؤٹ ٹیمپلیٹ"
                        AppLanguage.ENGLISH -> "Layout Template"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShareCardTemplate.entries.forEach { tpl ->
                        val active = tpl == selectedTemplate
                        Surface(
                            onClick = { selectedTemplate = tpl },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(
                                1.dp,
                                if (active) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("share_template_${tpl.key}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = tpl.label(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 1. Design Themes (6 color palettes)
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "রঙের থিম"
                        AppLanguage.URDU -> "رنگ تھیم"
                        AppLanguage.ENGLISH -> "Color Theme"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShareCardTheme.entries.forEach { theme ->
                        val active = theme == selectedTheme
                        Surface(
                            onClick = { selectedTheme = theme },
                            shape = CircleShape,
                            color = if (active) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(
                                1.dp,
                                if (active) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(theme.bgTop))
                                )
                                Text(
                                    text = theme.label(lang),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Color.White else colors.titleText,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // 2. Font Style + Aspect Ratio
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "ফন্ট ও সাইজ"
                        AppLanguage.URDU -> "فونٹ اور سائز"
                        AppLanguage.ENGLISH -> "Font & Format"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShareCardFontPreset.entries.forEach { font ->
                        val active = font == selectedFont
                        Surface(
                            onClick = { selectedFont = font },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) colors.secondaryAccent.copy(alpha = 0.22f) else colors.glassSurface,
                            border = BorderStroke(
                                1.dp,
                                if (active) colors.secondaryAccent else colors.glassBorder
                            )
                        ) {
                            Text(
                                text = if (lang == AppLanguage.ENGLISH) font.labelEn else font.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) colors.secondaryAccent else colors.titleText,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShareCardAspectRatio.entries.forEach { ratio ->
                        val active = ratio == selectedRatio
                        Surface(
                            onClick = { selectedRatio = ratio },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) colors.primaryAccent.copy(alpha = 0.16f) else colors.glassSurface,
                            border = BorderStroke(
                                1.dp,
                                if (active) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (lang == AppLanguage.ENGLISH) ratio.labelEn else ratio.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) colors.primaryAccent else colors.titleText,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                // 3. Social Media Handle Input
                OutlinedTextField(
                    value = socialHandle,
                    onValueChange = {
                        socialHandle = it.take(40)
                        onSaveSocialHandle(socialHandle.trim())
                    },
                    label = {
                        Text(
                            when (lang) {
                                AppLanguage.BANGLA -> "আপনার সোশ্যাল মিডিয়া হ্যান্ডেল (ঐচ্ছিক)"
                                AppLanguage.URDU -> "آپ کا سوشل میڈیا ہینڈل (اختیاری)"
                                AppLanguage.ENGLISH -> "Your Social Handle (optional)"
                            }
                        )
                    },
                    placeholder = { Text("@yourpage / @username") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.AlternateEmail,
                            contentDescription = null,
                            tint = colors.primaryAccent
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("share_card_handle_input")
                )

                HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                // 4. 1-Tap Direct Social Platform Share Buttons
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "সরাসরি ১ ক্লিকে আপলোড / শেয়ার করুন"
                        AppLanguage.URDU -> "ایک کلک میں شیئر / اپلوڈ کریں"
                        AppLanguage.ENGLISH -> "1-Tap Direct Share"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SocialPlatformChip(
                        label = when (lang) {
                            AppLanguage.URDU -> "واٹس ایپ"
                            AppLanguage.ENGLISH -> "WhatsApp"
                            AppLanguage.BANGLA -> "হোয়াটসঅ্যাপ"
                        },
                        icon = Icons.AutoMirrored.Filled.Send,
                        accent = Color(0xFF16A34A),
                        onClick = { triggerPlatformShare(SocialShareTarget.WHATSAPP) },
                        testTag = "share_btn_whatsapp"
                    )
                    SocialPlatformChip(
                        label = when (lang) {
                            AppLanguage.URDU -> "فیس بُک"
                            AppLanguage.ENGLISH -> "Facebook"
                            AppLanguage.BANGLA -> "ফেসবুক"
                        },
                        icon = Icons.Filled.Public,
                        accent = Color(0xFF1877F2),
                        onClick = { triggerPlatformShare(SocialShareTarget.FACEBOOK) },
                        testTag = "share_btn_facebook"
                    )
                    SocialPlatformChip(
                        label = when (lang) {
                            AppLanguage.URDU -> "میسنجر"
                            AppLanguage.ENGLISH -> "Messenger"
                            AppLanguage.BANGLA -> "মেসেঞ্জার"
                        },
                        icon = Icons.Filled.Share,
                        accent = Color(0xFF0084FF),
                        onClick = { triggerPlatformShare(SocialShareTarget.MESSENGER) },
                        testTag = "share_btn_messenger"
                    )
                    SocialPlatformChip(
                        label = when (lang) {
                            AppLanguage.URDU -> "انسٹاگرام"
                            AppLanguage.ENGLISH -> "Instagram"
                            AppLanguage.BANGLA -> "ইনস্টাগ্রাম"
                        },
                        icon = Icons.Filled.CameraAlt,
                        accent = Color(0xFFE1306C),
                        onClick = { triggerPlatformShare(SocialShareTarget.INSTAGRAM) },
                        testTag = "share_btn_instagram"
                    )
                    SocialPlatformChip(
                        label = when (lang) {
                            AppLanguage.URDU -> "ٹک ٹاک"
                            AppLanguage.ENGLISH -> "TikTok"
                            AppLanguage.BANGLA -> "টিকটক"
                        },
                        icon = Icons.Filled.MusicNote,
                        accent = Color(0xFF111827),
                        onClick = { triggerPlatformShare(SocialShareTarget.TIKTOK) },
                        testTag = "share_btn_tiktok"
                    )
                    SocialPlatformChip(
                        label = when (lang) {
                            AppLanguage.URDU -> "یوٹیوب"
                            AppLanguage.ENGLISH -> "YouTube"
                            AppLanguage.BANGLA -> "ইউটিউব"
                        },
                        icon = Icons.Filled.SmartDisplay,
                        accent = Color(0xFFDC2626),
                        onClick = { triggerPlatformShare(SocialShareTarget.YOUTUBE) },
                        testTag = "share_btn_youtube"
                    )
                }

                // Bottom action row: Save Gallery, Text Share, More Apps
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onSaveSocialHandle(socialHandle.trim())
                            val res = IslamicShareCardGenerator.saveCardToGallery(
                                context = context,
                                title = payload.title,
                                arabic = payload.arabic,
                                body = payload.body,
                                source = payload.source,
                                theme = selectedTheme,
                                fontPreset = selectedFont,
                                aspectRatio = selectedRatio,
                                socialHandle = socialHandle,
                                template = selectedTemplate
                            )
                            res.onSuccess {
                                onShowMessage(
                                    when (lang) {
                                        AppLanguage.BANGLA -> "গ্যালারিতে কার্ড সেভ হয়েছে, এখন যেকোনো প্ল্যাটফর্মে আপলোড করুন!"
                                        AppLanguage.URDU -> "کارڈ گیلری میں محفوظ ہو گیا!"
                                        AppLanguage.ENGLISH -> "Saved card to Pictures/IR Wazifa Library"
                                    }
                                )
                            }.onFailure {
                                onShowMessage(
                                    when (lang) {
                                        AppLanguage.URDU -> "محفوظ نہیں ہو سکا"
                                        AppLanguage.ENGLISH -> "Could not save card"
                                        AppLanguage.BANGLA -> "সেভ করা যায়নি"
                                    }
                                )
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("share_card_save_btn")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "محفوظ"
                                AppLanguage.ENGLISH -> "Save"
                                AppLanguage.BANGLA -> "সেভ"
                            },
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val handle = IslamicShareCardGenerator.normalizeHandle(socialHandle)
                            val plain = buildString {
                                append(payload.title)
                                if (payload.arabic.isNotBlank()) append("\n\n").append(payload.arabic)
                                if (payload.body.isNotBlank()) append("\n\n").append(payload.body)
                                if (payload.source.isNotBlank()) append("\n\n— ").append(payload.source)
                                if (handle.isNotBlank()) append("\n").append(handle)
                                append("\n(IR Wazifa Library)")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, plain)
                            }
                            context.startActivity(Intent.createChooser(intent, payload.title))
                            onDismiss()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("share_card_text_btn")
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "টেক্সট"
                                AppLanguage.URDU -> "متن"
                                AppLanguage.ENGLISH -> "Text"
                            },
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = { triggerPlatformShare(SocialShareTarget.SYSTEM) },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1.2f)
                            .heightIn(min = 48.dp)
                            .testTag("share_card_image_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            tint = colors.primaryAccent.contrastOnAccent(),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "সব অ্যাপে শেয়ার"
                                AppLanguage.URDU -> "مزید ایپس"
                                AppLanguage.ENGLISH -> "Share All"
                            },
                            color = colors.primaryAccent.contrastOnAccent(),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SocialPlatformChip(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = if (colors.isDark) 0.24f else 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.40f)),
        modifier = Modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (colors.isDark && accent == Color(0xFF111827)) Color.White else accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.titleText,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}
