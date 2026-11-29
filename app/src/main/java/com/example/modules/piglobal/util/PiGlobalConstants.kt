package com.example.modules.piglobal.util

import androidx.compose.ui.graphics.Color
import com.example.modules.piglobal.data.model.SkuMasterItem
import com.example.modules.piglobal.data.model.StoreItem
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

typealias PiConstants = PiGlobalConstants

object PiGlobalConstants {
    const val DEFAULT_MONITORING_URL =
        "https://script.google.com/macros/s/AKfycbyMSf3MB5_3F_OTDaOhQfi-ghVBrboJodJTAnF92EQOejerQ_iSBrUgrdPtUzvL2Y5aeQ/exec"
    const val DEFAULT_IDENTIFIKASI_URL =
        "https://script.google.com/macros/s/AKfycbz4fbxDeQ4xezFsRKwhIAJEgik4VXP7jfM9aXNU_F5mPyNAzd94RTpbJEJy1HsjJwX0yQ/exec"

    // Bundled Master Toko Idolmart
    val DEFAULT_STORES = listOf(
        StoreItem(id = "BOS114", nama = "BOS114 UJUNG ASPAL", spv = "Area 1", status = "AKTIF"),
        StoreItem(id = "BOS138", nama = "BOS138 MUCHTAR TABRANI", spv = "Area 1", status = "AKTIF"),
        StoreItem(id = "BOS130", nama = "BOS130 KRANJI", spv = "Area 2", status = "AKTIF"),
        StoreItem(id = "BOS145", nama = "BOS145 KOTA BARU", spv = "Area 2", status = "AKTIF"),
        StoreItem(id = "BBY01", nama = "BBY01 CAMAN", spv = "Area 3", status = "AKTIF"),
        StoreItem(id = "BOS101", nama = "BOS101 PONDOK GEDE", spv = "Area 1", status = "AKTIF"),
        StoreItem(id = "BOS102", nama = "BOS102 JATIWARINGIN", spv = "Area 1", status = "AKTIF"),
        StoreItem(id = "BOS103", nama = "BOS103 JATIASIH", spv = "Area 1", status = "AKTIF"),
        StoreItem(id = "BOS104", nama = "BOS104 GALAXY", spv = "Area 2", status = "AKTIF"),
        StoreItem(id = "BOS105", nama = "BOS105 BINTARA", spv = "Area 2", status = "AKTIF"),
        StoreItem(id = "BOS106", nama = "BOS106 KRANJI BARAT", spv = "Area 2", status = "AKTIF"),
        StoreItem(id = "BOS107", nama = "BOS107 TAMBUN", spv = "Area 3", status = "AKTIF"),
        StoreItem(id = "BOS108", nama = "BOS108 CIBITUNG", spv = "Area 3", status = "AKTIF"),
        StoreItem(id = "BOS109", nama = "BOS109 CIKARANG", spv = "Area 3", status = "AKTIF"),
        StoreItem(id = "BOS110", nama = "BOS110 RAWAPALONG", spv = "Area 3", status = "AKTIF"),
        StoreItem(id = "BOS115", nama = "BOS115 HARAPAN INDAH", spv = "Area 2", status = "AKTIF"),
        StoreItem(id = "BOS120", nama = "BOS120 BANTAR GEBANG", spv = "Area 3", status = "AKTIF"),
        StoreItem(id = "BOS125", nama = "BOS125 SETU", spv = "Area 3", status = "AKTIF"),
        StoreItem(id = "BOS135", nama = "BOS135 PEKAYON", spv = "Area 2", status = "AKTIF"),
        StoreItem(id = "BOS140", nama = "BOS140 PRAMUKA", spv = "Area 2", status = "AKTIF"),
        StoreItem(id = "BOS150", nama = "BOS150 KARTINI", spv = "Area 2", status = "AKTIF")
    )

    // Bundled Real Master SKU Idolmart
    val DEFAULT_REAL_SKUS = listOf(
        SkuMasterItem(sku = "8017900000093", nama = "0012 Glock Water Gun", harga = 125000L),
        SkuMasterItem(sku = "8021200000005", nama = "17538 Preety Doll 11\"", harga = 24500L),
        SkuMasterItem(sku = "8011700000335", nama = "1551 Police Gun Set SJT", harga = 9100L),
        SkuMasterItem(sku = "8052700000027", nama = "0123 Kotak Pensil Magnet Karakter", harga = 32000L),
        SkuMasterItem(sku = "8053200000008", nama = "10461 Rsl ABG Polos B Bag Co", harga = 89000L),
        SkuMasterItem(sku = "8040000000691", nama = "06 Gitar Little Band Mainan", harga = 12000L),
        SkuMasterItem(sku = "8010000000591", nama = "1100 Water Gun Tembakan Air", harga = 35000L),
        SkuMasterItem(sku = "8010000000263", nama = "010D1/D2 Dinosaur Toy Gun", harga = 45000L),
        SkuMasterItem(sku = "8010000001486", nama = "1062 Pistol Yugi Mainan", harga = 28000L),
        SkuMasterItem(sku = "8020000000616", nama = "0019 Toys 19 Inch Doll", harga = 65000L),
        SkuMasterItem(sku = "8040000000881", nama = "109H-3 Guitar Electronic", harga = 75000L),
        SkuMasterItem(sku = "8053200000013", nama = "10448 Rsl ABG Polos B Bag Co", harga = 89000L),
        SkuMasterItem(sku = "8011100000010", nama = "Mobil Remote Control Monster Truck", harga = 98000L),
        SkuMasterItem(sku = "8011200000020", nama = "Set Masak-Masakan Kitchen Dapur", harga = 52000L),
        SkuMasterItem(sku = "8021500000030", nama = "Boneka Beruang Teddy Bear 40cm", harga = 68000L),
        SkuMasterItem(sku = "8031000000040", nama = "Botol Minum Tritan Bpa Free 650ml", harga = 42000L),
        SkuMasterItem(sku = "8032000000050", nama = "Payung Lipat 3 Otomatis Anti Angin", harga = 48000L),
        SkuMasterItem(sku = "8051000000060", nama = "Buku Tulis Sinar Dunia 58 Lembar (10 Pcs)", harga = 45000L),
        SkuMasterItem(sku = "8051100000070", nama = "Pulpen Gel Standard 0.5 Hitam (Box)", harga = 35000L),
        SkuMasterItem(sku = "8051200000080", nama = "Tempat Pensil Tingkat Hardtop", harga = 29000L),
        SkuMasterItem(sku = "8061000000090", nama = "Jam Tangan Anak Karakter LED", harga = 25000L),
        SkuMasterItem(sku = "8071000000100", nama = "Celengan Brankas Mini ATM Fingerprint", harga = 85000L),
        SkuMasterItem(sku = "8081000000110", nama = "Lampu Tidur Karakter Silikon Rechargeable", harga = 55000L),
        SkuMasterItem(sku = "8091000000120", nama = "Kipas Angin Mini Portable USB", harga = 38000L)
    )

    val TIM_LIST = listOf("M Zaenal Hakim", "Ihsan Imadudin")

    val PIC_LIST = listOf(
        "M Zaenal Hakim",
        "Ihsan Imadudin",
        "Ikhfan Setiawan",
        "Egi Mulyana Saputra",
        "Fahriza Ramdhani",
        "Yogik Eidanarko",
        "M Ridwan Hidayatullah",
        "Muhammad Zaini",
        "Rasyid Abdillah",
        "Tri Saputro",
        "Tafdyla khoirul Hakim",
        "Robi Nuryaman",
        "Ahmad Safril",
        "Yayan Mardiyansyah",
        "Rendi Suryanto",
        "Nurul Haqqu"
    )

    val KAT_UMUM = listOf(
        "01-MAINAN COWOK", "02-MAINAN CEWEK", "03-BONEKA BULU", "04-MAINAN GENERAL", "05-TAS SEKOLAH",
        "06-JAM", "07-FANCY - GIFT", "08-STATIONARY_AT", "09-PERALATAN KOSMETIK", "10-JAM DINDING",
        "11-PAYUNG - JAS HUJAN", "12-MAINAN BAYI", "13-STREET WEAR", "14-BATERAI - K. KADO", "15-ELEKTRONIK",
        "16-HELM - ASS. MOTOR", "17-KACAMATA", "18-SOFTLENS - AIR SOFTLENS", "19-PERALATAN DAPUR & KEBERSIHAN",
        "20-PERL. BAYI", "21-BUKU TULIS - SAMPUL", "22-BUKU BACAAN", "23-ALAT MUSIK & OLAHRAGA", "24-ATK",
        "25-PERL. ULTAH", "26-KOSMETIK", "27-PERL. MAKAN", "28-OBRAL", "29-PERL. MUSLIM/PAKAIAN", "30-AKSESORIS",
        "31-CELENGAN", "33-SAMPUL BUKU", "34-BABY CARE", "35-PAKAIAN BABY", "36-STATIONARY 2",
        "38-FOOD & BEVERAGE", "40-HOME CARE", "41-KESEHATAN", "42-SENDAL", "49-FASHION BAG & WALLETS",
        "50-FASHION MUSLIM", "51-PERKAKAS", "86-PERSONAL CARE", "ALL"
    )

    val KAT_BD = listOf(
        "52-BD DIAPERS", "53-BD MOMMY CARE", "54-BD SUSU", "55-BD BABY CARE", "56-BD MAKANAN BAYI",
        "57-BD PAKAIAN BAYI", "58-BD MOMS NEED", "59-BD PERLENGKAPAN BAYI", "60-BD TISSUE", "61-BD MAINAN BAYI",
        "62-BD PAKAIAN ANAK", "63-BD BUKU EDUKASI ANAK", "64-BD MAINAN ANAK", "65-BD SANDAL DAN SEPATU",
        "66-BD BOTOL MINUM ANAK", "67-BD BONEKA BULU", "68-BD FANCY - GIFT", "69-BD HIJAB ANAK",
        "70-BD GIFT WRAPPING", "71-BD BATERAI", "72-BD ALAT RENANG", "73-BD AKSESORIS",
        "76-BD F&B", "77-BD CUCI GUDANG", "ALL"
    )

    val DEFAULT_KRITERIA = listOf(
        "SALAH PENJUALAN",
        "LSPB",
        "KURANG PENGAWASAN",
        "KESALAHAN PI",
        "PI TIDAK BERJALAN",
        "DCNI",
        "DOUBLE SKU",
        "RETUR",
        "MMT",
        "MKT",
        "BARCODE TIDAK SESUAI"
    )

    fun getKriteriaColor(kriteria: String): Color {
        return when (kriteria.uppercase().trim()) {
            "SALAH PENJUALAN" -> Color(0xFF2563EB)
            "LSPB" -> Color(0xFFD97706)
            "KURANG PENGAWASAN" -> Color(0xFFDC2626)
            "KESALAHAN PI" -> Color(0xFF7C3AED)
            "PI TIDAK BERJALAN" -> Color(0xFF475569)
            "DCNI" -> Color(0xFF0891B2)
            "DOUBLE SKU" -> Color(0xFFDB2777)
            "RETUR" -> Color(0xFF059669)
            "MMT" -> Color(0xFF4F46E5)
            "MKT" -> Color(0xFF0D9488)
            "BARCODE TIDAK SESUAI" -> Color(0xFFEA580C)
            else -> Color(0xFF64748B)
        }
    }

    fun isBdStore(id: String, name: String): Boolean {
        if (id.equals("BOS130", ignoreCase = true)) return true
        return name.contains("CAMAN", ignoreCase = true) || name.contains("BBY01", ignoreCase = true)
    }

    private val idSymbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }
    private val decimalFormat = DecimalFormat("#,###", idSymbols)

    fun formatNumber(number: Long): String {
        return decimalFormat.format(number)
    }

    fun formatRupiah(amount: Long): String {
        val formatted = decimalFormat.format(kotlin.math.abs(amount))
        return if (amount < 0) "-Rp $formatted" else "Rp $formatted"
    }

    fun formatSigned(number: Long): String {
        val formatted = decimalFormat.format(number)
        return if (number > 0) "+$formatted" else formatted
    }

    fun formatWithCommas(raw: String): String {
        val digits = raw.filter { it.isDigit() }
        if (digits.isEmpty()) return ""
        val cleaned = if (digits.startsWith("0") && digits.length > 1) digits.trimStart('0') else digits
        val num = cleaned.toLongOrNull() ?: return cleaned
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ','
        }
        return DecimalFormat("#,###", symbols).format(num)
    }

    fun parseRawNumber(formatted: String): Long {
        return formatted.filter { it.isDigit() }.toLongOrNull() ?: 0L
    }

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun nowTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    fun isoToDmy(iso: String): String {
        return try {
            val parts = iso.split("-")
            if (parts.size == 3) "${parts[2]}-${parts[1]}-${parts[0]}" else iso
        } catch (e: Exception) {
            iso
        }
    }

    fun dmyToIso(dmy: String): String {
        return try {
            val parts = dmy.split("-")
            if (parts.size == 3 && parts[0].length <= 2) {
                val day = parts[0].padStart(2, '0')
                val month = parts[1].padStart(2, '0')
                val year = parts[2]
                "$year-$month-$day"
            } else dmy
        } catch (e: Exception) {
            dmy
        }
    }

    fun parseDateTimeMillis(raw: String, fallback: Long = 0L): Long {
        val clean = raw.trim()
        if (clean.isBlank()) return fallback

        val utcFormats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in utcFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }
                sdf.parse(clean)?.let { return it.time }
            } catch (_: Exception) {}
        }

        val localFormats = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss",
            "dd/MM/yyyy HH:mm:ss",
            "dd-MM-yyyy HH:mm:ss",
            "yyyy/MM/dd HH:mm:ss",
            "dd/MM/yyyy HH:mm",
            "dd-MM-yyyy HH:mm",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd",
            "dd-MM-yyyy",
            "dd/MM/yyyy",
            "yyyy/MM/dd"
        )
        for (pattern in localFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.getDefault()).apply {
                    isLenient = false
                }
                sdf.parse(clean)?.let { return it.time }
            } catch (_: Exception) {}
        }
        return fallback
    }

    fun parseDateOnlyMillis(raw: String): Long {
        val clean = raw.trim()
        if (clean.isBlank()) return 0L
        val dateToken = clean.split(" ", "T").firstOrNull().orEmpty()
        return parseDateTimeMillis(dateToken, parseDateTimeMillis(clean, 0L))
    }
}
