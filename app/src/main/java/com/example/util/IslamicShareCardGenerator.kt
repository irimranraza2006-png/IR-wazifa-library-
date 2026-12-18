package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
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
        labelEn = "Emerald",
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
        labelEn = "Midnight",
        bgTop = Color.parseColor("#10203B"),
        bgBottom = Color.parseColor("#091122"),
        accentGold = Color.parseColor("#E2BC64"),
        titleColor = Color.parseColor("#F8FAFC"),
        arabicColor = Color.parseColor("#FFE49E"),
        bodyColor = Color.parseColor("#DCE6F5"),
        cardInnerBg = Color.parseColor("#1AFFFFFF")
    ),
    WARM_PARCHMENT(
        key = "parchment",
        labelBn = "সোনালি কাগজ",
        labelUr = "سنہری کاغذ",
        labelEn = "Parchment",
        bgTop = Color.parseColor("#FAF3E3"),
        bgBottom = Color.parseColor("#ECE0C3"),
        accentGold = Color.parseColor("#9C7021"),
        titleColor = Color.parseColor("#1D332B"),
        arabicColor = Color.parseColor("#0D4A36"),
        bodyColor = Color.parseColor("#2E3834"),
        cardInnerBg = Color.parseColor("#94FFFFFF")
    ),
    MADINAH_ROSE(
        key = "madinah_rose",
        labelBn = "মদীনা গোলাপি",
        labelUr = "مدینہ گلابی",
        labelEn = "Madinah Rose",
        bgTop = Color.parseColor("#47172C"),
        bgBottom = Color.parseColor("#240A16"),
        accentGold = Color.parseColor("#F0C56E"),
        titleColor = Color.parseColor("#FFF5F8"),
        arabicColor = Color.parseColor("#FFE3B0"),
        bodyColor = Color.parseColor("#FCE8EF"),
        cardInnerBg = Color.parseColor("#1CFFFFFF")
    ),
    TURQUOISE_DOME(
        key = "turquoise_dome",
        labelBn = "নীল গম্বুজ",
        labelUr = "نیلا گنبد",
        labelEn = "Turquoise",
        bgTop = Color.parseColor("#0A3B49"),
        bgBottom = Color.parseColor("#05222C"),
        accentGold = Color.parseColor("#F2CA6B"),
        titleColor = Color.parseColor("#F0FDFA"),
        arabicColor = Color.parseColor("#FDE68A"),
        bodyColor = Color.parseColor("#CCFBF1"),
        cardInnerBg = Color.parseColor("#1BFFFFFF")
    ),
    PURE_IVORY(
        key = "pure_ivory",
        labelBn = "শুভ্র মিনহাজ",
        labelUr = "سفید نور",
        labelEn = "Pure Ivory",
        bgTop = Color.parseColor("#FFFFFF"),
        bgBottom = Color.parseColor("#F0F4F8"),
        accentGold = Color.parseColor("#0E6E52"),
        titleColor = Color.parseColor("#0F172A"),
        arabicColor = Color.parseColor("#064E3B"),
        bodyColor = Color.parseColor("#334155"),
        cardInnerBg = Color.parseColor("#140E6E52")
    );

    fun label(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> labelBn
        AppLanguage.URDU -> labelUr
        AppLanguage.ENGLISH -> labelEn
    }
}

enum class ShareCardFontPreset(
    val key: String,
    val labelBn: String,
    val labelEn: String,
    val bodyFontRes: Int,
    val boldFontRes: Int
) {
    HIND_SILIGURI(
        key = "hind_siliguri",
        labelBn = "হিন্দ শিলিগুড়ি",
        labelEn = "Hind Siliguri",
        bodyFontRes = R.font.hind_siliguri,
        boldFontRes = R.font.hind_siliguri_bold
    ),
    NOTO_SERIF(
        key = "noto_serif",
        labelBn = "ক্লাসিক সেরিফ",
        labelEn = "Noto Serif",
        bodyFontRes = R.font.noto_serif_bengali,
        boldFontRes = R.font.noto_serif_bengali_bold
    ),
    TIRO_BANGLA(
        key = "tiro_bangla",
        labelBn = "টিরো সাহিত্যিক",
        labelEn = "Tiro Bangla",
        bodyFontRes = R.font.tiro_bangla,
        boldFontRes = R.font.tiro_bangla
    ),
    BALOO_DA(
        key = "baloo_da",
        labelBn = "আধুনিক রাউন্ড",
        labelEn = "Baloo Da",
        bodyFontRes = R.font.baloo_da_2,
        boldFontRes = R.font.baloo_da_2_bold
    ),
    GALADA(
        key = "galada",
        labelBn = "ক্যালিগ্রাফি",
        labelEn = "Calligraphy",
        bodyFontRes = R.font.galada,
        boldFontRes = R.font.galada
    )
}

enum class ShareCardAspectRatio(
    val key: String,
    val labelBn: String,
    val labelEn: String,
    val widthPx: Int,
    val heightPx: Int
) {
    PORTRAIT_4_5(
        key = "4_5",
        labelBn = "৪:৫ ফেসবুক",
        labelEn = "4:5 Post",
        widthPx = 1080,
        heightPx = 1350
    ),
    SQUARE_1_1(
        key = "1_1",
        labelBn = "১:১ ইনস্টাগ্রাম",
        labelEn = "1:1 Square",
        widthPx = 1080,
        heightPx = 1080
    ),
    STORY_9_16(
        key = "9_16",
        labelBn = "৯:১৬ রিল/স্টোরি",
        labelEn = "9:16 Story/Reel",
        widthPx = 1080,
        heightPx = 1920
    )
}

enum class SocialShareTarget(
    val labelBn: String,
    val labelEn: String,
    val packages: List<String>
) {
    WHATSAPP(
        labelBn = "হোয়াটসঅ্যাপ",
        labelEn = "WhatsApp",
        packages = listOf("com.whatsapp", "com.whatsapp.w4b")
    ),
    FACEBOOK(
        labelBn = "ফেসবুক",
        labelEn = "Facebook",
        packages = listOf("com.facebook.katana", "com.facebook.lite")
    ),
    MESSENGER(
        labelBn = "মেসেঞ্জার",
        labelEn = "Messenger",
        packages = listOf("com.facebook.orca")
    ),
    INSTAGRAM(
        labelBn = "ইনস্টাগ্রাম",
        labelEn = "Instagram",
        packages = listOf("com.instagram.android")
    ),
    TIKTOK(
        labelBn = "টিকটক",
        labelEn = "TikTok",
        packages = listOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")
    ),
    YOUTUBE(
        labelBn = "ইউটিউব",
        labelEn = "YouTube",
        packages = listOf("com.google.android.youtube")
    ),
    SYSTEM(
        labelBn = "অন্যান্য",
        labelEn = "More",
        packages = emptyList()
    )
}

object IslamicShareCardGenerator {

    fun renderCardBitmap(
        context: Context? = null,
        title: String,
        arabic: String,
        body: String,
        source: String,
        theme: ShareCardTheme,
        fontPreset: ShareCardFontPreset = ShareCardFontPreset.HIND_SILIGURI,
        aspectRatio: ShareCardAspectRatio = ShareCardAspectRatio.PORTRAIT_4_5,
        socialHandle: String = ""
    ): Bitmap {
        val width = aspectRatio.widthPx
        val height = aspectRatio.heightPx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bodyTypeface = loadFontOrDefault(context, fontPreset.bodyFontRes, Typeface.DEFAULT)
        val boldTypeface = loadFontOrDefault(context, fontPreset.boldFontRes, Typeface.create(Typeface.DEFAULT, Typeface.BOLD))
        val arabicTypeface = loadFontOrDefault(context, R.font.amiri_bold, Typeface.SERIF)

        // 1. Background gradient + subtle radial glow
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat() * 0.25f, height.toFloat(),
                theme.bgTop, theme.bgBottom,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                width * 0.5f, height * 0.14f, width * 0.55f,
                intArrayOf(
                    (theme.accentGold and 0x00FFFFFF) or 0x26000000,
                    Color.TRANSPARENT
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height * 0.55f, glowPaint)

        // 2. Ornamental double Islamic border
        val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            style = Paint.Style.STROKE
            strokeWidth = 4f
            alpha = 190
        }
        val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            style = Paint.Style.STROKE
            strokeWidth = 2f
            alpha = 115
        }
        canvas.drawRoundRect(RectF(36f, 36f, width - 36f, height - 36f), 42f, 42f, outerBorder)
        canvas.drawRoundRect(RectF(54f, 54f, width - 54f, height - 54f), 32f, 32f, innerBorder)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            alpha = 210
        }
        listOf(
            54f to 54f,
            (width - 54f) to 54f,
            54f to (height - 54f),
            (width - 54f) to (height - 54f)
        ).forEach { (cx, cy) ->
            canvas.drawCircle(cx, cy, 8f, dotPaint)
        }

        val isCompactSquare = aspectRatio == ShareCardAspectRatio.SQUARE_1_1
        val isTallStory = aspectRatio == ShareCardAspectRatio.STORY_9_16
        val contentLeft = 94f
        val contentWidth = width - 188
        var cursorY = when {
            isTallStory -> 185f
            isCompactSquare -> 86f
            else -> 108f
        }

        // 3. Bismillah header
        val bismillahPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            textSize = if (isCompactSquare) 38f else 43f
            typeface = arabicTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", width / 2f, cursorY + 34f, bismillahPaint)
        cursorY += if (isCompactSquare) 60f else 74f

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentGold
            strokeWidth = 2.5f
            alpha = 145
        }
        canvas.drawLine(width * 0.28f, cursorY, width * 0.72f, cursorY, dividerPaint)
        cursorY += if (isCompactSquare) 26f else 36f

        // 4. Title
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.titleColor
            textSize = when {
                isCompactSquare -> 39f
                isTallStory -> 48f
                else -> 44f
            }
            typeface = boldTypeface
        }
        val titleLayout = buildStaticLayout(title.trim().take(130), titlePaint, contentWidth, Layout.Alignment.ALIGN_CENTER, 3)
        canvas.save()
        canvas.translate(contentLeft, cursorY)
        titleLayout.draw(canvas)
        canvas.restore()
        cursorY += titleLayout.height + if (isCompactSquare) 22f else 32f

        // 5. Arabic box (if present)
        val cleanArabic = arabic.trim()
        if (cleanArabic.isNotBlank()) {
            val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.arabicColor
                textSize = when {
                    isCompactSquare && cleanArabic.length > 150 -> 38f
                    cleanArabic.length > 180 -> 44f
                    isTallStory -> 56f
                    else -> 52f
                }
                typeface = arabicTypeface
            }
            val arabicLayout = buildStaticLayout(
                cleanArabic.take(480),
                arabicPaint,
                contentWidth - 64,
                Layout.Alignment.ALIGN_CENTER,
                if (isTallStory) 8 else 5
            )
            val boxHeight = arabicLayout.height + 52f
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
            canvas.translate(contentLeft + 32f, cursorY + 26f)
            arabicLayout.draw(canvas)
            canvas.restore()
            cursorY += boxHeight + if (isCompactSquare) 22f else 32f
        }

        // 6. Body / translation text fitting cleanly above footer
        val footerHeight = if (socialHandle.trim().isNotBlank()) 228f else 182f
        val footerTop = height - footerHeight
        val availableBodyHeight = (footerTop - cursorY - 22f).coerceAtLeast(100f)
        val cleanBody = body.trim().replace(Regex("\\s+"), " ")
        if (cleanBody.isNotBlank()) {
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.bodyColor
                textSize = when {
                    isCompactSquare && cleanBody.length > 220 -> 28f
                    cleanBody.length > 380 -> 30f
                    cleanBody.length > 200 -> 34f
                    isTallStory -> 40f
                    else -> 38f
                }
                typeface = bodyTypeface
            }
            val maxLines = (availableBodyHeight / (bodyPaint.textSize * 1.42f)).toInt().coerceIn(3, 18)
            val truncatedBody = if (cleanBody.length > 680) cleanBody.take(677) + "..." else cleanBody
            val bodyLayout = buildStaticLayout(truncatedBody, bodyPaint, contentWidth, Layout.Alignment.ALIGN_CENTER, maxLines)
            canvas.save()
            canvas.translate(contentLeft, cursorY)
            bodyLayout.draw(canvas)
            canvas.restore()
        }

        // 7. Source, User Handle & Brand Watermark Footer
        canvas.drawLine(width * 0.22f, footerTop, width * 0.78f, footerTop, dividerPaint)

        var footerY = footerTop + 44f
        if (source.isNotBlank()) {
            val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentGold
                textSize = 26f
                typeface = bodyTypeface
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(source.trim().take(65), width / 2f, footerY, sourcePaint)
            footerY += 48f
        } else {
            footerY += 16f
        }

        val normalizedHandle = normalizeHandle(socialHandle)
        if (normalizedHandle.isNotBlank()) {
            val handlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.titleColor
                textSize = 31f
                typeface = boldTypeface
                textAlign = Paint.Align.CENTER
            }
            val pillTextWidth = handlePaint.measureText(normalizedHandle)
            val pillPadX = 36f
            val pillHalfW = (pillTextWidth / 2f + pillPadX).coerceAtMost(width * 0.42f)
            val pillRect = RectF(width / 2f - pillHalfW, footerY - 34f, width / 2f + pillHalfW, footerY + 14f)
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.cardInnerBg
            }
            canvas.drawRoundRect(pillRect, 26f, 26f, pillBg)
            canvas.drawRoundRect(pillRect, 26f, 26f, innerBorder)
            canvas.drawText(normalizedHandle, width / 2f, footerY, handlePaint)
            footerY += 50f
        }

        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.titleColor
            textSize = 28f
            alpha = 205
            typeface = boldTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✦  IR Wazifa Library  ✦", width / 2f, footerY, brandPaint)

        return bitmap
    }

    fun normalizeHandle(raw: String): String {
        val cleaned = raw.trim().replace("\n", " ").take(40)
        if (cleaned.isBlank()) return ""
        return if (cleaned.startsWith("@") || cleaned.contains("facebook.com", ignoreCase = true) || cleaned.contains("/")) {
            cleaned
        } else {
            "@$cleaned"
        }
    }

    fun shareToPlatform(
        context: Context,
        target: SocialShareTarget,
        title: String,
        arabic: String,
        body: String,
        source: String,
        theme: ShareCardTheme,
        fontPreset: ShareCardFontPreset,
        aspectRatio: ShareCardAspectRatio,
        socialHandle: String
    ): Result<Boolean> = runCatching {
        val bitmap = renderCardBitmap(
            context = context,
            title = title,
            arabic = arabic,
            body = body,
            source = source,
            theme = theme,
            fontPreset = fontPreset,
            aspectRatio = aspectRatio,
            socialHandle = socialHandle
        )
        val uri = saveBitmapToShareCache(context, bitmap)
        bitmap.recycle()

        val caption = buildString {
            append(title)
            if (source.isNotBlank()) append("\n— ").append(source)
            val handle = normalizeHandle(socialHandle)
            if (handle.isNotBlank()) append("\n").append(handle)
            append("\n#IRWazifaLibrary")
        }

        val pm = context.packageManager
        val matchedPkg = target.packages.firstOrNull { isPackageInstalled(pm, it) }

        if (matchedPkg != null) {
            val directIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                setPackage(matchedPkg)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (directIntent.resolveActivity(pm) != null) {
                context.startActivity(directIntent)
                return@runCatching true
            }
        }

        val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(fallbackIntent, title))
        target == SocialShareTarget.SYSTEM
    }

    fun saveCardToGallery(
        context: Context,
        title: String,
        arabic: String,
        body: String,
        source: String,
        theme: ShareCardTheme,
        fontPreset: ShareCardFontPreset,
        aspectRatio: ShareCardAspectRatio,
        socialHandle: String
    ): Result<String> = runCatching {
        val bitmap = renderCardBitmap(
            context = context,
            title = title,
            arabic = arabic,
            body = body,
            source = source,
            theme = theme,
            fontPreset = fontPreset,
            aspectRatio = aspectRatio,
            socialHandle = socialHandle
        )
        try {
            val filename = "IR_Wazifa_${System.currentTimeMillis()}.png"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/IR Wazifa Library")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("MediaStore insert failed")
                resolver.openOutputStream(uri)?.use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 96, out)
                } ?: error("Cannot write image")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                filename
            } else {
                val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "IR Wazifa Library").apply {
                    mkdirs()
                }
                val file = File(dir, filename)
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 96, out)
                }
                file.absolutePath
            }
        } finally {
            bitmap.recycle()
        }
    }

    fun shareCardImage(
        context: Context,
        title: String,
        arabic: String,
        body: String,
        source: String,
        theme: ShareCardTheme
    ): Result<Unit> = shareToPlatform(
        context = context,
        target = SocialShareTarget.SYSTEM,
        title = title,
        arabic = arabic,
        body = body,
        source = source,
        theme = theme,
        fontPreset = ShareCardFontPreset.HIND_SILIGURI,
        aspectRatio = ShareCardAspectRatio.PORTRAIT_4_5,
        socialHandle = ""
    ).map { }

    private fun saveBitmapToShareCache(context: Context, bitmap: Bitmap): Uri {
        val cacheDir = File(context.cacheDir, "share_cards").apply { mkdirs() }
        cacheDir.listFiles()?.forEach { runCatching { it.delete() } }
        val file = File(cacheDir, "ir_wazifa_card_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 96, out)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun isPackageInstalled(pm: PackageManager, packageName: String): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            true
        }.getOrDefault(false)
    }

    private fun loadFontOrDefault(context: Context?, fontRes: Int, fallback: Typeface): Typeface {
        if (context == null) return fallback
        return runCatching { ResourcesCompat.getFont(context, fontRes) }.getOrNull() ?: fallback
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
