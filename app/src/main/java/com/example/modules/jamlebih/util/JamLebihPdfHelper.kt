package com.example.modules.jamlebih.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.R
import com.example.modules.jamlebih.data.JamLebihEmployeeEntry
import com.example.modules.jamlebih.data.JamLebihPhotoDraft
import com.example.modules.jamlebih.data.JamLebihTimeUtils
import com.example.util.LogoHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

object JamLebihPdfHelper {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 28f

    private val downloadClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    /**
     * Mengubah link Google Drive viewer menjadi link download langsung agar tidak memicu Drive app ("Could not find any account").
     */
    fun toDirectDownloadUrl(rawUrl: String): String {
        val url = rawUrl.trim()
        val driveFileMatch = Regex("https?://drive\\.google\\.com/file/d/([^/?#]+)").find(url)
        if (driveFileMatch != null) {
            val fileId = driveFileMatch.groupValues[1]
            return "https://drive.google.com/uc?export=download&id=$fileId"
        }
        val docsMatch = Regex("https?://docs\\.google\\.com/document/d/([^/?#]+)").find(url)
        if (docsMatch != null) {
            val docId = docsMatch.groupValues[1]
            return "https://docs.google.com/document/d/$docId/export?format=pdf"
        }
        return url
    }

    /**
     * Mencoba mengunduh PDF langsung dari URL remote apabila tersedia secara publik (berheader %PDF).
     */
    suspend fun tryDownloadPdfToCache(context: Context, rawUrl: String, prefix: String): File? = withContext(Dispatchers.IO) {
        if (rawUrl.isBlank()) return@withContext null
        try {
            val targetUrl = toDirectDownloadUrl(rawUrl)
            val req = Request.Builder().url(targetUrl).get().build()
            downloadClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                val bytes = resp.body?.bytes() ?: return@withContext null
                if (bytes.size < 4) return@withContext null
                val header = String(bytes.copyOfRange(0, 4), Charsets.US_ASCII)
                if (!header.startsWith("%PDF")) return@withContext null

                val dir = File(context.cacheDir, "jamlebih_pdf").apply { mkdirs() }
                val file = File(dir, "${prefix}_${System.currentTimeMillis()}.pdf")
                FileOutputStream(file).use { it.write(bytes) }
                file
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Membuat PDF Berita Acara Jam Lebih & Kunjungan secara native A4 agar selalu bisa dicetak tanpa bergantung akun Google.
     */
    fun generateBaPdfFile(
        context: Context,
        baNumber: String,
        tanggal: String,
        toko: String,
        teamName: String,
        catatan: String,
        karyawan: List<JamLebihEmployeeEntry>,
        totalJamOverride: String = ""
    ): File {
        val document = PdfDocument()
        val contentWidth = PAGE_WIDTH - MARGIN * 2

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(21, 70, 181)
            textSize = 14f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(51, 65, 85)
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 9.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(217, 225, 242)
            style = Paint.Style.FILL
        }
        val zebraPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(248, 250, 252)
            style = Paint.Style.FILL
        }

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN

        // Kop & Logo
        val logoBitmap = LogoHelper.getBrandLogoBitmap(context, R.drawable.logo_idola_baru)
        val logoRatio = logoBitmap.width.toFloat() / logoBitmap.height.coerceAtLeast(1)
        val logoH = 38f
        val logoW = (logoH * logoRatio).coerceAtMost(96f)
        canvas.drawBitmap(logoBitmap, null, RectF(MARGIN, y, MARGIN + logoW, y + logoH), null)

        val headerX = MARGIN + logoW + 12f
        canvas.drawText("PT. IDOLA CAHAYA SEMESTA (IDOLMART)", headerX, y + 13f, boldPaint)
        canvas.drawText("BERITA ACARA JAM LEBIH & KUNJUNGAN TIM", headerX, y + 29f, titlePaint)
        canvas.drawText("Divisi Inventory Control & Operasional Toko", headerX, y + 41f, subtitlePaint)

        y += 50f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, Paint().apply {
            color = Color.rgb(21, 70, 181)
            strokeWidth = 1.6f
        })
        y += 16f

        // Info Metadata BA Box
        val infoRows = listOf(
            "No. Berita Acara" to baNumber.ifBlank { "-" },
            "Tanggal Pelaksanaan" to "${JamLebihTimeUtils.formatDateIndo(tanggal)} ($tanggal)",
            "Toko Kunjungan" to toko.ifBlank { "-" },
            "Tim / Regu Pelaksana" to teamName.ifBlank { "Tim IC" }
        )
        val boxHeight = infoRows.size * 18f + 10f
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxHeight, zebraPaint)
        canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + boxHeight, borderPaint)

        var iy = y + 16f
        infoRows.forEach { (label, value) ->
            canvas.drawText(label, MARGIN + 10f, iy, boldPaint)
            canvas.drawText(":", MARGIN + 125f, iy, boldPaint)
            drawClippedText(canvas, value, MARGIN + 135f, iy, contentWidth - 145f, bodyPaint)
            iy += 18f
        }
        y += boxHeight + 16f

        // Tabel Karyawan Jam Lebih
        canvas.drawText("RINCIAN KARYAWAN JAM LEBIH", MARGIN, y, boldPaint)
        y += 8f

        val colWidths = floatArrayOf(28f, 75f, 155f, 88f, 55f, 55f, contentWidth - 456f)
        val headers = listOf("No", "NIP", "Nama Karyawan", "Jabatan", "Mulai", "Selesai", "Durasi")

        fun drawTableHeader(c: Canvas, topY: Float): Float {
            var cx = MARGIN
            val rowH = 22f
            headers.forEachIndexed { idx, hText ->
                val w = colWidths[idx]
                c.drawRect(cx, topY, cx + w, topY + rowH, headerBgPaint)
                c.drawRect(cx, topY, cx + w, topY + rowH, borderPaint)
                c.drawText(hText, cx + 4f, topY + 14.5f, boldPaint)
                cx += w
            }
            return topY + rowH
        }

        y = drawTableHeader(canvas, y)

        if (karyawan.isEmpty()) {
            val rowH = 24f
            canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, borderPaint)
            canvas.drawText("Tidak ada rincian baris karyawan (mengikuti rekap server)", MARGIN + 8f, y + 15f, bodyPaint)
            y += rowH
        } else {
            karyawan.forEachIndexed { index, emp ->
                if (y + 24f > PAGE_HEIGHT - 130f) {
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = MARGIN
                    y = drawTableHeader(canvas, y)
                }
                val rowH = 21f
                if (index % 2 == 1) {
                    canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, zebraPaint)
                }
                val cells = listOf(
                    "${index + 1}",
                    emp.nip.ifBlank { "-" },
                    emp.nama,
                    emp.jabatan.ifBlank { "-" },
                    emp.startTime,
                    emp.endTime,
                    emp.durasiLabel
                )
                var cx = MARGIN
                cells.forEachIndexed { colIdx, text ->
                    val w = colWidths[colIdx]
                    canvas.drawRect(cx, y, cx + w, y + rowH, borderPaint)
                    drawClippedText(canvas, text, cx + 4f, y + 14f, w - 8f, bodyPaint)
                    cx += w
                }
                y += rowH
            }
        }

        // Baris Total Durasi
        val totalMinutes = karyawan.sumOf { it.durasiMenit }
        val totalLabel = if (totalMinutes > 0) {
            JamLebihTimeUtils.formatDurationLabel(totalMinutes)
        } else {
            totalJamOverride.ifBlank { "-" }
        }
        val totalRowH = 22f
        val leftSpan = colWidths.take(6).sum()
        val rightColW = colWidths[6]
        canvas.drawRect(MARGIN, y, MARGIN + leftSpan, y + totalRowH, headerBgPaint)
        canvas.drawRect(MARGIN, y, MARGIN + leftSpan, y + totalRowH, borderPaint)
        canvas.drawText("TOTAL JAM LEBIH (${karyawan.size} KARYAWAN)", MARGIN + 8f, y + 14.5f, boldPaint)
        canvas.drawRect(MARGIN + leftSpan, y, MARGIN + leftSpan + rightColW, y + totalRowH, headerBgPaint)
        canvas.drawRect(MARGIN + leftSpan, y, MARGIN + leftSpan + rightColW, y + totalRowH, borderPaint)
        drawClippedText(canvas, totalLabel, MARGIN + leftSpan + 4f, y + 14.5f, rightColW - 8f, boldPaint)
        y += totalRowH + 14f

        // Catatan
        if (catatan.isNotBlank()) {
            canvas.drawText("CATATAN / URAIAN KUNJUNGAN:", MARGIN, y, boldPaint)
            y += 6f
            val wrapped = wrapText(catatan, bodyPaint, contentWidth - 16f)
            val noteH = (wrapped.size * 13f + 14f).coerceAtLeast(32f)
            canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + noteH, borderPaint)
            var ny = y + 14f
            wrapped.forEach { line ->
                canvas.drawText(line, MARGIN + 8f, ny, bodyPaint)
                ny += 13f
            }
            y += noteH + 18f
        }

        // Pastikan cukup ruang tanda tangan
        if (y + 95f > PAGE_HEIGHT - MARGIN) {
            document.finishPage(page)
            pageNum++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            canvas = page.canvas
            y = MARGIN + 10f
        }

        // Blok Tanda Tangan
        val sigColW = contentWidth / 3f
        val sigRoles = listOf(
            "Mengetahui," to "SPV Area / IC",
            "Disetujui," to "Kepala Toko",
            "Dibuat Oleh," to "Leader Tim"
        )
        sigRoles.forEachIndexed { idx, (topText, roleText) ->
            val cx = MARGIN + idx * sigColW + sigColW / 2f
            val centeredBody = Paint(bodyPaint).apply { textAlign = Paint.Align.CENTER }
            val centeredBold = Paint(boldPaint).apply { textAlign = Paint.Align.CENTER }
            canvas.drawText(topText, cx, y, centeredBody)
            canvas.drawText(roleText, cx, y + 13f, centeredBold)
            canvas.drawText("( ............................... )", cx, y + 64f, centeredBody)
        }

        document.finishPage(page)

        val dir = File(context.cacheDir, "jamlebih_pdf").apply { mkdirs() }
        val safeName = baNumber.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "BA" }
        val file = File(dir, "BA_JamLebih_${safeName}.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    /**
     * Membuat PDF Lampiran Foto Kunjungan & Foto Absensi Karyawan secara native A4.
     */
    fun generateFotoPdfFile(
        context: Context,
        baNumber: String,
        tanggal: String,
        toko: String,
        teamName: String,
        docPhotos: List<JamLebihPhotoDraft>,
        absensiPhotos: List<JamLebihPhotoDraft>
    ): File {
        val document = PdfDocument()
        val contentWidth = PAGE_WIDTH - MARGIN * 2

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(21, 70, 181)
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            textSize = 9f
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(203, 213, 225)
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN

        canvas.drawText("LAMPIRAN FOTO KUNJUNGAN & ABSENSI KARYAWAN", MARGIN, y + 12f, titlePaint)
        canvas.drawText(
            "No. BA: $baNumber  |  Toko: $toko  |  Tanggal: ${JamLebihTimeUtils.formatDateIndo(tanggal)}  |  Tim: $teamName",
            MARGIN,
            y + 27f,
            subPaint
        )
        y += 38f
        canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, Paint().apply {
            color = Color.rgb(21, 70, 181)
            strokeWidth = 1.4f
        })
        y += 16f

        val allLabeled = mutableListOf<Pair<String, JamLebihPhotoDraft>>()
        docPhotos.forEachIndexed { idx, p ->
            allLabeled.add("Foto Kunjungan ${idx + 1}" to p)
        }
        absensiPhotos.forEachIndexed { idx, p ->
            val labelName = p.employeeName.ifBlank { p.name }
            val nipPart = if (p.nip.isNotBlank()) " (${p.nip})" else ""
            allLabeled.add("Absensi ${idx + 1}: $labelName$nipPart" to p)
        }

        if (allLabeled.isEmpty()) {
            canvas.drawText("Belum ada lampiran foto kunjungan / absensi yang diunggah pada perangkat ini.", MARGIN, y + 18f, subPaint)
        } else {
            val colGap = 12f
            val cardW = (contentWidth - colGap) / 2f
            val imgH = 175f
            val cardH = imgH + 26f

            allLabeled.chunked(2).forEach { pair ->
                if (y + cardH > PAGE_HEIGHT - MARGIN) {
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = MARGIN
                }

                pair.forEachIndexed { colIdx, (caption, draft) ->
                    val cx = MARGIN + colIdx * (cardW + colGap)
                    canvas.drawRect(cx, y, cx + cardW, y + cardH, borderPaint)

                    val bmp = decodeBase64Bitmap(draft.base64Data)
                    if (bmp != null) {
                        val dest = fitCenterRect(bmp.width, bmp.height, cx + 4f, y + 4f, cardW - 8f, imgH - 6f)
                        canvas.drawBitmap(bmp, null, dest, null)
                    } else {
                        canvas.drawText("Gambar tidak tersedia", cx + 16f, y + imgH / 2f, subPaint)
                    }
                    drawClippedText(canvas, caption, cx + 6f, y + imgH + 14f, cardW - 12f, boldPaint)
                }
                y += cardH + 12f
            }
        }

        document.finishPage(page)
        val dir = File(context.cacheDir, "jamlebih_pdf").apply { mkdirs() }
        val safeName = baNumber.replace(Regex("[^A-Za-z0-9_-]"), "_").ifBlank { "FOTO" }
        val file = File(dir, "Foto_Kunjungan_${safeName}.pdf")
        FileOutputStream(file).use { document.writeTo(it) }
        document.close()
        return file
    }

    fun renderPdfPagesToBitmaps(pdfFile: File): List<Bitmap> {
        val pages = mutableListOf<Bitmap>()
        try {
            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val count = renderer.pageCount.coerceAtMost(8)
                    for (i in 0 until count) {
                        renderer.openPage(i).use { page ->
                            val bmp = Bitmap.createBitmap(
                                (page.width * 2).coerceAtLeast(600),
                                (page.height * 2).coerceAtLeast(850),
                                Bitmap.Config.ARGB_8888
                            )
                            bmp.eraseColor(Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            pages.add(bmp)
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }
        return pages
    }

    /**
     * Cetak langsung menggunakan Android PrintManager (simpan ke PDF lokal atau printer — tidak butuh akun Google).
     */
    fun printPdfWithPrintManager(context: Context, pdfFile: File, jobName: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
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
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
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
                        FileOutputStream(destination!!.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(jobName, adapter, PrintAttributes.Builder().build())
    }

    fun sharePdfFile(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Bagikan / Simpan PDF").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    /**
     * Membuka URL melalui aplikasi Browser (menghindari Google Drive/Docs App yang sering gagal dengan "Could not find any account").
     */
    fun openUrlInBrowserAvoidingDriveApp(context: Context, url: String): Boolean {
        if (url.isBlank()) return false
        return try {
            val targetUrl = toDirectDownloadUrl(url)
            val uri = Uri.parse(targetUrl)
            val baseIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val pm = context.packageManager
            val resolved = pm.queryIntentActivities(baseIntent, PackageManager.MATCH_DEFAULT_ONLY)
            val nonDriveApp = resolved.firstOrNull { info ->
                val pkg = info.activityInfo.packageName.lowercase()
                !pkg.contains("google.android.apps.docs") &&
                    !pkg.contains("google.android.apps.drive")
            }
            if (nonDriveApp != null) {
                baseIntent.setPackage(nonDriveApp.activityInfo.packageName)
            }
            context.startActivity(baseIntent)
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun decodeBase64Bitmap(raw: String): Bitmap? {
        if (raw.isBlank()) return null
        return try {
            val clean = raw.substringAfter(",")
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    private fun fitCenterRect(srcW: Int, srcH: Int, left: Float, top: Float, boxW: Float, boxH: Float): RectF {
        if (srcW <= 0 || srcH <= 0) return RectF(left, top, left + boxW, top + boxH)
        val scale = minOf(boxW / srcW.toFloat(), boxH / srcH.toFloat())
        val dw = srcW * scale
        val dh = srcH * scale
        val dx = left + (boxW - dw) / 2f
        val dy = top + (boxH - dh) / 2f
        return RectF(dx, dy, dx + dw, dy + dh)
    }

    private fun drawClippedText(canvas: Canvas, text: String, x: Float, y: Float, maxWidth: Float, paint: Paint) {
        if (text.isBlank()) return
        val count = paint.breakText(text, true, maxWidth.coerceAtLeast(10f), null)
        val drawn = if (count < text.length && count > 2) text.substring(0, count - 1) + "…" else text
        canvas.drawText(drawn, x, y, paint)
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return emptyList()
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        words.forEach { w ->
            val candidate = if (current.isEmpty()) w else "${current} $w"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(w)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}
