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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.LibraryAdd
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.SettingsBackupRestore
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.local.CustomAmalEntity
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.CardDensity
import com.example.data.model.DailyResetMode
import com.example.data.model.ProfileData
import com.example.i18n.formatDigits
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.MultiCategoryCustomAmalDialog
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
    profiles: List<ProfileData>,
    customAmals: List<CustomAmalEntity>,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onSetGlassBlur: (Boolean) -> Unit,
    onSetBgAnim: (Boolean) -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetArabicSize: (Float) -> Unit,
    onSetBodySize: (Float) -> Unit,
    onSetArabicLineHeight: (Float) -> Unit,
    onSetCardDensity: (CardDensity) -> Unit,
    onSetDefaultShowTranslation: (Boolean) -> Unit,
    onSetDefaultShowVirtue: (Boolean) -> Unit,
    onSetTapToTranslateQuran: (Boolean) -> Unit,
    onResetLayoutSizes: () -> Unit,
    onImportUploadedFont: (Uri) -> Unit,
    onSelectUploadedFont: (String) -> Unit,
    onDeleteUploadedFont: (String) -> Unit,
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
    onResetTodayProgress: () -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    onCheckUpdates: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val lang = settings.language

    var showMultiAmalDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var expandedSection by remember { mutableStateOf<String?>(null) }

    val fontPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportUploadedFont(uri)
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "settings_title") {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )
            }

            // 1. Compact Quick Card: Language + Theme
            item(key = "quick_lang_theme") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp,
                    strongSurface = true,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = strings.sectionLanguage,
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

                        HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.6f))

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
                    }
                }
            }

            // 1.5 Optional Tap-to-Translate in Main 15-Line Quran Sharif (Default: OFF)
            item(key = "section_tap_to_translate_quran") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_tap_to_translate_card"),
                    cornerRadius = 20.dp,
                    strongSurface = settings.tapToTranslateQuran,
                    borderColor = if (settings.tapToTranslateQuran) {
                        colors.primaryAccent.copy(alpha = 0.45f)
                    } else {
                        colors.glassBorder
                    },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.tapToTranslateToggle,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.tapToTranslateHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                        Switch(
                            checked = settings.tapToTranslateQuran,
                            onCheckedChange = onSetTapToTranslateQuran,
                            modifier = Modifier.testTag("tap_to_translate_switch"),
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.primaryAccent
                            )
                        )
                    }
                }
            }

            // 2. Multi-Category Custom Amals (Collapsible)
            item(key = "section_custom_amals") {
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

                    if (customAmals.isEmpty()) {
                        Text(
                            text = strings.noCustomAmalsYet,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    } else {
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
                                                .size(44.dp)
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
                }
            }

            // 3. ONE Simple Unified Font Section (Default + Permanently Saved Uploaded Fonts)
            item(key = "section_simple_font") {
                val activeFontName = settings.activeUploadedFont?.name ?: strings.defaultSystemFontLabel
                CompactAccordionCard(
                    title = strings.simpleFontTitle,
                    subtitle = activeFontName,
                    icon = Icons.Filled.FontDownload,
                    expanded = expandedSection == "fonts",
                    onToggle = {
                        expandedSection = if (expandedSection == "fonts") null else "fonts"
                    },
                    testTag = "settings_font_accordion"
                ) {
                    Text(
                        text = strings.simpleFontSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText
                    )

                    // Default App Font option
                    FontOptionRow(
                        name = strings.defaultSystemFontLabel,
                        selected = settings.activeCustomFontId.isBlank(),
                        canDelete = false,
                        onSelect = { onSelectUploadedFont("") },
                        onDelete = {},
                        testTag = "font_option_default"
                    )

                    // Permanently Saved Uploaded Fonts (never overwritten on new upload)
                    settings.uploadedFonts.forEach { font ->
                        FontOptionRow(
                            name = font.name,
                            selected = settings.activeCustomFontId == font.id,
                            canDelete = true,
                            onSelect = { onSelectUploadedFont(font.id) },
                            onDelete = { onDeleteUploadedFont(font.id) },
                            testTag = "font_option_${font.id}"
                        )
                    }

                    GlassPillButton(
                        onClick = { fontPickerLauncher.launch(arrayOf("*/*")) },
                        selected = true,
                        modifier = Modifier
                            .fillMaxWidth()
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
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.uploadNewFontBtn,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 4. Reading Size & Display (Collapsible)
            item(key = "section_size_display") {
                CompactAccordionCard(
                    title = strings.sectionSizeLayout,
                    subtitle = "${formatDigits(settings.arabicFontSizeSp.roundToInt(), lang)}sp • ${formatDigits(settings.bodyFontSizeSp.roundToInt(), lang)}sp",
                    icon = Icons.Filled.FormatSize,
                    expanded = expandedSection == "size",
                    onToggle = {
                        expandedSection = if (expandedSection == "size") null else "size"
                    },
                    testTag = "settings_size_accordion"
                ) {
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
                        valueRange = 1.4f..2.6f,
                        onValueChange = onSetArabicLineHeight
                    )

                    Text(
                        text = strings.cardDensityLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.bodyText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompactSegmentChip(
                            label = strings.densityCompact,
                            selected = settings.cardDensity == CardDensity.COMPACT,
                            onClick = { onSetCardDensity(CardDensity.COMPACT) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactSegmentChip(
                            label = strings.densityStandard,
                            selected = settings.cardDensity == CardDensity.STANDARD,
                            onClick = { onSetCardDensity(CardDensity.STANDARD) },
                            modifier = Modifier.weight(1f)
                        )
                        CompactSegmentChip(
                            label = strings.densityComfortable,
                            selected = settings.cardDensity == CardDensity.COMFORTABLE,
                            onClick = { onSetCardDensity(CardDensity.COMFORTABLE) },
                            modifier = Modifier.weight(1f)
                        )
                    }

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
                    CompactSwitchRow(
                        title = strings.glassBlurToggle,
                        checked = settings.liquidGlassBlur,
                        onCheckedChange = onSetGlassBlur
                    )
                    CompactSwitchRow(
                        title = strings.bgAnimToggle,
                        checked = settings.backgroundAnimation,
                        onCheckedChange = onSetBgAnim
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

            // 5. Tasbih, Routine, Backup & App Updates (Collapsible)
            item(key = "section_tasbih_backup") {
                CompactAccordionCard(
                    title = strings.sectionTasbihBackup,
                    subtitle = strings.checkUpdatesBtn,
                    icon = Icons.Filled.SettingsBackupRestore,
                    expanded = expandedSection == "tasbih",
                    onToggle = {
                        expandedSection = if (expandedSection == "tasbih") null else "tasbih"
                    },
                    testTag = "settings_tasbih_accordion"
                ) {
                    CompactSwitchRow(
                        title = strings.keepAwakeToggle,
                        checked = settings.keepScreenAwake,
                        onCheckedChange = onSetKeepScreenAwake
                    )
                    CompactSwitchRow(
                        title = strings.hapticToggle,
                        checked = settings.hapticEnabled,
                        onCheckedChange = onSetHaptic
                    )

                    Text(
                        text = strings.autoResetModeLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.bodyText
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
                            onClick = { showResetConfirm = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("reset_today_progress_btn"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = strings.resetTodayBtn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center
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

            // 6. Compact About Card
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
                                    color = colors.primaryAccent.copy(alpha = 0.14f)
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
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(19.dp)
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
                    HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.6f))
                    content()
                }
            }
        }
    }
}

@Composable
private fun FontOptionRow(
    name: String,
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
            colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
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
                style = MaterialTheme.typography.bodyMedium,
                color = if (selected) colors.primaryAccent else colors.titleText,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (canDelete) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(42.dp)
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
            colors.primaryAccent.copy(alpha = if (colors.isDark) 0.26f else 0.16f)
        } else {
            colors.glassSurface
        },
        border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
        modifier = modifier.heightIn(min = 44.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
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
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = colors.bodyText)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium,
                color = colors.primaryAccent,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = colors.primaryAccent,
                activeTrackColor = colors.primaryAccent
            )
        )
    }
}

@Composable
private fun CompactSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = colors.titleText,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.primaryAccent
            )
        )
    }
}
