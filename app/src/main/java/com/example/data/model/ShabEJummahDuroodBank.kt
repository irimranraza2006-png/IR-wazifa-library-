package com.example.data.model

import java.util.Calendar
import java.util.Locale

enum class ShabEJummahItemKind {
    DUROOD,
    DUA
}

data class ShabEJummahItem(
    val id: String,
    val index: Int,
    val kind: ShabEJummahItemKind,
    val arabicText: String,
    val titleBn: String,
    val titleUr: String,
    val titleEn: String,
    val countLabelBn: String,
    val countLabelUr: String,
    val countLabelEn: String,
    val howToReadBn: String,
    val howToReadUr: String,
    val howToReadEn: String,
    val fazilatBn: String,
    val fazilatUr: String,
    val fazilatEn: String,
    val referenceBn: String,
    val referenceUr: String,
    val referenceEn: String,
    val translationBn: String = "",
    val translationUr: String = "",
    val translationEn: String = "",
    val tasbihTarget: Int = 1
) {
    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> titleBn
        AppLanguage.URDU -> titleUr
        AppLanguage.ENGLISH -> titleEn
    }

    fun countLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> countLabelBn
        AppLanguage.URDU -> countLabelUr
        AppLanguage.ENGLISH -> countLabelEn
    }

    fun howToRead(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> howToReadBn
        AppLanguage.URDU -> howToReadUr
        AppLanguage.ENGLISH -> howToReadEn
    }

    fun fazilat(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> fazilatBn
        AppLanguage.URDU -> fazilatUr
        AppLanguage.ENGLISH -> fazilatEn
    }

    fun reference(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> referenceBn
        AppLanguage.URDU -> referenceUr
        AppLanguage.ENGLISH -> referenceEn
    }

    fun translation(lang: AppLanguage): String = when (lang) {
        AppLanguage.BANGLA -> translationBn
        AppLanguage.URDU -> translationUr
        AppLanguage.ENGLISH -> translationEn
    }
}

/**
 * 6 Durood Shareef and 2 Duas recited on Shab-e-Jummah (Thursday Maghrib -> Friday Fajr),
 * sourced directly from Durood_Shareef_and_Duas_EN_UR_BN.zip.
 */
object ShabEJummahDuroodBank {

    val duroods: List<ShabEJummahItem> = listOf(
        ShabEJummahItem(
            id = "shab_durood_1",
            index = 1,
            kind = ShabEJummahItemKind.DUROOD,
            arabicText = "اَللّٰہُمَّ صَلِّ وَسَلِّمْ وَبَارِکْ عَلٰی سَیِّدِنَا مُحَمَّدِ نِالنَّبِیِّ الْاُمِّیِّ الْحَبِیْبِ الْعَالِی الْقَدْرِ الْعَظِیْمِ الْجَاہِ وَعَلٰی اٰلِہٖ وَصَحْبِہٖ وَسَلِّمْ",
            titleBn = "বৃহস্পতিবার রাতের দরূদ শরীফ",
            titleUr = "شبِ جمعہ کا دُرود",
            titleEn = "Salat-'Alan-Nabi for the Night Preceding Friday",
            countLabelBn = "কমপক্ষে ১ বার",
            countLabelUr = "کم از کم ۱ بار",
            countLabelEn = "At least 1×",
            howToReadBn = "প্রতি বৃহস্পতিবার মাগরিব থেকে ফজরের আগে নিয়মিতভাবে আদব ও মহব্বতের সাথে পাঠ করুন।",
            howToReadUr = "ہر شبِ جمعہ (جمعرات مغرب تا فجر) پابندی، ادب اور محبت کے ساتھ پڑھیں۔",
            howToReadEn = "Recite regularly with love and reverence between Thursday Maghrib and Friday Fajr.",
            fazilatBn = "বুযুর্গরা বলেছেন, যে ব্যক্তি প্রত্যেক শবে জুমআয় (বৃহস্পতিবার দিবাগত রাত) এ দরূদ শরীফ নিয়মিতভাবে কমপক্ষে একবার পাঠ করবে, মৃত্যুর সময় সরকারে মদীনা صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ এর যিয়ারত লাভ করবে এবং কবরে প্রবেশের সময়ও দেখবে যে তিনি আপন রহমতপূর্ণ হাতে তাকে কবরে রাখছেন।",
            fazilatUr = "بُزرگوں نے فرمایا کہ جو شخص ہر شبِ جمعہ (جمعہ اور جمعرات کی درمیانی رات) اِس دُرودِ شریف کو پابندی سے کم از کم ایک مرتبہ پڑھے گا مَوت کے وَقت سرکارِ مدینہ صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ کی زیارت کرے گا اور قَبْر میں داخل ہوتے وَقت بھی، یہاں تک کہ وہ دیکھے گا کہ سرکارِ مدینہ صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ اُسے قَبْر میں اپنے رَحمت بھرے ہاتھوں سے اُتار رہے ہیں۔",
            fazilatEn = "The saints of Islam have quoted that whoever recites this Salat-'Alan-Nabi at least once regularly on the night preceding Friday will be blessed with the vision of the Beloved Prophet صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ at death and upon burial, seeing him lower them into the grave with his merciful hands.",
            referenceBn = "আফযালুস সালাওয়াত আলা সায়্যিদিস সাদাত, আস সালাতুস সাদিসাতু ওয়াল খামসুন, পৃ: ১৫১ (সংক্ষেপিত)",
            referenceUr = "افضل الصلوات علی سید السادات، الصلاۃ السادسۃ والخمسون، ص ۱۵۱ ملخصاً",
            referenceEn = "Afzal-us-Salawat 'ala Sayyid-is-Sadat, p. 151",
            translationBn = "হে আল্লাহ! আমাদের সরদার উম্মী নবী, মহান মর্যাদাবান ও উচ্চ সম্মানিত হাবীব হযরত মুহাম্মদ ﷺ এবং তাঁর পরিবারবর্গ ও সাহাবীগণের উপর দরূদ, সালাম ও বরকত নাযিল করুন।",
            translationUr = "اے اللہ! ہمارے سردار نبیِ امی، بلند مرتبہ اور عظیم شان والے حبیب محمد ﷺ اور آپ کی آل و اصحاب پر درود و سلام اور برکتیں نازل فرما۔",
            translationEn = "O Allah! Send blessings, peace, and grace upon our master Muhammad ﷺ, the unlettered, beloved Prophet of exalted rank and great honor, and upon his family and companions.",
            tasbihTarget = 1
        ),
        ShabEJummahItem(
            id = "shab_durood_2",
            index = 2,
            kind = ShabEJummahItemKind.DUROOD,
            arabicText = "اَللّٰہُمَّ صَلِّ عَلٰی سَیِّدِنَا وَمَوْلَانَا مُحَمَّدٍ وَّعَلٰی اٰلِہٖ وَسَلِّمْ",
            titleBn = "সমস্ত গুনাহের ক্ষমা",
            titleUr = "تمام گُناہ مُعاف",
            titleEn = "All Sins Forgiven",
            countLabelBn = "১ বা ততোধিক বার",
            countLabelUr = "۱ یا زیادہ بار",
            countLabelEn = "1× or more",
            howToReadBn = "দাঁড়িয়ে থাকলে বসার পূর্বে অথবা বসে থাকলে দাঁড়ানোর পূর্বে অন্তর দিয়ে পাঠ করুন।",
            howToReadUr = "کھڑے ہوں تو بیٹھنے سے پہلے اور بیٹھے ہوں تو کھڑے ہونے سے پہلے دِل کی حاضری سے پڑھیں۔",
            howToReadEn = "Recite sincerely while standing before sitting down, or while sitting before standing up.",
            fazilatBn = "হযরত সায়্যিদুনা আনাস رَضِیَ اللّٰہُ تَعَالٰی عَنْہُ থেকে বর্ণিত, তাজদারে মদীনা صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ ইরশাদ করেন: \"যে ব্যক্তি এ দরূদ শরীফ পাঠ করবে, যদি সে দাঁড়ানো থাকে তবে বসার পূর্বে আর বসা থাকলে দাঁড়ানোর পূর্বে তার গুনাহ ক্ষমা করে দেওয়া হবে।\"",
            fazilatUr = "حضرتِ سیِّدُنا انس رَضِیَ اللّٰہُ تَعَالٰی عَنْہُ سے روایت ہے کہ تاجدارِ مدینہ صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ نے فرمایا: جو شخص یہ دُرودِ پاک پڑھے اگر کھڑا تھا تو بیٹھنے سے پہلے اور بیٹھا تھا تو کھڑے ہونے سے پہلے اُس کے گناہ مُعاف کر دیئے جائیں گے۔",
            fazilatEn = "Narrated by Sayyiduna Anas رَضِیَ اللّٰہُ تَعَالٰی عَنْہُ that the Beloved Prophet صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ stated: \"Whoever recites this Salat upon me whilst standing, before sitting back; and if sitting, before standing back, his sins will be forgiven.\"",
            referenceBn = "আফযালুস সালাওয়াত আলা সায়্যিদিস সাদাত, আস সালাতুল হাদীয়াতু আশারা, পৃ: ৬৫",
            referenceUr = "افضل الصلوات علی سید السادات، الصلاۃ الحادیۃ عشرۃ، ص ۶۵",
            referenceEn = "Afzal-us-Salawat 'ala Sayyid-is-Sadat, p. 65",
            translationBn = "হে আল্লাহ! আমাদের সরদার ও মওলা হযরত মুহাম্মদ ﷺ এবং তাঁর পরিবারবর্গের উপর দরূদ ও সালাম নাযিল করুন।",
            translationUr = "اے اللہ! ہمارے سردار اور مولا محمد ﷺ اور آپ کی آل پر درود اور سلام نازل فرما۔",
            translationEn = "O Allah! Send blessings and peace upon our master and leader Muhammad ﷺ and upon his family.",
            tasbihTarget = 11
        ),
        ShabEJummahItem(
            id = "shab_durood_3",
            index = 3,
            kind = ShabEJummahItemKind.DUROOD,
            arabicText = "صَلَّی اللّٰہُ عَلٰی مُحَمَّدٍ",
            titleBn = "রহমতের সত্তরটি দরজা",
            titleUr = "رَحمت کے ستّر دروازے",
            titleEn = "70 Portals of Mercy",
            countLabelBn = "বেশি বেশি (১ / ১০০×)",
            countLabelUr = "کثرت سے (۱ / ۱۰۰×)",
            countLabelEn = "Abundantly (1 / 100×)",
            howToReadBn = "চলাফেরা, ওযু বা বসে অবসর সময়ে একাগ্রচিত্তে বারবার তাসবীহ আকারে পাঠ করুন।",
            howToReadUr = "باوضو یا چلتے پھرتے اطمینان کے ساتھ بار بار ورد کی صورت میں پڑھیں۔",
            howToReadEn = "Recite frequently with calm focus, whether seated or throughout the blessed night.",
            fazilatBn = "যে ব্যক্তি এ দরূদ শরীফ পাঠ করবে তার উপর রহমতের সত্তরটি দরজা খুলে দেওয়া হয়।",
            fazilatUr = "جو یہ دُرودِ پاک پڑھتا ہے اُس پر رَحمت کے ۷۰ دروازے کھول دیئے جاتے ہیں۔",
            fazilatEn = "Whoever recites this Salat-'Alan-Nabi, 70 portals of mercy are opened for him.",
            referenceBn = "আল ক্বউলুল বদী, দ্বিতীয় অধ্যায়, পৃ: ২৭৭",
            referenceUr = "القول البدیع، الباب الثانی، ص ۲۷۷",
            referenceEn = "Al-Qaul-ul-Badi', p. 277",
            translationBn = "আল্লাহ তাআলা হযরত মুহাম্মদ ﷺ-এর উপর রহমত ও দরূদ বর্ষণ করুন।",
            translationUr = "اللہ تعالیٰ حضرت محمد ﷺ پر درود اور رحمت نازل فرمائے۔",
            translationEn = "May Allah send blessings and mercy upon Muhammad ﷺ.",
            tasbihTarget = 100
        ),
        ShabEJummahItem(
            id = "shab_durood_4",
            index = 4,
            kind = ShabEJummahItemKind.DUROOD,
            arabicText = "اَللّٰہُمَّ صَلِّ عَلٰی سَیِّدِنَا مُحَمَّدٍ عَدَدَ مَا فِیْ عِلْمِ اللّٰہِ صَلَاۃً دَائِمَۃً بِدَوَامِ مُلْکِ اللّٰہِ",
            titleBn = "ছয় লক্ষ দরূদ শরীফের সাওয়াব",
            titleUr = "چھ لاکھ دُرودِ شریف کا ثواب",
            titleEn = "Reward of 600,000 Salawat",
            countLabelBn = "কমপক্ষে ১ বার",
            countLabelUr = "کم از کم ۱ بار",
            countLabelEn = "At least 1×",
            howToReadBn = "ধীরে ধীরে, স্পষ্ট মাখরাজে ও ভালোবাসা নিয়ে একবার অথবা অধিকবার পাঠ করুন।",
            howToReadUr = "ٹھہر ٹھہر کر درست تلفظ اور محبت کے ساتھ ایک یا زیادہ مرتبہ پڑھیں۔",
            howToReadEn = "Recite clearly and slowly with devotion once or multiple times.",
            fazilatBn = "হযরত আহমদ সাভী رَحْمَۃُ اللّٰہِ تَعَالٰی عَلَیْہِ কতিপয় বুযুর্গদের থেকে বর্ণনা করেন: এ দরূদ শরীফ একবার পাঠ করলে ছয় লক্ষবার দরূদ শরীফ পাঠ করার সাওয়াব অর্জিত হয়।",
            fazilatUr = "حضرت احمد صاوی عَلَیْہِ رَحْمَۃُ اللّٰہِ الْہَادِی بعض بُزرگوں سے نقل کرتے ہیں: اِس دُرودِ شریف کو ایک بار پڑھنے سے چھ لاکھ دُرودِ شریف پڑھنے کا ثواب حاصِل ہوتا ہے۔",
            fazilatEn = "Shaykh Ahmad Sawi عَلَیْہِ رَحْمَۃُ اللّٰہِ الْہَادِی reports from saints of Islam that reciting this Salat-'Alan-Nabi once earns the reward of 600,000 recitations.",
            referenceBn = "আফযালুস সালাওয়াত আলা সায়্যিদিস সাদাত, আস সালাতুস সানিয়াতু ওয়াল খামসুন, পৃ: ১৪৯",
            referenceUr = "افضل الصلوات علی سید السادات، الصلاۃ الثانیۃ والخمسون، ص ۱۴۹",
            referenceEn = "Afzal-us-Salawat 'ala Sayyid-is-Sadat, p. 149",
            translationBn = "হে আল্লাহ! আমাদের সরদার হযরত মুহাম্মদ ﷺ-এর উপর আপনার জ্ঞানে যা কিছু রয়েছে তার সমপরিমাণ এমন চিরস্থায়ী দরূদ বর্ষণ করুন, যা আপনার রাজত্বের চিরস্থায়ীত্বের ন্যায় স্থায়ী।",
            translationUr = "اے اللہ! ہمارے سردار محمد ﷺ پر اتنے درود نازل فرما جتنی چیزیں تیرے علم میں ہیں، ایسا ہمیشہ رہنے والا درود جو تیری بادشاہی کے ساتھ باقی رہے۔",
            translationEn = "O Allah! Send blessings upon our master Muhammad ﷺ equal in number to all that is in Your knowledge, a perpetual blessing enduring with Your dominion.",
            tasbihTarget = 1
        ),
        ShabEJummahItem(
            id = "shab_durood_5",
            index = 5,
            kind = ShabEJummahItemKind.DUROOD,
            arabicText = "اَللّٰہُمَّ صَلِّ عَلٰی مُحَمَّدٍ کَمَا تُحِبُّ وَتَرْضٰی لَہٗ",
            titleBn = "নবী করীম ﷺ-এর নৈকট্য",
            titleUr = "قُربِ مُصطفٰے صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ",
            titleEn = "Nearness to the Prophet ﷺ",
            countLabelBn = "১ বা ততোধিক বার",
            countLabelUr = "۱ یا کثرت سے",
            countLabelEn = "1× or abundantly",
            howToReadBn = "নবী করীম ﷺ-এর প্রতি অকৃত্রিম মহব্বত ও বিনয় নিয়ে নিয়মিত পাঠ করুন।",
            howToReadUr = "حضورِ انور ﷺ سے سچی محبت اور عاجزی کے ساتھ باقاعدگی سے پڑھیں۔",
            howToReadEn = "Recite with sincere love, humility, and longing for closeness to the Prophet ﷺ.",
            fazilatBn = "একদিন এক ব্যক্তি এলে হুযুর আনওয়ার صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ তাঁকে নিজের এবং সিদ্দীকে আকবর رَضِیَ اللّٰہُ تَعَالٰی عَنْہُ এর মাঝখানে বসালেন। সাহাবায়ে কিরাম عَلَیْہِمُ الرِّضْوَان আশ্চর্যান্বিত হলে সরকার صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ ইরশাদ করলেন: \"সে যখন আমার উপর দরূদ শরীফ পাঠ করে তখন এভাবে পড়ে।\"",
            fazilatUr = "ایک دن ایک شخص آیا تو حُضُورِ انور صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ نے اُسے اپنے اور صِدّیقِ اکبر رَضِیَ اللّٰہُ تَعَالٰی عَنْہُ کے درمیان بٹھا لیا۔ جب وہ چلا گیا تو سرکار صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ نے فرمایا: یہ جب مُجھ پر دُرودِ پاک پڑھتا ہے تو یوں پڑھتا ہے۔",
            fazilatEn = "Once a man visited and the Holy Prophet صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ seated him between himself and Sayyiduna Abu Bakr Siddiq رَضِیَ اللّٰہُ تَعَالٰی عَنْہُ. When he departed, the Prophet صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ said, \"When he recites Salat upon me, he does so in these words.\"",
            referenceBn = "আল ক্বউলুল বদী, প্রথম অধ্যায়, পৃ: ১২৫",
            referenceUr = "القول البدیع، الباب الاول، ص ۱۲۵",
            referenceEn = "Al-Qaul-ul-Badi', p. 125",
            translationBn = "হে আল্লাহ! হযরত মুহাম্মদ ﷺ-এর উপর এমনভাবে দরূদ বর্ষণ করুন, যেমনটি আপনি তাঁর জন্য পছন্দ করেন ও সন্তুষ্ট হন।",
            translationUr = "اے اللہ! حضرت محمد ﷺ پر ویسا درود نازل فرما جیسا تو ان کے لیے پسند فرماتا اور راضی ہوتا ہے۔",
            translationEn = "O Allah! Send blessings upon Muhammad ﷺ in the manner that You love and are pleased with for him.",
            tasbihTarget = 33
        ),
        ShabEJummahItem(
            id = "shab_durood_6",
            index = 6,
            kind = ShabEJummahItemKind.DUROOD,
            arabicText = "اَللّٰہُمَّ صَلِّ عَلٰی مُحَمَّدٍ وَّاَنْزِلْہُ الْمَقْعَدَ الْمُقَرَّبَ عِنْدَکَ یَوْمَ الْقِیَامَۃِ",
            titleBn = "দরূদে শাফায়াত",
            titleUr = "دُرودِ شفاعت",
            titleEn = "Durood-e-Shafa'at",
            countLabelBn = "১ বা ততোধিক বার",
            countLabelUr = "۱ یا زیادہ بار",
            countLabelEn = "1× or more",
            howToReadBn = "কিয়ামতে শাফায়াত লাভের আশা নিয়ে একাগ্রতা ও খুশু-খুযুর সাথে পাঠ করুন।",
            howToReadUr = "قیامت میں شفاعت کی امید، عاجزی اور توجہ کے ساتھ پڑھیں۔",
            howToReadEn = "Recite with presence of heart, hoping sincerely for the Prophet's intercession.",
            fazilatBn = "উম্মতের শাফায়াতকারী, নবী করীম, রাউফুর রাহীম صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ ইরশাদ করেন: \"যে ব্যক্তি এভাবে দরূদ শরীফ পাঠ করবে, তার জন্য আমার শাফায়াত ওয়াজিব হয়ে যায়।\"",
            fazilatUr = "شافِعِ اُمَم صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ کا فرمانِ مُعَظَّم ہے: جو شخص یوں دُرودِ پاک پڑھے، اُس کے لیے میری شفاعت واجب ہو جاتی ہے۔",
            fazilatEn = "The Noble Prophet صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ stated: \"The one who recites this Salat upon me, my intercession will become obligatory for him.\"",
            referenceBn = "আত তারগীব ওয়াত তারহীব, কিতাবুয যিকর ওয়াদ দোয়া, ২/৩২৯, হাদীস নং: ৩০",
            referenceUr = "الترغیب والترہیب، کتاب الذکر والدعاء، ۲/۳۲۹، حدیث: ۳۰",
            referenceEn = "At-Targhib wat-Tarhib, vol. 2, p. 329, Hadith 30",
            translationBn = "হে আল্লাহ! হযরত মুহাম্মদ ﷺ-এর উপর দরূদ নাযিল করুন এবং কিয়ামতের দিন তাঁকে আপনার নিকটবর্তী উচ্চ মর্যাদার আসনে অধিষ্ঠিত করুন।",
            translationUr = "اے اللہ! حضرت محمد ﷺ پر درود نازل فرما اور قیامت کے دن انہیں اپنے نزدیک مقرب مقام عطا فرما۔",
            translationEn = "O Allah! Send blessings upon Muhammad ﷺ and grant him the nearest place to You on the Day of Resurrection.",
            tasbihTarget = 1
        )
    )

    val duas: List<ShabEJummahItem> = listOf(
        ShabEJummahItem(
            id = "shab_dua_1",
            index = 1,
            kind = ShabEJummahItemKind.DUA,
            arabicText = "جَزَی اللّٰہُ عَنَّا مُحَمَّدًا مَّا ہُوَ اَہْلُہٗ",
            titleBn = "এক হাজার দিনের নেকী",
            titleUr = "ایک ہزار دن کی نیکیاں",
            titleEn = "Good Deeds for 1,000 Days",
            countLabelBn = "১ বা ততোধিক বার",
            countLabelUr = "۱ یا زیادہ بار",
            countLabelEn = "1× or more",
            howToReadBn = "দরূদ শরীফ পাঠের পর বিনয় ও কৃতজ্ঞতার সাথে উচ্চারণ করে পাঠ করুন।",
            howToReadUr = "درود شریف پڑھنے کے بعد ادب اور شکرگزاری کے ساتھ پڑھیں۔",
            howToReadEn = "Recite after Durood with gratitude and reverence toward the Noble Prophet ﷺ.",
            fazilatBn = "হযরত সায়্যিদুনা ইবনে আব্বাস رَضِیَ اللّٰہُ تَعَالٰی عَنْہُمَا থেকে বর্ণিত, সরকারে মদীনা صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ ইরশাদ করেন: \"এ দোয়া পাঠকারীর জন্য সত্তরজন ফিরিশতা এক হাজার দিন পর্যন্ত নেকীসমূহ লিখতে থাকেন।\"",
            fazilatUr = "حضرتِ سیِّدُنا ابنِ عباس رَضِیَ اللّٰہُ تَعَالٰی عَنْہُمَا سے روایت ہے کہ سرکارِ مدینہ صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ نے فرمایا: اس کو پڑھنے والے کے لیے ستّر فرشتے ایک ہزار دن تک نیکیاں لکھتے ہیں۔",
            fazilatEn = "Narrated by Sayyiduna Ibn 'Abbas رَضِیَ اللّٰہُ تَعَالٰی عَنْہُمَا that the Noble Prophet صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ stated: \"For the reciter of this supplication, seventy angels write good deeds for 1,000 days.\"",
            referenceBn = "মাজমাউয যাওয়ায়িদ, কিতাবুল আদইয়াহ, ১০/২৫৪, হাদীস নং: ১৭৩০৫",
            referenceUr = "مجمع الزوائد، کتاب الادعیۃ، ۱۰/۲۵۴، حدیث: ۱۷۳۰۵",
            referenceEn = "Majma'-uz-Zawaid, vol. 10, p. 254, Hadith 17305",
            translationBn = "আল্লাহ তাআলা আমাদের পক্ষ থেকে হযরত মুহাম্মদ ﷺ-কে এমন উত্তম প্রতিদান দান করুন, যার তিনি যোগ্য।",
            translationUr = "اللہ تعالیٰ ہماری طرف سے حضرت محمد ﷺ کو وہ بہترین جزا عطا فرمائے جس کے آپ اہل ہیں۔",
            translationEn = "May Allah reward Muhammad ﷺ on our behalf as he truly deserves.",
            tasbihTarget = 1
        ),
        ShabEJummahItem(
            id = "shab_dua_2",
            index = 2,
            kind = ShabEJummahItemKind.DUA,
            arabicText = "لَا اِلٰہَ اِلَّا اللّٰہُ الْحَلِیْمُ الْکَرِیْمُ، سُبْحٰنَ اللّٰہِ رَبِّ السَّمٰوٰتِ السَّبْعِ وَرَبِّ الْعَرْشِ الْعَظِیْمِ",
            titleBn = "যেন শবে কদর পেয়ে গেল",
            titleUr = "ہر رات عِبادت میں گُزارنے کا آسان نُسخہ",
            titleEn = "An Easy Way to Spend the Night in Worship",
            countLabelBn = "৩ বার (রাতে)",
            countLabelUr = "۳ مرتبہ (رات میں)",
            countLabelEn = "3× at night",
            howToReadBn = "রাতের বেলায় শান্ত মনে অর্থের প্রতি খেয়াল রেখে ৩ বার পাঠ করুন।",
            howToReadUr = "رات میں اطمینان اور معنی کا دھیان رکھتے ہوئے ۳ مرتبہ پڑھیں۔",
            howToReadEn = "Recite calmly three times during the night while reflecting on its meaning.",
            fazilatBn = "ফরমানে মুস্তফা صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ: যে ব্যক্তি রাতে এ দোয়া তিনবার পড়ে নেবে সে যেন শবে কদর পেয়ে গেল।",
            fazilatUr = "فرمانِ مُصطفٰے صَلَّی اللّٰہُ تَعَالٰی عَلَیْہِ وَاٰلِہٖ وَسَلَّمَ: جس نے اس دُعا کو ۳ مرتبہ پڑھا تو گویا اُس نے شَبِ قَدْر حاصل کر لی۔",
            fazilatEn = "Mentioned in Gharaib-ul-Quran: \"If anyone recites this Du'a three times at night, it is as if he has found Laylatul Qadr.\"",
            translationBn = "সহনশীল দয়ালু আল্লাহ ব্যতীত ইবাদতের উপযোগী কেউ নেই। আল্লাহ তাআলা পবিত্র, যিনি সপ্ত আসমান ও আরশে আযীমের মালিক ও প্রতিপালক।",
            translationUr = "خُدائے حلیم و کریم کے سوا کوئی عِبادت کے لائق نہیں، اللہ عَزَّوَجَلَّ پاک ہے جو ساتوں آسمانوں اور عرشِ عظیم کا پَروردگار ہے۔",
            translationEn = "There is none worthy of worship except Allah عَزَّوَجَلَّ Who is Most Forbearing and Generous. Glory be to Allah, Lord of the seven heavens and the Magnificent Throne.",
            referenceBn = "তারীখে ইবনে আসাকীর, ১৯/১৫৫, হাদীস নং: ৪৪১৫",
            referenceUr = "تاریخ ابن عساکر، ۱۹/۱۵۵، حدیث: ۴۴۱۵",
            referenceEn = "Tarikh Ibn 'Asakir, 19/155, Hadith 4415 • Gharaib-ul-Quran, p. 187",
            tasbihTarget = 3
        )
    )

    /**
     * Produces a stable key anchored to Thursday night so Thursday post-Maghrib and Friday pre-Fajr
     * share the same checklist state, resetting automatically the following Thursday night.
     */
    fun currentSessionKey(nowCalendar: Calendar): String {
        val c = nowCalendar.clone() as Calendar
        if (c.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY) {
            c.add(Calendar.DAY_OF_YEAR, -1)
        }
        val y = c.get(Calendar.YEAR)
        val m = c.get(Calendar.MONTH) + 1
        val d = c.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "shab_%04d_%02d_%02d", y, m, d)
    }
}
