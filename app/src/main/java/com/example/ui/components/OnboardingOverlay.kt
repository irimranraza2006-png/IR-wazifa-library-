package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.PrayerCity
import com.example.util.PrayerTimeCalculator
import java.util.Calendar

@Composable
fun OnboardingOverlay(
    currentLanguage: AppLanguage,
    currentCityId: String,
    customLat: Double? = null,
    customLng: Double? = null,
    customLocationName: String = "",
    elderFriendlyMode: Boolean,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleElderMode: (Boolean) -> Unit,
    onSelectCity: (PrayerCity) -> Unit,
    onUpdateGpsLocation: (Double, Double, String) -> Unit = { _, _, _ -> },
    onFinish: (enableAutoReminders: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    var step by remember { mutableIntStateOf(0) } // 0 = Language & Elder Mode, 1 = 5-Level Location, 2 = Reminders
    var enableReminders by remember { mutableStateOf(true) }

    val selectedCity = remember(currentCityId) { PrayerTimeCalculator.cityById(currentCityId) }
    val activeLat = customLat ?: selectedCity.latitude
    val activeLng = customLng ?: selectedCity.longitude
    val activeLocationLabel = if (customLat != null && customLng != null && customLocationName.isNotBlank()) {
        customLocationName
    } else {
        selectedCity.displayName(currentLanguage)
    }

    val previewTimes = remember(activeLat, activeLng) {
        PrayerTimeCalculator.calculate(activeLat, activeLng, Calendar.getInstance())
    }

    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            colors.bgTop.copy(alpha = 0.98f),
            colors.bgMid.copy(alpha = 0.98f),
            colors.bgBottom.copy(alpha = 0.99f)
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("onboarding_overlay"),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth(),
            cornerRadius = 28.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.35f),
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Header: Step Pills + Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val stepLabels = when (currentLanguage) {
                            AppLanguage.BANGLA -> listOf("১. ভাষা", "২. লোকেশন", "৩. ওয়াক্ত")
                            AppLanguage.URDU -> listOf("۱۔ زبان", "۲۔ لوکیشن", "۳۔ اوقات")
                            AppLanguage.ENGLISH -> listOf("1. Language", "2. Location", "3. Alerts")
                        }
                        stepLabels.forEachIndexed { i, label ->
                            val isActive = i == step
                            val isDone = i < step
                            Surface(
                                onClick = { step = i },
                                shape = CircleShape,
                                color = when {
                                    isActive -> colors.primaryAccent
                                    isDone -> colors.doneAccent.copy(alpha = 0.16f)
                                    else -> colors.glassSurface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isActive -> colors.primaryAccent
                                        isDone -> colors.doneAccent.copy(alpha = 0.45f)
                                        else -> colors.glassBorder
                                    }
                                ),
                                modifier = Modifier.testTag("onboarding_step_pill_$i")
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isActive -> Color.White
                                        isDone -> colors.doneAccent
                                        else -> colors.mutedText
                                    },
                                    fontWeight = if (isActive || isDone) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    TextButton(
                        onClick = { onFinish(false) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_skip_btn")
                    ) {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> "এড়িয়ে যান"
                                AppLanguage.URDU -> "چھوڑیں"
                                AppLanguage.ENGLISH -> "Skip"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.mutedText
                        )
                    }
                }

                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "onboarding_step_content"
                ) { activeStep ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        when (activeStep) {
                            0 -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(146.dp)
                                        .clip(RoundedCornerShape(18.dp))
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_onboarding_welcome_1797525177598),
                                        contentDescription = when (currentLanguage) {
                                            AppLanguage.BANGLA -> "IR Wazifa Library স্বাগতম চিত্র"
                                            AppLanguage.URDU -> "IR Wazifa Library خوش آمدید تصویر"
                                            AppLanguage.ENGLISH -> "IR Wazifa Library welcome artwork"
                                        },
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(
                                                        Color.Transparent,
                                                        colors.glassSurfaceStrong.copy(alpha = 0.78f)
                                                    )
                                                )
                                            )
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 10.dp)
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(colors.glassSurfaceStrong.copy(alpha = 0.9f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        BrandLogoSquircle(size = 46.dp)
                                    }
                                }

                                Text(
                                    text = when (currentLanguage) {
                                        AppLanguage.BANGLA -> "আস-সালামু আলাইকুম"
                                        AppLanguage.URDU -> "السلام علیکم ورحمۃ اللہ"
                                        AppLanguage.ENGLISH -> "As-Salamu Alaykum"
                                    },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = when (currentLanguage) {
                                        AppLanguage.BANGLA -> "IR Wazifa Library-তে স্বাগতম। প্রথমে আপনার পছন্দের ভাষা এবং পড়ার আরামদায়ক ধরন বেছে নিন।"
                                        AppLanguage.URDU -> "IR Wazifa Library میں خوش آمدید۔ پہلے اپنی پسندیدہ زبان اور پڑھنے کا انداز منتخب کریں۔"
                                        AppLanguage.ENGLISH -> "Welcome to IR Wazifa Library. Choose your preferred language and reading comfort."
                                    },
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
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (sel) colors.primaryAccent else colors.glassSurface,
                                            border = BorderStroke(
                                                1.2.dp,
                                                if (sel) colors.primaryAccent else colors.glassBorder
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 52.dp)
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
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = colors.primaryAccent.copy(alpha = 0.14f),
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    Icons.Filled.Visibility,
                                                    contentDescription = null,
                                                    tint = colors.primaryAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = when (currentLanguage) {
                                                    AppLanguage.BANGLA -> "মুরব্বী মোড (বড় ও স্পষ্ট লেখা)"
                                                    AppLanguage.URDU -> "بزرگ موڈ (بڑا اور واضح خط)"
                                                    AppLanguage.ENGLISH -> "Elder Mode (Larger Text)"
                                                },
                                                style = MaterialTheme.typography.titleSmall,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = when (currentLanguage) {
                                                    AppLanguage.BANGLA -> "চোখের আরামের জন্য আরবি ও বাংলা অক্ষর বড় রাখবে"
                                                    AppLanguage.URDU -> "آنکھوں کی آسانی کے لیے عربی اور اردو الفاظ بڑے رکھے گا"
                                                    AppLanguage.ENGLISH -> "Enlarges Arabic & body text for comfortable reading"
                                                },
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
                                // STEP 1: 5-LEVEL CASCADING DROPDOWN LOCATION PICKER
                                Text(
                                    text = when (currentLanguage) {
                                        AppLanguage.BANGLA -> "আপনার লোকেশন নির্বাচন করুন"
                                        AppLanguage.URDU -> "اپنی لوکیشن منتخب کریں"
                                        AppLanguage.ENGLISH -> "Choose Your Location"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = when (currentLanguage) {
                                        AppLanguage.BANGLA -> "ড্রপডাউন থেকে ধাপে ধাপে দেশ → বিভাগ → জেলা → থানা ও এলাকা বেছে নিন"
                                        AppLanguage.URDU -> "ڈراپ ڈاؤن سے مرحلہ وار ملک ← صوبہ ← ضلع ← تحصیل اور علاقہ منتخب کریں"
                                        AppLanguage.ENGLISH -> "Select Country → Division → District → Thana & Area step by step"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText,
                                    textAlign = TextAlign.Center
                                )

                                CascadingLocationPicker(
                                    language = currentLanguage,
                                    currentCityId = currentCityId,
                                    customLat = customLat,
                                    customLng = customLng,
                                    customLocationName = customLocationName,
                                    startEmptyForWizard = true,
                                    onLocationSelected = { lat, lng, label, districtId ->
                                        PrayerTimeCalculator.PRESET_CITIES
                                            .firstOrNull { it.id == districtId }
                                            ?.let { onSelectCity(it) }
                                        onUpdateGpsLocation(lat, lng, label)
                                    }
                                )
                            }

                            else -> {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.doneAccent.copy(alpha = 0.15f),
                                    modifier = Modifier.size(56.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Filled.NotificationsActive,
                                            contentDescription = null,
                                            tint = colors.doneAccent,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = when (currentLanguage) {
                                        AppLanguage.BANGLA -> "৫ ওয়াক্ত অটো রিমাইন্ডার"
                                        AppLanguage.URDU -> "۵ اوقات آٹو ریمائنڈر"
                                        AppLanguage.ENGLISH -> "5-Waqt Auto Reminders"
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = when (currentLanguage) {
                                        AppLanguage.BANGLA -> "$activeLocationLabel-এর হানাফী ওয়াক্ত অনুযায়ী ফজর, যোহর, আসর, মাগরিব ও এশা এবং চাঁদের বিশেষ তারিখের আমল মনে করিয়ে দেবে।"
                                        AppLanguage.URDU -> "$activeLocationLabel کے حنفی اوقات کے مطابق پانچوں نمازوں، وظائف اور خاص ہجری ایام کی یاد دہانی۔"
                                        AppLanguage.ENGLISH -> "Reminds you of Fajr, Zuhr, Asr, Maghrib, Isha & special Hijri date amals based on $activeLocationLabel."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.mutedText,
                                    textAlign = TextAlign.Center
                                )

                                // Today's 5-Waqt compact preview card for their chosen location
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    val schedule = listOf(
                                        (when (currentLanguage) {
                                            AppLanguage.BANGLA -> "ফজর"
                                            AppLanguage.URDU -> "فجر"
                                            AppLanguage.ENGLISH -> "Fajr"
                                        }) to previewTimes.fajrMinutes,
                                        (when (currentLanguage) {
                                            AppLanguage.BANGLA -> "যোহর"
                                            AppLanguage.URDU -> "ظہر"
                                            AppLanguage.ENGLISH -> "Zuhr"
                                        }) to previewTimes.zuhrMinutes,
                                        (when (currentLanguage) {
                                            AppLanguage.BANGLA -> "আসর"
                                            AppLanguage.URDU -> "عصر"
                                            AppLanguage.ENGLISH -> "Asr"
                                        }) to previewTimes.asrMinutes,
                                        (when (currentLanguage) {
                                            AppLanguage.BANGLA -> "মাগরিব"
                                            AppLanguage.URDU -> "مغرب"
                                            AppLanguage.ENGLISH -> "Maghrib"
                                        }) to previewTimes.maghribMinutes,
                                        (when (currentLanguage) {
                                            AppLanguage.BANGLA -> "এশা"
                                            AppLanguage.URDU -> "عشاء"
                                            AppLanguage.ENGLISH -> "Isha"
                                        }) to previewTimes.ishaMinutes
                                    )
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        schedule.forEach { (waqtName, mins) ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = waqtName,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.titleText,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = PrayerTimeCalculator.formatMinutes12Hour(mins, currentLanguage),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.primaryAccent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }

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
                                            text = when (currentLanguage) {
                                                AppLanguage.BANGLA -> "৫ ওয়াক্ত রিমাইন্ডার চালু করুন"
                                                AppLanguage.URDU -> "۵ اوقات ریمائنڈر فعال کریں"
                                                AppLanguage.ENGLISH -> "Enable 5-Waqt Reminders"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Switch(
                                            checked = enableReminders,
                                            onCheckedChange = { enableReminders = it },
                                            modifier = Modifier.testTag("onboard_reminders_switch")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // Bottom Navigation Action Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = { step-- },
                            shape = CircleShape,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("onboarding_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = null,
                                tint = colors.titleText,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = when (currentLanguage) {
                                    AppLanguage.BANGLA -> "পূর্ববর্তী"
                                    AppLanguage.URDU -> "پچھلا"
                                    AppLanguage.ENGLISH -> "Back"
                                },
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (step < 2) step++ else onFinish(enableReminders)
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_next_btn")
                    ) {
                        Text(
                            text = when {
                                step == 0 -> when (currentLanguage) {
                                    AppLanguage.BANGLA -> "লোকেশন বেছে নিন"
                                    AppLanguage.URDU -> "لوکیشن منتخب کریں"
                                    AppLanguage.ENGLISH -> "Choose Location"
                                }
                                step == 1 -> when (currentLanguage) {
                                    AppLanguage.BANGLA -> "পরবর্তী ধাপ"
                                    AppLanguage.URDU -> "اگلا مرحلہ"
                                    AppLanguage.ENGLISH -> "Next Step"
                                }
                                else -> when (currentLanguage) {
                                    AppLanguage.BANGLA -> "বিসমিল্লাহ শুরু করুন"
                                    AppLanguage.URDU -> "بسم اللہ شروع کریں"
                                    AppLanguage.ENGLISH -> "Start with Bismillah"
                                }
                            },
                            fontWeight = FontWeight.Bold
                        )
                        if (step < 2) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
