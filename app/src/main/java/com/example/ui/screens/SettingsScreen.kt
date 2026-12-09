package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.AppThemeMode
import com.example.data.model.CardDensity
import com.example.data.model.DailyResetMode
import com.example.i18n.formatDigits
import com.example.ui.components.BrandLogoSquircle
import com.example.ui.components.GlassPillButton
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.LocalStrings
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettings,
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
    onResetLayoutSizes: () -> Unit,
    onOpenFontManager: () -> Unit,
    onSetHaptic: (Boolean) -> Unit,
    onSetKeepScreenAwake: (Boolean) -> Unit,
    onSetResetMode: (DailyResetMode) -> Unit,
    onResetTodayProgress: () -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val strings = LocalStrings.current
    val fonts = LocalAppFonts.current
    val language = settings.language

    var showResetConfirm by remember { mutableStateOf(false) }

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

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .statusBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 116.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "settings_heading") {
                Text(
                    text = strings.settingsTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
            }

            // CARD 1: Appearance & Liquid Glass Display
            item(key = "card_appearance") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionTitleRow(Icons.Filled.Palette, strings.sectionAppearance)

                        Text(
                            text = strings.themeModeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.bodyText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeModeButton(
                                label = strings.themeLight,
                                selected = settings.themeMode == AppThemeMode.LIGHT,
                                testTag = "theme_light_btn",
                                onClick = { onSetThemeMode(AppThemeMode.LIGHT) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeModeButton(
                                label = strings.themeDark,
                                selected = settings.themeMode == AppThemeMode.DARK,
                                testTag = "theme_dark_btn",
                                onClick = { onSetThemeMode(AppThemeMode.DARK) },
                                modifier = Modifier.weight(1f)
                            )
                            ThemeModeButton(
                                label = strings.themeSystem,
                                selected = settings.themeMode == AppThemeMode.SYSTEM,
                                testTag = "theme_system_btn",
                                onClick = { onSetThemeMode(AppThemeMode.SYSTEM) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        ToggleSettingRow(
                            title = strings.glassBlurToggle,
                            subtitle = strings.glassBlurHint,
                            checked = settings.liquidGlassBlur,
                            testTag = "toggle_glass_blur",
                            onCheckedChange = onSetGlassBlur
                        )

                        ToggleSettingRow(
                            title = strings.bgAnimToggle,
                            subtitle = strings.bgAnimHint,
                            checked = settings.backgroundAnimation,
                            testTag = "toggle_bg_anim",
                            onCheckedChange = onSetBgAnim
                        )
                    }
                }
            }

            // CARD 2: Language Switcher (Bangla | Urdu | English)
            item(key = "card_language") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitleRow(Icons.Filled.Translate, strings.sectionLanguage)
                        Text(
                            text = strings.languageHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                AppLanguage.BANGLA to "বাংলা",
                                AppLanguage.URDU to "اردو",
                                AppLanguage.ENGLISH to "English"
                            ).forEach { (lang, label) ->
                                val selected = settings.language == lang
                                GlassPillButton(
                                    onClick = { onSetLanguage(lang) },
                                    selected = selected,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("settings_lang_${lang.code}")
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) colors.primaryAccent else colors.bodyText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // CARD 3: Size & Layout Controls with Live Preview
            item(key = "card_size_layout") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionTitleRow(Icons.Filled.FormatSize, strings.sectionSizeLayout)

                        // Live Preview Box
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.arabicSurface)
                                .border(1.dp, colors.glassBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = strings.livePreviewLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ",
                                    fontFamily = fonts.arabic,
                                    fontSize = settings.arabicFontSizeSp.sp,
                                    lineHeight = (settings.arabicFontSizeSp * settings.arabicLineHeightMultiplier).sp,
                                    color = colors.titleText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Text(
                                text = strings.livePreviewBody,
                                fontSize = settings.bodyFontSizeSp.sp,
                                lineHeight = (settings.bodyFontSizeSp * 1.55f).sp,
                                color = colors.bodyText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Arabic Font Size Slider (18–44sp)
                        SliderSettingRow(
                            label = strings.arabicSizeLabel,
                            valueText = "${formatDigits(settings.arabicFontSizeSp.roundToInt(), language)} sp",
                            value = settings.arabicFontSizeSp,
                            valueRange = 18f..44f,
                            onValueChange = onSetArabicSize
                        )

                        // Body Font Size Slider (13–24sp)
                        SliderSettingRow(
                            label = strings.bodySizeLabel,
                            valueText = "${formatDigits(settings.bodyFontSizeSp.roundToInt(), language)} sp",
                            value = settings.bodyFontSizeSp,
                            valueRange = 13f..24f,
                            onValueChange = onSetBodySize
                        )

                        // Arabic Line Height Slider (1.3–2.5)
                        SliderSettingRow(
                            label = strings.arabicLineHeightLabel,
                            valueText = formatDigits("%.2fx".format(settings.arabicLineHeightMultiplier), language),
                            value = settings.arabicLineHeightMultiplier,
                            valueRange = 1.3f..2.5f,
                            onValueChange = onSetArabicLineHeight
                        )

                        // Card Density Selector
                        Text(
                            text = strings.cardDensityLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.bodyText
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                CardDensity.COMPACT to strings.densityCompact,
                                CardDensity.STANDARD to strings.densityStandard,
                                CardDensity.COMFORTABLE to strings.densityComfortable
                            ).forEach { (density, label) ->
                                val selected = settings.cardDensity == density
                                GlassPillButton(
                                    onClick = { onSetCardDensity(density) },
                                    selected = selected,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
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
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        ToggleSettingRow(
                            title = strings.defaultTranslationToggle,
                            subtitle = null,
                            checked = settings.defaultShowTranslation,
                            testTag = "toggle_default_translation",
                            onCheckedChange = onSetDefaultShowTranslation
                        )

                        ToggleSettingRow(
                            title = strings.defaultVirtueToggle,
                            subtitle = null,
                            checked = settings.defaultShowVirtue,
                            testTag = "toggle_default_virtue",
                            onCheckedChange = onSetDefaultShowVirtue
                        )

                        GlassPillButton(
                            onClick = onResetLayoutSizes,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_sizes_btn")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.resetSizesBtn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // CARD 4: Dedicated 4-Language Font Manager Launcher
            item(key = "card_font_manager") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_font_manager_card"),
                    cornerRadius = 24.dp,
                    borderColor = colors.primaryAccent.copy(alpha = 0.40f),
                    onClick = onOpenFontManager,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SectionTitleRow(Icons.Filled.FontDownload, strings.sectionFontManager)
                            Text(
                                text = strings.fontManagerSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                            Text(
                                text = strings.openFontManager,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // CARD 5: Tasbih, Routine & JSON Backup
            item(key = "card_tasbih_backup") {
                LiquidGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        SectionTitleRow(Icons.Filled.Backup, strings.sectionTasbihBackup)

                        ToggleSettingRow(
                            title = strings.hapticToggle,
                            subtitle = strings.hapticHint,
                            checked = settings.hapticEnabled,
                            testTag = "toggle_haptic",
                            onCheckedChange = onSetHaptic
                        )

                        ToggleSettingRow(
                            title = strings.keepAwakeToggle,
                            subtitle = strings.keepAwakeHint,
                            checked = settings.keepScreenAwake,
                            testTag = "toggle_keep_awake",
                            onCheckedChange = onSetKeepScreenAwake
                        )

                        Text(
                            text = strings.autoResetModeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.bodyText
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                DailyResetMode.MIDNIGHT to strings.resetMidnight,
                                DailyResetMode.FAJR to strings.resetFajr,
                                DailyResetMode.MANUAL to strings.resetManual
                            ).forEach { (mode, label) ->
                                val selected = settings.dailyResetMode == mode
                                GlassPillButton(
                                    onClick = { onSetResetMode(mode) },
                                    selected = selected,
                                    modifier = Modifier.weight(1f),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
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
                        }

                        HorizontalDivider(color = colors.glassBorder)

                        GlassPillButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reset_today_progress_btn")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.resetTodayBtn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassPillButton(
                                onClick = { exportLauncher.launch("shajrah_aliyah_backup.json") },
                                selected = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("export_backup_btn"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Download,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = strings.exportBackupBtn,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            GlassPillButton(
                                onClick = { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("import_backup_btn"),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Upload,
                                        contentDescription = null,
                                        tint = colors.bodyText,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = strings.importBackupBtn,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.bodyText,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // CARD 6: About IR Wazifa Library
            item(key = "card_about") {
                LiquidGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_about_card"),
                    cornerRadius = 24.dp,
                    borderColor = colors.primaryAccent.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SectionTitleRow(Icons.Filled.Info, strings.sectionAbout)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BrandLogoSquircle(
                                size = 64.dp,
                                modifier = Modifier.testTag("about_brand_logo")
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = strings.appTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = strings.appSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f))
                                            .border(1.dp, colors.glassBorder, CircleShape)
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = "v${BuildConfig.VERSION_NAME}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(colors.doneAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f))
                                            .border(1.dp, colors.doneAccent.copy(alpha = 0.45f), CircleShape)
                                            .padding(horizontal = 10.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = strings.aboutOfflineBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.doneAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = strings.aboutDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.bodyText
                        )
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = colors.glassSurfaceStrong,
            title = {
                Text(
                    text = strings.confirmResetTodayTitle,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = strings.confirmResetTodayBody,
                    color = colors.bodyText
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetTodayProgress()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.testTag("confirm_reset_today_btn")
                ) {
                    Text(strings.reset)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(strings.cancel, color = colors.mutedText)
                }
            }
        )
    }
}

@Composable
private fun SectionTitleRow(icon: ImageVector, title: String) {
    val colors = LocalLiquidGlassColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = icon,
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
}

@Composable
private fun ThemeModeButton(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    GlassPillButton(
        onClick = onClick,
        selected = selected,
        modifier = modifier.testTag(testTag),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.primaryAccent else colors.bodyText,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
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
            modifier = Modifier.testTag(testTag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.primaryAccent
            )
        )
    }
}

@Composable
private fun SliderSettingRow(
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.bodyText
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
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
