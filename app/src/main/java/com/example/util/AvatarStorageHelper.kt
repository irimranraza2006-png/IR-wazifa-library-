package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalLiquidGlassColors
import java.io.File
import java.io.FileOutputStream

object AvatarStorageHelper {
    private const val AVATAR_FILE_NAME = "profile_avatar.jpg"
    private const val TARGET_SIZE_PX = 256

    fun saveAvatarFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            } ?: return null

            val side = minOf(raw.width, raw.height).coerceAtLeast(1)
            val startX = ((raw.width - side) / 2).coerceAtLeast(0)
            val startY = ((raw.height - side) / 2).coerceAtLeast(0)
            val cropped = Bitmap.createBitmap(raw, startX, startY, side, side)
            val scaled = if (side != TARGET_SIZE_PX) {
                Bitmap.createScaledBitmap(cropped, TARGET_SIZE_PX, TARGET_SIZE_PX, true)
            } else {
                cropped
            }

            val dest = File(context.filesDir, AVATAR_FILE_NAME)
            FileOutputStream(dest).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, out)
            }
            if (scaled !== cropped) scaled.recycle()
            if (cropped !== raw) cropped.recycle()
            raw.recycle()
            dest.absolutePath
        }.getOrNull()
    }

    fun clearAvatar(context: Context) {
        runCatching {
            val dest = File(context.filesDir, AVATAR_FILE_NAME)
            if (dest.exists()) dest.delete()
        }
    }

    fun loadBitmap(path: String): Bitmap? {
        if (path.isBlank()) return null
        return runCatching {
            val f = File(path)
            if (f.exists() && f.isFile) BitmapFactory.decodeFile(f.absolutePath) else null
        }.getOrNull()
    }
}

@Composable
fun UserAvatarCircle(
    avatarPath: String,
    displayName: String,
    size: Dp = 40.dp,
    borderColor: Color? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val resolvedBorder = borderColor ?: colors.primaryAccent.copy(alpha = 0.42f)
    val lastModified = remember(avatarPath) {
        if (avatarPath.isBlank()) 0L else runCatching { File(avatarPath).lastModified() }.getOrDefault(0L)
    }
    val bitmap = remember(avatarPath, lastModified) {
        AvatarStorageHelper.loadBitmap(avatarPath)
    }
    val initial = remember(displayName) {
        displayName.trim().firstOrNull()?.uppercaseChar()?.toString().orEmpty()
    }

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
        border = BorderStroke(1.2.dp, resolvedBorder)
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = if (displayName.isNotBlank()) "$displayName avatar" else "User avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else if (initial.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = (size.value * 0.42f).sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.primaryAccent
                )
            }
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "User profile",
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(size * 0.56f)
                )
            }
        }
    }
}
