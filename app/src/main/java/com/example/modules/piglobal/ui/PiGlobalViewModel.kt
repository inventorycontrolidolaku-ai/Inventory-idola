package com.example.modules.piglobal.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.modules.piglobal.data.local.PiGlobalDatabase
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.data.model.MonitoringRecord
import com.example.modules.piglobal.data.model.SkuMasterItem
import com.example.modules.piglobal.data.model.StoreItem
import com.example.modules.piglobal.data.repository.PiGlobalRepository
import com.example.modules.piglobal.util.PiConstants
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class SkuDraftRow(
    val id: String = UUID.randomUUID().toString(),
    var sku: String = "",
    var nama: String = "",
    var qtySistem: String = "",
    var qtyFisik: String = "",
    var hargaSatuan: Long = 0,
    var kriteria: String = "SALAH PENJUALAN",
    var customKriteria: String = "",
    var keterangan: String = "",
    var suggestions: List<SkuMasterItem> = emptyList()
) {
    val sistemNum: Long get() = qtySistem.toLongOrNull() ?: 0
    val fisikNum: Long get() = qtyFisik.toLongOrNull() ?: 0
    val selisihQty: Long get() = fisikNum - sistemNum
    val selisihRp: Long get() = selisihQty * hargaSatuan
    val effectiveKriteria: String
        get() = if (kriteria == "__OTHER__") customKriteria.trim() else kriteria
}

data class SchedulePrefillMonitoring(
    val storeName: String,
    val dateIso: String,
    val nonce: Long = System.currentTimeMillis()
)

data class SchedulePrefillIdentifikasi(
    val storeName: String,
    val dateIso: String,
    val tim: String,
    val nonce: Long = System.currentTimeMillis()
)

class PiGlobalViewModel(application: Application) : AndroidViewModel(application) {
    private val database = PiGlobalDatabase.getDatabase(application)
    private val repository = PiGlobalRepository(database, application)

    val pendingMonitoring: StateFlow<List<MonitoringRecord>> = repository.pendingMonitoringFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMonitoring: StateFlow<List<MonitoringRecord>> = repository.allMonitoringFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allIdentifikasi: StateFlow<List<IdentifikasiRecord>> = repository.allIdentifikasiFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentIdentifikasi: StateFlow<List<IdentifikasiRecord>> = repository.recentIdentifikasiFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val stores: StateFlow<List<StoreItem>> = repository.storesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val skus: StateFlow<List<SkuMasterItem>> = repository.skusFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _monitoringUrl = MutableStateFlow(PiConstants.DEFAULT_MONITORING_URL)
    val monitoringUrl: StateFlow<String> = _monitoringUrl.asStateFlow()

    private val _identifikasiUrl = MutableStateFlow(PiConstants.DEFAULT_IDENTIFIKASI_URL)
    val identifikasiUrl: StateFlow<String> = _identifikasiUrl.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _connectionStatus = MutableStateFlow<String>("Belum Diuji")
    val connectionStatus: StateFlow<String> = _connectionStatus.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>()
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    // Identifikasi SKU Draft Rows
    private val _skuDraftRows = MutableStateFlow<List<SkuDraftRow>>(listOf(SkuDraftRow()))
    val skuDraftRows: StateFlow<List<SkuDraftRow>> = _skuDraftRows.asStateFlow()

    // Prefill triggers from Jadwal PI
    private val _monitoringSchedulePrefill = MutableStateFlow<SchedulePrefillMonitoring?>(null)
    val monitoringSchedulePrefill: StateFlow<SchedulePrefillMonitoring?> = _monitoringSchedulePrefill.asStateFlow()

    private val _identifikasiSchedulePrefill = MutableStateFlow<SchedulePrefillIdentifikasi?>(null)
    val identifikasiSchedulePrefill: StateFlow<SchedulePrefillIdentifikasi?> = _identifikasiSchedulePrefill.asStateFlow()

    fun prefillMonitoringFromSchedule(storeName: String, dateIso: String) {
        _monitoringSchedulePrefill.value = SchedulePrefillMonitoring(
            storeName = storeName.trim(),
            dateIso = dateIso.trim()
        )
    }

    fun consumeMonitoringSchedulePrefill() {
        _monitoringSchedulePrefill.value = null
    }

    fun prefillIdentifikasiFromSchedule(storeName: String, dateIso: String, teamOrLeader: String) {
        val normalizedTeam = when {
            teamOrLeader.contains("ZAE", ignoreCase = true) || teamOrLeader.contains("Zaenal", ignoreCase = true) ->
                PiConstants.TIM_LIST.firstOrNull { it.contains("Zaenal", ignoreCase = true) } ?: ""
            teamOrLeader.contains("ISN", ignoreCase = true) || teamOrLeader.contains("Ihsan", ignoreCase = true) ->
                PiConstants.TIM_LIST.firstOrNull { it.contains("Ihsan", ignoreCase = true) } ?: ""
            else -> PiConstants.TIM_LIST.firstOrNull { it.equals(teamOrLeader, ignoreCase = true) } ?: ""
        }
        _identifikasiSchedulePrefill.value = SchedulePrefillIdentifikasi(
            storeName = storeName.trim(),
            dateIso = dateIso.trim(),
            tim = normalizedTeam
        )
    }

    fun consumeIdentifikasiSchedulePrefill() {
        _identifikasiSchedulePrefill.value = null
    }

    init {
        viewModelScope.launch {
            val savedMon = repository.getConfig("monitoring_api_url")
            if (!savedMon.isNullOrBlank()) _monitoringUrl.value = savedMon

            val savedIden = repository.getConfig("identifikasi_api_url")
            if (!savedIden.isNullOrBlank()) _identifikasiUrl.value = savedIden

            // Sync full store list (Jadwal PI + Monitoring + BA + Identifikasi) & connection in background
            launch { testConnection(_monitoringUrl.value) }
            launch { repository.syncAllStoresFromRemote(_identifikasiUrl.value, _monitoringUrl.value) }
            launch { repository.refreshIdentifikasiRecordsOnly(_identifikasiUrl.value) }
        }
    }

    fun showToast(message: String) {
        viewModelScope.launch { _toastEvent.emit(message) }
    }

    // Monitoring Actions
    fun addMonitoringItem(
        tanggalIso: String,
        store: StoreItem,
        kategori: String,
        sistem: Long,
        fisik: Long,
        pic: String
    ) {
        viewModelScope.launch {
            val record = MonitoringRecord(
                tanggal = tanggalIso,
                tanggalTxt = PiConstants.isoToDmy(tanggalIso),
                idToko = store.id,
                location = store.nama,
                kategori = kategori,
                sistem = sistem,
                fisik = fisik,
                selisih = fisik - sistem,
                pic = pic,
                status = "PENDING"
            )
            repository.addMonitoringRecord(record)
            showToast("Ditambahkan ke antrean: ${store.nama} - $kategori")
        }
    }

    fun deleteMonitoring(record: MonitoringRecord) {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = repository.deleteMonitoringRecord(record, _monitoringUrl.value)
            _isSyncing.value = false
            if (res.isSuccess) {
                if (record.status == "SYNCED") {
                    showToast("Data monitoring dihapus dari perangkat & spreadsheet")
                } else {
                    showToast("Data monitoring dihapus dari antrean")
                }
            } else {
                showToast("Dihapus lokal. Gagal hapus spreadsheet: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun deleteMonitoringById(id: Long) {
        viewModelScope.launch {
            repository.deleteMonitoringById(id, _monitoringUrl.value)
            showToast("Data monitoring dihapus")
        }
    }

    fun updateMonitoringRecord(record: MonitoringRecord) {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = repository.updateMonitoringRecord(record, _monitoringUrl.value)
            _isSyncing.value = false
            if (res.isSuccess) {
                if (record.status == "SYNCED") {
                    showToast("Perubahan monitoring tersimpan & diperbarui di spreadsheet!")
                } else {
                    showToast("Perubahan data monitoring disimpan")
                }
            } else {
                showToast("Tersimpan lokal. Gagal update spreadsheet: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun clearPendingMonitoring() {
        viewModelScope.launch {
            repository.clearPendingMonitoring()
            showToast("Antrean siap kirim dikosongkan")
        }
    }

    fun sendPendingMonitoring() {
        viewModelScope.launch {
            val items = pendingMonitoring.value
            if (items.isEmpty()) {
                showToast("Antrean kosong, tidak ada data untuk dikirim")
                return@launch
            }
            _isSyncing.value = true
            val result = repository.sendMonitoringBatch(_monitoringUrl.value, items)
            _isSyncing.value = false
            if (result.isSuccess) {
                showToast("Sukses mengirim ${result.getOrNull() ?: items.size} baris ke Spreadsheet!")
            } else {
                showToast("Gagal kirim: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    // Identifikasi SKU Draft Rows manipulation
    fun addSkuRow() {
        val current = _skuDraftRows.value.toMutableList()
        current.add(SkuDraftRow())
        _skuDraftRows.value = current
    }

    fun removeSkuRow(rowId: String) {
        val current = _skuDraftRows.value.toMutableList()
        if (current.size <= 1) {
            showToast("Minimal harus ada 1 baris SKU")
            return
        }
        current.removeAll { it.id == rowId }
        _skuDraftRows.value = current
    }

    fun updateSkuRow(rowId: String, transform: (SkuDraftRow) -> SkuDraftRow) {
        val current = _skuDraftRows.value.toMutableList()
        val index = current.indexOfFirst { it.id == rowId }
        if (index != -1) {
            current[index] = transform(current[index])
            _skuDraftRows.value = current
        }
    }

    private val searchJobs = mutableMapOf<String, Job>()

    fun searchSkuFast(query: String): List<SkuMasterItem> {
        return repository.searchSkusFast(query)
    }

    fun searchSkuForRow(rowId: String, query: String) {
        searchJobs[rowId]?.cancel()

        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) {
            updateSkuRow(rowId) { it.copy(suggestions = emptyList()) }
            return
        }

        // Instant local search in 0ms without delay or network blocking
        val instantResults = repository.searchSkusFast(cleanQuery)
        updateSkuRow(rowId) { it.copy(suggestions = instantResults) }
    }

    fun fetchMasterSkusFromSpreadsheet() {
        viewModelScope.launch {
            if (_identifikasiUrl.value.isBlank()) {
                showToast("URL Spreadsheet Identifikasi belum diatur di menu Pengaturan")
                return@launch
            }
            _isSyncing.value = true
            val res = repository.syncMasterSkus(_identifikasiUrl.value)
            _isSyncing.value = false
            if (res.isSuccess) {
                val count = res.getOrThrow()
                showToast("Sukses unduh $count Master SKU barang dari Spreadsheet!")
            } else {
                showToast("Gagal memuat Master SKU: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun fetchStoresFromSpreadsheet() {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = repository.syncAllStoresFromRemote(_identifikasiUrl.value, _monitoringUrl.value)
            _isSyncing.value = false
            if (res.isSuccess) {
                val tokoCount = res.getOrThrow()
                showToast("Sukses sinkron: $tokoCount toko dari spreadsheet!")
            } else {
                showToast("Gagal memuat toko: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun resetSkuRows() {
        _skuDraftRows.value = listOf(SkuDraftRow())
    }

    fun saveIdentifikasiBatch(
        timestamp: String,
        tim: String,
        pic: String,
        toko: String,
        sumber: String
    ) {
        viewModelScope.launch {
            if (tim.isBlank() || pic.isBlank() || toko.isBlank()) {
                showToast("TIM, PIC, dan Toko wajib dipilih!")
                return@launch
            }

            val drafts = _skuDraftRows.value
            val validItems = mutableListOf<IdentifikasiRecord>()
            for ((idx, draft) in drafts.withIndex()) {
                if (draft.sku.isBlank() || draft.qtySistem.isBlank() || draft.qtyFisik.isBlank()) {
                    showToast("Baris ${idx + 1}: SKU, Qty Sistem, dan Qty Fisik wajib diisi!")
                    return@launch
                }
                val krit = draft.effectiveKriteria
                if (krit.isBlank()) {
                    showToast("Baris ${idx + 1}: Kriteria belum diisi!")
                    return@launch
                }
                validItems.add(
                    IdentifikasiRecord(
                        timestamp = timestamp,
                        tim = tim,
                        pic = pic,
                        toko = toko,
                        sumber = sumber,
                        sku = draft.sku.trim(),
                        nama = draft.nama.trim(),
                        qtySistem = draft.sistemNum,
                        qtyFisik = draft.fisikNum,
                        selisih = draft.selisihQty,
                        hargaSatuan = draft.hargaSatuan,
                        selisihRp = draft.selisihRp,
                        kriteria = krit,
                        keterangan = draft.keterangan.trim(),
                        status = "LOCAL"
                    )
                )
            }

            _isSyncing.value = true
            val result = repository.saveIdentifikasiBatch(
                timestamp = timestamp,
                tim = tim,
                pic = pic,
                toko = toko,
                sumber = sumber,
                items = validItems,
                url = _identifikasiUrl.value
            )
            _isSyncing.value = false

            if (result.isSuccess) {
                showToast("Berhasil menyimpan ${validItems.size} rekaman SKU ke spreadsheet & riwayat!")
                resetSkuRows()
            } else {
                showToast("Tersimpan di riwayat. Info sync spreadsheet: ${result.exceptionOrNull()?.message}")
                resetSkuRows()
            }
        }
    }

    fun deleteIdentifikasiRecord(record: IdentifikasiRecord) {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = repository.deleteIdentifikasi(record, _identifikasiUrl.value)
            _isSyncing.value = false
            if (res.isSuccess) {
                if (record.remoteRow > 0) {
                    showToast("Data temuan berhasil dihapus dari riwayat & spreadsheet")
                } else {
                    showToast("Data temuan lokal berhasil dihapus")
                }
            } else {
                showToast("Dihapus lokal. Gagal hapus spreadsheet: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun updateIdentifikasiRecord(record: IdentifikasiRecord) {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = repository.updateIdentifikasi(record, _identifikasiUrl.value)
            _isSyncing.value = false
            if (res.isSuccess) {
                showToast("Perubahan temuan berhasil disimpan & disinkronkan!")
            } else {
                showToast("Tersimpan lokal. Gagal sinkron spreadsheet: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun refreshIdentifikasiFromRemote() {
        viewModelScope.launch {
            _isSyncing.value = true
            val storeRes = repository.syncAllStoresFromRemote(_identifikasiUrl.value, _monitoringUrl.value)
            val recRes = repository.refreshIdentifikasiRecordsOnly(_identifikasiUrl.value)
            if (recRes.isSuccess) {
                _isSyncing.value = false
                val dataCount = recRes.getOrThrow()
                val tokoCount = storeRes.getOrNull() ?: stores.value.size
                showToast("Sinkron sukses: $dataCount temuan & $tokoCount toko")
            } else {
                // Fallback to bootstrap if records endpoint failed
                val res = repository.fetchIdentifikasiFromRemote(_identifikasiUrl.value)
                _isSyncing.value = false
                if (res.isSuccess) {
                    val (tokoCount, dataCount) = res.getOrThrow()
                    showToast("Sinkron sukses: $dataCount temuan & $tokoCount toko")
                } else {
                    showToast("Gagal refresh: ${res.exceptionOrNull()?.message}")
                }
            }
        }
    }

    suspend fun searchMasterSku(query: String): List<SkuMasterItem> {
        return repository.searchSkusFast(query)
    }

    fun addNewStore(id: String, name: String, spv: String = "", region: String = "") {
        viewModelScope.launch {
            val store = StoreItem(id.trim(), name.trim(), spv.trim(), region.trim(), "AKTIF")
            repository.addStore(store)
            showToast("Toko baru ditambahkan: $name")
        }
    }

    fun saveConfigUrls(monUrl: String, idenUrl: String) {
        viewModelScope.launch {
            _monitoringUrl.value = monUrl.trim()
            _identifikasiUrl.value = idenUrl.trim()
            repository.setConfig("monitoring_api_url", monUrl.trim())
            repository.setConfig("identifikasi_api_url", idenUrl.trim())
            showToast("Pengaturan URL disimpan")
            testConnection(monUrl.trim())
        }
    }

    fun testConnection(url: String) {
        viewModelScope.launch {
            _connectionStatus.value = "Menghubungkan…"
            val res = repository.testConnection(url)
            if (res.isSuccess && res.getOrNull() == true) {
                _connectionStatus.value = "Terhubung"
            } else {
                _connectionStatus.value = "Gagal Terhubung"
            }
        }
    }

    fun refreshMonitoringFromRemote() {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = repository.fetchMonitoringFromRemote(_monitoringUrl.value)
            _isSyncing.value = false
            if (res.isSuccess) {
                val (tokoCount, dataCount) = res.getOrThrow()
                showToast("Sinkron sukses: $tokoCount toko, $dataCount baris riwayat")
            } else {
                showToast("Gagal refresh: ${res.exceptionOrNull()?.message}")
            }
        }
    }

    fun exportMonitoringCsv(): String {
        val list = allMonitoring.value
        val sb = StringBuilder()
        sb.append("No;Tanggal;Location;Kategori;Stok Sistem;Stok Fisik;Selisih;PIC PI;Status\n")
        list.forEachIndexed { i, r ->
            sb.append("${i + 1};${r.tanggalTxt};\"${r.location}\";\"${r.kategori}\";${r.sistem};${r.fisik};${r.selisih};\"${r.pic}\";${r.status}\n")
        }
        return sb.toString()
    }

    fun exportIdentifikasiCsv(): String {
        val list = allIdentifikasi.value
        val sb = StringBuilder()
        sb.append("No;Waktu;TIM;PIC;Toko;SKU;Nama Item;Sistem;Fisik;Selisih;Harga Satuan;Selisih Rp;Kriteria;Keterangan;Sumber\n")
        list.forEachIndexed { i, r ->
            sb.append("${i + 1};${r.timestamp};\"${r.tim}\";\"${r.pic}\";\"${r.toko}\";\"${r.sku}\";\"${r.nama}\";${r.qtySistem};${r.qtyFisik};${r.selisih};${r.hargaSatuan};${r.selisihRp};\"${r.kriteria}\";\"${r.keterangan}\";\"${r.sumber}\"\n")
        }
        return sb.toString()
    }
}
