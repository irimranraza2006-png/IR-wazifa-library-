package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Face3
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.UserGenderMode
import com.example.ui.CloudSyncUiState
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.AvatarStorageHelper
import com.example.util.PrayerCity
import com.example.util.PrayerTimeCalculator
import com.example.util.UserAvatarCircle

@Composable
fun OnboardingOverlay(
    currentLanguage: AppLanguage,
    currentCityId: String,
    customLat: Double? = null,
    customLng: Double? = null,
    customLocationName: String = "",
    elderFriendlyMode: Boolean,
    initialDisplayName: String = "",
    initialAvatarPath: String = "",
    initialGenderMode: UserGenderMode = UserGenderMode.MALE,
    initialNaykAamalReminder: Boolean = true,
    cloudSyncState: CloudSyncUiState = CloudSyncUiState(),
    onSignInGoogleCloud: (android.content.Context) -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleElderMode: (Boolean) -> Unit,
    onSelectCity: (PrayerCity) -> Unit,
    onUpdateGpsLocation: (Double, Double, String) -> Unit = { _, _, _ -> },
    onFinish: (enableAutoReminders: Boolean) -> Unit,
    onFinishWithProfile: (
        displayName: String,
        avatarPath: String,
        genderMode: UserGenderMode,
        enableAutoReminders: Boolean,
        enableNaykAamalReminder: Boolean
    ) -> Unit = { _, _, _, enableAuto, _ -> onFinish(enableAuto) },
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current

    var displayName by remember(initialDisplayName) { mutableStateOf(initialDisplayName) }
    var avatarPath by remember(initialAvatarPath) { mutableStateOf(initialAvatarPath) }
    var genderMode by remember(initialGenderMode) { mutableStateOf(initialGenderMode) }
    var enablePrayerReminders by remember { mutableStateOf(true) }
    var enableNaykReminder by remember(initialNaykAamalReminder) { mutableStateOf(initialNaykAamalReminder) }
    var showLocationPicker by remember { mutableStateOf(false) }

    // Auto-fill display name when Google Sign-In succeeds
    LaunchedEffect(cloudSyncState.user?.displayName) {
        val googleName = cloudSyncState.user?.displayName?.trim().orEmpty()
        if (googleName.isNotBlank() && displayName.isBlank()) {
            displayName = googleName
        }
    }

    var pendingCropUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingCropUri = uri
        }
    }

    pendingCropUri?.let { cropUri ->
        ImageCropRotateDialog(
            imageUri = cropUri,
            language = currentLanguage,
            onCroppedSaved = { saved ->
                avatarPath = saved
                pendingCropUri = null
            },
            onDismiss = { pendingCropUri = null }
        )
    }

    val selectedCity = remember(currentCityId) { PrayerTimeCalculator.cityById(currentCityId) }
    val activeLocationLabel = if (customLat != null && customLng != null && customLocationName.isNotBlank()) {
        customLocationName
    } else {
        selectedCity.displayName(currentLanguage)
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
            .padding(horizontal = 16.dp, vertical = 12.dp)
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
                // Hero banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_onboarding_welcome_1797525177598),
                        contentDescription = "IR Wazifa Library welcome artwork",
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
                                        colors.glassSurfaceStrong.copy(alpha = 0.82f)
                                    )
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BrandLogoSquircle(size = 44.dp)
                        Column {
                            Text(
                                text = "السَّلَامُ عَلَيْكُمْ",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "সবকিছু এক পেজেই সেট করে শুরু করুন",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.mutedText
                            )
                        }
                    }
                    TextButton(
                        onClick = {
                            onFinishWithProfile(displayName, avatarPath, genderMode, false, enableNaykReminder)
                        },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .heightIn(min = 48.dp)
                            .testTag("onboarding_skip_btn")
                    ) {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> "এড়িয়ে যান"
                                AppLanguage.URDU -> "چھوڑیں"
                                AppLanguage.ENGLISH -> "Skip"
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 1. Optional Google Sign-In Card
                val cloudUser = cloudSyncState.user
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(
                        1.dp,
                        if (cloudUser != null) colors.doneAccent.copy(alpha = 0.45f) else colors.glassBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (cloudUser != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.CloudDone, contentDescription = null, tint = colors.doneAccent)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cloudUser.displayName.ifBlank { cloudUser.email },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Google অ্যাকাউন্ট যুক্ত হয়েছে",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.doneAccent
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSignInGoogleCloud(context) },
                                enabled = !cloudSyncState.isBusy,
                                shape = CircleShape,
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("onboard_google_signin_btn")
                            ) {
                                if (cloudSyncState.isBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = when (currentLanguage) {
                                            AppLanguage.BANGLA -> "Google দিয়ে লগইন (ঐচ্ছিক)"
                                            AppLanguage.URDU -> "Google سے سائن ان"
                                            AppLanguage.ENGLISH -> "Sign in with Google"
                                        },
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Avatar Picker + Display Name
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(contentAlignment = Alignment.BottomEnd) {
                        UserAvatarCircle(
                            avatarPath = avatarPath,
                            displayName = displayName,
                            size = 64.dp
                        )
                        Surface(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = CircleShape,
                            color = colors.primaryAccent,
                            modifier = Modifier
                                .size(48.dp)
                                .padding(10.dp)
                                .testTag("onboard_pick_photo_btn")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PhotoCamera,
                                    contentDescription = "Choose photo",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(40) },
                        singleLine = true,
                        label = {
                            Text(
                                when (currentLanguage) {
                                    AppLanguage.BANGLA -> "আপনার নাম (হোম স্ক্রিনে দেখাবে)"
                                    AppLanguage.URDU -> "آپ کا نام"
                                    AppLanguage.ENGLISH -> "Your Name"
                                }
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = colors.primaryAccent)
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primaryAccent,
                            unfocusedBorderColor = colors.glassBorder,
                            focusedTextColor = colors.titleText,
                            unfocusedTextColor = colors.titleText
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboard_name_input")
                    )
                }

                // 3. Brother / Sister Mode Selector
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.BANGLA -> "নেক আমল ও অভিজ্ঞতার ধরন বেছে নিন"
                            AppLanguage.URDU -> "اپنا موڈ منتخب کریں"
                            AppLanguage.ENGLISH -> "Select your Nayk Aamal mode"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            Triple(UserGenderMode.MALE, "পুরুষ", "৭২টি নেক আমল"),
                            Triple(UserGenderMode.FEMALE, "মহিলা", "৬৩টি নেক আমল")
                        ).forEach { (mode, title, subtitle) ->
                            val selected = genderMode == mode
                            Surface(
                                onClick = { genderMode = mode },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) colors.primaryAccent else colors.glassSurface,
                                border = BorderStroke(
                                    1.2.dp,
                                    if (selected) colors.primaryAccent else colors.glassBorder
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 58.dp)
                                    .testTag("onboard_gender_${mode.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (mode == UserGenderMode.MALE) Icons.Filled.Face else Icons.Filled.Face3,
                                        contentDescription = null,
                                        tint = if (selected) Color.White else colors.primaryAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Column {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) Color.White else colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) Color.White.copy(alpha = 0.85f) else colors.mutedText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. Language Chips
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
                            border = BorderStroke(
                                1.2.dp,
                                if (sel) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("onboard_lang_${lang.code}")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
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

                // 5. Location Expandable Row
                Surface(
                    onClick = { showLocationPicker = !showLocationPicker },
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("onboard_location_toggle")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = colors.primaryAccent)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "লোকেশন: $activeLocationLabel",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "পরিবর্তন করতে ট্যাপ করুন",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                        Icon(
                            imageVector = if (showLocationPicker) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = colors.mutedText
                        )
                    }
                }

                AnimatedVisibility(visible = showLocationPicker) {
                    CascadingLocationPicker(
                        language = currentLanguage,
                        currentCityId = currentCityId,
                        customLat = customLat,
                        customLng = customLng,
                        customLocationName = customLocationName,
                        startEmptyForWizard = false,
                        onLocationSelected = { lat, lng, label, districtId ->
                            PrayerTimeCalculator.PRESET_CITIES
                                .firstOrNull { it.id == districtId }
                                ?.let { onSelectCity(it) }
                            onUpdateGpsLocation(lat, lng, label)
                        }
                    )
                }

                // 6. Auto Reminders & Nightly Nayk Aamal Switch Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = colors.doneAccent, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "রাতের নেক আমল রিমাইন্ডার",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "প্রতিদিন এশার ১ ঘণ্টা পর অটো নোটিফিকেশন",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText
                                )
                            }
                            Switch(
                                checked = enableNaykReminder,
                                onCheckedChange = { enableNaykReminder = it },
                                modifier = Modifier.testTag("onboard_nayk_reminder_switch")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "৫ ওয়াক্ত ওযীফা রিমাইন্ডার",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.bodyText
                            )
                            Switch(
                                checked = enablePrayerReminders,
                                onCheckedChange = { enablePrayerReminders = it },
                                modifier = Modifier.testTag("onboard_reminders_switch")
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "মুরব্বী মোড (বড় ও স্পষ্ট লেখা)",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.bodyText
                            )
                            Switch(
                                checked = elderFriendlyMode,
                                onCheckedChange = onToggleElderMode,
                                modifier = Modifier.testTag("onboard_elder_switch")
                            )
                        }
                    }
                }

                // Finish Button
                Button(
                    onClick = {
                        onFinishWithProfile(
                            displayName.trim(),
                            avatarPath,
                            genderMode,
                            enablePrayerReminders,
                            enableNaykReminder
                        )
                    },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primaryAccent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("onboarding_next_btn")
                ) {
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.BANGLA -> "بِسْمِ اللّٰهِ — শুরু করুন"
                            AppLanguage.URDU -> "بِسْمِ اللّٰهِ — شروع کریں"
                            AppLanguage.ENGLISH -> "بِسْمِ اللّٰهِ — Start"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
