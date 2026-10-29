package com.example.modules.pi.data.model

import kotlin.math.roundToInt

object DefaultData {
    val DEFAULT_STORES = listOf(
        StoreInfo("BOS114 UJUNG ASPAL", "BOS114"),
        StoreInfo("BOS138 MUCHTARTABRANI", "BOS138")
    )

    fun createDefaultChecklistSebelum(): List<ChecklistItem> = listOf(
        ChecklistItem(no = "", uraian = "1. POINT-POINT SEBELUM PELAKSANAAN PI", kind = "section"),
        ChecklistItem(no = "1", uraian = "Melakukan breafing pagi bersama tim toko", dueDate = "07.30 sd 07.50", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "2", uraian = "Memastikan dokumen toko sudah tercomplete sebelum PI dimulai", dueDate = "", target = "", realisasi = "", keterangan = "", kind = "section"),
        ChecklistItem(no = "2.1", uraian = "Dokumen Sales Order", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "2.2", uraian = "Dokumen Replenishment (PB)", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "90%", keterangan = "Done"),
        ChecklistItem(no = "2.3", uraian = "Dokumen Alokasi Toko", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "90%", keterangan = "Done"),
        ChecklistItem(no = "2.4", uraian = "Dokumen LSPB ( BKR,BTA,BRP )", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "90%", keterangan = "Done"),
        ChecklistItem(no = "2.5", uraian = "Dokumen MMT (Mutasi masuk toko)", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "90%", keterangan = "Done"),
        ChecklistItem(no = "2.6", uraian = "Dokumen MKT ( Mutasi keluar toko )", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "90%", keterangan = "Done"),
        ChecklistItem(no = "2.7", uraian = "Dokumen retur", dueDate = "07.51 sd 08.30", target = "Tidak ada dokumen pending", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "3", uraian = "Memastikan buku besar toko sudah terisi dengan benar", dueDate = "08.30 sd 09.00", target = "100%", realisasi = "90%", keterangan = "Done"),
        ChecklistItem(no = "4", uraian = "Memastikan tidak ada penjualan yang terpanding dihari sebelumnya", dueDate = "08.30 sd 09.00", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "5", uraian = "Ceklist form persiapan toko sebelum PI global dijalankan", dueDate = "08.30 sd 09.00", target = "100%", realisasi = "100%", keterangan = "Done")
    )

    fun createDefaultChecklistSaat(): List<ChecklistItem> = listOf(
        ChecklistItem(no = "1", uraian = "Memastikan tim PI melakukan scan dengan akurat", dueDate = "08.00 sd selesai", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "2", uraian = "Memastikan tidak ada transaksi movement barang selama PI global berlangsung (MKT,MMT,PB,ALOKASI)", dueDate = "09.00 sd selesai", target = "100%", realisasi = "70%", keterangan = "Done"),
        ChecklistItem(no = "3", uraian = "Membuat header PI perkategori", dueDate = "09.00 sd 10.00", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "4", uraian = "Membuat laporan stok gudang toko vs stok area sales toko (Rp)", dueDate = "09.00 sd 19.00", target = "100%", realisasi = "96%", keterangan = "Rp.23.483.000"),
        ChecklistItem(no = "5", uraian = "Memastikan data hasil scan singkron antara data PDT vs data hasil transfer", dueDate = "09.00 sd 17.00", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "6", uraian = "Memastikan setiap lembar kertas verifikasi ditandatangani oleh kedua belah pihak", dueDate = "Selesai PI", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "7", uraian = "Memastikan display produk setelah di PI dan disusun kembali dengan rapih", dueDate = "Selesai PI", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "8", uraian = "Memastikan data PI update ke intransit sebelum di Approve Spv", dueDate = "Selesai PI", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "9", uraian = "Memastikan barang yang tidak ada label di pisahkan dan ditempel dengan ke", dueDate = "Selesai PI", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "10", uraian = "Memastikan saldo awal sudah di input di Buku Besar Newpos", dueDate = "Selesai PI", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "11", uraian = "Mencetak berita acara PI Global dan ditandatangani oleh ALL tim toko", dueDate = "17.00 sd 18.00", target = "100%", realisasi = "100%", keterangan = "Done"),
        ChecklistItem(no = "12", uraian = "Melakukan breafing penutup PI Global", dueDate = "18.00 sd 19.00", target = "100%", realisasi = "100%", keterangan = "Done")
    )

    fun calculatePercentageFromItems(items: List<ChecklistItem>): String {
        val taskItems = items.filter { it.kind != "section" && it.uraian.isNotBlank() }
        if (taskItems.isEmpty()) return "100%"

        var totalPercent = 0.0
        var validCount = 0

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
                validCount++
            } else {
                if (item.keterangan.contains("done", ignoreCase = true) || item.keterangan.contains("selesai", ignoreCase = true)) {
                    totalPercent += 100.0
                    validCount++
                } else if (raw.isNotBlank()) {
                    totalPercent += 100.0
                    validCount++
                }
            }
        }

        if (validCount == 0) return "100%"
        val avg = totalPercent / validCount
        return "${avg.roundToInt()}%"
    }

    const val DEFAULT_CATATAN = "Dokumen PB tanggal 15 belum diinput di buku besar , karyawan toko masih belum faham dengan flow dan penerimaan barang ( PB ) dengan membuka kode gembok di aplikasi intransit sehingga menyebabkan dokument PB otomatis masuk stok GRtoko. Masih ada dokument RETUR yg tidak di putaran ke buku besar pada tanggal 11/09/2025 , dokument MKT tanggal 7/8/2205 dan 14/09/2025, dokument LSPB tanggal 25/06/2025 dan 1/10/2025."
}
