package com.example.util

import android.content.Context
import android.util.Log
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.AppLanguage
import com.example.data.model.ChillaTrackerItem
import com.example.data.model.PersonalDuaItem
import com.example.data.model.ProfileData
import java.io.File
import java.io.FileOutputStream

/**
 * Generates a clean printable multi-page PDF of the user's daily Wazifa Routine,
 * active Chillas, and Personal Dua Board using native Android PdfDocument
 * and shares it via FileProvider (zero storage permissions).
 */
object WazifaPdfExporter {

    fun exportAndShareRoutinePdf(
        context: Context,
        profiles: List<ProfileData>,
        chillas: List<ChillaTrackerItem>,
        personalDuas: List<PersonalDuaItem>,
        language: AppLanguage
    ): Boolean {
        val doc = PdfDocument()
        val pageWidth = 595 // A4 @ 72dpi
        val pageHeight = 842
        val margin = 42f
        val maxTextWidth = pageWidth - (margin * 2)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B4F3A")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 11f
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0284C7")
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 11.5f
        }
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#CBD5E1")
            strokeWidth = 1f
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
        var canvas = page.canvas
        var y = margin + 16f

        fun ensureSpace(needed: Float) {
            if (y + needed > pageHeight - margin) {
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                canvas = page.canvas
                y = margin + 12f
            }
        }

        fun drawWrapped(text: String, paint: Paint, indent: Float = 0f, lineSpacing: Float = 16f) {
            val words = text.split(Regex("\\s+"))
            val line = StringBuilder()
            val avail = maxTextWidth - indent
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) > avail && line.isNotEmpty()) {
                    ensureSpace(lineSpacing)
                    canvas.drawText(line.toString(), margin + indent, y, paint)
                    y += lineSpacing
                    line.clear()
                    line.append(word)
                } else {
                    if (line.isNotEmpty()) line.append(' ')
                    line.append(word)
                }
            }
            if (line.isNotEmpty()) {
                ensureSpace(lineSpacing)
                canvas.drawText(line.toString(), margin + indent, y, paint)
                y += lineSpacing
            }
        }

        // Header
        val bdStatus = HijriDateHelper.ensureLoaded(context)
        canvas.drawText("IR Wazifa Library: Daily Amal & Dua Routine", margin, y, titlePaint)
        y += 18f
        canvas.drawText("Hijri: ${HijriDateHelper.fromGregorian(dayOffset = bdStatus.dayOffset).formatted(language)}, Personal Printable Copy", margin, y, subtitlePaint)
        y += 12f
        canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
        y += 22f

        // 1. Daily Waqt Amals
        profiles.forEach { profile ->
            ensureSpace(34f)
            canvas.drawText(profile.title.get(language), margin, y, sectionPaint)
            y += 18f
            val amals = profile.trackableAmals
            if (amals.isEmpty()) {
                drawWrapped("- No amals configured", subtitlePaint, indent = 10f)
            } else {
                amals.forEachIndexed { idx, amal ->
                    val countLabel = if (amal.countTarget > 1) " (${amal.countTarget}x)" else ""
                    drawWrapped("${idx + 1}. ${amal.title.get(language)}$countLabel", bodyPaint, indent = 8f)
                }
            }
            y += 10f
        }

        // 2. Active Chillas
        if (chillas.isNotEmpty()) {
            ensureSpace(36f)
            canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
            y += 18f
            canvas.drawText("Active Chilla / Khatam Trackers", margin, y, sectionPaint)
            y += 18f
            chillas.forEachIndexed { idx, ch ->
                drawWrapped(
                    "${idx + 1}. ${ch.title}: ${ch.completedDaysCount}/${ch.totalDays} days (${ch.targetCountPerDay}x/day)",
                    bodyPaint,
                    indent = 8f
                )
            }
            y += 10f
        }

        // 3. Personal Dua Board
        if (personalDuas.isNotEmpty()) {
            ensureSpace(36f)
            canvas.drawLine(margin, y, pageWidth - margin, y, dividerPaint)
            y += 18f
            canvas.drawText("My Personal & Family Dua Board", margin, y, sectionPaint)
            y += 18f
            personalDuas.forEachIndexed { idx, dua ->
                val who = if (dua.forWhom.isNotBlank()) " [${dua.forWhom}]" else ""
                drawWrapped("${idx + 1}. ${dua.title}$who", bodyPaint, indent = 8f)
                if (dua.note.isNotBlank()) {
                    drawWrapped(dua.note, subtitlePaint, indent = 18f, lineSpacing = 14f)
                }
            }
        }

        doc.finishPage(page)

        return runCatching {
            val outDir = File(context.cacheDir, "share_cards").apply { mkdirs() }
            val pdfFile = File(outDir, "IR_Wazifa_Routine.pdf")
            FileOutputStream(pdfFile).use { fos ->
                doc.writeTo(fos)
            }
            doc.close()
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "IR Wazifa Library: Daily Routine PDF")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooserTitle = when (language) {
                AppLanguage.URDU -> "PDF شیئر یا محفوظ کریں"
                AppLanguage.ENGLISH -> "Share or Save PDF"
                AppLanguage.BANGLA -> "PDF শেয়ার বা সেভ করুন"
            }
            context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
            true
        }.getOrElse { err ->
            Log.w("WazifaPdfExporter", "Failed to export or share routine PDF", err)
            runCatching { doc.close() }
                .onFailure { closeErr -> Log.w("WazifaPdfExporter", "Failed to close PDF document", closeErr) }
            false
        }
    }
}
