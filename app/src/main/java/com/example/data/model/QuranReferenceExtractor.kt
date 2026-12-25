package com.example.data.model

import com.example.i18n.formatDigits

/**
 * Represents a clickable reference to a Surah (and optional Ayah/range) inside the built-in Quran Reader.
 */
data class QuranReference(
    val surahId: Int,
    val surahNameBn: String,
    val surahNameEn: String,
    val ayahStart: Int? = null,
    val ayahEnd: Int? = null,
    val customLabelBn: String? = null
) {
    fun formatChipLabel(lang: AppLanguage): String {
        val ayahRange = when {
            ayahStart != null && ayahEnd != null && ayahEnd > ayahStart ->
                "${formatDigits(ayahStart, lang)}-${formatDigits(ayahEnd, lang)}"
            ayahStart != null -> formatDigits(ayahStart, lang)
            else -> null
        }
        return when (lang) {
            AppLanguage.ENGLISH -> {
                if (ayahRange != null) "Surah $surahNameEn ($ayahRange)"
                else "Surah $surahNameEn"
            }
            AppLanguage.URDU -> {
                if (ayahRange != null) "سورۃ $surahNameBn (آیت $ayahRange)"
                else "سورۃ $surahNameBn"
            }
            AppLanguage.BANGLA -> {
                val base = customLabelBn ?: "সূরা $surahNameBn"
                if (ayahRange != null) "$base (আয়াত $ayahRange)"
                else base
            }
        }
    }
}

private data class SurahLookupEntry(
    val id: Int,
    val nameBn: String,
    val nameEn: String,
    val maxAyah: Int,
    val aliases: List<String>
)

/**
 * Extracts authentic Quran Surah & Ayah references mentioned anywhere inside Ruhani Ilaj books
 * or AI Chat responses so users can jump straight to that Surah/Ayah in the built-in Quran Reader.
 */
object QuranReferenceExtractor {

    private val SURAH_CATALOG: List<SurahLookupEntry> = listOf(
        SurahLookupEntry(1, "ফাতিহা", "Al-Fatiha", 7, listOf("ফাতিহা", "ফাতিহাহ", "ফাতেহা", "fatiha", "fatihah", "الفاتحة")),
        SurahLookupEntry(2, "বাকারা", "Al-Baqarah", 286, listOf("বাকারা", "বাক্বারা", "বাকারাহ", "baqarah", "baqara", "البقرة")),
        SurahLookupEntry(3, "আলে ইমরান", "Aal-E-Imran", 200, listOf("আলে ইমরান", "আলে-ইমরান", "ইমরান", "imran", "آل عمران")),
        SurahLookupEntry(4, "নিসা", "An-Nisa", 176, listOf("নিসা", "নিছা", "nisa", "النساء")),
        SurahLookupEntry(5, "মায়িদা", "Al-Maidah", 120, listOf("মায়িদা", "মায়িদাহ", "মায়িদাহ", "মায়িদা", "মায়েদা", "মায়েদা", "maidah", "maida", "المائدة")),
        SurahLookupEntry(6, "আনআম", "Al-An'am", 165, listOf("আনআম", "আনআ'ম", "anam", "an'am", "الأنعام")),
        SurahLookupEntry(7, "আরাফ", "Al-A'raf", 206, listOf("আরাফ", "আ'রাফ", "araf", "a'raf", "الأعراف")),
        SurahLookupEntry(8, "আনফাল", "Al-Anfal", 75, listOf("আনফাল", "anfal", "الأنفال")),
        SurahLookupEntry(9, "তাওবা", "At-Tawbah", 129, listOf("তাওবা", "তওবা", "তাওবাহ", "tawbah", "taubah", "tauba", "التوبة")),
        SurahLookupEntry(10, "ইউনুস", "Yunus", 109, listOf("ইউনুস", "ইউনূস", "yunus", "يونس")),
        SurahLookupEntry(11, "হুদ", "Hud", 123, listOf("হুদ", "হূদ", "hud", "هود")),
        SurahLookupEntry(12, "ইউসুফ", "Yusuf", 111, listOf("ইউসুফ", "ইউসূফ", "yusuf", "يوسف")),
        SurahLookupEntry(13, "রা'দ", "Ar-Ra'd", 43, listOf("রা'দ", "রাদ", "রা’দ", "rad", "ra'd", "الرعد")),
        SurahLookupEntry(14, "ইবরাহীম", "Ibrahim", 52, listOf("ইবরাহীম", "ইব্রাহীম", "ইব্রাহিম", "ibrahim", "إبراهيم")),
        SurahLookupEntry(15, "হিজর", "Al-Hijr", 99, listOf("হিজর", "hijr", "الحجر")),
        SurahLookupEntry(16, "নাহল", "An-Nahl", 128, listOf("নাহল", "নাহাল", "nahl", "النحل")),
        SurahLookupEntry(17, "বনী ইসরাঈল", "Al-Isra", 111, listOf("বনী ইসরাঈল", "বনি ইসরাইল", "ইসরাঈল", "ইসরা", "bani israil", "isra", "الإسراء")),
        SurahLookupEntry(18, "কাহাফ", "Al-Kahf", 110, listOf("কাহাফ", "কাহফ", "কাহাফের", "kahf", "kahaf", "الكهف")),
        SurahLookupEntry(19, "মারইয়াম", "Maryam", 98, listOf("মারইয়াম", "মারিয়াম", "মরিয়ম", "maryam", "مريم")),
        SurahLookupEntry(20, "ত্বহা", "Ta-Ha", 135, listOf("ত্বহা", "ত্বা-হা", "তোয়াহা", "তাহা", "taha", "ta-ha", "طه")),
        SurahLookupEntry(21, "আম্বিয়া", "Al-Anbiya", 112, listOf("আম্বিয়া", "আম্বিয়া", "anbiya", "ambiya", "الأنبياء")),
        SurahLookupEntry(22, "হজ্জ", "Al-Hajj", 78, listOf("হজ্জ", "হজ্ব", "hajj", "الحج")),
        SurahLookupEntry(23, "মুমিনুন", "Al-Mu'minun", 118, listOf("মুমিনুন", "মুমিনূন", "মু’মিনুন", "muminun", "mu'minun", "المؤمنون")),
        SurahLookupEntry(24, "নূর", "An-Nur", 64, listOf("নূর", "নুর", "nur", "noor", "النور")),
        SurahLookupEntry(25, "ফোরকান", "Al-Furqan", 77, listOf("ফোরকান", "ফুরকান", "ফুরক্বান", "furqan", "الفرقان")),
        SurahLookupEntry(26, "শুআরা", "Ash-Shu'ara", 227, listOf("শুআরা", "শুআ'রা", "শু'আরা", "শু’আরা", "shuara", "الشعراء")),
        SurahLookupEntry(27, "নামল", "An-Naml", 93, listOf("নামল", "নামাল", "naml", "النمل")),
        SurahLookupEntry(28, "কাসাস", "Al-Qasas", 88, listOf("কাসাস", "ক্বাসাস", "qasas", "القصص")),
        SurahLookupEntry(29, "আনকাবুত", "Al-Ankabut", 69, listOf("আনকাবুত", "আনকাবূত", "ankabut", "العنكبوت")),
        SurahLookupEntry(30, "রূম", "Ar-Rum", 60, listOf("রূম", "রুম", "rum", "room", "الروم")),
        SurahLookupEntry(31, "লুকমান", "Luqman", 34, listOf("লুকমান", "লোকমান", "luqman", "لقمان")),
        SurahLookupEntry(32, "সাজদা", "As-Sajdah", 30, listOf("সাজদা", "সাজদাহ", "সেজদা", "sajdah", "sajda", "السجدة")),
        SurahLookupEntry(33, "আহযাব", "Al-Ahzab", 73, listOf("আহযাব", "আহজাব", "ahzab", "الأحزاب")),
        SurahLookupEntry(34, "সাবা", "Saba", 54, listOf("সাবা", "saba", "سبأ")),
        SurahLookupEntry(35, "ফাতের", "Fatir", 45, listOf("ফাতের", "ফাতির", "fatir", "fater", "فاطر")),
        SurahLookupEntry(36, "ইয়াসিন", "Ya-Sin", 83, listOf("ইয়াছিন", "ইয়াসিন", "ইয়াসিন", "ইয়াসীন", "ইয়াসীন", "ইয়াছীন", "yasin", "yaseen", "ya-sin", "يس")),
        SurahLookupEntry(37, "সাফ্ফাত", "As-Saffat", 182, listOf("সাফ্ফাত", "ছাফফাত", "সাফফাত", "saffat", "الصافات")),
        SurahLookupEntry(38, "সাদ", "Sad", 88, listOf("সাদ", "ছোয়াদ", "সোয়াদ", "sad", "saad", "ص")),
        SurahLookupEntry(39, "যুমার", "Az-Zumar", 75, listOf("যুমার", "জুমার", "zumar", "الزمر")),
        SurahLookupEntry(40, "মুমিন (গাফির)", "Ghafir", 85, listOf("গাফির", "মুমিন", "মু'মিন", "ghafir", "mumin", "غافر")),
        SurahLookupEntry(41, "হা-মীম সাজদা", "Fussilat", 54, listOf("হা-মীম সাজদা", "হামীম সাজদা", "ফুসসিলাত", "fussilat", "فصلت")),
        SurahLookupEntry(42, "শূরা", "Ash-Shura", 53, listOf("শূরা", "শুরা", "shura", "الشورى")),
        SurahLookupEntry(43, "যুখরুফ", "Az-Zukhruf", 89, listOf("যুখরুফ", "জুখরুফ", "zukhruf", "الزخرف")),
        SurahLookupEntry(44, "দুখান", "Ad-Dukhan", 59, listOf("দুখান", "দোখান", "আদ দুখান", "আদ্ দুখান", "হা-মীম আদ্ দুখান", "হা-মীম আদ্", "dukhan", "ad-dukhan", "الدخان")),
        SurahLookupEntry(45, "জাসিয়া", "Al-Jathiyah", 37, listOf("জাসিয়া", "জাসিয়া", "jathiyah", "الجاثية")),
        SurahLookupEntry(46, "আহকাফ", "Al-Ahqaf", 35, listOf("আহকাফ", "আহক্বাফ", "ahqaf", "الأحقاف")),
        SurahLookupEntry(47, "মুহাম্মদ", "Muhammad", 38, listOf("মুহাম্মদ", "মুহাম্মাদ", "muhammad", "محمد")),
        SurahLookupEntry(48, "ফাতাহ", "Al-Fath", 29, listOf("ফাতাহ", "ফাতহ", "ফাত্হ", "fath", "fatah", "الفتح")),
        SurahLookupEntry(49, "হুজুরাত", "Al-Hujurat", 18, listOf("হুজুরাত", "hujurat", "الحجرات")),
        SurahLookupEntry(50, "ক্বাফ", "Qaf", 45, listOf("ক্বাফ", "কাফ", "qaf", "ق")),
        SurahLookupEntry(51, "যারিয়াত", "Adh-Dhariyat", 60, listOf("যারিয়াত", "জারিয়াত", "dhariyat", "الذاريات")),
        SurahLookupEntry(52, "তূর", "At-Tur", 49, listOf("তূর", "তুর", "ত্বূর", "tur", "الطور")),
        SurahLookupEntry(53, "নাজম", "An-Najm", 62, listOf("নাজম", "নাজাম", "najm", "النجم")),
        SurahLookupEntry(54, "কামার", "Al-Qamar", 55, listOf("কামার", "ক্বামার", "qamar", "القمر")),
        SurahLookupEntry(55, "রহমান", "Ar-Rahman", 78, listOf("রহমান", "রাহমান", "rahman", "الرحمن")),
        SurahLookupEntry(56, "ওয়াকিয়া", "Al-Waqiah", 96, listOf("ওয়াকিয়া", "ওয়াকিয়া", "ওয়াক্বিয়া", "ওয়াকিআ", "waqiah", "waqia", "الواقعة")),
        SurahLookupEntry(57, "হাদীদ", "Al-Hadid", 29, listOf("হাদীদ", "হাদিদ", "hadid", "الحديد")),
        SurahLookupEntry(58, "মুজাদালা", "Al-Mujadila", 22, listOf("মুজাদালা", "মুজাদিলা", "mujadila", "المجادلة")),
        SurahLookupEntry(59, "হাশর", "Al-Hashr", 24, listOf("হাশর", "হাশরের", "hashr", "الحشر")),
        SurahLookupEntry(60, "মুমতাহিনা", "Al-Mumtahanah", 13, listOf("মুমতাহিনা", "mumtahanah", "الممتحنة")),
        SurahLookupEntry(61, "সাফ", "As-Saff", 14, listOf("সাফ", "ছাফ", "saff", "الصف")),
        SurahLookupEntry(62, "জুমুআ", "Al-Jumu'ah", 11, listOf("জুমুআ", "জুমা", "জুমুআহ", "jumuah", "jumua", "الجمعة")),
        SurahLookupEntry(63, "মুনাফিকুন", "Al-Munafiqun", 11, listOf("মুনাফিকুন", "মুনাফিকূন", "munafiqun", "المنافقون")),
        SurahLookupEntry(64, "তাগাবুন", "At-Taghabun", 18, listOf("তাগাবুন", "taghabun", "التغابن")),
        SurahLookupEntry(65, "তালাক", "At-Talaq", 12, listOf("ত্বালাক", "তালাক", "ত্বালাক্ব", "talaq", "الطلاق")),
        SurahLookupEntry(66, "তাহরীম", "At-Tahrim", 12, listOf("তাহরীম", "তাহরিম", "tahrim", "التحريم")),
        SurahLookupEntry(67, "মুলক", "Al-Mulk", 30, listOf("মূল্ক", "মুলক", "মুল্ক", "মূলক", "mulk", "الملك")),
        SurahLookupEntry(68, "কলম", "Al-Qalam", 52, listOf("কলম", "ক্বলম", "qalam", "القلم")),
        SurahLookupEntry(69, "হাক্কাহ", "Al-Haqqah", 52, listOf("হাক্কাহ", "হাক্কা", "haqqah", "الحاقة")),
        SurahLookupEntry(70, "মাআরিজ", "Al-Ma'arij", 44, listOf("মাআরিজ", "মা'আরিজ", "maarij", "المعارج")),
        SurahLookupEntry(71, "নূহ", "Nuh", 28, listOf("নূহ", "নুহ", "nuh", "نوح")),
        SurahLookupEntry(72, "জিন", "Al-Jinn", 28, listOf("জিন", "জ্বিন", "jinn", "الجن")),
        SurahLookupEntry(73, "মুযযাম্মিল", "Al-Muzzammil", 20, listOf("মুযযাম্মিল", "মুজাম্মিল", "মুযাম্মিল", "muzzammil", "المزمل")),
        SurahLookupEntry(74, "মুদ্দাসসির", "Al-Muddaththir", 56, listOf("মুদ্দাসসির", "মুদাসসির", "muddaththir", "المدثر")),
        SurahLookupEntry(75, "কিয়ামাহ", "Al-Qiyamah", 40, listOf("কিয়ামাহ", "কিয়ামাহ", "ক্বিয়ামাহ", "qiyamah", "القيامة")),
        SurahLookupEntry(76, "দাহর (ইনসান)", "Al-Insan", 31, listOf("দাহর", "ইনসান", "dahr", "insan", "الإنسان")),
        SurahLookupEntry(77, "মুরসালাত", "Al-Mursalat", 50, listOf("মুরসালাত", "mursalat", "المرسلات")),
        SurahLookupEntry(78, "নাবা", "An-Naba", 40, listOf("নাবা", "naba", "النبأ")),
        SurahLookupEntry(79, "নাযিআত", "An-Nazi'at", 46, listOf("নাযিআত", "নাজিয়াত", "naziat", "النازعات")),
        SurahLookupEntry(80, "আবাসা", "Abasa", 42, listOf("আবাসা", "abasa", "عبس")),
        SurahLookupEntry(81, "তাকভীর", "At-Takwir", 29, listOf("তাকভীর", "তাকবীর", "takwir", "التكوير")),
        SurahLookupEntry(82, "ইনফিতার", "Al-Infitar", 19, listOf("ইনফিতার", "infitar", "الإنفطار")),
        SurahLookupEntry(83, "মুতাফফিফীন", "Al-Mutaffifin", 36, listOf("মুতাফফিফীন", "mutaffifin", "المطففين")),
        SurahLookupEntry(84, "ইনশিকাক", "Al-Inshiqaq", 25, listOf("ইনশিকাক", "ইনশিক্বাক্ব", "inshiqaq", "الإنشقاق")),
        SurahLookupEntry(85, "বুরূজ", "Al-Buruj", 22, listOf("বুরূজ", "বুরুজ", "buruj", "البروج")),
        SurahLookupEntry(86, "তারিক", "At-Tariq", 17, listOf("তারিক", "তারিক্ব", "ত্বারিক", "tariq", "الطارق")),
        SurahLookupEntry(87, "আ'লা", "Al-A'la", 19, listOf("আ'লা", "আলা", "আ’লা", "ala", "a'la", "الأعلى")),
        SurahLookupEntry(88, "গাশিয়া", "Al-Ghashiyah", 26, listOf("গাশিয়া", "গাশিয়া", "ghashiyah", "الغاشية")),
        SurahLookupEntry(89, "ফজর", "Al-Fajr", 30, listOf("ফজর", "ফাজর", "fajr", "الفجر")),
        SurahLookupEntry(90, "বালাদ", "Al-Balad", 20, listOf("বালাদ", "balad", "البلد")),
        SurahLookupEntry(91, "শামস", "Ash-Shams", 15, listOf("শামস", "শামছ", "shams", "الشمس")),
        SurahLookupEntry(92, "লাইল", "Al-Layl", 21, listOf("লাইল", "লায়ল", "layl", "lail", "الليل")),
        SurahLookupEntry(93, "দোহা", "Ad-Duha", 11, listOf("দোহা", "দুহা", "দ্বোহা", "duha", "doha", "الضحى")),
        SurahLookupEntry(94, "আলাম নাশরাহ", "Ash-Sharh", 8, listOf("আলাম নাশরাহ", "আলাম নাশরা", "ইনশিরাহ", "শরহ", "alam nashrah", "inshirah", "sharh", "الشرح")),
        SurahLookupEntry(95, "তীন", "At-Tin", 8, listOf("তীন", "তিন", "tin", "teen", "التين")),
        SurahLookupEntry(96, "আলাক", "Al-Alaq", 19, listOf("আলাক", "আলাক্ব", "alaq", "العلق")),
        SurahLookupEntry(97, "ক্বদর", "Al-Qadr", 5, listOf("ক্বদর", "কদর", "qadr", "kadr", "القدر")),
        SurahLookupEntry(98, "বাইয়্যিনা", "Al-Bayyinah", 8, listOf("বাইয়্যিনা", "বাইয়্যিনা", "bayyinah", "البينة")),
        SurahLookupEntry(99, "যিলযাল", "Az-Zalzalah", 8, listOf("যিলযাল", "জিলজাল", "যালযালাহ", "zalzalah", "zilzal", "الزلزلة")),
        SurahLookupEntry(100, "আদিয়াত", "Al-Adiyat", 11, listOf("আদিয়াত", "আদিয়াত", "adiyat", "العاديات")),
        SurahLookupEntry(101, "কারিআ", "Al-Qari'ah", 11, listOf("কারিআ", "ক্বারিআ", "qariah", "القارعة")),
        SurahLookupEntry(102, "তাকাসুর", "At-Takathur", 8, listOf("তাকাসুর", "তাকাছুর", "takathur", "التكاثر")),
        SurahLookupEntry(103, "আসর", "Al-Asr", 3, listOf("আসর", "আছর", "asr", "العصر")),
        SurahLookupEntry(104, "হুমাযা", "Al-Humazah", 9, listOf("হুমাযা", "হুমাজা", "humazah", "الهمزة")),
        SurahLookupEntry(105, "ফীল", "Al-Fil", 5, listOf("ফীল", "ফিল", "fil", "feel", "الفيل")),
        SurahLookupEntry(106, "কুরাইশ", "Quraysh", 4, listOf("কুরাইশ", "কোরাইশ", "কোরায়শ", "quraysh", "quraish", "قريش")),
        SurahLookupEntry(107, "মাঊন", "Al-Ma'un", 7, listOf("মাঊন", "মাউন", "maun", "الماعون")),
        SurahLookupEntry(108, "কাওসার", "Al-Kawthar", 3, listOf("কাওসার", "কাউসার", "কাওছার", "kawthar", "kausar", "الكوثر")),
        SurahLookupEntry(109, "কাফিরুন", "Al-Kafirun", 6, listOf("কাফিরুন", "কাফিরূন", "কাফেরুন", "kafirun", "kafiroon", "الكافرون")),
        SurahLookupEntry(110, "নাসর", "An-Nasr", 3, listOf("নাসর", "নাছর", "ইযা জাআ", "nasr", "النصر")),
        SurahLookupEntry(111, "লাহাব", "Al-Masad", 5, listOf("লাহাব", "মাসাদ", "তাব্বাত", "lahab", "masad", "المسد")),
        SurahLookupEntry(112, "ইখলাস", "Al-Ikhlas", 4, listOf("ইখলাস", "ইখলাছ", "এখলাস", "এখলাছ", "ikhlas", "الإخلاص")),
        SurahLookupEntry(113, "ফালাক", "Al-Falaq", 5, listOf("ফালাক", "ফালাক্ব", "falaq", "الفلق")),
        SurahLookupEntry(114, "নাস", "An-Nas", 6, listOf("নাস", "নাছ", "nas", "naas", "الناس"))
    )

    private val SURAH_BY_ID = SURAH_CATALOG.associateBy { it.id }

    fun surahNameBn(surahId: Int): String? = SURAH_BY_ID[surahId]?.nameBn

    // Sorted longest alias first so "আলে ইমরান" matches before "ইমরান", "বনী ইসরাঈল" before "ইসরা", etc.
    private val ALIAS_PAIRS: List<Pair<String, SurahLookupEntry>> = SURAH_CATALOG
        .flatMap { entry -> entry.aliases.map { it.lowercase() to entry } }
        .sortedByDescending { it.first.length }

    // Matches "সূরা: হাশর", "সূরা হাশরের", "সূরায়ে সাজদা", "Surah Al-Mulk", "سورۃ یاسین" etc.
    private val SURAH_PREFIX_REGEX = Regex(
        """(?i)(?:সূরায়ে|সূরায়ে|সূরা|সুরা|surah|sura|سورة|سورۃ)\s*[:ঃ\-—]?\s*['"“”‘’]?([\u0980-\u09FF\u0600-\u06FFa-zA-Z'’\-]+(?:\s+[\u0980-\u09FF\u0600-\u06FFa-zA-Z'’\-]+)?)"""
    )

    // Matches nearby Ayah specifications right after a Surah mention:
    // e.g., ", আয়াত: ২২-২৪", "আয়াত: ৭,৮", "এর ১৬ ও ১৭ নং আয়াত", ": 22-24", "(আয়াত ১০৭-১১০)"
    private val AYAH_AFTER_REGEX = Regex(
        """(?i)^[^\n]{0,42}?(?:আয়াত|আয়াত|আয়াতের|আয়াতের|নং\s*আয়াত|ayah|ayat|verse|آیت)\s*[:ঃ\-—]?\s*([০-৯0-9]+)(?:\s*(?:[-–—,ও]|to)\s*([০-৯0-9]+))?"""
    )

    private val NUMERIC_AYAH_BEFORE_REGEX = Regex(
        """(?i)^[^\n]{0,24}?([০-৯0-9]+)(?:\s*(?:[-–—,ও])\s*([০-৯0-9]+))?\s*(?:নং|তম)?\s*(?:আয়াত|আয়াত)"""
    )

    private val COLON_AYAH_REGEX = Regex(
        """^\s*[:ঃ]\s*([০-৯0-9]+)(?:\s*[-–—]\s*([০-৯0-9]+))?"""
    )

    fun extractReferences(text: String, maxResults: Int = 4): List<QuranReference> {
        if (text.isBlank()) return emptyList()
        val found = linkedMapOf<String, QuranReference>()

        fun addRef(ref: QuranReference) {
            val key = "${ref.surahId}:${ref.ayahStart ?: 0}"
            // If an ayah-specific ref is added for a surah that already has a whole-surah ref, upgrade it
            val wholeKey = "${ref.surahId}:0"
            if (ref.ayahStart != null && found.containsKey(wholeKey)) {
                found.remove(wholeKey)
            }
            // Don't downgrade an ayah-specific ref to whole-surah
            if (ref.ayahStart == null && found.keys.any { it.startsWith("${ref.surahId}:") }) {
                return
            }
            if (!found.containsKey(key) && found.size < maxResults) {
                found[key] = ref
            }
        }

        val low = text.lowercase()

        // 1. Famous named Quranic passages (even when "সূরা" word is omitted)
        if (low.contains("আয়াতুল কুরসী") || low.contains("আয়াতুল কুরসি") || low.contains("আয়াতুল কুরসি") || low.contains("ayatul kursi") || low.contains("آیۃ الکرسی")) {
            addRef(QuranReference(2, "বাকারা", "Al-Baqarah", 255, null, customLabelBn = "আয়াতুল কুরসী"))
        }
        if (low.contains("আয়াতে করীমা") || low.contains("আয়াতে কারীমা") || low.contains("আয়াতে কারীমা") || low.contains("দোয়ায়ে ইউনুস") || low.contains("ayate karima")) {
            addRef(QuranReference(21, "আম্বিয়া", "Al-Anbiya", 87, null, customLabelBn = "আয়াতে করীমা"))
        }
        if (low.contains("সূরা হাশরের শেষ তিন আয়াত") || low.contains("সূরা হাশর") && low.contains("শেষ তিন আয়াত")) {
            addRef(QuranReference(59, "হাশর", "Al-Hashr", 22, 24))
        }
        if (low.contains("সূরা বাকারার শেষ দুই আয়াত") || (low.contains("সূরা বাকারার শেষ আয়াত"))) {
            addRef(QuranReference(2, "বাকারা", "Al-Baqarah", 285, 286))
        }
        if (low.contains("আলাম নাশরাহ") || low.contains("আলাম নাশরা")) {
            addRef(QuranReference(94, "আলাম নাশরাহ", "Ash-Sharh"))
        }

        // 2. General Surah (+ optional Ayah/Range) detection
        for (match in SURAH_PREFIX_REGEX.findAll(text)) {
            if (found.size >= maxResults) break
            val candidateRaw = match.groupValues[1].trim()
            val entry = resolveSurah(candidateRaw) ?: continue

            val afterEnd = (match.range.last + 1).coerceAtMost(text.length)
            val tailWindow = text.substring(afterEnd, (afterEnd + 70).coerceAtMost(text.length))

            var ayahStart: Int? = null
            var ayahEnd: Int? = null

            // Check explicit Ayah number right after Surah mention
            val m1 = AYAH_AFTER_REGEX.find(tailWindow)
            val m2 = if (m1 == null) NUMERIC_AYAH_BEFORE_REGEX.find(tailWindow) else null
            val m3 = if (m1 == null && m2 == null) COLON_AYAH_REGEX.find(tailWindow) else null
            val active = m1 ?: m2 ?: m3
            if (active != null) {
                val sNum = parseDigits(active.groupValues[1])
                val eNum = parseDigits(active.groupValues.getOrNull(2).orEmpty())
                if (sNum != null && sNum in 1..entry.maxAyah) {
                    ayahStart = sNum
                    if (eNum != null && eNum in sNum..entry.maxAyah) {
                        ayahEnd = eNum
                    }
                }
            } else {
                // Check textual "শেষ তিন/দুই/চার আয়াত" near this Surah mention
                val tailLow = tailWindow.lowercase()
                when {
                    entry.id == 18 && (tailLow.contains("শেষ চার") || tailLow.contains("শেষ ৪")) -> {
                        ayahStart = 107; ayahEnd = 110
                    }
                    entry.id == 18 && (tailLow.contains("প্রথম দশ") || tailLow.contains("প্রথম ১০")) -> {
                        ayahStart = 1; ayahEnd = 10
                    }
                    entry.id == 2 && (tailLow.contains("শেষ দুই") || tailLow.contains("শেষ ২") || tailLow.contains("শেষ আয়াত")) -> {
                        ayahStart = 285; ayahEnd = 286
                    }
                    entry.id == 59 && (tailLow.contains("শেষ তিন") || tailLow.contains("শেষ ৩") || tailLow.contains("শেষ আয়াত")) -> {
                        ayahStart = 22; ayahEnd = 24
                    }
                }
            }

            addRef(
                QuranReference(
                    surahId = entry.id,
                    surahNameBn = entry.nameBn,
                    surahNameEn = entry.nameEn,
                    ayahStart = ayahStart,
                    ayahEnd = ayahEnd
                )
            )
        }

        return found.values.toList()
    }

    private fun resolveSurah(rawPhrase: String): SurahLookupEntry? {
        val cleaned = rawPhrase
            .lowercase()
            .replace("আল-", "")
            .replace("আত-", "")
            .replace("আস-", "")
            .replace("আশ-", "")
            .replace("আন-", "")
            .replace("আর-", "")
            .replace("আয-", "")
            .replace("al-", "")
            .replace("at-", "")
            .replace("as-", "")
            .replace("ash-", "")
            .replace("an-", "")
            .replace("ar-", "")
            .replace("az-", "")
            .replace("শরীফের", "")
            .replace("শরীফ", "")
            .trim()
        if (cleaned.isBlank()) return null

        val firstWord = cleaned.split(Regex("\\s+")).firstOrNull().orEmpty()
        val firstWordStem = stripBengaliSuffix(firstWord)

        for ((alias, entry) in ALIAS_PAIRS) {
            if (cleaned.startsWith(alias) || firstWord == alias || firstWordStem == alias) {
                return entry
            }
            if (alias.length >= 4 && firstWord.startsWith(alias)) {
                return entry
            }
        }
        return null
    }

    private fun stripBengaliSuffix(word: String): String {
        val suffixes = listOf("য়ের", "এর", "ের", "র", "কে", "তে", "টি")
        for (suf in suffixes) {
            if (word.endsWith(suf) && word.length > suf.length + 1) {
                return word.removeSuffix(suf)
            }
        }
        return word
    }

    private fun parseDigits(raw: String): Int? {
        if (raw.isBlank()) return null
        val normalized = buildString {
            for (ch in raw) {
                when (ch) {
                    in '০'..'৯' -> append(('0'.code + (ch.code - '০'.code)).toChar())
                    in '0'..'9' -> append(ch)
                }
            }
        }
        return normalized.toIntOrNull()
    }
}
