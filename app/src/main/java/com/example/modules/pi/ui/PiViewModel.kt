package com.example.modules.pi.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.modules.pi.data.local.PiEntity
import com.example.modules.pi.data.model.ChecklistItem
import com.example.modules.pi.data.model.ChecklistPercentagesPayload
import com.example.modules.pi.data.model.ChecklistRowsPayload
import com.example.modules.pi.data.model.DefaultData
import com.example.modules.pi.data.model.ExtraControl
import com.example.modules.pi.data.model.HistoryItem
import com.example.modules.pi.data.model.PhotosPayload
import com.example.modules.pi.data.model.PiPayload
import com.example.modules.pi.data.model.StoreInfo
import com.example.modules.pi.data.model.TableData
import com.example.modules.pi.data.repository.PiRepository
import com.example.modules.pi.util.CurrencyFormatter
import com.example.modules.pi.util.DateUtils
import com.example.modules.pi.util.ImageUtils
import com.example.modules.pi.util.PdfGenerator
import com.example.modules.pi.util.PdfReportData
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class PiUiState(
    val idPi: String = DateUtils.generatePiId(),
    val isEditMode: Boolean = false,
    val namaToko: String = "",
    val tglPi: String = DateUtils.getCurrentIsoDate(),
    val perStart: String = DateUtils.getCurrentIsoDate(),
    val perEnd: String = DateUtils.getCurrentIsoDate(),
    val groupPi: String = "",
    val sistem: String = "",
    val fisik: String = "",
    val omset: String = "",
    val btk: String = "0",
    val selisih: String = "0",
    val totalPbhReward: String = "0",
    val pctSebelum: String = "0%",
    val pctSaat: String = "0%",
    val checklistSebelum: List<ChecklistItem> = DefaultData.createDefaultChecklistSebelum(),
    val checklistSaat: List<ChecklistItem> = DefaultData.createDefaultChecklistSaat(),
    val catatan: String = "",
    val repNamaToko: String = "",
    val repStokSystem: String = "",
    val repStokDisplay: String = "",
    val repStokBuffer: String = "",
    val repPersenBuffer: String = "0%",
    val imgBuffer1Base64: String = "",
    val imgBuffer2Base64: String = "",
    val imgDisplay1Base64: String = "",
    val imgDisplay2Base64: String = "",
    val stores: List<StoreInfo> = DefaultData.DEFAULT_STORES,
    val remoteHistory: List<HistoryItem> = emptyList(),
    val localDocuments: List<PiEntity> = emptyList(),
    val isLoadingStores: Boolean = false,
    val isLoadingHistory: Boolean = false,
    val isSubmitting: Boolean = false,
    val webAppUrl: String = "",
    val autoFormatTableKotak: Boolean = true,
    val templateSebelum: List<ChecklistItem> = DefaultData.createDefaultChecklistSebelum(),
    val templateSaat: List<ChecklistItem> = DefaultData.createDefaultChecklistSaat(),
    val showPdfPreview: Boolean = false,
    val pdfPreviewBitmap: android.graphics.Bitmap? = null,
    val pdfPreviewFile: java.io.File? = null,
    val statusMessage: String? = null
)

class PiViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PiRepository(application)
    private val _uiState = MutableStateFlow(PiUiState(webAppUrl = repository.getWebAppUrl()))
    val uiState: StateFlow<PiUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<String>()
    val eventFlow: SharedFlow<String> = _eventFlow.asSharedFlow()

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val checklistListType = Types.newParameterizedType(List::class.java, ChecklistItem::class.java)
    private val syncMutex = Mutex()

    init {
        loadCustomTemplates()
        recalculateFormValues()
        observeLocalData()
        loadStores(showAlert = false)
        observeNetworkAndAutoSync()
    }

    private fun loadCustomTemplates() {
        viewModelScope.launch {
            val tSebelum = repository.getTemplateChecklist("sebelum")
            val tSaat = repository.getTemplateChecklist("saat")
            _uiState.update { state ->
                val initSebelum = if (!state.isEditMode) tSebelum.map { it.copy(realisasi = "", keterangan = "") } else state.checklistSebelum
                val initSaat = if (!state.isEditMode) tSaat.map { it.copy(realisasi = "", keterangan = "") } else state.checklistSaat
                state.copy(
                    templateSebelum = tSebelum,
                    templateSaat = tSaat,
                    checklistSebelum = initSebelum,
                    checklistSaat = initSaat
                )
            }
            recalculateChecklistPercentages()
        }
    }

    private fun observeLocalData() {
        viewModelScope.launch {
            repository.getAllStores().collect { storeEntities ->
                val converted = storeEntities.map { StoreInfo(it.namaToko, it.kodeToko) }
                val jadwalCached = runCatching {
                    com.example.modules.jadwalpi.data.remote.JadwalPiRepository(getApplication())
                        .getCachedDataset()
                        ?.stores
                        .orEmpty()
                        .map { StoreInfo(it.nama, it.kode) }
                }.getOrDefault(emptyList())
                val merged = DefaultData.mergeAndNormalizeStores(
                    converted,
                    jadwalCached,
                    DefaultData.DEFAULT_STORES
                )
                if (merged.isNotEmpty()) {
                    _uiState.update { it.copy(stores = merged) }
                }
            }
        }
        viewModelScope.launch {
            repository.getAllLocalDocuments().collect { docs ->
                _uiState.update { it.copy(localDocuments = docs) }
            }
        }
    }

    fun onNamaTokoChanged(newNama: String) {
        _uiState.update { it.copy(namaToko = newNama, repNamaToko = newNama) }
    }

    fun onRepNamaTokoChanged(newNama: String) {
        _uiState.update { it.copy(repNamaToko = newNama) }
    }

    fun onTglPiChanged(newDate: String) {
        _uiState.update { it.copy(tglPi = newDate) }
    }

    fun onPeriodeChanged(start: String, end: String) {
        _uiState.update { it.copy(perStart = start, perEnd = end) }
    }

    fun onGroupPiChanged(newGroup: String) {
        _uiState.update { it.copy(groupPi = newGroup) }
    }

    fun onSistemChanged(input: String) {
        val digits = input.filter { it.isDigit() }
        _uiState.update { it.copy(sistem = digits) }
        recalculateFormValues()
    }

    fun onFisikChanged(input: String) {
        val digits = input.filter { it.isDigit() }
        _uiState.update { it.copy(fisik = digits) }
        recalculateFormValues()
    }

    fun onOmsetChanged(input: String) {
        val digits = input.filter { it.isDigit() }
        _uiState.update { it.copy(omset = digits) }
        recalculateFormValues()
    }

    fun onTotalPbhRewardChanged(input: String) {
        val digits = input.filter { it.isDigit() }
        _uiState.update { it.copy(totalPbhReward = digits) }
    }

    fun onCatatanChanged(text: String) {
        _uiState.update { it.copy(catatan = text) }
    }

    fun onRepStokSystemChanged(text: String) {
        val digits = text.filter { it.isDigit() }
        _uiState.update { it.copy(repStokSystem = digits) }
    }

    fun onRepStokDisplayChanged(text: String) {
        val digits = text.filter { it.isDigit() }
        _uiState.update { it.copy(repStokDisplay = digits) }
    }

    fun onRepStokBufferChanged(text: String) {
        val digits = text.filter { it.isDigit() }
        _uiState.update { it.copy(repStokBuffer = digits) }
    }

    fun onRepPersenBufferChanged(text: String) {
        _uiState.update { it.copy(repPersenBuffer = text) }
    }

    fun onPctSebelumChanged(text: String) {
        _uiState.update { it.copy(pctSebelum = text) }
    }

    fun onPctSaatChanged(text: String) {
        _uiState.update { it.copy(pctSaat = text) }
    }

    fun onToggleAutoFormatKotak(enabled: Boolean) {
        _uiState.update { it.copy(autoFormatTableKotak = enabled) }
    }

    private fun recalculateFormValues() {
        _uiState.update { state ->
            val sistemVal = CurrencyFormatter.parseRupiah(state.sistem)
            val fisikVal = CurrencyFormatter.parseRupiah(state.fisik)
            val omsetVal = CurrencyFormatter.parseRupiah(state.omset)
            val selisihVal = fisikVal - sistemVal
            val btkVal = (omsetVal * 0.0035).toLong()
            val totalPbhRewardVal = if (selisihVal > 0) 0L else (btkVal + selisihVal)

            state.copy(
                selisih = CurrencyFormatter.formatRupiah(selisihVal),
                btk = CurrencyFormatter.formatRupiah(btkVal),
                totalPbhReward = CurrencyFormatter.formatRupiah(totalPbhRewardVal)
            )
        }
    }

    private fun recalculateChecklistPercentages() {
        _uiState.update { state ->
            val pctSebelum = DefaultData.calculatePercentageFromItems(state.checklistSebelum)
            val pctSaat = DefaultData.calculatePercentageFromItems(state.checklistSaat)
            state.copy(
                pctSebelum = pctSebelum,
                pctSaat = pctSaat
            )
        }
    }

    fun updateChecklistItem(isSebelum: Boolean, index: Int, updatedItem: ChecklistItem) {
        _uiState.update { state ->
            if (isSebelum) {
                val list = state.checklistSebelum.toMutableList()
                if (index in list.indices) list[index] = updatedItem
                state.copy(checklistSebelum = list)
            } else {
                val list = state.checklistSaat.toMutableList()
                if (index in list.indices) list[index] = updatedItem
                state.copy(checklistSaat = list)
            }
        }
        recalculateChecklistPercentages()
    }

    fun updateTemplateItem(isSebelum: Boolean, index: Int, updatedItem: ChecklistItem) {
        _uiState.update { state ->
            if (isSebelum) {
                val list = state.templateSebelum.toMutableList()
                if (index in list.indices) list[index] = updatedItem
                state.copy(templateSebelum = list)
            } else {
                val list = state.templateSaat.toMutableList()
                if (index in list.indices) list[index] = updatedItem
                state.copy(templateSaat = list)
            }
        }
    }

    fun addTemplateItem(isSebelum: Boolean, newItem: ChecklistItem) {
        _uiState.update { state ->
            if (isSebelum) {
                val list = state.templateSebelum.toMutableList()
                list.add(newItem)
                state.copy(templateSebelum = list)
            } else {
                val list = state.templateSaat.toMutableList()
                list.add(newItem)
                state.copy(templateSaat = list)
            }
        }
    }

    fun deleteTemplateItem(isSebelum: Boolean, index: Int) {
        _uiState.update { state ->
            if (isSebelum) {
                val list = state.templateSebelum.toMutableList()
                if (index in list.indices) list.removeAt(index)
                state.copy(templateSebelum = list)
            } else {
                val list = state.templateSaat.toMutableList()
                if (index in list.indices) list.removeAt(index)
                state.copy(templateSaat = list)
            }
        }
    }

    fun saveCustomChecklistTemplate(isSebelum: Boolean) {
        viewModelScope.launch {
            val type = if (isSebelum) "sebelum" else "saat"
            val items = if (isSebelum) _uiState.value.templateSebelum else _uiState.value.templateSaat
            repository.saveTemplateChecklist(type, items)
            _eventFlow.emit("Template Ceklis ${if (isSebelum) "Sebelum PI" else "Saat PI"} berhasil disimpan!")
        }
    }

    fun resetTemplateChecklistToDefault(isSebelum: Boolean) {
        viewModelScope.launch {
            val type = if (isSebelum) "sebelum" else "saat"
            repository.resetTemplateChecklist(type)
            val defaultItems = if (isSebelum) DefaultData.createDefaultChecklistSebelum() else DefaultData.createDefaultChecklistSaat()
            _uiState.update { state ->
                if (isSebelum) state.copy(templateSebelum = defaultItems)
                else state.copy(templateSaat = defaultItems)
            }
            _eventFlow.emit("Template Ceklis ${if (isSebelum) "Sebelum PI" else "Saat PI"} dikembalikan ke default.")
        }
    }

    fun applyTemplateToCurrentForm(isSebelum: Boolean) {
        _uiState.update { state ->
            if (isSebelum) state.copy(checklistSebelum = state.templateSebelum)
            else state.copy(checklistSaat = state.templateSaat)
        }
        recalculateChecklistPercentages()
        viewModelScope.launch {
            _eventFlow.emit("Template Ceklis ${if (isSebelum) "Sebelum PI" else "Saat PI"} diterapkan ke form saat ini.")
        }
    }

    fun setPhotoUri(slot: String, uri: Uri?, context: Context) {
        if (uri == null) return
        viewModelScope.launch {
            val base64 = ImageUtils.uriToBase64(context, uri) ?: ""
            _uiState.update { state ->
                when (slot) {
                    "buffer1" -> state.copy(imgBuffer1Base64 = base64)
                    "buffer2" -> state.copy(imgBuffer2Base64 = base64)
                    "display1" -> state.copy(imgDisplay1Base64 = base64)
                    "display2" -> state.copy(imgDisplay2Base64 = base64)
                    else -> state
                }
            }
        }
    }

    fun clearPhoto(slot: String) {
        _uiState.update { state ->
            when (slot) {
                "buffer1" -> state.copy(imgBuffer1Base64 = "")
                "buffer2" -> state.copy(imgBuffer2Base64 = "")
                "display1" -> state.copy(imgDisplay1Base64 = "")
                "display2" -> state.copy(imgDisplay2Base64 = "")
                else -> state
            }
        }
    }

    fun resetToNewDocument() {
        val newId = DateUtils.generatePiId()
        _uiState.update { state ->
            state.copy(
                idPi = newId,
                isEditMode = false,
                namaToko = "",
                tglPi = DateUtils.getCurrentIsoDate(),
                perStart = DateUtils.getCurrentIsoDate(),
                perEnd = DateUtils.getCurrentIsoDate(),
                groupPi = "",
                sistem = "",
                fisik = "",
                omset = "",
                btk = "0",
                selisih = "0",
                totalPbhReward = "0",
                pctSebelum = "0%",
                pctSaat = "0%",
                checklistSebelum = state.templateSebelum.map { it.copy(realisasi = "", keterangan = "") },
                checklistSaat = state.templateSaat.map { it.copy(realisasi = "", keterangan = "") },
                catatan = "",
                repNamaToko = "",
                repStokSystem = "",
                repStokDisplay = "",
                repStokBuffer = "",
                repPersenBuffer = "0%",
                imgBuffer1Base64 = "",
                imgBuffer2Base64 = "",
                imgDisplay1Base64 = "",
                imgDisplay2Base64 = "",
                statusMessage = "Mode Berita Acara Baru diaktifkan (ID: $newId)"
            )
        }
        recalculateFormValues()
        recalculateChecklistPercentages()
    }

    fun prefillFromSchedule(namaToko: String, tglPiIso: String, groupPi: String) {
        val newId = DateUtils.generatePiId()
        val cleanDate = tglPiIso.take(10).ifBlank { DateUtils.getCurrentIsoDate() }
        val trimmedStore = namaToko.trim()
        _uiState.update { state ->
            val matchedStore = state.stores.find {
                it.namaToko.equals(trimmedStore, ignoreCase = true) ||
                    (!it.kodeToko.isNullOrBlank() && trimmedStore.contains(it.kodeToko, ignoreCase = true))
            }?.namaToko ?: trimmedStore

            state.copy(
                idPi = newId,
                isEditMode = false,
                namaToko = matchedStore,
                tglPi = cleanDate,
                perStart = cleanDate,
                perEnd = cleanDate,
                groupPi = groupPi.trim(),
                sistem = "",
                fisik = "",
                omset = "",
                btk = "0",
                selisih = "0",
                totalPbhReward = "0",
                pctSebelum = "0%",
                pctSaat = "0%",
                checklistSebelum = state.templateSebelum.map { it.copy(realisasi = "", keterangan = "") },
                checklistSaat = state.templateSaat.map { it.copy(realisasi = "", keterangan = "") },
                catatan = "",
                repNamaToko = matchedStore,
                repStokSystem = "",
                repStokDisplay = "",
                repStokBuffer = "",
                repPersenBuffer = "0%",
                imgBuffer1Base64 = "",
                imgBuffer2Base64 = "",
                imgDisplay1Base64 = "",
                imgDisplay2Base64 = "",
                statusMessage = "Form disiapkan dari Jadwal PI: $matchedStore"
            )
        }
        recalculateFormValues()
        recalculateChecklistPercentages()
    }

    fun loadStores(showAlert: Boolean) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingStores = true) }
            val result = repository.fetchMasterTokoFromSheets()
            _uiState.update { it.copy(isLoadingStores = false) }
            if (result.isSuccess) {
                val stores = result.getOrNull() ?: emptyList()
                if (stores.isNotEmpty()) {
                    _uiState.update { state ->
                        val matched = stores.find { it.namaToko.equals(state.namaToko, ignoreCase = true) }
                        state.copy(
                            stores = stores,
                            namaToko = matched?.namaToko ?: state.namaToko,
                            repNamaToko = matched?.namaToko ?: state.repNamaToko
                        )
                    }
                    if (showAlert) _eventFlow.emit("Master Toko berhasil dimuat: ${stores.size} toko.")
                }
            } else if (showAlert) {
                _eventFlow.emit("Tidak dapat memuat Master Toko: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun addCustomStore(nama: String, kode: String?) {
        viewModelScope.launch {
            val trimmedNama = nama.trim()
            if (trimmedNama.isNotBlank()) {
                val list = _uiState.value.stores.toMutableList()
                if (!list.any { it.namaToko.equals(trimmedNama, ignoreCase = true) }) {
                    val newStore = StoreInfo(trimmedNama, kode?.trim())
                    list.add(0, newStore)
                    repository.saveCustomStores(listOf(newStore))
                    _uiState.update { it.copy(stores = list, namaToko = trimmedNama, repNamaToko = trimmedNama) }
                    _eventFlow.emit("Toko '$trimmedNama' berhasil ditambahkan.")
                }
            }
        }
    }

    fun loadHistory() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHistory = true) }
            val result = repository.fetchHistoryFromSheets()
            _uiState.update { state ->
                state.copy(
                    isLoadingHistory = false,
                    remoteHistory = result.getOrNull() ?: emptyList()
                )
            }
            if (result.isFailure) {
                _eventFlow.emit("Gagal memuat riwayat Sheets: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun deleteDocument(idPi: String) {
        viewModelScope.launch {
            repository.deleteLocalDocument(idPi)
            _uiState.update { state ->
                state.copy(
                    remoteHistory = state.remoteHistory.filter { it.idPi != idPi }
                )
            }
            _eventFlow.emit("Dokumen $idPi berhasil dihapus.")
        }
    }

    fun loadDetailForEdit(idPi: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val remoteResult = repository.fetchDetailFromSheets(idPi)
            val remoteData = remoteResult.getOrNull()
            if (remoteData != null) {
                applyPayloadToState(remoteData)
                _uiState.update { it.copy(isSubmitting = false, isEditMode = true) }
                _eventFlow.emit("Data Berita Acara $idPi berhasil dimuat untuk diedit.")
            } else {
                val localDoc = repository.getLocalDocument(idPi)
                if (localDoc != null) {
                    applyEntityToState(localDoc)
                    _uiState.update { it.copy(isSubmitting = false, isEditMode = true) }
                    _eventFlow.emit("Data lokal Berita Acara $idPi dimuat untuk diedit.")
                } else {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _eventFlow.emit("Data detail tidak ditemukan untuk ID: $idPi")
                }
            }
        }
    }

    private fun applyPayloadToState(payload: PiPayload) {
        val f = payload.fields
        _uiState.update { state ->
            val sebelum = if (payload.checklistRows.sebelum.isNotEmpty()) {
                payload.checklistRows.sebelum
            } else {
                state.checklistSebelum
            }
            val saat = if (payload.checklistRows.saat.isNotEmpty()) {
                payload.checklistRows.saat
            } else {
                state.checklistSaat
            }

            state.copy(
                idPi = payload.idPi,
                namaToko = f["namaToko"] ?: payload.namaToko,
                tglPi = f["tglPiInput"] ?: state.tglPi,
                perStart = f["perStart"] ?: state.perStart,
                perEnd = f["perEnd"] ?: state.perEnd,
                groupPi = f["groupPi"] ?: state.groupPi,
                sistem = (f["sistem"] ?: state.sistem).filter { it.isDigit() },
                fisik = (f["fisik"] ?: state.fisik).filter { it.isDigit() },
                omset = (f["omset"] ?: state.omset).filter { it.isDigit() },
                btk = f["btk"] ?: state.btk,
                selisih = payload.selisih.ifBlank { f["selisih"] ?: state.selisih },
                totalPbhReward = f["totalPbhReward"] ?: f["adjustment"] ?: state.totalPbhReward,
                catatan = payload.catatan.ifBlank { f["catatan"] ?: state.catatan },
                repNamaToko = f["repNamaToko"] ?: state.repNamaToko,
                repStokSystem = (f["repStokSystem"] ?: state.repStokSystem).filter { it.isDigit() },
                repStokDisplay = (f["repStokDisplay"] ?: state.repStokDisplay).filter { it.isDigit() },
                repStokBuffer = (f["repStokBuffer"] ?: state.repStokBuffer).filter { it.isDigit() },
                repPersenBuffer = f["repPersenBuffer"] ?: state.repPersenBuffer,
                checklistSebelum = sebelum,
                checklistSaat = saat,
                imgBuffer1Base64 = payload.photos.stokBuffer1.ifBlank { state.imgBuffer1Base64 },
                imgBuffer2Base64 = payload.photos.stokBuffer2.ifBlank { state.imgBuffer2Base64 },
                imgDisplay1Base64 = payload.photos.stokDisplay1.ifBlank { state.imgDisplay1Base64 },
                imgDisplay2Base64 = payload.photos.stokDisplay2.ifBlank { state.imgDisplay2Base64 }
            )
        }
        recalculateFormValues()
        recalculateChecklistPercentages()
    }

    private fun applyEntityToState(doc: PiEntity) {
        val adapter = moshi.adapter<List<ChecklistItem>>(checklistListType)
        val sebelum = try {
            adapter.fromJson(doc.checklistSebelumJson) ?: DefaultData.createDefaultChecklistSebelum()
        } catch (e: Exception) {
            DefaultData.createDefaultChecklistSebelum()
        }
        val saat = try {
            adapter.fromJson(doc.checklistSaatJson) ?: DefaultData.createDefaultChecklistSaat()
        } catch (e: Exception) {
            DefaultData.createDefaultChecklistSaat()
        }

        _uiState.update { state ->
            state.copy(
                idPi = doc.idPi,
                namaToko = doc.namaToko,
                tglPi = doc.tglPi,
                perStart = doc.perStart,
                perEnd = doc.perEnd,
                groupPi = doc.groupPi,
                sistem = if (doc.stokSistem != 0L) Math.abs(doc.stokSistem).toString() else "",
                fisik = if (doc.stokFisik != 0L) Math.abs(doc.stokFisik).toString() else "",
                omset = if (doc.omset != 0L) Math.abs(doc.omset).toString() else "",
                btk = CurrencyFormatter.formatRupiah(doc.btk),
                selisih = CurrencyFormatter.formatRupiah(doc.selisih),
                totalPbhReward = CurrencyFormatter.formatRupiah(doc.adjustment),
                pctSebelum = doc.pctSebelum,
                pctSaat = doc.pctSaat,
                catatan = doc.catatan,
                repNamaToko = doc.repNamaToko,
                repStokSystem = doc.repStokSystem.filter { it.isDigit() },
                repStokDisplay = doc.repStokDisplay.filter { it.isDigit() },
                repStokBuffer = doc.repStokBuffer.filter { it.isDigit() },
                repPersenBuffer = doc.repPersenBuffer,
                checklistSebelum = sebelum,
                checklistSaat = saat,
                imgBuffer1Base64 = doc.buffer1Base64,
                imgBuffer2Base64 = doc.buffer2Base64,
                imgDisplay1Base64 = doc.display1Base64,
                imgDisplay2Base64 = doc.display2Base64
            )
        }
        recalculateFormValues()
        recalculateChecklistPercentages()
    }

    fun buildCurrentPayload(): PiPayload {
        val s = _uiState.value
        val tglIndo = DateUtils.formatTanggalIndo(s.tglPi)
        val perIndo = DateUtils.formatPeriodeIndo(s.perStart, s.perEnd)

        val fields = mutableMapOf(
            "namaToko" to s.namaToko,
            "tglPiInput" to s.tglPi,
            "perStart" to s.perStart,
            "perEnd" to s.perEnd,
            "groupPi" to s.groupPi,
            "sistem" to s.sistem,
            "fisik" to s.fisik,
            "omset" to s.omset,
            "btk" to s.btk,
            "selisih" to s.selisih,
            "adjustment" to s.totalPbhReward,
            "totalPbhReward" to s.totalPbhReward,
            "catatan" to s.catatan,
            "repNamaToko" to s.repNamaToko,
            "repStokSystem" to s.repStokSystem,
            "repStokDisplay" to s.repStokDisplay,
            "repStokBuffer" to s.repStokBuffer,
            "repPersenBuffer" to s.repPersenBuffer
        )

        val globalTable = TableData(
            index = 2,
            title = "I. HASIL PI GLOBAL",
            rows = listOf(
                listOf("NO", "URAIAN", "TOTAL (Rp)"),
                listOf("1", "Realisasi Stok System toko", CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(s.sistem))),
                listOf("2", "Realisasi Stok Fisik ( Hasil PI)", CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(s.fisik))),
                listOf("3", "Omset periode", CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(s.omset))),
                listOf("4", "BTK 0.35%", s.btk),
                listOf("5", "Selisih stok sistem vs hasil PI (+/-)", s.selisih),
                listOf("6", "Total PBH/Reward", s.totalPbhReward)
            )
        )

        val sebelumTable = TableData(
            index = 3,
            title = "II. CEKLIST KEGIATAN SEBELUM PI DILAKSANAKAN",
            rows = s.checklistSebelum.map {
                listOf(it.no, it.uraian, it.dueDate, it.target, it.realisasi, it.keterangan)
            }
        )

        val saatTable = TableData(
            index = 4,
            title = "III. CEKLIST KEGIATAN PADA SAAT PI BERLANGSUNG",
            rows = s.checklistSaat.map {
                listOf(it.no, it.uraian, it.dueDate, it.target, it.realisasi, it.keterangan)
            }
        )

        val stokTable = TableData(
            index = 5,
            title = "LAPORAN STOK TOKO",
            rows = listOf(
                listOf("NAMA TOKO", s.repNamaToko),
                listOf("STOK SYSTEM", if (s.repStokSystem.isBlank()) "0" else CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(s.repStokSystem))),
                listOf("STOK TERDISPLAY", if (s.repStokDisplay.isBlank()) "0" else CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(s.repStokDisplay))),
                listOf("STOK BUFFER", if (s.repStokBuffer.isBlank()) "0" else CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(s.repStokBuffer))),
                listOf("% BUFFER", s.repPersenBuffer)
            )
        )

        return PiPayload(
            idPi = s.idPi,
            judul = "BERITA ACARA PHYSICAL INVENTORY (PI)",
            waktuClient = DateUtils.getCurrentIsoDateTime(),
            namaToko = s.namaToko,
            tglPiDisplay = tglIndo,
            periodeDisplay = perIndo,
            selisih = s.selisih,
            fields = fields,
            extraControls = listOf(
                ExtraControl(key = "CATATAN_PI", label = "Catatan PI", value = s.catatan)
            ),
            tables = listOf(globalTable, sebelumTable, saatTable, stokTable),
            checklistRows = ChecklistRowsPayload(sebelum = s.checklistSebelum, saat = s.checklistSaat),
            checklistPercentages = ChecklistPercentagesPayload(sebelum = s.pctSebelum, saat = s.pctSaat),
            photos = PhotosPayload(
                stokBuffer1 = s.imgBuffer1Base64,
                stokBuffer2 = s.imgBuffer2Base64,
                stokDisplay1 = s.imgDisplay1Base64,
                stokDisplay2 = s.imgDisplay2Base64
            ),
            tabelGlobal = globalTable,
            checklistSebelum = sebelumTable,
            checklistSaat = saatTable,
            laporanStok = stokTable,
            catatan = s.catatan
        )
    }

    private fun buildPayloadFromEntity(doc: PiEntity): PiPayload {
        val adapter = moshi.adapter<List<ChecklistItem>>(checklistListType)
        val sebelum = try {
            adapter.fromJson(doc.checklistSebelumJson) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        val saat = try {
            adapter.fromJson(doc.checklistSaatJson) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val fields = mapOf(
            "idPi" to doc.idPi,
            "namaToko" to doc.namaToko,
            "tglPiInput" to doc.tglPi,
            "tglPiDisplay" to doc.tglPiDisplay,
            "periodeDisplay" to doc.periodeDisplay,
            "groupPi" to doc.groupPi,
            "sistem" to CurrencyFormatter.formatRupiah(doc.stokSistem),
            "fisik" to CurrencyFormatter.formatRupiah(doc.stokFisik),
            "omset" to CurrencyFormatter.formatRupiah(doc.omset),
            "btk" to CurrencyFormatter.formatRupiah(doc.btk),
            "selisih" to CurrencyFormatter.formatRupiah(doc.selisih),
            "adjustment" to CurrencyFormatter.formatRupiah(doc.adjustment),
            "totalPbhReward" to CurrencyFormatter.formatRupiah(doc.adjustment),
            "catatan" to doc.catatan,
            "repNamaToko" to doc.repNamaToko,
            "repStokSystem" to doc.repStokSystem,
            "repStokDisplay" to doc.repStokDisplay,
            "repStokBuffer" to doc.repStokBuffer,
            "repPersenBuffer" to doc.repPersenBuffer
        )

        val globalTable = TableData(
            index = 2,
            title = "I. HASIL PI GLOBAL",
            rows = listOf(
                listOf("NO", "URAIAN", "TOTAL (Rp)"),
                listOf("1", "Realisasi Stok System toko", CurrencyFormatter.formatRupiah(doc.stokSistem)),
                listOf("2", "Realisasi Stok Fisik ( Hasil PI)", CurrencyFormatter.formatRupiah(doc.stokFisik)),
                listOf("3", "Omset periode", CurrencyFormatter.formatRupiah(doc.omset)),
                listOf("4", "BTK 0.35%", CurrencyFormatter.formatRupiah(doc.btk)),
                listOf("5", "Selisih stok sistem vs hasil PI (+/-)", CurrencyFormatter.formatRupiah(doc.selisih)),
                listOf("6", "Total PBH/Reward", CurrencyFormatter.formatRupiah(doc.adjustment))
            )
        )

        val sebelumTable = TableData(
            index = 3,
            title = "II. CEKLIST KEGIATAN SEBELUM PI DILAKSANAKAN",
            rows = sebelum.map {
                listOf(it.no, it.uraian, it.dueDate, it.target, it.realisasi, it.keterangan)
            }
        )

        val saatTable = TableData(
            index = 4,
            title = "III. CEKLIST KEGIATAN PADA SAAT PI BERLANGSUNG",
            rows = saat.map {
                listOf(it.no, it.uraian, it.dueDate, it.target, it.realisasi, it.keterangan)
            }
        )

        val stokTable = TableData(
            index = 5,
            title = "LAPORAN STOK TOKO",
            rows = listOf(
                listOf("NAMA TOKO", doc.repNamaToko),
                listOf("STOK SYSTEM", CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(doc.repStokSystem))),
                listOf("STOK TERDISPLAY", CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(doc.repStokDisplay))),
                listOf("STOK BUFFER", CurrencyFormatter.formatRupiah(CurrencyFormatter.parseRupiah(doc.repStokBuffer))),
                listOf("% BUFFER", doc.repPersenBuffer)
            )
        )

        return PiPayload(
            idPi = doc.idPi,
            judul = "BERITA ACARA PHYSICAL INVENTORY (PI)",
            waktuClient = DateUtils.getCurrentIsoDateTime(),
            namaToko = doc.namaToko,
            tglPiDisplay = doc.tglPiDisplay,
            periodeDisplay = doc.periodeDisplay,
            selisih = CurrencyFormatter.formatRupiah(doc.selisih),
            fields = fields,
            extraControls = listOf(
                ExtraControl(key = "CATATAN_PI", label = "Catatan PI", value = doc.catatan)
            ),
            tables = listOf(globalTable, sebelumTable, saatTable, stokTable),
            checklistRows = ChecklistRowsPayload(sebelum = sebelum, saat = saat),
            checklistPercentages = ChecklistPercentagesPayload(sebelum = doc.pctSebelum, saat = doc.pctSaat),
            photos = PhotosPayload(
                stokBuffer1 = doc.buffer1Base64,
                stokBuffer2 = doc.buffer2Base64,
                stokDisplay1 = doc.display1Base64,
                stokDisplay2 = doc.display2Base64
            ),
            tabelGlobal = globalTable,
            checklistSebelum = sebelumTable,
            checklistSaat = saatTable,
            laporanStok = stokTable,
            catatan = doc.catatan
        )
    }

    private fun observeNetworkAndAutoSync() {
        viewModelScope.launch {
            repository.observeNetworkAvailability()
                .distinctUntilChanged()
                .collect { isOnline ->
                    if (isOnline) {
                        syncPendingDocuments(silent = true)
                    }
                }
        }
    }

    fun syncPendingDocuments(silent: Boolean = false) {
        viewModelScope.launch {
            syncMutex.withLock {
                if (!repository.isNetworkAvailable()) {
                    if (!silent) _eventFlow.emit("Tidak ada koneksi internet. Sinkronisasi akan berjalan otomatis saat online.")
                    return@withLock
                }
                val unsynced = repository.getUnsyncedDocuments()
                if (unsynced.isEmpty()) {
                    if (!silent) _eventFlow.emit("Semua dokumen lokal sudah tersinkronisasi.")
                    return@withLock
                }
                var countSuccess = 0
                for (doc in unsynced) {
                    val payload = buildPayloadFromEntity(doc)
                    val res = repository.submitToSheets(payload)
                    if (res.isSuccess) {
                        repository.markAsSynced(doc.idPi)
                        countSuccess++
                    }
                }
                if (countSuccess > 0) {
                    _eventFlow.emit("Sinkronisasi otomatis berhasil: $countSuccess dokumen tersinkron ke Google Sheets!")
                    loadHistory()
                }
            }
        }
    }

    suspend fun saveToLocal(isSynced: Boolean = false) {
        val s = _uiState.value
        val adapter = moshi.adapter<List<ChecklistItem>>(checklistListType)
        val entity = PiEntity(
            idPi = s.idPi,
            namaToko = s.namaToko,
            tglPi = s.tglPi,
            tglPiDisplay = DateUtils.formatTanggalIndo(s.tglPi),
            perStart = s.perStart,
            perEnd = s.perEnd,
            periodeDisplay = DateUtils.formatPeriodeIndo(s.perStart, s.perEnd),
            groupPi = s.groupPi,
            stokSistem = CurrencyFormatter.parseRupiah(s.sistem),
            stokFisik = CurrencyFormatter.parseRupiah(s.fisik),
            omset = CurrencyFormatter.parseRupiah(s.omset),
            btk = CurrencyFormatter.parseRupiah(s.btk),
            selisih = CurrencyFormatter.parseRupiah(s.selisih),
            adjustment = CurrencyFormatter.parseRupiah(s.totalPbhReward),
            pctSebelum = s.pctSebelum,
            pctSaat = s.pctSaat,
            catatan = s.catatan,
            kotaTanggal = DateUtils.getCityDateFormatted(dateStr = s.tglPi),
            repNamaToko = s.repNamaToko,
            repStokSystem = s.repStokSystem,
            repStokDisplay = s.repStokDisplay,
            repStokBuffer = s.repStokBuffer,
            repPersenBuffer = s.repPersenBuffer,
            checklistSebelumJson = adapter.toJson(s.checklistSebelum),
            checklistSaatJson = adapter.toJson(s.checklistSaat),
            buffer1Base64 = s.imgBuffer1Base64,
            buffer2Base64 = s.imgBuffer2Base64,
            display1Base64 = s.imgDisplay1Base64,
            display2Base64 = s.imgDisplay2Base64,
            isSynced = isSynced
        )
        repository.saveLocalDocument(entity)
    }

    fun submitToGoogleSheets(onComplete: ((Boolean) -> Unit)? = null) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            syncMutex.withLock {
                _uiState.update { it.copy(isSubmitting = true) }
                val payload = buildCurrentPayload()
                // 1. Simpan ke lokal terlebih dahulu
                saveToLocal(isSynced = false)

                // 2. Jika offline, beri tahu pengguna bahwa data tersimpan di lokal dan akan otomatis sinkron saat online
                if (!repository.isNetworkAvailable()) {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _eventFlow.emit("Tersimpan di lokal (Offline). Data akan otomatis disinkronkan saat terhubung kembali ke jaringan.")
                    onComplete?.invoke(true)
                    return@withLock
                }

                // 3. Jika online, langsung upload ke Sheets
                val result = repository.submitToSheets(payload)
                _uiState.update { it.copy(isSubmitting = false) }
                if (result.isSuccess) {
                    saveToLocal(isSynced = true)
                    _uiState.update { it.copy(isEditMode = true) }
                    _eventFlow.emit("Berhasil disimpan dan tersinkronisasi ke Google Sheets! ID: ${payload.idPi}")
                    onComplete?.invoke(true)
                } else {
                    val err = result.exceptionOrNull()?.message ?: "Gagal terhubung"
                    _eventFlow.emit("Tersimpan di draft lokal! Belum tersinkron ke Sheets ($err). Akan dicoba kembali otomatis saat jaringan stabil.")
                    onComplete?.invoke(true)
                }
            }
        }
    }

    fun generateAndSharePdf(context: Context) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            syncMutex.withLock {
                _uiState.update { it.copy(isSubmitting = true) }
                try {
                    val s = _uiState.value
                    val payload = buildCurrentPayload()
                    saveToLocal(isSynced = false)
                    val remoteResult = repository.submitToSheets(payload)
                    if (remoteResult.isSuccess) {
                        saveToLocal(isSynced = true)
                        _uiState.update { it.copy(isEditMode = true) }
                        _eventFlow.emit("Berhasil disimpan ke Google Sheets! Menyiapkan pratinjau...")
                    } else {
                        val err = remoteResult.exceptionOrNull()?.message ?: "Gagal terhubung"
                        _eventFlow.emit("Sheets ($err). Draft tersimpan lokal. Menyiapkan pratinjau...")
                    }

                    val data = PdfReportData(
                        idPi = s.idPi,
                        namaToko = s.namaToko,
                        tglPiDisplay = DateUtils.formatTanggalIndo(s.tglPi),
                        periodeDisplay = DateUtils.formatPeriodeIndo(s.perStart, s.perEnd),
                        groupPi = s.groupPi,
                        sistem = s.sistem,
                        fisik = s.fisik,
                        omset = s.omset,
                        btk = s.btk,
                        selisih = s.selisih,
                        totalPbhReward = s.totalPbhReward,
                        pctSebelum = s.pctSebelum,
                        pctSaat = s.pctSaat,
                        checklistSebelum = s.checklistSebelum,
                        checklistSaat = s.checklistSaat,
                        catatan = s.catatan,
                        kotaTanggal = DateUtils.getCityDateFormatted(dateStr = s.tglPi)
                    )

                    val file = withContext(Dispatchers.IO) { PdfGenerator.generatePdf(context, data) }
                    val bitmap = withContext(Dispatchers.IO) { PdfGenerator.renderPdfPreview(file) }
                    _uiState.update {
                        it.copy(
                            pdfPreviewFile = file,
                            pdfPreviewBitmap = bitmap,
                            showPdfPreview = true
                        )
                    }
                } catch (e: Exception) {
                    _eventFlow.emit("Gagal membuat PDF: ${e.message}")
                } finally {
                    _uiState.update { it.copy(isSubmitting = false) }
                }
            }
        }
    }

    fun printDocumentFromHistory(
        context: Context,
        idPi: String,
        preferLocal: Boolean = false
    ) {
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    pdfPreviewFile = null,
                    pdfPreviewBitmap = null,
                    showPdfPreview = true
                )
            }
            try {
                val reportData: PdfReportData? = if (preferLocal) {
                    val localDoc = repository.getLocalDocument(idPi)
                    if (localDoc != null) {
                        buildPdfReportDataFromEntity(localDoc)
                    } else {
                        repository.fetchDetailFromSheets(idPi).getOrNull()?.let { buildPdfReportDataFromPayload(it) }
                    }
                } else {
                    val remoteData = repository.fetchDetailFromSheets(idPi).getOrNull()
                    if (remoteData != null) {
                        buildPdfReportDataFromPayload(remoteData)
                    } else {
                        repository.getLocalDocument(idPi)?.let { buildPdfReportDataFromEntity(it) }
                    }
                }

                if (reportData == null) {
                    _uiState.update { it.copy(showPdfPreview = false) }
                    _eventFlow.emit("Data dokumen $idPi tidak ditemukan untuk dicetak.")
                    return@launch
                }

                val file = withContext(Dispatchers.IO) { PdfGenerator.generatePdf(context, reportData) }
                val bitmap = withContext(Dispatchers.IO) { PdfGenerator.renderPdfPreview(file) }
                _uiState.update {
                    it.copy(
                        pdfPreviewFile = file,
                        pdfPreviewBitmap = bitmap,
                        showPdfPreview = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(showPdfPreview = false) }
                _eventFlow.emit("Gagal menyiapkan PDF: ${e.message}")
            } finally {
                _uiState.update { it.copy(isSubmitting = false) }
            }
        }
    }

    private fun buildPdfReportDataFromPayload(payload: PiPayload): PdfReportData {
        val f = payload.fields
        val sebelum = payload.checklistRows.sebelum.ifEmpty { DefaultData.createDefaultChecklistSebelum() }
        val saat = payload.checklistRows.saat.ifEmpty { DefaultData.createDefaultChecklistSaat() }
        val sistemRaw = (f["sistem"] ?: "").filter { it.isDigit() }
        val fisikRaw = (f["fisik"] ?: "").filter { it.isDigit() }
        val omsetRaw = (f["omset"] ?: "").filter { it.isDigit() }
        val sistemVal = CurrencyFormatter.parseRupiah(sistemRaw)
        val fisikVal = CurrencyFormatter.parseRupiah(fisikRaw)
        val omsetVal = CurrencyFormatter.parseRupiah(omsetRaw)
        val selisihVal = fisikVal - sistemVal
        val btkVal = (omsetVal * 0.0035).toLong()
        val totalPbhVal = if (selisihVal > 0) 0L else (btkVal + selisihVal)

        val tglInput = f["tglPiInput"].orEmpty()
        val tglDisplay = payload.tglPiDisplay.ifBlank { f["tglPiDisplay"].orEmpty() }
            .ifBlank { if (tglInput.isNotBlank()) DateUtils.formatTanggalIndo(tglInput) else "-" }
        val perDisplay = payload.periodeDisplay.ifBlank { f["periodeDisplay"].orEmpty() }
            .ifBlank { DateUtils.formatPeriodeIndo(f["perStart"].orEmpty(), f["perEnd"].orEmpty()) }
        val kotaTanggal = if (tglInput.isNotBlank()) {
            DateUtils.getCityDateFormatted(dateStr = tglInput)
        } else {
            DateUtils.getCityDateFormatted()
        }

        return PdfReportData(
            idPi = payload.idPi,
            namaToko = f["namaToko"]?.ifBlank { payload.namaToko } ?: payload.namaToko,
            tglPiDisplay = tglDisplay,
            periodeDisplay = perDisplay,
            groupPi = f["groupPi"].orEmpty(),
            sistem = sistemRaw,
            fisik = fisikRaw,
            omset = omsetRaw,
            btk = f["btk"].orEmpty().ifBlank { CurrencyFormatter.formatRupiah(btkVal) },
            selisih = payload.selisih.ifBlank { f["selisih"].orEmpty() }.ifBlank { CurrencyFormatter.formatRupiah(selisihVal) },
            totalPbhReward = (f["totalPbhReward"] ?: f["adjustment"]).orEmpty().ifBlank { CurrencyFormatter.formatRupiah(totalPbhVal) },
            pctSebelum = payload.checklistPercentages.sebelum.ifBlank { DefaultData.calculatePercentageFromItems(sebelum) },
            pctSaat = payload.checklistPercentages.saat.ifBlank { DefaultData.calculatePercentageFromItems(saat) },
            checklistSebelum = sebelum,
            checklistSaat = saat,
            catatan = payload.catatan.ifBlank { f["catatan"].orEmpty() },
            kotaTanggal = kotaTanggal
        )
    }

    private fun buildPdfReportDataFromEntity(doc: PiEntity): PdfReportData {
        val adapter = moshi.adapter<List<ChecklistItem>>(checklistListType)
        val sebelum = try {
            adapter.fromJson(doc.checklistSebelumJson)?.ifEmpty { DefaultData.createDefaultChecklistSebelum() }
                ?: DefaultData.createDefaultChecklistSebelum()
        } catch (_: Exception) {
            DefaultData.createDefaultChecklistSebelum()
        }
        val saat = try {
            adapter.fromJson(doc.checklistSaatJson)?.ifEmpty { DefaultData.createDefaultChecklistSaat() }
                ?: DefaultData.createDefaultChecklistSaat()
        } catch (_: Exception) {
            DefaultData.createDefaultChecklistSaat()
        }

        return PdfReportData(
            idPi = doc.idPi,
            namaToko = doc.namaToko,
            tglPiDisplay = doc.tglPiDisplay.ifBlank { DateUtils.formatTanggalIndo(doc.tglPi) },
            periodeDisplay = doc.periodeDisplay.ifBlank { DateUtils.formatPeriodeIndo(doc.perStart, doc.perEnd) },
            groupPi = doc.groupPi,
            sistem = if (doc.stokSistem != 0L) Math.abs(doc.stokSistem).toString() else "",
            fisik = if (doc.stokFisik != 0L) Math.abs(doc.stokFisik).toString() else "",
            omset = if (doc.omset != 0L) Math.abs(doc.omset).toString() else "",
            btk = CurrencyFormatter.formatRupiah(doc.btk),
            selisih = CurrencyFormatter.formatRupiah(doc.selisih),
            totalPbhReward = CurrencyFormatter.formatRupiah(doc.adjustment),
            pctSebelum = doc.pctSebelum.ifBlank { DefaultData.calculatePercentageFromItems(sebelum) },
            pctSaat = doc.pctSaat.ifBlank { DefaultData.calculatePercentageFromItems(saat) },
            checklistSebelum = sebelum,
            checklistSaat = saat,
            catatan = doc.catatan,
            kotaTanggal = doc.kotaTanggal.ifBlank { DateUtils.getCityDateFormatted(dateStr = doc.tglPi) }
        )
    }

    fun dismissPdfPreview() {
        _uiState.update { it.copy(showPdfPreview = false) }
    }

    fun printCurrentPdf(context: Context) {
        val file = _uiState.value.pdfPreviewFile
        if (file != null) {
            PdfGenerator.printPdfWithPrintManager(context, file)
        }
    }

    fun shareCurrentPdf(context: Context) {
        val file = _uiState.value.pdfPreviewFile
        if (file != null) {
            PdfGenerator.sharePdf(context, file)
        }
    }

    fun openCurrentPdf(context: Context) {
        val file = _uiState.value.pdfPreviewFile
        if (file != null) {
            PdfGenerator.openPdf(context, file)
        }
    }

    fun updateWebAppUrl(newUrl: String) {
        repository.saveWebAppUrl(newUrl)
        _uiState.update { it.copy(webAppUrl = newUrl) }
        viewModelScope.launch {
            _eventFlow.emit("URL Google Apps Script diperbarui.")
        }
    }
}
