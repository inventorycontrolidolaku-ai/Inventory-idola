package com.example.modules.baretur.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.modules.baretur.data.local.BaReturDatabase
import com.example.modules.baretur.data.model.BaDetailItem
import com.example.modules.baretur.data.model.BaListItem
import com.example.modules.baretur.data.model.BaPayload
import com.example.modules.baretur.data.model.BarangReturItem
import com.example.modules.baretur.data.model.MasterItem
import com.example.modules.baretur.data.model.MasterToko
import com.example.modules.baretur.data.remote.GasApiService
import com.example.modules.baretur.data.repository.BaRepository
import com.example.modules.baretur.util.ExcelHelper
import com.example.modules.baretur.util.ExcelRow
import com.example.modules.baretur.util.FormatUtil
import com.example.modules.baretur.util.PdfExporter
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.modules.baretur.data.paging.MasterItemPagingSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

data class BaFormState(
    val nomor: String = "",
    val tanggal: String = FormatUtil.todayIso(),
    val toko: String = "",
    val kodeToko: String = "",
    val pic: String = "",
    val barang: List<BarangReturItem> = listOf(BarangReturItem()),
    val batas: String = "",
    val picRetur: String = "",
    val realisasi: String = "",
    val bukti: String = "",
    val status: String = "Belum Diproses",
    val catatan: String = "",
    val dibuatDi: String = "Bekasi",
    val tanggalBuat: String = FormatUtil.todayIso(),
    val signerIc: String = "",
    val signerPic: String = "",
    val signerSaksi: String = ""
) {
    val totalQty: Int get() = barang.sumOf { it.qty }
    val totalNilai: Long get() = barang.sumOf { it.totalNilai }
}

enum class BaFilter {
    ALL, OPEN, DONE
}

class BaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = BaRepository(
        context = application,
        apiService = GasApiService(),
        db = BaReturDatabase.getInstance(application)
    )

    private val _formState = MutableStateFlow(BaFormState())
    val formState: StateFlow<BaFormState> = _formState.asStateFlow()

    private val _masterBarang = MutableStateFlow<List<MasterItem>>(emptyList())
    val masterBarang: StateFlow<List<MasterItem>> = _masterBarang.asStateFlow()

    private val _masterToko = MutableStateFlow<List<MasterToko>>(emptyList())
    val masterToko: StateFlow<List<MasterToko>> = _masterToko.asStateFlow()

    private val _baList = MutableStateFlow<List<BaListItem>>(emptyList())
    val baList: StateFlow<List<BaListItem>> = _baList.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private val _activeFilter = MutableStateFlow(BaFilter.ALL)
    val activeFilter: StateFlow<BaFilter> = _activeFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Detail Dialog State
    private val _detailItems = MutableStateFlow<List<BaDetailItem>>(emptyList())
    val detailItems: StateFlow<List<BaDetailItem>> = _detailItems.asStateFlow()

    private val _isDetailLoading = MutableStateFlow(false)
    val isDetailLoading: StateFlow<Boolean> = _isDetailLoading.asStateFlow()

    // Scan Batch Queue State
    private val _scanQueue = MutableStateFlow<List<BarangReturItem>>(emptyList())
    val scanQueue: StateFlow<List<BarangReturItem>> = _scanQueue.asStateFlow()

    private var autoSaveJob: Job? = null

    init {
        loadLocalData()
        restoreDraft()
        refreshAllFromServer()
    }

    fun getGasUrl(): String = repository.getGasUrl()

    fun setGasUrl(url: String) {
        repository.setGasUrl(url)
        _userMessage.value = "URL Spreadsheet berhasil diperbarui"
        refreshAllFromServer()
    }

    fun getLastEmail(): String = repository.getLastEmail()

    /**
     * Creates a Paging 3 Flow for MasterItems with optimal page size,
     * cached in viewModelScope for smooth lazy composition without UI lag.
     */
    fun getPagingDataFlow(items: List<MasterItem>): Flow<PagingData<MasterItem>> {
        return Pager(
            config = PagingConfig(
                pageSize = 30,
                prefetchDistance = 10,
                enablePlaceholders = false,
                initialLoadSize = 30
            )
        ) {
            MasterItemPagingSource(items)
        }.flow.cachedIn(viewModelScope)
    }

    private fun loadLocalData() {
        viewModelScope.launch {
            repository.ensureDefaultMasterData()
        }
        viewModelScope.launch {
            repository.getMasterBarangFlow().collect {
                _masterBarang.value = it
            }
        }
        viewModelScope.launch {
            repository.getMasterTokoFlow().collect {
                _masterToko.value = it
            }
        }
        viewModelScope.launch {
            repository.getLocalHistoryFlow().collect {
                _baList.value = it
            }
        }
    }

    private fun restoreDraft() {
        viewModelScope.launch {
            val draft = repository.getDraftFlow().firstOrNull()
            if (draft != null && (draft.barang.isNotEmpty() || draft.toko.isNotBlank())) {
                _formState.value = BaFormState(
                    nomor = draft.nomor,
                    tanggal = draft.tanggal.ifBlank { FormatUtil.todayIso() },
                    toko = draft.toko,
                    kodeToko = draft.kodeToko,
                    pic = draft.pic,
                    barang = if (draft.barang.isEmpty()) listOf(BarangReturItem()) else draft.barang,
                    batas = draft.batas,
                    picRetur = draft.picRetur,
                    realisasi = draft.realisasi,
                    bukti = draft.bukti,
                    status = draft.status.ifBlank { "Belum Diproses" },
                    catatan = draft.catatan,
                    dibuatDi = draft.dibuatDi.ifBlank { "Bekasi" },
                    tanggalBuat = draft.tanggalBuat.ifBlank { FormatUtil.todayIso() }
                )
            }
        }
    }

    private fun triggerAutoSave() {
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            delay(500)
            val state = _formState.value
            val payload = BaPayload(
                nomor = state.nomor,
                tanggal = state.tanggal,
                toko = state.toko,
                kodeToko = state.kodeToko,
                pic = state.pic,
                barang = state.barang,
                batas = state.batas,
                picRetur = state.picRetur,
                realisasi = state.realisasi,
                bukti = state.bukti,
                status = state.status,
                catatan = state.catatan,
                dibuatDi = state.dibuatDi,
                tanggalBuat = state.tanggalBuat
            )
            repository.saveDraft(payload, state.signerIc, state.signerPic, state.signerSaksi)
        }
    }

    fun refreshAllFromServer() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.syncMasterData()
            repository.fetchBaList()
            _isLoading.value = false
        }
    }

    // --- Form Field Updates ---
    fun updateNomor(value: String) {
        _formState.value = _formState.value.copy(nomor = value)
        triggerAutoSave()
    }

    fun updateTanggal(value: String) {
        _formState.value = _formState.value.copy(tanggal = value)
        triggerAutoSave()
    }

    fun updateToko(value: String) {
        viewModelScope.launch {
            val kode = repository.resolveKodeToko(value)
            _formState.value = _formState.value.copy(toko = value, kodeToko = kode)
            triggerAutoSave()
        }
    }

    fun updatePic(value: String) {
        _formState.value = _formState.value.copy(pic = value)
        triggerAutoSave()
    }

    fun updateBatas(value: String) {
        _formState.value = _formState.value.copy(batas = value)
        triggerAutoSave()
    }

    fun updatePicRetur(value: String) {
        _formState.value = _formState.value.copy(picRetur = value)
        triggerAutoSave()
    }

    fun updateRealisasi(value: String) {
        _formState.value = _formState.value.copy(realisasi = value)
        triggerAutoSave()
    }

    fun updateBukti(value: String) {
        _formState.value = _formState.value.copy(bukti = value)
        triggerAutoSave()
    }

    fun updateStatus(value: String) {
        _formState.value = _formState.value.copy(status = value)
        triggerAutoSave()
    }

    fun updateCatatan(value: String) {
        _formState.value = _formState.value.copy(catatan = value)
        triggerAutoSave()
    }

    fun updateDibuatDi(value: String) {
        _formState.value = _formState.value.copy(dibuatDi = value)
        triggerAutoSave()
    }

    fun updateTanggalBuat(value: String) {
        _formState.value = _formState.value.copy(tanggalBuat = value)
        triggerAutoSave()
    }

    fun updateSigner(ic: String? = null, pic: String? = null, saksi: String? = null) {
        val current = _formState.value
        _formState.value = current.copy(
            signerIc = ic ?: current.signerIc,
            signerPic = pic ?: current.signerPic,
            signerSaksi = saksi ?: current.signerSaksi
        )
        triggerAutoSave()
    }

    // --- Table Item Updates ---
    fun addRow(item: BarangReturItem = BarangReturItem()) {
        val list = _formState.value.barang.toMutableList()
        list.add(item)
        _formState.value = _formState.value.copy(barang = list)
        triggerAutoSave()
    }

    fun removeRow(index: Int) {
        val list = _formState.value.barang.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            if (list.isEmpty()) {
                list.add(BarangReturItem())
            }
            _formState.value = _formState.value.copy(barang = list)
            triggerAutoSave()
        }
    }

    fun updateRow(index: Int, item: BarangReturItem) {
        val list = _formState.value.barang.toMutableList()
        if (index in list.indices) {
            list[index] = item
            _formState.value = _formState.value.copy(barang = list)
            triggerAutoSave()
        }
    }

    fun onSkuChanged(index: Int, skuInput: String) {
        viewModelScope.launch {
            val list = _formState.value.barang.toMutableList()
            if (index in list.indices) {
                val current = list[index]
                val master = repository.getMasterItemBySku(skuInput)
                val updated = if (master != null) {
                    current.copy(
                        sku = master.sku,
                        barcode = master.barcode,
                        nama = master.nama,
                        harga = master.harga
                    )
                } else {
                    current.copy(sku = skuInput.uppercase(), barcode = skuInput)
                }
                list[index] = updated
                _formState.value = _formState.value.copy(barang = list)
                triggerAutoSave()
            }
        }
    }

    // --- Barcode Scanner Integration ---
    fun onScanBarcodeScanned(inputCode: String, alasan: String = "Rusak/Mati", qty: Int = 1) {
        viewModelScope.launch {
            val clean = inputCode.trim()
            if (clean.isBlank()) return@launch
            val master = repository.getMasterItemBySku(clean)
            val resolvedSku = master?.sku?.ifBlank { clean.uppercase() } ?: clean.uppercase()
            val resolvedBarcode = master?.barcode?.ifBlank { clean } ?: clean
            val resolvedNama = master?.nama.orEmpty()
            val resolvedHarga = master?.harga ?: 0L

            val currentList = _formState.value.barang.toMutableList()
            if (currentList.size == 1 && currentList[0].sku.isBlank() && currentList[0].nama.isBlank()) {
                currentList.clear()
            }
            val existingIndex = currentList.indexOfFirst {
                (it.sku.equals(resolvedSku, ignoreCase = true) ||
                 (it.barcode.isNotBlank() && it.barcode.equals(resolvedBarcode, ignoreCase = true))) &&
                it.alasan == alasan
            }
            if (existingIndex >= 0) {
                val existing = currentList[existingIndex]
                currentList[existingIndex] = existing.copy(
                    qty = existing.qty + qty,
                    barcode = if (existing.barcode.isBlank()) resolvedBarcode else existing.barcode,
                    nama = if (existing.nama.isBlank()) resolvedNama else existing.nama,
                    harga = if (existing.harga == 0L) resolvedHarga else existing.harga
                )
            } else {
                currentList.add(
                    BarangReturItem(
                        sku = resolvedSku,
                        barcode = resolvedBarcode,
                        nama = resolvedNama,
                        qty = qty,
                        harga = resolvedHarga,
                        alasan = alasan
                    )
                )
            }
            _formState.value = _formState.value.copy(barang = currentList)
            triggerAutoSave()
            val displayName = if (resolvedNama.isNotBlank()) resolvedNama else resolvedSku
            _userMessage.value = "Barcode $resolvedBarcode ($displayName) berhasil ditambahkan"
        }
    }

    fun addToScanQueue(inputCode: String, alasan: String = "Rusak/Mati", qty: Int = 1) {
        viewModelScope.launch {
            val clean = inputCode.trim()
            if (clean.isBlank()) return@launch
            val master = repository.getMasterItemBySku(clean)
            val resolvedSku = master?.sku?.ifBlank { clean.uppercase() } ?: clean.uppercase()
            val resolvedBarcode = master?.barcode?.ifBlank { clean } ?: clean
            val resolvedNama = master?.nama.orEmpty()
            val resolvedHarga = master?.harga ?: 0L

            val queue = _scanQueue.value.toMutableList()
            val existingIndex = queue.indexOfFirst {
                (it.sku.equals(resolvedSku, ignoreCase = true) ||
                 (it.barcode.isNotBlank() && it.barcode.equals(resolvedBarcode, ignoreCase = true))) &&
                it.alasan == alasan
            }
            if (existingIndex >= 0) {
                val existing = queue[existingIndex]
                queue[existingIndex] = existing.copy(
                    qty = existing.qty + qty,
                    barcode = if (existing.barcode.isBlank()) resolvedBarcode else existing.barcode,
                    nama = if (existing.nama.isBlank()) resolvedNama else existing.nama,
                    harga = if (existing.harga == 0L) resolvedHarga else existing.harga
                )
            } else {
                queue.add(
                    BarangReturItem(
                        sku = resolvedSku,
                        barcode = resolvedBarcode,
                        nama = resolvedNama,
                        qty = qty,
                        harga = resolvedHarga,
                        alasan = alasan
                    )
                )
            }
            _scanQueue.value = queue
        }
    }

    fun removeScanQueueItem(index: Int) {
        val queue = _scanQueue.value.toMutableList()
        if (index in queue.indices) {
            queue.removeAt(index)
            _scanQueue.value = queue
        }
    }

    fun clearScanQueue() {
        _scanQueue.value = emptyList()
    }

    fun commitScanQueue() {
        val queue = _scanQueue.value
        if (queue.isEmpty()) return
        val currentList = _formState.value.barang.toMutableList()
        if (currentList.size == 1 && currentList[0].sku.isBlank() && currentList[0].nama.isBlank()) {
            currentList.clear()
        }
        queue.forEach { scanned ->
            val existingIndex = currentList.indexOfFirst { it.sku.equals(scanned.sku, ignoreCase = true) && it.alasan == scanned.alasan }
            if (existingIndex >= 0) {
                val existing = currentList[existingIndex]
                currentList[existingIndex] = existing.copy(qty = existing.qty + scanned.qty)
            } else {
                currentList.add(scanned)
            }
        }
        _formState.value = _formState.value.copy(barang = currentList)
        _scanQueue.value = emptyList()
        triggerAutoSave()
        _userMessage.value = "${queue.size} item berhasil ditambahkan ke tabel"
    }

    // --- Excel Importer Integration ---
    fun importExcelRows(rows: List<ExcelRow>) {
        if (rows.isEmpty()) return
        viewModelScope.launch {
            val currentList = _formState.value.barang.toMutableList()
            if (currentList.size == 1 && currentList[0].sku.isBlank() && currentList[0].nama.isBlank()) {
                currentList.clear()
            }

            var count = 0
            for (r in rows) {
                val cleanSku = r.sku.trim().uppercase()
                if (cleanSku.isNotBlank()) {
                    val master = repository.getMasterItemBySku(cleanSku)
                    val existingIndex = currentList.indexOfFirst {
                        it.sku.equals(cleanSku, ignoreCase = true) && it.alasan.equals(r.alasan, ignoreCase = true)
                    }

                    if (existingIndex >= 0) {
                        val existing = currentList[existingIndex]
                        currentList[existingIndex] = existing.copy(qty = existing.qty + r.qty)
                    } else {
                        currentList.add(
                            BarangReturItem(
                                sku = cleanSku,
                                nama = master?.nama ?: "Item $cleanSku",
                                qty = r.qty,
                                harga = master?.harga ?: 0L,
                                alasan = r.alasan
                            )
                        )
                    }
                    count++
                }
            }

            _formState.value = _formState.value.copy(barang = currentList)
            triggerAutoSave()
            _userMessage.value = "Berhasil mengimpor $count item dari Excel!"
        }
    }

    fun importFromText(text: String) {
        val rows = ExcelHelper.parseCsvText(text)
        if (rows.isNotEmpty()) {
            importExcelRows(rows)
        } else {
            _userMessage.value = "Format teks tidak valid. Gunakan: SKU, Qty, Alasan Retur"
        }
    }

    fun submitBa(
        kirimEmail: Boolean = false,
        emailTujuan: String = "",
        onSuccess: (nomor: String) -> Unit = {}
    ) {
        val state = _formState.value
        if (state.toko.isBlank()) {
            _userMessage.value = "Nama Toko wajib diisi"
            return
        }
        if (state.pic.isBlank()) {
            _userMessage.value = "Nama PIC wajib diisi"
            return
        }
        val validItems = state.barang.filter { it.sku.isNotBlank() || it.nama.isNotBlank() }
        if (validItems.isEmpty()) {
            _userMessage.value = "Minimal 1 item barang harus diisi"
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            if (kirimEmail && emailTujuan.isNotBlank()) {
                repository.setLastEmail(emailTujuan)
            }
            val payload = BaPayload(
                nomor = state.nomor,
                tanggal = state.tanggal,
                toko = state.toko,
                kodeToko = state.kodeToko,
                pic = state.pic,
                barang = validItems,
                batas = state.batas,
                picRetur = state.picRetur,
                realisasi = state.realisasi,
                bukti = state.bukti,
                status = state.status,
                catatan = state.catatan,
                dibuatDi = state.dibuatDi,
                tanggalBuat = state.tanggalBuat,
                kirimEmail = kirimEmail,
                emailTujuan = emailTujuan
            )

            val result = repository.submitBa(payload)
            _isSubmitting.value = false

            if (result.isSuccess) {
                val res = result.getOrThrow()
                val assignedNomor = if (res.nomor.isNotBlank()) res.nomor else state.nomor
                _formState.value = _formState.value.copy(nomor = assignedNomor)
                _userMessage.value = "Tersimpan! Nomor BA: $assignedNomor"
                onSuccess(assignedNomor)
                repository.clearDraft()
                repository.fetchBaList()
            } else {
                _userMessage.value = "Gagal simpan: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun updateStatusInSpreadsheet(
        nomor: String,
        realisasi: String,
        bukti: String,
        status: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val result = repository.updateBaStatus(nomor, realisasi, bukti, status)
            _isLoading.value = false
            if (result.isSuccess) {
                _userMessage.value = "Status BA $nomor berhasil diperbarui"
                onSuccess()
                repository.fetchBaList()
            } else {
                _userMessage.value = "Gagal update: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun fetchDetail(nomor: String) {
        viewModelScope.launch {
            _isDetailLoading.value = true
            _detailItems.value = emptyList()
            val result = repository.fetchBaDetail(nomor)
            _isDetailLoading.value = false
            if (result.isSuccess) {
                _detailItems.value = result.getOrThrow()
            } else {
                _userMessage.value = "Gagal memuat detail item: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun resetForm() {
        viewModelScope.launch {
            repository.clearDraft()
            _formState.value = BaFormState()
            _userMessage.value = "Form telah direset"
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun setFilter(filter: BaFilter) {
        _activeFilter.value = filter
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun reprintBa(item: BaListItem, context: android.content.Context, onComplete: (java.io.File?) -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _userMessage.value = "Menyiapkan cetak ulang BA ${item.nomor}..."
            val detailResult = repository.fetchBaDetail(item.nomor)
            _isLoading.value = false
            val detailList = detailResult.getOrNull().orEmpty()
            val barangList = if (detailList.isNotEmpty()) {
                detailList.map {
                    BarangReturItem(
                        sku = it.sku,
                        nama = it.nama,
                        qty = it.qty,
                        harga = it.harga ?: 0L,
                        alasan = it.alasan
                    )
                }
            } else {
                listOf(
                    BarangReturItem(
                        sku = "SKU-RETUR",
                        nama = "Item Tertera di Berita Acara",
                        qty = if (item.totalQty > 0) item.totalQty else 1,
                        harga = (item.totalNilai ?: 0L) / (if (item.totalQty > 0) item.totalQty else 1),
                        alasan = "Barang Retur Toko"
                    )
                )
            }

            val kodeToko = repository.resolveKodeToko(item.toko)
            val payload = BaPayload(
                nomor = item.nomor,
                tanggal = item.tanggal,
                toko = item.toko,
                kodeToko = kodeToko,
                pic = "-",
                barang = barangList,
                batas = "",
                picRetur = "-",
                realisasi = item.realisasi,
                bukti = item.bukti,
                status = item.status,
                catatan = "",
                dibuatDi = "Bekasi",
                tanggalBuat = item.tanggal
            )

            try {
                val file = PdfExporter.generatePdf(context, payload)
                _userMessage.value = "Dokumen BA ${item.nomor} siap dicetak / dibagikan"
                onComplete(file)
            } catch (e: Exception) {
                _userMessage.value = "Gagal membuat PDF: ${e.message}"
                onComplete(null)
            }
        }
    }

    fun reprintCurrentDetail(nomor: String, toko: String, context: android.content.Context, onComplete: (java.io.File?) -> Unit) {
        val currentHistory = _baList.value.find { it.nomor == nomor }
        val detailList = _detailItems.value
        val barangList = if (detailList.isNotEmpty()) {
            detailList.map {
                BarangReturItem(
                    sku = it.sku,
                    nama = it.nama,
                    qty = it.qty,
                    harga = it.harga ?: 0L,
                    alasan = it.alasan
                )
            }
        } else {
            listOf(
                BarangReturItem(
                    sku = "SKU-RETUR",
                    nama = "Item Tertera di Berita Acara",
                    qty = currentHistory?.totalQty ?: 1,
                    harga = (currentHistory?.totalNilai ?: 0L) / ((currentHistory?.totalQty ?: 1).coerceAtLeast(1)),
                    alasan = "Barang Retur Toko"
                )
            )
        }

        viewModelScope.launch {
            val kodeToko = repository.resolveKodeToko(toko)
            val payload = BaPayload(
                nomor = nomor,
                tanggal = currentHistory?.tanggal ?: FormatUtil.todayIso(),
                toko = toko,
                kodeToko = kodeToko,
                pic = "-",
                barang = barangList,
                batas = "",
                picRetur = "-",
                realisasi = currentHistory?.realisasi.orEmpty(),
                bukti = currentHistory?.bukti.orEmpty(),
                status = currentHistory?.status ?: "Belum Diproses",
                catatan = "",
                dibuatDi = "Bekasi",
                tanggalBuat = currentHistory?.tanggal ?: FormatUtil.todayIso()
            )

            try {
                val file = PdfExporter.generatePdf(context, payload)
                onComplete(file)
            } catch (e: Exception) {
                _userMessage.value = "Gagal membuat PDF: ${e.message}"
                onComplete(null)
            }
        }
    }
}
