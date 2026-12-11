package com.example.data.export

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.PublisherEntity
import com.example.data.local.ServiceReportEntity
import com.example.data.local.VcmAssignmentEntity
import com.example.data.local.WeeklyProgramEntity
import java.io.File
import java.io.FileOutputStream

class ExportManager(private val context: Context) {
    private val exportsDir: File
        get() = File(context.cacheDir, "exports").apply { mkdirs() }

    fun generateVcmPdf(
        congregationName: String,
        program: WeeklyProgramEntity,
        assignments: List<VcmAssignmentEntity>,
    ): Uri {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.rgb(22, 42, 69)
        }
        val subtitlePaint = Paint().apply {
            textSize = 12f
            color = android.graphics.Color.rgb(75, 85, 99)
        }
        val sectionPaint = Paint().apply {
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.rgb(180, 123, 43)
        }
        val bodyPaint = Paint().apply {
            textSize = 11f
            color = android.graphics.Color.rgb(17, 24, 39)
        }

        var y = 48f
        canvas.drawText("ASSEMBLY MANAGER — PROGRAMME VCM", 40f, y, titlePaint)
        y += 22f
        canvas.drawText("$congregationName • ${program.weekLabel}", 40f, y, subtitlePaint)
        y += 18f
        canvas.drawText("Lecture : ${program.bibleReading} | Président : ${program.chairmanName}", 40f, y, bodyPaint)
        y += 16f
        canvas.drawText("Prières : ${program.openingPrayer} / ${program.closingPrayer}", 40f, y, bodyPaint)
        y += 28f

        assignments.groupBy { it.section }.forEach { (section, items) ->
            canvas.drawText(section.uppercase(), 40f, y, sectionPaint)
            y += 18f
            items.forEach { item ->
                val sub = if (item.substituteName.isNotBlank()) " (Rempl. ${item.substituteName})" else ""
                val asst = if (item.assistantName.isNotBlank()) " + ${item.assistantName}" else ""
                val line = "• [${item.durationMinutes} min] ${item.partTitle} — ${item.assigneeName}$asst$sub"
                canvas.drawText(line, 48f, y, bodyPaint)
                y += 18f
            }
            y += 10f
        }

        pdf.finishPage(page)
        val outFile = File(exportsDir, "vcm_${program.id}.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    fun generateS21Pdf(
        congregationName: String,
        publisher: PublisherEntity,
        reports: List<ServiceReportEntity>,
    ): Uri {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            textSize = 17f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            color = android.graphics.Color.rgb(22, 42, 69)
        }
        val bodyPaint = Paint().apply {
            textSize = 11f
            color = android.graphics.Color.rgb(17, 24, 39)
        }
        val notePaint = Paint().apply {
            textSize = 9.5f
            color = android.graphics.Color.rgb(100, 116, 139)
        }

        var y = 48f
        canvas.drawText("FICHE S-21 INTERNE (OUTIL COMPLÉMENTAIRE)", 40f, y, titlePaint)
        y += 20f
        canvas.drawText("$congregationName — ${publisher.fullName} (${publisher.serviceStatus})", 40f, y, bodyPaint)
        y += 24f

        reports.filter { it.publisherId == publisher.id }.forEach { rep ->
            val hrs = rep.hours?.toString() ?: "-"
            val lock = if (rep.isLocked) "[Clôturé]" else "[Ouvert]"
            canvas.drawText(
                "${rep.reportMonth}  |  Part.: ${if (rep.participated) "Oui" else "Non"}  |  Heures: $hrs  |  Cours: ${rep.bibleStudies}  $lock",
                40f,
                y,
                bodyPaint,
            )
            y += 18f
        }

        y += 24f
        canvas.drawText("Outil administratif interne indépendant. Ne remplace pas les procédures officielles.", 40f, y, notePaint)
        pdf.finishPage(page)

        val outFile = File(exportsDir, "s21_${publisher.id}.pdf")
        FileOutputStream(outFile).use { pdf.writeTo(it) }
        pdf.close()
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    fun generateReportsCsv(
        congregationName: String,
        reports: List<ServiceReportEntity>,
    ): Uri {
        val sb = StringBuilder()
        // UTF-8 BOM for Excel compatibility
        sb.append('\uFEFF')
        sb.append("Congregation;Month;Publisher;Participated;Hours;BibleStudies;Locked;Remarks\n")
        reports.forEach { r ->
            val safeRemarks = r.remarks.replace(";", ",").replace("\n", " ")
            sb.append("${congregationName.replace(";", ",")};${r.reportMonth};${r.publisherName};${r.participated};${r.hours ?: ""};${r.bibleStudies};${r.isLocked};$safeRemarks\n")
        }
        val outFile = File(exportsDir, "service_reports_${System.currentTimeMillis()}.csv")
        outFile.writeText(sb.toString(), Charsets.UTF_8)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

    fun shareFileUri(uri: Uri, mimeType: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareTextManually(message: String, title: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
