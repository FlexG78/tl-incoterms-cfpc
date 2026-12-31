package sn.cfpc.tlincoterms.native

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import java.io.ByteArrayOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min

object PdfExporter {

    private const val A4_WIDTH = 595
    private const val A4_HEIGHT = 842

    /**
     * Génère un PDF texte propre en mémoire d'abord, vérifie qu'il est non vide,
     * puis l'écrit et flush() sur [output] SANS fermer le flux de l'appelant.
     * Retourne la taille exacte en octets écrite.
     */
    fun writeTextPdf(
        output: OutputStream,
        title: String,
        body: String,
        qrBitmap: Bitmap? = null
    ): Long {
        val bytes = buildTextPdfBytes(title = title, body = body, qrBitmap = qrBitmap)
        require(bytes.size > 100) { "Le PDF généré est vide (${bytes.size} octets)." }
        output.write(bytes)
        output.flush()
        return bytes.size.toLong()
    }

    /**
     * Génère un PDF multi-pages à partir d'images scannées/recadrées (A4 avec marges propres).
     * Retourne la taille exacte en octets écrite.
     */
    fun writeImagesPdf(
        output: OutputStream,
        bitmaps: List<Bitmap>
    ): Long {
        require(bitmaps.isNotEmpty()) { "Aucune image à exporter en PDF." }
        val doc = PdfDocument()
        try {
            val margin = 20f
            val availW = A4_WIDTH - margin * 2f
            val availH = A4_HEIGHT - margin * 2f

            val bgPaint = Paint().apply {
                color = Color.WHITE
                style = Paint.Style.FILL
            }

            bitmaps.forEachIndexed { idx, bmp ->
                val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, idx + 1).create()
                val page = doc.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawRect(0f, 0f, A4_WIDTH.toFloat(), A4_HEIGHT.toFloat(), bgPaint)

                val scale = min(availW / bmp.width.toFloat(), availH / bmp.height.toFloat())
                val drawW = bmp.width * scale
                val drawH = bmp.height * scale
                val left = (A4_WIDTH - drawW) / 2f
                val top = (A4_HEIGHT - drawH) / 2f

                canvas.drawBitmap(bmp, null, RectF(left, top, left + drawW, top + drawH), Paint(Paint.FILTER_BITMAP_FLAG))
                doc.finishPage(page)
            }

            val buffer = ByteArrayOutputStream()
            doc.writeTo(buffer)
            val bytes = buffer.toByteArray()
            require(bytes.size > 100) { "Le PDF image généré est vide (${bytes.size} octets)." }
            output.write(bytes)
            output.flush()
            return bytes.size.toLong()
        } finally {
            doc.close()
        }
    }

    /**
     * Enregistre une image en JPEG haute qualité (sans fermer le flux de l'appelant).
     */
    fun writeBitmapJpeg(output: OutputStream, bitmap: Bitmap, quality: Int = 92): Long {
        val buffer = ByteArrayOutputStream()
        val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, quality, buffer)
        check(ok) { "Impossible de compresser l'image en JPEG." }
        val bytes = buffer.toByteArray()
        require(bytes.size > 100) { "L'image JPEG générée est vide." }
        output.write(bytes)
        output.flush()
        return bytes.size.toLong()
    }

    fun writeBitmapPng(output: OutputStream, bitmap: Bitmap) {
        val buffer = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, buffer)
        val bytes = buffer.toByteArray()
        require(bytes.size > 100) { "L'image PNG générée est vide." }
        output.write(bytes)
        output.flush()
    }

    private fun buildTextPdfBytes(
        title: String,
        body: String,
        qrBitmap: Bitmap?
    ): ByteArray {
        val normalizedBody = body
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .trim()
            .ifBlank { "(Document vide)" }

        val doc = PdfDocument()
        try {
            val margin = 40f
            val lineHeight = 16.5f
            val maxTextWidth = A4_WIDTH - margin * 2f
            val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE).format(Date())

            val headerPaint = Paint().apply {
                color = Color.parseColor("#0B1D45")
                style = Paint.Style.FILL
            }
            val accentPaint = Paint().apply {
                color = Color.parseColor("#F59E0B")
                style = Paint.Style.FILL
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 15.5f
                isFakeBoldText = true
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#E0F2FE")
                textSize = 9.5f
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#0F172A")
                textSize = 11f
            }
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#64748B")
                textSize = 9f
            }

            val lines = wrapLines(normalizedBody, bodyPaint, maxTextWidth)
            val totalPages = computeTotalPages(lines.size, lineHeight, qrBitmap != null)

            var pageNum = 1
            var lineIdx = 0

            while (lineIdx < lines.size || pageNum == 1) {
                val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH, A4_HEIGHT, pageNum).create()
                val page = doc.startPage(pageInfo)
                val c = page.canvas

                // En-tête propre
                c.drawRect(0f, 0f, A4_WIDTH.toFloat(), 72f, headerPaint)
                c.drawRect(0f, 72f, A4_WIDTH.toFloat(), 75f, accentPaint)
                c.drawText(title.take(54), margin, 32f, titlePaint)
                c.drawText("TL Incoterms Pro v19.1 · CFPC Maurice Delafosse · $dateStr", margin, 54f, subPaint)

                var y = 104f
                if (pageNum == 1 && qrBitmap != null) {
                    val qrSize = 170
                    val left = (A4_WIDTH - qrSize) / 2
                    c.drawBitmap(qrBitmap, null, Rect(left, y.toInt(), left + qrSize, y.toInt() + qrSize), null)
                    y += qrSize + 24f
                }

                val bottomLimit = A4_HEIGHT - 54f
                while (lineIdx < lines.size && y <= bottomLimit) {
                    c.drawText(lines[lineIdx], margin, y, bodyPaint)
                    y += lineHeight
                    lineIdx++
                }

                // Pied de page
                c.drawText(
                    "Page $pageNum / $totalPages",
                    A4_WIDTH - margin - footerPaint.measureText("Page $pageNum / $totalPages"),
                    A4_HEIGHT - 26f,
                    footerPaint
                )

                doc.finishPage(page)
                if (lineIdx >= lines.size) break
                pageNum++
            }

            val buffer = ByteArrayOutputStream()
            doc.writeTo(buffer)
            return buffer.toByteArray()
        } finally {
            doc.close()
        }
    }

    private fun computeTotalPages(lineCount: Int, lineHeight: Float, hasQr: Boolean): Int {
        val bottomLimit = A4_HEIGHT - 54f
        val firstStart = if (hasQr) 104f + 170f + 24f else 104f
        val firstCap = ((bottomLimit - firstStart) / lineHeight).toInt().coerceAtLeast(1) + 1
        if (lineCount <= firstCap) return 1
        val nextCap = ((bottomLimit - 104f) / lineHeight).toInt().coerceAtLeast(1) + 1
        val remaining = lineCount - firstCap
        return 1 + ((remaining + nextCap - 1) / nextCap)
    }

    private fun wrapLines(text: String, paint: Paint, maxWidth: Float): List<String> {
        val result = mutableListOf<String>()
        text.split('\n').forEach { rawLine ->
            if (rawLine.isBlank()) {
                result.add("")
                return@forEach
            }
            val words = rawLine.split(Regex("\\s+")).filter { it.isNotEmpty() }
            var current = StringBuilder()
            for (word in words) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    current = StringBuilder(candidate)
                } else {
                    if (current.isNotEmpty()) {
                        result.add(current.toString())
                        current = StringBuilder()
                    }
                    // Découpe propre si un mot seul dépasse la largeur de la page
                    if (paint.measureText(word) <= maxWidth) {
                        current.append(word)
                    } else {
                        var chunk = StringBuilder()
                        for (ch in word) {
                            val test = "$chunk$ch"
                            if (paint.measureText(test) <= maxWidth || chunk.isEmpty()) {
                                chunk.append(ch)
                            } else {
                                result.add(chunk.toString())
                                chunk = StringBuilder().append(ch)
                            }
                        }
                        current = chunk
                    }
                }
            }
            if (current.isNotEmpty()) result.add(current.toString())
        }
        return if (result.isEmpty()) listOf("(Document vide)") else result
    }
}
