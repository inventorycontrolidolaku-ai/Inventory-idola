package com.example.modules.pi.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.R
import com.example.modules.pi.data.model.ChecklistItem
import com.example.util.LogoHelper
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfReportData(
    val idPi: String,
    val namaToko: String,
    val tglPiDisplay: String,
    val periodeDisplay: String,
    val groupPi: String,
    val sistem: String,
    val fisik: String,
    val omset: String,
    val btk: String,
    val selisih: String,
    val totalPbhReward: String,
    val pctSebelum: String,
    val pctSaat: String,
    val checklistSebelum: List<ChecklistItem>,
    val checklistSaat: List<ChecklistItem>,
    val catatan: String,
    val kotaTanggal: String
)

object PdfGenerator {

    private fun drawCell(
        canvas: Canvas,
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        text: String,
        paint: Paint,
        borderPaint: Paint,
        fillPaint: Paint? = null,
        alignRight: Boolean = false,
        alignCenter: Boolean = false,
        paddingLeft: Float = 5f
    ) {
        if (fillPaint != null) {
            canvas.drawRect(x, y, x + width, y + height, fillPaint)
        }
        canvas.drawRect(x, y, x + width, y + height, borderPaint)

        if (text.isNotBlank()) {
            val textY = y + (height / 2f) + (paint.textSize / 2.7f)
            when {
                alignCenter -> {
                    val textWidth = paint.measureText(text)
                    canvas.drawText(text, x + (width - textWidth) / 2f, textY, paint)
                }
                alignRight -> {
                    val textWidth = paint.measureText(text)
                    canvas.drawText(text, x + width - textWidth - 6f, textY, paint)
                }
                else -> {
                    canvas.drawText(text, x + paddingLeft, textY, paint)
                }
            }
        }
    }

    fun generatePdf(context: Context, data: PdfReportData): File {
        val document = PdfDocument()
        val pageWidth = 595 // Standard A4 portrait width in points
        val pageHeight = 842 // Standard A4 portrait height in points
        val margin = 24f
        val contentWidth = pageWidth - (margin * 2) // 547f

        val baseTextPaint = Paint().apply {
            isAntiAlias = true
            isSubpixelText = true
            isLinearText = true
            color = Color.BLACK
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            letterSpacing = 0.015f
        }

        val borderPaint = Paint().apply {
            color = Color.rgb(35, 35, 35)
            style = Paint.Style.STROKE
            strokeWidth = 0.75f
            isAntiAlias = true
        }

        val headerBluePaint = Paint().apply {
            color = Color.rgb(217, 225, 242) // #D9E1F2
            style = Paint.Style.FILL
        }

        val yellowPctPaint = Paint().apply {
            color = Color.rgb(255, 241, 118) // #FFF176 bright yellow
            style = Paint.Style.FILL
        }

        val pinkSelisihPaint = Paint().apply {
            color = Color.rgb(255, 205, 210) // #FFCDD2 pink selisih
            style = Paint.Style.FILL
        }

        // EXACT 1 PAGE A4
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        var y = margin + 14f

        // 1. HEADER & LOGO TEMPLATE
        val titlePaint = Paint(baseTextPaint).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 12.5f
            letterSpacing = 0.02f
        }
        canvas.drawText("BERITA ACARA SEBELUM PELAKSANAAN PI", margin, y, titlePaint)
        y += 14f

        val infoLabelWidth = 75f
        val infoColonX = margin + infoLabelWidth
        val infoValX = infoColonX + 8f

        fun drawHeaderInfoLine(label: String, value: String) {
            val labelPaint = Paint(baseTextPaint).apply {
                textSize = 8f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val valPaint = Paint(baseTextPaint).apply {
                textSize = 8f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            canvas.drawText(label, margin, y, labelPaint)
            canvas.drawText(":", infoColonX, y, labelPaint)
            canvas.drawText(value, infoValX, y, valPaint)
            y += 11f
        }

        val infoStartY = y
        drawHeaderInfoLine("NAMA TOKO", data.namaToko)
        drawHeaderInfoLine("TANGGAL PI", data.tglPiDisplay)
        drawHeaderInfoLine("PERIODE", data.periodeDisplay)
        drawHeaderInfoLine("GROUP PI", data.groupPi)

        // Draw Logo Template on Top Right Header
        try {
            val templateBitmap = LogoHelper.getBrandLogoBitmap(context, R.drawable.logo_template_baru, 240, 80)
            val maxLogoWidth = 140f
            val scale = maxLogoWidth / templateBitmap.width.toFloat()
            val logoHeight = templateBitmap.height * scale
            val logoX = margin + contentWidth - maxLogoWidth
            val logoY = margin + 2f
            val destRect = RectF(logoX, logoY, logoX + maxLogoWidth, logoY + logoHeight)
            canvas.drawBitmap(templateBitmap, null, destRect, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        y = infoStartY + (11f * 4) + 6f

        // 2. SECTION I: HASIL PI GLOBAL
        val col1No = 28f
        val col1Val = 140f
        val col1Desc = contentWidth - col1No - col1Val
        val rowH1 = 13.5f

        val thPaint = Paint(baseTextPaint).apply {
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 8f
        }

        drawCell(canvas, margin, y, col1No, rowH1, "NO", thPaint, borderPaint, headerBluePaint, alignCenter = true)
        drawCell(canvas, margin + col1No, y, col1Desc, rowH1, "URAIAN", thPaint, borderPaint, headerBluePaint, alignCenter = true)
        drawCell(canvas, margin + col1No + col1Desc, y, col1Val, rowH1, "TOTAL (Rp)", thPaint, borderPaint, headerBluePaint, alignCenter = true)
        y += rowH1

        val globalRows = listOf(
            Triple("1", "Realisasi Stok System toko", if (data.sistem.isBlank()) "0" else CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(data.sistem))),
            Triple("2", "Realisasi Stok Fisik ( Hasil PI)", if (data.fisik.isBlank()) "0" else CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(data.fisik))),
            Triple("3", "Selisih stok sistem vs hasil PI (+/-)", data.selisih)
        )

        val rowNormalPaint = Paint(baseTextPaint).apply {
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val rowBoldPaint = Paint(baseTextPaint).apply {
            textSize = 8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        globalRows.forEach { (no, uraian, total) ->
            val isSelisih = no == "3"
            val fill = if (isSelisih) pinkSelisihPaint else null
            val paintToUse = if (isSelisih) rowBoldPaint else rowNormalPaint
            drawCell(canvas, margin, y, col1No, rowH1, no, paintToUse, borderPaint, fill, alignCenter = true)
            drawCell(canvas, margin + col1No, y, col1Desc, rowH1, uraian, paintToUse, borderPaint, fill, paddingLeft = 6f)
            drawCell(canvas, margin + col1No + col1Desc, y, col1Val, rowH1, total, paintToUse, borderPaint, fill, alignRight = true)
            y += rowH1
        }

        y += 9f

        // Table Column Specifications for Checklists II & III
        val cNo = 26f
        val cDesc = 240f
        val cDate = 80f
        val cTarget = 86f
        val cReal = 45f
        val cKet = contentWidth - cNo - cDesc - cDate - cTarget - cReal
        val chkHeaderH = 12f
        val chkRowH = 12.5f

        fun drawChecklistTable(
            sectionTitle: String,
            percentage: String,
            items: List<ChecklistItem>
        ) {
            val secTitlePaint = Paint(baseTextPaint).apply {
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 8.5f
            }
            canvas.drawText(sectionTitle, margin, y + 9f, secTitlePaint)

            val yellowBoxWidth = cTarget + cReal + cKet
            val yellowBoxX = margin + cNo + cDesc + cDate
            val pctPaint = Paint(baseTextPaint).apply {
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                textSize = 9.5f
            }
            drawCell(
                canvas = canvas,
                x = yellowBoxX,
                y = y - 3f,
                width = yellowBoxWidth,
                height = 15f,
                text = percentage,
                paint = pctPaint,
                borderPaint = borderPaint,
                fillPaint = yellowPctPaint,
                alignCenter = true
            )
            y += 15f

            val headerTextPaint = Paint(baseTextPaint).apply {
                textSize = 7.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            drawCell(canvas, margin, y, cNo, chkHeaderH * 2, "NO", headerTextPaint, borderPaint, headerBluePaint, alignCenter = true)
            drawCell(canvas, margin + cNo, y, cDesc, chkHeaderH * 2, "URAIAN PEKERJAAN", headerTextPaint, borderPaint, headerBluePaint, alignCenter = true)
            drawCell(canvas, margin + cNo + cDesc, y, cDate, chkHeaderH * 2, "DUE DATE", headerTextPaint, borderPaint, headerBluePaint, alignCenter = true)
            drawCell(canvas, yellowBoxX, y, yellowBoxWidth, chkHeaderH, "MONITORING", headerTextPaint, borderPaint, headerBluePaint, alignCenter = true)
            y += chkHeaderH

            drawCell(canvas, yellowBoxX, y, cTarget, chkHeaderH, "TARGET", headerTextPaint, borderPaint, headerBluePaint, alignCenter = true)
            drawCell(canvas, yellowBoxX + cTarget, y, cReal, chkHeaderH, "REALISASI", headerTextPaint, borderPaint, headerBluePaint, alignCenter = true)
            drawCell(canvas, yellowBoxX + cTarget + cReal, y, cKet, chkHeaderH, "KETERANGAN", headerTextPaint, borderPaint, headerBluePaint, alignCenter = true)
            y += chkHeaderH

            val itemNormalPaint = Paint(baseTextPaint).apply {
                textSize = 7.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val itemBoldPaint = Paint(baseTextPaint).apply {
                textSize = 7.2f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

            items.forEach { item ->
                if (item.kind == "section") {
                    drawCell(canvas, margin, y, contentWidth, chkRowH, item.uraian, itemBoldPaint, borderPaint, headerBluePaint, paddingLeft = 5f)
                } else {
                    val cleanDesc = if (item.uraian.length > 56) item.uraian.take(54) + ".." else item.uraian
                    val cleanTgt = if (item.target.length > 22) item.target.take(20) + ".." else item.target
                    val cleanKet = if (item.keterangan.length > 17) item.keterangan.take(15) + ".." else item.keterangan
                    drawCell(canvas, margin, y, cNo, chkRowH, item.no, itemNormalPaint, borderPaint, null, alignCenter = true)
                    drawCell(canvas, margin + cNo, y, cDesc, chkRowH, cleanDesc, itemNormalPaint, borderPaint, null, paddingLeft = 5f)
                    drawCell(canvas, margin + cNo + cDesc, y, cDate, chkRowH, item.dueDate, itemNormalPaint, borderPaint, null, alignCenter = true)
                    drawCell(canvas, yellowBoxX, y, cTarget, chkRowH, cleanTgt, itemNormalPaint, borderPaint, null, alignCenter = true)
                    drawCell(canvas, yellowBoxX + cTarget, y, cReal, chkRowH, item.realisasi, itemNormalPaint, borderPaint, null, alignCenter = true)
                    drawCell(canvas, yellowBoxX + cTarget + cReal, y, cKet, chkRowH, cleanKet, itemNormalPaint, borderPaint, null, alignCenter = true)
                }
                y += chkRowH
            }
        }

        // 3. SECTION II: CEKLIST SEBELUM PI
        drawChecklistTable(
            sectionTitle = "II. CEKLIST KEGIATAN SEBELUM PI DILAKSANAKAN",
            percentage = data.pctSebelum,
            items = data.checklistSebelum
        )
        y += 8f

        // 4. SECTION III: CEKLIST SAAT PI
        drawChecklistTable(
            sectionTitle = "III. CEKLIST KEGIATAN PADA SAAT PI BERLANGSUNG",
            percentage = data.pctSaat,
            items = data.checklistSaat
        )
        y += 8f

        // 5. CATATAN BOX
        val catatanBoxHeight = 44f
        canvas.drawRect(margin, y, margin + contentWidth, y + catatanBoxHeight, borderPaint)
        val notePaint = Paint(baseTextPaint).apply {
            textSize = 7f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val fullCatatan = "Catatan : " + data.catatan
        val maxChars = 130
        val noteLines = fullCatatan.chunked(maxChars)
        var noteY = y + 10f
        noteLines.take(3).forEach { line ->
            canvas.drawText(line, margin + 6f, noteY, notePaint)
            noteY += 10f
        }
        y += catatanBoxHeight + 12f

        // 6. TANDA TANGAN SECTION
        val sigBoldPaint = Paint(baseTextPaint).apply {
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val dateWidth = sigBoldPaint.measureText(data.kotaTanggal)
        canvas.drawText(data.kotaTanggal, margin + contentWidth - dateWidth - 10f, y, sigBoldPaint)
        y += 12f

        val colSignWidth = contentWidth / 3f
        canvas.drawText("Mengetahui,", margin + 40f, y, sigBoldPaint)
        canvas.drawText("Dibuat :", margin + (colSignWidth * 2) - 25f, y, sigBoldPaint)
        y += 44f
        canvas.drawText("SPV Area", margin + 45f, y, sigBoldPaint)
        canvas.drawText("Kepala toko", margin + colSignWidth + 30f, y, sigBoldPaint)
        canvas.drawText("Leader PI", margin + (colSignWidth * 2) + 20f, y, sigBoldPaint)

        // 7. FOOTER TIMESTAMP
        val timeFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        val footerDate = timeFormat.format(Date())
        val footerPaint = Paint(baseTextPaint).apply {
            textSize = 7f
            color = Color.DKGRAY
        }
        canvas.drawText(footerDate, margin, pageHeight - 12f, footerPaint)

        document.finishPage(page)

        val file = File(context.cacheDir, "Berita_Acara_PI_${data.idPi}.pdf")
        val outputStream = FileOutputStream(file)
        document.writeTo(outputStream)
        outputStream.close()
        document.close()
        return file
    }

    fun renderPdfPreview(pdfFile: File): Bitmap? {
        return try {
            val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            val page = renderer.openPage(0)
            val width = page.width * 2
            val height = page.height * 2
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            canvas.drawColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            renderer.close()
            pfd.close()
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun printPdfWithPrintManager(context: Context, pdfFile: File) {
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                sharePdf(context, pdfFile)
                return
            }

            val printAdapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder(pdfFile.name)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback?.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    try {
                        FileInputStream(pdfFile).use { input ->
                            FileOutputStream(destination?.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.message)
                    }
                }
            }

            val printAttributes = PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                .build()

            printManager.print(pdfFile.nameWithoutExtension, printAdapter, printAttributes)
        } catch (e: Exception) {
            e.printStackTrace()
            sharePdf(context, pdfFile)
        }
    }

    fun sharePdf(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Bagikan Berita Acara PI (PDF)")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun openPdf(context: Context, pdfFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Buka Berita Acara PI"))
        } catch (e: Exception) {
            sharePdf(context, pdfFile)
        }
    }
}
