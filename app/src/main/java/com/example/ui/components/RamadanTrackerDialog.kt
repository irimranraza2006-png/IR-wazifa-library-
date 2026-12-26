package com.example.ui.components

import com.example.ui.theme.contrastOnAccent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.PrayerTimeCalculator
import java.util.Calendar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamadanTrackerDialog(
    settings: AppSettings,
    onToggleFastDay: (Int) -> Unit,
    onSetTaraweehCount: (Int) -> Unit,
    onToggleQuranJuz: (Int) -> Unit,
    onResetAll: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = settings.language
    val haptic = LocalHapticFeedback.current
    var showResetConfirm by remember { mutableStateOf(false) }

    val todayTimes = remember(settings.prayerCityId, settings.gpsLatitude, settings.gpsLongitude, settings.gpsLocationLabel) {
        val loc = com.example.util.LocationHierarchy.resolveInitial(
            cityId = settings.prayerCityId,
            gpsLat = settings.gpsLatitude,
            gpsLng = settings.gpsLongitude,
            savedLabel = settings.gpsLocationLabel
        )
        val cityFallback = PrayerTimeCalculator.cityById(settings.prayerCityId)
        val lat = settings.gpsLatitude ?: loc.thana.latitude ?: cityFallback.latitude
        val lng = settings.gpsLongitude ?: loc.thana.longitude ?: cityFallback.longitude
        PrayerTimeCalculator.calculate(latitude = lat, longitude = lng, calendar = Calendar.getInstance())
    }

    val fastCount = settings.ramadanFastsDone.size
    val juzCount = settings.ramadanQuranJuzDone.size
    val taraweehCount = settings.ramadanTaraweehCount

    val accent = Color(0xFF0F766E)
    val gold = Color(0xFFD97706)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)
        Surface(
            color = colors.bgBottom,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("ramadan_tracker_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Surface(
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ramadan_tracker_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.titleText
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "رمضان و روزہ ٹریکر"
                                    AppLanguage.ENGLISH -> "Ramadan & Fasting Tracker"
                                    AppLanguage.BANGLA -> "রমাযান ও রোযা ট্র্যাকার"
                                },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.titleText
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "سحری و افطار، تراویح اور ختمِ قرآن"
                                    AppLanguage.ENGLISH -> "Sahri/Iftar, Taraweeh & Quran Khatm"
                                    AppLanguage.BANGLA -> "সাহরি-ইফতার, তারাবীহ ও খতমে কুরআন"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                        IconButton(
                            onClick = { showResetConfirm = true },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("ramadan_tracker_reset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Reset",
                                tint = colors.mutedText
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 680.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Hero Sahri & Iftar Card
                        item(key = "ramadan_hero") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = colors.glassSurfaceStrong,
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    accent.copy(alpha = if (colors.isDark) 0.30f else 0.14f),
                                                    gold.copy(alpha = if (colors.isDark) 0.18f else 0.08f)
                                                )
                                            )
                                        )
                                        .padding(16.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = colors.glassSurfaceStrong,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.NightsStay,
                                                        contentDescription = null,
                                                        tint = accent,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Column {
                                                        Text(
                                                            text = when (lang) {
                                                                AppLanguage.URDU -> "سحری ختم"
                                                                AppLanguage.ENGLISH -> "Sahri Ends"
                                                                AppLanguage.BANGLA -> "সাহরি শেষ"
                                                            },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = colors.mutedText
                                                        )
                                                        Text(
                                                            text = PrayerTimeCalculator.formatMinutes12Hour(todayTimes.sehriEndMinutes, lang),
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                            color = colors.titleText
                                                        )
                                                    }
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = colors.glassSurfaceStrong,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.WbTwilight,
                                                        contentDescription = null,
                                                        tint = gold,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                    Column {
                                                        Text(
                                                            text = when (lang) {
                                                                AppLanguage.URDU -> "افطار وقت"
                                                                AppLanguage.ENGLISH -> "Iftar Time"
                                                                AppLanguage.BANGLA -> "ইফতারের সময়"
                                                            },
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = colors.mutedText
                                                        )
                                                        Text(
                                                            text = PrayerTimeCalculator.formatMinutes12Hour(todayTimes.iftarMinutes, lang),
                                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                            color = colors.titleText
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Summary strip
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly
                                        ) {
                                            SummaryMetric(
                                                label = when (lang) {
                                                    AppLanguage.URDU -> "روزے"
                                                    AppLanguage.ENGLISH -> "Fasts"
                                                    AppLanguage.BANGLA -> "রোযা"
                                                },
                                                value = "${formatDigits(fastCount, lang)}/${formatDigits(30, lang)}",
                                                accent = accent
                                            )
                                            SummaryMetric(
                                                label = when (lang) {
                                                    AppLanguage.URDU -> "تراویح"
                                                    AppLanguage.ENGLISH -> "Taraweeh"
                                                    AppLanguage.BANGLA -> "তারাবীহ"
                                                },
                                                value = "${formatDigits(taraweehCount, lang)}/${formatDigits(30, lang)}",
                                                accent = gold
                                            )
                                            SummaryMetric(
                                                label = when (lang) {
                                                    AppLanguage.URDU -> "پارے"
                                                    AppLanguage.ENGLISH -> "Quran Juz"
                                                    AppLanguage.BANGLA -> "পারা"
                                                },
                                                value = "${formatDigits(juzCount, lang)}/${formatDigits(30, lang)}",
                                                accent = colors.primaryAccent
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 30-Day Fasting Checklist
                        item(key = "ramadan_fasts") {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 20.dp,
                                strongSurface = true,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "۳۰ روزوں کا چیک لسٹ"
                                                AppLanguage.ENGLISH -> "30-Day Fasting Checklist"
                                                AppLanguage.BANGLA -> "৩০ দিনের রোযা চেকলিস্ট"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = colors.titleText
                                        )
                                        Text(
                                            text = "${formatDigits(fastCount, lang)}/${formatDigits(30, lang)}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = accent
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { fastCount / 30f },
                                        color = accent,
                                        trackColor = accent.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape)
                                    )
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        for (day in 1..30) {
                                            val done = day in settings.ramadanFastsDone
                                            Surface(
                                                onClick = {
                                                    if (settings.hapticEnabled) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                    onToggleFastDay(day)
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (done) accent else colors.glassSurface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (done) accent else colors.glassBorder
                                                ),
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("ramadan_fast_day_$day")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    if (done) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Check,
                                                            contentDescription = "Day $day done",
                                                            tint = Color.White,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    } else {
                                                        Text(
                                                            text = formatDigits(day, lang),
                                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                            color = colors.titleText
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Taraweeh Counter
                        item(key = "ramadan_taraweeh") {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 20.dp,
                                strongSurface = true,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = gold.copy(alpha = 0.16f),
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Bedtime,
                                                    contentDescription = null,
                                                    tint = gold,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "تراویح ٹریکر"
                                                    AppLanguage.ENGLISH -> "Taraweeh Nights"
                                                    AppLanguage.BANGLA -> "তারাবীহ ট্র্যাকার"
                                                },
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = colors.titleText
                                            )
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "${formatDigits(taraweehCount, lang)} / ۳۰ راتیں مکمل"
                                                    AppLanguage.ENGLISH -> "$taraweehCount / 30 nights completed"
                                                    AppLanguage.BANGLA -> "${formatDigits(taraweehCount, lang)} / ৩০ রাত সম্পন্ন"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.mutedText
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onSetTaraweehCount((taraweehCount - 1).coerceAtLeast(0)) },
                                            enabled = taraweehCount > 0,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("ramadan_taraweeh_minus")
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = colors.titleText)
                                        }
                                        Text(
                                            text = formatDigits(taraweehCount, lang),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = gold
                                        )
                                        IconButton(
                                            onClick = {
                                                if (settings.hapticEnabled) {
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                                onSetTaraweehCount((taraweehCount + 1).coerceAtMost(30))
                                            },
                                            enabled = taraweehCount < 30,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("ramadan_taraweeh_plus")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "Increase", tint = gold)
                                        }
                                    }
                                }
                            }
                        }

                        // 30-Juz Khatm-e-Quran Tracker
                        item(key = "ramadan_quran_khatm") {
                            LiquidGlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 20.dp,
                                strongSurface = true,
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                                contentDescription = null,
                                                tint = colors.primaryAccent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "ختمِ قرآن (۳۰ پارے)"
                                                    AppLanguage.ENGLISH -> "Khatm-e-Quran (30 Juz)"
                                                    AppLanguage.BANGLA -> "খতমে কুরআন (৩০ পারা)"
                                                },
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                color = colors.titleText
                                            )
                                        }
                                        Text(
                                            text = "${formatDigits(juzCount, lang)}/${formatDigits(30, lang)}",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                            color = colors.primaryAccent
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { juzCount / 30f },
                                        color = colors.primaryAccent,
                                        trackColor = colors.primaryAccent.copy(alpha = 0.16f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(CircleShape)
                                    )
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        for (juz in 1..30) {
                                            val done = juz in settings.ramadanQuranJuzDone
                                            Surface(
                                                onClick = {
                                                    if (settings.hapticEnabled) {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    }
                                                    onToggleQuranJuz(juz)
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (done) colors.primaryAccent else colors.glassSurface,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (done) colors.primaryAccent else colors.glassBorder
                                                ),
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .testTag("ramadan_juz_$juz")
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = formatDigits(juz, lang),
                                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                        color = if (done) colors.primaryAccent.contrastOnAccent() else colors.titleText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(12.dp)) }
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "رمضان ٹریکر ری سیٹ کریں؟"
                        AppLanguage.ENGLISH -> "Reset Ramadan Tracker?"
                        AppLanguage.BANGLA -> "রমাযান ট্র্যাকার রিসেট করবেন?"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "تمام نشان زدہ روزے، تراویح اور قرآن پارے صفر ہو جائیں گے۔"
                        AppLanguage.ENGLISH -> "This will clear all checked fast days, Taraweeh nights, and Quran Juz."
                        AppLanguage.BANGLA -> "সব চিহ্নিত রোযা, তারাবীহ ও কুরআন পারার হিসাব নতুন করে শুরু হবে।"
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetAll()
                        showResetConfirm = false
                    },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "ری سیٹ"
                            AppLanguage.ENGLISH -> "Reset"
                            AppLanguage.BANGLA -> "রিসেট করুন"
                        },
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirm = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                            AppLanguage.BANGLA -> "বাতিল"
                        }
                    )
                }
            }
        )
    }
}

@Composable
private fun SummaryMetric(
    label: String,
    value: String,
    accent: Color
) {
    val colors = LocalLiquidGlassColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = accent
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.mutedText
        )
    }
}
