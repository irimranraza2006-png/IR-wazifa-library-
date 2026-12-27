package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.NamazDailyLogEntity
import com.example.data.local.NaflDailyLogEntity
import com.example.data.model.HanafiPrayerSpecs
import com.example.data.model.PrayerFardStatus
import com.example.i18n.formatDigits
import com.example.ui.theme.LocalAppSettings
import com.example.ui.theme.LocalLiquidGlassColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NamazWaqtTrackingCard(
    waqtId: String,
    log: NamazDailyLogEntity?,
    naflLog: NaflDailyLogEntity?,
    sunnahTrackingEnabled: Boolean,
    naflDailyGoalRakats: Int,
    onSetFardStatus: (PrayerFardStatus) -> Unit,
    onToggleSunnahCategory: (isMuakkadah: Boolean, rakats: Int, done: Boolean) -> Unit,
    onSetWitrStatus: (PrayerFardStatus) -> Unit,
    onAdjustNafl: (deltaRakats: Int, deltaPrayers: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalLiquidGlassColors.current
    val lang = LocalAppSettings.current.language
    val spec = HanafiPrayerSpecs.specFor(waqtId)
    val fardStatus = PrayerFardStatus.fromKey(log?.fardStatus)
    val witrStatus = PrayerFardStatus.fromKey(log?.witrStatus)
    val prayerMarkedDone = fardStatus == PrayerFardStatus.PRAYED &&
        (!spec.hasWitrWajib || witrStatus == PrayerFardStatus.PRAYED)
    var userExpanded by remember(waqtId, prayerMarkedDone) { mutableStateOf(!prayerMarkedDone) }

    LiquidGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("namaz_tracking_card_$waqtId"),
        cornerRadius = 18.dp,
        strongSurface = true,
        borderColor = if (prayerMarkedDone) colors.doneAccent.copy(alpha = 0.5f) else colors.primaryAccent.copy(alpha = 0.35f),
        onClick = if (prayerMarkedDone) ({ userExpanded = !userExpanded }) else null,
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Filled.Mosque,
                    contentDescription = when (lang) {
                        com.example.data.model.AppLanguage.URDU -> "نماز ٹریکنگ"
                        com.example.data.model.AppLanguage.ENGLISH -> "Prayer tracking"
                        com.example.data.model.AppLanguage.BANGLA -> "নামাজ ট্র্যাকিং"
                    },
                    tint = if (prayerMarkedDone) colors.doneAccent else colors.primaryAccent,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (lang) {
                            com.example.data.model.AppLanguage.URDU -> "نمازِ ${spec.label(lang)}"
                            com.example.data.model.AppLanguage.ENGLISH -> "${spec.label(lang)} Prayer"
                            com.example.data.model.AppLanguage.BANGLA -> "${spec.label(lang)} নামাজ"
                        },
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = colors.titleText
                    )
                    if (prayerMarkedDone && !userExpanded) {
                        Text(
                            text = when (lang) {
                                com.example.data.model.AppLanguage.URDU -> "مکمل • تفصیل دیکھنے کے لیے ٹیپ کریں"
                                com.example.data.model.AppLanguage.ENGLISH -> "Completed • Tap to view details"
                                com.example.data.model.AppLanguage.BANGLA -> "পড়া সম্পন্ন • বিস্তারিত দেখতে ট্যাপ করুন"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.doneAccent
                        )
                    }
                }
                FardStatusBadge(status = fardStatus)
            }

            if (userExpanded) {
            Spacer(modifier = Modifier.height(10.dp))

            // 1. Status + Fard Section
            val fardRakatDigits = formatDigits(spec.fardRakats, lang)
            Text(
                text = when (lang) {
                    com.example.data.model.AppLanguage.URDU -> "فرض ($fardRakatDigits رکعت)"
                    com.example.data.model.AppLanguage.ENGLISH -> "Fard ($fardRakatDigits Rakats)"
                    com.example.data.model.AppLanguage.BANGLA -> "ফরজ ($fardRakatDigits রাকাত)"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.titleText
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                listOf(
                    PrayerFardStatus.PENDING,
                    PrayerFardStatus.PRAYED,
                    PrayerFardStatus.MISSED,
                    PrayerFardStatus.QAZA_CONFIRMED
                ).forEach { status ->
                    StatusSelectChip(
                        label = status.label(lang),
                        selected = fardStatus == status,
                        accent = statusAccentColor(status),
                        testTag = "fard_status_${waqtId}_${status.key}",
                        onClick = { onSetFardStatus(status) }
                    )
                }
            }

            // 2. Sunnah Section (separate Mu'akkadah and Ghair Mu'akkadah)
            if (sunnahTrackingEnabled && (spec.sunnahMuakkadahRakats > 0 || spec.sunnahGhairMuakkadahRakats > 0)) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = when (lang) {
                        com.example.data.model.AppLanguage.URDU -> "سنت (رکعت کے حساب سے الگ اندراج)"
                        com.example.data.model.AppLanguage.ENGLISH -> "Sunnah (tracked separately by rakats)"
                        com.example.data.model.AppLanguage.BANGLA -> "সুন্নত (রাকাতভিত্তিক পৃথক হিসাব)"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.titleText
                )
                Spacer(modifier = Modifier.height(4.dp))
                if (spec.sunnahMuakkadahRakats > 0) {
                    val done = log?.sunnahMuakkadahDone == true
                    val smDigits = formatDigits(spec.sunnahMuakkadahRakats, lang)
                    CheckRowItem(
                        label = when (lang) {
                            com.example.data.model.AppLanguage.URDU -> "سنتِ مؤکدہ — $smDigits رکعت"
                            com.example.data.model.AppLanguage.ENGLISH -> "Sunnah Mu'akkadah — $smDigits Rakats"
                            com.example.data.model.AppLanguage.BANGLA -> "সুন্নতে মুয়াক্কাদা — $smDigits রাকাত"
                        },
                        checked = done,
                        testTag = "sunnah_muakkadah_$waqtId",
                        onClick = { onToggleSunnahCategory(true, spec.sunnahMuakkadahRakats, !done) }
                    )
                }
                if (spec.sunnahGhairMuakkadahRakats > 0) {
                    val done = log?.sunnahGhairMuakkadahDone == true
                    val sgmDigits = formatDigits(spec.sunnahGhairMuakkadahRakats, lang)
                    CheckRowItem(
                        label = when (lang) {
                            com.example.data.model.AppLanguage.URDU -> "سنتِ غیر مؤکدہ — $sgmDigits رکعت"
                            com.example.data.model.AppLanguage.ENGLISH -> "Sunnah Ghair Mu'akkadah — $sgmDigits Rakats"
                            com.example.data.model.AppLanguage.BANGLA -> "সুন্নতে গায়রে মুয়াক্কাদা — $sgmDigits রাকাত"
                        },
                        checked = done,
                        testTag = "sunnah_ghair_muakkadah_$waqtId",
                        onClick = { onToggleSunnahCategory(false, spec.sunnahGhairMuakkadahRakats, !done) }
                    )
                }
            }

            // 3. Separate Hanafi Witr (Isha only)
            if (spec.hasWitrWajib) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.6f))
                Spacer(modifier = Modifier.height(10.dp))

                val witrDigits = formatDigits(spec.witrRakats, lang)
                Text(
                    text = when (lang) {
                        com.example.data.model.AppLanguage.URDU -> "حنفی وتر ($witrDigits رکعت واجب)"
                        com.example.data.model.AppLanguage.ENGLISH -> "Hanafi Witr ($witrDigits Rakats Wajib)"
                        com.example.data.model.AppLanguage.BANGLA -> "হানাফি বিতর ($witrDigits রাকাত ওয়াজিব)"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.titleText
                )
                val noteText = spec.note(lang)
                if (noteText.isNotBlank()) {
                    Text(
                        text = noteText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        PrayerFardStatus.PENDING,
                        PrayerFardStatus.PRAYED,
                        PrayerFardStatus.MISSED,
                        PrayerFardStatus.QAZA_CONFIRMED
                    ).forEach { st ->
                        StatusSelectChip(
                            label = st.label(lang),
                            selected = witrStatus == st,
                            accent = if (st == PrayerFardStatus.PRAYED || st == PrayerFardStatus.QAZA_CONFIRMED) {
                                colors.secondaryAccent
                            } else statusAccentColor(st),
                            testTag = "witr_status_${st.key}",
                            onClick = { onSetWitrStatus(st) }
                        )
                    }
                }
            }

            // 4. Separate Nafl daily quick tracker
            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = colors.glassBorder.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(8.dp))

            val naflDone = naflLog?.completedRakats ?: 0
            val goalDigits = formatDigits(naflDailyGoalRakats, lang)
            val doneDigits = formatDigits(naflDone, lang)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (lang) {
                            com.example.data.model.AppLanguage.URDU -> "روزانہ نفل (اختیاری ہدف: $goalDigits رکعت)"
                            com.example.data.model.AppLanguage.ENGLISH -> "Daily Nafl (optional goal: $goalDigits Rakats)"
                            com.example.data.model.AppLanguage.BANGLA -> "দৈনিক নফল (ঐচ্ছিক লক্ষ্য: $goalDigits রাকাত)"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.titleText
                    )
                    Text(
                        text = when (lang) {
                            com.example.data.model.AppLanguage.URDU -> "آج ادا: $doneDigits رکعت (ہدف پورا نہ ہونے پر گناہ یا فوت شمار نہیں ہوتا)"
                            com.example.data.model.AppLanguage.ENGLISH -> "Prayed today: $doneDigits rakats (optional — never marked missed)"
                            com.example.data.model.AppLanguage.BANGLA -> "আজ আদায়: $doneDigits রাকাত (লক্ষ্য পূর্ণ না হলে গুনাহ বা মিসড ধরা হয় না)"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.mutedText
                    )
                }
                IconButton(
                    onClick = { onAdjustNafl(-2, -1) },
                    enabled = naflDone >= 2,
                    modifier = Modifier.testTag("nafl_minus_$waqtId")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = when (lang) {
                            com.example.data.model.AppLanguage.URDU -> "2 رکعت نفل کم کریں"
                            com.example.data.model.AppLanguage.ENGLISH -> "Remove 2 Nafl rakats"
                            com.example.data.model.AppLanguage.BANGLA -> "২ রাকাত নফল কমান"
                        },
                        tint = if (naflDone >= 2) colors.titleText else colors.mutedText
                    )
                }
                IconButton(
                    onClick = { onAdjustNafl(2, 1) },
                    modifier = Modifier.testTag("nafl_plus_$waqtId")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = when (lang) {
                            com.example.data.model.AppLanguage.URDU -> "2 رکعت نفل شامل کریں"
                            com.example.data.model.AppLanguage.ENGLISH -> "Add 2 Nafl rakats"
                            com.example.data.model.AppLanguage.BANGLA -> "২ রাকাত নফল যোগ করুন"
                        },
                        tint = colors.primaryAccent
                    )
                }
            }
            }
        }
    }
}

@Composable
fun FardStatusBadge(status: PrayerFardStatus, modifier: Modifier = Modifier) {
    val accent = statusAccentColor(status)
    val lang = LocalAppSettings.current.language
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Text(
            text = status.shortBadgeLabel(lang),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
            color = accent,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun statusAccentColor(status: PrayerFardStatus): Color {
    val colors = LocalLiquidGlassColors.current
    return when (status) {
        PrayerFardStatus.PENDING -> colors.mutedText
        PrayerFardStatus.PRAYED -> colors.doneAccent
        PrayerFardStatus.MISSED -> MaterialTheme.colorScheme.error
        PrayerFardStatus.QAZA_CONFIRMED -> colors.secondaryAccent
    }
}

@Composable
private fun StatusSelectChip(
    label: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.18f) else colors.glassSurfaceStrong,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) accent else colors.glassBorder
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = if (selected) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) accent else colors.mutedText,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) accent else colors.titleText
            )
        }
    }
}

@Composable
private fun CheckRowItem(
    label: String,
    checked: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalLiquidGlassColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = if (checked) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
            contentDescription = label,
            tint = if (checked) colors.doneAccent else colors.mutedText,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (checked) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = colors.titleText
        )
    }
}
