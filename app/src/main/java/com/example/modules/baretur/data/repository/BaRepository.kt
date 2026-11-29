package com.example.modules.baretur.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.modules.barcode.data.BarcodeDatabase
import com.example.modules.barcode.data.Item
import com.example.modules.baretur.data.local.BaDraftEntity
import com.example.modules.baretur.data.local.BaHistoryEntity
import com.example.modules.baretur.data.local.BaReturDatabase
import com.example.modules.baretur.data.local.MasterBarangEntity
import com.example.modules.baretur.data.local.MasterTokoEntity
import com.example.modules.baretur.data.model.BaDetailItem
import com.example.modules.baretur.data.model.BaListItem
import com.example.modules.baretur.data.model.BaPayload
import com.example.modules.baretur.data.model.BarangReturItem
import com.example.modules.baretur.data.model.MasterItem
import com.example.modules.baretur.data.model.MasterToko
import com.example.modules.baretur.data.model.UpdateStatusPayload
import com.example.modules.baretur.data.remote.GasApiService
import com.example.modules.baretur.data.remote.SubmitResult
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class BaRepository(
    private val context: Context,
    private val apiService: GasApiService,
    private val db: BaReturDatabase
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("ba_retur_prefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    init {
        val savedUrl = prefs.getString("gas_url", null)
        val oldUrl = "https://script.google.com/macros/s/AKfycbwORNzPTqtqtYgXNEtBXagtqzzHXcK2TnlgRnrlRrIyzHZVRGOjBp37l5wgvpcDDPQ1Dw/exec"
        if (!savedUrl.isNullOrBlank() && savedUrl != oldUrl) {
            apiService.updateUrl(savedUrl)
        } else {
            apiService.updateUrl(GasApiService.DEFAULT_URL)
            prefs.edit().putString("gas_url", GasApiService.DEFAULT_URL).apply()
        }
    }

    fun getGasUrl(): String = apiService.getUrl()

    fun setGasUrl(url: String) {
        val cleanUrl = url.trim()
        prefs.edit().putString("gas_url", cleanUrl).apply()
        apiService.updateUrl(cleanUrl)
    }

    fun getLastEmail(): String = prefs.getString("last_email", "").orEmpty()

    fun setLastEmail(email: String) {
        prefs.edit().putString("last_email", email.trim()).apply()
    }

    // --- Master Data ---
    suspend fun ensureDefaultMasterData() {
        try {
            if (db.masterBarangDao().getCount() == 0) {
                val defaultItems = listOf(
                    MasterBarangEntity(sku = "8017900000093", barcode = "8017900000093", nama = "0012 Glock Water Gun", harga = 125000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8017900000093.jpg", kategori = "01-MAINAN COWOK"),
                    MasterBarangEntity(sku = "8021200000005", barcode = "8021200000005", nama = "17538 Preety Doll 11\"", harga = 24500L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8021200000005.jpg", kategori = "03-BONEKA BULU"),
                    MasterBarangEntity(sku = "8011700000335", barcode = "8011700000335", nama = "1551 Police Gun Set SJT", harga = 9100L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8011700000335.jpg", kategori = "01-MAINAN COWOK"),
                    MasterBarangEntity(sku = "8052700000027", barcode = "8052700000027", nama = "0123 Kotak Pensil Magnet Karakter", harga = 32000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8052700000027.jpg", kategori = "24-ATK"),
                    MasterBarangEntity(sku = "8053200000008", barcode = "8053200000008", nama = "10461 Rsl ABG Polos B Bag Co", harga = 89000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8053200000008.jpg", kategori = "05-TAS SEKOLAH"),
                    MasterBarangEntity(sku = "8040000000691", barcode = "8040000000691", nama = "06 Gitar Little Band Mainan", harga = 12000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8040000000691.jpg", kategori = "23-ALAT MUSIK & OLAHRAGA"),
                    MasterBarangEntity(sku = "8010000000591", barcode = "8010000000591", nama = "1100 Water Gun Tembakan Air", harga = 35000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8010000000591.jpg", kategori = "01-MAINAN COWOK"),
                    MasterBarangEntity(sku = "8010000000263", barcode = "8010000000263", nama = "010D1/D2 Dinosaur Toy Gun", harga = 45000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8010000000263.jpg", kategori = "01-MAINAN COWOK"),
                    MasterBarangEntity(sku = "8010000001486", barcode = "8010000001486", nama = "1062 Pistol Yugi Mainan", harga = 28000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8010000001486.jpg", kategori = "01-MAINAN COWOK"),
                    MasterBarangEntity(sku = "8020000000616", barcode = "8020000000616", nama = "0019 Toys 19 Inch Doll", harga = 65000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8020000000616.jpg", kategori = "03-BONEKA BULU"),
                    MasterBarangEntity(sku = "8040000000881", barcode = "8040000000881", nama = "109H-3 Guitar Electronic", harga = 75000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8040000000881.jpg", kategori = "23-ALAT MUSIK & OLAHRAGA"),
                    MasterBarangEntity(sku = "8053200000013", barcode = "8053200000013", nama = "10448 Rsl ABG Polos B Bag Co", harga = 89000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8053200000013.jpg", kategori = "05-TAS SEKOLAH"),
                    MasterBarangEntity(sku = "8011100000010", barcode = "8011100000010", nama = "Mobil Remote Control Monster Truck", harga = 98000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8011100000010.jpg", kategori = "01-MAINAN COWOK"),
                    MasterBarangEntity(sku = "8011200000020", barcode = "8011200000020", nama = "Set Masak-Masakan Kitchen Dapur", harga = 52000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8011200000020.jpg", kategori = "02-MAINAN CEWEK"),
                    MasterBarangEntity(sku = "8021500000030", barcode = "8021500000030", nama = "Boneka Beruang Teddy Bear 40cm", harga = 68000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8021500000030.jpg", kategori = "03-BONEKA BULU"),
                    MasterBarangEntity(sku = "8031000000040", barcode = "8031000000040", nama = "Botol Minum Tritan Bpa Free 650ml", harga = 42000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8031000000040.jpg", kategori = "27-PERL. MAKAN"),
                    MasterBarangEntity(sku = "8032000000050", barcode = "8032000000050", nama = "Payung Lipat 3 Otomatis Anti Angin", harga = 48000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8032000000050.jpg", kategori = "11-PAYUNG - JAS HUJAN"),
                    MasterBarangEntity(sku = "8051000000060", barcode = "8051000000060", nama = "Buku Tulis Sinar Dunia 58 Lembar (10 Pcs)", harga = 45000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8051000000060.jpg", kategori = "21-BUKU TULIS - SAMPUL"),
                    MasterBarangEntity(sku = "8051100000070", barcode = "8051100000070", nama = "Pulpen Gel Standard 0.5 Hitam (Box)", harga = 35000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8051100000070.jpg", kategori = "24-ATK"),
                    MasterBarangEntity(sku = "8051200000080", barcode = "8051200000080", nama = "Tempat Pensil Tingkat Hardtop", harga = 29000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8051200000080.jpg", kategori = "24-ATK"),
                    MasterBarangEntity(sku = "8061000000090", barcode = "8061000000090", nama = "Jam Tangan Anak Karakter LED", harga = 25000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8061000000090.jpg", kategori = "06-JAM"),
                    MasterBarangEntity(sku = "8071000000100", barcode = "8071000000100", nama = "Celengan Brankas Mini ATM Fingerprint", harga = 85000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8071000000100.jpg", kategori = "07-FANCY - GIFT"),
                    MasterBarangEntity(sku = "8081000000110", barcode = "8081000000110", nama = "Lampu Tidur Karakter Silikon Rechargeable", harga = 55000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8081000000110.jpg", kategori = "15-ELEKTRONIK"),
                    MasterBarangEntity(sku = "8091000000120", barcode = "8091000000120", nama = "Kipas Angin Mini Portable USB", harga = 38000L, imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/8091000000120.jpg", kategori = "15-ELEKTRONIK")
                )
                db.masterBarangDao().insertAll(defaultItems)
            }
        } catch (e: Exception) {
            // ignore
        }
    }

    fun getMasterBarangFlow(): Flow<List<MasterItem>> {
        return db.masterBarangDao().getAll().map { list ->
            list.map { 
                MasterItem(
                    sku = it.sku, 
                    barcode = it.barcode, 
                    nama = it.nama, 
                    harga = it.harga,
                    imageLink = it.imageLink,
                    kategori = it.kategori,
                    subkategori = it.subkategori
                ) 
            }
        }
    }

    fun getMasterTokoFlow(): Flow<List<MasterToko>> {
        return db.masterTokoDao().getAll().map { list ->
            list.map { MasterToko(it.nama, it.kode) }
        }
    }

    suspend fun getMasterItemBySku(skuOrBarcode: String): MasterItem? {
        val clean = skuOrBarcode.trim()
        if (clean.isBlank()) return null

        // 1. Prioritaskan pencarian di BarcodeDatabase (ItemDao) berdasarkan barcode atau SKU
        try {
            val barcodeDb = BarcodeDatabase.getDatabase(context)
            val barcodeItem = barcodeDb.itemDao().getItemByBarcodeOrSku(clean)
                ?: barcodeDb.itemDao().getItemByBarcodeOrSku(clean.uppercase())
                ?: barcodeDb.itemDao().getItemByBarcode(clean)
                ?: barcodeDb.itemDao().getItemBySku(clean.uppercase())
            if (barcodeItem != null) {
                return MasterItem(
                    sku = barcodeItem.sku,
                    barcode = barcodeItem.effectiveBarcode,
                    nama = barcodeItem.name,
                    harga = barcodeItem.price.toLong(),
                    imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/${barcodeItem.sku}.jpg"
                )
            }
        } catch (e: Exception) {
            // Lanjut ke database BA Retur jika terjadi exception
        }

        // 2. Cari di master_barang_retur berdasarkan SKU atau Barcode
        val entity = db.masterBarangDao().getBySku(clean.uppercase())
            ?: db.masterBarangDao().getByBarcode(clean)
        if (entity != null) {
            return MasterItem(
                sku = entity.sku,
                barcode = entity.barcode,
                nama = entity.nama,
                harga = entity.harga,
                imageLink = entity.imageLink,
                kategori = entity.kategori,
                subkategori = entity.subkategori
            )
        }

        // 3. Fallback search parsial
        val searchResults = db.masterBarangDao().search(clean)
        val matched = searchResults.firstOrNull { it.sku.equals(clean, ignoreCase = true) || it.barcode.equals(clean, ignoreCase = true) }
            ?: searchResults.firstOrNull()
        return matched?.let {
            MasterItem(
                sku = it.sku,
                barcode = it.barcode,
                nama = it.nama,
                harga = it.harga,
                imageLink = it.imageLink,
                kategori = it.kategori,
                subkategori = it.subkategori
            )
        }
    }

    suspend fun searchMasterBarang(query: String): List<MasterItem> {
        val results = mutableListOf<MasterItem>()
        val clean = query.trim()

        // Dari BarcodeDatabase
        try {
            val barcodeDb = BarcodeDatabase.getDatabase(context)
            val barcodeItem = barcodeDb.itemDao().getItemByBarcodeOrSku(clean)
            if (barcodeItem != null) {
                results.add(
                    MasterItem(
                        sku = barcodeItem.sku,
                        barcode = barcodeItem.effectiveBarcode,
                        nama = barcodeItem.name,
                        harga = barcodeItem.price.toLong(),
                        imageLink = "https://api.idolmartidolaku.com/apiidolmart/item_image/${barcodeItem.sku}.jpg"
                    )
                )
            }
        } catch (e: Exception) {
            // ignore
        }

        // Dari BaReturDatabase
        val list = db.masterBarangDao().search(clean).map {
            MasterItem(
                sku = it.sku,
                barcode = it.barcode,
                nama = it.nama,
                harga = it.harga,
                imageLink = it.imageLink,
                kategori = it.kategori,
                subkategori = it.subkategori
            )
        }
        for (item in list) {
            if (results.none { it.sku.equals(item.sku, ignoreCase = true) }) {
                results.add(item)
            }
        }
        return results
    }

    suspend fun syncMasterData(): Result<Pair<Int, Int>> {
        val barangResult = apiService.getMasterBarang()
        val tokoResult = apiService.getMasterToko()

        if (barangResult.isFailure && tokoResult.isFailure) {
            return Result.failure(barangResult.exceptionOrNull() ?: Exception("Gagal sync master data"))
        }

        var barangCount = 0
        var tokoCount = 0

        barangResult.getOrNull()?.let { items ->
            if (items.isNotEmpty()) {
                db.masterBarangDao().deleteAll()
                db.masterBarangDao().insertAll(items.map {
                    MasterBarangEntity(
                        sku = it.sku.uppercase(),
                        barcode = it.barcode,
                        nama = it.nama,
                        harga = it.harga,
                        imageLink = it.imageLink,
                        kategori = it.kategori,
                        subkategori = it.subkategori
                    )
                })
                barangCount = items.size
            }
        }

        tokoResult.getOrNull()?.let { tokos ->
            if (tokos.isNotEmpty()) {
                db.masterTokoDao().deleteAll()
                db.masterTokoDao().insertAll(tokos.map { MasterTokoEntity(it.nama, it.kode.uppercase()) })
                tokoCount = tokos.size
            }
        }

        return Result.success(Pair(barangCount, tokoCount))
    }

    suspend fun resolveKodeToko(namaToko: String): String {
        val cleanName = namaToko.trim()
        if (cleanName.isBlank()) return ""
        val list = db.masterTokoDao().getAll().firstOrNull().orEmpty()
        if (list.isEmpty()) return "TOKO"
        val exact = list.find { it.nama.equals(cleanName, ignoreCase = true) }
        if (exact != null) return exact.kode
        val candidate = list.find {
            cleanName.contains(it.nama, ignoreCase = true) || it.nama.contains(cleanName, ignoreCase = true)
        }
        return candidate?.kode ?: "TOKO"
    }

    // --- Draft Auto-save / Restore ---
    fun getDraftFlow(): Flow<BaPayload?> {
        return db.baDraftDao().getDraft().map { entity ->
            entity?.let {
                val barangList = deserializeBarangList(it.barangJson)
                BaPayload(
                    nomor = it.nomor,
                    tanggal = it.tanggal,
                    toko = it.toko,
                    kodeToko = it.kodeToko,
                    pic = it.pic,
                    barang = barangList,
                    batas = it.batas,
                    picRetur = it.picRetur,
                    realisasi = it.realisasi,
                    bukti = it.bukti,
                    status = it.status,
                    catatan = it.catatan,
                    dibuatDi = it.dibuatDi,
                    tanggalBuat = it.tanggalBuat
                )
            }
        }
    }

    suspend fun saveDraft(payload: BaPayload, signerIc: String = "", signerPic: String = "", signerSaksi: String = "") {
        val json = serializeBarangList(payload.barang)
        val entity = BaDraftEntity(
            nomor = payload.nomor,
            tanggal = payload.tanggal,
            toko = payload.toko,
            kodeToko = payload.kodeToko,
            pic = payload.pic,
            barangJson = json,
            batas = payload.batas,
            picRetur = payload.picRetur,
            realisasi = payload.realisasi,
            bukti = payload.bukti,
            status = payload.status,
            catatan = payload.catatan,
            dibuatDi = payload.dibuatDi,
            tanggalBuat = payload.tanggalBuat,
            signerIc = signerIc,
            signerPic = signerPic,
            signerSaksi = signerSaksi
        )
        db.baDraftDao().saveDraft(entity)
    }

    suspend fun clearDraft() {
        db.baDraftDao().clearDraft()
    }

    // --- BA Submission & Status Update ---
    suspend fun submitBa(payload: BaPayload): Result<SubmitResult> {
        val adapter = moshi.adapter(BaPayload::class.java)
        val json = adapter.toJson(payload)
        val result = apiService.submitBa(json)
        if (result.isSuccess) {
            val submitResult = result.getOrThrow()
            val totalQty = payload.barang.sumOf { it.qty }
            val totalNilai = payload.barang.sumOf { it.totalNilai }
            val history = BaHistoryEntity(
                nomor = if (submitResult.nomor.isNotBlank()) submitResult.nomor else payload.nomor,
                tanggal = payload.tanggal,
                toko = payload.toko,
                totalQty = totalQty,
                totalNilai = totalNilai,
                status = payload.status,
                realisasi = payload.realisasi,
                bukti = payload.bukti
            )
            db.baHistoryDao().insertAll(listOf(history))
        }
        return result
    }

    suspend fun updateBaStatus(nomor: String, realisasi: String, bukti: String, status: String): Result<String> {
        val payload = UpdateStatusPayload(
            action = "update",
            nomor = nomor,
            realisasi = realisasi,
            bukti = bukti,
            status = status
        )
        val adapter = moshi.adapter(UpdateStatusPayload::class.java)
        val json = adapter.toJson(payload)
        return apiService.updateStatus(json)
    }

    // --- BA List & Detail ---
    suspend fun fetchBaList(): Result<List<BaListItem>> {
        val result = apiService.getBaList()
        val rawList = result.getOrNull() ?: return result
        val sortedList = rawList
            .withIndex()
            .sortedWith(
                compareByDescending<IndexedValue<BaListItem>> {
                    com.example.modules.baretur.util.FormatUtil.parseDateMillis(it.value.tanggal)
                }.thenByDescending {
                    com.example.modules.baretur.util.FormatUtil.extractBaSequence(it.value.nomor)
                }.thenByDescending { it.index }
            )
            .map { it.value }

        val baseTime = System.currentTimeMillis()
        val entities = sortedList.mapIndexed { idx, it ->
            BaHistoryEntity(
                nomor = it.nomor,
                tanggal = it.tanggal,
                toko = it.toko,
                totalQty = it.totalQty,
                totalNilai = it.totalNilai ?: 0L,
                status = it.status,
                realisasi = it.realisasi,
                bukti = it.bukti,
                lastUpdated = baseTime - (idx * 10L)
            )
        }
        db.baHistoryDao().deleteAll()
        db.baHistoryDao().insertAll(entities)
        return Result.success(sortedList)
    }

    fun getLocalHistoryFlow(): Flow<List<BaListItem>> {
        return db.baHistoryDao().getAll().map { list ->
            list.sortedWith(
                compareByDescending<BaHistoryEntity> {
                    com.example.modules.baretur.util.FormatUtil.parseDateMillis(it.tanggal)
                }.thenByDescending {
                    com.example.modules.baretur.util.FormatUtil.extractBaSequence(it.nomor)
                }.thenByDescending { it.lastUpdated }
            ).map {
                BaListItem(
                    nomor = it.nomor,
                    tanggal = it.tanggal,
                    toko = it.toko,
                    totalQty = it.totalQty,
                    totalNilai = it.totalNilai,
                    status = it.status,
                    realisasi = it.realisasi,
                    bukti = it.bukti
                )
            }
        }
    }

    suspend fun fetchBaDetail(nomor: String): Result<List<BaDetailItem>> {
        return apiService.getBaDetail(nomor)
    }

    private fun serializeBarangList(list: List<BarangReturItem>): String {
        val type = Types.newParameterizedType(List::class.java, BarangReturItem::class.java)
        val adapter = moshi.adapter<List<BarangReturItem>>(type)
        return adapter.toJson(list)
    }

    private fun deserializeBarangList(json: String): List<BarangReturItem> {
        return try {
            val type = Types.newParameterizedType(List::class.java, BarangReturItem::class.java)
            val adapter = moshi.adapter<List<BarangReturItem>>(type)
            adapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
