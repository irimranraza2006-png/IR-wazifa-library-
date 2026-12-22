package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Image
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
import androidx.compose.material3.TextButton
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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
        drawableRes = R.drawable.fg_male_vs_female_bn,
        titleBn = "পুরুষের নামাজের পদ্ধতি (পূর্ণাঙ্গ চিত্রসহ)",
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
        drawableRes = R.drawable.fg_female_takbir_qiyam_bn,
        titleBn = "মহিলাদের নামাজের পদ্ধতি (পূর্ণাঙ্গ চিত্রসহ)",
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
        drawableRes = R.drawable.fg_wudu_fard_zones_bn,
        titleBn = "ওযুর ৪টি ফরয (সীমানা চিত্রসহ)",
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
        drawableRes = R.drawable.fg_ghusl_fard_3_bn,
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
        drawableRes = R.drawable.fg_tayammum_steps_bn,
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
        drawableRes = R.drawable.fg_masah_khuff_bn,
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
        drawableRes = R.drawable.fg_witr_sahw_bn,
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

    @DrawableRes
    fun drawableFor(lang: AppLanguage): Int = when (this) {
        NAMAZ_MALE -> if (lang == AppLanguage.BANGLA) R.drawable.fg_male_vs_female_bn else R.drawable.fg_male_vs_female_en
        NAMAZ_FEMALE -> if (lang == AppLanguage.BANGLA) R.drawable.fg_female_takbir_qiyam_bn else R.drawable.fg_female_takbir_qiyam_en
        WUDU -> if (lang == AppLanguage.BANGLA) R.drawable.fg_wudu_fard_zones_bn else R.drawable.fg_wudu_fard_zones_en
        GHUSL -> if (lang == AppLanguage.BANGLA) R.drawable.fg_ghusl_fard_3_bn else R.drawable.fg_ghusl_fard_3_en
        TAYAMMUM -> if (lang == AppLanguage.BANGLA) R.drawable.fg_tayammum_steps_bn else R.drawable.fg_tayammum_steps_en
        MASAH -> if (lang == AppLanguage.BANGLA) R.drawable.fg_masah_khuff_bn else R.drawable.fg_masah_khuff_en
        SAJDAH_SAHW_WITR -> if (lang == AppLanguage.BANGLA) R.drawable.fg_witr_sahw_bn else R.drawable.fg_witr_sahw_en
    }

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

    fun subtitle(lang: AppLanguage, gender: UserGenderMode): String {
        if (this == GHUSL && gender == UserGenderMode.MALE) {
            return when (lang) {
                AppLanguage.URDU -> "مردوں کے لیے سر کے بالوں سمیت پورے جسم پر پانی بہانا فرض ہے"
                AppLanguage.ENGLISH -> "Men must pour water through all hair roots and across the entire body"
                AppLanguage.BANGLA -> "পুরুষদের মাথা ও দাঁড়ির গোড়াসহ সমস্ত দেহে পানি পৌঁছানো ফরয"
            }
        }
        return subtitle(lang)
    }

    fun steps(lang: AppLanguage): List<String> = when (lang) {
        AppLanguage.URDU -> stepsUr
        AppLanguage.ENGLISH -> stepsEn
        AppLanguage.BANGLA -> stepsBn
    }

    fun steps(lang: AppLanguage, gender: UserGenderMode): List<String> {
        if (this == SAJDAH_SAHW_WITR && gender == UserGenderMode.FEMALE) {
            return when (lang) {
                AppLanguage.URDU -> listOf(
                    "۱۔ وتر قنوت: تیسری رکعت میں قراءت کے بعد دوپٹے کے اندر سے کندھوں تک ہاتھ اٹھا کر تکبیر کہیں، سینے پر ہاتھ باندھیں اور دعائے قنوت پڑھیں۔",
                    "۲۔ سجدہ سہو (سلام): آخری قعدہ میں بائیں سرین پر بیٹھ کر صرف التحیات پڑھیں اور دائیں جانب ایک سلام پھیریں۔",
                    "۳۔ تکمیلِ نماز: سمٹ کر دو سجدے کریں، پھر دوبارہ بیٹھ کر التحیات، درود شریف اور دعا پڑھ کر دونوں طرف سلام پھیر دیں۔"
                )
                AppLanguage.ENGLISH -> listOf(
                    "1. Witr Qunoot: In the 3rd rakat after Qira'at, raise hands up to the shoulders inside your scarf, fold hands gently over the chest, and recite Dua Qunoot.",
                    "2. Sajdah Sahw (Salam): Sit modestly on the left hip with both feet rightwards, recite Tashahhud only, and turn once to the right with Salam.",
                    "3. Completion: Perform two compact Sajdahs, sit again to recite Tashahhud, Durood, and Dua, then complete Salam to both sides."
                )
                AppLanguage.BANGLA -> listOf(
                    "১. বিতর কুনুত: বিতর নামাজে ৩য় রাকাতে কিরাতের পর ওড়নার ভেতরে কাঁধ পর্যন্ত হাত তুলে তাকবীর বলে বুকের ওপর হাত বেঁধে দোয়ায়ে কুনুত পড়া ওয়াজিব।",
                    "২. সিজদায়ে সাহু (সালাম): শেষ বৈঠকে নিতম্বের ওপর বসে উভয় পা ডান দিকে রেখে কেবল তাশাহ্‌হুদ পড়ে ডান দিকে এক সালাম ফেরান।",
                    "৩. সিজদা ও সমাপ্তি: সংকুচিতভাবে পরপর ২টি সিজদা করে আবার বসে তাশাহ্‌হুদ, দরূদ শরীফ ও দোয়ায়ে মাসূরা পড়ে উভয় দিকে সালাম ফেরান।"
                )
            }
        }
        if (this == GHUSL && gender == UserGenderMode.MALE) {
            return when (lang) {
                AppLanguage.URDU -> listOf(
                    "۱۔ کلی کرنا: اس طرح کلی کرنا کہ پورے منہ میں پانی پہنچ جائے (روزہ نہ ہو تو غرغرہ بھی سنت ہے)۔",
                    "۲۔ ناک میں پانی: ناک کی نرم ہڈی تک پانی پہنچانا۔",
                    "۳۔ پورا جسم دھونا: سر کے بالوں اور داڑھی کی جڑوں سے پاؤں کے تلووں تک پورا جسم دھونا کہ ایک بال بھی خشک نہ رہے۔"
                )
                AppLanguage.ENGLISH -> listOf(
                    "1. Rinse Mouth: Rinse the mouth thoroughly so water reaches every part (gargle if not fasting).",
                    "2. Clean Nostrils: Draw water up to the soft bone of the nostrils.",
                    "3. Wash Whole Body: Pour water over head hair, beard roots, and the entire body down to the soles leaving nothing dry."
                )
                AppLanguage.BANGLA -> listOf(
                    "১. কুলি করা: ভালোভাবে কুলি করা (রোজা না থাকলে গড়গড়াসহ মুখের ভেতরের প্রতিটি অংশে পানি পৌঁছানো)।",
                    "২. নাকে পানি: নাকের নরম জায়গা পর্যন্ত পানি পৌঁছানো।",
                    "৩. সারা দেহ ধৌত: মাথার চুল ও দাঁড়ির গোড়া থেকে পায়ের তলা পর্যন্ত সম্পূর্ণ শরীরে পানি পৌঁছানো যেন একটি চুলও শুকনো না থাকে।"
                )
            }
        }
        return steps(lang)
    }

    companion object {
        fun topicsForGender(gender: UserGenderMode): List<VisualGuideTopic> {
            val namazTopic = if (gender == UserGenderMode.FEMALE) NAMAZ_FEMALE else NAMAZ_MALE
            return listOf(
                namazTopic,
                WUDU,
                GHUSL,
                TAYAMMUM,
                MASAH,
                SAJDAH_SAHW_WITR
            )
        }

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
    val settings = LocalAppSettings.current
    val lang = settings.language
    val gender = when (topic) {
        VisualGuideTopic.NAMAZ_FEMALE -> UserGenderMode.FEMALE
        VisualGuideTopic.NAMAZ_MALE -> UserGenderMode.MALE
        else -> settings.userGenderMode
    }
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
                    imageVector = topicIcon(topic),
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF8F5EE)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = topic.drawableFor(lang)),
                    contentDescription = topic.title(lang),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 10f)
                )
            }
            Text(
                text = when (lang) {
                    AppLanguage.URDU -> "مکمل کتاب کی شکل میں ہر مرحلہ دیکھنے کے لیے ٹیپ کریں"
                    AppLanguage.ENGLISH -> "Tap to open full-screen chapter-by-chapter 2D guide"
                    else -> "ট্যাপ করে পূর্ণ-স্ক্রিন কিতাব আকারে প্রতিটি ধাপ দেখুন"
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

private fun topicIcon(topic: VisualGuideTopic) = when (topic) {
    VisualGuideTopic.WUDU, VisualGuideTopic.GHUSL -> Icons.Filled.WaterDrop
    VisualGuideTopic.TAYAMMUM -> Icons.Filled.Landscape
    VisualGuideTopic.MASAH -> Icons.Filled.Healing
    VisualGuideTopic.SAJDAH_SAHW_WITR -> Icons.Filled.AutoAwesome
    VisualGuideTopic.NAMAZ_FEMALE -> Icons.Filled.Woman
    VisualGuideTopic.NAMAZ_MALE -> Icons.Filled.Man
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
    lang: AppLanguage,
    gender: UserGenderMode,
    chapterNumber: Int? = null,
    onNextChapter: (() -> Unit)? = null
) {
    val colors = LocalLiquidGlassColors.current
    val steps = remember(topic, lang, gender) {
        topic.steps(lang, gender).ifEmpty { listOf(topic.subtitle(lang, gender)) }
    }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { steps.size })
    val scope = rememberCoroutineScope()
    // 0 = Steps & 2D Chart, 1 = Correct vs Wrong, 2 = Detailed Book Reading
    var activeTab by remember(topic) { mutableStateOf(0) }
    val comparePairs = remember(topic, lang, gender) { correctWrongPairsFor(topic, lang, gender) }
    val readingSections = remember(topic, lang, gender) { detailedReadingSectionsFor(topic, lang, gender) }

    LaunchedEffect(topic) {
        pagerState.scrollToPage(0)
        activeTab = 0
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Chapter title + step badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (chapterNumber != null) {
                    val babPrefix = when (lang) {
                        AppLanguage.URDU -> "باب ${formatDigits(chapterNumber, lang)}"
                        AppLanguage.ENGLISH -> "Chapter $chapterNumber"
                        else -> "বাব ${formatDigits(chapterNumber, lang)}"
                    }
                    Text(
                        text = babPrefix,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.secondaryAccent
                    )
                }
                Text(
                    text = topic.title(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.primaryAccent
                )
                Text(
                    text = topic.subtitle(lang, gender),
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
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // 3-Mode Pill Selector: Steps & Chart | Correct vs Wrong | Detailed Reading
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Triple(
                    0,
                    when (lang) {
                        AppLanguage.URDU -> "تصویری مراحل"
                        AppLanguage.ENGLISH -> "Steps & Chart"
                        else -> "ধাপ ও চিত্র"
                    },
                    "visual_guide_mode_steps"
                ),
                Triple(
                    1,
                    when (lang) {
                        AppLanguage.URDU -> "صحیح بمقابلہ غلط"
                        AppLanguage.ENGLISH -> "Correct vs Wrong"
                        else -> "সঠিক বনাম ভুল"
                    },
                    "visual_guide_mode_compare"
                ),
                Triple(
                    2,
                    when (lang) {
                        AppLanguage.URDU -> "مفصل مطالعہ"
                        AppLanguage.ENGLISH -> "Detailed Guide"
                        else -> "বিস্তারিত পড়ুন"
                    },
                    "visual_guide_mode_read"
                )
            ).forEach { (idx, label, tag) ->
                val selected = activeTab == idx
                Surface(
                    onClick = { activeTab = idx },
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) colors.primaryAccent else colors.glassSurfaceStrong,
                    border = BorderStroke(
                        1.dp,
                        if (selected) colors.primaryAccent else colors.glassBorder
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(tag)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (selected) Color.White else colors.titleText,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        if (activeTab == 0) {
        // Swipeable HorizontalPager: distinct 2D pose + camera angle per step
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
                shape = RoundedCornerShape(20.dp),
                color = colors.glassSurface,
                border = BorderStroke(1.dp, colors.glassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("visual_guide_slide_$page")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val chartGallery = remember(topic, lang, gender) {
                        val cardIds = when (topic) {
                            VisualGuideTopic.NAMAZ_MALE -> listOf(
                                "male_takbir",
                                "male_feet_qiyam",
                                "male_hands_clasp",
                                "male_ruku",
                                "male_sajdah",
                                "sajdah_toes",
                                "male_qadah",
                                "tashahhud_finger",
                                "hands_detail",
                                "salam_turning",
                                "male_vs_female"
                            )
                            VisualGuideTopic.NAMAZ_FEMALE -> listOf(
                                "female_takbir_qiyam",
                                "female_ruku",
                                "female_sajdah",
                                "sajdah_toes",
                                "female_qadah",
                                "male_vs_female",
                                "tashahhud_finger",
                                "salam_turning"
                            )
                            VisualGuideTopic.WUDU -> listOf("wudu_fard_zones", "wudu_dry_spots")
                            VisualGuideTopic.GHUSL -> if (gender == UserGenderMode.FEMALE) {
                                listOf("ghusl_fard_3", "ghusl_female_zones", "ghusl_male_zones")
                            } else {
                                listOf("ghusl_fard_3", "ghusl_male_zones", "ghusl_female_zones")
                            }
                            VisualGuideTopic.TAYAMMUM -> listOf("tayammum_steps")
                            VisualGuideTopic.MASAH -> listOf("masah_khuff")
                            VisualGuideTopic.SAJDAH_SAHW_WITR -> listOf("witr_sahw")
                        }
                        val byId = FiqhGuideCatalog.allCards.associateBy { it.id }
                        cardIds.mapNotNull { id ->
                            byId[id]?.let { card -> card.imageFor(lang) to card.title(lang) }
                        }.ifEmpty {
                            listOf(topic.drawableFor(lang) to topic.title(lang))
                        }
                    }
                    var selectedChartIdx by remember(topic, page) {
                        mutableStateOf(page.coerceIn(0, chartGallery.lastIndex))
                    }
                    var zoomedResId by remember { mutableStateOf<Int?>(null) }

                    val safeChartIdx = selectedChartIdx.coerceIn(0, chartGallery.lastIndex)
                    val activeChart = chartGallery[safeChartIdx]

                    if (chartGallery.size > 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chartGallery.forEachIndexed { idx, (_, chipLabel) ->
                                val selected = idx == safeChartIdx
                                Surface(
                                    onClick = { selectedChartIdx = idx },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) colors.primaryAccent else colors.glassSurfaceStrong,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) colors.primaryAccent else colors.glassBorder
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("visual_guide_chart_chip_$idx")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = chipLabel,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) Color.White else colors.titleText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF8F5EE))
                            .clickable { zoomedResId = activeChart.first }
                            .testTag("visual_guide_zoomable_image")
                    ) {
                        Image(
                            painter = painterResource(id = activeChart.first),
                            contentDescription = "${topic.title(lang)} - ${activeChart.second}",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.primaryAccent,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "$stepChipText • ${activeChart.second}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xCC0E1726),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ZoomIn,
                                    contentDescription = "Zoom",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "بڑا دیکھیں"
                                        AppLanguage.ENGLISH -> "Tap to Zoom"
                                        else -> "বড় করে দেখুন"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                        }
                    }

                    if (zoomedResId != null) {
                        ZoomableGuideImageDialog(
                            drawableRes = zoomedResId!!,
                            title = "${topic.title(lang)} — ${activeChart.second}",
                            onDismiss = { zoomedResId = null }
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (stepHeading.isNotBlank()) {
                                Text(
                                    text = stepHeading,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.titleText
                                )
                            }
                            Text(
                                text = stepGuidance,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.bodyText
                            )
                        }
                    }
                }
            }
        }

        // Step page indicator dots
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
                            .padding(horizontal = 3.dp)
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
                shape = RoundedCornerShape(14.dp),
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

            val atLastStep = pagerState.currentPage >= steps.lastIndex
            if (atLastStep && onNextChapter != null) {
                Button(
                    onClick = onNextChapter,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.secondaryAccent),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("visual_guide_next_bab_btn")
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "اگلا باب"
                            AppLanguage.ENGLISH -> "Next Bab"
                            else -> "পরবর্তী বাব"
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
            } else {
                Button(
                    onClick = {
                        val next = (pagerState.currentPage + 1).coerceAtMost(steps.lastIndex)
                        scope.launch { pagerState.animateScrollToPage(next) }
                    },
                    enabled = !atLastStep,
                    shape = RoundedCornerShape(14.dp),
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
        } else if (activeTab == 1) {
            // Correct vs Wrong comparison cards (Green Check vs Red Cross)
            val correctGreen = Color(0xFF15803D)
            val wrongRed = Color(0xFFB91C1C)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("visual_guide_compare_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                comparePairs.forEachIndexed { idx, pair ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${formatDigits(idx + 1, lang)}. ${pair.title}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.titleText
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = correctGreen.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                                border = BorderStroke(1.dp, correctGreen.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "Correct",
                                        tint = if (colors.isDark) Color(0xFF4ADE80) else correctGreen,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "صحیح طریقہ"
                                                AppLanguage.ENGLISH -> "Correct"
                                                else -> "সঠিক নিয়ম"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (colors.isDark) Color(0xFF86EFAC) else correctGreen
                                        )
                                        Text(
                                            text = pair.correct,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.bodyText
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = wrongRed.copy(alpha = if (colors.isDark) 0.18f else 0.09f),
                                border = BorderStroke(1.dp, wrongRed.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Cancel,
                                        contentDescription = "Wrong",
                                        tint = if (colors.isDark) Color(0xFFF87171) else wrongRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "عام غلطی / بچیں"
                                                AppLanguage.ENGLISH -> "Wrong / Avoid"
                                                else -> "ভুল / যা করবেন না"
                                            },
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (colors.isDark) Color(0xFFFCA5A5) else wrongRed
                                        )
                                        Text(
                                            text = pair.wrong,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.bodyText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Full Book-Style Detailed Reading View
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("visual_guide_detailed_read_list"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                readingSections.forEach { section ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = colors.primaryAccent
                            )
                            Text(
                                text = section.body,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.12f
                                ),
                                color = colors.bodyText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VisualGuideHubDialog(
    initialGender: UserGenderMode,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val orderedCategories = remember(initialGender) {
        FiqhGuideCatalog.orderedCategories(initialGender)
    }
    var selectedCategory by remember { mutableStateOf<FiqhGuideCategory?>(null) }
    var zoomedCard by remember { mutableStateOf<FiqhGuideCard?>(null) }
    var detailTopic by remember { mutableStateOf<VisualGuideTopic?>(null) }

    val visibleSections = remember(selectedCategory, orderedCategories) {
        val cats = if (selectedCategory != null) listOf(selectedCategory!!) else orderedCategories
        cats.map { cat -> cat to FiqhGuideCatalog.cardsFor(cat) }
    }
    val totalVisibleCount = remember(visibleSections) {
        visibleSections.sumOf { it.second.size }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler {
            when {
                zoomedCard != null -> zoomedCard = null
                detailTopic != null -> detailTopic = null
                selectedCategory != null -> selectedCategory = null
                else -> onDismiss()
            }
        }

        Surface(
            color = colors.bgBottom,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("visual_guide_hub_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Full-screen Book Top Bar
                Surface(
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("visual_guide_back_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = when (lang) {
                                    AppLanguage.URDU -> "واپس"
                                    AppLanguage.ENGLISH -> "Back"
                                    else -> "ফিরে যান"
                                },
                                tint = colors.titleText
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "۲ڈی فقہ و نماز کتاب"
                                        AppLanguage.ENGLISH -> "2D Fiqh & Salah Kitab"
                                        else -> "২ডি ফিকহ ও নামায কিতাব"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.titleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            val countBadge = when (lang) {
                                AppLanguage.URDU -> "${formatDigits(totalVisibleCount, lang)} تصاویر • اردو تفصیلات"
                                AppLanguage.ENGLISH -> "$totalVisibleCount Illustrated Cards • English"
                                else -> "${formatDigits(totalVisibleCount, lang)}টি চিত্র • বাংলা ব্যাখ্যা"
                            }
                            Text(
                                text = countBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Category Filter Pills (>=48dp touch targets)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val allSelected = selectedCategory == null
                    Surface(
                        onClick = { selectedCategory = null },
                        shape = RoundedCornerShape(999.dp),
                        color = if (allSelected) colors.primaryAccent else colors.glassSurfaceStrong,
                        border = BorderStroke(
                            1.dp,
                            if (allSelected) colors.primaryAccent else colors.glassBorder
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("visual_guide_cat_all")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "سبھی (${formatDigits(FiqhGuideCatalog.allCards.size, lang)})"
                                    AppLanguage.ENGLISH -> "All (${FiqhGuideCatalog.allCards.size})"
                                    else -> "সবগুলো (${formatDigits(FiqhGuideCatalog.allCards.size, lang)})"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (allSelected) Color.White else colors.titleText,
                                maxLines = 1
                            )
                        }
                    }

                    orderedCategories.forEach { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            onClick = { selectedCategory = category },
                            shape = RoundedCornerShape(999.dp),
                            color = if (isSelected) colors.primaryAccent else colors.glassSurfaceStrong,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("visual_guide_cat_${category.name.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Text(
                                    text = category.chipLabel(lang),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) Color.White else colors.titleText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                // Categorized Textbook Cards List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("visual_guide_catalog_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    visibleSections.forEach { (category, cards) ->
                        item(key = "section_${category.name}") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.10f),
                                border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = category.title(lang),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.primaryAccent,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = colors.primaryAccent
                                    ) {
                                        Text(
                                            text = formatDigits(cards.size, lang),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        items(cards, key = { it.id }) { card ->
                            FiqhGuideCardItem(
                                card = card,
                                lang = lang,
                                onZoom = { zoomedCard = card },
                                onOpenDetails = { detailTopic = card.linkedTopic }
                            )
                        }
                    }
                }
            }
        }
    }

    zoomedCard?.let { card ->
        ZoomableGuideImageDialog(
            drawableRes = card.imageFor(lang),
            title = card.title(lang),
            onDismiss = { zoomedCard = null }
        )
    }

    detailTopic?.let { topic ->
        VisualGuideFullscreenDialog(
            topic = topic,
            onDismiss = { detailTopic = null }
        )
    }
}

@Composable
private fun FiqhGuideCardItem(
    card: FiqhGuideCard,
    lang: AppLanguage,
    onZoom: () -> Unit,
    onOpenDetails: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val warmIvory = Color(0xFFF8F5EE)

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(1.dp, colors.glassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("fiqh_card_${card.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(warmIvory)
                    .clickable(onClick = onZoom)
                    .testTag("fiqh_card_image_${card.id}")
            ) {
                Image(
                    painter = painterResource(id = card.imageFor(lang)),
                    contentDescription = card.title(lang),
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xCC0E1726),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ZoomIn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "بڑا دیکھیں"
                                AppLanguage.ENGLISH -> "Zoom"
                                else -> "বড় দেখুন"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = card.title(lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = colors.titleText
                )
                Text(
                    text = card.summary(lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.bodyText
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                    border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = card.keyPoint(lang),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.secondaryAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onZoom,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("fiqh_card_zoom_${card.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.ZoomIn,
                        contentDescription = null,
                        tint = colors.primaryAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "بڑا کر کے دیکھیں"
                            AppLanguage.ENGLISH -> "Zoom Card"
                            else -> "জুম করে দেখুন"
                        },
                        color = colors.primaryAccent,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onOpenDetails,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("fiqh_card_details_${card.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "مفصل فقہی حکم"
                            AppLanguage.ENGLISH -> "Full Fiqh Guide"
                            else -> "বিস্তারিত বিধান"
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
    val settings = LocalAppSettings.current
    val lang = settings.language
    val effectiveGender = when (topic) {
        VisualGuideTopic.NAMAZ_FEMALE -> UserGenderMode.FEMALE
        VisualGuideTopic.NAMAZ_MALE -> UserGenderMode.MALE
        else -> settings.userGenderMode
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler { onDismiss() }

        Surface(
            color = colors.bgBottom,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("visual_guide_fullscreen_dialog")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("visual_guide_fullscreen_back")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = when (lang) {
                                    AppLanguage.URDU -> "واپس"
                                    AppLanguage.ENGLISH -> "Back"
                                    else -> "ফিরে যান"
                                },
                                tint = colors.titleText
                            )
                        }
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "مرحلہ وار ۲ڈی کتاب"
                                AppLanguage.ENGLISH -> "Step-by-Step 2D Kitab"
                                else -> "ধাপে ধাপে ২ডি কিতাব"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    VisualGuideStepPager(
                        topic = topic,
                        lang = lang,
                        gender = effectiveGender
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomableGuideImageDialog(
    drawableRes: Int,
    title: String,
    onDismiss: () -> Unit
) {
    var scale by remember(drawableRes) { mutableStateOf(1f) }
    var offsetX by remember(drawableRes) { mutableStateOf(0f) }
    var offsetY by remember(drawableRes) { mutableStateOf(0f) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF5070D18))
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("visual_guide_zoom_dialog")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(drawableRes) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = nextScale
                            if (nextScale > 1.02f) {
                                val maxX = (size.width * (nextScale - 1f)) / 2f
                                val maxY = (size.height * (nextScale - 1f)) / 2f
                                offsetX = (offsetX + pan.x).coerceIn(-maxX, maxX)
                                offsetY = (offsetY + pan.y).coerceIn(-maxY, maxY)
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    }
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        if (scale > 1.05f) {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF8F5EE))
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offsetX
                            translationY = offsetY
                        }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color(0xCC070D18))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("visual_guide_zoom_close_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close Zoom",
                        tint = Color.White
                    )
                }
            }

            val lang = LocalAppSettings.current.language
            Surface(
                color = Color(0xCC0E1726),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 20.dp)
            ) {
                Text(
                    text = when {
                        scale > 1.05f && lang == AppLanguage.URDU -> "${String.format("%.1f", scale)}× • ٹیپ کر کے ری سیٹ کریں"
                        scale > 1.05f && lang == AppLanguage.ENGLISH -> "${String.format("%.1f", scale)}× • Tap to reset"
                        scale > 1.05f -> "${String.format("%.1f", scale)}× • ট্যাপ করলে রিসেট হবে"
                        lang == AppLanguage.URDU -> "دو انگلیوں سے زوم کر کے تفصیلات دیکھیں"
                        lang == AppLanguage.ENGLISH -> "Pinch with two fingers to zoom in on details"
                        else -> "দুই আঙুলে জুম করে হাত, আঙুল ও পায়ের অবস্থান দেখুন"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}
