package com.example.modules.jadwalpi.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.modules.jadwalpi.data.model.EnrichedJadwalEvent
import com.example.modules.jadwalpi.data.model.JadwalDateUtils
import com.example.modules.jadwalpi.data.model.JadwalPiDataset
import com.example.modules.jadwalpi.data.model.JadwalStatus
import com.example.modules.jadwalpi.data.model.MatchedBaSebelumInfo
import com.example.modules.jadwalpi.data.model.MatchedBaSetelahInfo
import com.example.modules.jadwalpi.data.model.MatchedIdentifikasiPiInfo
import com.example.modules.jadwalpi.data.model.MatchedMonitoringPiInfo
import com.example.modules.jadwalpi.data.model.StoreMatchUtils
import com.example.modules.jadwalpi.data.remote.JadwalPiRepository
import com.example.modules.pi.data.local.PiDatabase
import com.example.modules.pi.data.local.PiEntity
import com.example.modules.pi.data.model.HistoryItem
import com.example.modules.pi.data.repository.PiRepository
import com.example.modules.piglobal.data.local.PiGlobalDatabase
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.data.model.MonitoringRecord
import com.example.modules.piglobal.data.remote.PiGlobalSyncService
import com.example.modules.piglobal.util.PiConstants
import com.example.modules.stockopname.data.local.StockOpnameDatabase
import com.example.modules.stockopname.data.local.StockOpnameEntity
import com.example.modules.stockopname.data.remote.GasRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

enum class StoreActiveFilter(val label: String) {
    ACTIVE_ONLY("Toko Aktif"),
    ALL("Semua Status"),
    INACTIVE_ONLY("Tidak Aktif")
}

enum class BudgetFilter(val label: String) {
    ALL("Semua Budget"),
    NEED_BUDGET("Butuh Budget"),
    NO_BUDGET("Tanpa Budget")
}

enum class StatusListFilter(val label: String) {
    ALL("Semua"),
    DONE("Terealisasi"),
    PLANNED("Terjadwal"),
    LATE("Belum Realisasi")
}

data class JadwalDayDot(
    val dateIso: String,
    val weekdayShort: String,
    val dayNumber: String,
    val isSelected: Boolean,
    val isToday: Boolean,
    val eventCount: Int,
    val allRealized: Boolean
)

data class JadwalPiUiState(
    val isLoading: Boolean = false,
    val isOnlineData: Boolean = false,
    val errorMessage: String? = null,
    val storeCount: Int = 0,
    val metaUpdated: String = "-",
    val metaRowsRead: Int? = null,
    val metaStokLabel: String = "Stok",
    val urlInput: String = "",
    val tokenInput: String = "",
    // Shared filters
    val storeNames: List<String> = emptyList(),
    val selectedStoreFilter: String = "",
    val activeFilter: StoreActiveFilter = StoreActiveFilter.ACTIVE_ONLY,
    val budgetFilter: BudgetFilter = BudgetFilter.ALL,
    // Calendar tab state
    val todayIso: String = JadwalDateUtils.todayIso(),
    val selectedDateIso: String = JadwalDateUtils.todayIso(),
    val weekBaseIso: String = JadwalDateUtils.todayIso(),
    val weekHeaderTitle: String = "Minggu Ini (H-3 s/d H+3)",
    val weekDays: List<JadwalDayDot> = emptyList(),
    val selectedDayEvents: List<EnrichedJadwalEvent> = emptyList(),
    val nearestUpcomingEvent: EnrichedJadwalEvent? = null,
    val upcomingEvents: List<EnrichedJadwalEvent> = emptyList(),
    // List tab state
    val availableMonths: List<String> = emptyList(),
    val selectedMonthFilter: String = "",
    val selectedTeamFilter: String = "",
    val selectedStatusFilter: StatusListFilter = StatusListFilter.ALL,
    val searchQuery: String = "",
    val filteredListEvents: List<EnrichedJadwalEvent> = emptyList(),
    val totalFilteredCount: Int = 0,
    val doneFilteredCount: Int = 0,
    val plannedFilteredCount: Int = 0,
    val lateFilteredCount: Int = 0,
    val realizedViaBaTotalCount: Int = 0,
    // Detail state
    val selectedDetailEvent: EnrichedJadwalEvent? = null,
    val selectedStoreAllEvents: List<EnrichedJadwalEvent> = emptyList()
)

private data class JadwalFilterState(
    val selectedStore: String = "",
    val activeFilter: StoreActiveFilter = StoreActiveFilter.ACTIVE_ONLY,
    val budgetFilter: BudgetFilter = BudgetFilter.ALL,
    val selectedDateIso: String = JadwalDateUtils.todayIso(),
    val weekBaseIso: String = JadwalDateUtils.todayIso(),
    val selectedMonth: String = "",
    val monthInitialized: Boolean = false,
    val selectedTeam: String = "",
    val statusFilter: StatusListFilter = StatusListFilter.ALL,
    val searchQuery: String = "",
    val detailEventKey: String? = null
)

private data class BaSyncSources(
    val baSetelahList: List<StockOpnameEntity> = emptyList(),
    val baSebelumLocalList: List<PiEntity> = emptyList(),
    val baSebelumRemoteList: List<HistoryItem> = emptyList(),
    val monitoringLocalList: List<MonitoringRecord> = emptyList(),
    val monitoringRemoteList: List<MonitoringRecord> = emptyList(),
    val identifikasiLocalList: List<IdentifikasiRecord> = emptyList(),
    val identifikasiRemoteList: List<IdentifikasiRecord> = emptyList()
)

private data class ScheduleMetaStatus(
    val isLoading: Boolean = false,
    val isOnlineData: Boolean = false,
    val errorMessage: String? = null,
    val urlInput: String = "",
    val tokenInput: String = ""
)

class JadwalPiViewModel(application: Application) : AndroidViewModel(application) {

    private val jadwalRepo = JadwalPiRepository(application)

    private val stockOpnameDb = StockOpnameDatabase.getDatabase(application)
    private val stockOpnameRepo = GasRepository(application, stockOpnameDb.stockOpnameDao())

    private val piDb = PiDatabase.getInstance(application)
    private val piRepo = PiRepository(application, database = piDb)

    private val piGlobalDb = PiGlobalDatabase.getDatabase(application)
    private val piGlobalSyncService = PiGlobalSyncService()

    private val _dataset = MutableStateFlow(jadwalRepo.getCachedDataset() ?: JadwalPiDataset())
    private val _remoteBaSebelum = MutableStateFlow<List<HistoryItem>>(emptyList())
    private val _remoteMonitoring = MutableStateFlow<List<MonitoringRecord>>(emptyList())
    private val _remoteIdentifikasi = MutableStateFlow<List<IdentifikasiRecord>>(emptyList())
    private val _filters = MutableStateFlow(JadwalFilterState())
    private val _metaStatus = MutableStateFlow(
        ScheduleMetaStatus(
            isOnlineData = jadwalRepo.getCachedDataset() != null,
            urlInput = jadwalRepo.getUrl(),
            tokenInput = jadwalRepo.getToken()
        )
    )

    private val _uiState = MutableStateFlow(
        JadwalPiUiState(
            urlInput = jadwalRepo.getUrl(),
            tokenInput = jadwalRepo.getToken()
        )
    )
    val uiState: StateFlow<JadwalPiUiState> = _uiState.asStateFlow()

    private val _eventFlow = MutableSharedFlow<String>()
    val eventFlow: SharedFlow<String> = _eventFlow.asSharedFlow()

    init {
        observeAllStreams()
        refreshAll(forceSheet = false, silent = true)
    }

    private fun observeAllStreams() {
        val baPartFlow = combine(
            stockOpnameDb.stockOpnameDao().getAllRecordsFlow(),
            piDb.piDao().getAllDocuments(),
            _remoteBaSebelum
        ) { baSetelah, baSebelumLocal, baSebelumRemote ->
            Triple(baSetelah, baSebelumLocal, baSebelumRemote)
        }

        val piGlobalPartFlow = combine(
            piGlobalDb.monitoringDao().getAllFlow(),
            _remoteMonitoring,
            piGlobalDb.identifikasiDao().getAllFlow(),
            _remoteIdentifikasi
        ) { monLocal, monRemote, idenLocal, idenRemote ->
            Pair(Pair(monLocal, monRemote), Pair(idenLocal, idenRemote))
        }

        val allSyncSourcesFlow = combine(baPartFlow, piGlobalPartFlow) { baTriple, globalPair ->
            BaSyncSources(
                baSetelahList = baTriple.first,
                baSebelumLocalList = baTriple.second,
                baSebelumRemoteList = baTriple.third,
                monitoringLocalList = globalPair.first.first,
                monitoringRemoteList = globalPair.first.second,
                identifikasiLocalList = globalPair.second.first,
                identifikasiRemoteList = globalPair.second.second
            )
        }

        viewModelScope.launch {
            combine(
                _dataset,
                allSyncSourcesFlow,
                _filters,
                _metaStatus
            ) { dataset, syncSources, filters, metaStatus ->
                computeUiState(dataset, syncSources, filters, metaStatus)
            }.collect { computed ->
                _uiState.value = computed
            }
        }
    }

    private suspend fun fetchPiGlobalRemoteSources() {
        val monUrl = runCatching { piGlobalDb.masterDao().getConfig("monitoring_api_url") }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: PiConstants.DEFAULT_MONITORING_URL
        val idenUrl = runCatching { piGlobalDb.masterDao().getConfig("identifikasi_api_url") }
            .getOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: PiConstants.DEFAULT_IDENTIFIKASI_URL

        coroutineScope {
            val monJob = async { runCatching { piGlobalSyncService.fetchMonitoringInit(monUrl) } }
            val idenJob = async { runCatching { piGlobalSyncService.fetchIdentifikasiRecords(idenUrl) } }

            monJob.await().getOrNull()?.onSuccess { (_, records) ->
                _remoteMonitoring.value = records
            }
            val idenRes = idenJob.await().getOrNull()
            if (idenRes != null && idenRes.isSuccess) {
                _remoteIdentifikasi.value = idenRes.getOrNull().orEmpty()
            } else {
                runCatching { piGlobalSyncService.fetchIdentifikasiBootstrap(idenUrl) }
                    .getOrNull()
                    ?.onSuccess { boot ->
                        _remoteIdentifikasi.value = boot.records
                    }
            }
        }
    }

    fun refreshAll(forceSheet: Boolean = false, silent: Boolean = false) {
        if (_metaStatus.value.isLoading) return
        viewModelScope.launch(Dispatchers.IO) {
            _metaStatus.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                coroutineScope {
                    val jadwalJob = async { jadwalRepo.fetchSchedule(forceSheet = forceSheet) }
                    val baSetelahJob = async { runCatching { stockOpnameRepo.fetchRiwayat() } }
                    val baSebelumJob = async { runCatching { piRepo.fetchHistoryFromSheets() } }
                    val piGlobalJob = async { runCatching { fetchPiGlobalRemoteSources() } }

                    val jadwalRes = jadwalJob.await()
                    baSetelahJob.await()
                    val baSebelumRes = baSebelumJob.await().getOrNull()
                    if (baSebelumRes != null && baSebelumRes.isSuccess) {
                        _remoteBaSebelum.value = baSebelumRes.getOrNull().orEmpty()
                    }
                    piGlobalJob.await()

                    jadwalRes.onSuccess { ds ->
                        _dataset.value = ds
                        initializeDefaultMonthIfNeeded(ds)
                        _metaStatus.update {
                            it.copy(
                                isLoading = false,
                                isOnlineData = true,
                                errorMessage = null
                            )
                        }
                        if (!silent) {
                            _eventFlow.emit(
                                if (forceSheet) "Jadwal PI, BA, Monitoring & Identifikasi diperbarui dari spreadsheet."
                                else "Jadwal PI & semua status realisasi input tersinkron."
                            )
                        }
                    }.onFailure { err ->
                        val hasCache = _dataset.value.events.isNotEmpty()
                        _metaStatus.update {
                            it.copy(
                                isLoading = false,
                                isOnlineData = false,
                                errorMessage = err.message ?: "Gagal memuat Jadwal PI"
                            )
                        }
                        if (!silent) {
                            val msg = if (hasCache) {
                                "Menampilkan data cache lokal (${err.message})"
                            } else {
                                "Gagal memuat Jadwal PI: ${err.message}"
                            }
                            _eventFlow.emit(msg)
                        }
                    }
                }
            } catch (e: Exception) {
                _metaStatus.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Terjadi kesalahan jaringan"
                    )
                }
            }
        }
    }

    fun refreshBeritaAcaraOnly() {
        viewModelScope.launch(Dispatchers.IO) {
            coroutineScope {
                val baSetelahJob = async { runCatching { stockOpnameRepo.fetchRiwayat() } }
                val baSebelumJob = async { runCatching { piRepo.fetchHistoryFromSheets() } }
                val piGlobalJob = async { runCatching { fetchPiGlobalRemoteSources() } }

                baSetelahJob.await()
                val baSebelumRes = baSebelumJob.await().getOrNull()
                if (baSebelumRes != null && baSebelumRes.isSuccess) {
                    _remoteBaSebelum.value = baSebelumRes.getOrNull().orEmpty()
                }
                piGlobalJob.await()
            }
            _eventFlow.emit("Status realisasi BA, Monitoring & Identifikasi PI diperbarui.")
        }
    }

    private fun initializeDefaultMonthIfNeeded(ds: JadwalPiDataset) {
        val current = _filters.value
        if (current.monthInitialized) return
        val months = ds.events.map { it.dateIso.take(7) }.distinct().sorted()
        val thisMonth = JadwalDateUtils.todayIso().take(7)
        val defaultMonth = if (months.contains(thisMonth)) thisMonth else ""
        _filters.update {
            it.copy(selectedMonth = defaultMonth, monthInitialized = true)
        }
    }

    fun selectDate(dateIso: String) {
        _filters.update { it.copy(selectedDateIso = dateIso) }
    }

    fun jumpToDate(dateIso: String) {
        _filters.update { it.copy(selectedDateIso = dateIso, weekBaseIso = dateIso) }
    }

    fun shiftWeek(deltaDays: Int) {
        _filters.update {
            val nextBase = JadwalDateUtils.addDays(it.weekBaseIso, deltaDays)
            it.copy(weekBaseIso = nextBase, selectedDateIso = nextBase)
        }
    }

    fun jumpToToday() {
        val today = JadwalDateUtils.todayIso()
        _filters.update { it.copy(selectedDateIso = today, weekBaseIso = today) }
    }

    fun openDateFromReminder(dateIso: String) {
        val target = dateIso.takeIf { it.length >= 10 } ?: JadwalDateUtils.todayIso()
        _filters.update {
            it.copy(
                selectedDateIso = target,
                weekBaseIso = target,
                detailEventKey = null
            )
        }
    }

    fun setStoreFilter(storeName: String) {
        _filters.update { it.copy(selectedStore = storeName) }
    }

    fun setActiveFilter(filter: StoreActiveFilter) {
        _filters.update { it.copy(activeFilter = filter) }
    }

    fun setBudgetFilter(filter: BudgetFilter) {
        _filters.update { it.copy(budgetFilter = filter) }
    }

    fun setMonthFilter(monthKey: String) {
        _filters.update { it.copy(selectedMonth = monthKey, monthInitialized = true) }
    }

    fun setTeamFilter(teamCode: String) {
        _filters.update { it.copy(selectedTeam = teamCode) }
    }

    fun setStatusFilter(statusFilter: StatusListFilter) {
        _filters.update { it.copy(statusFilter = statusFilter) }
    }

    fun setSearchQuery(query: String) {
        _filters.update { it.copy(searchQuery = query) }
    }

    fun openDetail(eventKey: String) {
        _filters.update { it.copy(detailEventKey = eventKey) }
    }

    fun closeDetail() {
        _filters.update { it.copy(detailEventKey = null) }
    }

    fun updateUrlInput(value: String) {
        _metaStatus.update { it.copy(urlInput = value) }
    }

    fun updateTokenInput(value: String) {
        _metaStatus.update { it.copy(tokenInput = value) }
    }

    fun saveAndReloadConfig() {
        val u = _metaStatus.value.urlInput.trim()
        val t = _metaStatus.value.tokenInput.trim()
        if (u.isEmpty() || t.isEmpty()) {
            viewModelScope.launch { _eventFlow.emit("URL dan Token Apps Script wajib diisi.") }
            return
        }
        jadwalRepo.saveConfig(u, t)
        refreshAll(forceSheet = true, silent = false)
    }

    fun resetConfigToDefault() {
        jadwalRepo.resetConfigToDefault()
        _metaStatus.update {
            it.copy(
                urlInput = JadwalPiRepository.DEFAULT_URL,
                tokenInput = JadwalPiRepository.DEFAULT_TOKEN
            )
        }
        refreshAll(forceSheet = false, silent = false)
    }

    private fun computeUiState(
        dataset: JadwalPiDataset,
        baSources: BaSyncSources,
        filters: JadwalFilterState,
        metaStatus: ScheduleMetaStatus
    ): JadwalPiUiState {
        val today = JadwalDateUtils.todayIso()

        // Pre-normalize BA Sebelum PI records (merge local + remote)
        val baSebelumIndex = buildBaSebelumList(baSources.baSebelumLocalList, baSources.baSebelumRemoteList)
        // Pre-normalize BA Setelah PI records (deduplicated)
        val baSetelahIndex = buildBaSetelahList(baSources.baSetelahList)
        // Pre-normalize Monitoring Hasil PI records (merge local + remote deduplicated)
        val monitoringIndex = buildMonitoringNormalizedList(baSources.monitoringLocalList, baSources.monitoringRemoteList)
        // Pre-normalize Identifikasi Hasil PI records (merge local + remote deduplicated)
        val identifikasiIndex = buildIdentifikasiNormalizedList(baSources.identifikasiLocalList, baSources.identifikasiRemoteList)

        // Enrich every raw event with BA + Monitoring + Identifikasi realization + status
        val allEnriched = dataset.events.mapNotNull { ev ->
            val store = dataset.stores.getOrNull(ev.storeIndex) ?: return@mapNotNull null
            val key = "${ev.storeIndex}_${ev.round}_${ev.dateIso}"
            val matchedSebelum = findMatchingBaSebelum(store.kode, store.nama, ev.dateIso, baSebelumIndex)
            val matchedSetelah = findMatchingBaSetelah(store.kode, store.nama, ev.dateIso, baSetelahIndex)
            val matchedMonitoring = findMatchingMonitoringPi(store.kode, store.nama, ev.dateIso, monitoringIndex)
            val matchedIdentifikasi = findMatchingIdentifikasiPi(store.kode, store.nama, ev.dateIso, identifikasiIndex)
            val sheetRealMatched = if (store.real.length >= 10 && abs(JadwalDateUtils.dayDiff(store.real.take(10), ev.dateIso)) <= 3) {
                store.real.take(10)
            } else null

            val dayDiff = JadwalDateUtils.dayDiff(ev.dateIso, today)
            val isRealized = matchedSebelum != null ||
                matchedSetelah != null ||
                matchedMonitoring != null ||
                matchedIdentifikasi != null ||
                sheetRealMatched != null

            val status = when {
                isRealized -> JadwalStatus.DONE
                dayDiff == 0 -> JadwalStatus.TODAY
                dayDiff > 0 -> JadwalStatus.PLAN
                dayDiff >= -dataset.meta.overdueDays -> JadwalStatus.LATE
                else -> JadwalStatus.HIST
            }

            val sources = buildList {
                if (matchedSebelum != null) add("BA Sebelum PI")
                if (matchedSetelah != null) add("BA Setelah PI")
                if (matchedMonitoring != null) add("Monitoring Hasil PI")
                if (matchedIdentifikasi != null) add("Identifikasi Hasil PI")
                if (isEmpty() && sheetRealMatched != null) add("Spreadsheet Jadwal")
            }
            val sourceLabel = sources.takeIf { it.isNotEmpty() }?.joinToString(", ")

            val teamInfo = dataset.teams[store.team]
            val leaders = teamInfo?.members
                ?.filter { it.role.contains("leader", ignoreCase = true) }
                ?.joinToString(" & ") { it.name }
                .orEmpty()

            EnrichedJadwalEvent(
                key = key,
                storeIndex = ev.storeIndex,
                store = store,
                round = ev.round,
                dateIso = ev.dateIso,
                status = status,
                dayDiffFromToday = dayDiff,
                countdownLabel = JadwalDateUtils.countdownLabel(dayDiff),
                jamWib = store.jam.ifBlank { dataset.meta.jam },
                teamInfo = teamInfo,
                leaderNames = leaders,
                matchedBaSebelum = matchedSebelum,
                matchedBaSetelah = matchedSetelah,
                matchedMonitoringPi = matchedMonitoring,
                matchedIdentifikasiPi = matchedIdentifikasi,
                realisasiSheetDate = sheetRealMatched,
                realisasiSourceLabel = sourceLabel
            )
        }.sortedWith(compareBy<EnrichedJadwalEvent> { it.dateIso }.thenBy { it.store.nama })

        // Shared filters (Toko, Status Aktif, Budget)
        val sharedFiltered = allEnriched.filter { ev ->
            val storeOk = filters.selectedStore.isBlank() || ev.store.nama == filters.selectedStore
            val activeOk = when (filters.activeFilter) {
                StoreActiveFilter.ALL -> true
                StoreActiveFilter.ACTIVE_ONLY -> ev.store.aktif
                StoreActiveFilter.INACTIVE_ONLY -> !ev.store.aktif
            }
            val budgetOk = when (filters.budgetFilter) {
                BudgetFilter.ALL -> true
                BudgetFilter.NEED_BUDGET -> ev.store.budget
                BudgetFilter.NO_BUDGET -> !ev.store.budget
            }
            storeOk && activeOk && budgetOk
        }

        // Calendar 7-day strip (H-3 .. H+3 around weekBaseIso)
        val eventsByDate = sharedFiltered.groupBy { it.dateIso }
        val weekDays = (-3..3).map { offset ->
            val d = JadwalDateUtils.addDays(filters.weekBaseIso, offset)
            val dayEvents = eventsByDate[d].orEmpty()
            JadwalDayDot(
                dateIso = d,
                weekdayShort = JadwalDateUtils.shortWeekday(d),
                dayNumber = JadwalDateUtils.dayNumber(d),
                isSelected = d == filters.selectedDateIso,
                isToday = d == today,
                eventCount = dayEvents.size,
                allRealized = dayEvents.isNotEmpty() && dayEvents.all { it.status == JadwalStatus.DONE }
            )
        }
        val weekHeaderTitle = if (filters.weekBaseIso == today) {
            "Minggu Ini (H-3 s/d H+3)"
        } else {
            "${JadwalDateUtils.formatMediumDateId(filters.weekBaseIso)} (±3 hari)"
        }

        val selectedDayEvents = eventsByDate[filters.selectedDateIso].orEmpty()
        val upcomingAll = sharedFiltered.filter { it.dateIso > filters.selectedDateIso }
        val nearestUpcoming = upcomingAll.firstOrNull()
        val upcomingPreview = upcomingAll.take(6)

        // List tab filters
        val q = filters.searchQuery.trim().lowercase()
        val listFiltered = sharedFiltered.filter { ev ->
            val monthOk = filters.selectedMonth.isBlank() || ev.dateIso.startsWith(filters.selectedMonth)
            val teamOk = filters.selectedTeam.isBlank() || ev.store.team.equals(filters.selectedTeam, ignoreCase = true)
            val statusOk = when (filters.statusFilter) {
                StatusListFilter.ALL -> true
                StatusListFilter.DONE -> ev.status == JadwalStatus.DONE
                StatusListFilter.PLANNED -> ev.status == JadwalStatus.PLAN || ev.status == JadwalStatus.TODAY
                StatusListFilter.LATE -> ev.status == JadwalStatus.LATE
            }
            val queryOk = q.isEmpty() || listOf(
                ev.store.nama,
                ev.store.kode,
                ev.store.area,
                ev.store.aspv,
                ev.store.am,
                ev.store.team
            ).any { it.lowercase().contains(q) }
            monthOk && teamOk && statusOk && queryOk
        }

        val doneCount = listFiltered.count { it.status == JadwalStatus.DONE }
        val plannedCount = listFiltered.count { it.status == JadwalStatus.PLAN || it.status == JadwalStatus.TODAY }
        val lateCount = listFiltered.count { it.status == JadwalStatus.LATE }
        val realizedViaBaCount = allEnriched.count { it.isRealizedByAppInput }

        val detailEvent = filters.detailEventKey?.let { key ->
            allEnriched.find { it.key == key }
        }
        val detailStoreAllEvents = if (detailEvent != null) {
            allEnriched.filter { it.store.nama == detailEvent.store.nama }
        } else emptyList()

        return JadwalPiUiState(
            isLoading = metaStatus.isLoading,
            isOnlineData = metaStatus.isOnlineData,
            errorMessage = metaStatus.errorMessage,
            storeCount = dataset.stores.size,
            metaUpdated = dataset.meta.updated,
            metaRowsRead = dataset.meta.rowsRead,
            metaStokLabel = dataset.meta.stokLabel,
            urlInput = metaStatus.urlInput,
            tokenInput = metaStatus.tokenInput,
            storeNames = dataset.stores.map { it.nama }.filter { it.isNotBlank() }.distinct().sorted(),
            selectedStoreFilter = filters.selectedStore,
            activeFilter = filters.activeFilter,
            budgetFilter = filters.budgetFilter,
            todayIso = today,
            selectedDateIso = filters.selectedDateIso,
            weekBaseIso = filters.weekBaseIso,
            weekHeaderTitle = weekHeaderTitle,
            weekDays = weekDays,
            selectedDayEvents = selectedDayEvents,
            nearestUpcomingEvent = nearestUpcoming,
            upcomingEvents = upcomingPreview,
            availableMonths = dataset.events.map { it.dateIso.take(7) }.distinct().sorted(),
            selectedMonthFilter = filters.selectedMonth,
            selectedTeamFilter = filters.selectedTeam,
            selectedStatusFilter = filters.statusFilter,
            searchQuery = filters.searchQuery,
            filteredListEvents = listFiltered,
            totalFilteredCount = listFiltered.size,
            doneFilteredCount = doneCount,
            plannedFilteredCount = plannedCount,
            lateFilteredCount = lateCount,
            realizedViaBaTotalCount = realizedViaBaCount,
            selectedDetailEvent = detailEvent,
            selectedStoreAllEvents = detailStoreAllEvents
        )
    }

    private fun buildBaSebelumList(
        local: List<PiEntity>,
        remote: List<HistoryItem>
    ): List<MatchedBaSebelumInfo> {
        val byId = linkedMapOf<String, MatchedBaSebelumInfo>()
        remote.forEach { item ->
            val id = item.idPi.trim()
            if (id.isEmpty()) return@forEach
            val dateIso = JadwalDateUtils.parseToIso(item.tanggalPi, item.waktuSimpan, id)
            if (dateIso.isNotEmpty()) {
                val storeLabel = listOfNotNull(
                    item.kodeToko?.takeIf { it.isNotBlank() },
                    item.namaToko?.takeIf { it.isNotBlank() }
                ).distinct().joinToString("-")
                byId[id] = MatchedBaSebelumInfo(
                    idPi = id,
                    namaToko = storeLabel.ifBlank { item.namaToko.orEmpty() },
                    dateIso = dateIso,
                    groupPi = item.groupPi.orEmpty(),
                    isLocalOnly = false
                )
            }
        }
        local.forEach { doc ->
            val id = doc.idPi.trim()
            if (id.isEmpty()) return@forEach
            val dateIso = JadwalDateUtils.parseToIso(doc.tglPi, doc.tglPiDisplay, id)
            if (dateIso.isNotEmpty()) {
                byId[id] = MatchedBaSebelumInfo(
                    idPi = id,
                    namaToko = doc.namaToko,
                    dateIso = dateIso,
                    groupPi = doc.groupPi,
                    isLocalOnly = !doc.isSynced
                )
            }
        }
        return byId.values.toList()
    }

    private fun buildBaSetelahList(local: List<StockOpnameEntity>): List<MatchedBaSetelahInfo> {
        val byBase = linkedMapOf<String, MatchedBaSetelahInfo>()
        local.forEach { rec ->
            val baseId = rec.id.replace(Regex("_\\d+$"), "").trim().ifBlank { rec.id }
            val dateIso = JadwalDateUtils.parseToIso(rec.tanggal, rec.timestamp, rec.id)
            if (dateIso.isNotEmpty()) {
                val existing = byBase[baseId]
                if (existing == null || !rec.isSynced) {
                    byBase[baseId] = MatchedBaSetelahInfo(
                        id = baseId,
                        toko = rec.toko,
                        dateIso = dateIso,
                        stokSistem = rec.stokSistem,
                        stokHitung = rec.stokHitung,
                        selisih = rec.selisih,
                        isSynced = rec.isSynced
                    )
                }
            }
        }
        return byBase.values.toList()
    }

    private data class NormalizedMonitoringRow(
        val idToko: String,
        val location: String,
        val dateIso: String,
        val kategori: String,
        val sistem: Long,
        val fisik: Long,
        val selisih: Long,
        val isPending: Boolean
    )

    private data class NormalizedIdentifikasiRow(
        val toko: String,
        val dateIso: String,
        val sku: String,
        val selisihRp: Long,
        val kriteria: String,
        val isLocalOnly: Boolean
    )

    private fun buildMonitoringNormalizedList(
        local: List<MonitoringRecord>,
        remote: List<MonitoringRecord>
    ): List<NormalizedMonitoringRow> {
        val dedup = linkedMapOf<String, NormalizedMonitoringRow>()
        val process: (MonitoringRecord) -> Unit = { rec ->
            val dateIso = JadwalDateUtils.parseToIso(rec.tanggal, rec.tanggalTxt)
            val loc = rec.location.trim()
            if (dateIso.isNotEmpty() && loc.isNotEmpty()) {
                val storeKey = StoreMatchUtils.extractCode(rec.idToko, loc)
                    .ifEmpty { StoreMatchUtils.normalizeStoreName(loc) }
                val katKey = rec.kategori.trim().uppercase()
                val k = "$storeKey|$dateIso|$katKey"
                dedup[k] = NormalizedMonitoringRow(
                    idToko = rec.idToko.trim(),
                    location = loc,
                    dateIso = dateIso,
                    kategori = rec.kategori.trim(),
                    sistem = rec.sistem,
                    fisik = rec.fisik,
                    selisih = rec.selisih,
                    isPending = rec.status.equals("PENDING", ignoreCase = true)
                )
            }
        }
        remote.forEach(process)
        local.forEach(process)
        return dedup.values.toList()
    }

    private fun buildIdentifikasiNormalizedList(
        local: List<IdentifikasiRecord>,
        remote: List<IdentifikasiRecord>
    ): List<NormalizedIdentifikasiRow> {
        val dedup = linkedMapOf<String, NormalizedIdentifikasiRow>()
        val process: (IdentifikasiRecord) -> Unit = { rec ->
            val dateIso = JadwalDateUtils.parseToIso(rec.timestamp)
            val toko = rec.toko.trim()
            if (dateIso.isNotEmpty() && toko.isNotEmpty()) {
                val storeKey = StoreMatchUtils.extractCode(toko)
                    .ifEmpty { StoreMatchUtils.normalizeStoreName(toko) }
                val skuKey = rec.sku.trim().uppercase()
                val k = "$storeKey|$dateIso|$skuKey|${rec.qtySistem}|${rec.qtyFisik}|${rec.kriteria.trim().uppercase()}"
                dedup[k] = NormalizedIdentifikasiRow(
                    toko = toko,
                    dateIso = dateIso,
                    sku = rec.sku.trim(),
                    selisihRp = rec.selisihRp,
                    kriteria = rec.kriteria.trim(),
                    isLocalOnly = rec.status.equals("LOCAL", ignoreCase = true)
                )
            }
        }
        remote.forEach(process)
        local.forEach(process)
        return dedup.values.toList()
    }

    private fun findMatchingMonitoringPi(
        storeCode: String,
        storeName: String,
        scheduleDateIso: String,
        rows: List<NormalizedMonitoringRow>
    ): MatchedMonitoringPiInfo? {
        val matched = rows.filter { row ->
            StoreMatchUtils.isSameStore(storeCode, storeName, row.idToko, row.location) &&
                JadwalDateUtils.dayDiff(row.dateIso, scheduleDateIso) in -4..7
        }
        if (matched.isEmpty()) return null

        val isBd = PiConstants.isBdStore(storeCode, storeName)
        val expectedList = (if (isBd) PiConstants.KAT_BD else PiConstants.KAT_UMUM).filter { it != "ALL" }
        val enteredSet = matched.map { it.kategori.uppercase() }.filter { it.isNotBlank() }.toSet()
        val hasAllKeyword = enteredSet.any { it == "ALL" }
        val enteredCount = if (hasAllKeyword) expectedList.size else enteredSet.size
        val missingCount = if (hasAllKeyword) 0 else expectedList.count { exp ->
            enteredSet.none { it.equals(exp, ignoreCase = true) || it.startsWith(exp.take(3)) }
        }
        val closestDate = matched
            .minByOrNull { abs(JadwalDateUtils.dayDiff(it.dateIso, scheduleDateIso)) }
            ?.dateIso
            ?: matched.first().dateIso

        val totSistem = matched.sumOf { it.sistem }
        val totFisik = matched.sumOf { it.fisik }
        return MatchedMonitoringPiInfo(
            location = matched.first().location,
            dateIso = closestDate,
            enteredCategoryCount = enteredCount,
            expectedCategoryCount = expectedList.size,
            totalSistem = totSistem,
            totalFisik = totFisik,
            totalSelisih = totFisik - totSistem,
            isAllCategoriesComplete = missingCount == 0,
            hasPending = matched.any { it.isPending }
        )
    }

    private fun findMatchingIdentifikasiPi(
        storeCode: String,
        storeName: String,
        scheduleDateIso: String,
        rows: List<NormalizedIdentifikasiRow>
    ): MatchedIdentifikasiPiInfo? {
        val matched = rows.filter { row ->
            StoreMatchUtils.isSameStore(storeCode, storeName, null, row.toko) &&
                JadwalDateUtils.dayDiff(row.dateIso, scheduleDateIso) in -4..7
        }
        if (matched.isEmpty()) return null

        val closestDate = matched
            .minByOrNull { abs(JadwalDateUtils.dayDiff(it.dateIso, scheduleDateIso)) }
            ?.dateIso
            ?: matched.first().dateIso
        val topKriteria = matched
            .map { it.kriteria }
            .filter { it.isNotBlank() }
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key
            .orEmpty()

        return MatchedIdentifikasiPiInfo(
            toko = matched.first().toko,
            dateIso = closestDate,
            skuCount = matched.size,
            totalSelisihRp = matched.sumOf { it.selisihRp },
            topKriteria = topKriteria,
            hasLocalOnly = matched.any { it.isLocalOnly }
        )
    }

    private fun findMatchingBaSebelum(
        storeCode: String,
        storeName: String,
        scheduleDateIso: String,
        list: List<MatchedBaSebelumInfo>
    ): MatchedBaSebelumInfo? {
        return list
            .filter { item ->
                StoreMatchUtils.isSameStore(storeCode, storeName, null, item.namaToko) &&
                    abs(JadwalDateUtils.dayDiff(item.dateIso, scheduleDateIso)) <= 4
            }
            .minByOrNull { abs(JadwalDateUtils.dayDiff(it.dateIso, scheduleDateIso)) }
    }

    private fun findMatchingBaSetelah(
        storeCode: String,
        storeName: String,
        scheduleDateIso: String,
        list: List<MatchedBaSetelahInfo>
    ): MatchedBaSetelahInfo? {
        return list
            .filter { item ->
                StoreMatchUtils.isSameStore(storeCode, storeName, null, item.toko) &&
                    abs(JadwalDateUtils.dayDiff(item.dateIso, scheduleDateIso)) <= 4
            }
            .minByOrNull { abs(JadwalDateUtils.dayDiff(it.dateIso, scheduleDateIso)) }
    }
}
