package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AmalStreakCalculator
import com.example.data.model.AppLanguage
import com.example.data.model.ChillaTrackerItem
import com.example.data.model.IslamicContentBank
import com.example.data.model.PersonalDuaItem
import com.example.data.model.QazaNamazCounts
import com.example.i18n.formatDigits
import com.example.ui.components.LiquidGlassCard
import com.example.ui.theme.LocalAppFonts
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors
import com.example.util.ArabicAudioPlayer
import kotlin.math.roundToInt

@Composable
fun MorningEveningAdhkarSubView(onShowMessage: (String) -> Unit) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val lang = LocalAppSettings.current.language
    val context = LocalContext.current
    val playingId by ArabicAudioPlayer.playingId.collectAsStateWithLifecycle()
    DisposableEffect(Unit) { onDispose { ArabicAudioPlayer.stop() } }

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
                listOf("morning" to "সকালের আযকার", "evening" to "সন্ধ্যার আযকার").forEach { (key, label) ->
                    val selected = periodFilter == key
                    Surface(
                        onClick = { periodFilter = key },
                        shape = CircleShape,
                        color = if (selected) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(1.dp, if (selected) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color.White else colors.titleText,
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
                        IconButton(
                            onClick = {
                                ArabicAudioPlayer.toggleSpeak(
                                    context = context,
                                    id = "adhkar_${entry.id}",
                                    arabicText = entry.arabic,
                                    fallbackText = entry.titleBn,
                                    appLanguage = lang,
                                    onError = onShowMessage
                                )
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = if (playingId == "adhkar_${entry.id}") Icons.Filled.StopCircle else Icons.Filled.VolumeUp,
                                contentDescription = "Listen",
                                tint = colors.primaryAccent
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = (if (done) colors.doneAccent else colors.primaryAccent).copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = "${formatDigits(current, lang)}/${formatDigits(entry.targetCount, lang)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (done) colors.doneAccent else colors.primaryAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = entry.arabic,
                        fontFamily = fonts.arabic,
                        fontSize = 23.sp,
                        lineHeight = 36.sp,
                        color = colors.titleText,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "উচ্চারণ: ${entry.pronunciationBn}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.primaryAccent
                    )
                    Text(
                        text = entry.meaningBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.bodyText
                    )
                    Text(
                        text = "${entry.reference} • কার্ডে ট্যাপ করে গণনা করুন",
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
    onDelete: (String) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val todayKey = remember { AmalStreakCalculator.todayDateKey() }
    var showAddDialog by remember { mutableStateOf(false) }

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
                    text = if (lang == AppLanguage.ENGLISH) "Start New Chilla / Khatam" else "নতুন চিল্লা / খতম শুরু করুন (৭/১১/২১/৪০ দিন)",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (items.isEmpty()) {
            item(key = "chilla_empty") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = "যেকোনো ৭, ১১, ২১ বা ৪০ দিনের চিল্লা (যেমন: দুরূদ শরীফ, ইস্তিগফার, সূরা ওয়াকিয়া) এখানে যোগ করে প্রতিদিন ১-ট্যাপে সম্পন্ন মার্ক করতে পারবেন।",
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
                                text = "${formatDigits(chilla.completedDaysCount, lang)} / ${formatDigits(chilla.totalDays, lang)} দিন • বাকি ${formatDigits(chilla.remainingDays, lang)} দিন",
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
                        modifier = Modifier.fillMaxWidth().heightIn(min = 46.dp)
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
                                text = if (doneToday) "আজকের চিল্লা সম্পন্ন হয়েছে" else "আজকের আমল সম্পন্ন মার্ক করুন",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (doneToday) colors.doneAccent else colors.primaryAccent,
                                fontWeight = FontWeight.Bold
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
            title = { Text("নতুন চিল্লা যোগ করুন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("আমলের নাম (যেমন: দুরূদে তাজ / ইয়া লতীফু)") },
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
                                    text = "${formatDigits(d, lang)} দিন",
                                    color = if (sel) Color.White else colors.titleText,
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
                        label = { Text("নোট / ওয়াক্ত (ঐচ্ছিক)") },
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
                ) { Text("শুরু করুন") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("বাতিল") }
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
                Text("ব্যক্তিগত দোয়া / হাজত যোগ করুন", fontWeight = FontWeight.Bold)
            }
        }
        if (items.isEmpty()) {
            item(key = "dua_board_empty") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, contentPadding = PaddingValues(20.dp)) {
                    Text(
                        text = "মা-বাবা, পরিবার, অসুস্থ আত্মীয় বা নিজের বিশেষ হাজতের দোয়ার তালিকা এখানে লিখে রাখুন—মুনাজাতের সময় এক নজরে মনে পড়ে যাবে।",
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
                            Text("যার জন্য: ${dua.forWhom}", style = MaterialTheme.typography.labelMedium, color = colors.primaryAccent)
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
            title = { Text("ব্যক্তিগত দোয়া লিখুন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("দোয়ার বিষয় / হাজত") }, singleLine = true)
                    OutlinedTextField(value = forWhom, onValueChange = { forWhom = it }, label = { Text("যার জন্য (মা-বাবা/পরিবার/নিজের)") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("বিস্তারিত নোট (ঐচ্ছিক)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onAdd(title.trim(), forWhom.trim(), note.trim())
                        showAdd = false
                    }
                }) { Text("সংরক্ষণ") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("বাতিল") } }
        )
    }
}

@Composable
fun AsmaulHusnaSubView(onShowMessage: (String) -> Unit) {
    val colors = LocalLiquidGlassColors.current
    val fonts = LocalAppFonts.current
    val lang = LocalAppSettings.current.language
    val context = LocalContext.current
    val playingId by ArabicAudioPlayer.playingId.collectAsStateWithLifecycle()
    DisposableEffect(Unit) { onDispose { ArabicAudioPlayer.stop() } }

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
                placeholder = { Text("নাম, অর্থ বা ফযীলত খুঁজুন...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        items(filtered, key = { it.number }) { entry ->
            val audioKey = "asma_${entry.number}"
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
                            text = "${entry.transliterationBn} — ${entry.meaningBn}",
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
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = entry.arabic,
                            fontFamily = fonts.arabic,
                            fontSize = 22.sp,
                            color = colors.primaryAccent,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = {
                                ArabicAudioPlayer.toggleSpeak(
                                    context = context,
                                    id = audioKey,
                                    arabicText = entry.arabic,
                                    fallbackText = entry.transliterationBn,
                                    appLanguage = lang,
                                    onError = onShowMessage
                                )
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = if (playingId == audioKey) Icons.Filled.StopCircle else Icons.Filled.VolumeUp,
                                contentDescription = "Listen",
                                tint = colors.primaryAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CalculatorsHubSubView(
    qazaCounts: QazaNamazCounts,
    onUpdateQaza: (QazaNamazCounts) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    var tab by remember { mutableIntStateOf(0) } // 0 = Qaza, 1 = Zakat, 2 = Miras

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
                listOf("কাযা নামায", "হানাফী যাকাত", "মীরাস (উত্তরাধিকার)").forEachIndexed { idx, label ->
                    val sel = tab == idx
                    Surface(
                        onClick = { tab = idx },
                        shape = CircleShape,
                        color = if (sel) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (sel) Color.White else colors.titleText,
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
                                text = "মোট বাকি কাযা নামায: ${formatDigits(qazaCounts.total, lang)} ওয়াক্ত",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = {
                                    onUpdateQaza(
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
                                colors = ButtonDefaults.buttonColors(containerColor = colors.secondaryAccent)
                            ) {
                                Text("+১ বছরের কাযা যোগ করুন (প্রতি ওয়াক্ত ৩৬৫)")
                            }
                        }
                    }
                }
                val rows = listOf(
                    Triple("ফজর (২ রাকাত)", qazaCounts.fajr, { v: Int -> onUpdateQaza(qazaCounts.copy(fajr = v.coerceAtLeast(0))) }),
                    Triple("যোহর (৪ রাকাত)", qazaCounts.zuhr, { v: Int -> onUpdateQaza(qazaCounts.copy(zuhr = v.coerceAtLeast(0))) }),
                    Triple("আসর (৪ রাকাত)", qazaCounts.asr, { v: Int -> onUpdateQaza(qazaCounts.copy(asr = v.coerceAtLeast(0))) }),
                    Triple("মাগরিব (৩ রাকাত)", qazaCounts.maghrib, { v: Int -> onUpdateQaza(qazaCounts.copy(maghrib = v.coerceAtLeast(0))) }),
                    Triple("এশা (৪ রাকাত)", qazaCounts.isha, { v: Int -> onUpdateQaza(qazaCounts.copy(isha = v.coerceAtLeast(0))) }),
                    Triple("বিতর (৩ রাকাত ওয়াজিব)", qazaCounts.witr, { v: Int -> onUpdateQaza(qazaCounts.copy(witr = v.coerceAtLeast(0))) })
                )
                items(rows, key = { it.first }) { (label, count, updater) ->
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp, contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.titleText, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                IconButton(onClick = { updater(count - 1) }) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = colors.doneAccent)
                                }
                                Text(
                                    text = formatDigits(count, lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.primaryAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                IconButton(onClick = { updater(count + 1) }) {
                                    Icon(Icons.Filled.Add, contentDescription = "Increase", tint = colors.primaryAccent)
                                }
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
                            Text("হানাফী যাকাত ক্যালকুলেটর (২.৫%)", style = MaterialTheme.typography.titleMedium, color = colors.titleText, fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = cashStr, onValueChange = { cashStr = it }, label = { Text("নগদ টাকা ও ব্যাংক ব্যালেন্স") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = goldStr, onValueChange = { goldStr = it }, label = { Text("স্বর্ণের বাজার মূল্য") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = silverStr, onValueChange = { silverStr = it }, label = { Text("রূপার বাজার মূল্য") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = businessStr, onValueChange = { businessStr = it }, label = { Text("ব্যবসায়িক পণ্যের মূল্য") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = debtStr, onValueChange = { debtStr = it }, label = { Text("তাৎক্ষণিক ঋণ / দেনা (বাদ যাবে)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = nisabStr, onValueChange = { nisabStr = it }, label = { Text("নিসাব (৫২.৫ তোলা রূপার বর্তমান মূল্য)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.doneAccent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colors.doneAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("নিট যাকাতযোগ্য সম্পদ: ${total.coerceAtLeast(0.0).roundToInt()} টাকা", style = MaterialTheme.typography.bodyMedium, color = colors.titleText)
                                    Text(
                                        text = if (zakatDue > 0) "প্রদেয় যাকাত (২.৫%): ${zakatDue.roundToInt()} টাকা" else "নিসাব পূর্ণ না হওয়ায় যাকাত ফরয নয়",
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
                            Text("প্রাথমিক ইসলামী মীরাস (ফারায়েয) হিসাব", style = MaterialTheme.typography.titleMedium, color = colors.titleText, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = totalEstateStr,
                                onValueChange = { totalEstateStr = it },
                                label = { Text("মোট বণ্টনযোগ্য সম্পদ (টাকা বা শতক)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("স্ত্রী আছেন" to 1, "স্বামী আছেন" to 2, "কেউ নন" to 0).forEach { (lbl, code) ->
                                    val sel = (code == 1 && hasWife) || (code == 2 && hasHusband) || (code == 0 && !hasWife && !hasHusband)
                                    Surface(
                                        onClick = { hasWife = code == 1; hasHusband = code == 2 },
                                        shape = CircleShape,
                                        color = if (sel) colors.primaryAccent else colors.glassSurface,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(lbl, color = if (sel) Color.White else colors.titleText, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, modifier = Modifier.padding(vertical = 8.dp))
                                    }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("পুত্র সন্তান: $sonsCount জন", fontWeight = FontWeight.SemiBold, color = colors.titleText)
                                Row {
                                    IconButton(onClick = { sonsCount = (sonsCount - 1).coerceAtLeast(0) }) { Icon(Icons.Filled.Remove, null) }
                                    IconButton(onClick = { sonsCount++ }) { Icon(Icons.Filled.Add, null) }
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("কন্যা সন্তান: $daughtersCount জন", fontWeight = FontWeight.SemiBold, color = colors.titleText)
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
                                    if (hasWife) Text("স্ত্রীর অংশ (${if (hasChildren) "১/৮" else "১/৪"}): ${spouseShare.roundToInt()}", fontWeight = FontWeight.Bold, color = colors.titleText)
                                    if (hasHusband) Text("স্বামীর অংশ (${if (hasChildren) "১/৪" else "১/২"}): ${spouseShare.roundToInt()}", fontWeight = FontWeight.Bold, color = colors.titleText)
                                    if (sonsCount > 0) Text("প্রতি পুত্রের অংশ: ${sonShare.roundToInt()}", fontWeight = FontWeight.Bold, color = colors.primaryAccent)
                                    if (daughtersCount > 0) Text("প্রতি কন্যার অংশ: ${daughterShare.roundToInt()}", fontWeight = FontWeight.Bold, color = colors.doneAccent)
                                    Text("বিঃদ্রঃ পিতা-মাতা বা জটিল ওয়ারিশের ক্ষেত্রে অভিজ্ঞ মুফতির ফতোয়া গ্রহণ করুন।", style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IslamicQuizSubView(
    bestScore: Int,
    onNewBestScore: (Int) -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    val questions = IslamicContentBank.QUIZ_QUESTIONS
    var idx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableIntStateOf(-1) }
    var finished by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (finished) {
            item(key = "quiz_result") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, strongSurface = true, contentPadding = PaddingValues(20.dp)) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("মাশাআল্লাহ! কুইজ সম্পন্ন হয়েছে", style = MaterialTheme.typography.titleMedium, color = colors.doneAccent, fontWeight = FontWeight.Bold)
                        Text("আপনার স্কোর: $score / ${questions.size}", style = MaterialTheme.typography.headlineMedium, color = colors.titleText, fontWeight = FontWeight.Bold)
                        Text("সর্বোচ্চ স্কোর: ${maxOf(bestScore, score)} / ${questions.size}", style = MaterialTheme.typography.bodyMedium, color = colors.primaryAccent)
                        Button(
                            onClick = {
                                idx = 0
                                score = 0
                                selectedOpt = -1
                                finished = false
                            },
                            shape = CircleShape
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("আবার খেলুন")
                        }
                    }
                }
            }
        } else {
            val q = questions[idx]
            item(key = "quiz_q_${q.id}") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, strongSurface = true, contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("প্রশ্ন ${idx + 1} / ${questions.size}", style = MaterialTheme.typography.labelLarge, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                            Text("স্কোর: $score", style = MaterialTheme.typography.labelLarge, color = colors.doneAccent, fontWeight = FontWeight.Bold)
                        }
                        Text(q.questionBn, style = MaterialTheme.typography.titleMedium, color = colors.titleText, fontWeight = FontWeight.Bold)
                        q.optionsBn.forEachIndexed { optIdx, optText ->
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
                                        if (isCorrect) score++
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
                                Text(q.explanationBn, style = MaterialTheme.typography.bodySmall, color = colors.titleText, modifier = Modifier.padding(12.dp))
                            }
                            Button(
                                onClick = {
                                    if (idx + 1 < questions.size) {
                                        idx++
                                        selectedOpt = -1
                                    } else {
                                        finished = true
                                        if (score > bestScore) onNewBestScore(score)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (idx + 1 < questions.size) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন", fontWeight = FontWeight.Bold)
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
    val context = LocalContext.current
    val playingId by ArabicAudioPlayer.playingId.collectAsStateWithLifecycle()
    DisposableEffect(Unit) { onDispose { ArabicAudioPlayer.stop() } }

    var tab by remember { mutableIntStateOf(0) } // 0 = 6 Kalimas, 1 = Namaz, 2 = Janaza, 3 = Safar

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "guides_tabs") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("৬ কলেমা", "নামায ও অযু", "জানাযা", "সফর/কসর").forEachIndexed { idx, lbl ->
                    val sel = tab == idx
                    Surface(
                        onClick = { tab = idx },
                        shape = CircleShape,
                        color = if (sel) colors.primaryAccent else colors.glassSurface,
                        border = BorderStroke(1.dp, if (sel) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier.weight(1f).heightIn(min = 42.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)) {
                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = if (sel) Color.White else colors.titleText, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        if (tab == 0) {
            items(IslamicContentBank.SIX_KALIMAS, key = { "kalima_${it.serial}" }) { k ->
                val audioKey = "kalima_${k.serial}"
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(k.titleBn, style = MaterialTheme.typography.titleSmall, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                            IconButton(
                                onClick = {
                                    ArabicAudioPlayer.toggleSpeak(context, audioKey, k.arabic, k.titleBn, lang, onShowMessage)
                                },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(if (playingId == audioKey) Icons.Filled.StopCircle else Icons.Filled.VolumeUp, contentDescription = "Listen", tint = colors.primaryAccent)
                            }
                        }
                        Text(k.arabic, fontFamily = fonts.arabic, fontSize = 22.sp, lineHeight = 36.sp, color = colors.titleText, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        Text("উচ্চারণ: ${k.pronunciationBn}", style = MaterialTheme.typography.bodySmall, color = colors.primaryAccent)
                        Text("অর্থ: ${k.meaningBn}", style = MaterialTheme.typography.bodySmall, color = colors.bodyText)
                    }
                }
            }
        } else {
            val steps = when (tab) {
                1 -> IslamicContentBank.NAMAZ_STEPS_GUIDE
                2 -> IslamicContentBank.JANAZA_QUICK_GUIDE
                else -> IslamicContentBank.SAFAR_QASR_GUIDE
            }
            items(steps, key = { "guide_${tab}_${it.stepNumber}" }) { step ->
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp, contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${step.stepNumber}. ${step.titleBn}", style = MaterialTheme.typography.titleSmall, color = colors.primaryAccent, fontWeight = FontWeight.Bold)
                        if (step.arabic.isNotBlank()) {
                            Text(step.arabic, fontFamily = fonts.arabic, fontSize = 21.sp, lineHeight = 34.sp, color = colors.titleText, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                        }
                        Text(step.detailBn, style = MaterialTheme.typography.bodySmall, color = colors.bodyText)
                    }
                }
            }
        }
    }
}
