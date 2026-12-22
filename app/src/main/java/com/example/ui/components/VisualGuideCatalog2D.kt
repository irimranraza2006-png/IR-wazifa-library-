package com.example.ui.components

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.UserGenderMode

enum class FiqhGuideCategory(
    val titleBn: String,
    val titleUr: String,
    val titleEn: String,
    val chipBn: String,
    val chipUr: String,
    val chipEn: String
) {
    TAHARAH(
        titleBn = "১. তাহারাত ও পবিত্রতা (গোসল, ওযু, তায়াম্মুম ও মাসাহ)",
        titleUr = "۱۔ طہارت و پاکیزگی (غسل، وضو، تیمم اور مسح)",
        titleEn = "1. Purification — Taharah (Ghusl, Wudu, Tayammum & Masah)",
        chipBn = "তাহারাত",
        chipUr = "طہارت",
        chipEn = "Taharah"
    ),
    SALAH_MALE(
        titleBn = "২. পুরুষের নামায (হানাফী মাযহাব)",
        titleUr = "۲۔ مردوں کی نماز (حنفی طریقہ)",
        titleEn = "2. Male Salah Postures (Hanafi)",
        chipBn = "পুরুষ নামায",
        chipUr = "مردوں کی نماز",
        chipEn = "Male Salah"
    ),
    SALAH_FEMALE(
        titleBn = "৩. মহিলাদের নামায (শালীন ও সংকুচিত ভঙ্গি)",
        titleUr = "۳۔ خواتین کی نماز (سمٹا ہوا حنفی طریقہ)",
        titleEn = "3. Female Salah Postures (Hanafi)",
        chipBn = "মহিলা নামায",
        chipUr = "خواتین کی نماز",
        chipEn = "Female Salah"
    ),
    DETAILS_WITR(
        titleBn = "৪. মূল পার্থক্য, হাত-আঙুল, সালাম, বিতর ও সিজদায়ে সাহু",
        titleUr = "۴۔ فرق، ہاتھ کی انگلیاں، سلام، وتر اور سجدہ سہو",
        titleEn = "4. Differences, Hands, Salam, Witr & Sajdah Sahw",
        chipBn = "হাত ও সাহু",
        chipUr = "وتر و سہو",
        chipEn = "Witr & Details"
    ),
    ROZA_TIMINGS(
        titleBn = "৫. রোযা ও সূর্যের নিষিদ্ধ সময়",
        titleUr = "۵۔ روزہ اور نماز کے مکروہ اوقات",
        titleEn = "5. Fasting (Roza) & Forbidden Prayer Times",
        chipBn = "রোযা ও সময়",
        chipUr = "روزہ و اوقات",
        chipEn = "Roza & Sun"
    );

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.BANGLA -> titleBn
    }

    fun chipLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> chipUr
        AppLanguage.ENGLISH -> chipEn
        AppLanguage.BANGLA -> chipBn
    }
}

data class FiqhGuideCard(
    val id: String,
    val category: FiqhGuideCategory,
    val linkedTopic: VisualGuideTopic,
    @DrawableRes val drawableBn: Int,
    @DrawableRes val drawableEn: Int,
    val titleBn: String,
    val titleUr: String,
    val titleEn: String,
    val summaryBn: String,
    val summaryUr: String,
    val summaryEn: String,
    val keyPointBn: String,
    val keyPointUr: String,
    val keyPointEn: String
) {
    /**
     * Per user instruction:
     * - Bangla app language -> Bangla illustrated card
     * - English or Urdu app language -> English illustrated card (with respective EN/UR text details)
     */
    @DrawableRes
    fun imageFor(lang: AppLanguage): Int =
        if (lang == AppLanguage.BANGLA) drawableBn else drawableEn

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.BANGLA -> titleBn
    }

    fun summary(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> summaryUr
        AppLanguage.ENGLISH -> summaryEn
        AppLanguage.BANGLA -> summaryBn
    }

    fun keyPoint(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> keyPointUr
        AppLanguage.ENGLISH -> keyPointEn
        AppLanguage.BANGLA -> keyPointBn
    }
}

object FiqhGuideCatalog {
    val allCards: List<FiqhGuideCard> = listOf(
        // === 1. TAHARAH (7 cards) ===
        FiqhGuideCard(
            id = "wudu_fard_zones",
            category = FiqhGuideCategory.TAHARAH,
            linkedTopic = VisualGuideTopic.WUDU,
            drawableBn = R.drawable.fg_wudu_fard_zones_bn,
            drawableEn = R.drawable.fg_wudu_fard_zones_en,
            titleBn = "ওযুর ৪টি ফরয (সীমানা চিত্র)",
            titleUr = "وضو کے ۴ فرائض (مکمل حدیں)",
            titleEn = "4 Fard Acts of Wudu (Exact Boundaries)",
            summaryBn = "মুখমণ্ডল, কনুইসহ দুই হাত, এক-চতুর্থাংশ মাথা মাসাহ এবং টাখনুসহ দুই পা ধোয়ার নির্ধারিত সীমানা।",
            summaryUr = "پورا چہرہ، کہنیوں سمیت ہاتھ، چوتھائی سر کا مسح اور ٹخنوں سمیت دونوں پاؤں دھونے کی شرعی حدود۔",
            summaryEn = "Mandatory boundaries for washing the face, arms with elbows, 1/4 head Masah, and feet with ankles.",
            keyPointBn = "ফরয অংশের চুল পরিমাণ স্থানও শুকনো থাকলে ওযু হবে না।",
            keyPointUr = "فرض حصے میں بال برابر بھی خشک جگہ باقی نہ رہے۔",
            keyPointEn = "Not even a hair-breadth spot may remain dry."
        ),
        FiqhGuideCard(
            id = "wudu_dry_spots",
            category = FiqhGuideCategory.TAHARAH,
            linkedTopic = VisualGuideTopic.WUDU,
            drawableBn = R.drawable.fg_wudu_dry_spots_bn,
            drawableEn = R.drawable.fg_wudu_dry_spots_en,
            titleBn = "ওযুর সতর্কতা: শুকনো স্থান (সঠিক বনাম ভুল)",
            titleUr = "وضو میں احتیاط: خشک رہ جانے والی جگہیں",
            titleEn = "Wudu Warnings: Common Dry Spots",
            summaryBn = "কনুই, গোড়ালি, টাখনু এবং আঁটসাঁট আংটি বা ঘড়ির নিচে পানি পৌঁছানোর সঠিক বনাম ভুল তুলনা।",
            summaryUr = "کہنی، ایڑی، ٹخنے اور تنگ انگوٹھی یا گھڑی کے نیچے پانی پہنچانے کا صحیح بمقابلہ غلط موازنہ۔",
            summaryEn = "Compare proper washing of elbows, heels, ankles, and beneath rings/watches vs dry missed spots.",
            keyPointBn = "আংটি/ঘড়ি ঘুরিয়ে নিচে পানি পৌঁছান ও গোড়ালি ভালোভাবে ঘষে ধৌত করুন।",
            keyPointUr = "انگوٹھی/گھڑی ہلا کر نیچے پانی پہنچائیں اور ایڑیاں اچھی طرح دھوئیں۔",
            keyPointEn = "Move tight rings/watches and inspect heels thoroughly."
        ),
        FiqhGuideCard(
            id = "ghusl_fard_3",
            category = FiqhGuideCategory.TAHARAH,
            linkedTopic = VisualGuideTopic.GHUSL,
            drawableBn = R.drawable.fg_ghusl_fard_3_bn,
            drawableEn = R.drawable.fg_ghusl_fard_3_en,
            titleBn = "গোসলের ৩টি ফরয (চিত্রসহ)",
            titleUr = "غسل کے ۳ فرائض (تصویری رہنمائی)",
            titleEn = "3 Fard Acts of Ghusl",
            summaryBn = "ভালোভাবে কুলি করা (মাযমাযাহ), নাকের নরম হাড় পর্যন্ত পানি দেওয়া (ইস্তিনশাক) এবং সম্পূর্ণ দেহে পানি পৌঁছানো।",
            summaryUr = "اچھی طرح کلی کرنا، ناک کی نرم ہڈی تک پانی پہنچانا اور پورے جسم پر اس طرح پانی بہانا کہ کوئی جگہ خشک نہ رہے۔",
            summaryEn = "Thoroughly rinsing mouth, cleaning up to soft nasal bone, and washing the entire outer body.",
            keyPointBn = "রোজা না থাকলে কুলিতে গড়গড়া করা সুন্নাত।",
            keyPointUr = "روزہ نہ ہو تو غرغرہ کرنا سنت ہے، اور استنجاء پہلے مکمل کریں۔",
            keyPointEn = "Perform Istinja first; gargle when not fasting."
        ),
        FiqhGuideCard(
            id = "ghusl_male_zones",
            category = FiqhGuideCategory.TAHARAH,
            linkedTopic = VisualGuideTopic.GHUSL,
            drawableBn = R.drawable.fg_ghusl_male_zones_bn,
            drawableEn = R.drawable.fg_ghusl_male_zones_en,
            titleBn = "পুরুষের গোসল: পানি পৌঁছানোর গুরুত্বপূর্ণ স্থান",
            titleUr = "مردوں کا غسل: پانی پہنچانے کے اہم مقامات",
            titleEn = "Male Ghusl: Key Water-Reach Zones",
            summaryBn = "মাথার চুল, দাঁড়ি-গোঁফের গোড়া, কানের ভাঁজ, নাভি, বগল, চামড়ার ভাঁজ এবং পায়ের আঙুলের ফাঁক।",
            summaryUr = "سر کے بالوں، داڑھی اور مونچھ کی جڑوں، کان کی تہوں، ناف، بغل اور پاؤں کی انگلیوں تک پانی پہنچانا۔",
            summaryEn = "Ensure water reaches scalp, beard/mustache roots, ears, navel, underarms, folds, and between toes.",
            keyPointBn = "পুরুষের বড় চুল বাঁধা থাকলেও খুলে গোড়াসহ ভেজানো ফরয।",
            keyPointUr = "مرد کے لمبے بال گندھے ہوں تو کھول کر دھونا فرض ہے۔",
            keyPointEn = "Men must undo tied hair so every root gets wet."
        ),
        FiqhGuideCard(
            id = "ghusl_female_zones",
            category = FiqhGuideCategory.TAHARAH,
            linkedTopic = VisualGuideTopic.GHUSL,
            drawableBn = R.drawable.fg_ghusl_female_zones_bn,
            drawableEn = R.drawable.fg_ghusl_female_zones_en,
            titleBn = "মহিলাদের গোসল: বেণী ও গুরুত্বপূর্ণ স্থান",
            titleUr = "خواتین کا غسل: چوٹی اور اہم مقامات",
            titleEn = "Female Ghusl: Braided Hair & Key Zones",
            summaryBn = "গুঁথা বেণী না খুলে প্রতিটি চুলের গোড়া ও মাথার ত্বকে পানি পৌঁছানোর হানাফী বিধান এবং শরীরের ভাঁজসমূহ।",
            summaryUr = "حنفی فقہ کے مطابق گندھی چوٹی کھولے بغیر ہر بال کی جڑ اور کھال تک پانی پہنچانا کافی ہے۔",
            summaryEn = "Hanafi ruling: braids need not be undone if water reliably reaches every root and scalp underneath.",
            keyPointBn = "চুল খোলা থাকলে আগা থেকে গোড়া সম্পূর্ণ ভেজানো ফরয।",
            keyPointUr = "بال کھلے ہوں تو جڑ سے سرے تک مکمل بھگونا فرض ہے۔",
            keyPointEn = "Loose hair must be completely wetted root to tip."
        ),
        FiqhGuideCard(
            id = "tayammum_steps",
            category = FiqhGuideCategory.TAHARAH,
            linkedTopic = VisualGuideTopic.TAYAMMUM,
            drawableBn = R.drawable.fg_tayammum_steps_bn,
            drawableEn = R.drawable.fg_tayammum_steps_en,
            titleBn = "তায়াম্মুমের ৩টি ফরয (ধাপে ধাপে)",
            titleUr = "تیمم کے ۳ فرائض (مرحلہ وار)",
            titleEn = "3 Fard Acts of Tayammum",
            summaryBn = "পানি না থাকলে বা অসুস্থতায় পাক মাটি/পাথর দিয়ে নিয়তসহ মুখমণ্ডল ও কনুইসহ দুই হাত মাসাহ করা।",
            summaryUr = "پانی نہ ملنے یا شرعی عذر میں نیت کر کے پاک مٹی سے پورے چہرے اور کہنیوں سمیت ہاتھوں کا مسح کرنا۔",
            summaryEn = "Intention, first strike wiping the full face, second strike wiping both arms including elbows.",
            keyPointBn = "মাটি, পাথর বা বালি ব্যতীত প্লাস্টিক/লোহা/রঙ করা দেয়ালে তায়াম্মুম হয় না।",
            keyPointUr = "پلاسٹک، لوہے یا پینٹ والی دیوار پر تیمم جائز نہیں۔",
            keyPointEn = "Use natural earth/stone only — never plastic, metal, or paint."
        ),
        FiqhGuideCard(
            id = "masah_khuff",
            category = FiqhGuideCategory.TAHARAH,
            linkedTopic = VisualGuideTopic.MASAH,
            drawableBn = R.drawable.fg_masah_khuff_bn,
            drawableEn = R.drawable.fg_masah_khuff_en,
            titleBn = "চামড়ার মোজা (খুফফাইন) ও ব্যান্ডেজে মাসাহ",
            titleUr = "چمڑے کے موزوں (خفین) اور پٹی پر مسح",
            titleEn = "Masah on Leather Socks & Bandages",
            summaryBn = "মোজার ওপরের পিঠে ৩ আঙুল দিয়ে নিচ থেকে ওপরে মাসাহ এবং ক্ষতস্থানের ব্যান্ডেজে হালকা ভেজা হাত বোলানো।",
            summaryUr = "موزے کے اوپری حصے پر تین انگلیوں سے اوپر کی طرف مسح کریں (تلوے پر نہیں) اور پٹی پر ہلکا تر ہاتھ پھیریں۔",
            summaryEn = "Draw three wet fingers upward on the top of leather socks (never the sole), or wipe once over bandages.",
            keyPointBn = "পূর্ণ ওযুতে পরার পর মুকীম ২৪ ঘণ্টা ও মুসাফির ৭২ ঘণ্টা মাসাহ করবেন।",
            keyPointUr = "مقیم ۲۴ گھنٹے اور مسافر ۷۲ گھنٹے (پہلی بار وضو ٹوٹنے سے)۔",
            keyPointEn = "Valid 24h resident / 72h traveler from first Wudu break."
        ),

        // === 2. MALE SALAH (8 unique cards) ===
        FiqhGuideCard(
            id = "male_takbir",
            category = FiqhGuideCategory.SALAH_MALE,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_male_takbir_bn,
            drawableEn = R.drawable.fg_male_takbir_en,
            titleBn = "পুরুষের তাকবীরে তাহরীমা (সঠিক বনাম ভুল)",
            titleUr = "مردوں کی تکبیرِ تحریمہ (صحیح بمقابلہ غلط)",
            titleEn = "Male Takbir-e-Tahrima (Correct vs Wrong)",
            summaryBn = "দুই হাত কানের লতি পর্যন্ত তুলে হাতের তালু কিবলামুখী রাখা এবং আঙুল স্বাভাবিক অবস্থায় রাখা।",
            summaryUr = "دونوں ہاتھ کانوں کی لو تک اٹھائیں، انگوٹھے لو کے برابر اور ہتھیلیاں قبلہ رخ رکھیں۔",
            summaryEn = "Raise hands cleanly up to earlobes with thumbs aligned and palms facing Qiblah.",
            keyPointBn = "হাত শুধু বুক পর্যন্ত তোলা বা কব্জি বাঁকা করা সুন্নাতের খেলাফ।",
            keyPointUr = "ہاتھ صرف سینے تک اٹھانا یا ہتھیلیاں نیچے جھکانا سنت کے خلاف ہے۔",
            keyPointEn = "Avoid lifting only halfway or tilting palms downward."
        ),
        FiqhGuideCard(
            id = "male_feet_qiyam",
            category = FiqhGuideCategory.SALAH_MALE,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_male_feet_qiyam_bn,
            drawableEn = R.drawable.fg_male_feet_qiyam_en,
            titleBn = "কিয়ামে পায়ের অবস্থান ও ফাঁক (৪ আঙুল)",
            titleUr = "قیام میں قدموں کا فاصلہ (چار انگلی)",
            titleEn = "Male Qiyam Foot Placement (4-Finger Gap)",
            summaryBn = "উভয় পা সমান্তরাল ও কিবলামুখী রেখে মাঝে প্রায় চার আঙুল পরিমাণ ফাঁক রাখা।",
            summaryUr = "دونوں پاؤں سیدھے قبلہ رخ رکھ کر تقریباً چار انگلی کا فاصلہ رکھنا سنت ہے۔",
            summaryEn = "Keep both feet parallel facing Qiblah with approximately a 4-finger width gap.",
            keyPointBn = "পা অতিরিক্ত ফাঁক বা বাঁকা করে দাঁড়ানো ঠিক নয়।",
            keyPointUr = "پاؤں زیادہ کھولنا یا باہر کی طرف ٹیڑھا رکھنا درست نہیں۔",
            keyPointEn = "Do not splay feet excessively wide or angled outward."
        ),
        FiqhGuideCard(
            id = "male_hands_clasp",
            category = FiqhGuideCategory.SALAH_MALE,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_male_hands_clasp_bn,
            drawableEn = R.drawable.fg_male_hands_clasp_en,
            titleBn = "পুরুষের কিয়ামে হাত বাঁধা (নাভির নিচে)",
            titleUr = "مردوں کا قیام: ناف کے نیچے ہاتھ باندھنا",
            titleEn = "Male Qiyam: Hands Below the Navel",
            summaryBn = "নাভির নিচে বাম হাতের পিঠে ডান হাতের তালু রেখে বৃদ্ধাঙ্গুলি ও কনিষ্ঠা দিয়ে বাম কব্জির চারপাশে হালকা বৃত্ত করা।",
            summaryUr = "ناف کے نیچے بائیں ہاتھ کی پشت پر دایاں ہاتھ رکھ کر انگوٹھے اور چھنگلیا سے کلائی کا حلقہ بنائیں۔",
            summaryEn = "Place right palm over left hand below the navel, circling the left wrist with thumb and pinky.",
            keyPointBn = "মাঝের ৩টি আঙুল বাম কব্জির ওপর সোজা বিছিয়ে রাখা সুন্নাত।",
            keyPointUr = "درمیانی تین انگلیاں بائیں کلائی پر سیدھی رکھنا سنت ہے۔",
            keyPointEn = "Extend the middle three fingers straight along the left forearm."
        ),
        FiqhGuideCard(
            id = "male_ruku",
            category = FiqhGuideCategory.SALAH_MALE,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_male_ruku_bn,
            drawableEn = R.drawable.fg_male_ruku_en,
            titleBn = "পুরুষের রুকু ও হাঁটু ধরা (সঠিক বনাম ভুল)",
            titleUr = "مردوں کا رکوع (صحیح بمقابلہ غلط)",
            titleEn = "Male Ruku Posture (Correct vs Wrong)",
            summaryBn = "মাথা, ঘাড় ও পিঠ একদম সমান রাখা এবং আঙুল ফাঁক করে দুই হাঁটু দৃঢ়ভাবে ধরা।",
            summaryUr = "سر اور کمر ایک سطح پر سیدھی رکھیں، انگلیاں کشادہ کر کے گھٹنوں کو مضبوطی سے پکڑیں۔",
            summaryEn = "Keep head, neck, and back completely level while gripping knees firmly with fingers spread.",
            keyPointBn = "দৃষ্টি পায়ের পাতায় রাখুন, পিঠ কুঁজো বা মাথা নিচু করবেন না।",
            keyPointUr = "کمر جھکا کر کبڑا نہ بنائیں اور سر زیادہ نیچے نہ لٹکائیں۔",
            keyPointEn = "Avoid hunching the back or dropping the head below spine level."
        ),
        FiqhGuideCard(
            id = "male_sajdah",
            category = FiqhGuideCategory.SALAH_MALE,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_male_sajdah_bn,
            drawableEn = R.drawable.fg_male_sajdah_en,
            titleBn = "পুরুষের সিজদা: কনুই, পেট ও নাক",
            titleUr = "مردوں کا سجدہ: کہنیاں اور ناک کی ہڈی",
            titleEn = "Male Sajdah: Elbows Raised & Nose Down",
            summaryBn = "কপাল ও নাকের শক্ত হাড় মাটিতে লাগিয়ে কনুই মাটি ও পাঁজর থেকে দূরে ও ওপরে রাখা।",
            summaryUr = "پیشانی اور ناک دونوں زمین پر جمائیں، بازو پہلو سے اور کہنیاں زمین سے اوپر اٹھائے رکھیں۔",
            summaryEn = "Ground both forehead and nose bone firmly while keeping elbows lifted off the floor and sides.",
            keyPointBn = "কনুই মাটিতে বিছিয়ে দেওয়া বা নাক শূন্যে রাখা নিষিদ্ধ (মাকরূহে তাহরীমী)।",
            keyPointUr = "کہنیاں زمین پر بچھانا یا ناک اٹھائے رکھنا مکروہِ تحریمی ہے۔",
            keyPointEn = "Never rest elbows flat on the floor or lift the nose bone."
        ),
        FiqhGuideCard(
            id = "sajdah_toes",
            category = FiqhGuideCategory.SALAH_MALE,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_sajdah_toes_bn,
            drawableEn = R.drawable.fg_sajdah_toes_en,
            titleBn = "হানাফী মাযহাবে সিজদায় পায়ের আঙুল জমিনে",
            titleUr = "حنفی فقہ: سجدے میں پاؤں کی انگلیاں",
            titleEn = "Hanafi Sajdah: Position of Feet & Toes",
            summaryBn = "দুই পা খাড়া ও গোড়ালি কাছাকাছি রেখে পায়ের আঙুল ভাঁজ করে কিবলামুখী মাটিতে চেপে রাখা।",
            summaryUr = "دونوں پاؤں کھڑے رکھ کر انگلیاں قبلہ رخ موڑیں اور زمین پر جمائے رکھیں۔",
            summaryEn = "Keep both feet upright, heels close together, toes bent forward pressing onto the mat facing Qiblah.",
            keyPointBn = "প্রত্যেক পায়ের অন্তত ৩টি আঙুল মাটিতে লাগা ওয়াজিব/ফরয; উভয় পা উঠে থাকলে নামায ফাসিদ হয়।",
            keyPointUr = "ہر پاؤں کی کم از کم ۳ انگلیاں زمین پر لگیں؛ دونوں پاؤں اٹھے رہنے سے نماز فاسد ہوگی۔",
            keyPointEn = "Press at least 3 toes per foot firmly down; lifting both feet invalidates Salah."
        ),
        FiqhGuideCard(
            id = "male_qadah",
            category = FiqhGuideCategory.SALAH_MALE,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_male_qadah_bn,
            drawableEn = R.drawable.fg_male_qadah_en,
            titleBn = "পুরুষের জলসা ও কা‘দা (ইফতিরাশ)",
            titleUr = "مردوں کا جلسہ اور قعدہ (افتراش)",
            titleEn = "Male Sitting Posture (Iftirash)",
            summaryBn = "বাম পা বিছিয়ে তার ওপর বসা এবং ডান পা খাড়া রেখে আঙুল কিবলামুখী ভাঁজ করে রাখা।",
            summaryUr = "بایاں پاؤں بچھا کر اس پر بیٹھیں اور دایاں پاؤں قبلہ رخ انگلیاں موڑ کر کھڑا رکھیں۔",
            summaryEn = "Sit on the flattened left foot with the right foot upright and toes bent toward Qiblah.",
            keyPointBn = "দুই হাত উরুর ওপর হাঁটুর কাছে রেখে আঙুল কিবলামুখী রাখুন।",
            keyPointUr = "ہاتھ رانوں پر گھٹنوں کے قریب رکھیں اور انگلیاں قبلہ رخ رہیں۔",
            keyPointEn = "Rest palms gently near knees pointing naturally toward Qiblah."
        ),
        FiqhGuideCard(
            id = "tashahhud_finger",
            category = FiqhGuideCategory.SALAH_MALE,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_tashahhud_finger_bn,
            drawableEn = R.drawable.fg_tashahhud_finger_en,
            titleBn = "তাশাহ্‌হুদে শাহাদাত আঙুল তোলার নিয়ম",
            titleUr = "تشہد میں انگلی اٹھانے کا طریقہ",
            titleEn = "Raising the Index Finger in Tashahhud",
            summaryBn = "“লা ইলাহা” বলার সময় কনিষ্ঠা-অনামিকা ভাঁজ ও বৃদ্ধাঙ্গুলি-মধ্যমায় বৃত্ত করে শাহাদাত আঙুল তোলা; “ইল্লাল্লাহ” এ নামানো।",
            summaryUr = "”لا الٰہ“ پر چھنگلیا اور بنصر موڑ کر انگوٹھے اور بیچ کی انگلی سے حلقہ بنائیں اور شہادت کی انگلی اٹھائیں؛ ”إلا اللّٰہ“ پر جھکا دیں۔",
            summaryEn = "Form a ring with thumb and middle finger, raise index at 'La ilaha', and lower it gently at 'illallah'.",
            keyPointBn = "আঙুল বারবার নাড়ানোর প্রয়োজন নেই; ধীরস্থিরভাবে তুলে নামিয়ে দিন।",
            keyPointUr = "انگلی کو بار بار ہلانا نہیں بلکہ سکون سے اٹھا کر گرا دیں۔",
            keyPointEn = "Keep the motion calm and steady without shaking the finger."
        ),

        // === 3. FEMALE SALAH (4 unique cards + shared toes inside reading) ===
        FiqhGuideCard(
            id = "female_takbir_qiyam",
            category = FiqhGuideCategory.SALAH_FEMALE,
            linkedTopic = VisualGuideTopic.NAMAZ_FEMALE,
            drawableBn = R.drawable.fg_female_takbir_qiyam_bn,
            drawableEn = R.drawable.fg_female_takbir_qiyam_en,
            titleBn = "মহিলাদের তাকবীর ও বুকে হাত রাখা",
            titleUr = "خواتین کی تکبیر اور سینے پر ہاتھ رکھنا",
            titleEn = "Female Takbir & Qiyam on the Chest",
            summaryBn = "ওড়নার ভেতরে রেখে কাঁধ পর্যন্ত হাত তোলা এবং কিয়ামে বুকের ওপর বাম হাতের পিঠে ডান হাতের তালু আলতো করে রাখা।",
            summaryUr = "دوپٹے کے اندر کندھوں تک ہاتھ اٹھانا اور سینے پر بائیں ہاتھ کی پشت پر دایاں ہاتھ ہلکا رکھنا۔",
            summaryEn = "Raise hands only to shoulders inside the scarf; rest right palm gently over left hand on the chest.",
            keyPointBn = "মহিলাদের জন্য পুরুষের মতো কব্জি আঁকড়ে ধরে বৃত্ত করা জরুরি নয়।",
            keyPointUr = "خواتین کے لیے کلائی کا حلقہ بنانا ضروری نہیں۔",
            keyPointEn = "No tight wrist ring grip is used for women."
        ),
        FiqhGuideCard(
            id = "female_ruku",
            category = FiqhGuideCategory.SALAH_FEMALE,
            linkedTopic = VisualGuideTopic.NAMAZ_FEMALE,
            drawableBn = R.drawable.fg_female_ruku_bn,
            drawableEn = R.drawable.fg_female_ruku_en,
            titleBn = "মহিলাদের রুকু (সঠিক বনাম ভুল)",
            titleUr = "خواتین کا رکوع (صحیح بمقابلہ غلط)",
            titleEn = "Female Ruku Posture (Correct vs Wrong)",
            summaryBn = "সামান্য ঝুঁকে হাত হাঁটুতে রেখে আঙুল মিলিয়ে রাখা এবং কনুই পাঁজরের সাথে লাগিয়ে রাখা।",
            summaryUr = "معمولی جھک کر انگلیاں ملا کر گھٹنوں پر رکھیں اور کہنیاں پہلو سے ملائے رکھیں۔",
            summaryEn = "Bow modestly so fingers (kept together) reach knees with elbows tucked closely to sides.",
            keyPointBn = "পিঠ পুরোপুরি সমতল করে ও কনুই দূরে ছড়িয়ে রুকু করবেন না।",
            keyPointUr = "مردوں کی طرح پوری کمر کھینچ کر اور کہنیاں پھیلا کر رکوع نہ کریں۔",
            keyPointEn = "Avoid flat 90-degree bowing with flared elbows."
        ),
        FiqhGuideCard(
            id = "female_sajdah",
            category = FiqhGuideCategory.SALAH_FEMALE,
            linkedTopic = VisualGuideTopic.NAMAZ_FEMALE,
            drawableBn = R.drawable.fg_female_sajdah_bn,
            drawableEn = R.drawable.fg_female_sajdah_en,
            titleBn = "মহিলাদের সংকুচিত সিজদা (সঠিক বনাম ভুল)",
            titleUr = "خواتین کا سمٹا ہوا سجدہ (صحیح بمقابلہ غلط)",
            titleEn = "Female Compact Sajdah (Correct vs Wrong)",
            summaryBn = "পর্দা রক্ষার্থে পেট উরুর সাথে, বাহু পাঁজরের সাথে এবং কনুই মাটির সাথে মিলিয়ে সংকুচিতভাবে সিজদা করা।",
            summaryUr = "پردے کی خاطر پیٹ رانوں سے، بازو پہلو سے اور کلائیاں زمین سے ملا کر خوب سمٹ کر سجدہ کریں۔",
            summaryEn = "Prostrate compactly with abdomen near thighs, arms tucked in, and forearms resting flat.",
            keyPointBn = "পুরুষের মতো পেট-বাহু ফাঁকা ও কনুই উঁচু করে সিজদা করবেন না।",
            keyPointUr = "بازو اور پیٹ اوپر اٹھا کر کھل کر سجدہ نہ کریں۔",
            keyPointEn = "Keep body compact rather than lifted and spread outward."
        ),
        FiqhGuideCard(
            id = "female_qadah",
            category = FiqhGuideCategory.SALAH_FEMALE,
            linkedTopic = VisualGuideTopic.NAMAZ_FEMALE,
            drawableBn = R.drawable.fg_female_qadah_bn,
            drawableEn = R.drawable.fg_female_qadah_en,
            titleBn = "মহিলাদের কা‘দা (তাওয়াররুক)",
            titleUr = "خواتین کا قعدہ (تورّک)",
            titleEn = "Female Sitting Posture (Tawarruk)",
            summaryBn = "বাম নিতম্বের ওপর বসে উভয় পা ডান দিকে বের করে দেওয়া — এটি মহিলাদের জন্য সুন্নাত ও পর্দার সহায়ক।",
            summaryUr = "بائیں سرین پر بیٹھ کر دونوں پاؤں دائیں جانب نکال کر رکھنا خواتین کی سنت ہے۔",
            summaryEn = "Sit comfortably on the left hip with both feet emerging toward the right side.",
            keyPointBn = "বাম পায়ের ওপর বসে ডান পা খাড়া রাখা (ইফতিরাশ) পুরুষদের নিয়ম।",
            keyPointUr = "بائیں پاؤں پر بیٹھ کر دایاں پاؤں کھڑا رکھنا مردوں کا طریقہ ہے۔",
            keyPointEn = "Direct Iftirash sitting is the posture for men, not women."
        ),

        // === 4. DIFFERENCES, HANDS, SALAM, WITR & SAHW (4 unique cards) ===
        FiqhGuideCard(
            id = "male_vs_female",
            category = FiqhGuideCategory.DETAILS_WITR,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_male_vs_female_bn,
            drawableEn = R.drawable.fg_male_vs_female_en,
            titleBn = "পুরুষ ও মহিলার নামাযের মূল পার্থক্য (এক নজরে)",
            titleUr = "مرد اور عورت کی نماز کے بنیادی فرق (ایک نظر میں)",
            titleEn = "Male vs Female Salah Differences at a Glance",
            summaryBn = "তাকবীর, কিয়ামে হাত, রুকু এবং সিজদা — ৪টি মূল অবস্থানে পুরুষ ও মহিলার হানাফী পার্থক্য।",
            summaryUr = "تکبیر، قیام، رکوع اور سجدے میں مردوں اور خواتین کے چار بنیادی شرعی فرق۔",
            summaryEn = "Side-by-side Hanafi summary of Takbir, Qiyam hands, Ruku, and Sajdah for men and women.",
            keyPointBn = "নারীর নামাযে সর্বদা সতর ও সংকুচিত শালীন ভঙ্গিই প্রাধান্য পায়।",
            keyPointUr = "خاتون کی نماز میں پردے اور سمٹنے کو ترجیح دی جاتی ہے۔",
            keyPointEn = "Modesty and compact posture guide every female variation."
        ),
        FiqhGuideCard(
            id = "hands_detail",
            category = FiqhGuideCategory.DETAILS_WITR,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_hands_detail_bn,
            drawableEn = R.drawable.fg_hands_detail_en,
            titleBn = "রুকু, সিজদা ও কা‘দায় হাত ও আঙুলের অবস্থান",
            titleUr = "رکوع، سجدہ اور قعدہ میں ہاتھوں کی انگلیاں",
            titleEn = "Hand & Finger Reference Sheet",
            summaryBn = "রুকুতে আঙুল ফাঁক, সিজদায় আঙুল মিলিয়ে কিবলামুখী এবং কা‘দায় উরুর ওপর স্বাভাবিক অবস্থানে রাখা।",
            summaryUr = "رکوع میں انگلیاں کشادہ، سجدے میں ملی ہوئی قبلہ رخ اور قعدہ میں رانوں پر فطری حالت میں۔",
            summaryEn = "Close-up reference for spread fingers in Ruku, joined fingers in Sajdah, and relaxed fingers in Qa'dah.",
            keyPointBn = "সিজদায় দুই হাত কানের পাশে ও আঙুলগুলো কিবলামুখী মিলিত থাকবে।",
            keyPointUr = "سجدے میں ہتھیلیاں کانوں کے برابر اور انگلیاں ملی ہوئی ہوں۔",
            keyPointEn = "In Sajdah, keep palms beside ears with fingers joined toward Qiblah."
        ),
        FiqhGuideCard(
            id = "salam_turning",
            category = FiqhGuideCategory.DETAILS_WITR,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_salam_turning_bn,
            drawableEn = R.drawable.fg_salam_turning_en,
            titleBn = "নামায শেষে উভয় দিকে সালাম ফেরানো",
            titleUr = "نماز کے اختتام پر دونوں طرف سلام پھیرنا",
            titleEn = "Turning Right & Left for Salam",
            summaryBn = "প্রথমে ডান কাঁধের দিকে মুখ ফিরিয়ে সালাম, এরপর বাম কাঁধের দিকে মুখ ফিরিয়ে সালাম ফেরানো।",
            summaryUr = "پہلے دائیں کندھے کی طرف اور پھر بائیں کندھے کی طرف چہرہ پھیر کر سلام کہنا۔",
            summaryEn = "Turn calmly toward the right shoulder first, then toward the left shoulder saying Salam.",
            keyPointBn = "সালাম ফেরানোর সময় দৃষ্টি কাঁধের দিকে থাকবে, বুক কিবলা থেকে ঘুরবে না।",
            keyPointUr = "نگاہ کندھے پر رہے اور سینہ قبلہ کی طرف قائم رہے۔",
            keyPointEn = "Keep chest facing Qiblah while turning the head gently."
        ),
        FiqhGuideCard(
            id = "witr_sahw",
            category = FiqhGuideCategory.DETAILS_WITR,
            linkedTopic = VisualGuideTopic.SAJDAH_SAHW_WITR,
            drawableBn = R.drawable.fg_witr_sahw_bn,
            drawableEn = R.drawable.fg_witr_sahw_en,
            titleBn = "বিতর কুনুত ও সিজদায়ে সাহু (ফ্লোচার্ট)",
            titleUr = "وتر قنوت اور سجدہ سہو کا مکمل نقشہ",
            titleEn = "Witr Qunoot & Sajdah Sahw Flowchart",
            summaryBn = "বিতরের ৩য় রাকাতে তাকবীর বলে কুনুত এবং ওয়াজিব ছুটে গেলে এক সালাম → ২ সিজদা → তাশাহ্‌হুদ, দরূদ ও সালাম।",
            summaryUr = "وتر میں تیسری رکعت میں تکبیر کے بعد قنوت اور سجدہ سہو میں التحیات کے بعد دائیں ایک سلام پھر دو سجدے۔",
            summaryEn = "Step-by-step Hanafi flowchart for 3rd-rakat Witr Qunoot and the exact Sajdah Sahw sequence.",
            keyPointBn = "দুই দিকে সালাম ফেরানোর আগে কেবল ডান দিকে এক সালাম দিয়ে সাহু সিজদা করুন।",
            keyPointUr = "صرف دائیں جانب ایک سلام پھیر کر دو سجدے کریں پھر دوبارہ التحیات پڑھیں۔",
            keyPointEn = "Give only ONE Salam to the right before performing the two Sahw Sajdahs."
        ),

        // === 5. ROZA & SUN TIMINGS (3 unique cards) ===
        FiqhGuideCard(
            id = "roza_timeline",
            category = FiqhGuideCategory.ROZA_TIMINGS,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_roza_timeline_bn,
            drawableEn = R.drawable.fg_roza_timeline_en,
            titleBn = "রোযার সম্পূর্ণ সময়রেখা (সুবহে সাদিক → সূর্যাস্ত)",
            titleUr = "روزے کا مکمل ٹائم لائن (صبح صادق تا غروبِ آفتاب)",
            titleEn = "Complete Fasting Timeline (Subh Sadiq to Sunset)",
            summaryBn = "রাতের শেষভাগে সাহরি, সুবহে সাদিকে রোযা শুরু, সূর্যোদয়, দ্বিপ্রহর ও সূর্যাস্তে ইফতারের পূর্ণাঙ্গ চিত্র।",
            summaryUr = "سحری کا وقت، صبح صادق سے روزے کی ابتدا، طلوعِ آفتاب، دوپہر اور غروبِ آفتاب پر افطار۔",
            summaryEn = "Horizon sun-arc showing Sahri, True Dawn (fast begins), Sunrise, Midday, and Sunset (Iftar).",
            keyPointBn = "সুবহে সাদিকের আগেই পানাহার বন্ধ করে সূর্যাস্ত নিশ্চিত হওয়ার পর ইফতার করুন।",
            keyPointUr = "صبح صادق سے پہلے سحری ختم کریں اور غروبِ آفتاب کے یقین کے بعد افطار کریں۔",
            keyPointEn = "Stop eating before True Dawn and break fast right after Sunset."
        ),
        FiqhGuideCard(
            id = "roza_rulings",
            category = FiqhGuideCategory.ROZA_TIMINGS,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_roza_rulings_bn,
            drawableEn = R.drawable.fg_roza_rulings_en,
            titleBn = "কীসে রোযা ভাঙে বনাম কীসে ভাঙে না",
            titleUr = "روزہ کن چیزوں سے ٹوٹتا ہے اور کن سے نہیں",
            titleEn = "What Breaks the Fast vs Does Not",
            summaryBn = "ইচ্ছাকৃত পানাহার, ওষুধ বা ইচ্ছাকৃত বমিতে রোযা ভাঙে; ভুলবশত খাওয়া, মিসওয়াক, চোখের ড্রপ বা সুগন্ধিতে ভাঙে না।",
            summaryUr = "جان بوجھ کر کھانے پینے یا دوا نگلنے سے روزہ ٹوٹ جاتا ہے؛ بھول کر کھانے، مسواک یا خوشبو سے نہیں ٹوٹتا۔",
            summaryEn = "Quick Hanafi visual comparison of actions that nullify fasting vs permissible non-breaking actions.",
            keyPointBn = "ভুলবশত খেয়ে ফেললে মনে পড়ার সাথে সাথে মুখ থেকে ফেলে রোযা চালিয়ে যান।",
            keyPointUr = "بھول کر کھا لینے پر یاد آتے ہی چھوڑ دیں، روزہ برقرار رہے گا۔",
            keyPointEn = "If you eat forgetfully, stop as soon as you remember; the fast remains valid."
        ),
        FiqhGuideCard(
            id = "namaz_forbidden_sun",
            category = FiqhGuideCategory.ROZA_TIMINGS,
            linkedTopic = VisualGuideTopic.NAMAZ_MALE,
            drawableBn = R.drawable.fg_namaz_forbidden_sun_bn,
            drawableEn = R.drawable.fg_namaz_forbidden_sun_en,
            titleBn = "নামাযের ৩টি নিষিদ্ধ (মাকরূহ) সময়",
            titleUr = "نماز کے ۳ ممنوع (مکروہ) اوقات",
            titleEn = "3 Forbidden (Makruh) Prayer Times",
            summaryBn = "সূর্যোদয়, ঠিক দুপুর (যাওয়াল) এবং সূর্যাস্তের সময় — সূর্যের অবস্থান অনুযায়ী নামাযের বৈধ ও নিষিদ্ধ সময়।",
            summaryUr = "طلوعِ آفتاب، عین دوپہر (زوال) اور غروبِ آفتاب کے وقت کوئی نماز پڑھنا منع ہے (صرف اسی دن کی عصر ممانعت میں نہیں)۔",
            summaryEn = "Visual horizon arc showing Sunrise, Solar Noon (Zawal), and Sunset forbidden windows.",
            keyPointBn = "শুধু সেদিনের আসরের ফরয সূর্য ডোবার আগে বাকি থাকলে মাকরূহের সাথে আদায় করতে হবে।",
            keyPointUr = "صرف اسی دن کی عصر کی فرض باقی ہو تو غروب سے پہلے ادا کر لی جائے۔",
            keyPointEn = "Only that day's missed Asr Fard may still be prayed before sunset."
        )
    )

    fun orderedCategories(gender: UserGenderMode): List<FiqhGuideCategory> =
        if (gender == UserGenderMode.FEMALE) {
            listOf(
                FiqhGuideCategory.TAHARAH,
                FiqhGuideCategory.SALAH_FEMALE,
                FiqhGuideCategory.SALAH_MALE,
                FiqhGuideCategory.DETAILS_WITR,
                FiqhGuideCategory.ROZA_TIMINGS
            )
        } else {
            listOf(
                FiqhGuideCategory.TAHARAH,
                FiqhGuideCategory.SALAH_MALE,
                FiqhGuideCategory.SALAH_FEMALE,
                FiqhGuideCategory.DETAILS_WITR,
                FiqhGuideCategory.ROZA_TIMINGS
            )
        }

    fun cardsFor(category: FiqhGuideCategory?): List<FiqhGuideCard> =
        if (category == null) allCards else allCards.filter { it.category == category }
}
