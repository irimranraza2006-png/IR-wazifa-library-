package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Man
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Woman
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.UserGenderMode
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import kotlinx.coroutines.launch

enum class VisualGuideTopic(
    @DrawableRes val drawableRes: Int,
    val titleBn: String,
    val titleUr: String,
    val titleEn: String,
    val tabBn: String,
    val tabUr: String,
    val tabEn: String,
    val subtitleBn: String,
    val subtitleUr: String,
    val subtitleEn: String,
    val stepsBn: List<String>,
    val stepsUr: List<String>,
    val stepsEn: List<String>
) {
    NAMAZ_MALE(
        drawableRes = R.drawable.img_namaz_male_2d,
        titleBn = "পুরুষের নামাজের পদ্ধতি (হানাফী ২ডি চিত্র)",
        titleUr = "مردوں کی نماز کا طریقہ (حنفی ۲ڈی گائیڈ)",
        titleEn = "Hanafi Male Salah Postures (2D Guide)",
        tabBn = "পুরুষ নামাজ",
        tabUr = "مردوں کی نماز",
        tabEn = "Male Salah",
        subtitleBn = "তাকবীর, কিয়াম, রুকু, সিজদা ও কা‘দা",
        subtitleUr = "تکبیر، قیام، رکوع، سجدہ اور قعدہ",
        subtitleEn = "Takbir, Qiyam, Ruku, Sajdah & Qa'dah",
        stepsBn = listOf(
            "১. তাকবীর: দুই হাত কান পর্যন্ত তুলে হাতের তালু কিবলামুখী রাখা।",
            "২. কিয়াম: নাভির নিচে বাম হাতের ওপর ডান হাত বাঁধা।",
            "৩. রুকু: পিঠ ও মাথা সমান রেখে আঙুল ফাঁক করে হাঁটু দৃঢ়ভাবে ধরা।",
            "৪. সিজদা: কপাল ও নাক মাটিতে রাখা, কনুই পাঁজর থেকে দূরে ও ওপরে রাখা।",
            "৫. কা‘দা: বাম পা বিছিয়ে তার ওপর বসা এবং ডান পায়ের আঙুল কিবলামুখী খাড়া রাখা।"
        ),
        stepsUr = listOf(
            "۱۔ تکبیرِ تحریمہ: دونوں ہاتھ کانوں کی لو تک اٹھانا، ہتھیلیاں قبلہ رخ رکھنا۔",
            "۲۔ قیام: ناف کے نیچے بائیں ہاتھ پر دایاں ہاتھ باندھنا۔",
            "۳۔ رکوع: کمر اور سر برابر رکھنا، انگلیاں کھول کر گھٹنوں کو مضبوطی سے پکڑنا۔",
            "۴۔ سجدہ: پیشانی اور ناک زمین پر رکھنا، کہنیاں پہلو اور زمین سے جدا رکھنا۔",
            "۵۔ قعدہ: بایاں پاؤں بچھا کر اس پر بیٹھنا اور دائیں پاؤں کی انگلیاں قبلہ رخ کھڑی رکھنا۔"
        ),
        stepsEn = listOf(
            "1. Takbir: Raise both hands up to the earlobes with palms facing Qiblah.",
            "2. Qiyam: Fold hands below the navel with the right hand over the left.",
            "3. Ruku: Keep back and head level, gripping knees firmly with fingers spread.",
            "4. Sajdah: Place forehead and nose on the mat with elbows raised away from sides.",
            "5. Qa'dah: Sit on the flattened left foot while keeping right toes upright facing Qiblah."
        )
    ),
    NAMAZ_FEMALE(
        drawableRes = R.drawable.img_namaz_female_2d,
        titleBn = "মহিলাদের নামাজের পদ্ধতি (হানাফী ২ডি চিত্র)",
        titleUr = "خواتین کی نماز کا طریقہ (حنفی ۲ڈی گائیڈ)",
        titleEn = "Hanafi Female Salah Postures (2D Guide)",
        tabBn = "মহিলা নামাজ",
        tabUr = "خواتین کی نماز",
        tabEn = "Female Salah",
        subtitleBn = "সতর ও পর্দা বজায় রেখে সংক্ষিপ্ত ও মার্জিত ভঙ্গি",
        subtitleUr = "پردہ اور ستر کا خیال رکھتے ہوئے سمٹ کر نماز کا طریقہ",
        subtitleEn = "Modest, compact posture preserving full concealment",
        stepsBn = listOf(
            "১. তাকবীর: ওড়নার ভেতরে রেখে দুই হাত কাঁধ পর্যন্ত তোলা।",
            "২. কিয়াম: বুকের ওপর বাম হাতের পিঠে ডান হাতের তালু আলতো করে রাখা।",
            "৩. রুকু: সামান্য ঝুঁকে কেবল হাঁটু স্পর্শ করা, কনুই পাঁজরের সাথে মিলিয়ে রাখা।",
            "৪. সিজদা: সংকুচিতভাবে সিজদা করা যেন পেট উরুর সাথে ও বাহু পাঁজরের সাথে মিলিত থাকে।",
            "৫. কা‘দা: নিতম্বের ওপর বসে উভয় পা ডান দিকে বের করে দেওয়া।"
        ),
        stepsUr = listOf(
            "۱۔ تکبیرِ تحریمہ: دوپٹے کے اندر سے دونوں ہاتھ کندھوں تک اٹھانا۔",
            "۲۔ قیام: سینے پر بائیں ہاتھ کی پشت پر دایاں ہاتھ ہلکا رکھنا۔",
            "۳۔ رکوع: معمولی جھک کر صرف گھٹنوں پر ہاتھ رکھنا اور کہنیاں پہلو سے ملائے رکھنا۔",
            "۴۔ سجدہ: خوب سمٹ کر سجدہ کرنا کہ پیٹ رانوں سے اور بازو پہلو سے ملے رہیں۔",
            "۵۔ قعدہ: بائیں سرین پر بیٹھ کر دونوں پاؤں دائیں جانب نکال دینا۔"
        ),
        stepsEn = listOf(
            "1. Takbir: Raise both hands up to the shoulders inside the head-covering.",
            "2. Qiyam: Place the right palm gently over the back of the left hand on the chest.",
            "3. Ruku: Bow slightly so hands reach knees while keeping elbows tucked against sides.",
            "4. Sajdah: Prostrate compactly with abdomen close to thighs and arms tucked in.",
            "5. Qa'dah: Sit on the left hip with both feet emerging toward the right side."
        )
    ),
    WUDU(
        drawableRes = R.drawable.img_wudu_guide_2d,
        titleBn = "ওযুর ৪টি ফরয (২ডি চিত্র)",
        titleUr = "وضو کے ۴ فرائض (۲ڈی گائیڈ)",
        titleEn = "4 Fard Acts of Wudu (2D Guide)",
        tabBn = "ওযুর ফরয",
        tabUr = "وضو کے فرائض",
        tabEn = "Wudu Fard",
        subtitleBn = "পুরুষ ও মহিলা উভয়ের জন্যই একই ফরয নিয়ম",
        subtitleUr = "مرد و خواتین دونوں کے لیے یکساں فرض احکام",
        subtitleEn = "Identical obligatory rules for both men and women",
        stepsBn = listOf(
            "১. মুখমণ্ডল ধৌত: সম্পূর্ণ মুখমণ্ডল ধৌত করা (চুলের গোড়া থেকে থুতনির নিচ এবং এক কানের লতি থেকে অন্য কানের লতি পর্যন্ত)।",
            "২. হাত ধৌত: দুই হাত কনুইসহ ভালোভাবে ধৌত করা।",
            "৩. মাথা মাসাহ: মাথার এক-চতুর্থাংশ মাসাহ করা।",
            "৪. পা ধৌত: দুই পা টাখনুসহ ভালোভাবে ধৌত করা।"
        ),
        stepsUr = listOf(
            "۱۔ پورا چہرہ دھونا: پیشانی کے بالوں سے ٹھوڑی کے نیچے تک اور ایک کان کی لو سے دوسرے کان کی لو تک۔",
            "۲۔ دونوں ہاتھ دھونا: کہنیوں سمیت اچھی طرح دھونا۔",
            "۳۔ سر کا مسح: چوتھائی سر کا مسح کرنا۔",
            "۴۔ دونوں پاؤں دھونا: ٹخنوں سمیت اچھی طرح دھونا۔"
        ),
        stepsEn = listOf(
            "1. Wash Face: Wash the entire face from hairline to below the chin and earlobe to earlobe.",
            "2. Wash Arms: Wash both arms thoroughly including the elbows.",
            "3. Head Masah: Wipe (Masah) at least one-fourth of the head with wet hands.",
            "4. Wash Feet: Wash both feet thoroughly including the ankles."
        )
    ),
    GHUSL(
        drawableRes = R.drawable.img_ghusl_guide_2d,
        titleBn = "গোসলের ৩টি ফরয (২ডি চিত্র)",
        titleUr = "غسل کے ۳ فرائض (۲ڈی گائیڈ)",
        titleEn = "3 Fard Acts of Ghusl (2D Guide)",
        tabBn = "গোসলের ফরয",
        tabUr = "غسل کے فرائض",
        tabEn = "Ghusl Fard",
        subtitleBn = "মহিলাদের গুঁথা বেণী না খুলে চুলের গোড়ায় পানি পৌঁছানোই যথেষ্ট",
        subtitleUr = "خواتین کے لیے گندھی ہوئی چوٹی کھولے بغیر بالوں کی جڑوں تک پانی پہنچانا کافی ہے",
        subtitleEn = "Women need not undo braided hair as long as water reaches every root",
        stepsBn = listOf(
            "১. কুলি করা: ভালোভাবে কুলি করা (রোজা না থাকলে গড়গড়াসহ মুখের ভেতরের প্রতিটি অংশে পানি পৌঁছানো)।",
            "২. নাকে পানি: নাকের নরম জায়গা পর্যন্ত পানি পৌঁছানো।",
            "৩. সারা দেহ ধৌত: মাথার চুল থেকে পায়ের তলা পর্যন্ত সম্পূর্ণ শরীরে এমনভাবে পানি পৌঁছানো যেন একটি চুলও শুকনো না থাকে।"
        ),
        stepsUr = listOf(
            "۱۔ کلی کرنا: اس طرح کلی کرنا کہ پورے منہ میں پانی پہنچ جائے (روزہ نہ ہو تو غرغرہ بھی سنت ہے)۔",
            "۲۔ ناک میں پانی: ناک کی نرم ہڈی تک پانی پہنچانا۔",
            "۳۔ پورا جسم دھونا: سر کے بالوں سے پاؤں کے تلووں تک تمام ظاہری جسم پر اس طرح پانی بہانا کہ بال برابر بھی جگہ خشک نہ رہے۔"
        ),
        stepsEn = listOf(
            "1. Rinse Mouth: Rinse the mouth thoroughly so water reaches every part (gargle if not fasting).",
            "2. Clean Nostrils: Draw water up to the soft bone of the nostrils.",
            "3. Wash Whole Body: Pour water over the entire body from head to soles leaving not even a hair dry."
        )
    ),
    TAYAMMUM(
        drawableRes = R.drawable.img_tayammum_guide_2d,
        titleBn = "তায়াম্মুমের ৩টি ফরয (২ডি চিত্র)",
        titleUr = "تیمم کے ۳ فرائض (۲ڈی گائیڈ)",
        titleEn = "3 Fard Acts of Tayammum (2D Guide)",
        tabBn = "তায়াম্মুম",
        tabUr = "تیمم",
        tabEn = "Tayammum",
        subtitleBn = "পানি না থাকলে বা অসুস্থতায় পাক মাটি/পাথর দিয়ে পবিত্রতা",
        subtitleUr = "پانی نہ ملنے یا شرعی عذر کی صورت میں پاک مٹی یا پتھر سے طہارت",
        subtitleEn = "Purification with clean earth or stone when water is unavailable or harmful",
        stepsBn = listOf(
            "১. নিয়ত: পবিত্রতা অর্জনের (ওযু বা গোসলের বিকল্প) অন্তরে নিয়ত করা।",
            "২. মুখমণ্ডল মাসেহ: প্রথমবার হাত পাক মাটিতে/পাথরে মেরে ঝেড়ে নিয়ে সম্পূর্ণ মুখমণ্ডল মাসেহ করা।",
            "৩. হাত মাসেহ: দ্বিতীয়বার হাত পাক মাটিতে মেরে ঝেড়ে নিয়ে বাম হাত দিয়ে ডান হাত ও ডান হাত দিয়ে বাম হাত কনুইসহ মাসেহ করা।"
        ),
        stepsUr = listOf(
            "۱۔ نیت کرنا: وضو یا غسل کی طہارت حاصل کرنے کی دل سے نیت کرنا۔",
            "۲۔ چہرے کا مسح: پہلی مرتبہ پاک مٹی پر ہاتھ مار کر جھاڑیں اور پورے چہرے پر مسح کریں۔",
            "۳۔ ہاتھوں کا مسح: دوسری مرتبہ ہاتھ مار کر جھاڑیں اور دونوں ہاتھ کہنیوں سمیت مسح کریں۔"
        ),
        stepsEn = listOf(
            "1. Make Niyyah: Make intention in the heart to achieve purity in place of Wudu or Ghusl.",
            "2. Wipe Face: Strike clean earth once, shake excess dust, and wipe the entire face.",
            "3. Wipe Arms: Strike clean earth a second time, shake excess, and wipe both forearms including elbows."
        )
    ),
    MASAH(
        drawableRes = R.drawable.img_masah_khuff_guide_2d,
        titleBn = "মোজা ও ব্যান্ডেজে মাসাহ (২ডি চিত্র)",
        titleUr = "موزوں اور پٹی پر مسح (۲ڈی گائیڈ)",
        titleEn = "Masah on Leather Socks & Bandage (2D)",
        tabBn = "মাসাহ",
        tabUr = "مسح",
        tabEn = "Masah",
        subtitleBn = "চামড়ার মোজা (খুফফাইন) এবং জখম/ব্যান্ডেজের হানাফী নিয়ম",
        subtitleUr = "چمڑے کے موزوں (خفین) اور زخم کی پٹی پر مسح کا حنفی طریقہ",
        subtitleEn = "Hanafi rulings for wiping leather socks (Khuffayn) and medical bandages",
        stepsBn = listOf(
            "১. চামড়ার মোজায় মাসাহ: ওযু অবস্থায় মোজা পরলে মুকীম ২৪ ঘণ্টা ও মুসাফির ৭২ ঘণ্টা পর্যন্ত ওপরের পিঠে ৩ আঙুলের সমান ভেজা হাত টেনে মাসাহ করতে পারবেন (তলায় নয়)।",
            "২. ব্যান্ডেজ বা প্লাস্টারে মাসাহ: ধোয়া ক্ষতিকর হলে ব্যান্ডেজের ওপরের অংশে ভেজা হাত একবার বুলিয়ে নিলে তা ধোয়ার সমতুল্য হবে।"
        ),
        stepsUr = listOf(
            "۱۔ خفین (چمڑے کے موزوں) پر مسح: باوضو پہننے پر مقیم ۲۴ گھنٹے اور مسافر ۷۲ گھنٹے تک موزے کی اوپری سطح پر تین انگلیوں کی مقدار تر ہاتھ پھیر کر مسح کر سکتا ہے۔",
            "۲۔ پٹی یا پلاسٹر پر مسح: زخم دھونے سے نقصان ہو تو پٹی کے اوپری حصے پر تر ہاتھ پھیر لینا کافی ہے۔"
        ),
        stepsEn = listOf(
            "1. Leather Socks (Khuffayn): Put on in full Wudu — valid 24h for residents and 72h for travelers; draw wet fingers across the top surface only (never the sole).",
            "2. Bandages/Casts: If washing harms the wound, gently wiping once over the bandage with a wet hand suffices."
        )
    ),
    SAJDAH_SAHW_WITR(
        drawableRes = R.drawable.img_sajdah_sahw_witr_2d,
        titleBn = "বিতর কুনুত ও সিজদায়ে সাহু (২ডি চিত্র)",
        titleUr = "وتر قنوت اور سجدہ سہو (۲ڈی گائیڈ)",
        titleEn = "Witr Qunoot & Sajdah Sahw (2D)",
        tabBn = "বিতর ও সাহু",
        tabUr = "وتر و سہو",
        tabEn = "Witr & Sahw",
        subtitleBn = "তাকবীরে কুনুত ও ভুলে ওয়াজিব ছুটে গেলে সংশোধনের ধারাবাহিক নিয়ম",
        subtitleUr = "تکبیرِ قنوت اور واجب چھوٹ جانے پر سجدہ سہو کا درست طریقہ",
        subtitleEn = "Sequential Hanafi flow for Witr Takbir Qunoot and Sajdah Sahw",
        stepsBn = listOf(
            "১. বিতর কুনুত: বিতর নামাজে ৩য় রাকাতে কিরাতের পর কান পর্যন্ত হাত তুলে তাকবীর বলে হাত বেঁধে দোয়ায়ে কুনুত পড়া ওয়াজিব।",
            "২. সিজদায়ে সাহু (সালাম): নামাজে ভুলে কোনো ওয়াজিব বাদ পড়লে বা দেরি হলে শেষ বৈঠকে কেবল তাশাহ্‌হুদ (আত্তাহিয়্যাতু) পড়ে ডান দিকে এক সালাম ফেরান।",
            "৩. সিজদা ও সমাপ্তি: সালামের পর পরপর ২টি সিজদা করে আবার বসে তাশাহ্‌হুদ, দরূদ শরীফ ও দোয়ায়ে মাসূরা পড়ে উভয় দিকে সালাম ফেরান।"
        ),
        stepsUr = listOf(
            "۱۔ وتر قنوت: وتر کی تیسری رکعت میں قراءت کے بعد کانوں تک ہاتھ اٹھا کر تکبیر کہیں اور ہاتھ باندھ کر دعائے قنوت پڑھیں۔",
            "۲۔ سجدہ سہو: نماز میں بھول سے واجب ترک یا مؤخر ہو جائے تو آخری قعدہ میں صرف التحیات پڑھ کر دائیں طرف ایک سلام پھیریں۔",
            "۳۔ تکمیلِ نماز: اس کے بعد دو سجدے کریں، پھر دوبارہ التحیات، درود شریف اور دعا پڑھ کر دونوں طرف سلام پھیر دیں۔"
        ),
        stepsEn = listOf(
            "1. Witr Qunoot: In the 3rd rakat after Qira'at, say Takbir raising hands to earlobes, fold hands, and recite Dua Qunoot before Ruku.",
            "2. Sajdah Sahw: If a Wajib is missed or delayed unintentionally, sit in the final Qa'dah, recite Tashahhud only, and turn once to the right with Salam.",
            "3. Completion: Perform two calm Sajdahs, sit again to recite Tashahhud, Durood, and Dua, then complete Salam to both sides."
        )
    );

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.BANGLA -> titleBn
    }

    fun tabLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> tabUr
        AppLanguage.ENGLISH -> tabEn
        AppLanguage.BANGLA -> tabBn
    }

    fun subtitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> subtitleUr
        AppLanguage.ENGLISH -> subtitleEn
        AppLanguage.BANGLA -> subtitleBn
    }

    fun steps(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.URDU -> stepsUr
        AppLanguage.ENGLISH -> stepsEn
        AppLanguage.BANGLA -> stepsBn
    }

    companion object {
        fun detectForText(text: String, gender: UserGenderMode): VisualGuideTopic? {
            val lower = text.lowercase()
            return when {
                lower.contains("তায়াম্মুম") || lower.contains("তায়াম্মুম") || lower.contains("তায়ামুম") ||
                    lower.contains("tayammum") || lower.contains("تیمم") ->
                    TAYAMMUM
                lower.contains("মাসাহ") || lower.contains("খুফফাইন") || lower.contains("চামড়ার মোজা") ||
                    lower.contains("ব্যান্ডেজ") || lower.contains("masah") || lower.contains("khuff") ||
                    lower.contains("مسح") || lower.contains("موزوں") ->
                    MASAH
                lower.contains("সিজদায়ে সাহু") || lower.contains("সাহু সিজদা") || lower.contains("কুনুত") ||
                    lower.contains("বিতর") || lower.contains("sajdah sahw") || lower.contains("sahw") ||
                    lower.contains("qunoot") || lower.contains("witr") || lower.contains("سجدہ سہو") ||
                    lower.contains("وتر") || lower.contains("قنوت") ->
                    SAJDAH_SAHW_WITR
                lower.contains("গোসল") || lower.contains("গুসল") || lower.contains("ঘুসল") ||
                    lower.contains("ghusl") || lower.contains("غسل") || lower.contains("ফরয গোসল") ->
                    GHUSL
                lower.contains("ওযু") || lower.contains("অযু") || lower.contains("ওজু") ||
                    lower.contains("wudu") || lower.contains("wuzu") || lower.contains("وضو") ->
                    WUDU
                lower.contains("নামাজ") || lower.contains("নামায") || lower.contains("রুকু") ||
                    lower.contains("সিজদা") || lower.contains("তাকবীর") || lower.contains("কিয়াম") ||
                    lower.contains("namaz") || lower.contains("salah") || lower.contains("prayer") ||
                    lower.contains("نماز") || lower.contains("رکوع") || lower.contains("سجدہ") -> {
                    when {
                        lower.contains("মহিলা") || lower.contains("নারী") || lower.contains("মেয়ে") ||
                            lower.contains("خواتین") || lower.contains("عورت") || lower.contains("female") ->
                            NAMAZ_FEMALE
                        lower.contains("পুরুষ") || lower.contains("ছেলে") || lower.contains("مرد") ||
                            lower.contains("male") ->
                            NAMAZ_MALE
                        gender == UserGenderMode.FEMALE -> NAMAZ_FEMALE
                        else -> NAMAZ_MALE
                    }
                }
                else -> null
            }
        }
    }
}

@Composable
fun VisualGuideInlineCard(
    topic: VisualGuideTopic,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    var showFullDialog by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { showFullDialog = true }
            .testTag("visual_guide_card_${topic.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = when (topic) {
                        VisualGuideTopic.WUDU, VisualGuideTopic.GHUSL -> Icons.Filled.WaterDrop
                        VisualGuideTopic.TAYAMMUM -> Icons.Filled.Landscape
                        VisualGuideTopic.MASAH -> Icons.Filled.Healing
                        VisualGuideTopic.SAJDAH_SAHW_WITR -> Icons.Filled.AutoAwesome
                        VisualGuideTopic.NAMAZ_FEMALE -> Icons.Filled.Woman
                        VisualGuideTopic.NAMAZ_MALE -> Icons.Filled.Man
                    },
                    contentDescription = null,
                    tint = colors.primaryAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = topic.title(lang),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.titleText,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = when (lang) {
                        AppLanguage.URDU -> "بڑا کر کے دیکھیں"
                        AppLanguage.ENGLISH -> "Expand 2D guide"
                        else -> "বড় করে দেখুন"
                    },
                    tint = colors.secondaryAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Image(
                painter = painterResource(id = topic.drawableRes),
                contentDescription = topic.title(lang),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFAF6EC))
            )
            Text(
                text = when (lang) {
                    AppLanguage.URDU -> "سلائیڈ کر کے ہر مرحلہ دیکھنے کے لیے ٹیپ کریں"
                    AppLanguage.ENGLISH -> "Tap to open step-by-step interactive slider"
                    else -> "ট্যাপ করে প্রতিটি ধাপ স্লাইড করে দেখুন"
                },
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText
            )
        }
    }

    if (showFullDialog) {
        VisualGuideFullscreenDialog(topic = topic, onDismiss = { showFullDialog = false })
    }
}

private fun splitStepHeadlineAndBody(rawStep: String): Pair<String, String> {
    val idx = rawStep.indexOf(':')
    val urduIdx = if (idx >= 0) idx else rawStep.indexOf('：')
    return if (urduIdx in 1 until (rawStep.length - 1)) {
        rawStep.substring(0, urduIdx).trim() to rawStep.substring(urduIdx + 1).trim()
    } else {
        "" to rawStep.trim()
    }
}

@Composable
private fun VisualGuideStepPager(
    topic: VisualGuideTopic,
    lang: AppLanguage
) {
    val colors = LocalLiquidGlassColors.current
    val steps = remember(topic, lang) { topic.steps(lang).ifEmpty { listOf(topic.subtitle(lang)) } }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { steps.size })
    val scope = rememberCoroutineScope()

    LaunchedEffect(topic) {
        pagerState.scrollToPage(0)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Topic title & step counter badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = topic.title(lang),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                Text(
                    text = topic.subtitle(lang),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedText
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("visual_guide_step_counter")
            ) {
                val stepLabel = when (lang) {
                    AppLanguage.URDU -> "مرحلہ ${formatDigits(pagerState.currentPage + 1, lang)} / ${formatDigits(steps.size, lang)}"
                    AppLanguage.ENGLISH -> "Step ${pagerState.currentPage + 1} / ${steps.size}"
                    else -> "ধাপ ${formatDigits(pagerState.currentPage + 1, lang)} / ${formatDigits(steps.size, lang)}"
                }
                Text(
                    text = stepLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // Swipeable HorizontalPager: 1 step per slide
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("visual_guide_horizontal_pager")
        ) { page ->
            val (stepHeading, stepGuidance) = remember(steps[page]) { splitStepHeadlineAndBody(steps[page]) }
            val stepChipText = when (lang) {
                AppLanguage.URDU -> "مرحلہ ${formatDigits(page + 1, lang)}"
                AppLanguage.ENGLISH -> "Step ${page + 1}"
                else -> "ধাপ ${formatDigits(page + 1, lang)}"
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.glassSurface,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("visual_guide_slide_$page")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = topic.drawableRes),
                            contentDescription = "${topic.title(lang)} — $stepChipText",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFFAF6EC))
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.primaryAccent,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                        ) {
                            Text(
                                text = stepChipText,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (stepHeading.isNotBlank()) {
                                Text(
                                    text = stepHeading,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.titleText
                                )
                            }
                            Text(
                                text = stepGuidance,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.bodyText
                            )
                        }
                    }
                }
            }
        }

        // Pager dot indicators
        if (steps.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(steps.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(8.dp)
                            .width(if (isSelected) 22.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) colors.primaryAccent
                                else colors.mutedText.copy(alpha = 0.35f)
                            )
                    )
                }
            }
        }

        // Previous / Next navigation controls (>=48dp touch targets)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                    scope.launch { pagerState.animateScrollToPage(prev) }
                },
                enabled = pagerState.currentPage > 0,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("visual_guide_prev_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "پچھلا"
                        AppLanguage.ENGLISH -> "Previous"
                        else -> "পূর্ববর্তী"
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Button(
                onClick = {
                    val next = (pagerState.currentPage + 1).coerceAtMost(steps.lastIndex)
                    scope.launch { pagerState.animateScrollToPage(next) }
                },
                enabled = pagerState.currentPage < steps.lastIndex,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("visual_guide_next_btn")
            ) {
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "اگلا"
                        AppLanguage.ENGLISH -> "Next"
                        else -> "পরবর্তী"
                    },
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualGuideHubDialog(
    initialGender: UserGenderMode,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    var selectedTopic by remember {
        mutableStateOf(
            if (initialGender == UserGenderMode.FEMALE) VisualGuideTopic.NAMAZ_FEMALE
            else VisualGuideTopic.NAMAZ_MALE
        )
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
                .padding(horizontal = 14.dp, vertical = 20.dp)
                .testTag("visual_guide_hub_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "۲ڈی تصویری گائیڈ (۷ موضوعات)"
                            AppLanguage.ENGLISH -> "2D Visual Fiqh Guide (7 Topics)"
                            else -> "২ডি চিত্র সহায়িকা (৭টি বিষয়)"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.titleText,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = when (lang) {
                                AppLanguage.URDU -> "بند کریں"
                                AppLanguage.ENGLISH -> "Close"
                                else -> "বন্ধ করুন"
                            },
                            tint = colors.titleText
                        )
                    }
                }

                // Selector Chips across all 7 topics (≥48dp touch targets)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    VisualGuideTopic.entries.forEach { topic ->
                        val active = selectedTopic == topic
                        val isPurification = topic in setOf(
                            VisualGuideTopic.WUDU,
                            VisualGuideTopic.GHUSL,
                            VisualGuideTopic.TAYAMMUM,
                            VisualGuideTopic.MASAH
                        )
                        val activeAccent = if (isPurification) colors.secondaryAccent else colors.primaryAccent
                        Surface(
                            onClick = { selectedTopic = topic },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) activeAccent else colors.glassSurface,
                            border = BorderStroke(1.dp, if (active) activeAccent else colors.glassBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("visual_guide_tab_${topic.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = topic.tabLabel(lang),
                                    color = if (active) Color.White else colors.titleText,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                VisualGuideStepPager(topic = selectedTopic, lang = lang)
            }
        }
    }
}

@Composable
fun VisualGuideFullscreenDialog(
    topic: VisualGuideTopic,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.glassSurfaceStrong,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "مرحلہ وار ۲ڈی رہنمائی"
                            AppLanguage.ENGLISH -> "Step-by-Step 2D Guide"
                            else -> "ধাপে ধাপে ২ডি চিত্র সহায়িকা"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.titleText,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = when (lang) {
                                AppLanguage.URDU -> "بند کریں"
                                AppLanguage.ENGLISH -> "Close"
                                else -> "বন্ধ করুন"
                            },
                            tint = colors.titleText
                        )
                    }
                }
                VisualGuideStepPager(topic = topic, lang = lang)
            }
        }
    }
}
