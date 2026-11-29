package com.example.modules.pi.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.modules.baretur.data.remote.GasApiService
import com.example.modules.jadwalpi.data.remote.JadwalPiRepository
import com.example.modules.pi.data.local.ChecklistTemplateEntity
import com.example.modules.pi.data.local.PiDatabase
import com.example.modules.pi.data.local.PiEntity
import com.example.modules.pi.data.local.StoreEntity
import com.example.modules.pi.data.model.ChecklistItem
import com.example.modules.pi.data.model.DefaultData
import com.example.modules.pi.data.model.HistoryItem
import com.example.modules.pi.data.model.PiPayload
import com.example.modules.pi.data.model.StoreInfo
import com.example.modules.pi.data.remote.SheetsApiService
import com.example.modules.piglobal.data.remote.PiGlobalSyncService
import com.example.modules.piglobal.util.PiGlobalConstants
import com.example.modules.stockopname.data.local.StockOpnameDatabase
import com.example.modules.stockopname.data.remote.GasRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.firstOrNull

class PiRepository(
    private val context: Context,
    private val apiService: SheetsApiService = SheetsApiService(),
    private val database: PiDatabase = PiDatabase.getInstance(context)
) {
    private val prefs = context.getSharedPreferences("pi_settings_prefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val checklistType = Types.newParameterizedType(List::class.java, ChecklistItem::class.java)
    private val checklistAdapter = moshi.adapter<List<ChecklistItem>>(checklistType)

    fun getWebAppUrl(): String {
        return prefs.getString("web_app_url", SheetsApiService.DEFAULT_WEB_APP_URL)
            ?.takeIf { it.isNotBlank() } ?: SheetsApiService.DEFAULT_WEB_APP_URL
    }

    fun saveWebAppUrl(url: String) {
        val cleanUrl = url.trim().ifBlank { SheetsApiService.DEFAULT_WEB_APP_URL }
        prefs.edit().putString("web_app_url", cleanUrl).apply()
    }

    fun getAllLocalDocuments(): Flow<List<PiEntity>> = database.piDao().getAllDocuments()

    fun getAllStores(): Flow<List<StoreEntity>> = database.piDao().getAllStores()

    suspend fun getLocalDocument(idPi: String): PiEntity? = database.piDao().getDocumentById(idPi)

    suspend fun saveLocalDocument(entity: PiEntity) {
        database.piDao().insertOrUpdateDocument(entity)
    }

    suspend fun deleteLocalDocument(idPi: String) {
        database.piDao().deleteDocument(idPi)
    }

    suspend fun getUnsyncedDocuments(): List<PiEntity> = database.piDao().getUnsyncedDocuments()

    suspend fun markAsSynced(idPi: String) = database.piDao().markAsSynced(idPi)

    fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    fun observeNetworkAvailability(): Flow<Boolean> = callbackFlow {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            trySend(true)
            close()
            return@callbackFlow
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }
            override fun onLost(network: Network) {
                trySend(false)
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        try {
            cm.registerNetworkCallback(request, callback)
        } catch (_: Exception) {
            trySend(isNetworkAvailable())
        }
        trySend(isNetworkAvailable())
        awaitClose {
            try {
                cm.unregisterNetworkCallback(callback)
            } catch (_: Exception) {}
        }
    }

    suspend fun fetchMasterTokoFromSheets(): Result<List<StoreInfo>> = coroutineScope {
        val url = getWebAppUrl()
        val jadwalRepo = JadwalPiRepository(context)

        val piStoresDeferred = async {
            runCatching { apiService.getMasterToko(url).getOrNull()?.stores.orEmpty() }
                .getOrDefault(emptyList())
        }

        val jadwalStoresDeferred = async {
            runCatching {
                val cached = jadwalRepo.getCachedDataset()?.stores.orEmpty()
                val rawList = if (cached.isNotEmpty()) {
                    cached
                } else {
                    jadwalRepo.fetchSchedule(forceSheet = false).getOrNull()?.stores.orEmpty()
                }
                rawList.map { StoreInfo(namaToko = it.nama, kodeToko = it.kode) }
            }.getOrDefault(emptyList())
        }

        val monitoringStoresDeferred = async {
            runCatching {
                PiGlobalSyncService()
                    .fetchMonitoringInit(PiGlobalConstants.DEFAULT_MONITORING_URL)
                    .getOrNull()
                    ?.first
                    .orEmpty()
                    .map { StoreInfo(namaToko = it.nama, kodeToko = it.id) }
            }.getOrDefault(emptyList())
        }

        val returStoresDeferred = async {
            runCatching {
                GasApiService()
                    .getMasterToko()
                    .getOrNull()
                    .orEmpty()
                    .map { StoreInfo(namaToko = it.nama, kodeToko = it.kode) }
            }.getOrDefault(emptyList())
        }

        val stockOpnameStoresDeferred = async {
            runCatching {
                val soDb = StockOpnameDatabase.getDatabase(context)
                GasRepository(context, soDb.stockOpnameDao())
                    .fetchTokoList()
                    .map { StoreInfo(namaToko = it, kodeToko = null) }
            }.getOrDefault(emptyList())
        }

        val existingLocal = runCatching {
            database.piDao().getAllStores().firstOrNull().orEmpty().map { StoreInfo(it.namaToko, it.kodeToko) }
        }.getOrDefault(emptyList())

        val piGlobalDefaultStores = PiGlobalConstants.DEFAULT_STORES.map {
            StoreInfo(namaToko = it.nama, kodeToko = it.id)
        }

        val piStores = piStoresDeferred.await()
        val jadwalStores = jadwalStoresDeferred.await()
        val monitoringStores = monitoringStoresDeferred.await()
        val returStores = returStoresDeferred.await()
        val stockOpnameStores = stockOpnameStoresDeferred.await()

        val merged = DefaultData.mergeAndNormalizeStores(
            jadwalStores,
            piStores,
            monitoringStores,
            returStores,
            stockOpnameStores,
            existingLocal,
            piGlobalDefaultStores,
            DefaultData.DEFAULT_STORES
        )

        if (merged.isNotEmpty()) {
            val entities = merged.map {
                StoreEntity(
                    namaToko = it.namaToko.trim(),
                    kodeToko = it.kodeToko?.trim()
                )
            }
            database.piDao().clearStores()
            database.piDao().insertStores(entities)
            Result.success(merged)
        } else {
            Result.failure(Exception("Gagal memuat master toko"))
        }
    }

    suspend fun saveCustomStores(stores: List<StoreInfo>) {
        val normalized = stores.mapNotNull { DefaultData.formatCompleteStoreInfo(it.namaToko, it.kodeToko) }
        database.piDao().insertStores(normalized.map { StoreEntity(it.namaToko, it.kodeToko) })
    }

    suspend fun fetchHistoryFromSheets(): Result<List<HistoryItem>> {
        val url = getWebAppUrl()
        val result = apiService.getRiwayat(url)
        return if (result.isSuccess) {
            val rawRecords = result.getOrNull()?.records ?: emptyList()
            val dedupedById = linkedMapOf<String, IndexedValue<HistoryItem>>()
            rawRecords.forEachIndexed { idx, rec ->
                val key = rec.idPi.trim().ifBlank { "row_$idx" }
                dedupedById[key] = IndexedValue(idx, rec)
            }
            val sortedRecords = dedupedById.values
                .sortedWith(
                    compareByDescending<IndexedValue<HistoryItem>> {
                        com.example.modules.pi.util.DateUtils.parseSortTimeMillis(
                            it.value.waktuSimpan,
                            it.value.tanggalPi,
                            it.value.idPi
                        )
                    }.thenByDescending { it.index }
                )
                .map { it.value }
            Result.success(sortedRecords)
        } else {
            Result.failure(result.exceptionOrNull() ?: Exception("Gagal memuat riwayat dari Sheets"))
        }
    }

    suspend fun fetchDetailFromSheets(idPi: String): Result<PiPayload?> {
        val url = getWebAppUrl()
        val result = apiService.getDetail(idPi, url)
        return if (result.isSuccess) {
            Result.success(result.getOrNull()?.data)
        } else {
            Result.failure(result.exceptionOrNull() ?: Exception("Gagal mengambil detail dari Sheets"))
        }
    }

    suspend fun submitToSheets(payload: PiPayload): Result<String> {
        val url = getWebAppUrl()
        return apiService.submitPi(payload, url)
    }

    suspend fun getTemplateChecklist(type: String): List<ChecklistItem> {
        val entity = database.piDao().getChecklistTemplate(type)
        if (entity != null && entity.jsonContent.isNotBlank()) {
            try {
                val parsed = checklistAdapter.fromJson(entity.jsonContent)
                if (!parsed.isNullOrEmpty()) return parsed
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return if (type == "sebelum") DefaultData.createDefaultChecklistSebelum()
        else DefaultData.createDefaultChecklistSaat()
    }

    suspend fun saveTemplateChecklist(type: String, items: List<ChecklistItem>) {
        val json = checklistAdapter.toJson(items)
        database.piDao().saveChecklistTemplate(ChecklistTemplateEntity(type = type, jsonContent = json))
    }

    suspend fun resetTemplateChecklist(type: String) {
        database.piDao().deleteChecklistTemplate(type)
    }
}
