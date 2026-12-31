package com.example.ui.screens

import com.example.ui.theme.contrastOnAccent

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.example.util.ClipboardHelper
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.TaharahCategory
import com.example.data.model.TaharahKitabBank
import com.example.data.model.TaharahRuleEntry
import com.example.i18n.formatDigits
import com.example.ui.components.LiquidGlassCard
import com.example.ui.components.VisualGuideHubDialog
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent

@Composable
fun TaharahKitabView(
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val lang = LocalAppSettings.current.language
    val context = LocalContext.current

    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(TaharahCategory.ALL) }
    var showFullBookReader by remember { mutableStateOf(false) }
    var bookLang by remember(lang) { mutableStateOf(lang) }
    var showVisualGuide2D by remember { mutableStateOf(false) }
    val settings = LocalAppSettings.current

    if (showFullBookReader) {
        val isUrduReader = bookLang == AppLanguage.URDU
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (bookLang) {
                        AppLanguage.URDU -> "نجاستوں کا بیان مع کپڑے پاک کرنے کا طریقہ"
                        AppLanguage.ENGLISH -> "Impurity & Purifying Clothes (Summary)"
                        AppLanguage.BANGLA -> "নাপাকির বর্ণনা ও কাপড় পাক করার পদ্ধতি (মূল কিতাব)"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.titleText,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(
                        AppLanguage.BANGLA to "BN",
                        AppLanguage.URDU to "UR",
                        AppLanguage.ENGLISH to "EN"
                    ).forEach { (option, code) ->
                        val selected = bookLang == option
                        Surface(
                            onClick = { bookLang = option },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) colors.primaryAccent else colors.glassSurfaceStrong,
                            border = BorderStroke(
                                0.8.dp,
                                if (selected) colors.primaryAccent else colors.glassBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(28.dp)
                                .testTag("taharah_lang_chip_${code.lowercase()}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Text(
                                    text = code,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    IconButton(onClick = { showFullBookReader = false }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Close, contentDescription = "Close full book", tint = colors.titleText)
                    }
                }
            }

            // Load full text summary matching selected reader language
            val fullTextContent = when (bookLang) {
                AppLanguage.URDU -> {
                    "اَلْحَمْدُ لِلّٰہِ رَبِّ الْعَالَمِیْنَ... (نجاستوں کا بیان مع کپڑے پاک کرنے کا طریقہ)\n\n" +
                        "نجاست کی دو قسمیں ہیں: نجاستِ غلیظہ، نجاستِ خفیفہ۔\n\n" +
                        "نجاستِ غلیظہ: انسان کے بدن سے جو ایسی چیز نکلے کہ اس سے غُسل یا وُضو واجب ہو نجاستِ غلیظہ ہے جیسے پاخانہ، پیشاب، بہتا خون، پیپ، منہ بھر قے، حیض و نفاس و استحاضہ کا خون، منی، مذی، ودی۔\n\n" +
                        "نجاستِ خفیفہ: جن جانوروں کا گوشت حلال ہے ان کا پیشاب، اور گھوڑے کا پیشاب، اور جس پرند کا گوشت حرام ہے اس کی بیٹ نجاستِ خفیفہ ہے۔\n\n" +
                        "دیوار، زمین، درخت کیسے پاک ہوں؟ ناپاک زمین اگر سوکھ جائے اور نجاست کا اثر یعنی رنگ و بو جاتے رہیں تو وہ زمین پاک ہو گئی...\n\n" +
                        "(نجاستوں کا بیان مع کپڑے پاک کرنے کا طریقہ — مختصر خلاصہ)"
                }
                AppLanguage.ENGLISH -> {
                    "Explanation of Impurities & How to Purify Clothes (Concise Summary)\n\n" +
                        "There are two categories of physical impurity (Najasa): Heavy Impurity (Najasat-e-Ghaliza) and Light Impurity (Najasat-e-Khafifa).\n\n" +
                        "Heavy Impurity (Najasat-e-Ghaliza):\nAnything leaving the human body that necessitates Ghusl or Wudu, such as feces, urine, flowing blood, pus, mouthful vomit, menstrual/postpartum blood, semen, madhy, and wadi.\n\n" +
                        "Light Impurity (Najasat-e-Khafifa):\nThe urine of halal-meat animals (such as cattle, goats, sheep, camels) and horses, and the droppings of non-halal birds (predatory or otherwise).\n\n" +
                        "How walls, ground, and trees become pure:\nIf impure earth dries and the traces of impurity (color and odor) vanish—whether by wind, sun, or fire—it becomes pure.\n\n" +
                        "Purifying clothes in a bucket or washing machine:\nPlace the impure clothes in a bucket and run water continuously over them, holding them down until water overflows enough that you strongly believe the impurity has washed away.\n\n" +
                        "Imported or second-hand clothing:\nAs long as no trace of impurity is visible on imported or previously worn garments, they are considered pure and permissible to wear in prayer."
                }
                AppLanguage.BANGLA -> {
                    "নাপাকির বর্ণনা ও কাপড় পাক করার পদ্ধতি (পৃথক রিসালা — সংক্ষিপ্ত সারসংক্ষেপ)\n\n" +
                        "নাপাকি দুই প্রকার: নাজাসাতে গালীযা (ভারী নাপাকি) এবং নাজাসাতে খাফীফা (হালকা নাপাকি)।\n\n" +
                        "নাজাসাতে গালীযা (ভারী নাপাকি):\nমানুষের শরীর থেকে এমন কোনো জিনিস বের হলে, যার কারণে গোসল বা ওযু ওয়াজিব হয়, তা নাজাসাতে গালীযা; যেমন—পায়খানা, প্রস্রাব, প্রবাহিত রক্ত, পুঁজ, মুখ ভরে বমি, হায়েয-নিফাস ও ইস্তিহাযার রক্ত, মনী, মযী ও ওদী।\n\n" +
                        "নাজাসাতে খাফীফা (হালকা নাপাকি):\nযে সকল প্রাণীর গোশত হালাল (যেমন গরু, ষাঁড়, মহিষ, ছাগল, উট ইত্যাদি) তাদের প্রস্রাব, ঘোড়ার প্রস্রাব এবং যে পাখির গোশত হারাম—তা শিকারি হোক বা না হোক—তার বিষ্ঠা নাজাসাতে খাফীফা।\n\n" +
                        "দেওয়াল, মাটি, গাছ ইত্যাদি কীভাবে পাক হবে?:\nনাপাক মাটি (জমি) যদি শুকিয়ে যায় এবং নাপাকির চিহ্ন অর্থাৎ রঙ ও গন্ধ দূর হয়ে যায়, তবে ওই জমি পাক হয়ে গেল—সে নাপাকি বাতাসে শুকাক, রোদে শুকাক বা আগুনে শুকাক।\n\n" +
                        "ওয়াশিং মেশিন বা বালতিতে কাপড় পাক করার নিয়ম:\nবালতিতে নাপাক কাপড় রেখে ওপর থেকে কল ছেড়ে দিন এবং হাত বা লাঠি দিয়ে কাপড়গুলো ডুবিয়ে রাখুন। বালতির ওপর দিয়ে উপচে এত পানি প্রবাহিত হবে যে প্রবল ধারণা জন্মাবে নাপাকি ধুয়ে গেছে—তখন কাপড় পাক হয়ে যাবে।\n\n" +
                        "কাফেরদের দেশ থেকে আমদানিকৃত সোয়েটার বা পুরোনো কাপড়:\nবিদেশ থেকে আমদানি করা বা ফাসিক-বেনামাযীর ব্যবহৃত পুরোনো কাপড় বা সোয়েটার—যতক্ষণ না তাতে নাপাকির চিহ্ন দেখা যায়—তা পাক; না ধুয়ে নামাযে ব্যবহার করলে কোনো অসুবিধা নেই।"
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                item(key = "full_book_card") {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = PaddingValues(16.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (isUrduReader) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = fullTextContent,
                                        fontFamily = fonts.arabic,
                                        fontSize = 18.sp,
                                        lineHeight = 32.sp,
                                        color = colors.titleText,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                Text(
                                    text = fullTextContent,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.titleText,
                                    lineHeight = 24.sp
                                )
                            }
                        }
                    }
                }
            }
        }
        return
    }

    val filteredRules = remember(query, selectedCategory) {
        val q = query.trim().lowercase()
        TaharahKitabBank.RULES.filter { rule ->
            val catMatch = selectedCategory == TaharahCategory.ALL || rule.category == selectedCategory
            val qMatch = q.isBlank() ||
                rule.titleBn.lowercase().contains(q) ||
                rule.summaryBn.lowercase().contains(q) ||
                rule.stepsBn.any { it.lowercase().contains(q) } ||
                rule.sourceBn.lowercase().contains(q)
            catMatch && qMatch
        }
    }

    if (showVisualGuide2D) {
        VisualGuideHubDialog(
            initialGender = settings.userGenderMode,
            onDismiss = { showVisualGuide2D = false }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("taharah_kitab_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "taharah_2d_visual_card") {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("taharah_open_2d_guide_card"),
                cornerRadius = 18.dp,
                strongSurface = true,
                borderColor = colors.secondaryAccent.copy(alpha = 0.45f),
                onClick = { showVisualGuide2D = true },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = colors.secondaryAccent, modifier = Modifier.size(22.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "2D تصویری رہنما (وضو، غسل اور نماز)"
                                AppLanguage.ENGLISH -> "2D Visual Guide (Wudu, Ghusl & Salah)"
                                AppLanguage.BANGLA -> "২ডি চিত্র সহায়িকা (ওযু, গোসল ও নামাজ)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "مردوں اور خواتین کے الگ 2D طریقے دیکھنے کے لیے ٹیپ کریں"
                                AppLanguage.ENGLISH -> "Tap to view separate 2D guides for men & women"
                                AppLanguage.BANGLA -> "পুরুষ ও মহিলাদের আলাদা ২ডি পদ্ধতি দেখতে ট্যাপ করুন"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.mutedText
                        )
                    }
                }
            }
        }
        item(key = "taharah_hero") {
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                strongSurface = true,
                borderColor = colors.primaryAccent.copy(alpha = 0.35f),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.WaterDrop,
                                contentDescription = null,
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "پاک ناپاک اور کپڑے/بدن پاکی کتاب"
                                    AppLanguage.ENGLISH -> "Purity & Cleansing (Taharah) Book"
                                    AppLanguage.BANGLA -> "পাক-নাপাকি ও কাপড়-শরীর পাক কিতাব"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "اصل کتاب (کپڑے پاک کرنے کا طریقہ اور ناپاکی کے مسائل)"
                                    AppLanguage.ENGLISH -> "Original guide (washing clothes & rulings of impurity)"
                                    AppLanguage.BANGLA -> "মূল কিতাব (কাপড় পাক করার পদ্ধতি ও নাপাকির মাসআলা)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { showFullBookReader = true },
                            shape = RoundedCornerShape(14.dp),
                            color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                            border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.40f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("taharah_open_full_book_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.MenuBook, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "مکمل اصل کتاب پڑھیں"
                                        AppLanguage.ENGLISH -> "Read Full Original Book"
                                        AppLanguage.BANGLA -> "সম্পূর্ণ মূল কিতাব পড়ুন"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item(key = "taharah_search_bar") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "خون، پیشاب، 3 بار، واشنگ مشین، تیمم تلاش کریں..."
                            AppLanguage.ENGLISH -> "Search blood, urine, 3 times, washing machine, tayammum..."
                            AppLanguage.BANGLA -> "রক্ত, প্রস্রাব, ৩ বার, ওয়াশিং মেশিন, তায়াম্মুম খুঁজুন..."
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = colors.primaryAccent) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primaryAccent,
                    unfocusedBorderColor = colors.glassBorder,
                    focusedContainerColor = colors.glassSurfaceStrong,
                    unfocusedContainerColor = colors.glassSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("taharah_search_input")
            )
        }

        item(key = "taharah_category_chips") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TaharahCategory.entries, key = { it.name }) { cat ->
                    val selected = selectedCategory == cat
                    Surface(
                        onClick = { selectedCategory = cat },
                        shape = CircleShape,
                        color = if (selected) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("taharah_cat_${cat.name}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = cat.labelBn,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        if (filteredRules.isEmpty()) {
            item(key = "taharah_empty") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "اس لفظ سے کوئی مسئلہ نہیں ملا۔ دوسرا لفظ لکھیں یا 'سب' منتخب کریں۔"
                            AppLanguage.ENGLISH -> "No ruling found for this keyword. Try another word or select 'All'."
                            AppLanguage.BANGLA -> "এই শব্দে কোনো মাসআলা পাওয়া যায়নি। অন্য শব্দ লিখে খুঁজুন বা 'সব' নির্বাচন করুন।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            items(filteredRules, key = { it.id }) { rule ->
                TaharahRuleCard(
                    rule = rule,
                    arabicFont = fonts.arabic,
                    onCopy = { text ->
                        if (ClipboardHelper.copyText(context, text)) {
                            onShowMessage(
                                when (lang) {
                                    AppLanguage.URDU -> "مسئلہ کاپی ہو گیا"
                                    AppLanguage.ENGLISH -> "Ruling copied"
                                    AppLanguage.BANGLA -> "মাসআলা কপি হয়েছে"
                                }
                            )
                        }
                    },
                    onShare = { text ->
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        context.startActivity(Intent.createChooser(intent, rule.titleBn))
                    },
                    formatStepNumber = { num -> formatDigits(num, lang) },
                    lang = lang
                )
            }
        }
    }
}

@Composable
private fun TaharahRuleCard(
    rule: TaharahRuleEntry,
    arabicFont: androidx.compose.ui.text.font.FontFamily,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    formatStepNumber: (Int) -> String,
    lang: AppLanguage
) {
    val colors = LocalLiquidGlassColors.current
    val sourcePrefix = when (lang) {
        AppLanguage.URDU -> "حوالہ"
        AppLanguage.ENGLISH -> "Source"
        AppLanguage.BANGLA -> "সূত্র"
    }
    val sharePayload = remember(rule, lang) {
        buildString {
            appendLine(rule.titleBn)
            appendLine()
            appendLine(rule.summaryBn)
            appendLine()
            rule.stepsBn.forEachIndexed { idx, s ->
                appendLine("${idx + 1}. $s")
            }
            appendLine()
            append("$sourcePrefix: ${rule.sourceBn}")
        }
    }

    LiquidGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("taharah_rule_${rule.id}"),
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = if (colors.isDark) 0.20f else 0.12f)
                    ) {
                        Text(
                            text = rule.category.labelBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = rule.titleBn,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.titleText,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    IconButton(onClick = { onCopy(sharePayload) }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Mas'ala", tint = colors.mutedText)
                    }
                    IconButton(onClick = { onShare(sharePayload) }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Filled.Share, contentDescription = "Share Mas'ala", tint = colors.primaryAccent)
                    }
                }
            }

            if (rule.arabicEvidence.isNotBlank()) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = rule.arabicEvidence,
                        fontFamily = arabicFont,
                        fontSize = 20.sp,
                        lineHeight = 36.sp,
                        color = colors.primaryAccent,
                        textAlign = TextAlign.Right,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Text(
                text = rule.summaryBn,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.bodyText,
                fontWeight = FontWeight.Medium
            )

            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                rule.stepsBn.forEachIndexed { index, stepText ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.glassSurfaceStrong.copy(alpha = 0.72f),
                        border = BorderStroke(0.6.dp, colors.glassBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.doneAccent.copy(alpha = if (colors.isDark) 0.24f else 0.14f),
                                modifier = Modifier.size(24.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = formatStepNumber(index + 1),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.doneAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.titleText,
                                lineHeight = 19.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Text(
                text = "$sourcePrefix: ${rule.sourceBn}",
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
