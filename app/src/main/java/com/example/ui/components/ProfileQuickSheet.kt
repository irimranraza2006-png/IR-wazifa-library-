package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Face3
import androidx.compose.material.icons.automirrored.filled.Logout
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.AppLanguage
import com.example.data.model.UserGenderMode
import com.example.ui.CloudSyncUiState
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.AvatarStorageHelper
import com.example.util.UserAvatarCircle

@Composable
fun ProfileQuickSheet(
    displayName: String,
    avatarPath: String,
    genderMode: UserGenderMode,
    language: AppLanguage,
    cloudSyncState: CloudSyncUiState,
    onSaveProfile: (name: String, avatarPath: String, gender: UserGenderMode) -> Unit,
    onSignInGoogleCloud: (android.content.Context) -> Unit,
    onSignOutGoogleCloud: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current

    var draftName by remember(displayName) { mutableStateOf(displayName) }
    var draftAvatar by remember(avatarPath) { mutableStateOf(avatarPath) }
    var draftGender by remember(genderMode) { mutableStateOf(genderMode) }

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
            language = language,
            onCroppedSaved = { saved ->
                draftAvatar = saved
                pendingCropUri = null
            },
            onDismiss = { pendingCropUri = null }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_quick_sheet"),
            cornerRadius = 26.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.36f),
            contentPadding = PaddingValues(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "আপনার প্রোফাইল ও অ্যাকাউন্ট"
                        AppLanguage.URDU -> "آپ کا پروفائل اور اکاؤنٹ"
                        AppLanguage.ENGLISH -> "Your Profile & Account"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold
                )

                UserAvatarCircle(
                    avatarPath = draftAvatar,
                    displayName = draftName,
                    size = 76.dp,
                    genderMode = draftGender
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = CircleShape,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("profile_pick_photo_btn")
                    ) {
                        Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "ছবি বদলান"
                                AppLanguage.URDU -> "تصویر بدلیں"
                                AppLanguage.ENGLISH -> "Change Photo"
                            }
                        )
                    }
                    if (draftAvatar.isNotBlank()) {
                        TextButton(
                            onClick = {
                                AvatarStorageHelper.clearAvatar(context)
                                draftAvatar = ""
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("profile_remove_photo_btn")
                        ) {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "বাদ দিন"
                                    AppLanguage.URDU -> "ہٹائیں"
                                    AppLanguage.ENGLISH -> "Remove"
                                },
                                color = colors.mutedText
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it.take(40) },
                    singleLine = true,
                    label = {
                        Text(
                            when (language) {
                                AppLanguage.BANGLA -> "আপনার নাম"
                                AppLanguage.URDU -> "آپ کا نام"
                                AppLanguage.ENGLISH -> "Your Name"
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Edit, contentDescription = null, tint = colors.primaryAccent)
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

                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "নেক আমল ও অভিজ্ঞতার ধরন"
                        AppLanguage.URDU -> "نیک اعمال کا انتخاب"
                        AppLanguage.ENGLISH -> "Nayk Aamal & Mode"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.mutedText,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        UserGenderMode.MALE to (when (language) {
                            AppLanguage.BANGLA -> "পুরুষ (৭২)"
                            AppLanguage.URDU -> "مرد (۷۲)"
                            AppLanguage.ENGLISH -> "Brother (72)"
                        }),
                        UserGenderMode.FEMALE to (when (language) {
                            AppLanguage.BANGLA -> "মহিলা (৬৩)"
                            AppLanguage.URDU -> "خواتین (۶۳)"
                            AppLanguage.ENGLISH -> "Sister (63)"
                        })
                    ).forEach { (mode, lbl) ->
                        val selected = draftGender == mode
                        Surface(
                            onClick = { draftGender = mode },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(
                                1.2.dp,
                                if (selected) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("profile_gender_${mode.key}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (mode == UserGenderMode.MALE) Icons.Filled.Face else Icons.Filled.Face3,
                                    contentDescription = null,
                                    tint = if (selected) Color.White else colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = lbl,
                                    color = if (selected) Color.White else colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                // Google Cloud Account section
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val user = cloudSyncState.user
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (user != null) {
                            Icon(Icons.Filled.CloudDone, contentDescription = null, tint = colors.doneAccent)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.displayName.ifBlank { user.email },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = when (language) {
                                        AppLanguage.URDU -> "Google بیک اپ منسلک ہے"
                                        AppLanguage.ENGLISH -> "Google backup connected"
                                        AppLanguage.BANGLA -> "Google ব্যাকআপ যুক্ত আছে"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.doneAccent
                                )
                            }
                            TextButton(
                                onClick = onSignOutGoogleCloud,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_google_signout_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", tint = colors.mutedText, modifier = Modifier.size(18.dp))
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onSignInGoogleCloud(context) },
                                enabled = !cloudSyncState.isBusy,
                                shape = CircleShape,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("profile_google_signin_btn")
                            ) {
                                if (cloudSyncState.isBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                } else {
                                    Text(
                                        text = when (language) {
                                            AppLanguage.BANGLA -> "Google দিয়ে সাইন ইন করুন"
                                            AppLanguage.URDU -> "Google سے سائن ان کریں"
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

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("profile_cancel_btn")
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "বাতিল"
                                AppLanguage.URDU -> "منسوخ"
                                AppLanguage.ENGLISH -> "Cancel"
                            },
                            color = colors.mutedText
                        )
                    }
                    Button(
                        onClick = {
                            onSaveProfile(draftName.trim(), draftAvatar, draftGender)
                            onDismiss()
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primaryAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("profile_save_btn")
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "সংরক্ষণ করুন"
                                AppLanguage.URDU -> "محفوظ کریں"
                                AppLanguage.ENGLISH -> "Save Profile"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
