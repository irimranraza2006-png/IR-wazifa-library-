package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.UserGenderMode
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

object AvatarStorageHelper {
    private const val TAG = "AvatarStorageHelper"
    private const val AVATAR_FILE_NAME = "profile_avatar.jpg"
    private const val TARGET_SIZE_PX = 512
    private const val MAX_DECODE_DIM = 1280

    fun decodeOrientedBitmap(context: Context, uri: Uri, maxDim: Int = MAX_DECODE_DIM): Bitmap? {
        return runCatching {
            val orientation = readExifOrientation(context, uri)

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val origW = boundsOpts.outWidth
            val origH = boundsOpts.outHeight
            if (origW <= 0 || origH <= 0) return null

            var sampleSize = 1
            while ((origW / sampleSize) > maxDim * 2 || (origH / sampleSize) > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    matrix.postRotate(90f)
                    matrix.postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    matrix.postRotate(270f)
                    matrix.postScale(-1f, 1f)
                }
                else -> Unit
            }

            if (matrix.isIdentity) {
                decoded
            } else {
                val transformed = Bitmap.createBitmap(
                    decoded,
                    0,
                    0,
                    decoded.width,
                    decoded.height,
                    matrix,
                    true
                )
                if (transformed !== decoded) decoded.recycle()
                transformed
            }
        }.onFailure { Log.w(TAG, "Failed to decode oriented avatar bitmap", it) }.getOrNull()
    }

    private fun readExifOrientation(context: Context, uri: Uri): Int {
        return runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
            } ?: ExifInterface.ORIENTATION_NORMAL
        }.onFailure { Log.w(TAG, "Failed to read EXIF orientation", it) }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    }

    fun rotateBitmap90(source: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    /**
     * Crops the square center viewport from [source] taking user [zoom] (>= 1f) and pan offsets
     * ([offsetXPx], [offsetYPx] measured relative to [viewportPx]) and saves as upright 512x512 JPEG.
     */
    fun saveCroppedAvatar(
        context: Context,
        source: Bitmap,
        zoom: Float,
        offsetXPx: Float,
        offsetYPx: Float,
        viewportPx: Float
    ): String? {
        return runCatching {
            val safeViewport = viewportPx.coerceAtLeast(1f)
            val out = Bitmap.createBitmap(TARGET_SIZE_PX, TARGET_SIZE_PX, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            canvas.drawColor(android.graphics.Color.BLACK)

            val srcW = source.width.toFloat().coerceAtLeast(1f)
            val srcH = source.height.toFloat().coerceAtLeast(1f)
            val baseScale = max(safeViewport / srcW, safeViewport / srcH)
            val totalScale = baseScale * zoom.coerceIn(1f, 5f)
            val exportRatio = TARGET_SIZE_PX.toFloat() / safeViewport

            val matrix = Matrix().apply {
                postTranslate(-srcW / 2f, -srcH / 2f)
                postScale(totalScale * exportRatio, totalScale * exportRatio)
                postTranslate(
                    TARGET_SIZE_PX / 2f + offsetXPx * exportRatio,
                    TARGET_SIZE_PX / 2f + offsetYPx * exportRatio
                )
            }

            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(source, matrix, paint)

            val dest = File(context.filesDir, AVATAR_FILE_NAME)
            FileOutputStream(dest).use { stream ->
                out.compress(Bitmap.CompressFormat.JPEG, 90, stream)
            }
            out.recycle()
            dest.absolutePath
        }.onFailure { Log.w(TAG, "Failed to save cropped avatar", it) }.getOrNull()
    }

    fun saveAvatarFromUri(context: Context, uri: Uri): String? {
        return runCatching {
            val upright = decodeOrientedBitmap(context, uri) ?: return null
            val side = min(upright.width, upright.height).coerceAtLeast(1)
            val startX = ((upright.width - side) / 2).coerceAtLeast(0)
            val startY = ((upright.height - side) / 2).coerceAtLeast(0)
            val cropped = Bitmap.createBitmap(upright, startX, startY, side, side)
            val scaled = if (side != TARGET_SIZE_PX) {
                Bitmap.createScaledBitmap(cropped, TARGET_SIZE_PX, TARGET_SIZE_PX, true)
            } else {
                cropped
            }

            val dest = File(context.filesDir, AVATAR_FILE_NAME)
            FileOutputStream(dest).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            if (scaled !== cropped) scaled.recycle()
            if (cropped !== upright) cropped.recycle()
            upright.recycle()
            dest.absolutePath
        }.onFailure { Log.w(TAG, "Failed to save avatar from URI", it) }.getOrNull()
    }

    fun clearAvatar(context: Context) {
        runCatching {
            val dest = File(context.filesDir, AVATAR_FILE_NAME)
            if (dest.exists()) dest.delete()
        }.onFailure { Log.w(TAG, "Failed to delete avatar file", it) }
    }

    fun loadBitmap(path: String): Bitmap? {
        if (path.isBlank()) return null
        return runCatching {
            val f = File(path)
            if (f.exists() && f.isFile) BitmapFactory.decodeFile(f.absolutePath) else null
        }.onFailure { Log.w(TAG, "Failed to load avatar bitmap", it) }.getOrNull()
    }

    fun saveAvatarFromUrl(context: Context, urlString: String): String? {
        val clean = urlString.trim()
        if (clean.isBlank() || !clean.startsWith("http")) return null
        return runCatching {
            val conn = java.net.URL(clean).openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 7000
            conn.readTimeout = 7000
            conn.instanceFollowRedirects = true
            conn.doInput = true
            conn.connect()
            val bytes = conn.inputStream.use { stream -> stream.readBytes() }
            conn.disconnect()
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= TARGET_SIZE_PX && bounds.outHeight / (sample * 2) >= TARGET_SIZE_PX) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts) ?: return null
            val side = minOf(bmp.width, bmp.height).coerceAtLeast(1)
            val left = ((bmp.width - side) / 2).coerceAtLeast(0)
            val top = ((bmp.height - side) / 2).coerceAtLeast(0)
            val square = Bitmap.createBitmap(bmp, left, top, side, side)
            if (square !== bmp) bmp.recycle()
            val scaled = if (side != TARGET_SIZE_PX) {
                val s = Bitmap.createScaledBitmap(square, TARGET_SIZE_PX, TARGET_SIZE_PX, true)
                if (s !== square) square.recycle()
                s
            } else {
                square
            }
            val dest = File(context.filesDir, AVATAR_FILE_NAME)
            FileOutputStream(dest).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 90, out)
            }
            if (scaled !== square) scaled.recycle()
            if (square !== bmp) square.recycle()
            bmp.recycle()
            dest.absolutePath
        }.onFailure { Log.w(TAG, "Failed to download/save avatar from URL", it) }.getOrNull()
    }
}

@Composable
fun UserAvatarCircle(
    avatarPath: String,
    displayName: String,
    size: Dp = 40.dp,
    borderColor: Color? = null,
    genderMode: UserGenderMode? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val effectiveGender = genderMode ?: LocalAppSettings.current.userGenderMode
    val resolvedBorder = borderColor ?: colors.primaryAccent.copy(alpha = 0.42f)
    val lastModified = remember(avatarPath) {
        if (avatarPath.isBlank()) 0L else runCatching { File(avatarPath).lastModified() }
            .onFailure { Log.w("AvatarStorageHelper", "Failed to read avatar lastModified", it) }
            .getOrDefault(0L)
    }
    val bitmap = remember(avatarPath, lastModified) {
        AvatarStorageHelper.loadBitmap(avatarPath)
    }
    val defaultDrawableRes = if (effectiveGender == UserGenderMode.FEMALE) {
        R.drawable.img_avatar_female
    } else {
        R.drawable.img_avatar_male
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
        } else {
            Image(
                painter = painterResource(id = defaultDrawableRes),
                contentDescription = if (displayName.isNotBlank()) "$displayName avatar" else "Default modest avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}
