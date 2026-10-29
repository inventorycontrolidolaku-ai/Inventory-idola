package com.example.modules.baretur.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.modules.baretur.data.model.BarangReturItem
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.nio.charset.StandardCharsets
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

data class ExcelRow(
    val sku: String,
    val qty: Int,
    val alasan: String
)

object ExcelHelper {

    /**
     * Parses an Excel (.xlsx) or CSV/text file from Uri or InputStream.
     */
    fun parseExcelOrCsv(context: Context, uri: Uri): List<ExcelRow> {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return emptyList()
        val bytes = inputStream.use { it.readBytes() }
        return parseBytes(bytes)
    }

    fun parseBytes(bytes: ByteArray): List<ExcelRow> {
        if (bytes.isEmpty()) return emptyList()

        // Check if ZIP / XLSX (ZIP starts with PK \x03 \x04)
        if (bytes.size >= 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte() &&
            bytes[2] == 0x03.toByte() && bytes[3] == 0x04.toByte()
        ) {
            val xlsxResult = parseXlsx(bytes)
            if (xlsxResult.isNotEmpty()) return xlsxResult
        }

        // Otherwise parse as CSV / TSV / text
        val text = String(bytes, StandardCharsets.UTF_8)
        return parseCsvText(text)
    }

    /**
     * Native parser for XLSX format (OpenXML spreadsheet) without heavy external libraries.
     */
    private fun parseXlsx(bytes: ByteArray): List<ExcelRow> {
        val sharedStrings = mutableListOf<String>()
        var sheet1Bytes: ByteArray? = null

        try {
            // First pass: extract sharedStrings.xml and sheet1.xml
            ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    when (entry.name) {
                        "xl/sharedStrings.xml" -> {
                            val strBytes = zis.readBytes()
                            sharedStrings.addAll(parseSharedStringsXml(strBytes))
                        }
                        "xl/worksheets/sheet1.xml" -> {
                            sheet1Bytes = zis.readBytes()
                        }
                    }
                    entry = zis.nextEntry
                }
            }

            if (sheet1Bytes != null) {
                return parseSheetXml(sheet1Bytes!!, sharedStrings)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return emptyList()
    }

    private fun parseSharedStringsXml(xmlBytes: ByteArray): List<String> {
        val result = mutableListOf<String>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")

            var eventType = parser.eventType
            val currentString = StringBuilder()
            var inTextTag = false

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        if (parser.name == "t") {
                            inTextTag = true
                        } else if (parser.name == "si") {
                            currentString.clear()
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (inTextTag) {
                            currentString.append(parser.text)
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        if (parser.name == "t") {
                            inTextTag = false
                        } else if (parser.name == "si") {
                            result.add(currentString.toString())
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return result
    }

    private fun parseSheetXml(xmlBytes: ByteArray, sharedStrings: List<String>): List<ExcelRow> {
        val rows = mutableListOf<Map<Int, String>>()
        try {
            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            parser.setInput(ByteArrayInputStream(xmlBytes), "UTF-8")

            var eventType = parser.eventType
            var currentColIndex = 0
            var currentCellType = ""
            var currentVal = StringBuilder()
            var currentRowMap = mutableMapOf<Int, String>()
            var inValue = false

            while (eventType != XmlPullParser.END_DOCUMENT) {
                when (eventType) {
                    XmlPullParser.START_TAG -> {
                        when (parser.name) {
                            "row" -> {
                                currentRowMap = mutableMapOf()
                            }
                            "c" -> {
                                val cellRef = parser.getAttributeValue(null, "r") ?: ""
                                currentColIndex = columnLetterToIndex(cellRef)
                                currentCellType = parser.getAttributeValue(null, "t") ?: ""
                                currentVal.clear()
                            }
                            "v", "t" -> {
                                inValue = true
                            }
                        }
                    }
                    XmlPullParser.TEXT -> {
                        if (inValue) {
                            currentVal.append(parser.text)
                        }
                    }
                    XmlPullParser.END_TAG -> {
                        when (parser.name) {
                            "v", "t" -> {
                                inValue = false
                            }
                            "c" -> {
                                val raw = currentVal.toString().trim()
                                val resolved = if (currentCellType == "s") {
                                    val idx = raw.toIntOrNull()
                                    if (idx != null && idx in sharedStrings.indices) {
                                        sharedStrings[idx]
                                    } else raw
                                } else {
                                    raw
                                }
                                currentRowMap[currentColIndex] = resolved
                            }
                            "row" -> {
                                if (currentRowMap.isNotEmpty()) {
                                    rows.add(currentRowMap)
                                }
                            }
                        }
                    }
                }
                eventType = parser.next()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return mapTableRowsToExcelRows(rows)
    }

    private fun columnLetterToIndex(cellRef: String): Int {
        val letters = cellRef.filter { it.isLetter() }.uppercase()
        if (letters.isEmpty()) return 0
        var col = 0
        for (ch in letters) {
            col = col * 26 + (ch - 'A' + 1)
        }
        return (col - 1).coerceAtLeast(0)
    }

    fun parseCsvText(rawText: String): List<ExcelRow> {
        val lines = rawText.trim().lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val tableRows = lines.map { line ->
            val delimiter = when {
                line.contains('\t') -> '\t'
                line.contains(';') -> ';'
                else -> ','
            }
            val parts = splitCsvLine(line, delimiter)
            parts.mapIndexed { idx, v -> idx to v }.toMap()
        }

        return mapTableRowsToExcelRows(tableRows)
    }

    private fun splitCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '\"' -> inQuotes = !inQuotes
                ch == delimiter && !inQuotes -> {
                    result.add(sb.toString().trim().removeSurrounding("\""))
                    sb.clear()
                }
                else -> sb.append(ch)
            }
        }
        result.add(sb.toString().trim().removeSurrounding("\""))
        return result
    }

    private fun mapTableRowsToExcelRows(rows: List<Map<Int, String>>): List<ExcelRow> {
        if (rows.isEmpty()) return emptyList()

        var startIndex = 0
        var skuCol = 0
        var qtyCol = 1
        var alasanCol = 2

        val firstRow = rows.first()
        val col0 = firstRow[0]?.lowercase() ?: ""
        val col1 = firstRow[1]?.lowercase() ?: ""
        val col2 = firstRow[2]?.lowercase() ?: ""

        val hasHeader = col0.contains("sku") || col0.contains("kode") || col0.contains("item") ||
                col1.contains("qty") || col1.contains("jumlah") ||
                col2.contains("alasan") || col2.contains("keterangan") || col2.contains("kondisi")

        if (hasHeader) {
            startIndex = 1
            firstRow.forEach { (colIdx, value) ->
                val norm = value.lowercase()
                when {
                    norm.contains("sku") || norm.contains("kode") || norm.contains("barcode") -> skuCol = colIdx
                    norm.contains("qty") || norm.contains("jumlah") || norm.contains("kuantitas") || norm.contains("total") -> qtyCol = colIdx
                    norm.contains("alasan") || norm.contains("keterangan") || norm.contains("kondisi") || norm.contains("retur") -> alasanCol = colIdx
                }
            }
        }

        val result = mutableListOf<ExcelRow>()
        for (i in startIndex until rows.size) {
            val row = rows[i]
            val skuRaw = row[skuCol]?.trim().orEmpty()
            if (skuRaw.isBlank()) continue

            // Clean SKU
            val cleanSku = if (skuRaw.endsWith(".0")) skuRaw.removeSuffix(".0") else skuRaw

            val qtyRaw = row[qtyCol]?.trim().orEmpty()
            val parsedQty = qtyRaw.toDoubleOrNull()?.toInt() ?: 1
            val finalQty = if (parsedQty <= 0) 1 else parsedQty

            val alasanRaw = row[alasanCol]?.trim().orEmpty()
            val finalAlasan = if (alasanRaw.isNotBlank()) alasanRaw else "Rusak/Mati"

            result.add(
                ExcelRow(
                    sku = cleanSku.uppercase(),
                    qty = finalQty,
                    alasan = finalAlasan
                )
            )
        }

        return result
    }

    /**
     * Generates a pre-formatted Template Excel / CSV file that users can open in Microsoft Excel,
     * Google Sheets, or WPS Office.
     */
    fun createTemplateCsvFile(context: Context): File {
        val cacheDir = File(context.cacheDir, "templates")
        if (!cacheDir.exists()) cacheDir.mkdirs()

        val templateFile = File(cacheDir, "Template_Import_BA_Retur.csv")
        val content = buildString {
            append("SKU,Qty,Alasan Retur,Petunjuk\n")
            append("8300200000056,5,Kemasan Rusak,Contoh SKU 13 digit\n")
            append("804004973,2,Rusak/Mati,Contoh SKU 9 digit\n")
            append("899990900123,10,Pecah/Patah,Contoh Barang Pecah Belah\n")
            append("899275321001,3,Kotor,Contoh Kemasan/Barang Kotor\n")
            append("8040000000111,1,Lainnya,Contoh Alasan Khusus\n")
        }

        FileOutputStream(templateFile).use { fos ->
            // Write UTF-8 BOM so Excel opens with proper encoding
            fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))
            fos.write(content.toByteArray(StandardCharsets.UTF_8))
        }

        return templateFile
    }

    /**
     * Generates a real native `.xlsx` file (OpenXML) with standard styling, headers, and rows.
     */
    fun createTemplateXlsxFile(context: Context): File {
        val cacheDir = File(context.cacheDir, "templates")
        if (!cacheDir.exists()) cacheDir.mkdirs()

        val xlsxFile = File(cacheDir, "Template_Import_BA_Retur.xlsx")
        val zipOut = ZipOutputStream(FileOutputStream(xlsxFile))

        // 1. [Content_Types].xml
        val contentTypesXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
    <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
    <Default Extension="xml" ContentType="application/xml"/>
    <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
    <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
    <Override PartName="/xl/sharedStrings.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sharedString+xml"/>
</Types>""".trimIndent()
        addZipEntry(zipOut, "[Content_Types].xml", contentTypesXml)

        // 2. _rels/.rels
        val relsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>""".trimIndent()
        addZipEntry(zipOut, "_rels/.rels", relsXml)

        // 3. xl/_rels/workbook.xml.rels
        val wbRelsXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
    <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
    <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/sharedStrings" Target="sharedStrings.xml"/>
</Relationships>""".trimIndent()
        addZipEntry(zipOut, "xl/_rels/workbook.xml.rels", wbRelsXml)

        // 4. xl/workbook.xml
        val workbookXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
    <sheets>
        <sheet name="Item Retur" sheetId="1" r:id="rId1"/>
    </sheets>
</workbook>""".trimIndent()
        addZipEntry(zipOut, "xl/workbook.xml", workbookXml)

        // 5. xl/sharedStrings.xml
        val strings = listOf(
            "SKU", "Qty", "Alasan Retur", "Keterangan",
            "8300200000056", "Kemasan Rusak", "Contoh SKU 13 digit",
            "804004973", "Rusak/Mati", "Contoh SKU 9 digit",
            "899990900123", "Pecah/Patah", "Contoh Pecah Belah",
            "899275321001", "Kotor", "Contoh Kotor / Debu",
            "8040000000111", "Lainnya", "Contoh Alasan Khusus"
        )
        val sstXml = buildString {
            append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
            append("""<sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" count="${strings.size}" uniqueCount="${strings.size}">""")
            strings.forEach { s ->
                append("<si><t>$s</t></si>")
            }
            append("</sst>")
        }
        addZipEntry(zipOut, "xl/sharedStrings.xml", sstXml)

        // 6. xl/worksheets/sheet1.xml
        val sheet1Xml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
    <sheetData>
        <row r="1">
            <c r="A1" t="s"><v>0</v></c>
            <c r="B1" t="s"><v>1</v></c>
            <c r="C1" t="s"><v>2</v></c>
            <c r="D1" t="s"><v>3</v></c>
        </row>
        <row r="2">
            <c r="A2" t="s"><v>4</v></c>
            <c r="B2"><v>5</v></c>
            <c r="C2" t="s"><v>5</v></c>
            <c r="D2" t="s"><v>6</v></c>
        </row>
        <row r="3">
            <c r="A3" t="s"><v>7</v></c>
            <c r="B3"><v>2</v></c>
            <c r="C3" t="s"><v>8</v></c>
            <c r="D3" t="s"><v>9</v></c>
        </row>
        <row r="4">
            <c r="A4" t="s"><v>10</v></c>
            <c r="B4"><v>10</v></c>
            <c r="C4" t="s"><v>11</v></c>
            <c r="D4" t="s"><v>12</v></c>
        </row>
        <row r="5">
            <c r="A5" t="s"><v>13</v></c>
            <c r="B5"><v>3</v></c>
            <c r="C5" t="s"><v>14</v></c>
            <c r="D5" t="s"><v>15</v></c>
        </row>
        <row r="6">
            <c r="A6" t="s"><v>16</v></c>
            <c r="B6"><v>1</v></c>
            <c r="C6" t="s"><v>17</v></c>
            <c r="D6" t="s"><v>18</v></c>
        </row>
    </sheetData>
</worksheet>""".trimIndent()
        addZipEntry(zipOut, "xl/worksheets/sheet1.xml", sheet1Xml)

        zipOut.close()
        return xlsxFile
    }

    private fun addZipEntry(zipOut: ZipOutputStream, entryName: String, content: String) {
        val entry = ZipEntry(entryName)
        zipOut.putNextEntry(entry)
        zipOut.write(content.toByteArray(StandardCharsets.UTF_8))
        zipOut.closeEntry()
    }

    /**
     * Share or open the template file via Android Sharesheet.
     */
    fun shareTemplateFile(context: Context, asXlsx: Boolean = true) {
        val file = if (asXlsx) createTemplateXlsxFile(context) else createTemplateCsvFile(context)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val mime = if (asXlsx) "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" else "text/csv"

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Template Excel Impor BA Retur Barang")
            putExtra(
                Intent.EXTRA_TEXT,
                "Terlampir file Template Excel untuk Impor Berita Acara Retur Barang. Buka di Excel/Sheets, isi SKU, Qty, dan Alasan Retur, lalu impor ke aplikasi Inventory Hub."
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Bagikan Template Excel BA Retur"))
    }
}
