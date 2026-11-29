package com.example.modules.stockopname.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.modules.stockopname.data.local.StockOpnameDatabase
import com.example.modules.stockopname.data.model.StockOpname
import com.example.modules.stockopname.data.model.StockOpnameConstants
import com.example.modules.stockopname.data.remote.GasRepository
import com.example.modules.stockopname.util.FormatUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StockOpnameUiState(
    val currentId: String = FormatUtils.generateRecordId(),
    val isEditMode: Boolean = false,
    val tanggal: String = FormatUtils.getTodayDateIso(),
    val toko: String = "",
    val timToko: String = "",
    val timIC: String = "",
    val isSpvHadir: Boolean = true,
    val keteranganSpv: String = "",
    val stokSistemText: String = "",
    val stokHitungText: String = "",
    val selisih: Long = 0L,
    val checklist: List<Boolean> = List(11) { false },
    val isLainnyaChecked: Boolean = false,
    val lainnyaItems: List<String> = emptyList(),
    val usulanItems: List<String> = listOf(""),
    val tokoList: List<String> = StockOpnameConstants.DEFAULT_TOKO_LIST,
    val isLoadingStores: Boolean = false,
    val riwayatList: List<StockOpname> = emptyList(),
    val riwayatQuery: String = "",
    val isLoadingRiwayat: Boolean = false,
    val isSaving: Boolean = false,
    val isOnline: Boolean = true,
    val statusMessage: String? = null,
    val statusType: String? = null
)

class StockOpnameViewModel(application: Application) : AndroidViewModel(application) {
    private val db = StockOpnameDatabase.getDatabase(application)
    private val repository = GasRepository(application, db.stockOpnameDao())

    private val _uiState = MutableStateFlow(StockOpnameUiState())
    val uiState: StateFlow<StockOpnameUiState> = _uiState.asStateFlow()

    init {
        observeLocalRiwayat()
        observeNetworkAndAutoSync()
        loadInitialData()
    }

    private fun normalizeAndSortRiwayat(list: List<StockOpname>): List<StockOpname> {
        val sorted = list.sortedByDescending {
            FormatUtils.parseSortTimeMillis(it.timestamp, it.id, it.tanggal)
        }
        val seenBaseIds = mutableSetOf<String>()
        val deduped = mutableListOf<StockOpname>()
        for (item in sorted) {
            val baseId = item.id.replace(Regex("_\\d+$"), "").trim().ifBlank { item.id }
            if (seenBaseIds.add(baseId)) {
                deduped.add(item.copy(id = baseId))
            }
        }
        return deduped
    }

    private fun observeLocalRiwayat() {
        viewModelScope.launch {
            repository.getAllRecordsFlow().collect { localList ->
                _uiState.update { state ->
                    state.copy(riwayatList = normalizeAndSortRiwayat(localList))
                }
            }
        }
    }

    private fun observeNetworkAndAutoSync() {
        viewModelScope.launch {
            repository.observeNetworkAvailability()
                .distinctUntilChanged()
                .collect { online ->
                    _uiState.update { it.copy(isOnline = online) }
                    if (online) {
                        syncPendingRecords(silent = true)
                    }
                }
        }
    }

    private fun loadInitialData() {
        refreshTokoList()
        loadRiwayat()
    }

    fun refreshTokoList() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingStores = true) }
            val stores = repository.fetchTokoList()
            _uiState.update { it.copy(tokoList = stores, isLoadingStores = false) }
        }
    }

    fun loadRiwayat() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingRiwayat = true) }
            val result = repository.fetchRiwayat()
            result.onSuccess { list ->
                _uiState.update {
                    it.copy(
                        riwayatList = normalizeAndSortRiwayat(list),
                        isLoadingRiwayat = false
                    )
                }
            }.onFailure {
                _uiState.update { it.copy(isLoadingRiwayat = false) }
            }
        }
    }

    fun syncPendingRecords(silent: Boolean = false) {
        viewModelScope.launch {
            if (!repository.isNetworkAvailable()) {
                if (!silent) {
                    _uiState.update {
                        it.copy(
                            statusMessage = "Tidak ada koneksi internet. Data tetap aman tersimpan di lokal.",
                            statusType = "error"
                        )
                    }
                }
                return@launch
            }
            val res = repository.syncPendingRecords()
            val count = res.getOrNull() ?: 0
            if (count > 0) {
                _uiState.update {
                    it.copy(
                        statusMessage = "Sinkronisasi otomatis berhasil: $count BA tersinkron ke Google Sheets!",
                        statusType = "success"
                    )
                }
                loadRiwayat()
            } else if (!silent) {
                _uiState.update {
                    it.copy(
                        statusMessage = "Semua data BA sudah tersinkron dengan Google Sheets.",
                        statusType = "success"
                    )
                }
            }
        }
    }

    fun onTanggalChanged(newDate: String) {
        _uiState.update { it.copy(tanggal = newDate) }
    }

    fun onTokoChanged(newToko: String) {
        _uiState.update { it.copy(toko = newToko) }
    }

    fun onTimTokoChanged(text: String) {
        val filtered = text.filter { it.isDigit() }
        _uiState.update { it.copy(timToko = filtered) }
    }

    fun onTimICChanged(text: String) {
        val filtered = text.filter { it.isDigit() }
        _uiState.update { it.copy(timIC = filtered) }
    }

    fun onSpvHadirChanged(hadir: Boolean) {
        _uiState.update {
            it.copy(
                isSpvHadir = hadir,
                keteranganSpv = if (hadir) "" else it.keteranganSpv
            )
        }
    }

    fun onKeteranganSpvChanged(text: String) {
        _uiState.update { it.copy(keteranganSpv = text) }
    }

    fun onStokSistemChanged(rawText: String) {
        val digits = rawText.filter { it.isDigit() }
        val parsed = digits.toLongOrNull() ?: 0L
        val hitungParsed = FormatUtils.parseRibuan(_uiState.value.stokHitungText)
        val newSelisih = hitungParsed - parsed
        _uiState.update {
            it.copy(
                stokSistemText = digits,
                selisih = newSelisih
            )
        }
    }

    fun onStokHitungChanged(rawText: String) {
        val digits = rawText.filter { it.isDigit() }
        val parsed = digits.toLongOrNull() ?: 0L
        val sistemParsed = FormatUtils.parseRibuan(_uiState.value.stokSistemText)
        val newSelisih = parsed - sistemParsed
        _uiState.update {
            it.copy(
                stokHitungText = digits,
                selisih = newSelisih
            )
        }
    }

    fun toggleChecklistItem(index: Int) {
        if (index in 0 until 11) {
            val updated = _uiState.value.checklist.toMutableList()
            updated[index] = !updated[index]
            _uiState.update { it.copy(checklist = updated) }
        }
    }

    fun toggleLainnya(checked: Boolean) {
        _uiState.update {
            it.copy(
                isLainnyaChecked = checked,
                lainnyaItems = if (checked && it.lainnyaItems.isEmpty()) listOf("") else if (!checked) emptyList() else it.lainnyaItems
            )
        }
    }

    fun addLainnyaItem() {
        val current = _uiState.value.lainnyaItems.toMutableList()
        current.add("")
        _uiState.update { it.copy(lainnyaItems = current, isLainnyaChecked = true) }
    }

    fun updateLainnyaItem(index: Int, text: String) {
        val current = _uiState.value.lainnyaItems.toMutableList()
        if (index in 0 until current.size) {
            current[index] = text
            _uiState.update { it.copy(lainnyaItems = current) }
        }
    }

    fun removeLainnyaItem(index: Int) {
        val current = _uiState.value.lainnyaItems.toMutableList()
        if (index in 0 until current.size) {
            current.removeAt(index)
            val checked = current.isNotEmpty()
            _uiState.update { it.copy(lainnyaItems = current, isLainnyaChecked = checked) }
        }
    }

    fun addUsulanItem() {
        val current = _uiState.value.usulanItems.toMutableList()
        current.add("")
        _uiState.update { it.copy(usulanItems = current) }
    }

    fun updateUsulanItem(index: Int, text: String) {
        val current = _uiState.value.usulanItems.toMutableList()
        if (index in 0 until current.size) {
            current[index] = text
            _uiState.update { it.copy(usulanItems = current) }
        }
    }

    fun removeUsulanItem(index: Int) {
        val current = _uiState.value.usulanItems.toMutableList()
        if (index in 0 until current.size) {
            current.removeAt(index)
            if (current.isEmpty()) current.add("")
            _uiState.update { it.copy(usulanItems = current) }
        }
    }

    fun onSearchRiwayat(query: String) {
        _uiState.update { it.copy(riwayatQuery = query) }
    }

    fun startNewRecord() {
        _uiState.update {
            it.copy(
                currentId = FormatUtils.generateRecordId(),
                isEditMode = false,
                tanggal = FormatUtils.getTodayDateIso(),
                toko = "",
                timToko = "",
                timIC = "",
                isSpvHadir = true,
                keteranganSpv = "",
                stokSistemText = "",
                stokHitungText = "",
                selisih = 0L,
                checklist = List(11) { false },
                isLainnyaChecked = false,
                lainnyaItems = emptyList(),
                usulanItems = listOf(""),
                statusMessage = "Formulir baru siap diisi",
                statusType = "success"
            )
        }
    }

    fun prefillFromSchedule(toko: String, tanggalIso: String) {
        val cleanDate = tanggalIso.take(10).ifBlank { FormatUtils.getTodayDateIso() }
        val trimmedToko = toko.trim()
        _uiState.update { state ->
            val matchedToko = state.tokoList.find {
                it.equals(trimmedToko, ignoreCase = true) ||
                    (trimmedToko.contains("-") && it.startsWith(trimmedToko.substringBefore("-").trim(), ignoreCase = true))
            } ?: trimmedToko

            state.copy(
                currentId = FormatUtils.generateRecordId(),
                isEditMode = false,
                tanggal = cleanDate,
                toko = matchedToko,
                timToko = "",
                timIC = "",
                isSpvHadir = true,
                keteranganSpv = "",
                stokSistemText = "",
                stokHitungText = "",
                selisih = 0L,
                checklist = List(11) { false },
                isLainnyaChecked = false,
                lainnyaItems = emptyList(),
                usulanItems = listOf(""),
                statusMessage = "Form disiapkan dari Jadwal PI: $matchedToko",
                statusType = "success"
            )
        }
    }

    fun cancelEdit() {
        startNewRecord()
    }

    fun loadRecordForEdit(record: StockOpname) {
        try {
            val clBools = record.checklist.map { it.equals("Ya", ignoreCase = true) }
            val paddedCl = if (clBools.size < 11) clBools + List(11 - clBools.size) { false } else clBools
            val hasLainnya = record.lainnya.isNotEmpty() && record.lainnya.any { it.isNotBlank() }

            _uiState.update {
                val cleanId = record.id.replace(Regex("_\\d+$"), "").trim().ifBlank { record.id }
                it.copy(
                    currentId = cleanId,
                    isEditMode = true,
                    tanggal = record.tanggal.ifBlank { FormatUtils.getTodayDateIso() },
                    toko = record.toko,
                    timToko = record.timToko,
                    timIC = record.timIC,
                    isSpvHadir = record.spvArea.equals("Hadir", ignoreCase = true),
                    keteranganSpv = record.keteranganSpv,
                    stokSistemText = if (record.stokSistem != 0L) Math.abs(record.stokSistem).toString() else "",
                    stokHitungText = if (record.stokHitung != 0L) Math.abs(record.stokHitung).toString() else "",
                    selisih = record.selisih,
                    checklist = paddedCl,
                    isLainnyaChecked = hasLainnya,
                    lainnyaItems = if (hasLainnya) record.lainnya else emptyList(),
                    usulanItems = if (record.usulan.isNotEmpty()) record.usulan else listOf(""),
                    statusMessage = "Mode Edit aktif: ${record.id}",
                    statusType = "success"
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getCurrentStockOpname(): StockOpname {
        val state = _uiState.value
        val clStrings = state.checklist.map { if (it) "Ya" else "" }
        val sSistem = FormatUtils.parseRibuan(state.stokSistemText)
        val sHitung = FormatUtils.parseRibuan(state.stokHitungText)
        val selisih = sHitung - sSistem

        return StockOpname(
            id = state.currentId,
            tanggal = state.tanggal,
            toko = state.toko.trim(),
            timToko = state.timToko.trim(),
            timIC = state.timIC.trim(),
            spvArea = if (state.isSpvHadir) "Hadir" else "Tidak Hadir",
            keteranganSpv = if (state.isSpvHadir) "" else state.keteranganSpv.trim(),
            stokSistem = sSistem,
            stokHitung = sHitung,
            selisih = selisih,
            checklist = clStrings,
            lainnya = state.lainnyaItems.filter { it.isNotBlank() },
            usulan = state.usulanItems.filter { it.isNotBlank() },
            timestamp = FormatUtils.getNowTimestamp(),
            isSynced = false
        )
    }

    fun saveCurrentRecord(onSavedCallback: ((StockOpname) -> Unit)? = null) {
        val state = _uiState.value
        if (state.isSaving) return
        if (state.toko.isBlank()) {
            _uiState.update {
                it.copy(
                    statusMessage = "Peringatan: Nama Toko wajib diisi!",
                    statusType = "error"
                )
            }
            return
        }

        val record = getCurrentStockOpname()
        _uiState.update { it.copy(isSaving = true, statusMessage = "Menyimpan Berita Acara...", statusType = "saving") }

        viewModelScope.launch {
            val result = repository.saveRecord(record, isUpdate = state.isEditMode)
            result.onSuccess { msg ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isEditMode = true,
                        statusMessage = msg,
                        statusType = "success"
                    )
                }
                if (repository.isNetworkAvailable()) {
                    loadRiwayat()
                }
                onSavedCallback?.invoke(record)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        statusMessage = "Gagal simpan: ${err.message}",
                        statusType = "error"
                    )
                }
            }
        }
    }

    fun deleteRecord(id: String) {
        val cleanId = id.replace(Regex("_\\d+$"), "").trim()
        viewModelScope.launch {
            _uiState.update { current ->
                current.copy(
                    riwayatList = current.riwayatList.filter { 
                        it.id != id && it.id.replace(Regex("_\\d+$"), "").trim() != cleanId 
                    }
                )
            }
            if (_uiState.value.currentId == id || _uiState.value.currentId.replace(Regex("_\\d+$"), "").trim() == cleanId) {
                startNewRecord()
            }
            val result = repository.deleteRecord(id)
            result.onSuccess { msg ->
                _uiState.update { it.copy(statusMessage = msg, statusType = "success") }
                loadRiwayat()
            }.onFailure { err ->
                _uiState.update { it.copy(statusMessage = "Gagal menghapus: ${err.message}", statusType = "error") }
                loadRiwayat()
            }
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null, statusType = null) }
    }
}
