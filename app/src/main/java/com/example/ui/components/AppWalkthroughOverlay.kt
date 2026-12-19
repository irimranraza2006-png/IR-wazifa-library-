package com.example.ui.components

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
    val bottomTabIndex: Int? = null // 0..4 for bottom nav tabs
)

private enum class PointerPlacement {
    TOP_CENTER,
    BOTTOM_END_FAB,
    BOTTOM_TAB
}

@Composable
fun AppWalkthroughOverlay(
    language: AppLanguage,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val steps = remember {
        listOf(
            CoachStep(
                titleBn = "হোম ওয়াক্ত ও আমল প্যানেল",
                titleUr = "ہوم اوقات اور اعمال پینل",
                titleEn = "Home Prayer & Amal Panel",
                bodyBn = "এখানে পরবর্তী ওয়াক্তের সময়, কাউন্টডাউন, আজকের আমলের অগ্রগতি ও দ্রুত শর্টকাট পাবেন। নিচে স্ক্রল করলে এই প্যানেলটিই ছোট হয়ে উপরে আটকে থাকবে।",
                bodyUr = "یہاں اگلی نماز کا وقت، کاؤنٹ ڈاؤن، آج کے اعمال اور شارٹ کٹس ملیں گے۔ نیچے اسکرول کرنے پر یہ پینل چھوٹا ہو کر اوپر رہے گا۔",
                bodyEn = "See your next prayer countdown, daily progress ring, and quick tools here. It smoothly folds to half height and stays pinned as you scroll.",
                icon = Icons.Filled.Dashboard,
                pointerPlacement = PointerPlacement.TOP_CENTER
            ),
            CoachStep(
                titleBn = "রূহানী এআই সহায়িকা",
                titleUr = "روحانی AI اسسٹنٹ",
                titleEn = "Ruhani AI Assistant",
                bodyBn = "যেকোনো মাসআলা, দোয়া, অজিফা বা বইয়ের প্রশ্ন করতে এই গোলাকার বাটনে ট্যাপ করুন।",
                bodyUr = "کسی بھی مسئلے، دعا یا وظیفے کے بارے میں پوچھنے کے لیے اس بٹن پر ٹیپ کریں۔",
                bodyEn = "Tap this glowing button anytime to ask about Islamic rulings, duas, wazaif, or books.",
                icon = Icons.Filled.AutoAwesome,
                pointerPlacement = PointerPlacement.BOTTOM_END_FAB
            ),
            CoachStep(
                titleBn = "লাইব্রেরি ট্যাব",
                titleUr = "لائبریری ٹیب",
                titleEn = "Library Tab",
                bodyBn = "১২ হিজরি মাসের বিশেষ ওযীফা, ৩০০টির বেশি কিতাব, হাদিস ও মাসায়েল এখানে সাজানো আছে।",
                bodyUr = "۱۲ ہجری مہینوں کے خاص وظائف اور ۳۰۰ سے زائد کتب یہاں ترتیب سے موجود ہیں۔",
                bodyEn = "Browse 12 Hijri month guides and 300+ spiritual remedy, dua, and wazifa books.",
                icon = Icons.Filled.AutoAwesome,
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
                titleBn = "টুলস ও আমল ট্যাব",
                titleUr = "ٹولز اور اعمال ٹیب",
                titleEn = "Tools & Deeds Tab",
                bodyBn = "নেক আমল চেকলিস্ট, নামাযের আহকাম (পুরুষ ও মহিলা), কিবলা কম্পাস, কাযা হিসাব ও ব্যক্তিগত দোয়ার তালিকা।",
                bodyUr = "نیک اعمال، نماز کے احکام، قبلہ کمپاس، قضا حساب اور ذاتی دعاؤں کی فہرست۔",
                bodyEn = "Access Nayk Aamal checklists, Namaz Ahkam books, Qibla compass, Qaza tracker, and personal duas.",
                icon = Icons.Filled.GridView,
                pointerPlacement = PointerPlacement.BOTTOM_TAB,
                bottomTabIndex = 3
            ),
            CoachStep(
                titleBn = "সেটিংস ও ব্যাকআপ ট্যাব",
                titleUr = "سیٹنگز اور بیک اپ ٹیب",
                titleEn = "Settings & Backup Tab",
                bodyBn = "ভাষা, থিম, ফন্ট সাইজ, নোটিফিকেশন ও অ্যালার্ম চেক, লোকেশন এবং গুগল ক্লাউড ব্যাকআপ এখান থেকে নিয়ন্ত্রণ করুন।",
                bodyUr = "زبان، تھیم، فونٹ سائز، نوٹیفکیشنز، لوکیشن اور کلاؤڈ بیک اپ یہاں سے کنٹرول کریں۔",
                bodyEn = "Customize language, theme, fonts, notification reminders, location, and cloud backup here.",
                icon = Icons.Filled.Settings,
                pointerPlacement = PointerPlacement.BOTTOM_TAB,
                bottomTabIndex = 4
            )
        )
    }

    var currentIndex by remember { mutableIntStateOf(0) }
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
            .background(Color(0xB8040B16))
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("app_walkthrough_overlay")
    ) {
        val totalWidth = maxWidth

        // Animated Arrow pointing UP toward Hero Panel
        if (step.pointerPlacement == PointerPlacement.TOP_CENTER) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 190.dp)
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
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        // Animated Arrow pointing DOWN-RIGHT toward Floating AI Ring button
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
                    color = Color(0xFF38BDF8),
                    shadowElevation = 6.dp,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.ArrowDownward,
                            contentDescription = "AI assistant pointer",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        // Animated Arrow pointing DOWN toward the exact Bottom Navigation Tab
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
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }

        // Main Coach-Mark Card
        val cardAlignment = if (step.pointerPlacement == PointerPlacement.TOP_CENTER) {
            Alignment.Center
        } else {
            Alignment.Center
        }
        LiquidGlassCard(
            modifier = Modifier
                .align(cardAlignment)
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(
                    top = if (step.pointerPlacement == PointerPlacement.TOP_CENTER) 100.dp else 0.dp,
                    bottom = if (step.pointerPlacement != PointerPlacement.TOP_CENTER) 56.dp else 0.dp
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
                // Header: step badge + skip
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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

                // Navigation buttons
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
