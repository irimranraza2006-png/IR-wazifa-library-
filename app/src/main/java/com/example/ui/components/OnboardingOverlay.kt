package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.PrayerCity
import com.example.util.PrayerTimeCalculator

@Composable
fun OnboardingOverlay(
    currentLanguage: AppLanguage,
    currentCityId: String,
    elderFriendlyMode: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleElderMode: (Boolean) -> Unit,
    onSelectCity: (PrayerCity) -> Unit,
    onFinish: (enableAutoReminders: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    var step by remember { mutableIntStateOf(0) } // 0 = Language & Elder Mode, 1 = City, 2 = Reminders
    var enableReminders by remember { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.bgTop.copy(alpha = 0.97f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp)
            .testTag("onboarding_overlay"),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            cornerRadius = 26.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.35f),
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Step Dots
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { i ->
                        Box(
                            modifier = Modifier
                                .size(width = if (i == step) 26.dp else 8.dp, height = 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (i == step) colors.primaryAccent else colors.mutedText.copy(alpha = 0.30f)
                                )
                        )
                    }
                }

                BrandLogoSquircle(size = 54.dp)

                when (step) {
                    0 -> {
                        Text(
                            text = "আস-সালামু আলাইকুম",
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "IR Wazifa Library v2.0-এ স্বাগতম। আপনার পছন্দের ভাষা এবং পড়ার ধরন বেছে নিন।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.mutedText,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                AppLanguage.BANGLA to "বাংলা",
                                AppLanguage.URDU to "اردو",
                                AppLanguage.ENGLISH to "English"
                            ).forEach { (lang, lbl) ->
                                val sel = currentLanguage == lang
                                Surface(
                                    onClick = { onSelectLanguage(lang) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (sel) colors.primaryAccent else colors.glassSurface,
                                    border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("onboard_lang_${lang.code}")
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    ) {
                                        Text(
                                            text = lbl,
                                            color = if (sel) Color.White else colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.glassSurface,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Visibility, contentDescription = null, tint = colors.primaryAccent)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "মুরব্বী মোড (বড় ও স্পষ্ট লেখা)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "চোখের আরামের জন্য আরবি ও বাংলা অক্ষর বড় রাখবে",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                                Switch(
                                    checked = elderFriendlyMode,
                                    onCheckedChange = onToggleElderMode,
                                    modifier = Modifier.testTag("onboard_elder_switch")
                                )
                            }
                        }
                    }

                    1 -> {
                        Icon(Icons.Filled.LocationCity, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(30.dp))
                        Text(
                            text = "আপনার শহর নির্বাচন করুন",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "আপনার শহরের সঠিক হানাফী নামাযের সময়, নিষিদ্ধ ওয়াক্ত ও কিবলার জন্য",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText,
                            textAlign = TextAlign.Center
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(PrayerTimeCalculator.PRESET_CITIES, key = { it.id }) { city ->
                                val sel = city.id == currentCityId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (sel) colors.primaryAccent.copy(alpha = 0.16f) else colors.glassSurface,
                                    border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectCity(city) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = city.displayName(currentLanguage),
                                            color = if (sel) colors.primaryAccent else colors.titleText,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                        )
                                        if (sel) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = colors.doneAccent, modifier = Modifier.size(32.dp))
                        Text(
                            text = "৫ ওয়াক্ত অটো রিমাইন্ডার",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "আপনার শহরের হানাফী ওয়াক্ত অনুযায়ী ফজর, যোহর, আসর, মাগরিব ও এশার আমল মনে করিয়ে দেবে।",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.mutedText,
                            textAlign = TextAlign.Center
                        )
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.glassSurface,
                            border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.40f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "৫ ওয়াক্ত রিমাইন্ডার চালু করুন",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Switch(
                                    checked = enableReminders,
                                    onCheckedChange = { enableReminders = it }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { onFinish(false) },
                        modifier = Modifier.testTag("onboarding_skip_btn")
                    ) {
                        Text("এড়িয়ে যান", color = colors.mutedText)
                    }

                    Button(
                        onClick = {
                            if (step < 2) step++ else onFinish(enableReminders)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_next_btn")
                    ) {
                        Text(
                            text = if (step < 2) "পরবর্তী ধাপ" else "বিসমিল্লাহ শুরু করুন",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                    }
                }
            }
        }
    }
}
