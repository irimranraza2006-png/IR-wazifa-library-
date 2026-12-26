package com.example.ui.components

import com.example.ui.theme.contrastOnAccent

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateLeft
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.AvatarStorageHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max

@Composable
fun ImageCropRotateDialog(
    imageUri: Uri,
    language: AppLanguage,
    onCroppedSaved: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember(imageUri) { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember(imageUri) { mutableStateOf(true) }
    var isSaving by remember { mutableStateOf(false) }

    var zoom by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    var offsetY by remember { mutableFloatStateOf(0f) }
    var viewportPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(imageUri) {
        isLoading = true
        val decoded = withContext(Dispatchers.IO) {
            AvatarStorageHelper.decodeOrientedBitmap(context, imageUri)
        }
        sourceBitmap = decoded
        isLoading = false
        if (decoded == null) {
            onDismiss()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            sourceBitmap?.let { bmp ->
                if (!bmp.isRecycled) bmp.recycle()
            }
        }
    }

    fun clampOffsets(bmp: Bitmap, z: Float, dx: Float, dy: Float, vp: Float): Pair<Float, Float> {
        if (vp <= 0f) return dx to dy
        val srcW = bmp.width.toFloat().coerceAtLeast(1f)
        val srcH = bmp.height.toFloat().coerceAtLeast(1f)
        val baseScale = max(vp / srcW, vp / srcH)
        val drawnW = srcW * baseScale * z
        val drawnH = srcH * baseScale * z
        val maxDx = ((drawnW - vp) / 2f).coerceAtLeast(0f)
        val maxDy = ((drawnH - vp) / 2f).coerceAtLeast(0f)
        return dx.coerceIn(-maxDx, maxDx) to dy.coerceIn(-maxDy, maxDy)
    }

    fun rotateBy(degrees: Float) {
        val current = sourceBitmap ?: return
        val rotated = AvatarStorageHelper.rotateBitmap90(current, degrees)
        if (rotated !== current && !current.isRecycled) {
            current.recycle()
        }
        sourceBitmap = rotated
        zoom = 1f
        offsetX = 0f
        offsetY = 0f
    }

    Dialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LiquidGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("image_crop_rotate_dialog"),
            cornerRadius = 26.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.40f),
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when (language) {
                            AppLanguage.BANGLA -> "ছবি ক্রপ ও ঘোরান"
                            AppLanguage.URDU -> "تصویر کراپ اور گھمائیں"
                            AppLanguage.ENGLISH -> "Crop & Rotate Photo"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        modifier = Modifier.testTag("crop_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close",
                            tint = colors.mutedText
                        )
                    }
                }

                // Interactive circular crop viewport
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF0A101D))
                        .onSizeChanged { viewportPx = it.width.toFloat() }
                        .pointerInput(sourceBitmap) {
                            detectTapGestures(
                                onDoubleTap = {
                                    val bmp = sourceBitmap ?: return@detectTapGestures
                                    val nextZoom = if (zoom > 1.3f) 1f else 2.2f
                                    val (cx, cy) = clampOffsets(bmp, nextZoom, offsetX, offsetY, viewportPx)
                                    zoom = nextZoom
                                    offsetX = if (nextZoom == 1f) 0f else cx
                                    offsetY = if (nextZoom == 1f) 0f else cy
                                }
                            )
                        }
                        .pointerInput(sourceBitmap) {
                            detectTransformGestures { _, pan, gestureZoom, _ ->
                                val bmp = sourceBitmap ?: return@detectTransformGestures
                                val nextZoom = (zoom * gestureZoom).coerceIn(1f, 4f)
                                val (cx, cy) = clampOffsets(
                                    bmp = bmp,
                                    z = nextZoom,
                                    dx = offsetX + pan.x,
                                    dy = offsetY + pan.y,
                                    vp = viewportPx
                                )
                                zoom = nextZoom
                                offsetX = cx
                                offsetY = cy
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val bmp = sourceBitmap
                    if (isLoading || bmp == null) {
                        CircularProgressIndicator(color = colors.primaryAccent)
                    } else {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Crop preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = zoom
                                    scaleY = zoom
                                    translationX = offsetX
                                    translationY = offsetY
                                }
                        )
                        // Dimmed outer mask + crisp circle crop guide + cardinal tick marks
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val radius = size.minDimension / 2f
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val circlePath = Path().apply {
                                addOval(
                                    Rect(
                                        left = center.x - radius,
                                        top = center.y - radius,
                                        right = center.x + radius,
                                        bottom = center.y + radius
                                    )
                                )
                            }
                            clipPath(circlePath, clipOp = ClipOp.Difference) {
                                drawRect(color = Color.Black.copy(alpha = 0.60f))
                            }
                            drawCircle(
                                color = Color.White.copy(alpha = 0.92f),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 2.dp.toPx())
                            )
                            val tickLen = 8.dp.toPx()
                            val strokeW = 1.6.dp.toPx()
                            // Cardinal alignment ticks
                            drawLine(Color.White.copy(alpha = 0.72f), Offset(center.x, center.y - radius), Offset(center.x, center.y - radius + tickLen), strokeW)
                            drawLine(Color.White.copy(alpha = 0.72f), Offset(center.x, center.y + radius - tickLen), Offset(center.x, center.y + radius), strokeW)
                            drawLine(Color.White.copy(alpha = 0.72f), Offset(center.x - radius, center.y), Offset(center.x - radius + tickLen, center.y), strokeW)
                            drawLine(Color.White.copy(alpha = 0.72f), Offset(center.x + radius - tickLen, center.y), Offset(center.x + radius, center.y), strokeW)
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.56f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = String.format(java.util.Locale.US, "%.1fx", zoom),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Text(
                    text = when (language) {
                        AppLanguage.BANGLA -> "টেনে ঠিক করুন, পিঞ্চ বা ডাবল-ট্যাপ করে জুম করুন"
                        AppLanguage.URDU -> "گھسیٹ کر درست کریں، پنچ یا ڈبل ٹیپ سے زوم کریں"
                        AppLanguage.ENGLISH -> "Drag to frame, pinch or double-tap to zoom"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.mutedText
                )

                // Zoom Slider + Rotate Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.glassSurface,
                        border = BorderStroke(0.8.dp, colors.glassBorder)
                    ) {
                        IconButton(
                            onClick = { rotateBy(-90f) },
                            enabled = !isLoading && !isSaving,
                            modifier = Modifier.testTag("crop_rotate_left_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.RotateLeft,
                                contentDescription = "Rotate left 90 degrees",
                                tint = colors.primaryAccent
                            )
                        }
                    }

                    Slider(
                        value = zoom,
                        onValueChange = { nextZoom ->
                            val bmp = sourceBitmap
                            zoom = nextZoom
                            if (bmp != null) {
                                val (cx, cy) = clampOffsets(bmp, nextZoom, offsetX, offsetY, viewportPx)
                                offsetX = cx
                                offsetY = cy
                            }
                        },
                        valueRange = 1f..4f,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.primaryAccent,
                            activeTrackColor = colors.primaryAccent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("crop_zoom_slider")
                    )

                    Surface(
                        shape = CircleShape,
                        color = colors.glassSurface,
                        border = BorderStroke(0.8.dp, colors.glassBorder)
                    ) {
                        IconButton(
                            onClick = { rotateBy(90f) },
                            enabled = !isLoading && !isSaving,
                            modifier = Modifier.testTag("crop_rotate_right_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.RotateRight,
                                contentDescription = "Rotate right 90 degrees",
                                tint = colors.primaryAccent
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = colors.glassSurface,
                        border = BorderStroke(0.8.dp, colors.glassBorder)
                    ) {
                        IconButton(
                            onClick = {
                                zoom = 1f
                                offsetX = 0f
                                offsetY = 0f
                            },
                            enabled = !isLoading && !isSaving,
                            modifier = Modifier.testTag("crop_reset_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Reset crop",
                                tint = colors.mutedText
                            )
                        }
                    }
                }

                // Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        enabled = !isSaving,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("crop_cancel_btn")
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "বাতিল"
                                AppLanguage.URDU -> "منسوخ"
                                AppLanguage.ENGLISH -> "Cancel"
                            },
                            color = colors.titleText
                        )
                    }
                    Button(
                        onClick = {
                            val bmp = sourceBitmap ?: return@Button
                            isSaving = true
                            scope.launch {
                                val savedPath = withContext(Dispatchers.IO) {
                                    AvatarStorageHelper.saveCroppedAvatar(
                                        context = context,
                                        source = bmp,
                                        zoom = zoom,
                                        offsetXPx = offsetX,
                                        offsetYPx = offsetY,
                                        viewportPx = viewportPx
                                    )
                                }
                                isSaving = false
                                if (savedPath != null) {
                                    onCroppedSaved(savedPath)
                                } else {
                                    onDismiss()
                                }
                            }
                        },
                        enabled = !isLoading && !isSaving && sourceBitmap != null,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("crop_save_btn")
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                color = colors.primaryAccent.contrastOnAccent(),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                tint = colors.primaryAccent.contrastOnAccent(),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "ক্রপ ও সেভ"
                                    AppLanguage.URDU -> "کراپ اور محفوظ"
                                    AppLanguage.ENGLISH -> "Save Crop"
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
