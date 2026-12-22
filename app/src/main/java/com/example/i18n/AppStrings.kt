package com.example.i18n

import com.example.data.model.AppLanguage
import java.util.Calendar

class Strings(
    val appTitle: String,
    val appSubtitle: String,
    val navHome: String,
    val navSearchSaved: String,
    val navSettings: String,
    val greetingFajr: String,
    val greetingZuhr: String,
    val greetingAsr: String,
    val greetingMaghrib: String,
    val greetingIsha: String,
    val activeWaqtFajr: String,
    val activeWaqtZuhr: String,
    val activeWaqtAsr: String,
    val activeWaqtMaghrib: String,
    val activeWaqtIsha: String,
    val activeWaqtJuma: String,
    val todayCompletedPrefix: String,
    val dailyRoutineHeading: String,
    val currentWaqtBadge: String,
    val amalsCountSuffix: String,
    val completedLabel: String,
    val lightModeDesc: String,
    val darkModeDesc: String,
    val backDesc: String,
    val addAmal: String,
    val editAmal: String,
    val deleteAmal: String,
    val guidelinesTitle: String,
    val translationBtn: String,
    val virtueBtn: String,
    val counterBtn: String,
    val readingFocusBtn: String,
    val exitFocusMode: String,
    val markDone: String,
    val completedBadge: String,
    val bookmarkAddDesc: String,
    val bookmarkRemoveDesc: String,
    val ayahLabel: String,
    val totalAyahsSuffix: String,
    val customAmalBadge: String,
    // Tasbih Counter
    val tasbihTitle: String,
    val selectTargetPreset: String,
    val tapToCount: String,
    val targetReached: String,
    val minusOne: String,
    val reset: String,
    val close: String,
    val save: String,
    val cancel: String,
    val delete: String,
    // Custom Amal Dialog
    val addCustomAmalTitle: String,
    val editCustomAmalTitle: String,
    val selectSectionLabel: String,
    val amalTitleLabel: String,
    val arabicTextLabel: String,
    val translationInputLabel: String,
    val virtueInputLabel: String,
    val targetCountLabel: String,
    val titleRequiredError: String,
    val confirmDeleteTitle: String,
    val confirmDeleteBody: String,
    // Search & Bookmarks
    val searchPlaceholder: String,
    val tabAllResults: String,
    val tabBookmarks: String,
    val noResultsFound: String,
    val noBookmarksYet: String,
    val noBookmarksHint: String,
    val openAmal: String,
    val clearSearchDesc: String,
    // Settings
    val settingsTitle: String,
    val sectionAppearance: String,
    val themeModeLabel: String,
    val themeLight: String,
    val themeDark: String,
    val themeSystem: String,
    val glassBlurToggle: String,
    val glassBlurHint: String,
    val bgAnimToggle: String,
    val bgAnimHint: String,
    val sectionLanguage: String,
    val languageHint: String,
    val sectionSizeLayout: String,
    val arabicSizeLabel: String,
    val bodySizeLabel: String,
    val arabicLineHeightLabel: String,
    val cardDensityLabel: String,
    val densityCompact: String,
    val densityStandard: String,
    val densityComfortable: String,
    val defaultTranslationToggle: String,
    val defaultVirtueToggle: String,
    val livePreviewLabel: String,
    val livePreviewBody: String,
    val resetSizesBtn: String,
    val sectionFontManager: String,
    val openFontManager: String,
    val fontManagerSubtitle: String,
    val fontSlotArabic: String,
    val fontSlotBangla: String,
    val fontSlotEnglish: String,
    val fontSlotUrdu: String,
    val uploadCustomFont: String,
    val customFontActivePrefix: String,
    val resetFontDefault: String,
    val fontImportSuccess: String,
    val fontImportError: String,
    val sectionTasbihBackup: String,
    val hapticToggle: String,
    val hapticHint: String,
    val autoResetModeLabel: String,
    val resetMidnight: String,
    val resetFajr: String,
    val resetManual: String,
    val resetTodayBtn: String,
    val confirmResetTodayTitle: String,
    val confirmResetTodayBody: String,
    val progressResetDone: String,
    val exportBackupBtn: String,
    val importBackupBtn: String,
    val backupExportSuccess: String,
    val backupImportSuccess: String,
    val backupError: String,
    val decreaseFontDesc: String,
    val increaseFontDesc: String,
    val showTranslationInFocus: String,
    val amalsCompletedShort: String,
    val sectionAbout: String,
    val aboutOfflineBadge: String,
    val aboutDescription: String,
    val keepAwakeToggle: String,
    val keepAwakeHint: String,
    val fullScreenCounterBtn: String,
    val fullScreenCounterHint: String,
    val exitFullScreenCounter: String,
    val expandSurahBtn: String,
    val collapseSurahBtn: String,
    val focusTapToToggleBars: String,
    val hideBarsDesc: String,
    val showBarsDesc: String,
    // Quran Tab & Reader
    val navQuran: String,
    val quranTitle: String,
    val quranSubtitle: String,
    val quranTabPara: String,
    val quranTabSurah: String,
    val quranTabTranslation: String,
    val quranContinueReading: String,
    val quranNoLastRead: String,
    val quranSavedBookmarks: String,
    val quranParaPrefix: String,
    val quranPagePrefix: String,
    val quranMakki: String,
    val quranMadani: String,
    val quranComingSoonBadge: String,
    val quranComingSoonTitle: String,
    val quranComingSoonBody: String,
    val quranSyncTranslationsBtn: String,
    val quranSyncDoneZero: String,
    val quranSyncDoneCount: String,
    val quranBookmarkSavedMsg: String,
    val quranBookmarkRemovedMsg: String,
    val quranMushafMode: String,
    val quranAyahMode: String,
    val quranTranslationNotReady: String,
    // Compact Settings, Multi-Category Custom Amals & Simple Fonts
    val settingsCustomAmalTitle: String,
    val settingsCustomAmalSub: String,
    val addMultiCategoryAmalBtn: String,
    val selectProfilesLabel: String,
    val selectAllFivePrayers: String,
    val selectCategoryForProfile: String,
    val selectAtLeastOneProfileError: String,
    val customAmalSavedCountMsg: String,
    val noCustomAmalsYet: String,
    val simpleFontTitle: String,
    val simpleFontSub: String,
    val defaultSystemFontLabel: String,
    val uploadNewFontBtn: String,
    val deleteFontDesc: String,
    // Version-Aware App Update Notification
    val updateAvailableTitle: String,
    val updateVersionBadgePrefix: String,
    val updateDownloadBtn: String,
    val updateLaterBtn: String,
    val checkUpdatesBtn: String,
    val alreadyUpToDateMsg: String,
    // Kanz-ul-Iman Quran Translation, Shan-e-Nuzul, Tafsir & Tap-to-Translate
    val kanzulImanBadge: String,
    val kanzulImanSubtitle: String,
    val quranByParaTab: String,
    val quranBySurahTab: String,
    val quranAvailableBadge: String,
    val quranComingSoonFull: String,
    val quranComingSoonDialogBody: String,
    val quranShanENuzulTitle: String,
    val quranSurahShanENuzulTitle: String,
    val quranReadTafsirBtn: String,
    val quranTafsirComingSoonTitle: String,
    val quranTafsirComingSoonBody: String,
    val quranPartialSurahNote: String,
    val tapToTranslateToggle: String,
    val tapToTranslateHint: String,
    val tapAyahHintBanner: String,
    val quranTafsirTitle: String,
    val quranSurahTafsirIntroBtn: String,
    val quranCombinedAyahsPrefix: String,
    val quranTafsirUrduBadge: String,
    // Hafezi Reading Mode, Shajra-e-Aaliya & Per-Language Font Manager
    val quranReadingModeTitle: String,
    val quranReadingModeSlide: String,
    val quranReadingModeScroll: String,
    val quranReadingModeContinuous: String,
    val shajraCardTitle: String,
    val shajraCardSubtitle: String,
    val shajraCoupletsSuffix: String,
    val shajraReadBtn: String,
    val shajraNotesTitle: String,
    val fontBuiltInLabel: String,
    val fontCustomLabel: String,
    val fontUploadForSlotBtn: String,
    val settingsReadingQuranTitle: String,
    val settingsReadingQuranSub: String,
    val settingsDataSyncTitle: String,
    val settingsDataSyncSub: String,
    val quranPrevPageBtn: String,
    val quranNextPageBtn: String,
    val quranGoToPageTitle: String,
    val quranGoToPageHint: String,
    val quranGoBtn: String,
    val quranStepPrefix: String,
    val languageHubTitle: String,
    val languageHubSub: String,
    val appInterfaceLangLabel: String,
    val quranTranslationLangLabel: String,
    val tafsirLangLabel: String,
    val tafsirBanglaOption: String,
    val tafsirUrduOption: String,
    val wazifaLangLabel: String,
    val syncAllLanguagesBtn: String
) {
    private val isUrdu: Boolean = navHome == "ہوم"
    private val isEnglish: Boolean = navHome == "Home"

    val copyBtnLabel: String = when {
        isUrdu -> "کاپی کریں"
        isEnglish -> "Copy"
        else -> "কপি করুন"
    }
    val shareBtnLabel: String = when {
        isUrdu -> "شیئر کریں"
        isEnglish -> "Share"
        else -> "শেয়ার করুন"
    }
    val copiedToClipboardMsg: String = when {
        isUrdu -> "کلپ بورڈ پر کاپی ہو گیا"
        isEnglish -> "Copied to clipboard"
        else -> "ক্লিপবোর্ডে কপি করা হয়েছে"
    }
    val quranSearchPlaceholder: String = when {
        isUrdu -> "عربی، اردو یا بنگلہ لفظ سے قرآن کی آیت اور تفسیر تلاش کریں..."
        isEnglish -> "Search Quran Ayahs & Tafsir in English, Arabic, Bangla, or Urdu..."
        else -> "বাংলা, আরবি বা উর্দু শব্দ দিয়ে কুরআনের আয়াত ও তাফসীর খুঁজুন..."
    }
    val quranSearchNoResults: String = when {
        isUrdu -> "کوئی آیت یا تفسیر نہیں ملی"
        isEnglish -> "No matching Ayahs or Tafsir found"
        else -> "কোনো আয়াত বা তাফসীর পাওয়া যায়নি"
    }
    val quranSearchResultsCountSuffix: String = when {
        isUrdu -> "آیات ملیں"
        isEnglish -> "Ayahs found"
        else -> "টি আয়াত পাওয়া গেছে"
    }
    val subTabWazifaBookmarks: String = when {
        isUrdu -> "وظائف بک مارک"
        isEnglish -> "Wazifa Bookmarks"
        else -> "অজিফা বুকমার্ক"
    }
    val subTabQuranBookmarks: String = when {
        isUrdu -> "قرآن بک مارک"
        isEnglish -> "Quran Bookmarks"
        else -> "কুরআন বুকমার্ক"
    }
    val noQuranBookmarksYet: String = when {
        isUrdu -> "ابھی کوئی قرآن بک مارک محفوظ نہیں"
        isEnglish -> "No Quran bookmarks yet"
        else -> "এখনো কোনো কুরআন বুকমার্ক নেই"
    }
    val noQuranBookmarksHint: String = when {
        isUrdu -> "قرآن پڑھتے وقت بک مارک آئیکن پر ٹیپ کر کے صفحہ یہاں محفوظ کریں۔"
        isEnglish -> "Tap the bookmark icon while reading the Quran to save pages here."
        else -> "কুরআন পড়ার সময় বুকমার্ক আইকনে ট্যাপ করে যেকোনো পৃষ্ঠা বা আয়াত এখানে সংরক্ষণ করুন।"
    }
    val reminderSectionTitle: String = when {
        isUrdu -> "وقت کے مطابق وظیفہ ریمائنڈر"
        isEnglish -> "Waqt-Based Wazifa Reminders"
        else -> "ওয়াক্ত অনুযায়ী অজিফা রিমাইন্ডার"
    }
    val reminderSectionSub: String = when {
        isUrdu -> "فجر، ظہر، عصر، مغرب، عشاء اور جمعہ کے وظائف کی یاد دہانی"
        isEnglish -> "Optional daily reminders for all 5 prayers & weekly Jumu'ah Wazifas"
        else -> "ফজর, যোহর, আসর, মাগরিব, এশা ও জুমার অজিফা পড়ার নোটিফিকেশন"
    }
    val reminderFajrTitle: String = when {
        isUrdu -> "فجر کے وظائف کا ریمائنڈر"
        isEnglish -> "Fajr Wazifa Reminder"
        else -> "ফজরের অজিফা রিমাইন্ডার"
    }
    val reminderZuhrTitle: String = when {
        isUrdu -> "ظہر کے وظائف کا ریمائنڈر"
        isEnglish -> "Zuhr Wazifa Reminder"
        else -> "যোহরের অজিফা রিমাইন্ডার"
    }
    val reminderAsrTitle: String = when {
        isUrdu -> "عصر کے وظائف کا ریمائنڈر"
        isEnglish -> "Asr Wazifa Reminder"
        else -> "আসরের অজিফা রিমাইন্ডার"
    }
    val reminderMaghribTitle: String = when {
        isUrdu -> "مغرب کے وظائف کا ریمائنڈر"
        isEnglish -> "Maghrib Wazifa Reminder"
        else -> "মাগরিবের অজিফা রিমাইন্ডার"
    }
    val reminderIshaTitle: String = when {
        isUrdu -> "عشاء کے وظائف کا ریمائنڈر"
        isEnglish -> "Isha Wazifa Reminder"
        else -> "এশার অজিফা রিমাইন্ডার"
    }
    val reminderJumaTitle: String = when {
        isUrdu -> "جمعہ کے خاص اعمال (ہر جمعہ)"
        isEnglish -> "Jumu'ah Special Amals (Fridays)"
        else -> "জুমার বিশেষ আমল (প্রতি শুক্রবার)"
    }
    val reminderTimePrefix: String = when {
        isUrdu -> "وقت:"
        isEnglish -> "Time:"
        else -> "সময়:"
    }
    val reminderChangeTimeBtn: String = when {
        isUrdu -> "وقت تبدیل کریں"
        isEnglish -> "Change Time"
        else -> "সময় পরিবর্তন"
    }
    val reminderNotificationChannelName: String = when {
        isUrdu -> "روزانہ وظیفہ ریمائنڈر"
        isEnglish -> "Daily Wazifa Reminders"
        else -> "দৈনিক অজিফা রিমাইন্ডার"
    }
    val reminderNotificationChannelDesc: String = when {
        isUrdu -> "پانچ وقت اور جمعہ کے وظائف کی یاد دہانی"
        isEnglish -> "Waqt-based reminders for daily and Jumu'ah Wazifas"
        else -> "প্রতিদিনের ও জুমার অজিফা পড়ার ওয়াক্তভিত্তিক রিমাইন্ডার"
    }
    val reminderFajrNotifBody: String = when {
        isUrdu -> "فجر کے بابرکت اوراد و وظائف پڑھنے کا وقت ہو گیا ہے۔"
        isEnglish -> "It is time to recite your blessed Fajr Wazifas."
        else -> "ফজরের বরকতময় অজিফা ও দোয়া পাঠের সময় হয়েছে।"
    }
    val reminderZuhrNotifBody: String = when {
        isUrdu -> "ظہر کے بابرکت اوراد و وظائف پڑھنے کا وقت ہو گیا ہے۔"
        isEnglish -> "It is time to recite your Zuhr Wazifas & Duas."
        else -> "যোহরের বরকতময় অজিফা ও দোয়া পাঠের সময় হয়েছে।"
    }
    val reminderAsrNotifBody: String = when {
        isUrdu -> "عصر کے اوراد، استغفار اور درود شریف پڑھنے کا وقت ہو گیا ہے۔"
        isEnglish -> "It is time to recite your Asr Wazifas & Durood Sharif."
        else -> "আসরের অজিফা, ইস্তিগফার ও দরুদ শরীফ পাঠের সময় হয়েছে।"
    }
    val reminderMaghribNotifBody: String = when {
        isUrdu -> "مغرب کے اوراد و وظائف پڑھنے کا وقت ہو گیا ہے۔"
        isEnglish -> "It is time to recite your Maghrib Wazifas."
        else -> "মাগরিবের অজিফা ও সূরা পাঠের সময় হয়েছে।"
    }
    val reminderIshaNotifBody: String = when {
        isUrdu -> "عشاء کے اوراد و سورۃ الملک پڑھنے کا وقت ہو گیا ہے۔"
        isEnglish -> "It is time to recite your Isha Wazifas & Surah Al-Mulk."
        else -> "এশার অজিফা ও সূরা মুলক পাঠের সময় হয়েছে।"
    }
    val reminderJumaNotifBody: String = when {
        isUrdu -> "جمعہ مبارک! سورۃ الکہف، درود شریف اور جمعہ کے خاص اعمال پڑھنے کا وقت ہو گیا ہے۔"
        isEnglish -> "Jumu'ah Mubarak! Time for Surah Al-Kahf, Durood Sharif & Friday Amals."
        else -> "জুম্মা মোবারক! সূরা কাহফ, দরুদ শরীফ ও জুমার বিশেষ আমল পাঠের সময় হয়েছে।"
    }
    val reminderPermissionDeniedMsg: String = when {
        isUrdu -> "ریمائنڈر کے لیے نوٹیفکیشن کی اجازت ضروری ہے"
        isEnglish -> "Notification permission is required to enable reminders"
        else -> "রিমাইন্ডার চালু করতে নোটিফিকেশন অনুমতি প্রয়োজন"
    }
    val khatamTitle: String = when {
        isUrdu -> "ختمِ قرآن ٹریکر"
        isEnglish -> "Quran Khatam Tracker"
        else -> "কুরআন খতম ট্র্যাকার"
    }
    val khatamSubtitle: String = when {
        isUrdu -> "مکمل ہونے والے پاروں پر نشان لگائیں"
        isEnglish -> "Tap Paras to mark your 30-Para Khatam progress"
        else -> "পড়া শেষ হওয়া পারাগুলোতে টিক দিন"
    }
    val khatamCompletedSuffix: String = when {
        isUrdu -> "پارے مکمل"
        isEnglish -> "Paras completed"
        else -> "পারা সম্পন্ন"
    }
    val khatamResetBtn: String = when {
        isUrdu -> "ختم ری سیٹ"
        isEnglish -> "Reset Khatam"
        else -> "খতম রিসেট"
    }
    val khatamCompleteMsg: String = when {
        isUrdu -> "ماشاءاللہ! مکمل 30 پارے ختم ہو گئے!"
        isEnglish -> "MashaAllah! All 30 Paras completed!"
        else -> "مَا شَاءَ اللَّهُ! ৩০ পারা খতম সম্পন্ন হয়েছে!"
    }
    val freeTasbihTitle: String = when {
        isUrdu -> "تسبیح کاؤنٹر"
        isEnglish -> "Free Tasbih Counter"
        else -> "ফ্রি তাসবিহ কাউন্টার"
    }
    val freeTasbihSubtitle: String = when {
        isUrdu -> "کسی بھی وقت ذکر و درود شمار کریں"
        isEnglish -> "Count Dhikr & Durood anytime"
        else -> "যেকোনো সময় জিকির ও দরুদ গণনা করুন"
    }
    val freeTasbihTapHint: String = when {
        isUrdu -> "گننے کے لیے ٹیپ کریں"
        isEnglish -> "Tap circle to count"
        else -> "গণনা করতে ট্যাপ করুন"
    }
    val freeTasbihTargetLabel: String = when {
        isUrdu -> "ہدف"
        isEnglish -> "Target"
        else -> "লক্ষ্যমাত্রা"
    }
    val freeTasbihUnlimited: String = when {
        isUrdu -> "لامحدود"
        isEnglish -> "Open"
        else -> "অসীম"
    }
    val quranPrevParaBtn: String = when {
        isUrdu -> "پچھلا پارہ"
        isEnglish -> "Prev Para"
        else -> "আগের পারা"
    }
    val quranNextParaBtn: String = when {
        isUrdu -> "اگلا پارہ"
        isEnglish -> "Next Para"
        else -> "পরের পারা"
    }
    val quranPrevSurahBtn: String = when {
        isUrdu -> "پچھلی سورت"
        isEnglish -> "Prev Surah"
        else -> "আগের সূরা"
    }
    val quranNextSurahBtn: String = when {
        isUrdu -> "اگلی سورت"
        isEnglish -> "Next Surah"
        else -> "পরের সূরা"
    }
    val quranTranslationModeTag: String = when {
        isUrdu -> "ترجمہ و تفسیر"
        isEnglish -> "Translation"
        else -> "অনুবাদ ও তাফসীর"
    }
    val settingsBackupAndUpdatesTitle: String = when {
        isUrdu -> "بیک اپ اور اپ ڈیٹس"
        isEnglish -> "Backup & Updates"
        else -> "ব্যাকআপ ও আপডেট"
    }
    val settingsBackupAndUpdatesSub: String = when {
        isUrdu -> "مکمل ڈیٹا بیک اپ، ری اسٹور اور نیا ورژن چیک کریں"
        isEnglish -> "Full backup, restore & check for new app versions"
        else -> "সম্পূর্ণ ব্যাকআপ, রিস্টোর ও নতুন ভার্সন চেক করুন"
    }
    val shajraLangSelectorLabel: String = when {
        isUrdu -> "شجرۂ عالیہ قادریہ کی زبان (الگ انتخاب)"
        isEnglish -> "Shajrah-e-Aaliya Language (Separate)"
        else -> "শাজারায়ে আলীয়া কাদেরীয়ার ভাষা (আলাদা)"
    }
    val mainLangArabicAlwaysNote: String = when {
        isUrdu -> "ایپ کی زبان جو بھی ہو، قرآن اور دعاؤں کا اصل عربی متن ہمیشہ عربی میں رہے گا۔"
        isEnglish -> "Original Quran & Dua Arabic always remains in Arabic regardless of app language."
        else -> "অ্যাপের ভাষা যেটাই হোক, কুরআন ও দোয়ার মূল আরবি সর্বদা আরবিতেই থাকবে।"
    }
    val cardSizeScaleLabel: String = when {
        isUrdu -> "کارڈ کا سائز کم یا زیادہ کریں"
        isEnglish -> "Card Size (Decrease / Increase)"
        else -> "কার্ডের সাইজ কম-বেশি করা"
    }
    val textBoxSizeScaleLabel: String = when {
        isUrdu -> "ٹیکسٹ باکس کا سائز کم یا زیادہ کریں"
        isEnglish -> "Text Box Size (Decrease / Increase)"
        else -> "টেক্সট বক্সের সাইজ কম-বেশি করা"
    }
    val eyeComfortModeLabel: String = when {
        isUrdu -> "نائٹ ریڈنگ / آئی کمفرٹ موڈ"
        isEnglish -> "Night Reading / Eye-Comfort Mode"
        else -> "নাইট রিডিং / আই-কমফোর্ট মোড"
    }
    val eyeComfortModeHint: String = when {
        isUrdu -> "طویل تلاوت اور تفسیر پڑھتے وقت آنکھوں کے آرام کے لیے وارم سیپیا یا او ایل ای ڈی گلاس"
        isEnglish -> "Warm Sepia or OLED Glass tint for comfortable long Quran & Tafsir reading"
        else -> "রাতে দীর্ঘক্ষণ কুরআন ও তাফসীর পড়ার সময় চোখের আরামের জন্য ওয়ার্ম সেপিয়া বা ওএলইডি গ্লাস"
    }
    val eyeComfortOff: String = when {
        isUrdu -> "ڈیفالٹ گلاس"
        isEnglish -> "Default Glass"
        else -> "ডিফল্ট গ্লাস"
    }
    val eyeComfortSepia: String = when {
        isUrdu -> "وارم سیپیا"
        isEnglish -> "Warm Sepia"
        else -> "ওয়ার্ম সেপিয়া"
    }
    val eyeComfortOled: String = when {
        isUrdu -> "او ایل ای ڈی گلاس"
        isEnglish -> "OLED Glass"
        else -> "ওএলইডি গ্লাস"
    }
    val quranNotAvailableBadge: String = when {
        isUrdu -> "دستیاب نہیں"
        isEnglish -> "Not Available"
        else -> "পাওয়া যায়নি"
    }
    val quranTafsirNotAvailableBadge: String = "$quranTafsirTitle ($quranNotAvailableBadge)"

    // Ruhani Ilaj & Multi-Waqt Assignment
    val ruhaniTitle: String = when {
        isUrdu -> "روحانی علاج و وظائف"
        isEnglish -> "Ruhani Ilaj & Wazaif"
        else -> "রূহানী চিকিৎসা ও ওযীফা"
    }
    val ruhaniSubtitle: String = when {
        isUrdu -> "دعائیں، اسمائے حسنیٰ اور نبوی علاج تلاش کریں"
        isEnglish -> "Authentic duas, Asma-ul-Husna wazaif & remedies"
        else -> "রোগ ও সমস্যার রূহানী দোয়া, ওযীফা ও চিকিৎসা"
    }
    val ruhaniSearchPlaceholder: String = when {
        isUrdu -> "مسئلہ لکھیں: سر درد، قرض، بیماری، رزق..."
        isEnglish -> "Search: headache, debt, illness, rizq..."
        else -> "খুঁজুন: মাথা ব্যথা, ঋণ, রোগ, রিজিক..."
    }
    val ruhaniAllTab: String = when {
        isUrdu -> "سب"
        isEnglish -> "All"
        else -> "সকল"
    }
    val ruhaniAsmaTab: String = when {
        isUrdu -> "اسمائے حسنیٰ (۱۰۱)"
        isEnglish -> "Asma-ul-Husna (101)"
        else -> "আসমাউল হুসনা (১০১)"
    }
    val ruhaniRogTab: String = when {
        isUrdu -> "۳۰ روحانی و دیسی علاج"
        isEnglish -> "30 Remedies"
        else -> "৩০টি রূহানী ও ভেষজ"
    }
    val ruhaniCatHealth: String = when {
        isUrdu -> "بیماری و شفا"
        isEnglish -> "Health & Shifa"
        else -> "রোগ ও সুস্থতা"
    }
    val ruhaniCatProtection: String = when {
        isUrdu -> "حفاظت و مصیبت"
        isEnglish -> "Protection"
        else -> "সুরক্ষা ও বিপদমুক্তি"
    }
    val ruhaniCatRizq: String = when {
        isUrdu -> "رزق و قرض"
        isEnglish -> "Rizq & Debt"
        else -> "রিজিক ও ঋণমুক্তি"
    }
    val ruhaniCatFamily: String = when {
        isUrdu -> "خاندان و اولاد"
        isEnglish -> "Family"
        else -> "পরিবার ও সন্তান"
    }
    val ruhaniCatHeart: String = when {
        isUrdu -> "دل، حافظہ و سکون"
        isEnglish -> "Heart & Mind"
        else -> "অন্তর, স্মৃতি ও শান্তি"
    }
    val ruhaniCatHerbal: String = when {
        isUrdu -> "سنت و جڑی بوٹی"
        isEnglish -> "Herbal & Sunnah"
        else -> "ভেষজ ও সুন্নাত"
    }
    val ruhaniAddToWaqtBtn: String = when {
        isUrdu -> "وقت میں شامل کریں"
        isEnglish -> "Add to Waqt"
        else -> "ওয়াক্তে যুক্ত"
    }
    val ruhaniAddedBadgePrefix: String = when {
        isUrdu -> "شامل ہے"
        isEnglish -> "Added"
        else -> "যুক্ত আছে"
    }
    val ruhaniMultiSelectBtn: String = when {
        isUrdu -> "متعدد منتخب کریں"
        isEnglish -> "Multi-Select"
        else -> "একাধিক বাছাই"
    }
    val ruhaniMultiSelectDoneBtn: String = when {
        isUrdu -> "بند کریں"
        isEnglish -> "Done"
        else -> "বাতিল"
    }
    val ruhaniAssignSheetTitle: String = when {
        isUrdu -> "نماز کے اوقات میں شامل کریں"
        isEnglish -> "Add to Prayer Waqt"
        else -> "ওয়াক্তে যুক্ত করুন"
    }
    val ruhaniAssignSheetSubtitle: String = when {
        isUrdu -> "مطلوبہ اوقات منتخب کر کے شامل کریں"
        isEnglish -> "Choose one or more Waqts to save in order"
        else -> "প্রয়োজনীয় ওয়াক্ত নির্বাচন করে ক্রমানুসারে যুক্ত করুন"
    }
    val ruhaniPresetSuggested: String = when {
        isUrdu -> "تجویز کردہ وقت"
        isEnglish -> "Suggested Waqt"
        else -> "প্রস্তাবিত ওয়াক্ত"
    }
    val ruhaniPresetFiveWaqts: String = when {
        isUrdu -> "۵ اوقات ایک ساتھ"
        isEnglish -> "All 5 Prayers"
        else -> "৫ ওয়াক্ত একসাথে"
    }
    val ruhaniPresetMorningEvening: String = when {
        isUrdu -> "صبح و شام"
        isEnglish -> "Morning & Evening"
        else -> "সকাল ও সন্ধ্যা"
    }
    val ruhaniPresetAllWaqts: String = when {
        isUrdu -> "تمام اوقات"
        isEnglish -> "All Waqts"
        else -> "সব ওয়াক্ত"
    }
    val ruhaniConfirmOneClickBtn: String = when {
        isUrdu -> "شامل کریں"
        isEnglish -> "Save to Waqt"
        else -> "যুক্ত করুন"
    }
    val ruhaniAssignedSuccessMsg: String = when {
        isUrdu -> "منتخب اوقات میں ترتیب وار شامل ہو گیا"
        isEnglish -> "Added to selected Waqt(s)"
        else -> "নির্বাচিত ওয়াক্তে যুক্ত হয়েছে"
    }
    val ruhaniRemovedFromWaqtsMsg: String = when {
        isUrdu -> "اوقات سے ہٹا دیا گیا"
        isEnglish -> "Removed from Waqt schedule"
        else -> "ওয়াক্ত তালিকা থেকে সরানো হয়েছে"
    }
    val ruhaniSyncOnlineDesc: String = when {
        isUrdu -> "آن لائن نئے وظائف چیک کریں"
        isEnglish -> "Check online for new remedies"
        else -> "অনলাইন থেকে নতুন আমল সিঙ্ক করুন"
    }
    val ruhaniSyncUpToDateMsg: String = when {
        isUrdu -> "روحانی علاج لائبریری تازہ ترین ہے"
        isEnglish -> "Ruhani Ilaj library is up to date"
        else -> "রূহানী চিকিৎসা লাইব্রেরি হালনাগাদ রয়েছে"
    }
    val ruhaniSyncNewAddedPrefix: String = when {
        isUrdu -> "نئے وظائف شامل ہو گئے:"
        isEnglish -> "Synced new entries:"
        else -> "নতুন আমল সিঙ্ক হয়েছে:"
    }
    val ruhaniSyncOfflineMsg: String = when {
        isUrdu -> "انٹرنیٹ دستیاب نہیں، آف لائن لائبریری فعال ہے"
        isEnglish -> "Offline library ready"
        else -> "ইন্টারনেট নেই, অফলাইন লাইব্রেরি চালু আছে"
    }
    val ruhaniDuroodPearlsTitle: String = when {
        isUrdu -> "درود شریف کے فضائل و احادیث"
        isEnglish -> "Virtues of Durood & Intro"
        else -> "দরূদে পাকের ফযিলত ও ভূমিকা"
    }
    val ruhaniOpenLibraryBtn: String = when {
        isUrdu -> "کھولیں"
        isEnglish -> "Open"
        else -> "খুঁজুন"
    }
    val ruhaniAmalBadge: String = when {
        isUrdu -> "روحانی عمل"
        isEnglish -> "Ruhani Amal"
        else -> "রূহানী আমল"
    }
    val ruhaniOsusthoTab: String = when {
        isUrdu -> "بیمار عابد (۸۹)"
        isEnglish -> "Osustho Abid (89)"
        else -> "অসুস্থ আবিদ (৮৯)"
    }
    val ruhaniPanjSurahTab: String = when {
        isUrdu -> "مدنی پنج سورہ (۱۷۳)"
        isEnglish -> "Madani Panj Surah (173)"
        else -> "মাদানী পাঞ্জেসূরা (১৭৩)"
    }
    val ruhaniNamazAhkamTab: String = when {
        isUrdu -> "احکامِ نماز (۲۸۲)"
        isEnglish -> "Namaz-e-Ahkam (282)"
        else -> "নামাযের আহকাম (২৮২)"
    }
    val ruhaniModeAiChat: String = when {
        isUrdu -> "روحانی AI چیٹ"
        isEnglish -> "Ruhani AI Chat"
        else -> "রূহানী এআই চ্যাট"
    }
    val ruhaniModeLibrary: String = when {
        isUrdu -> "کتابیں و تلاش"
        isEnglish -> "Books"
        else -> "কিতাবসমূহ"
    }
    val ruhaniAiOnlineBadge: String = when {
        isUrdu -> "آن لائن AI"
        isEnglish -> "Online AI"
        else -> "অনলাইন এআই"
    }
    val ruhaniAiOfflineBadge: String = when {
        isUrdu -> "آف لائن مددگار"
        isEnglish -> "Offline Helper"
        else -> "অফলাইন সহায়ক"
    }
    val ruhaniAiWelcomeTitle: String = when {
        isUrdu -> "السلام علیکم! اپنا سوال پوچھیں"
        isEnglish -> "السَّلَامُ عَلَيْكُمْ! How can I help?"
        else -> "السَّلَامُ عَلَيْكُمْ! কী জানতে চান?"
    }
    val ruhaniAiWelcomeSubtitle: String = when {
        isUrdu -> "دعا، وظیفہ، روزمرہ معمول یا نماز و مسائل کے مستند جواب کتابوں سے حاصل کریں۔"
        isEnglish -> "Ask about duas, wazaif, daily routines, or Hanafi masail from bundled books."
        else -> "দোয়া, ওযীফা, মাসআলা বা দৈনিক রুটিন নিয়ে প্রশ্ন করুন।"
    }
    val ruhaniAiInputPlaceholder: String = when {
        isUrdu -> "اپنا سوال یا مسئلہ لکھیں..."
        isEnglish -> "Ask a question..."
        else -> "আপনার প্রশ্ন লিখুন..."
    }
    val ruhaniAiNewChatDesc: String = when {
        isUrdu -> "نئی چیٹ"
        isEnglish -> "New Chat"
        else -> "নতুন চ্যাট"
    }
    val ruhaniAiThinkingText: String = when {
        isUrdu -> "معلومات لوڈ ہو رہی ہیں۔ درود شریف پڑھیں: صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ"
        isEnglish -> "Loading information. Recite Durood: صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ"
        else -> "তথ্য লোড হচ্ছে। দরূদ শরীফ পড়ুন: صَلَّى اللّٰهُ تَعَالَى عَلَيْهِ وَسَلَّمَ"
    }
    val ruhaniAiRecommendedLabel: String = when {
        isUrdu -> "کتاب سے تجویز کردہ اعمال"
        isEnglish -> "Recommended from Books"
        else -> "কিতাব থেকে প্রস্তাবিত আমল"
    }
    val ruhaniAiOpenChatShortcut: String = when {
        isUrdu -> "AI چیٹ"
        isEnglish -> "AI Chat"
        else -> "এআই চ্যাট"
    }
    val ruhaniAiErrorPrefix: String = when {
        isUrdu -> "آن لائن AI سے رابطہ نہیں ہو سکا"
        isEnglish -> "Online AI could not connect"
        else -> "অনলাইন এআই সংযোগ ব্যর্থ হয়েছে"
    }
    val ruhaniReadInQuranPrefix: String = when {
        isUrdu -> "قرآن میں پڑھیں:"
        isEnglish -> "Read in Quran:"
        else -> "কুরআনে পড়ুন:"
    }
    val quranFocusedAyahBannerHint: String = when {
        isUrdu -> "ترجمہ و تفسیر کے لیے ٹیپ کریں"
        isEnglish -> "Tap for translation & Tafsir"
        else -> "ট্যাপ করে অনুবাদ ও তাফসীর দেখুন"
    }
    val ruhaniQuranHadithDuasTab: String = when {
        isUrdu -> "قرآن و حدیث کی ۸۰ دعائیں"
        isEnglish -> "80 Quran & Hadith Duas"
        else -> "কুরআন ও হাদীসের ৮০টি দোয়া"
    }
    val ruhaniBookshelfHeading: String = when {
        isUrdu -> "تمام کتب"
        isEnglish -> "All Books"
        else -> "সকল কিতাব"
    }
    val ruhaniBookshelfSubtitle: String = when {
        isUrdu -> "کسی بھی کتاب کو کھول کر علیحدہ مطالعہ کریں"
        isEnglish -> "Open any book to read cleanly"
        else -> "পছন্দের কিতাব খুলে নিরিবিলি পড়ুন"
    }
    val ruhaniAiHeroTitle: String = when {
        isUrdu -> "روحانی AI مددگار"
        isEnglish -> "Ruhani AI Helper"
        else -> "রূহানী এআই সহায়ক"
    }
    val ruhaniAiHeroSubtitle: String = when {
        isUrdu -> "تمام کتب سے دعا، وظیفہ اور مسائل کے مستند جواب حاصل کریں"
        isEnglish -> "Verified answers on duas, routines & fiqh across all books"
        else -> "সব কিতাব যাচাই করে দোয়া, আমল ও মাসআলার উত্তর পান"
    }
    val ruhaniOpenBookLabel: String = when {
        isUrdu -> "کھولیں"
        isEnglish -> "Open"
        else -> "খুলুন"
    }
    val ruhaniAllBooksBackLabel: String = when {
        isUrdu -> "تمام کتب"
        isEnglish -> "All Books"
        else -> "সকল কিতাব"
    }
    val ruhaniBookSearchPlaceholder: String = when {
        isUrdu -> "اس کتاب میں تلاش کریں..."
        isEnglish -> "Search in this book..."
        else -> "এই কিতাবে খুঁজুন..."
    }
    val waqtDuplicateDialogTitle: String = when {
        isUrdu -> "یہ عمل پہلے سے موجود ہے"
        isEnglish -> "Amal Already Exists"
        else -> "আমলটি আগে থেকেই যুক্ত রয়েছে"
    }
    val waqtDuplicateDialogBodyPrefix: String = when {
        isUrdu -> "یہ عمل پہلے ہی درج ذیل وقت میں شامل ہے:"
        isEnglish -> "This amal is already saved in:"
        else -> "এই আমলটি আগে থেকেই নিচের ওয়াক্তে যুক্ত আছে:"
    }
    val waqtDuplicateAlreadyHereBadge: String = when {
        isUrdu -> "پہلے سے موجود"
        isEnglish -> "Already Added"
        else -> "আগে থেকেই যুক্ত"
    }
    val waqtDuplicateSkipAndAddBtn: String = when {
        isUrdu -> "باقی نئے اوقات میں شامل کریں"
        isEnglish -> "Add to New Waqts Only"
        else -> "বাকি নতুন ওয়াক্তে যুক্ত করুন"
    }
    val waqtDuplicateKeepAnywayBtn: String = when {
        isUrdu -> "پھر بھی شامل کریں"
        isEnglish -> "Add Anyway"
        else -> "তবুও যুক্ত করুন"
    }
    val waqtDuplicateGotItBtn: String = when {
        isUrdu -> "ٹھیک ہے"
        isEnglish -> "OK"
        else -> "ঠিক আছে"
    }
}

object AppStrings {
    fun forLanguage(language: AppLanguage): Strings = when (language) {
        AppLanguage.BANGLA -> BanglaStrings
        AppLanguage.URDU -> UrduStrings
        AppLanguage.ENGLISH -> EnglishStrings
    }

    private val BanglaStrings = Strings(
        appTitle = "IR Wazifa Library",
        appSubtitle = "দৈনিক আমল, কুরআন, হাদিস ও ইসলামিক লাইব্রেরি",
        navHome = "হোম",
        navSearchSaved = "খুঁজুন ও প্রিয়",
        navSettings = "সেটিংস",
        greetingFajr = "السَّلَامُ عَلَيْكُمْ — শুভ সকাল",
        greetingZuhr = "السَّلَامُ عَلَيْكُمْ — শুভ দুপুর",
        greetingAsr = "السَّلَامُ عَلَيْكُمْ — শুভ বিকাল",
        greetingMaghrib = "السَّلَامُ عَلَيْكُمْ — শুভ সন্ধ্যা",
        greetingIsha = "السَّلَامُ عَلَيْكُمْ — শুভ রাত্রি",
        activeWaqtFajr = "ফজরের ওয়াক্ত",
        activeWaqtZuhr = "যোহরের ওয়াক্ত",
        activeWaqtAsr = "আসরের ওয়াক্ত",
        activeWaqtMaghrib = "মাগরিবের ওয়াক্ত",
        activeWaqtIsha = "এশার ওয়াক্ত",
        activeWaqtJuma = "পবিত্র জুমুআ",
        todayCompletedPrefix = "আজ সম্পন্ন",
        dailyRoutineHeading = "দৈনিক আমল ও ওয়াক্ত",
        currentWaqtBadge = "চলমান ওয়াক্ত",
        amalsCountSuffix = "টি আমল",
        completedLabel = "সম্পন্ন",
        lightModeDesc = "লাইট থিম চালু করুন",
        darkModeDesc = "ডার্ক থিম চালু করুন",
        backDesc = "ফিরে যান",
        addAmal = "নতুন আমল",
        editAmal = "সম্পাদনা",
        deleteAmal = "মুছুন",
        guidelinesTitle = "প্রয়োজনীয় নির্দেশনা ও আদব",
        translationBtn = "অনুবাদ",
        virtueBtn = "ফজিলত",
        counterBtn = "কাউন্টার",
        readingFocusBtn = "রিডিং ফোকাস মোড",
        exitFocusMode = "ফোকাস মোড বন্ধ করুন",
        markDone = "সম্পন্ন চিহ্নিত করুন",
        completedBadge = "সম্পন্ন হয়েছে",
        bookmarkAddDesc = "বুকমার্ক করুন",
        bookmarkRemoveDesc = "বুকমার্ক সরান",
        ayahLabel = "আয়াত",
        totalAyahsSuffix = "আয়াত",
        customAmalBadge = "নিজস্ব আমল",
        tasbihTitle = "স্মার্ট তাসবিহ কাউন্টার",
        selectTargetPreset = "পছন্দের সংখ্যা নির্বাচন করুন",
        tapToCount = "গণনা করতে ট্যাপ করুন",
        targetReached = "مَا شَاءَ اللَّهُ! লক্ষ্যমাত্রা সম্পন্ন হয়েছে",
        minusOne = "-১ কমান",
        reset = "রিসেট",
        close = "বন্ধ করুন",
        save = "সংরক্ষণ করুন",
        cancel = "বাতিল",
        delete = "মুছে ফেলুন",
        addCustomAmalTitle = "নতুন আমল যুক্ত করুন",
        editCustomAmalTitle = "আমল সম্পাদনা করুন",
        selectSectionLabel = "বিভাগ নির্বাচন করুন",
        amalTitleLabel = "আমলের শিরোনাম",
        arabicTextLabel = "আরবি দোয়া বা জিকির (ঐচ্ছিক)",
        translationInputLabel = "অর্থ / অনুবাদ",
        virtueInputLabel = "ফজিলত বা নোট",
        targetCountLabel = "পাঠের সংখ্যা (যেমন: ১, ৩, ১১, ৩৩, ১০০)",
        titleRequiredError = "অনুগ্রহ করে আমলের শিরোনাম লিখুন",
        confirmDeleteTitle = "আমলটি মুছে ফেলবেন?",
        confirmDeleteBody = "এই নিজস্ব আমলটি তালিকা থেকে স্থায়ীভাবে মুছে ফেলা হবে।",
        searchPlaceholder = "সূরা, দোয়া, অজিফা বা ফজিলত খুঁজুন...",
        tabAllResults = "সকল ফলাফল",
        tabBookmarks = "সংরক্ষিত বুকমার্ক",
        noResultsFound = "কোনো আমল পাওয়া যায়নি",
        noBookmarksYet = "এখনো কোনো বুকমার্ক নেই",
        noBookmarksHint = "যেকোনো আমলের বুকমার্ক আইকনে ট্যাপ করে এখানে দ্রুত পড়ার জন্য সংরক্ষণ করুন।",
        openAmal = "খুলুন",
        clearSearchDesc = "খোঁজা মুছুন",
        settingsTitle = "সেটিংস ও কাস্টমাইজেশন",
        sectionAppearance = "থিম ও লিকুইড গ্লাস ডিসপ্লে",
        themeModeLabel = "রঙের মোড",
        themeLight = "লাইট",
        themeDark = "ডার্ক",
        themeSystem = "সিস্টেম",
        glassBlurToggle = "লিকুইড গ্লাস ইফেক্ট",
        glassBlurHint = "স্বচ্ছ কাচের স্তর ও উজ্জ্বল কিনারা প্রদর্শন করুন",
        bgAnimToggle = "ব্যাকগ্রাউন্ড অ্যানিমেশন",
        bgAnimHint = "মৃদু ভাসমান সায়ান আলোর আভা চালু রাখুন",
        sectionLanguage = "ভাষা নির্বাচন",
        languageHint = "অ্যাপের সম্পূর্ণ ইন্টারফেস, অনুবাদ ও ফজিলত নির্বাচিত ভাষায় পরিবর্তিত হবে",
        sectionSizeLayout = "ফন্ট সাইজ ও লেআউট",
        arabicSizeLabel = "আরবি ফন্ট সাইজ",
        bodySizeLabel = "অনুবাদ ও টেক্সট সাইজ",
        arabicLineHeightLabel = "আরবি লাইন স্পেসিং",
        cardDensityLabel = "কার্ডের ঘনত্ব ও স্পেসিং",
        densityCompact = "কম্প্যাক্ট",
        densityStandard = "স্ট্যান্ডার্ড",
        densityComfortable = "আরামদায়ক",
        defaultTranslationToggle = "সবসময় অনুবাদ খোলা রাখুন",
        defaultVirtueToggle = "সবসময় ফজিলত খোলা রাখুন",
        livePreviewLabel = "লাইভ প্রিভিউ",
        livePreviewBody = "পরম করুণাময় ও অসীম দয়ালু আল্লাহর নামে শুরু করছি।",
        resetSizesBtn = "ডিফল্ট সাইজে ফিরিয়ে নিন",
        sectionFontManager = "ফন্ট ম্যানেজার (৪ ভাষা)",
        openFontManager = "ফন্ট নির্বাচন ও আপলোড করুন",
        fontManagerSubtitle = "আরবি, বাংলা, ইংরেজি ও উর্দুর আলাদা ফন্ট বা নিজস্ব .ttf/.otf ফাইল যুক্ত করুন",
        fontSlotArabic = "আরবি ফন্ট",
        fontSlotBangla = "বাংলা ফন্ট",
        fontSlotEnglish = "ইংরেজি ফন্ট",
        fontSlotUrdu = "উর্দু ফন্ট",
        uploadCustomFont = "ডিভাইস থেকে ফন্ট আপলোড (.ttf/.otf)",
        customFontActivePrefix = "নিজস্ব ফন্ট:",
        resetFontDefault = "ডিফল্ট ফন্ট",
        fontImportSuccess = "নতুন ফন্ট সফলভাবে যুক্ত হয়েছে",
        fontImportError = "ফন্ট ফাইলটি লোড করা যায়নি। সঠিক .ttf বা .otf ফাইল নির্বাচন করুন।",
        sectionTasbihBackup = "তাসবিহ, রুটিন ও ব্যাকআপ",
        hapticToggle = "হ্যাপটিক ভাইব্রেশন",
        hapticHint = "তাসবিহ গণনার প্রতিটি ট্যাপে মৃদু কম্পন অনুভব করুন",
        autoResetModeLabel = "দৈনিক অগ্রগতি স্বয়ংক্রিয় রিসেট",
        resetMidnight = "মধ্যরাতে",
        resetFajr = "ফজরে",
        resetManual = "ম্যানুয়াল",
        resetTodayBtn = "আজকের সব অগ্রগতি রিসেট করুন",
        confirmResetTodayTitle = "আজকের অগ্রগতি রিসেট করবেন?",
        confirmResetTodayBody = "আজকের সম্পন্ন হওয়া সব টিকচিহ্ন ও তাসবিহ গণনা শূন্য হয়ে যাবে। আপনার নিজস্ব আমল ও বুকমার্ক অক্ষত থাকবে।",
        progressResetDone = "আজকের অগ্রগতি সফলভাবে রিসেট করা হয়েছে",
        exportBackupBtn = "ব্যাকআপ এক্সপোর্ট (.json)",
        importBackupBtn = "ব্যাকআপ রিস্টোর (.json)",
        backupExportSuccess = "ব্যাকআপ ফাইল সফলভাবে সংরক্ষণ করা হয়েছে",
        backupImportSuccess = "ব্যাকআপ সফলভাবে রিস্টোর করা হয়েছে",
        backupError = "ব্যাকআপ প্রক্রিয়ায় ত্রুটি হয়েছে",
        decreaseFontDesc = "ফন্ট ছোট করুন",
        increaseFontDesc = "ফন্ট বড় করুন",
        showTranslationInFocus = "অনুবাদ দেখান",
        amalsCompletedShort = "সম্পন্ন",
        sectionAbout = "অ্যাপ পরিচিতি",
        aboutOfflineBadge = "১০০% অফলাইন",
        aboutDescription = "দৈনিক আমল, আল-কুরআন, হাদিস শরীফ, ২ডি নামায-ওযু-গোসল গাইড এবং আহলে সুন্নাত ওয়াল জামা‘আতের প্রামাণ্য ইসলামিক লাইব্রেরির পূর্ণাঙ্গ ৩ ভাষার সঙ্গী।",
        keepAwakeToggle = "পড়ার সময় স্ক্রিন চালু রাখুন",
        keepAwakeHint = "বড় সূরা বা দীর্ঘ তাসবিহ পাঠের সময় ফোনের স্ক্রিন বন্ধ হবে না",
        fullScreenCounterBtn = "ফুল-স্ক্রিন কাউন্টার",
        fullScreenCounterHint = "গণনা করতে ট্যাপ করুন, পূর্ণ হলে দীর্ঘ ভাইব্রেশন হবে",
        exitFullScreenCounter = "সাধারণ মোডে ফিরুন",
        expandSurahBtn = "এখানেই সব আয়াত দেখুন",
        collapseSurahBtn = "আয়াত লুকান",
        focusTapToToggleBars = "কন্ট্রোল লুকাতে বা দেখাতে ট্যাপ করুন",
        hideBarsDesc = "কন্ট্রোল বার লুকান",
        showBarsDesc = "কন্ট্রোল বার দেখান",
        navQuran = "কুরআন",
        quranTitle = "আল-কুরআনুল কারীম",
        quranSubtitle = "১৫-লাইন হাফিজি মুসহাফ (৩০ পারা)",
        quranTabPara = "পারা (১–৩০)",
        quranTabSurah = "সূরা (১–১১৪)",
        quranTabTranslation = "তরজমা সহ পড়ুন",
        quranContinueReading = "যেখান থেকে ছেড়েছিলেন",
        quranNoLastRead = "এখনো কোনো পাতা পড়া শুরু করেননি",
        quranSavedBookmarks = "কুরআন বুকমার্ক",
        quranParaPrefix = "পারা",
        quranPagePrefix = "পৃষ্ঠা",
        quranMakki = "মক্কী",
        quranMadani = "মাদানী",
        quranComingSoonBadge = "শীঘ্রই আসছে",
        quranComingSoonTitle = "কানযুল ঈমান: তরজমা সহ কুরআন",
        quranComingSoonBody = "সম্পূর্ণ ৩০ পারা ও ১১৪ সূরা কানযুল ঈমান অনুবাদ এবং শানে নুযুলসহ ১০০% অফলাইনে যুক্ত রয়েছে।",
        quranSyncTranslationsBtn = "নতুন অনুবাদ চেক করুন",
        quranSyncDoneZero = "নতুন কোনো অনুবাদ যুক্ত হয়নি",
        quranSyncDoneCount = "টি পারার অনুবাদ সিঙ্ক হয়েছে",
        quranBookmarkSavedMsg = "কুরআন বুকমার্ক সংরক্ষিত হয়েছে",
        quranBookmarkRemovedMsg = "কুরআন বুকমার্ক সরানো হয়েছে",
        quranMushafMode = "১৫-লাইন মুসহাফ",
        quranAyahMode = "আয়াত ও অনুবাদ",
        quranTranslationNotReady = "এই পারার অনুবাদ শীঘ্রই আসছে।",
        settingsCustomAmalTitle = "নিজস্ব আমল যুক্ত ও পরিচালনা",
        settingsCustomAmalSub = "এক বা একাধিক ওয়াক্তে নতুন আমল যোগ করুন",
        addMultiCategoryAmalBtn = "নতুন আমল যুক্ত করুন",
        selectProfilesLabel = "কোন কোন ওয়াক্তে যুক্ত হবে নির্বাচন করুন",
        selectAllFivePrayers = "৫ ওয়াক্ত একসাথে",
        selectCategoryForProfile = "বিভাগ নির্বাচন",
        selectAtLeastOneProfileError = "অন্তত একটি ওয়াক্ত নির্বাচন করুন",
        customAmalSavedCountMsg = "নির্বাচিত ওয়াক্তে আমল যুক্ত হয়েছে",
        noCustomAmalsYet = "এখনো কোনো নিজস্ব আমল যুক্ত করা হয়নি",
        simpleFontTitle = "অ্যাপ ও কুরআন ফন্ট",
        simpleFontSub = "ডিফল্ট ফন্ট ব্যবহার করুন অথবা নিজস্ব .ttf/.otf ফন্ট আপলোড করুন",
        defaultSystemFontLabel = "ডিফল্ট অ্যাপ ফন্ট",
        uploadNewFontBtn = "নতুন ফন্ট আপলোড (.ttf / .otf)",
        deleteFontDesc = "ফন্ট মুছুন",
        updateAvailableTitle = "নতুন ভার্সন এসেছে!",
        updateVersionBadgePrefix = "ভার্সন",
        updateDownloadBtn = "আপডেট ডাউনলোড করুন",
        updateLaterBtn = "পরে করব",
        checkUpdatesBtn = "অ্যাপ আপডেট চেক করুন",
        alreadyUpToDateMsg = "আপনি সর্বশেষ ভার্সন ব্যবহার করছেন",
        kanzulImanBadge = "কানযুল ঈমান",
        kanzulImanSubtitle = "আ'লা হযরত ইমাম আহমদ রেযা খান رَحْمَةُ اللّٰهِ تَعَالَى عَلَيْهِ, বঙ্গানুবাদ: মাওলানা আবদুল মান্নান",
        quranByParaTab = "পারা হিসেবে",
        quranBySurahTab = "সূরা হিসেবে",
        quranAvailableBadge = "উপলব্ধ",
        quranComingSoonFull = "শীঘ্রই আসছে",
        quranComingSoonDialogBody = "এই অংশের কানযুল ঈমান অনুবাদ শীঘ্রই যুক্ত করা হবে।",
        quranShanENuzulTitle = "শানে নুযুল",
        quranSurahShanENuzulTitle = "সূরার শানে নুযুল",
        quranReadTafsirBtn = "তাফসীর পড়ুন",
        quranTafsirComingSoonTitle = "তাফসীর (শীঘ্রই আসছে)",
        quranTafsirComingSoonBody = "বাংলা তাফসীরে সিরাতুল জিনানের পরবর্তী পারাগুলো শীঘ্রই যুক্ত করা হবে، إِنْ شَاءَ اللَّهُ।",
        quranPartialSurahNote = "এই সূরার উপলব্ধ পারাসমূহের অংশ যুক্ত হয়েছে। বাকি আয়াতসমূহ পরবর্তী পারাগুলোতে শীঘ্রই যুক্ত হবে।",
        tapToTranslateToggle = "মূল কোরআনে আয়াতে ট্যাপ করে অনুবাদ দেখুন",
        tapToTranslateHint = "চালু করলে ১৫-লাইন কুরআন পড়ার সময় যেকোনো আয়াতে ট্যাপ করলেই কানযুল ঈমান অনুবাদ, শানে নুযুল ও তাফসীর দেখাবে",
        tapAyahHintBanner = "যেকোনো আয়াতে ট্যাপ করে কানযুল ঈমান অনুবাদ দেখুন",
        quranTafsirTitle = "তাফসীর",
        quranSurahTafsirIntroBtn = "সূরার তাফসীর পরিচিতি",
        quranCombinedAyahsPrefix = "আয়াত",
        quranTafsirUrduBadge = "উর্দু তাফসীর",
        quranReadingModeTitle = "কুরআন পড়ার মোড",
        quranReadingModeSlide = "স্লাইড পৃষ্ঠা",
        quranReadingModeScroll = "স্ক্রল মোড",
        quranReadingModeContinuous = "অবিচ্ছিন্ন সূরা",
        shajraCardTitle = "শাজারায়ে আলীয়া কাদেরীয়া",
        shajraCardSubtitle = "সিলসিলায়ে আলীয়া কাদেরীয়ার বরকতময় শাজারা ও দোয়া",
        shajraCoupletsSuffix = "টি শের",
        shajraReadBtn = "পড়ুন",
        shajraNotesTitle = "টীকা ও অর্থ",
        fontBuiltInLabel = "ডিফল্ট ফন্টসমূহ",
        fontCustomLabel = "আপলোডকৃত ফন্ট",
        fontUploadForSlotBtn = "+ নতুন ফন্ট আপলোড (.ttf / .otf)",
        settingsReadingQuranTitle = "কুরআন ও পাঠ সেটিংস",
        settingsReadingQuranSub = "স্লাইড/স্ক্রল মোড, ফন্ট সাইজ ও ট্যাপ অনুবাদ",
        settingsDataSyncTitle = "ডেটা, ব্যাকআপ ও আপডেট",
        settingsDataSyncSub = "ব্যাকআপ সংরক্ষণ, রিস্টোর ও নতুন আপডেট",
        quranPrevPageBtn = "আগের পৃষ্ঠা",
        quranNextPageBtn = "পরের পৃষ্ঠা",
        quranGoToPageTitle = "নির্দিষ্ট পৃষ্ঠায় যান",
        quranGoToPageHint = "পৃষ্ঠা নম্বর লিখুন (১–৬০৪)",
        quranGoBtn = "যান",
        quranStepPrefix = "ধাপ",
        languageHubTitle = "ভাষা ও অনুবাদ নিয়ন্ত্রণ হাব",
        languageHubSub = "অ্যাপের মেনু, কুরআন তরজমা, তাফসীর ও অজিফার ভাষা আলাদাভাবে নির্বাচন করুন",
        appInterfaceLangLabel = "অ্যাপের মূল ইন্টারফেস ভাষা",
        quranTranslationLangLabel = "কুরআন তরজমা ও শানে নুযুলের ভাষা",
        tafsirLangLabel = "তাফসীরে সিরাতুল জিনানের ভাষা",
        tafsirBanglaOption = "বাংলা (১–৩০ পারা)",
        tafsirUrduOption = "اردو (১–৩০ পারা)",
        wazifaLangLabel = "অজিফা, দোয়া ও শাজরাহর ভাষা",
        syncAllLanguagesBtn = "সব অংশে মূল ভাষা প্রয়োগ করুন"
    )

    private val UrduStrings = Strings(
        appTitle = "IR Wazifa Library",
        appSubtitle = "روزمرہ اعمال، قرآن، حدیث اور اسلامی لائبریری",
        navHome = "ہوم",
        navSearchSaved = "تلاش و محفوظ",
        navSettings = "ترتیبات",
        greetingFajr = "السلام علیکم، صبح بخیر",
        greetingZuhr = "السلام علیکم، دوپہر بخیر",
        greetingAsr = "السلام علیکم، سہ پہر بخیر",
        greetingMaghrib = "السلام علیکم، شام بخیر",
        greetingIsha = "السلام علیکم، شب بخیر",
        activeWaqtFajr = "فجر کا وقت",
        activeWaqtZuhr = "ظہر کا وقت",
        activeWaqtAsr = "عصر کا وقت",
        activeWaqtMaghrib = "مغرب کا وقت",
        activeWaqtIsha = "عشاء کا وقت",
        activeWaqtJuma = "جمعۃ المبارک",
        todayCompletedPrefix = "آج مکمل",
        dailyRoutineHeading = "روزمرہ اوراد و اوقات",
        currentWaqtBadge = "موجودہ وقت",
        amalsCountSuffix = "اوراد",
        completedLabel = "مکمل",
        lightModeDesc = "لائٹ تھیم فعال کریں",
        darkModeDesc = "ڈارک تھیم فعال کریں",
        backDesc = "واپس جائیں",
        addAmal = "نیا وظیفہ",
        editAmal = "ترمیم",
        deleteAmal = "حذف کریں",
        guidelinesTitle = "ضروری ہدایات و آداب",
        translationBtn = "ترجمہ",
        virtueBtn = "فضیلت",
        counterBtn = "کاؤنٹر",
        readingFocusBtn = "فوکس ریڈنگ موڈ",
        exitFocusMode = "فوکس موڈ بند کریں",
        markDone = "مکمل نشان زد کریں",
        completedBadge = "مکمل ہو گیا",
        bookmarkAddDesc = "بک مارک کریں",
        bookmarkRemoveDesc = "بک مارک ہٹائیں",
        ayahLabel = "آیت",
        totalAyahsSuffix = "آیات",
        customAmalBadge = "ذاتی وظیفہ",
        tasbihTitle = "سمارٹ تسبیح کاؤنٹر",
        selectTargetPreset = "مطلوبہ تعداد منتخب کریں",
        tapToCount = "گنتی کے لیے ٹیپ کریں",
        targetReached = "ماشاءاللہ! مطلوبہ تعداد مکمل ہو گئی",
        minusOne = "-1 کم کریں",
        reset = "ری سیٹ",
        close = "بند کریں",
        save = "محفوظ کریں",
        cancel = "منسوخ",
        delete = "حذف کریں",
        addCustomAmalTitle = "نیا وظیفہ شامل کریں",
        editCustomAmalTitle = "وظیفہ میں ترمیم کریں",
        selectSectionLabel = "حصہ منتخب کریں",
        amalTitleLabel = "وظیفہ کا عنوان",
        arabicTextLabel = "عربی دعا یا ذکر (اختیاری)",
        translationInputLabel = "ترجمہ",
        virtueInputLabel = "فضیلت یا نوٹ",
        targetCountLabel = "تعداد (مثلاً 1، 3، 11، 33، 100)",
        titleRequiredError = "براہ کرم وظیفہ کا عنوان درج کریں",
        confirmDeleteTitle = "وظیفہ حذف کریں؟",
        confirmDeleteBody = "یہ ذاتی وظیفہ فہرست سے مستقل طور پر حذف ہو جائے گا۔",
        searchPlaceholder = "سورۃ، دعا، وظیفہ یا فضیلت تلاش کریں...",
        tabAllResults = "تمام نتائج",
        tabBookmarks = "محفوظ بک مارکس",
        noResultsFound = "کوئی وظیفہ نہیں ملا",
        noBookmarksYet = "ابھی کوئی بک مارک محفوظ نہیں",
        noBookmarksHint = "کسی بھی وظیفہ کے بک مارک بٹن پر ٹیپ کر کے یہاں فوری رسائی کے لیے محفوظ کریں۔",
        openAmal = "کھولیں",
        clearSearchDesc = "تلاش صاف کریں",
        settingsTitle = "ترتیبات اور کسٹمائزیشن",
        sectionAppearance = "تھیم اور لیکوئڈ گلاس ڈسپلے",
        themeModeLabel = "تھیم موڈ",
        themeLight = "لائٹ",
        themeDark = "ڈارک",
        themeSystem = "سسٹم",
        glassBlurToggle = "لیکوئڈ گلاس ایفیکٹ",
        glassBlurHint = "شفاف شیشے کی تہہ اور روشن کنارے دکھائیں",
        bgAnimToggle = "بیک گراؤنڈ اینیمیشن",
        bgAnimHint = "ہلکی تیرتی ہوئی سیان روشنی کی چمک چالو رکھیں",
        sectionLanguage = "زبان کا انتخاب",
        languageHint = "پوری ایپ کا مینو، ترجمہ اور فضیلت منتخب زبان میں تبدیل ہو جائے گی",
        sectionSizeLayout = "فونٹ سائز اور لے آؤٹ",
        arabicSizeLabel = "عربی فونٹ سائز",
        bodySizeLabel = "ترجمہ اور متن سائز",
        arabicLineHeightLabel = "عربی سطور کا فاصلہ",
        cardDensityLabel = "کارڈ کی گنجائش",
        densityCompact = "مختصر",
        densityStandard = "معیاری",
        densityComfortable = "کشادہ",
        defaultTranslationToggle = "ترجمہ ہمیشہ کھلا رکھیں",
        defaultVirtueToggle = "فضیلت ہمیشہ کھلی رکھیں",
        livePreviewLabel = "لائیو جھلک",
        livePreviewBody = "شروع اللہ کے نام سے جو بڑا مہربان نہایت رحم والا ہے۔",
        resetSizesBtn = "ڈیفالٹ سائز بحال کریں",
        sectionFontManager = "فونٹ مینیجر (4 زبانیں)",
        openFontManager = "فونٹ منتخب یا اپ لوڈ کریں",
        fontManagerSubtitle = "عربی، بنگلہ، انگریزی اور اردو کے الگ فونٹ یا ذاتی .ttf/.otf فائل شامل کریں",
        fontSlotArabic = "عربی فونٹ",
        fontSlotBangla = "بنگلہ فونٹ",
        fontSlotEnglish = "انگریزی فونٹ",
        fontSlotUrdu = "اردو فونٹ",
        uploadCustomFont = "ڈیوائس سے فونٹ اپ لوڈ کریں (.ttf/.otf)",
        customFontActivePrefix = "ذاتی فونٹ:",
        resetFontDefault = "ڈیفالٹ فونٹ",
        fontImportSuccess = "نیا فونٹ کامیابی سے شامل ہو گیا",
        fontImportError = "فونٹ فائل لوڈ نہیں ہو سکی۔ درست .ttf یا .otf فائل منتخب کریں۔",
        sectionTasbihBackup = "تسبیح، معمول اور بیک اپ",
        hapticToggle = "ہپٹک وائبریشن",
        hapticHint = "تسبیح کی ہر گنتی پر ہلکا ارتعاش محسوس کریں",
        autoResetModeLabel = "روزانہ خودکار ری سیٹ",
        resetMidnight = "نصف شب",
        resetFajr = "فجر پر",
        resetManual = "دستی",
        resetTodayBtn = "آج کی تمام پیش رفت ری سیٹ کریں",
        confirmResetTodayTitle = "آج کی پیش رفت ری سیٹ کریں؟",
        confirmResetTodayBody = "آج کے تمام مکمل نشان اور تسبیح کی گنتی صفر ہو جائے گی۔ آپ کے ذاتی وظائف اور بک مارکس محفوظ رہیں گے۔",
        progressResetDone = "آج کی پیش رفت کامیابی سے ری سیٹ ہو گئی",
        exportBackupBtn = "بیک اپ ایکسپورٹ (.json)",
        importBackupBtn = "بیک اپ بحال کریں (.json)",
        backupExportSuccess = "بیک اپ فائل کامیابی سے محفوظ ہو گئی",
        backupImportSuccess = "بیک اپ کامیابی سے بحال ہو گیا",
        backupError = "بیک اپ کے عمل میں خرابی پیش آئی",
        decreaseFontDesc = "فونٹ چھوٹا کریں",
        increaseFontDesc = "فونٹ بڑا کریں",
        showTranslationInFocus = "ترجمہ دکھائیں",
        amalsCompletedShort = "مکمل",
        sectionAbout = "ایپ کے بارے میں",
        aboutOfflineBadge = "100% آف لائن",
        aboutDescription = "روزمرہ اعمال، القرآن، حدیث شریف، ۲ڈی نماز-وضو-غسل گائیڈ اور اہلِ سنت و جماعت کی مستند اسلامی لائبریری کا مکمل سہ لسانی ساتھی۔",
        keepAwakeToggle = "پڑھتے وقت اسکرین آن رکھیں",
        keepAwakeHint = "طویل سورتوں یا تسبیح کے دوران موبائل کی اسکرین بند نہیں ہو گی",
        fullScreenCounterBtn = "فل اسکرین کاؤنٹر",
        fullScreenCounterHint = "گننے کے لیے ٹیپ کریں، مکمل ہونے پر لمبی وائبریشن ہو گی",
        exitFullScreenCounter = "عام موڈ پر واپس جائیں",
        expandSurahBtn = "یہیں تمام آیات دیکھیں",
        collapseSurahBtn = "آیات چھپائیں",
        focusTapToToggleBars = "بٹن چھپانے یا دکھانے کے لیے ٹیپ کریں",
        hideBarsDesc = "کنٹرول بار چھپائیں",
        showBarsDesc = "کنٹرول بار دکھائیں",
        navQuran = "قرآن",
        quranTitle = "القرآن الکریم",
        quranSubtitle = "15 سطری حفاظی مصحف (30 پارے)",
        quranTabPara = "پارہ (1–30)",
        quranTabSurah = "سورۃ (1–114)",
        quranTabTranslation = "ترجمہ کے ساتھ پڑھیں",
        quranContinueReading = "جہاں سے چھوڑا تھا",
        quranNoLastRead = "ابھی تلاوت شروع نہیں کی گئی",
        quranSavedBookmarks = "قرآن بک مارکس",
        quranParaPrefix = "پارہ",
        quranPagePrefix = "صفحہ",
        quranMakki = "مکی",
        quranMadani = "مدنی",
        quranComingSoonBadge = "جلد آ رہا ہے",
        quranComingSoonTitle = "کنز الایمان: ترجمہ کے ساتھ قرآن",
        quranComingSoonBody = "مکمل 30 پارے اور 114 سورتیں کنز الایمان ترجمہ اور شانِ نزول کے ساتھ 100% آف لائن دستیاب ہیں۔",
        quranSyncTranslationsBtn = "نئے تراجم چیک کریں",
        quranSyncDoneZero = "ابھی کوئی نیا ترجمہ دستیاب نہیں",
        quranSyncDoneCount = "پاروں کے تراجم محفوظ ہو گئے",
        quranBookmarkSavedMsg = "قرآن بک مارک محفوظ ہو گیا",
        quranBookmarkRemovedMsg = "قرآن بک مارک ہٹا دیا گیا",
        quranMushafMode = "15 سطری مصحف",
        quranAyahMode = "آیات و ترجمہ",
        quranTranslationNotReady = "اس پارے کا ترجمہ جلد آ رہا ہے۔",
        settingsCustomAmalTitle = "ذاتی وظیفہ شامل کریں",
        settingsCustomAmalSub = "ایک یا پانچوں اوقات میں وظیفہ شامل کریں",
        addMultiCategoryAmalBtn = "نیا وظیفہ شامل کریں",
        selectProfilesLabel = "مطلوبہ اوقات منتخب کریں",
        selectAllFivePrayers = "پانچوں نمازیں",
        selectCategoryForProfile = "حصہ منتخب کریں",
        selectAtLeastOneProfileError = "کم از کم ایک وقت منتخب کریں",
        customAmalSavedCountMsg = "منتخب اوقات میں وظیفہ شامل ہو گیا",
        noCustomAmalsYet = "ابھی کوئی ذاتی وظیفہ شامل نہیں کیا گیا",
        simpleFontTitle = "ایپ اور قرآن فونٹ",
        simpleFontSub = "ڈیفالٹ فونٹ یا اپنا .ttf/.otf فونٹ اپ لوڈ کریں",
        defaultSystemFontLabel = "ڈیفالٹ ایپ فونٹ",
        uploadNewFontBtn = "نیا فونٹ اپ لوڈ کریں (.ttf / .otf)",
        deleteFontDesc = "فونٹ حذف کریں",
        updateAvailableTitle = "نیا ورژن دستیاب ہے!",
        updateVersionBadgePrefix = "ورژن",
        updateDownloadBtn = "اپڈیٹ ڈاؤن لوڈ کریں",
        updateLaterBtn = "بعد میں",
        checkUpdatesBtn = "ایپ اپڈیٹ چیک کریں",
        alreadyUpToDateMsg = "آپ تازہ ترین ورژن استعمال کر رہے ہیں",
        kanzulImanBadge = "کنز الایمان",
        kanzulImanSubtitle = "امام احمد رضا خان رحمۃ اللہ علیہ، خزائن العرفان",
        quranByParaTab = "پارہ کے حساب سے",
        quranBySurahTab = "سورۃ کے حساب سے",
        quranAvailableBadge = "دستیاب",
        quranComingSoonFull = "جلد آ رہا ہے",
        quranComingSoonDialogBody = "اس حصے کا کنز الایمان ترجمہ جلد شامل کیا جائے گا۔",
        quranShanENuzulTitle = "شانِ نزول",
        quranSurahShanENuzulTitle = "سورۃ کا شانِ نزول",
        quranReadTafsirBtn = "تفسیر پڑھیں",
        quranTafsirComingSoonTitle = "تفسیر (جلد آ رہا ہے)",
        quranTafsirComingSoonBody = "تفسیر صراط الجنان کے مزید حصے ان شاء اللہ جلد شامل کیے جائیں گے۔",
        quranPartialSurahNote = "اس سورۃ کا دستیاب پاروں کا حصہ ابھی موجود ہے۔ باقی آیات اگلے پاروں میں جلد آ رہی ہیں۔",
        tapToTranslateToggle = "اصل قرآن میں آیت پر ٹیپ کر کے ترجمہ دیکھیں",
        tapToTranslateHint = "آن کرنے پر 15 سطری قرآن پڑھتے وقت کسی بھی آیت پر ٹیپ کرنے سے کنز الایمان ترجمہ، شانِ نزول اور تفسیر نظر آئے گی",
        tapAyahHintBanner = "کنز الایمان ترجمہ دیکھنے کے لیے کسی بھی آیت پر ٹیپ کریں",
        quranTafsirTitle = "تفسیر",
        quranSurahTafsirIntroBtn = "سورۃ کا تعارف",
        quranCombinedAyahsPrefix = "آیات",
        quranTafsirUrduBadge = "اردو تفسیر",
        quranReadingModeTitle = "قرآن پڑھنے کا انداز",
        quranReadingModeSlide = "صفحہ سلائیڈ",
        quranReadingModeScroll = "اسکرول موڈ",
        quranReadingModeContinuous = "مسلسل سورۃ",
        shajraCardTitle = "شجرۂ عالیہ قادریہ",
        shajraCardSubtitle = "سلسلۂ عالیہ قادریہ کا بابرکت شجرہ و دعا",
        shajraCoupletsSuffix = "اشعار",
        shajraReadBtn = "پڑھیں",
        shajraNotesTitle = "تشریح و حاشیہ",
        fontBuiltInLabel = "بلٹ اِن فونٹس",
        fontCustomLabel = "اپ لوڈ کردہ فونٹس",
        fontUploadForSlotBtn = "+ نیا فونٹ اپ لوڈ کریں (.ttf / .otf)",
        settingsReadingQuranTitle = "قرآن اور مطالعہ کی ترتیبات",
        settingsReadingQuranSub = "سلائیڈ/اسکرول موڈ، فونٹ سائز اور ٹیپ ترجمہ",
        settingsDataSyncTitle = "ڈیٹا، بیک اپ اور اپڈیٹ",
        settingsDataSyncSub = "بیک اپ محفوظ کریں، بحال کریں اور اپڈیٹ چیک کریں",
        quranPrevPageBtn = "پچھلا صفحہ",
        quranNextPageBtn = "اگلا صفحہ",
        quranGoToPageTitle = "مطلوبہ صفحے پر جائیں",
        quranGoToPageHint = "صفحہ نمبر درج کریں (1–604)",
        quranGoBtn = "جائیں",
        quranStepPrefix = "مرحلہ",
        languageHubTitle = "زبان اور ترجمہ کنٹرول ہب",
        languageHubSub = "ایپ مینو، قرآن ترجمہ، تفسیر اور وظائف کی زبان الگ الگ منتخب کریں",
        appInterfaceLangLabel = "ایپ انٹرفیس کی زبان",
        quranTranslationLangLabel = "قرآن ترجمہ اور شانِ نزول کی زبان",
        tafsirLangLabel = "تفسیر صراط الجنان کی زبان",
        tafsirBanglaOption = "বাংলা (1–30 پارہ)",
        tafsirUrduOption = "اردو (1–30 پارہ)",
        wazifaLangLabel = "وظائف، دعا اور شجرہ کی زبان",
        syncAllLanguagesBtn = "تمام حصوں پر مرکزی زبان لاگو کریں"
    )

    private val EnglishStrings = Strings(
        appTitle = "IR Wazifa Library",
        appSubtitle = "Daily Amals, Quran, Hadith & Islamic Library",
        navHome = "Home",
        navSearchSaved = "Search & Saved",
        navSettings = "Settings",
        greetingFajr = "Assalamu Alaikum, Good Morning",
        greetingZuhr = "Assalamu Alaikum, Good Afternoon",
        greetingAsr = "Assalamu Alaikum, Good Afternoon",
        greetingMaghrib = "Assalamu Alaikum, Good Evening",
        greetingIsha = "Assalamu Alaikum, Blessed Night",
        activeWaqtFajr = "Fajr Waqt",
        activeWaqtZuhr = "Zuhr Waqt",
        activeWaqtAsr = "Asr Waqt",
        activeWaqtMaghrib = "Maghrib Waqt",
        activeWaqtIsha = "Isha Waqt",
        activeWaqtJuma = "Blessed Jumu'ah",
        todayCompletedPrefix = "Completed Today",
        dailyRoutineHeading = "Daily Waqt & Awrad",
        currentWaqtBadge = "Active Waqt",
        amalsCountSuffix = "Amals",
        completedLabel = "Completed",
        lightModeDesc = "Switch to light mode",
        darkModeDesc = "Switch to dark mode",
        backDesc = "Go back",
        addAmal = "Add Amal",
        editAmal = "Edit",
        deleteAmal = "Delete",
        guidelinesTitle = "Essential Guidelines & Etiquettes",
        translationBtn = "Translation",
        virtueBtn = "Virtue",
        counterBtn = "Counter",
        readingFocusBtn = "Reading Focus Mode",
        exitFocusMode = "Exit Focus Mode",
        markDone = "Mark Complete",
        completedBadge = "Completed",
        bookmarkAddDesc = "Bookmark amal",
        bookmarkRemoveDesc = "Remove bookmark",
        ayahLabel = "Ayah",
        totalAyahsSuffix = "Ayahs",
        customAmalBadge = "Custom Amal",
        tasbihTitle = "Smart Tasbih Counter",
        selectTargetPreset = "Select Count Target",
        tapToCount = "Tap anywhere here to count",
        targetReached = "MashaAllah! Target Completed",
        minusOne = "-1 Undo",
        reset = "Reset",
        close = "Close",
        save = "Save",
        cancel = "Cancel",
        delete = "Delete",
        addCustomAmalTitle = "Add Custom Amal",
        editCustomAmalTitle = "Edit Custom Amal",
        selectSectionLabel = "Select Section",
        amalTitleLabel = "Amal Title",
        arabicTextLabel = "Arabic Dua or Dhikr (optional)",
        translationInputLabel = "Translation",
        virtueInputLabel = "Virtue or Notes",
        targetCountLabel = "Target Count (e.g., 1, 3, 11, 33, 100)",
        titleRequiredError = "Please enter an amal title",
        confirmDeleteTitle = "Delete Custom Amal?",
        confirmDeleteBody = "This custom entry will be permanently removed from your profile.",
        searchPlaceholder = "Search Surahs, Duas, Wazaaif, or virtues...",
        tabAllResults = "All Results",
        tabBookmarks = "Saved Bookmarks",
        noResultsFound = "No matching amals found",
        noBookmarksYet = "No saved bookmarks yet",
        noBookmarksHint = "Tap the bookmark icon on any amal card to keep it handy here.",
        openAmal = "Open",
        clearSearchDesc = "Clear search",
        settingsTitle = "Settings & Customization",
        sectionAppearance = "Theme & Liquid Glass Display",
        themeModeLabel = "Theme Mode",
        themeLight = "Light",
        themeDark = "Dark",
        themeSystem = "System",
        glassBlurToggle = "Liquid Glass Effect",
        glassBlurHint = "Translucent crystal glass cards with specular edges",
        bgAnimToggle = "Ambient Background Motion",
        bgAnimHint = "Slow floating cyan and sky-blue glow orbs",
        sectionLanguage = "Language",
        languageHint = "Every menu, heading, translation, and virtue adapts completely",
        sectionSizeLayout = "Size & Layout Controls",
        arabicSizeLabel = "Arabic Font Size",
        bodySizeLabel = "Body & Translation Size",
        arabicLineHeightLabel = "Arabic Line Spacing",
        cardDensityLabel = "Card Density",
        densityCompact = "Compact",
        densityStandard = "Standard",
        densityComfortable = "Comfortable",
        defaultTranslationToggle = "Open Translation by Default",
        defaultVirtueToggle = "Open Virtue by Default",
        livePreviewLabel = "Live Preview",
        livePreviewBody = "In the name of Allah, the Most Gracious, the Most Merciful.",
        resetSizesBtn = "Reset Sizes to Default",
        sectionFontManager = "Font Manager (4 Languages)",
        openFontManager = "Choose & Upload Fonts",
        fontManagerSubtitle = "Pick built-in fonts or import .ttf/.otf files for Arabic, Bangla, English & Urdu",
        fontSlotArabic = "Arabic Font",
        fontSlotBangla = "Bangla Font",
        fontSlotEnglish = "English Font",
        fontSlotUrdu = "Urdu Font",
        uploadCustomFont = "Import Device Font (.ttf/.otf)",
        customFontActivePrefix = "Custom Font:",
        resetFontDefault = "Default Font",
        fontImportSuccess = "Custom font applied successfully",
        fontImportError = "Could not load font file. Please select a valid .ttf or .otf file.",
        sectionTasbihBackup = "Tasbih, Routine & Backup",
        hapticToggle = "Haptic Vibration",
        hapticHint = "Subtle tactile feedback on every Tasbih count",
        autoResetModeLabel = "Daily Progress Auto-Reset",
        resetMidnight = "Midnight",
        resetFajr = "At Fajr",
        resetManual = "Manual",
        resetTodayBtn = "Reset Today's Progress",
        confirmResetTodayTitle = "Reset Today's Progress?",
        confirmResetTodayBody = "All checkmarks and Tasbih counts for today will be cleared. Your custom amals and bookmarks remain safe.",
        progressResetDone = "Today's progress has been reset",
        exportBackupBtn = "Export Backup (.json)",
        importBackupBtn = "Restore Backup (.json)",
        backupExportSuccess = "Backup saved successfully",
        backupImportSuccess = "Backup restored successfully",
        backupError = "Backup operation failed",
        decreaseFontDesc = "Decrease font size",
        increaseFontDesc = "Increase font size",
        showTranslationInFocus = "Show Translation",
        amalsCompletedShort = "done",
        sectionAbout = "About",
        aboutOfflineBadge = "100% Offline",
        aboutDescription = "Complete trilingual companion for daily Amals, Al-Quran, Hadith, 2D Salah/Wudu/Ghusl guides, and an authentic Ahl-e-Sunnat Islamic library.",
        keepAwakeToggle = "Keep Screen Awake",
        keepAwakeHint = "Prevent screen sleep while reading long Surahs or counting Tasbih",
        fullScreenCounterBtn = "Full-Screen Counter",
        fullScreenCounterHint = "Tap the circle to count, long vibration on completion",
        exitFullScreenCounter = "Exit Full-Screen",
        expandSurahBtn = "Show All Ayahs",
        collapseSurahBtn = "Hide Ayahs",
        focusTapToToggleBars = "Tap reading area to toggle controls",
        hideBarsDesc = "Hide reading controls",
        showBarsDesc = "Show reading controls",
        navQuran = "Quran",
        quranTitle = "Al-Quran Al-Kareem",
        quranSubtitle = "15-Line Hafizi Mushaf (30 Juz)",
        quranTabPara = "Para (1–30)",
        quranTabSurah = "Surah (1–114)",
        quranTabTranslation = "Read with Translation",
        quranContinueReading = "Continue Reading",
        quranNoLastRead = "No reading history yet",
        quranSavedBookmarks = "Quran Bookmarks",
        quranParaPrefix = "Para",
        quranPagePrefix = "Page",
        quranMakki = "Makki",
        quranMadani = "Madani",
        quranComingSoonBadge = "Coming Soon",
        quranComingSoonTitle = "Kanz-ul-Iman: Quran with Translation",
        quranComingSoonBody = "All 30 Paras and 114 Surahs with Kanz-ul-Iman translations and Shan-e-Nuzul bundled offline.",
        quranSyncTranslationsBtn = "Check New Translations",
        quranSyncDoneZero = "All translations up to date",
        quranSyncDoneCount = "Para translation(s) synced offline",
        quranBookmarkSavedMsg = "Quran bookmark saved",
        quranBookmarkRemovedMsg = "Quran bookmark removed",
        quranMushafMode = "15-Line Mushaf",
        quranAyahMode = "Ayah & Translation",
        quranTranslationNotReady = "Translation for this Para is Coming Soon.",
        settingsCustomAmalTitle = "Add & Manage Custom Amals",
        settingsCustomAmalSub = "Add one Amal to selected prayer Waqts",
        addMultiCategoryAmalBtn = "Add Custom Amal",
        selectProfilesLabel = "Select Prayer Profiles",
        selectAllFivePrayers = "All 5 Prayers",
        selectCategoryForProfile = "Category",
        selectAtLeastOneProfileError = "Select at least one prayer profile",
        customAmalSavedCountMsg = "Custom Amal added to selected profiles",
        noCustomAmalsYet = "No custom Amals added yet",
        simpleFontTitle = "App & Quran Font",
        simpleFontSub = "Choose built-in or custom .ttf/.otf fonts",
        defaultSystemFontLabel = "Default App Font",
        uploadNewFontBtn = "Upload Custom Font (.ttf / .otf)",
        deleteFontDesc = "Delete font",
        updateAvailableTitle = "New Update Available!",
        updateVersionBadgePrefix = "Version",
        updateDownloadBtn = "Download Update",
        updateLaterBtn = "Later",
        checkUpdatesBtn = "Check for Updates",
        alreadyUpToDateMsg = "You are on the latest version",
        kanzulImanBadge = "Kanz-ul-Iman",
        kanzulImanSubtitle = "Imam Ahmad Raza Khan (RA), English: Mufti Abdun Nabi Hamidi",
        quranByParaTab = "By Para",
        quranBySurahTab = "By Surah",
        quranAvailableBadge = "Available",
        quranComingSoonFull = "Coming Soon",
        quranComingSoonDialogBody = "Kanz-ul-Iman translation for this section is coming soon.",
        quranShanENuzulTitle = "Shan-e-Nuzul",
        quranSurahShanENuzulTitle = "Shan-e-Nuzul (Surah)",
        quranReadTafsirBtn = "Read Tafsir",
        quranTafsirComingSoonTitle = "Tafsir (Coming Soon)",
        quranTafsirComingSoonBody = "Detailed Tafsir based on Khazain-ul-Irfan will be added soon, InshaAllah.",
        quranPartialSurahNote = "Currently synced verses of this Surah are available above. Remaining verses in later Paras are Coming Soon.",
        tapToTranslateToggle = "Tap Ayah in Main Quran for Translation",
        tapToTranslateHint = "When enabled, tapping any Ayah in the 15-line Quran shows its Kanz-ul-Iman translation & Shan-e-Nuzul",
        tapAyahHintBanner = "Tap any Ayah to view Kanz-ul-Iman translation",
        quranTafsirTitle = "Tafsir",
        quranSurahTafsirIntroBtn = "Surah Tafsir Intro",
        quranCombinedAyahsPrefix = "Ayahs",
        quranTafsirUrduBadge = "Urdu Tafsir",
        quranReadingModeTitle = "Quran Reading Mode",
        quranReadingModeSlide = "Page Slide",
        quranReadingModeScroll = "Vertical Scroll",
        quranReadingModeContinuous = "Continuous Surah",
        shajraCardTitle = "Shajra-e-Aaliya Qadiriya",
        shajraCardSubtitle = "Blessed Spiritual Lineage & Supplication of Silsila-e-Qadiriya",
        shajraCoupletsSuffix = "Couplets",
        shajraReadBtn = "Read",
        shajraNotesTitle = "Notes & Meanings",
        fontBuiltInLabel = "Built-in Fonts",
        fontCustomLabel = "Uploaded Fonts",
        fontUploadForSlotBtn = "+ Upload Font (.ttf / .otf)",
        settingsReadingQuranTitle = "Quran & Reading",
        settingsReadingQuranSub = "Slide/Scroll mode, font sizes & tap translation",
        settingsDataSyncTitle = "Data, Sync & Updates",
        settingsDataSyncSub = "Backup, restore, sync content & check updates",
        quranPrevPageBtn = "Previous",
        quranNextPageBtn = "Next",
        quranGoToPageTitle = "Go to Page",
        quranGoToPageHint = "Enter page number (1–604)",
        quranGoBtn = "Go",
        quranStepPrefix = "Step",
        languageHubTitle = "Language & Translation Control Hub",
        languageHubSub = "Independently choose languages for App UI, Quran Translation, Tafsir & Wazifa",
        appInterfaceLangLabel = "App Interface Language",
        quranTranslationLangLabel = "Quran Translation & Shan-e-Nuzul Language",
        tafsirLangLabel = "Tafsir Sirat-ul-Jinan Language",
        tafsirBanglaOption = "বাংলা (Para 1–30)",
        tafsirUrduOption = "اردو (Para 1–30)",
        wazifaLangLabel = "Wazifa, Dua & Shajrah Language",
        syncAllLanguagesBtn = "Apply Interface Language to All"
    )
}

fun formatDigits(value: Int, language: AppLanguage): String = formatDigits(value.toString(), language)

fun formatDigits(text: String, language: AppLanguage): String {
    return when (language) {
        AppLanguage.BANGLA -> text.map { ch ->
            if (ch in '0'..'9') ('০'.code + (ch - '0')).toChar() else ch
        }.joinToString("")
        AppLanguage.URDU -> text.map { ch ->
            if (ch in '0'..'9') ('۰'.code + (ch - '0')).toChar() else ch
        }.joinToString("")
        AppLanguage.ENGLISH -> text
    }
}

fun detectCurrentWaqt(calendar: Calendar = Calendar.getInstance()): String {
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)
    val totalMin = hour * 60 + minute
    return when {
        totalMin in (4 * 60)..(11 * 60 + 59) -> "fajr"
        totalMin in (12 * 60)..(15 * 60 + 44) -> "zuhr"
        totalMin in (15 * 60 + 45)..(17 * 60 + 59) -> "asr"
        totalMin in (18 * 60)..(19 * 60 + 29) -> "maghrib"
        else -> "isha"
    }
}

fun isFriday(calendar: Calendar = Calendar.getInstance()): Boolean {
    return calendar.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
}

fun formatLocalizedTime(calendar: Calendar, language: AppLanguage): String {
    val hour24 = calendar.get(Calendar.HOUR_OF_DAY)
    val minute = calendar.get(Calendar.MINUTE)
    val isPm = hour24 >= 12
    val hour12 = when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
    }
    val rawTime = "%d:%02d".format(hour12, minute)
    val localized = formatDigits(rawTime, language)
    val period = when (language) {
        AppLanguage.BANGLA -> when {
            hour24 in 4..11 -> "সকাল"
            hour24 in 12..15 -> "দুপুর"
            hour24 in 16..17 -> "বিকাল"
            hour24 in 18..19 -> "সন্ধ্যা"
            else -> "রাত"
        }
        AppLanguage.URDU -> if (isPm) "شام/رات" else "صبح"
        AppLanguage.ENGLISH -> if (isPm) "PM" else "AM"
    }
    return when (language) {
        AppLanguage.BANGLA -> "$period $localized"
        AppLanguage.URDU -> "$localized $period"
        AppLanguage.ENGLISH -> "$localized $period"
    }
}
