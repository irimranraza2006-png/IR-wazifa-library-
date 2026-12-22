package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.AppLanguage
import com.example.data.model.UserGenderMode
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import kotlinx.coroutines.launch

enum class FiqhLibraryPanel(
    val titleBn: String,
    val titleUr: String,
    val titleEn: String,
    val descBn: String,
    val descUr: String,
    val descEn: String,
    val icon: ImageVector,
    val maleAccent: Color,
    val femaleAccent: Color,
    val isGenderSpecific: Boolean
) {
    GHUSL(
        titleBn = "গোসল",
        titleUr = "غسل",
        titleEn = "Ghusl",
        descBn = "ফরয গোসল ও পানি পৌঁছানোর পূর্ণ নিয়ম",
        descUr = "غسل کے فرائض اور پانی پہنچانے کا مکمل طریقہ",
        descEn = "Fard acts & key water-reach zones",
        icon = Icons.Filled.WaterDrop,
        maleAccent = Color(0xFF0284C7),
        femaleAccent = Color(0xFFDB2777),
        isGenderSpecific = true
    ),
    WUDU(
        titleBn = "ওযু",
        titleUr = "وضو",
        titleEn = "Wudu",
        descBn = "৪ ফরয সীমানা ও শুকনো স্থানের সতর্কতা",
        descUr = "وضو کے ۴ فرائض اور خشک جگہوں کی احتیاط",
        descEn = "4 Fard boundaries & common dry spots",
        icon = Icons.Filled.Spa,
        maleAccent = Color(0xFF0891B2),
        femaleAccent = Color(0xFF0D9488),
        isGenderSpecific = false
    ),
    SALAH(
        titleBn = "নামায",
        titleUr = "نماز",
        titleEn = "Salah",
        descBn = "তাকবীর থেকে সালাম পর্যন্ত চিত্রসহ ভঙ্গি",
        descUr = "تکبیر سے سلام تک تصویری ارکان و طریقہ",
        descEn = "Complete posture guide Takbir to Salam",
        icon = Icons.Filled.Mosque,
        maleAccent = Color(0xFF059669),
        femaleAccent = Color(0xFFBE185D),
        isGenderSpecific = true
    ),
    TAYAMMUM_MASAH(
        titleBn = "তায়াম্মুম ও মাসাহ",
        titleUr = "تیمم اور مسح",
        titleEn = "Tayammum & Masah",
        descBn = "মাটি দিয়ে তায়াম্মুম, মোজা ও ব্যান্ডেজে মাসাহ",
        descUr = "پاک مٹی سے تیمم، موزوں اور پٹی پر مسح",
        descEn = "Dry ablution & wiping socks/bandages",
        icon = Icons.Filled.Landscape,
        maleAccent = Color(0xFFB45309),
        femaleAccent = Color(0xFFD97706),
        isGenderSpecific = false
    ),
    DIFFERENCES_WITR(
        titleBn = "পার্থক্য, বিতর ও সাহু",
        titleUr = "فرق، وتر اور سہو",
        titleEn = "Differences, Witr & Sahw",
        descBn = "পুরুষ-মহিলার পার্থক্য, কুনুত ও সিজদায়ে সাহু",
        descUr = "مرد و عورت کا فرق، قنوت اور سجدہ سہو",
        descEn = "Male vs female, Witr & Sajdah Sahw",
        icon = Icons.Filled.AutoAwesome,
        maleAccent = Color(0xFF6D28D9),
        femaleAccent = Color(0xFF9333EA),
        isGenderSpecific = false
    ),
    ROZA_SUN(
        titleBn = "রোযা ও নিষিদ্ধ সময়",
        titleUr = "روزہ اور مکروہ اوقات",
        titleEn = "Fasting & Makruh Times",
        descBn = "সাহরি-ইফতার সময়রেখা ও সূর্যের ৩ নিষিদ্ধ সময়",
        descUr = "سحر و افطار ٹائم لائن اور ممنوع اوقات",
        descEn = "Roza timeline, rulings & forbidden times",
        icon = Icons.Filled.WbSunny,
        maleAccent = Color(0xFFC2410C),
        femaleAccent = Color(0xFFEA580C),
        isGenderSpecific = false
    );

    fun title(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> titleUr
        AppLanguage.ENGLISH -> titleEn
        AppLanguage.BANGLA -> titleBn
    }

    fun description(lang: AppLanguage): String = when (lang) {
        AppLanguage.URDU -> descUr
        AppLanguage.ENGLISH -> descEn
        AppLanguage.BANGLA -> descBn
    }

    fun accent(gender: UserGenderMode): Color =
        if (gender == UserGenderMode.FEMALE) femaleAccent else maleAccent

    fun cardIdsFor(gender: UserGenderMode): List<String> = when (this) {
        GHUSL -> if (gender == UserGenderMode.FEMALE) {
            listOf("ghusl_fard_3", "ghusl_female_zones")
        } else {
            listOf("ghusl_fard_3", "ghusl_male_zones")
        }
        WUDU -> listOf("wudu_fard_zones", "wudu_dry_spots")
        SALAH -> if (gender == UserGenderMode.FEMALE) {
            listOf(
                "female_takbir_qiyam",
                "female_ruku",
                "female_sajdah",
                "female_qadah",
                "sajdah_toes",
                "tashahhud_finger",
                "salam_turning"
            )
        } else {
            listOf(
                "male_takbir",
                "male_feet_qiyam",
                "male_hands_clasp",
                "male_ruku",
                "male_sajdah",
                "sajdah_toes",
                "male_qadah",
                "tashahhud_finger",
                "hands_detail",
                "salam_turning"
            )
        }
        TAYAMMUM_MASAH -> listOf("tayammum_steps", "masah_khuff")
        DIFFERENCES_WITR -> listOf("male_vs_female", "witr_sahw")
        ROZA_SUN -> listOf("roza_timeline", "roza_rulings", "namaz_forbidden_sun")
    }

    fun linkedTopicsFor(gender: UserGenderMode): List<VisualGuideTopic> = when (this) {
        GHUSL -> listOf(VisualGuideTopic.GHUSL)
        WUDU -> listOf(VisualGuideTopic.WUDU)
        SALAH -> listOf(
            if (gender == UserGenderMode.FEMALE) VisualGuideTopic.NAMAZ_FEMALE
            else VisualGuideTopic.NAMAZ_MALE
        )
        TAYAMMUM_MASAH -> listOf(VisualGuideTopic.TAYAMMUM, VisualGuideTopic.MASAH)
        DIFFERENCES_WITR -> listOf(VisualGuideTopic.SAJDAH_SAHW_WITR)
        ROZA_SUN -> emptyList()
    }
}

@Composable
internal fun FiqhLibraryHubDialogContent(
    initialGender: UserGenderMode,
    onDismiss: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    var activePanel by remember { mutableStateOf<FiqhLibraryPanel?>(null) }
    var zoomedCard by remember { mutableStateOf<FiqhGuideCard?>(null) }

    val cardsById = remember { FiqhGuideCatalog.allCards.associateBy { it.id } }
    val panels = remember { FiqhLibraryPanel.entries }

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
                activePanel != null -> activePanel = null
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
                // Top Header Bar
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
                            onClick = {
                                if (activePanel != null) activePanel = null else onDismiss()
                            },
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
                                    imageVector = activePanel?.icon ?: Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = activePanel?.accent(initialGender) ?: colors.primaryAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (activePanel != null) {
                                        activePanel!!.title(lang)
                                    } else {
                                        when (lang) {
                                            AppLanguage.URDU -> "۲ڈی فقہ و نماز لائبریری"
                                            AppLanguage.ENGLISH -> "2D Fiqh & Salah Library"
                                            else -> "২ডি ফিকহ ও নামায লাইব্রেরি"
                                        }
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.titleText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = if (activePanel != null) {
                                    val base = when (lang) {
                                        AppLanguage.URDU -> "۲ڈی کتاب"
                                        AppLanguage.ENGLISH -> "2D Kitab"
                                        else -> "২ডি কিতাব"
                                    }
                                    "$base › ${activePanel!!.title(lang)}"
                                } else {
                                    val edition = genderEditionLabel(initialGender, lang)
                                    when (lang) {
                                        AppLanguage.URDU -> "$edition • اردو تفصیلات"
                                        AppLanguage.ENGLISH -> "$edition • English Guide"
                                        else -> "$edition • বাংলা ব্যাখ্যা"
                                    }
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = activePanel?.accent(initialGender) ?: colors.secondaryAccent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = (if (initialGender == UserGenderMode.FEMALE) Color(0xFFDB2777) else Color(0xFF0284C7))
                                .copy(alpha = if (colors.isDark) 0.24f else 0.12f),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text(
                                text = when {
                                    initialGender == UserGenderMode.FEMALE && lang == AppLanguage.URDU -> "خواتین"
                                    initialGender == UserGenderMode.FEMALE && lang == AppLanguage.ENGLISH -> "Women"
                                    initialGender == UserGenderMode.FEMALE -> "মহিলা"
                                    lang == AppLanguage.URDU -> "مرد"
                                    lang == AppLanguage.ENGLISH -> "Men"
                                    else -> "পুরুষ"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (initialGender == UserGenderMode.FEMALE) {
                                    if (colors.isDark) Color(0xFFF472B6) else Color(0xFFBE185D)
                                } else {
                                    if (colors.isDark) Color(0xFF38BDF8) else Color(0xFF0369A1)
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                if (activePanel == null) {
                    FiqhLibraryPanelGrid(
                        panels = panels,
                        gender = initialGender,
                        lang = lang,
                        onSelectPanel = { activePanel = it }
                    )
                } else {
                    val panel = activePanel!!
                    val panelCards = remember(panel, initialGender) {
                        panel.cardIdsFor(initialGender).mapNotNull { cardsById[it] }
                    }
                    val panelIndex = panels.indexOf(panel)
                    val nextPanel = if (panelIndex in 0 until panels.lastIndex) panels[panelIndex + 1] else panels.first()
                    FiqhArticlePage(
                        panel = panel,
                        cards = panelCards,
                        gender = initialGender,
                        lang = lang,
                        nextPanel = nextPanel,
                        onZoomCard = { zoomedCard = it },
                        onOpenNextPanel = { activePanel = nextPanel },
                        onBackToLibrary = { activePanel = null }
                    )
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
}

@Composable
private fun FiqhLibraryPanelGrid(
    panels: List<FiqhLibraryPanel>,
    gender: UserGenderMode,
    lang: AppLanguage,
    onSelectPanel: (FiqhLibraryPanel) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val pairedPanels = remember(panels) { panels.chunked(2) }
    val heroAccent = if (gender == UserGenderMode.FEMALE) Color(0xFFBE185D) else Color(0xFF0369A1)

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("visual_guide_library_grid"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 30.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact Welcome Hero Banner
            item(key = "library_hero") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, heroAccent.copy(alpha = if (colors.isDark) 0.45f else 0.28f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        heroAccent.copy(alpha = if (colors.isDark) 0.24f else 0.12f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    tint = heroAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "اپنا موضوع منتخب کریں"
                                        AppLanguage.ENGLISH -> "Choose a Chapter Panel"
                                        else -> "যেকোনো অধ্যায় বেছে নিন"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.titleText
                                )
                            }
                            Text(
                                text = when {
                                    gender == UserGenderMode.FEMALE && lang == AppLanguage.URDU ->
                                        "خواتین کے مطابق غسل، وضو اور نماز کے تمام ۲ڈی چارٹس اور مفصل فقہی مسائل ایک جگہ۔"
                                    gender == UserGenderMode.FEMALE && lang == AppLanguage.ENGLISH ->
                                        "Dedicated Women's Edition — Ghusl, Wudu, Salah, Tayammum & Roza illustrated guides tailored for sisters."
                                    gender == UserGenderMode.FEMALE ->
                                        "মহিলাদের প্রোফাইল অনুযায়ী গোসল, ওযু ও নামাযের আলাদা সচিত্র প্যানেল — ক্লিক করলেই ওয়েবসাইটের মতো বিস্তারিত পেজ খুলবে।"
                                    lang == AppLanguage.URDU ->
                                        "مردوں کے مطابق غسل، وضو اور نماز کے تمام ۲ڈی چارٹس اور مفصل فقہی مسائل ایک جگہ۔"
                                    lang == AppLanguage.ENGLISH ->
                                        "Dedicated Men's Edition — Ghusl, Wudu, Salah, Tayammum & Roza illustrated guides arranged like a textbook website."
                                    else ->
                                        "পুরুষদের প্রোফাইল অনুযায়ী গোসল, ওযু ও নামাযের আলাদা সচিত্র প্যানেল — ক্লিক করলেই ওয়েবসাইটের মতো বিস্তারিত পেজ খুলবে।"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.bodyText
                            )
                        }
                    }
                }
            }

            // 2-column Library Grid
            itemsIndexed(pairedPanels, key = { idx, _ -> "panel_row_$idx" }) { _, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { panel ->
                        FiqhPanelGridCard(
                            panel = panel,
                            gender = gender,
                            lang = lang,
                            onClick = { onSelectPanel(panel) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            // Subtle language note
            item(key = "library_lang_note") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.glassSurface,
                    border = BorderStroke(1.dp, colors.glassBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "نوٹ: اردو اور انگلش میں تصاویر انگریزی لیبل کے ساتھ اور مکمل تفصیل آپ کی منتخب زبان میں دکھائی جاتی ہے۔"
                            AppLanguage.ENGLISH -> "Tip: Tap any illustration inside a chapter to pinch-and-zoom for fine hand, finger, and foot details."
                            else -> "টিপস: প্রতিটি অধ্যায়ের ছবির ওপর ট্যাপ করে দুই আঙুলে জুম করে হাত, আঙুল ও পায়ের অবস্থান স্পষ্টভাবে দেখতে পারবেন।"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FiqhPanelGridCard(
    panel: FiqhLibraryPanel,
    gender: UserGenderMode,
    lang: AppLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val accent = panel.accent(gender)
    val cardCount = remember(panel, gender) { panel.cardIdsFor(gender).size }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(1.dp, accent.copy(alpha = if (colors.isDark) 0.40f else 0.28f)),
        modifier = modifier
            .heightIn(min = 168.dp)
            .testTag("fiqh_panel_${panel.name.lowercase()}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = if (colors.isDark) 0.20f else 0.10f),
                            Color.Transparent
                        )
                    )
                )
                .padding(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = if (colors.isDark) 0.26f else 0.15f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = panel.icon,
                                contentDescription = panel.title(lang),
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    if (panel.isGenderSpecific) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = accent.copy(alpha = if (colors.isDark) 0.28f else 0.14f)
                        ) {
                            Text(
                                text = when {
                                    gender == UserGenderMode.FEMALE && lang == AppLanguage.URDU -> "خواتین"
                                    gender == UserGenderMode.FEMALE && lang == AppLanguage.ENGLISH -> "Women"
                                    gender == UserGenderMode.FEMALE -> "মহিলা"
                                    lang == AppLanguage.URDU -> "مرد"
                                    lang == AppLanguage.ENGLISH -> "Men"
                                    else -> "পুরুষ"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = panel.title(lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = colors.titleText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = panel.description(lang),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = colors.glassSurface
                    ) {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "${formatDigits(cardCount, lang)} تصاویر"
                                AppLanguage.ENGLISH -> "$cardCount cards"
                                else -> "${formatDigits(cardCount, lang)}টি চিত্র"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FiqhArticlePage(
    panel: FiqhLibraryPanel,
    cards: List<FiqhGuideCard>,
    gender: UserGenderMode,
    lang: AppLanguage,
    nextPanel: FiqhLibraryPanel,
    onZoomCard: (FiqhGuideCard) -> Unit,
    onOpenNextPanel: () -> Unit,
    onBackToLibrary: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val accent = panel.accent(gender)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val linkedTopics = remember(panel, gender) { panel.linkedTopicsFor(gender) }
    val comparePairs = remember(linkedTopics, lang, gender) {
        linkedTopics.flatMap { correctWrongPairsFor(it, lang, gender) }
    }
    val readingSections = remember(linkedTopics, lang, gender) {
        linkedTopics.flatMap { detailedReadingSectionsFor(it, lang, gender) }
    }
    val extraRozaNotes = remember(panel, lang) {
        if (panel == FiqhLibraryPanel.ROZA_SUN) rozaAndForbiddenQuickNotes(lang) else emptyList()
    }
    val allReadingSections = readingSections + extraRozaNotes

    LaunchedEffect(panel) {
        listState.scrollToItem(0)
    }

    // Compute LazyColumn item indices for smooth quick-jump pills
    val cardsHeaderIndex = 2
    val compareHeaderIndex = cardsHeaderIndex + 1 + cards.size
    val readingHeaderIndex = compareHeaderIndex + if (comparePairs.isNotEmpty()) (1 + comparePairs.size) else 0

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
                .testTag("fiqh_article_${panel.name.lowercase()}"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 0: Hero Banner Card
            item(key = "article_hero") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = colors.glassSurfaceStrong,
                    border = BorderStroke(1.dp, accent.copy(alpha = if (colors.isDark) 0.45f else 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        accent.copy(alpha = if (colors.isDark) 0.28f else 0.14f),
                                        accent.copy(alpha = if (colors.isDark) 0.08f else 0.03f)
                                    )
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = accent.copy(alpha = if (colors.isDark) 0.30f else 0.18f),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = panel.icon,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = panel.title(lang),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = colors.titleText
                                    )
                                    Text(
                                        text = panel.description(lang),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.bodyText
                                    )
                                }
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = accent
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "${formatDigits(cards.size, lang)} ۲ڈی تصاویر"
                                            AppLanguage.ENGLISH -> "${cards.size} Illustrated Cards"
                                            else -> "${formatDigits(cards.size, lang)}টি সচিত্র কার্ড"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                if (panel.isGenderSpecific) {
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = colors.glassSurfaceStrong,
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                                    ) {
                                        Text(
                                            text = genderEditionLabel(gender, lang),
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = accent,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1: Quick-Jump Navigation Pills (>=48dp)
            item(key = "article_quick_jump") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArticleJumpPill(
                        label = when (lang) {
                            AppLanguage.URDU -> "تصاویر"
                            AppLanguage.ENGLISH -> "Illustrations"
                            else -> "চিত্রসমূহ"
                        },
                        accent = accent,
                        tag = "article_jump_cards",
                        onClick = { scope.launch { listState.animateScrollToItem(cardsHeaderIndex) } }
                    )
                    if (comparePairs.isNotEmpty()) {
                        ArticleJumpPill(
                            label = when (lang) {
                                AppLanguage.URDU -> "صحیح بمقابلہ غلط"
                                AppLanguage.ENGLISH -> "Correct vs Wrong"
                                else -> "সঠিক বনাম ভুল"
                            },
                            accent = Color(0xFF15803D),
                            tag = "article_jump_compare",
                            onClick = { scope.launch { listState.animateScrollToItem(compareHeaderIndex) } }
                        )
                    }
                    if (allReadingSections.isNotEmpty()) {
                        ArticleJumpPill(
                            label = when (lang) {
                                AppLanguage.URDU -> "مفصل احکام"
                                AppLanguage.ENGLISH -> "Detailed Rulings"
                                else -> "বিস্তারিত বিধান"
                            },
                            accent = colors.secondaryAccent,
                            tag = "article_jump_rulings",
                            onClick = { scope.launch { listState.animateScrollToItem(readingHeaderIndex) } }
                        )
                    }
                }
            }

            // 2: Illustrations Section Header
            item(key = "header_cards") {
                ArticleSectionHeader(
                    icon = Icons.Filled.ZoomIn,
                    title = when (lang) {
                        AppLanguage.URDU -> "تصویری رہنمائی (ٹیپ کر کے زوم کریں)"
                        AppLanguage.ENGLISH -> "Illustrated Visual Guide (Tap to Zoom)"
                        else -> "সচিত্র গাইড (ট্যাপ করে জুম করুন)"
                    },
                    accent = accent
                )
            }

            // Cards
            itemsIndexed(cards, key = { _, card -> card.id }) { idx, card ->
                ArticleIllustratedCard(
                    stepNumber = idx + 1,
                    card = card,
                    lang = lang,
                    accent = accent,
                    onZoom = { onZoomCard(card) }
                )
            }

            // Correct vs Wrong Section
            if (comparePairs.isNotEmpty()) {
                item(key = "header_compare") {
                    ArticleSectionHeader(
                        icon = Icons.Filled.CompareArrows,
                        title = when (lang) {
                            AppLanguage.URDU -> "صحیح بمقابلہ عام غلطیاں"
                            AppLanguage.ENGLISH -> "Correct vs Common Mistakes"
                            else -> "সঠিক নিয়ম বনাম সাধারণ ভুল"
                        },
                        accent = Color(0xFF15803D)
                    )
                }

                itemsIndexed(comparePairs, key = { idx, _ -> "cmp_$idx" }) { idx, pair ->
                    ArticleCompareCard(idx = idx + 1, pair = pair, lang = lang)
                }
            }

            // Detailed Hanafi Rulings Section
            if (allReadingSections.isNotEmpty()) {
                item(key = "header_rulings") {
                    ArticleSectionHeader(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        title = when (lang) {
                            AppLanguage.URDU -> "مفصل حنفی مسائل"
                            AppLanguage.ENGLISH -> "Detailed Hanafi Rulings"
                            else -> "বিস্তারিত হানাফী বিধান"
                        },
                        accent = colors.secondaryAccent
                    )
                }

                itemsIndexed(allReadingSections, key = { idx, _ -> "sec_$idx" }) { _, section ->
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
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
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = accent
                            )
                            Text(
                                text = section.body,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.18f
                                ),
                                color = colors.bodyText
                            )
                        }
                    }
                }
            }

            // Footer Navigation: Next Chapter + Back to Library
            item(key = "article_footer_nav") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val nextAccent = nextPanel.accent(gender)
                    Surface(
                        onClick = onOpenNextPanel,
                        shape = RoundedCornerShape(18.dp),
                        color = nextAccent.copy(alpha = if (colors.isDark) 0.20f else 0.10f),
                        border = BorderStroke(1.dp, nextAccent.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("article_next_panel_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "اگلا باب"
                                        AppLanguage.ENGLISH -> "Next Chapter"
                                        else -> "পরবর্তী অধ্যায়"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = nextAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = nextPanel.title(lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = colors.titleText
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = nextAccent
                            )
                        }
                    }

                    Surface(
                        onClick = onBackToLibrary,
                        shape = RoundedCornerShape(14.dp),
                        color = colors.glassSurface,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("article_back_to_library_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "تمام ابواب دیکھیں (لائبریری)"
                                    AppLanguage.ENGLISH -> "Back to All Chapters"
                                    else -> "সব অধ্যায়ে ফিরে যান"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = colors.titleText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArticleJumpPill(
    label: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(999.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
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
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ArticleSectionHeader(
    icon: ImageVector,
    title: String,
    accent: Color
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = accent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
            modifier = Modifier.size(32.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = colors.titleText,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ArticleIllustratedCard(
    stepNumber: Int,
    card: FiqhGuideCard,
    lang: AppLanguage,
    accent: Color,
    onZoom: () -> Unit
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
                    color = accent,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "تصویر ${formatDigits(stepNumber, lang)}"
                            AppLanguage.ENGLISH -> "Card $stepNumber"
                            else -> "চিত্র ${formatDigits(stepNumber, lang)}"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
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
                                AppLanguage.URDU -> "زوم"
                                AppLanguage.ENGLISH -> "Zoom"
                                else -> "জুম"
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
                    color = accent.copy(alpha = if (colors.isDark) 0.16f else 0.09f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = card.keyPoint(lang),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleCompareCard(
    idx: Int,
    pair: CorrectWrongPair,
    lang: AppLanguage
) {
    val colors = LocalLiquidGlassColors.current
    val correctGreen = Color(0xFF15803D)
    val wrongRed = Color(0xFFB91C1C)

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
                text = "${formatDigits(idx, lang)}. ${pair.title}",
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

private fun genderEditionLabel(gender: UserGenderMode, lang: AppLanguage): String = when {
    gender == UserGenderMode.FEMALE && lang == AppLanguage.URDU -> "خواتین ایڈیشن"
    gender == UserGenderMode.FEMALE && lang == AppLanguage.ENGLISH -> "Women's Edition"
    gender == UserGenderMode.FEMALE -> "মহিলাদের সংস্করণ"
    lang == AppLanguage.URDU -> "مردوں کا ایڈیشن"
    lang == AppLanguage.ENGLISH -> "Men's Edition"
    else -> "পুরুষদের সংস্করণ"
}

private fun rozaAndForbiddenQuickNotes(lang: AppLanguage): List<GuideReadingSection> = when (lang) {
    AppLanguage.URDU -> listOf(
        GuideReadingSection(
            heading = "روزہ کی بنیادی شرائط (حنفی)",
            body = "صبح صادق سے پہلے سحری مکمل کر کے دل میں نیت کریں اور غروبِ آفتاب یقینی ہونے کے بعد افطار کریں۔ جان بوجھ کر کھانے، پینے یا دوا نگلنے سے روزہ ٹوٹ جاتا ہے، جبکہ بھول کر کھانے، مسواک کرنے یا خوشبو سونگھنے سے روزہ نہیں ٹوٹتا۔"
        ),
        GuideReadingSection(
            heading = "نماز کے ۳ ممنوع (مکروہ) اوقات",
            body = "۱) عین طلوعِ آفتاب کے وقت۔\n۲) عین دوپہر (نصف النہار / زوال) کے وقت۔\n۳) غروبِ آفتاب کے وقت (البتہ اسی دن کی عصر کی فرض باقی ہو تو غروب سے پہلے ادا کی جا سکتی ہے)۔"
        )
    )
    AppLanguage.ENGLISH -> listOf(
        GuideReadingSection(
            heading = "Essential Fasting Rulings (Hanafi)",
            body = "Finish Sahri before True Dawn (Subh Sadiq) with intention, and break fast once Sunset is certain. Intentional eating, drinking, or swallowing medicine breaks the fast; eating forgetfully, using Miswak, eye drops, or fragrance does not."
        ),
        GuideReadingSection(
            heading = "The 3 Forbidden (Makruh) Prayer Windows",
            body = "1) Exact Sunrise.\n2) Solar Noon (Zawal / Zenith).\n3) Sunset (only that very day's missed Asr Fard may still be offered before sunset)."
        )
    )
    AppLanguage.BANGLA -> listOf(
        GuideReadingSection(
            heading = "রোযার মূল হানাফী মাসআলা",
            body = "সুবহে সাদিকের আগেই সাহরি শেষ করে নিয়ত করুন এবং সূর্যাস্ত নিশ্চিত হওয়ার পর ইফতার করুন। ইচ্ছাকৃত পানাহার বা ওষুধ সেবনে রোযা ভেঙে যায়; কিন্তু ভুলবশত খেয়ে ফেললে (মনে পড়া মাত্র থামলে), মিসওয়াক, চোখের ড্রপ বা সুগন্ধি ব্যবহারে রোযা ভাঙে না।"
        ),
        GuideReadingSection(
            heading = "নামাযের ৩টি নিষিদ্ধ (মাকরূহ) সময়",
            body = "১) ঠিক সূর্যোদয়ের সময়।\n২) ঠিক দুপুর (নিসফুন নাহার / যাওয়াল) সময়।\n৩) সূর্যাস্তের সময় (কেবল সেদিনের আসরের ফরয বাকি থাকলে সূর্য ডোবার আগে মাকরূহের সাথে আদায় করতে হবে)।"
        )
    )
}
