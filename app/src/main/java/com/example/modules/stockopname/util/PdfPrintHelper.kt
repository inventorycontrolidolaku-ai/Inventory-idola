package com.example.modules.stockopname.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.modules.stockopname.data.model.StockOpname
import com.example.modules.stockopname.data.model.StockOpnameConstants
import com.example.util.LogoHelper
import java.io.File
import java.io.FileOutputStream

object PdfPrintHelper {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_LEFT = 45f
    private const val MARGIN_RIGHT = 550f

    fun printDocument(context: Context, item: StockOpname) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            Toast.makeText(context, "Layanan cetak tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        val printAdapter = object : PrintDocumentAdapter() {
            private var pdfDocument: PdfDocument? = null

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

                pdfDocument = createPdfDocument(context, item)
                val safeToko = item.toko.ifBlank { "Toko" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                val info = PrintDocumentInfo.Builder("BA_${safeToko}_${item.id}.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(pdfDocument?.pages?.size ?: 1)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onWriteCancelled()
                    return
                }

                try {
                    FileOutputStream(destination?.fileDescriptor).use { output ->
                        pdfDocument?.writeTo(output)
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                } finally {
                    pdfDocument?.close()
                    pdfDocument = null
                }
            }
        }

        val jobName = "BA_Stock_Opname_${item.toko}_${item.id}"
        printManager.print(
            jobName,
            printAdapter,
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                .build()
        )
    }

    fun sharePdf(context: Context, item: StockOpname) {
        try {
            val pdfDoc = createPdfDocument(context, item)
            val cacheDir = File(context.cacheDir, "pdf_cache")
            if (!cacheDir.exists()) cacheDir.mkdirs()

            val safeToko = item.toko.ifBlank { "Toko" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val fileName = "BA_Stock_Opname_${safeToko}_${item.id}.pdf"
            val file = File(cacheDir, fileName)

            FileOutputStream(file).use { out ->
                pdfDoc.writeTo(out)
            }
            pdfDoc.close()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Berita Acara Hasil Stock Opname - ${item.toko}")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Berikut terlampir dokumen Berita Acara Hasil Stock Opname Toko ${item.toko} tanggal ${formatDateDisplay(item.tanggal)}."
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Berita Acara PDF"))
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Gagal membuat PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun createPdfDocument(context: Context, item: StockOpname): PdfDocument {
        val document = PdfDocument()
        val pageInfo1 = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page1 = document.startPage(pageInfo1)

        drawDocumentPage(context, document, page1, item)

        return document
    }

    private fun formatDateDisplay(dateStr: String): String {
        val parts = dateStr.split("-")
        return if (parts.size == 3) {
            "${parts[2]}/${parts[1]}/${parts[0]}"
        } else {
            dateStr
        }
    }

    private fun drawDocumentPage(
        context: Context,
        document: PdfDocument,
        initialPage: PdfDocument.Page,
        item: StockOpname
    ) {
        var currentPage = initialPage
        var canvas: Canvas = currentPage.canvas
        val paintRegular = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val paintBold = Paint().apply {
            color = Color.BLACK
            isAntiAlias = true
            textSize = 9.2f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val paintHeaderLine = Paint().apply {
            color = Color.BLACK
            strokeWidth = 2f
            isAntiAlias = true
        }

        var y = 38f

        // 1. HEADER DOKUMEN: LOGO IDOL (KIRI) & INFORMASI PERUSAHAAN (KANAN)
        val logoBitmap = LogoHelper.getBrandLogoBitmap(context, R.drawable.logo_idola_baru, 220, 120)
        val logoWidth = 110f
        val logoHeight = 60f
        val destRect = Rect(
            MARGIN_LEFT.toInt(),
            y.toInt(),
            (MARGIN_LEFT + logoWidth).toInt(),
            (y + logoHeight).toInt()
        )
        canvas.drawBitmap(logoBitmap, null, destRect, Paint(Paint.FILTER_BITMAP_FLAG))

        val headerTextX = MARGIN_LEFT + logoWidth + 22f
        paintBold.textSize = 13.5f
        canvas.drawText("PT. IDOLA CAHAYA SEMESTA", headerTextX, y + 14f, paintBold)

        paintRegular.textSize = 8.5f
        paintBold.textSize = 8.5f
        val lineH = 11.5f

        canvas.drawText("Office :", headerTextX, y + 14f + lineH, paintBold)
        val officeLabelW = paintBold.measureText("Office : ")
        canvas.drawText("Jl. Raya Jati Bening No.60A (depan Perumahan Jati Bening Permai)", headerTextX + officeLabelW, y + 14f + lineH, paintRegular)

        canvas.drawText("Jati Bening, Pondok Gede, Bekasi 17412", headerTextX, y + 14f + (lineH * 2), paintRegular)

        canvas.drawText("Tlp :", headerTextX, y + 14f + (lineH * 3), paintBold)
        val tlpLabelW = paintBold.measureText("Tlp : ")
        val tlpVal = "(021) 296 808 38 / 296 808 39 / 296 808 40, "
        canvas.drawText(tlpVal, headerTextX + tlpLabelW, y + 14f + (lineH * 3), paintRegular)
        val tlpValW = paintRegular.measureText(tlpVal)
        canvas.drawText("Fax :", headerTextX + tlpLabelW + tlpValW, y + 14f + (lineH * 3), paintBold)
        val faxLabelW = paintBold.measureText("Fax : ")
        canvas.drawText("021 - 84 900 387", headerTextX + tlpLabelW + tlpValW + faxLabelW, y + 14f + (lineH * 3), paintRegular)

        y += 60f
        canvas.drawLine(MARGIN_LEFT, y, MARGIN_RIGHT, y, paintHeaderLine)
        y += 24f

        // 2. JUDUL DOKUMEN
        paintBold.textSize = 12f
        val docTitle = "BERITA ACARA HASIL STOCK OPNAME"
        val titleWidth = paintBold.measureText(docTitle)
        val titleX = (PAGE_WIDTH - titleWidth) / 2f
        canvas.drawText(docTitle, titleX, y, paintBold)
        canvas.drawLine(titleX, y + 2f, titleX + titleWidth, y + 2f, Paint().apply {
            color = Color.BLACK
            strokeWidth = 1.2f
        })
        y += 26f

        // 3. META SECTION
        paintRegular.textSize = 9.5f
        paintBold.textSize = 9.5f
        val colLabel = MARGIN_LEFT
        val colColon = MARGIN_LEFT + 120f
        val colVal = MARGIN_LEFT + 130f
        val metaLineHeight = 15.5f

        canvas.drawText("Tanggal", colLabel, y, paintRegular)
        canvas.drawText(":", colColon, y, paintRegular)
        canvas.drawText(formatDateDisplay(item.tanggal), colVal, y, paintRegular)
        y += metaLineHeight

        canvas.drawText("BOS-TOKO", colLabel, y, paintRegular)
        canvas.drawText(":", colColon, y, paintRegular)
        canvas.drawText(item.toko, colVal, y, paintRegular)
        y += metaLineHeight

        canvas.drawText("Jumlah Tim Toko", colLabel, y, paintRegular)
        canvas.drawText(":", colColon, y, paintRegular)
        canvas.drawText(item.timToko, colVal, y, paintRegular)
        if (item.timToko.isNotBlank()) {
            canvas.drawText("orang", colVal + 45f, y, paintRegular)
        }
        y += metaLineHeight

        canvas.drawText("Jumlah Tim IC", colLabel, y, paintRegular)
        canvas.drawText(":", colColon, y, paintRegular)
        canvas.drawText(item.timIC, colVal, y, paintRegular)
        if (item.timIC.isNotBlank()) {
            canvas.drawText("orang", colVal + 45f, y, paintRegular)
        }
        y += metaLineHeight

        canvas.drawText("Kehadiran SPV Area", colLabel, y, paintRegular)
        canvas.drawText(":", colColon, y, paintRegular)
        val isHadir = item.spvArea.equals("Hadir", ignoreCase = true)
        val boxSize = 8.5f
        val boxY = y - 8.5f
        val paintBox = Paint().apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
        }
        canvas.drawRect(colVal, boxY, colVal + boxSize, boxY + boxSize, paintBox)
        if (isHadir) {
            val checkPaint = Paint().apply {
                color = Color.BLACK
                strokeWidth = 1.5f
                isAntiAlias = true
            }
            canvas.drawLine(colVal + 1.5f, boxY + 4.5f, colVal + 3.5f, boxY + 7.5f, checkPaint)
            canvas.drawLine(colVal + 3.5f, boxY + 7.5f, colVal + 8f, boxY + 1.5f, checkPaint)
            canvas.drawText("Hadir", colVal + boxSize + 6f, y, paintRegular)
        } else {
            canvas.drawText("Tidak Hadir", colVal + boxSize + 6f, y, paintRegular)
        }
        y += 24f

        // 4. SECTION 1: Report Hasil Physical Inventory
        paintBold.textSize = 10f
        canvas.drawText("1. Report Hasil Physical Inventory", MARGIN_LEFT, y, paintBold)
        y += 15f

        val indentX = MARGIN_LEFT + 12f
        paintRegular.textSize = 9.5f
        canvas.drawText("Hasil Physical Inventory Pada Hari ini telah kami catat bahwa hasil Physical Inventori sebagai berikut", indentX, y, paintRegular)
        y += 18f

        val stokSistemFormatted = FormatUtils.formatRibuan(item.stokSistem)
        canvas.drawText("Stok sistem Toko Rp $stokSistemFormatted", indentX, y, paintRegular)
        y += 16f

        val stokHitungFormatted = FormatUtils.formatRibuan(item.stokHitung)
        canvas.drawText("dan stok hasil perhitungan PI Rp $stokHitungFormatted", indentX, y, paintRegular)
        y += 16f

        val selisihPrefix = if (item.selisih < 0) "-" else ""
        val selisihFormatted = selisihPrefix + FormatUtils.formatRibuan(Math.abs(item.selisih))
        val selisihLabel = "Selisih hasil Physical Inventory Rp "
        canvas.drawText(selisihLabel, indentX, y, paintRegular)
        val selisihLabelWidth = paintRegular.measureText(selisihLabel)
        canvas.drawText(selisihFormatted, indentX + selisihLabelWidth, y, paintBold)
        y += 25f

        // 5. SECTION 2: Identifikasi Terjadinya selisih
        paintBold.textSize = 10f
        canvas.drawText("2. Identifikasi Terjadinya selisih", MARGIN_LEFT, y, paintBold)
        y += 15f
        paintRegular.textSize = 9.5f
        canvas.drawText("Ceklist apabila ditemukan hal-hal sebagai berikut:", indentX, y, paintRegular)
        y += 16f

        val checkedItems = mutableListOf<String>()
        StockOpnameConstants.CHECKLIST_ITEMS.forEachIndexed { index, desc ->
            if (item.checklist.getOrNull(index) == "Ya") {
                checkedItems.add(desc)
            }
        }
        item.lainnya.filter { it.isNotBlank() }.forEach {
            checkedItems.add(it.trim())
        }

        val textPaint = TextPaint().apply {
            color = Color.BLACK
            textSize = 9f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val numPaint = Paint().apply {
            color = Color.BLACK
            textSize = 9f
            isAntiAlias = true
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        if (checkedItems.isEmpty()) {
            paintRegular.color = Color.DKGRAY
            canvas.drawText("-", indentX, y, paintRegular)
            paintRegular.color = Color.BLACK
            y += 15f
        } else {
            checkedItems.forEachIndexed { idx, desc ->
                val numStr = "${idx + 1}."
                canvas.drawText(numStr, indentX, y, numPaint)
                val itemTextX = indentX + 14f
                val maxWidth = (MARGIN_RIGHT - itemTextX).toInt()
                val staticLayout = StaticLayout.Builder.obtain(desc, 0, desc.length, textPaint, maxWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(0f, 1.15f)
                    .setIncludePad(false)
                    .build()

                canvas.save()
                canvas.translate(itemTextX, y - 9f)
                staticLayout.draw(canvas)
                canvas.restore()

                y += staticLayout.height + 4f
            }
        }
        y += 10f

        // 6. SECTION 3: Usulan perbaikan
        paintBold.textSize = 10f
        canvas.drawText("3. Usulan perbaikan", MARGIN_LEFT, y, paintBold)
        y += 15f

        val activeUsulan = item.usulan.filter { it.isNotBlank() }
        if (activeUsulan.isEmpty()) {
            paintRegular.color = Color.DKGRAY
            canvas.drawText("-", indentX, y, paintRegular)
            paintRegular.color = Color.BLACK
            y += 16f
        } else {
            activeUsulan.forEachIndexed { idx, desc ->
                val numStr = "${idx + 1}."
                canvas.drawText(numStr, indentX, y, numPaint)
                val itemTextX = indentX + 14f
                val maxWidth = (MARGIN_RIGHT - itemTextX).toInt()
                val staticLayout = StaticLayout.Builder.obtain(desc, 0, desc.length, textPaint, maxWidth)
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(0f, 1.15f)
                    .setIncludePad(false)
                    .build()

                canvas.save()
                canvas.translate(itemTextX, y - 9f)
                staticLayout.draw(canvas)
                canvas.restore()

                y += staticLayout.height + 4f
            }
        }

        // 7. FOOTER / TTD (langsung di bawah setelah Usulan perbaikan)
        var signatureY = y + 28f
        if (signatureY + 75f > PAGE_HEIGHT - 25f) {
            document.finishPage(currentPage)
            val pageInfo2 = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create()
            currentPage = document.startPage(pageInfo2)
            canvas = currentPage.canvas
            signatureY = 55f
        }
        paintRegular.textSize = 9.5f

        val leftCenterX = MARGIN_LEFT + 85f
        val disetujuiText = "Disetujui"
        val disetujuiW = paintRegular.measureText(disetujuiText)
        canvas.drawText(disetujuiText, leftCenterX - (disetujuiW / 2f), signatureY, paintRegular)

        val pejabatTokoText = "( Pejabat Toko )"
        val pejabatTokoW = paintRegular.measureText(pejabatTokoText)
        canvas.drawText(pejabatTokoText, leftCenterX - (pejabatTokoW / 2f), signatureY + 68f, paintRegular)

        val rightCenterX = MARGIN_RIGHT - 85f
        val dateDisplay = "Bekasi, " + FormatUtils.formatDateIndonesian(item.tanggal)
        val dateW = paintRegular.measureText(dateDisplay)
        canvas.drawText(dateDisplay, rightCenterX - (dateW / 2f), signatureY, paintRegular)

        val dibuatText = "Dibuat"
        val dibuatW = paintRegular.measureText(dibuatText)
        canvas.drawText(dibuatText, rightCenterX - (dibuatW / 2f), signatureY + 14f, paintRegular)

        val icText = "( Inventory Control )"
        val icW = paintRegular.measureText(icText)
        canvas.drawText(icText, rightCenterX - (icW / 2f), signatureY + 68f, paintRegular)

        document.finishPage(currentPage)
    }
}
