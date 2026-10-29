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

    val effectiveCategory: String
        get() = when {
            kategori.isNotBlank() && subkategori.isNotBlank() -> "$kategori - $subkategori"
            kategori.isNotBlank() -> kategori
            subkategori.isNotBlank() -> subkategori
            else -> "Umum"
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
            val link = if (imageLink.isNotBlank() && imageLink != "0") imageLink else image_link
            return link.isNotBlank() && link != "0"
        }

    val effectiveImageUrl: String
        get() {
            localAssetPath?.let { return it }
            val link = if (imageLink.isNotBlank() && imageLink != "0") imageLink else image_link
            if (link.isNotBlank() && link != "0") {
                return link.trim()
            }
            val cleanSku = sku.trim()
            return if (cleanSku.isNotBlank()) {
                "https://api.idolmartidolaku.com/apiidolmart/item_image/$cleanSku.jpg"
            } else ""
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
