package com.example.modules.baretur.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import com.example.modules.baretur.data.model.MasterItem
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.content
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.coroutines.resume

private const val TAG = "VisualSearchEngine"

/**
 * Parameters to adjust search sensitivity, category filters, and active keywords
 */
data class VisualSearchParameters(
    val thresholdPercent: Int = 30, // 20% (Fleksibel), 40% (Seimbang), 70% (Ketat)
    val selectedCategory: String = "Semua",
    val activeKeywords: List<String> = emptyList(),
    val customManualQuery: String = ""
)

data class VisualSearchAnalysis(
    val detectedBarcode: String? = null,
    val detectedProductName: String? = null,
    val detectedCategory: String? = null,
    val detectedKeywords: List<String> = emptyList(),
    val detectedColors: List<String> = emptyList(),
    val detectedOcrTexts: List<String> = emptyList(),
    val detectedModelCodes: List<String> = emptyList(),
    val detectedBrandOrModel: String? = null,
    val isAiAnalyzed: Boolean = false
)

data class VisualMatchResult(
    val item: MasterItem,
    val similarityScore: Int, // 0 - 100
    val matchReasons: List<String>,
    val rawScore: Int = 0
)

object VisualSearchEngine {

    /**
     * Decode and downscale bitmap from Uri safely
     */
    suspend fun loadAndScaleBitmap(context: Context, uri: Uri, maxDimension: Int = 1024): Bitmap? =
        withContext(Dispatchers.IO) {
            try {
                @Suppress("DEPRECATION")
                val original = MediaStore.Images.Media.getBitmap(context.contentResolver, uri) ?: return@withContext null
                scaleBitmapIfNeeded(original, maxDimension)
            } catch (e: Exception) {
                Log.e(TAG, "Error loading bitmap from Uri", e)
                null
            }
        }

    fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int = 1024): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }
        val ratio = width.toFloat() / height.toFloat()
        val targetWidth: Int
        val targetHeight: Int
        if (width > height) {
            targetWidth = maxDimension
            targetHeight = (maxDimension / ratio).toInt().coerceAtLeast(1)
        } else {
            targetHeight = maxDimension
            targetWidth = (maxDimension * ratio).toInt().coerceAtLeast(1)
        }
        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    /**
     * Detect barcode on the captured image using ML Kit
     */
    suspend fun detectBarcodeOnBitmap(bitmap: Bitmap): String? =
        suspendCancellableCoroutine { continuation ->
            try {
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                val scanner = BarcodeScanning.getClient()
                scanner.process(inputImage)
                    .addOnSuccessListener { barcodes ->
                        val code = barcodes.firstOrNull()?.rawValue?.trim()
                        continuation.resume(if (code.isNullOrBlank()) null else code)
                    }
                    .addOnFailureListener {
                        continuation.resume(null)
                    }
            } catch (e: Exception) {
                Log.w(TAG, "MLKit barcode scan error: ${e.message}")
                continuation.resume(null)
            }
        }

    /**
     * On-Device Optical Character Recognition (OCR) using ML Kit Text Recognition
     * Reads packaging markings, model codes (e.g. 17538, DT 1551, 10461, 0012, 1911, B BAG, Little Bands)
     */
    suspend fun detectTextWithOcr(bitmap: Bitmap): List<String> =
        suspendCancellableCoroutine { continuation ->
            try {
                val inputImage = InputImage.fromBitmap(bitmap, 0)
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                recognizer.process(inputImage)
                    .addOnSuccessListener { visionText ->
                        val lines = mutableListOf<String>()
                        for (block in visionText.textBlocks) {
                            for (line in block.lines) {
                                val clean = line.text.trim()
                                if (clean.isNotBlank() && clean.length >= 2) {
                                    lines.add(clean)
                                }
                            }
                        }
                        continuation.resume(lines)
                    }
                    .addOnFailureListener {
                        continuation.resume(emptyList())
                    }
            } catch (e: Exception) {
                Log.w(TAG, "ML Kit OCR error: ${e.message}")
                continuation.resume(emptyList())
            }
        }

    /**
     * Extract supplier product model codes (e.g. 17538, 1551, 10461, 0012, 1166, B BAG, DT 1551)
     * Filters out price tags (e.g. 12.000, 24.500, 9.075, Rp...) and dimensions (e.g. 11", 12CM).
     */
    fun extractModelAndProductCodes(ocrTexts: Collection<String>): List<String> {
        val codes = mutableSetOf<String>()
        val digitRegex = Regex("""\b\d{3,8}\b""")
        val alphaNumRegex = Regex("""(?i)\b([a-z]{1,4})[-/\s]?(\d{3,8})\b""")
        val brandCodeRegex = Regex("""(?i)\b(b\s?bag|dt\s?1551|pr-?\d+|glock|sni)\b""")

        for (raw in ocrTexts) {
            val lower = raw.trim().lowercase()
            // Ignore price lines or quantity lines
            if (lower.contains("rp") || lower.contains("/pcs") || lower.contains("qty:") ||
                lower.contains(".000") || lower.contains(",000") || lower.contains(".500") || lower.contains(".075")
            ) {
                // Check if there is still a model prefix like "DT 1551" on the same line
                val m = alphaNumRegex.find(raw)
                if (m != null && !m.value.lowercase().contains("rp")) {
                    codes.add(m.groupValues[2])
                    codes.add("${m.groupValues[1]}${m.groupValues[2]}".lowercase())
                }
                continue
            }

            // Extract alphanumeric pattern like Pr-17538, DT 1551, MS-1551
            val alphaMatches = alphaNumRegex.findAll(raw)
            for (m in alphaMatches) {
                val prefix = m.groupValues[1].lowercase()
                val digits = m.groupValues[2]
                if (digits.length >= 3) {
                    codes.add(digits)
                    codes.add("$prefix$digits")
                    codes.add("$prefix-$digits")
                }
            }

            // Extract pure digits of length 3 to 7 (e.g. 10461, 17538, 1551, 0012)
            val digitMatches = digitRegex.findAll(raw)
            for (m in digitMatches) {
                val d = m.value
                // Exclude obvious price endings (e.g. 000) or round year 2026
                if (d != "000" && d != "500" && d != "2024" && d != "2025" && d != "2026") {
                    codes.add(d)
                }
            }

            // Extract specific brand marks
            val brandMatches = brandCodeRegex.findAll(raw)
            for (m in brandMatches) {
                codes.add(m.value.lowercase())
            }
        }
        return codes.filter { it.length >= 3 }.distinct()
    }

    /**
     * Extract dominant colors from physical product image using HSV color space sampling
     */
    fun extractDominantColors(bitmap: Bitmap): List<String> {
        val colorsDetected = mutableMapOf<String, Int>()
        val sampleGrid = 20
        val stepX = (bitmap.width / sampleGrid).coerceAtLeast(1)
        val stepY = (bitmap.height / sampleGrid).coerceAtLeast(1)

        val startX = (bitmap.width * 0.15).toInt()
        val endX = (bitmap.width * 0.85).toInt()
        val startY = (bitmap.height * 0.15).toInt()
        val endY = (bitmap.height * 0.85).toInt()

        val hsv = FloatArray(3)
        for (y in startY until endY step stepY) {
            for (x in startX until endX step stepX) {
                val pixel = bitmap.getPixel(x, y)
                AndroidColor.colorToHSV(pixel, hsv)
                val hue = hsv[0]
                val sat = hsv[1]
                val value = hsv[2]

                val colorName = when {
                    value < 0.18f -> "hitam"
                    sat < 0.15f && value > 0.82f -> "putih"
                    sat < 0.15f -> "abu-abu"
                    hue in 0f..18f || hue in 345f..360f -> "merah"
                    hue in 18f..45f -> if (value < 0.5f && sat > 0.3f) "cokelat" else "oranye"
                    hue in 45f..70f -> "kuning"
                    hue in 70f..165f -> "hijau"
                    hue in 165f..260f -> "biru"
                    hue in 260f..310f -> "ungu"
                    hue in 310f..345f -> "pink"
                    else -> null
                }

                if (colorName != null) {
                    colorsDetected[colorName] = (colorsDetected[colorName] ?: 0) + 1
                }
            }
        }

        val totalSamples = colorsDetected.values.sum().coerceAtLeast(1)
        return colorsDetected.entries
            .filter { (it.value.toFloat() / totalSamples) >= 0.08f }
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }
    }

    /**
     * Retail Bilingual Synonym Expander:
     * Handles specific retail catalog conventions in Idola Mart / Idolaku:
     * - "Rsl" <-> "Ransel" <-> "Backpack" <-> "Tas Sekolah"
     * - "Preety" <-> "Pretty" <-> "Doll" <-> "Boneka"
     * - "Frozen" / "Pony" <-> "Karakter" <-> "Anak" <-> "TK" <-> "Ce"
     * - "B Bag" <-> "Bbag" <-> "ABG" <-> "Polos"
     * - "Gitar" <-> "Guitar" <-> "Little Band" <-> "Little Bands"
     * - "Police Gun" <-> "Pistol" <-> "Tactics" <-> "Weapon" <-> "Water Gun"
     */
    fun expandRetailSynonyms(rawTerms: Collection<String>): Set<String> {
        val expanded = mutableSetOf<String>()
        val combinedRaw = rawTerms.joinToString(" ").lowercase()

        for (term in rawTerms) {
            val t = term.trim().lowercase()
            if (t.isNotBlank()) expanded.add(t)
        }

        // 1. Water gun & Police / Tactics / Gun / Pistol
        if (combinedRaw.contains("water") || combinedRaw.contains("gun") || combinedRaw.contains("pistol") ||
            combinedRaw.contains("tembak") || combinedRaw.contains("1911") || combinedRaw.contains("glock") ||
            combinedRaw.contains("cal.45") || combinedRaw.contains("ops") || combinedRaw.contains("watergun")
        ) {
            expanded.addAll(listOf("water gun", "watergun", "glock", "pistol air", "tembakan air", "gun", "pistol", "tembakan", "1911", "toy gun", "air gun"))
        }

        if (combinedRaw.contains("police") || combinedRaw.contains("polisi") || combinedRaw.contains("tactics") ||
            combinedRaw.contains("weapon") || combinedRaw.contains("borgol") || combinedRaw.contains("1551") ||
            combinedRaw.contains("dt 1551") || combinedRaw.contains("sjt")
        ) {
            expanded.addAll(listOf("police", "polisi", "gun set", "police gun", "tactics", "weapon", "pistol", "gun", "1551"))
        }

        // 2. Boneka / Doll / Barbie / Pretty / Preety
        if (combinedRaw.contains("doll") || combinedRaw.contains("boneka") || combinedRaw.contains("pretty") ||
            combinedRaw.contains("preety") || combinedRaw.contains("barbie") || combinedRaw.contains("17538") ||
            combinedRaw.contains("gaun") || combinedRaw.contains("dress")
        ) {
            expanded.addAll(listOf("doll", "boneka", "preety", "pretty", "barbie", "pretty doll", "preety doll", "17538", "toys"))
        }

        // 3. Tas Ransel / Backpack / B Bag / Tas Sekolah / Rsl
        if (combinedRaw.contains("tas") || combinedRaw.contains("bag") || combinedRaw.contains("backpack") ||
            combinedRaw.contains("ransel") || combinedRaw.contains("rsl") || combinedRaw.contains("b bag") ||
            combinedRaw.contains("10461") || combinedRaw.contains("1166")
        ) {
            expanded.addAll(listOf("rsl", "ransel", "tas", "bag", "backpack", "tas ransel", "tas sekolah"))
        }

        if (combinedRaw.contains("b bag") || combinedRaw.contains("bbag") || combinedRaw.contains("10461") || combinedRaw.contains("abg")) {
            expanded.addAll(listOf("b bag", "bbag", "10461", "rsl abg", "abg", "polos", "rsl"))
        }

        // 4. Karakter Kartun (Frozen, Pony, Disney, dsb)
        if (combinedRaw.contains("frozen") || combinedRaw.contains("elsa") || combinedRaw.contains("anna") ||
            combinedRaw.contains("pony") || combinedRaw.contains("little pony") || combinedRaw.contains("karakter")
        ) {
            expanded.addAll(listOf("karakter", "frozen", "pony", "anak", "tk", "rsl", "rsl anak", "ce"))
        }

        // 5. Mainan Musik / Gitar / Guitar / Little Bands
        if (combinedRaw.contains("gitar") || combinedRaw.contains("guitar") || combinedRaw.contains("little band") ||
            combinedRaw.contains("little bands") || combinedRaw.contains("musik") || combinedRaw.contains("music")
        ) {
            expanded.addAll(listOf("gitar", "guitar", "little band", "little bands", "musik", "music"))
        }

        // 6. Botol Minum / Tumbler
        if (combinedRaw.contains("botol") || combinedRaw.contains("minum") || combinedRaw.contains("tumbler") ||
            combinedRaw.contains("bottle") || combinedRaw.contains("termos")
        ) {
            expanded.addAll(listOf("tumbler", "botol", "minum", "bottle", "termos", "botol minum"))
        }

        // 7. Tempat Pensil / Pencil Case / Kotak Pensil
        if (combinedRaw.contains("pensil") || combinedRaw.contains("pencil") || combinedRaw.contains("kotak")) {
            expanded.addAll(listOf("pencil case", "kotak pensil", "tempat pensil", "pencil", "pensil"))
        }

        // 8. Mobil / Car / Diecast / RC
        if (combinedRaw.contains("mobil") || combinedRaw.contains("car") || combinedRaw.contains("diecast") ||
            combinedRaw.contains("rc") || combinedRaw.contains("remote")
        ) {
            expanded.addAll(listOf("mobil", "car", "diecast", "remote control", "rc"))
        }

        // 9. Dinosaurus / Dino
        if (combinedRaw.contains("dino") || combinedRaw.contains("jurassic")) {
            expanded.addAll(listOf("dinosaur", "dinosaurus", "dino"))
        }

        return expanded
    }

    /**
     * Multimodal Visual AI Analysis using Gemini 3.8 Flash
     * Instructed with Idola Mart inventory catalog conventions (23.000+ items).
     */
    suspend fun analyzeImageWithAi(bitmap: Bitmap, ocrHints: List<String>): VisualSearchAnalysis? = withContext(Dispatchers.IO) {
        try {
            val app = try {
                com.google.firebase.FirebaseApp.getInstance()
            } catch (e: Exception) {
                null
            }
            if (app == null) {
                Log.w(TAG, "FirebaseApp is not initialized; using on-device OCR and retail synonyms.")
                return@withContext null
            }
            val model = Firebase.ai.generativeModel("gemini-3.8-flash")
            val prompt = """
                Anda adalah AI Visual Search inventori toko retail Idola Mart / Idolaku (katalog berisi 23.000+ barang: mainan, ATK, tas/fancy, aksesoris, perabot).
                Analisis foto produk ini. Perhatikan detail fisik barang, kemasan, nomor seri/model, merk dagang, atau karakter kartun.
                Teks terbaca via OCR: ${ocrHints.joinToString(", ")}.
                
                PANDUAN KHUSUS KATALOG IDOLA MART:
                - Model / Kode Pabrik (SANGAT PENTING): cari nomor kode barang (misal: "17538", "Pr-17538", "1551", "DT 1551", "10461", "0012", "06", dsb). JANGAN masukkan angka harga (seperti Rp 9.075 atau 12.000/pcs) sebagai nomor model!
                - Singkatan umum: "Rsl" = Ransel / Backpack / Tas Sekolah; "TK" = Anak TK; "ABG" = Remaja / Polos; "Ce" = Cewek; "Co" = Cowok; "PC" = Pocket/Pouch; "MB" = Mainan/Merk.
                - Karakter: Sebutkan jika ada karakter (Frozen, My Little Pony, Barbie, Spiderman, dsb).
                - Sinonim bilingual: Database sering menggunakan nama Inggris ("Water Gun", "Police Gun Set", "Doll", "Little Band") atau nama Indonesia ("Pistol Air", "Boneka", "Gitar", "Tas Ransel"). Cantumkan keduanya.
                
                Berikan jawaban HANYA berupa JSON valid dengan format:
                {
                  "nama_produk": "nama produk spesifik, misal: 17538 Preety Doll / 1551 Police Gun Set SJT / 10461 Rsl ABG Polos B Bag / 06 Gitar Little Band",
                  "kategori": "MAINAN atau FASHION atau ATK atau FANCY atau HOUSEHOLD atau BABY",
                  "model_atau_seri": "nomor kode barang, misal: 17538 atau 1551 atau 10461 atau 0012",
                  "kata_kunci_en": ["doll", "pretty", "barbie", "backpack", "police gun", "guitar", "little band"],
                  "kata_kunci_id": ["boneka", "preety", "ransel", "rsl", "pistol polisi", "gitar mainan", "karakter"],
                  "tulisan_terbaca": ["17538", "DT 1551", "10461", "Little Bands", "B BAG"]
                }
            """.trimIndent()

            val response = withTimeout(20_000L) {
                model.generateContent(
                    content {
                        image(bitmap)
                        text(prompt)
                    }
                )
            }

            val text = response.text?.trim()
            if (!text.isNullOrBlank()) {
                val jsonStr = if (text.contains("{") && text.contains("}")) {
                    text.substring(text.indexOf("{"), text.lastIndexOf("}") + 1)
                } else {
                    text
                }

                val json = JSONObject(jsonStr)
                val prodName = json.optString("nama_produk").takeIf { it.isNotBlank() }
                val cat = json.optString("kategori").takeIf { it.isNotBlank() }
                val modelSeries = json.optString("model_atau_seri").takeIf { it.isNotBlank() }

                val kwList = mutableListOf<String>()
                val enArray = json.optJSONArray("kata_kunci_en")
                if (enArray != null) {
                    for (i in 0 until enArray.length()) {
                        val k = enArray.optString(i).trim().lowercase()
                        if (k.isNotBlank()) kwList.add(k)
                    }
                }
                val idArray = json.optJSONArray("kata_kunci_id")
                if (idArray != null) {
                    for (i in 0 until idArray.length()) {
                        val k = idArray.optString(i).trim().lowercase()
                        if (k.isNotBlank()) kwList.add(k)
                    }
                }

                val ocrTexts = mutableListOf<String>()
                val textArray = json.optJSONArray("tulisan_terbaca")
                if (textArray != null) {
                    for (i in 0 until textArray.length()) {
                        val t = textArray.optString(i).trim()
                        if (t.isNotBlank()) ocrTexts.add(t)
                    }
                }

                val extractedCodes = extractModelAndProductCodes(ocrTexts + ocrHints + listOfNotNull(modelSeries))

                return@withContext VisualSearchAnalysis(
                    detectedProductName = prodName,
                    detectedCategory = cat,
                    detectedKeywords = kwList.distinct(),
                    detectedOcrTexts = (ocrTexts + ocrHints).distinct(),
                    detectedModelCodes = extractedCodes,
                    detectedBrandOrModel = modelSeries,
                    isAiAnalyzed = true
                )
            }
            null
        } catch (e: Exception) {
            Log.w(TAG, "Gemini multimodal inference error: ${e.message}")
            null
        }
    }

    /**
     * Compute visual similarity ranking against MasterBarang catalog
     * Takes custom parameters (sensitivity threshold, category filter, active editable keywords).
     */
    suspend fun rankVisualMatchesWithParams(
        analysis: VisualSearchAnalysis,
        masterItems: List<MasterItem>,
        params: VisualSearchParameters
    ): List<VisualMatchResult> = withContext(Dispatchers.Default) {
        val barcode = analysis.detectedBarcode?.trim()?.lowercase()
        val customQuery = params.customManualQuery.trim().lowercase()

        // Combine keywords from active params, AI analysis, OCR lines, and synonym expansion
        val baseKeywords = if (params.activeKeywords.isNotEmpty()) {
            params.activeKeywords
        } else {
            analysis.detectedKeywords
        }

        // Extract model codes from OCR texts and detected products
        val modelCodes = (analysis.detectedModelCodes + extractModelAndProductCodes(
            analysis.detectedOcrTexts + listOfNotNull(analysis.detectedBrandOrModel, analysis.detectedProductName)
        )).map { it.trim().lowercase() }.filter { it.length >= 3 }.distinct()

        // Expand bilingual synonyms
        val allKeywords = expandRetailSynonyms(
            baseKeywords +
                analysis.detectedOcrTexts +
                listOfNotNull(analysis.detectedProductName, analysis.detectedBrandOrModel)
        ).map { it.trim().lowercase() }.filter { it.length >= 2 }.toSet()

        val categoryTarget = if (params.selectedCategory != "Semua") {
            params.selectedCategory.trim().uppercase()
        } else {
            analysis.detectedCategory?.trim()?.uppercase()
        }

        val colors = analysis.detectedColors.map { it.trim().lowercase() }.toSet()
        val customWords = if (customQuery.isNotBlank()) {
            customQuery.split(" ").map { it.trim() }.filter { it.length >= 2 }
        } else emptyList()

        val cleanOcrList = analysis.detectedOcrTexts
            .map { it.lowercase().trim() }
            .filter { it.length >= 3 }

        val highPriorityPhrases = listOf(
            "little band", "little bands", "b bag", "bbag",
            "preety doll", "pretty doll", "police gun", "gun set",
            "water gun", "watergun", "pistol air", "tembakan air",
            "rsl anak", "rsl abg", "anak tk", "glock", "1911", "bubble gun"
        ).filter { phrase -> allKeywords.any { it.contains(phrase) || phrase.contains(it) } }

        val results = mutableListOf<VisualMatchResult>()

        for (item in masterItems) {
            var score = 0
            val reasons = mutableListOf<String>()

            val itemSku = item.sku.trim().lowercase()
            val itemBarcode = item.barcode.trim().lowercase()
            val itemName = item.nama.trim().lowercase()
            val itemCat = item.kategori.trim().uppercase()
            val itemSubcat = item.subkategori.trim().uppercase()

            // Filter out if user selected a strict category and item doesn't match
            if (params.selectedCategory != "Semua" && !itemCat.contains(categoryTarget.orEmpty())) {
                continue
            }

            // 1. Exact Barcode Match
            if (!barcode.isNullOrBlank() && (itemBarcode == barcode || itemSku == barcode)) {
                score += 150
                reasons.add("Barcode Fisik Cocok: $barcode")
            }

            // 2. Exact Supplier / Model Code Match (Massive priority for retail inventory)
            for (code in modelCodes) {
                if (itemName.startsWith(code) || itemName.startsWith("$code ")) {
                    score += 90
                    reasons.add("Kode Model: ${code.uppercase()}")
                } else if (itemName.contains(" $code ") || itemName.contains(" $code") || itemName.contains("-$code")) {
                    score += 85
                    reasons.add("Kode Kemasan: ${code.uppercase()}")
                } else if (itemName.contains(code)) {
                    score += 45
                    reasons.add("No Seri: ${code.uppercase()}")
                }
            }

            // 3. User Manual Query Match
            if (customWords.isNotEmpty()) {
                for (w in customWords) {
                    if (itemName.contains(w) || itemSku.contains(w) || itemBarcode.contains(w)) {
                        score += 60
                        reasons.add("Cocok Filter: $w")
                    }
                }
            }

            // 4. Multi-word phrase matching
            for (phrase in highPriorityPhrases) {
                if (itemName.contains(phrase)) {
                    score += 65
                    reasons.add("Model: ${phrase.uppercase()}")
                }
            }

            // 5. Token & Keyword matches in product name
            for (kw in allKeywords) {
                if (itemName.contains(kw)) {
                    score += 20
                    if (reasons.size < 4 && !reasons.any { it.contains(kw, ignoreCase = true) }) {
                        reasons.add("Kata: ${kw.uppercase()}")
                    }
                }
            }

            // 6. OCR Text Matches
            for (cleanOcr in cleanOcrList) {
                if (itemName.contains(cleanOcr) && !reasons.any { it.contains(cleanOcr, ignoreCase = true) }) {
                    score += 35
                    reasons.add("Teks Kemasan: $cleanOcr")
                }
            }

            // 7. Category Match
            if (!categoryTarget.isNullOrBlank() && (itemCat.contains(categoryTarget) || itemSubcat.contains(categoryTarget))) {
                score += 15
                if (!reasons.any { it.startsWith("Kategori") }) {
                    reasons.add("Kategori: $categoryTarget")
                }
            }

            // 8. Dominant Color Match
            for (c in colors) {
                if (itemName.contains(c)) {
                    score += 10
                    reasons.add("Warna: ${c.uppercase()}")
                    break
                }
            }

            if (score > 0) {
                val normalizedPercent = when {
                    score >= 120 -> 99
                    score >= 90 -> 95
                    score >= 70 -> 88
                    score >= 50 -> 78
                    score >= 35 -> 65
                    score >= 20 -> 50
                    else -> 30
                }.coerceIn(20, 99)

                if (normalizedPercent >= params.thresholdPercent) {
                    results.add(
                        VisualMatchResult(
                            item = item,
                            similarityScore = normalizedPercent,
                            matchReasons = reasons.distinct(),
                            rawScore = score
                        )
                    )
                }
            }
        }

        // Sort descending by raw score first, then similarity score, then by name
        results.sortedWith(
            compareByDescending<VisualMatchResult> { it.rawScore }
                .thenByDescending { it.similarityScore }
                .thenBy { it.item.nama }
        ).take(40)
    }

    /**
     * Default ranking function
     */
    suspend fun rankVisualMatches(
        analysis: VisualSearchAnalysis,
        masterItems: List<MasterItem>
    ): List<VisualMatchResult> {
        return rankVisualMatchesWithParams(
            analysis = analysis,
            masterItems = masterItems,
            params = VisualSearchParameters(thresholdPercent = 30)
        )
    }
}
