package com.example.modules.baretur.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.R
import com.example.modules.baretur.data.model.BaPayload
import com.example.modules.baretur.data.model.BarangReturItem
import com.example.util.LogoHelper
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExporter {
    // Standard ISO A4 Dimensions in PostScript points (72 points/inch)
    // 210 mm x 297 mm = 595 x 842 points
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_LEFT = 36f
    private const val MARGIN_RIGHT = 559f
    private const val CONTENT_WIDTH = MARGIN_RIGHT - MARGIN_LEFT // 523f

    fun generatePdf(
        context: Context,
        payload: BaPayload,
        signerIc: String = "",
        signerPic: String = "",
        signerSaksi: String = ""
    ): File {
        val pdfDocument = PdfDocument()

        val paintText = Paint().apply {
            color = Color.BLACK
            textSize = 7.5f
            typeface = Typeface.DEFAULT
            isAntiAlias = true
        }

        val paintBold = Paint().apply {
            color = Color.BLACK
            textSize = 7.5f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
        }

        val paintTitle = Paint().apply {
            color = Color.BLACK
            textSize = 11.5f
            typeface = Typeface.DEFAULT_BOLD
            isAntiAlias = true
            isUnderlineText = true
            textAlign = Paint.Align.CENTER
        }

        val paintLine = Paint().apply {
            color = Color.BLACK
            strokeWidth = 0.8f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }

        val paintDivider = Paint().apply {
            color = Color.BLACK
            strokeWidth = 1.8f
            isAntiAlias = true
        }

        val paintTableBg = Paint().apply {
            color = Color.rgb(245, 245, 245)
            style = Paint.Style.FILL
        }

        val nomorTampil = payload.nomor.ifBlank {
            val tokoPart = if (payload.kodeToko.isNotBlank()) payload.kodeToko else "TOKO"
            val tglPart = payload.tanggal.replace("-", "").ifBlank { "202610" }
            "BRT/$tokoPart/$tglPart/0001"
        }

        val validItems = payload.barang.filter { it.sku.isNotBlank() || it.nama.isNotBlank() }
        val totalQty = validItems.sumOf { it.qty }
        val totalNilai = validItems.sumOf { it.totalNilai }

        val nowHeader = SimpleDateFormat("MM/dd/yy, hh:mm a", Locale.US).format(Date())
        val rightHeaderTitle = "Berita Acara Temuan Barang Retur / Tidak Layak Jual"

        // Column widths for A4 table (Total = 523f)
        val wNo = 24f
        val wSku = 75f
        val wNama = 155f
        val wQty = 28f
        val wHarga = 70f
        val wTotal = 75f
        val wAlasan = CONTENT_WIDTH - (wNo + wSku + wNama + wQty + wHarga + wTotal) // 96f
        val rowHeight = 15f

        // Helper to draw text with word wrapping
        fun drawWrapped(canvas: android.graphics.Canvas, text: String, x: Float, startY: Float, maxWidth: Float, spacing: Float = 8.5f): Float {
            val words = text.split(" ")
            var line = ""
            var curY = startY
            for (word in words) {
                val testLine = if (line.isEmpty()) word else "$line $word"
                if (paintText.measureText(testLine) <= maxWidth) {
                    line = testLine
                } else {
                    canvas.drawText(line, x, curY, paintText)
                    curY += spacing
                    line = word
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line, x, curY, paintText)
                curY += spacing
            }
            return curY
        }

        // Draw Table Header Row
        fun drawTableHeader(canvas: android.graphics.Canvas, y: Float) {
            canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + rowHeight, paintTableBg)
            canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + rowHeight, paintLine)

            paintBold.textSize = 7f
            var cx = MARGIN_LEFT

            fun th(text: String, width: Float, alignCenter: Boolean = false) {
                val textX = if (alignCenter) cx + (width / 2f) - (paintBold.measureText(text) / 2f) else cx + 3f
                canvas.drawText(text, textX, y + 10.5f, paintBold)
                canvas.drawLine(cx + width, y, cx + width, y + rowHeight, paintLine)
                cx += width
            }

            th("No.", wNo, true)
            th("SKU", wSku, false)
            th("Nama Barang", wNama, false)
            th("Qty", wQty, true)
            th("Harga Satuan", wHarga, false)
            th("Total (Rp)", wTotal, false)
            th("Alasan Retur", wAlasan, false)
        }

        // Draw Single Table Data Row
        fun drawTableRow(canvas: android.graphics.Canvas, y: Float, index: Int, item: BarangReturItem) {
            canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + rowHeight, paintLine)
            paintText.textSize = 6.8f
            var cx = MARGIN_LEFT

            fun td(text: String, width: Float, alignCenter: Boolean = false, alignRight: Boolean = false) {
                val measuredW = paintText.measureText(text)
                val textX = when {
                    alignCenter -> cx + (width / 2f) - (measuredW / 2f)
                    alignRight -> cx + width - measuredW - 3f
                    else -> cx + 3f
                }
                canvas.drawText(text, textX, y + 10.5f, paintText)
                canvas.drawLine(cx + width, y, cx + width, y + rowHeight, paintLine)
                cx += width
            }

            td("${index + 1}", wNo, alignCenter = true)
            td(item.sku, wSku)
            val namaTrunc = if (item.nama.length > 30) item.nama.take(28) + ".." else item.nama
            td(namaTrunc, wNama)
            td("${item.qty}", wQty, alignCenter = true)
            td(FormatUtil.formatNumber(item.harga), wHarga, alignRight = true)
            td(FormatUtil.formatNumber(item.totalNilai), wTotal, alignRight = true)
            val alasanTrunc = if (item.alasan.length > 20) item.alasan.take(18) + ".." else item.alasan
            td(alasanTrunc, wAlasan)
        }

        // Draw Total Row
        fun drawTableTotal(canvas: android.graphics.Canvas, y: Float) {
            canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + rowHeight, paintTableBg)
            canvas.drawRect(MARGIN_LEFT, y, MARGIN_RIGHT, y + rowHeight, paintLine)

            paintBold.textSize = 7f
            val totalLabel = "TOTAL TEMUAN"
            val colNamaX = MARGIN_LEFT + wNo + wSku
            canvas.drawText(totalLabel, colNamaX + wNama - paintBold.measureText(totalLabel) - 6f, y + 10.5f, paintBold)

            val qtyStartX = colNamaX + wNama
            canvas.drawLine(qtyStartX, y, qtyStartX, y + rowHeight, paintLine)

            val qtyStr = "$totalQty"
            canvas.drawText(qtyStr, qtyStartX + (wQty / 2f) - (paintBold.measureText(qtyStr) / 2f), y + 10.5f, paintBold)

            val hargaStartX = qtyStartX + wQty
            canvas.drawLine(hargaStartX, y, hargaStartX, y + rowHeight, paintLine)

            val totalStartX = hargaStartX + wHarga
            canvas.drawLine(totalStartX, y, totalStartX, y + rowHeight, paintLine)

            val rpStr = "Rp ${FormatUtil.formatNumber(totalNilai)}"
            canvas.drawText(rpStr, totalStartX + wTotal - paintBold.measureText(rpStr) - 3f, y + 10.5f, paintBold)

            canvas.drawLine(totalStartX + wTotal, y, totalStartX + wTotal, y + rowHeight, paintLine)
        }

        // Draw Legal Clauses (B, C, D, E) & Signatures
        fun drawClausesAndSignatures(canvas: android.graphics.Canvas, startY: Float): Float {
            var y = startY

            // Section B: HASIL PEMERIKSAAN
            paintBold.textSize = 7.5f
            canvas.drawText("B. HASIL PEMERIKSAAN", MARGIN_LEFT, y, paintBold)
            y += 9f
            paintText.textSize = 6.8f
            val textB = "Berdasarkan hasil pemeriksaan di area toko, barang pada tabel di atas teridentifikasi sebagai barang retur / tidak layak jual yang wajib diproses untuk dilakukan retur ke DC sesuai prosedur. Barang tersebut tidak diperkenankan dipajang, dijual, atau dicampurkan kembali dengan barang layak jual."
            y = drawWrapped(canvas, textB, MARGIN_LEFT, y, CONTENT_WIDTH, 8f)
            y += 2f

            // Section C: TINDAK LANJUT DAN TANGGUNG JAWAB TOKO
            paintBold.textSize = 7.5f
            canvas.drawText("C. TINDAK LANJUT DAN TANGGUNG JAWAB TOKO", MARGIN_LEFT, y, paintBold)
            y += 9f
            paintText.textSize = 6.8f
            val listC = listOf(
                "1. Memisahkan dan mengamankan seluruh barang retur dari barang yang masih layak jual.",
                "2. Memverifikasi ulang SKU, jumlah, kondisi fisik barang, dan kesesuaian data temuan.",
                "3. Mengirimkan seluruh barang retur ke DC sesuai jadwal pengiriman yang telah ditetapkan.",
                "4. Memastikan tidak terdapat barang retur yang tertinggal atau tercampur kembali.",
                "5. Melakukan monitoring sampai proses retur selesai dan menyimpan bukti tanda terima retur DC."
            )
            for (c in listC) {
                y = drawWrapped(canvas, c, MARGIN_LEFT, y, CONTENT_WIDTH, 7.8f)
            }
            y += 2f

            // Section D: RENCANA TINDAK LANJUT
            paintBold.textSize = 7.5f
            canvas.drawText("D. RENCANA TINDAK LANJUT & STATUS", MARGIN_LEFT, y, paintBold)
            y += 9f
            paintText.textSize = 6.8f

            fun drawPlan(label: String, value: String) {
                canvas.drawText(label, MARGIN_LEFT, y, paintText)
                canvas.drawText(":", MARGIN_LEFT + 115f, y, paintText)
                canvas.drawText(value, MARGIN_LEFT + 122f, y, paintText)
                y += 9f
            }

            drawPlan("Batas Waktu Retur ke DC", formatDateSlash(payload.batas))
            drawPlan("PIC / Penanggung Jawab Toko", payload.picRetur.ifBlank { payload.pic })
            drawPlan("Tanggal Realisasi Retur", formatDateSlash(payload.realisasi))
            drawPlan("Nomor / Bukti Retur DC", payload.bukti.ifBlank { "-" })

            // Radio status line
            canvas.drawText("Status Penyelesaian", MARGIN_LEFT, y, paintText)
            canvas.drawText(":", MARGIN_LEFT + 115f, y, paintText)
            val statuses = listOf("Belum Diproses", "Dalam Proses", "Terkirim ke DC", "Selesai & Terverifikasi")
            val radioPaint = Paint().apply { isAntiAlias = true; style = Paint.Style.STROKE; strokeWidth = 0.9f; color = Color.BLACK }
            val radioFill = Paint().apply { isAntiAlias = true; style = Paint.Style.FILL; color = Color.rgb(22, 101, 192) }

            var rx = MARGIN_LEFT + 122f
            for (st in statuses) {
                val isSel = payload.status.contains(st, ignoreCase = true) ||
                        (st == "Selesai & Terverifikasi" && payload.status.contains("Selesai", ignoreCase = true))
                canvas.drawCircle(rx + 3f, y - 2.5f, 3f, radioPaint)
                if (isSel) canvas.drawCircle(rx + 3f, y - 2.5f, 1.8f, radioFill)
                paintText.textSize = 6.5f
                canvas.drawText(st, rx + 8f, y, paintText)
                rx += paintText.measureText(st) + 14f
            }
            y += 10f

            val catatanText = "Catatan: " + payload.catatan.ifBlank { "Selesai diperiksa dan diverifikasi bersama tim Inventory Control dan Toko." }
            y = drawWrapped(canvas, catatanText, MARGIN_LEFT, y, CONTENT_WIDTH, 7.8f)
            y += 2f

            // Section E: PERNYATAAN DAN KOMITMEN
            paintBold.textSize = 7.5f
            canvas.drawText("E. PERNYATAAN DAN KOMITMEN", MARGIN_LEFT, y, paintBold)
            y += 9f
            paintText.textSize = 6.6f
            val textE = "Pihak toko menyatakan bahwa seluruh temuan barang retur/tidak layak jual telah diketahui dan disetujui. Toko berkomitmen segera menindaklanjuti dan mengirimkan ke DC sesuai SOP. Demikian Berita Acara ini dibuat dengan sebenarnya untuk dipergunakan sebagaimana mestinya."
            y = drawWrapped(canvas, textE, MARGIN_LEFT, y, CONTENT_WIDTH, 7.8f)
            y += 8f

            // Signatures
            val tglKota = "${payload.dibuatDi.ifBlank { "Bekasi" }}, ${FormatUtil.formatIndonesianDate(payload.tanggalBuat.ifBlank { payload.tanggal })}"
            paintText.textSize = 7f
            canvas.drawText(tglKota, MARGIN_RIGHT - paintText.measureText(tglKota), y, paintText)
            y += 11f

            val col1 = MARGIN_LEFT + 20f
            val col2 = MARGIN_LEFT + 195f
            val col3 = MARGIN_LEFT + 375f

            paintBold.textSize = 7.2f
            canvas.drawText("TIM INVENTORY CONTROL", col1, y, paintBold)
            canvas.drawText("KEPALA TOKO / PIC TOKO", col2, y, paintBold)
            canvas.drawText("SAKSI", col3, y, paintBold)
            y += 34f

            val nameIc = if (signerIc.isNotBlank()) "( $signerIc )" else "( ................................ )"
            val namePic = if (signerPic.isNotBlank()) "( $signerPic )" else "( ${payload.pic.ifBlank { "..............................." }} )"
            val nameSaksi = if (signerSaksi.isNotBlank()) "( $signerSaksi )" else "( ................................ )"

            paintBold.textSize = 7f
            canvas.drawText(nameIc, col1, y, paintBold)
            canvas.drawText(namePic, col2, y, paintBold)
            canvas.drawText(nameSaksi, col3, y, paintBold)

            return y
        }

        // =========================================================================
        // PAGE 1: DOKUMEN BERITA ACARA UTAMA A4
        // =========================================================================
        val pageInfo1 = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page1 = pdfDocument.startPage(pageInfo1)
        val canvas1 = page1.canvas

        // Header Top Timestamps
        paintText.textSize = 6.8f
        canvas1.drawText(nowHeader, MARGIN_LEFT, 20f, paintText)
        val rTitleW = paintText.measureText(rightHeaderTitle)
        canvas1.drawText(rightHeaderTitle, MARGIN_RIGHT - rTitleW, 20f, paintText)

        var y1 = 28f

        // 1. Logo Idolmart (Kiri) & PT. IDOLA CAHAYA SEMESTA (Kanan)
        try {
            val logoBitmap = LogoHelper.getBrandLogoBitmap(context, R.drawable.logo_idola_baru, 200, 100)
            val srcRect = Rect(0, 0, logoBitmap.width, logoBitmap.height)
            val dstRect = RectF(MARGIN_LEFT, y1, MARGIN_LEFT + 75f, y1 + 42f)
            canvas1.drawBitmap(logoBitmap, srcRect, dstRect, null)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val textStartX = MARGIN_LEFT + 85f
        paintBold.textSize = 10f
        canvas1.drawText("PT. IDOLA CAHAYA SEMESTA", textStartX, y1 + 10f, paintBold)
        paintText.textSize = 6.5f
        canvas1.drawText("Office : Jl. Raya Jati Bening No.60A (depan Perumahan Jati Bening Permai) Jati Bening, Pondok Gede, Bekasi 17412", textStartX, y1 + 21f, paintText)
        canvas1.drawText("Tlp : (021) 296 808 38 / 296 808 39 / 296 808 40   Fax : 021 - 84 900 387", textStartX, y1 + 31f, paintText)

        y1 += 48f
        canvas1.drawLine(MARGIN_LEFT, y1, MARGIN_RIGHT, y1, paintDivider)
        y1 += 14f

        // 2. Title
        canvas1.drawText("BERITA ACARA TEMUAN BARANG RETUR / TIDAK LAYAK JUAL", (PAGE_WIDTH / 2).toFloat(), y1, paintTitle)
        y1 += 14f

        // 3. Document Info Box
        paintBold.textSize = 7.2f
        paintText.textSize = 7.2f

        fun drawMeta1(label: String, value: String) {
            canvas1.drawText(label, MARGIN_LEFT, y1, paintBold)
            canvas1.drawText(":", MARGIN_LEFT + 115f, y1, paintText)
            canvas1.drawText(value, MARGIN_LEFT + 122f, y1, paintText)
            y1 += 10.5f
        }

        drawMeta1("Nomor Berita Acara", nomorTampil)
        drawMeta1("Tanggal Pemeriksaan", formatDateSlash(payload.tanggal))
        drawMeta1("Nama Toko", if (payload.kodeToko.isNotBlank() && !payload.toko.startsWith(payload.kodeToko)) "${payload.kodeToko}-${payload.toko}" else payload.toko)
        drawMeta1("Nama PIC / Kepala Toko", payload.pic)
        y1 += 4f

        // 4. Section A: DATA TEMUAN BARANG (Direct Table on Page 1)
        paintBold.textSize = 7.8f
        canvas1.drawText("A. DATA TEMUAN BARANG", MARGIN_LEFT, y1, paintBold)
        paintText.textSize = 6.8f
        val summaryNote = "Ditemukan ${validItems.size} item barang retur/tidak layak jual (Total Qty: $totalQty, Total Nilai: Rp ${FormatUtil.formatNumber(totalNilai)})"
        val noteW = paintText.measureText(summaryNote)
        canvas1.drawText(summaryNote, MARGIN_RIGHT - noteW, y1, paintText)
        y1 += 8f

        // Check if single page fits:
        // Legal clauses + signatures take ~260 points.
        // Available space on page 1 before footer (810f) = 810 - y1.
        val maxItemsOnSinglePage = 7
        val isSinglePage = validItems.size <= maxItemsOnSinglePage

        if (isSinglePage) {
            // EVERYTHING FITS ON PAGE 1!
            drawTableHeader(canvas1, y1)
            y1 += rowHeight

            validItems.forEachIndexed { idx, item ->
                drawTableRow(canvas1, y1, idx, item)
                y1 += rowHeight
            }

            drawTableTotal(canvas1, y1)
            y1 += rowHeight + 8f

            drawClausesAndSignatures(canvas1, y1)

            // Footer Page 1 (1/1)
            paintText.textSize = 6.8f
            val pageStr = "Halaman 1/1"
            canvas1.drawText(pageStr, MARGIN_RIGHT - paintText.measureText(pageStr), PAGE_HEIGHT - 16f, paintText)

            pdfDocument.finishPage(page1)
        } else {
            // MULTI-PAGE FLOW: Page 1 fills the table up to ~22 items with NO empty space!
            val itemsPage1Count = kotlin.math.min(validItems.size, 22)
            drawTableHeader(canvas1, y1)
            y1 += rowHeight

            for (i in 0 until itemsPage1Count) {
                drawTableRow(canvas1, y1, i, validItems[i])
                y1 += rowHeight
            }

            if (itemsPage1Count == validItems.size) {
                drawTableTotal(canvas1, y1)
                y1 += rowHeight
            } else {
                paintText.textSize = 6.8f
                val contNote = "(Daftar temuan berlanjut pada Halaman 2)"
                canvas1.drawText(contNote, MARGIN_LEFT + 4f, y1 + 10f, paintText)
            }

            // Footer Page 1 (1/2)
            paintText.textSize = 6.8f
            val pageStr1 = "Halaman 1/2"
            canvas1.drawText(pageStr1, MARGIN_RIGHT - paintText.measureText(pageStr1), PAGE_HEIGHT - 16f, paintText)

            pdfDocument.finishPage(page1)

            // ==========================================
            // PAGE 2: CONTINUATION + CLAUSES + SIGNATURES
            // ==========================================
            val pageInfo2 = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 2).create()
            val page2 = pdfDocument.startPage(pageInfo2)
            val canvas2 = page2.canvas

            canvas2.drawText(nowHeader, MARGIN_LEFT, 20f, paintText)
            canvas2.drawText(rightHeaderTitle, MARGIN_RIGHT - rTitleW, 20f, paintText)

            var y2 = 32f

            // Continued items if any
            if (itemsPage1Count < validItems.size) {
                paintBold.textSize = 7.5f
                canvas2.drawText("A. DATA TEMUAN BARANG (Lanjutan)", MARGIN_LEFT, y2, paintBold)
                y2 += 8f

                drawTableHeader(canvas2, y2)
                y2 += rowHeight

                for (i in itemsPage1Count until validItems.size) {
                    drawTableRow(canvas2, y2, i, validItems[i])
                    y2 += rowHeight
                }

                drawTableTotal(canvas2, y2)
                y2 += rowHeight + 10f
            } else {
                y2 += 8f
            }

            // Draw clauses B, C, D, E & Signatures on Page 2
            drawClausesAndSignatures(canvas2, y2)

            // Footer Page 2 (2/2)
            paintText.textSize = 6.8f
            val pageStr2 = "Halaman 2/2"
            canvas2.drawText(pageStr2, MARGIN_RIGHT - paintText.measureText(pageStr2), PAGE_HEIGHT - 16f, paintText)

            pdfDocument.finishPage(page2)
        }

        val cleanNomor = nomorTampil.replace("/", "_").replace(" ", "_")
        val fileName = "BA_Retur_$cleanNomor.pdf"
        val file = File(context.cacheDir, fileName)
        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        return file
    }

    fun sharePdf(context: Context, file: File) {
        try {
            val uri = androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(android.content.Intent.EXTRA_STREAM, uri)
                addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(android.content.Intent.createChooser(intent, "Bagikan Berita Acara Retur PDF"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun formatDateSlash(dateStr: String): String {
        val parts = dateStr.split("-")
        return if (parts.size == 3) {
            "${parts[2]}/${parts[1]}/${parts[0]}"
        } else {
            dateStr
        }
    }
}
