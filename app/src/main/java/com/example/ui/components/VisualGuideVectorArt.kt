package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.UserGenderMode
import com.example.ui.theme.LocalLiquidGlassColors

@Composable
fun VisualGuidePoseDiagram(
    topic: VisualGuideTopic,
    stepIndex: Int,
    gender: UserGenderMode,
    lang: AppLanguage,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val isDark = colors.isDark
    val canvasBg = if (isDark) Color(0xFF101B29) else Color(0xFFFDF8EE)
    val figurePrimary = if (gender == UserGenderMode.FEMALE) Color(0xFF6D3E7D) else Color(0xFF165B50)
    val figureSecondary = if (gender == UserGenderMode.FEMALE) Color(0xFF8C539C) else Color(0xFF207A6B)
    val skinTone = Color(0xFFE7C29E)
    val highlightAccent = Color(0xFFD97706)
    val waterAccent = Color(0xFF0284C7)
    val matColor = if (isDark) Color(0xFF1E3A34) else Color(0xFFDCEEE5)
    val borderColor = colors.primaryAccent.copy(alpha = 0.25f)

    val badgeText = viewAngleBadge(topic, stepIndex, gender, lang)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(canvasBg)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f

            // Subtle prayer-rug horizon line
            val groundY = h * 0.86f
            drawRoundRect(
                color = matColor,
                topLeft = Offset(w * 0.14f, groundY),
                size = Size(w * 0.72f, h * 0.055f),
                cornerRadius = CornerRadius(12f, 12f)
            )

            when (topic) {
                VisualGuideTopic.NAMAZ_MALE -> drawMaleNamazPose(
                    stepIndex = stepIndex,
                    w = w,
                    h = h,
                    cx = cx,
                    groundY = groundY,
                    robe = figurePrimary,
                    trim = figureSecondary,
                    skin = skinTone,
                    accent = highlightAccent
                )
                VisualGuideTopic.NAMAZ_FEMALE -> drawFemaleNamazPose(
                    stepIndex = stepIndex,
                    w = w,
                    h = h,
                    cx = cx,
                    groundY = groundY,
                    abaya = figurePrimary,
                    hijab = figureSecondary,
                    skin = skinTone,
                    accent = highlightAccent
                )
                VisualGuideTopic.WUDU -> drawWuduPose(stepIndex, w, h, cx, groundY, figurePrimary, skinTone, waterAccent, highlightAccent)
                VisualGuideTopic.GHUSL -> drawGhuslPose(stepIndex, gender, w, h, cx, groundY, figurePrimary, figureSecondary, skinTone, waterAccent)
                VisualGuideTopic.TAYAMMUM -> drawTayammumPose(stepIndex, w, h, cx, groundY, skinTone, highlightAccent)
                VisualGuideTopic.MASAH -> drawMasahPose(stepIndex, w, h, cx, groundY, figurePrimary, skinTone, waterAccent, highlightAccent)
                VisualGuideTopic.SAJDAH_SAHW_WITR -> drawWitrAndSahwPose(
                    stepIndex = stepIndex,
                    gender = gender,
                    w = w,
                    h = h,
                    cx = cx,
                    groundY = groundY,
                    robe = figurePrimary,
                    trim = figureSecondary,
                    skin = skinTone,
                    accent = highlightAccent
                )
            }
        }

        if (badgeText.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = figurePrimary.copy(alpha = 0.90f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun viewAngleBadge(
    topic: VisualGuideTopic,
    stepIndex: Int,
    gender: UserGenderMode,
    lang: AppLanguage
): String = when (topic) {
    VisualGuideTopic.NAMAZ_MALE -> when (stepIndex) {
        0 -> when (lang) {
            AppLanguage.URDU -> "سامنے سے • ہاتھ کانوں تک"
            AppLanguage.ENGLISH -> "Front View • Ears"
            AppLanguage.BANGLA -> "সামনের দৃশ্য • হাত কান পর্যন্ত"
        }
        1 -> when (lang) {
            AppLanguage.URDU -> "سامنے سے • ناف کے نیچے"
            AppLanguage.ENGLISH -> "Front View • Below Navel"
            AppLanguage.BANGLA -> "সামনের দৃশ্য • নাভির নিচে"
        }
        2 -> when (lang) {
            AppLanguage.URDU -> "پہلو سے • کمر ۹۰° سیدھی"
            AppLanguage.ENGLISH -> "Side View • 90° Level Back"
            AppLanguage.BANGLA -> "পার্শ্বদৃশ্য • পিঠ ৯০° সোজা"
        }
        3 -> when (lang) {
            AppLanguage.URDU -> "پہلو سے • کہنیاں بلند"
            AppLanguage.ENGLISH -> "Side View • Elbows Raised"
            AppLanguage.BANGLA -> "পার্শ্বদৃশ্য • কনুই ও পেট পৃথক"
        }
        else -> when (lang) {
            AppLanguage.URDU -> "قعدہ • دایاں پاؤں کھڑا"
            AppLanguage.ENGLISH -> "Rear-Side • Right Foot Erect"
            AppLanguage.BANGLA -> "বৈঠক • ডান পা খাড়া, বাম পা বিছানো"
        }
    }
    VisualGuideTopic.NAMAZ_FEMALE -> when (stepIndex) {
        0 -> when (lang) {
            AppLanguage.URDU -> "سامنے سے • ہاتھ کندھوں تک"
            AppLanguage.ENGLISH -> "Front View • Shoulders"
            AppLanguage.BANGLA -> "সামনের দৃশ্য • হাত কাঁধ পর্যন্ত"
        }
        1 -> when (lang) {
            AppLanguage.URDU -> "سامنے سے • سینے پر ہاتھ"
            AppLanguage.ENGLISH -> "Front View • Over Chest"
            AppLanguage.BANGLA -> "সামনের দৃশ্য • বুকের ওপর হাত"
        }
        2 -> when (lang) {
            AppLanguage.URDU -> "پہلو سے • ہلکا جھک کر رکوع"
            AppLanguage.ENGLISH -> "Side View • Modest Bow"
            AppLanguage.BANGLA -> "পার্শ্বদৃশ্য • সামান্য ঝুঁকে হাঁটু স্পর্শ"
        }
        3 -> when (lang) {
            AppLanguage.URDU -> "پہلو سے • سمٹ کر سجدہ"
            AppLanguage.ENGLISH -> "Side View • Compact Sajdah"
            AppLanguage.BANGLA -> "পার্শ্বদৃশ্য • জড়োসড়ো সিজদা"
        }
        else -> when (lang) {
            AppLanguage.URDU -> "قعدہ • دونوں پاؤں دائیں جانب"
            AppLanguage.ENGLISH -> "Sitting • Both Feet Right"
            AppLanguage.BANGLA -> "বৈঠক • উভয় পা ডান দিকে"
        }
    }
    VisualGuideTopic.WUDU -> when (stepIndex) {
        0 -> when (lang) {
            AppLanguage.URDU -> "پہلا فرض • چہرہ دھونا"
            AppLanguage.ENGLISH -> "1st Fard • Face"
            AppLanguage.BANGLA -> "১ম ফরয • মুখমণ্ডল"
        }
        1 -> when (lang) {
            AppLanguage.URDU -> "دوسرا فرض • کہنیوں سمیت ہاتھ"
            AppLanguage.ENGLISH -> "2nd Fard • Arms to Elbows"
            AppLanguage.BANGLA -> "২য় ফরয • কনুইসহ হাত"
        }
        2 -> when (lang) {
            AppLanguage.URDU -> "تیسرا فرض • چوتھائی سر کا مسح"
            AppLanguage.ENGLISH -> "3rd Fard • 1/4 Head Masah"
            AppLanguage.BANGLA -> "৩য় ফরয • ১/৪ মাথা মাসাহ"
        }
        else -> when (lang) {
            AppLanguage.URDU -> "چوتھا فرض • ٹخنوں سمیت پاؤں"
            AppLanguage.ENGLISH -> "4th Fard • Feet to Ankles"
            AppLanguage.BANGLA -> "৪র্থ ফরয • টাখনুসহ পা"
        }
    }
    VisualGuideTopic.GHUSL -> when (stepIndex) {
        0 -> when (lang) {
            AppLanguage.URDU -> "پہلا فرض • غرغرہ کے ساتھ کلی"
            AppLanguage.ENGLISH -> "1st Fard • Rinse Mouth"
            AppLanguage.BANGLA -> "১ম ফরয • গড়গড়াসহ কুলি"
        }
        1 -> when (lang) {
            AppLanguage.URDU -> "دوسرا فرض • ناک کی نرم ہڈی"
            AppLanguage.ENGLISH -> "2nd Fard • Rinse Nose"
            AppLanguage.BANGLA -> "২য় ফরয • নাকের নরম হাড়"
        }
        else -> when (lang) {
            AppLanguage.URDU -> if (gender == UserGenderMode.FEMALE) "تیسرا فرض • بالوں کی جڑیں اور پورا جسم" else "تیسرا فرض • پورا جسم"
            AppLanguage.ENGLISH -> if (gender == UserGenderMode.FEMALE) "3rd Fard • Hair Roots & Full Body" else "3rd Fard • Entire Body"
            AppLanguage.BANGLA -> if (gender == UserGenderMode.FEMALE) "৩য় ফরয • চুলের গোড়া ও সারা দেহ" else "৩য় ফরয • সমস্ত শরীর"
        }
    }
    VisualGuideTopic.TAYAMMUM -> when (stepIndex) {
        0 -> when (lang) {
            AppLanguage.URDU -> "۱ • نیت اور مٹی پر ہاتھ"
            AppLanguage.ENGLISH -> "1 • Intention & Strike Earth"
            AppLanguage.BANGLA -> "১ম • নিয়ত ও মাটিতে হাত"
        }
        1 -> when (lang) {
            AppLanguage.URDU -> "۲ • پورا چہرہ"
            AppLanguage.ENGLISH -> "2 • Entire Face"
            AppLanguage.BANGLA -> "২য় • সমস্ত মুখমণ্ডল"
        }
        else -> when (lang) {
            AppLanguage.URDU -> "۳ • کہنیوں سمیت دونوں ہاتھ"
            AppLanguage.ENGLISH -> "3 • Both Arms to Elbows"
            AppLanguage.BANGLA -> "৩য় • কনুইসহ উভয় হাত"
        }
    }
    VisualGuideTopic.MASAH -> when (stepIndex) {
        0 -> when (lang) {
            AppLanguage.URDU -> "خفین • اوپری حصہ پر مسح"
            AppLanguage.ENGLISH -> "Khuffayn • Top Surface"
            AppLanguage.BANGLA -> "খুফফাইন • ওপরের পিঠে মাসাহ"
        }
        else -> when (lang) {
            AppLanguage.URDU -> "پٹی • اوپر سے ایک بار مسح"
            AppLanguage.ENGLISH -> "Bandage • Wipe Once Over"
            AppLanguage.BANGLA -> "ব্যান্ডেজ • ওপর দিয়ে একবার মাসাহ"
        }
    }
    VisualGuideTopic.SAJDAH_SAHW_WITR -> when (stepIndex) {
        0 -> when (lang) {
            AppLanguage.URDU -> "وتر • تیسری رکعت میں قنوت"
            AppLanguage.ENGLISH -> "Witr • Qunut in 3rd Rakat"
            AppLanguage.BANGLA -> "বিতর • ৩য় রাকাতে কুনুত"
        }
        1 -> when (lang) {
            AppLanguage.URDU -> "سہو • دائیں جانب ایک سلام"
            AppLanguage.ENGLISH -> "Sahw • One Salam Right"
            AppLanguage.BANGLA -> "সাহু • ডান দিকে এক সালাম"
        }
        else -> when (lang) {
            AppLanguage.URDU -> "سہو • ۲ سجدے اور دونوں سلام"
            AppLanguage.ENGLISH -> "Sahw • 2 Sajdah & Both Salams"
            AppLanguage.BANGLA -> "সাহু • ২ সিজদা ও উভয় দিকে সালাম"
        }
    }
}

private fun DrawScope.drawMaleTopiHead(center: Offset, r: Float, skin: Color) {
    drawCircle(color = skin, radius = r, center = center)
    // Crisp white Islamic topi
    val topiPath = Path().apply {
        moveTo(center.x - r * 0.92f, center.y - r * 0.25f)
        quadraticTo(center.x, center.y - r * 1.38f, center.x + r * 0.92f, center.y - r * 0.25f)
        close()
    }
    drawPath(topiPath, color = Color.White)
    drawPath(topiPath, color = Color(0xFFCBD5E1), style = Stroke(width = 2f))
}

private fun DrawScope.drawFemaleHijabHead(center: Offset, r: Float, hijab: Color, skin: Color) {
    // Modest faceless hijab drape + inner face frame
    val drape = Path().apply {
        moveTo(center.x - r * 1.25f, center.y + r * 1.9f)
        quadraticTo(center.x - r * 1.25f, center.y - r * 1.35f, center.x, center.y - r * 1.32f)
        quadraticTo(center.x + r * 1.25f, center.y - r * 1.35f, center.x + r * 1.25f, center.y + r * 1.9f)
        close()
    }
    drawPath(drape, color = hijab)
    drawCircle(color = skin.copy(alpha = 0.92f), radius = r * 0.72f, center = Offset(center.x, center.y - r * 0.05f))
}

private fun DrawScope.drawMaleNamazPose(
    stepIndex: Int,
    w: Float,
    h: Float,
    cx: Float,
    groundY: Float,
    robe: Color,
    trim: Color,
    skin: Color,
    accent: Color
) {
    when (stepIndex) {
        0 -> { // Takbir-e-Tahrimah — Front view, hands at earlobes
            val headR = h * 0.075f
            val headC = Offset(cx, h * 0.20f)
            drawRoundRect(robe, Offset(cx - w * 0.09f, h * 0.28f), Size(w * 0.18f, h * 0.42f), CornerRadius(24f, 24f))
            // Feet 4 fingers apart
            drawLine(skin, Offset(cx - w * 0.045f, h * 0.70f), Offset(cx - w * 0.045f, groundY), strokeWidth = 10f, cap = StrokeCap.Round)
            drawLine(skin, Offset(cx + w * 0.045f, h * 0.70f), Offset(cx + w * 0.045f, groundY), strokeWidth = 10f, cap = StrokeCap.Round)
            drawMaleTopiHead(headC, headR, skin)
            // Arms raised to earlobes
            drawLine(trim, Offset(cx - w * 0.09f, h * 0.31f), Offset(cx - w * 0.18f, h * 0.31f), 11f, StrokeCap.Round)
            drawLine(trim, Offset(cx - w * 0.18f, h * 0.31f), Offset(cx - w * 0.15f, headC.y + headR * 0.2f), 11f, StrokeCap.Round)
            drawLine(trim, Offset(cx + w * 0.09f, h * 0.31f), Offset(cx + w * 0.18f, h * 0.31f), 11f, StrokeCap.Round)
            drawLine(trim, Offset(cx + w * 0.18f, h * 0.31f), Offset(cx + w * 0.15f, headC.y + headR * 0.2f), 11f, StrokeCap.Round)
            // Highlight palms aligned with earlobes
            drawCircle(accent, radius = h * 0.028f, center = Offset(cx - w * 0.15f, headC.y + headR * 0.1f))
            drawCircle(accent, radius = h * 0.028f, center = Offset(cx + w * 0.15f, headC.y + headR * 0.1f))
            // Alignment dashed line at earlobe level
            drawLine(accent.copy(alpha = 0.7f), Offset(cx - w * 0.18f, headC.y + headR * 0.1f), Offset(cx + w * 0.18f, headC.y + headR * 0.1f), 3f)
        }
        1 -> { // Qiyam — Front view, hands folded BELOW navel
            val headR = h * 0.075f
            val headC = Offset(cx, h * 0.20f)
            drawRoundRect(robe, Offset(cx - w * 0.09f, h * 0.28f), Size(w * 0.18f, h * 0.42f), CornerRadius(24f, 24f))
            drawLine(skin, Offset(cx - w * 0.045f, h * 0.70f), Offset(cx - w * 0.045f, groundY), 10f, StrokeCap.Round)
            drawLine(skin, Offset(cx + w * 0.045f, h * 0.70f), Offset(cx + w * 0.045f, groundY), 10f, StrokeCap.Round)
            drawMaleTopiHead(headC, headR, skin)
            // Folded forearms meeting BELOW navel
            val waistY = h * 0.49f
            drawLine(trim, Offset(cx - w * 0.09f, h * 0.31f), Offset(cx - w * 0.12f, h * 0.44f), 11f, StrokeCap.Round)
            drawLine(trim, Offset(cx - w * 0.12f, h * 0.44f), Offset(cx + w * 0.02f, waistY), 11f, StrokeCap.Round)
            drawLine(trim, Offset(cx + w * 0.09f, h * 0.31f), Offset(cx + w * 0.12f, h * 0.44f), 11f, StrokeCap.Round)
            drawLine(trim, Offset(cx + w * 0.12f, h * 0.44f), Offset(cx - w * 0.02f, waistY), 11f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.032f, center = Offset(cx, waistY))
            drawCircle(accent.copy(alpha = 0.25f), radius = h * 0.065f, center = Offset(cx, waistY))
        }
        2 -> { // Ruku — Side profile, 90 deg level back, straight knees
            val hip = Offset(cx + w * 0.08f, h * 0.50f)
            val shoulder = Offset(cx - w * 0.14f, h * 0.49f)
            val headC = Offset(cx - w * 0.23f, h * 0.49f)
            val knee = Offset(cx + w * 0.05f, h * 0.68f)
            val ankle = Offset(cx + w * 0.07f, groundY)
            // Legs vertical
            drawLine(robe, hip, knee, 18f, StrokeCap.Round)
            drawLine(robe, knee, ankle, 16f, StrokeCap.Round)
            // Level back & head
            drawLine(robe, hip, shoulder, 22f, StrokeCap.Round)
            drawMaleTopiHead(headC, h * 0.068f, skin)
            // Arm straight down gripping knee
            drawLine(trim, shoulder, knee, 12f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.025f, center = knee)
            // Horizontal back guide line
            drawLine(accent.copy(alpha = 0.7f), Offset(cx - w * 0.22f, h * 0.41f), Offset(cx + w * 0.12f, h * 0.41f), 4f, StrokeCap.Round)
        }
        3 -> { // Sajdah — Side profile, forehead & nose down, elbows raised, toes erect
            val forehead = Offset(cx - w * 0.21f, groundY - 6f)
            val shoulder = Offset(cx - w * 0.12f, h * 0.68f)
            val hip = Offset(cx + w * 0.06f, h * 0.55f)
            val knee = Offset(cx + w * 0.09f, groundY - 4f)
            val footTop = Offset(cx + w * 0.22f, h * 0.76f)
            val toes = Offset(cx + w * 0.20f, groundY)
            // Thighs & shins
            drawLine(robe, hip, knee, 20f, StrokeCap.Round)
            drawLine(robe, knee, toes, 16f, StrokeCap.Round)
            drawLine(skin, toes, footTop, 10f, StrokeCap.Round) // erect toes
            // Torso elevated clear of thighs
            drawLine(robe, hip, shoulder, 22f, StrokeCap.Round)
            drawMaleTopiHead(Offset(forehead.x + 8f, forehead.y - h * 0.055f), h * 0.062f, skin)
            // Elbow raised outward clear of ground & ribs
            val elbow = Offset(cx - w * 0.12f, h * 0.75f)
            val palm = Offset(cx - w * 0.20f, groundY)
            drawLine(trim, shoulder, elbow, 11f, StrokeCap.Round)
            drawLine(trim, elbow, palm, 10f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.025f, center = elbow)
            drawCircle(accent, radius = h * 0.022f, center = toes)
        }
        else -> { // Qa'dah — Left foot flattened, right foot erect
            val headC = Offset(cx - w * 0.03f, h * 0.30f)
            val shoulder = Offset(cx - w * 0.02f, h * 0.44f)
            val hip = Offset(cx + w * 0.02f, h * 0.72f)
            val knee = Offset(cx - w * 0.16f, groundY - 8f)
            // Torso upright
            drawLine(robe, hip, shoulder, 24f, StrokeCap.Round)
            drawMaleTopiHead(headC, h * 0.068f, skin)
            // Folded legs forward + right foot propped up behind
            drawLine(robe, hip, knee, 20f, StrokeCap.Round)
            drawLine(robe, knee, Offset(cx + w * 0.08f, groundY - 4f), 16f, StrokeCap.Round)
            // Erect right foot vertical at rear
            val heel = Offset(cx + w * 0.16f, h * 0.69f)
            val toes = Offset(cx + w * 0.14f, groundY)
            drawLine(skin, toes, heel, 12f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.028f, center = Offset(cx + w * 0.15f, h * 0.77f))
            // Hands resting on thighs near knees
            drawLine(trim, shoulder, Offset(cx - w * 0.10f, h * 0.65f), 11f, StrokeCap.Round)
            drawLine(skin, Offset(cx - w * 0.10f, h * 0.65f), Offset(cx - w * 0.16f, h * 0.72f), 8f, StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawFemaleNamazPose(
    stepIndex: Int,
    w: Float,
    h: Float,
    cx: Float,
    groundY: Float,
    abaya: Color,
    hijab: Color,
    skin: Color,
    accent: Color
) {
    when (stepIndex) {
        0 -> { // Female Takbir — hands at shoulders inside veil
            val headC = Offset(cx, h * 0.21f)
            val skirt = Path().apply {
                moveTo(cx - w * 0.09f, h * 0.29f)
                lineTo(cx - w * 0.14f, groundY)
                lineTo(cx + w * 0.14f, groundY)
                lineTo(cx + w * 0.09f, h * 0.29f)
                close()
            }
            drawPath(skirt, color = abaya)
            drawFemaleHijabHead(headC, h * 0.075f, hijab, skin)
            // Hands raised ONLY to shoulders (lower than male ears)
            val shoulderY = h * 0.31f
            drawLine(hijab, Offset(cx - w * 0.09f, shoulderY), Offset(cx - w * 0.16f, shoulderY - h * 0.02f), 11f, StrokeCap.Round)
            drawLine(hijab, Offset(cx + w * 0.09f, shoulderY), Offset(cx + w * 0.16f, shoulderY - h * 0.02f), 11f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.026f, center = Offset(cx - w * 0.16f, shoulderY - h * 0.02f))
            drawCircle(accent, radius = h * 0.026f, center = Offset(cx + w * 0.16f, shoulderY - h * 0.02f))
            drawLine(accent.copy(alpha = 0.7f), Offset(cx - w * 0.19f, shoulderY), Offset(cx + w * 0.19f, shoulderY), 3f)
        }
        1 -> { // Female Qiyam — hands placed gently over CHEST
            val headC = Offset(cx, h * 0.21f)
            val skirt = Path().apply {
                moveTo(cx - w * 0.09f, h * 0.29f)
                lineTo(cx - w * 0.14f, groundY)
                lineTo(cx + w * 0.14f, groundY)
                lineTo(cx + w * 0.09f, h * 0.29f)
                close()
            }
            drawPath(skirt, color = abaya)
            drawFemaleHijabHead(headC, h * 0.075f, hijab, skin)
            val chestY = h * 0.38f
            drawLine(hijab, Offset(cx - w * 0.09f, h * 0.31f), Offset(cx - w * 0.11f, chestY + 10f), 10f, StrokeCap.Round)
            drawLine(hijab, Offset(cx - w * 0.11f, chestY + 10f), Offset(cx + w * 0.02f, chestY), 10f, StrokeCap.Round)
            drawLine(hijab, Offset(cx + w * 0.09f, h * 0.31f), Offset(cx + w * 0.11f, chestY + 10f), 10f, StrokeCap.Round)
            drawLine(hijab, Offset(cx + w * 0.11f, chestY + 10f), Offset(cx - w * 0.02f, chestY), 10f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.032f, center = Offset(cx, chestY))
            drawCircle(accent.copy(alpha = 0.25f), radius = h * 0.06f, center = Offset(cx, chestY))
        }
        2 -> { // Female Ruku — moderate ~50 deg bow, elbows tucked in
            val hip = Offset(cx + w * 0.08f, h * 0.54f)
            val shoulder = Offset(cx - w * 0.07f, h * 0.38f)
            val headC = Offset(cx - w * 0.13f, h * 0.32f)
            val knee = Offset(cx + w * 0.03f, h * 0.70f)
            val ankle = Offset(cx + w * 0.07f, groundY)
            drawLine(abaya, hip, knee, 20f, StrokeCap.Round)
            drawLine(abaya, knee, ankle, 18f, StrokeCap.Round)
            drawLine(abaya, hip, shoulder, 24f, StrokeCap.Round)
            drawFemaleHijabHead(headC, h * 0.066f, hijab, skin)
            // Arms tucked close, fingertips lightly touching knee
            val elbow = Offset(cx - w * 0.02f, h * 0.53f)
            drawLine(hijab, shoulder, elbow, 11f, StrokeCap.Round)
            drawLine(hijab, elbow, knee, 10f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.025f, center = elbow)
        }
        3 -> { // Female Sajdah — ultra-compact curled, forearms resting near ground/sides
            val forehead = Offset(cx - w * 0.14f, groundY - 6f)
            val shoulder = Offset(cx - w * 0.05f, h * 0.74f)
            val hip = Offset(cx + w * 0.08f, h * 0.67f)
            val knee = Offset(cx + w * 0.04f, groundY - 6f)
            // Compact gathered posture
            val dome = Path().apply {
                moveTo(forehead.x, groundY)
                quadraticTo(cx - w * 0.04f, h * 0.54f, cx + w * 0.14f, groundY)
                close()
            }
            drawPath(dome, color = abaya)
            drawFemaleHijabHead(Offset(forehead.x + 12f, forehead.y - h * 0.04f), h * 0.058f, hijab, skin)
            // Forearm tucked low along the side close to ground
            drawLine(hijab, shoulder, Offset(cx - w * 0.02f, groundY - 5f), 11f, StrokeCap.Round)
            drawLine(hijab, Offset(cx - w * 0.02f, groundY - 5f), Offset(cx - w * 0.13f, groundY - 5f), 10f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.025f, center = Offset(cx - w * 0.02f, groundY - 5f))
            // Feet tucked flat toward right
            drawLine(skin, Offset(cx + w * 0.14f, groundY - 4f), Offset(cx + w * 0.22f, groundY - 4f), 9f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.020f, center = knee)
            drawCircle(accent, radius = h * 0.020f, center = hip)
        }
        else -> { // Female Qa'dah — Sitting on hip with BOTH feet emerging to the RIGHT
            val headC = Offset(cx - w * 0.02f, h * 0.31f)
            val shoulder = Offset(cx - w * 0.02f, h * 0.45f)
            val hip = Offset(cx - w * 0.01f, groundY - 10f)
            val robeFold = Path().apply {
                moveTo(cx - w * 0.11f, h * 0.42f)
                lineTo(cx - w * 0.16f, groundY)
                lineTo(cx + w * 0.12f, groundY)
                lineTo(cx + w * 0.08f, h * 0.42f)
                close()
            }
            drawPath(robeFold, color = abaya)
            drawFemaleHijabHead(headC, h * 0.068f, hijab, skin)
            // Both feet emerging together to RIGHT side
            drawLine(skin, Offset(cx + w * 0.10f, groundY - 8f), Offset(cx + w * 0.23f, groundY - 5f), 10f, StrokeCap.Round)
            drawLine(skin, Offset(cx + w * 0.11f, groundY - 2f), Offset(cx + w * 0.24f, groundY), 10f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.028f, center = Offset(cx + w * 0.21f, groundY - 3f))
            // Hands over thighs
            drawLine(hijab, shoulder, Offset(cx - w * 0.06f, h * 0.68f), 10f, StrokeCap.Round)
            drawCircle(accent, radius = h * 0.018f, center = hip)
        }
    }
}

private fun DrawScope.drawWuduPose(
    stepIndex: Int,
    w: Float,
    h: Float,
    cx: Float,
    groundY: Float,
    accentSuit: Color,
    skin: Color,
    water: Color,
    highlight: Color
) {
    when (stepIndex) {
        0 -> { // Wash face: hairline to chin, ear to ear
            val faceC = Offset(cx, h * 0.46f)
            drawCircle(skin, h * 0.18f, faceC)
            drawOval(water.copy(alpha = 0.28f), Offset(cx - h * 0.17f, faceC.y - h * 0.17f), Size(h * 0.34f, h * 0.34f))
            drawCircle(highlight, h * 0.185f, faceC, style = Stroke(width = 4f))
            // Water droplets falling cleanly
            listOf(-0.08f, 0f, 0.08f).forEach { dx ->
                drawCircle(water, 7f, Offset(cx + w * dx, h * 0.20f))
                drawCircle(water, 6f, Offset(cx + w * dx, h * 0.72f))
            }
        }
        1 -> { // Wash forearms including elbows
            val hand = Offset(cx - w * 0.18f, h * 0.46f)
            val elbow = Offset(cx + w * 0.14f, h * 0.56f)
            val upper = Offset(cx + w * 0.22f, h * 0.34f)
            drawLine(skin, hand, elbow, 24f, StrokeCap.Round)
            drawLine(accentSuit, elbow, upper, 26f, StrokeCap.Round)
            drawCircle(highlight, 18f, elbow, style = Stroke(width = 5f))
            listOf(-0.10f, 0.0f, 0.10f).forEach { dx ->
                drawCircle(water, 7f, Offset(cx + w * dx, h * 0.32f))
                drawCircle(water, 6f, Offset(cx + w * dx, h * 0.66f))
            }
        }
        2 -> { // Wipe 1/4 head Masah
            val headC = Offset(cx, h * 0.50f)
            drawCircle(skin, h * 0.18f, headC)
            // Highlight 1/4 crown arc
            drawArc(
                color = water,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(headC.x - h * 0.19f, headC.y - h * 0.19f),
                size = Size(h * 0.38f, h * 0.38f),
                style = Stroke(width = 12f, cap = StrokeCap.Round)
            )
            // Wipe arrow across top
            drawLine(highlight, Offset(cx - w * 0.14f, h * 0.25f), Offset(cx + w * 0.14f, h * 0.25f), 5f, StrokeCap.Round)
        }
        else -> { // Wash feet including ankles
            val ankle = Offset(cx - w * 0.08f, h * 0.46f)
            val heel = Offset(cx - w * 0.08f, h * 0.68f)
            val toes = Offset(cx + w * 0.16f, h * 0.68f)
            drawLine(skin, Offset(ankle.x, h * 0.30f), heel, 22f, StrokeCap.Round)
            drawLine(skin, heel, toes, 20f, StrokeCap.Round)
            drawCircle(highlight, 16f, ankle, style = Stroke(width = 5f))
            listOf(cx - w * 0.04f, cx + w * 0.06f, cx + w * 0.14f).forEach { wx ->
                drawCircle(water, 7f, Offset(wx, h * 0.42f))
            }
        }
    }
}

private fun DrawScope.drawGhuslPose(
    stepIndex: Int,
    gender: UserGenderMode,
    w: Float,
    h: Float,
    cx: Float,
    groundY: Float,
    primary: Color,
    secondary: Color,
    skin: Color,
    water: Color
) {
    when (stepIndex) {
        0 -> { // Rinse mouth / Gargle
            val headC = Offset(cx, h * 0.46f)
            if (gender == UserGenderMode.FEMALE) drawFemaleHijabHead(headC, h * 0.16f, secondary, skin)
            else drawMaleTopiHead(headC, h * 0.16f, skin)
            drawCircle(water, h * 0.045f, Offset(cx - w * 0.03f, h * 0.54f))
            drawCircle(water, 7f, Offset(cx - w * 0.16f, h * 0.56f))
        }
        1 -> { // Clean nostrils
            val headC = Offset(cx, h * 0.46f)
            if (gender == UserGenderMode.FEMALE) drawFemaleHijabHead(headC, h * 0.16f, secondary, skin)
            else drawMaleTopiHead(headC, h * 0.16f, skin)
            drawCircle(water, h * 0.036f, Offset(cx - w * 0.02f, h * 0.46f))
            drawLine(water, Offset(cx - w * 0.15f, h * 0.50f), Offset(cx - w * 0.03f, h * 0.46f), 5f, StrokeCap.Round)
        }
        else -> { // Pour water over whole body from head to toe
            val headC = Offset(cx, h * 0.25f)
            drawRoundRect(primary, Offset(cx - w * 0.09f, h * 0.34f), Size(w * 0.18f, h * 0.46f), CornerRadius(20f, 20f))
            if (gender == UserGenderMode.FEMALE) drawFemaleHijabHead(headC, h * 0.075f, secondary, skin)
            else drawMaleTopiHead(headC, h * 0.075f, skin)
            // Shower cascade top-to-toe
            listOf(-0.10f, -0.04f, 0.04f, 0.10f).forEach { dx ->
                drawLine(water.copy(alpha = 0.75f), Offset(cx + w * dx, h * 0.10f), Offset(cx + w * dx, groundY - 4f), 4f, StrokeCap.Round)
            }
        }
    }
}

private fun DrawScope.drawTayammumPose(
    stepIndex: Int,
    w: Float,
    h: Float,
    cx: Float,
    groundY: Float,
    skin: Color,
    accent: Color
) {
    when (stepIndex) {
        0 -> { // Earth strike + dust shake
            drawRoundRect(Color(0xFFA16207), Offset(cx - w * 0.24f, h * 0.62f), Size(w * 0.48f, h * 0.16f), CornerRadius(26f, 26f))
            drawRoundRect(skin, Offset(cx - w * 0.16f, h * 0.36f), Size(w * 0.10f, h * 0.16f), CornerRadius(14f, 14f))
            drawRoundRect(skin, Offset(cx + w * 0.06f, h * 0.36f), Size(w * 0.10f, h * 0.16f), CornerRadius(14f, 14f))
            drawLine(accent, Offset(cx - w * 0.11f, h * 0.54f), Offset(cx - w * 0.11f, h * 0.62f), 5f, StrokeCap.Round)
            drawLine(accent, Offset(cx + w * 0.11f, h * 0.54f), Offset(cx + w * 0.11f, h * 0.62f), 5f, StrokeCap.Round)
        }
        1 -> { // Wipe entire face
            val faceC = Offset(cx, h * 0.46f)
            drawCircle(skin, h * 0.18f, faceC)
            drawCircle(accent, h * 0.19f, faceC, style = Stroke(width = 5f))
            drawLine(accent, Offset(cx - w * 0.09f, h * 0.32f), Offset(cx - w * 0.09f, h * 0.60f), 6f, StrokeCap.Round)
            drawLine(accent, Offset(cx + w * 0.09f, h * 0.32f), Offset(cx + w * 0.09f, h * 0.60f), 6f, StrokeCap.Round)
        }
        else -> { // Wipe both forearms including elbows
            drawLine(skin, Offset(cx - w * 0.22f, h * 0.40f), Offset(cx + w * 0.18f, h * 0.40f), 22f, StrokeCap.Round)
            drawLine(skin, Offset(cx - w * 0.22f, h * 0.60f), Offset(cx + w * 0.18f, h * 0.60f), 22f, StrokeCap.Round)
            drawLine(accent, Offset(cx - w * 0.22f, h * 0.34f), Offset(cx + w * 0.18f, h * 0.34f), 5f, StrokeCap.Round)
            drawLine(accent, Offset(cx - w * 0.22f, h * 0.54f), Offset(cx + w * 0.18f, h * 0.54f), 5f, StrokeCap.Round)
        }
    }
}

private fun DrawScope.drawMasahPose(
    stepIndex: Int,
    w: Float,
    h: Float,
    cx: Float,
    groundY: Float,
    robe: Color,
    skin: Color,
    water: Color,
    accent: Color
) {
    if (stepIndex == 0) { // Leather socks: wipe top surface ONLY
        val khuff = Path().apply {
            moveTo(cx - w * 0.12f, h * 0.34f)
            lineTo(cx + w * 0.02f, h * 0.34f)
            lineTo(cx + w * 0.04f, h * 0.56f)
            lineTo(cx + w * 0.22f, h * 0.66f)
            lineTo(cx + w * 0.20f, h * 0.74f)
            lineTo(cx - w * 0.14f, h * 0.74f)
            close()
        }
        drawPath(khuff, color = Color(0xFF5C3A21))
        // Highlight upward stroke on top instep only
        drawLine(water, Offset(cx + w * 0.18f, h * 0.61f), Offset(cx + w * 0.03f, h * 0.49f), 9f, StrokeCap.Round)
        drawCircle(accent, 14f, Offset(cx + w * 0.10f, h * 0.55f), style = Stroke(width = 4f))
    } else { // Bandage wrap Masah
        drawLine(skin, Offset(cx - w * 0.24f, h * 0.50f), Offset(cx + w * 0.24f, h * 0.50f), 28f, StrokeCap.Round)
        drawRoundRect(Color.White, Offset(cx - w * 0.10f, h * 0.41f), Size(w * 0.20f, h * 0.18f), CornerRadius(12f, 12f))
        drawRoundRect(robe.copy(alpha = 0.4f), Offset(cx - w * 0.10f, h * 0.41f), Size(w * 0.20f, h * 0.18f), CornerRadius(12f, 12f), style = Stroke(3f))
        drawLine(water, Offset(cx - w * 0.08f, h * 0.37f), Offset(cx + w * 0.08f, h * 0.37f), 8f, StrokeCap.Round)
    }
}

private fun DrawScope.drawWitrAndSahwPose(
    stepIndex: Int,
    gender: UserGenderMode,
    w: Float,
    h: Float,
    cx: Float,
    groundY: Float,
    robe: Color,
    trim: Color,
    skin: Color,
    accent: Color
) {
    when (stepIndex) {
        0 -> { // Witr 3rd Rakat Takbir Qunoot (gender accurate!)
            if (gender == UserGenderMode.FEMALE) {
                drawFemaleNamazPose(0, w, h, cx, groundY, robe, trim, skin, accent)
            } else {
                drawMaleNamazPose(0, w, h, cx, groundY, robe, trim, skin, accent)
            }
        }
        1 -> { // Sajdah Sahw: One Salam to RIGHT side
            if (gender == UserGenderMode.FEMALE) {
                drawFemaleNamazPose(4, w, h, cx, groundY, robe, trim, skin, accent)
            } else {
                drawMaleNamazPose(4, w, h, cx, groundY, robe, trim, skin, accent)
            }
            // Curved arrow showing turn to RIGHT shoulder
            drawLine(accent, Offset(cx, h * 0.20f), Offset(cx + w * 0.16f, h * 0.24f), 6f, StrokeCap.Round)
            drawCircle(accent, 9f, Offset(cx + w * 0.16f, h * 0.24f))
        }
        else -> { // Sajdah Sahw Completion: 2 Sajdahs + Dual Salam
            if (gender == UserGenderMode.FEMALE) {
                drawFemaleNamazPose(3, w, h, cx - w * 0.12f, groundY, robe, trim, skin, accent)
            } else {
                drawMaleNamazPose(3, w, h, cx - w * 0.12f, groundY, robe, trim, skin, accent)
            }
            // Double arrow indicating final left-and-right salam
            drawLine(accent, Offset(cx + w * 0.14f, h * 0.36f), Offset(cx + w * 0.26f, h * 0.36f), 6f, StrokeCap.Round)
            drawLine(accent, Offset(cx + w * 0.20f, h * 0.30f), Offset(cx + w * 0.20f, h * 0.42f), 6f, StrokeCap.Round)
        }
    }
}
