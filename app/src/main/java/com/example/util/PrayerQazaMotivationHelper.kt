package com.example.util

import com.example.data.local.NamazDailyLogEntity
import com.example.data.model.AppLanguage
import com.example.data.model.HanafiPrayerSpecs
import com.example.data.model.PrayerFardStatus

/**
 * Verified Ahl-e-Sunnat (Sunni Barelvi / Hanafi) short daily & Hijri-seasonal Hadiths
 * and previous-waqt missed Qaza detection helper.
 * Strictly uses full Arabic honorifics (zero ligatures, abbreviations, or transliterations).
 */
object PrayerQazaMotivationHelper {

    data class VerifiedPrayerHadith(
        val id: String,
        val arabicLine: String,
        val textBn: String,
        val textUr: String,
        val textEn: String,
        val sourceBn: String,
        val sourceUr: String,
        val hijriMonth: Int? = null,
        val topicTag: String = "general"
    )

    data class PreviousMissedWaqtInfo(
        val missedWaqtId: String,
        val missedWaqtLabelBn: String,
        val missedWaqtLabelUr: String,
        val missedWaqtLabelEn: String,
        val reminderHadith: VerifiedPrayerHadith
    )

    private val SAW = ArabicTextValidator.FULL_SAW
    private val RA_M = ArabicTextValidator.FULL_RA_MALE
    private val RAH_M = ArabicTextValidator.FULL_RAH_MALE

    private val WAQT_ORDER = listOf("fajr", "zuhr", "asr", "maghrib", "isha")

    val prayerReminders: List<VerifiedPrayerHadith> = listOf(
        // --- Core Prayer & Qaza Reminders (first 3 preserve Qaza prompt priority) ---
        VerifiedPrayerHadith(
            id = "farameen_40_namaz_qaza",
            arabicLine = "مَنْ تَرَكَ صَلَاةً مُتَعَمِّدًا فَقَدْ بَرِئَتْ مِنْهُ ذِمَّةُ اللّٰهِ",
            textBn = "হযরত নবী করীম $SAW ইরশাদ করেছেন: যে ব্যক্তি ইচ্ছাকৃতভাবে একটি নামাযও ত্যাগ করে, সে মহান আল্লাহ ও তাঁর রাসূলের নিরাপত্তা থেকে বিচ্ছিন্ন হয়ে পড়ে। তাই দ্রুত কাজা আদায় করে তাওবা করা জরুরি।",
            textUr = "حضور نبیِ کریم $SAW نے ارشاد فرمایا: جس نے جان بوجھ کر ایک نماز بھی چھوڑ دی، اس سے اللہ اور اس کے رسول کا ذمہ بری ہو گیا۔ اس لیے فوراً قضا ادا کر کے توبہ کریں۔",
            textEn = "The Prophet $SAW warned against intentionally leaving even a single prayer. Perform any missed Qaza promptly and repent sincerely.",
            sourceBn = "৪০ ফরমানে মুস্তফা $SAW — হাদিস ৪০ (মাকতাবাতুল মদীনা)",
            sourceUr = "۴۰ فرامینِ مصطفیٰ $SAW — حدیث ۴۰",
            topicTag = "namaz"
        ),
        VerifiedPrayerHadith(
            id = "farameen_04_niyat",
            arabicLine = "إِنَّمَا الْأَعْمَالُ بِالنِّيَّاتِ",
            textBn = "সমস্ত আমলের প্রতিদান নিয়তের ওপর নির্ভরশীল। খালিস নিয়তের সাথে এখনই নেক আমল ও নামায আদায় করুন।",
            textUr = "تمام اعمال کا دارومدار نیتوں پر ہے۔ خالص نیت کے ساتھ نیک اعمال اور نماز ادا کریں۔",
            textEn = "Actions are judged by intentions; every person gets what they sincerely intend.",
            sourceBn = "সহীহ বুখারী (হাদিস ১) / ফয়যানে চেহেল আহাদিস",
            sourceUr = "صحیح بخاری (حدیث ۱) / فیضانِ چہل احادیث",
            topicTag = "intention"
        ),
        VerifiedPrayerHadith(
            id = "namaz_comfort_reminder",
            arabicLine = "الصَّلَاةُ عِمَادُ الدِّينِ",
            textBn = "নামায দ্বীনের স্তম্ভ। পূর্ববর্তী ওয়াক্তের নামায বাকি থাকলে আলস্য না করে দ্রুত আদায় করে অন্তরে প্রশান্তি ফিরিয়ে আনুন।",
            textUr = "نماز دین کا ستون ہے۔ گزشتہ وقت کی نماز رہ گئی ہو تو سستی نہ کریں اور فوراً ادا کر کے دل کو سکون بخشیں۔",
            textEn = "Prayer is the pillar of faith; establish it diligently to bring peace to the heart.",
            sourceBn = "বাহারে শরীয়ত (নামাযের গুরুত্ব ও ফযীলত)",
            sourceUr = "بہارِ شریعت (نماز کی اہمیت و فضیلت)",
            topicTag = "namaz"
        ),

        // --- 12 Hijri Months Seasonal Hadiths (2 per month = 24) ---
        VerifiedPrayerHadith(
            id = "h1_muharram_fasting",
            arabicLine = "أَفْضَلُ الصِّيَامِ بَعْدَ رَمَضَانَ شَهْرُ اللّٰهِ الْمُحَرَّمُ",
            textBn = "রাসূলুল্লাহ $SAW ইরশাদ করেছেন: রমযানের পর সর্বশ্রেষ্ঠ রোযা হলো আল্লাহর মাস মহররমের রোযা।",
            textUr = "رسول اللہ $SAW نے فرمایا: رمضان کے بعد سب سے افضل روزے اللہ کے مہینے محرم کے ہیں۔",
            textEn = "The Messenger of Allah $SAW said: The best fasting after Ramadan is in Allah's month of Muharram.",
            sourceBn = "সহীহ মুসলিম — কিতাবুস সিয়াম",
            sourceUr = "صحیح مسلم — کتاب الصیام",
            hijriMonth = 1,
            topicTag = "muharram"
        ),
        VerifiedPrayerHadith(
            id = "h1_ashura_forgiveness",
            arabicLine = "صِيَامُ يَوْمِ عَاشُورَاءَ أَحْتَسِبُ عَلَى اللّٰهِ أَنْ يُكَفِّرَ السَّنَةَ الَّتِي قَبْلَهُ",
            textBn = "নবী করীম $SAW আশাবাদ ব্যক্ত করেছেন যে, আশুরার রোযা বিগত এক বছরের গুনাহসমূহের কাফফারা হয়ে যায়।",
            textUr = "نبی کریم $SAW نے فرمایا: مجھے اللہ سے امید ہے کہ عاشورہ کا روزہ پچھلے ایک سال کے گناہ مٹا دیتا ہے۔",
            textEn = "The Prophet $SAW expressed hope in Allah that fasting on Ashura expiates the sins of the previous year.",
            sourceBn = "সহীহ মুসলিম (আশুরা অধ্যায়)",
            sourceUr = "صحیح مسلم (باب صیام عاشوراء)",
            hijriMonth = 1,
            topicTag = "muharram"
        ),
        VerifiedPrayerHadith(
            id = "h2_safar_no_bad_omen",
            arabicLine = "لَا عَدْوَى وَلَا طِيَرَةَ وَلَا هَامَةَ وَلَا صَفَرَ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: কোনো কুলক্ষণ বা অশুভ ধারণা নেই এবং সফর মাসে কোনো অশুভত্ব নেই; সকল কল্যাণ একমাত্র আল্লাহর হাতে।",
            textUr = "نبی کریم $SAW نے فرمایا: کوئی نحوست یا بدشگونی نہیں اور صفر کے مہینے میں کوئی نحوست نہیں۔",
            textEn = "The Prophet $SAW negated superstitions and bad omens regarding the month of Safar; all good comes from Allah.",
            sourceBn = "সহীহ বুখারী ও মুসলিম",
            sourceUr = "صحیح بخاری و مسلم",
            hijriMonth = 2,
            topicTag = "safar"
        ),
        VerifiedPrayerHadith(
            id = "h2_tawakkul_reliance",
            arabicLine = "لَوْ أَنَّكُمْ تَوَكَّلُونَ عَلَى اللّٰهِ حَقَّ تَوَكُّلِهِ لَرَزَقَكُمْ كَمَا يَرْزُقُ الطَّيْرَ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: তোমরা যদি যথাযথভাবে আল্লাহর ওপর তাওয়াক্কুল (ভরসা) করতে, তবে তিনি পাখিদের মতো তোমাদেরও রিযিক দান করতেন।",
            textUr = "رسول اللہ $SAW نے فرمایا: اگر تم اللہ پر ویسا توکل کرو جیسا حق ہے تو وہ تمہیں پرندوں کی طرح رزق عطا فرمائے۔",
            textEn = "If you truly relied upon Allah, He would provide for you just as He provides for the birds.",
            sourceBn = "জামে তিরমিযী (হাদিস ২৩৪৪)",
            sourceUr = "جامع ترمذی (حدیث ۲۳۴۴)",
            hijriMonth = 2,
            topicTag = "safar"
        ),
        VerifiedPrayerHadith(
            id = "h3_rabiul_awwal_love",
            arabicLine = "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى أَكُونَ أَحَبَّ إِلَيْهِ مِنْ وَالِدِهِ وَوَلَدِهِ وَالنَّاسِ أَجْمَعِينَ",
            textBn = "রাসূলুল্লাহ $SAW ইরশাদ করেছেন: তোমাদের কেউ পূর্ণ মুমিন হতে পারবে না, যতক্ষণ না আমি তার কাছে তার পিতা-মাতা, সন্তান এবং সমস্ত মানুষের চেয়ে বেশি প্রিয় হই।",
            textUr = "رسول اللہ $SAW نے فرمایا: تم میں سے کوئی اس وقت تک کامل مومن نہیں ہو سکتا جب تک میں اسے اس کے والد، اولاد اور سب لوگوں سے زیادہ محبوب نہ ہو جاؤں۔",
            textEn = "None of you truly has complete faith until I am dearer to him than his father, his child, and all of mankind.",
            sourceBn = "সহীহ বুখারী (হাদিস ১৫)",
            sourceUr = "صحیح بخاری (حدیث ۱۵)",
            hijriMonth = 3,
            topicTag = "rabiul_awwal"
        ),
        VerifiedPrayerHadith(
            id = "h3_durood_ten_blessings",
            arabicLine = "مَنْ صَلَّى عَلَيَّ وَاحِدَةً صَلَّى اللّٰهُ عَلَيْهِ عَشْرًا",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: যে ব্যক্তি আমার ওপর একবার দরূদ শরীফ পাঠ করে, মহান আল্লাহ তার ওপর দশবার রহমত বর্ষণ করেন।",
            textUr = "نبی کریم $SAW نے فرمایا: جو شخص مجھ پر ایک مرتبہ درود بھیجتا ہے، اللہ تعالیٰ اس پر دس رحمتیں نازل فرماتا ہے۔",
            textEn = "Whoever sends blessings upon me once, Allah sends ten mercies upon him.",
            sourceBn = "সহীহ মুসলিম (হাদিস ৪০৮)",
            sourceUr = "صحیح مسلم (حدیث ۴۰۸)",
            hijriMonth = 3,
            topicTag = "durood"
        ),
        VerifiedPrayerHadith(
            id = "h4_company_of_righteous",
            arabicLine = "الْمَرْءُ مَعَ مَنْ أَحَبَّ",
            textBn = "হযরত নবী করীম $SAW ইরশাদ করেছেন: মানুষ কিয়ামতের দিন তার সাথেই থাকবে, যাকে সে ভালোবাসে (নেককার ও আল্লাহর ওলীগণের সোহবত আঁকড়ে ধরুন)।",
            textUr = "حضور نبیِ کریم $SAW نے فرمایا: انسان قیامت کے دن اسی کے ساتھ ہو گا جس سے وہ محبت کرتا ہے۔",
            textEn = "A person will be with those whom he loves in the Hereafter.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬১৬৮)",
            sourceUr = "صحیح بخاری (حدیث ۶۱۶۸)",
            hijriMonth = 4,
            topicTag = "saints"
        ),
        VerifiedPrayerHadith(
            id = "h4_mercy_on_creation",
            arabicLine = "ارْحَمُوا مَنْ فِي الْأَرْضِ يَرْحَمْكُمْ مَنْ فِي السَّمَاءِ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: তোমরা পৃথিবীবাসীর প্রতি দয়া করো, আসমানের মালিক তোমাদের প্রতি দয়া করবেন।",
            textUr = "نبی کریم $SAW نے فرمایا: زمین والوں پر رحم کرو، آسمان والا تم پر رحم فرمائے گا۔",
            textEn = "Show mercy to those on earth, and He who is above the heavens will show mercy to you.",
            sourceBn = "সুনান আবু দাউদ ও তিরমিযী",
            sourceUr = "سنن ابو داؤد و ترمذی",
            hijriMonth = 4,
            topicTag = "mercy"
        ),
        VerifiedPrayerHadith(
            id = "h5_value_five_blessings",
            arabicLine = "اغْتَنِمْ خَمْسًا قَبْلَ خَمْسٍ شَبَابَكَ قَبْلَ هَرَمِكَ",
            textBn = "নবী করীম $SAW উপদেশ দিয়েছেন: পাঁচটি জিনিসকে পাঁচটির পূর্বে গনীমত মনে করো—বার্ধক্যের আগে যৌবন, অসুস্থতার আগে সুস্থতা, দারিদ্র্যের আগে সচ্ছলতা, ব্যস্ততার আগে অবসর এবং মৃত্যুর আগে জীবন।",
            textUr = "نبی کریم $SAW نے فرمایا: پانچ چیزوں کو پانچ چیزوں سے پہلے غنیمت جانو: بڑھاپے سے پہلے جوانی، بیماری سے پہلے صحت، فقر سے پہلے خوشحالی، مشغولیت سے پہلے فراغت اور موت سے پہلے زندگی۔",
            textEn = "Value five things before five: youth before old age, health before sickness, wealth before poverty, free time before busyness, and life before death.",
            sourceBn = "মুস্তাদরাক হাকিম ও মিশকাত",
            sourceUr = "مستدرک حاکم و مشکوٰۃ",
            hijriMonth = 5,
            topicTag = "time"
        ),
        VerifiedPrayerHadith(
            id = "h5_modesty_faith",
            arabicLine = "الْحَيَاءُ شُعْبَةٌ مِنَ الْإِيمَانِ",
            textBn = "রাসূলুল্লাহ $SAW ইরশাদ করেছেন: লজ্জাশীলতা (হায়া) ঈমানের অন্যতম প্রধান শাখা।",
            textUr = "رسول اللہ $SAW نے فرمایا: حیا ایمان کی ایک اہم شاخ ہے۔",
            textEn = "Modesty (Haya) is a vital branch of faith.",
            sourceBn = "সহীহ বুখারী ও মুসলিম",
            sourceUr = "صحیح بخاری و مسلم",
            hijriMonth = 5,
            topicTag = "akhlaq"
        ),
        VerifiedPrayerHadith(
            id = "h6_steadfast_worship",
            arabicLine = "أَحَبُّ الْأَعْمَالِ إِلَى اللّٰهِ أَدْوَمُهَا وَإِنْ قَلَّ",
            textBn = "নবী করীম $SAW বলেছেন: মহান আল্লাহর নিকট সবচেয়ে প্রিয় আমল হলো যা নিয়মিত ও ধারাবাহিকভাবে করা হয়, যদিও তা পরিমাণে অল্প হয়।",
            textUr = "نبی کریم $SAW نے فرمایا: اللہ کے نزدیک سب سے پسندیدہ عمل وہ ہے جو ہمیشگی سے کیا جائے خواہ کم ہی ہو۔",
            textEn = "The most beloved deeds to Allah are those done consistently, even if small.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬৪৬৪)",
            sourceUr = "صحیح بخاری (حدیث ۶۴۶۴)",
            hijriMonth = 6,
            topicTag = "consistency"
        ),
        VerifiedPrayerHadith(
            id = "h6_prepare_for_hereafter",
            arabicLine = "الْكَيِّسُ مَنْ دَانَ نَفْسَهُ وَعَمِلَ لِمَا بَعْدَ الْمَوْتِ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: প্রকৃত বুদ্ধিমান সে-ই যে নিজের নফসের হিসাব নেয় এবং মৃত্যুর পরবর্তী জীবনের জন্য আমল করে।",
            textUr = "رسول اللہ $SAW نے فرمایا: عقلمند وہ ہے جو اپنے نفس کا محاسبہ کرے اور موت کے بعد کے لیے عمل کرے۔",
            textEn = "The truly wise person is one who holds himself accountable and works for what comes after death.",
            sourceBn = "জামে তিরমিযী (হাদিস ২৪৫৯)",
            sourceUr = "جامع ترمذی (حدیث ۲۴۵۹)",
            hijriMonth = 6,
            topicTag = "akhirah"
        ),
        VerifiedPrayerHadith(
            id = "h7_rajab_dua_barakah",
            arabicLine = "اللّٰهُمَّ بَارِكْ لَنَا فِي رَجَبٍ وَشَعْبَانَ وَبَلِّغْنَا رَمَضَانَ",
            textBn = "রজব মাস আগমন করলে নবী করীম $SAW দোয়া করতেন: হে আল্লাহ! আমাদের রজব ও শাবান মাসে বরকত দান করুন এবং আমাদেরকে রমযান পর্যন্ত পৌঁছে দিন।",
            textUr = "رجب کا مہینہ آتا تو نبی کریم $SAW دعا فرماتے: اے اللہ! ہمارے لیے رجب اور شعبان میں برکت عطا فرما اور ہمیں رمضان تک پہنچا دے۔",
            textEn = "When Rajab began, the Prophet $SAW supplicated: O Allah, bless us in Rajab and Shaban, and let us reach Ramadan.",
            sourceBn = "মুসনাদে আহমদ ও শুআবুল ঈমান",
            sourceUr = "مسند احمد و شعب الایمان",
            hijriMonth = 7,
            topicTag = "rajab"
        ),
        VerifiedPrayerHadith(
            id = "h7_gift_of_five_prayers",
            arabicLine = "الصَّلَوَاتُ الْخَمْسُ كَفَّارَةٌ لِمَا بَيْنَهُنَّ مَا اجْتُنِبَتِ الْكَبَائِرُ",
            textBn = "মেরাজের মহান উপহার পাঁচ ওয়াক্ত নামায: এক ওয়াক্ত থেকে পরবর্তী ওয়াক্ত পর্যন্ত ছোট গুনাহসমূহের কাফফারা হয়, যখন কবীরা গুনাহ থেকে বেঁচে থাকা হয়।",
            textUr = "معراج کا عظیم تحفہ پانچ نمازیں: جب تک کبیرہ گناہوں سے بچا جائے، پانچوں نمازیں درمیانی صغیرہ گناہوں کا کفارہ ہیں۔",
            textEn = "The five daily prayers expiate minor sins committed between them as long as major sins are avoided.",
            sourceBn = "সহীহ মুসলিম (হাদিস ২৩৩)",
            sourceUr = "صحیح مسلم (حدیث ۲۳۳)",
            hijriMonth = 7,
            topicTag = "rajab"
        ),
        VerifiedPrayerHadith(
            id = "h8_shaban_forgotten_month",
            arabicLine = "ذٰلِكَ شَهْرٌ يَغْفُلُ النَّاسُ عَنْهُ بَيْنَ رَجَبٍ وَرَمَضَانَ",
            textBn = "নবী করীম $SAW শাবান মাসে অধিক রোযা রাখতেন এবং বলতেন: রজব ও রমযানের মধ্যবর্তী এই মাসে মানুষের আমলসমূহ আল্লাহর দরবারে পেশ করা হয়।",
            textUr = "نبی کریم $SAW شعبان میں کثرت سے روزے رکھتے اور فرماتے: یہ رجب اور رمضان کے درمیان کا مہینہ ہے جس میں اعمال اللہ کے حضور پیش کیے جاتے ہیں۔",
            textEn = "Shaban is a month between Rajab and Ramadan when deeds are raised to Allah, and the Prophet $SAW loved fasting in it.",
            sourceBn = "সুনান নাসাঈ (হাদিস ২৩৫৭)",
            sourceUr = "سنن نسائی (حدیث ۲۳۵۷)",
            hijriMonth = 8,
            topicTag = "shaban"
        ),
        VerifiedPrayerHadith(
            id = "h8_shab_e_barat_mercy",
            arabicLine = "يَطَّلِعُ اللّٰهُ إِلَى خَلْقِهِ فِي لَيْلَةِ النِّصْفِ مِنْ شَعْبَانَ فَيَغْفِرُ لِجَمِيعِ خَلْقِهِ",
            textBn = "নবী করীম $SAW বলেছেন: অর্ধ-শাবানের রজনীতে আল্লাহ তাআলা তাঁর সৃষ্টির প্রতি রহমতের দৃষ্টি দেন এবং মুশরিক ও বিদ্বেষী ছাড়া সবাইকে ক্ষমা করে দেন।",
            textUr = "نبی کریم $SAW نے فرمایا: شعبان کی پندرہویں شب اللہ تعالیٰ اپنی مخلوق پر رحمت کی نظر فرماتا ہے اور مشرک و کینہ پرور کے سوا سب کو بخش دیتا ہے۔",
            textEn = "On the mid-night of Shaban, Allah extends forgiveness to His creation except one who associates partners or holds malice.",
            sourceBn = "সুনান ইবনে মাজাহ ও শুআবুল ঈমান",
            sourceUr = "سنن ابن ماجہ و شعب الایمان",
            hijriMonth = 8,
            topicTag = "shaban"
        ),
        VerifiedPrayerHadith(
            id = "h9_ramadan_fasting_iman",
            arabicLine = "مَنْ صَامَ رَمَضَانَ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ",
            textBn = "রাসূলুল্লাহ $SAW ইরশাদ করেছেন: যে ব্যক্তি ঈমানের সাথে এবং সাওয়াবের আশায় রমযানের রোযা রাখে, তার পূর্ববর্তী সকল গুনাহ ক্ষমা করে দেওয়া হয়।",
            textUr = "رسول اللہ $SAW نے فرمایا: جس نے ایمان اور ثواب کی نیت سے رمضان کے روزے رکھے، اس کے پچھلے گناہ بخش دیے جاتے ہیں۔",
            textEn = "Whoever fasts Ramadan out of faith and seeking reward will have his past sins forgiven.",
            sourceBn = "সহীহ বুখারী (হাদিস ৩৮)",
            sourceUr = "صحیح بخاری (حدیث ۳۸)",
            hijriMonth = 9,
            topicTag = "ramadan"
        ),
        VerifiedPrayerHadith(
            id = "h9_laylatul_qadr",
            arabicLine = "مَنْ قَامَ لَيْلَةَ الْقَدْرِ إِيمَانًا وَاحْتِسَابًا غُفِرَ لَهُ مَا تَقَدَّمَ مِنْ ذَنْبِهِ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: যে ব্যক্তি ঈমান ও সাওয়াবের আশায় শবে কদরে ইবাদতে দণ্ডায়মান হয়, তার পূর্বের সমস্ত গুনাহ মাফ করে দেওয়া হয়।",
            textUr = "نبی کریم $SAW نے فرمایا: جس نے ایمان اور ثواب کی نیت سے شبِ قدر میں قیام کیا، اس کے پچھلے تمام گناہ معاف کر دیے جاتے ہیں۔",
            textEn = "Whoever stands in prayer during Laylatul Qadr out of faith and hope for reward will have past sins forgiven.",
            sourceBn = "সহীহ বুখারী ও মুসলিম",
            sourceUr = "صحیح بخاری و مسلم",
            hijriMonth = 9,
            topicTag = "ramadan"
        ),
        VerifiedPrayerHadith(
            id = "h10_shawwal_six_fasts",
            arabicLine = "مَنْ صَامَ رَمَضَانَ ثُمَّ أَتْبَعَهُ سِتًّا مِنْ شَوَّالٍ كَانَ كَصِيَامِ الدَّهْرِ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: যে ব্যক্তি রমযানের রোযা রাখার পর শাওয়াল মাসে ছয়টি নফল রোযা রাখে, সে যেন সারা বছরই রোযা রাখল।",
            textUr = "رسول اللہ $SAW نے فرمایا: جس نے رمضان کے روزے رکھے پھر شوال کے چھ روزے رکھے تو گویا اس نے ہمیشہ روزے رکھے۔",
            textEn = "Whoever fasts Ramadan and follows it with six days of Shawwal is rewarded as though he fasted the whole year.",
            sourceBn = "সহীহ মুসলিম (হাদিস ১১৬৪)",
            sourceUr = "صحیح مسلم (حدیث ۱۱۶۴)",
            hijriMonth = 10,
            topicTag = "shawwal"
        ),
        VerifiedPrayerHadith(
            id = "h10_gratitude_shukr",
            arabicLine = "مَنْ لَا يَشْكُرُ النَّاسَ لَا يَشْكُرُ اللّٰهَ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: যে ব্যক্তি মানুষের প্রতি কৃতজ্ঞতা প্রকাশ করে না, সে মহান আল্লাহরও শুকরিয়া আদায় করে না।",
            textUr = "نبی کریم $SAW نے فرمایا: جو لوگوں کا شکر ادا نہیں کرتا وہ اللہ کا شکر بھی ادا نہیں کرتا۔",
            textEn = "He who does not thank people does not thank Allah.",
            sourceBn = "সুনান আবু দাউদ ও তিরমিযী",
            sourceUr = "سنن ابو داؤد و ترمذی",
            hijriMonth = 10,
            topicTag = "shukr"
        ),
        VerifiedPrayerHadith(
            id = "h11_halal_sustenance",
            arabicLine = "طَلَبُ كَسْبِ الْحَلَالِ فَرِيضَةٌ بَعْدَ الْفَرِيضَةِ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: অন্যান্য ফরয ইবাদতের পর হালাল রিযিক অন্বেষণ করাও একটি গুরুত্বপূর্ণ ফরয।",
            textUr = "نبی کریم $SAW نے فرمایا: فرائض کے بعد حلال رزق کی تلاش بھی ایک فریضہ ہے۔",
            textEn = "Seeking lawful (halal) livelihood is an obligation after the primary religious duties.",
            sourceBn = "শুআবুল ঈমান — ইমাম বায়হাকী $RAH_M",
            sourceUr = "شعب الایمان — امام بیہقی",
            hijriMonth = 11,
            topicTag = "halal"
        ),
        VerifiedPrayerHadith(
            id = "h11_trustworthiness",
            arabicLine = "لَا إِيمَانَ لِمَنْ لَا أَمَانَةَ لَهُ",
            textBn = "রাসূলুল্লাহ $SAW সতর্ক করে বলেছেন: যার মধ্যে আমানতদারিতা নেই, তার পূর্ণাঙ্গ ঈমান নেই; আর যার প্রতিশ্রুতির ঠিক নেই, তার দ্বীনদারি নেই।",
            textUr = "رسول اللہ $SAW نے فرمایا: جس میں امانت داری نہیں اس کا ایمان مکمل نہیں، اور جس کا عہد نہیں اس کا دین نہیں۔",
            textEn = "There is no complete faith for the one who has no trustworthiness.",
            sourceBn = "মুসনাদে আহমদ ও মিশকাত",
            sourceUr = "مسند احمد و مشکوٰۃ",
            hijriMonth = 11,
            topicTag = "amanah"
        ),
        VerifiedPrayerHadith(
            id = "h12_zilhajj_ten_days",
            arabicLine = "مَا مِنْ أَيَّامٍ الْعَمَلُ الصَّالِحُ فِيهِنَّ أَحَبُّ إِلَى اللّٰهِ مِنْ هٰذِهِ الْأَيَّامِ الْعَشْرِ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: যিলহজ্জের প্রথম দশ দিনের নেক আমল মহান আল্লাহর নিকট অন্য যেকোনো দিনের আমলের চেয়ে অধিক প্রিয়।",
            textUr = "نبی کریم $SAW نے فرمایا: ذوالحجہ کے ان دس دنوں میں کیا گیا نیک عمل اللہ کو دیگر تمام دنوں سے زیادہ محبوب ہے۔",
            textEn = "There are no days in which righteous deeds are more beloved to Allah than these ten days of Dhul-Hijjah.",
            sourceBn = "সহীহ বুখারী (হাদিস ৯৬৯)",
            sourceUr = "صحیح بخاری (حدیث ۹۶۹)",
            hijriMonth = 12,
            topicTag = "zilhajj"
        ),
        VerifiedPrayerHadith(
            id = "h12_arafah_fasting",
            arabicLine = "صِيَامُ يَوْمِ عَرَفَةَ أَحْتَسِبُ عَلَى اللّٰهِ أَنْ يُكَفِّرَ السَّنَةَ الَّتِي قَبْلَهُ وَالسَّنَةَ الَّتِي بَعْدَهُ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: আরাফার দিনের রোযা বিগত এক বছর ও আগামী এক বছরের গুনাহ মোচন করে বলে আমি আল্লাহর নিকট আশাবাদী।",
            textUr = "رسول اللہ $SAW نے فرمایا: مجھے اللہ سے امید ہے کہ یومِ عرفہ کا روزہ پچھلے اور اگلے ایک ایک سال کے گناہوں کا کفارہ ہو گا۔",
            textEn = "Fasting on the Day of Arafah expiates the sins of the previous year and the coming year.",
            sourceBn = "সহীহ মুসলিম (হাদিস ১১৬২)",
            sourceUr = "صحیح مسلم (حدیث ۱۱۶۲)",
            hijriMonth = 12,
            topicTag = "zilhajj"
        ),

        // --- Rich Verified General Daily Pool (35 Hadiths across Worship, Ilm, Parents, Akhlaq, Quran, Dua) ---
        VerifiedPrayerHadith(
            id = "gen_best_learns_quran",
            arabicLine = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: তোমাদের মধ্যে সর্বশ্রেষ্ঠ ওই ব্যক্তি, যে নিজে কুরআন শরীফ শিক্ষা করে এবং অপরকে শিক্ষা দেয়।",
            textUr = "نبی کریم $SAW نے فرمایا: تم میں سب سے بہتر وہ ہے جو قرآن سیکھے اور سکھائے۔",
            textEn = "The best among you are those who learn the Quran and teach it.",
            sourceBn = "সহীহ বুখারী (হাদিস ৫০২৭)",
            sourceUr = "صحیح بخاری (حدیث ۵۰۲۷)",
            topicTag = "quran"
        ),
        VerifiedPrayerHadith(
            id = "gen_seeking_knowledge",
            arabicLine = "طَلَبُ الْعِلْمِ فَرِيضَةٌ عَلَى كُلِّ مُسْلِمٍ",
            textBn = "রাসূলুল্লাহ $SAW ইরশাদ করেছেন: প্রতিটি মুসলমানের ওপর দ্বীনি ইলম অর্জন করা ফরয।",
            textUr = "رسول اللہ $SAW نے فرمایا: علمِ دین حاصل کرنا ہر مسلمان پر فرض ہے۔",
            textEn = "Seeking beneficial religious knowledge is an obligation upon every Muslim.",
            sourceBn = "সুনান ইবনে মাজাহ (হাদিস ২২৪)",
            sourceUr = "سنن ابن ماجہ (حدیث ۲۲۴)",
            topicTag = "ilm"
        ),
        VerifiedPrayerHadith(
            id = "gen_paradise_under_mother",
            arabicLine = "الْجَنَّةُ تَحْتَ أَقْدَامِ الْأُمَّهَاتِ",
            textBn = "নবী করীম $SAW মায়ের খিদমত সম্পর্কে বলেছেন: মায়ের পায়ের নিচেই জান্নাত—অর্থাৎ মায়ের সন্তুষ্টি ও খিদমতে জান্নাত লাভ হয়।",
            textUr = "نبی کریم $SAW نے فرمایا: جنت ماں کے قدموں تلے ہے، لہٰذا والدین کی خدمت کو لازم پکڑیں۔",
            textEn = "Serve your mother dutifully, for Paradise lies beneath the feet of mothers.",
            sourceBn = "সুনান নাসাঈ ও মুসনাদে শিহাব",
            sourceUr = "سنن نسائی و مسند شہاب",
            topicTag = "parents"
        ),
        VerifiedPrayerHadith(
            id = "gen_father_gate_jannah",
            arabicLine = "الْوَالِدُ أَوْسَطُ أَبْوَابِ الْجَنَّةِ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: পিতা হলো জান্নাতের মধ্যম (সর্বশ্রেষ্ঠ) দরজা; অতএব পিতার আনুগত্য ও সেবায় যত্নবান হও।",
            textUr = "رسول اللہ $SAW نے فرمایا: والد جنت کے دروازوں میں سے بیچ کا بہترین دروازہ ہے۔",
            textEn = "Your father is the middle gate of Paradise; honor and care for him.",
            sourceBn = "জামে তিরমিযী (হাদিস ১৯০০)",
            sourceUr = "جامع ترمذی (حدیث ۱۹۰۰)",
            topicTag = "parents"
        ),
        VerifiedPrayerHadith(
            id = "gen_cleanliness_half_iman",
            arabicLine = "الطُّهُورُ شَطْرُ الْإِيمَانِ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: পবিত্রতা ও পরিচ্ছন্নতা ঈমানের অর্ধেক।",
            textUr = "نبی کریم $SAW نے فرمایا: پاکیزگی نصف ایمان ہے۔",
            textEn = "Purification is half of faith.",
            sourceBn = "সহীহ মুসলিম (হাদিস ২২৩)",
            sourceUr = "صحیح مسلم (حدیث ۲۲۳)",
            topicTag = "taharah"
        ),
        VerifiedPrayerHadith(
            id = "gen_true_muslim_tongue_hand",
            arabicLine = "الْمُسْلِمُ مَنْ سَلِمَ الْمُسْلِمُونَ مِنْ لِسَانِهِ وَيَدِهِ",
            textBn = "নবী করীম $SAW বলেছেন: প্রকৃত মুসলমান সে-ই, যার জিহ্বা ও হাত থেকে অন্য মুসলমানগণ নিরাপদ থাকে।",
            textUr = "نبی کریم $SAW نے فرمایا: کامل مسلمان وہ ہے جس کی زبان اور ہاتھ سے دوسرے مسلمان محفوظ رہیں۔",
            textEn = "A true Muslim is one from whose tongue and hands other Muslims are safe.",
            sourceBn = "সহীহ বুখারী (হাদিস ১০)",
            sourceUr = "صحیح بخاری (حدیث ۱۰)",
            topicTag = "akhlaq"
        ),
        VerifiedPrayerHadith(
            id = "gen_best_character",
            arabicLine = "إِنَّ خِيَارَكُمْ أَحَاسِنُكُمْ أَخْلَاقًا",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: নিশ্চয়ই তোমাদের মধ্যে সর্বোত্তম মানুষ হলো তারা, যাদের চরিত্র সবচেয়ে সুন্দর।",
            textUr = "نبی کریم $SAW نے فرمایا: بے شک تم میں سب سے بہتر وہ ہیں جن کے اخلاق سب سے اچھے ہیں۔",
            textEn = "The best among you are those who possess the finest character.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬০৩৫)",
            sourceUr = "صحیح بخاری (حدیث ۶۰۳۵)",
            topicTag = "akhlaq"
        ),
        VerifiedPrayerHadith(
            id = "gen_control_anger",
            arabicLine = "لَيْسَ الشَّدِيدُ بِالصُّرَعَةِ إِنَّمَا الشَّدِيدُ الَّذِي يَمْلِكُ نَفْسَهُ عِنْدَ الْغَضَبِ",
            textBn = "নবী করীম $SAW বলেছেন: কুস্তিতে পরাজিতকারী প্রকৃত বীর নয়, বরং প্রকৃত বীর হলো সে, যে রাগের সময় নিজেকে নিয়ন্ত্রণ করতে পারে।",
            textUr = "نبی کریم $SAW نے فرمایا: طاقتور وہ نہیں جو پچھاڑ دے، بلکہ طاقتور وہ ہے جو غصے کے وقت اپنے آپ پر قابو رکھے۔",
            textEn = "The strong person is not the one who throws others down, but the one who controls himself when angry.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬১১৪)",
            sourceUr = "صحیح بخاری (حدیث ۶۱۱۴)",
            topicTag = "akhlaq"
        ),
        VerifiedPrayerHadith(
            id = "gen_smile_charity",
            arabicLine = "تَبَسُّمُكَ فِي وَجْهِ أَخِيكَ لَكَ صَدَقَةٌ",
            textBn = "রাসূলুল্লাহ $SAW ইরশাদ করেছেন: তোমার ভাইয়ের মুখের দিকে তাকিয়ে হাসিমুখে কথা বলাও তোমার জন্য একটি সদকা।",
            textUr = "رسول اللہ $SAW نے فرمایا: اپنے بھائی کے سامنے مسکرا دینا بھی تمہارے لیے صدقہ ہے۔",
            textEn = "Smiling in the face of your brother is an act of charity.",
            sourceBn = "জামে তিরমিযী (হাদিস ১৯৫৬)",
            sourceUr = "جامع ترمذی (حدیث ۱۹۵۶)",
            topicTag = "charity"
        ),
        VerifiedPrayerHadith(
            id = "gen_charity_never_decreases",
            arabicLine = "مَا نَقَصَتْ صَدَقَةٌ مِنْ مَالٍ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: সদকা করলে কখনোই সম্পদ কমে না, বরং আল্লাহ তাতে বরকত ও সম্মান বৃদ্ধি করেন।",
            textUr = "نبی کریم $SAW نے فرمایا: صدقہ کرنے سے مال میں کبھی کمی نہیں آتی۔",
            textEn = "Charity never decreases wealth; rather Allah increases honor and blessing through it.",
            sourceBn = "সহীহ মুসলিম (হাদিস ২৫৮৮)",
            sourceUr = "صحیح مسلم (حدیث ۲۵۸۸)",
            topicTag = "charity"
        ),
        VerifiedPrayerHadith(
            id = "gen_two_light_kalimat",
            arabicLine = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ ثَقِيلَتَانِ فِي الْمِيزَانِ حَبِيبَتَانِ إِلَى الرَّحْمٰنِ سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ سُبْحَانَ اللّٰهِ الْعَظِيمِ",
            textBn = "নবী করীম $SAW বলেছেন: দুটি বাক্য উচ্চারণে সহজ, আমলের পাল্লায় ভারী এবং রহমানের নিকট অতি প্রিয়: সুবহানাল্লাহি ওয়া বিহামদিহি, সুবহানাল্লাহিল আযীম।",
            textUr = "نبی کریم $SAW نے فرمایا: دو کلمے زبان پر ہلکے، میزان پر بھاری اور رحمٰن کو بہت پیارے ہیں: سُبْحَانَ اللّٰهِ وَبِحَمْدِهِ، سُبْحَانَ اللّٰهِ الْعَظِيمِ۔",
            textEn = "Two phrases are light on the tongue, heavy on the Scale, and beloved to the Most Merciful: SubhanAllahi wa bihamdihi, SubhanAllahil Azim.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬৪০৬)",
            sourceUr = "صحیح بخاری (حدیث ۶۴۰۶)",
            topicTag = "zikr"
        ),
        VerifiedPrayerHadith(
            id = "gen_zikr_vs_no_zikr",
            arabicLine = "مَثَلُ الَّذِي يَذْكُرُ رَبَّهُ وَالَّذِي لَا يَذْكُرُ رَبَّهُ مَثَلُ الْحَيِّ وَالْمَيِّتِ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: যে ব্যক্তি তার প্রতিপালকের যিকির করে আর যে করে না, তাদের উদাহরণ হলো জীবিত ও মৃত ব্যক্তির ন্যায়।",
            textUr = "رسول اللہ $SAW نے فرمایا: اپنے رب کا ذکر کرنے والے اور نہ کرنے والے کی مثال زندہ اور مردہ جیسی ہے۔",
            textEn = "The example of one who remembers his Lord and one who does not is like the living and the dead.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬৪০৭)",
            sourceUr = "صحیح بخاری (حدیث ۶۴۰۷)",
            topicTag = "zikr"
        ),
        VerifiedPrayerHadith(
            id = "gen_istighfar_relief",
            arabicLine = "مَنْ لَزِمَ الِاسْتِغْفَارَ جَعَلَ اللّٰهُ لَهُ مِنْ كُلِّ ضِيقٍ مَخْرَجًا",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: যে ব্যক্তি নিয়মিত ইস্তিগফার (ক্ষমা প্রার্থনা) আঁকড়ে ধরে, আল্লাহ তার প্রতিটি সংকট থেকে মুক্তির পথ বের করে দেন।",
            textUr = "نبی کریم $SAW نے فرمایا: جو استغفار کو لازم پکڑ لے، اللہ اس کے لیے ہر تنگی سے نکلنے کا راستہ بنا دیتا ہے۔",
            textEn = "Whoever remains constant in seeking forgiveness (Istighfar), Allah makes a way out for him from every distress.",
            sourceBn = "সুনান আবু দাউদ (হাদিস ১৫১৮)",
            sourceUr = "سنن ابو داؤد (حدیث ۱۵۱۸)",
            topicTag = "istighfar"
        ),
        VerifiedPrayerHadith(
            id = "gen_dua_essence_of_worship",
            arabicLine = "الدُّعَاءُ هُوَ الْعِبَادَةُ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: দোয়াই হলো প্রকৃত ইবাদত। তাই ছোট-বড় সকল প্রয়োজনে একমাত্র আল্লাহর দরবারে হাত তুলুন।",
            textUr = "نبی کریم $SAW نے فرمایا: دعا ہی اصل عبادت ہے۔ ہر حاجت میں اللہ سے مانگیں۔",
            textEn = "Supplication (Dua) is the very essence of worship.",
            sourceBn = "জামে তিরমিযী (হাদিস ৩৩৭২)",
            sourceUr = "جامع ترمذی (حدیث ۳۳۷۲)",
            topicTag = "dua"
        ),
        VerifiedPrayerHadith(
            id = "gen_love_for_brother",
            arabicLine = "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            textBn = "নবী করীম $SAW বলেছেন: তোমাদের কেউ পূর্ণ মুমিন হতে পারবে না, যতক্ষণ না সে নিজের জন্য যা পছন্দ করে, তার মুসলিম ভাইয়ের জন্যও তা পছন্দ করে।",
            textUr = "نبی کریم $SAW نے فرمایا: تم میں سے کوئی اس وقت تک مومن نہیں ہو سکتا جب تک اپنے بھائی کے لیے بھی وہی پسند نہ کرے جو اپنے لیے پسند کرتا ہے۔",
            textEn = "None of you truly believes until he loves for his brother what he loves for himself.",
            sourceBn = "সহীহ বুখারী (হাদিস ১৩)",
            sourceUr = "صحیح بخاری (حدیث ۱۳)",
            topicTag = "brotherhood"
        ),
        VerifiedPrayerHadith(
            id = "gen_truthfulness_jannah",
            arabicLine = "إِنَّ الصِّدْقَ يَهْدِي إِلَى الْبِرِّ وَإِنَّ الْبِرَّ يَهْدِي إِلَى الْجَنَّةِ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: সত্যবাদিতা নেক আমলের পথ দেখায়, আর নেক আমল মানুষকে জান্নাতে পৌঁছে দেয়।",
            textUr = "رسول اللہ $SAW نے فرمایا: سچائی نیکی کی طرف لے جاتی ہے اور نیکی جنت کی طرف رہنمائی کرتی ہے۔",
            textEn = "Truthfulness leads to righteousness, and righteousness leads to Paradise.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬০৯৪)",
            sourceUr = "صحیح بخاری (حدیث ۶۰۹۴)",
            topicTag = "truth"
        ),
        VerifiedPrayerHadith(
            id = "gen_patience_and_gratitude",
            arabicLine = "عَجَبًا لِأَمْرِ الْمُؤْمِنِ إِنَّ أَمْرَهُ كُلَّهُ خَيْرٌ",
            textBn = "নবী করীম $SAW বলেছেন: মুমিনের বিষয়টি বিস্ময়কর—তার প্রতিটি অবস্থাই কল্যাণকর; সুখে শুকরিয়া আদায় করে এবং কষ্টে সবর করে, উভয় অবস্থাতেই সে সাওয়াব পায়।",
            textUr = "نبی کریم $SAW نے فرمایا: مومن کا معاملہ تعجب خیز ہے، اس کے ہر حال میں خیر ہے: خوشی میں شکر کرتا ہے اور تکلیف میں صبر۔",
            textEn = "How wonderful is the affair of the believer! In prosperity he is grateful and in adversity he is patient—both are good for him.",
            sourceBn = "সহীহ মুসলিম (হাদিস ২৯৯৯)",
            sourceUr = "صحیح مسلم (حدیث ۲۹۹۹)",
            topicTag = "patience"
        ),
        VerifiedPrayerHadith(
            id = "gen_speak_good_or_silent",
            arabicLine = "مَنْ كَانَ يُؤْمِنُ بِاللّٰهِ وَالْيَوْمِ الْآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            textBn = "নবী করীম $SAW বলেছেন: যে ব্যক্তি আল্লাহ ও আখিরাত দিবসের ওপর ঈমান রাখে, সে যেন উত্তম কথা বলে অথবা চুপ থাকে।",
            textUr = "نبی کریم $SAW نے فرمایا: جو اللہ اور آخرت کے دن پر ایمان رکھتا ہے اسے چاہیے کہ اچھی بات کہے یا خاموش رہے۔",
            textEn = "Whoever believes in Allah and the Last Day should speak what is good or remain silent.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬০১৮)",
            sourceUr = "صحیح بخاری (حدیث ۶۰۱۸)",
            topicTag = "speech"
        ),
        VerifiedPrayerHadith(
            id = "gen_help_brother",
            arabicLine = "وَاللّٰهُ فِي عَوْنِ الْعَبْدِ مَا كَانَ الْعَبْدُ فِي عَوْنِ أَخِيهِ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: বান্দা যতক্ষণ তার ভাইয়ের সাহায্যে নিয়োজিত থাকে, মহান আল্লাহও ততক্ষণ সেই বান্দার সাহায্যে থাকেন।",
            textUr = "رسول اللہ $SAW نے فرمایا: اللہ اس وقت تک بندے کی مدد میں رہتا ہے جب تک بندہ اپنے بھائی کی مدد میں رہتا ہے۔",
            textEn = "Allah remains in the aid of His servant so long as the servant remains in the aid of his brother.",
            sourceBn = "সহীহ মুসলিম (হাদিস ২৬৯৯)",
            sourceUr = "صحیح مسلم (حدیث ۲۶۹۹)",
            topicTag = "service"
        ),
        VerifiedPrayerHadith(
            id = "gen_kindness_softness",
            arabicLine = "إِنَّ اللّٰهَ رَفِيقٌ يُحِبُّ الرِّفْقَ فِي الْأَمْرِ كُلِّهِ",
            textBn = "নবী করীম $SAW বলেছেন: নিশ্চয়ই আল্লাহ তাআলা কোমলতা ও নম্রতা ভালোবাসেন; সকল কাজে নম্র ব্যবহার সৌন্দর্য বাড়িয়ে দেয়।",
            textUr = "نبی کریم $SAW نے فرمایا: بے شک اللہ نرمی فرمانے والا ہے اور ہر معاملے میں نرمی کو پسند فرماتا ہے۔",
            textEn = "Indeed Allah is gentle and loves gentleness in all affairs.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬৯২৭)",
            sourceUr = "صحیح بخاری (حدیث ۶۹۲۷)",
            topicTag = "akhlaq"
        ),
        VerifiedPrayerHadith(
            id = "gen_modesty_brings_good",
            arabicLine = "الْحَيَاءُ لَا يَأْتِي إِلَّا بِخَيْرٍ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: লজ্জাশীলতা কেবল কল্যাণই বয়ে আনে।",
            textUr = "نبی کریم $SAW نے فرمایا: حیا صرف خیر ہی لاتی ہے۔",
            textEn = "Modesty brings nothing except goodness.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬১১৭)",
            sourceUr = "صحیح بخاری (حدیث ۶۱۱۷)",
            topicTag = "akhlaq"
        ),
        VerifiedPrayerHadith(
            id = "gen_mosque_hearts",
            arabicLine = "مَنْ غَدَا إِلَى الْمَسْجِدِ وَرَاحَ أَعَدَّ اللّٰهُ لَهُ نُزُلَهُ مِنَ الْجَنَّةِ كُلَّمَا غَدَا أَوْ رَاحَ",
            textBn = "নবী করীম $SAW বলেছেন: যে ব্যক্তি সকালে বা সন্ধ্যায় নামাযের জন্য মসজিদে যায়, প্রতিবার যাওয়া-আসায় আল্লাহ তার জন্য জান্নাতে মেহমানদারির ব্যবস্থা করেন।",
            textUr = "نبی کریم $SAW نے فرمایا: جو صبح یا شام مسجد جاتا ہے، اللہ ہر بار جانے آنے پر اس کے لیے جنت میں ضیافت تیار فرماتا ہے۔",
            textEn = "Whoever goes to the mosque morning and evening, Allah prepares for him a hospitable dwelling in Paradise each time.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬৬২)",
            sourceUr = "صحیح بخاری (حدیث ۶۶۲)",
            topicTag = "namaz"
        ),
        VerifiedPrayerHadith(
            id = "gen_isha_fajr_jamaat",
            arabicLine = "مَنْ صَلَّى الْعِشَاءَ فِي جَمَاعَةٍ فَكَأَنَّمَا قَامَ نِصْفَ اللَّيْلِ",
            textBn = "নবী করীম $SAW বলেছেন: যে ব্যক্তি জামাতে এশার নামায পড়ল সে যেন অর্ধেক রাত ইবাদত করল, আর যে ফজরও জামাতে পড়ল সে যেন সারা রাত ইবাদত করল।",
            textUr = "نبی کریم $SAW نے فرمایا: جس نے عشاء جماعت سے پڑھی گویا اس نے آدھی رات قیام کیا، اور جس نے فجر بھی جماعت سے پڑھی گویا اس نے پوری رات عبادت کی۔",
            textEn = "Whoever prays Isha in congregation is as if he prayed half the night, and whoever prays Fajr in congregation is as if he prayed the entire night.",
            sourceBn = "সহীহ মুসলিম (হাদিস ৬৫৬)",
            sourceUr = "صحیح مسلم (حدیث ۶۵۶)",
            topicTag = "namaz"
        ),
        VerifiedPrayerHadith(
            id = "gen_two_rakaat_fajr",
            arabicLine = "رَكْعَتَا الْفَجْرِ خَيْرٌ مِنَ الدُّنْيَا وَمَا فِيهَا",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: ফজরের দুই রাকআত সুন্নত নামায দুনিয়া এবং দুনিয়ার সমস্ত কিছুর চেয়েও উত্তম।",
            textUr = "نبی کریم $SAW نے فرمایا: فجر کی دو سنتیں دنیا اور جو کچھ دنیا میں ہے سب سے بہتر ہیں۔",
            textEn = "The two Sunnah rakats before Fajr are better than the world and all that is in it.",
            sourceBn = "সহীহ মুসলিম (হাদিস ৭২৫)",
            sourceUr = "صحیح مسلم (حدیث ۷۲۵)",
            topicTag = "namaz"
        ),
        VerifiedPrayerHadith(
            id = "gen_surah_kahf_friday",
            arabicLine = "مَنْ قَرَأَ سُورَةَ الْكَهْفِ فِي يَوْمِ الْجُمُعَةِ أَضَاءَ لَهُ مِنَ النُّورِ مَا بَيْنَ الْجُمُعَتَيْنِ",
            textBn = "নবী করীম $SAW বলেছেন: যে ব্যক্তি জুমার দিন সূরা কাহফ তিলাওয়াত করে, তার জন্য দুই জুমার মধ্যবর্তী সময়ে নূর আলোকিত হয়ে থাকে।",
            textUr = "نبی کریم $SAW نے فرمایا: جو جمعہ کے دن سورہ کہف پڑھتا ہے اس کے لیے دو جمعوں کے درمیان نور روشن رہتا ہے۔",
            textEn = "Whoever recites Surah Al-Kahf on Friday will be illuminated with light between the two Fridays.",
            sourceBn = "সুনান বায়হাকী ও মুস্তাদরাক হাকিম",
            sourceUr = "سنن بیہقی و مستدرک حاکم",
            topicTag = "juma"
        ),
        VerifiedPrayerHadith(
            id = "gen_durood_on_juma",
            arabicLine = "أَكْثِرُوا الصَّلَاةَ عَلَيَّ يَوْمَ الْجُمُعَةِ وَلَيْلَةَ الْجُمُعَةِ",
            textBn = "রাসূলুল্লাহ $SAW নির্দেশ দিয়েছেন: তোমরা জুমার দিন ও জুমার রাতে আমার ওপর অধিক পরিমাণে দরূদ শরীফ পাঠ করো।",
            textUr = "رسول اللہ $SAW نے فرمایا: جمعہ کے دن اور جمعہ کی رات مجھ پر کثرت سے درود بھیجو۔",
            textEn = "Send abundant blessings upon me on Friday and the night before Friday.",
            sourceBn = "সুনান বায়হাকী ও ৪০ ফরমান",
            sourceUr = "سنن بیہقی و ۴۰ فرامین",
            topicTag = "durood"
        ),
        VerifiedPrayerHadith(
            id = "gen_respect_elders",
            arabicLine = "لَيْسَ مِنَّا مَنْ لَمْ يَرْحَمْ صَغِيرَنَا وَيُوَقِّرْ كَبِيرَنَا",
            textBn = "নবী করীম $SAW বলেছেন: যে ব্যক্তি আমাদের ছোটদের স্নেহ করে না এবং বড়দের সম্মান করে না, সে আমাদের দলভুক্ত নয়।",
            textUr = "نبی کریم $SAW نے فرمایا: وہ ہم میں سے نہیں جو ہمارے چھوٹوں پر رحم نہ کرے اور بڑوں کی عزت نہ کرے۔",
            textEn = "He is not one of us who does not show mercy to our young ones and respect to our elders.",
            sourceBn = "জামে তিরমিযী (হাদিস ১৯১৯)",
            sourceUr = "جامع ترمذی (حدیث ۱۹۱۹)",
            topicTag = "akhlaq"
        ),
        VerifiedPrayerHadith(
            id = "gen_neighbor_rights",
            arabicLine = "مَا زَالَ جِبْرِيلُ يُوصِينِي بِالْجَارِ حَتَّى ظَنَنْتُ أَنَّهُ سَيُوَرِّثُهُ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: জিবরীল আলাইহিস সালাম আমাকে প্রতিবেশীর হকের ব্যাপারে এত বেশি তাগিদ দিতে থাকলেন যে আমি মনে করলাম হয়তো তাকে ওয়ারিশ বানিয়ে দেওয়া হবে।",
            textUr = "رسول اللہ $SAW نے فرمایا: جبریل علیہ السلام مجھے پڑوسی کے بارے میں مسلسل وصیت کرتے رہے یہاں تک کہ میں نے گمان کیا کہ شاید اسے وارث بنا دیا جائے۔",
            textEn = "Jibril kept advising me about the neighbor until I thought he would make him an heir.",
            sourceBn = "সহীহ বুখারী (হাদিস ৬০১৫)",
            sourceUr = "صحیح بخاری (حدیث ۶۰۱۵)",
            topicTag = "akhlaq"
        ),
        VerifiedPrayerHadith(
            id = "gen_avoid_backbiting",
            arabicLine = "لَا تَحَاسَدُوا وَلَا تَنَاجَشُوا وَلَا تَبَاغَضُوا وَكُونُوا عِبَادَ اللّٰهِ إِخْوَانًا",
            textBn = "নবী করীম $SAW বলেছেন: তোমরা পরস্পর হিংসা করো না, বিদ্বেষ পোষণ করো না এবং সম্পর্ক ছিন্ন করো না; আল্লাহর বান্দা হিসেবে ভাই-ভাই হয়ে যাও।",
            textUr = "نبی کریم $SAW نے فرمایا: آپس میں حسد نہ کرو، بغض نہ رکھو اور قطع تعلقی نہ کرو بلکہ اللہ کے بندے اور بھائی بھائی بن کر رہو۔",
            textEn = "Do not envy one another, do not hate one another, and be servants of Allah as brothers.",
            sourceBn = "সহীহ মুসলিম (হাদিস ২৫৬৪)",
            sourceUr = "صحیح مسلم (حدیث ۲۵۶۴)",
            topicTag = "brotherhood"
        ),
        VerifiedPrayerHadith(
            id = "gen_feed_and_salam",
            arabicLine = "أَفْشُوا السَّلَامَ وَأَطْعِمُوا الطَّعَامَ وَصِلُوا الْأَرْحَامَ وَصَلُّوا بِاللَّيْلِ وَالنَّاسُ نِيَامٌ",
            textBn = "নবী করীম $SAW বলেছেন: সালামের প্রসার ঘটাও, মানুষকে খাবার খাওয়াও, আত্মীয়তার সম্পর্ক বজায় রাখো এবং মানুষ যখন ঘুমিয়ে থাকে তখন রাতে নামায পড়ো—নিরাপদে জান্নাতে প্রবেশ করবে।",
            textUr = "نبی کریم $SAW نے فرمایا: سلام کو عام کرو، کھانا کھلاؤ، صلہ رحمی کرو اور رات کو نماز پڑھو جب لوگ سو رہے ہوں، سلامتی کے ساتھ جنت میں داخل ہو جاؤ گے۔",
            textEn = "Spread greetings of peace, feed others, maintain family ties, and pray at night while people sleep—you will enter Paradise in peace.",
            sourceBn = "জামে তিরমিযী ও ইবনে মাজাহ",
            sourceUr = "جامع ترمذی و ابن ماجہ",
            topicTag = "jannah"
        ),
        VerifiedPrayerHadith(
            id = "gen_keep_ties_of_kinship",
            arabicLine = "مَنْ أَحَبَّ أَنْ يُبْسَطَ لَهُ فِي رِزْقِهِ وَيُنْسَأَ لَهُ فِي أَثَرِهِ فَلْيَصِلْ رَحِمَهُ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: যে চায় তার রিযিক প্রশস্ত হোক এবং হায়াতে বরকত হোক, সে যেন আত্মীয়তার সম্পর্ক অটুট রাখে।",
            textUr = "رسول اللہ $SAW نے فرمایا: جو چاہتا ہے کہ اس کے رزق میں کشادگی اور عمر میں برکت ہو وہ صلہ رحمی کرے۔",
            textEn = "Whoever wishes that his sustenance be expanded and his life be blessed should uphold ties of kinship.",
            sourceBn = "সহীহ বুখারী (হাদিস ৫৯৮৬)",
            sourceUr = "صحیح بخاری (حدیث ۵۹۸۶)",
            topicTag = "family"
        ),
        VerifiedPrayerHadith(
            id = "gen_tahajjud_and_best_salah",
            arabicLine = "أَفْضَلُ الصَّلَاةِ بَعْدَ الْفَرِيضَةِ صَلَاةُ اللَّيْلِ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: ফরয নামাযের পর সর্বশ্রেষ্ঠ নামায হলো রাতের (তাহাজ্জুদ) নামায।",
            textUr = "نبی کریم $SAW نے فرمایا: فرض نماز کے بعد سب سے افضل نماز رات کی نماز (تہجد) ہے۔",
            textEn = "The best prayer after the obligatory prayers is the night prayer (Tahajjud).",
            sourceBn = "সহীহ মুসলিম (হাদিস ১১৬৩)",
            sourceUr = "صحیح مسلم (حدیث ۱۱۶۳)",
            topicTag = "namaz"
        ),
        VerifiedPrayerHadith(
            id = "gen_wudu_sins_shed",
            arabicLine = "إِذَا تَوَضَّأَ الْعَبْدُ الْمُسْلِمُ خَرَجَتْ خَطَايَاهُ مَعَ الْمَاءِ",
            textBn = "রাসূলুল্লাহ $SAW বলেছেন: মুসলিম বান্দা যখন সুন্দরভাবে অযু করে, তখন পানির ফোঁটার সাথে সাথে তার গুনাহসমূহ ঝরে যায়।",
            textUr = "رسول اللہ $SAW نے فرمایا: جب مسلمان بندہ اچھی طرح وضو کرتا ہے تو پانی کے قطروں کے ساتھ اس کے گناہ جھڑ جاتے ہیں۔",
            textEn = "When a Muslim performs Wudu properly, his minor sins depart with the drops of water.",
            sourceBn = "সহীহ মুসলিম (হাদিস ২৪৪)",
            sourceUr = "صحیح مسلم (حدیث ۲۴۴)",
            topicTag = "taharah"
        ),
        VerifiedPrayerHadith(
            id = "gen_ayat_al_kursi_after_fard",
            arabicLine = "مَنْ قَرَأَ آيَةَ الْكُرْسِيِّ دُبُرَ كُلِّ صَلَاةٍ مَكْتُوبَةٍ لَمْ يَمْنَعْهُ مِنْ دُخُولِ الْجَنَّةِ إِلَّا الْمَوْتُ",
            textBn = "নবী করীম $SAW বলেছেন: যে ব্যক্তি প্রত্যেক ফরয নামাযের পর আয়াতুল কুরসী পাঠ করে, মৃত্যু ছাড়া অন্য কিছুই তাকে জান্নাতে প্রবেশে বাধা দেয় না।",
            textUr = "نبی کریم $SAW نے فرمایا: جو ہر فرض نماز کے بعد آیت الکرسی پڑھتا ہے، اسے جنت میں جانے سے موت کے سوا کوئی چیز نہیں روکتی۔",
            textEn = "Whoever recites Ayat al-Kursi after every obligatory prayer, nothing stands between him and Paradise except death.",
            sourceBn = "সুনান নাসাঈ আল-কুবরা (৯৯২৮)",
            sourceUr = "سنن نسائی الکبریٰ (۹۹۲۸)",
            topicTag = "quran"
        ),
        VerifiedPrayerHadith(
            id = "gen_best_zikr_lailahaillallah",
            arabicLine = "أَفْضَلُ الذِّكْرِ لَا إِلٰهَ إِلَّا اللّٰهُ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: সর্বশ্রেষ্ঠ যিকির হলো 'লা ইলাহা ইল্লাল্লাহ' এবং সর্বশ্রেষ্ঠ দোয়া হলো 'আলহামদুলিল্লাহ'।",
            textUr = "نبی کریم $SAW نے فرمایا: سب سے افضل ذکر لَا إِلٰهَ إِلَّا اللّٰهُ ہے اور سب سے افضل دعا الْحَمْدُ لِلّٰهِ ہے۔",
            textEn = "The best remembrance of Allah is 'La ilaha illallah', and the best supplication is 'Alhamdulillah'.",
            sourceBn = "জামে তিরমিযী (হাদিস ৩৩৮৩)",
            sourceUr = "جامع ترمذی (حدیث ۳۳۸۳)",
            topicTag = "zikr"
        ),
        VerifiedPrayerHadith(
            id = "gen_modesty_leave_useless",
            arabicLine = "مِنْ حُسْنِ إِسْلَامِ الْمَرْءِ تَرْكُهُ مَا لَا يَعْنِيهِ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: মানুষের ইসলামের অন্যতম সৌন্দর্য হলো অনর্থক ও অপ্রয়োজনীয় কাজ ও কথা বর্জন করা।",
            textUr = "نبی کریم $SAW نے فرمایا: آدمی کے اسلام کی خوبی یہ ہے کہ وہ لا یعنی (بے کار) باتوں کو چھوڑ دے۔",
            textEn = "Part of the perfection of a person's Islam is leaving that which does not concern him.",
            sourceBn = "জামে তিরমিযী ও ৪০ ফরমান",
            sourceUr = "جامع ترمذی و ۴۰ فرامین",
            topicTag = "akhlaq"
        ),
        VerifiedPrayerHadith(
            id = "gen_allah_looks_at_hearts",
            arabicLine = "إِنَّ اللّٰهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ وَلٰكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ",
            textBn = "নবী করীম $SAW বলেছেন: নিশ্চয়ই আল্লাহ তোমাদের বাহ্যিক অবয়ব ও ধন-সম্পদের দিকে তাকান না; বরং তিনি তোমাদের অন্তর ও আমলের দিকে তাকান।",
            textUr = "نبی کریم $SAW نے فرمایا: اللہ تمہاری صورتوں اور مالوں کو نہیں دیکھتا بلکہ تمہارے دلوں اور اعمال کو دیکھتا ہے۔",
            textEn = "Allah does not look at your outward forms or wealth, rather He looks at your hearts and your deeds.",
            sourceBn = "সহীহ মুসলিম (হাদিস ২৫৬৪)",
            sourceUr = "صحیح مسلم (حدیث ۲۵۶۴)",
            topicTag = "ikhlas"
        ),
        VerifiedPrayerHadith(
            id = "gen_repentance_regret",
            arabicLine = "التَّائِبُ مِنَ الذَّنْبِ كَمَنْ لَا ذَنْبَ لَهُ",
            textBn = "নবী করীম $SAW ইরশাদ করেছেন: গুনাহ থেকে খাঁটি তাওবাকারী সেই ব্যক্তির মতো, যার কোনো গুনাহই অবশিষ্ট নেই।",
            textUr = "نبی کریم $SAW نے فرمایا: گناہ سے سچی توبہ کرنے والا ایسا ہے جیسے اس نے کوئی گناہ کیا ہی نہیں۔",
            textEn = "The one who sincerely repents from sin is like one who has no sin.",
            sourceBn = "সুনান ইবনে মাজাহ (হাদিস ৪২৫০)",
            sourceUr = "سنن ابن ماجہ (حدیث ۴۲۵۰)",
            topicTag = "taubah"
        )
    )

    private val generalHadiths: List<VerifiedPrayerHadith> by lazy {
        prayerReminders.filter { it.hijriMonth == null }
    }

    fun dailyHadithForDay(dayOfYear: Int): VerifiedPrayerHadith =
        dailyHadithForDate(hijriMonth = 0, dayOfYear = dayOfYear)

    /**
     * Returns a verified daily hadith aware of both the active Hijri month and day of year.
     * During any Hijri month (1..12), alternates cleanly between seasonal Hijri-month hadiths
     * and the rich general Ahl-e-Sunnat collection so users see timely seasonal guidance without monotony.
     */
    fun dailyHadithForDate(hijriMonth: Int, dayOfYear: Int): VerifiedPrayerHadith {
        val safeDay = kotlin.math.abs(dayOfYear)
        val seasonal = if (hijriMonth in 1..12) {
            prayerReminders.filter { it.hijriMonth == hijriMonth }
        } else {
            emptyList()
        }
        return if (seasonal.isNotEmpty() && safeDay % 2 == 0) {
            seasonal[(safeDay / 2) % seasonal.size]
        } else {
            val pool = generalHadiths.ifEmpty { prayerReminders }
            pool[safeDay % pool.size]
        }
    }

    fun previousWaqtId(currentWaqtId: String): String? {
        val idx = WAQT_ORDER.indexOf(currentWaqtId.lowercase())
        return if (idx > 0) WAQT_ORDER[idx - 1] else null
    }

    /**
     * Returns info about the immediately preceding Fard waqt if it has NOT been marked PRAYED today.
     * Automatically skips when [isFemalePaused] is true (Haiz/Nifas excused mode).
     */
    fun findMissedPreviousWaqt(
        currentWaqtId: String,
        todayLogsByWaqt: Map<String, NamazDailyLogEntity>,
        isFemalePaused: Boolean = false
    ): PreviousMissedWaqtInfo? {
        if (isFemalePaused) return null
        val prevId = previousWaqtId(currentWaqtId) ?: return null
        val prevLog = todayLogsByWaqt[prevId]
        val prevStatus = PrayerFardStatus.fromKey(prevLog?.fardStatus)
        if (prevStatus == PrayerFardStatus.PRAYED || prevStatus == PrayerFardStatus.QAZA_CONFIRMED) {
            return null
        }
        val spec = HanafiPrayerSpecs.specFor(prevId)
        val labelUr = when (prevId) {
            "fajr" -> "فجر"
            "zuhr" -> "ظہر"
            "asr" -> "عصر"
            "maghrib" -> "مغرب"
            "isha" -> "عشاء"
            else -> spec.labelBn
        }
        val labelEn = when (prevId) {
            "fajr" -> "Fajr"
            "zuhr" -> "Zuhr"
            "asr" -> "Asr"
            "maghrib" -> "Maghrib"
            "isha" -> "Isha"
            else -> spec.labelBn
        }
        return PreviousMissedWaqtInfo(
            missedWaqtId = prevId,
            missedWaqtLabelBn = spec.labelBn,
            missedWaqtLabelUr = labelUr,
            missedWaqtLabelEn = labelEn,
            reminderHadith = prayerReminders.first()
        )
    }

    fun formatWarningTitle(info: PreviousMissedWaqtInfo, language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> "আপনার পূর্ববর্তী ${info.missedWaqtLabelBn} নামাজ কাজা হয়েছে — দ্রুত আদায় করে নিন"
        AppLanguage.URDU -> "آپ کی گزشتہ ${info.missedWaqtLabelUr} نماز قضا ہو گئی ہے — فوراً ادا کریں"
        AppLanguage.ENGLISH -> "Your previous ${info.missedWaqtLabelEn} prayer is missed — please perform Qaza promptly"
    }

    fun formatMarkDoneLabel(language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> "কাজা আদায় করলাম"
        AppLanguage.URDU -> "قضا ادا کر لی"
        AppLanguage.ENGLISH -> "Marked as Qaza Prayed"
    }

    enum class FajrQazaStage {
        /** Step 1: During sunrise Makruh Tahrimi window — no Qaza or Nafl allowed. */
        SUNRISE_MAKRUH,
        /** Step 2: After sunrise Makruh ends until Zuhr begins — prime green Qaza opportunity window. */
        POST_SUNRISE_OPPORTUNITY,
        /** Step 3: Zuhr has started & Fajr is still unread — logged in permanent Qaza tracker with Sahih Muslim hadith. */
        ZUHR_MISSED_LOGGED
    }

    data class FajrQazaLifecycleInfo(
        val stage: FajrQazaStage,
        val titleBn: String,
        val titleUr: String,
        val titleEn: String,
        val detailBn: String,
        val detailUr: String,
        val detailEn: String,
        val canMarkDone: Boolean,
        val hadith: VerifiedPrayerHadith
    )

    private val sahihMuslimQazaHadith = VerifiedPrayerHadith(
        id = "muslim_qaza_forgotten_sleep",
        arabicLine = "مَنْ نَسِيَ صَلَاةً أَوْ نَامَ عَنْهَا فَكَفَّارَتُهَا أَنْ يُصَلِّيَهَا إِذَا ذَكَرَهَا",
        textBn = "রাসূলুল্লাহ ﷺ ইরশাদ করেছেন: যে ব্যক্তি কোনো নামাযের কথা ভুলে যায় বা ঘুমিয়ে পড়ে, তার কাফফারা হলো যখনই স্মরণ হবে তখন তা আদায় করে নেওয়া।",
        textUr = "رسول اللہ ﷺ نے فرمایا: جو شخص کوئی نماز بھول جائے یا سو جائے تو اس کا کفارہ یہ ہے کہ جب یاد آئے اسے ادا کر لے۔",
        textEn = "The Messenger of Allah ﷺ said: Whoever forgets a prayer or sleeps through it, its expiation is to pray it as soon as he remembers.",
        sourceBn = "সহীহ মুসলিম, হাদীস ৬৮৪",
        sourceUr = "صحیح مسلم، حدیث 684"
    )

    /**
     * Evaluates the 3-step Hanafi Fajr Qaza lifecycle:
     * 1. Sunrise Makruh (no prayer allowed) -> 2. Post-sunrise until Zuhr (encouraged Qaza) ->
     * 3. Zuhr onward (logged as missed in Qaza tracker with Sahih Muslim reminder).
     */
    fun evaluateFajrQazaLifecycle(
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes,
        todayLogsByWaqt: Map<String, NamazDailyLogEntity>,
        isFemalePaused: Boolean = false
    ): FajrQazaLifecycleInfo? {
        if (isFemalePaused) return null
        val fajrStatus = PrayerFardStatus.fromKey(todayLogsByWaqt["fajr"]?.fardStatus)
        if (fajrStatus == PrayerFardStatus.PRAYED || fajrStatus == PrayerFardStatus.QAZA_CONFIRMED) {
            return null
        }
        val m = nowMinutes.coerceIn(0, 1439)
        return when {
            m in prayerTimes.sunriseForbiddenStart..prayerTimes.sunriseForbiddenEnd -> FajrQazaLifecycleInfo(
                stage = FajrQazaStage.SUNRISE_MAKRUH,
                titleBn = "সূর্যোদয়ের নিষিদ্ধ (মাকরূহ) সময় চলছে",
                titleUr = "طلوعِ آفتاب کا مکروہ وقت جاری ہے",
                titleEn = "Sunrise Makruh Window Active",
                detailBn = "এখন ফজরের কাজা বা কোনো নফল নামায পড়া নিষিদ্ধ। সূর্য পুরোপুরি উদিত হওয়ার পর কাজা আদায় করুন।",
                detailUr = "اس وقت فجر کی قضا یا کوئی نفل نماز پڑھنا جائز نہیں۔ طلوعِ آفتاب مکمل ہونے کے بعد ادا کریں۔",
                detailEn = "Do not offer Fajr Qaza or Nafl now. Wait until the prohibited sunrise interval ends.",
                canMarkDone = false,
                hadith = sahihMuslimQazaHadith
            )
            m in (prayerTimes.sunriseForbiddenEnd + 1) until prayerTimes.zuhrMinutes -> FajrQazaLifecycleInfo(
                stage = FajrQazaStage.POST_SUNRISE_OPPORTUNITY,
                titleBn = "ফজরের কাজা আদায়ের উপযুক্ত সময়",
                titleUr = "فجر کی قضا ادا کرنے کا بہترین وقت",
                titleEn = "Best Window for Fajr Qaza",
                detailBn = "নিষিদ্ধ সময় শেষ হয়েছে। যোহরের আগেই সুন্নাতসহ ফজরের কাজা আদায় করে নিন (হানাফী মতাভিজ্ঞ)।",
                detailUr = "مکروہ وقت ختم ہو چکا ہے۔ ظہر سے پہلے سنتوں سمیت فجر کی قضا ادا کر لیں۔",
                detailEn = "Sunrise prohibition has ended. Perform Fajr Qaza (with Sunnah if before Zuhr per Hanafi fiqh).",
                canMarkDone = true,
                hadith = sahihMuslimQazaHadith
            )
            m >= prayerTimes.zuhrMinutes -> FajrQazaLifecycleInfo(
                stage = FajrQazaStage.ZUHR_MISSED_LOGGED,
                titleBn = "ফজর কাজা তালিকায় সংরক্ষিত (+১)",
                titleUr = "فجر قضا ریکارڈ میں محفوظ (+1)",
                titleEn = "Fajr Logged in Qaza Tracker (+1)",
                detailBn = "যোহরের ওয়াক্ত শুরু হয়েছে। স্থায়ী কাজা ট্র্যাকারে ১টি ফজর যুক্ত হয়েছে — এখন যোহর ও ফজরের কাজা আদায় করুন।",
                detailUr = "ظہر کا وقت شروع ہو گیا ہے۔ مستقل قضا ٹریکر میں 1 فجر محفوظ ہے — سہولت سے ادا کر لیں۔",
                detailEn = "Zuhr has begun. 1 Fajr has been added to your Qaza tracker — pray it whenever able.",
                canMarkDone = true,
                hadith = sahihMuslimQazaHadith
            )
            else -> null
        }
    }

    data class MissedWaqtEntry(
        val waqtId: String,
        val labelBn: String,
        val labelUr: String,
        val labelEn: String,
        val isMakruhBlocked: Boolean = false
    ) {
        fun label(lang: AppLanguage): String = when (lang) {
            AppLanguage.BANGLA -> labelBn
            AppLanguage.URDU -> labelUr
            AppLanguage.ENGLISH -> labelEn
        }
    }

    data class CumulativeMissedQazaInfo(
        val missedWaqts: List<MissedWaqtEntry>,
        val isSunriseMakruh: Boolean,
        val isIshaPendingReminder: Boolean = false,
        val reminderHadith: VerifiedPrayerHadith
    )

    private fun waqtLabelUr(id: String): String = when (id) {
        "fajr" -> "فجر"
        "zuhr" -> "ظہر"
        "asr" -> "عصر"
        "maghrib" -> "مغرب"
        "isha" -> "عشاء"
        else -> id
    }

    private fun waqtLabelEn(id: String): String = when (id) {
        "fajr" -> "Fajr"
        "zuhr" -> "Zuhr"
        "asr" -> "Asr"
        "maghrib" -> "Maghrib"
        "isha" -> "Isha"
        else -> id
    }

    /**
     * Collects ALL prayers missed so far during the current calendar day (00:00 -> 23:59):
     * - 00:00 to Sunrise: empty (fresh midnight reset; Fajr hasn't ended yet).
     * - Sunrise to Zuhr: [fajr] if unpaid (marked Makruh-blocked during sunrise prohibition).
     * - Zuhr to Asr: [fajr] if unpaid.
     * - Asr to Maghrib: unpaid among [fajr, zuhr].
     * - Maghrib to Isha: unpaid among [fajr, zuhr, asr].
     * - Isha to 23:59: unpaid among [fajr, zuhr, asr, maghrib].
     */
    fun findMissedTodayWaqts(
        nowMinutes: Int,
        prayerTimes: DailyPrayerTimes,
        todayLogsByWaqt: Map<String, NamazDailyLogEntity>,
        isFemalePaused: Boolean = false
    ): CumulativeMissedQazaInfo? {
        if (isFemalePaused) return null
        val m = nowMinutes.coerceIn(0, 1439)
        if (m < prayerTimes.sunriseMinutes) return null

        val inSunriseMakruh = m in prayerTimes.sunriseForbiddenStart..prayerTimes.sunriseForbiddenEnd
        val endedWaqts = buildList {
            if (m >= prayerTimes.sunriseMinutes) add("fajr")
            if (m >= prayerTimes.asrMinutes) add("zuhr")
            if (m >= prayerTimes.maghribMinutes) add("asr")
            if (m >= prayerTimes.ishaMinutes) add("maghrib")
        }

        val missedEntries = endedWaqts.mapNotNull { waqtId ->
            val status = PrayerFardStatus.fromKey(todayLogsByWaqt[waqtId]?.fardStatus)
            if (status == PrayerFardStatus.PRAYED || status == PrayerFardStatus.QAZA_CONFIRMED) {
                null
            } else {
                val spec = HanafiPrayerSpecs.specFor(waqtId)
                MissedWaqtEntry(
                    waqtId = waqtId,
                    labelBn = spec.labelBn,
                    labelUr = waqtLabelUr(waqtId),
                    labelEn = waqtLabelEn(waqtId),
                    isMakruhBlocked = waqtId == "fajr" && inSunriseMakruh
                )
            }
        }

        val ishaStatus = PrayerFardStatus.fromKey(todayLogsByWaqt["isha"]?.fardStatus)
        val ishaPending = m >= prayerTimes.ishaMinutes &&
            ishaStatus != PrayerFardStatus.PRAYED &&
            ishaStatus != PrayerFardStatus.QAZA_CONFIRMED

        if (missedEntries.isEmpty()) return null
        val hadith = if (missedEntries.size == 1 && missedEntries.first().waqtId == "fajr") {
            sahihMuslimQazaHadith
        } else {
            prayerReminders.first()
        }
        return CumulativeMissedQazaInfo(
            missedWaqts = missedEntries,
            isSunriseMakruh = inSunriseMakruh && missedEntries.any { it.waqtId == "fajr" },
            isIshaPendingReminder = ishaPending,
            reminderHadith = hadith
        )
    }

    private fun joinNatural(labels: List<String>, conjunction: String): String = when (labels.size) {
        0 -> ""
        1 -> labels.first()
        2 -> "${labels[0]} $conjunction ${labels[1]}"
        else -> labels.dropLast(1).joinToString(", ") + " $conjunction " + labels.last()
    }

    fun formatCumulativeWarningTitle(info: CumulativeMissedQazaInfo, language: AppLanguage): String {
        val names = info.missedWaqts.map { it.label(language) }
        return when (language) {
            AppLanguage.BANGLA -> "আজকে আপনার ${joinNatural(names, "এবং")} কাজা হয়েছে"
            AppLanguage.URDU -> "آج آپ کی ${joinNatural(names, "اور")} قضا ہو گئی ہے"
            AppLanguage.ENGLISH -> "Missed today: ${joinNatural(names, "and")}"
        }
    }
}
