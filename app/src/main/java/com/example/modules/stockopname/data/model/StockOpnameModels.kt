package com.example.modules.stockopname.data.model

data class StockOpname(
    val id: String,
    val tanggal: String,
    val toko: String,
    val timToko: String = "",
    val timIC: String = "",
    val spvArea: String = "Hadir",
    val keteranganSpv: String = "",
    val stokSistem: Long = 0L,
    val stokHitung: Long = 0L,
    val selisih: Long = 0L,
    val checklist: List<String> = List(11) { "" }, // "Ya" or ""
    val lainnya: List<String> = emptyList(),
    val usulan: List<String> = listOf(""),
    val timestamp: String = "",
    val isSynced: Boolean = true
)

object StockOpnameConstants {
    const val GAS_URL = "https://script.google.com/macros/s/AKfycbwORNzPTqtqtYgXNEtBXagtqzzHXcK2TnlgRnrlRrIyzHZVRGOjBp37l5wgvpcDDPQ1Dw/exec"
    
    const val COMPANY_NAME = "PT. IDOLA CAHAYA SEMESTA"
    const val COMPANY_OFFICE = "Jl. Raya Jati Bening No.60A (depan Perumahan Jati Bening Permai)"
    const val COMPANY_CITY = "Jati Bening, Pondok Gede, Bekasi 17412"
    const val COMPANY_CONTACT = "Tlp : (021) 296 808 38 / 296 808 39 / 296 808 40, Fax : 021 - 84 900 387"
    const val COMPANY_EMAIL = "hrd@idolmart.com"
    const val DOC_TITLE = "BERITA ACARA HASIL STOCK OPNAME"

    val CHECKLIST_ITEMS = listOf(
        "Adanya kesalahan dalam melakukan transaksi yang mengakibatkan akurasi data stok pada sistem NetSuite",
        "Adanya dokumen LSPB yang belum di proses sampai dengan complete",
        "Tidak terpenuhi jumlah karyawan toko sesuai standar toko tersebut, sehingga mengakibatkan kurang pengawasan",
        "Kesalahan PI Daily lebihnya input ataupun kurang input",
        "Pelaksanaan PI Daily toko tidak dijalankan sesuai dengan jadwal yang disepakati",
        "Beberapa selisih PI minus ataupun plus di sebabkan oleh DCNI",
        "Selisih plus atau minus di karena kan terdapat double SKU, item kembar",
        "Dokumen Retur belum di completed oleh DC sehingga terjadi selisih sesuai qty dokumen retur",
        "Barang Retur to DC belum diinput system",
        "Mutasi masuk belum bisa diinput karena dari toko pengirim belum membuat dokumen mutasi keluar",
        "Mutasi keluar tidak diinput dokumen di sistem Intransit"
    )

    val DEFAULT_TOKO_LIST = listOf(
        "IDOLMART JATIBENING",
        "IDOLMART KRANGGAN",
        "IDOLMART PONDOK GEDE",
        "IDOLMART RAWAMANGUN",
        "IDOLMART CIBUBUR",
        "IDOLMART GALAXY",
        "IDOLMART HARAPAN INDAH",
        "IDOLMART TAMBUN",
        "IDOLMART CIKARANG",
        "IDOLMART KLENDER"
    )
}
