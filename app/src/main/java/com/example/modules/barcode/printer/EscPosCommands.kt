package com.example.modules.barcode.printer

import java.io.ByteArrayOutputStream
import java.nio.charset.Charset

object EscPosCommands {

    fun initPrinter(): ByteArray = byteArrayOf(0x1B, 0x40)

    fun lineFeed(): ByteArray = byteArrayOf(0x0A)

    fun formFeed(): ByteArray = byteArrayOf(0x0C)

    /**
     * Build TSPL command stream for EPPOS / thermal label printer.
     * Prevents page overflow and skipping labels by setting SET TEAR OFF and strictly fitting within label height.
     */
    fun buildTsplLabel(
        storeName: String = "",
        itemName: String,
        barcodeValue: String,
        sku: String = "",
        priceFormatted: String,
        copies: Int = 1,
        widthMm: Int = 33,
        heightMm: Int = 15,
        density: Int = 8,
        offsetX: Int = 0,
        offsetY: Int = 0,
        barcodeHeightDots: Int = 54,
        fontSizeLevel: Int = 2,
        gapMm: Int = 2,
        antiJumpMode: Boolean = true
    ): ByteArray {
        val displaySku = if (sku.isNotBlank()) sku else barcodeValue
        // Code 128 ("128") is universally supported on all TSPL thermal printers without syntax errors
        val codeType = "128"

        // Total available height in dots (203 DPI = 8 dots/mm)
        val totalHeightDots = (heightMm * 8).coerceAtLeast(80)
        val totalWidthDots = (widthMm * 8).coerceAtLeast(160)

        // Apply position offsets with boundary safety
        val dotOffsetX = offsetX * 8
        val dotOffsetY = offsetY * 8
        val xPos = (10 + dotOffsetX).coerceIn(0, totalWidthDots - 40)

        // Safety margin at bottom: at least 6 dots to prevent firmware page split
        val maxUsableHeight = totalHeightDots - 6

        // 1. Nama Barang
        val nameFont = when {
            heightMm >= 25 && fontSizeLevel >= 3 -> "4"
            heightMm >= 20 && fontSizeLevel >= 2 && itemName.length <= 16 -> "3"
            else -> "2"
        }
        val nameHeight = when (nameFont) {
            "4" -> 32
            "3" -> 24
            else -> 18
        }
        val maxChars = when (nameFont) {
            "4" -> ((totalWidthDots - 24) / 24).coerceAtLeast(10)
            "3" -> ((totalWidthDots - 20) / 16).coerceAtLeast(14)
            else -> ((totalWidthDots - 16) / 12).coerceAtLeast(18)
        }
        val cleanName = itemName.replace("\"", "").replace("\r", "").replace("\n", "").trim()
        val truncatedName = if (cleanName.length > maxChars) cleanName.take(maxChars - 1) + "…" else cleanName
        var yName = (2 + dotOffsetY).coerceIn(1, 12)

        // 3. SKU
        val cleanSku = displaySku.replace("\"", "").replace("\r", "").replace("\n", "").trim()
        val skuFont = if (heightMm >= 22 && fontSizeLevel >= 2 && cleanSku.length <= 15) "3" else "2"
        val skuHeight = if (skuFont == "3") 24 else 18

        // 4. Harga
        val cleanPrice = priceFormatted.replace("\"", "").replace("\r", "").replace("\n", "").trim()
        val priceFont = when {
            heightMm >= 22 && fontSizeLevel >= 2 && cleanPrice.length <= 11 -> "4"
            else -> "3"
        }
        val priceHeight = if (priceFont == "4") 30 else 22

        // 2. Barcode Height & Width (Strictly fit within 33mm label so it never exceeds 264 dots!)
        val fixedTextBudget = nameHeight + 2 + 2 + skuHeight + 2 + priceHeight
        val remainingForBarcode = maxUsableHeight - yName - fixedTextBudget
        val actualBarcodeHeight = when {
            heightMm >= 28 -> barcodeHeightDots.coerceIn(40, (remainingForBarcode - 4).coerceAtLeast(40))
            heightMm >= 20 -> barcodeHeightDots.coerceIn(34, (remainingForBarcode - 2).coerceAtLeast(34))
            else -> (remainingForBarcode - 2).coerceIn(24, 38)
        }

        var yBarcode = yName + nameHeight + 2
        var ySku = yBarcode + actualBarcodeHeight + 2
        var yPrice = ySku + skuHeight + 2

        // Anti-overflow check: ensure no coordinate exceeds label boundary!
        if (yPrice + priceHeight > maxUsableHeight) {
            val overflow = (yPrice + priceHeight) - maxUsableHeight
            yName = (yName - overflow / 3).coerceAtLeast(1)
            yBarcode = yName + nameHeight + 2
            ySku = yBarcode + actualBarcodeHeight + 2
            yPrice = (ySku + skuHeight + 2).coerceAtMost(maxUsableHeight - priceHeight)
        }

        val cleanBarcode = barcodeValue.replace("\"", "").replace("\r", "").replace("\n", "").trim()
        // Determine narrow bar width: for labels <= 35mm (264 dots), use narrow=1 so barcode never overflows width
        val narrow = if (totalWidthDots <= 280 || cleanBarcode.length > 9) 1 else 2
        val wide = narrow
        val approxBarcodeWidth = (cleanBarcode.length + 4) * 11 * narrow
        val xBarcode = ((totalWidthDots - approxBarcodeWidth) / 2 + dotOffsetX).coerceIn(2, totalWidthDots - 40)

        val tspl = buildString {
            // Standard TSPL setup commands with CRLF line breaks
            append("SIZE $widthMm mm,$heightMm mm\r\n")
            append("GAP $gapMm mm,0 mm\r\n")
            append("OFFSET 0 mm\r\n")
            append("REFERENCE 0,0\r\n")
            append("SPEED 3\r\n")
            append("DENSITY $density\r\n")
            append("DIRECTION 1\r\n")
            append("SET PEEL OFF\r\n")
            append("SET CUTTER OFF\r\n")
            // SET TEAR OFF prevents advancing paper past label
            append("SET TEAR OFF\r\n")
            append("CLS\r\n")

            // 1. Nama Barang
            append("TEXT $xPos,$yName,\"$nameFont\",0,1,1,\"$truncatedName\"\r\n")
            // 2. Barcode (Code 128, strictly fitting horizontal bounds)
            append("BARCODE $xBarcode,$yBarcode,\"$codeType\",$actualBarcodeHeight,0,0,$narrow,$wide,\"$cleanBarcode\"\r\n")
            // 3. SKU
            append("TEXT $xPos,$ySku,\"$skuFont\",0,1,1,\"$cleanSku\"\r\n")
            // 4. Harga
            if (cleanPrice.isNotBlank()) {
                append("TEXT $xPos,$yPrice,\"$priceFont\",0,1,1,\"$cleanPrice\"\r\n")
            }

            // Print exact copies cleanly (PRINT m: m labels)
            append("PRINT $copies\r\n")
        }

        return tspl.toByteArray(Charset.forName("GBK"))
    }

    /**
     * Calibrate label gap sensor automatically with current dimensions (prevents skipping labels / misalignment).
     */
    fun buildGapCalibrationCommand(widthMm: Int = 33, heightMm: Int = 15, gapMm: Int = 2): ByteArray {
        val tspl = buildString {
            append("SIZE $widthMm mm,$heightMm mm\r\n")
            append("GAP $gapMm mm,0 mm\r\n")
            append("SET TEAR OFF\r\n")
            append("GAPDETECT\r\n")
            append("HOME\r\n")
        }
        return tspl.toByteArray(Charset.forName("GBK"))
    }

    /**
     * Positions paper precisely at the beginning of the next label using gap sensor (HOME).
     */
    fun buildFeedOneLabelCommand(widthMm: Int = 33, heightMm: Int = 15, gapMm: Int = 2): ByteArray {
        val tspl = buildString {
            append("SIZE $widthMm mm,$heightMm mm\r\n")
            append("GAP $gapMm mm,0 mm\r\n")
            append("SET TEAR OFF\r\n")
            append("HOME\r\n")
        }
        return tspl.toByteArray(Charset.forName("GBK"))
    }

    /**
     * Build ESC1 (ESC/POS) label command stream matching OpenLabel configuration for RPP02 printer:
     * - Size: 33x15 mm (203 DPI = 120 dots height max)
     * - Paper type: Gap
     * - Line spacing: ESC 3 2 (2 dots) to eliminate large line gaps
     * - Barcode: Height 30 dots, auto module width
     * - Feeds to gap using GS FF (0x1D 0x0C) so it stops exactly at 1 label without skipping 1.5 labels!
     */
    fun buildEscPosLabel(
        storeName: String = "",
        itemName: String,
        barcodeValue: String,
        sku: String = "",
        priceFormatted: String,
        copies: Int = 1,
        barcodeHeightDots: Int = 30
    ): ByteArray {
        val displaySku = if (sku.isNotBlank()) sku else barcodeValue
        val cleanName = itemName.replace("\r", "").replace("\n", "").trim()
        val truncatedName = if (cleanName.length > 20) cleanName.take(19) + "…" else cleanName
        val cleanSku = displaySku.replace("\r", "").replace("\n", "").trim()
        val cleanPrice = priceFormatted.replace("\r", "").replace("\n", "").trim()
        val cleanBarcode = barcodeValue.filter { it.code in 32..126 }.ifBlank { cleanSku }

        val out = ByteArrayOutputStream()
        for (i in 1..copies) {
            // 1. Reset printer (ESC @)
            out.write(initPrinter())

            // 2. Set ultra-tight line spacing: 2 dots (ESC 3 2) to fit strictly within 15mm (120 dots)
            out.write(byteArrayOf(0x1B, 0x33, 0x02))

            // 3. Center alignment (ESC a 1)
            out.write(byteArrayOf(0x1B, 0x61, 0x01))

            // 4. Nama Barang (Font B: 9x17 dots, Bold)
            out.write(byteArrayOf(0x1B, 0x4D, 0x01)) // Font B
            out.write(byteArrayOf(0x1B, 0x45, 0x01)) // Bold ON
            out.write("$truncatedName\n".toByteArray(Charset.forName("GBK")))
            out.write(byteArrayOf(0x1B, 0x45, 0x00)) // Bold OFF

            // 5. Barcode Scan: Code 128 (GS k 73)
            val bcHeight = barcodeHeightDots.coerceIn(24, 36)
            out.write(byteArrayOf(0x1D, 0x68, bcHeight.toByte())) // Height in dots
            // Width module: use 1 for >= 8 chars to fit within 264 dots (33mm)
            val narrow = if (cleanBarcode.length >= 8) 1 else 2
            out.write(byteArrayOf(0x1D, 0x77, narrow.toByte()))
            out.write(byteArrayOf(0x1D, 0x48, 0))  // HRI = none
            // Code 128 subset B: prefix with {B (0x7B, 0x42)
            val barcodePayload = byteArrayOf(0x7B, 0x42) + cleanBarcode.toByteArray(Charset.forName("US-ASCII"))
            out.write(byteArrayOf(0x1D, 0x6B, 73, barcodePayload.size.toByte()))
            out.write(barcodePayload)
            out.write(0x0A) // Line feed

            // 6. Kode Barcode / SKU (Font B: 9x17 dots, Clear Monospace)
            out.write(byteArrayOf(0x1B, 0x4D, 0x01)) // Font B
            out.write("$cleanSku\n".toByteArray(Charset.forName("GBK")))

            // 7. Harga (Font A: 12x24 dots, Bold, Single height)
            if (cleanPrice.isNotBlank()) {
                out.write(byteArrayOf(0x1B, 0x4D, 0x00)) // Font A
                out.write(byteArrayOf(0x1B, 0x45, 0x01)) // Bold ON
                out.write("$cleanPrice\n".toByteArray(Charset.forName("GBK")))
                out.write(byteArrayOf(0x1B, 0x45, 0x00)) // Bold OFF
            }

            // 8. CRITICAL: GS FF (0x1D 0x0C) -> Feed marked paper to gap!
            // This tells the RPP02 / Rongta printer to feed until the optical sensor detects the gap
            // and stops exactly at 1 label (15mm) at the tear bar!
            out.write(byteArrayOf(0x1D, 0x0C))
        }
        return out.toByteArray()
    }

    /**
     * Feed exactly 1 label to the gap for ESC1 (RPP02) printer using GS FF (0x1D 0x0C).
     */
    fun buildEsc1FeedCommand(): ByteArray {
        return byteArrayOf(0x1D, 0x0C)
    }
}
