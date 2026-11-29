package com.example.modules.stockopname.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.example.modules.jadwalpi.data.remote.JadwalPiRepository
import com.example.modules.pi.data.model.DefaultData
import com.example.modules.pi.data.model.StoreInfo
import com.example.modules.stockopname.data.local.StockOpnameDao
import com.example.modules.stockopname.data.local.StockOpnameEntity
import com.example.modules.stockopname.data.model.StockOpname
import com.example.modules.stockopname.data.model.StockOpnameConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GasRepository(
    private val context: Context,
    private val dao: StockOpnameDao
) {
    private val prefs = context.getSharedPreferences("stock_opname_sync_prefs", Context.MODE_PRIVATE)
    private val syncMutex = Mutex()

    private val client = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "text/plain;charset=utf-8".toMediaType()

    fun getAllRecordsFlow(): Flow<List<StockOpname>> =
        dao.getAllRecordsFlow().map { list ->
            val pendingDeletes = getPendingDeleteIds()
            list.filter { it.id !in pendingDeletes }.map { it.toDomain() }
        }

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

    private fun mergeWithFullStoreCatalog(rawList: List<String>): List<String> {
        val rawInfos = rawList.mapNotNull { DefaultData.formatCompleteStoreInfo(it, null) }
        val jadwalCached = runCatching {
            JadwalPiRepository(context).getCachedDataset()?.stores.orEmpty()
                .map { StoreInfo(it.nama, it.kode) }
        }.getOrDefault(emptyList())
        return DefaultData.mergeAndNormalizeStores(
            rawInfos,
            jadwalCached,
            DefaultData.DEFAULT_STORES
        ).map { it.namaToko }
    }

    private fun getCachedTokoList(): List<String> {
        val raw = prefs.getString("cached_toko_list", null)
        val parsed = if (raw != null) {
            try {
                val arr = JSONArray(raw)
                val list = mutableListOf<String>()
                for (i in 0 until arr.length()) {
                    val t = arr.optString(i).trim()
                    if (t.isNotEmpty()) list.add(t)
                }
                list
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
        return mergeWithFullStoreCatalog(parsed + StockOpnameConstants.DEFAULT_TOKO_LIST)
    }

    private fun saveCachedTokoList(list: List<String>) {
        if (list.isEmpty()) return
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString("cached_toko_list", arr.toString()).apply()
    }

    private fun getPendingDeleteIds(): Set<String> {
        return prefs.getStringSet("pending_delete_ids", emptySet())?.toSet() ?: emptySet()
    }

    private fun addPendingDeleteId(id: String) {
        val updated = getPendingDeleteIds().toMutableSet()
        updated.add(id)
        prefs.edit().putStringSet("pending_delete_ids", updated).apply()
    }

    private fun removePendingDeleteId(id: String) {
        val updated = getPendingDeleteIds().toMutableSet()
        if (updated.remove(id)) {
            prefs.edit().putStringSet("pending_delete_ids", updated).apply()
        }
    }

    private fun setPendingAction(id: String, action: String) {
        val map = getPendingActionsMap().toMutableMap()
        // If record was originally created offline, keep "create" until synced
        if (map[id] == "create" && action == "update") return
        map[id] = action
        savePendingActionsMap(map)
    }

    private fun removePendingAction(id: String) {
        val map = getPendingActionsMap().toMutableMap()
        if (map.remove(id) != null) {
            savePendingActionsMap(map)
        }
    }

    private fun getPendingActionsMap(): Map<String, String> {
        val raw = prefs.getString("pending_actions_json", null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val map = mutableMapOf<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.optString(k, "create")
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun savePendingActionsMap(map: Map<String, String>) {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit().putString("pending_actions_json", obj.toString()).apply()
    }

    suspend fun fetchTokoList(): List<String> = withContext(Dispatchers.IO) {
        if (!isNetworkAvailable()) {
            return@withContext getCachedTokoList()
        }
        try {
            val url = "${StockOpnameConstants.GAS_URL}?action=getToko"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: return@withContext getCachedTokoList()
                val json = JSONObject(body)
                if (json.optString("status") == "ok" && json.has("data")) {
                    val array = json.getJSONArray("data")
                    val list = mutableListOf<String>()
                    for (i in 0 until array.length()) {
                        val toko = array.optString(i).trim()
                        if (toko.isNotEmpty()) {
                            list.add(toko)
                        }
                    }
                    if (list.isNotEmpty()) {
                        val merged = mergeWithFullStoreCatalog(list)
                        saveCachedTokoList(merged)
                        return@withContext merged
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        getCachedTokoList()
    }

    suspend fun fetchRiwayat(): Result<List<StockOpname>> = withContext(Dispatchers.IO) {
        val pendingDeletes = getPendingDeleteIds()

        if (!isNetworkAvailable()) {
            val localRecords = dao.getAllRecords()
                .filter { it.id !in pendingDeletes }
                .map { it.toDomain() }
            return@withContext Result.success(localRecords)
        }

        try {
            val url = "${StockOpnameConstants.GAS_URL}?action=getRiwayat"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (body.isNotBlank()) {
                    val json = JSONObject(body)
                    if (json.optString("status") == "ok" && json.has("data")) {
                        val array = json.getJSONArray("data")
                        val remoteByBaseId = linkedMapOf<String, IndexedValue<StockOpname>>()

                        for (i in 0 until array.length()) {
                            val obj = array.getJSONObject(i)
                            val rawId = obj.optString("id", obj.optString("ID", "")).trim()
                            val baseId = if (rawId.isNotBlank()) {
                                rawId.replace(Regex("_\\d+$"), "").trim().ifBlank { rawId }
                            } else {
                                "BA-${System.currentTimeMillis()}-$i"
                            }

                            if (rawId in pendingDeletes || baseId in pendingDeletes) continue

                            val toko = obj.optString("toko", obj.optString("Toko", ""))
                            val tanggal = obj.optString("tanggal", obj.optString("Tanggal", ""))
                            val timToko = obj.optString("timToko", "")
                            val timIC = obj.optString("timIC", "")
                            val spvArea = obj.optString("spvArea", obj.optString("spv", "Hadir"))
                            val keteranganSpv = obj.optString("keteranganSpv", "")
                            val stokSistem = obj.optLong("stokSistem", 0L)
                            val stokHitung = obj.optLong("stokHitung", 0L)
                            val selisih = obj.optLong("selisih", 0L)

                            val checklistList = mutableListOf<String>()
                            if (obj.has("checklist")) {
                                val clArray = obj.optJSONArray("checklist")
                                if (clArray != null) {
                                    for (j in 0 until clArray.length()) {
                                        checklistList.add(clArray.optString(j, ""))
                                    }
                                }
                            }
                            while (checklistList.size < 11) {
                                checklistList.add("")
                            }

                            val lainnyaStr = obj.optString("lainnya", "")
                            val lainnyaList = if (lainnyaStr.isNotBlank()) {
                                lainnyaStr.split(" | ")
                            } else emptyList()

                            val usulanStr = obj.optString("usulan", "")
                            val usulanList = if (usulanStr.isNotBlank()) {
                                usulanStr.split(" | ")
                            } else listOf("")

                            val rawTimestamp = obj.optString("timestamp", obj.optString("Timestamp", "")).trim()
                            val normalizedTimestamp = if (rawTimestamp.isNotBlank()) {
                                rawTimestamp
                            } else {
                                com.example.modules.stockopname.util.FormatUtils.extractTimestampFromId(baseId) ?: ""
                            }

                            val candidate = StockOpname(
                                id = baseId,
                                tanggal = tanggal,
                                toko = toko,
                                timToko = timToko,
                                timIC = timIC,
                                spvArea = spvArea,
                                keteranganSpv = keteranganSpv,
                                stokSistem = stokSistem,
                                stokHitung = stokHitung,
                                selisih = selisih,
                                checklist = checklistList,
                                lainnya = lainnyaList,
                                usulan = if (usulanList.isEmpty()) listOf("") else usulanList,
                                timestamp = normalizedTimestamp,
                                isSynced = true
                            )

                            val existing = remoteByBaseId[baseId]
                            if (existing == null) {
                                remoteByBaseId[baseId] = IndexedValue(i, candidate)
                            } else {
                                val newTime = com.example.modules.stockopname.util.FormatUtils.parseSortTimeMillis(
                                    candidate.timestamp, candidate.id, candidate.tanggal
                                )
                                val oldTime = com.example.modules.stockopname.util.FormatUtils.parseSortTimeMillis(
                                    existing.value.timestamp, existing.value.id, existing.value.tanggal
                                )
                                // Keep the newer or lower-row duplicate so sheet duplicates never show twice
                                if (newTime >= oldTime) {
                                    remoteByBaseId[baseId] = IndexedValue(i, candidate)
                                }
                            }
                        }

                        val sortedRemote = remoteByBaseId.values
                            .sortedWith(
                                compareByDescending<IndexedValue<StockOpname>> {
                                    com.example.modules.stockopname.util.FormatUtils.parseSortTimeMillis(
                                        it.value.timestamp,
                                        it.value.id,
                                        it.value.tanggal
                                    )
                                }.thenByDescending { it.index }
                            )
                            .map { it.value }

                        // Preserve unsynced local records and only refresh synced cache
                        val unsyncedLocal = dao.getUnsyncedRecords()
                        val unsyncedBaseIds = unsyncedLocal.map {
                            it.id.replace(Regex("_\\d+$"), "").trim().ifBlank { it.id }
                        }.toSet()
                        val filteredRemote = sortedRemote.filter { it.id !in unsyncedBaseIds }

                        dao.deleteAllSyncedRecords()
                        dao.insertRecords(filteredRemote.map { StockOpnameEntity.fromDomain(it, isSynced = true) })

                        val merged = (unsyncedLocal.map { it.toDomain() } + filteredRemote).sortedByDescending {
                            com.example.modules.stockopname.util.FormatUtils.parseSortTimeMillis(
                                it.timestamp,
                                it.id,
                                it.tanggal
                            )
                        }
                        return@withContext Result.success(merged)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Fallback to local Room DB
        val localRecords = dao.getAllRecords()
            .filter { it.id !in pendingDeletes }
            .map { it.toDomain() }
        Result.success(localRecords)
    }

    private fun postRecordToRemote(record: StockOpname, action: String): Boolean {
        val jsonPayload = JSONObject().apply {
            put("action", action)
            put("id", record.id)
            put("tanggal", record.tanggal)
            put("toko", record.toko)
            put("timToko", record.timToko)
            put("timIC", record.timIC)
            put("spvArea", record.spvArea)
            put("keteranganSpv", record.keteranganSpv)
            put("stokSistem", record.stokSistem)
            put("stokHitung", record.stokHitung)
            put("selisih", record.selisih)
            put("checklist", JSONArray(record.checklist))
            put("lainnya", record.lainnya.filter { it.isNotBlank() }.joinToString(" | "))
            put("usulan", record.usulan.filter { it.isNotBlank() }.joinToString(" | "))
            put("timestamp", record.timestamp)
        }

        val requestBody = jsonPayload.toString().toRequestBody(jsonMediaType)
        val request = Request.Builder()
            .url(StockOpnameConstants.GAS_URL)
            .post(requestBody)
            .build()

        client.newCall(request).execute().use { response ->
            return response.isSuccessful || response.code in 200..399
        }
    }

    suspend fun saveRecord(record: StockOpname, isUpdate: Boolean): Result<String> = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            val cleanId = record.id.replace(Regex("_\\d+$"), "").trim().ifBlank { record.id }
            val normalizedRecord = record.copy(id = cleanId)
            val existingLocal = dao.getRecordById(cleanId)
            val alreadySyncedBefore = existingLocal?.isSynced == true
            val action = if (isUpdate || alreadySyncedBefore) "update" else "create"

            // Save locally first for guaranteed offline safety
            val localEntity = StockOpnameEntity.fromDomain(normalizedRecord, isSynced = false)
            dao.insertRecord(localEntity)
            setPendingAction(cleanId, action)

            if (!isNetworkAvailable()) {
                return@withContext Result.success("Tersimpan di Riwayat Lokal (Offline). Akan otomatis tersinkron saat terhubung internet.")
            }

            var remoteSuccess = false
            try {
                val effectiveAction = getPendingActionsMap()[cleanId] ?: action
                remoteSuccess = postRecordToRemote(normalizedRecord, effectiveAction)
                if (remoteSuccess) {
                    dao.markAsSynced(cleanId)
                    removePendingAction(cleanId)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            if (remoteSuccess) {
                Result.success("Tersimpan di Google Sheets & Riwayat Lokal")
            } else {
                Result.success("Tersimpan di Riwayat Lokal (Akan otomatis tersinkron saat koneksi stabil)")
            }
        }
    }

    suspend fun syncPendingRecords(): Result<Int> = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            if (!isNetworkAvailable()) {
                return@withContext Result.success(0)
            }

            var syncedCount = 0

            // 1. Process any pending remote deletes
            val pendingDeletes = getPendingDeleteIds()
            for (delId in pendingDeletes) {
                if (deleteRemoteOnly(delId)) {
                    removePendingDeleteId(delId)
                    syncedCount++
                }
            }

            // 2. Upload all unsynced local records
            val unsynced = dao.getUnsyncedRecords()
            val actionMap = getPendingActionsMap()
            for (entity in unsynced) {
                val domain = entity.toDomain()
                val action = actionMap[entity.id] ?: "create"
                try {
                    if (postRecordToRemote(domain, action)) {
                        dao.markAsSynced(entity.id)
                        removePendingAction(entity.id)
                        syncedCount++
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }

            Result.success(syncedCount)
        }
    }

    private fun deleteRemoteOnly(cleanId: String): Boolean {
        var remoteSuccess = false
        try {
            val jsonPayload = JSONObject().apply {
                put("action", "delete")
                put("id", cleanId)
            }
            val requestBody = jsonPayload.toString().toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(StockOpnameConstants.GAS_URL)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful && (body.contains("\"status\":\"ok\"") || body.contains("\"status\":\"success\""))) {
                    remoteSuccess = true
                } else if (response.code in 200..399 && !body.contains("\"status\":\"error\"")) {
                    remoteSuccess = true
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (!remoteSuccess) {
            try {
                val encodedId = java.net.URLEncoder.encode(cleanId, "UTF-8")
                val url = "${StockOpnameConstants.GAS_URL}?action=delete&id=$encodedId"
                val request = Request.Builder().url(url).get().build()
                client.newCall(request).execute().use { response ->
                    val body = response.body?.string().orEmpty()
                    if (response.isSuccessful && (body.contains("\"status\":\"ok\"") || body.contains("\"status\":\"success\""))) {
                        remoteSuccess = true
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return remoteSuccess
    }

    suspend fun deleteRecord(id: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanId = id.replace(Regex("_\\d+$"), "").trim()
        val existing = dao.getRecordById(id) ?: dao.getRecordById(cleanId)
        val wasNeverSynced = existing != null && !existing.isSynced && getPendingActionsMap()[existing.id] == "create"

        dao.deleteByIdOrBaseId(id, cleanId)
        removePendingAction(id)
        removePendingAction(cleanId)

        if (wasNeverSynced) {
            return@withContext Result.success("Draft lokal ($cleanId) berhasil dihapus")
        }

        if (!isNetworkAvailable()) {
            addPendingDeleteId(cleanId)
            return@withContext Result.success("Data ($cleanId) dihapus dari lokal (akan disinkronkan saat online)")
        }

        val remoteSuccess = deleteRemoteOnly(cleanId)
        dao.deleteByIdOrBaseId(id, cleanId)

        if (remoteSuccess) {
            removePendingDeleteId(cleanId)
            Result.success("Data Berita Acara ($cleanId) berhasil dihapus permanen dari Google Sheets")
        } else {
            addPendingDeleteId(cleanId)
            Result.success("Data ($cleanId) telah dihapus dari database lokal")
        }
    }
}
