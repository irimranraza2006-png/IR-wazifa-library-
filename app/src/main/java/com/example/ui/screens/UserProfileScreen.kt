package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Face3
import androidx.compose.material.icons.filled.Favorite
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
import com.example.ui.theme.LocalLiquidGlassColors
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
        email: String
    ) -> Unit,
    onUpdateSistersPrivateLog: ((SistersPrivateLog) -> SistersPrivateLog) -> Unit,
    onOpenLocationSettings: () -> Unit,
    onOpenNaykAamal: () -> Unit,
    onOpenWomenLibrary: () -> Unit,
    onOpenNamazAhkam: () -> Unit,
    onSignInGoogleCloud: (android.content.Context) -> Unit,
    onSignOutGoogleCloud: () -> Unit,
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
    var pendingCropUri by remember { mutableStateOf<Uri?>(null) }
    var showLeaderboardDialog by remember { mutableStateOf(false) }
    var showGenderSwitchDialog by remember { mutableStateOf(false) }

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
                onSaveProfile(nameInput.trim(), saved, genderMode, phoneInput.trim(), emailInput.trim())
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
                    onClick = {
                        onSaveProfile(
                            nameInput.trim(),
                            avatarPath,
                            genderMode,
                            phoneInput.trim(),
                            emailInput.trim()
                        )
                    },
                    shape = CircleShape,
                    color = colors.primaryAccent,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("profile_save_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Save,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.BANGLA -> "সংরক্ষণ"
                                AppLanguage.URDU -> "محفوظ"
                                AppLanguage.ENGLISH -> "Save"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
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
                // Hero Avatar & Name Card
                item(key = "profile_hero") {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 24.dp,
                        strongSurface = true,
                        borderColor = colors.primaryAccent.copy(alpha = 0.35f),
                        contentPadding = PaddingValues(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(contentAlignment = Alignment.BottomEnd) {
                                Box(
                                    modifier = Modifier
                                        .size(104.dp)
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
                                        size = 96.dp,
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
                                        .padding(6.dp)
                                        .testTag("profile_pick_photo_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.PhotoCamera,
                                            contentDescription = "Change profile photo",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it.take(48) },
                                singleLine = true,
                                label = {
                                    Text(
                                        when (lang) {
                                            AppLanguage.BANGLA -> "আপনার নাম"
                                            AppLanguage.URDU -> "آپ کا نام"
                                            AppLanguage.ENGLISH -> "Display Name"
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
                                    .fillMaxWidth()
                                    .testTag("profile_name_input")
                            )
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
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.BANGLA -> "লিডারবোর্ড দেখুন"
                                        AppLanguage.URDU -> "لیڈر بورڈ دیکھیں"
                                        AppLanguage.ENGLISH -> "View Community Leaderboard"
                                    },
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Active Personal Mode Card (switch Male/Female inside Edit dialog to keep profile uncluttered)
                item(key = "profile_gender_card") {
                    val isFemale = genderMode == UserGenderMode.FEMALE
                    val modeColor = if (isFemale) Color(0xFFBE185D) else colors.primaryAccent
                    val activeTitle = when {
                        isFemale && lang == AppLanguage.URDU -> "خواتین موڈ فعال ہے"
                        isFemale && lang == AppLanguage.ENGLISH -> "Female Mode Active"
                        isFemale -> "মহিলা মোড চালু রয়েছে"
                        lang == AppLanguage.URDU -> "مرد حضرات موڈ فعال ہے"
                        lang == AppLanguage.ENGLISH -> "Male Mode Active"
                        else -> "পুরুষ মোড চালু রয়েছে"
                    }
                    val activeSubtitle = when {
                        isFemale && lang == AppLanguage.URDU -> "۶۳ نیک اعمال • گلابی تھیم"
                        isFemale && lang == AppLanguage.ENGLISH -> "63 Nayk Aamal • Soft Rose theme"
                        isFemale -> "৬৩টি নেক আমল • গোলাপি থিম"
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
                            OutlinedButton(
                                onClick = { showGenderSwitchDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, modeColor.copy(alpha = 0.5f)),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_gender_edit_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = modeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "تبدیل"
                                        AppLanguage.ENGLISH -> "Change"
                                        else -> "পরিবর্তন"
                                    },
                                    color = modeColor,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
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
                                                AppLanguage.BANGLA -> "৭২টি নেক আমল ও পুরুষ নামায গাইড"
                                                AppLanguage.URDU -> "۷۲ نیک اعمال اور مردانہ نماز گائیڈ"
                                                AppLanguage.ENGLISH -> "72 Nayk Aamal & male prayer guide"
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
                                        val cardColor = if (mode == UserGenderMode.FEMALE) Color(0xFFBE185D) else colors.primaryAccent
                                        Surface(
                                            onClick = {
                                                genderMode = mode
                                                onSaveProfile(
                                                    nameInput.trim(),
                                                    avatarPath,
                                                    mode,
                                                    phoneInput.trim(),
                                                    emailInput.trim()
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
                                                    tint = if (selected) Color.White else cardColor,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Column(modifier = Modifier.weight(1f)) {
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
                                                if (selected) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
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

                // Editable Personal Contact Info (Phone & Email)
                item(key = "profile_personal_info_card") {
                    LiquidGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_personal_info_card"),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "ব্যক্তিগত যোগাযোগ ও তথ্য"
                                    AppLanguage.URDU -> "ذاتی رابطے کی معلومات"
                                    AppLanguage.ENGLISH -> "Personal Info"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = phoneInput,
                                onValueChange = { phoneInput = it.take(24) },
                                singleLine = true,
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
                                    .testTag("profile_phone_input")
                            )
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = { emailInput = it.take(80) },
                                singleLine = true,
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
                                    .testTag("profile_email_input")
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.BANGLA -> "তথ্যগুলো কেবল আপনার ব্যক্তিগত প্রোফাইল ও ব্যাকআপের জন্য সংরক্ষিত থাকে।"
                                    AppLanguage.URDU -> "یہ معلومات صرف آپ کے ذاتی پروفائل اور بیک اپ کے لیے محفوظ رہتی ہیں۔"
                                    AppLanguage.ENGLISH -> "Saved privately for your personal profile and backup."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                    }
                }

                // Sisters Private Corner (Prominent & Directly Editable for Female Users!)
                if (genderMode == UserGenderMode.FEMALE) {
                    item(key = "profile_sisters_private_card") {
                        val roseAccent = if (colors.isDark) Color(0xFFF472B6) else Color(0xFFBE185D)
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_sisters_private_card"),
                            cornerRadius = 22.dp,
                            borderColor = roseAccent.copy(alpha = 0.45f),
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
                                            text = "মহিলাদের ব্যক্তিগত ওজর ও কাযা হিসাব",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "বিরতি মোড চালু থাকলে অ্যালার্ম নীরব ও স্ট্রিক সুরক্ষিত থাকবে",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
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
                                            text = "নীরব বিরতি মোড",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (sistersLog.pauseActive) {
                                                "শুরুর তারিখ: ${sistersLog.pauseStartDate.ifBlank { todayKey }}"
                                            } else {
                                                "বন্ধ আছে (শেষ বিরতি: ${sistersLog.lastEndDate.ifBlank { "—" }})"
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
                                                if (enable) "নীরব বিরতি মোড চালু হয়েছে"
                                                else "বিরতি শেষ — ফরয গোসলের রিমাইন্ডার চালু হয়েছে"
                                            )
                                        },
                                        modifier = Modifier.testTag("profile_sisters_pause_switch")
                                    )
                                }

                                Text(
                                    text = "চালু থাকলে কুরআন তিলাওয়াতের আয়াত সম্মানজনকভাবে আড়াল থাকে; দোয়া, দরূদ, ইস্তিগফার, যিকির ও মাসআলা সম্পূর্ণ খোলা থাকে।",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.mutedText
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "ফরয গোসল বাকি আছে",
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
                                    text = "রমযানের কাযা রোযা (বাকি: ${formatDigits(sistersLog.ramadanQazaRemaining, lang)}টি)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = roseAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("মোট কাযা", style = MaterialTheme.typography.bodyMedium, color = colors.bodyText)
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
                                    Text("আদায় হয়েছে", style = MaterialTheme.typography.bodyMedium, color = colors.bodyText)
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
                                        Text("মহিলাদের কিতাব", maxLines = 1, fontWeight = FontWeight.Bold)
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
                                        Text("নামাযের পদ্ধতি", color = roseAccent, maxLines = 1, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Shortcuts (Location & Reminders)
                item(key = "profile_shortcuts_card") {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = onOpenLocationSettings,
                                shape = RoundedCornerShape(14.dp),
                                color = colors.glassSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("profile_location_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = colors.primaryAccent)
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
                                        Text(cityLabel, style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
                                    }
                                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colors.mutedText)
                                }
                            }

                            Surface(
                                onClick = onOpenNaykAamal,
                                shape = RoundedCornerShape(14.dp),
                                color = colors.glassSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("profile_nayk_aamal_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = colors.secondaryAccent)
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
                                            color = colors.mutedText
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
                                            color = Color.White,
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
                                            color = Color.White,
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
            onRefresh = onRefreshLeaderboard,
            onDismiss = { showLeaderboardDialog = false }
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
    onRefresh: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Quiz Top, 1 = Amal Top
    val result = leaderboardState.result
    val rows: List<LeaderboardRow> = if (selectedTab == 0) {
        result?.quizTop.orEmpty()
    } else {
        result?.amalTop.orEmpty()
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
                                    color = if (active) Color.White else colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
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
