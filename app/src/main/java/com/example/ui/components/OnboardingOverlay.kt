package com.example.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.PrayerCity
import com.example.util.PrayerTimeCalculator
import java.util.Calendar
import kotlin.math.roundToInt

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
    val context = LocalContext.current
    var step by remember { mutableIntStateOf(0) } // 0 = Language & Elder Mode, 1 = Location, 2 = Reminders
    var enableReminders by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRegion by remember { mutableStateOf("ALL") }
    var gpsStatusMessage by remember { mutableStateOf<String?>(null) }
    var gpsStatusError by remember { mutableStateOf(false) }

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

    val filteredCities = remember(searchQuery, selectedRegion) {
        PrayerTimeCalculator.PRESET_CITIES.filter { city ->
            val regionMatch = selectedRegion == "ALL" || city.region == selectedRegion
            regionMatch && city.matchesQuery(searchQuery)
        }
    }

    fun applyDetectedGpsLocation() {
        val loc = readOnboardingCoarseLocation(context)
        if (loc != null) {
            val nearest = PrayerTimeCalculator.findNearestCity(loc.first, loc.second)
            val smartLabel = when (currentLanguage) {
                AppLanguage.BANGLA -> "${nearest.nameBn} (GPS)"
                AppLanguage.URDU -> "${nearest.nameUr} (GPS)"
                AppLanguage.ENGLISH -> "${nearest.nameEn} (GPS)"
            }
            onUpdateGpsLocation(loc.first, loc.second, smartLabel)
            gpsStatusError = false
            gpsStatusMessage = when (currentLanguage) {
                AppLanguage.BANGLA -> "লোকেশন পাওয়া গেছে: $smartLabel"
                AppLanguage.URDU -> "لوکیشن مل گئی: $smartLabel"
                AppLanguage.ENGLISH -> "Detected: $smartLabel"
            }
        } else {
            gpsStatusError = true
            gpsStatusMessage = when (currentLanguage) {
                AppLanguage.BANGLA -> "জিপিএস চালু নেই—নিচের সার্চ বা তালিকা থেকে আপনার জেলা বেছে নিন।"
                AppLanguage.URDU -> "جی پی ایس دستیاب نہیں—نیچے فہرست سے اپنا شہر منتخب کریں۔"
                AppLanguage.ENGLISH -> "Location unavailable right now — pick your city below."
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            applyDetectedGpsLocation()
        } else {
            gpsStatusError = true
            gpsStatusMessage = when (currentLanguage) {
                AppLanguage.BANGLA -> "লোকেশন অনুমতি দেওয়া হয়নি—তালিকা থেকে আপনার শহর বেছে নিন।"
                AppLanguage.URDU -> "لوکیشن کی اجازت نہیں ملی—فہرست سے اپنا شہر منتخب کریں۔"
                AppLanguage.ENGLISH -> "Permission denied — please choose your city from the list."
            }
        }
    }

    fun requestGpsAutoDetect() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            applyDetectedGpsLocation()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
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
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    colors.primaryAccent.copy(alpha = 0.22f),
                                                    Color.Transparent
                                                )
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    BrandLogoSquircle(size = 54.dp)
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
                                // STEP 1: BEAUTIFUL SMART LOCATION PICKER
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
                                        AppLanguage.BANGLA -> "আপনার এলাকার সঠিক হানাফী নামাযের সময়, সাহরি-ইফতার ও কিবলা দেখার জন্য"
                                        AppLanguage.URDU -> "اپنے علاقے کے درست حنفی اوقاتِ نماز، سحر و افطار اور قبلہ کے لیے"
                                        AppLanguage.ENGLISH -> "For accurate Hanafi prayer times, Sehri-Iftar & Qibla direction"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText,
                                    textAlign = TextAlign.Center
                                )

                                // Selected Location Live Preview Hero Card
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                                    border = BorderStroke(1.2.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboard_selected_location_card")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = colors.primaryAccent,
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.LocationOn,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = activeLocationLabel,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = colors.titleText,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${String.format("%.2f", activeLat)}° N, ${String.format("%.2f", activeLng)}° E",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.mutedText
                                                )
                                            }
                                            Surface(
                                                shape = CircleShape,
                                                color = colors.doneAccent.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = when (currentLanguage) {
                                                        AppLanguage.BANGLA -> "নির্বাচিত"
                                                        AppLanguage.URDU -> "منتخب"
                                                        AppLanguage.ENGLISH -> "Selected"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.doneAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        // Live Prayer & Qibla mini stats
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            LocationPreviewStatPill(
                                                icon = Icons.Filled.WbTwilight,
                                                label = when (currentLanguage) {
                                                    AppLanguage.BANGLA -> "ফজর"
                                                    AppLanguage.URDU -> "فجر"
                                                    AppLanguage.ENGLISH -> "Fajr"
                                                },
                                                value = PrayerTimeCalculator.formatMinutes12Hour(
                                                    previewTimes.fajrMinutes,
                                                    currentLanguage
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            LocationPreviewStatPill(
                                                icon = Icons.Filled.WbSunny,
                                                label = when (currentLanguage) {
                                                    AppLanguage.BANGLA -> "মাগরিব"
                                                    AppLanguage.URDU -> "مغرب"
                                                    AppLanguage.ENGLISH -> "Maghrib"
                                                },
                                                value = PrayerTimeCalculator.formatMinutes12Hour(
                                                    previewTimes.maghribMinutes,
                                                    currentLanguage
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            LocationPreviewStatPill(
                                                icon = Icons.Filled.Explore,
                                                label = when (currentLanguage) {
                                                    AppLanguage.BANGLA -> "কিবলা"
                                                    AppLanguage.URDU -> "قبلہ"
                                                    AppLanguage.ENGLISH -> "Qibla"
                                                },
                                                value = "${formatDigits(previewTimes.qiblaDegrees.roundToInt(), currentLanguage)}°",
                                                modifier = Modifier.weight(0.85f)
                                            )
                                        }
                                    }
                                }

                                // 1-Tap GPS Auto-Detect Button
                                FilledTonalButton(
                                    onClick = { requestGpsAutoDetect() },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = colors.doneAccent.copy(alpha = if (colors.isDark) 0.22f else 0.14f),
                                        contentColor = colors.doneAccent
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("onboard_gps_detect_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MyLocation,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = when (currentLanguage) {
                                            AppLanguage.BANGLA -> "জিপিএস দিয়ে আমার বর্তমান লোকেশন খুঁজুন"
                                            AppLanguage.URDU -> "جی پی ایس سے موجودہ لوکیشن تلاش کریں"
                                            AppLanguage.ENGLISH -> "Auto-detect my location (GPS)"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                if (gpsStatusMessage != null) {
                                    Text(
                                        text = gpsStatusMessage!!,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (gpsStatusError) Color(0xFFD97706) else colors.doneAccent,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                // Instant City / District Search Bar
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Filled.Search,
                                            contentDescription = null,
                                            tint = colors.primaryAccent
                                        )
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            IconButton(onClick = { searchQuery = "" }) {
                                                Icon(
                                                    imageVector = Icons.Filled.Close,
                                                    contentDescription = "Clear search",
                                                    tint = colors.mutedText
                                                )
                                            }
                                        }
                                    },
                                    placeholder = {
                                        Text(
                                            text = when (currentLanguage) {
                                                AppLanguage.BANGLA -> "জেলা বা শহর খুঁজুন (ঢাকা, সিলেট, বগুড়া...)"
                                                AppLanguage.URDU -> "شہر تلاش کریں (ڈھاکہ، کراچی، کولکاتا...)"
                                                AppLanguage.ENGLISH -> "Search city or district (Dhaka, Sylhet...)"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.primaryAccent,
                                        unfocusedBorderColor = colors.glassBorder,
                                        focusedContainerColor = colors.glassSurface,
                                        unfocusedContainerColor = colors.glassSurface
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("onboard_city_search_input")
                                )

                                // Region Filter Chips
                                val regions = listOf(
                                    "ALL" to when (currentLanguage) {
                                        AppLanguage.BANGLA -> "সব"
                                        AppLanguage.URDU -> "سب"
                                        AppLanguage.ENGLISH -> "All"
                                    },
                                    "BD" to when (currentLanguage) {
                                        AppLanguage.BANGLA -> "বাংলাদেশ"
                                        AppLanguage.URDU -> "بنگلہ دیش"
                                        AppLanguage.ENGLISH -> "Bangladesh"
                                    },
                                    "IN" to when (currentLanguage) {
                                        AppLanguage.BANGLA -> "ভারত"
                                        AppLanguage.URDU -> "بھارت"
                                        AppLanguage.ENGLISH -> "India"
                                    },
                                    "PK" to when (currentLanguage) {
                                        AppLanguage.BANGLA -> "পাকিস্তান"
                                        AppLanguage.URDU -> "پاکستان"
                                        AppLanguage.ENGLISH -> "Pakistan"
                                    },
                                    "WORLD" to when (currentLanguage) {
                                        AppLanguage.BANGLA -> "হারামাইন ও বিশ্ব"
                                        AppLanguage.URDU -> "حرمین و عالم"
                                        AppLanguage.ENGLISH -> "Haramain & World"
                                    }
                                )
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(regions, key = { it.first }) { (code, label) ->
                                        val isSel = selectedRegion == code
                                        Surface(
                                            onClick = { selectedRegion = code },
                                            shape = CircleShape,
                                            color = if (isSel) colors.primaryAccent else colors.glassSurface,
                                            border = BorderStroke(
                                                1.dp,
                                                if (isSel) colors.primaryAccent else colors.glassBorder
                                            ),
                                            modifier = Modifier.testTag("onboard_region_chip_$code")
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSel) Color.White else colors.titleText,
                                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }

                                // Scrollable City Selector List
                                if (filteredCities.isEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = colors.glassSurface,
                                        border = BorderStroke(1.dp, colors.glassBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = when (currentLanguage) {
                                                    AppLanguage.BANGLA -> "কোনো শহর পাওয়া যায়নি"
                                                    AppLanguage.URDU -> "کوئی شہر نہیں ملا"
                                                    AppLanguage.ENGLISH -> "No matching city found"
                                                },
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.mutedText
                                            )
                                            TextButton(onClick = {
                                                searchQuery = ""
                                                selectedRegion = "ALL"
                                            }) {
                                                Text(
                                                    text = when (currentLanguage) {
                                                        AppLanguage.BANGLA -> "সব শহর দেখুন"
                                                        AppLanguage.URDU -> "تمام شہر دیکھیں"
                                                        AppLanguage.ENGLISH -> "Show all cities"
                                                    },
                                                    color = colors.primaryAccent
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 160.dp, max = 215.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        items(filteredCities, key = { it.id }) { city ->
                                            val sel = customLat == null && city.id == currentCityId
                                            val qiblaDeg = remember(city.id) {
                                                PrayerTimeCalculator.calculateQiblaBearing(city.latitude, city.longitude).roundToInt()
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (sel) colors.primaryAccent.copy(alpha = 0.16f) else colors.glassSurface,
                                                border = BorderStroke(
                                                    width = if (sel) 1.4.dp else 1.dp,
                                                    color = if (sel) colors.primaryAccent else colors.glassBorder
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 50.dp)
                                                    .clickable {
                                                        onSelectCity(city)
                                                        gpsStatusMessage = null
                                                    }
                                                    .testTag("onboard_city_${city.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.LocationOn,
                                                        contentDescription = null,
                                                        tint = if (sel) colors.primaryAccent else colors.mutedText,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = city.displayName(currentLanguage),
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = if (sel) colors.primaryAccent else colors.titleText,
                                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = city.secondaryLabel(currentLanguage),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = colors.mutedText,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Surface(
                                                        shape = CircleShape,
                                                        color = colors.primaryAccent.copy(alpha = 0.10f)
                                                    ) {
                                                        Text(
                                                            text = "${formatDigits(qiblaDeg, currentLanguage)}°",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = colors.primaryAccent,
                                                            fontWeight = FontWeight.SemiBold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    if (sel) {
                                                        Icon(
                                                            imageVector = Icons.Filled.CheckCircle,
                                                            contentDescription = null,
                                                            tint = colors.primaryAccent,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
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
                                        AppLanguage.BANGLA -> "$activeLocationLabel-এর হানাফী ওয়াক্ত অনুযায়ী ফজর, যোহর, আসর, মাগরিব ও এশার আমল মনে করিয়ে দেবে।"
                                        AppLanguage.URDU -> "$activeLocationLabel کے حنفی اوقات کے مطابق پانچوں نمازوں اور وظائف کی یاد دہانی۔"
                                        AppLanguage.ENGLISH -> "Reminds you of Fajr, Zuhr, Asr, Maghrib & Isha based on $activeLocationLabel."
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

@Composable
private fun LocationPreviewStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.glassSurface.copy(alpha = if (colors.isDark) 0.55f else 0.85f),
        border = BorderStroke(1.dp, colors.glassBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                color = colors.titleText,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@SuppressLint("MissingPermission")
private fun readOnboardingCoarseLocation(context: Context): Pair<Double, Double>? {
    return runCatching {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.GPS_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        val best = providers
            .mapNotNull { p -> runCatching { lm.getLastKnownLocation(p) }.getOrNull() }
            .maxByOrNull { it.time }
        best?.let { it.latitude to it.longitude }
    }.getOrNull()
}
