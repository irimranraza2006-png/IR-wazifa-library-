package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.CustomTasbihEntity
import com.example.data.local.ShajrahDatabase
import com.example.data.local.TasbihHistoryEntity
import com.example.data.model.AppLanguage
import com.example.data.model.LocalizedText
import com.example.data.repository.TasbihRepository
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.ArabicTextValidator
import kotlinx.coroutines.launch

data class FreeDhikrPreset(
    val arabic: String,
    val label: LocalizedText
)

/**
 * Standardized built-in presets: full diacritic Arabic with ZERO Bangla transliteration
 * and ZERO symbolic/abbreviated honorifics.
 */
val FREE_DHIKR_PRESETS: List<FreeDhikrPreset> = listOf(
    FreeDhikrPreset(
        arabic = "سُبْحَانَ اللّٰهِ",
        label = LocalizedText(bn = "পবিত্রতা বর্ণনা", ur = "تسبیح", en = "Glory be to Allah")
    ),
    FreeDhikrPreset(
        arabic = "الْحَمْدُ لِلّٰهِ",
        label = LocalizedText(bn = "সকল প্রশংসা আল্লাহর", ur = "تحمید", en = "Praise be to Allah")
    ),
    FreeDhikrPreset(
        arabic = "اللّٰهُ أَكْبَرُ",
        label = LocalizedText(bn = "আল্লাহ সর্বশ্রেষ্ঠ", ur = "تکبیر", en = "Allah is the Greatest")
    ),
    FreeDhikrPreset(
        arabic = "أَسْتَغْفِرُ اللّٰهَ الْعَظِيْمَ",
        label = LocalizedText(bn = "ক্ষমা প্রার্থনা", ur = "استغفار", en = "Seeking forgiveness")
    ),
    FreeDhikrPreset(
        arabic = ArabicTextValidator.FULL_SAW,
        label = LocalizedText(bn = "দরূদ শরীফ", ur = "درود شریف", en = "Durood Sharif")
    ),
    FreeDhikrPreset(
        arabic = "لَا إِلٰهَ إِلَّا اللّٰهُ",
        label = LocalizedText(bn = "তাওহীদের সাক্ষ্য", ur = "تہلیل", en = "Oneness of Allah")
    )
)

private val FREE_TASBIH_TARGETS = listOf(33, 80, 99, 100, 300, 1000, 0)
private val TASBIH_CATEGORY_KEYS = listOf("all", "fav", "zikr", "durood", "istighfar", "dua", "custom")

private fun tasbihCategoryLabel(key: String, lang: AppLanguage): String = when (key) {
    "all" -> when (lang) { AppLanguage.URDU -> "سب"; AppLanguage.ENGLISH -> "All"; AppLanguage.BANGLA -> "সব" }
    "fav" -> when (lang) { AppLanguage.URDU -> "پسندیدہ"; AppLanguage.ENGLISH -> "Favorites"; AppLanguage.BANGLA -> "প্রিয়" }
    "zikr" -> when (lang) { AppLanguage.URDU -> "ذکر"; AppLanguage.ENGLISH -> "Dhikr"; AppLanguage.BANGLA -> "যিকির" }
    "durood" -> when (lang) { AppLanguage.URDU -> "درود"; AppLanguage.ENGLISH -> "Durood"; AppLanguage.BANGLA -> "দরূদ" }
    "istighfar" -> when (lang) { AppLanguage.URDU -> "استغفار"; AppLanguage.ENGLISH -> "Istighfar"; AppLanguage.BANGLA -> "ইস্তিগফার" }
    "dua" -> when (lang) { AppLanguage.URDU -> "دعا"; AppLanguage.ENGLISH -> "Dua"; AppLanguage.BANGLA -> "দোয়া" }
    "custom" -> when (lang) { AppLanguage.URDU -> "اپنی"; AppLanguage.ENGLISH -> "Custom"; AppLanguage.BANGLA -> "নিজের" }
    else -> key
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FreeTasbihSheet(
    count: Int,
    target: Int,
    dhikrIndex: Int,
    initialTasbihId: String? = null,
    initialTargetOverride: Int? = null,
    onUpdateState: (count: Int, target: Int, dhikrIndex: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalLiquidGlassColors.current
    val settings = LocalAppSettings.current
    val fonts = LocalAppFonts.current
    val haptic = LocalHapticFeedback.current
    val lang = settings.language
    val scope = rememberCoroutineScope()

    val repo = remember(context) {
        TasbihRepository(ShajrahDatabase.getInstance(context).tasbihDao())
    }
    var selectedTasbihId by remember { mutableStateOf<String?>(initialTasbihId) }
    LaunchedEffect(repo, initialTasbihId, initialTargetOverride) {
        repo.ensureBuiltInsSeeded()
        if (!initialTasbihId.isNullOrBlank()) {
            selectedTasbihId = initialTasbihId
            if (initialTargetOverride != null && initialTargetOverride >= 0) {
                repo.updateTarget(initialTasbihId, initialTargetOverride)
            }
        }
    }

    val tasbihs by repo.observeAllTasbihs().collectAsState(initial = emptyList())
    val dailyLogs by repo.observeAllDailyLogs().collectAsState(initial = emptyList())
    val history by repo.observeHistory().collectAsState(initial = emptyList())

    var activeTab by remember { mutableIntStateOf(0) } // 0=Counter, 1=Library/CRUD, 2=Report/History
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var fatimiAutoMode by remember { mutableStateOf(false) }

    var showResetConfirm by remember { mutableStateOf(false) }
    var editingTasbih by remember { mutableStateOf<CustomTasbihEntity?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var deletingTasbih by remember { mutableStateOf<CustomTasbihEntity?>(null) }
    var editingHistory by remember { mutableStateOf<TasbihHistoryEntity?>(null) }
    var statusFeedback by remember { mutableStateOf<String?>(null) }

    val activeTasbih = remember(tasbihs, selectedTasbihId, dhikrIndex) {
        tasbihs.firstOrNull { it.id == selectedTasbihId }
            ?: tasbihs.getOrNull(dhikrIndex.coerceIn(0, (tasbihs.size - 1).coerceAtLeast(0)))
            ?: repo.builtInPresets.first()
    }

    val filteredTasbihs = remember(tasbihs, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        tasbihs.filter { item ->
            val catOk = when (selectedCategory) {
                "all" -> true
                "fav" -> item.isFavorite
                else -> item.category == selectedCategory
            }
            val qOk = q.isEmpty() ||
                item.title.lowercase().contains(q) ||
                item.arabicText.contains(q) ||
                item.meaningBn.lowercase().contains(q)
            catOk && qOk
        }
    }

    val report = remember(tasbihs, dailyLogs) {
        repo.computePeriodReport(tasbihs, dailyLogs)
    }

    val currentCount = activeTasbih.currentCount
    val currentTarget = activeTasbih.targetCount
    val targetReached = currentTarget > 0 && currentCount >= currentTarget

    val rawProgress = if (currentTarget > 0) (currentCount.toFloat() / currentTarget.toFloat()).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(200),
        label = "tasbih_hub_ring"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val circleScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 450f),
        label = "tasbih_hub_scale"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .statusBarsPadding()
                .padding(top = 40.dp)
                .imePadding(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = colors.glassSurfaceStrong,
                border = BorderStroke(1.dp, colors.glassBorder.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("free_tasbih_sheet")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp, bottom = 16.dp)
                ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "تسبیح کاؤنٹر و ریکارڈ"
                            AppLanguage.ENGLISH -> "Tasbih Hub"
                            AppLanguage.BANGLA -> "তাসবীহ ও যিকির হাব"
                        },
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.titleText
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "آج: ${formatDigits(report.todayCount, lang)} • کل: ${formatDigits(report.lifetimeCount.toInt(), lang)}"
                            AppLanguage.ENGLISH -> "Today: ${formatDigits(report.todayCount, lang)} • Total: ${formatDigits(report.lifetimeCount.toInt(), lang)}"
                            AppLanguage.BANGLA -> "আজ: ${formatDigits(report.todayCount, lang)} • মোট: ${formatDigits(report.lifetimeCount.toInt(), lang)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                IconButton(
                    onClick = { showCreateDialog = true },
                    modifier = Modifier.testTag("tasbih_add_custom_btn")
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = when (lang) {
                            AppLanguage.URDU -> "نئی تسبیح شامل کریں"
                            AppLanguage.ENGLISH -> "Add custom tasbih"
                            AppLanguage.BANGLA -> "নতুন তাসবীহ যোগ করুন"
                        },
                        tint = colors.primaryAccent
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("tasbih_close_btn")
                ) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = when (lang) {
                            AppLanguage.URDU -> "بند کریں"
                            AppLanguage.ENGLISH -> "Close"
                            AppLanguage.BANGLA -> "বন্ধ করুন"
                        },
                        tint = colors.mutedText
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Clean Segmented 3-Tab Switcher
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.glassSurface,
                border = BorderStroke(1.dp, colors.glassBorder.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        0 to when (lang) {
                            AppLanguage.URDU -> "کاؤنٹر"
                            AppLanguage.ENGLISH -> "Counter"
                            AppLanguage.BANGLA -> "কাউন্টার"
                        },
                        1 to when (lang) {
                            AppLanguage.URDU -> "فہرست (${formatDigits(tasbihs.size, lang)})"
                            AppLanguage.ENGLISH -> "List (${formatDigits(tasbihs.size, lang)})"
                            AppLanguage.BANGLA -> "তালিকা (${formatDigits(tasbihs.size, lang)})"
                        },
                        2 to when (lang) {
                            AppLanguage.URDU -> "رپورٹ"
                            AppLanguage.ENGLISH -> "Report"
                            AppLanguage.BANGLA -> "রিপোর্ট"
                        }
                    ).forEach { (idx, label) ->
                        val active = activeTab == idx
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) colors.primaryAccent.copy(alpha = 0.16f) else androidx.compose.ui.graphics.Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clickable { activeTab = idx }
                                .testTag("tasbih_tab_$idx")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) colors.primaryAccent else colors.mutedText,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            statusFeedback?.let { msg ->
                Spacer(modifier = Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = colors.doneAccent.copy(alpha = 0.14f),
                    border = BorderStroke(0.8.dp, colors.doneAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.doneAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (activeTab) {
                0 -> Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Quick selector chips
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(tasbihs, key = { it.id }) { item ->
                            val selected = item.id == activeTasbih.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) colors.primaryAccent.copy(alpha = 0.18f) else colors.glassSurfaceStrong,
                                border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        selectedTasbihId = item.id
                                        onUpdateState(item.currentCount, item.targetCount, tasbihs.indexOf(item).coerceAtLeast(0))
                                    }
                                    .testTag("tasbih_chip_${item.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    if (item.isFavorite) {
                                        Icon(
                                            Icons.Filled.Favorite,
                                            contentDescription = when (lang) {
                                                AppLanguage.URDU -> "پسندیدہ"
                                                AppLanguage.ENGLISH -> "Favorite"
                                                AppLanguage.BANGLA -> "প্রিয়"
                                            },
                                            tint = colors.primaryAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) colors.primaryAccent else colors.titleText,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Clean Active Arabic Card (RTL, full diacritics, serene spacing)
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = activeTasbih.title,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = colors.secondaryAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = { scope.launch { repo.toggleFavorite(activeTasbih.id) } },
                                    modifier = Modifier.testTag("tasbih_fav_toggle_btn")
                                ) {
                                    Icon(
                                        imageVector = if (activeTasbih.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = when (lang) {
                                            AppLanguage.URDU -> "پسندیدہ میں محفوظ کریں"
                                            AppLanguage.ENGLISH -> "Toggle favorite"
                                            AppLanguage.BANGLA -> "প্রিয় তালিকায় রাখুন"
                                        },
                                        tint = if (activeTasbih.isFavorite) colors.primaryAccent else colors.mutedText
                                    )
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = normalizeQuranSukunForFont(activeTasbih.arabicText, settings.arabicFontKey),
                                    fontFamily = fonts.arabic,
                                    fontSize = 26.sp,
                                    lineHeight = 42.sp,
                                    textAlign = TextAlign.Center,
                                    color = colors.titleText,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("tasbih_active_arabic")
                                )
                            }
                            if (activeTasbih.meaningBn.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "معنی: ${activeTasbih.meaningBn}"
                                        AppLanguage.ENGLISH -> "Meaning: ${activeTasbih.meaningBn}"
                                        AppLanguage.BANGLA -> "অর্থ: ${activeTasbih.meaningBn}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.mutedText,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Big Tap Counter Circle
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(210.dp)
                            .graphicsLayer {
                                scaleX = circleScale
                                scaleY = circleScale
                            }
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        (if (targetReached) colors.doneAccent else colors.primaryAccent).copy(alpha = 0.22f),
                                        colors.glassSurfaceStrong
                                    )
                                )
                            )
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = colors.primaryAccent)
                            ) {
                                if (settings.hapticEnabled) {
                                    performHapticTap(context, isComplete = false, isMilestone = false)
                                }
                                scope.launch {
                                    val result = repo.incrementCountWithResult(activeTasbih.id, 1)
                                    onUpdateState(result.currentCount, result.targetCount, tasbihs.indexOf(activeTasbih).coerceAtLeast(0))
                                    val isMilestone = !result.reachedTarget && result.currentCount > 0 &&
                                        (result.currentCount % 33 == 0 || result.currentCount % 50 == 0 || result.currentCount % 100 == 0)
                                    if (settings.hapticEnabled && (result.reachedTarget || isMilestone)) {
                                        performHapticTap(context, isComplete = result.reachedTarget, isMilestone = isMilestone)
                                    }
                                    if (result.reachedTarget) {
                                        statusFeedback = when (lang) {
                                            AppLanguage.URDU -> "«${activeTasbih.title}» کا ہدف مکمل ہو گیا!"
                                            AppLanguage.ENGLISH -> "Target reached for \"${activeTasbih.title}\"!"
                                            AppLanguage.BANGLA -> "${activeTasbih.title}-এর লক্ষ্যমাত্রা পূর্ণ হয়েছে!"
                                        }
                                        if (fatimiAutoMode) {
                                            val nextId = when (activeTasbih.id) {
                                                "preset_subhanallah" -> "preset_alhamdulillah"
                                                "preset_alhamdulillah" -> "preset_allahuakbar"
                                                else -> null
                                            }
                                            if (nextId != null) selectedTasbihId = nextId
                                        }
                                    }
                                }
                            }
                            .testTag("tasbih_tap_circle")
                    ) {
                        val ringTrack = colors.glassBorder
                        val ringFill = if (targetReached) colors.doneAccent else colors.primaryAccent
                        Canvas(modifier = Modifier.size(196.dp)) {
                            drawArc(
                                color = ringTrack,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                            )
                            if (currentTarget > 0) {
                                drawArc(
                                    color = ringFill,
                                    startAngle = -90f,
                                    sweepAngle = 360f * animatedProgress,
                                    useCenter = false,
                                    style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (targetReached) {
                                Icon(
                                    Icons.Filled.CheckCircle,
                                    contentDescription = when (lang) {
                                        AppLanguage.URDU -> "مکمل"
                                        AppLanguage.ENGLISH -> "Completed"
                                        AppLanguage.BANGLA -> "সম্পন্ন"
                                    },
                                    tint = colors.doneAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = formatDigits(currentCount, lang),
                                fontSize = 48.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = colors.titleText,
                                modifier = Modifier.testTag("tasbih_count_value")
                            )
                            Text(
                                text = if (currentTarget > 0) "/ ${formatDigits(currentTarget, lang)}" else when (lang) {
                                    AppLanguage.URDU -> "لامحدود گنتی"
                                    AppLanguage.ENGLISH -> "Unlimited"
                                    AppLanguage.BANGLA -> "অসীম গণনা"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.mutedText
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "کل: ${formatDigits(activeTasbih.totalLifetimeCount.toInt(), lang)}"
                                    AppLanguage.ENGLISH -> "Total: ${formatDigits(activeTasbih.totalLifetimeCount.toInt(), lang)}"
                                    AppLanguage.BANGLA -> "মোট: ${formatDigits(activeTasbih.totalLifetimeCount.toInt(), lang)}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondaryAccent
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Controls: -1, Target chips, Reset (with confirmation)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.glassSurfaceStrong,
                            border = BorderStroke(1.dp, colors.glassBorder),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    scope.launch { repo.decrementCount(activeTasbih.id) }
                                }
                                .testTag("tasbih_decrement_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                val minusLabel = when (lang) {
                                    AppLanguage.URDU -> "۱ کم کریں"
                                    AppLanguage.ENGLISH -> "-1"
                                    AppLanguage.BANGLA -> "১ কমান"
                                }
                                Icon(Icons.Filled.Remove, contentDescription = minusLabel, tint = colors.titleText, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(minusLabel, style = MaterialTheme.typography.labelMedium, color = colors.titleText)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showResetConfirm = true }
                                .testTag("tasbih_reset_btn")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                val resetLabel = when (lang) {
                                    AppLanguage.URDU -> "ری سیٹ"
                                    AppLanguage.ENGLISH -> "Reset"
                                    AppLanguage.BANGLA -> "রিসেট"
                                }
                                Icon(Icons.Filled.Refresh, contentDescription = resetLabel, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(resetLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item(key = "fatimi_auto_toggle") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (fatimiAutoMode) colors.doneAccent.copy(alpha = 0.16f) else colors.glassSurface,
                                border = BorderStroke(1.dp, if (fatimiAutoMode) colors.doneAccent else colors.glassBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable {
                                        fatimiAutoMode = !fatimiAutoMode
                                        if (fatimiAutoMode) selectedTasbihId = "preset_subhanallah"
                                    }
                                    .testTag("tasbih_fatimi_mode_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.AutoMode,
                                        contentDescription = null,
                                        tint = if (fatimiAutoMode) colors.doneAccent else colors.mutedText,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> if (fatimiAutoMode) "فاطمی آن" else "فاطمی"
                                            AppLanguage.ENGLISH -> if (fatimiAutoMode) "Fatimi ON" else "Fatimi"
                                            AppLanguage.BANGLA -> if (fatimiAutoMode) "ফাতেমী চালু" else "ফাতেমী অটো"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (fatimiAutoMode) colors.doneAccent else colors.titleText,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        itemsIndexed(FREE_TASBIH_TARGETS) { _, t ->
                            val selected = currentTarget == t
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) colors.secondaryAccent.copy(alpha = 0.18f) else colors.glassSurface,
                                border = BorderStroke(1.dp, if (selected) colors.secondaryAccent else colors.glassBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { scope.launch { repo.updateTarget(activeTasbih.id, t) } }
                                    .testTag("tasbih_target_$t")
                            ) {
                                Text(
                                    text = if (t == 0) when (lang) {
                                        AppLanguage.URDU -> "لامحدود"
                                        AppLanguage.ENGLISH -> "Infinite"
                                        AppLanguage.BANGLA -> "অসীম"
                                    } else formatDigits(t, lang),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) colors.secondaryAccent else colors.titleText,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }

                1 -> Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "تسبیح تلاش کریں (نام، عربی یا معنی)"
                                    AppLanguage.ENGLISH -> "Search tasbih (name, Arabic or meaning)"
                                    AppLanguage.BANGLA -> "তাসবীহ খুঁজুন (নাম, আরবি বা অর্থ)"
                                }
                            )
                        },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasbih_search_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TASBIH_CATEGORY_KEYS) { key ->
                            val active = selectedCategory == key
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (active) colors.primaryAccent.copy(alpha = 0.18f) else colors.glassSurfaceStrong,
                                border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { selectedCategory = key }
                                    .testTag("tasbih_cat_$key")
                            ) {
                                Text(
                                    text = tasbihCategoryLabel(key, lang),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) colors.primaryAccent else colors.titleText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                    ) {
                        items(filteredTasbihs, key = { it.id }) { item ->
                            LiquidGlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedTasbihId = item.id
                                        activeTab = 0
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.titleText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = item.arabicText,
                                                fontFamily = fonts.arabic,
                                                fontSize = 18.sp,
                                                color = colors.primaryAccent,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                        val targetLabel = if (item.targetCount > 0) {
                                            formatDigits(item.targetCount, lang)
                                        } else {
                                            when (lang) {
                                                AppLanguage.URDU -> "لامحدود"
                                                AppLanguage.ENGLISH -> "Infinite"
                                                AppLanguage.BANGLA -> "অসীম"
                                            }
                                        }
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "موجودہ: ${formatDigits(item.currentCount, lang)} / $targetLabel • کل: ${formatDigits(item.totalLifetimeCount.toInt(), lang)}"
                                                AppLanguage.ENGLISH -> "Current: ${formatDigits(item.currentCount, lang)} / $targetLabel • Total: ${formatDigits(item.totalLifetimeCount.toInt(), lang)}"
                                                AppLanguage.BANGLA -> "বর্তমান: ${formatDigits(item.currentCount, lang)} / $targetLabel • মোট: ${formatDigits(item.totalLifetimeCount.toInt(), lang)}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
                                    }
                                    IconButton(onClick = { scope.launch { repo.toggleFavorite(item.id) } }) {
                                        Icon(
                                            imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                            contentDescription = when (lang) {
                                                AppLanguage.URDU -> "پسندیدہ"
                                                AppLanguage.ENGLISH -> "Favorite"
                                                AppLanguage.BANGLA -> "প্রিয়"
                                            },
                                            tint = if (item.isFavorite) colors.primaryAccent else colors.mutedText
                                        )
                                    }
                                    if (!item.isBuiltIn) {
                                        IconButton(onClick = { editingTasbih = item }) {
                                            Icon(
                                                Icons.Filled.Edit,
                                                contentDescription = when (lang) {
                                                    AppLanguage.URDU -> "ترمیم"
                                                    AppLanguage.ENGLISH -> "Edit"
                                                    AppLanguage.BANGLA -> "সম্পাদনা"
                                                },
                                                tint = colors.secondaryAccent
                                            )
                                        }
                                        IconButton(onClick = { deletingTasbih = item }) {
                                            Icon(
                                                Icons.Filled.Delete,
                                                contentDescription = when (lang) {
                                                    AppLanguage.URDU -> "حذف کریں"
                                                    AppLanguage.ENGLISH -> "Delete"
                                                    AppLanguage.BANGLA -> "মুছুন"
                                                },
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TasbihStatCard(
                            when (lang) { AppLanguage.URDU -> "آج"; AppLanguage.ENGLISH -> "Today"; AppLanguage.BANGLA -> "আজ" },
                            formatDigits(report.todayCount, lang),
                            Modifier.weight(1f)
                        )
                        TasbihStatCard(
                            when (lang) { AppLanguage.URDU -> "۷ دن"; AppLanguage.ENGLISH -> "7 Days"; AppLanguage.BANGLA -> "৭ দিন" },
                            formatDigits(report.weekCount, lang),
                            Modifier.weight(1f)
                        )
                        TasbihStatCard(
                            when (lang) { AppLanguage.URDU -> "۳۰ دن"; AppLanguage.ENGLISH -> "30 Days"; AppLanguage.BANGLA -> "৩০ দিন" },
                            formatDigits(report.monthCount, lang),
                            Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TasbihStatCard(
                            when (lang) { AppLanguage.URDU -> "کل (مجموعی)"; AppLanguage.ENGLISH -> "Lifetime"; AppLanguage.BANGLA -> "মোট (সর্বকালীন)" },
                            formatDigits(report.lifetimeCount.toInt(), lang),
                            Modifier.weight(1f)
                        )
                        TasbihStatCard(
                            when (lang) { AppLanguage.URDU -> "آج مکمل"; AppLanguage.ENGLISH -> "Done Today"; AppLanguage.BANGLA -> "আজ সম্পন্ন" },
                            formatDigits(report.completedSessionsToday, lang),
                            Modifier.weight(1f)
                        )
                        TasbihStatCard(
                            when (lang) { AppLanguage.URDU -> "فعال دن"; AppLanguage.ENGLISH -> "Active Days"; AppLanguage.BANGLA -> "সক্রিয় দিন" },
                            formatDigits(report.activeDaysThisMonth, lang),
                            Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.BarChart, contentDescription = null, tint = colors.primaryAccent, modifier = Modifier.size(18.dp))
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "تاریخ (ترمیم و حذف)"
                                AppLanguage.ENGLISH -> "History (Edit & Delete)"
                                AppLanguage.BANGLA -> "ইতিহাস (সম্পাদনা ও মুছুন)"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.titleText
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    if (history.isEmpty()) {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "ابھی تک کسی مکمل یا ری سیٹ شدہ تسبیح کا ریکارڈ نہیں ہے۔"
                                AppLanguage.ENGLISH -> "No completed or reset tasbih history yet."
                                AppLanguage.BANGLA -> "এখনো কোনো সম্পন্ন বা রিসেট করা তাসবীহের ইতিহাস নেই।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 240.dp)
                        ) {
                            items(history, key = { it.id }) { h ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.glassSurfaceStrong,
                                    border = BorderStroke(0.8.dp, colors.glassBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = when (lang) {
                                                    AppLanguage.URDU -> "${h.tasbihTitle} — ${formatDigits(h.countDelta, lang)} بار"
                                                    AppLanguage.ENGLISH -> "${h.tasbihTitle} — ${formatDigits(h.countDelta, lang)}x"
                                                    AppLanguage.BANGLA -> "${h.tasbihTitle} — ${formatDigits(h.countDelta, lang)} বার"
                                                },
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.titleText
                                            )
                                            Text(
                                                text = "${h.dateKey} • ${h.note.ifBlank { h.action }}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mutedText
                                            )
                                        }
                                        IconButton(onClick = { editingHistory = h }) {
                                            Icon(
                                                Icons.Filled.Edit,
                                                contentDescription = when (lang) {
                                                    AppLanguage.URDU -> "ریکارڈ میں ترمیم"
                                                    AppLanguage.ENGLISH -> "Edit history"
                                                    AppLanguage.BANGLA -> "ইতিহাস সম্পাদনা"
                                                },
                                                tint = colors.secondaryAccent
                                            )
                                        }
                                        IconButton(onClick = { scope.launch { repo.deleteHistoryEntry(h.id) } }) {
                                            Icon(
                                                Icons.Filled.Delete,
                                                contentDescription = when (lang) {
                                                    AppLanguage.URDU -> "ریکارڈ حذف کریں"
                                                    AppLanguage.ENGLISH -> "Delete history"
                                                    AppLanguage.BANGLA -> "ইতিহাস মুছুন"
                                                },
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "کاؤنٹر ری سیٹ کی تصدیق"
                        AppLanguage.ENGLISH -> "Confirm Counter Reset"
                        AppLanguage.BANGLA -> "কাউন্টার রিসেট নিশ্চিত করুন"
                    }
                )
            },
            text = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "کیا آپ «${activeTasbih.title}» کی موجودہ گنتی (${formatDigits(currentCount, lang)}) صفر کرنا چاہتے ہیں؟ آپ کی کل مجموعی گنتی محفوظ رہے گی۔"
                        AppLanguage.ENGLISH -> "Reset current count (${formatDigits(currentCount, lang)}) for \"${activeTasbih.title}\" to 0? Your lifetime total will remain saved."
                        AppLanguage.BANGLA -> "«${activeTasbih.title}»-এর বর্তমান গণনা (${formatDigits(currentCount, lang)}) ০-এ রিসেট করতে চান? আপনার সর্বকালীন মোট গণনা অক্ষত থাকবে।"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        scope.launch {
                            repo.resetCurrentCount(activeTasbih.id)
                            statusFeedback = when (lang) {
                                AppLanguage.URDU -> "کاؤنٹر ری سیٹ ہو گیا (کل گنتی محفوظ ہے)۔"
                                AppLanguage.ENGLISH -> "Counter reset (lifetime total preserved)."
                                AppLanguage.BANGLA -> "কাউন্টার রিসেট করা হয়েছে (মোট গণনা সংরক্ষিত আছে)।"
                            }
                        }
                    },
                    modifier = Modifier.testTag("tasbih_reset_confirm_btn")
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "ری سیٹ کریں"
                            AppLanguage.ENGLISH -> "Reset"
                            AppLanguage.BANGLA -> "রিসেট করুন"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                            AppLanguage.BANGLA -> "বাতিল"
                        }
                    )
                }
            }
        )
    }

    if (showCreateDialog || editingTasbih != null) {
        CustomTasbihEditorDialog(
            initial = editingTasbih,
            lang = lang,
            onDismiss = {
                showCreateDialog = false
                editingTasbih = null
            },
            onSave = { title, arabic, meaning, category, targetVal ->
                scope.launch {
                    val res = if (editingTasbih == null) {
                        repo.createCustomTasbih(title, arabic, meaning, category, targetVal)
                    } else {
                        repo.updateCustomTasbih(editingTasbih!!.id, title, arabic, meaning, category, targetVal)
                    }
                    res.onSuccess { saved ->
                        selectedTasbihId = saved.id
                        showCreateDialog = false
                        editingTasbih = null
                        statusFeedback = when (lang) {
                            AppLanguage.URDU -> "تسبیح کامیابی سے محفوظ ہو گئی۔"
                            AppLanguage.ENGLISH -> "Tasbih saved successfully."
                            AppLanguage.BANGLA -> "তাসবীহটি সফলভাবে সংরক্ষিত হয়েছে।"
                        }
                        activeTab = 0
                    }.onFailure { err ->
                        statusFeedback = err.message
                    }
                }
            }
        )
    }

    deletingTasbih?.let { targetDel ->
        AlertDialog(
            onDismissRequest = { deletingTasbih = null },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "اپنی تسبیح حذف کریں؟"
                        AppLanguage.ENGLISH -> "Delete custom tasbih?"
                        AppLanguage.BANGLA -> "কাস্টম তাসবীহ মুছবেন?"
                    }
                )
            },
            text = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "«${targetDel.title}» اور اس کا ریکارڈ مستقل طور پر حذف ہو جائے گا۔"
                        AppLanguage.ENGLISH -> "\"${targetDel.title}\" and its count history will be permanently deleted."
                        AppLanguage.BANGLA -> "«${targetDel.title}» এবং এর গণনার ইতিহাস স্থায়ীভাবে মুছে যাবে।"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = targetDel.id
                        deletingTasbih = null
                        scope.launch {
                            repo.deleteCustomTasbih(id)
                            if (selectedTasbihId == id) selectedTasbihId = null
                            statusFeedback = when (lang) {
                                AppLanguage.URDU -> "تسبیح حذف کر دی گئی۔"
                                AppLanguage.ENGLISH -> "Custom tasbih deleted."
                                AppLanguage.BANGLA -> "কাস্টম তাসবীহ মুছে ফেলা হয়েছে।"
                            }
                        }
                    }
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "حذف کریں"
                            AppLanguage.ENGLISH -> "Delete"
                            AppLanguage.BANGLA -> "মুছে ফেলুন"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingTasbih = null }) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                            AppLanguage.BANGLA -> "বাতিল"
                        }
                    )
                }
            }
        )
    }

    editingHistory?.let { hist ->
        var newCountStr by remember(hist) { mutableStateOf(hist.countDelta.toString()) }
        var newNote by remember(hist) { mutableStateOf(hist.note) }
        AlertDialog(
            onDismissRequest = { editingHistory = null },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "ریکارڈ میں ترمیم"
                        AppLanguage.ENGLISH -> "Edit History"
                        AppLanguage.BANGLA -> "ইতিহাস সম্পাদনা"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newCountStr,
                        onValueChange = { newCountStr = it.filter(Char::isDigit) },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "گنتی"
                                    AppLanguage.ENGLISH -> "Count"
                                    AppLanguage.BANGLA -> "গণনা সংখ্যা"
                                }
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newNote,
                        onValueChange = { newNote = it },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "نوٹ"
                                    AppLanguage.ENGLISH -> "Note"
                                    AppLanguage.BANGLA -> "নোট"
                                }
                            )
                        },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val cnt = newCountStr.toIntOrNull() ?: hist.countDelta
                    editingHistory = null
                    scope.launch { repo.updateHistoryEntry(hist.id, cnt, newNote) }
                }) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "محفوظ کریں"
                            AppLanguage.ENGLISH -> "Save"
                            AppLanguage.BANGLA -> "সংরক্ষণ করুন"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { editingHistory = null }) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "منسوخ"
                            AppLanguage.ENGLISH -> "Cancel"
                            AppLanguage.BANGLA -> "বাতিল"
                        }
                    )
                }
            }
        )
    }
}

@Composable
private fun TasbihStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.glassSurfaceStrong,
        border = BorderStroke(0.9.dp, colors.glassBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = colors.primaryAccent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.mutedText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CustomTasbihEditorDialog(
    initial: CustomTasbihEntity?,
    lang: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (title: String, arabic: String, meaning: String, category: String, target: Int) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var arabic by remember(initial) { mutableStateOf(initial?.arabicText.orEmpty()) }
    var meaning by remember(initial) { mutableStateOf(initial?.meaningBn.orEmpty()) }
    var targetStr by remember(initial) { mutableStateOf((initial?.targetCount ?: 33).toString()) }
    var category by remember(initial) { mutableStateOf(initial?.category ?: "custom") }
    val validation = remember(arabic) {
        if (arabic.isBlank()) null else ArabicTextValidator.validateCustomTasbihArabic(arabic)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                when (lang) {
                    AppLanguage.URDU -> if (initial == null) "نئی تسبیح شامل کریں" else "تسبیح میں ترمیم"
                    AppLanguage.ENGLISH -> if (initial == null) "Add Custom Tasbih" else "Edit Tasbih"
                    AppLanguage.BANGLA -> if (initial == null) "নতুন তাসবীহ যোগ করুন" else "তাসবীহ সম্পাদনা"
                }
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "عنوان (مثلاً: درود و سلام)"
                                AppLanguage.ENGLISH -> "Title (e.g., Durood & Salam)"
                                AppLanguage.BANGLA -> "শিরোনাম (যেমন: দরূদ ও সালাম)"
                            }
                        )
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("custom_tasbih_title_input")
                )
                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "خالص عربی متن (اعراب کے ساتھ)"
                                AppLanguage.ENGLISH -> "Pure Arabic text (with diacritics)"
                                AppLanguage.BANGLA -> "বিশুদ্ধ আরবি লেখা (হরকতসহ)"
                            }
                        )
                    },
                    isError = validation != null && !validation.isValid,
                    supportingText = {
                        if (validation != null && !validation.isValid) {
                            Text(validation.errorMessageBn.orEmpty(), color = MaterialTheme.colorScheme.error)
                        } else {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "عربی خانے میں تلفظ یا مخفف علامات لکھنا ممنوع ہے۔"
                                    AppLanguage.ENGLISH -> "Transliteration or abbreviated symbols are not allowed in the Arabic field."
                                    AppLanguage.BANGLA -> "আরবি ঘরে বাংলা উচ্চারণ বা সংক্ষিপ্ত চিহ্ন লেখা নিষিদ্ধ।"
                                }
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("custom_tasbih_arabic_input")
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "معنی (اختیاری)"
                                AppLanguage.ENGLISH -> "Meaning (optional)"
                                AppLanguage.BANGLA -> "বাংলা অর্থ (ঐচ্ছিক)"
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().testTag("custom_tasbih_meaning_input")
                )
                OutlinedTextField(
                    value = targetStr,
                    onValueChange = { targetStr = it.filter(Char::isDigit) },
                    label = {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "روزانہ ہدف (۰ = لامحدود)"
                                AppLanguage.ENGLISH -> "Daily target (0 = Infinite)"
                                AppLanguage.BANGLA -> "দৈনিক লক্ষ্যমাত্রা (০ = অসীম)"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("zikr", "durood", "istighfar", "dua", "custom")) { k ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (category == k) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { category = k }
                        ) {
                            Text(
                                tasbihCategoryLabel(k, lang),
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank() && (validation?.isValid == true),
                onClick = {
                    onSave(title, arabic, meaning, category, targetStr.toIntOrNull() ?: 33)
                },
                modifier = Modifier.testTag("custom_tasbih_save_btn")
            ) {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "محفوظ کریں"
                        AppLanguage.ENGLISH -> "Save"
                        AppLanguage.BANGLA -> "সংরক্ষণ করুন"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "منسوخ"
                        AppLanguage.ENGLISH -> "Cancel"
                        AppLanguage.BANGLA -> "বাতিল"
                    }
                )
            }
        }
    )
}
