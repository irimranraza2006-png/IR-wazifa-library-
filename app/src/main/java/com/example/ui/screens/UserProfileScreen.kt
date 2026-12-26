package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Face3
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AmalStreakCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.SistersPrivateLog
import com.example.data.model.UserGenderMode
import com.example.data.repository.LeaderboardRow
import com.example.i18n.formatDigits
import com.example.ui.CloudSyncUiState
import com.example.ui.LeaderboardUiState
import com.example.ui.components.ImageCropRotateDialog
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import com.example.util.HijriDateHelper
import com.example.util.LocationHierarchy
import com.example.util.PrayerTimeCalculator
import com.example.util.UserAvatarCircle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun UserProfileScreen(
    settings: AppSettings,
    cloudSyncState: CloudSyncUiState,
    leaderboardState: LeaderboardUiState = LeaderboardUiState(),
    todayAmalDone: Int = 0,
    todayAmalTotal: Int = 0,
    onRefreshLeaderboard: () -> Unit = {},
    onSaveProfile: (
        displayName: String,
        avatarPath: String,
        genderMode: UserGenderMode,
        phoneNumber: String,
        email: String,
        birthDate: String,
        city: String,
        profession: String,
        bio: String
    ) -> Unit,
    onUpdateSistersPrivateLog: ((SistersPrivateLog) -> SistersPrivateLog) -> Unit,
    onOpenLocationSettings: () -> Unit,
    onOpenNaykAamal: () -> Unit,
    onOpenWomenLibrary: () -> Unit,
    onOpenNamazAhkam: () -> Unit,
    onOpenWomenQuiz: () -> Unit = {},
    onSignInGoogleCloud: (android.content.Context) -> Unit,
    onSignOutGoogleCloud: () -> Unit,
    onSyncNowToCloud: () -> Unit = {},
    onEnableSheetSync: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current
    val lang = settings.language

    var nameInput by remember(settings.userDisplayName) { mutableStateOf(settings.userDisplayName) }
    var avatarPath by remember(settings.userAvatarPath) { mutableStateOf(settings.userAvatarPath) }
    var genderMode by remember(settings.userGenderMode) { mutableStateOf(settings.userGenderMode) }
    var phoneInput by remember(settings.userPhoneNumber) { mutableStateOf(settings.userPhoneNumber) }
    var emailInput by remember(settings.userEmail, cloudSyncState.user?.email) {
        mutableStateOf(settings.userEmail.ifBlank { cloudSyncState.user?.email.orEmpty() })
    }
    var birthDateInput by remember(settings.userBirthDate) { mutableStateOf(settings.userBirthDate) }
    var cityInput by remember(settings.userCity) { mutableStateOf(settings.userCity) }
    var professionInput by remember(settings.userProfession) { mutableStateOf(settings.userProfession) }
    var bioInput by remember(settings.userBio) { mutableStateOf(settings.userBio) }
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var sistersHowItWorksExpanded by remember { mutableStateOf(false) }
    var showLeaderboardDialog by remember { mutableStateOf(false) }
    var showGenderSwitchDialog by remember { mutableStateOf(false) }
    var showAchievementShareCard by remember { mutableStateOf(false) }
    var showAdminQuizManager by remember { mutableStateOf(false) }
    var showAdminNoticeManager by remember { mutableStateOf(false) }
    var showAdminFeedbackInbox by remember { mutableStateOf(false) }
    val isDeveloperAdmin = remember(cloudSyncState.user?.email) {
        cloudSyncState.user?.email?.equals(
            com.example.data.model.IslamicContentBank.DEVELOPER_EMAIL,
            ignoreCase = true
        ) == true
    }

    val hijriInfo = remember(settings) { HijriDateHelper.fromSettings(settings) }
    val resolvedLoc = remember(settings.prayerCityId, settings.gpsLatitude, settings.gpsLongitude, settings.gpsLocationLabel) {
        LocationHierarchy.resolveInitial(
            cityId = settings.prayerCityId,
            gpsLat = settings.gpsLatitude,
            gpsLng = settings.gpsLongitude,
            savedLabel = settings.gpsLocationLabel
        )
    }
    val districtThanaLabel = remember(resolvedLoc, lang) {
        "${resolvedLoc.district.label(lang)} • ${resolvedLoc.thana.label(lang)}"
    }
    val cityLabel = remember(settings.prayerCityId, settings.gpsLocationLabel, districtThanaLabel, lang) {
        if (settings.gpsLatitude != null && settings.gpsLongitude != null && settings.gpsLocationLabel.isNotBlank()) {
            settings.gpsLocationLabel
        } else {
            districtThanaLabel
        }
    }
    val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val streakSummary = remember(settings.dailyAmalHistory, settings.sistersPrivateLog.pausedDates, todayKey) {
        AmalStreakCalculator.compute(
            history = settings.dailyAmalHistory,
            todayKey = todayKey,
            excusedDates = settings.sistersPrivateLog.pausedDates
        )
    }
    val quizAccuracyPercent = remember(settings.quizTotalAnswered, settings.quizTotalCorrect) {
        if (settings.quizTotalAnswered > 0) {
            ((settings.quizTotalCorrect * 100f) / settings.quizTotalAnswered).roundToInt().coerceIn(0, 100)
        } else {
            0
        }
    }
    val sistersLog = settings.sistersPrivateLog

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) pendingCropUri = uri
    }

    pendingCropUri?.let { cropUri ->
        ImageCropRotateDialog(
            imageUri = cropUri,
            language = lang,
            onCroppedSaved = { saved ->
                avatarPath = saved
                onSaveProfile(
                    nameInput.trim(),
                    saved,
                    genderMode,
                    phoneInput.trim(),
                    emailInput.trim(),
                    birthDateInput.trim(),
                    cityInput.trim(),
                    professionInput.trim(),
                    bioInput.trim()
                )
                pendingCropUri = null
            },
            onDismiss = { pendingCropUri = null }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("user_profile_screen"),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("profile_back_btn")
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
                            AppLanguage.BANGLA -> "আমার প্রোফাইল"
                            AppLanguage.URDU -> "میرا پروفائل"
                            AppLanguage.ENGLISH -> "My Profile"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.titleText,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = hijriInfo.formatted(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.primaryAccent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Surface(
                    onClick = { showEditProfileDialog = true },
                    shape = CircleShape,
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f),
                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("profile_top_edit_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Edit,
                            contentDescription = null,
                            tint = colors.primaryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "এডিট"
                                AppLanguage.URDU -> "ترمیم"
                                AppLanguage.ENGLISH -> "Edit"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (isDeveloperAdmin) {
                    item(key = "profile_admin_command_center") {
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_admin_command_center"),
                            cornerRadius = 22.dp,
                            strongSurface = true,
                            borderColor = colors.primaryAccent.copy(alpha = 0.50f),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "ایڈمن کمانڈ سینٹر"
                                                AppLanguage.ENGLISH -> "Admin Command Center"
                                                AppLanguage.BANGLA -> "অ্যাডমিন কমান্ড সেন্টার"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = com.example.data.model.IslamicContentBank.DEVELOPER_EMAIL,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.secondaryAccent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { showAdminQuizManager = true },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("profile_admin_quiz_btn")
                                    ) {
                                        Icon(Icons.Filled.Quiz, contentDescription = null, tint = colors.primaryAccent.contrastOnAccent(), modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            when (lang) {
                                                AppLanguage.URDU -> "کوئز مینیجر"
                                                AppLanguage.ENGLISH -> "Quiz Manager"
                                                AppLanguage.BANGLA -> "কুইজ ম্যানেজার"
                                            },
                                            color = colors.primaryAccent.contrastOnAccent(),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { showAdminNoticeManager = true },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("profile_admin_notice_btn")
                                    ) {
                                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            when (lang) {
                                                AppLanguage.URDU -> "لائیو نوٹس"
                                                AppLanguage.ENGLISH -> "Live Notice"
                                                AppLanguage.BANGLA -> "লাইভ নোটিশ"
                                            },
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { showAdminFeedbackInbox = true },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("profile_admin_inbox_btn")
                                    ) {
                                        Icon(Icons.Filled.Feedback, contentDescription = null, tint = colors.secondaryAccent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            when (lang) {
                                                AppLanguage.URDU -> "رپورٹس انباکس"
                                                AppLanguage.ENGLISH -> "Reports Inbox"
                                                AppLanguage.BANGLA -> "ভুল ও মতামত ইনবক্স"
                                            },
                                            color = colors.secondaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Clean Spiritual Identity Card (Replaces permanently open text fields)
                item(key = "profile_hero") {
                    val isFemaleMode = genderMode == UserGenderMode.FEMALE
                    val modeBadgeColor = if (isFemaleMode) Color(0xFF984B62) else colors.primaryAccent
                    val resolvedDisplayName = nameInput.trim().ifBlank {
                        when (lang) {
                            AppLanguage.BANGLA -> "অতিথি পাঠক"
                            AppLanguage.URDU -> "مہمان قاری"
                            AppLanguage.ENGLISH -> "Guest Reader"
                        }
                    }
                    val syncTimeLabel = remember(settings.lastCloudSyncAtMs, lang) {
                        if (settings.lastCloudSyncAtMs > 0L) {
                            val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.US)
                            val formatted = fmt.format(Date(settings.lastCloudSyncAtMs))
                            when (lang) {
                                AppLanguage.BANGLA -> "শেষ ব্যাকআপ: $formatted"
                                AppLanguage.URDU -> "آخری بیک اپ: $formatted"
                                AppLanguage.ENGLISH -> "Last backup: $formatted"
                            }
                        } else {
                            when (lang) {
                                AppLanguage.BANGLA -> "এখনো ক্লাউড ব্যাকআপ হয়নি"
                                AppLanguage.URDU -> "ابھی کلاؤڈ بیک اپ نہیں ہوا"
                                AppLanguage.ENGLISH -> "Not yet backed up to cloud"
                            }
                        }
                    }
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_identity_card"),
                        cornerRadius = 24.dp,
                        strongSurface = true,
                        borderColor = colors.primaryAccent.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    Box(
                                        modifier = Modifier
                                            .size(92.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        colors.primaryAccent.copy(alpha = 0.32f),
                                                        colors.secondaryAccent.copy(alpha = 0.18f)
                                                    )
                                                )
                                            )
                                            .padding(4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        UserAvatarCircle(
                                            avatarPath = avatarPath,
                                            displayName = nameInput,
                                            size = 84.dp,
                                            genderMode = genderMode
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            photoPickerLauncher.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        },
                                        shape = CircleShape,
                                        color = colors.primaryAccent,
                                        shadowElevation = 4.dp,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .padding(7.dp)
                                            .testTag("profile_pick_photo_btn")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Filled.PhotoCamera,
                                                contentDescription = "Change profile photo",
                                                tint = colors.primaryAccent.contrastOnAccent(),
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = resolvedDisplayName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = modeBadgeColor.copy(alpha = if (colors.isDark) 0.22f else 0.12f),
                                            border = BorderStroke(1.dp, modeBadgeColor.copy(alpha = 0.38f))
                                        ) {
                                            Text(
                                                text = when {
                                                    isFemaleMode && lang == AppLanguage.URDU -> "خواتین موڈ"
                                                    isFemaleMode && lang == AppLanguage.ENGLISH -> "Female Mode"
                                                    isFemaleMode -> "মহিলা মোড"
                                                    lang == AppLanguage.URDU -> "مرد موڈ"
                                                    lang == AppLanguage.ENGLISH -> "Male Mode"
                                                    else -> "পুরুষ মোড"
                                                },
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (isFemaleMode && colors.isDark) Color(0xFFDDA0B2) else modeBadgeColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = districtThanaLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                    }
                                    val contactLine = listOf(phoneInput.trim(), emailInput.trim())
                                        .filter { it.isNotBlank() }
                                        .joinToString(" • ")
                                    Text(
                                        text = contactLine.ifBlank {
                                            when (lang) {
                                                AppLanguage.BANGLA -> "নাম, জন্ম তারিখ, ঠিকানা ও বায়ো যুক্ত করতে এডিট চাপুন"
                                                AppLanguage.URDU -> "نام، تاریخ پیدائش، پتہ اور تعارف شامل کرنے کے لیے ترمیم دبائیں"
                                                AppLanguage.ENGLISH -> "Tap Edit to add name, birth date, city & bio"
                                            }
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (contactLine.isNotBlank()) colors.bodyText else colors.mutedText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            val hasExtraInfo = bioInput.isNotBlank() || birthDateInput.isNotBlank() || cityInput.isNotBlank() || professionInput.isNotBlank()
                            if (hasExtraInfo) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.glassSurface.copy(alpha = 0.65f))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (bioInput.isNotBlank()) {
                                        Text(
                                            text = bioInput.trim(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.bodyText,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    val metaItems = buildList {
                                        if (professionInput.isNotBlank()) add(Icons.Filled.Work to professionInput.trim())
                                        if (cityInput.isNotBlank()) add(Icons.Filled.Home to cityInput.trim())
                                        if (birthDateInput.isNotBlank()) add(Icons.Filled.Cake to birthDateInput.trim())
                                    }
                                    if (metaItems.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            metaItems.forEach { (iconVec, label) ->
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = iconVec,
                                                        contentDescription = null,
                                                        tint = colors.primaryAccent,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.mutedText,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = {
                                        if (cloudSyncState.user != null) {
                                            onSyncNowToCloud()
                                        } else {
                                            onSignInGoogleCloud(context)
                                        }
                                    },
                                    enabled = !cloudSyncState.isBusy,
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (cloudSyncState.user != null) colors.doneAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f) else colors.glassSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (cloudSyncState.user != null) colors.doneAccent.copy(alpha = 0.40f) else colors.glassBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("profile_cloud_sync_now_btn")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (cloudSyncState.isBusy) {
                                            CircularProgressIndicator(
                                                color = colors.primaryAccent,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        } else {
                                            Icon(
                                                imageVector = if (cloudSyncState.user != null) Icons.Filled.CloudSync else Icons.Filled.CloudOff,
                                                contentDescription = null,
                                                tint = if (cloudSyncState.user != null) colors.doneAccent else colors.mutedText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (cloudSyncState.user != null) {
                                                    when (lang) {
                                                        AppLanguage.BANGLA -> "ব্যাকআপ সুরক্ষিত • এখন সিঙ্ক করুন"
                                                        AppLanguage.URDU -> "بیک اپ محفوظ • ابھی سنک کریں"
                                                        AppLanguage.ENGLISH -> "Backup Active • Sync Now"
                                                    }
                                                } else {
                                                    when (lang) {
                                                        AppLanguage.BANGLA -> "গুগল সিঙ্ক চালু করুন"
                                                        AppLanguage.URDU -> "گوگل سنک آن کریں"
                                                        AppLanguage.ENGLISH -> "Enable Cloud Backup"
                                                    }
                                                },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (cloudSyncState.user != null) colors.doneAccent else colors.titleText,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = syncTimeLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mutedText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                OutlinedButton(
                                    onClick = { showEditProfileDialog = true },
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("profile_edit_info_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = null,
                                        tint = colors.primaryAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "এডিট করুন"
                                            AppLanguage.URDU -> "ترمیم کریں"
                                            AppLanguage.ENGLISH -> "Edit Info"
                                        },
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Sisters Private Corner promoted near top for Female users!
                if (genderMode == UserGenderMode.FEMALE) {
                    item(key = "profile_sisters_private_card") {
                        val roseAccent = if (colors.isDark) Color(0xFFDDA0B2) else Color(0xFF984B62)
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_sisters_private_card"),
                            cornerRadius = 22.dp,
                            strongSurface = true,
                            borderColor = roseAccent.copy(alpha = 0.48f),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(roseAccent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Favorite,
                                            contentDescription = null,
                                            tint = roseAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "ذاتی خاموش وقفہ اور یاد دہانی"
                                                AppLanguage.ENGLISH -> "Personal Quiet Pause & Notes"
                                                AppLanguage.BANGLA -> "ব্যক্তিগত নীরব বিরতি ও স্মরণ"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "وقفہ موڈ آن ہونے پر الارم خاموش اور تسلسل محفوظ رہے گا"
                                                AppLanguage.ENGLISH -> "When quiet pause is on, reminders mute and your streak stays safe"
                                                AppLanguage.BANGLA -> "বিরতি চালু থাকলে রিমাইন্ডার নীরব ও আপনার ধারাবাহিকতা সুরক্ষিত থাকবে"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { sistersHowItWorksExpanded = !sistersHowItWorksExpanded },
                                    shape = RoundedCornerShape(14.dp),
                                    color = roseAccent.copy(alpha = if (colors.isDark) 0.14f else 0.08f),
                                    border = BorderStroke(1.dp, roseAccent.copy(alpha = 0.30f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("sisters_how_it_works_toggle")
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Info,
                                                contentDescription = null,
                                                tint = roseAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "یہ کیسے کام کرتا ہے؟"
                                                    AppLanguage.ENGLISH -> "How does this feature work?"
                                                    AppLanguage.BANGLA -> "এটি কীভাবে কাজ করে?"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = roseAccent,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = if (sistersHowItWorksExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                                contentDescription = null,
                                                tint = roseAccent
                                            )
                                        }
                                        AnimatedVisibility(
                                            visible = sistersHowItWorksExpanded,
                                            enter = expandVertically() + fadeIn(),
                                            exit = shrinkVertically() + fadeOut()
                                        ) {
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "• خاموش وقفہ آن کرنے پر نماز کے الارم نرمی سے خاموش رہتے ہیں اور آپ کا روزانہ کا اسٹریک محفوظ رہتا ہے۔\n• قرآنِ پاک کی آیات ادب کے ساتھ چھپی رہتی ہیں، جبکہ دعا، درود، استغفار اور فقہی مسائل کھلے رہتے ہیں۔\n• وقفہ ختم کرنے پر غسل کی یاد دہانی خودکار آن ہو جاتی ہے اور رمضان کے قضا روزے نجی طور پر محفوظ رہتے ہیں۔"
                                                    AppLanguage.ENGLISH -> "• Turning on Quiet Pause mutes prayer alarms and safely protects your daily streak.\n• Quranic verses stay respectfully tucked while duas, Durood, dhikr, and fiqh guides remain accessible.\n• Ending pause automatically activates a gentle Ghusl reminder, and optional Ramadan Qaza fasts stay strictly private on your account."
                                                    AppLanguage.BANGLA -> "• নীরব বিরতি চালু করলে নামাযের অ্যালার্ম নীরব থাকে এবং আপনার দৈনিক আমল স্ট্রিক অটুট থাকে।\n• তিলাওয়াতের কুরআনের আয়াত সম্মানজনকভাবে আড়াল থাকে; দোয়া, দরূদ, ইস্তিগফার ও মাসআলা পড়া যায়।\n• বিরতি বন্ধ করলে ফরয গোসলের স্মরণ নিজেই চালু হয় এবং রমযানের কাযা রোযার হিসাব গোপনে সংরক্ষিত থাকে।"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.bodyText,
                                                modifier = Modifier.padding(top = 8.dp)
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "خاموش وقفہ موڈ"
                                                AppLanguage.ENGLISH -> "Quiet Pause Mode"
                                                AppLanguage.BANGLA -> "নীরব বিরতি মোড"
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (sistersLog.pauseActive) {
                                                when (lang) {
                                                    AppLanguage.URDU -> "شروع کی تاریخ: ${sistersLog.pauseStartDate.ifBlank { todayKey }}"
                                                    AppLanguage.ENGLISH -> "Started: ${sistersLog.pauseStartDate.ifBlank { todayKey }}"
                                                    AppLanguage.BANGLA -> "শুরুর তারিখ: ${sistersLog.pauseStartDate.ifBlank { todayKey }}"
                                                }
                                            } else {
                                                when (lang) {
                                                    AppLanguage.URDU -> "بند ہے (آخری وقفہ: ${sistersLog.lastEndDate.ifBlank { "—" }})"
                                                    AppLanguage.ENGLISH -> "Off (last pause: ${sistersLog.lastEndDate.ifBlank { "—" }})"
                                                    AppLanguage.BANGLA -> "বন্ধ আছে (শেষ বিরতি: ${sistersLog.lastEndDate.ifBlank { "—" }})"
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
                                    }
                                    Switch(
                                        checked = sistersLog.pauseActive,
                                        onCheckedChange = { enable ->
                                            onUpdateSistersPrivateLog { cur ->
                                                if (enable) {
                                                    cur.copy(
                                                        pauseActive = true,
                                                        pauseStartDate = todayKey,
                                                        pausedDates = cur.pausedDates + todayKey
                                                    )
                                                } else {
                                                    cur.copy(
                                                        pauseActive = false,
                                                        lastEndDate = todayKey,
                                                        ghuslReminderPending = true
                                                    )
                                                }
                                            }
                                            onShowMessage(
                                                if (enable) when (lang) {
                                                    AppLanguage.URDU -> "خاموش وقفہ موڈ آن ہو گیا"
                                                    AppLanguage.ENGLISH -> "Quiet pause mode enabled"
                                                    AppLanguage.BANGLA -> "নীরব বিরতি মোড চালু হয়েছে"
                                                } else when (lang) {
                                                    AppLanguage.URDU -> "وقفہ ختم — فرض غسل کا ریمائنڈر آن ہو گیا"
                                                    AppLanguage.ENGLISH -> "Pause ended — obligatory ghusl reminder enabled"
                                                    AppLanguage.BANGLA -> "বিরতি শেষ — ফরয গোসলের রিমাইন্ডার চালু হয়েছে"
                                                }
                                            )
                                        },
                                        modifier = Modifier.testTag("profile_sisters_pause_switch")
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "فرض غسل باقی ہے"
                                            AppLanguage.ENGLISH -> "Fard Ghusl Pending"
                                            AppLanguage.BANGLA -> "ফরয গোসল বাকি আছে"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.titleText
                                    )
                                    Switch(
                                        checked = sistersLog.ghuslReminderPending,
                                        onCheckedChange = { pending ->
                                            onUpdateSistersPrivateLog { it.copy(ghuslReminderPending = pending) }
                                        },
                                        modifier = Modifier.testTag("profile_sisters_ghusl_switch")
                                    )
                                }

                                HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.5f))

                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "رمضان کے قضا روزے (باقی: ${formatDigits(sistersLog.ramadanQazaRemaining, lang)})"
                                        AppLanguage.ENGLISH -> "Ramadan Qaza Fasts (left: ${sistersLog.ramadanQazaRemaining})"
                                        AppLanguage.BANGLA -> "রমযানের কাযা রোযা (বাকি: ${formatDigits(sistersLog.ramadanQazaRemaining, lang)}টি)"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = roseAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "کل قضا"
                                            AppLanguage.ENGLISH -> "Total Qaza"
                                            AppLanguage.BANGLA -> "মোট কাযা"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.bodyText
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                onUpdateSistersPrivateLog { cur ->
                                                    val nextTotal = (cur.ramadanQazaFastsTotal - 1).coerceAtLeast(0)
                                                    cur.copy(
                                                        ramadanQazaFastsTotal = nextTotal,
                                                        ramadanQazaFastsCompleted = cur.ramadanQazaFastsCompleted.coerceAtMost(nextTotal)
                                                    )
                                                }
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease total") }
                                        Text(
                                            formatDigits(sistersLog.ramadanQazaFastsTotal, lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.titleText
                                        )
                                        IconButton(
                                            onClick = {
                                                onUpdateSistersPrivateLog { cur ->
                                                    cur.copy(ramadanQazaFastsTotal = cur.ramadanQazaFastsTotal + 1)
                                                }
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) { Icon(Icons.Filled.Add, contentDescription = "Increase total") }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "ادا ہو چکے"
                                            AppLanguage.ENGLISH -> "Completed"
                                            AppLanguage.BANGLA -> "আদায় হয়েছে"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.bodyText
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                onUpdateSistersPrivateLog { cur ->
                                                    cur.copy(ramadanQazaFastsCompleted = (cur.ramadanQazaFastsCompleted - 1).coerceAtLeast(0))
                                                }
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) { Icon(Icons.Filled.Remove, contentDescription = "Decrease completed") }
                                        Text(
                                            formatDigits(sistersLog.ramadanQazaFastsCompleted, lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.doneAccent
                                        )
                                        IconButton(
                                            onClick = {
                                                onUpdateSistersPrivateLog { cur ->
                                                    val nextDone = (cur.ramadanQazaFastsCompleted + 1).coerceAtMost(cur.ramadanQazaFastsTotal)
                                                    cur.copy(ramadanQazaFastsCompleted = nextDone)
                                                }
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) { Icon(Icons.Filled.Add, contentDescription = "Increase completed") }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = onOpenWomenLibrary,
                                        colors = ButtonDefaults.buttonColors(containerColor = roseAccent, contentColor = Color.White),
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("profile_open_women_library_btn")
                                    ) {
                                        Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            when (lang) {
                                                AppLanguage.URDU -> "خواتین کی کتب"
                                                AppLanguage.ENGLISH -> "Women's Books"
                                                AppLanguage.BANGLA -> "মহিলাদের কিতাব"
                                            },
                                            maxLines = 1,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onOpenNamazAhkam,
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(1.dp, roseAccent.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("profile_open_women_namaz_btn")
                                    ) {
                                        Text(
                                            when (lang) {
                                                AppLanguage.URDU -> "نماز کا طریقہ"
                                                AppLanguage.ENGLISH -> "Namaz Method"
                                                AppLanguage.BANGLA -> "নামাযের পদ্ধতি"
                                            },
                                            color = roseAccent,
                                            maxLines = 1,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Spiritual & Quiz Progress Summary + Community Leaderboard Card
                item(key = "profile_spiritual_quiz_stats_card") {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_spiritual_quiz_stats_card"),
                        cornerRadius = 22.dp,
                        strongSurface = true,
                        borderColor = colors.secondaryAccent.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "আমল ও কুইজ অগ্রগতি"
                                            AppLanguage.URDU -> "اعمال اور کوئز کی کارکردگی"
                                            AppLanguage.ENGLISH -> "Spiritual & Quiz Summary"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.LocationOn,
                                            contentDescription = null,
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = districtThanaLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primaryAccent,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Surface(
                                    onClick = {
                                        if (!settings.termsConsentAccepted) {
                                            onEnableSheetSync()
                                        }
                                    },
                                    enabled = !settings.termsConsentAccepted,
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (settings.termsConsentAccepted) colors.doneAccent.copy(alpha = 0.14f) else colors.primaryAccent.copy(alpha = 0.12f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (settings.termsConsentAccepted) colors.doneAccent.copy(alpha = 0.4f) else colors.primaryAccent.copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("profile_sheet_sync_pill")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                        Text(
                                            text = if (settings.termsConsentAccepted) {
                                                when (lang) {
                                                    AppLanguage.URDU -> "شیٹ سنک آن"
                                                    AppLanguage.ENGLISH -> "Sheet Sync On"
                                                    else -> "শিট সিঙ্ক সক্রিয়"
                                                }
                                            } else {
                                                when (lang) {
                                                    AppLanguage.URDU -> "مقامی موڈ • سنک کریں"
                                                    AppLanguage.ENGLISH -> "Local • Tap to Sync"
                                                    else -> "শুধু লোকাল • সিঙ্ক চালু"
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (settings.termsConsentAccepted) colors.doneAccent else colors.primaryAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProfileStatBox(
                                    icon = Icons.Filled.LocalFireDepartment,
                                    accent = Color(0xFFD97706),
                                    value = when (lang) {
                                        AppLanguage.URDU -> "${formatDigits(streakSummary.currentStreak, lang)} دن"
                                        AppLanguage.ENGLISH -> "${streakSummary.currentStreak}d"
                                        else -> "${formatDigits(streakSummary.currentStreak, lang)} দিন"
                                    },
                                    label = when (lang) {
                                        AppLanguage.URDU -> "مسلسل اسٹریک"
                                        AppLanguage.ENGLISH -> "Amal Streak"
                                        else -> "আমল স্ট্রিক"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                ProfileStatBox(
                                    icon = Icons.Filled.TaskAlt,
                                    accent = colors.doneAccent,
                                    value = "${formatDigits(todayAmalDone, lang)}/${formatDigits(todayAmalTotal.coerceAtLeast(todayAmalDone), lang)}",
                                    label = when (lang) {
                                        AppLanguage.URDU -> "آج کے اعمال"
                                        AppLanguage.ENGLISH -> "Today's Amals"
                                        else -> "আজকের আমল"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ProfileStatBox(
                                    icon = Icons.Filled.Quiz,
                                    accent = colors.primaryAccent,
                                    value = if (settings.quizTotalAnswered > 0) {
                                        "${formatDigits(quizAccuracyPercent, lang)}%"
                                    } else {
                                        "—"
                                    },
                                    label = when (lang) {
                                        AppLanguage.URDU -> "کوئز درستگی (${formatDigits(settings.quizTotalAnswered, lang)})"
                                        AppLanguage.ENGLISH -> "Quiz Accuracy (${settings.quizTotalAnswered}Q)"
                                        else -> "কুইজ সঠিক (${formatDigits(settings.quizTotalAnswered, lang)} প্রশ্ন)"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                ProfileStatBox(
                                    icon = Icons.Filled.EmojiEvents,
                                    accent = colors.secondaryAccent,
                                    value = formatDigits(settings.quizBestScore, lang),
                                    label = when (lang) {
                                        AppLanguage.URDU -> "کوئز بہترین اسکور"
                                        AppLanguage.ENGLISH -> "Best Quiz Score"
                                        else -> "সর্বোচ্চ কুইজ স্কোর"
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Button(
                                onClick = {
                                    onRefreshLeaderboard()
                                    showLeaderboardDialog = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_open_leaderboard_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.EmojiEvents,
                                    contentDescription = null,
                                    tint = colors.primaryAccent.contrastOnAccent(),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "লিডারবোর্ড দেখুন"
                                        AppLanguage.URDU -> "لیڈر بورڈ دیکھیں"
                                        AppLanguage.ENGLISH -> "View Community Leaderboard"
                                    },
                                    color = colors.primaryAccent.contrastOnAccent(),
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Digital Achievement Badges + Shareable Card
                            val totalAmalPoints = remember(settings.dailyAmalHistory) {
                                settings.dailyAmalHistory.values.sumOf { it.coerceAtLeast(0) }
                            }
                            val badges = remember(streakSummary.currentStreak, settings.quizBestScore, totalAmalPoints, settings.ramadanFastsDone.size, lang) {
                                buildList {
                                    if (streakSummary.currentStreak >= 3) add(
                                        when (lang) {
                                            AppLanguage.URDU -> "3 دن کا تسلسل"
                                            AppLanguage.ENGLISH -> "3-Day Streak"
                                            AppLanguage.BANGLA -> "৩ দিনের ধারাবাহিকতা"
                                        } to Color(0xFF059669)
                                    )
                                    if (streakSummary.currentStreak >= 7) add(
                                        when (lang) {
                                            AppLanguage.URDU -> "ہفتہ وار مجاہد (7 دن)"
                                            AppLanguage.ENGLISH -> "Weekly Consistent (7d)"
                                            AppLanguage.BANGLA -> "সাপ্তাহিক মুজাহিদ (৭ দিন)"
                                        } to Color(0xFF0284C7)
                                    )
                                    if (streakSummary.currentStreak >= 30) add(
                                        when (lang) {
                                            AppLanguage.URDU -> "ماہانہ اسٹار (30 دن)"
                                            AppLanguage.ENGLISH -> "Monthly Star (30d)"
                                            AppLanguage.BANGLA -> "মাসিক স্টার (৩০ দিন)"
                                        } to Color(0xFFD97706)
                                    )
                                    if (settings.quizBestScore >= 4) add(
                                        when (lang) {
                                            AppLanguage.URDU -> "کوئز ماسٹر"
                                            AppLanguage.ENGLISH -> "Quiz Master"
                                            AppLanguage.BANGLA -> "কুইজ মাস্টার"
                                        } to Color(0xFF7C3AED)
                                    )
                                    if (totalAmalPoints >= 30) add(
                                        when (lang) {
                                            AppLanguage.URDU -> "پابندِ عمل"
                                            AppLanguage.ENGLISH -> "Steady Practitioner"
                                            AppLanguage.BANGLA -> "নিয়মিত আমলকারী"
                                        } to Color(0xFF0F766E)
                                    )
                                    if (settings.ramadanFastsDone.isNotEmpty()) add(
                                        when (lang) {
                                            AppLanguage.URDU -> "روزہ دار (${formatDigits(settings.ramadanFastsDone.size, lang)})"
                                            AppLanguage.ENGLISH -> "Fasting (${settings.ramadanFastsDone.size})"
                                            AppLanguage.BANGLA -> "রোযাদার (${formatDigits(settings.ramadanFastsDone.size, lang)})"
                                        } to Color(0xFF984B62)
                                    )
                                }
                            }
                            if (badges.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    badges.forEach { (label, badgeColor) ->
                                        Surface(
                                            shape = CircleShape,
                                            color = badgeColor.copy(alpha = if (colors.isDark) 0.24f else 0.13f),
                                            border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.42f))
                                        ) {
                                            Text(
                                                text = "🏅 $label",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = badgeColor,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = { showAchievementShareCard = true },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_share_achievement_btn")
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "میرا کارڈ شیئر کریں"
                                        AppLanguage.ENGLISH -> "Share My Achievement Card"
                                        else -> "অর্জন কার্ড শেয়ার করুন"
                                    },
                                    color = colors.secondaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Calm 7-Day Weekly Reflection Card (real dailyAmalHistory, honors excused days)
                item(key = "profile_weekly_reflection_card") {
                    val cal = remember(todayKey) { java.util.Calendar.getInstance() }
                    val keyFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
                    val dayLabels = remember(lang) {
                        val fmt = when (lang) {
                            AppLanguage.BANGLA -> SimpleDateFormat("E", Locale("bn", "BD"))
                            AppLanguage.URDU -> SimpleDateFormat("E", Locale("ur"))
                            AppLanguage.ENGLISH -> SimpleDateFormat("E", Locale.ENGLISH)
                        }
                        (6 downTo 0).map { offset ->
                            val c = (cal.clone() as java.util.Calendar).apply { add(java.util.Calendar.DAY_OF_YEAR, -offset) }
                            val key = keyFmt.format(c.time)
                            val count = settings.dailyAmalHistory[key] ?: 0
                            val excused = key in settings.sistersPrivateLog.pausedDates
                            Triple(fmt.format(c.time).take(3), count, excused)
                        }
                    }
                    val activeDays = dayLabels.count { it.second > 0 || it.third }
                    val weeklyTotalAmals = dayLabels.sumOf { it.second.coerceAtLeast(0) }
                    val consistencyPct = ((activeDays * 100f) / 7f).roundToInt().coerceIn(0, 100)

                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_weekly_reflection_card"),
                        cornerRadius = 22.dp,
                        strongSurface = true,
                        borderColor = colors.doneAccent.copy(alpha = 0.32f),
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "সাপ্তাহিক আত্মসমালোচনা"
                                            AppLanguage.URDU -> "ہفتہ وار جائزہ"
                                            AppLanguage.ENGLISH -> "Weekly Reflection"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "গত ৭ দিনে ${formatDigits(activeDays, lang)} দিন সক্রিয় • মোট ${formatDigits(weeklyTotalAmals, lang)}টি আমল"
                                            AppLanguage.URDU -> "گزشتہ ۷ دن میں ${formatDigits(activeDays, lang)} دن فعال • کل ${formatDigits(weeklyTotalAmals, lang)} اعمال"
                                            AppLanguage.ENGLISH -> "Active $activeDays/7 days • $weeklyTotalAmals amals completed"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.22f else 0.12f)
                                ) {
                                    Text(
                                        text = "${formatDigits(consistencyPct, lang)}%",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.doneAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                dayLabels.forEach { (dayLbl, count, excused) ->
                                    val dotColor = when {
                                        count > 0 -> colors.doneAccent
                                        excused -> colors.secondaryAccent.copy(alpha = 0.7f)
                                        else -> colors.glassBorder.copy(alpha = 0.6f)
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (count > 0 || excused) dotColor.copy(alpha = if (colors.isDark) 0.28f else 0.18f)
                                                    else colors.glassSurface
                                                )
                                                .border(1.dp, dotColor, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (excused && count == 0) "•" else if (count > 0) formatDigits(count.coerceAtMost(99), lang) else "–",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (count > 0) colors.doneAccent else if (excused) colors.secondaryAccent else colors.mutedText,
                                                maxLines = 1
                                            )
                                        }
                                        Text(
                                            text = dayLbl,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Active Personal Mode Card (switch Male/Female inside Edit dialog to keep profile uncluttered)
                item(key = "profile_gender_card") {
                    val isFemale = genderMode == UserGenderMode.FEMALE
                    val modeColor = if (isFemale) Color(0xFF984B62) else colors.primaryAccent
                    val activeTitle = when {
                        isFemale && lang == AppLanguage.URDU -> "خواتین موڈ فعال ہے"
                        isFemale && lang == AppLanguage.ENGLISH -> "Female Mode Active"
                        isFemale -> "মহিলা মোড চালু রয়েছে"
                        lang == AppLanguage.URDU -> "مرد حضرات موڈ فعال ہے"
                        lang == AppLanguage.ENGLISH -> "Male Mode Active"
                        else -> "পুরুষ মোড চালু রয়েছে"
                    }
                    val activeSubtitle = when {
                        isFemale && lang == AppLanguage.URDU -> "۶۳ نیک اعمال • روز وڈ اور پرل تھیم"
                        isFemale && lang == AppLanguage.ENGLISH -> "63 Nayk Aamal • Rosewood & Pearl theme"
                        isFemale -> "৬৩টি নেক আমল • রোজউড ও পার্ল থিম"
                        lang == AppLanguage.URDU -> "۷۲ نیک اعمال • مردانہ رہنمائی"
                        lang == AppLanguage.ENGLISH -> "72 Nayk Aamal • Male library & Salah guide"
                        else -> "৭২টি নেক আমল • পুরুষ লাইব্রেরি ও নামায গাইড"
                    }
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_gender_active_card"),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(modeColor.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isFemale) Icons.Filled.Face3 else Icons.Filled.Face,
                                        contentDescription = null,
                                        tint = modeColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = activeTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = activeSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                            }

                            // Direct 1-tap segmented switcher so switching between Male & Female is instant and never hidden
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(colors.glassSurface)
                                    .border(1.dp, colors.glassBorder, RoundedCornerShape(14.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    UserGenderMode.MALE to when (lang) {
                                        AppLanguage.URDU -> "مرد (Male)"
                                        AppLanguage.ENGLISH -> "Male"
                                        else -> "পুরুষ মোড"
                                    },
                                    UserGenderMode.FEMALE to when (lang) {
                                        AppLanguage.URDU -> "خواتین (Female)"
                                        AppLanguage.ENGLISH -> "Female"
                                        else -> "মহিলা মোড"
                                    }
                                ).forEach { (mode, label) ->
                                    val isSelected = genderMode == mode
                                    val pillColor = if (mode == UserGenderMode.FEMALE) Color(0xFF984B62) else colors.primaryAccent
                                    Surface(
                                        onClick = {
                                            if (genderMode != mode) {
                                                genderMode = mode
                                                onSaveProfile(
                                                    nameInput.trim(),
                                                    avatarPath,
                                                    mode,
                                                    phoneInput.trim(),
                                                    emailInput.trim(),
                                                    birthDateInput.trim(),
                                                    cityInput.trim(),
                                                    professionInput.trim(),
                                                    bioInput.trim()
                                                )
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) pillColor else Color.Transparent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .testTag("profile_quick_gender_${mode.key}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = if (mode == UserGenderMode.FEMALE) Icons.Filled.Face3 else Icons.Filled.Face,
                                                contentDescription = null,
                                                tint = if (isSelected) pillColor.contrastOnAccent() else colors.mutedText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) pillColor.contrastOnAccent() else colors.bodyText,
                                                maxLines = 1
                                            )
                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = pillColor.contrastOnAccent(),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (isFemale) {
                                HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.45f))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "এক নজরে মহিলাদের সকল সুবিধা:"
                                            AppLanguage.URDU -> "ایک نظر میں خواتین کی تمام سہولیات:"
                                            AppLanguage.ENGLISH -> "Sisters' Features at a Glance:"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                            .testTag("profile_sisters_quick_guide_row"),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val quickItems = listOf(
                                            Triple("sisters_guide_nayk", when (lang) {
                                                AppLanguage.BANGLA -> "৬৩ নেক আমল"
                                                AppLanguage.URDU -> "۶۳ نیک اعمال"
                                                AppLanguage.ENGLISH -> "63 Nayk Aamal"
                                            }, onOpenNaykAamal),
                                            Triple("sisters_guide_books", when (lang) {
                                                AppLanguage.BANGLA -> "খাওয়াতীন ও কিতাব"
                                                AppLanguage.URDU -> "خواتین کتب"
                                                AppLanguage.ENGLISH -> "Khawateen & Books"
                                            }, onOpenWomenLibrary),
                                            Triple("sisters_guide_namaz", when (lang) {
                                                AppLanguage.BANGLA -> "নামায গাইড"
                                                AppLanguage.URDU -> "نماز گائیڈ"
                                                AppLanguage.ENGLISH -> "Salah Guide"
                                            }, onOpenNamazAhkam),
                                            Triple("sisters_guide_quiz", when (lang) {
                                                AppLanguage.BANGLA -> "মহিলা ফিকহ কুইজ"
                                                AppLanguage.URDU -> "خواتین فقہ کوئز"
                                                AppLanguage.ENGLISH -> "Fiqh Quiz"
                                            }, onOpenWomenQuiz)
                                        )
                                        quickItems.forEach { (tag, label, action) ->
                                            Surface(
                                                onClick = action,
                                                shape = RoundedCornerShape(12.dp),
                                                color = modeColor.copy(alpha = if (colors.isDark) 0.22f else 0.11f),
                                                border = BorderStroke(1.dp, modeColor.copy(alpha = 0.35f)),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag(tag)
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                                ) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (colors.isDark) Color(0xFFDDA0B2) else modeColor,
                                                        fontWeight = FontWeight.SemiBold,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showGenderSwitchDialog) {
                        AlertDialog(
                            onDismissRequest = { showGenderSwitchDialog = false },
                            modifier = Modifier.testTag("profile_gender_switch_dialog"),
                            title = {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "ব্যক্তিগত মোড পরিবর্তন করুন"
                                        AppLanguage.URDU -> "ذاتی موڈ تبدیل کریں"
                                        AppLanguage.ENGLISH -> "Switch Personal Mode"
                                    },
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    listOf(
                                        Triple(
                                            UserGenderMode.MALE,
                                            when (lang) {
                                                AppLanguage.BANGLA -> "পুরুষ"
                                                AppLanguage.URDU -> "مرد"
                                                AppLanguage.ENGLISH -> "Male"
                                            },
                                            when (lang) {
                                                AppLanguage.BANGLA -> "৭২টি নেক আমল • নীল (Sapphire) থিম"
                                                AppLanguage.URDU -> "۷۲ نیک اعمال • نیلم (Sapphire) تھیم"
                                                AppLanguage.ENGLISH -> "72 Nayk Aamal • Sapphire theme"
                                            }
                                        ),
                                        Triple(
                                            UserGenderMode.FEMALE,
                                            when (lang) {
                                                AppLanguage.BANGLA -> "মহিলা"
                                                AppLanguage.URDU -> "خواتین"
                                                AppLanguage.ENGLISH -> "Female"
                                            },
                                            when (lang) {
                                                AppLanguage.BANGLA -> "৬৩টি নেক আমল • গোলাপি (Rose) থিম"
                                                AppLanguage.URDU -> "۶۳ نیک اعمال • گلابی تھیم"
                                                AppLanguage.ENGLISH -> "63 Nayk Aamal • Soft Rose theme"
                                            }
                                        )
                                    ).forEach { (mode, title, subtitle) ->
                                        val selected = genderMode == mode
                                        val cardColor = if (mode == UserGenderMode.FEMALE) Color(0xFF984B62) else colors.primaryAccent
                                        Surface(
                                            onClick = {
                                                genderMode = mode
                                                onSaveProfile(
                                                    nameInput.trim(),
                                                    avatarPath,
                                                    mode,
                                                    phoneInput.trim(),
                                                    emailInput.trim(),
                                                    birthDateInput.trim(),
                                                    cityInput.trim(),
                                                    professionInput.trim(),
                                                    bioInput.trim()
                                                )
                                                showGenderSwitchDialog = false
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            color = if (selected) cardColor else colors.glassSurface,
                                            border = BorderStroke(
                                                1.4.dp,
                                                if (selected) cardColor else colors.glassBorder
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 60.dp)
                                                .testTag("profile_gender_${mode.key}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (mode == UserGenderMode.MALE) Icons.Filled.Face else Icons.Filled.Face3,
                                                    contentDescription = null,
                                                    tint = if (selected) cardColor.contrastOnAccent() else cardColor,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = title,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = if (selected) cardColor.contrastOnAccent() else colors.titleText,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) cardColor.contrastOnAccent().copy(alpha = 0.88f) else colors.mutedText
                                                    )
                                                }
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = null,
                                                        tint = cardColor.contrastOnAccent(),
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.BANGLA -> "মহিলা নির্বাচন করলে স্বয়ংক্রিয়ভাবে গোলাপি (Rose) থিম চালু হবে।"
                                            AppLanguage.URDU -> "خواتین منتخب کرنے پر گلابی تھیم خودکار آن ہوگا۔"
                                            AppLanguage.ENGLISH -> "Selecting Female automatically applies the soft Rose theme."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.mutedText
                                    )
                                }
                            },
                            confirmButton = {
                                androidx.compose.material3.TextButton(
                                    onClick = { showGenderSwitchDialog = false },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "بند کریں"
                                            AppLanguage.ENGLISH -> "Close"
                                            else -> "বন্ধ করুন"
                                        }
                                    )
                                }
                            }
                        )
                    }
                }

                // Quick Shortcuts (Location & Reminders) — Clean grouped rows
                item(key = "profile_shortcuts_card") {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                onClick = onOpenLocationSettings,
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("profile_location_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.LocationOn, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(20.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "নামাযের এলাকা ও জিপিএস"
                                                AppLanguage.URDU -> "علاقہ اور جی پی ایس"
                                                AppLanguage.ENGLISH -> "Prayer Location & GPS"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(cityLabel, style = MaterialTheme.typography.labelSmall, color = colors.mutedText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.mutedText)
                                }
                            }

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = colors.glassBorder.copy(alpha = 0.45f)
                            )

                            Surface(
                                onClick = onOpenNaykAamal,
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .testTag("profile_nayk_aamal_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = colors.secondaryAccent, modifier = Modifier.size(20.dp))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "নেক আমল ও রিমাইন্ডার"
                                                AppLanguage.URDU -> "نیک اعمال اور یاد دہانی"
                                                AppLanguage.ENGLISH -> "Nayk Aamal & Reminders"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (settings.naykAamalReminderEnabled) {
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "রিমাইন্ডার চালু আছে"
                                                    AppLanguage.URDU -> "یاد دہانی آن ہے"
                                                    AppLanguage.ENGLISH -> "Reminders active"
                                                }
                                            } else {
                                                when (lang) {
                                                    AppLanguage.BANGLA -> "রিমাইন্ডার বন্ধ আছে"
                                                    AppLanguage.URDU -> "یاد دہانی بند ہے"
                                                    AppLanguage.ENGLISH -> "Reminders off"
                                                }
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.mutedText)
                                }
                            }
                        }
                    }
                }

                // Google Cloud Account Sync Card
                item(key = "profile_cloud_sync_card") {
                    val user = cloudSyncState.user
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (user != null) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                    contentDescription = null,
                                    tint = if (user != null) colors.doneAccent else colors.mutedText
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (user != null) user.displayName.ifBlank { user.email } else when (lang) {
                                            AppLanguage.BANGLA -> "গুগল ক্লাউড সিঙ্ক"
                                            AppLanguage.URDU -> "گوگل کلاؤڈ سنک"
                                            AppLanguage.ENGLISH -> "Google Cloud Sync"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (user != null) user.email else when (lang) {
                                            AppLanguage.BANGLA -> "আমল ও বুকমার্ক নিরাপদ রাখতে লগইন করুন"
                                            AppLanguage.URDU -> "اعمال اور بک مارکس محفوظ رکھنے کے لیے لاگ ان کریں"
                                            AppLanguage.ENGLISH -> "Sign in to back up amals and bookmarks"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                            }
                            if (user != null) {
                                OutlinedButton(
                                    onClick = onSignOutGoogleCloud,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("profile_google_signout_btn")
                                ) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.BANGLA -> "লগআউট"
                                            AppLanguage.URDU -> "سائن آؤٹ"
                                            AppLanguage.ENGLISH -> "Sign Out"
                                        },
                                        color = colors.mutedText
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { onSignInGoogleCloud(context) },
                                    enabled = !cloudSyncState.isBusy,
                                    shape = CircleShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("profile_google_signin_btn")
                                ) {
                                    if (cloudSyncState.isBusy) {
                                        CircularProgressIndicator(
                                            color = colors.primaryAccent.contrastOnAccent(),
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    } else {
                                        Text(
                                            when (lang) {
                                                AppLanguage.BANGLA -> "Google দিয়ে লগইন করুন"
                                                AppLanguage.URDU -> "Google سے سائن ان کریں"
                                                AppLanguage.ENGLISH -> "Sign in with Google"
                                            },
                                            color = colors.primaryAccent.contrastOnAccent(),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLeaderboardDialog) {
        CommunityLeaderboardDialog(
            lang = lang,
            leaderboardState = leaderboardState,
            consentAccepted = settings.termsConsentAccepted,
            userDistrict = resolvedLoc.district.label(AppLanguage.BANGLA),
            userThana = resolvedLoc.thana.label(AppLanguage.BANGLA),
            onRefresh = onRefreshLeaderboard,
            onDismiss = { showLeaderboardDialog = false }
        )
    }

    if (showAchievementShareCard) {
        val displayTitle = nameInput.trim().ifBlank { "IR Wazifa User" }
        val totalAmalPoints = remember(settings.dailyAmalHistory) {
            settings.dailyAmalHistory.values.sumOf { it.coerceAtLeast(0) }
        }
        val payload = com.example.ui.components.ShareCardPayload(
            title = when (lang) {
                AppLanguage.URDU -> "اعمال کی کامیابی"
                AppLanguage.ENGLISH -> "Spiritual Milestone"
                else -> "আমলের অর্জন কার্ড"
            },
            arabic = "الْحَمْدُ لِلّٰهِ رَبِّ الْعَالَمِينَ",
            body = when (lang) {
                AppLanguage.URDU ->
                    "$displayTitle\nمسلسل اعمال: ${formatDigits(streakSummary.currentStreak, lang)} دن\nمجموعی اعمال: ${formatDigits(totalAmalPoints, lang)}\nبہترین کوئز اسکور: ${formatDigits(settings.quizBestScore, lang)}"
                AppLanguage.ENGLISH ->
                    "$displayTitle\nStreak: ${streakSummary.currentStreak} days\nTotal Amals: $totalAmalPoints\nBest Quiz Score: ${settings.quizBestScore}"
                else ->
                    "$displayTitle\nধারাবাহিক স্ট্রিক: ${formatDigits(streakSummary.currentStreak, lang)} দিন\nমোট আমল সম্পন্ন: ${formatDigits(totalAmalPoints, lang)}\nসর্বোচ্চ কুইজ স্কোর: ${formatDigits(settings.quizBestScore, lang)}"
            },
            source = "IR Wazifa Library • $cityLabel"
        )
        com.example.ui.components.IslamicShareCardDialog(
            payload = payload,
            onDismiss = { showAchievementShareCard = false },
            onShowMessage = onShowMessage
        )
    }

    if (showAdminQuizManager) {
        val analyticsRepo = remember(context) {
            com.example.data.repository.SheetAnalyticsRepository(context)
        }
        com.example.ui.components.AdminQuizManagerDialog(
            adminEmail = com.example.data.model.IslamicContentBank.DEVELOPER_EMAIL,
            analyticsRepository = analyticsRepo,
            onShowMessage = onShowMessage,
            onDismiss = { showAdminQuizManager = false }
        )
    }

    if (showAdminNoticeManager) {
        val analyticsRepo = remember(context) {
            com.example.data.repository.SheetAnalyticsRepository(context)
        }
        com.example.ui.components.AdminNoticeManagerDialog(
            adminEmail = com.example.data.model.IslamicContentBank.DEVELOPER_EMAIL,
            analyticsRepository = analyticsRepo,
            onShowMessage = onShowMessage,
            onDismiss = { showAdminNoticeManager = false }
        )
    }

    if (showEditProfileDialog) {
        var draftName by remember(showEditProfileDialog) { mutableStateOf(nameInput) }
        var draftGender by remember(showEditProfileDialog) { mutableStateOf(genderMode) }
        var draftBio by remember(showEditProfileDialog) { mutableStateOf(bioInput) }
        var draftBirthDate by remember(showEditProfileDialog) { mutableStateOf(birthDateInput) }
        var draftCity by remember(showEditProfileDialog) { mutableStateOf(cityInput) }
        var draftProfession by remember(showEditProfileDialog) { mutableStateOf(professionInput) }
        var draftPhone by remember(showEditProfileDialog) { mutableStateOf(phoneInput) }
        var draftEmail by remember(showEditProfileDialog) { mutableStateOf(emailInput) }

        fun openBirthDatePicker() {
            val cal = java.util.Calendar.getInstance()
            val existingParts = draftBirthDate.split('/', '-').mapNotNull { it.trim().toIntOrNull() }
            if (existingParts.size == 3 && existingParts[2] in 1920..cal.get(java.util.Calendar.YEAR)) {
                cal.set(existingParts[2], (existingParts[1] - 1).coerceIn(0, 11), existingParts[0].coerceIn(1, 31))
            } else {
                cal.set(2000, 0, 1)
            }
            android.app.DatePickerDialog(
                context,
                { _, year, month, dayOfMonth ->
                    draftBirthDate = "%02d/%02d/%04d".format(dayOfMonth, month + 1, year)
                },
                cal.get(java.util.Calendar.YEAR),
                cal.get(java.util.Calendar.MONTH),
                cal.get(java.util.Calendar.DAY_OF_MONTH)
            ).show()
        }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            modifier = Modifier.testTag("profile_edit_dialog"),
            title = {
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "সম্পূর্ণ প্রোফাইল এডিট করুন"
                        AppLanguage.URDU -> "مکمل پروفائل ترمیم کریں"
                        AppLanguage.ENGLISH -> "Edit Full Profile"
                    },
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val dialogFieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primaryAccent,
                        unfocusedBorderColor = colors.glassBorder,
                        focusedTextColor = colors.titleText,
                        unfocusedTextColor = colors.titleText,
                        focusedLabelColor = colors.primaryAccent,
                        unfocusedLabelColor = colors.mutedText,
                        cursorColor = colors.primaryAccent
                    )
                    OutlinedTextField(
                        value = draftName,
                        onValueChange = { draftName = it.take(48) },
                        singleLine = true,
                        colors = dialogFieldColors,
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.BANGLA -> "পূর্ণ নাম"
                                    AppLanguage.URDU -> "مکمل نام"
                                    AppLanguage.ENGLISH -> "Full Name"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = colors.primaryAccent) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input")
                    )

                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "লিঙ্গ / ব্যক্তিগত মোড"
                            AppLanguage.URDU -> "صنف / ذاتی موڈ"
                            AppLanguage.ENGLISH -> "Gender / Personal Mode"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.mutedText,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            UserGenderMode.MALE to when (lang) {
                                AppLanguage.URDU -> "مرد"
                                AppLanguage.ENGLISH -> "Male"
                                else -> "পুরুষ"
                            },
                            UserGenderMode.FEMALE to when (lang) {
                                AppLanguage.URDU -> "خواتین"
                                AppLanguage.ENGLISH -> "Female"
                                else -> "মহিলা"
                            }
                        ).forEach { (mode, lbl) ->
                            val selected = draftGender == mode
                            val c = if (mode == UserGenderMode.FEMALE) Color(0xFF984B62) else colors.primaryAccent
                            Surface(
                                onClick = { draftGender = mode },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) c else colors.glassSurface,
                                border = BorderStroke(1.2.dp, if (selected) c else colors.glassBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_edit_gender_${mode.key}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (mode == UserGenderMode.FEMALE) Icons.Filled.Face3 else Icons.Filled.Face,
                                        contentDescription = null,
                                        tint = if (selected) c.contrastOnAccent() else c,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = lbl,
                                        color = if (selected) c.contrastOnAccent() else colors.titleText,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = draftBio,
                        onValueChange = { draftBio = it.take(160) },
                        maxLines = 3,
                        colors = dialogFieldColors,
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.BANGLA -> "সংক্ষিপ্ত পরিচিতি / বায়ো (ঐচ্ছিক)"
                                    AppLanguage.URDU -> "مختصر تعارف / بائیو (اختیاری)"
                                    AppLanguage.ENGLISH -> "Short Bio / About (Optional)"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Badge, contentDescription = null, tint = colors.primaryAccent) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_bio_input")
                    )

                    OutlinedTextField(
                        value = draftBirthDate,
                        onValueChange = { draftBirthDate = it.take(20) },
                        singleLine = true,
                        colors = dialogFieldColors,
                        placeholder = { Text("DD/MM/YYYY") },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.BANGLA -> "জন্ম তারিখ (ঐচ্ছিক)"
                                    AppLanguage.URDU -> "تاریخ پیدائش (اختیاری)"
                                    AppLanguage.ENGLISH -> "Date of Birth (Optional)"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Cake, contentDescription = null, tint = colors.primaryAccent) },
                        trailingIcon = {
                            IconButton(
                                onClick = { openBirthDatePicker() },
                                modifier = Modifier.testTag("profile_birthdate_picker_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DateRange,
                                    contentDescription = "Pick date of birth",
                                    tint = colors.primaryAccent
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_birthdate_input")
                    )

                    OutlinedTextField(
                        value = draftCity,
                        onValueChange = { draftCity = it.take(64) },
                        singleLine = true,
                        colors = dialogFieldColors,
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.BANGLA -> "শহর / এলাকা / ঠিকানা (ঐচ্ছিক)"
                                    AppLanguage.URDU -> "شہر / علاقہ / پتہ (اختیاری)"
                                    AppLanguage.ENGLISH -> "City / Address (Optional)"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null, tint = colors.primaryAccent) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_city_input")
                    )

                    OutlinedTextField(
                        value = draftProfession,
                        onValueChange = { draftProfession = it.take(48) },
                        singleLine = true,
                        colors = dialogFieldColors,
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.BANGLA -> "পেশা / শিক্ষা (ঐচ্ছিক)"
                                    AppLanguage.URDU -> "پیشہ / تعلیم (اختیاری)"
                                    AppLanguage.ENGLISH -> "Profession / Education (Optional)"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Work, contentDescription = null, tint = colors.primaryAccent) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_profession_input")
                    )

                    OutlinedTextField(
                        value = draftPhone,
                        onValueChange = { draftPhone = it.take(24) },
                        singleLine = true,
                        colors = dialogFieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.BANGLA -> "ফোন নম্বর (ঐচ্ছিক)"
                                    AppLanguage.URDU -> "فون نمبر (اختیاری)"
                                    AppLanguage.ENGLISH -> "Phone Number (Optional)"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = colors.primaryAccent) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_phone_input")
                    )

                    OutlinedTextField(
                        value = draftEmail,
                        onValueChange = { draftEmail = it.take(80) },
                        singleLine = true,
                        colors = dialogFieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.BANGLA -> "ইমেইল ঠিকানা (ঐচ্ছিক)"
                                    AppLanguage.URDU -> "ای میل ایڈریس (اختیاری)"
                                    AppLanguage.ENGLISH -> "Email Address (Optional)"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = colors.primaryAccent) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_email_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        nameInput = draftName
                        genderMode = draftGender
                        bioInput = draftBio
                        birthDateInput = draftBirthDate
                        cityInput = draftCity
                        professionInput = draftProfession
                        phoneInput = draftPhone
                        emailInput = draftEmail
                        onSaveProfile(
                            draftName.trim(),
                            avatarPath,
                            draftGender,
                            draftPhone.trim(),
                            draftEmail.trim(),
                            draftBirthDate.trim(),
                            draftCity.trim(),
                            draftProfession.trim(),
                            draftBio.trim()
                        )
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("profile_save_btn")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, tint = colors.primaryAccent.contrastOnAccent(), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when (lang) {
                            AppLanguage.BANGLA -> "সংরক্ষণ"
                            AppLanguage.URDU -> "محفوظ"
                            AppLanguage.ENGLISH -> "Save"
                        },
                        color = colors.primaryAccent.contrastOnAccent(),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = { showEditProfileDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.BANGLA -> "বাতিল"
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                        }
                    )
                }
            }
        )
    }

    if (showAdminFeedbackInbox) {
        val analyticsRepo = remember(context) {
            com.example.data.repository.SheetAnalyticsRepository(context)
        }
        com.example.ui.components.AdminFeedbackInboxDialog(
            adminEmail = com.example.data.model.IslamicContentBank.DEVELOPER_EMAIL,
            analyticsRepository = analyticsRepo,
            onShowMessage = onShowMessage,
            onDismiss = { showAdminFeedbackInbox = false }
        )
    }
}

@Composable
private fun ProfileStatBox(
    icon: ImageVector,
    accent: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.glassSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = if (colors.isDark) 0.22f else 0.13f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.titleText,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CommunityLeaderboardDialog(
    lang: AppLanguage,
    leaderboardState: LeaderboardUiState,
    consentAccepted: Boolean,
    userDistrict: String = "",
    userThana: String = "",
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val appSettings = LocalAppSettings.current
    val personalStats = remember(appSettings.dailyAmalHistory) {
        com.example.util.DailyQuizEngine.computePeriodAmalScores(appSettings.dailyAmalHistory)
    }
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Quiz Top, 1 = Amal Top
    var amalPeriod by remember { mutableIntStateOf(0) } // 0 = Daily, 1 = Weekly, 2 = Monthly, 3 = All-Time
    var regionFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = District, 2 = Thana
    val result = leaderboardState.result
    val baseRows: List<LeaderboardRow> = if (selectedTab == 0) {
        result?.quizTop.orEmpty()
    } else {
        when (amalPeriod) {
            0 -> result?.amalDailyTop.orEmpty().ifEmpty { result?.amalTop.orEmpty() }
            1 -> result?.amalWeeklyTop.orEmpty().ifEmpty { result?.amalTop.orEmpty() }
            2 -> result?.amalMonthlyTop.orEmpty().ifEmpty { result?.amalTop.orEmpty() }
            else -> result?.amalTop.orEmpty()
        }
    }
    val rows: List<LeaderboardRow> = remember(baseRows, regionFilter, userDistrict, userThana) {
        val filtered = when (regionFilter) {
            1 -> if (userDistrict.isNotBlank()) baseRows.filter { it.districtThana.contains(userDistrict, ignoreCase = true) } else baseRows
            2 -> if (userThana.isNotBlank()) baseRows.filter { it.districtThana.contains(userThana, ignoreCase = true) } else baseRows
            else -> baseRows
        }
        filtered.mapIndexed { idx, row -> row.copy(rank = idx + 1) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.glassSurfaceStrong,
            border = BorderStroke(1.dp, colors.glassBorder),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("community_leaderboard_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFD97706),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "কমিউনিটি লিডারবোর্ড"
                            AppLanguage.URDU -> "کمیونٹی لیڈر بورڈ"
                            AppLanguage.ENGLISH -> "Community Leaderboard"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("leaderboard_refresh_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh Leaderboard",
                            tint = colors.primaryAccent
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("leaderboard_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = colors.titleText
                        )
                    }
                }

                // Personal Amal & Quiz Score Strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.09f),
                    border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        listOf(
                            when (lang) {
                                AppLanguage.URDU -> "آج"
                                AppLanguage.ENGLISH -> "Today"
                                AppLanguage.BANGLA -> "আজকে"
                            } to personalStats.today,
                            when (lang) {
                                AppLanguage.URDU -> "7 دن"
                                AppLanguage.ENGLISH -> "7 Days"
                                AppLanguage.BANGLA -> "৭ দিন"
                            } to personalStats.weekly,
                            when (lang) {
                                AppLanguage.URDU -> "مہینہ"
                                AppLanguage.ENGLISH -> "Month"
                                AppLanguage.BANGLA -> "মাস"
                            } to personalStats.monthly,
                            when (lang) {
                                AppLanguage.URDU -> "کل"
                                AppLanguage.ENGLISH -> "Total"
                                AppLanguage.BANGLA -> "মোট"
                            } to personalStats.allTime
                        ).forEach { (lbl, value) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formatDigits(value, lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.primaryAccent
                                )
                                Text(
                                    text = lbl,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }
                }

                // 2 Tabs: Quiz Top / Amal Top (>= 48dp touch target)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to when (lang) {
                            AppLanguage.URDU -> "کوئز ٹاپ"
                            AppLanguage.ENGLISH -> "Quiz Top"
                            else -> "কুইজ টপ"
                        },
                        1 to when (lang) {
                            AppLanguage.URDU -> "اعمال ٹاپ"
                            AppLanguage.ENGLISH -> "Amal Top"
                            else -> "আমল টপ"
                        }
                    ).forEach { (idx, label) ->
                        val active = selectedTab == idx
                        Surface(
                            onClick = { selectedTab = idx },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag(if (idx == 0) "leaderboard_tab_quiz" else "leaderboard_tab_amal")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Period Filter Chips under Amal Top (Daily / Weekly / Monthly / All-Time)
                if (selectedTab == 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            0 to when (lang) {
                                AppLanguage.URDU -> "آج"
                                AppLanguage.ENGLISH -> "Today"
                                else -> "আজকে"
                            },
                            1 to when (lang) {
                                AppLanguage.URDU -> "ہفتہ"
                                AppLanguage.ENGLISH -> "Week"
                                else -> "সপ্তাহ"
                            },
                            2 to when (lang) {
                                AppLanguage.URDU -> "ماہانہ"
                                AppLanguage.ENGLISH -> "Month"
                                else -> "মাস"
                            },
                            3 to when (lang) {
                                AppLanguage.URDU -> "مجموعی"
                                AppLanguage.ENGLISH -> "All-Time"
                                else -> "সর্বমোট"
                            }
                        ).forEach { (pIdx, pLabel) ->
                            val active = amalPeriod == pIdx
                            Surface(
                                onClick = { amalPeriod = pIdx },
                                shape = CircleShape,
                                color = if (active) colors.secondaryAccent else colors.glassSurface,
                                border = BorderStroke(1.dp, if (active) colors.secondaryAccent else colors.glassBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("leaderboard_period_$pIdx")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(
                                        text = pLabel,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) colors.secondaryAccent.contrastOnAccent() else colors.titleText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Region Filter Chips (All / My District / My Thana)
                if (userDistrict.isNotBlank() || userThana.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            0 to when (lang) {
                                AppLanguage.URDU -> "پورے ملک میں"
                                AppLanguage.ENGLISH -> "All Regions"
                                else -> "সারা দেশ"
                            },
                            1 to when (lang) {
                                AppLanguage.URDU -> "میرا ضلع"
                                AppLanguage.ENGLISH -> "My District"
                                else -> "আমার জেলা"
                            },
                            2 to when (lang) {
                                AppLanguage.URDU -> "میرا تھانہ"
                                AppLanguage.ENGLISH -> "My Area"
                                else -> "আমার থানা"
                            }
                        ).forEach { (rIdx, rLabel) ->
                            val active = regionFilter == rIdx
                            Surface(
                                onClick = { regionFilter = rIdx },
                                shape = CircleShape,
                                color = if (active) colors.primaryAccent.copy(alpha = 0.20f) else colors.glassSurface,
                                border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("leaderboard_region_$rIdx")
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                                    Text(
                                        text = rLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (active) colors.primaryAccent else colors.titleText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                if (!consentAccepted) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.primaryAccent.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "آپ کا اپنا اسکور تب شیٹ پر جائے گا جب آپ شرائط و ضوابط سے اتفاق کریں گے۔"
                                AppLanguage.ENGLISH -> "Your scores upload only after accepting Terms & Privacy consent during setup."
                                else -> "নির্দেশনা ও শর্তাবলীতে সম্মতি দিলে আপনার কুইজ ও আমলের অগ্রগতিও এখানে যুক্ত হবে।"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.titleText,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                when {
                    leaderboardState.isLoading -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(color = colors.primaryAccent)
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "لیڈر بورڈ لوڈ ہو رہا ہے..."
                                        AppLanguage.ENGLISH -> "Loading leaderboard..."
                                        else -> "লিডারবোর্ড লোড হচ্ছে..."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText
                                )
                            }
                        }
                    }
                    result?.isError == true -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "انٹرنیٹ یا گوگل شیٹ سے ڈیٹا لوڈ نہیں ہو سکا۔"
                                    AppLanguage.ENGLISH -> "Could not load leaderboard right now. Check connection and try again."
                                    else -> "ইন্টারনেট বা গুগল শিট থেকে লিডারবোর্ড লোড করা যায়নি।"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedText
                            )
                            OutlinedButton(
                                onClick = onRefresh,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "دوبارہ کوشش کریں"
                                        AppLanguage.ENGLISH -> "Retry"
                                        else -> "আবার চেষ্টা করুন"
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    rows.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "ابھی تک کوئی ریکارڈ دستیاب نہیں ہے۔"
                                    AppLanguage.ENGLISH -> "No leaderboard entries yet."
                                    else -> "এখনো কোনো স্কোর লিডারবোর্ডে যুক্ত হয়নি।"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.mutedText
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 380.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(rows, key = { "${selectedTab}_${it.rank}_${it.name}" }) { row ->
                                val rankColor = when (row.rank) {
                                    1 -> Color(0xFFD97706)
                                    2 -> Color(0xFF64748B)
                                    3 -> Color(0xFFB45309)
                                    else -> colors.primaryAccent
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(
                                        1.dp,
                                        if (row.rank <= 3) rankColor.copy(alpha = 0.40f) else colors.glassBorder
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = rankColor.copy(alpha = if (colors.isDark) 0.25f else 0.14f),
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = formatDigits(row.rank, lang),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = rankColor,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = row.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.titleText,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (row.districtThana.isNotBlank()) {
                                                Text(
                                                    text = row.districtThana,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = colors.mutedText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = if (selectedTab == 0) {
                                                    when (lang) {
                                                        AppLanguage.URDU -> "بہترین ${formatDigits(row.primaryScore, lang)}"
                                                        AppLanguage.ENGLISH -> "Best ${row.primaryScore}"
                                                        else -> "সর্বোচ্চ ${formatDigits(row.primaryScore, lang)}"
                                                    }
                                                } else {
                                                    when (lang) {
                                                        AppLanguage.URDU -> "کل ${formatDigits(row.primaryScore, lang)}"
                                                        AppLanguage.ENGLISH -> "Total ${row.primaryScore}"
                                                        else -> "মোট ${formatDigits(row.primaryScore, lang)}"
                                                    }
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.primaryAccent,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = if (selectedTab == 0) {
                                                    when (lang) {
                                                        AppLanguage.URDU -> "درست ${formatDigits(row.secondaryScore, lang)}"
                                                        AppLanguage.ENGLISH -> "Correct ${row.secondaryScore}"
                                                        else -> "সঠিক ${formatDigits(row.secondaryScore, lang)}"
                                                    }
                                                } else {
                                                    when (lang) {
                                                        AppLanguage.URDU -> "اسٹریک ${formatDigits(row.secondaryScore, lang)} دن"
                                                        AppLanguage.ENGLISH -> "Streak ${row.secondaryScore}d"
                                                        else -> "স্ট্রিক ${formatDigits(row.secondaryScore, lang)} দিন"
                                                    }
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mutedText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
