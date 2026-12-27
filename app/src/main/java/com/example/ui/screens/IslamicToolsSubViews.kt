package com.example.ui.screens

import android.util.Log
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AmalStreakCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.ChillaTrackerItem
import com.example.data.model.IslamicContentBank
import com.example.data.model.PersonalDuaItem
import com.example.data.model.QazaNamazCounts
import com.example.data.model.QuizTopic
import com.example.data.model.TaharahKitabBank
import com.example.i18n.formatDigits
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.ui.theme.contrastOnAccent
import kotlin.math.roundToInt

@Composable
fun MorningEveningAdhkarSubView(onShowMessage: (String) -> Unit) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val lang = LocalAppSettings.current.language

    var periodFilter by remember { mutableStateOf("morning") }
    val counts = remember { mutableStateMapOf<String, Int>() }
    val list = remember(periodFilter) {
        IslamicContentBank.MORNING_EVENING_ADHKAR.filter { it.period == "both" || it.period == periodFilter }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "adhkar_period_switch") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val adhkarTabs = when (lang) {
                    AppLanguage.URDU -> listOf("morning" to "صبح کے اذکار", "evening" to "شام کے اذکار")
                    AppLanguage.ENGLISH -> listOf("morning" to "Morning Adhkar", "evening" to "Evening Adhkar")
                    AppLanguage.BANGLA -> listOf("morning" to "সকালের আযকার", "evening" to "সন্ধ্যার আযকার")
                }
                adhkarTabs.forEach { (key, label) ->
                    val selected = periodFilter == key
                    Surface(
                        onClick = { periodFilter = key },
                        shape = CircleShape,
                        color = if (selected) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        items(list, key = { it.id }) { entry ->
            val current = counts[entry.id] ?: 0
            val done = current >= entry.targetCount
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = if (done) colors.doneAccent.copy(alpha = 0.55f) else colors.glassBorder,
                onClick = {
                    val next = if (current < entry.targetCount) current + 1 else entry.targetCount
                    counts[entry.id] = next
                },
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = entry.titleBn,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (done) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.doneAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Surface(
                                onClick = { if (done) counts[entry.id] = 0 else counts[entry.id] = current + 1 },
                                shape = CircleShape,
                                color = (if (done) colors.doneAccent else colors.primaryAccent).copy(alpha = 0.16f),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    text = if (done) {
                                        when (lang) {
                                            AppLanguage.BANGLA -> "সম্পন্ন • রিসেট"
                                            AppLanguage.URDU -> "مکمل • ری سیٹ"
                                            AppLanguage.ENGLISH -> "Done • Reset"
                                        }
                                    } else {
                                        "${formatDigits(current, lang)}/${formatDigits(entry.targetCount, lang)}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (done) colors.doneAccent else colors.primaryAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = entry.arabic,
                            fontFamily = fonts.arabic,
                            fontSize = 23.sp,
                            lineHeight = 42.sp,
                            color = colors.titleText,
                            textAlign = TextAlign.Right,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                        )
                    }
                    Text(
                        text = entry.meaningBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "${entry.reference}، گنتی کے لیے کارڈ پر ٹیپ کریں"
                            AppLanguage.ENGLISH -> "${entry.reference} • Tap card to count"
                            AppLanguage.BANGLA -> "${entry.reference}, কার্ডে ট্যাপ করে গণনা করুন"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
            }
        }
    }
}

@Composable
fun ChillaTrackerSubView(
    items: List<ChillaTrackerItem>,
    onAdd: (String, Int, Int, String) -> Unit,
    onToggleToday: (String) -> Unit,
    onDelete: (String) -> Unit,
    onUpdateDayNote: (String, Int, String) -> Unit = { _, _, _ -> }
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val todayKey = remember { AmalStreakCalculator.todayDateKey() }
    var showAddDialog by remember { mutableStateOf(false) }
    var activeNoteChilla by remember { mutableStateOf<ChillaTrackerItem?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "chilla_add_btn") {
            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("add_chilla_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = when (lang) {
                        AppLanguage.URDU -> "نیا چلہ / ختم شروع کریں (7/11/21/40 دن)"
                        AppLanguage.ENGLISH -> "Start New Chilla / Khatam (7/11/21/40 days)"
                        AppLanguage.BANGLA -> "নতুন চিল্লা / খতম শুরু করুন (৭/১১/২১/৪০ দিন)"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (items.isEmpty()) {
            item(key = "chilla_empty") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "کوئی بھی 7، 11، 21 یا 40 دن کا چلہ (مثلاً درود شریف، استغفار، سورہ واقعہ) یہاں شامل کریں اور روزانہ ایک ٹیپ سے مکمل کریں۔"
                            AppLanguage.ENGLISH -> "Add any 7, 11, 21, or 40-day Chilla (e.g., Durood Sharif, Istighfar, Surah Waqiah) and mark each day complete with one tap."
                            AppLanguage.BANGLA -> "যেকোনো ৭, ১১, ২১ বা ৪০ দিনের চিল্লা (যেমন: দুরূদ শরীফ, ইস্তিগফার, সূরা ওয়াকিয়া) এখানে যোগ করে প্রতিদিন ১-ট্যাপে সম্পন্ন মার্ক করতে পারবেন।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText
                    )
                }
            }
        }

        items(items, key = { it.id }) { chilla ->
            val doneToday = todayKey in chilla.completedDates
            val progress = (chilla.completedDaysCount.toFloat() / chilla.totalDays.coerceAtLeast(1)).coerceIn(0f, 1f)
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderColor = if (doneToday) colors.doneAccent.copy(alpha = 0.55f) else colors.glassBorder,
                contentPadding = PaddingValues(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chilla.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "${formatDigits(chilla.completedDaysCount, lang)} / ${formatDigits(chilla.totalDays, lang)} دن، باقی ${formatDigits(chilla.remainingDays, lang)} دن"
                                    AppLanguage.ENGLISH -> "${chilla.completedDaysCount} / ${chilla.totalDays} days • ${chilla.remainingDays} left"
                                    AppLanguage.BANGLA -> "${formatDigits(chilla.completedDaysCount, lang)} / ${formatDigits(chilla.totalDays, lang)} দিন, বাকি ${formatDigits(chilla.remainingDays, lang)} দিন"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = if (chilla.isFinished) colors.doneAccent else colors.primaryAccent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        IconButton(onClick = { onDelete(chilla.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = colors.mutedText)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = if (doneToday || chilla.isFinished) colors.doneAccent else colors.primaryAccent,
                        trackColor = colors.glassBorder.copy(alpha = 0.35f)
                    )
                    Surface(
                        onClick = { onToggleToday(chilla.id) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (doneToday) colors.doneAccent.copy(alpha = 0.16f) else colors.primaryAccent.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, if (doneToday) colors.doneAccent else colors.primaryAccent),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (doneToday) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (doneToday) colors.doneAccent else colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> if (doneToday) "آج کا چلہ مکمل ہو گیا" else "آج کا عمل مکمل نشان زد کریں"
                                    AppLanguage.ENGLISH -> if (doneToday) "Today's Chilla Completed" else "Mark Today Complete"
                                    AppLanguage.BANGLA -> if (doneToday) "আজকের চিল্লা সম্পন্ন হয়েছে" else "আজকের আমল সম্পন্ন মার্ক করুন"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (doneToday) colors.doneAccent else colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Surface(
                        onClick = { activeNoteChilla = chilla },
                        shape = RoundedCornerShape(12.dp),
                        color = colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, colors.glassBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("chilla_day_notes_btn_${chilla.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "یومیہ نوٹس (${formatDigits(chilla.dayNotes.size, lang)})"
                                    AppLanguage.ENGLISH -> "Day Notes (${chilla.dayNotes.size})"
                                    AppLanguage.BANGLA -> "দিনের নোট (${formatDigits(chilla.dayNotes.size, lang)})"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var days by remember { mutableIntStateOf(40) }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "نیا چلہ شامل کریں"
                        AppLanguage.ENGLISH -> "Add New Chilla"
                        AppLanguage.BANGLA -> "নতুন চিল্লা যোগ করুন"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "عمل کا نام (مثلاً درودِ تاج / یا لطیفُ)"
                                    AppLanguage.ENGLISH -> "Amal name (e.g. Durood-e-Taj / Ya Latifu)"
                                    AppLanguage.BANGLA -> "আমলের নাম (যেমন: দুরূদে তাজ / ইয়া লতীফু)"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(7, 11, 21, 40).forEach { d ->
                            val sel = days == d
                            Surface(
                                onClick = { days = d },
                                shape = CircleShape,
                                color = if (sel) colors.primaryAccent else colors.glassSurface,
                                border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "${formatDigits(d, lang)} دن"
                                        AppLanguage.ENGLISH -> "${d}d"
                                        AppLanguage.BANGLA -> "${formatDigits(d, lang)} দিন"
                                    },
                                    color = if (sel) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "نوٹ / وقت (اختیاری)"
                                    AppLanguage.ENGLISH -> "Note / Waqt (Optional)"
                                    AppLanguage.BANGLA -> "নোট / ওয়াক্ত (ঐচ্ছিক)"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAdd(title.trim(), days, 1, note.trim())
                            showAddDialog = false
                        }
                    }
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "شروع کریں"
                            AppLanguage.ENGLISH -> "Start"
                            AppLanguage.BANGLA -> "শুরু করুন"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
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

    activeNoteChilla?.let { target ->
        val latest = items.firstOrNull { it.id == target.id } ?: target
        val maxDays = latest.totalDays.coerceAtLeast(1)
        val initialDay = (latest.completedDaysCount + if (todayKey in latest.completedDates) 0 else 1).coerceIn(1, maxDays)
        var selectedDay by remember(latest.id) { mutableIntStateOf(initialDay) }
        var noteDraft by remember(latest.id, selectedDay) {
            mutableStateOf(latest.dayNotes[selectedDay].orEmpty())
        }
        AlertDialog(
            onDismissRequest = { activeNoteChilla = null },
            modifier = Modifier.testTag("chilla_day_note_dialog"),
            title = {
                Text(
                    text = "${latest.title} • ${when (lang) {
                        AppLanguage.URDU -> "یومیہ نوٹ"
                        AppLanguage.ENGLISH -> "Day Notes"
                        AppLanguage.BANGLA -> "দিনের নোট"
                    }}",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = { if (selectedDay > 1) selectedDay -= 1 },
                            enabled = selectedDay > 1,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chilla_day_prev_btn")
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Previous Day")
                        }
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "دن ${formatDigits(selectedDay, lang)} / ${formatDigits(maxDays, lang)}"
                                AppLanguage.ENGLISH -> "Day $selectedDay / $maxDays"
                                AppLanguage.BANGLA -> "দিন ${formatDigits(selectedDay, lang)} / ${formatDigits(maxDays, lang)}"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { if (selectedDay < maxDays) selectedDay += 1 },
                            enabled = selectedDay < maxDays,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chilla_day_next_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Next Day")
                        }
                    }
                    OutlinedTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it.take(300) },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "اس دن کی دعا یا تاثرات"
                                    AppLanguage.ENGLISH -> "Reflection or dua note for this day"
                                    AppLanguage.BANGLA -> "এই দিনের অনুভূতি বা দোয়া নোট"
                                }
                            )
                        },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chilla_day_note_input")
                    )
                    if (latest.dayNotes.isNotEmpty()) {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "محفوظ نوٹس:"
                                AppLanguage.ENGLISH -> "Saved Notes:"
                                AppLanguage.BANGLA -> "সংরক্ষিত নোটসমূহ:"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.mutedText,
                            fontWeight = FontWeight.Bold
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            latest.dayNotes.entries.sortedBy { it.key }.take(5).forEach { (dayNum, txt) ->
                                Surface(
                                    onClick = { selectedDay = dayNum },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (dayNum == selectedDay) colors.primaryAccent.copy(alpha = 0.14f) else colors.glassSurface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> "دن ${formatDigits(dayNum, lang)}: $txt"
                                            AppLanguage.ENGLISH -> "Day $dayNum: $txt"
                                            AppLanguage.BANGLA -> "দিন ${formatDigits(dayNum, lang)}: $txt"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.titleText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateDayNote(latest.id, selectedDay, noteDraft.trim())
                        activeNoteChilla = null
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chilla_day_note_save_btn")
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "محفوظ کریں"
                            AppLanguage.ENGLISH -> "Save Note"
                            AppLanguage.BANGLA -> "সেভ করুন"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { activeNoteChilla = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "بند کریں"
                            AppLanguage.ENGLISH -> "Close"
                            AppLanguage.BANGLA -> "বন্ধ করুন"
                        }
                    )
                }
            }
        )
    }
}

@Composable
fun PersonalDuaBoardSubView(
    items: List<PersonalDuaItem>,
    onAdd: (String, String, String) -> Unit,
    onToggleToday: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    var showAdd by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "dua_board_add_btn") {
            Button(
                onClick = { showAdd = true },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("add_personal_dua_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "ذاتی دعا / حاجت شامل کریں"
                        AppLanguage.ENGLISH -> "Add Personal Dua / Request"
                        AppLanguage.BANGLA -> "ব্যক্তিগত দোয়া / হাজত যোগ করুন"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
        if (items.isEmpty()) {
            item(key = "dua_board_empty") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> "والدین، خاندان، بیمار رشتہ داروں یا اپنی خاص حاجتوں کی فہرست یہاں محفوظ رکھیں تاکہ مناجات کے وقت یاد رہیں۔"
                            AppLanguage.ENGLISH -> "Save personal dua requests for parents, family, the sick, or your own needs so they stay in mind during supplication."
                            AppLanguage.BANGLA -> "মা-বাবা, পরিবার, অসুস্থ আত্মীয় বা নিজের বিশেষ হাজতের দোয়ার তালিকা এখানে লিখে রাখুন। মুনাজাতের সময় এক নজরে মনে পড়ে যাবে।"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedText
                    )
                }
            }
        }
        items(items, key = { it.id }) { dua ->
            LiquidGlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderColor = if (dua.prayedToday) colors.doneAccent.copy(alpha = 0.55f) else colors.glassBorder,
                onClick = { onToggleToday(dua.id) },
                contentPadding = PaddingValues(13.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (dua.prayedToday) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (dua.prayedToday) colors.doneAccent else colors.primaryAccent
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dua.title, style = MaterialTheme.typography.titleSmall, color = colors.titleText, fontWeight = FontWeight.Bold)
                        if (dua.forWhom.isNotBlank()) {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "جن کے لیے: ${dua.forWhom}"
                                    AppLanguage.ENGLISH -> "For: ${dua.forWhom}"
                                    AppLanguage.BANGLA -> "যার জন্য: ${dua.forWhom}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primaryAccent
                            )
                        }
                        if (dua.note.isNotBlank()) {
                            Text(dua.note, style = MaterialTheme.typography.bodySmall, color = colors.mutedText)
                        }
                    }
                    IconButton(onClick = { onDelete(dua.id) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = colors.mutedText)
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var forWhom by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "ذاتی دعا لکھیں"
                        AppLanguage.ENGLISH -> "Write Personal Dua"
                        AppLanguage.BANGLA -> "ব্যক্তিগত দোয়া লিখুন"
                    },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "دعا کا موضوع / حاجت"
                                    AppLanguage.ENGLISH -> "Dua topic / need"
                                    AppLanguage.BANGLA -> "দোয়ার বিষয় / হাজত"
                                }
                            )
                        },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = forWhom,
                        onValueChange = { forWhom = it },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "جن کے لیے (والدین/خاندان/ذاتی)"
                                    AppLanguage.ENGLISH -> "For whom (Parents/Family/Self)"
                                    AppLanguage.BANGLA -> "যার জন্য (মা-বাবা/পরিবার/নিজের)"
                                }
                            )
                        },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "تفصیلی نوٹ (اختیاری)"
                                    AppLanguage.ENGLISH -> "Detailed note (Optional)"
                                    AppLanguage.BANGLA -> "বিস্তারিত নোট (ঐচ্ছিক)"
                                }
                            )
                        }
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onAdd(title.trim(), forWhom.trim(), note.trim())
                        showAdd = false
                    }
                }) {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "محفوظ کریں"
                            AppLanguage.ENGLISH -> "Save"
                            AppLanguage.BANGLA -> "সংরক্ষণ"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdd = false }) {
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
fun AsmaulHusnaSubView(onShowMessage: (String) -> Unit) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val lang = LocalAppSettings.current.language

    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) IslamicContentBank.ASMAUL_HUSNA
        else IslamicContentBank.ASMAUL_HUSNA.filter {
            it.arabic.contains(q) || it.transliterationBn.lowercase().contains(q) ||
                it.meaningBn.lowercase().contains(q) || it.virtueBn.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "asma_search") {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        when (lang) {
                            AppLanguage.URDU -> "نام، معنی یا فضیلت تلاش کریں..."
                            AppLanguage.ENGLISH -> "Search name, meaning, or virtue..."
                            AppLanguage.BANGLA -> "নাম, অর্থ বা ফযীলত খুঁজুন..."
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(filtered, key = { it.number }) { entry ->
            LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = PaddingValues(13.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(shape = CircleShape, color = colors.primaryAccent.copy(alpha = 0.14f)) {
                        Text(
                            text = formatDigits(entry.number, lang),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = entry.meaningBn,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = entry.virtueBn,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedText
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = entry.arabic,
                            fontFamily = fonts.arabic,
                            fontSize = 22.sp,
                            lineHeight = 40.sp,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorsHubSubView(
    qazaCounts: QazaNamazCounts,
    onUpdateQaza: (QazaNamazCounts) -> Unit,
    qazaTransactions: List<com.example.data.local.QazaTransactionEntity> = emptyList(),
    onConfirmQazaPrayed: (waqtId: String, note: String) -> Unit = { waqt, _ ->
        val next = com.example.data.repository.NamazTrackingRepository.decrementCount(qazaCounts, waqt, 1)
        onUpdateQaza(next)
    },
    onSetInitialQazaBalance: (QazaNamazCounts) -> Unit = onUpdateQaza,
    onAddQazaBalance: (waqtId: String, delta: Int, note: String) -> Unit = { waqt, delta, _ ->
        val next = if (delta >= 0) com.example.data.repository.NamazTrackingRepository.incrementCount(qazaCounts, waqt, delta)
        else com.example.data.repository.NamazTrackingRepository.decrementCount(qazaCounts, waqt, -delta)
        onUpdateQaza(next)
    }
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    var tab by remember { mutableIntStateOf(0) } // 0 = Qaza, 1 = Zakat, 2 = Miras
    var showInitialBalanceDialog by remember { mutableStateOf(false) }

    // Zakat states
    var cashStr by remember { mutableStateOf("") }
    var goldStr by remember { mutableStateOf("") }
    var silverStr by remember { mutableStateOf("") }
    var businessStr by remember { mutableStateOf("") }
    var debtStr by remember { mutableStateOf("") }
    var nisabStr by remember { mutableStateOf("95000") }

    // Miras states
    var totalEstateStr by remember { mutableStateOf("") }
    var hasWife by remember { mutableStateOf(true) }
    var hasHusband by remember { mutableStateOf(false) }
    var sonsCount by remember { mutableIntStateOf(1) }
    var daughtersCount by remember { mutableIntStateOf(1) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "calc_tabs") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val calcTabs = when (lang) {
                    AppLanguage.URDU -> listOf("قضا نماز", "حنفی زکوٰۃ", "وراثت (میراث)")
                    AppLanguage.ENGLISH -> listOf("Qaza Namaz", "Hanafi Zakat", "Inheritance")
                    AppLanguage.BANGLA -> listOf("কাযা নামায", "হানাফী যাকাত", "মীরাস (উত্তরাধিকার)")
                }
                calcTabs.forEachIndexed { idx, label ->
                    val sel = tab == idx
                    Surface(
                        onClick = { tab = idx },
                        shape = CircleShape,
                        color = if (sel) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (sel) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        when (tab) {
            0 -> {
                item(key = "qaza_summary") {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, strongSurface = true, contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "کل باقی قضا نمازیں: ${formatDigits(qazaCounts.total, lang)} اوقات"
                                    AppLanguage.ENGLISH -> "Total Remaining Qaza: ${qazaCounts.total} prayers"
                                    AppLanguage.BANGLA -> "মোট বাকি কাযা নামায: ${formatDigits(qazaCounts.total, lang)} ওয়াক্ত"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "ہر وقت الگ محفوظ ہوتا ہے۔ قضا ادا کرنے کی تصدیق کرنے پر لیجر میں اندراج ہو گا اور تعداد کبھی صفر سے نیچے نہیں جائے گی۔"
                                    AppLanguage.ENGLISH -> "Each prayer is tracked separately. Confirming Qaza logs a ledger entry and never drops below zero or double-counts."
                                    AppLanguage.BANGLA -> "প্রতিটি ওয়াক্ত আলাদাভাবে সংরক্ষিত। কাজা আদায় নিশ্চিত করলে লেজারে এন্ট্রি হবে এবং কখনো শূন্যের নিচে যাবে না বা ডাবল-কাউন্ট হবে না।"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        onSetInitialQazaBalance(
                                            qazaCounts.copy(
                                                fajr = qazaCounts.fajr + 365,
                                                zuhr = qazaCounts.zuhr + 365,
                                                asr = qazaCounts.asr + 365,
                                                maghrib = qazaCounts.maghrib + 365,
                                                isha = qazaCounts.isha + 365,
                                                witr = qazaCounts.witr + 365
                                            )
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.secondaryAccent),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "+1 سال شامل کریں"
                                            AppLanguage.ENGLISH -> "+1 Year"
                                            AppLanguage.BANGLA -> "+১ বছর যোগ করুন"
                                        },
                                        maxLines = 1
                                    )
                                }
                                Button(
                                    onClick = { showInitialBalanceDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "حساب ترمیم کریں"
                                            AppLanguage.ENGLISH -> "Edit Balance"
                                            AppLanguage.BANGLA -> "হিসাব সম্পাদনা"
                                        },
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
                if (qazaCounts.total > 0) {
                    item(key = "qaza_smart_planner") {
                        var dailyPlanTarget by remember { mutableIntStateOf(2) }
                        val daysNeeded = kotlin.math.ceil(qazaCounts.total.toDouble() / dailyPlanTarget).toInt().coerceAtLeast(1)
                        val finishDateLabel = remember(daysNeeded, lang) {
                            val cal = java.util.Calendar.getInstance().apply {
                                add(java.util.Calendar.DAY_OF_YEAR, daysNeeded)
                            }
                            java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.ENGLISH).format(cal.time)
                        }
                        val monthsApprox = daysNeeded / 30
                        val remDays = daysNeeded % 30
                        val durationText = when (lang) {
                            AppLanguage.URDU -> when {
                                daysNeeded < 30 -> "${formatDigits(daysNeeded, lang)} دن"
                                remDays == 0 -> "${formatDigits(monthsApprox, lang)} ماہ (${formatDigits(daysNeeded, lang)} دن)"
                                else -> "${formatDigits(monthsApprox, lang)} ماہ ${formatDigits(remDays, lang)} دن"
                            }
                            AppLanguage.ENGLISH -> when {
                                daysNeeded < 30 -> "$daysNeeded days"
                                remDays == 0 -> "$monthsApprox months ($daysNeeded days)"
                                else -> "$monthsApprox mo $remDays d"
                            }
                            AppLanguage.BANGLA -> when {
                                daysNeeded < 30 -> "${formatDigits(daysNeeded, lang)} দিন"
                                remDays == 0 -> "${formatDigits(monthsApprox, lang)} মাস (${formatDigits(daysNeeded, lang)} দিন)"
                                else -> "${formatDigits(monthsApprox, lang)} মাস ${formatDigits(remDays, lang)} দিন"
                            }
                        }
                        LiquidGlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("qaza_smart_planner_card"),
                            cornerRadius = 18.dp,
                            strongSurface = true,
                            borderColor = colors.secondaryAccent.copy(alpha = 0.35f),
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "اسمارٹ قضا روڈ میپ پلانر"
                                                AppLanguage.ENGLISH -> "Smart Qaza Roadmap Planner"
                                                AppLanguage.BANGLA -> "স্মার্ট কাযা রোডম্যাপ প্ল্যানার"
                                            },
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = colors.titleText
                                        )
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.URDU -> "روزانہ کتنی اضافی قضا نمازیں پڑھیں گے؟"
                                                AppLanguage.ENGLISH -> "Extra Qaza prayers per day?"
                                                AppLanguage.BANGLA -> "প্রতিদিন অতিরিক্ত কয় ওয়াক্ত কাযা পড়বেন?"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.mutedText
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { if (dailyPlanTarget > 1) dailyPlanTarget-- },
                                            enabled = dailyPlanTarget > 1,
                                            modifier = Modifier.size(48.dp).testTag("qaza_plan_minus")
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = if (lang == AppLanguage.ENGLISH) "Decrease" else if (lang == AppLanguage.URDU) "کم کریں" else "কমান", tint = colors.secondaryAccent)
                                        }
                                        Text(
                                            text = formatDigits(dailyPlanTarget, lang),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = colors.secondaryAccent
                                        )
                                        IconButton(
                                            onClick = { if (dailyPlanTarget < 12) dailyPlanTarget++ },
                                            enabled = dailyPlanTarget < 12,
                                            modifier = Modifier.size(48.dp).testTag("qaza_plan_plus")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = if (lang == AppLanguage.ENGLISH) "Increase" else if (lang == AppLanguage.URDU) "بڑھائیں" else "বাড়ান", tint = colors.secondaryAccent)
                                        }
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.09f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.URDU -> "ممکنہ مدت"
                                                    AppLanguage.ENGLISH -> "Estimated Time"
                                                    AppLanguage.BANGLA -> "সম্ভাব্য সময়"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mutedText
                                            )
                                            Text(
                                                text = durationText,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.secondaryAccent
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                when (lang) {
                                                    AppLanguage.URDU -> "متوقع تکمیل"
                                                    AppLanguage.ENGLISH -> "Target Completion"
                                                    AppLanguage.BANGLA -> "আনুমানিক সমাপ্তি"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.mutedText
                                            )
                                            Text(
                                                text = finishDateLabel,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.titleText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                val rows = when (lang) {
                    AppLanguage.URDU -> listOf(
                        Triple("fajr", "فجر (2 رکعت فرض)", qazaCounts.fajr),
                        Triple("zuhr", "ظہر (4 رکعت فرض)", qazaCounts.zuhr),
                        Triple("asr", "عصر (4 رکعت فرض)", qazaCounts.asr),
                        Triple("maghrib", "مغرب (3 رکعت فرض)", qazaCounts.maghrib),
                        Triple("isha", "عشاء (4 رکعت فرض)", qazaCounts.isha),
                        Triple("witr", "حنفی وتر (3 رکعت واجب)", qazaCounts.witr)
                    )
                    AppLanguage.ENGLISH -> listOf(
                        Triple("fajr", "Fajr (2 Fard)", qazaCounts.fajr),
                        Triple("zuhr", "Zuhr (4 Fard)", qazaCounts.zuhr),
                        Triple("asr", "Asr (4 Fard)", qazaCounts.asr),
                        Triple("maghrib", "Maghrib (3 Fard)", qazaCounts.maghrib),
                        Triple("isha", "Isha (4 Fard)", qazaCounts.isha),
                        Triple("witr", "Hanafi Witr (3 Wajib)", qazaCounts.witr)
                    )
                    AppLanguage.BANGLA -> listOf(
                        Triple("fajr", "ফজর (২ রাকাত ফরজ)", qazaCounts.fajr),
                        Triple("zuhr", "যোহর (৪ রাকাত ফরজ)", qazaCounts.zuhr),
                        Triple("asr", "আসর (৪ রাকাত ফরজ)", qazaCounts.asr),
                        Triple("maghrib", "মাগরিব (৩ রাকাত ফরজ)", qazaCounts.maghrib),
                        Triple("isha", "এশা (৪ রাকাত ফরজ)", qazaCounts.isha),
                        Triple("witr", "হানাফি বিতর (৩ রাকাত ওয়াজিব)", qazaCounts.witr)
                    )
                }
                items(rows, key = { it.first }) { (waqtId, label, count) ->
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp, contentPadding = PaddingValues(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.titleText, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(
                                        onClick = {
                                            val note = when (lang) {
                                                AppLanguage.URDU -> "بیلنس کی تصحیح"
                                                AppLanguage.ENGLISH -> "Balance adjusted"
                                                AppLanguage.BANGLA -> "ব্যালেন্স সংশোধন"
                                            }
                                            onAddQazaBalance(waqtId, -1, note)
                                        },
                                        enabled = count > 0
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = if (lang == AppLanguage.ENGLISH) "Decrease" else if (lang == AppLanguage.URDU) "کم کریں" else "কমান", tint = if (count > 0) colors.doneAccent else colors.mutedText)
                                    }
                                    Text(
                                        text = formatDigits(count, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = {
                                            val note = when (lang) {
                                                AppLanguage.URDU -> "قضا شامل"
                                                AppLanguage.ENGLISH -> "Qaza added"
                                                AppLanguage.BANGLA -> "কাজা যোগ"
                                            }
                                            onAddQazaBalance(waqtId, 1, note)
                                        }
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = if (lang == AppLanguage.ENGLISH) "Add" else if (lang == AppLanguage.URDU) "شامل کریں" else "যোগ করুন", tint = colors.primaryAccent)
                                    }
                                }
                            }
                            if (count > 0) {
                                Button(
                                    onClick = {
                                        val note = when (lang) {
                                            AppLanguage.URDU -> "قضا مینیجر سے ادائیگی کی تصدیق"
                                            AppLanguage.ENGLISH -> "Confirmed prayed from Qaza Manager"
                                            AppLanguage.BANGLA -> "কাজা ম্যানেজার থেকে আদায় নিশ্চিত"
                                        }
                                        onConfirmQazaPrayed(waqtId, note)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.doneAccent),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "قضا ادا کی تصدیق کریں (-1)"
                                            AppLanguage.ENGLISH -> "Confirm Qaza Prayed (-1)"
                                            AppLanguage.BANGLA -> "কাজা আদায় নিশ্চিত করুন (-১)"
                                        },
                                        color = colors.doneAccent.contrastOnAccent(),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                item(key = "qaza_hanafi_notes") {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp, contentPadding = PaddingValues(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "حنفی فقہی نوٹ (اہم)"
                                    AppLanguage.ENGLISH -> "Hanafi Fiqh Notes (Important)"
                                    AppLanguage.BANGLA -> "হানাফি ফিকহি নোট (সতর্কতা)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            val isFemaleQazaMode = LocalAppSettings.current.userGenderMode == com.example.data.model.UserGenderMode.FEMALE
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> if (isFemaleQazaMode) {
                                        "• بلوغت کے بعد چھوٹی ہوئی ہر فرض اور 3 رکعت واجب وتر کی قضا ضروری ہے۔\n• حیض و نفاس کے ایام کی نماز معاف ہے — ایپ خود سے کوئی دن منہا نہیں کرتی؛ شک کی صورت میں عالم/مفتی سے رجوع کریں۔\n• فوت شدہ وقت خودکار طور پر ادا شمار نہیں ہوتا؛ آپ کو خود تصدیق کرنی ہوگی۔"
                                    } else {
                                        "• بلوغت کے بعد چھوٹی ہوئی ہر فرض اور 3 رکعت واجب وتر کی قضا ضروری ہے۔\n• شک یا طویل حساب کے لیے عالم/مفتی سے مشورہ کر کے بیلنس مقرر کریں۔\n• فوت شدہ وقت خودکار طور پر ادا شمار نہیں ہوتا؛ آپ کو خود تصدیق کرنی ہوگی۔"
                                    }
                                    AppLanguage.ENGLISH -> if (isFemaleQazaMode) {
                                        "• Every missed Fard and 3-rakat Wajib Witr since puberty must be made up.\n• Prayers during Hayd & Nifas are excused — the app never auto-deducts days; consult a qualified scholar if unsure.\n• Missed prayers are never auto-marked as made up; please confirm manually."
                                    } else {
                                        "• Every missed Fard and 3-rakat Wajib Witr since puberty must be made up.\n• Consult a qualified scholar/mufti when estimating long-term balances.\n• Missed prayers are never auto-marked as made up; please confirm manually."
                                    }
                                    AppLanguage.BANGLA -> if (isFemaleQazaMode) {
                                        "• বালেগ হওয়ার পর থেকে ছুটে যাওয়া প্রতিটি ফরজ ও ৩ রাকাত বিতর ওয়াজিবের কাজা আদায় আবশ্যক।\n• হায়েজ ও নিফাসকালীন নামাজ মাফ — অ্যাপ কখনো অনুমান করে কোনো দিন বাদ দেয় না; সন্দেহ হলে বিজ্ঞ আলেম/মুফতির পরামর্শ নিন।\n• মিসড ওয়াক্ত স্বয়ংক্রিয়ভাবে কাজা আদায় নিশ্চিত হিসেবে গণ্য হয় না; আপনাকে নিজে নিশ্চিত করতে হবে।"
                                    } else {
                                        "• বালেগ হওয়ার পর থেকে ছুটে যাওয়া প্রতিটি ফরজ ও ৩ রাকাত বিতর ওয়াজিবের কাজা আদায় আবশ্যক।\n• সন্দেহ বা দীর্ঘমেয়াদী কাজা হিসাবের ক্ষেত্রে বিজ্ঞ আলেম/মুফতির পরামর্শ নিয়ে ব্যালেন্স নির্ধারণ করুন।\n• মিসড ওয়াক্ত স্বয়ংক্রিয়ভাবে কাজা আদায় নিশ্চিত হিসেবে গণ্য হয় না; আপনাকে নিজে নিশ্চিত করতে হবে।"
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.mutedText
                            )
                        }
                    }
                }
                if (qazaTransactions.isNotEmpty()) {
                    item(key = "qaza_tx_header") {
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "حالیہ لین دین کی تاریخ (${formatDigits(qazaTransactions.size.coerceAtMost(15), lang)})"
                                AppLanguage.ENGLISH -> "Recent Transaction History (${qazaTransactions.size.coerceAtMost(15)})"
                                AppLanguage.BANGLA -> "সাম্প্রতিক লেনদেন ইতিহাস (${formatDigits(qazaTransactions.size.coerceAtMost(15), lang)})"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    items(qazaTransactions.take(15), key = { it.txId }) { tx ->
                        LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 12.dp, contentPadding = PaddingValues(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${com.example.data.model.HanafiPrayerSpecs.qazaLabelBn(tx.waqtId)} • ${tx.dateKey}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.titleText,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (tx.note.isNotBlank()) {
                                        Text(tx.note, style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
                                    }
                                }
                                Text(
                                    text = if (tx.delta > 0) "+${formatDigits(tx.delta, lang)}" else formatDigits(tx.delta, lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (tx.delta < 0) colors.doneAccent else colors.secondaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                item(key = "zakat_form") {
                    val total = (cashStr.toDoubleOrNull() ?: 0.0) +
                        (goldStr.toDoubleOrNull() ?: 0.0) +
                        (silverStr.toDoubleOrNull() ?: 0.0) +
                        (businessStr.toDoubleOrNull() ?: 0.0) -
                        (debtStr.toDoubleOrNull() ?: 0.0)
                    val nisab = nisabStr.toDoubleOrNull() ?: 95000.0
                    val zakatDue = if (total >= nisab) total * 0.025 else 0.0

                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "حنفی زکوٰۃ کیلکولیٹر (2.5%)"
                                    AppLanguage.ENGLISH -> "Hanafi Zakat Calculator (2.5%)"
                                    AppLanguage.BANGLA -> "হানাফী যাকাত ক্যালকুলেটর (২.৫%)"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(value = cashStr, onValueChange = { cashStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "نقد رقم اور بینک بیلنس"; AppLanguage.ENGLISH -> "Cash & Bank Balance"; AppLanguage.BANGLA -> "নগদ টাকা ও ব্যাংক ব্যালেন্স" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = goldStr, onValueChange = { goldStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "سونے کی بازاری قیمت"; AppLanguage.ENGLISH -> "Gold Market Value"; AppLanguage.BANGLA -> "স্বর্ণের বাজার মূল্য" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = silverStr, onValueChange = { silverStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "چاندی کی بازاری قیمت"; AppLanguage.ENGLISH -> "Silver Market Value"; AppLanguage.BANGLA -> "রূপার বাজার মূল্য" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = businessStr, onValueChange = { businessStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "تجارتی مال کی قیمت"; AppLanguage.ENGLISH -> "Business Inventory Value"; AppLanguage.BANGLA -> "ব্যবসায়িক পণ্যের মূল্য" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = debtStr, onValueChange = { debtStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "فوری قرض / واجبات (منہا ہوگا)"; AppLanguage.ENGLISH -> "Immediate Debt (Deducted)"; AppLanguage.BANGLA -> "তাৎক্ষণিক ঋণ / দেনা (বাদ যাবে)" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = nisabStr, onValueChange = { nisabStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "نصاب (52.5 تولہ چاندی کی موجودہ قیمت)"; AppLanguage.ENGLISH -> "Nisab (52.5 tola silver value)"; AppLanguage.BANGLA -> "নিসাব (৫২.৫ তোলা রূপার বর্তমান মূল্য)" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.doneAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "خالص قابلِ زکوٰۃ مال: ${total.coerceAtLeast(0.0).roundToInt()}"
                                            AppLanguage.ENGLISH -> "Net Zakatable Wealth: ${total.coerceAtLeast(0.0).roundToInt()}"
                                            AppLanguage.BANGLA -> "নিট যাকাতযোগ্য সম্পদ: ${total.coerceAtLeast(0.0).roundToInt()} টাকা"
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.titleText
                                    )
                                    Text(
                                        text = when (lang) {
                                            AppLanguage.URDU -> if (zakatDue > 0) "واجب الادا زکوٰۃ (2.5%): ${zakatDue.roundToInt()}" else "نصاب پورا نہ ہونے پر زکوٰۃ فرض نہیں"
                                            AppLanguage.ENGLISH -> if (zakatDue > 0) "Zakat Due (2.5%): ${zakatDue.roundToInt()}" else "Below Nisab — Zakat is not obligatory"
                                            AppLanguage.BANGLA -> if (zakatDue > 0) "প্রদেয় যাকাত (২.৫%): ${zakatDue.roundToInt()} টাকা" else "নিসাব পূর্ণ না হওয়ায় যাকাত ফরয নয়"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.doneAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                item(key = "miras_form") {
                    val estate = (totalEstateStr.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.0)
                    val hasChildren = sonsCount > 0 || daughtersCount > 0
                    val spouseFraction = when {
                        hasWife -> if (hasChildren) 1.0 / 8.0 else 1.0 / 4.0
                        hasHusband -> if (hasChildren) 1.0 / 4.0 else 1.0 / 2.0
                        else -> 0.0
                    }
                    val spouseShare = estate * spouseFraction
                    val remaining = (estate - spouseShare).coerceAtLeast(0.0)
                    val totalUnits = (sonsCount * 2) + daughtersCount
                    val sonShare = if (totalUnits > 0 && sonsCount > 0) (remaining * 2.0 / totalUnits) else 0.0
                    val daughterShare = if (totalUnits > 0 && daughtersCount > 0) (remaining * 1.0 / totalUnits) else 0.0

                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "ابتدائی اسلامی میراث (فرائض) حساب"
                                    AppLanguage.ENGLISH -> "Basic Islamic Inheritance (Faraid)"
                                    AppLanguage.BANGLA -> "প্রাথমিক ইসলামী মীরাস (ফারায়েয) হিসাব"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = totalEstateStr,
                                onValueChange = { totalEstateStr = it },
                                label = {
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "کل قابلِ تقسیم ترکہ"
                                            AppLanguage.ENGLISH -> "Total Distributable Estate"
                                            AppLanguage.BANGLA -> "মোট বণ্টনযোগ্য সম্পদ (টাকা বা শতক)"
                                        }
                                    )
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val spouseOptions = when (lang) {
                                    AppLanguage.URDU -> listOf("بیوی" to 1, "شوہر" to 2, "کوئی نہیں" to 0)
                                    AppLanguage.ENGLISH -> listOf("Wife" to 1, "Husband" to 2, "None" to 0)
                                    AppLanguage.BANGLA -> listOf("স্ত্রী আছেন" to 1, "স্বামী আছেন" to 2, "কেউ নন" to 0)
                                }
                                spouseOptions.forEach { (lbl, code) ->
                                    val sel = (code == 1 && hasWife) || (code == 2 && hasHusband) || (code == 0 && !hasWife && !hasHusband)
                                    Surface(
                                        onClick = { hasWife = code == 1; hasHusband = code == 2 },
                                        shape = CircleShape,
                                        color = if (sel) colors.primaryAccent else colors.glassSurface,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(lbl, color = if (sel) colors.primaryAccent.contrastOnAccent() else colors.titleText, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    when (lang) {
                                        AppLanguage.URDU -> "بیٹے: ${formatDigits(sonsCount, lang)}"
                                        AppLanguage.ENGLISH -> "Sons: $sonsCount"
                                        AppLanguage.BANGLA -> "পুত্র সন্তান: $sonsCount জন"
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.titleText
                                )
                                Row {
                                    IconButton(onClick = { sonsCount = (sonsCount - 1).coerceAtLeast(0) }) { Icon(Icons.Filled.Remove, null) }
                                    IconButton(onClick = { sonsCount++ }) { Icon(Icons.Filled.Add, null) }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    when (lang) {
                                        AppLanguage.URDU -> "بیٹیاں: ${formatDigits(daughtersCount, lang)}"
                                        AppLanguage.ENGLISH -> "Daughters: $daughtersCount"
                                        AppLanguage.BANGLA -> "কন্যা সন্তান: $daughtersCount জন"
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.titleText
                                )
                                Row {
                                    IconButton(onClick = { daughtersCount = (daughtersCount - 1).coerceAtLeast(0) }) { Icon(Icons.Filled.Remove, null) }
                                    IconButton(onClick = { daughtersCount++ }) { Icon(Icons.Filled.Add, null) }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.primaryAccent.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    if (hasWife) Text(when (lang) { AppLanguage.URDU -> "بیوی کا حصہ (${if (hasChildren) "1/8" else "1/4"}): ${spouseShare.roundToInt()}"; AppLanguage.ENGLISH -> "Wife's Share (${if (hasChildren) "1/8" else "1/4"}): ${spouseShare.roundToInt()}"; AppLanguage.BANGLA -> "স্ত্রীর অংশ (${if (hasChildren) "১/৮" else "১/৪"}): ${spouseShare.roundToInt()}" }, fontWeight = FontWeight.Bold, color = colors.titleText)
                                    if (hasHusband) Text(when (lang) { AppLanguage.URDU -> "شوہر کا حصہ (${if (hasChildren) "1/4" else "1/2"}): ${spouseShare.roundToInt()}"; AppLanguage.ENGLISH -> "Husband's Share (${if (hasChildren) "1/4" else "1/2"}): ${spouseShare.roundToInt()}"; AppLanguage.BANGLA -> "স্বামীর অংশ (${if (hasChildren) "১/৪" else "১/২"}): ${spouseShare.roundToInt()}" }, fontWeight = FontWeight.Bold, color = colors.titleText)
                                    if (sonsCount > 0) Text(when (lang) { AppLanguage.URDU -> "ہر بیٹے کا حصہ: ${sonShare.roundToInt()}"; AppLanguage.ENGLISH -> "Each Son's Share: ${sonShare.roundToInt()}"; AppLanguage.BANGLA -> "প্রতি পুত্রের অংশ: ${sonShare.roundToInt()}" }, fontWeight = FontWeight.Bold, color = colors.primaryAccent)
                                    if (daughtersCount > 0) Text(when (lang) { AppLanguage.URDU -> "ہر بیٹی کا حصہ: ${daughterShare.roundToInt()}"; AppLanguage.ENGLISH -> "Each Daughter's Share: ${daughterShare.roundToInt()}"; AppLanguage.BANGLA -> "প্রতি কন্যার অংশ: ${daughterShare.roundToInt()}" }, fontWeight = FontWeight.Bold, color = colors.doneAccent)
                                    Text(
                                        when (lang) {
                                            AppLanguage.URDU -> "نوٹ: والدین یا پیچیدہ ورثاء کی صورت میں مستند مفتی سے فتویٰ لیں۔"
                                            AppLanguage.ENGLISH -> "Note: For parents or complex heirs, consult a qualified Mufti."
                                            AppLanguage.BANGLA -> "বিঃদ্রঃ পিতা-মাতা বা জটিল ওয়ারিশের ক্ষেত্রে অভিজ্ঞ মুফতির ফতোয়া গ্রহণ করুন।"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showInitialBalanceDialog) {
        var fajrStr by remember { mutableStateOf(qazaCounts.fajr.toString()) }
        var zuhrStr by remember { mutableStateOf(qazaCounts.zuhr.toString()) }
        var asrStr by remember { mutableStateOf(qazaCounts.asr.toString()) }
        var maghribStr by remember { mutableStateOf(qazaCounts.maghrib.toString()) }
        var ishaStr by remember { mutableStateOf(qazaCounts.isha.toString()) }
        var witrStr by remember { mutableStateOf(qazaCounts.witr.toString()) }

        AlertDialog(
            onDismissRequest = { showInitialBalanceDialog = false },
            title = {
                Text(
                    when (lang) {
                        AppLanguage.URDU -> "ابتدائی قضا حساب ترمیم کریں"
                        AppLanguage.ENGLISH -> "Edit Initial Qaza Balance"
                        AppLanguage.BANGLA -> "প্রাথমিক কাজা হিসাব সম্পাদনা"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fajrStr, onValueChange = { fajrStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "فجر"; AppLanguage.ENGLISH -> "Fajr"; AppLanguage.BANGLA -> "ফজর" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = zuhrStr, onValueChange = { zuhrStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "ظہر"; AppLanguage.ENGLISH -> "Zuhr"; AppLanguage.BANGLA -> "যোহর" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = asrStr, onValueChange = { asrStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "عصر"; AppLanguage.ENGLISH -> "Asr"; AppLanguage.BANGLA -> "আসর" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = maghribStr, onValueChange = { maghribStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "مغرب"; AppLanguage.ENGLISH -> "Maghrib"; AppLanguage.BANGLA -> "মাগরিব" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ishaStr, onValueChange = { ishaStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "عشاء"; AppLanguage.ENGLISH -> "Isha"; AppLanguage.BANGLA -> "এশা" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = witrStr, onValueChange = { witrStr = it }, label = { Text(when (lang) { AppLanguage.URDU -> "حنفی وتر (واجب)"; AppLanguage.ENGLISH -> "Hanafi Witr (Wajib)"; AppLanguage.BANGLA -> "হানাফি বিতর (ওয়াজিব)" }) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSetInitialQazaBalance(
                        QazaNamazCounts(
                            fajr = (fajrStr.toIntOrNull() ?: qazaCounts.fajr).coerceAtLeast(0),
                            zuhr = (zuhrStr.toIntOrNull() ?: qazaCounts.zuhr).coerceAtLeast(0),
                            asr = (asrStr.toIntOrNull() ?: qazaCounts.asr).coerceAtLeast(0),
                            maghrib = (maghribStr.toIntOrNull() ?: qazaCounts.maghrib).coerceAtLeast(0),
                            isha = (ishaStr.toIntOrNull() ?: qazaCounts.isha).coerceAtLeast(0),
                            witr = (witrStr.toIntOrNull() ?: qazaCounts.witr).coerceAtLeast(0)
                        )
                    )
                    showInitialBalanceDialog = false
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
                TextButton(onClick = { showInitialBalanceDialog = false }) {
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
fun IslamicQuizSubView(
    bestScore: Int,
    onNewBestScore: (Int) -> Unit,
    onRecordQuizRound: (answeredDelta: Int, correctDelta: Int, roundScore: Int) -> Unit = { _, _, _ -> },
    onFetchAdminQuizzes: suspend () -> List<com.example.util.AdminQuizItem> = { emptyList() },
    onSubmitDailyQuiz: (dateKey: String, score: Int, totalQuestions: Int, answersSummary: String) -> Unit = { _, _, _, _ -> },
    onOpenSourceBook: (String) -> Unit = {}
) {
    val colors = LocalLiquidGlassColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val lang = LocalAppSettings.current.language
    val genderMode = LocalAppSettings.current.userGenderMode
    val hijriOffset = LocalAppSettings.current.hijriDayOffset
    val todayKey = remember { com.example.util.DailyQuizEngine.todayDateKey() }
    val todayHijriMonth = remember(hijriOffset) {
        com.example.util.HijriDateHelper.fromGregorian(dayOffset = hijriOffset).month
    }
    val todayDayOfWeek = remember {
        java.util.Calendar.getInstance().get(java.util.Calendar.DAY_OF_WEEK)
    }

    var quizMode by remember { mutableIntStateOf(0) } // 0 = Daily, 1 = Topic Practice, 2 = Mistake Review
    val dailyMode = quizMode == 0
    val reviewMode = quizMode == 2
    var liveAdminQuizzes by remember { mutableStateOf<List<com.example.util.AdminQuizItem>>(emptyList()) }
    var wrongQuestionIds by remember {
        mutableStateOf(com.example.util.DailyQuizEngine.getWrongQuestionIds(context))
    }
    var reviewSessionIds by remember(quizMode) {
        mutableStateOf(if (quizMode == 2) wrongQuestionIds else emptyList())
    }

    LaunchedEffect(Unit) {
        liveAdminQuizzes = runCatching { onFetchAdminQuizzes() }
            .onFailure { err -> Log.w("IslamicToolsSubViews", "Failed to fetch admin quizzes", err) }
            .getOrDefault(emptyList())
    }

    val availableTopics = remember(genderMode) {
        if (genderMode == com.example.data.model.UserGenderMode.FEMALE) {
            QuizTopic.entries
        } else {
            QuizTopic.entries.filter { it != QuizTopic.WOMEN_FIQH }
        }
    }
    var selectedTopic by remember { mutableStateOf(QuizTopic.ALL) }

    val questionEntries = remember(quizMode, selectedTopic, genderMode, liveAdminQuizzes, todayKey, todayHijriMonth, todayDayOfWeek, reviewSessionIds) {
        when (quizMode) {
            0 -> com.example.util.DailyQuizEngine.buildDailyQuestions(
                dateKey = todayKey,
                genderMode = genderMode,
                adminQuizzes = liveAdminQuizzes,
                targetCount = 5,
                context = context,
                hijriMonth = todayHijriMonth,
                dayOfWeek = todayDayOfWeek
            )
            2 -> com.example.util.DailyQuizEngine.findQuestionsByIds(
                ids = reviewSessionIds,
                genderMode = genderMode,
                adminQuizzes = liveAdminQuizzes
            )
            else -> TaharahKitabBank.FIQH_QUIZ_BANK
                .filter { genderMode == com.example.data.model.UserGenderMode.FEMALE || it.topic != QuizTopic.WOMEN_FIQH }
                .filter { selectedTopic == QuizTopic.ALL || it.topic == selectedTopic }
                .map { it.question to false }
        }
    }

    var idx by remember(quizMode, selectedTopic) { mutableIntStateOf(0) }
    var score by remember(quizMode, selectedTopic) { mutableIntStateOf(0) }
    var selectedOpt by remember(quizMode, selectedTopic) { mutableIntStateOf(-1) }
    var finished by remember(quizMode, selectedTopic) { mutableStateOf(false) }
    var answerLog by remember(quizMode, selectedTopic) { mutableStateOf(listOf<String>()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "quiz_mode_pills") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0 to when (lang) {
                            AppLanguage.URDU -> "آج کا کوئز ($todayKey)"
                            AppLanguage.ENGLISH -> "Today's Quiz ($todayKey)"
                            AppLanguage.BANGLA -> "আজকের কুইজ ($todayKey)"
                        },
                        1 to when (lang) {
                            AppLanguage.URDU -> "موضوعاتی پریکٹس"
                            AppLanguage.ENGLISH -> "Topic Practice"
                            AppLanguage.BANGLA -> "বিষয়ভিত্তিক প্র্যাকটিস"
                        }
                    ).forEach { (modeId, label) ->
                        val active = quizMode == modeId
                        Surface(
                            onClick = { quizMode = modeId },
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) colors.primaryAccent else colors.glassSurfaceStrong,
                            border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag(if (modeId == 0) "quiz_mode_daily" else "quiz_mode_practice")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (active) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                if (wrongQuestionIds.isNotEmpty() || reviewMode) {
                    val active = reviewMode
                    Surface(
                        onClick = { quizMode = if (reviewMode) 0 else 2 },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) colors.secondaryAccent else colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.18f else 0.11f),
                        border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("quiz_mode_mistake_review")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "غلط سوالات کی دہرائی (${formatDigits(wrongQuestionIds.size, lang)})"
                                    AppLanguage.ENGLISH -> "Review Mistakes (${wrongQuestionIds.size})"
                                    AppLanguage.BANGLA -> "ভুল রিভিশন (${formatDigits(wrongQuestionIds.size, lang)})"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (active) colors.secondaryAccent.contrastOnAccent() else colors.secondaryAccent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (dailyMode) {
            item(key = "quiz_daily_banner") {
                val adminCount = questionEntries.count { it.second }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.secondaryAccent.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                    border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when (lang) {
                            AppLanguage.URDU -> if (adminCount > 0) {
                                "روزانہ نئے سوالات! آج کے سیٹ میں ایڈمن کے ${formatDigits(adminCount, lang)} لائیو سوالات سمیت کل ${formatDigits(questionEntries.size, lang)} سوالات ہیں۔"
                            } else {
                                "روزانہ خودکار طور پر نئے ${formatDigits(questionEntries.size, lang)} سوالات آتے ہیں۔ کھیلیں اور کمیونٹی رینکنگ میں آگے بڑھیں!"
                            }
                            AppLanguage.ENGLISH -> if (adminCount > 0) {
                                "Fresh questions every day! Today's set has ${questionEntries.size} questions including $adminCount live admin question(s)."
                            } else {
                                "A new set of ${questionEntries.size} questions arrives daily. Play to climb the community leaderboard!"
                            }
                            AppLanguage.BANGLA -> if (adminCount > 0) {
                                "প্রতিদিন নতুন প্রশ্ন আসে! আজকের সেটে অ্যাডমিনের দেওয়া ${formatDigits(adminCount, lang)}টি লাইভ প্রশ্নসহ মোট ${formatDigits(questionEntries.size, lang)}টি প্রশ্ন রয়েছে।"
                            } else {
                                "প্রতিদিন স্বয়ংক্রিয়ভাবে নতুন ${formatDigits(questionEntries.size, lang)}টি প্রশ্ন আসে। খেলে জিতুন ও কমিউনিটি র‍্যাংকে এগিয়ে যান!"
                            }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else if (!reviewMode) {
            item(key = "quiz_topic_chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableTopics, key = { it.name }) { topic ->
                        val sel = selectedTopic == topic
                        Surface(
                            onClick = { selectedTopic = topic },
                            shape = CircleShape,
                            color = if (sel) colors.primaryAccent else colors.glassSurface,
                            border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("quiz_topic_${topic.name}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = topic.labelFor(lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (sel) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }

        if (finished) {
            item(key = "quiz_result") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, strongSurface = true, contentPadding = PaddingValues(20.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            when (lang) {
                                AppLanguage.URDU -> "مَا شَاءَ اللّٰهُ — کوئز مکمل ہو گیا"
                                AppLanguage.ENGLISH -> "Ma Sha Allah — Quiz Complete"
                                AppLanguage.BANGLA -> "مَا شَاءَ اللّٰهُ — কুইজ সম্পন্ন হয়েছে"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.doneAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "آپ کا اسکور: ${formatDigits(score, lang)} / ${formatDigits(questionEntries.size, lang)}"
                                AppLanguage.ENGLISH -> "Your Score: $score / ${questionEntries.size}"
                                AppLanguage.BANGLA -> "আপনার স্কোর: ${formatDigits(score, lang)} / ${formatDigits(questionEntries.size, lang)}"
                            },
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.URDU -> "بہترین اسکور: ${formatDigits(maxOf(bestScore, score), lang)}"
                                AppLanguage.ENGLISH -> "Best Score: ${maxOf(bestScore, score)}"
                                AppLanguage.BANGLA -> "সর্বোচ্চ স্কোর: ${formatDigits(maxOf(bestScore, score), lang)}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.primaryAccent
                        )
                        if (dailyMode) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "آپ کا آج کا نتیجہ اور جوابات لیڈر بورڈ میں محفوظ ہو رہے ہیں۔"
                                    AppLanguage.ENGLISH -> "Your result and answers are being saved to the leaderboard."
                                    AppLanguage.BANGLA -> "আপনার আজকের ফলাফল ও উত্তর লিডারবোর্ডে সংরক্ষিত হচ্ছে।"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                        Button(
                            onClick = {
                                idx = 0
                                score = 0
                                selectedOpt = -1
                                finished = false
                                answerLog = emptyList()
                            },
                            shape = CircleShape,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "دوبارہ کھیلیں"
                                    AppLanguage.ENGLISH -> "Play Again"
                                    AppLanguage.BANGLA -> "আবার খেলুন"
                                }
                            )
                        }
                    }
                }
            }
        } else if (questionEntries.isNotEmpty()) {
            val safeIdx = idx.coerceIn(0, questionEntries.lastIndex)
            val (q, isAdminQuestion) = questionEntries[safeIdx]
            item(key = "quiz_q_${quizMode}_${selectedTopic.name}_${q.id}") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, strongSurface = true, contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            val quizLbl = when (quizMode) {
                                0 -> when (lang) {
                                    AppLanguage.URDU -> "آج کا کوئز"
                                    AppLanguage.ENGLISH -> "Today's Quiz"
                                    AppLanguage.BANGLA -> "আজকের কুইজ"
                                }
                                2 -> when (lang) {
                                    AppLanguage.URDU -> "غلط دہرائی"
                                    AppLanguage.ENGLISH -> "Mistake Review"
                                    AppLanguage.BANGLA -> "ভুল রিভিশন"
                                }
                                else -> selectedTopic.labelFor(lang)
                            }
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "$quizLbl • سوال ${formatDigits(safeIdx + 1, lang)} / ${formatDigits(questionEntries.size, lang)}"
                                    AppLanguage.ENGLISH -> "$quizLbl • Q${safeIdx + 1} / ${questionEntries.size}"
                                    AppLanguage.BANGLA -> "$quizLbl • প্রশ্ন ${formatDigits(safeIdx + 1, lang)} / ${formatDigits(questionEntries.size, lang)}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "اسکور: ${formatDigits(score, lang)}"
                                    AppLanguage.ENGLISH -> "Score: $score"
                                    AppLanguage.BANGLA -> "স্কোর: ${formatDigits(score, lang)}"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.doneAccent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (isAdminQuestion) {
                            Surface(
                                shape = CircleShape,
                                color = colors.secondaryAccent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, colors.secondaryAccent.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "★ ایڈمن لائیو سوال"
                                        AppLanguage.ENGLISH -> "★ Live Admin Question"
                                        AppLanguage.BANGLA -> "★ অ্যাডমিন লাইভ প্রশ্ন"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.secondaryAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(q.questionFor(lang), style = MaterialTheme.typography.titleMedium, color = colors.titleText, fontWeight = FontWeight.Bold)
                        q.optionsFor(lang).forEachIndexed { optIdx, optText ->
                            val answered = selectedOpt != -1
                            val isCorrect = optIdx == q.correctIndex
                            val isChosen = optIdx == selectedOpt
                            val bg = when {
                                answered && isCorrect -> colors.doneAccent.copy(alpha = 0.20f)
                                answered && isChosen && !isCorrect -> Color(0xFFD9383A).copy(alpha = 0.20f)
                                else -> colors.glassSurface
                            }
                            Surface(
                                onClick = {
                                    if (!answered) {
                                        selectedOpt = optIdx
                                        if (isCorrect) {
                                            score++
                                            com.example.util.DailyQuizEngine.clearWrongQuestion(context, q.id)
                                            wrongQuestionIds = wrongQuestionIds.filter { it != q.id }
                                        } else {
                                            com.example.util.DailyQuizEngine.recordWrongQuestion(context, q.id)
                                            if (q.id !in wrongQuestionIds) wrongQuestionIds = wrongQuestionIds + q.id
                                        }
                                        val marker = if (isCorrect) "✓" else "✗"
                                        answerLog = answerLog + "Q${safeIdx + 1}:$marker"
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = bg,
                                border = BorderStroke(1.dp, if (answered && isCorrect) colors.doneAccent else colors.glassBorder),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text(
                                    text = optText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.titleText,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                )
                            }
                        }
                        if (selectedOpt != -1) {
                            Surface(shape = RoundedCornerShape(12.dp), color = colors.primaryAccent.copy(alpha = 0.10f), modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(q.explanationFor(lang), style = MaterialTheme.typography.bodySmall, color = colors.titleText)
                                    val sourceQuery = remember(q.id, selectedTopic, genderMode) {
                                        when {
                                            genderMode == com.example.data.model.UserGenderMode.FEMALE && q.id.startsWith("fq2") -> "খাওয়াতীন"
                                            selectedTopic == QuizTopic.TAHARAH -> "ওযু"
                                            selectedTopic == QuizTopic.NAMAZ_WUDU -> "নামায"
                                            selectedTopic == QuizTopic.WOMEN_FIQH -> "খাওয়াতীন"
                                            else -> "বাহারে শরীয়ত"
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onOpenSourceBook(sourceQuery) },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, colors.primaryAccent.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("quiz_read_source_btn")
                                    ) {
                                        Text(
                                            text = when (lang) {
                                                AppLanguage.BANGLA -> "উৎস পড়ুন ($sourceQuery) →"
                                                AppLanguage.URDU -> "ماخذ پڑھیں ($sourceQuery) ←"
                                                AppLanguage.ENGLISH -> "Read Source →"
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = colors.primaryAccent
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    if (safeIdx + 1 < questionEntries.size) {
                                        idx = safeIdx + 1
                                        selectedOpt = -1
                                    } else {
                                        finished = true
                                        if (score > bestScore) onNewBestScore(score)
                                        onRecordQuizRound(questionEntries.size, score, score)
                                        onSubmitDailyQuiz(
                                            todayKey,
                                            score,
                                            questionEntries.size,
                                            answerLog.joinToString(", ")
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Text(
                                    if (safeIdx + 1 < questionEntries.size) {
                                        when (lang) {
                                            AppLanguage.URDU -> "اگلا سوال"
                                            AppLanguage.ENGLISH -> "Next Question"
                                            AppLanguage.BANGLA -> "পরবর্তী প্রশ্ন"
                                        }
                                    } else {
                                        when (lang) {
                                            AppLanguage.URDU -> "نتیجہ دیکھیں"
                                            AppLanguage.ENGLISH -> "View Results"
                                            AppLanguage.BANGLA -> "ফলাফল দেখুন"
                                        }
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EssentialGuidesSubView(onShowMessage: (String) -> Unit) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val lang = LocalAppSettings.current.language

    val genderMode = LocalAppSettings.current.userGenderMode
    val isFemaleMode = genderMode == com.example.data.model.UserGenderMode.FEMALE
    // 0 = 6 Kalimas, 1 = Pak-Napaki, 2 = Namaz & Wudu, 3 = Jummah & Eid, 4 = Janaza, 5 = Safar/Qasr, 6 = Daily Sunnah Duas, 7 = Parda & Kantho (Female only)
    var tab by remember(isFemaleMode) { mutableIntStateOf(0) }
    val tabs = remember(isFemaleMode, lang) {
        when (lang) {
            AppLanguage.URDU -> buildList {
                add("6 کلمے")
                add("پاک و ناپاک اور غسل")
                add("نماز اور وضو")
                add("جمعہ اور عید")
                add("جنازہ")
                add("سفر اور قصر")
                add("روزمرہ دعائیں و سنت")
                if (isFemaleMode) add("پردہ اور آواز (خواتین)")
            }
            AppLanguage.ENGLISH -> buildList {
                add("6 Kalimas")
                add("Purity & Ghusl")
                add("Namaz & Wudu")
                add("Jumu'ah & Eid")
                add("Janazah")
                add("Travel & Qasr")
                add("Daily Duas & Sunnah")
                if (isFemaleMode) add("Hijab & Voice (Sisters)")
            }
            AppLanguage.BANGLA -> buildList {
                add("৬ কলেমা")
                add("পাক-নাপাকি ও গোসল")
                add("নামায ও অযু")
                add("জুমুআহ ও ঈদ")
                add("জানাযা")
                add("সফর ও কসর")
                add("দৈনন্দিন দোয়া ও সুন্নাত")
                if (isFemaleMode) add("পর্দা ও কণ্ঠ (মহিলা)")
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "guides_tabs") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(tabs, key = { idx, _ -> "guide_tab_$idx" }) { idx, lbl ->
                    val sel = tab == idx
                    Surface(
                        onClick = { tab = idx },
                        shape = CircleShape,
                        color = if (sel) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("essential_guide_tab_$idx")
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (sel) colors.primaryAccent.contrastOnAccent() else colors.titleText,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        when (tab) {
            0 -> {
                items(IslamicContentBank.SIX_KALIMAS, key = { "kalima_${it.serial}" }) { k ->
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(k.titleBn, style = MaterialTheme.typography.titleSmall, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = k.arabic,
                                    fontFamily = fonts.arabic,
                                    fontSize = 22.sp,
                                    lineHeight = 40.sp,
                                    color = colors.titleText,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 2.dp)
                                )
                            }
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "معنی: ${k.meaningBn}"
                                    AppLanguage.ENGLISH -> "Meaning: ${k.meaningBn}"
                                    AppLanguage.BANGLA -> "অর্থ: ${k.meaningBn}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.bodyText
                            )
                        }
                    }
                }
            }

            1 -> {
                item(key = "guide_ghusl_summary") {
                    LiquidGlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 16.dp,
                        strongSurface = true,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "فرض غسل کے سنت اور مکمل مراحل (4 نکات)"
                                    AppLanguage.ENGLISH -> "Fard Ghusl Sunnah & Complete Steps (4 Points)"
                                    AppLanguage.BANGLA -> "ফরয গোসলের সুন্নাত ও পরিপূর্ণ ধাপ (৪ দফা)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            TaharahKitabBank.GHUSL_FARD_CHECKLIST.forEach { (_, text) ->
                                Text(text = text, style = MaterialTheme.typography.bodySmall, color = colors.titleText)
                            }
                        }
                    }
                }
                items(TaharahKitabBank.RULES, key = { "guide_taharah_${it.id}" }) { rule ->
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(rule.titleBn, style = MaterialTheme.typography.titleSmall, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                            Text(rule.summaryBn, style = MaterialTheme.typography.bodySmall, color = colors.bodyText)
                            rule.stepsBn.forEachIndexed { idx, s ->
                                Text("${formatDigits(idx + 1, lang)}. $s", style = MaterialTheme.typography.bodySmall, color = colors.titleText)
                            }
                            Text(
                                when (lang) {
                                    AppLanguage.URDU -> "حوالہ: ${rule.sourceBn}"
                                    AppLanguage.ENGLISH -> "Source: ${rule.sourceBn}"
                                    AppLanguage.BANGLA -> "সূত্র: ${rule.sourceBn}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.mutedText
                            )
                        }
                    }
                }
            }

            else -> {
                val steps = when (tab) {
                    2 -> IslamicContentBank.NAMAZ_STEPS_GUIDE
                    3 -> TaharahKitabBank.JUMMAH_EID_GUIDE
                    4 -> IslamicContentBank.JANAZA_QUICK_GUIDE
                    5 -> IslamicContentBank.SAFAR_QASR_GUIDE
                    6 -> TaharahKitabBank.DAILY_MASNOON_DUAS
                    else -> TaharahKitabBank.WOMEN_HIJAB_VOICE_GUIDE
                }
                items(steps, key = { "guide_${tab}_${it.stepNumber}" }) { step ->
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("${formatDigits(step.stepNumber, lang)}. ${step.titleBn}", style = MaterialTheme.typography.titleSmall, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                            if (step.arabic.isNotBlank()) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Text(
                                        text = step.arabic,
                                        fontFamily = fonts.arabic,
                                        fontSize = 21.sp,
                                        lineHeight = 39.sp,
                                        color = colors.titleText,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 2.dp)
                                    )
                                }
                            }
                            Text(step.detailBn, style = MaterialTheme.typography.bodySmall, color = colors.bodyText)
                        }
                    }
                }
            }
        }
    }
}

