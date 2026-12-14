package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.model.AppLanguage
import java.io.File
import java.io.FileOutputStream

enum class ShareCardTheme(
    val key: String,
    val labelBn: String,
    val labelUr: String,
    val labelEn: String,
    val bgTop: Int,
    val bgBottom: Int,
    val accentGold: Int,
    val titleColor: Int,
    val arabicColor: Int,
    val bodyColor: Int,
    val cardInnerBg: Int
) {
    EMERALD_MOSQUE(
        key = "emerald",
        labelBn = "মসজিদ সবুজ",
        labelUr = "مسجد سبز",
        labelEn = "Emerald Mosque",
        bgTop = Color.parseColor("#0B3D2E"),
        bgBottom = Color.parseColor("#06231B"),
        accentGold = Color.parseColor("#E5B95C"),
        titleColor = Color.parseColor("#FFF8E7"),
        arabicColor = Color.parseColor("#FFE7A8"),
        bodyColor = Color.parseColor("#E8F5EF"),
        cardInnerBg = Color.parseColor("#1AFFFFFF")
    ),
    ROYAL_MIDNIGHT(
        key = "midnight",
        labelBn = "রয়েল নাইট",
        labelUr = "شاہی رات",
        labelEn = "Royal Midnight",
        bgTop = Color.parseColor("#111F38"),
        bgBottom = Color.parseColor("#0A1020"),
        accentGold = Color.parseColor("#D9B25F"),
        titleColor = Color.parseColor("#F5F7FA"),
        arabicColor = Color.parseColor("#FFE49E"),
        bodyColor = Color.parseColor("#DCE6F5"),
        cardInnerBg = Color.parseColor("#18FFFFFF")
    ),
    WARM_PARCHMENT(
        key = "parchment",
        labelBn = "সোনালি কাগজ",
        labelUr = "سنہری کاغذ",
        labelEn = "Warm Parchment",
        bgTop = Color.parseColor("#FAF3E3"),
        bgBottom = Color.parseColor("#EFE2C6"),
        accentGold = Color.parseColor("#9C7021"),
        titleColor = Color.parseColor("#1D332B"),
        arabicColor = Color.parseColor("#0D4A36"),
        bodyColor = Color.parseColor("#313B37"),
        cardInnerBg = Color.parseColor("#88FFFFFF")
    );

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> labelBn
        AppLanguage.URDU -> labelUr
        AppLanguage.ENGLISH -> labelEn
    }
}

object IslamicShareCardGenerator {

    fun renderCardBitmap(
        title: String,
        arabic: String,
        body: String,
        source: String,
        theme: ShareCardTheme
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Background gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                theme.bgTop, theme.bgBottom,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Ornamental double Islamic border
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            style = Paint.Style.STROKE
            strokeWidth = 4f
            alpha = 185
        }
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            style = Paint.Style.STROKE
            strokeWidth = 2f
            alpha = 115
        }
        canvas.drawRoundRect(RectF(36f, 36f, width - 36f, height - 36f), 42f, 42f, outerBorder)
        canvas.drawRoundRect(RectF(54f, 54f, width - 54f, height - 54f), 32f, 32f, innerBorder)

        // Decorative corner diamonds
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            alpha = 200
        }
        listOf(
            54f to 54f,
            (width - 54f) to 54f,
            54f to (height - 54f),
            (width - 54f) to (height - 54f)
        ).forEach { (cx, cy) ->
            canvas.drawCircle(cx, cy, 8f, dotPaint)
        }

        val contentLeft = 96f
        val contentWidth = width - 192
        var cursorY = 108f

        // 3. Bismillah header
        val bismillahPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            textSize = 42f
            typeface = Typeface.SERIF
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", width / 2f, cursorY + 34f, bismillahPaint)
        cursorY += 74f

        // Subtle gold divider line
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            strokeWidth = 2.5f
            alpha = 140
        }
        canvas.drawLine(width * 0.28f, cursorY, width * 0.72f, cursorY, dividerPaint)
        cursorY += 38f

        // 4. Title
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.titleColor
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val titleLayout = buildStaticLayout(title.trim().take(120), titlePaint, contentWidth, Layout.Alignment.ALIGN_CENTER, 3)
        canvas.save()
        canvas.translate(contentLeft, cursorY)
        titleLayout.draw(canvas)
        canvas.restore()
        cursorY += titleLayout.height + 34f

        // 5. Arabic box (if present)
        val cleanArabic = arabic.trim()
        if (cleanArabic.isNotBlank()) {
            val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.arabicColor
                textSize = if (cleanArabic.length > 180) 44f else 54f
                typeface = Typeface.SERIF
            }
            val arabicLayout = buildStaticLayout(
                cleanArabic.take(420),
                arabicPaint,
                contentWidth - 64,
                Layout.Alignment.ALIGN_CENTER,
                6
            )
            val boxHeight = arabicLayout.height + 56f
            val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.cardInnerBg
            }
            canvas.drawRoundRect(
                RectF(contentLeft, cursorY, width - contentLeft, cursorY + boxHeight),
                28f, 28f, boxPaint
            )
            canvas.drawRoundRect(
                RectF(contentLeft, cursorY, width - contentLeft, cursorY + boxHeight),
                28f, 28f, innerBorder
            )
            canvas.save()
            canvas.translate(contentLeft + 32f, cursorY + 28f)
            arabicLayout.draw(canvas)
            canvas.restore()
            cursorY += boxHeight + 34f
        }

        // 6. Body / translation text fitting cleanly above footer
        val footerTop = height - 180f
        val availableBodyHeight = (footerTop - cursorY - 24f).coerceAtLeast(120f)
        val cleanBody = body.trim().replace(Regex("\\s+"), " ")
        if (cleanBody.isNotBlank()) {
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.bodyColor
                textSize = when {
                    cleanBody.length > 360 -> 30f
                    cleanBody.length > 200 -> 34f
                    else -> 38f
                }
                typeface = Typeface.DEFAULT
            }
            val maxLines = (availableBodyHeight / (bodyPaint.textSize * 1.45f)).toInt().coerceIn(3, 12)
            val truncatedBody = if (cleanBody.length > 520) cleanBody.take(517) + "..." else cleanBody
            val bodyLayout = buildStaticLayout(truncatedBody, bodyPaint, contentWidth, Layout.Alignment.ALIGN_CENTER, maxLines)
            canvas.save()
            canvas.translate(contentLeft, cursorY)
            bodyLayout.draw(canvas)
            canvas.restore()
        }

        // 7. Source & Brand Watermark Footer
        canvas.drawLine(width * 0.22f, footerTop, width * 0.78f, footerTop, dividerPaint)

        if (source.isNotBlank()) {
            val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentGold
                textSize = 27f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(source.trim().take(65), width / 2f, footerTop + 46f, sourcePaint)
        }

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.titleColor
            textSize = 30f
            alpha = 210
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✦  IR Wazifa Library  ✦", width / 2f, footerTop + 98f, brandPaint)

        return bitmap
    }

    fun shareCardImage(
        context: Context,
        title: String,
        arabic: String,
        body: String,
        source: String,
        theme: ShareCardTheme
    ): Result<Unit> = runCatching {
        val bitmap = renderCardBitmap(title, arabic, body, source, theme)
        val cacheDir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        // Clean previous temp files to avoid cache growth
        cacheDir.listFiles()?.forEach { runCatching { it.delete() } }
        val file = File(cacheDir, "ir_wazifa_card_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$title\n— IR Wazifa Library")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, title))
    }

    private fun buildStaticLayout(
        text: String,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment,
        maxLines: Int
    ): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width.coerceAtLeast(100))
            .setAlignment(alignment)
            .setLineSpacing(8f, 1.15f)
            .setMaxLines(maxLines)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()
    }
}
