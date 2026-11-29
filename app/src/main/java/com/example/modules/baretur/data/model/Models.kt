package com.example.modules.baretur.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MasterItem(
    @Json(name = "sku") val sku: String = "",
    @Json(name = "barcode") val barcode: String = "",
    @Json(name = "nama") val nama: String = "",
    @Json(name = "harga") val harga: Long = 0L,
    @Json(name = "imageLink") val imageLink: String = "",
    @Json(name = "image_link") val image_link: String = "",
    @Json(name = "kategori") val kategori: String = "",
    @Json(name = "subkategori") val subkategori: String = ""
) {
    val effectiveBarcode: String
        get() = if (barcode.isNotBlank()) barcode.trim() else sku.trim()

    val inferredCategory: String
        get() {
            if (kategori.isNotBlank()) return kategori.trim()
            val cleanSku = sku.trim()
            val lowerName = nama.lowercase()

            // 1. Keyword overrides based on specific product names
            when {
                lowerName.contains("boneka") || lowerName.contains("teddy") || lowerName.contains("plush") -> return "03-BONEKA BULU"
                lowerName.contains("g/ kunci") || lowerName.contains("g/kunci") || lowerName.contains("gantungan kunci") ||
                        lowerName.contains("keychain") || lowerName.contains("bando") || lowerName.contains("jepit") ||
                        lowerName.contains("jedai") || lowerName.contains("ikat rambut") || lowerName.contains("karet rambut") -> return "30-AKSESORIS"
                lowerName.contains("celengan") -> return "31-CELENGAN"
                lowerName.contains("payung") || lowerName.contains("jas hujan") -> return "11-PAYUNG - JAS HUJAN"
                lowerName.contains("botol") || lowerName.contains("tumbler") || lowerName.contains("kotak makan") || lowerName.contains("lunch box") -> return "27-PERL. MAKAN"
                lowerName.contains("jam tangan") || lowerName.contains("watch") -> return "06-JAM"
                lowerName.contains("jam dinding") -> return "10-JAM DINDING"
                lowerName.contains("buku tulis") || lowerName.contains("sidu") || lowerName.contains("sinar dunia") -> return "21-BUKU TULIS - SAMPUL"
                lowerName.contains("tas ") || lowerName.contains("rsl ") || lowerName.contains("ransel") || lowerName.contains("backpack") -> return "05-TAS SEKOLAH"
                lowerName.contains("sendal") || lowerName.contains("sandal") || lowerName.contains("sepatu") -> return "42-SENDAL"
            }

            // 2. Department prefix from SKU
            return when {
                cleanSku.startsWith("801") -> {
                    if (lowerName.contains("doll") || lowerName.contains("barbie") || lowerName.contains("masak") || lowerName.contains("kitchen")) "02-MAINAN CEWEK"
                    else "01-MAINAN COWOK"
                }
                cleanSku.startsWith("802") -> {
                    if (lowerName.contains("boneka") || lowerName.contains("bear") || lowerName.contains("teddy") || lowerName.contains("plush")) "03-BONEKA BULU"
                    else "02-MAINAN CEWEK"
                }
                cleanSku.startsWith("803") -> {
                    if (lowerName.contains("payung") || lowerName.contains("jas hujan")) "11-PAYUNG - JAS HUJAN"
                    else "27-PERL. MAKAN"
                }
                cleanSku.startsWith("804") -> {
                    if (lowerName.contains("gitar") || lowerName.contains("musik") || lowerName.contains("music") || lowerName.contains("raket") || lowerName.contains("bola")) "23-ALAT MUSIK & OLAHRAGA"
                    else "04-MAINAN GENERAL"
                }
                cleanSku.startsWith("805") -> {
                    if (lowerName.contains("tas") || lowerName.contains("rsl") || lowerName.contains("ransel") || lowerName.contains("bag")) "05-TAS SEKOLAH"
                    else if (lowerName.contains("buku")) "21-BUKU TULIS - SAMPUL"
                    else "24-ATK"
                }
                cleanSku.startsWith("806") -> "06-JAM"
                cleanSku.startsWith("807") -> {
                    if (lowerName.contains("celengan")) "31-CELENGAN" else "07-FANCY - GIFT"
                }
                cleanSku.startsWith("808") || cleanSku.startsWith("809") -> "15-ELEKTRONIK"
                cleanSku.startsWith("810") || cleanSku.startsWith("811") -> "19-PERALATAN DAPUR & KEBERSIHAN"
                cleanSku.startsWith("812") || cleanSku.startsWith("813") -> "13-STREET WEAR"
                cleanSku.startsWith("814") -> "14-BATERAI - K. KADO"
                cleanSku.startsWith("816") -> "16-HELM - ASS. MOTOR"
                cleanSku.startsWith("817") -> "17-KACAMATA"
                cleanSku.startsWith("820") -> "20-PERL. BAYI"
                cleanSku.startsWith("825") -> "25-PERL. ULTAH"
                cleanSku.startsWith("826") -> "26-KOSMETIK"
                cleanSku.startsWith("830") -> "30-AKSESORIS"
                cleanSku.startsWith("842") -> "42-SENDAL"
                cleanSku.startsWith("850") -> "50-FASHION MUSLIM"
                cleanSku.startsWith("851") -> "51-PERKAKAS"
                cleanSku.startsWith("886") -> "86-PERSONAL CARE"
                else -> "04-MAINAN GENERAL"
            }
        }

    val effectiveCategory: String
        get() = when {
            kategori.isNotBlank() && subkategori.isNotBlank() -> "$kategori - $subkategori"
            kategori.isNotBlank() -> kategori
            subkategori.isNotBlank() -> subkategori
            else -> inferredCategory
        }

    fun matchesCategory(selectedCategory: String): Boolean {
        if (selectedCategory.isBlank() || selectedCategory == "Semua" || selectedCategory == "ALL") return true

        // 1. Jika data memiliki kategori resmi dari spreadsheet, cocokkan langsung (cepat & akurat)
        if (kategori.isNotBlank()) {
            if (kategori.equals(selectedCategory, ignoreCase = true)) return true
            val catCode = selectedCategory.takeWhile { it.isDigit() }
            if (catCode.isNotBlank() && kategori.startsWith(catCode)) return true
            return kategori.contains(selectedCategory, ignoreCase = true) || selectedCategory.contains(kategori, ignoreCase = true)
        }

        // 2. Fallback hanya jika kategori di spreadsheet kosong
        val inferred = inferredCategory
        if (inferred.equals(selectedCategory, ignoreCase = true)) return true
        val catCode = selectedCategory.takeWhile { it.isDigit() }
        if (catCode.isNotBlank() && inferred.startsWith(catCode)) return true
        return inferred.contains(selectedCategory, ignoreCase = true) || selectedCategory.contains(inferred, ignoreCase = true)
    }

    val cleanImageLink: String
        get() {
            val link = when {
                imageLink.isNotBlank() && imageLink != "0" && imageLink != "-" && !imageLink.equals("null", ignoreCase = true) -> imageLink.trim()
                image_link.isNotBlank() && image_link != "0" && image_link != "-" && !image_link.equals("null", ignoreCase = true) -> image_link.trim()
                else -> ""
            }
            return link
        }

    val localAssetPath: String?
        get() {
            val cleanSku = sku.trim()
            return when (cleanSku) {
                "8017900000093" -> "file:///android_asset/product_images/8017900000093.png"
                "8021200000005" -> "file:///android_asset/product_images/8021200000005.jpg"
                "8011700000335" -> "file:///android_asset/product_images/8011700000335.jpg"
                "8052700000027" -> "file:///android_asset/product_images/8052700000027.jpg"
                "8053200000008" -> "file:///android_asset/product_images/8053200000008.jpg"
                "8040000000691" -> "file:///android_asset/product_images/8040000000691.jpg"
                else -> null
            }
        }

    val hasPhoto: Boolean
        get() {
            if (localAssetPath != null) return true
            val link = cleanImageLink
            if (link.isNotBlank() && (link.startsWith("http://") || link.startsWith("https://") || link.startsWith("file://"))) return true
            if (imageLink == "0" || image_link == "0") return false
            return com.example.modules.baretur.util.PhotoStatusTracker.isKnownHasPhoto(sku)
        }

    val effectiveImageUrl: String
        get() {
            localAssetPath?.let { return it }
            val link = cleanImageLink
            if (link.isNotBlank() && (link.startsWith("http://") || link.startsWith("https://") || link.startsWith("file://"))) {
                return link
            }
            if (imageLink == "0" || image_link == "0") return ""
            val cleanSku = sku.trim()
            if (cleanSku.isNotBlank() && !com.example.modules.baretur.util.PhotoStatusTracker.isKnownNoPhoto(cleanSku)) {
                return "https://api.idolmartidolaku.com/apiidolmart/item_image/$cleanSku.jpg"
            }
            return ""
        }
}

@JsonClass(generateAdapter = true)
data class MasterToko(
    @Json(name = "nama") val nama: String = "",
    @Json(name = "kode") val kode: String = ""
)

@JsonClass(generateAdapter = true)
data class BarangReturItem(
    @Json(name = "sku") val sku: String = "",
    @Json(name = "barcode") val barcode: String = "",
    @Json(name = "nama") val nama: String = "",
    @Json(name = "qty") val qty: Int = 1,
    @Json(name = "harga") val harga: Long = 0L,
    @Json(name = "alasan") val alasan: String = "Rusak/Mati"
) {
    val totalNilai: Long get() = qty.toLong() * harga
}

@JsonClass(generateAdapter = true)
data class BaPayload(
    @Json(name = "nomor") val nomor: String = "",
    @Json(name = "tanggal") val tanggal: String = "",
    @Json(name = "toko") val toko: String = "",
    @Json(name = "kodeToko") val kodeToko: String = "",
    @Json(name = "pic") val pic: String = "",
    @Json(name = "barang") val barang: List<BarangReturItem> = emptyList(),
    @Json(name = "batas") val batas: String = "",
    @Json(name = "picRetur") val picRetur: String = "",
    @Json(name = "realisasi") val realisasi: String = "",
    @Json(name = "bukti") val bukti: String = "",
    @Json(name = "status") val status: String = "Belum Diproses",
    @Json(name = "catatan") val catatan: String = "",
    @Json(name = "dibuatDi") val dibuatDi: String = "Bekasi",
    @Json(name = "tanggalBuat") val tanggalBuat: String = "",
    @Json(name = "kirimEmail") val kirimEmail: Boolean = false,
    @Json(name = "emailTujuan") val emailTujuan: String = ""
)

@JsonClass(generateAdapter = true)
data class UpdateStatusPayload(
    @Json(name = "action") val action: String = "update",
    @Json(name = "nomor") val nomor: String = "",
    @Json(name = "realisasi") val realisasi: String = "",
    @Json(name = "bukti") val bukti: String = "",
    @Json(name = "status") val status: String = "Belum Diproses"
)

@JsonClass(generateAdapter = true)
data class BaListItem(
    @Json(name = "nomor") val nomor: String = "",
    @Json(name = "tanggal") val tanggal: String = "",
    @Json(name = "toko") val toko: String = "",
    @Json(name = "totalQty") val totalQty: Int = 0,
    @Json(name = "totalNilai") val totalNilai: Long? = 0L,
    @Json(name = "status") val status: String = "Belum Diproses",
    @Json(name = "realisasi") val realisasi: String = "",
    @Json(name = "bukti") val bukti: String = ""
)

@JsonClass(generateAdapter = true)
data class BaDetailItem(
    @Json(name = "sku") val sku: String = "",
    @Json(name = "barcode") val barcode: String = "",
    @Json(name = "nama") val nama: String = "",
    @Json(name = "qty") val qty: Int = 0,
    @Json(name = "harga") val harga: Long? = 0L,
    @Json(name = "alasan") val alasan: String = ""
)

@JsonClass(generateAdapter = true)
data class ApiResponse<T>(
    @Json(name = "status") val status: String = "ok",
    @Json(name = "message") val message: String? = null,
    @Json(name = "nomor") val nomor: String? = null,
    @Json(name = "emailStatus") val emailStatus: String? = null,
    @Json(name = "data") val data: T? = null
)
