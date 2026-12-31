package com.example.data.repository

import android.content.Context
import com.example.data.local.HadithBookmarkEntity
import com.example.data.local.HadithEntryEntity
import com.example.data.local.HadithLibraryDao
import com.example.data.local.HadithReadingStateEntity
import com.example.data.local.HadithSectionSummary
import com.example.util.ArabicTextValidator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class HadithBabMeta(
    val babId: String,
    val titleBn: String,
    val titleUr: String,
    val comingSoon: Boolean = true
) {
    fun localizedTitle(lang: com.example.data.model.AppLanguage): String = when (lang) {
        com.example.data.model.AppLanguage.URDU -> titleUr.ifBlank { titleBn }
        com.example.data.model.AppLanguage.ENGLISH -> when (babId) {
            "chahal_ch1_iman_b1" -> "Hadiths 1–17 (Intention, Faith & Sunnah)"
            "chahal_ch2_mawt_b1" -> "Hadiths 18–30 (Shroud, Patience & Visiting Graves)"
            "chahal_ch3_nikah_b1" -> "Hadiths 31–40 (Mahr, Veil & Iddah)"
            "farameen_ch1_ilm_b1" -> "Hadiths 1–15 (Virtues & Calling to Good)"
            "farameen_ch2_dua_b1" -> "Hadiths 16–30 (Duas & Social Etiquette)"
            "farameen_ch3_akhirah_b1" -> "Hadiths 31–40 (Tribulations, Love & Prayer)"
            "anwaar_b1_intro" -> "Introduction & Book Overview"
            "anwaar_b2_pre" -> "Introduction to Hadith Sciences"
            "anwaar_b2_def" -> "Definition & Categories of Hadith"
            "anwaar_b3_iman" -> "Book of Faith (Iman & Islam)"
            "anwaar_b3_taqdir" -> "Divine Decree (Taqdir) & Beliefs"
            "riaz_us_saliheen_notes_notes_b1" -> "All Notes & Summaries"
            "bukhari_wahy_b1" -> "Accounts of Revelation"
            "bukhari_wahy_b2" -> "Importance of Intention"
            "bukhari_iman_b1" -> "Foundations of Islam"
            "bukhari_iman_b2" -> "Branches of Faith"
            "muslim_iman_b1" -> "Iman, Islam & Ihsan"
            "abudawud_taharah_b1" -> "Chapter on Purification"
            "tirmidhi_taharah_b1" -> "Purification & Ablution"
            "nasai_taharah_b1" -> "Rulings of Purification"
            "ibnmajah_sunnah_b1" -> "Introduction & Following the Sunnah"
            "mishkat_ilm_b1" -> "Virtues of Seeking Knowledge"
            else -> babId.replace('_', ' ').replaceFirstChar { it.uppercase() }
        }
        com.example.data.model.AppLanguage.BANGLA -> titleBn
    }
}

data class HadithChapterMeta(
    val chapterId: String,
    val titleBn: String,
    val titleUr: String,
    val babs: List<HadithBabMeta>,
    val comingSoon: Boolean = true
) {
    fun localizedTitle(lang: com.example.data.model.AppLanguage): String = when (lang) {
        com.example.data.model.AppLanguage.URDU -> titleUr.ifBlank { titleBn }
        com.example.data.model.AppLanguage.ENGLISH -> when (chapterId) {
            "chahal_ch1_iman" -> "Part 1: Faith, Beliefs & Deeds (1–17)"
            "chahal_ch2_mawt" -> "Part 2: Death, Grave & Isal-e-Sawab (18–30)"
            "chahal_ch3_nikah" -> "Part 3: Marriage, Modesty & Family (31–40)"
            "farameen_ch1_ilm" -> "Part 1: Salawat, Intention & Knowledge (1–15)"
            "farameen_ch2_dua" -> "Part 2: Supplications, Character & Society (16–30)"
            "farameen_ch3_akhirah" -> "Part 3: Caution, Deeds & Hereafter (31–40)"
            "anwaar_ch1" -> "Part 1: Preface & Introduction"
            "anwaar_ch2" -> "Part 2: Definitions & Principles of Hadith"
            "anwaar_ch3" -> "Part 3: Faith & Divine Decree"
            "riaz_us_saliheen_notes_notes" -> "Parts 1–7 (All Chapters & Notes)"
            "bukhari_wahy" -> "Beginning of Revelation"
            "bukhari_iman" -> "Book of Faith (Kitab al-Iman)"
            "muslim_iman" -> "Book of Faith (Kitab al-Iman)"
            "abudawud_taharah" -> "Book of Purification (Taharah)"
            "tirmidhi_taharah" -> "Purification & Prayer"
            "nasai_taharah" -> "Book of Purification (Taharah)"
            "ibnmajah_sunnah" -> "Following the Sunnah"
            "mishkat_ilm" -> "Book of Knowledge (Kitab al-Ilm)"
            else -> chapterId.replace('_', ' ').replaceFirstChar { it.uppercase() }
        }
        com.example.data.model.AppLanguage.BANGLA -> titleBn
    }
}

data class HadithCollectionMeta(
    val collectionId: String,
    val titleBn: String,
    val titleUr: String,
    val arabicTitle: String,
    val compilerBn: String,
    val publisherNoteBn: String,
    val chapters: List<HadithChapterMeta>,
    val comingSoon: Boolean = true,
    val isStudyNote: Boolean = false,
    val isDownloadable: Boolean = false
) {
    fun localizedTitle(lang: com.example.data.model.AppLanguage): String = when (lang) {
        com.example.data.model.AppLanguage.URDU -> titleUr.ifBlank { titleBn }
        com.example.data.model.AppLanguage.ENGLISH -> when (collectionId) {
            "faizan_chahal_ahadees" -> "Faizan-e-Chahal Ahadees (40 Hadiths)"
            "farameen_mustafa_40" -> "40 Farameen-e-Mustafa"
            "anwaar_ul_hadees" -> "Anwaar-ul-Hadees"
            "arbaeen_nawawi" -> "Al-Arba'een An-Nawawiyyah"
            "sahih_bukhari" -> "Sahih al-Bukhari"
            "sahih_muslim" -> "Sahih Muslim"
            "sunan_abu_dawud" -> "Sunan Abi Dawud"
            "jami_tirmidhi" -> "Jami' at-Tirmidhi"
            "sunan_nasai" -> "Sunan an-Nasa'i"
            "sunan_ibn_majah" -> "Sunan Ibn Majah"
            "mishkat_ul_masabih" -> "Mishkat al-Masabih"
            else -> collectionId.replace('_', ' ').replaceFirstChar { it.uppercase() }
        }
        com.example.data.model.AppLanguage.BANGLA -> titleBn
    }

    fun localizedCompiler(lang: com.example.data.model.AppLanguage): String = when (lang) {
        com.example.data.model.AppLanguage.BANGLA -> compilerBn
        com.example.data.model.AppLanguage.URDU -> when (collectionId) {
            "faizan_chahal_ahadees" -> "مجلس المدینۃ العلمیۃ (دعوتِ اسلامی)"
            "farameen_mustafa_40" -> "مکتبۃ المدینہ (دعوتِ اسلامی)"
            "anwaar_ul_hadees" -> "مفتی جلال الدین احمد امجدی رحمۃ اللہ علیہ"
            "arbaeen_nawawi" -> "امام یحییٰ بن شرف النووی رحمۃ اللہ علیہ"
            "sahih_bukhari" -> "امام محمد بن اسماعیل البخاری رحمۃ اللہ علیہ"
            "sahih_muslim" -> "امام مسلم بن حجاج رحمۃ اللہ علیہ"
            "sunan_abu_dawud" -> "امام سلیمان بن اشعث ابو داؤد رحمۃ اللہ علیہ"
            "jami_tirmidhi" -> "امام محمد بن عیسیٰ الترمذی رحمۃ اللہ علیہ"
            "sunan_nasai" -> "امام احمد بن شعیب النسائی رحمۃ اللہ علیہ"
            "sunan_ibn_majah" -> "امام محمد بن یزید ابن ماجہ رحمۃ اللہ علیہ"
            "mishkat_ul_masabih" -> "امام خطیب تبریزی رحمۃ اللہ علیہ"
            else -> compilerBn
        }
        com.example.data.model.AppLanguage.ENGLISH -> when (collectionId) {
            "faizan_chahal_ahadees" -> "Majlis-ul-Madinatul Ilmiyyah (Dawat-e-Islami)"
            "farameen_mustafa_40" -> "Maktaba-tul-Madina (Dawat-e-Islami)"
            "anwaar_ul_hadees" -> "Mufti Jalaluddin Ahmad Amjadi (RA)"
            "arbaeen_nawawi" -> "Imam Yahya ibn Sharaf an-Nawawi (RA)"
            "sahih_bukhari" -> "Imam Muhammad ibn Ismail al-Bukhari (RA)"
            "sahih_muslim" -> "Imam Muslim ibn al-Hajjaj (RA)"
            "sunan_abu_dawud" -> "Imam Sulayman ibn al-Ash'ath Abu Dawud (RA)"
            "jami_tirmidhi" -> "Imam Muhammad ibn Isa at-Tirmidhi (RA)"
            "sunan_nasai" -> "Imam Ahmad ibn Shu'ayb an-Nasa'i (RA)"
            "sunan_ibn_majah" -> "Imam Muhammad ibn Yazid Ibn Majah (RA)"
            "mishkat_ul_masabih" -> "Imam Khatib at-Tabrizi (RA)"
            else -> compilerBn
        }
    }

    fun localizedPublisherNote(lang: com.example.data.model.AppLanguage): String = when (lang) {
        com.example.data.model.AppLanguage.BANGLA -> publisherNoteBn
        com.example.data.model.AppLanguage.URDU -> when (collectionId) {
            "faizan_chahal_ahadees" -> "مکمل ۴۰ احادیث (عربی، بنگلہ اور اردو) آف لائن دستیاب ہیں۔"
            "farameen_mustafa_40" -> "مکمل ۴۰ فرامینِ مصطفیٰ (عربی، بنگلہ اور اردو) آف لائن دستیاب ہیں۔"
            "anwaar_ul_hadees" -> "باب وار مکمل حصے ۱–۳ (بنگلہ اور اردو) آف لائن دستیاب ہیں۔"
            "arbaeen_nawawi" -> "جلد ۱ کے ۷۶ باب وار مطالعاتی نوٹس (بنگلہ اور اردو) آف لائن دستیاب ہیں۔"
            "mishkat_ul_masabih" -> "تصدیق شدہ آن لائن پیک (عربی + انگریزی) ڈاؤن لوڈ کر کے آف لائن پڑھیں۔"
            else -> "آن لائن پیک ڈاؤن لوڈ کر کے آف لائن مطالعہ کیا جا سکتا ہے۔"
        }
        com.example.data.model.AppLanguage.ENGLISH -> when (collectionId) {
            "faizan_chahal_ahadees" -> "40 complete chapter-wise hadiths (Arabic, Bangla & Urdu) available offline."
            "farameen_mustafa_40" -> "40 complete sayings (Arabic, Bangla & Urdu) available offline."
            "anwaar_ul_hadees" -> "Parts 1–3 complete study chapters (Bangla & Urdu) available offline."
            "arbaeen_nawawi" -> "76 chapter-wise study notes from Volume 1 available offline."
            "mishkat_ul_masabih" -> "Downloadable online pack (Arabic + English) for offline reading."
            else -> "Download the verified online pack for offline reading."
        }
    }
}

/**
 * Single unified Hadith Library repository.
 * Hierarchy: Collection -> Chapter -> Bab -> Entries (Arabic RTL + Bangla/Urdu).
 *  - 4 bundled real books seeded idempotently from assets/data/hadith_library.json (v2):
 *      • Faizan-e-Chahal-Ahadees (40 complete BN/UR paired hadiths)
 *      • 40 Farameen-e-Mustafa (40 complete BN/UR paired hadiths)
 *      • Anwaar-ul-Hadees (5 complete Bab sections from Parts 1–3)
 *      • Faizan-e-Riyaz-us-Saliheen Vol 1 (76 preserved study notes)
 *  - All 6 Sihah Sittah canonical books + Mishkatul Masabih are configured with Bab-by-Bab
 *    structure and on-demand HTTPS pack downloading via [HadithPackDownloadManager].
 *    ZERO fake/sample Hadith rows.
 */
class HadithLibraryRepository(
    private val dao: HadithLibraryDao
) {
    private val rah = ArabicTextValidator.FULL_RAH_MALE
    private val saw = ArabicTextValidator.FULL_SAW

    val collections: List<HadithCollectionMeta> = listOf(
        HadithCollectionMeta(
            collectionId = "chahal_ahadees",
            titleBn = "ফয়যানে চেহেল আহাদিস",
            titleUr = "فیضانِ چہل احادیث",
            arabicTitle = "فيضان چهل أحاديث",
            compilerBn = "মাজলিসুল মদীনাতুল ইলমিয়্যাহ (দাওয়াতে ইসলামী)",
            publisherNoteBn = "সম্পূর্ণ ৪০টি বাবভিত্তিক হাদিস (আরবি, বাংলা ও উর্দু) অফলাইনে প্রস্তুত।",
            comingSoon = false,
            isStudyNote = false,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "chahal_ch1_iman",
                    titleBn = "পর্ব ১: ঈমান, আকীদা ও আমল (হাদিস ১–১৭)",
                    titleUr = "باب ۱: ایمان، عقائد اور اعمال (احادیث ۱–۱۷)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("chahal_ch1_iman_b1", "হাদিস ১–১৭ (নিয়ত, ঈমান ও সুন্নাত)", "احادیث ۱–۱۷ (نیت، ایمان اور سنت)", comingSoon = false)
                    )
                ),
                HadithChapterMeta(
                    chapterId = "chahal_ch2_mawt",
                    titleBn = "পর্ব ২: মৃত্যু, কবর ও ইসালে সওয়াব (হাদিস ১৮–৩০)",
                    titleUr = "باب ۲: موت، قبر اور ایصالِ ثواب (احادیث ۱۸–۳۰)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("chahal_ch2_mawt_b1", "হাদিস ১৮–৩০ (কাফন, শোক ও কবর জিয়ারত)", "احادیث ۱۸–۳۰ (کفن، صبر اور زیارتِ قبر)", comingSoon = false)
                    )
                ),
                HadithChapterMeta(
                    chapterId = "chahal_ch3_nikah",
                    titleBn = "পর্ব ৩: নিকাহ, পর্দা ও পরিবার (হাদিস ৩১–৪০)",
                    titleUr = "باب ۳: نکاح، پردہ اور عائلی احکام (احادیث ۳۱–۴۰)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("chahal_ch3_nikah_b1", "হাদিস ৩১–৪০ (দেনমোহর, পর্দা ও ইদ্দত)", "احادیث ۳۱–۴۰ (مہر، پردہ اور عدت)", comingSoon = false)
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "farameen_40",
            titleBn = "৪০ ফরমানে মুস্তফা $saw",
            titleUr = "۴۰ فرامینِ مصطفیٰ $saw",
            arabicTitle = "أربعون حديثًا من فرامين المصطفى",
            compilerBn = "মাকতাবাতুল মদীনা (দাওয়াতে ইসলামী)",
            publisherNoteBn = "সম্পূর্ণ ৪০টি ফরমানে মুস্তফা $saw (আরবি, বাংলা ও উর্দু) অফলাইনে প্রস্তুত।",
            comingSoon = false,
            isStudyNote = false,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "farameen_ch1_ilm",
                    titleBn = "পর্ব ১: দরূদ, নিয়ত ও ইলম (হাদিস ১–১৫)",
                    titleUr = "باب ۱: درود، نیت اور علم (احادیث ۱–۱۵)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("farameen_ch1_ilm_b1", "হাদিস ১–১৫ (ফযীলত ও নেকির দাওয়াত)", "احادیث ۱–۱۵ (فضائل اور نیکی کی دعوت)", comingSoon = false)
                    )
                ),
                HadithChapterMeta(
                    chapterId = "farameen_ch2_dua",
                    titleBn = "পর্ব ২: দোয়া, আখলাক ও সমাজ (হাদিস ১৬–৩০)",
                    titleUr = "باب ۲: دعا، اخلاق اور معاشرت (احادیث ۱۶–۳۰)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("farameen_ch2_dua_b1", "হাদিস ১৬–৩০ (দোয়া ও সামাজিক আদব)", "احادیث ۱۶–۳۰ (دعا اور معاشرتی آداب)", comingSoon = false)
                    )
                ),
                HadithChapterMeta(
                    chapterId = "farameen_ch3_akhirah",
                    titleBn = "পর্ব ৩: সতর্কতা, আমল ও পরকাল (হাদিস ৩১–৪০)",
                    titleUr = "باب ۳: احتیاط، اعمال اور آخرت (احادیث ۳۱–۴۰)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("farameen_ch3_akhirah_b1", "হাদিস ৩১–৪০ (ফিতনা, ভালোবাসা ও নামায)", "احادیث ۳۱–۴۰ (فتنہ، محبت اور نماز)", comingSoon = false)
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "anwaar_ul_hadees",
            titleBn = "আনওয়ারুল হাদিস",
            titleUr = "انوارُ الحدیث",
            arabicTitle = "أنوار الحديث",
            compilerBn = "মুফতী জালালুদ্দীন আহমদ আমজাদী $rah",
            publisherNoteBn = "বাবভিত্তিক সম্পূর্ণ পর্ব ১–৩ (বাংলা ও উর্দু) অফলাইনে প্রস্তুত।",
            comingSoon = false,
            isStudyNote = false,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "anwaar_ch1",
                    titleBn = "পর্ব ১: ভূমিকা ও কিতাব পরিচিতি",
                    titleUr = "حصہ ۱: مقدمہ اور تعارف",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("anwaar_b1_intro", "ভূমিকা ও কিতাব পরিচিতি", "مقدمہ اور تعارفِ کتاب", comingSoon = false)
                    )
                ),
                HadithChapterMeta(
                    chapterId = "anwaar_ch2",
                    titleBn = "পর্ব ২: হাদিসের সংজ্ঞা ও মূলনীতি",
                    titleUr = "حصہ ۲: حدیث کی تعریف اور اصول",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("anwaar_b2_pre", "হাদিস চর্চার ভূমিকা ও গুরুত্ব", "علمِ حدیث کا تعارف اور اہمیت", comingSoon = false),
                        HadithBabMeta("anwaar_b2_def", "হাদিসের সংজ্ঞা ও মৌলিক প্রকারভেদ", "حدیث کی تعریف اور بنیادی اقسام", comingSoon = false)
                    )
                ),
                HadithChapterMeta(
                    chapterId = "anwaar_ch3",
                    titleBn = "পর্ব ৩: কিতাবুল ঈমান ও তাকদীর",
                    titleUr = "حصہ ۳: کتاب الایمان اور تقدیر",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("anwaar_b3_iman", "কিতাবুল ঈমান (ঈমান ও ইসলামের ব্যাখ্যা)", "کتاب الایمان (ایمان و اسلام کی شرح)", comingSoon = false),
                        HadithBabMeta("anwaar_b3_taqdir", "তাকদীরের বর্ণনা ও আকীদা", "تقدیر کا بیان اور عقائد", comingSoon = false)
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "riaz_us_saliheen_notes",
            titleBn = "ফয়যানে রিয়াদুস সালেহীন — খণ্ড ১",
            titleUr = "فیضانِ ریاضُ الصالحین — جلد ۱",
            arabicTitle = "فيضان رياض الصالحين",
            compilerBn = "ইমাম ইয়াহইয়া ইবনে শরফ আন-নববী $rah",
            publisherNoteBn = "খণ্ড ১-এর ৭৬টি বাবভিত্তিক বাংলা ও উর্দু অধ্যয়ন নোট অফলাইনে প্রস্তুত।",
            comingSoon = false,
            isStudyNote = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "riaz_us_saliheen_notes_notes",
                    titleBn = "পর্ব ১–৭ (সকল বাব ও নোট)",
                    titleUr = "حصہ ۱–۷ (تمام ابواب و نوٹس)",
                    comingSoon = false,
                    babs = listOf(
                        HadithBabMeta("riaz_us_saliheen_notes_notes_b1", "সকল নোট ও সারসংক্ষেপ", "تمام نوٹس و خلاصہ", comingSoon = false)
                    )
                )
            )
        ),
        // ─── Sihah Sittah (6 Canonical Books) + Mishkat — On-demand HTTPS packs ───
        HadithCollectionMeta(
            collectionId = "sahih_bukhari",
            titleBn = "সহীহ বুখারী",
            titleUr = "صحیح بخاری",
            arabicTitle = "الجامع الصحيح للبخاري",
            compilerBn = "ইমাম মুহাম্মদ ইবনে ইসমাইল আল-বুখারী $rah",
            publisherNoteBn = "যাচাইকৃত বাবভিত্তিক অনলাইন প্যাক প্রকাশিত হলে ডাউনলোড করে অফলাইনে পড়া যাবে। কোনো কাল্পনিক হাদিস যুক্ত করা হয়নি।",
            comingSoon = true,
            isDownloadable = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "bukhari_wahy",
                    titleBn = "ওহীর সূচনা",
                    titleUr = "بدء الوحی",
                    babs = listOf(
                        HadithBabMeta("bukhari_wahy_b1", "ওহী নাযিলের বিবরণ", "وحی کی ابتدا کا بیان"),
                        HadithBabMeta("bukhari_wahy_b2", "নিয়তের গুরুত্ব", "نیت کا بیان")
                    )
                ),
                HadithChapterMeta(
                    chapterId = "bukhari_iman",
                    titleBn = "কিতাবুল ঈমান",
                    titleUr = "کتاب الایمان",
                    babs = listOf(
                        HadithBabMeta("bukhari_iman_b1", "ইসলামের ভিত্তি", "اسلام کی بنیاد"),
                        HadithBabMeta("bukhari_iman_b2", "ঈমানের শাখা-প্রশাখা", "ایمان کے شعبے")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "sahih_muslim",
            titleBn = "সহীহ মুসলিম",
            titleUr = "صحیح مسلم",
            arabicTitle = "صحيح مسلم",
            compilerBn = "ইমাম মুসলিম ইবনে হাজ্জাজ $rah",
            publisherNoteBn = "যাচাইকৃত বাবভিত্তিক অনলাইন প্যাক প্রকাশিত হলে ডাউনলোড করে অফলাইনে পড়া যাবে। কোনো কাল্পনিক হাদিস যুক্ত করা হয়নি।",
            comingSoon = true,
            isDownloadable = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "muslim_iman",
                    titleBn = "কিতাবুল ঈমান",
                    titleUr = "کتاب الایمان",
                    babs = listOf(
                        HadithBabMeta("muslim_iman_b1", "ঈমান, ইসলাম ও ইহসান", "ایمان، اسلام اور احسان")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "sunan_abu_dawud",
            titleBn = "সুনানে আবু দাউদ",
            titleUr = "سنن ابو داؤد",
            arabicTitle = "سنن أبي داود",
            compilerBn = "ইমাম সুলাইমান ইবনুল আশআস আবু দাউদ $rah",
            publisherNoteBn = "যাচাইকৃত বাবভিত্তিক অনলাইন প্যাক প্রকাশিত হলে ডাউনলোড করে অফলাইনে পড়া যাবে।",
            comingSoon = true,
            isDownloadable = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "abudawud_taharah",
                    titleBn = "কিতাবুত তাহারাত (পবিত্রতা)",
                    titleUr = "کتاب الطہارۃ",
                    babs = listOf(
                        HadithBabMeta("abudawud_taharah_b1", "পবিত্রতার অধ্যায়", "طہارت کا بیان")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "jami_tirmidhi",
            titleBn = "জামে তিরমিযী",
            titleUr = "جامع ترمذی",
            arabicTitle = "جامع الترمذي",
            compilerBn = "ইমাম মুহাম্মদ ইবনে ঈসা আত-তিরমিযী $rah",
            publisherNoteBn = "যাচাইকৃত বাবভিত্তিক অনলাইন প্যাক প্রকাশিত হলে ডাউনলোড করে অফলাইনে পড়া যাবে।",
            comingSoon = true,
            isDownloadable = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "tirmidhi_taharah",
                    titleBn = "পবিত্রতা ও নামায",
                    titleUr = "ابواب الطہارۃ والصلاۃ",
                    babs = listOf(
                        HadithBabMeta("tirmidhi_taharah_b1", "পবিত্রতা ও অযুর বিবরণ", "طہارت اور وضو کا بیان")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "sunan_nasai",
            titleBn = "সুনানে নাসাঈ",
            titleUr = "سنن نسائی",
            arabicTitle = "سنن النسائي",
            compilerBn = "ইমাম আহমদ ইবনে শুআইব আন-নাসাঈ $rah",
            publisherNoteBn = "যাচাইকৃত বাবভিত্তিক অনলাইন প্যাক প্রকাশিত হলে ডাউনলোড করে অফলাইনে পড়া যাবে।",
            comingSoon = true,
            isDownloadable = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "nasai_taharah",
                    titleBn = "কিতাবুত তাহারাত",
                    titleUr = "کتاب الطہارۃ",
                    babs = listOf(
                        HadithBabMeta("nasai_taharah_b1", "পবিত্রতার বিধান", "طہارت کے احکام")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "sunan_ibn_majah",
            titleBn = "সুনানে ইবনে মাজাহ",
            titleUr = "سنن ابن ماجہ",
            arabicTitle = "سنن ابن ماجه",
            compilerBn = "ইমাম মুহাম্মদ ইবনে ইয়াযীদ ইবনে মাজাহ $rah",
            publisherNoteBn = "যাচাইকৃত বাবভিত্তিক অনলাইন প্যাক প্রকাশিত হলে ডাউনলোড করে অফলাইনে পড়া যাবে।",
            comingSoon = true,
            isDownloadable = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "ibnmajah_sunnah",
                    titleBn = "সুন্নাতের অনুসরণ",
                    titleUr = "اتباع سنت رسول اللہ",
                    babs = listOf(
                        HadithBabMeta("ibnmajah_sunnah_b1", "মুকাদ্দিমা ও সুন্নাত", "مقدمہ اور اتباعِ سنت")
                    )
                )
            )
        ),
        HadithCollectionMeta(
            collectionId = "mishkat",
            titleBn = "মিশকাতুল মাসাবীহ",
            titleUr = "مشکوٰۃ المصابیح",
            arabicTitle = "مشكاة المصابيح",
            compilerBn = "ইমাম খতীব তাবরীযী $rah",
            publisherNoteBn = "যাচাইকৃত বাবভিত্তিক অনলাইন প্যাক (আরবি + ইংরেজি) ডাউনলোড করে অফলাইনে পড়া যাবে।",
            comingSoon = true,
            isDownloadable = true,
            chapters = listOf(
                HadithChapterMeta(
                    chapterId = "mishkat_ilm",
                    titleBn = "কিতাবুল ইলম",
                    titleUr = "کتاب العلم",
                    babs = listOf(
                        HadithBabMeta("mishkat_ilm_b1", "ইলম অর্জনের মর্যাদা", "علم حاصل کرنے کی فضیلت")
                    )
                )
            )
        )
    )

    /**
     * Canonical Hadith Library collections shown strictly in the dedicated Hadith tab
     * (6 Sihah Sittah + Mishkatul Masabih). Short notes & 40-hadith booklets live only
     * inside Library -> Hadith Notes to eliminate cross-screen duplication.
     */
    val canonicalLibraryBooks: List<HadithCollectionMeta>
        get() = collections.filter { it.isDownloadable }

    suspend fun getCollectionCounts(): Map<String, Int> = withContext(Dispatchers.IO) {
        collections.associate { col ->
            col.collectionId to dao.countEntriesForCollection(col.collectionId)
        }
    }

    suspend fun deleteDownloadedPack(collectionId: String) = withContext(Dispatchers.IO) {
        dao.deleteEntriesForCollection(collectionId)
    }

    suspend fun updateTranslations(hadithId: String, bn: String, ur: String, en: String) = withContext(Dispatchers.IO) {
        dao.updateTranslations(hadithId, bn, ur, en)
    }

    suspend fun getTranslationStatuses(context: Context): Map<String, HadithPackDownloadManager.HadithTranslationStatus> =
        withContext(Dispatchers.IO) {
            val mgr = HadithPackDownloadManager(context, dao)
            canonicalLibraryBooks.associate { col ->
                col.collectionId to mgr.getTranslationStatus(col.collectionId)
            }
        }

    suspend fun seedBundledArabicCoreIfNeeded(
        context: Context,
        collectionMeta: HadithCollectionMeta
    ): Int = withContext(Dispatchers.IO) {
        if (!collectionMeta.isDownloadable) return@withContext 0
        val existing = dao.countEntriesForCollection(collectionMeta.collectionId)
        if (existing > 0) return@withContext existing
        val mgr = HadithPackDownloadManager(context, dao)
        if (!mgr.hasBundledArabicCore(collectionMeta.collectionId)) return@withContext 0
        mgr.importBundledArabicCore(collectionMeta)
    }

    suspend fun ensureAssetSeeded(context: Context) = withContext(Dispatchers.IO) {
        val raw = com.example.util.CompressedStreamHelper.openAssetText(
            context,
            "data/hadith_library.json"
        ) ?: return@withContext

        val root = runCatching { JSONObject(raw) }.getOrNull() ?: return@withContext
        val assetVersion = root.optInt("version", 1)
        val arr = root.optJSONArray("entries") ?: return@withContext

        val prefs = context.getSharedPreferences("hadith_seed_prefs", Context.MODE_PRIVATE)
        val seededVersion = prefs.getInt("seeded_asset_version", 0)
        val chahalCount = dao.countEntriesForCollection("chahal_ahadees")
        if (seededVersion >= assetVersion && chahalCount >= 40) {
            return@withContext
        }

        val bundledIds = setOf("chahal_ahadees", "farameen_40", "anwaar_ul_hadees", "riaz_us_saliheen_notes")
        val metaMap = collections.associateBy { it.collectionId }
        val entities = ArrayList<HadithEntryEntity>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            val id = o.optString("hadithId", "").trim()
            if (id.isEmpty()) continue
            val colId = o.optString("collectionId", "")
            val colMeta = metaMap[colId]
            val srcNote = o.optString("sourceNote", "")
            val bnText = o.optString("banglaTranslation", "")
            val urText = o.optString("urduTranslation", "")
            val enText = o.optString("englishTranslation", "")
            val arText = o.optString("arabicText", "")
            val isNote = colMeta?.isStudyNote == true
            val extractedNarrator = extractNarratorFromHadith(arText, bnText, urText)
            val extractedGrading = extractGradingFromHadith(bnText, urText, srcNote)
            entities.add(
                HadithEntryEntity(
                    hadithId = id,
                    collectionId = colId,
                    collectionNameBn = colMeta?.titleBn ?: colId,
                    compiler = colMeta?.compilerBn.orEmpty(),
                    publisher = "মাকতাবাতুল মদীনা (দাওয়াতে ইসলামী)",
                    edition = if (isNote) "অধ্যয়ন সারসংক্ষেপ" else "পূর্ণাঙ্গ হাদিস",
                    arabicText = arText,
                    banglaTranslation = bnText,
                    urduTranslation = urText,
                    sharh = enText,
                    narrator = extractedNarrator,
                    chapterId = o.optString("chapterId", ""),
                    babId = o.optString("babId", ""),
                    hadithNumber = o.optString("hadithNumber", "${i + 1}"),
                    grading = extractedGrading,
                    reference = srcNote,
                    verifiedLicense = true
                )
            )
        }
        if (entities.isNotEmpty()) {
            bundledIds.forEach { dao.deleteEntriesForCollection(it) }
            entities.chunked(100).forEach { batch -> dao.upsertEntries(batch) }
            prefs.edit().putInt("seeded_asset_version", assetVersion).apply()
        }
    }

    fun observeBookmarks(): Flow<List<HadithBookmarkEntity>> = dao.observeBookmarks()

    fun observeReadingStates(): Flow<List<HadithReadingStateEntity>> = dao.observeReadingStates()

    fun observeEntriesForBab(
        collectionId: String,
        chapterId: String,
        babId: String
    ): Flow<List<HadithEntryEntity>> = dao.observeEntriesForBab(collectionId, chapterId, babId)

    fun observeEntriesForCollection(
        collectionId: String,
        limit: Int = 500
    ): Flow<List<HadithEntryEntity>> = dao.observeEntriesForCollection(collectionId, limit)

    fun observeSectionSummaries(collectionId: String): Flow<List<HadithSectionSummary>> =
        dao.observeSectionSummaries(collectionId)

    suspend fun searchEntriesInCollection(collectionId: String, query: String): List<HadithEntryEntity> =
        withContext(Dispatchers.IO) {
            val cleaned = query.trim()
            if (cleaned.isEmpty()) return@withContext emptyList()
            dao.searchEntriesInCollection(collectionId, cleaned, limit = 120)
        }

    suspend fun toggleBookmark(
        hadithId: String,
        collectionId: String,
        chapterId: String,
        babId: String,
        titleBn: String
    ): Boolean = withContext(Dispatchers.IO) {
        val exists = dao.getAllBookmarksOnce().any { it.hadithId == hadithId }
        if (exists) {
            dao.deleteBookmark(hadithId)
            false
        } else {
            dao.upsertBookmark(
                HadithBookmarkEntity(
                    hadithId = hadithId,
                    collectionId = collectionId,
                    chapterId = chapterId,
                    babId = babId,
                    titleBn = titleBn
                )
            )
            true
        }
    }

    suspend fun saveLastRead(
        collectionId: String,
        chapterId: String,
        babId: String,
        hadithId: String = "",
        scrollIndex: Int = 0
    ) = withContext(Dispatchers.IO) {
        dao.upsertReadingState(
            HadithReadingStateEntity(
                collectionId = collectionId,
                lastChapterId = chapterId,
                lastBabId = babId,
                lastHadithId = hadithId,
                scrollIndex = scrollIndex.coerceAtLeast(0),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun searchVerifiedEntries(query: String): List<HadithEntryEntity> =
        withContext(Dispatchers.IO) {
            val cleaned = query.trim()
            if (cleaned.isEmpty()) return@withContext emptyList()
            val direct = dao.searchEntries(cleaned, limit = 60)
            if (direct.isNotEmpty()) return@withContext direct
            searchVerifiedEntriesForAi(cleaned, limit = 40)
        }

    suspend fun searchVerifiedEntriesForAi(query: String, limit: Int = 5): List<HadithEntryEntity> =
        withContext(Dispatchers.IO) {
            val cleaned = query.trim()
            if (cleaned.isEmpty()) return@withContext emptyList()
            val direct = dao.searchEntries(cleaned, limit = limit)
            if (direct.size >= limit) return@withContext direct

            val stopWords = setOf(
                "হাদিস", "হাদীস", "শরীফ", "সম্পর্কে", "বলুন", "বলেন", "কি", "কী", "হয়", "হবে", "কেন",
                "কোন", "কত", "নম্বর", "থেকে", "এবং", "ও", "বা", "এর", "একটি", "জানতে", "চাই",
                "hadith", "about", "what", "does", "say", "from", "the", "and", "for", "with", "into",
                "حدیث", "شریف", "کے", "بارے", "میں", "بتائیں", "کیا", "ہے", "اور", "سے"
            )
            val tokens = cleaned
                .replace(Regex("[?,!।:;\"'()\\[\\]\\-]+"), " ")
                .split(Regex("\\s+"))
                .map { it.trim() }
                .filter { it.length >= 2 && it.lowercase() !in stopWords }
                .distinct()
                .take(5)

            if (tokens.isEmpty()) return@withContext direct

            val merged = LinkedHashMap<String, Pair<HadithEntryEntity, Int>>()
            direct.forEach { e -> merged[e.hadithId] = e to 10 }
            tokens.forEach { token ->
                dao.searchEntries(token, limit = 25).forEach { entry ->
                    val hay = buildString {
                        append(entry.banglaTranslation).append(' ')
                        append(entry.urduTranslation).append(' ')
                        append(entry.sharh).append(' ')
                        append(entry.volume).append(' ')
                        append(entry.hadithNumber)
                    }.lowercase()
                    val prev = merged[entry.hadithId]?.second ?: 0
                    val bonus = if (hay.contains(token.lowercase())) 2 else 1
                    merged[entry.hadithId] = entry to (prev + bonus)
                }
            }
            merged.values
                .sortedByDescending { it.second }
                .map { it.first }
                .take(limit)
        }

    suspend fun exportBackupJsonObject(): JSONObject = withContext(Dispatchers.IO) {
        val bookmarks = dao.getAllBookmarksOnce()
        val states = dao.getAllReadingStatesOnce()
        JSONObject().apply {
            put("hadithBookmarks", JSONArray().apply {
                bookmarks.forEach { b ->
                    put(JSONObject().apply {
                        put("hadithId", b.hadithId)
                        put("collectionId", b.collectionId)
                        put("chapterId", b.chapterId)
                        put("babId", b.babId)
                        put("titleBn", b.titleBn)
                        put("createdAt", b.createdAt)
                    })
                }
            })
            put("hadithReadingState", JSONArray().apply {
                states.forEach { s ->
                    put(JSONObject().apply {
                        put("collectionId", s.collectionId)
                        put("lastChapterId", s.lastChapterId)
                        put("lastBabId", s.lastBabId)
                        put("lastHadithId", s.lastHadithId)
                        put("scrollIndex", s.scrollIndex)
                        put("updatedAt", s.updatedAt)
                    })
                }
            })
        }
    }

    suspend fun importBackupJsonObject(obj: JSONObject) = withContext(Dispatchers.IO) {
        obj.optJSONArray("hadithBookmarks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val hadithId = o.optString("hadithId", "")
                if (hadithId.isBlank()) continue
                dao.upsertBookmark(
                    HadithBookmarkEntity(
                        hadithId = hadithId,
                        collectionId = o.optString("collectionId", ""),
                        chapterId = o.optString("chapterId", ""),
                        babId = o.optString("babId", ""),
                        titleBn = o.optString("titleBn", ""),
                        createdAt = o.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
        }
        obj.optJSONArray("hadithReadingState")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val collectionId = o.optString("collectionId", "")
                if (collectionId.isBlank()) continue
                dao.upsertReadingState(
                    HadithReadingStateEntity(
                        collectionId = collectionId,
                        lastChapterId = o.optString("lastChapterId", ""),
                        lastBabId = o.optString("lastBabId", ""),
                        lastHadithId = o.optString("lastHadithId", ""),
                        scrollIndex = o.optInt("scrollIndex", 0).coerceAtLeast(0),
                        updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
        }
    }

    companion object {
        private val BN_NARRATOR_REGEX = Regex(
            "(?:হযরত|হজরত|সাইয়্যিদুনা|সাইয়্যিদুনা)\\s+([^\\n:,।]{3,55}?)\\s*(?:থেকে বর্ণিত|বর্ণনা করেন|রাদিয়াল্লাহু|রাদিয়াল্লাহু|رَضِيَ)"
        )
        private val UR_NARRATOR_REGEX = Regex(
            "(?:حضرت|سیدنا)\\s+([^\\n:،]{3,55}?)\\s*(?:سے روایت|بیان کرتے|فرماتے|رَضِيَ)"
        )
        private val AR_NARRATOR_REGEX = Regex(
            "(?:عَنْ|حَدَّثَنَا|أَخْبَرَنَا)\\s+([\\p{InArabic}\\s]{4,50}?)(?:قَالَ|أَنَّ|سَمِعْتُ|يَقُولُ|$)"
        )
        private val GRADING_KEYWORDS = listOf(
            "সহীহ" to "সহীহ (Sahih)",
            "সহিহ" to "সহীহ (Sahih)",
            "বুখারী" to "সহীহ / বুখারী সূত্রে",
            "মুসলিম" to "সহীহ / মুসলিম সূত্রে",
            "হাসান" to "হাসান (Hasan)",
            "মুতাওয়াতির" to "মুতাওয়াতির",
            "মিশকাত" to "মিশকাত শরীফ",
            "তিরমিযী" to "সুনান / তিরমিযী",
            "আবু দাউদ" to "সুনান / আবু দাউদ",
            "ইবনে মাজাহ" to "সুনান / ইবনে মাজাহ",
            "নাসাঈ" to "সুনান / নাসাঈ",
            "صحیح" to "صحیح (Sahih)",
            "حسن" to "حسن (Hasan)",
            "Sahih" to "Sahih",
            "Hasan" to "Hasan",
            "Da'if" to "Da'if"
        )

        internal fun extractNarratorFromHadith(
            arabicText: String,
            banglaText: String,
            urduText: String
        ): String {
            val bnMatch = BN_NARRATOR_REGEX.find(banglaText)?.groupValues?.getOrNull(1)?.trim()
                ?.trimEnd(',', '।', ':', '-', ' ')
            if (!bnMatch.isNullOrBlank() && bnMatch.length >= 3) {
                return bnMatch.take(64)
            }
            val urMatch = UR_NARRATOR_REGEX.find(urduText)?.groupValues?.getOrNull(1)?.trim()
                ?.trimEnd('،', ':', '-', ' ')
            if (!urMatch.isNullOrBlank() && urMatch.length >= 3) {
                return urMatch.take(64)
            }
            val arMatch = AR_NARRATOR_REGEX.find(arabicText)?.groupValues?.getOrNull(1)?.trim()
            if (!arMatch.isNullOrBlank() && arMatch.length >= 3) {
                return arMatch.take(64)
            }
            return ""
        }

        internal fun extractGradingFromHadith(
            banglaText: String,
            urduText: String,
            sourceNote: String
        ): String {
            val combined = "$banglaText\n$urduText\n$sourceNote"
            for ((needle, label) in GRADING_KEYWORDS) {
                if (combined.contains(needle, ignoreCase = true)) {
                    return label
                }
            }
            return if (sourceNote.isNotBlank()) "যাচাইকৃত উৎস" else ""
        }
    }
}
