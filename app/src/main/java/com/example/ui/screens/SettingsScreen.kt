package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.local.SettingsStore
import com.example.data.local.CustomAmalEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.DailyResetMode
import com.example.data.model.FontSlot
import com.example.data.model.ProfileData
import com.example.data.model.QuranReadingMode
import com.example.i18n.formatDigits
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MultiCategoryCustomAmalDialog
import com.example.ui.theme.FontCatalog
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlin.math.roundToInt

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Translate
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.data.model.CardDensity
import com.example.data.model.EyeComfortMode

@Composable
fun SettingsScreen(
    settings: AppSettings,
    profiles: List<ProfileData>,
    customAmals: List<CustomAmalEntity>,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetEyeComfortMode: (EyeComfortMode) -> Unit = {},
    onSetLanguage: (AppLanguage) -> Unit,
    onSetShajraLanguage: (AppLanguage) -> Unit = onSetLanguage,
    onSetQuranLanguage: (AppLanguage) -> Unit = onSetLanguage,
    onSetTafsirLanguage: (AppLanguage) -> Unit = onSetLanguage,
    onSetWazifaLanguage: (AppLanguage) -> Unit = onSetLanguage,
    onSyncAllLanguages: (AppLanguage) -> Unit = onSetLanguage,
    onSetLiquidGlassBlur: (Boolean) -> Unit = {},
    onSetBackgroundAnimation: (Boolean) -> Unit = {},
    onSetCardDensity: (CardDensity) -> Unit = {},
    onSetCardSizeScale: (Float) -> Unit = {},
    onSetTextBoxSizeScale: (Float) -> Unit = {},
    onSelectFont: (FontSlot, String) -> Unit,
    onResetFontToDefault: (FontSlot) -> Unit,
    onImportUploadedFontForSlot: (FontSlot, Uri) -> Unit,
    onDeleteUploadedFont: (String) -> Unit,
    onSetQuranReadingMode: (QuranReadingMode) -> Unit,
    onSetArabicSize: (Float) -> Unit,
    onSetBodySize: (Float) -> Unit,
    onSetArabicLineHeight: (Float) -> Unit,
    onSetDefaultShowTranslation: (Boolean) -> Unit,
    onSetDefaultShowVirtue: (Boolean) -> Unit,
    onSetTapToTranslateQuran: (Boolean) -> Unit,
    onResetLayoutSizes: () -> Unit,
    onSaveMultiCategoryCustomAmal: (
        targets: List<Pair<String, String>>,
        title: String,
        arabic: String,
        translation: String,
        virtue: String,
        countTarget: Int
    ) -> Unit,
    onDeleteCustomAmal: (String) -> Unit,
    onSetHaptic: (Boolean) -> Unit,
    onSetKeepScreenAwake: (Boolean) -> Unit,
    onSetResetMode: (DailyResetMode) -> Unit,
    onSetWaqtReminder: (waqtId: String, enabled: Boolean, hour: Int, minute: Int) -> Unit = { _, _, _, _ -> },
    onResetTodayProgress: () -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onSyncQuranContent: () -> Unit,
    onCheckUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val context = LocalContext.current
    val lang = settings.language

    var showMultiAmalDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var expandedSection by remember { mutableStateOf<String?>("appearance") }
    var activeFontSlot by remember { mutableStateOf(FontSlot.BANGLA) }
    var pendingReminderAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pendingReminderAction?.invoke()
        }
        pendingReminderAction = null
    }

    fun requestNotificationPermissionAndRun(onGranted: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                onGranted()
            } else {
                pendingReminderAction = onGranted
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            onGranted()
        }
    }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportUploadedFontForSlot(activeFontSlot, uri)
    }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportBackup(uri)
    }

    val profileNameMap = remember(profiles, lang) {
        profiles.associate { it.id to it.title.get(lang) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Unique Settings Hero Strip
            item(key = "settings_title") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_hero_header"),
                    cornerRadius = 24.dp,
                    strongSurface = true,
                    borderColor = colors.primaryAccent.copy(alpha = 0.40f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BrandLogoSquircle(size = 46.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = strings.settingsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${settings.language.nativeLabel} • ${strings.shajraCardTitle}: ${settings.shajraLanguage.nativeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            onClick = {
                                val nextTheme = if (colors.isDark) AppThemeMode.LIGHT else AppThemeMode.DARK
                                onSetThemeMode(nextTheme)
                            },
                            shape = CircleShape,
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                            border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("settings_quick_theme_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (colors.isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = if (colors.isDark) strings.lightModeDesc else strings.darkModeDesc,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 1. Simplified Language Hub (Only 2 Options: Main App Language & Separate Shajrah Language; Arabic always stays Arabic)
            item(key = "section_lang_hub") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_language_hub_card"),
                    cornerRadius = 24.dp,
                    strongSurface = true,
                    borderColor = colors.primaryAccent.copy(alpha = 0.38f),
                    contentPadding = PaddingValues(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Hub Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Translate,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.languageHubTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.mainLangArabicAlwaysNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }

                        HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.6f))

                        // Option 1: Main App Interface & All Content Language (Bangla | Urdu | English)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.appInterfaceLangLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppLanguage.entries.forEach { option ->
                                    CompactSegmentChip(
                                        label = option.nativeLabel,
                                        selected = settings.language == option,
                                        onClick = { onSetLanguage(option) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("lang_chip_${option.code}")
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))

                        // Option 2: Separate Shajrah-e-Aaliya Language (Bangla | Urdu | English)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = strings.shajraLangSelectorLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppLanguage.entries.forEach { option ->
                                    CompactSegmentChip(
                                        label = option.nativeLabel,
                                        selected = settings.shajraLanguage == option,
                                        onClick = { onSetShajraLanguage(option) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("shajra_lang_chip_${option.code}")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Crystal Sky & Liquid Glass Appearance Section
            item(key = "section_appearance_display") {
                val themeSubtitle = when (settings.themeMode) {
                    AppThemeMode.LIGHT -> strings.themeLight
                    AppThemeMode.DARK -> strings.themeDark
                    AppThemeMode.SYSTEM -> strings.themeSystem
                }
                val eyeComfortSubtitle = when (settings.eyeComfortMode) {
                    EyeComfortMode.OFF -> strings.eyeComfortOff
                    EyeComfortMode.WARM_SEPIA -> strings.eyeComfortSepia
                    EyeComfortMode.OLED_GLASS -> strings.eyeComfortOled
                }
                CompactAccordionCard(
                    title = strings.sectionAppearance,
                    subtitle = "$themeSubtitle • $eyeComfortSubtitle",
                    icon = Icons.Filled.Palette,
                    expanded = expandedSection == "appearance",
                    onToggle = {
                        expandedSection = if (expandedSection == "appearance") null else "appearance"
                    },
                    testTag = "settings_appearance_accordion"
                ) {
                    Text(
                        text = strings.themeModeLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSegmentChip(
                            label = strings.themeLight,
                            selected = settings.themeMode == AppThemeMode.LIGHT,
                            onClick = { onSetThemeMode(AppThemeMode.LIGHT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_light_btn")
                        )
                        CompactSegmentChip(
                            label = strings.themeDark,
                            selected = settings.themeMode == AppThemeMode.DARK,
                            onClick = { onSetThemeMode(AppThemeMode.DARK) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_dark_btn")
                        )
                        CompactSegmentChip(
                            label = strings.themeSystem,
                            selected = settings.themeMode == AppThemeMode.SYSTEM,
                            onClick = { onSetThemeMode(AppThemeMode.SYSTEM) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_system_btn")
                        )
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.50f))

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = strings.eyeComfortModeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = strings.eyeComfortModeHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSegmentChip(
                            label = strings.eyeComfortOff,
                            selected = settings.eyeComfortMode == EyeComfortMode.OFF,
                            onClick = { onSetEyeComfortMode(EyeComfortMode.OFF) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eye_comfort_off_chip")
                        )
                        CompactSegmentChip(
                            label = strings.eyeComfortSepia,
                            selected = settings.eyeComfortMode == EyeComfortMode.WARM_SEPIA,
                            onClick = { onSetEyeComfortMode(EyeComfortMode.WARM_SEPIA) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eye_comfort_sepia_chip")
                        )
                        CompactSegmentChip(
                            label = strings.eyeComfortOled,
                            selected = settings.eyeComfortMode == EyeComfortMode.OLED_GLASS,
                            onClick = { onSetEyeComfortMode(EyeComfortMode.OLED_GLASS) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("eye_comfort_oled_chip")
                        )
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.50f))

                    Text(
                        text = strings.cardDensityLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSegmentChip(
                            label = strings.densityCompact,
                            selected = settings.cardDensity == CardDensity.COMPACT,
                            onClick = { onSetCardDensity(CardDensity.COMPACT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("density_compact_chip")
                        )
                        CompactSegmentChip(
                            label = strings.densityStandard,
                            selected = settings.cardDensity == CardDensity.STANDARD,
                            onClick = { onSetCardDensity(CardDensity.STANDARD) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("density_standard_chip")
                        )
                        CompactSegmentChip(
                            label = strings.densityComfortable,
                            selected = settings.cardDensity == CardDensity.COMFORTABLE,
                            onClick = { onSetCardDensity(CardDensity.COMFORTABLE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("density_comfortable_chip")
                        )
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.50f))

                    CompactSwitchRow(
                        title = strings.glassBlurToggle,
                        subtitle = strings.glassBlurHint,
                        checked = settings.liquidGlassBlur,
                        onCheckedChange = onSetLiquidGlassBlur,
                        switchTag = "liquid_glass_blur_switch"
                    )
                    CompactSwitchRow(
                        title = strings.bgAnimToggle,
                        subtitle = strings.bgAnimHint,
                        checked = settings.backgroundAnimation,
                        onCheckedChange = onSetBackgroundAnimation,
                        switchTag = "background_animation_switch"
                    )
                }
            }

            // 2. Per-Language Font Manager (4 Independent Scripts: Bangla | Arabic | English | Urdu)
            item(key = "section_font_manager") {
                val currentSlotName = activeFontDisplayName(activeFontSlot, settings)
                CompactAccordionCard(
                    title = strings.sectionFontManager,
                    subtitle = "${slotLabel(activeFontSlot, strings)}: $currentSlotName",
                    icon = Icons.Filled.FontDownload,
                    expanded = expandedSection == "fonts",
                    onToggle = {
                        expandedSection = if (expandedSection == "fonts") null else "fonts"
                    },
                    testTag = "settings_font_accordion"
                ) {
                    // 4-Language Slot Selector Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            FontSlot.BANGLA to "বাংলা",
                            FontSlot.ARABIC to "العربية",
                            FontSlot.ENGLISH to "English",
                            FontSlot.URDU to "اردو"
                        ).forEach { (slot, tabLabel) ->
                            CompactSegmentChip(
                                label = tabLabel,
                                selected = activeFontSlot == slot,
                                onClick = { activeFontSlot = slot },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("font_slot_tab_${slot.key}")
                            )
                        }
                    }

                    // Live Script Preview Card for the Active Language Slot
                    val previewFamily = remember(
                        activeFontSlot,
                        settings.selectedFontKey(activeFontSlot),
                        settings.uploadedFonts
                    ) {
                        FontCatalog.resolveSlotFont(activeFontSlot, settings)
                    }
                    val isRtlSlot = activeFontSlot == FontSlot.ARABIC || activeFontSlot == FontSlot.URDU
                    val sampleText = remember(activeFontSlot) {
                        FontCatalog.presetsFor(activeFontSlot).first().sampleText
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.30f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${strings.livePreviewLabel} • ${slotLabel(activeFontSlot, strings)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = currentSlotName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            CompositionLocalProvider(
                                LocalLayoutDirection provides if (isRtlSlot) LayoutDirection.Rtl else LayoutDirection.Ltr
                            ) {
                                Text(
                                    text = sampleText,
                                    fontFamily = previewFamily,
                                    fontSize = when (activeFontSlot) {
                                        FontSlot.ARABIC -> 23.sp
                                        FontSlot.URDU -> 20.sp
                                        else -> 16.sp
                                    },
                                    lineHeight = when (activeFontSlot) {
                                        FontSlot.ARABIC -> 38.sp
                                        FontSlot.URDU -> 38.sp
                                        else -> 24.sp
                                    },
                                    color = colors.titleText,
                                    textAlign = if (isRtlSlot) TextAlign.End else TextAlign.Start,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    val selectedKey = settings.selectedFontKey(activeFontSlot)

                    // Built-in Presets for this language slot
                    Text(
                        text = strings.fontBuiltInLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mutedText,
                        fontWeight = FontWeight.SemiBold
                    )
                    FontCatalog.presetsFor(activeFontSlot).forEach { preset ->
                        val presetFont = remember(preset.resId) {
                            FontCatalog.resolvePresetFamily(activeFontSlot, preset.key)
                        }
                        FontOptionRow(
                            name = preset.displayName,
                            previewFamily = presetFont,
                            selected = selectedKey == preset.key,
                            canDelete = false,
                            onSelect = { onSelectFont(activeFontSlot, preset.key) },
                            onDelete = {},
                            testTag = "font_preset_${activeFontSlot.key}_${preset.key}"
                        )
                    }

                    // Custom Uploaded Fonts specifically for this language slot
                    val slotUploaded = settings.uploadedFontsFor(activeFontSlot)
                    if (slotUploaded.isNotEmpty()) {
                        Text(
                            text = strings.fontCustomLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.mutedText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                        slotUploaded.forEach { uploaded ->
                            val uploadedKey = "${SettingsStore.UPLOADED_PREFIX}${uploaded.id}"
                            val uploadedFamily = remember(uploaded.path) {
                                FontCatalog.loadCustomFontFile(uploaded.path)
                            }
                            FontOptionRow(
                                name = uploaded.name,
                                previewFamily = uploadedFamily,
                                selected = selectedKey == uploadedKey,
                                canDelete = true,
                                onSelect = { onSelectFont(activeFontSlot, uploadedKey) },
                                onDelete = { onDeleteUploadedFont(uploaded.id) },
                                testTag = "font_uploaded_${uploaded.id}"
                            )
                        }
                    }

                    // Upload + Reset Default Action Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassPillButton(
                            onClick = { fontPickerLauncher.launch(arrayOf("*/*")) },
                            selected = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("upload_custom_font_btn")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FileUpload,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.fontUploadForSlotBtn,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        TextButton(
                            onClick = { onResetFontToDefault(activeFontSlot) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reset_slot_font_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestartAlt,
                                contentDescription = null,
                                tint = colors.mutedText,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = strings.reset,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.mutedText
                            )
                        }
                    }
                }
            }

            // 3. Quran & Reading Settings (Collapsible)
            item(key = "section_reading_quran") {
                CompactAccordionCard(
                    title = strings.settingsReadingQuranTitle,
                    subtitle = "${formatDigits(settings.arabicFontSizeSp.roundToInt(), lang)}sp • ${
                        if (settings.quranReadingMode == QuranReadingMode.PAGE_SLIDE) strings.quranReadingModeSlide
                        else strings.quranReadingModeScroll
                    }",
                    icon = Icons.AutoMirrored.Filled.MenuBook,
                    expanded = expandedSection == "reading",
                    onToggle = {
                        expandedSection = if (expandedSection == "reading") null else "reading"
                    },
                    testTag = "settings_reading_accordion"
                ) {
                    Text(
                        text = strings.quranReadingModeTitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSegmentChip(
                            label = strings.quranReadingModeSlide,
                            selected = settings.quranReadingMode == QuranReadingMode.PAGE_SLIDE,
                            onClick = { onSetQuranReadingMode(QuranReadingMode.PAGE_SLIDE) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quran_mode_slide_chip")
                        )
                        CompactSegmentChip(
                            label = strings.quranReadingModeScroll,
                            selected = settings.quranReadingMode == QuranReadingMode.VERTICAL_SCROLL,
                            onClick = { onSetQuranReadingMode(QuranReadingMode.VERTICAL_SCROLL) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quran_mode_scroll_chip")
                        )
                    }

                    CompactSwitchRow(
                        title = strings.tapToTranslateToggle,
                        subtitle = strings.tapToTranslateHint,
                        checked = settings.tapToTranslateQuran,
                        onCheckedChange = onSetTapToTranslateQuran,
                        switchTag = "tap_to_translate_switch"
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    CompactSliderRow(
                        label = strings.cardSizeScaleLabel,
                        valueText = "${formatDigits((settings.cardSizeScale * 100).roundToInt(), lang)}%",
                        value = settings.cardSizeScale,
                        valueRange = 0.80f..1.30f,
                        onValueChange = onSetCardSizeScale
                    )
                    CompactSliderRow(
                        label = strings.textBoxSizeScaleLabel,
                        valueText = "${formatDigits((settings.textBoxSizeScale * 100).roundToInt(), lang)}%",
                        value = settings.textBoxSizeScale,
                        valueRange = 0.80f..1.35f,
                        onValueChange = onSetTextBoxSizeScale
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    CompactSliderRow(
                        label = strings.arabicSizeLabel,
                        valueText = "${formatDigits(settings.arabicFontSizeSp.roundToInt(), lang)}sp",
                        value = settings.arabicFontSizeSp,
                        valueRange = 18f..42f,
                        onValueChange = onSetArabicSize
                    )
                    CompactSliderRow(
                        label = strings.bodySizeLabel,
                        valueText = "${formatDigits(settings.bodyFontSizeSp.roundToInt(), lang)}sp",
                        value = settings.bodyFontSizeSp,
                        valueRange = 13f..22f,
                        onValueChange = onSetBodySize
                    )
                    CompactSliderRow(
                        label = strings.arabicLineHeightLabel,
                        valueText = String.format("%.1fx", settings.arabicLineHeightMultiplier),
                        value = settings.arabicLineHeightMultiplier,
                        valueRange = 1.4f..2.5f,
                        onValueChange = onSetArabicLineHeight
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    CompactSwitchRow(
                        title = strings.keepAwakeToggle,
                        checked = settings.keepScreenAwake,
                        onCheckedChange = onSetKeepScreenAwake
                    )
                    CompactSwitchRow(
                        title = strings.defaultTranslationToggle,
                        checked = settings.defaultShowTranslation,
                        onCheckedChange = onSetDefaultShowTranslation
                    )
                    CompactSwitchRow(
                        title = strings.defaultVirtueToggle,
                        checked = settings.defaultShowVirtue,
                        onCheckedChange = onSetDefaultShowVirtue
                    )

                    TextButton(
                        onClick = onResetLayoutSizes,
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("reset_sizes_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.resetSizesBtn, color = colors.primaryAccent)
                    }
                }
            }

            // 4. Custom Amals & Daily Routine (Collapsible)
            item(key = "section_custom_routine") {
                CompactAccordionCard(
                    title = strings.settingsCustomAmalTitle,
                    subtitle = if (customAmals.isEmpty()) strings.settingsCustomAmalSub
                    else "${formatDigits(customAmals.size, lang)} ${strings.amalsCountSuffix}",
                    icon = Icons.Filled.LibraryAdd,
                    expanded = expandedSection == "custom_amals",
                    onToggle = {
                        expandedSection = if (expandedSection == "custom_amals") null else "custom_amals"
                    },
                    testTag = "settings_custom_amals_accordion"
                ) {
                    GlassPillButton(
                        onClick = { showMultiAmalDialog = true },
                        selected = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_add_custom_amal_btn")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.addMultiCategoryAmalBtn,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (customAmals.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            customAmals.forEach { entity ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entity.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = profileNameMap[entity.profileId] ?: entity.profileId,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.primaryAccent
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteCustomAmal(entity.id) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("delete_custom_amal_${entity.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.DeleteOutline,
                                                contentDescription = strings.deleteAmal,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                    Text(
                        text = strings.autoResetModeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSegmentChip(
                            label = strings.resetMidnight,
                            selected = settings.dailyResetMode == DailyResetMode.MIDNIGHT,
                            onClick = { onSetResetMode(DailyResetMode.MIDNIGHT) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactSegmentChip(
                            label = strings.resetFajr,
                            selected = settings.dailyResetMode == DailyResetMode.FAJR,
                            onClick = { onSetResetMode(DailyResetMode.FAJR) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactSegmentChip(
                            label = strings.resetManual,
                            selected = settings.dailyResetMode == DailyResetMode.MANUAL,
                            onClick = { onSetResetMode(DailyResetMode.MANUAL) },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    CompactSwitchRow(
                        title = strings.hapticToggle,
                        checked = settings.hapticEnabled,
                        onCheckedChange = onSetHaptic
                    )

                    GlassPillButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("reset_today_progress_btn"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = strings.resetTodayBtn,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // 4.5 Waqt-based Daily Wazifa Reminder Notifications
            item(key = "section_waqt_reminders") {
                val activeCount = listOf(
                    settings.fajrReminderEnabled,
                    settings.maghribReminderEnabled,
                    settings.ishaReminderEnabled
                ).count { it }

                CompactAccordionCard(
                    title = strings.reminderSectionTitle,
                    subtitle = if (activeCount > 0) {
                        "${formatDigits(activeCount, lang)} • ${strings.reminderSectionSub}"
                    } else {
                        strings.reminderSectionSub
                    },
                    icon = Icons.Filled.NotificationsActive,
                    expanded = expandedSection == "reminders",
                    onToggle = {
                        expandedSection = if (expandedSection == "reminders") null else "reminders"
                    },
                    testTag = "settings_reminders_accordion"
                ) {
                    WaqtReminderRow(
                        waqtId = "fajr",
                        title = strings.reminderFajrTitle,
                        subtitle = strings.reminderFajrNotifBody,
                        enabled = settings.fajrReminderEnabled,
                        hour = settings.fajrReminderHour,
                        minute = settings.fajrReminderMinute,
                        lang = lang,
                        changeTimeLabel = strings.reminderChangeTimeBtn,
                        onToggleEnabled = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun {
                                    onSetWaqtReminder("fajr", true, settings.fajrReminderHour, settings.fajrReminderMinute)
                                }
                            } else {
                                onSetWaqtReminder("fajr", false, settings.fajrReminderHour, settings.fajrReminderMinute)
                            }
                        },
                        onPickTime = {
                            TimePickerDialog(
                                context,
                                { _, pickedHour, pickedMinute ->
                                    requestNotificationPermissionAndRun {
                                        onSetWaqtReminder("fajr", true, pickedHour, pickedMinute)
                                    }
                                },
                                settings.fajrReminderHour,
                                settings.fajrReminderMinute,
                                false
                            ).show()
                        }
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))

                    WaqtReminderRow(
                        waqtId = "maghrib",
                        title = strings.reminderMaghribTitle,
                        subtitle = strings.reminderMaghribNotifBody,
                        enabled = settings.maghribReminderEnabled,
                        hour = settings.maghribReminderHour,
                        minute = settings.maghribReminderMinute,
                        lang = lang,
                        changeTimeLabel = strings.reminderChangeTimeBtn,
                        onToggleEnabled = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun {
                                    onSetWaqtReminder("maghrib", true, settings.maghribReminderHour, settings.maghribReminderMinute)
                                }
                            } else {
                                onSetWaqtReminder("maghrib", false, settings.maghribReminderHour, settings.maghribReminderMinute)
                            }
                        },
                        onPickTime = {
                            TimePickerDialog(
                                context,
                                { _, pickedHour, pickedMinute ->
                                    requestNotificationPermissionAndRun {
                                        onSetWaqtReminder("maghrib", true, pickedHour, pickedMinute)
                                    }
                                },
                                settings.maghribReminderHour,
                                settings.maghribReminderMinute,
                                false
                            ).show()
                        }
                    )

                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))

                    WaqtReminderRow(
                        waqtId = "isha",
                        title = strings.reminderIshaTitle,
                        subtitle = strings.reminderIshaNotifBody,
                        enabled = settings.ishaReminderEnabled,
                        hour = settings.ishaReminderHour,
                        minute = settings.ishaReminderMinute,
                        lang = lang,
                        changeTimeLabel = strings.reminderChangeTimeBtn,
                        onToggleEnabled = { nextEnabled ->
                            if (nextEnabled) {
                                requestNotificationPermissionAndRun {
                                    onSetWaqtReminder("isha", true, settings.ishaReminderHour, settings.ishaReminderMinute)
                                }
                            } else {
                                onSetWaqtReminder("isha", false, settings.ishaReminderHour, settings.ishaReminderMinute)
                            }
                        },
                        onPickTime = {
                            TimePickerDialog(
                                context,
                                { _, pickedHour, pickedMinute ->
                                    requestNotificationPermissionAndRun {
                                        onSetWaqtReminder("isha", true, pickedHour, pickedMinute)
                                    }
                                },
                                settings.ishaReminderHour,
                                settings.ishaReminderMinute,
                                false
                            ).show()
                        }
                    )
                }
            }

            // 5. Data, Sync & App Updates (Collapsible)
            item(key = "section_data_sync_updates") {
                CompactAccordionCard(
                    title = strings.settingsDataSyncTitle,
                    subtitle = strings.settingsDataSyncSub,
                    icon = Icons.Filled.SettingsBackupRestore,
                    expanded = expandedSection == "data",
                    onToggle = {
                        expandedSection = if (expandedSection == "data") null else "data"
                    },
                    testTag = "settings_data_accordion"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassPillButton(
                            onClick = { exportLauncher.launch("ir_wazifa_backup.json") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("export_backup_btn"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FileDownload,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.exportBackupBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.titleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        GlassPillButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_backup_btn"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDownload,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.importBackupBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.titleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassPillButton(
                            onClick = onSyncQuranContent,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sync_quran_content_btn"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudSync,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = strings.quranSyncTranslationsBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.titleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        GlassPillButton(
                            onClick = onCheckUpdates,
                            selected = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("check_updates_btn"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SystemUpdate,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = strings.checkUpdatesBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 6. Clean About Card
            item(key = "section_about") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BrandLogoSquircle(size = 46.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "IR Wazifa Library",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = colors.primaryAccent.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "v${BuildConfig.VERSION_NAME}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.aboutDescription,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    if (showMultiAmalDialog) {
        MultiCategoryCustomAmalDialog(
            profiles = profiles,
            onDismiss = { showMultiAmalDialog = false },
            onSave = { targets, title, arabic, translation, virtue, count ->
                onSaveMultiCategoryCustomAmal(targets, title, arabic, translation, virtue, count)
                showMultiAmalDialog = false
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text(strings.confirmResetTodayTitle) },
            text = { Text(strings.confirmResetTodayBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetConfirm = false
                        onResetTodayProgress()
                    }
                ) {
                    Text(strings.reset, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

private fun slotLabel(slot: FontSlot, strings: com.example.i18n.Strings): String = when (slot) {
    FontSlot.BANGLA -> strings.fontSlotBangla
    FontSlot.ARABIC -> strings.fontSlotArabic
    FontSlot.ENGLISH -> strings.fontSlotEnglish
    FontSlot.URDU -> strings.fontSlotUrdu
}

private fun activeFontDisplayName(slot: FontSlot, settings: AppSettings): String {
    val key = settings.selectedFontKey(slot)
    if (key.startsWith(SettingsStore.UPLOADED_PREFIX)) {
        val id = key.removePrefix(SettingsStore.UPLOADED_PREFIX)
        settings.uploadedFonts.firstOrNull { it.id == id }?.let { return it.name }
    }
    return FontCatalog.presetsFor(slot).firstOrNull { it.key == key }?.displayName
        ?: FontCatalog.presetsFor(slot).first().displayName
}

@Composable
private fun CompactAccordionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalLiquidGlassColors.current

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        cornerRadius = 20.dp,
        strongSurface = expanded,
        borderColor = if (expanded) colors.primaryAccent.copy(alpha = 0.45f) else colors.glassBorder,
        contentPadding = PaddingValues(0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.titleText,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = colors.mutedText
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.55f))
                    content()
                }
            }
        }
    }
}

@Composable
private fun FontOptionRow(
    name: String,
    previewFamily: FontFamily?,
    selected: Boolean,
    canDelete: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    testTag: String
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.13f)
        } else {
            colors.glassSurface
        },
        border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = if (canDelete) 4.dp else 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) colors.primaryAccent else colors.mutedText,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = name,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = previewFamily ?: MaterialTheme.typography.bodyMedium.fontFamily
                ),
                color = if (selected) colors.primaryAccent else colors.titleText,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = strings.deleteFontDesc,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactSegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (selected) {
            colors.primaryAccent.copy(alpha = if (colors.isDark) 0.28f else 0.16f)
        } else {
            colors.glassSurface
        },
        border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.primaryAccent else colors.bodyText,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.bodyText,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = colors.primaryAccent,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = colors.primaryAccent,
                activeTrackColor = colors.primaryAccent,
                inactiveTrackColor = colors.glassBorder
            )
        )
    }
}

@Composable
private fun CompactSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    switchTag: String? = null
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.titleText,
                fontWeight = FontWeight.Medium
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (switchTag != null) Modifier.testTag(switchTag) else Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.primaryAccent
            )
        )
    }
}

@Composable
private fun WaqtReminderRow(
    waqtId: String,
    title: String,
    subtitle: String,
    enabled: Boolean,
    hour: Int,
    minute: Int,
    lang: AppLanguage,
    changeTimeLabel: String,
    onToggleEnabled: (Boolean) -> Unit,
    onPickTime: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val formattedTime = remember(hour, minute, lang) {
        val displayHour12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        val period = if (hour < 12) "AM" else "PM"
        val hStr = formatDigits(displayHour12, lang)
        val mStr = formatDigits(String.format("%02d", minute), lang)
        "$hStr:$mStr $period"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggleEnabled,
                modifier = Modifier.testTag("reminder_switch_$waqtId"),
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = colors.primaryAccent
                )
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Surface(
                onClick = onPickTime,
                shape = CircleShape,
                color = if (enabled) {
                    colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)
                } else {
                    colors.glassSurface
                },
                border = BorderStroke(
                    1.dp,
                    if (enabled) colors.primaryAccent.copy(alpha = 0.40f) else colors.glassBorder
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("reminder_time_btn_$waqtId")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = changeTimeLabel,
                        tint = if (enabled) colors.primaryAccent else colors.mutedText,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$changeTimeLabel: $formattedTime",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (enabled) colors.primaryAccent else colors.bodyText,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

