package com.example.data.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.StructuredAnswer
import java.io.File
import java.io.FileOutputStream

/**
 * Generates printable Handwritten-Style PDF answer booklets:
 * - Warm paper background (#FAF7F0)
 * - Horizontal ruled lines (#E3DEC9) & margin line
 * - Kalam handwritten font loaded from R.font.kalam
 * - Questions in deep black (#14181F) & answers in blue ink (#1B4F9C)
 */
object HandwrittenPdfExporter {

    private const val PAGE_WIDTH = 595 // A4 width @ 72dpi
    private const val PAGE_HEIGHT = 842 // A4 height @ 72dpi
    private const val MARGIN_LEFT = 54f
    private const val MARGIN_RIGHT = 36f
    private const val LINE_HEIGHT = 24f

    fun exportAndShare(
        context: Context,
        title: String,
        subtitle: String,
        items: List<StructuredAnswer>,
    ): Result<Uri> = runCatching {
        val kalamTypeface = ResourcesCompat.getFont(context, R.font.kalam) ?: Typeface.DEFAULT
        val uiTypeface = ResourcesCompat.getFont(context, R.font.noto_sans_devanagari) ?: Typeface.DEFAULT_BOLD

        val document = PdfDocument()
        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas

        val bgPaint = Paint().apply { color = Color.parseColor("#FAF7F0") }
        val rulePaint = Paint().apply {
            color = Color.parseColor("#E3DEC9")
            strokeWidth = 1f
        }
        val marginPaint = Paint().apply {
            color = Color.parseColor("#D89A8A")
            strokeWidth = 1.2f
        }
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#163A5F")
            textSize = 16f
            typeface = Typeface.create(uiTypeface, Typeface.BOLD)
        }
        val subHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C86428")
            textSize = 10.5f
            typeface = uiTypeface
        }
        val questionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#14181F")
            textSize = 12.5f
            typeface = Typeface.create(kalamTypeface, Typeface.BOLD)
        }
        val answerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1B4F9C")
            textSize = 12f
            typeface = kalamTypeface
        }
        val budhPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E7A56")
            textSize = 10.5f
            typeface = uiTypeface
        }

        fun drawRuledBackground(c: android.graphics.Canvas, pNum: Int) {
            c.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat(), bgPaint)
            var yLine = 84f
            while (yLine < PAGE_HEIGHT - 36f) {
                c.drawLine(0f, yLine, PAGE_WIDTH.toFloat(), yLine, rulePaint)
                yLine += LINE_HEIGHT
            }
            c.drawLine(MARGIN_LEFT - 10f, 0f, MARGIN_LEFT - 10f, PAGE_HEIGHT.toFloat(), marginPaint)
            c.drawText(title, MARGIN_LEFT, 36f, headerPaint)
            c.drawText("$subtitle  •  पृष्ठ $pNum", MARGIN_LEFT, 54f, subHeaderPaint)
        }

        drawRuledBackground(canvas, pageNumber)
        var cursorY = 88f
        val contentWidth = (PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT).toInt()

        fun drawWrapped(text: String, paint: TextPaint) {
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, contentWidth)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(2f, 1.0f)
                .build()
            if (cursorY + layout.height > PAGE_HEIGHT - 44f) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                drawRuledBackground(canvas, pageNumber)
                cursorY = 88f
            }
            canvas.save()
            canvas.translate(MARGIN_LEFT, cursorY)
            layout.draw(canvas)
            canvas.restore()
            cursorY += layout.height + 6f
        }

        items.forEachIndexed { idx, item ->
            drawWrapped("प्र ${idx + 1}. ${item.question}  [${item.marks} अंक]", questionPaint)
            drawWrapped("उत्तर: ${item.directAnswer}", answerPaint)
            item.bulletPoints.forEach { bullet ->
                drawWrapped("• $bullet", answerPaint)
            }
            if (item.formulaOrExample.isNotBlank()) {
                drawWrapped("सूत्र/उदाहरण: ${item.formulaOrExample}", budhPaint)
            }
            if (item.keywords.isNotEmpty()) {
                drawWrapped("मुख्य कीवर्ड्स: ${item.keywords.joinToString(", ")}", subHeaderPaint)
            }
            cursorY += 10f
        }

        document.finishPage(page)

        val pdfDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val safeName = title.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").take(36)
        val outFile = File(pdfDir, "${safeName}_handwritten_2027.pdf")
        FileOutputStream(outFile).use { document.writeTo(it) }
        document.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(viewIntent, "Handwritten PDF खोलें या साझा करें").apply {
            putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(shareIntent))
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        Toast.makeText(context, "Handwritten PDF तैयार है!", Toast.LENGTH_SHORT).show()
        uri
    }
}
