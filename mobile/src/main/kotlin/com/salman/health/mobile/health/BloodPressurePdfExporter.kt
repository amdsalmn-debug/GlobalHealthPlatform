package com.salman.health.mobile.health

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.salman.health.shared.db.entity.BloodPressureRecordEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Tansiyon geçmişini basit, tek/çok sayfalı bir PDF rapora dönüştürür. Ekstra bir PDF kütüphanesi
 * gerektirmez; Android'in kendi android.graphics.pdf.PdfDocument API'sini kullanır.
 */
object BloodPressurePdfExporter {

    private const val PAGE_WIDTH = 595 // A4, 72dpi yaklaşık nokta genişliği
    private const val PAGE_HEIGHT = 842
    private const val ROWS_PER_PAGE = 32
    private const val LINE_HEIGHT = 20f

    fun export(context: Context, records: List<BloodPressureRecordEntity>): Uri {
        val document = PdfDocument()
        val titlePaint = Paint().apply { textSize = 16f; isFakeBoldText = true }
        val headerPaint = Paint().apply { textSize = 11f; isFakeBoldText = true }
        val bodyPaint = Paint().apply { textSize = 11f }
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR"))

        val sorted = records.sortedByDescending { it.recordedAtEpochMs }
        val chunks = if (sorted.isEmpty()) listOf(emptyList()) else sorted.chunked(ROWS_PER_PAGE)

        chunks.forEachIndexed { pageIndex, chunk ->
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex + 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            var y = 40f

            canvas.drawText("Tansiyon Takip Raporu", 40f, y, titlePaint)
            y += 24f
            canvas.drawText("Global Spor, Beslenme ve Sağlık Kontrol Platformu", 40f, y, bodyPaint)
            y += 24f

            canvas.drawText("Tarih/Saat", 40f, y, headerPaint)
            canvas.drawText("Büyük", 200f, y, headerPaint)
            canvas.drawText("Küçük", 260f, y, headerPaint)
            canvas.drawText("Nabız", 320f, y, headerPaint)
            canvas.drawText("Kol", 380f, y, headerPaint)
            canvas.drawText("Zaman", 430f, y, headerPaint)
            canvas.drawText("Not", 500f, y, headerPaint)
            y += LINE_HEIGHT

            chunk.forEach { record ->
                canvas.drawText(dateFormat.format(Date(record.recordedAtEpochMs)), 40f, y, bodyPaint)
                canvas.drawText(record.systolic.toString(), 200f, y, bodyPaint)
                canvas.drawText(record.diastolic.toString(), 260f, y, bodyPaint)
                canvas.drawText(record.pulse.toString(), 320f, y, bodyPaint)
                canvas.drawText(if (record.arm == "LEFT") "Sol" else "Sağ", 380f, y, bodyPaint)
                canvas.drawText(if (record.timeOfDay == "MORNING") "Sabah" else "Akşam", 430f, y, bodyPaint)
                record.note?.let { canvas.drawText(it.take(12), 500f, y, bodyPaint) }
                y += LINE_HEIGHT
            }

            if (sorted.isEmpty()) {
                canvas.drawText("Kayıtlı tansiyon ölçümü bulunmuyor.", 40f, y, bodyPaint)
            }

            canvas.drawText(
                "Bu rapor tıbbi tavsiye yerine geçmez; doktorunuzla paylaşmak için kullanabilirsiniz.",
                40f,
                PAGE_HEIGHT - 30f,
                Paint().apply { textSize = 9f },
            )

            document.finishPage(page)
        }

        val reportsDir = File(context.getExternalFilesDir(null), "reports").apply { mkdirs() }
        val file = File(reportsDir, "tansiyon_raporu_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()

        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
