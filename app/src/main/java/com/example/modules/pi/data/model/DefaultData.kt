package com.example.modules.pi.data.model

import kotlin.math.roundToInt

object DefaultData {
    val DEFAULT_STORES = listOf(
        StoreInfo("BBY01 CAMAN", "BBY01"),
        StoreInfo("BOS101 PONDOK GEDE", "BOS101"),
        StoreInfo("BOS102 JATIWARINGIN", "BOS102"),
        StoreInfo("BOS103 JATIASIH", "BOS103"),
        StoreInfo("BOS104 GALAXY", "BOS104"),
        StoreInfo("BOS105 BINTARA", "BOS105"),
        StoreInfo("BOS106 KRANJI BARAT", "BOS106"),
        StoreInfo("BOS107 TAMBUN", "BOS107"),
        StoreInfo("BOS108 CIBITUNG", "BOS108"),
        StoreInfo("BOS109 CIKARANG", "BOS109"),
        StoreInfo("BOS110 RAWAPALONG", "BOS110"),
        StoreInfo("BOS114 UJUNG ASPAL", "BOS114"),
        StoreInfo("BOS115 HARAPAN INDAH", "BOS115"),
        StoreInfo("BOS120 BANTAR GEBANG", "BOS120"),
        StoreInfo("BOS125 SETU", "BOS125"),
        StoreInfo("BOS130 KRANJI", "BOS130"),
        StoreInfo("BOS135 PEKAYON", "BOS135"),
        StoreInfo("BOS138 MUCHTAR TABRANI", "BOS138"),
        StoreInfo("BOS140 PRAMUKA", "BOS140"),
        StoreInfo("BOS145 KOTA BARU", "BOS145"),
        StoreInfo("BOS150 KARTINI", "BOS150")
    )

    private val STORE_CODE_REGEX = Regex("\\b([A-Z]{2,5}\\d{2,4}[A-Z]?)\\b")
    private val SYNTHETIC_PREFIX_REGEX = Regex("^(?:STORE|TKO)-?\\d+\\s*[-–:]?\\s*", RegexOption.IGNORE_CASE)

    /**
     * Memastikan nama toko selalu lengkap (memuat Kode Toko + Nama Cabang Lengkap)
     * dan tidak terpotong apabila kodeToko dan namaToko dikirim terpisah oleh spreadsheet.
     */
    fun formatCompleteStoreInfo(rawName: String?, rawCode: String? = null): StoreInfo? {
        val cleanName = rawName?.trim()
            ?.replace(SYNTHETIC_PREFIX_REGEX, "")
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
            .orEmpty()
        val cleanCode = rawCode?.trim()?.uppercase()
            ?.takeIf {
                it.isNotBlank() &&
                    !it.startsWith("TKO-") &&
                    !it.startsWith("STORE-") &&
                    it != "TOKO" &&
                    it != "TKO" &&
                    it != "STORE"
            }
            .orEmpty()

        if (cleanName.isBlank() && cleanCode.isBlank()) return null

        val extractedCodeFromName = STORE_CODE_REGEX.find(cleanName.uppercase())?.groupValues?.getOrNull(1).orEmpty()
        val effectiveCode = when {
            cleanCode.isNotBlank() -> cleanCode
            extractedCodeFromName.isNotBlank() -> extractedCodeFromName
            else -> null
        }

        val fullDisplayName = when {
            cleanName.isBlank() -> effectiveCode ?: return null
            effectiveCode.isNullOrBlank() -> cleanName
            cleanName.uppercase().startsWith(effectiveCode) -> cleanName
            cleanName.uppercase().contains(effectiveCode) -> cleanName
            else -> "$effectiveCode $cleanName"
        }

        return StoreInfo(
            namaToko = fullDisplayName.trim(),
            kodeToko = effectiveCode
        )
    }

    /**
     * Menggabungkan daftar toko dari berbagai sumber (Sheets BA Sebelum PI, Jadwal PI, Monitoring PI,
     * BA Retur, dan Default) tanpa duplikat dan selalu memilih nama toko yang paling lengkap.
     */
    fun mergeAndNormalizeStores(vararg lists: List<StoreInfo>): List<StoreInfo> {
        val byKey = linkedMapOf<String, StoreInfo>()

        fun scoreStore(info: StoreInfo): Int {
            var score = info.namaToko.length
            if (!info.kodeToko.isNullOrBlank() && info.namaToko.contains(info.kodeToko, ignoreCase = true)) {
                score += 50
            }
            return score
        }

        lists.forEach { list ->
            list.forEach { item ->
                val normalized = formatCompleteStoreInfo(item.namaToko, item.kodeToko) ?: return@forEach
                val codeKey = normalized.kodeToko?.uppercase()?.trim().orEmpty()
                val nameOnlyKey = normalized.namaToko.uppercase()
                    .replace(Regex("^[A-Z]{2,5}\\d{2,4}[A-Z]?\\s*[-–:]?\\s*"), "")
                    .replace(Regex("[^A-Z0-9]"), "")
                val key = when {
                    codeKey.isNotBlank() -> "CODE:$codeKey"
                    nameOnlyKey.isNotBlank() -> "NAME:$nameOnlyKey"
                    else -> "RAW:${normalized.namaToko.uppercase()}"
                }

                val existing = byKey[key]
                if (existing == null || scoreStore(normalized) > scoreStore(existing)) {
                    byKey[key] = normalized
                }
            }
        }

        // Second pass: if a NAME-only entry matches the branch name of a CODE entry, drop the incomplete one
        val codeEntries = byKey.filterKeys { it.startsWith("CODE:") }.values.toList()
        val finalMap = linkedMapOf<String, StoreInfo>()
        byKey.forEach { (k, v) ->
            if (k.startsWith("NAME:")) {
                val branchNorm = k.removePrefix("NAME:")
                val coveredByCode = codeEntries.any { ce ->
                    val ceBranch = ce.namaToko.uppercase()
                        .replace(Regex("^[A-Z]{2,5}\\d{2,4}[A-Z]?\\s*[-–:]?\\s*"), "")
                        .replace(Regex("[^A-Z0-9]"), "")
                    ceBranch.isNotBlank() && (ceBranch == branchNorm || ceBranch.contains(branchNorm) || branchNorm.contains(ceBranch))
                }
                if (!coveredByCode) {
                    finalMap[k] = v
                }
            } else {
                finalMap[k] = v
            }
        }

        return finalMap.values.sortedBy { it.namaToko.uppercase() }
    }

    fun createDefaultChecklistSebelum(): List<ChecklistItem> = listOf(
        ChecklistItem(no = "", uraian = "1. POINT-POINT SEBELUM PELAKSANAAN PI", kind = "section"),
        ChecklistItem(no = "1", uraian = "Melakukan breafing pagi bersama tim toko", dueDate = "07.30 sd 07.50", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "2", uraian = "Memastikan dokumen toko sudah tercomplete sebelum PI dimulai", dueDate = "", target = "", realisasi = "", keterangan = "", kind = "section"),
        ChecklistItem(no = "2.1", uraian = "Dokumen Sales Order", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "", keterangan = ""),
        ChecklistItem(no = "2.2", uraian = "Dokumen Replenishment (PB)", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "", keterangan = ""),
        ChecklistItem(no = "2.3", uraian = "Dokumen Alokasi Toko", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "", keterangan = ""),
        ChecklistItem(no = "2.4", uraian = "Dokumen LSPB ( BKR,BTA,BRP )", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "", keterangan = ""),
        ChecklistItem(no = "2.5", uraian = "Dokumen MMT (Mutasi masuk toko)", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "", keterangan = ""),
        ChecklistItem(no = "2.6", uraian = "Dokumen MKT ( Mutasi keluar toko )", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "", keterangan = ""),
        ChecklistItem(no = "2.7", uraian = "Dokumen retur", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "", keterangan = ""),
        ChecklistItem(no = "3", uraian = "Memastikan buku besar toko sudah terisi dengan benar", dueDate = "08.30 sd 09.00", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "4", uraian = "Memastikan tidak ada penjualan yang terpanding dihari sebelumnya", dueDate = "08.30 sd 09.00", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "5", uraian = "Ceklist form persiapan toko sebelum PI global dijalankan", dueDate = "08.30 sd 09.00", target = "100%", realisasi = "", keterangan = "")
    )

    fun createDefaultChecklistSaat(): List<ChecklistItem> = listOf(
        ChecklistItem(no = "1", uraian = "Memastikan tim PI melakukan scan dengan akurat", dueDate = "08.00 sd selesai", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "2", uraian = "Memastikan tidak ada transaksi movement barang selama PI global berlangsung (MKT,MMT,PB,ALOKASI)", dueDate = "09.00 sd selesai", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "3", uraian = "Membuat header PI perkategori", dueDate = "09.00 sd 10.00", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "4", uraian = "Membuat laporan stok gudang toko vs stok area sales toko (Rp)", dueDate = "09.00 sd 19.00", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "5", uraian = "Memastikan data hasil scan singkron antara data PDT vs data hasil transfer", dueDate = "09.00 sd 17.00", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "6", uraian = "Memastikan setiap lembar kertas verifikasi ditandatangani oleh kedua belah pihak", dueDate = "Selesai PI", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "7", uraian = "Memastikan display produk setelah di PI dan disusun kembali dengan rapih", dueDate = "Selesai PI", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "8", uraian = "Memastikan data PI update ke intransit sebelum di Approve Spv", dueDate = "Selesai PI", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "9", uraian = "Memastikan barang yang tidak ada label di pisahkan dan ditempel dengan ke", dueDate = "Selesai PI", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "10", uraian = "Memastikan saldo awal sudah di input di Buku Besar Newpos", dueDate = "Selesai PI", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "11", uraian = "Mencetak berita acara PI Global dan ditandatangani oleh ALL tim toko", dueDate = "17.00 sd 18.00", target = "100%", realisasi = "", keterangan = ""),
        ChecklistItem(no = "12", uraian = "Melakukan breafing penutup PI Global", dueDate = "18.00 sd 19.00", target = "100%", realisasi = "", keterangan = "")
    )

    fun calculatePercentageFromItems(items: List<ChecklistItem>): String {
        val taskItems = items.filter { it.kind != "section" && it.uraian.isNotBlank() }
        if (taskItems.isEmpty()) return "0%"

        var totalPercent = 0.0

        for (item in taskItems) {
            val raw = item.realisasi.trim()
            val percentValue: Double? = when {
                raw.contains("%") -> {
                    val digits = raw.replace("%", "").trim().toDoubleOrNull()
                    digits
                }
                raw.equals("done", ignoreCase = true) ||
                raw.equals("selesai", ignoreCase = true) ||
                raw.equals("ya", ignoreCase = true) ||
                raw.equals("ok", ignoreCase = true) -> 100.0
                raw.equals("pending", ignoreCase = true) ||
                raw.equals("belum", ignoreCase = true) ||
                raw.equals("tidak", ignoreCase = true) -> 0.0
                else -> {
                    val num = raw.filter { it.isDigit() || it == '.' || it == ',' }
                        .replace(',', '.')
                        .toDoubleOrNull()
                    if (num != null && num in 0.0..100.0) num else null
                }
            }

            if (percentValue != null) {
                totalPercent += percentValue
            } else if (item.keterangan.equals("done", ignoreCase = true) || item.keterangan.equals("selesai", ignoreCase = true)) {
                totalPercent += 100.0
            } else if (item.keterangan.equals("tidak", ignoreCase = true)) {
                totalPercent += 0.0
            } else if (raw.isNotBlank()) {
                totalPercent += 100.0
            }
        }

        val avg = totalPercent / taskItems.size
        return "${avg.roundToInt()}%"
    }

    const val DEFAULT_CATATAN = "Dokumen PB tanggal 15 belum diinput di buku besar , karyawan toko masih belum faham dengan flow dan penerimaan barang ( PB ) dengan membuka kode gembok di aplikasi intransit sehingga menyebabkan dokument PB otomatis masuk stok GRtoko. Masih ada dokument RETUR yg tidak di putaran ke buku besar pada tanggal 11/09/2025 , dokument MKT tanggal 7/8/2205 dan 14/09/2025, dokument LSPB tanggal 25/06/2025 dan 1/10/2025."
}
