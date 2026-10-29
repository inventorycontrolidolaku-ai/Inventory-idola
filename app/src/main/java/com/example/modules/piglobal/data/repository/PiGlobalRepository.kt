package com.example.modules.piglobal.data.repository

import android.content.Context
import com.example.modules.piglobal.data.local.PiGlobalDatabase
import com.example.modules.piglobal.data.model.AppConfig
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.data.model.MonitoringRecord
import com.example.modules.piglobal.data.model.SkuMasterItem
import com.example.modules.piglobal.data.model.StoreItem
import com.example.modules.piglobal.data.remote.PiGlobalSyncService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArrayList

class PiGlobalRepository(
    private val database: PiGlobalDatabase,
    private val context: Context? = null,
    private val syncService: PiGlobalSyncService = PiGlobalSyncService()
) {
    private val monitoringDao = database.monitoringDao()
    private val identifikasiDao = database.identifikasiDao()
    private val masterDao = database.masterDao()

    private val memorySkuCache = CopyOnWriteArrayList<SkuMasterItem>()

    init {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Strictly remove any leftover dummy SKUs
                masterDao.deleteDummySkus()

                // 1. Ensure local stores are populated
                if (masterDao.getStoreCount() == 0) {
                    masterDao.insertStores(com.example.modules.piglobal.util.PiGlobalConstants.DEFAULT_STORES)
                }

                // 2. Ensure local real SKUs are loaded in cache & SQLite
                val localSkus = masterDao.getAllSkusList()
                if (localSkus.isNotEmpty()) {
                    memorySkuCache.addAll(localSkus)
                } else {
                    var populatedFromHub = false
                    if (context != null) {
                        try {
                            val baDb = com.example.modules.baretur.data.local.BaReturDatabase.getInstance(context)
                            val baItems = baDb.masterBarangDao().search("")
                            if (baItems.isNotEmpty()) {
                                val mapped = baItems.map { SkuMasterItem(it.sku, it.nama, it.harga) }
                                masterDao.insertSkus(mapped)
                                memorySkuCache.addAll(mapped)
                                populatedFromHub = true
                            }
                        } catch (e: Exception) {
                            // ignore
                        }
                    }

                    if (!populatedFromHub) {
                        masterDao.insertSkus(com.example.modules.piglobal.util.PiGlobalConstants.DEFAULT_REAL_SKUS)
                        memorySkuCache.addAll(com.example.modules.piglobal.util.PiGlobalConstants.DEFAULT_REAL_SKUS)
                    }
                }
            } catch (e: Exception) {
                // ignore
            }
        }
    }

    val pendingMonitoringFlow: Flow<List<MonitoringRecord>> = monitoringDao.getPendingFlow()
    val allMonitoringFlow: Flow<List<MonitoringRecord>> = monitoringDao.getAllFlow()
    val syncedMonitoringFlow: Flow<List<MonitoringRecord>> = monitoringDao.getSyncedHistoryFlow()

    val allIdentifikasiFlow: Flow<List<IdentifikasiRecord>> = identifikasiDao.getAllFlow()
    val recentIdentifikasiFlow: Flow<List<IdentifikasiRecord>> = identifikasiDao.getRecentFlow(5)

    val storesFlow: Flow<List<StoreItem>> = masterDao.getAllStoresFlow()
    val skusFlow: Flow<List<SkuMasterItem>> = masterDao.getAllSkusFlow()
    val configsFlow: Flow<List<AppConfig>> = masterDao.getAllConfigsFlow()

    suspend fun addMonitoringRecord(record: MonitoringRecord): Long {
        return monitoringDao.insert(record)
    }

    suspend fun updateMonitoringRecord(record: MonitoringRecord, url: String? = null): Result<Boolean> {
        monitoringDao.update(record)
        if (!url.isNullOrBlank() && (record.remoteNo > 0 || record.status == "SYNCED")) {
            val res = syncService.updateMonitoringRow(url, record)
            return res
        }
        return Result.success(true)
    }

    suspend fun deleteMonitoringRecord(record: MonitoringRecord, url: String? = null): Result<Boolean> {
        monitoringDao.deleteById(record.id)
        if (!url.isNullOrBlank() && (record.remoteNo > 0 || record.status == "SYNCED")) {
            val res = syncService.deleteMonitoringRow(url, record)
            return res
        }
        return Result.success(true)
    }

    suspend fun deleteMonitoringById(id: Long, url: String? = null): Result<Boolean> {
        val record = monitoringDao.getById(id)
        return if (record != null) {
            deleteMonitoringRecord(record, url)
        } else {
            monitoringDao.deleteById(id)
            Result.success(true)
        }
    }

    suspend fun clearPendingMonitoring() {
        monitoringDao.clearPending()
    }

    suspend fun sendMonitoringBatch(url: String, items: List<MonitoringRecord>): Result<Int> {
        if (items.isEmpty()) return Result.success(0)
        val result = syncService.sendMonitoringRows(url, items)
        if (result.isSuccess) {
            val ids = items.map { it.id }.filter { it > 0 }
            if (ids.isNotEmpty()) {
                monitoringDao.markAsSynced(ids)
            }
        }
        return result
    }

    suspend fun saveIdentifikasiBatch(
        timestamp: String,
        tim: String,
        pic: String,
        toko: String,
        sumber: String,
        items: List<IdentifikasiRecord>,
        url: String?
    ): Result<Int> {
        if (items.isEmpty()) return Result.failure(Exception("Tidak ada item SKU"))
        // Always save locally first so user never loses input!
        val insertedIds = identifikasiDao.insertAll(items)

        // If URL provided, try to send to Google Sheets
        if (!url.isNullOrBlank()) {
            val syncResult = syncService.sendIdentifikasiBatch(
                url = url,
                timestamp = timestamp,
                tim = tim,
                pic = pic,
                toko = toko,
                sumber = sumber,
                items = items
            )
            if (syncResult.isSuccess) {
                // Mark locally as SYNCED
                for (id in insertedIds) {
                    identifikasiDao.markAsSynced(id, 0)
                }
                // Trigger remote refresh in background without blocking user response
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    try {
                        fetchIdentifikasiFromRemote(url)
                    } catch (e: Exception) {
                        // Background refresh failure is non-blocking
                    }
                }
                return syncResult
            } else {
                return Result.failure(syncResult.exceptionOrNull() ?: Exception("Gagal sinkron ke spreadsheet"))
            }
        }
        return Result.success(items.size)
    }

    suspend fun deleteIdentifikasi(record: IdentifikasiRecord, url: String?): Result<Boolean> {
        identifikasiDao.deleteById(record.id)
        if (!url.isNullOrBlank() && record.remoteRow > 0) {
            val remoteRes = syncService.deleteIdentifikasiRemote(url, record.remoteRow)
            if (remoteRes.isSuccess) {
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    try { fetchIdentifikasiFromRemote(url) } catch (e: Exception) {}
                }
            }
            return remoteRes
        }
        return Result.success(true)
    }

    suspend fun updateIdentifikasi(record: IdentifikasiRecord, url: String?): Result<Boolean> {
        identifikasiDao.update(record)
        if (!url.isNullOrBlank()) {
            val remoteRes = syncService.updateIdentifikasiRecord(url, record)
            if (remoteRes.isSuccess) {
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    try { fetchIdentifikasiFromRemote(url) } catch (e: Exception) {}
                }
            }
            return remoteRes
        }
        return Result.success(true)
    }

    suspend fun addStore(store: StoreItem) {
        masterDao.insertStore(store)
    }

    suspend fun addSku(sku: SkuMasterItem) {
        masterDao.insertSku(sku)
        val existing = memorySkuCache.find { it.sku.equals(sku.sku, ignoreCase = true) }
        if (existing == null) {
            memorySkuCache.add(sku)
        }
    }

    fun searchSkusFast(query: String): List<SkuMasterItem> {
        val clean = query.trim()
        if (clean.isEmpty()) return emptyList()

        val q = clean.lowercase()
        // Fast in-memory filter (executes in < 1ms)
        val inMemory = memorySkuCache.asSequence()
            .filter { it.sku.lowercase().contains(q) || it.nama.lowercase().contains(q) }
            .sortedWith(compareBy(
                { !it.sku.equals(clean, ignoreCase = true) },
                { !it.sku.startsWith(clean, ignoreCase = true) },
                { !it.nama.startsWith(clean, ignoreCase = true) }
            ))
            .take(20)
            .toList()

        if (inMemory.isNotEmpty()) return inMemory

        // Fallback to SQLite (local fast query < 3ms)
        return try {
            val local = kotlinx.coroutines.runBlocking {
                val dbItems = masterDao.searchSkus(clean)
                if (dbItems.isNotEmpty()) {
                    val existingCodes = memorySkuCache.map { it.sku.lowercase() }.toSet()
                    memorySkuCache.addAll(dbItems.filter { it.sku.lowercase() !in existingCodes })
                    dbItems
                } else if (context != null) {
                    val baDb = com.example.modules.baretur.data.local.BaReturDatabase.getInstance(context)
                    val baItems = baDb.masterBarangDao().search(clean)
                    if (baItems.isNotEmpty()) {
                        val mapped = baItems.map { SkuMasterItem(it.sku, it.nama, it.harga) }
                        masterDao.insertSkus(mapped)
                        memorySkuCache.addAll(mapped)
                        mapped
                    } else emptyList()
                } else emptyList()
            }
            local
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun searchSkusLocal(query: String): List<SkuMasterItem> {
        return searchSkusFast(query)
    }

    suspend fun searchSkus(query: String, remoteUrl: String? = null): List<SkuMasterItem> {
        // Instant search without network lag on keystrokes
        return searchSkusFast(query)
    }

    suspend fun syncMasterSkus(url: String): Result<Int> {
        val res = syncService.fetchMasterSkus(url)
        return if (res.isSuccess) {
            val items = res.getOrThrow()
            if (items.isNotEmpty()) {
                masterDao.deleteDummySkus()
                masterDao.insertSkus(items)
                memorySkuCache.clear()
                memorySkuCache.addAll(items)
            }
            Result.success(items.size)
        } else {
            Result.failure(res.exceptionOrNull() ?: Exception("Gagal memuat master SKU"))
        }
    }

    suspend fun setConfig(key: String, value: String) {
        masterDao.setConfig(AppConfig(key, value))
    }

    suspend fun getConfig(key: String): String? {
        return masterDao.getConfig(key)
    }

    suspend fun testConnection(url: String): Result<Boolean> {
        return syncService.ping(url)
    }

    suspend fun fetchMonitoringFromRemote(url: String): Result<Pair<Int, Int>> {
        val result = syncService.fetchMonitoringInit(url)
        return if (result.isSuccess) {
            val (stores, records) = result.getOrThrow()
            if (stores.isNotEmpty()) {
                masterDao.clearStores()
                masterDao.insertStores(stores)
            }
            if (records.isNotEmpty()) {
                monitoringDao.insertAll(records)
            }
            Result.success(Pair(stores.size, records.size))
        } else {
            Result.failure(result.exceptionOrNull() ?: Exception("Gagal memuat data"))
        }
    }

    suspend fun fetchIdentifikasiFromRemote(url: String): Result<Pair<Int, Int>> {
        val result = syncService.fetchIdentifikasiBootstrap(url)
        return if (result.isSuccess) {
            val bootstrap = result.getOrThrow()
            if (bootstrap.stores.isNotEmpty()) {
                masterDao.insertStores(bootstrap.stores)
            }
            if (bootstrap.skus.isNotEmpty()) {
                masterDao.insertSkus(bootstrap.skus)
            }
            // CRITICAL: Only clear previously synced records so unsynced LOCAL items are NEVER lost!
            identifikasiDao.clearSyncedOnly()
            if (bootstrap.records.isNotEmpty()) {
                identifikasiDao.insertAll(bootstrap.records)
            }
            Result.success(Pair(bootstrap.stores.size, bootstrap.records.size))
        } else {
            Result.failure(result.exceptionOrNull() ?: Exception("Gagal memuat data identifikasi"))
        }
    }

    suspend fun refreshIdentifikasiRecordsOnly(url: String): Result<Int> {
        val result = syncService.fetchIdentifikasiRecords(url)
        return if (result.isSuccess) {
            val records = result.getOrThrow()
            identifikasiDao.clearSyncedOnly()
            if (records.isNotEmpty()) {
                identifikasiDao.insertAll(records)
            }
            Result.success(records.size)
        } else {
            Result.failure(result.exceptionOrNull() ?: Exception("Gagal refresh riwayat"))
        }
    }
}
