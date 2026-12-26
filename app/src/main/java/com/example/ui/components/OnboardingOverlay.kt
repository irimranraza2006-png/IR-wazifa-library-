package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Face3
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLanguage
import com.example.data.model.UserGenderMode
import com.example.ui.CloudSyncUiState
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import com.example.util.AvatarStorageHelper
import com.example.util.GpsLocationDetector
import com.example.util.LocationHierarchy
import com.example.util.PrayerCity
import com.example.util.PrayerTimeCalculator
import com.example.util.UserAvatarCircle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    initialPhoneNumber: String = "",
    initialEmail: String = "",
    initialGenderMode: UserGenderMode = UserGenderMode.MALE,
    initialNaykAamalReminder: Boolean = true,
    initialTermsConsentAccepted: Boolean = false,
    cloudSyncState: CloudSyncUiState = CloudSyncUiState(),
    onSignInGoogleCloud: (Context) -> Unit = {},
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleElderMode: (Boolean) -> Unit,
    onSelectCity: (PrayerCity) -> Unit,
    onUpdateGpsLocation: (Double, Double, String) -> Unit = { _, _, _ -> },
    onGenderModePreview: (UserGenderMode) -> Unit = {},
    onFinish: (enableAutoReminders: Boolean) -> Unit,
    onFinishWithProfile: (
        displayName: String,
        avatarPath: String,
        phoneNumber: String,
        email: String,
        genderMode: UserGenderMode,
        enableAutoReminders: Boolean,
        enableNaykAamalReminder: Boolean,
        termsConsentAccepted: Boolean
    ) -> Unit = { _, _, _, _, _, enableAuto, _, _ -> onFinish(enableAuto) },
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var displayName by remember(initialDisplayName) { mutableStateOf(initialDisplayName) }
    var avatarPath by remember(initialAvatarPath) { mutableStateOf(initialAvatarPath) }
    var phoneNumber by remember(initialPhoneNumber) { mutableStateOf(initialPhoneNumber) }
    var userEmail by remember(initialEmail) { mutableStateOf(initialEmail) }
    var genderMode by remember(initialGenderMode) { mutableStateOf(initialGenderMode) }
    var enablePrayerReminders by remember { mutableStateOf(true) }
    var enableNaykReminder by remember(initialNaykAamalReminder) { mutableStateOf(initialNaykAamalReminder) }
    var termsAccepted by remember(initialTermsConsentAccepted) { mutableStateOf(initialTermsConsentAccepted) }
    var showTermsDialog by remember { mutableStateOf(false) }

    // 0 = Welcome & Features, 1 = Google Sign-In & Profile, 2 = Location, Reminders & Terms Consent
    var activeStep by remember { mutableIntStateOf(0) }
    var showManualLocationPicker by remember { mutableStateOf(false) }
    var gpsStatusMessage by remember { mutableStateOf("") }
    var gpsStatusError by remember { mutableStateOf(false) }
    var gpsDetecting by remember { mutableStateOf(false) }
    var hasUserCustomizedAvatar by remember { mutableStateOf(false) }
    var wasSignedInAtOpen by remember { mutableStateOf(cloudSyncState.user != null) }
    var hasConfirmedLocation by remember { mutableStateOf(customLat != null && customLng != null) }
    LaunchedEffect(customLat, customLng) {
        if (customLat != null && customLng != null) {
            hasConfirmedLocation = true
        }
    }

    // Auto-fill Google name, email & profile photo cleanly once signed in, and smoothly advance from Welcome -> Profile
    LaunchedEffect(
        cloudSyncState.user?.uid,
        cloudSyncState.user?.displayName,
        cloudSyncState.user?.email,
        cloudSyncState.user?.photoUrl
    ) {
        val googleUser = cloudSyncState.user ?: return@LaunchedEffect
        val googleName = googleUser.displayName.trim()
        if (googleName.isNotBlank() && displayName.isBlank()) {
            displayName = googleName
        }
        val googleEmail = googleUser.email.trim()
        if (googleEmail.isNotBlank() && userEmail.isBlank()) {
            userEmail = googleEmail
        }
        val googlePhoto = googleUser.photoUrl.trim()
        if (googlePhoto.isNotBlank() && !hasUserCustomizedAvatar && avatarPath.isBlank()) {
            val saved = withContext(Dispatchers.IO) {
                AvatarStorageHelper.saveAvatarFromUrl(context, googlePhoto)
            }
            if (!saved.isNullOrBlank()) {
                avatarPath = saved
            }
        }
        if (activeStep == 0 && !wasSignedInAtOpen) {
            wasSignedInAtOpen = true
            activeStep = 1
        }
    }

    // Keep local fields in sync if ViewModel finishes loading saved values slightly after composition
    LaunchedEffect(initialAvatarPath, initialPhoneNumber, initialDisplayName) {
        if (initialAvatarPath.isNotBlank() && avatarPath.isBlank()) {
            avatarPath = initialAvatarPath
        }
        if (initialPhoneNumber.isNotBlank() && phoneNumber.isBlank()) {
            phoneNumber = initialPhoneNumber
        }
        if (initialDisplayName.isNotBlank() && displayName.isBlank()) {
            displayName = initialDisplayName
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
                hasUserCustomizedAvatar = true
                pendingCropUri = null
            },
            onDismiss = { pendingCropUri = null }
        )
    }

    fun applyDetectedGps() {
        if (gpsDetecting) return
        gpsDetecting = true
        gpsStatusError = false
        gpsStatusMessage = when (currentLanguage) {
            AppLanguage.BANGLA -> "জিপিএস ও জেলা-থানা নির্ণয় করা হচ্ছে…"
            AppLanguage.URDU -> "جی پی ایس اور علاقہ تلاش کیا جا رہا ہے…"
            AppLanguage.ENGLISH -> "Detecting GPS district & thana…"
        }
        coroutineScope.launch {
            val detected = GpsLocationDetector.detect(context)
            gpsDetecting = false
            if (detected != null) {
                val nearest = detected.hierarchy
                val label = "${nearest.formattedAddress(currentLanguage)} (GPS)"
                onUpdateGpsLocation(detected.latitude, detected.longitude, label)
                gpsStatusError = false
                gpsStatusMessage = when (currentLanguage) {
                    AppLanguage.BANGLA -> "লোকেশন স্বয়ংক্রিয়ভাবে সেট হয়েছে: $label"
                    AppLanguage.URDU -> "لوکیشن خودکار طور پر سیٹ ہو گئی: $label"
                    AppLanguage.ENGLISH -> "Location auto-detected: $label"
                }
                showManualLocationPicker = false
            } else {
                gpsStatusError = true
                gpsStatusMessage = when (currentLanguage) {
                    AppLanguage.BANGLA -> "এই মুহূর্তে জিপিএস পাওয়া যায়নি। নিচ থেকে ম্যানুয়ালি এলাকা নির্বাচন করুন।"
                    AppLanguage.URDU -> "فی الحال جی پی ایس دستیاب نہیں۔ نیچے سے دستی طور پر اپنا علاقہ منتخب کریں۔"
                    AppLanguage.ENGLISH -> "GPS signal unavailable right now. Please select your area manually below."
                }
                showManualLocationPicker = true
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            applyDetectedGps()
        } else {
            gpsStatusError = true
            gpsStatusMessage = when (currentLanguage) {
                AppLanguage.BANGLA -> "লোকেশন অনুমতি দেওয়া হয়নি। নিচে থেকে ম্যানুয়ালি আপনার দেশ ও জেলা বেছে নিন।"
                AppLanguage.URDU -> "لوکیشن کی اجازت نہیں ملی۔ نیچے سے دستی طور پر اپنا شہر منتخب کریں۔"
                AppLanguage.ENGLISH -> "Permission denied. Please select your location manually below."
            }
            showManualLocationPicker = true
        }
    }

    fun requestAutoLocation() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            applyDetectedGps()
        } else {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    // If user arrives at Step 2 and permission is already granted (and no GPS set yet), auto-detect cleanly
    LaunchedEffect(activeStep) {
        if (activeStep == 2 && customLat == null && customLng == null) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                applyDetectedGps()
            }
        }
    }

    val selectedCity = remember(currentCityId) { PrayerTimeCalculator.cityById(currentCityId) }
    val activeLocationLabel = if (customLat != null && customLng != null && customLocationName.isNotBlank()) {
        customLocationName
    } else {
        selectedCity.displayName(currentLanguage)
    }

    val bgGradient = Brush.verticalGradient(
        colors = listOf(
            colors.bgTop.copy(alpha = 0.99f),
            colors.bgMid.copy(alpha = 0.99f),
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
        Box(
            modifier = Modifier
                .matchParentSize()
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                }
        )
        LiquidGlassCard(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth(),
            cornerRadius = 28.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.30f),
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top progress & skip bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) { idx ->
                            val isActive = idx == activeStep
                            val isDone = idx < activeStep
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (isActive) 28.dp else 10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isActive -> colors.primaryAccent
                                            isDone -> colors.doneAccent.copy(alpha = 0.7f)
                                            else -> colors.glassBorder
                                        }
                                    )
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                        border = BorderStroke(0.8.dp, colors.primaryAccent.copy(alpha = 0.25f))
                    ) {
                        val stepText = when (currentLanguage) {
                            AppLanguage.BANGLA -> "${com.example.i18n.formatDigits(activeStep + 1, currentLanguage)}/${com.example.i18n.formatDigits(3, currentLanguage)}"
                            AppLanguage.URDU -> "${com.example.i18n.formatDigits(activeStep + 1, currentLanguage)}/${com.example.i18n.formatDigits(3, currentLanguage)}"
                            AppLanguage.ENGLISH -> "${activeStep + 1}/3"
                        }
                        Text(
                            text = stepText,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                AnimatedContent(
                    targetState = activeStep,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "onboarding_step_transition"
                ) { step ->
                    when (step) {
                        0 -> WelcomeFeaturesStep(
                            currentLanguage = currentLanguage,
                            cloudSyncState = cloudSyncState,
                            onSelectLanguage = onSelectLanguage,
                            onSignInGoogle = { onSignInGoogleCloud(context) },
                            onNext = { activeStep = 1 }
                        )

                        1 -> AccountProfileStep(
                            currentLanguage = currentLanguage,
                            cloudSyncState = cloudSyncState,
                            displayName = displayName,
                            onDisplayNameChange = { displayName = it.take(40) },
                            avatarPath = avatarPath,
                            phoneNumber = phoneNumber,
                            onPhoneNumberChange = { phoneNumber = it.take(24) },
                            userEmail = userEmail,
                            onUserEmailChange = { userEmail = it.take(80) },
                            genderMode = genderMode,
                            onGenderModeChange = { next ->
                                genderMode = next
                                onGenderModePreview(next)
                            },
                            onSignInGoogle = { onSignInGoogleCloud(context) },
                            onPickPhoto = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onBack = { activeStep = 0 },
                            onNext = { activeStep = 2 }
                        )

                        else -> LocationAndPreferencesStep(
                            currentLanguage = currentLanguage,
                            currentCityId = currentCityId,
                            customLat = customLat,
                            customLng = customLng,
                            customLocationName = customLocationName,
                            activeLocationLabel = activeLocationLabel,
                            showManualPicker = showManualLocationPicker,
                            onToggleManualPicker = { showManualLocationPicker = !showManualLocationPicker },
                            gpsStatusMessage = gpsStatusMessage,
                            gpsStatusError = gpsStatusError,
                            onRequestAutoLocation = { requestAutoLocation() },
                            onUpdateGpsLocation = { lat, lng, label ->
                                hasConfirmedLocation = true
                                onUpdateGpsLocation(lat, lng, label)
                            },
                            hasConfirmedLocation = hasConfirmedLocation,
                            enablePrayerReminders = enablePrayerReminders,
                            onTogglePrayerReminders = { enablePrayerReminders = it },
                            enableNaykReminder = enableNaykReminder,
                            onToggleNaykReminder = { enableNaykReminder = it },
                            elderFriendlyMode = elderFriendlyMode,
                            onToggleElderMode = onToggleElderMode,
                            termsAccepted = termsAccepted,
                            onToggleTermsAccepted = { termsAccepted = it },
                            onOpenTermsDialog = { showTermsDialog = true },
                            onBack = { activeStep = 1 },
                            onFinish = {
                                if (!hasConfirmedLocation) {
                                    gpsStatusError = true
                                    gpsStatusMessage = when (currentLanguage) {
                                        AppLanguage.BANGLA -> "আগে GPS অথবা ম্যানুয়ালি আপনার লোকেশন নির্বাচন করুন।"
                                        AppLanguage.URDU -> "پہلے GPS یا دستی طور پر اپنی لوکیشن منتخب کریں۔"
                                        AppLanguage.ENGLISH -> "Please select your location via GPS or manually first."
                                    }
                                    return@LocationAndPreferencesStep
                                }
                                termsAccepted = true
                                onFinishWithProfile(
                                    displayName.trim(),
                                    avatarPath,
                                    phoneNumber.trim(),
                                    userEmail.trim(),
                                    genderMode,
                                    enablePrayerReminders,
                                    enableNaykReminder,
                                    true
                                )
                            }
                        )
                    }
                }
            }
        }

        if (showTermsDialog) {
            TermsAndInstructionsDialog(
                currentLanguage = currentLanguage,
                onAccept = {
                    termsAccepted = true
                    showTermsDialog = false
                },
                onDismiss = { showTermsDialog = false }
            )
        }
    }
}

@Composable
private fun WelcomeFeaturesStep(
    currentLanguage: AppLanguage,
    cloudSyncState: CloudSyncUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSignInGoogle: () -> Unit,
    onNext: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val cloudUser = cloudSyncState.user
    val infiniteTransition = rememberInfiniteTransition(label = "welcome_halo_anim")
    val starRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "welcome_star_rotation"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "welcome_glow_pulse"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Serene Islamic Geometric Halo + Glowing Brand Emblem
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp),
            contentAlignment = Alignment.Center
        ) {
            val accent = colors.primaryAccent
            val secondary = colors.secondaryAccent
            Canvas(modifier = Modifier.size(144.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = size.minDimension * 0.44f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = if (colors.isDark) 0.30f else 0.18f),
                            secondary.copy(alpha = if (colors.isDark) 0.10f else 0.05f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = baseRadius * 1.15f * glowPulse
                    ),
                    radius = baseRadius * 1.15f * glowPulse,
                    center = center
                )
                // Subtle rotating 8-pointed Rub-el-Hizb geometric star
                val side = baseRadius * 1.24f
                val topLeft = Offset(center.x - side / 2f, center.y - side / 2f)
                rotate(degrees = starRotation, pivot = center) {
                    drawRect(
                        color = accent.copy(alpha = if (colors.isDark) 0.32f else 0.24f),
                        topLeft = topLeft,
                        size = Size(side, side),
                        style = Stroke(width = 1.6f)
                    )
                    rotate(degrees = 45f, pivot = center) {
                        drawRect(
                            color = secondary.copy(alpha = if (colors.isDark) 0.32f else 0.24f),
                            topLeft = topLeft,
                            size = Size(side, side),
                            style = Stroke(width = 1.6f)
                        )
                    }
                }
                drawCircle(
                    color = accent.copy(alpha = if (colors.isDark) 0.22f else 0.16f),
                    radius = baseRadius * 1.02f,
                    center = center,
                    style = Stroke(width = 1.2f)
                )
            }
            BrandLogoSquircle(size = 82.dp)
        }

        // Elegant Salam Badge + Brand Title
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f))
            ) {
                Text(
                    text = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللّٰهِ",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.primaryAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
            Text(
                text = "IR Wazifa Library",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.titleText,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = when (currentLanguage) {
                    AppLanguage.BANGLA -> "দৈনিক আমল, কুরআন, হাদিস ও ইসলামিক লাইব্রেরির পরিপূর্ণ সঙ্গী"
                    AppLanguage.URDU -> "روزمرہ اعمال، قرآن، حدیث اور اسلامی لائبریری کا مکمل ساتھی"
                    AppLanguage.ENGLISH -> "Your calm daily companion for Amals, Quran, Hadith & Islamic Library"
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.mutedText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            // Subtle time-aware greeting line + trust badges
            val currentHour = remember { java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY) }
            val timeGreeting = when (currentHour) {
                in 4..11 -> when (currentLanguage) {
                    AppLanguage.BANGLA -> "শুভ সকাল • বরকতময় দিনের শুরু হোক যিকিরের সাথে"
                    AppLanguage.URDU -> "صبح بخیر • برکت بھرا دن ذکر سے شروع کریں"
                    AppLanguage.ENGLISH -> "Blessed morning • Begin your day with remembrance"
                }
                in 12..16 -> when (currentLanguage) {
                    AppLanguage.BANGLA -> "শান্ত দুপুর • ব্যস্ততার মাঝে একটু প্রশান্তির বিরতি"
                    AppLanguage.URDU -> "پُرسکون دوپہر • مصروفیت میں یادِ الٰہی کا لمحہ"
                    AppLanguage.ENGLISH -> "Peaceful afternoon • A calm pause for remembrance"
                }
                in 17..20 -> when (currentLanguage) {
                    AppLanguage.BANGLA -> "শুভ সন্ধ্যা • সন্ধ্যার আযকার ও মাগরিবের প্রস্তুতি"
                    AppLanguage.URDU -> "شام بخیر • شام کے اذکار اور سکون کا وقت"
                    AppLanguage.ENGLISH -> "Calm evening • Time for evening adhkar & reflection"
                }
                else -> when (currentLanguage) {
                    AppLanguage.BANGLA -> "শান্ত রজনী • ইস্তিগফার ও সূরা মুলকের সাথে ঘুম"
                    AppLanguage.URDU -> "پُرسکون رات • استغفار اور سورۃ الملک کے ساتھ"
                    AppLanguage.ENGLISH -> "Serene night • Wind down with Istighfar & Surah Mulk"
                }
            }
            Text(
                text = timeGreeting,
                style = MaterialTheme.typography.labelSmall,
                color = colors.primaryAccent.copy(alpha = 0.90f),
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Surface(
                shape = CircleShape,
                color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                border = BorderStroke(0.8.dp, colors.doneAccent.copy(alpha = 0.30f)),
                modifier = Modifier.testTag("onboarding_trust_badge")
            ) {
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.BANGLA -> "বিজ্ঞাপনমুক্ত • ১০০% অফলাইন পাঠ • হানাফী ও আহলে সুন্নাত"
                        AppLanguage.URDU -> "بغیر اشتہارات • ۱۰۰٪ آف لائن مطالعہ • حنفی اہلِ سنت"
                        AppLanguage.ENGLISH -> "Ad-free • Offline reading • Hanafi Ahl-e-Sunnat"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.doneAccent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        // Sleek Language Selector Pills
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
                    shape = CircleShape,
                    color = if (sel) colors.primaryAccent else colors.glassSurface,
                    border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("onboard_lang_${lang.code}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = lbl,
                            color = if (sel) Color.White else colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Compact 3-Column Feature Highlight Strip (Airy & Modern)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(
                    Icons.AutoMirrored.Filled.MenuBook,
                    when (currentLanguage) {
                        AppLanguage.BANGLA -> "কুরআন ও হাদিস"
                        AppLanguage.URDU -> "قرآن و حدیث"
                        AppLanguage.ENGLISH -> "Quran & Hadith"
                    },
                    colors.primaryAccent
                ),
                Triple(
                    Icons.Filled.Schedule,
                    when (currentLanguage) {
                        AppLanguage.BANGLA -> "৫ ওয়াক্ত ও আমল"
                        AppLanguage.URDU -> "اوقات و اعمال"
                        AppLanguage.ENGLISH -> "Salah & Amals"
                    },
                    colors.doneAccent
                ),
                Triple(
                    Icons.Filled.AutoAwesome,
                    when (currentLanguage) {
                        AppLanguage.BANGLA -> "২ডি গাইড ও এআই"
                        AppLanguage.URDU -> "۲ڈی گائیڈ و AI"
                        AppLanguage.ENGLISH -> "2D Guides & AI"
                    },
                    colors.secondaryAccent
                )
            ).forEach { (icon, title, tintColor) ->
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, tintColor.copy(alpha = 0.25f)),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(tintColor.copy(alpha = if (colors.isDark) 0.22f else 0.13f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tintColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Direct Login-First Action Area (NO dead Next button before Login!)
        if (cloudUser != null) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDone,
                        contentDescription = null,
                        tint = colors.doneAccent,
                        modifier = Modifier.size(20.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cloudUser.displayName.ifBlank { cloudUser.email },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cloudUser.email.isNotBlank()) {
                            Text(
                                text = cloudUser.email,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Button(
                onClick = onNext,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryAccent,
                    contentColor = colors.primaryAccent.contrastOnAccent()
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp)
                    .testTag("onboarding_next_step_btn")
            ) {
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.BANGLA -> "এগিয়ে যান"
                        AppLanguage.URDU -> "آگے بڑھیں"
                        AppLanguage.ENGLISH -> "Continue"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> "শুরু করতে প্রথমে Google দিয়ে লগইন করুন"
                                AppLanguage.URDU -> "شروع کرنے کے لیے پہلے Google سے لاگ ان کریں"
                                AppLanguage.ENGLISH -> "Sign in with Google to get started"
                            },
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText,
                            textAlign = TextAlign.Center
                        )
                    }
                    Button(
                        onClick = onSignInGoogle,
                        enabled = !cloudSyncState.isBusy,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = colors.primaryAccent.contrastOnAccent()
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("onboard_google_signin_btn")
                    ) {
                        if (cloudSyncState.isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = colors.primaryAccent.contrastOnAccent(),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (currentLanguage) {
                                    AppLanguage.BANGLA -> "Google দিয়ে লগইন করুন ও শুরু করুন"
                                    AppLanguage.URDU -> "Google سے لاگ ان کریں اور شروع کریں"
                                    AppLanguage.ENGLISH -> "Continue with Google"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.BANGLA -> "লগইন করলে নাম ও ছবি যুক্ত হবে এবং স্ট্রিক ও বুকমার্ক ক্লাউডে নিরাপদ থাকবে।"
                            AppLanguage.URDU -> "لاگ ان سے نام و تصویر خودکار شامل ہوگی اور اسٹریک و بک مارکس محفوظ رہیں گے۔"
                            AppLanguage.ENGLISH -> "Auto-fills your name & photo and keeps streaks & bookmarks backed up."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun FeatureOverviewRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.glassSurface,
        border = BorderStroke(0.9.dp, colors.glassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
        }
    }
}

@Composable
private fun AccountProfileStep(
    currentLanguage: AppLanguage,
    cloudSyncState: CloudSyncUiState,
    displayName: String,
    onDisplayNameChange: (String) -> Unit,
    avatarPath: String,
    phoneNumber: String,
    onPhoneNumberChange: (String) -> Unit,
    userEmail: String,
    onUserEmailChange: (String) -> Unit,
    genderMode: UserGenderMode,
    onGenderModeChange: (UserGenderMode) -> Unit,
    onSignInGoogle: () -> Unit,
    onPickPhoto: () -> Unit,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val cloudUser = cloudSyncState.user

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = when (currentLanguage) {
                    AppLanguage.BANGLA -> "আপনার অ্যাকাউন্ট ও প্রোফাইল"
                    AppLanguage.URDU -> "آپ کا اکاؤنٹ اور پروفائل"
                    AppLanguage.ENGLISH -> "Account & Profile"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = colors.titleText,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = when (currentLanguage) {
                    AppLanguage.BANGLA -> "আপনার আমল, বুকমার্ক ও র‍্যাংক নিরাপদে সংরক্ষণ ও অটো-সিঙ্ক করতে Google দিয়ে সাইন-ইন করা আবশ্যক। সাইন-ইন করলে নাম ও ছবি অটো যুক্ত হবে।"
                    AppLanguage.URDU -> "آپ کے اعمال، بُک مارکس اور رینک کو محفوظ اور خودکار سنک رکھنے کے لیے Google سے سائن ان لازمی ہے۔"
                    AppLanguage.ENGLISH -> "Google Sign-In is required to keep your amals, bookmarks, and rank safely backed up and auto-synced across devices."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
        }

        // 1. Clean Google Sign-In First Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(
                1.dp,
                if (cloudUser != null) colors.doneAccent.copy(alpha = 0.5f) else colors.primaryAccent.copy(alpha = 0.35f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (cloudUser != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UserAvatarCircle(
                        avatarPath = avatarPath,
                        displayName = displayName.ifBlank { cloudUser.displayName },
                        size = 56.dp,
                        borderColor = colors.doneAccent,
                        genderMode = genderMode
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudDone,
                                contentDescription = null,
                                tint = colors.doneAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (currentLanguage) {
                                    AppLanguage.BANGLA -> "Google যুক্ত হয়েছে"
                                    AppLanguage.URDU -> "Google منسلک ہو گیا"
                                    AppLanguage.ENGLISH -> "Google Connected"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.doneAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = cloudUser.displayName.ifBlank { cloudUser.email },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (cloudUser.email.isNotBlank()) {
                            Text(
                                text = cloudUser.email,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onPickPhoto,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboard_change_photo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoCamera,
                            contentDescription = "Change photo",
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> "বদলান"
                                AppLanguage.URDU -> "بدلیں"
                                AppLanguage.ENGLISH -> "Edit"
                            },
                            color = colors.primaryAccent,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onSignInGoogle,
                        enabled = !cloudSyncState.isBusy,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = colors.primaryAccent.contrastOnAccent()
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("onboard_google_signin_btn")
                    ) {
                        if (cloudSyncState.isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = colors.primaryAccent.contrastOnAccent(),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (currentLanguage) {
                                    AppLanguage.BANGLA -> "Google দিয়ে সাইন-ইন করুন"
                                    AppLanguage.URDU -> "Google سے سائن ان کریں"
                                    AppLanguage.ENGLISH -> "Continue with Google"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.BANGLA -> "আবশ্যক — এগিয়ে যেতে প্রথমে আপনার Google অ্যাকাউন্ট দিয়ে সাইন-ইন করুন"
                            AppLanguage.URDU -> "لازمی — آگے بڑھنے کے لیے پہلے اپنے Google اکاؤنٹ سے سائن ان کریں"
                            AppLanguage.ENGLISH -> "Required — sign in with Google to continue"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 2. Centered, Spacious Avatar Preview + Change Photo + Editable Name + Optional Phone
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (cloudUser == null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    UserAvatarCircle(
                        avatarPath = avatarPath,
                        displayName = displayName,
                        size = 64.dp,
                        genderMode = genderMode
                    )
                    TextButton(
                        onClick = onPickPhoto,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("onboard_pick_photo_btn")
                    ) {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> "ছবি দিন"
                                AppLanguage.URDU -> "تصویر لگائیں"
                                AppLanguage.ENGLISH -> "Photo"
                            },
                            color = colors.primaryAccent,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = onDisplayNameChange,
                    singleLine = true,
                    label = {
                        Text(
                            when (currentLanguage) {
                                AppLanguage.BANGLA -> if (cloudUser != null) "নাম (চাইলে পরিবর্তন করুন)" else "আপনার নাম"
                                AppLanguage.URDU -> "آپ کا نام"
                                AppLanguage.ENGLISH -> "Display Name"
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            if (cloudUser != null) Icons.Filled.Edit else Icons.Filled.Person,
                            contentDescription = null,
                            tint = colors.primaryAccent
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primaryAccent,
                        unfocusedBorderColor = colors.glassBorder,
                        focusedTextColor = colors.titleText,
                        unfocusedTextColor = colors.titleText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboard_name_input")
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = onPhoneNumberChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    label = {
                        Text(
                            when (currentLanguage) {
                                AppLanguage.BANGLA -> "মোবাইল / হোয়াটসঅ্যাপ (উপহার ও যোগাযোগের জন্য)"
                                AppLanguage.URDU -> "فون / واٹس ایپ (رابطے اور انعامات کے لیے)"
                                AppLanguage.ENGLISH -> "Phone / WhatsApp (Optional contact)"
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Phone, contentDescription = null, tint = colors.primaryAccent)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primaryAccent,
                        unfocusedBorderColor = colors.glassBorder,
                        focusedTextColor = colors.titleText,
                        unfocusedTextColor = colors.titleText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboard_phone_input")
                )

                OutlinedTextField(
                    value = userEmail,
                    onValueChange = onUserEmailChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    label = {
                        Text(
                            when (currentLanguage) {
                                AppLanguage.BANGLA -> "ইমেইল (মাসিক র‍্যাংক ও দোয়া ইমেইলের জন্য)"
                                AppLanguage.URDU -> "ای میل (ماہانہ رینک اور دعائیہ ای میل کے لیے)"
                                AppLanguage.ENGLISH -> "Email (For monthly rank & dua emails)"
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Email, contentDescription = null, tint = colors.primaryAccent)
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primaryAccent,
                        unfocusedBorderColor = colors.glassBorder,
                        focusedTextColor = colors.titleText,
                        unfocusedTextColor = colors.titleText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("onboard_email_input")
                )
            }
        }

        HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.6f))

        // 3. Gender Mode Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = when (currentLanguage) {
                    AppLanguage.BANGLA -> "নেক আমল ও থিম মোড বেছে নিন"
                    AppLanguage.URDU -> "اپنا موڈ منتخب کریں"
                    AppLanguage.ENGLISH -> "Select your experience mode"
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
                    Triple(
                        UserGenderMode.MALE,
                        when (currentLanguage) {
                            AppLanguage.BANGLA -> "পুরুষ"
                            AppLanguage.URDU -> "مرد"
                            AppLanguage.ENGLISH -> "Male"
                        },
                        when (currentLanguage) {
                            AppLanguage.BANGLA -> "৭২টি নেক আমল"
                            AppLanguage.URDU -> "۷۲ نیک اعمال"
                            AppLanguage.ENGLISH -> "72 Nayk Aamal"
                        }
                    ),
                    Triple(
                        UserGenderMode.FEMALE,
                        when (currentLanguage) {
                            AppLanguage.BANGLA -> "মহিলা"
                            AppLanguage.URDU -> "خاتون"
                            AppLanguage.ENGLISH -> "Female"
                        },
                        when (currentLanguage) {
                            AppLanguage.BANGLA -> "৬৩টি নেক আমল"
                            AppLanguage.URDU -> "۶۳ نیک اعمال"
                            AppLanguage.ENGLISH -> "63 Nayk Aamal"
                        }
                    )
                ).forEach { (mode, title, subtitle) ->
                    val selected = genderMode == mode
                    Surface(
                        onClick = { onGenderModeChange(mode) },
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
                                    color = if (selected) Color.White.copy(alpha = 0.88f) else colors.mutedText
                                )
                            }
                        }
                    }
                }
            }
            if (genderMode == UserGenderMode.FEMALE) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFBE185D).copy(alpha = if (colors.isDark) 0.22f else 0.10f),
                    border = BorderStroke(1.dp, Color(0xFFBE185D).copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color(0xFFBE185D), modifier = Modifier.size(16.dp))
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> "মহিলা মোডে নরম গোলাপি থিম ও বিশেষ মহিলা কিতাব সামনে থাকবে।"
                                AppLanguage.URDU -> "خاتون موڈ میں ہلکا گلابی تھیم اور خصوصی کتب سامنے ہوں گی۔"
                                AppLanguage.ENGLISH -> "Soft Rose theme & Sisters library will be prioritized."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (colors.isDark) Color(0xFFF9A8D4) else Color(0xFF9D174D),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        if (cloudUser == null) {
            Text(
                text = when (currentLanguage) {
                    AppLanguage.BANGLA -> "এগিয়ে যেতে প্রথমে উপরে 'Google দিয়ে সাইন-ইন করুন' বাটনে ট্যাপ করুন।"
                    AppLanguage.URDU -> "آگے بڑھنے کے لیے پہلے اوپر Google سے سائن ان کریں۔"
                    AppLanguage.ENGLISH -> "Please sign in with Google above to continue."
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.primaryAccent,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Navigation row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = CircleShape,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier
                    .heightIn(min = 50.dp)
                    .testTag("onboard_step1_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.titleText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Button(
                onClick = onNext,
                enabled = cloudUser != null,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryAccent,
                    contentColor = colors.primaryAccent.contrastOnAccent(),
                    disabledContainerColor = colors.glassSurface,
                    disabledContentColor = colors.mutedText
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 50.dp)
                    .testTag("onboard_step1_next_btn")
            ) {
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.BANGLA -> "পরবর্তী: লোকেশন"
                        AppLanguage.URDU -> "اگلا: لوکیشن"
                        AppLanguage.ENGLISH -> "Next: Location"
                    },
                    fontWeight = FontWeight.Bold
                )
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

@Composable
private fun LocationAndPreferencesStep(
    currentLanguage: AppLanguage,
    currentCityId: String,
    customLat: Double?,
    customLng: Double?,
    customLocationName: String,
    activeLocationLabel: String,
    showManualPicker: Boolean,
    onToggleManualPicker: () -> Unit,
    gpsStatusMessage: String,
    gpsStatusError: Boolean,
    onRequestAutoLocation: () -> Unit,
    onUpdateGpsLocation: (Double, Double, String) -> Unit,
    hasConfirmedLocation: Boolean = (customLat != null && customLng != null),
    enablePrayerReminders: Boolean,
    onTogglePrayerReminders: (Boolean) -> Unit,
    enableNaykReminder: Boolean,
    onToggleNaykReminder: (Boolean) -> Unit,
    elderFriendlyMode: Boolean,
    onToggleElderMode: (Boolean) -> Unit,
    termsAccepted: Boolean,
    onToggleTermsAccepted: (Boolean) -> Unit,
    onOpenTermsDialog: () -> Unit,
    onBack: () -> Unit,
    onFinish: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    var termsTapNudgeCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(termsAccepted) {
        if (termsAccepted) termsTapNudgeCount = 0
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = when (currentLanguage) {
                    AppLanguage.BANGLA -> "লোকেশন ও রিমাইন্ডার"
                    AppLanguage.URDU -> "لوکیشن اور ریمائنڈرز"
                    AppLanguage.ENGLISH -> "Location & Reminders"
                },
                style = MaterialTheme.typography.headlineSmall,
                color = colors.titleText,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = when (currentLanguage) {
                    AppLanguage.BANGLA -> "সঠিক নামাযের সময়সূচি ও কিবলার জন্য অনুমতি দিয়ে অটো লোকেশন নিন অথবা নিজে নির্বাচন করুন।"
                    AppLanguage.URDU -> "درست نماز اوقات کے لیے خودکار لوکیشن لیں یا دستی طور پر اپنا شہر منتخب کریں۔"
                    AppLanguage.ENGLISH -> "Allow location permission for automatic Hanafi prayer times, or pick manually."
                },
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedText
            )
        }

        // Active Location Summary Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(
                1.dp,
                if (customLat != null && customLng != null) colors.doneAccent.copy(alpha = 0.5f) else colors.glassBorder
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (customLat != null && customLng != null) Icons.Filled.CheckCircle else Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = if (customLat != null && customLng != null) colors.doneAccent else colors.primaryAccent
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> if (hasConfirmedLocation) "নির্বাচিত লোকেশন ✓" else "লোকেশন নির্বাচন করুন (আবশ্যক)"
                                AppLanguage.URDU -> if (hasConfirmedLocation) "منتخب کردہ لوکیشن ✓" else "لوکیشن منتخب کریں (لازمی)"
                                AppLanguage.ENGLISH -> if (hasConfirmedLocation) "Selected Location ✓" else "Select Location (Required)"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasConfirmedLocation) colors.doneAccent else Color(0xFFD97706),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (hasConfirmedLocation) {
                                activeLocationLabel
                            } else {
                                when (currentLanguage) {
                                    AppLanguage.BANGLA -> "এখনো লোকেশন বাছাই করা হয়নি"
                                    AppLanguage.URDU -> "ابھی تک لوکیشن منتخب نہیں کی گئی"
                                    AppLanguage.ENGLISH -> "No location selected yet"
                                }
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (hasConfirmedLocation) colors.titleText else colors.mutedText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Auto GPS Permission Button
                FilledTonalButton(
                    onClick = onRequestAutoLocation,
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = colors.doneAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                        contentColor = colors.doneAccent
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("onboard_auto_gps_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.BANGLA -> "অনুমতি দিয়ে অটো লোকেশন নিন"
                            AppLanguage.URDU -> "خودکار GPS لوکیشن حاصل کریں"
                            AppLanguage.ENGLISH -> "Auto-Detect Location (GPS)"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                if (gpsStatusMessage.isNotBlank()) {
                    Text(
                        text = gpsStatusMessage,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (gpsStatusError) MaterialTheme.colorScheme.error else colors.doneAccent,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Manual Selection Toggle
                Surface(
                    onClick = onToggleManualPicker,
                    shape = RoundedCornerShape(14.dp),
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
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> "ম্যানুয়ালি দেশ, বিভাগ ও জেলা নির্বাচন করুন"
                                AppLanguage.URDU -> "دستی طور پر اپنا شہر منتخب کریں"
                                AppLanguage.ENGLISH -> "Select location manually"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (showManualPicker) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = colors.mutedText
                        )
                    }
                }
            }
        }

        AnimatedVisibility(visible = showManualPicker) {
            CascadingLocationPicker(
                language = currentLanguage,
                currentCityId = currentCityId,
                customLat = customLat,
                customLng = customLng,
                customLocationName = customLocationName,
                startEmptyForWizard = false,
                onLocationSelected = { lat, lng, label, _ ->
                    onUpdateGpsLocation(lat, lng, label)
                }
            )
        }

        // Reminder toggles
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.glassSurface,
            border = BorderStroke(1.dp, colors.glassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = colors.doneAccent, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> "রাতের নেক আমল রিমাইন্ডার"
                                AppLanguage.URDU -> "رات کا نیک اعمال ریمائنڈر"
                                AppLanguage.ENGLISH -> "Nightly Nayk Aamal Reminder"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (currentLanguage) {
                                AppLanguage.BANGLA -> "এশার ১ ঘণ্টা পর অটো নোটিফিকেশন"
                                AppLanguage.URDU -> "عشاء کے ۱ گھنٹے بعد"
                                AppLanguage.ENGLISH -> "1 hour after Isha daily"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText
                        )
                    }
                    Switch(
                        checked = enableNaykReminder,
                        onCheckedChange = onToggleNaykReminder,
                        modifier = Modifier.testTag("onboard_nayk_reminder_switch")
                    )
                }

                HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.BANGLA -> "৫ ওয়াক্ত ওযীফা রিমাইন্ডার"
                            AppLanguage.URDU -> "۵ اوقات وظیفہ ریمائنڈر"
                            AppLanguage.ENGLISH -> "5 Waqt Wazifa Reminders"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.bodyText
                    )
                    Switch(
                        checked = enablePrayerReminders,
                        onCheckedChange = onTogglePrayerReminders,
                        modifier = Modifier.testTag("onboard_reminders_switch")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.BANGLA -> "মুরব্বী মোড (বড় ও স্পষ্ট লেখা)"
                            AppLanguage.URDU -> "بزرگ موڈ (بڑا خط)"
                            AppLanguage.ENGLISH -> "Elder-Friendly Large Text"
                        },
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

        // Consent Line with LEFT Checkbox + clickable highlighted "নির্দেশনা ও শর্তাবলী"
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = when {
                termsAccepted -> colors.doneAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f)
                termsTapNudgeCount > 0 -> Color(0xFFD97706).copy(alpha = if (colors.isDark) 0.16f else 0.10f)
                else -> colors.glassSurface
            },
            border = BorderStroke(
                if (termsTapNudgeCount > 0 && !termsAccepted) 1.5.dp else 1.dp,
                when {
                    termsAccepted -> colors.doneAccent.copy(alpha = 0.45f)
                    termsTapNudgeCount > 0 -> Color(0xFFD97706)
                    else -> colors.glassBorder
                }
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Checkbox(
                        checked = termsAccepted,
                        onCheckedChange = onToggleTermsAccepted,
                        colors = CheckboxDefaults.colors(
                            checkedColor = colors.primaryAccent,
                            uncheckedColor = if (termsTapNudgeCount > 0) Color(0xFFD97706) else colors.mutedText,
                            checkmarkColor = colors.primaryAccent.contrastOnAccent()
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("onboard_terms_checkbox")
                    )

                    val consentAnnotated = remember(currentLanguage, colors.primaryAccent) {
                        buildAnnotatedString {
                            when (currentLanguage) {
                                AppLanguage.BANGLA -> {
                                    append("আমাদের ")
                                    withLink(
                                        LinkAnnotation.Clickable(
                                            tag = "terms_link",
                                            styles = TextLinkStyles(
                                                style = SpanStyle(
                                                    color = colors.primaryAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    textDecoration = TextDecoration.Underline
                                                )
                                            ),
                                            linkInteractionListener = { onOpenTermsDialog() }
                                        )
                                    ) {
                                        append("নির্দেশনা ও শর্তাবলীর")
                                    }
                                    append(" সাথে আমি সম্মত")
                                }
                                AppLanguage.URDU -> {
                                    append("میں ہماری ")
                                    withLink(
                                        LinkAnnotation.Clickable(
                                            tag = "terms_link",
                                            styles = TextLinkStyles(
                                                style = SpanStyle(
                                                    color = colors.primaryAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    textDecoration = TextDecoration.Underline
                                                )
                                            ),
                                            linkInteractionListener = { onOpenTermsDialog() }
                                        )
                                    ) {
                                        append("ہدایات اور شرائط")
                                    }
                                    append(" سے متفق ہوں")
                                }
                                AppLanguage.ENGLISH -> {
                                    append("I agree to our ")
                                    withLink(
                                        LinkAnnotation.Clickable(
                                            tag = "terms_link",
                                            styles = TextLinkStyles(
                                                style = SpanStyle(
                                                    color = colors.primaryAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    textDecoration = TextDecoration.Underline
                                                )
                                            ),
                                            linkInteractionListener = { onOpenTermsDialog() }
                                        )
                                    ) {
                                        append("Instructions & Terms")
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = consentAnnotated,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("onboard_terms_link_text")
                    )
                }

                if (termsTapNudgeCount > 0 && !termsAccepted) {
                    Text(
                        text = when (currentLanguage) {
                            AppLanguage.BANGLA -> "অনুগ্রহ করে সম্মতি টিক দিন অথবা দ্বিতীয়বার 'শুরু করুন' চাপুন।"
                            AppLanguage.URDU -> "براہ کرم شرائط پر نشان لگائیں یا دوبارہ 'شروع کریں' دبائیں۔"
                            AppLanguage.ENGLISH -> "Please check consent above or tap Get Started once more."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD97706),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 12.dp, bottom = 4.dp)
                    )
                }
            }
        }

        // Back & Finish buttons (1st tap nudges & highlights consent; 2nd tap auto-checks consent & proceeds)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = onBack,
                shape = CircleShape,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .testTag("onboard_step2_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.titleText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Button(
                enabled = hasConfirmedLocation && termsAccepted,
                onClick = {
                    if (hasConfirmedLocation && termsAccepted) {
                        onFinish()
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryAccent,
                    contentColor = colors.primaryAccent.contrastOnAccent(),
                    disabledContainerColor = colors.primaryAccent.copy(alpha = 0.35f),
                    disabledContentColor = Color.White.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 52.dp)
                    .testTag("onboarding_next_btn")
            ) {
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.BANGLA -> "শুরু করুন"
                        AppLanguage.URDU -> "شروع کریں"
                        AppLanguage.ENGLISH -> "Get Started"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
        if (!hasConfirmedLocation) {
            Text(
                text = when (currentLanguage) {
                    AppLanguage.BANGLA -> "প্রবেশের আগে অনুগ্রহ করে অটো GPS অথবা ম্যানুয়াল থেকে আপনার লোকেশন নির্বাচন করুন।"
                    AppLanguage.URDU -> "آگے بڑھنے کے لیے پہلے GPS یا دستی طور پر اپنی لوکیشن منتخب کریں۔"
                    AppLanguage.ENGLISH -> "Please select your location (GPS or manual) before continuing."
                },
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFD97706),
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboard_location_required_hint")
            )
        }
    }
}

@Composable
private fun TermsAndInstructionsDialog(
    currentLanguage: AppLanguage,
    onAccept: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.glassSurfaceStrong,
        titleContentColor = colors.titleText,
        textContentColor = colors.bodyText,
        icon = {
            Icon(
                imageVector = Icons.Filled.Gavel,
                contentDescription = null,
                tint = colors.primaryAccent
            )
        },
        title = {
            Text(
                text = when (currentLanguage) {
                    AppLanguage.BANGLA -> "নির্দেশনা ও শর্তাবলী"
                    AppLanguage.URDU -> "ہدایات اور شرائط"
                    AppLanguage.ENGLISH -> "Instructions & Terms"
                },
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val points = when (currentLanguage) {
                    AppLanguage.BANGLA -> listOf(
                        "১. তথ্য সংগ্রহের উদ্দেশ্য" to "আপনার নাম, মোবাইল নম্বর (ঐচ্ছিক), ইমেইল (ঐচ্ছিক) এবং জেলা ও থানার তথ্য শুধুমাত্র কমিউনিটি কানেকশন, দৈনিক কুইজ ও নেক আমলের অগ্রগতি ট্র্যাকিং, মাসিক পুরস্কার/গিফট পাঠানো এবং অ্যাপের মানোন্নয়নে ব্যবহৃত হবে।",
                        "২. তথ্যের নিরাপত্তা ও গোপনীয়তা" to "আপনার ব্যক্তিগত ফোন নম্বর বা ইমেইল কোনো তৃতীয় পক্ষের কাছে বিক্রি বা শেয়ার করা হয় না। লিডারবোর্ডে শুধুমাত্র আপনার নাম এবং জেলা ও থানার নাম প্রদর্শিত হয়।",
                        "৩. সঠিক লোকেশন ও নামাযের সময়" to "জিপিএস অনুমতি দিলে আপনার জেলা ও থানার ওপর ভিত্তি করে হানাফি নামায ও সাহরি-ইফতারের সময়সূচি নির্ভুলভাবে গণনা করা হয়। চাইলে ম্যানুয়ালিও পরিবর্তন করতে পারবেন।",
                        "৪. কিতাব ও আক্বীদা নির্দেশনা" to "এই অ্যাপে সংযুক্ত সকল হাদিস, কিতাব ও মাসআলা আহলে সুন্নাত ওয়াল জামাত (হানাফি ফিকহ) অনুসারে যাচাইকৃত উৎস থেকে সংকলিত। জটিল ব্যক্তিগত মাসআলায় নিকটস্থ হক্কানী আলেমের পরামর্শ নিন।"
                    )
                    AppLanguage.URDU -> listOf(
                        "۱۔ معلومات جمع کرنے کا مقصد" to "آپ کا نام، موبائل نمبر (اختیاری)، ای میل اور ضلع/تھانہ کی معلومات صرف کمیونٹی رابطے، ماہانہ کوئز و اعمال ٹریکنگ اور انعامات پہنچانے کے لیے استعمال ہوتی ہیں۔",
                        "۲۔ رازداری اور تحفظ" to "آپ کا فون نمبر یا ای میل کسی تیسرے فریق کو نہیں دیا جاتا۔ لیڈر بورڈ میں صرف نام اور ضلع/تھانہ نظر آتا ہے۔",
                        "۳۔ اوقاتِ نماز کی درستگی" to "جی پی ایس کی مدد سے آپ کے ضلع اور علاقے کے مطابق حنفی اوقاتِ نماز خودکار طور پر طے کیے جاتے ہیں۔",
                        "۴۔ عقیدہ و فقہ کی رہنمائی" to "اس ایپ کا تمام مواد اہلِ سنت والجماعت (فقہِ حنفی) کی مستند کتب سے لیا گیا ہے۔"
                    )
                    AppLanguage.ENGLISH -> listOf(
                        "1. Why Profile & Location Are Collected" to "Your name, optional phone, optional email, and district/thana are used solely for community connection, quiz & amal tracking, monthly gift outreach, and app analytics.",
                        "2. Privacy Guarantee" to "Your phone number and email are never sold or shown publicly. Community leaderboards display only your name and district/thana.",
                        "3. Accurate Hanafi Prayer Times" to "Location is used to calculate accurate district & thana-level prayer, Sehri, and Iftar times.",
                        "4. Authentic Ahl-e-Sunnat Sources" to "All books and hadiths follow verified Ahl-e-Sunnat wal Jamaat (Hanafi) scholarship."
                    )
                }
                points.forEach { (heading, body) ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = heading,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.bodyText
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primaryAccent,
                    contentColor = colors.primaryAccent.contrastOnAccent()
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("terms_dialog_accept_btn")
            ) {
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.BANGLA -> "সম্মত আছি"
                        AppLanguage.URDU -> "متفق ہوں"
                        AppLanguage.ENGLISH -> "I Agree"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = when (currentLanguage) {
                        AppLanguage.BANGLA -> "বন্ধ করুন"
                        AppLanguage.URDU -> "بند کریں"
                        AppLanguage.ENGLISH -> "Close"
                    },
                    color = colors.mutedText
                )
            }
        }
    )
}

