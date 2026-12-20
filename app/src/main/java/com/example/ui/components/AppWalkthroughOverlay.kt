package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalLiquidGlassColors

private data class CoachStep(
    val titleBn: String,
    val titleUr: String,
    val titleEn: String,
    val bodyBn: String,
    val bodyUr: String,
    val bodyEn: String,
    val icon: ImageVector,
    val pointerPlacement: PointerPlacement,
    val bottomTabIndex: Int? = null,
    val isInteractiveFajrDemo: Boolean = false
)

private enum class PointerPlacement {
    TOP_CENTER,
    WAQT_CARD_AREA,
    BOTTOM_END_FAB,
    BOTTOM_TAB
}

@Composable
fun AppWalkthroughOverlay(
    language: AppLanguage,
    onFinish: () -> Unit,
    onOpenFajrDemo: () -> Unit = onFinish,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val steps = remember {
        listOf(
            CoachStep(
                titleBn = "হোম প্যানেল ও ওয়াক্তের সময়",
                titleUr = "ہوم پینل اور نماز کے اوقات",
                titleEn = "Home Panel & Prayer Countdown",
                bodyBn = "এখানে পরবর্তী ওয়াক্তের সময়, কাউন্টডাউন, আজকের আমলের অগ্রগতি ও দ্রুত শর্টকাট পাবেন। স্ক্রল করলে এই প্যানেলটি ছোট হয়ে উপরে আটকে থাকে।",
                bodyUr = "یہاں اگلی نماز کا وقت، کاؤنٹ ڈاؤن، آج کے اعمال اور شارٹ کٹس ملیں گے۔ اسکرول کرنے پر یہ پینل اوپر چھوٹا ہو کر رہتا ہے۔",
                bodyEn = "Track your next prayer countdown, daily progress, and quick tools here. It collapses smoothly as you scroll.",
                icon = Icons.Filled.Dashboard,
                pointerPlacement = PointerPlacement.TOP_CENTER
            ),
            CoachStep(
                titleBn = "ওয়াক্ত ভিত্তিক আমল — ফজরে ট্যাপ করুন",
                titleUr = "وقت کے مطابق اعمال — فجر پر ٹیپ کریں",
                titleEn = "Waqt-Based Amals — Try Fajr",
                bodyBn = "হোমে ফজর, যোহর, আসর, মাগরিব ও এশার কার্ড রয়েছে। নিচের 'ফজর' ডেমো বাটনে ট্যাপ করে দেখুন একটি ওয়াক্তের ভেতরে কী কী থাকে এবং কীভাবে কাজ করে।",
                bodyUr = "ہوم پر فجر، ظہر، عصر، مغرب اور عشاء کے کارڈز ہیں۔ نیچے 'فجر' بٹن پر ٹیپ کر کے دیکھیں کہ اس کے اندر کیا کیا ہوتا ہے۔",
                bodyEn = "Tap the Fajr button below to preview what opens inside each prayer waqt and how daily amals work.",
                icon = Icons.Filled.WbTwilight,
                pointerPlacement = PointerPlacement.WAQT_CARD_AREA,
                isInteractiveFajrDemo = true
            ),
            CoachStep(
                titleBn = "রূহানী এআই সহায়ক",
                titleUr = "روحانی AI اسسٹنٹ",
                titleEn = "Ruhani AI Assistant",
                bodyBn = "যেকোনো মাসআলা, দোয়া, ঘরোয়া বা ব্যক্তিগত সমস্যায় এই বাটনে ট্যাপ করুন। এআই সব বই, মাসিক কিতাব, নামাযের আহকাম ও তাহারাত কিতাব মিলিয়ে উত্তর দেবে।",
                bodyUr = "کسی بھی مسئلے، دعا یا ذاتی سوال پر اس بٹن پر ٹیپ کریں۔ AI تمام کتب کو ملا کر جواب دے گا۔",
                bodyEn = "Tap this button to ask questions. Ruhani AI searches across every book, monthly guide, namaz rules, and taharah notes.",
                icon = Icons.Filled.AutoAwesome,
                pointerPlacement = PointerPlacement.BOTTOM_END_FAB
            ),
            CoachStep(
                titleBn = "লাইব্রেরি ট্যাব",
                titleUr = "لائبریری ٹیب",
                titleEn = "Library Tab",
                bodyBn = "১২ হিজরি মাসের কিতাব, ৩০০টির বেশি ওযীফা, ঘরোয়া চিকিৎসা ও বাহারে শরীয়ত সেক্টর এখানে সাজানো আছে।",
                bodyUr = "۱۲ ہجری مہینوں کی کتب اور ۳۰۰ سے زائد وظائف یہاں ترتیب سے موجود ہیں۔",
                bodyEn = "Browse 12 Hijri month guides, wazaif books, home remedies, and upcoming Bahar-e-Shariat sections.",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                pointerPlacement = PointerPlacement.BOTTOM_TAB,
                bottomTabIndex = 1
            ),
            CoachStep(
                titleBn = "কুরআন ট্যাব",
                titleUr = "قرآن ٹیب",
                titleEn = "Quran Tab",
                bodyBn = "হাফেজী কুরআন ও অনুবাদসহ আয়াত-বাই-আয়াত তিলাওয়াত, অডিও এবং বুকমার্ক সুবিধা।",
                bodyUr = "حافظی قرآن اور ترجمے کے ساتھ تلاوت، آڈیو اور بک مارکس۔",
                bodyEn = "Read Hafezi Mushaf or Ayah-by-Ayah translation with audio and bookmarks.",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                pointerPlacement = PointerPlacement.BOTTOM_TAB,
                bottomTabIndex = 2
            ),
            CoachStep(
                titleBn = "টুলস, নামায ও তাহারাত গাইড",
                titleUr = "ٹولز، نماز اور طہارت گائیڈ",
                titleEn = "Tools, Namaz & Taharah",
                bodyBn = "নেক আমল চেকলিস্ট, নামায ও তাহারাত কিতাব, অযু-গোসলের মাসআলা, কিবলা কম্পাস ও কাযা হিসাব এখানে পাবেন।",
                bodyUr = "نیک اعمال، نماز اور طہارت کتاب، وضو و غسل کے مسائل، قبلہ کمپاس اور قضا حساب یہاں ہیں۔",
                bodyEn = "Open Nayk Aamal, Namaz & Taharah booklets, Wudu/Ghusl guides, Qibla compass, and Qaza counter.",
                icon = Icons.Filled.GridView,
                pointerPlacement = PointerPlacement.BOTTOM_TAB,
                bottomTabIndex = 3
            ),
            CoachStep(
                titleBn = "সেটিংস ও ব্যাকআপ ট্যাব",
                titleUr = "سیٹنگز اور بیک اپ ٹیب",
                titleEn = "Settings & Backup Tab",
                bodyBn = "ভাষা, থিম, নোটিফিকেশন, লোকেশন ও Google ক্লাউড ব্যাকআপ এখান থেকে নিয়ন্ত্রণ করুন। ভবিষ্যতের আপডেটে কেবল নতুন ফিচারগুলোই দেখানো হবে।",
                bodyUr = "زبان، تھیم، نوٹیفکیشنز، لوکیشن اور Google کلاؤڈ بیک اپ یہاں سے کنٹرول کریں۔",
                bodyEn = "Manage language, theme, alerts, location, and Google backup. Future updates will only show What's New.",
                icon = Icons.Filled.Settings,
                pointerPlacement = PointerPlacement.BOTTOM_TAB,
                bottomTabIndex = 4
            )
        )
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var fajrPreviewExpanded by remember { mutableStateOf(false) }
    val step = steps[currentIndex]

    val infiniteTransition = rememberInfiniteTransition(label = "coach_arrow_bounce")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_bounce_y"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xC2040B16))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("app_walkthrough_overlay")
    ) {
        val totalWidth = maxWidth

        if (step.pointerPlacement == PointerPlacement.TOP_CENTER) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 172.dp)
                    .offset(y = bounceOffset.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ArrowUpward,
                            contentDescription = "Hero panel pointer",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        if (step.pointerPlacement == PointerPlacement.BOTTOM_END_FAB) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 22.dp, bottom = 156.dp)
                    .offset(y = bounceOffset.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ArrowDownward,
                            contentDescription = "AI assistant pointer",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        if (step.pointerPlacement == PointerPlacement.BOTTOM_TAB && step.bottomTabIndex != null) {
            val tabFrac = (step.bottomTabIndex + 0.5f) / 5f
            val xOffset = (totalWidth * tabFrac) - 24.dp
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(bottom = 86.dp)
                    .offset(x = xOffset.coerceAtLeast(8.dp), y = bounceOffset.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryAccent,
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ArrowDownward,
                            contentDescription = "Bottom tab pointer",
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }

        LiquidGlassCard(
            modifier = Modifier
                .align(Alignment.Center)
                .widthIn(max = 430.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(
                    top = if (step.pointerPlacement == PointerPlacement.TOP_CENTER) 86.dp else 0.dp,
                    bottom = if (step.pointerPlacement != PointerPlacement.TOP_CENTER && !step.isInteractiveFajrDemo) 48.dp else 0.dp
                )
                .testTag("walkthrough_card"),
            cornerRadius = 24.dp,
            strongSurface = true,
            borderColor = colors.primaryAccent.copy(alpha = 0.58f),
            contentPadding = PaddingValues(18.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.primaryAccent.copy(alpha = 0.20f),
                        border = BorderStroke(0.8.dp, colors.primaryAccent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "${formatDigits(currentIndex + 1, language)} / ${formatDigits(steps.size, language)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("walkthrough_skip_btn")
                    ) {
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> "স্কিপ"
                                AppLanguage.URDU -> "اسکپ"
                                AppLanguage.ENGLISH -> "Skip"
                            },
                            color = colors.mutedText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
                    label = "walkthrough_step_content"
                ) { s ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.primaryAccent.copy(alpha = 0.18f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = s.icon,
                                    contentDescription = null,
                                    tint = colors.primaryAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> s.titleBn
                                    AppLanguage.URDU -> s.titleUr
                                    AppLanguage.ENGLISH -> s.titleEn
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            text = when (language) {
                                AppLanguage.BANGLA -> s.bodyBn
                                AppLanguage.URDU -> s.bodyUr
                                AppLanguage.ENGLISH -> s.bodyEn
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.bodyText
                        )

                        // Interactive Fajr Waqt Preview directly inside walkthrough
                        if (s.isInteractiveFajrDemo) {
                            Surface(
                                onClick = { fajrPreviewExpanded = !fajrPreviewExpanded },
                                shape = RoundedCornerShape(16.dp),
                                color = if (fajrPreviewExpanded) colors.doneAccent.copy(alpha = 0.14f) else colors.primaryAccent.copy(alpha = 0.14f),
                                border = BorderStroke(
                                    1.2.dp,
                                    if (fajrPreviewExpanded) colors.doneAccent else colors.primaryAccent
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .testTag("walkthrough_fajr_demo_btn")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (fajrPreviewExpanded) Icons.Filled.CheckCircle else Icons.Filled.TouchApp,
                                        contentDescription = null,
                                        tint = if (fajrPreviewExpanded) colors.doneAccent else colors.primaryAccent
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> if (fajrPreviewExpanded) "ফজর ওয়াক্ত খোলা হয়েছে (ডেমো প্রিভিউ)" else "ফজর কার্ডে ট্যাপ করুন (ডেমো দেখুন)"
                                                AppLanguage.URDU -> if (fajrPreviewExpanded) "فجر وقت کھل گیا (ڈیمو)" else "فجر کارڈ پر ٹیپ کریں"
                                                AppLanguage.ENGLISH -> if (fajrPreviewExpanded) "Fajr Preview Opened" else "Tap Fajr Card (Try Demo)"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.titleText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = when (language) {
                                                AppLanguage.BANGLA -> "০৫:০০ — ফজর ও সকালের ওযীফা"
                                                AppLanguage.URDU -> "فجر اور صبح کے وظائف"
                                                AppLanguage.ENGLISH -> "Fajr & Morning Wazaif"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = fajrPreviewExpanded) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.glassSurface,
                                    border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val demoBullets = when (language) {
                                            AppLanguage.BANGLA -> listOf(
                                                "১. আরবি দোয়া, আয়াত ও বাংলা অর্থ একসাথে সাজানো থাকে।",
                                                "২. প্রতিটি আমলের সাথে বিল্ট-ইন তাসবীহ কাউন্টার আছে।",
                                                "৩. সম্পন্ন হলে টিক চিহ্ন দিলে দৈনিক অগ্রগতি অটো আপডেট হয়।"
                                            )
                                            AppLanguage.URDU -> listOf(
                                                "۱۔ عربی دعا، آیات اور ترجمہ ایک ساتھ۔",
                                                "۲۔ ہر عمل کے ساتھ تسبیح کاؤنٹر موجود ہے۔",
                                                "۳۔ مکمل ہونے پر نشان لگانے سے پروگریس اپڈیٹ ہوتی ہے۔"
                                            )
                                            AppLanguage.ENGLISH -> listOf(
                                                "1. Arabic duas, ayahs, and translations grouped neatly.",
                                                "2. Built-in Tasbih counter inside each amal.",
                                                "3. Check items off to update your daily progress ring."
                                            )
                                        }
                                        demoBullets.forEach { bullet ->
                                            Text(
                                                text = bullet,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.bodyText
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = onOpenFajrDemo,
                                            shape = CircleShape,
                                            border = BorderStroke(1.dp, colors.doneAccent),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("walkthrough_open_real_fajr_btn")
                                        ) {
                                            Text(
                                                text = when (language) {
                                                    AppLanguage.BANGLA -> "সরাসরি ফজর পাতা খুলুন"
                                                    AppLanguage.URDU -> "ابھی فجر صفحہ کھولیں"
                                                    AppLanguage.ENGLISH -> "Open Real Fajr Page"
                                                },
                                                color = colors.doneAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Dots indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(steps.size) { idx ->
                        val active = idx == currentIndex
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(6.dp)
                                .width(if (active) 20.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) colors.primaryAccent
                                    else colors.glassBorder.copy(alpha = 0.7f)
                                )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentIndex > 0) {
                        TextButton(
                            onClick = { currentIndex-- },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("walkthrough_prev_btn")
                        ) {
                            Text(
                                text = when (language) {
                                    AppLanguage.BANGLA -> "পূর্ববর্তী"
                                    AppLanguage.URDU -> "پچھلا"
                                    AppLanguage.ENGLISH -> "Back"
                                },
                                color = colors.mutedText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(8.dp))
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    val isLast = currentIndex == steps.lastIndex
                    Button(
                        onClick = {
                            if (isLast) onFinish() else currentIndex++
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("walkthrough_next_btn")
                    ) {
                        Text(
                            text = if (isLast) {
                                when (language) {
                                    AppLanguage.BANGLA -> "শুরু করুন"
                                    AppLanguage.URDU -> "شروع کریں"
                                    AppLanguage.ENGLISH -> "Got it"
                                }
                            } else {
                                when (language) {
                                    AppLanguage.BANGLA -> "পরবর্তী"
                                    AppLanguage.URDU -> "اگلا"
                                    AppLanguage.ENGLISH -> "Next"
                                }
                            },
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        if (!isLast) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
