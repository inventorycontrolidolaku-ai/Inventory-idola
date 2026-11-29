package com.example.modules.jamlebih.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.modules.jamlebih.data.JamLebihBaRecord
import com.example.modules.jamlebih.data.JamLebihEmployeeEntry
import com.example.modules.jamlebih.data.JamLebihHistoryItem
import com.example.modules.jamlebih.data.JamLebihMasterData
import com.example.modules.jamlebih.data.JamLebihPhotoDraft
import com.example.modules.jamlebih.data.JamLebihRepository
import com.example.modules.jamlebih.data.JamLebihStore
import com.example.modules.jamlebih.data.JamLebihSubmitResult
import com.example.modules.jamlebih.data.JamLebihTeam
import com.example.modules.jamlebih.data.JamLebihTeamMatcher
import com.example.modules.jamlebih.data.JamLebihTimeUtils
import com.example.modules.jamlebih.data.SavedBaJamLebih
import com.example.modules.jamlebih.util.JamLebihPdfHelper
import com.example.modules.pi.util.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class JamLebihUiState(
    val activeTab: Int = 0, // 0 = Input BA, 1 = Upload Foto Menyusul, 2 = Riwayat
    val isLoadingMaster: Boolean = false,
    val isLoadingHistory: Boolean = false,
    val isSubmitting: Boolean = false,
    val isGeneratingPdf: Boolean = false,
    val isOnline: Boolean = true,

    // Master Data
    val teams: List<JamLebihTeam> = emptyList(),
    val stores: List<JamLebihStore> = emptyList(),
    val remoteBaList: List<JamLebihBaRecord> = emptyList(),

    // Form Input BA Jam Lebih
    val baNumber: String = JamLebihTimeUtils.generateAutoBaNumber(JamLebihTimeUtils.todayIso(), emptyList()),
    val baNumberManuallyEdited: Boolean = false,
    val tanggal: String = JamLebihTimeUtils.todayIso(),
    val selectedToko: String = "",
    val selectedTokoAlamat: String = "",
    val selectedTeamId: String = "",
    val selectedTeamName: String = "",
    val catatan: String = "",
    val employeeEntries: List<JamLebihEmployeeEntry> = emptyList(),
    val employeeSearchQuery: String = "",
    val showOnlyTeamMembers: Boolean = true,

    // Foto opsional di Form Input
    val docPhotos: List<JamLebihPhotoDraft> = emptyList(),
    val absensiPhotos: Map<String, JamLebihPhotoDraft> = emptyMap(),

    // Tab 1: Upload Foto Menyusul dengan memilih BA
    val savedBas: List<SavedBaJamLebih> = emptyList(),
    val baSearchQuery: String = "",
    val selectedBaForPhoto: SavedBaJamLebih? = null,
    val followUpDocPhotos: List<JamLebihPhotoDraft> = emptyList(),
    val followUpAbsensiPhotos: Map<String, JamLebihPhotoDraft> = emptyMap(),
    val followUpTeamFilterId: String = "ALL",
    val followUpEmployeeSearch: String = "",

    // Tab 2: Riwayat Spreadsheet
    val historyItems: List<JamLebihHistoryItem> = emptyList(),
    val historySearchQuery: String = "",

    // Dialog hasil & preview PDF lokal (tanpa perlu akun Google Drive)
    val pdfResultDialog: JamLebihSubmitResult? = null,
    val pdfPreviewTitle: String = "",
    val pdfPreviewFile: File? = null,
    val pdfPreviewBitmaps: List<Bitmap> = emptyList(),
    val pdfPreviewRemoteUrl: String = "",
    val masterStatusNote: String = ""
) {
    val selectedEmployees: List<JamLebihEmployeeEntry>
        get() = employeeEntries.filter { it.selected }

    val totalDurationMinutes: Int
        get() = selectedEmployees.sumOf { it.durasiMenit }

    val totalDurationLabel: String
        get() = JamLebihTimeUtils.formatDurationLabel(totalDurationMinutes)

    val pendingPhotoBas: List<SavedBaJamLebih>
        get() = savedBas.filter { !it.photosUploaded }
}

class JamLebihViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = JamLebihRepository(application)
    private val _uiState = MutableStateFlow(JamLebihUiState(isOnline = repository.isNetworkAvailable()))
    val uiState: StateFlow<JamLebihUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<String>()
    val eventFlow: SharedFlow<String> = _eventFlow.asSharedFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val saved = repository.loadSavedBas()
            val cachedMaster = repository.loadCachedMasterData()
            applyMasterAndSaved(cachedMaster, saved, keepExistingSelection = false)
            refreshAll(silent = true)
        }
    }

    fun refreshAll(silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingMaster = true,
                    isLoadingHistory = true,
                    isOnline = repository.isNetworkAvailable()
                )
            }
            val saved = repository.loadSavedBas()
            val masterResult = repository.fetchMasterData()
            val historyResult = repository.fetchHistory()

            masterResult.onSuccess { master ->
                applyMasterAndSaved(master, saved, keepExistingSelection = true)
                _uiState.update {
                    it.copy(
                        isLoadingMaster = false,
                        masterStatusNote = "${master.toko.size} toko • ${master.karyawan.size} karyawan • ${master.tim.size} tim"
                    )
                }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoadingMaster = false) }
                if (!silent) {
                    _eventFlow.emit("Master data offline (${err.message ?: "cek koneksi"})")
                }
            }

            historyResult.onSuccess { items ->
                _uiState.update { it.copy(historyItems = items, isLoadingHistory = false) }
            }.onFailure {
                _uiState.update { it.copy(isLoadingHistory = false) }
            }
        }
    }

    private fun applyMasterAndSaved(
        master: JamLebihMasterData,
        saved: List<SavedBaJamLebih>,
        keepExistingSelection: Boolean
    ) {
        _uiState.update { current ->
            val previousByKey = current.employeeEntries.associateBy { "${it.nip}|${it.nama}" }
            val mergedEmployees = master.karyawan.map { emp ->
                val prev = previousByKey["${emp.nip}|${emp.nama}"]
                if (prev != null && keepExistingSelection) {
                    prev.copy(jabatan = emp.jabatan, timId = emp.timId)
                } else {
                    JamLebihEmployeeEntry(
                        nip = emp.nip,
                        nama = emp.nama,
                        jabatan = emp.jabatan,
                        timId = emp.timId
                    )
                }
            }.toMutableList()

            if (keepExistingSelection) {
                current.employeeEntries
                    .filter { prev -> mergedEmployees.none { it.nip == prev.nip && it.nama.equals(prev.nama, ignoreCase = true) } }
                    .forEach { mergedEmployees.add(it) }
            }

            val defaultTeam = if (current.selectedTeamName.isBlank() && master.tim.isNotEmpty()) {
                master.tim.first()
            } else {
                master.tim.firstOrNull { it.timId == current.selectedTeamId || it.namaTim == current.selectedTeamName }
            }

            val existingIds = saved.map { it.baId } + master.beritaAcara.map { it.baId }
            val autoBa = if (current.baNumberManuallyEdited) {
                current.baNumber
            } else {
                JamLebihTimeUtils.generateAutoBaNumber(current.tanggal, existingIds)
            }

            val stillSelectedBa = current.selectedBaForPhoto?.let { prev ->
                saved.firstOrNull { it.baId == prev.baId } ?: prev
            } ?: saved.firstOrNull { !it.photosUploaded }

            current.copy(
                teams = master.tim,
                stores = master.toko,
                remoteBaList = master.beritaAcara,
                savedBas = saved,
                employeeEntries = mergedEmployees,
                selectedTeamId = defaultTeam?.timId ?: current.selectedTeamId,
                selectedTeamName = defaultTeam?.namaTim ?: current.selectedTeamName,
                baNumber = autoBa,
                selectedBaForPhoto = stillSelectedBa
            )
        }
    }

    fun selectTab(index: Int) {
        _uiState.update { it.copy(activeTab = index) }
    }

    fun onTanggalChanged(isoDate: String) {
        _uiState.update { state ->
            val existingIds = state.savedBas.map { it.baId } + state.remoteBaList.map { it.baId }
            val updatedBa = if (state.baNumberManuallyEdited) {
                state.baNumber
            } else {
                JamLebihTimeUtils.generateAutoBaNumber(isoDate, existingIds)
            }
            state.copy(tanggal = isoDate, baNumber = updatedBa)
        }
    }

    fun onBaNumberChanged(newNumber: String) {
        _uiState.update { it.copy(baNumber = newNumber, baNumberManuallyEdited = true) }
    }

    fun regenerateAutoBaNumber() {
        _uiState.update { state ->
            val existingIds = state.savedBas.map { it.baId } + state.remoteBaList.map { it.baId }
            state.copy(
                baNumber = JamLebihTimeUtils.generateAutoBaNumber(state.tanggal, existingIds),
                baNumberManuallyEdited = false
            )
        }
    }

    fun onStoreSelected(storeName: String, alamat: String = "") {
        val matchedAlamat = alamat.ifBlank {
            _uiState.value.stores.firstOrNull { it.namaToko.equals(storeName, ignoreCase = true) }?.alamat.orEmpty()
        }
        _uiState.update { it.copy(selectedToko = storeName, selectedTokoAlamat = matchedAlamat) }
    }

    fun onTeamSelected(team: JamLebihTeam) {
        _uiState.update { it.copy(selectedTeamId = team.timId, selectedTeamName = team.namaTim) }
    }

    fun onTeamNameManualChanged(name: String) {
        val matched = _uiState.value.teams.firstOrNull {
            it.namaTim.equals(name.trim(), ignoreCase = true) ||
                it.timId.equals(name.trim(), ignoreCase = true)
        }
        _uiState.update {
            it.copy(
                selectedTeamName = name,
                selectedTeamId = matched?.timId ?: ""
            )
        }
    }

    fun onCatatanChanged(value: String) {
        _uiState.update { it.copy(catatan = value) }
    }

    fun onEmployeeSearchChanged(query: String) {
        _uiState.update { it.copy(employeeSearchQuery = query) }
    }

    fun onToggleShowOnlyTeamMembers(onlyTeam: Boolean) {
        _uiState.update { it.copy(showOnlyTeamMembers = onlyTeam) }
    }

    fun toggleEmployeeSelection(nip: String, nama: String) {
        _uiState.update { state ->
            val updated = state.employeeEntries.map { emp ->
                if (emp.nip == nip && emp.nama == nama) {
                    emp.copy(selected = !emp.selected)
                } else {
                    emp
                }
            }
            state.copy(employeeEntries = updated)
        }
    }

    fun selectAllDisplayedEmployees(displayed: List<JamLebihEmployeeEntry>, select: Boolean) {
        val keySet = displayed.map { "${it.nip}|${it.nama}" }.toSet()
        _uiState.update { state ->
            val updated = state.employeeEntries.map { emp ->
                if (keySet.contains("${emp.nip}|${emp.nama}")) emp.copy(selected = select) else emp
            }
            state.copy(employeeEntries = updated)
        }
    }

    fun updateEmployeeTime(nip: String, nama: String, startTime: String, endTime: String) {
        _uiState.update { state ->
            val updated = state.employeeEntries.map { emp ->
                if (emp.nip == nip && emp.nama == nama) {
                    emp.copy(startTime = startTime, endTime = endTime)
                } else {
                    emp
                }
            }
            state.copy(employeeEntries = updated)
        }
    }

    fun applyTimeToAllSelected(startTime: String, endTime: String) {
        _uiState.update { state ->
            val updated = state.employeeEntries.map { emp ->
                if (emp.selected) emp.copy(startTime = startTime, endTime = endTime) else emp
            }
            state.copy(employeeEntries = updated)
        }
    }

    fun addManualEmployee(nama: String, nip: String, jabatan: String, startTime: String, endTime: String) {
        val cleanName = nama.trim()
        if (cleanName.isBlank()) return
        val cleanNip = nip.trim().ifBlank { "EXT-${System.currentTimeMillis() % 10000}" }
        val entry = JamLebihEmployeeEntry(
            nip = cleanNip,
            nama = cleanName,
            jabatan = jabatan.trim().ifBlank { "Tim IC" },
            timId = _uiState.value.selectedTeamId,
            selected = true,
            startTime = startTime,
            endTime = endTime
        )
        _uiState.update { state ->
            state.copy(employeeEntries = listOf(entry) + state.employeeEntries)
        }
    }

    // ================= FOTO DI TAB INPUT BA =================

    fun addFormDocPhoto(context: Context, uri: Uri) {
        if (_uiState.value.docPhotos.size >= 3) {
            viewModelScope.launch { _eventFlow.emit("Maksimal 3 foto kunjungan") }
            return
        }
        viewModelScope.launch {
            val base64 = withContext(Dispatchers.IO) {
                ImageUtils.uriToBase64(context, uri, maxWidth = 1024, maxHeight = 768, quality = 65)
            }
            if (base64.isNullOrBlank()) {
                _eventFlow.emit("Gagal memproses gambar")
                return@launch
            }
            _uiState.update { state ->
                val idx = state.docPhotos.size + 1
                val draft = JamLebihPhotoDraft(
                    id = "doc_${System.currentTimeMillis()}_$idx",
                    name = "kunjungan_${state.baNumber}_$idx.jpg",
                    mimeType = "image/jpeg",
                    base64Data = base64
                )
                state.copy(docPhotos = (state.docPhotos + draft).take(3))
            }
        }
    }

    fun replaceOrSetFormDocPhoto(context: Context, index: Int, uri: Uri) {
        viewModelScope.launch {
            val base64 = withContext(Dispatchers.IO) {
                ImageUtils.uriToBase64(context, uri, maxWidth = 1024, maxHeight = 768, quality = 65)
            }
            if (base64.isNullOrBlank()) {
                _eventFlow.emit("Gagal memproses gambar")
                return@launch
            }
            _uiState.update { state ->
                val list = state.docPhotos.toMutableList()
                val slotNum = if (index in 0 until list.size) index + 1 else list.size + 1
                val draft = JamLebihPhotoDraft(
                    id = "doc_${System.currentTimeMillis()}_$slotNum",
                    name = "kunjungan_${state.baNumber}_$slotNum.jpg",
                    mimeType = "image/jpeg",
                    base64Data = base64
                )
                if (index in 0 until list.size) {
                    list[index] = draft
                } else if (list.size < 3) {
                    list.add(draft)
                }
                state.copy(docPhotos = list.take(3))
            }
        }
    }

    fun removeFormDocPhoto(id: String) {
        _uiState.update { state ->
            state.copy(docPhotos = state.docPhotos.filterNot { it.id == id })
        }
    }

    fun setFormAbsensiPhoto(context: Context, emp: JamLebihEmployeeEntry, uri: Uri) {
        val key = "${emp.nip}|${emp.nama}"
        viewModelScope.launch {
            val base64 = withContext(Dispatchers.IO) {
                ImageUtils.uriToBase64(context, uri, maxWidth = 900, maxHeight = 900, quality = 65)
            }
            if (base64.isNullOrBlank()) {
                _eventFlow.emit("Gagal memproses foto absensi")
                return@launch
            }
            val draft = JamLebihPhotoDraft(
                id = "abs_${emp.nip}_${System.currentTimeMillis()}",
                name = "absensi_${emp.nip.ifBlank { emp.nama }}.jpg",
                mimeType = "image/jpeg",
                base64Data = base64,
                nip = emp.nip,
                employeeName = emp.nama
            )
            _uiState.update { state ->
                // Otomatis tandai karyawan terpilih jika langsung upload foto absensi
                val updatedEmps = state.employeeEntries.map {
                    if ("${it.nip}|${it.nama}" == key) it.copy(selected = true) else it
                }
                state.copy(
                    employeeEntries = updatedEmps,
                    absensiPhotos = state.absensiPhotos + (key to draft)
                )
            }
        }
    }

    fun clearFormAbsensiPhoto(empKey: String) {
        _uiState.update { state ->
            state.copy(absensiPhotos = state.absensiPhotos - empKey)
        }
    }

    // ================= SIMPAN DULU (FOTO MENYUSUL) =================

    fun saveBaForLater() {
        val state = _uiState.value
        val toko = state.selectedToko.trim()
        val selectedEmps = state.selectedEmployees
        if (toko.isBlank()) {
            viewModelScope.launch { _eventFlow.emit("Pilih nama toko terlebih dahulu") }
            return
        }
        if (selectedEmps.isEmpty()) {
            viewModelScope.launch { _eventFlow.emit("Pilih minimal 1 karyawan jam lebih") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val baNum = state.baNumber.trim().ifBlank {
                JamLebihTimeUtils.generateAutoBaNumber(state.tanggal, state.savedBas.map { it.baId })
            }
            val namaBaDesc = "$baNum - $toko"
            var serverBaId = baNum
            var syncedToServer = false

            if (repository.isNetworkAvailable()) {
                val remoteRes = repository.createBeritaAcaraOnServer(
                    namaBa = namaBaDesc,
                    tanggal = state.tanggal,
                    toko = toko
                )
                remoteRes.onSuccess { rec ->
                    if (rec.baId.isNotBlank()) serverBaId = rec.baId
                    syncedToServer = true
                }
            }

            val savedEntry = SavedBaJamLebih(
                baId = serverBaId,
                namaBa = namaBaDesc,
                tanggal = state.tanggal,
                toko = toko,
                teamName = state.selectedTeamName.ifBlank { "Tim IC" },
                catatan = state.catatan.trim(),
                karyawan = selectedEmps,
                photosUploaded = false,
                syncedBaToServer = syncedToServer
            )
            val updatedList = repository.saveOrUpdateSavedBa(savedEntry)
            val existingIds = updatedList.map { it.baId } + state.remoteBaList.map { it.baId }
            val nextBa = JamLebihTimeUtils.generateAutoBaNumber(state.tanggal, existingIds)

            _uiState.update { cur ->
                cur.copy(
                    isSubmitting = false,
                    savedBas = updatedList,
                    selectedBaForPhoto = savedEntry,
                    baNumber = nextBa,
                    baNumberManuallyEdited = false,
                    selectedToko = "",
                    selectedTokoAlamat = "",
                    catatan = "",
                    docPhotos = emptyList(),
                    absensiPhotos = emptyMap(),
                    employeeEntries = cur.employeeEntries.map { it.copy(selected = false) }
                )
            }
            _eventFlow.emit("BA $serverBaId disimpan! Foto kunjungan & absensi bisa di-upload menyusul di tab Upload Foto.")
        }
    }

    // ================= KIRIM LENGKAP LANGSUNG =================

    fun submitCompleteForm() {
        val state = _uiState.value
        val toko = state.selectedToko.trim()
        val selectedEmps = state.selectedEmployees
        if (toko.isBlank()) {
            viewModelScope.launch { _eventFlow.emit("Pilih nama toko terlebih dahulu") }
            return
        }
        if (selectedEmps.isEmpty()) {
            viewModelScope.launch { _eventFlow.emit("Pilih minimal 1 karyawan jam lebih") }
            return
        }
        if (!repository.isNetworkAvailable()) {
            viewModelScope.launch {
                _eventFlow.emit("Tidak ada internet. Gunakan 'Simpan BA Dulu' lalu upload saat online.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val baNum = state.baNumber.trim().ifBlank {
                JamLebihTimeUtils.generateAutoBaNumber(state.tanggal, state.savedBas.map { it.baId })
            }
            val teamName = state.selectedTeamName.ifBlank { "Tim IC" }
            val capturedDocs = state.docPhotos
            val capturedAbs = state.absensiPhotos.values.toList()

            val res = repository.submitJamLebih(
                tanggal = state.tanggal,
                toko = toko,
                team = teamName,
                beritaAcara = baNum,
                catatan = state.catatan.trim(),
                karyawan = selectedEmps,
                dokumentasiPhotos = capturedDocs,
                absensiPhotos = capturedAbs
            )
            res.onSuccess { rawResult ->
                val enrichedResult = rawResult.copy(
                    baId = baNum,
                    tanggal = state.tanggal,
                    toko = toko,
                    teamName = teamName,
                    catatan = state.catatan.trim(),
                    karyawan = selectedEmps,
                    docPhotos = capturedDocs,
                    absensiPhotos = capturedAbs
                )
                val completedEntry = SavedBaJamLebih(
                    baId = baNum,
                    namaBa = "$baNum - $toko",
                    tanggal = state.tanggal,
                    toko = toko,
                    teamName = teamName,
                    catatan = state.catatan.trim(),
                    karyawan = selectedEmps,
                    photosUploaded = true,
                    uploadedDocCount = capturedDocs.size,
                    uploadedAbsensiKeys = capturedAbs.map { "${it.nip}|${it.employeeName}".trim() },
                    submissionId = enrichedResult.submissionId,
                    baPdfUrl = enrichedResult.baPdfUrl,
                    fotoPdfUrl = enrichedResult.fotoPdfUrl,
                    syncedBaToServer = true
                )
                val updatedList = repository.saveOrUpdateSavedBa(completedEntry)
                val existingIds = updatedList.map { it.baId } + state.remoteBaList.map { it.baId }
                val nextBa = JamLebihTimeUtils.generateAutoBaNumber(state.tanggal, existingIds)

                _uiState.update { cur ->
                    cur.copy(
                        isSubmitting = false,
                        savedBas = updatedList,
                        baNumber = nextBa,
                        baNumberManuallyEdited = false,
                        selectedToko = "",
                        selectedTokoAlamat = "",
                        catatan = "",
                        docPhotos = emptyList(),
                        absensiPhotos = emptyMap(),
                        employeeEntries = cur.employeeEntries.map { it.copy(selected = false) },
                        pdfResultDialog = enrichedResult
                    )
                }
                refreshHistoryOnly()
                _eventFlow.emit("Berhasil dikirim ke Google Sheets!")
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                _eventFlow.emit("Gagal mengirim: ${err.message ?: "kesalahan server"}")
            }
        }
    }

    // ================= TAB 1: UPLOAD FOTO MENYUSUL =================

    fun onBaSearchQueryChanged(q: String) {
        _uiState.update { it.copy(baSearchQuery = q) }
    }

    fun onFollowUpTeamFilterChanged(teamId: String) {
        _uiState.update { it.copy(followUpTeamFilterId = teamId) }
    }

    fun onFollowUpEmployeeSearchChanged(q: String) {
        _uiState.update { it.copy(followUpEmployeeSearch = q) }
    }

    fun selectBaForFollowUpPhoto(ba: SavedBaJamLebih) {
        val teamFilter = _uiState.value.teams.firstOrNull {
            it.namaTim.equals(ba.teamName, ignoreCase = true) ||
                it.timId.equals(ba.teamName, ignoreCase = true)
        }?.timId ?: "ALL"
        _uiState.update {
            it.copy(
                selectedBaForPhoto = ba,
                followUpDocPhotos = emptyList(),
                followUpAbsensiPhotos = emptyMap(),
                followUpTeamFilterId = teamFilter,
                followUpEmployeeSearch = ""
            )
        }
    }

    fun selectRemoteBaForFollowUpPhoto(record: JamLebihBaRecord) {
        val existingLocal = _uiState.value.savedBas.firstOrNull {
            it.baId.equals(record.baId, ignoreCase = true)
        }
        val matchedHistory = _uiState.value.historyItems.firstOrNull {
            it.baId.equals(record.baId, ignoreCase = true) ||
                (it.toko.equals(record.toko, ignoreCase = true) && it.tanggal == record.tanggal)
        }
        val effectiveKaryawan = when {
            existingLocal != null && existingLocal.karyawan.isNotEmpty() -> existingLocal.karyawan
            record.karyawan.isNotEmpty() -> record.karyawan
            matchedHistory != null && matchedHistory.karyawanList.isNotEmpty() -> matchedHistory.karyawanList
            else -> emptyList()
        }
        val effectiveTeam = existingLocal?.teamName?.ifBlank { null }
            ?: record.team.ifBlank { null }
            ?: matchedHistory?.team?.ifBlank { null }
            ?: _uiState.value.selectedTeamName.ifBlank { "Tim IC" }

        val hasServerPhoto = matchedHistory?.effectiveFotoPdfUrl?.isNotBlank() == true
        val converted = existingLocal ?: SavedBaJamLebih(
            baId = record.baId,
            namaBa = record.namaBa,
            tanggal = record.tanggal.ifBlank { JamLebihTimeUtils.todayIso() },
            toko = record.toko,
            teamName = effectiveTeam,
            catatan = record.catatan.ifBlank { matchedHistory?.catatan.orEmpty() },
            karyawan = effectiveKaryawan,
            photosUploaded = hasServerPhoto,
            uploadedDocCount = if (hasServerPhoto) 1 else 0,
            submissionId = matchedHistory?.submissionId,
            baPdfUrl = matchedHistory?.baUrl,
            fotoPdfUrl = matchedHistory?.effectiveFotoPdfUrl,
            syncedBaToServer = true
        )
        selectBaForFollowUpPhoto(converted)
    }

    fun jumpToUploadPhotoForBa(ba: SavedBaJamLebih) {
        selectBaForFollowUpPhoto(ba)
        _uiState.update { it.copy(activeTab = 1) }
    }

    fun addFollowUpDocPhoto(context: Context, uri: Uri) {
        if (_uiState.value.followUpDocPhotos.size >= 3) {
            viewModelScope.launch { _eventFlow.emit("Maksimal 3 foto kunjungan") }
            return
        }
        viewModelScope.launch {
            val base64 = withContext(Dispatchers.IO) {
                ImageUtils.uriToBase64(context, uri, maxWidth = 1024, maxHeight = 768, quality = 65)
            }
            if (base64.isNullOrBlank()) {
                _eventFlow.emit("Gagal memproses foto kunjungan")
                return@launch
            }
            val baId = _uiState.value.selectedBaForPhoto?.baId ?: "BA"
            _uiState.update { state ->
                val idx = state.followUpDocPhotos.size + 1
                val draft = JamLebihPhotoDraft(
                    id = "fdoc_${System.currentTimeMillis()}_$idx",
                    name = "kunjungan_${baId}_$idx.jpg",
                    mimeType = "image/jpeg",
                    base64Data = base64
                )
                state.copy(followUpDocPhotos = (state.followUpDocPhotos + draft).take(3))
            }
        }
    }

    fun replaceOrSetFollowUpDocPhoto(context: Context, index: Int, uri: Uri) {
        viewModelScope.launch {
            val base64 = withContext(Dispatchers.IO) {
                ImageUtils.uriToBase64(context, uri, maxWidth = 1024, maxHeight = 768, quality = 65)
            }
            if (base64.isNullOrBlank()) {
                _eventFlow.emit("Gagal memproses foto kunjungan")
                return@launch
            }
            val baId = _uiState.value.selectedBaForPhoto?.baId ?: "BA"
            _uiState.update { state ->
                val list = state.followUpDocPhotos.toMutableList()
                val slotNum = if (index in 0 until list.size) index + 1 else list.size + 1
                val draft = JamLebihPhotoDraft(
                    id = "fdoc_${System.currentTimeMillis()}_$slotNum",
                    name = "kunjungan_${baId}_$slotNum.jpg",
                    mimeType = "image/jpeg",
                    base64Data = base64
                )
                if (index in 0 until list.size) {
                    list[index] = draft
                } else if (list.size < 3) {
                    list.add(draft)
                }
                state.copy(followUpDocPhotos = list.take(3))
            }
        }
    }

    fun removeFollowUpDocPhoto(id: String) {
        _uiState.update { state ->
            state.copy(followUpDocPhotos = state.followUpDocPhotos.filterNot { it.id == id })
        }
    }

    fun setFollowUpAbsensiPhoto(context: Context, key: String, emp: JamLebihEmployeeEntry, uri: Uri) {
        viewModelScope.launch {
            val base64 = withContext(Dispatchers.IO) {
                ImageUtils.uriToBase64(context, uri, maxWidth = 900, maxHeight = 900, quality = 65)
            }
            if (base64.isNullOrBlank()) {
                _eventFlow.emit("Gagal memproses foto absensi")
                return@launch
            }
            val draft = JamLebihPhotoDraft(
                id = "fabs_${key}_${System.currentTimeMillis()}",
                name = "absensi_${emp.nip.ifBlank { emp.nama }}.jpg",
                mimeType = "image/jpeg",
                base64Data = base64,
                nip = emp.nip,
                employeeName = emp.nama
            )
            _uiState.update { state ->
                val curBa = state.selectedBaForPhoto
                val updatedBa = if (curBa != null && curBa.karyawan.none { "${it.nip}|${it.nama}" == key }) {
                    curBa.copy(karyawan = curBa.karyawan + emp.copy(selected = true))
                } else {
                    curBa
                }
                state.copy(
                    selectedBaForPhoto = updatedBa,
                    followUpAbsensiPhotos = state.followUpAbsensiPhotos + (key to draft)
                )
            }
        }
    }

    fun clearFollowUpAbsensiPhoto(key: String) {
        _uiState.update { state ->
            state.copy(followUpAbsensiPhotos = state.followUpAbsensiPhotos - key)
        }
    }

    fun submitFollowUpPhotos() {
        val state = _uiState.value
        val targetBa = state.selectedBaForPhoto
        if (targetBa == null) {
            viewModelScope.launch { _eventFlow.emit("Pilih Berita Acara terlebih dahulu") }
            return
        }
        if (state.followUpDocPhotos.isEmpty() && state.followUpAbsensiPhotos.isEmpty()) {
            viewModelScope.launch { _eventFlow.emit("Upload minimal 1 foto kunjungan atau absensi") }
            return
        }
        if (!repository.isNetworkAvailable()) {
            viewModelScope.launch { _eventFlow.emit("Koneksi internet diperlukan untuk mengupload foto") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val capturedDocs = state.followUpDocPhotos
            val capturedAbs = state.followUpAbsensiPhotos.values.toList()

            val res = repository.submitJamLebih(
                tanggal = targetBa.tanggal.ifBlank { JamLebihTimeUtils.todayIso() },
                toko = targetBa.toko,
                team = targetBa.teamName.ifBlank { "Tim IC" },
                beritaAcara = targetBa.baId,
                catatan = targetBa.catatan,
                karyawan = targetBa.karyawan,
                dokumentasiPhotos = capturedDocs,
                absensiPhotos = capturedAbs
            )
            res.onSuccess { rawResult ->
                val enriched = rawResult.copy(
                    baId = targetBa.baId,
                    tanggal = targetBa.tanggal,
                    toko = targetBa.toko,
                    teamName = targetBa.teamName,
                    catatan = targetBa.catatan,
                    karyawan = targetBa.karyawan,
                    docPhotos = capturedDocs,
                    absensiPhotos = capturedAbs
                )
                val newUploadedAbsKeys = (
                    targetBa.uploadedAbsensiKeys +
                        state.followUpAbsensiPhotos.keys +
                        capturedAbs.map { "${it.nip}|${it.employeeName}".trim() }
                    ).map { it.trim() }.filter { it.isNotBlank() }.distinct()
                val updatedEntry = targetBa.copy(
                    photosUploaded = true,
                    uploadedDocCount = maxOf(targetBa.uploadedDocCount, capturedDocs.size).coerceAtMost(3),
                    uploadedAbsensiKeys = newUploadedAbsKeys,
                    submissionId = enriched.submissionId.ifBlank { targetBa.submissionId },
                    baPdfUrl = enriched.baPdfUrl.ifBlank { targetBa.baPdfUrl.orEmpty() },
                    fotoPdfUrl = enriched.fotoPdfUrl.ifBlank { targetBa.fotoPdfUrl.orEmpty() },
                    syncedBaToServer = true
                )
                val updatedList = repository.saveOrUpdateSavedBa(updatedEntry)
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        savedBas = updatedList,
                        selectedBaForPhoto = updatedEntry,
                        followUpDocPhotos = emptyList(),
                        followUpAbsensiPhotos = emptyMap(),
                        pdfResultDialog = enriched
                    )
                }
                refreshHistoryOnly()
                _eventFlow.emit("Foto kunjungan & absensi berhasil di-upload untuk BA ${targetBa.baId}!")
            }.onFailure { err ->
                _uiState.update { it.copy(isSubmitting = false) }
                _eventFlow.emit("Gagal upload foto: ${err.message ?: "kesalahan server"}")
            }
        }
    }

    fun deleteSavedBa(baId: String) {
        viewModelScope.launch {
            val updated = repository.deleteSavedBa(baId)
            _uiState.update { state ->
                val newSelected = if (state.selectedBaForPhoto?.baId == baId) {
                    updated.firstOrNull { !it.photosUploaded }
                } else {
                    state.selectedBaForPhoto
                }
                state.copy(savedBas = updated, selectedBaForPhoto = newSelected)
            }
            _eventFlow.emit("Draft BA $baId dihapus")
        }
    }

    // ================= RIWAYAT & CETAK PDF LOKAL/AMAN =================

    fun onHistorySearchChanged(q: String) {
        _uiState.update { it.copy(historySearchQuery = q) }
    }

    fun refreshHistoryOnly() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHistory = true) }
            repository.fetchHistory()
                .onSuccess { items ->
                    _uiState.update { it.copy(historyItems = items, isLoadingHistory = false) }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoadingHistory = false) }
                }
        }
    }

    /**
     * Mencetak / membuka PDF secara aman tanpa memicu error "Could not find any account" dari aplikasi Google Drive.
     * Mencoba mengunduh PDF langsung jika tersedia, dan jika tidak dapat diunduh langsung (atau untuk BA lokal),
     * otomatis membuat PDF resmi A4 langsung di perangkat dengan preview & PrintManager.
     */
    fun openPdfFromSubmitResult(context: Context, result: JamLebihSubmitResult, type: String) {
        val remoteUrl = if (type == "ba") result.baPdfUrl else result.fotoPdfUrl
        openOrGeneratePdf(
            context = context,
            submissionId = result.submissionId,
            directUrl = remoteUrl,
            type = type,
            baNumber = result.baId.ifBlank { result.submissionId },
            tanggal = result.tanggal,
            toko = result.toko,
            teamName = result.teamName,
            catatan = result.catatan,
            karyawan = result.karyawan,
            docPhotos = result.docPhotos,
            absensiPhotos = result.absensiPhotos,
            totalJamOverride = ""
        )
    }

    fun openPdfFromHistory(context: Context, item: JamLebihHistoryItem, type: String) {
        val matchingLocal = _uiState.value.savedBas.firstOrNull { local ->
            (!local.submissionId.isNullOrBlank() && local.submissionId == item.submissionId) ||
                (item.baId.isNotBlank() && local.baId.equals(item.baId, ignoreCase = true)) ||
                (local.toko.equals(item.toko, ignoreCase = true) && local.tanggal == item.tanggal)
        }
        val empList = when {
            item.karyawanList.isNotEmpty() -> item.karyawanList
            matchingLocal != null && matchingLocal.karyawan.isNotEmpty() -> matchingLocal.karyawan
            item.karyawanSummary.isNotBlank() -> {
                item.karyawanSummary.split(",").mapNotNull { token ->
                    val name = token.trim().substringBefore("(").trim()
                    if (name.isBlank()) null
                    else JamLebihEmployeeEntry(nip = "", nama = name, jabatan = "Tim IC", selected = true)
                }
            }
            else -> emptyList()
        }
        val directUrl = if (type == "ba") item.baUrl else item.effectiveFotoPdfUrl
        openOrGeneratePdf(
            context = context,
            submissionId = item.submissionId,
            directUrl = directUrl,
            type = type,
            baNumber = item.baId.ifBlank { matchingLocal?.baId.orEmpty() }.ifBlank { item.submissionId },
            tanggal = item.tanggal,
            toko = item.toko,
            teamName = item.team.ifBlank { matchingLocal?.teamName.orEmpty() },
            catatan = item.catatan.ifBlank { matchingLocal?.catatan.orEmpty() },
            karyawan = empList,
            docPhotos = emptyList(),
            absensiPhotos = emptyList(),
            totalJamOverride = item.totalJam
        )
    }

    fun printCurrentFormDraftBa(context: Context) {
        val state = _uiState.value
        val toko = state.selectedToko.trim()
        val selectedEmps = state.selectedEmployees
        if (toko.isBlank() || selectedEmps.isEmpty()) {
            viewModelScope.launch {
                _eventFlow.emit("Pilih toko dan minimal 1 karyawan terlebih dahulu untuk pratinjau cetak BA")
            }
            return
        }
        openOrGeneratePdf(
            context = context,
            submissionId = "",
            directUrl = "",
            type = "ba",
            baNumber = state.baNumber,
            tanggal = state.tanggal,
            toko = toko,
            teamName = state.selectedTeamName.ifBlank { "Tim IC" },
            catatan = state.catatan,
            karyawan = selectedEmps,
            docPhotos = state.docPhotos,
            absensiPhotos = state.absensiPhotos.values.toList(),
            totalJamOverride = state.totalDurationLabel
        )
    }

    fun openPdfFromSavedBa(context: Context, ba: SavedBaJamLebih) {
        openOrGeneratePdf(
            context = context,
            submissionId = ba.submissionId.orEmpty(),
            directUrl = ba.baPdfUrl.orEmpty(),
            type = "ba",
            baNumber = ba.baId,
            tanggal = ba.tanggal,
            toko = ba.toko,
            teamName = ba.teamName,
            catatan = ba.catatan,
            karyawan = ba.karyawan,
            docPhotos = emptyList(),
            absensiPhotos = emptyList(),
            totalJamOverride = ba.totalJamLabel
        )
    }

    private fun openOrGeneratePdf(
        context: Context,
        submissionId: String,
        directUrl: String,
        type: String,
        baNumber: String,
        tanggal: String,
        toko: String,
        teamName: String,
        catatan: String,
        karyawan: List<JamLebihEmployeeEntry>,
        docPhotos: List<JamLebihPhotoDraft>,
        absensiPhotos: List<JamLebihPhotoDraft>,
        totalJamOverride: String
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPdf = true) }
            try {
                var effectiveUrl = directUrl.trim()
                if (effectiveUrl.isBlank() && submissionId.isNotBlank() && repository.isNetworkAvailable()) {
                    effectiveUrl = repository.requestPdfUrl(submissionId, type, force = false).getOrDefault("")
                }

                // 1. Coba unduh file PDF langsung dari URL (jika publik & valid %PDF)
                val downloadedFile = if (effectiveUrl.isNotBlank()) {
                    JamLebihPdfHelper.tryDownloadPdfToCache(context, effectiveUrl, "remote_${type}")
                } else {
                    null
                }

                // 2. Jika tidak bisa diunduh langsung (misal Drive butuh akun Google / sedang offline),
                //    buat dokumen PDF A4 native secara langsung di aplikasi (zero-account!)
                val pdfFile = downloadedFile ?: withContext(Dispatchers.IO) {
                    if (type == "ba") {
                        JamLebihPdfHelper.generateBaPdfFile(
                            context = context,
                            baNumber = baNumber,
                            tanggal = tanggal,
                            toko = toko,
                            teamName = teamName,
                            catatan = catatan,
                            karyawan = karyawan,
                            totalJamOverride = totalJamOverride
                        )
                    } else {
                        JamLebihPdfHelper.generateFotoPdfFile(
                            context = context,
                            baNumber = baNumber,
                            tanggal = tanggal,
                            toko = toko,
                            teamName = teamName,
                            docPhotos = docPhotos,
                            absensiPhotos = absensiPhotos
                        )
                    }
                }

                val bitmaps = withContext(Dispatchers.IO) {
                    JamLebihPdfHelper.renderPdfPagesToBitmaps(pdfFile)
                }

                val title = if (type == "ba") {
                    "PDF Berita Acara • $baNumber"
                } else {
                    "PDF Foto Kunjungan • $baNumber"
                }

                _uiState.update {
                    it.copy(
                        isGeneratingPdf = false,
                        pdfPreviewTitle = title,
                        pdfPreviewFile = pdfFile,
                        pdfPreviewBitmaps = bitmaps,
                        pdfPreviewRemoteUrl = effectiveUrl
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isGeneratingPdf = false) }
                _eventFlow.emit("Gagal menyiapkan PDF: ${e.message ?: "terjadi kesalahan"}")
            }
        }
    }

    fun printPreviewedPdf(context: Context) {
        val file = _uiState.value.pdfPreviewFile ?: return
        val title = _uiState.value.pdfPreviewTitle.ifBlank { "JamLebih_BA" }
        try {
            JamLebihPdfHelper.printPdfWithPrintManager(context, file, title)
        } catch (e: Exception) {
            viewModelScope.launch { _eventFlow.emit("Gagal membuka dialog cetak: ${e.message}") }
        }
    }

    fun sharePreviewedPdf(context: Context) {
        val file = _uiState.value.pdfPreviewFile ?: return
        try {
            JamLebihPdfHelper.sharePdfFile(context, file)
        } catch (e: Exception) {
            viewModelScope.launch { _eventFlow.emit("Gagal membagikan PDF: ${e.message}") }
        }
    }

    fun openRemoteLinkInBrowserOnly(context: Context) {
        val url = _uiState.value.pdfPreviewRemoteUrl
        if (url.isBlank()) return
        val ok = JamLebihPdfHelper.openUrlInBrowserAvoidingDriveApp(context, url)
        if (!ok) {
            viewModelScope.launch { _eventFlow.emit("Browser tidak tersedia, gunakan tombol Cetak / Simpan PDF") }
        }
    }

    fun dismissPdfPreview() {
        _uiState.update {
            it.copy(
                pdfPreviewTitle = "",
                pdfPreviewFile = null,
                pdfPreviewBitmaps = emptyList(),
                pdfPreviewRemoteUrl = ""
            )
        }
    }

    fun dismissPdfResultDialog() {
        _uiState.update { it.copy(pdfResultDialog = null) }
    }
}
