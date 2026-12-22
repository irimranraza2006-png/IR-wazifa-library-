package com.example.ui.screens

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
                listOf("morning" to "সকালের আযকার", "evening" to "সন্ধ্যার আযকার").forEach { (key, label) ->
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
                        text = "${entry.reference}, কার্ডে ট্যাপ করে গণনা করুন",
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
                                text = "${formatDigits(chilla.completedDaysCount, lang)} / ${formatDigits(chilla.totalDays, lang)} দিন, বাকি ${formatDigits(chilla.remainingDays, lang)} দিন",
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
                        text = "মা-বাবা, পরিবার, অসুস্থ আত্মীয় বা নিজের বিশেষ হাজতের দোয়ার তালিকা এখানে লিখে রাখুন। মুনাজাতের সময় এক নজরে মনে পড়ে যাবে।",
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
                listOf("কাযা নামায", "হানাফী যাকাত", "মীরাস (উত্তরাধিকার)").forEachIndexed { idx, label ->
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
                            Text(
                                text = "প্রতিটি ওয়াক্ত আলাদাভাবে সংরক্ষিত। কাজা আদায় নিশ্চিত করলে লেজারে এন্ট্রি হবে এবং কখনো শূন্যের নিচে যাবে না বা ডাবল-কাউন্ট হবে না।",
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
                                    Text("+১ বছর যোগ করুন", maxLines = 1)
                                }
                                Button(
                                    onClick = { showInitialBalanceDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryAccent),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("হিসাব সম্পাদনা", maxLines = 1)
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
                        val durationText = when {
                            daysNeeded < 30 -> "${formatDigits(daysNeeded, lang)} দিন"
                            remDays == 0 -> "${formatDigits(monthsApprox, lang)} মাস (${formatDigits(daysNeeded, lang)} দিন)"
                            else -> "${formatDigits(monthsApprox, lang)} মাস ${formatDigits(remDays, lang)} দিন"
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
                                            text = "স্মার্ট কাযা রোডম্যাপ প্ল্যানার",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = colors.titleText
                                        )
                                        Text(
                                            text = "প্রতিদিন অতিরিক্ত কয় ওয়াক্ত কাযা পড়বেন?",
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
                                            Icon(Icons.Filled.Remove, contentDescription = "কমান", tint = colors.secondaryAccent)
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
                                            Icon(Icons.Filled.Add, contentDescription = "বাড়ান", tint = colors.secondaryAccent)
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
                                            Text("সম্ভাব্য সময়", style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
                                            Text(
                                                text = durationText,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.secondaryAccent
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("আনুমানিক সমাপ্তি", style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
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
                val rows = listOf(
                    Triple("fajr", "ফজর (২ রাকাত ফরজ)", qazaCounts.fajr),
                    Triple("zuhr", "যোহর (৪ রাকাত ফরজ)", qazaCounts.zuhr),
                    Triple("asr", "আসর (৪ রাকাত ফরজ)", qazaCounts.asr),
                    Triple("maghrib", "মাগরিব (৩ রাকাত ফরজ)", qazaCounts.maghrib),
                    Triple("isha", "এশা (৪ রাকাত ফরজ)", qazaCounts.isha),
                    Triple("witr", "হানাফি বিতর (৩ রাকাত ওয়াজিব)", qazaCounts.witr)
                )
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
                                    IconButton(onClick = { onAddQazaBalance(waqtId, -1, "ব্যালেন্স সংশোধন") }, enabled = count > 0) {
                                        Icon(Icons.Filled.Remove, contentDescription = "কমান", tint = if (count > 0) colors.doneAccent else colors.mutedText)
                                    }
                                    Text(
                                        text = formatDigits(count, lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.primaryAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(onClick = { onAddQazaBalance(waqtId, 1, "কাজা যোগ") }) {
                                        Icon(Icons.Filled.Add, contentDescription = "যোগ করুন", tint = colors.primaryAccent)
                                    }
                                }
                            }
                            if (count > 0) {
                                Button(
                                    onClick = { onConfirmQazaPrayed(waqtId, "কাজা ম্যানেজার থেকে আদায় নিশ্চিত") },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.doneAccent),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("কাজা আদায় নিশ্চিত করুন (-১)", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                item(key = "qaza_hanafi_notes") {
                    LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp, contentPadding = PaddingValues(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("হানাফি ফিকহি নোট (সতর্কতা)", style = MaterialTheme.typography.titleSmall, color = colors.titleText, fontWeight = FontWeight.Bold)
                            val isFemaleQazaMode = LocalAppSettings.current.userGenderMode == com.example.data.model.UserGenderMode.FEMALE
                            Text(
                                text = if (isFemaleQazaMode) {
                                    "• বালেগ হওয়ার পর থেকে ছুটে যাওয়া প্রতিটি ফরজ ও ৩ রাকাত বিতর ওয়াজিবের কাজা আদায় আবশ্যক।\n• হায়েজ ও নিফাসকালীন নামাজ মাফ — অ্যাপ কখনো অনুমান করে কোনো দিন বাদ দেয় না; সন্দেহ হলে বিজ্ঞ আলেম/মুফতির পরামর্শ নিন।\n• মিসড ওয়াক্ত স্বয়ংক্রিয়ভাবে কাজা আদায় নিশ্চিত হিসেবে গণ্য হয় না; আপনাকে নিজে নিশ্চিত করতে হবে।"
                                } else {
                                    "• বালেগ হওয়ার পর থেকে ছুটে যাওয়া প্রতিটি ফরজ ও ৩ রাকাত বিতর ওয়াজিবের কাজা আদায় আবশ্যক।\n• সন্দেহ বা দীর্ঘমেয়াদী কাজা হিসাবের ক্ষেত্রে বিজ্ঞ আলেম/মুফতির পরামর্শ নিয়ে ব্যালেন্স নির্ধারণ করুন।\n• মিসড ওয়াক্ত স্বয়ংক্রিয়ভাবে কাজা আদায় নিশ্চিত হিসেবে গণ্য হয় না; আপনাকে নিজে নিশ্চিত করতে হবে।"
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
                            text = "সাম্প্রতিক লেনদেন ইতিহাস (${formatDigits(qazaTransactions.size.coerceAtMost(15), lang)})",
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

    if (showInitialBalanceDialog) {
        var fajrStr by remember { mutableStateOf(qazaCounts.fajr.toString()) }
        var zuhrStr by remember { mutableStateOf(qazaCounts.zuhr.toString()) }
        var asrStr by remember { mutableStateOf(qazaCounts.asr.toString()) }
        var maghribStr by remember { mutableStateOf(qazaCounts.maghrib.toString()) }
        var ishaStr by remember { mutableStateOf(qazaCounts.isha.toString()) }
        var witrStr by remember { mutableStateOf(qazaCounts.witr.toString()) }

        AlertDialog(
            onDismissRequest = { showInitialBalanceDialog = false },
            title = { Text("প্রাথমিক কাজা হিসাব সম্পাদনা") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fajrStr, onValueChange = { fajrStr = it }, label = { Text("ফজর") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = zuhrStr, onValueChange = { zuhrStr = it }, label = { Text("যোহর") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = asrStr, onValueChange = { asrStr = it }, label = { Text("আসর") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = maghribStr, onValueChange = { maghribStr = it }, label = { Text("মাগরিব") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = ishaStr, onValueChange = { ishaStr = it }, label = { Text("এশা") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = witrStr, onValueChange = { witrStr = it }, label = { Text("হানাফি বিতর (ওয়াজিব)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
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
                }) { Text("সংরক্ষণ করুন") }
            },
            dismissButton = {
                TextButton(onClick = { showInitialBalanceDialog = false }) { Text("বাতিল") }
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
    onSubmitDailyQuiz: (dateKey: String, score: Int, totalQuestions: Int, answersSummary: String) -> Unit = { _, _, _, _ -> }
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val genderMode = LocalAppSettings.current.userGenderMode
    val todayKey = remember { com.example.util.DailyQuizEngine.todayDateKey() }

    var dailyMode by remember { mutableStateOf(true) } // true = Daily Rotating Challenge, false = Topic Practice
    var liveAdminQuizzes by remember { mutableStateOf<List<com.example.util.AdminQuizItem>>(emptyList()) }

    LaunchedEffect(Unit) {
        liveAdminQuizzes = runCatching { onFetchAdminQuizzes() }.getOrDefault(emptyList())
    }

    val availableTopics = remember(genderMode) {
        if (genderMode == com.example.data.model.UserGenderMode.FEMALE) {
            QuizTopic.entries
        } else {
            QuizTopic.entries.filter { it != QuizTopic.WOMEN_FIQH }
        }
    }
    var selectedTopic by remember { mutableStateOf(QuizTopic.ALL) }

    val questionEntries = remember(dailyMode, selectedTopic, genderMode, liveAdminQuizzes, todayKey) {
        if (dailyMode) {
            com.example.util.DailyQuizEngine.buildDailyQuestions(
                dateKey = todayKey,
                genderMode = genderMode,
                adminQuizzes = liveAdminQuizzes,
                targetCount = 5
            )
        } else {
            TaharahKitabBank.FIQH_QUIZ_BANK
                .filter { genderMode == com.example.data.model.UserGenderMode.FEMALE || it.topic != QuizTopic.WOMEN_FIQH }
                .filter { selectedTopic == QuizTopic.ALL || it.topic == selectedTopic }
                .map { it.question to false }
        }
    }

    var idx by remember(dailyMode, selectedTopic) { mutableIntStateOf(0) }
    var score by remember(dailyMode, selectedTopic) { mutableIntStateOf(0) }
    var selectedOpt by remember(dailyMode, selectedTopic) { mutableIntStateOf(-1) }
    var finished by remember(dailyMode, selectedTopic) { mutableStateOf(false) }
    var answerLog by remember(dailyMode, selectedTopic) { mutableStateOf(listOf<String>()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "quiz_mode_pills") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    true to "আজকের কুইজ ($todayKey)",
                    false to "বিষয়ভিত্তিক প্র্যাকটিস"
                ).forEach { (isDaily, label) ->
                    val active = dailyMode == isDaily
                    Surface(
                        onClick = { dailyMode = isDaily },
                        shape = RoundedCornerShape(14.dp),
                        color = if (active) colors.primaryAccent else colors.glassSurfaceStrong,
                        border = BorderStroke(1.dp, if (active) colors.primaryAccent else colors.glassBorder),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag(if (isDaily) "quiz_mode_daily" else "quiz_mode_practice")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (active) Color.White else colors.titleText,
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
                        text = if (adminCount > 0) {
                            "প্রতিদিন নতুন প্রশ্ন আসে! আজকের সেটে অ্যাডমিনের দেওয়া ${formatDigits(adminCount, lang)}টি লাইভ প্রশ্নসহ মোট ${formatDigits(questionEntries.size, lang)}টি প্রশ্ন রয়েছে।"
                        } else {
                            "প্রতিদিন স্বয়ংক্রিয়ভাবে নতুন ${formatDigits(questionEntries.size, lang)}টি প্রশ্ন আসে। খেলে জিতুন ও কমিউনিটি র‍্যাংকে এগিয়ে যান!"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.titleText,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        } else {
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
                                    text = topic.labelBn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (sel) Color.White else colors.titleText,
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
                        Text("مَا شَاءَ اللّٰهُ — কুইজ সম্পন্ন হয়েছে", style = MaterialTheme.typography.titleMedium, color = colors.doneAccent, fontWeight = FontWeight.Bold)
                        Text(
                            text = "আপনার স্কোর: ${formatDigits(score, lang)} / ${formatDigits(questionEntries.size, lang)}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.titleText,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "সর্বোচ্চ স্কোর: ${formatDigits(maxOf(bestScore, score), lang)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.primaryAccent
                        )
                        if (dailyMode) {
                            Text(
                                text = "আপনার আজকের ফলাফল ও উত্তর লিডারবোর্ডে সংরক্ষিত হচ্ছে।",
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
                            Text("আবার খেলুন")
                        }
                    }
                }
            }
        } else if (questionEntries.isNotEmpty()) {
            val safeIdx = idx.coerceIn(0, questionEntries.lastIndex)
            val (q, isAdminQuestion) = questionEntries[safeIdx]
            item(key = "quiz_q_${dailyMode}_${selectedTopic.name}_${q.id}") {
                LiquidGlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp, strongSurface = true, contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "${if (dailyMode) "আজকের কুইজ" else selectedTopic.labelBn} • প্রশ্ন ${formatDigits(safeIdx + 1, lang)} / ${formatDigits(questionEntries.size, lang)}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primaryAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "স্কোর: ${formatDigits(score, lang)}",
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
                                    text = "★ অ্যাডমিন লাইভ প্রশ্ন",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.secondaryAccent,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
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
                                Text(q.explanationBn, style = MaterialTheme.typography.bodySmall, color = colors.titleText, modifier = Modifier.padding(12.dp))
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
                                Text(if (safeIdx + 1 < questionEntries.size) "পরবর্তী প্রশ্ন" else "ফলাফল দেখুন", fontWeight = FontWeight.Bold)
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
    val tabs = remember(isFemaleMode) {
        buildList {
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
                            Text("অর্থ: ${k.meaningBn}", style = MaterialTheme.typography.bodySmall, color = colors.bodyText)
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
                                text = "ফরয গোসলের সুন্নাত ও পরিপূর্ণ ধাপ (৪ দফা)",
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
                            Text("সূত্র: ${rule.sourceBn}", style = MaterialTheme.typography.labelSmall, color = colors.mutedText)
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

