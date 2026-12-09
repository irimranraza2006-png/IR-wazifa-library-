package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppSettings
import com.example.data.model.FontSlot
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.FontCatalog
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings

@Composable
fun FontManagerScreen(
    settings: AppSettings,
    onSelectFont: (FontSlot, String) -> Unit,
    onImportCustomFont: (FontSlot, Uri) -> Unit,
    onResetFont: (FontSlot) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current

    var pendingUploadSlot by remember { mutableStateOf<FontSlot?>(null) }
    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val slot = pendingUploadSlot
        if (uri != null && slot != null) {
            onImportCustomFont(slot, uri)
        }
        pendingUploadSlot = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        LiquidGlassCard(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            cornerRadius = 22.dp,
            strongSurface = true,
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("font_manager_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backDesc,
                        tint = colors.titleText
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.sectionFontManager,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.fontManagerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "slot_arabic") {
                FontSlotCard(
                    slot = FontSlot.ARABIC,
                    title = strings.fontSlotArabic,
                    settings = settings,
                    isRtlPreview = true,
                    onSelect = { key -> onSelectFont(FontSlot.ARABIC, key) },
                    onUpload = {
                        pendingUploadSlot = FontSlot.ARABIC
                        fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*"))
                    },
                    onReset = { onResetFont(FontSlot.ARABIC) }
                )
            }
            item(key = "slot_bangla") {
                FontSlotCard(
                    slot = FontSlot.BANGLA,
                    title = strings.fontSlotBangla,
                    settings = settings,
                    isRtlPreview = false,
                    onSelect = { key -> onSelectFont(FontSlot.BANGLA, key) },
                    onUpload = {
                        pendingUploadSlot = FontSlot.BANGLA
                        fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*"))
                    },
                    onReset = { onResetFont(FontSlot.BANGLA) }
                )
            }
            item(key = "slot_english") {
                FontSlotCard(
                    slot = FontSlot.ENGLISH,
                    title = strings.fontSlotEnglish,
                    settings = settings,
                    isRtlPreview = false,
                    onSelect = { key -> onSelectFont(FontSlot.ENGLISH, key) },
                    onUpload = {
                        pendingUploadSlot = FontSlot.ENGLISH
                        fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*"))
                    },
                    onReset = { onResetFont(FontSlot.ENGLISH) }
                )
            }
            item(key = "slot_urdu") {
                FontSlotCard(
                    slot = FontSlot.URDU,
                    title = strings.fontSlotUrdu,
                    settings = settings,
                    isRtlPreview = true,
                    onSelect = { key -> onSelectFont(FontSlot.URDU, key) },
                    onUpload = {
                        pendingUploadSlot = FontSlot.URDU
                        fontPickerLauncher.launch(arrayOf("font/ttf", "font/otf", "application/octet-stream", "*/*"))
                    },
                    onReset = { onResetFont(FontSlot.URDU) }
                )
            }
            item(key = "bottom_space") {
                Spacer(modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun FontSlotCard(
    slot: FontSlot,
    title: String,
    settings: AppSettings,
    isRtlPreview: Boolean,
    onSelect: (String) -> Unit,
    onUpload: () -> Unit,
    onReset: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val presets = remember(slot) { FontCatalog.presetsFor(slot) }
    val selectedKey = settings.selectedFontKey(slot)
    val customName = settings.customFontName(slot)
    val customPath = settings.customFontPath(slot)

    LiquidGlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.FontDownload,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                }

                GlassPillButton(
                    onClick = onReset,
                    modifier = Modifier.testTag("reset_font_${slot.key}"),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        tint = colors.mutedText,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.resetFontDefault,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.bodyText
                    )
                }
            }

            // Preset Font Cards with live sample in their own typeface
            presets.forEach { preset ->
                val isSelected = selectedKey == preset.key
                val fontFamily = remember(preset.key) {
                    FontCatalog.resolveFontFamily(slot, preset.key, "")
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isSelected) {
                                colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                            } else {
                                colors.arabicSurface.copy(alpha = 0.55f)
                            }
                        )
                        .border(
                            BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) colors.primaryAccent else colors.glassBorder
                            ),
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelect(preset.key) }
                        .testTag("font_option_${slot.key}_${preset.key}")
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = preset.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) colors.primaryAccent else colors.mutedText,
                            fontWeight = FontWeight.Bold
                        )
                        CompositionLocalProvider(
                            LocalLayoutDirection provides if (isRtlPreview) LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            Text(
                                text = preset.sampleText,
                                fontFamily = fontFamily,
                                fontSize = if (slot == FontSlot.ARABIC) 20.sp else 16.sp,
                                lineHeight = if (slot == FontSlot.URDU) 30.sp else 26.sp,
                                color = colors.titleText,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Custom Imported Font Indicator (if imported)
            if (customName.isNotBlank() && customPath.isNotBlank()) {
                val isCustomSelected = selectedKey == "custom"
                val customFamily = remember(customPath) {
                    FontCatalog.resolveFontFamily(slot, "custom", customPath)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (isCustomSelected) {
                                colors.doneAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f)
                            } else {
                                colors.glassSurface
                            }
                        )
                        .border(
                            1.dp,
                            if (isCustomSelected) colors.doneAccent else colors.glassBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelect("custom") }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${strings.customFontActivePrefix} $customName",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.doneAccent,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = presets.first().sampleText,
                            fontFamily = customFamily,
                            fontSize = 17.sp,
                            color = colors.titleText
                        )
                    }
                    if (isCustomSelected) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = colors.doneAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Upload Device .ttf/.otf Button (Android SAF)
            GlassPillButton(
                onClick = onUpload,
                selected = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_font_${slot.key}"),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.UploadFile,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.uploadCustomFont,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
