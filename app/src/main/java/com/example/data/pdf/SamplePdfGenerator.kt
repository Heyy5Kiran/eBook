package com.example.data.pdf

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * Generates authentic multi-page study PDFs inside app-internal storage using Android's
 * native PdfDocument API so the built-in PdfRenderer reader and offline SHA-256 verification
 * work end-to-end immediately, even before connecting a live Cloudflare R2 bucket.
 */
class SamplePdfGenerator(private val context: Context) {

    data class GeneratedPdfResult(
        val file: File,
        val pageCount: Int,
        val sizeBytes: Long,
        val sha256: String
    )

    private val pdfDir: File
        get() = File(context.filesDir, "pdfs").apply { if (!exists()) mkdirs() }

    fun getPdfFile(fileName: String): File = File(pdfDir, fileName.substringAfterLast('/'))

    suspend fun ensureSamplePdf(
        fileName: String,
        title: String,
        subtitle: String,
        author: String,
        categoryLabel: String,
        chapters: List<Pair<String, List<String>>>
    ): GeneratedPdfResult = withContext(Dispatchers.IO) {
        val target = getPdfFile(fileName)
        val totalPages = 1 + chapters.size

        if (!target.exists() || target.length() < 512L) {
            val document = PdfDocument()
            val pageWidth = 595 // A4 width in PostScript points
            val pageHeight = 842 // A4 height

            // Cover Page
            val coverInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val coverPage = document.startPage(coverInfo)
            drawCoverPage(coverPage.canvas, pageWidth.toFloat(), pageHeight.toFloat(), title, subtitle, author, categoryLabel)
            document.finishPage(coverPage)

            // Content Pages
            chapters.forEachIndexed { idx, (heading, bullets) ->
                val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, idx + 2).create()
                val page = document.startPage(info)
                drawChapterPage(
                    page.canvas,
                    pageWidth.toFloat(),
                    pageHeight.toFloat(),
                    title,
                    heading,
                    bullets,
                    idx + 2,
                    totalPages
                )
                document.finishPage(page)
            }

            FileOutputStream(target).use { out ->
                document.writeTo(out)
            }
            document.close()
        }

        val sha = computeSha256(target)
        GeneratedPdfResult(
            file = target,
            pageCount = totalPages,
            sizeBytes = target.length(),
            sha256 = sha
        )
    }

    private fun drawCoverPage(
        canvas: android.graphics.Canvas,
        w: Float,
        h: Float,
        title: String,
        subtitle: String,
        author: String,
        category: String
    ) {
        val bg = Paint().apply { color = Color.parseColor("#0A1D37") }
        canvas.drawRect(0f, 0f, w, h, bg)

        val stripe = Paint().apply { color = Color.parseColor("#1D4ED8") }
        canvas.drawRect(0f, h * 0.62f, w, h, stripe)

        val accent = Paint().apply { color = Color.parseColor("#F97316") }
        canvas.drawRoundRect(RectF(48f, 96f, 180f, 130f), 17f, 17f, accent)

        val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("CHAKRIR BAZAR", 63f, 118f, badgeText)

        val catPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#93C5FD")
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(category.uppercase(), 48f, 200f, catPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        drawWrappedText(canvas, title, 48f, 260f, w - 96f, 44f, titlePaint)

        val barPaint = Paint().apply { color = Color.parseColor("#F97316") }
        canvas.drawRect(48f, 405f, 148f, 412f, barPaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 17f
        }
        drawWrappedText(canvas, subtitle, 48f, 450f, w - 96f, 26f, subPaint)

        val authorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 16f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("Compiled by: $author", 48f, h - 128f, authorPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#BFDBFE")
            textSize = 13f
        }
        canvas.drawText("Chakrir Bazar eBook Library • Protected In-App Reading Edition", 48f, h - 86f, footerPaint)
    }

    private fun drawChapterPage(
        canvas: android.graphics.Canvas,
        w: Float,
        h: Float,
        bookTitle: String,
        heading: String,
        paragraphs: List<String>,
        pageNum: Int,
        totalPages: Int
    ) {
        val bg = Paint().apply { color = Color.WHITE }
        canvas.drawRect(0f, 0f, w, h, bg)

        val headerLine = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 1.5f }
        canvas.drawLine(48f, 64f, w - 48f, 64f, headerLine)

        val runningPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("CHAKRIR BAZAR • $bookTitle".take(64), 48f, 50f, runningPaint)

        val pill = Paint().apply { color = Color.parseColor("#FFEDD5") }
        canvas.drawRoundRect(RectF(48f, 92f, 152f, 118f), 8f, 8f, pill)
        val pillText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EA580C")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("CHAPTER ${pageNum - 1}", 64f, 109f, pillText)

        val hPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0A1D37")
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        var y = drawWrappedText(canvas, heading, 48f, 154f, w - 96f, 32f, hPaint) + 18f

        val rule = Paint().apply { color = Color.parseColor("#1D4ED8") }
        canvas.drawRect(48f, y, 128f, y + 4f, rule)
        y += 30f

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 14.5f
        }
        val bulletDot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F97316") }

        for (item in paragraphs) {
            if (y > h - 100f) break
            canvas.drawCircle(56f, y - 5f, 3.5f, bulletDot)
            y = drawWrappedText(canvas, item, 72f, y, w - 120f, 22f, bodyPaint) + 18f
        }

        val footerCard = Paint().apply { color = Color.parseColor("#F1F5F9") }
        canvas.drawRoundRect(RectF(48f, h - 115f, w - 48f, h - 68f), 10f, 10f, footerCard)
        val tipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0A1D37")
            textSize = 11.5f
        }
        canvas.drawText("Study Tip: Bookmark this page inside the Chakrir Bazar reader to resume faster.", 64f, h - 87f, tipPaint)

        val pagePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 11.5f
        }
        canvas.drawText("Page $pageNum of $totalPages", w - 122f, h - 36f, pagePaint)
    }

    private fun drawWrappedText(
        canvas: android.graphics.Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        lineHeight: Float,
        paint: Paint
    ): Float {
        var y = startY
        val words = text.split(" ")
        var line = ""
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line, x, y, paint)
                y += lineHeight
                line = word
            } else {
                line = candidate
            }
        }
        if (line.isNotEmpty()) {
            canvas.drawText(line, x, y, paint)
            y += lineHeight
        }
        return y
    }

    fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(8192)
            var read = input.read(buffer)
            while (read > 0) {
                digest.update(buffer, 0, read)
                read = input.read(buffer)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    fun verifyIntegrity(file: File, expectedSha256: String?): Boolean {
        if (!file.exists() || file.length() == 0L) return false
        // Verify %PDF- magic header
        val headerOk = runCatching {
            file.inputStream().use { input ->
                val header = ByteArray(5)
                val n = input.read(header)
                n == 5 && String(header, Charsets.US_ASCII) == "%PDF-"
            }
        }.getOrDefault(false)
        if (!headerOk) return false
        if (expectedSha256.isNullOrBlank()) return true
        return computeSha256(file).equals(expectedSha256, ignoreCase = true)
    }
}
