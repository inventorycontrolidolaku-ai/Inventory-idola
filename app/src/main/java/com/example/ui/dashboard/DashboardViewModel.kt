package com.example.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.HubModule
import com.example.modules.baretur.data.local.BaHistoryEntity
import com.example.modules.baretur.data.local.BaReturDatabase
import com.example.modules.baretur.data.remote.GasApiService
import com.example.modules.baretur.data.repository.BaRepository
import com.example.modules.jadwalpi.data.remote.JadwalPiRepository
import com.example.modules.pi.data.local.PiDatabase
import com.example.modules.pi.data.local.PiEntity
import com.example.modules.pi.data.model.HistoryItem
import com.example.modules.pi.data.repository.PiRepository
import com.example.modules.piglobal.data.local.PiGlobalDatabase
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.data.model.MonitoringRecord
import com.example.modules.piglobal.data.remote.PiGlobalSyncService
import com.example.modules.piglobal.data.repository.PiGlobalRepository
import com.example.modules.piglobal.util.PiConstants
import com.example.modules.stockopname.data.local.StockOpnameDatabase
import com.example.modules.stockopname.data.local.StockOpnameEntity
import com.example.modules.stockopname.data.remote.GasRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class MonitoringPeriod(val label: String) {
    HARIAN("Harian"),
    BULANAN("Bulanan")
}

enum class ActivityModuleKey(
    val title: String,
    val shortTitle: String,
    val colorHex: Long,
    val hubModule: HubModule
) {
    BA_RETUR("BA Retur", "Retur", 0xFF059669, HubModule.BA_RETUR),
    BA_PI("BA Setelah PI", "Stlh PI", 0xFF4F46E5, HubModule.BA_PI),
    BA_PRA_PI("BA Sebelum PI", "Sblm PI", 0xFF0891B2, HubModule.BA_PRA_PI),
    MONITORING_PI("Monitoring Hasil PI", "Mon. PI", 0xFF1E3A8A, HubModule.MONITORING_PI),
    IDENTIFIKASI_PI("Identifikasi Hasil PI", "Iden. PI", 0xFF7C3AED, HubModule.IDENTIFIKASI_PI)
}

data class UnifiedInputActivity(
    val id: String,
    val module: ActivityModuleKey,
    val storeName: String,
    val dateKey: String,   // yyyy-MM-dd
    val monthKey: String,  // yyyy-MM
    val displayDate: String,
    val sortMillis: Long,
    val summaryMetric: String,
    val isPendingSync: Boolean = false
)

data class ChartBarPoint(
    val key: String,       // yyyy-MM-dd or yyyy-MM
    val label: String,     // e.g. "21" or "Nov"
    val subLabel: String,  // e.g. "Sab" or "26"
    val count: Int,
    val isSelected: Boolean
)

data class ModuleSummaryStat(
    val module: ActivityModuleKey,
    val count: Int,
    val uniqueStores: Int,
    val pendingCount: Int,
    val shareRatio: Float
)

data class DashboardMonitoringState(
    val period: MonitoringPeriod = MonitoringPeriod.HARIAN,
    val selectedDayKey: String = todayKey(),
    val selectedMonthKey: String = currentMonthKey(),
    val periodTitle: String = formatDayTitle(todayKey()),
    val isCurrentPeriod: Boolean = true,
    val totalInputs: Int = 0,
    val previousPeriodInputs: Int = 0,
    val deltaVsPrevious: Int = 0,
    val uniqueStoresCount: Int = 0,
    val pendingSyncTotal: Int = 0,
    val todayTotalInputs: Int = 0,
    val thisMonthTotalInputs: Int = 0,
    val allTimeTotalInputs: Int = 0,
    val chartPoints: List<ChartBarPoint> = emptyList(),
    val moduleBreakdown: List<ModuleSummaryStat> = emptyList(),
    val recentActivities: List<UnifiedInputActivity> = emptyList(),
    val selectedModuleFilter: ActivityModuleKey? = null,
    val isRefreshing: Boolean = false,
    val lastSyncText: String = "Memuat data..."
)

private data class FilterSelection(
    val period: MonitoringPeriod = MonitoringPeriod.HARIAN,
    val selectedDayKey: String = todayKey(),
    val selectedMonthKey: String = currentMonthKey(),
    val moduleFilter: ActivityModuleKey? = null
)

private data class RawDashboardSources(
    val baRetur: List<BaHistoryEntity> = emptyList(),
    val baSetelahPi: List<StockOpnameEntity> = emptyList(),
    val baSebelumLocal: List<PiEntity> = emptyList(),
    val baSebelumRemote: List<HistoryItem> = emptyList(),
    val monitoringLocal: List<MonitoringRecord> = emptyList(),
    val monitoringRemote: List<MonitoringRecord> = emptyList(),
    val identifikasi: List<IdentifikasiRecord> = emptyList()
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val baDb = BaReturDatabase.getInstance(application)
    private val baRepository = BaRepository(application, GasApiService(), baDb)

    private val stockOpnameDb = StockOpnameDatabase.getDatabase(application)
    private val stockOpnameRepo = GasRepository(application, stockOpnameDb.stockOpnameDao())

    private val piDb = PiDatabase.getInstance(application)
    private val piRepo = PiRepository(application, database = piDb)

    private val piGlobalDb = PiGlobalDatabase.getDatabase(application)
    private val piGlobalSyncService = PiGlobalSyncService()
    private val piGlobalRepo = PiGlobalRepository(piGlobalDb, application, piGlobalSyncService)
    private val jadwalPiRepo = JadwalPiRepository(application)

    private val _filter = MutableStateFlow(FilterSelection())
    private val _remotePiHistory = MutableStateFlow<List<HistoryItem>>(emptyList())
    private val _remoteMonitoring = MutableStateFlow<List<MonitoringRecord>>(emptyList())
    private val _isRefreshing = MutableStateFlow(false)
    private val _lastSyncText = MutableStateFlow("Data lokal aktif")

    private val _uiState = MutableStateFlow(DashboardMonitoringState())
    val uiState: StateFlow<DashboardMonitoringState> = _uiState.asStateFlow()

    init {
        observeAllSources()
        refreshAllSources()
    }

    private fun observeAllSources() {
        val localCoreFlow = combine(
            baDb.baHistoryDao().getAll(),
            stockOpnameDb.stockOpnameDao().getAllRecordsFlow(),
            piDb.piDao().getAllDocuments(),
            piGlobalDb.monitoringDao().getAllFlow(),
            piGlobalDb.identifikasiDao().getAllFlow()
        ) { baRetur, baSetelahPi, baSebelumLocal, monitoringLocal, identifikasi ->
            RawDashboardSources(
                baRetur = baRetur,
                baSetelahPi = baSetelahPi,
                baSebelumLocal = baSebelumLocal,
                monitoringLocal = monitoringLocal,
                identifikasi = identifikasi
            )
        }

        val allDataFlow = combine(
            localCoreFlow,
            _remotePiHistory,
            _remoteMonitoring
        ) { core, remotePi, remoteMon ->
            core.copy(
                baSebelumRemote = remotePi,
                monitoringRemote = remoteMon
            )
        }

        viewModelScope.launch {
            combine(
                allDataFlow,
                _filter,
                _isRefreshing,
                _lastSyncText
            ) { sources, filter, refreshing, syncText ->
                computeDashboardState(sources, filter, refreshing, syncText)
            }.collect { computed ->
                _uiState.value = computed
            }
        }
    }

    fun setPeriod(period: MonitoringPeriod) {
        _filter.update { it.copy(period = period, moduleFilter = null) }
    }

    fun selectBarKey(key: String) {
        _filter.update { current ->
            when (current.period) {
                MonitoringPeriod.HARIAN -> current.copy(selectedDayKey = key)
                MonitoringPeriod.BULANAN -> current.copy(selectedMonthKey = key)
            }
        }
    }

    fun shiftPeriod(delta: Int) {
        _filter.update { current ->
            when (current.period) {
                MonitoringPeriod.HARIAN -> {
                    val cal = parseDayKeyToCal(current.selectedDayKey)
                    cal.add(Calendar.DAY_OF_MONTH, delta)
                    current.copy(selectedDayKey = calToDayKey(cal))
                }
                MonitoringPeriod.BULANAN -> {
                    val cal = parseMonthKeyToCal(current.selectedMonthKey)
                    cal.add(Calendar.MONTH, delta)
                    current.copy(selectedMonthKey = calToMonthKey(cal))
                }
            }
        }
    }

    fun jumpToCurrentPeriod() {
        _filter.update { current ->
            when (current.period) {
                MonitoringPeriod.HARIAN -> current.copy(selectedDayKey = todayKey())
                MonitoringPeriod.BULANAN -> current.copy(selectedMonthKey = currentMonthKey())
            }
        }
    }

    fun toggleModuleFilter(module: ActivityModuleKey) {
        _filter.update { current ->
            current.copy(
                moduleFilter = if (current.moduleFilter == module) null else module
            )
        }
    }

    fun refreshAllSources() {
        if (_isRefreshing.value) return
        viewModelScope.launch(Dispatchers.IO) {
            _isRefreshing.value = true
            try {
                var successCount = 0
                coroutineScope {
                    val jobs = listOf(
                        async {
                            runCatching { baRepository.fetchBaList() }
                                .getOrNull()?.isSuccess == true
                        },
                        async {
                            runCatching { stockOpnameRepo.fetchRiwayat() }
                                .getOrNull()?.isSuccess == true
                        },
                        async {
                            val res = runCatching { piRepo.fetchHistoryFromSheets() }.getOrNull()
                            if (res != null && res.isSuccess) {
                                _remotePiHistory.value = res.getOrNull().orEmpty()
                                true
                            } else false
                        },
                        async {
                            val monUrl = runCatching {
                                piGlobalRepo.getConfig("monitoring_api_url")
                            }.getOrNull()?.takeIf { it.isNotBlank() } ?: PiConstants.DEFAULT_MONITORING_URL
                            val res = runCatching { piGlobalSyncService.fetchMonitoringInit(monUrl) }.getOrNull()
                            if (res != null && res.isSuccess) {
                                _remoteMonitoring.value = res.getOrNull()?.second.orEmpty()
                                true
                            } else false
                        },
                        async {
                            val idenUrl = runCatching {
                                piGlobalRepo.getConfig("identifikasi_api_url")
                            }.getOrNull()?.takeIf { it.isNotBlank() } ?: PiConstants.DEFAULT_IDENTIFIKASI_URL
                            runCatching { piGlobalRepo.refreshIdentifikasiRecordsOnly(idenUrl) }
                                .getOrNull()?.isSuccess == true
                        },
                        async {
                            runCatching { jadwalPiRepo.fetchSchedule(forceSheet = false) }
                                .getOrNull()?.isSuccess == true
                        }
                    )
                    successCount = jobs.awaitAll().count { it }
                }
                val timeStr = SimpleDateFormat("HH:mm", Locale("id", "ID")).format(Date())
                _lastSyncText.value = if (successCount > 0) {
                    "Tersinkron $timeStr ($successCount/6 sumber)"
                } else {
                    "Mode offline • Data lokal"
                }
            } catch (_: Exception) {
                _lastSyncText.value = "Mode offline • Data lokal"
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    private fun computeDashboardState(
        sources: RawDashboardSources,
        filter: FilterSelection,
        isRefreshing: Boolean,
        syncText: String
    ): DashboardMonitoringState {
        val unified = buildUnifiedActivities(sources)

        val today = todayKey()
        val thisMonth = currentMonthKey()
        val todayTotal = unified.count { it.dateKey == today }
        val thisMonthTotal = unified.count { it.monthKey == thisMonth }
        val pendingTotal = unified.count { it.isPendingSync }

        val periodActivities: List<UnifiedInputActivity>
        val previousActivitiesCount: Int
        val periodTitle: String
        val isCurrent: Boolean
        val chartPoints: List<ChartBarPoint>

        if (filter.period == MonitoringPeriod.HARIAN) {
            val selectedDay = filter.selectedDayKey
            periodActivities = unified.filter { it.dateKey == selectedDay }
            val prevCal = parseDayKeyToCal(selectedDay).apply { add(Calendar.DAY_OF_MONTH, -1) }
            val prevDay = calToDayKey(prevCal)
            previousActivitiesCount = unified.count { it.dateKey == prevDay }
            periodTitle = formatDayTitle(selectedDay)
            isCurrent = selectedDay == today

            // 7-day rolling window ending at max(selectedDay, today) if within last 6 days, else ending at selectedDay
            val endCal = if (selectedDay >= today) {
                parseDayKeyToCal(selectedDay)
            } else {
                val todayCal = parseDayKeyToCal(today)
                val selCal = parseDayKeyToCal(selectedDay)
                val diffDays = ((todayCal.timeInMillis - selCal.timeInMillis) / 86_400_000L).toInt()
                if (diffDays in 0..6) todayCal else selCal
            }
            val countsByDay = unified.groupingBy { it.dateKey }.eachCount()
            chartPoints = (6 downTo 0).map { offset ->
                val c = (endCal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, -offset) }
                val key = calToDayKey(c)
                ChartBarPoint(
                    key = key,
                    label = c.get(Calendar.DAY_OF_MONTH).toString(),
                    subLabel = shortDayNameId(c.get(Calendar.DAY_OF_WEEK)),
                    count = countsByDay[key] ?: 0,
                    isSelected = key == selectedDay
                )
            }
        } else {
            val selectedMonth = filter.selectedMonthKey
            periodActivities = unified.filter { it.monthKey == selectedMonth }
            val prevCal = parseMonthKeyToCal(selectedMonth).apply { add(Calendar.MONTH, -1) }
            val prevMonth = calToMonthKey(prevCal)
            previousActivitiesCount = unified.count { it.monthKey == prevMonth }
            periodTitle = formatMonthTitle(selectedMonth)
            isCurrent = selectedMonth == thisMonth

            val endCal = if (selectedMonth >= thisMonth) {
                parseMonthKeyToCal(selectedMonth)
            } else {
                val nowCal = parseMonthKeyToCal(thisMonth)
                val selCal = parseMonthKeyToCal(selectedMonth)
                val diffMonths = (nowCal.get(Calendar.YEAR) - selCal.get(Calendar.YEAR)) * 12 +
                    (nowCal.get(Calendar.MONTH) - selCal.get(Calendar.MONTH))
                if (diffMonths in 0..5) nowCal else selCal
            }
            val countsByMonth = unified.groupingBy { it.monthKey }.eachCount()
            chartPoints = (5 downTo 0).map { offset ->
                val c = (endCal.clone() as Calendar).apply { add(Calendar.MONTH, -offset) }
                val key = calToMonthKey(c)
                ChartBarPoint(
                    key = key,
                    label = shortMonthNameId(c.get(Calendar.MONTH)),
                    subLabel = (c.get(Calendar.YEAR) % 100).toString().padStart(2, '0'),
                    count = countsByMonth[key] ?: 0,
                    isSelected = key == selectedMonth
                )
            }
        }

        val totalInPeriod = periodActivities.size
        val uniqueStores = periodActivities
            .map { it.storeName.trim().uppercase(Locale.ROOT) }
            .filter { it.isNotBlank() && it != "-" }
            .toSet()
            .size

        val moduleBreakdown = ActivityModuleKey.values().map { mod ->
            val items = periodActivities.filter { it.module == mod }
            val stores = items
                .map { it.storeName.trim().uppercase(Locale.ROOT) }
                .filter { it.isNotBlank() && it != "-" }
                .toSet()
                .size
            val pending = items.count { it.isPendingSync }
            val share = if (totalInPeriod > 0) items.size.toFloat() / totalInPeriod.toFloat() else 0f
            ModuleSummaryStat(
                module = mod,
                count = items.size,
                uniqueStores = stores,
                pendingCount = pending,
                shareRatio = share
            )
        }

        val filteredRecent = periodActivities
            .let { list ->
                val f = filter.moduleFilter
                if (f != null) list.filter { it.module == f } else list
            }
            .sortedByDescending { it.sortMillis }
            .take(8)

        return DashboardMonitoringState(
            period = filter.period,
            selectedDayKey = filter.selectedDayKey,
            selectedMonthKey = filter.selectedMonthKey,
            periodTitle = periodTitle,
            isCurrentPeriod = isCurrent,
            totalInputs = totalInPeriod,
            previousPeriodInputs = previousActivitiesCount,
            deltaVsPrevious = totalInPeriod - previousActivitiesCount,
            uniqueStoresCount = uniqueStores,
            pendingSyncTotal = pendingTotal,
            todayTotalInputs = todayTotal,
            thisMonthTotalInputs = thisMonthTotal,
            allTimeTotalInputs = unified.size,
            chartPoints = chartPoints,
            moduleBreakdown = moduleBreakdown,
            recentActivities = filteredRecent,
            selectedModuleFilter = filter.moduleFilter,
            isRefreshing = isRefreshing,
            lastSyncText = syncText
        )
    }

    private fun buildUnifiedActivities(sources: RawDashboardSources): List<UnifiedInputActivity> {
        val result = mutableListOf<UnifiedInputActivity>()

        // 1. BA Retur
        val seenRetur = HashSet<String>()
        sources.baRetur.forEach { item ->
            val key = item.nomor.trim()
            if (key.isNotEmpty() && !seenRetur.add(key)) return@forEach
            val parsed = parseFlexibleDate(item.tanggal, fallbackMillis = item.lastUpdated)
            val metric = buildString {
                if (item.totalQty > 0) append("${item.totalQty} Qty")
                if (item.totalNilai > 0L) {
                    if (isNotEmpty()) append(" • ")
                    append("Rp ${formatCompactNumber(item.totalNilai)}")
                }
                if (isEmpty()) append(item.status.ifBlank { "Tersimpan" })
            }
            result.add(
                UnifiedInputActivity(
                    id = "retur_$key",
                    module = ActivityModuleKey.BA_RETUR,
                    storeName = item.toko.ifBlank { "-" },
                    dateKey = parsed.dayKey,
                    monthKey = parsed.monthKey,
                    displayDate = formatShortDate(parsed.dayKey),
                    sortMillis = parsed.sortMillis,
                    summaryMetric = metric,
                    isPendingSync = false
                )
            )
        }

        // 2. BA Setelah PI (deduplicated by base ID)
        val stockOpnameByBase = linkedMapOf<String, StockOpnameEntity>()
        sources.baSetelahPi.forEach { rec ->
            val baseId = rec.id.replace(Regex("_\\d+$"), "").trim().ifBlank { rec.id }
            val existing = stockOpnameByBase[baseId]
            if (existing == null || !rec.isSynced) {
                stockOpnameByBase[baseId] = rec
            }
        }
        stockOpnameByBase.values.forEach { rec ->
            val parsed = parseFlexibleDate(rec.tanggal, rec.timestamp, rec.id)
            val sign = if (rec.selisih < 0) "-" else if (rec.selisih > 0) "+" else ""
            val metric = "Selisih ${sign}Rp ${formatCompactNumber(kotlin.math.abs(rec.selisih))}"
            result.add(
                UnifiedInputActivity(
                    id = "bapi_${rec.id}",
                    module = ActivityModuleKey.BA_PI,
                    storeName = rec.toko.ifBlank { "-" },
                    dateKey = parsed.dayKey,
                    monthKey = parsed.monthKey,
                    displayDate = formatShortDate(parsed.dayKey),
                    sortMillis = parsed.sortMillis,
                    summaryMetric = metric,
                    isPendingSync = !rec.isSynced
                )
            )
        }

        // 3. BA Sebelum PI (merge remote + local by idPi)
        val piCombined = linkedMapOf<String, UnifiedInputActivity>()
        sources.baSebelumRemote.forEach { remote ->
            val id = remote.idPi.trim()
            if (id.isEmpty()) return@forEach
            val parsed = parseFlexibleDate(remote.tanggalPi, remote.waktuSimpan, id)
            val metric = buildString {
                val grp = remote.groupPi?.trim().orEmpty()
                if (grp.isNotEmpty()) append("Group: $grp")
                val kode = remote.kodeToko?.trim().orEmpty()
                if (kode.isNotEmpty()) {
                    if (isNotEmpty()) append(" • ")
                    append(kode)
                }
                if (isEmpty()) append("ID: $id")
            }
            piCombined[id] = UnifiedInputActivity(
                id = "baprapi_$id",
                module = ActivityModuleKey.BA_PRA_PI,
                storeName = remote.namaToko?.takeIf { it.isNotBlank() } ?: "-",
                dateKey = parsed.dayKey,
                monthKey = parsed.monthKey,
                displayDate = formatShortDate(parsed.dayKey),
                sortMillis = parsed.sortMillis,
                summaryMetric = metric,
                isPendingSync = false
            )
        }
        sources.baSebelumLocal.forEach { local ->
            val id = local.idPi.trim()
            if (id.isEmpty()) return@forEach
            val existing = piCombined[id]
            if (existing == null || !local.isSynced) {
                val parsed = parseFlexibleDate(local.tglPi, local.tglPiDisplay, id, fallbackMillis = local.updatedAt)
                val sign = if (local.selisih < 0) "-" else if (local.selisih > 0) "+" else ""
                piCombined[id] = UnifiedInputActivity(
                    id = "baprapi_$id",
                    module = ActivityModuleKey.BA_PRA_PI,
                    storeName = local.namaToko.ifBlank { "-" },
                    dateKey = parsed.dayKey,
                    monthKey = parsed.monthKey,
                    displayDate = formatShortDate(parsed.dayKey),
                    sortMillis = parsed.sortMillis,
                    summaryMetric = "Selisih ${sign}Rp ${formatCompactNumber(kotlin.math.abs(local.selisih))}",
                    isPendingSync = !local.isSynced
                )
            }
        }
        result.addAll(piCombined.values)

        // 4. Monitoring Hasil PI (merge remote + local without duplicating)
        val monitoringDedup = linkedMapOf<String, MonitoringRecord>()
        sources.monitoringRemote.forEach { rec ->
            val key = if (rec.remoteNo > 0) {
                "rem_${rec.remoteNo}"
            } else {
                "${rec.tanggal.trim()}|${rec.idToko.trim()}|${rec.kategori.trim()}|${rec.sistem}|${rec.fisik}"
            }
            monitoringDedup[key] = rec
        }
        sources.monitoringLocal.forEach { rec ->
            val key = if (rec.remoteNo > 0) {
                "rem_${rec.remoteNo}"
            } else {
                "${rec.tanggal.trim()}|${rec.idToko.trim()}|${rec.kategori.trim()}|${rec.sistem}|${rec.fisik}"
            }
            if (!monitoringDedup.containsKey(key) || rec.status == "PENDING") {
                monitoringDedup[key] = rec
            }
        }
        monitoringDedup.values.forEachIndexed { idx, rec ->
            val parsed = parseFlexibleDate(rec.tanggal, rec.tanggalTxt, fallbackMillis = rec.createdAt)
            val sign = if (rec.selisih < 0) "-" else if (rec.selisih > 0) "+" else ""
            val storeLabel = listOf(rec.idToko, rec.location)
                .filter { it.isNotBlank() }
                .joinToString(" - ")
                .ifBlank { "-" }
            result.add(
                UnifiedInputActivity(
                    id = "mon_${rec.id}_${rec.remoteNo}_$idx",
                    module = ActivityModuleKey.MONITORING_PI,
                    storeName = storeLabel,
                    dateKey = parsed.dayKey,
                    monthKey = parsed.monthKey,
                    displayDate = formatShortDate(parsed.dayKey),
                    sortMillis = parsed.sortMillis,
                    summaryMetric = "${rec.kategori.ifBlank { "PI" }} • Selisih ${sign}${formatCompactNumber(kotlin.math.abs(rec.selisih))}",
                    isPendingSync = rec.status.equals("PENDING", ignoreCase = true)
                )
            )
        }

        // 5. Identifikasi Hasil PI
        val identDedup = linkedMapOf<String, IdentifikasiRecord>()
        sources.identifikasi.forEach { rec ->
            val key = if (rec.remoteRow > 0) {
                "row_${rec.remoteRow}"
            } else {
                "${rec.timestamp.trim()}|${rec.toko.trim()}|${rec.sku.trim()}|${rec.qtySistem}|${rec.qtyFisik}"
            }
            if (!identDedup.containsKey(key) || rec.status == "LOCAL") {
                identDedup[key] = rec
            }
        }
        identDedup.values.forEachIndexed { idx, rec ->
            val parsed = parseFlexibleDate(rec.timestamp, fallbackMillis = rec.createdAt)
            val sign = if (rec.selisihRp < 0) "-" else if (rec.selisihRp > 0) "+" else ""
            val metric = buildString {
                if (rec.sku.isNotBlank()) append("SKU ${rec.sku}")
                if (rec.selisihRp != 0L) {
                    if (isNotEmpty()) append(" • ")
                    append("${sign}Rp ${formatCompactNumber(kotlin.math.abs(rec.selisihRp))}")
                } else if (rec.kriteria.isNotBlank()) {
                    if (isNotEmpty()) append(" • ")
                    append(rec.kriteria)
                }
            }.ifBlank { "Temuan SKU" }
            result.add(
                UnifiedInputActivity(
                    id = "iden_${rec.id}_${rec.remoteRow}_$idx",
                    module = ActivityModuleKey.IDENTIFIKASI_PI,
                    storeName = rec.toko.ifBlank { "-" },
                    dateKey = parsed.dayKey,
                    monthKey = parsed.monthKey,
                    displayDate = formatShortDate(parsed.dayKey),
                    sortMillis = parsed.sortMillis,
                    summaryMetric = metric,
                    isPendingSync = rec.status.equals("LOCAL", ignoreCase = true)
                )
            )
        }

        return result
    }
}

private data class ParsedDateInfo(
    val dayKey: String,
    val monthKey: String,
    val sortMillis: Long
)

private val ISO_DATE_REGEX = Regex("""(\d{4})-(\d{1,2})-(\d{1,2})""")
private val DMY_DATE_REGEX = Regex("""(\d{1,2})[/-](\d{1,2})[/-](\d{4})""")
private val TEXT_MONTH_REGEX = Regex("""(\d{1,2})\s+([A-Za-z]+)\s+(\d{4})""")
private val COMPACT_ID_DATE_REGEX = Regex("""(20\d{2})(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])""")
private val TIME_REGEX = Regex("""(\d{1,2}):(\d{2})(?::(\d{2}))?""")

private val MONTH_MAP_ID = mapOf(
    "jan" to 1, "januari" to 1, "january" to 1,
    "feb" to 2, "februari" to 2, "february" to 2,
    "mar" to 3, "maret" to 3, "march" to 3,
    "apr" to 4, "april" to 4,
    "mei" to 5, "may" to 5,
    "jun" to 6, "juni" to 6, "june" to 6,
    "jul" to 7, "juli" to 7, "july" to 7,
    "agu" to 8, "ags" to 8, "agustus" to 8, "aug" to 8, "august" to 8,
    "sep" to 9, "sept" to 9, "september" to 9,
    "okt" to 10, "oktober" to 10, "oct" to 10, "october" to 10,
    "nov" to 11, "november" to 11,
    "des" to 12, "desember" to 12, "dec" to 12, "december" to 12
)

private fun parseFlexibleDate(vararg candidates: String?, fallbackMillis: Long = 0L): ParsedDateInfo {
    for (raw in candidates) {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) continue

        val timeMatch = TIME_REGEX.find(text)
        val hour = timeMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 23) ?: 12
        val minute = timeMatch?.groupValues?.getOrNull(2)?.toIntOrNull()?.coerceIn(0, 59) ?: 0
        val second = timeMatch?.groupValues?.getOrNull(3)?.toIntOrNull()?.coerceIn(0, 59) ?: 0

        ISO_DATE_REGEX.find(text)?.let { m ->
            val y = m.groupValues[1].toIntOrNull()
            val mo = m.groupValues[2].toIntOrNull()
            val d = m.groupValues[3].toIntOrNull()
            if (isValidYmd(y, mo, d)) {
                return buildParsedDate(y!!, mo!!, d!!, hour, minute, second)
            }
        }

        DMY_DATE_REGEX.find(text)?.let { m ->
            val d = m.groupValues[1].toIntOrNull()
            val mo = m.groupValues[2].toIntOrNull()
            val y = m.groupValues[3].toIntOrNull()
            if (isValidYmd(y, mo, d)) {
                return buildParsedDate(y!!, mo!!, d!!, hour, minute, second)
            }
        }

        TEXT_MONTH_REGEX.find(text)?.let { m ->
            val d = m.groupValues[1].toIntOrNull()
            val mo = MONTH_MAP_ID[m.groupValues[2].lowercase(Locale.ROOT)]
            val y = m.groupValues[3].toIntOrNull()
            if (isValidYmd(y, mo, d)) {
                return buildParsedDate(y!!, mo!!, d!!, hour, minute, second)
            }
        }

        COMPACT_ID_DATE_REGEX.find(text)?.let { m ->
            val y = m.groupValues[1].toIntOrNull()
            val mo = m.groupValues[2].toIntOrNull()
            val d = m.groupValues[3].toIntOrNull()
            if (isValidYmd(y, mo, d)) {
                return buildParsedDate(y!!, mo!!, d!!, hour, minute, second)
            }
        }
    }

    val cal = Calendar.getInstance().apply {
        timeInMillis = if (fallbackMillis > 0L) fallbackMillis else System.currentTimeMillis()
    }
    val dayKey = calToDayKey(cal)
    return ParsedDateInfo(
        dayKey = dayKey,
        monthKey = dayKey.substring(0, 7),
        sortMillis = cal.timeInMillis
    )
}

private fun isValidYmd(y: Int?, mo: Int?, d: Int?): Boolean {
    return y != null && mo != null && d != null && y in 2000..2100 && mo in 1..12 && d in 1..31
}

private fun buildParsedDate(y: Int, mo: Int, d: Int, h: Int, min: Int, sec: Int): ParsedDateInfo {
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, y)
        set(Calendar.MONTH, mo - 1)
        set(Calendar.DAY_OF_MONTH, d)
        set(Calendar.HOUR_OF_DAY, h)
        set(Calendar.MINUTE, min)
        set(Calendar.SECOND, sec)
        set(Calendar.MILLISECOND, 0)
    }
    val dayKey = String.format(Locale.US, "%04d-%02d-%02d", y, mo, d)
    val monthKey = String.format(Locale.US, "%04d-%02d", y, mo)
    return ParsedDateInfo(dayKey = dayKey, monthKey = monthKey, sortMillis = cal.timeInMillis)
}

internal fun todayKey(): String = calToDayKey(Calendar.getInstance())

internal fun currentMonthKey(): String = calToMonthKey(Calendar.getInstance())

private fun calToDayKey(cal: Calendar): String = String.format(
    Locale.US,
    "%04d-%02d-%02d",
    cal.get(Calendar.YEAR),
    cal.get(Calendar.MONTH) + 1,
    cal.get(Calendar.DAY_OF_MONTH)
)

private fun calToMonthKey(cal: Calendar): String = String.format(
    Locale.US,
    "%04d-%02d",
    cal.get(Calendar.YEAR),
    cal.get(Calendar.MONTH) + 1
)

private fun parseDayKeyToCal(dayKey: String): Calendar {
    val parts = dayKey.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
    val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
    val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
    return Calendar.getInstance().apply {
        set(Calendar.YEAR, y)
        set(Calendar.MONTH, m)
        set(Calendar.DAY_OF_MONTH, d)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}

private fun parseMonthKeyToCal(monthKey: String): Calendar {
    val parts = monthKey.split("-")
    val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
    val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
    return Calendar.getInstance().apply {
        set(Calendar.YEAR, y)
        set(Calendar.MONTH, m)
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
}

private fun shortDayNameId(dayOfWeek: Int): String = when (dayOfWeek) {
    Calendar.SUNDAY -> "Min"
    Calendar.MONDAY -> "Sen"
    Calendar.TUESDAY -> "Sel"
    Calendar.WEDNESDAY -> "Rab"
    Calendar.THURSDAY -> "Kam"
    Calendar.FRIDAY -> "Jum"
    Calendar.SATURDAY -> "Sab"
    else -> ""
}

private fun fullDayNameId(dayOfWeek: Int): String = when (dayOfWeek) {
    Calendar.SUNDAY -> "Minggu"
    Calendar.MONDAY -> "Senin"
    Calendar.TUESDAY -> "Selasa"
    Calendar.WEDNESDAY -> "Rabu"
    Calendar.THURSDAY -> "Kamis"
    Calendar.FRIDAY -> "Jumat"
    Calendar.SATURDAY -> "Sabtu"
    else -> ""
}

private fun shortMonthNameId(monthZeroBased: Int): String = when (monthZeroBased) {
    0 -> "Jan"
    1 -> "Feb"
    2 -> "Mar"
    3 -> "Apr"
    4 -> "Mei"
    5 -> "Jun"
    6 -> "Jul"
    7 -> "Agu"
    8 -> "Sep"
    9 -> "Okt"
    10 -> "Nov"
    11 -> "Des"
    else -> ""
}

private fun fullMonthNameId(monthZeroBased: Int): String = when (monthZeroBased) {
    0 -> "Januari"
    1 -> "Februari"
    2 -> "Maret"
    3 -> "April"
    4 -> "Mei"
    5 -> "Juni"
    6 -> "Juli"
    7 -> "Agustus"
    8 -> "September"
    9 -> "Oktober"
    10 -> "November"
    11 -> "Desember"
    else -> ""
}

internal fun formatDayTitle(dayKey: String): String {
    val cal = parseDayKeyToCal(dayKey)
    val dayName = fullDayNameId(cal.get(Calendar.DAY_OF_WEEK))
    val dayNum = cal.get(Calendar.DAY_OF_MONTH)
    val monthName = shortMonthNameId(cal.get(Calendar.MONTH))
    val year = cal.get(Calendar.YEAR)
    return "$dayName, $dayNum $monthName $year"
}

internal fun formatMonthTitle(monthKey: String): String {
    val cal = parseMonthKeyToCal(monthKey)
    return "${fullMonthNameId(cal.get(Calendar.MONTH))} ${cal.get(Calendar.YEAR)}"
}

private fun formatShortDate(dayKey: String): String {
    val cal = parseDayKeyToCal(dayKey)
    return "${cal.get(Calendar.DAY_OF_MONTH)} ${shortMonthNameId(cal.get(Calendar.MONTH))} ${cal.get(Calendar.YEAR)}"
}

private fun formatCompactNumber(value: Long): String {
    return NumberFormat.getNumberInstance(Locale("id", "ID")).format(value)
}
