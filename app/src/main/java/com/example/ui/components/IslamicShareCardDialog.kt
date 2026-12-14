package com.example.ui.components

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.IslamicShareCardGenerator
import com.example.util.ShareCardTheme

data class ShareCardPayload(
    val title: String,
    val arabic: String,
    val body: String,
    val source: String
)

@Composable
fun IslamicShareCardDialog(
    payload: ShareCardPayload,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit = {}
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val context = LocalContext.current

    var selectedTheme by remember { mutableStateOf(ShareCardTheme.EMERALD_MOSQUE) }

    val previewBitmap: Bitmap = remember(payload, selectedTheme) {
        IslamicShareCardGenerator.renderCardBitmap(
            title = payload.title,
            arabic = payload.arabic,
            body = payload.body,
            source = payload.source,
            theme = selectedTheme
        )
    }
    DisposableEffect(previewBitmap) {
        onDispose {
            if (!previewBitmap.isRecycled) previewBitmap.recycle()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Image,
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "ইসলামিক শেয়ার কার্ড"
                        AppLanguage.URDU -> "اسلامی شیئر کارڈ"
                        AppLanguage.ENGLISH -> "Islamic Share Card"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    bitmap = previewBitmap.asImageBitmap(),
                    contentDescription = payload.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1080f / 1350f)
                        .clip(RoundedCornerShape(16.dp))
                        .testTag("share_card_preview_img")
                )

                // Theme selector pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShareCardTheme.entries.forEach { theme ->
                        val active = theme == selectedTheme
                        Surface(
                            onClick = { selectedTheme = theme },
                            shape = CircleShape,
                            color = if (active) colors.primaryAccent else colors.glassSurfaceStrong,
                            border = BorderStroke(
                                1.dp,
                                if (active) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = theme.label(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color.White else colors.titleText,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val res = IslamicShareCardGenerator.shareCardImage(
                        context = context,
                        title = payload.title,
                        arabic = payload.arabic,
                        body = payload.body,
                        source = payload.source,
                        theme = selectedTheme
                    )
                    res.onFailure {
                        onShowMessage(
                            when (lang) {
                                AppLanguage.BANGLA -> "ছবি শেয়ার করা যায়নি"
                                AppLanguage.URDU -> "تصویر شیئر نہیں ہو سکی"
                                AppLanguage.ENGLISH -> "Could not share card image"
                            }
                        )
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("share_card_image_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = when (lang) {
                        AppLanguage.BANGLA -> "ছবি শেয়ার"
                        AppLanguage.URDU -> "تصویر شیئر"
                        AppLanguage.ENGLISH -> "Share Image"
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(
                    onClick = {
                        val plain = buildString {
                            append(payload.title)
                            if (payload.arabic.isNotBlank()) append("\n\n").append(payload.arabic)
                            if (payload.body.isNotBlank()) append("\n\n").append(payload.body)
                            if (payload.source.isNotBlank()) append("\n\n— ").append(payload.source)
                            append("\n(IR Wazifa Library)")
                        }
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, plain)
                        }
                        context.startActivity(Intent.createChooser(intent, payload.title))
                        onDismiss()
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("share_card_text_btn")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "টেক্সট"
                            AppLanguage.URDU -> "متن"
                            AppLanguage.ENGLISH -> "Text"
                        }
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text(
                        text = when (lang) {
                            AppLanguage.BANGLA -> "বাতিল"
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Close"
                        }
                    )
                }
            }
        }
    )
}
