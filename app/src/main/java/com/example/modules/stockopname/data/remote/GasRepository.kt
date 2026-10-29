package com.example.modules.stockopname.data.remote

import com.example.modules.stockopname.data.local.StockOpnameDao
import com.example.modules.stockopname.data.local.StockOpnameEntity
import com.example.modules.stockopname.data.model.StockOpname
import com.example.modules.stockopname.data.model.StockOpnameConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class GasRepository(private val dao: StockOpnameDao) {
    private val client = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "text/plain;charset=utf-8".toMediaType()

    suspend fun fetchTokoList(): List<String> = withContext(Dispatchers.IO) {
        try {
            val url = "${StockOpnameConstants.GAS_URL}?action=getToko"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: return@withContext StockOpnameConstants.DEFAULT_TOKO_LIST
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
                if (list.isNotEmpty()) return@withContext list
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        StockOpnameConstants.DEFAULT_TOKO_LIST
    }

    suspend fun fetchRiwayat(): Result<List<StockOpname>> = withContext(Dispatchers.IO) {
        try {
            val url = "${StockOpnameConstants.GAS_URL}?action=getRiwayat"
            val request = Request.Builder().url(url).get().build()
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: ""
            if (body.isNotBlank()) {
                val json = JSONObject(body)
                if (json.optString("status") == "ok" && json.has("data")) {
                    val array = json.getJSONArray("data")
                    val list = mutableListOf<StockOpname>()
                    val seenIds = mutableSetOf<String>()

                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val rawId = obj.optString("id", obj.optString("ID", "")).trim()
                        val uniqueId = if (rawId.isNotBlank()) {
                            if (seenIds.contains(rawId)) "${rawId}_$i" else rawId
                        } else {
                            "BA-${System.currentTimeMillis()}-$i"
                        }
                        seenIds.add(uniqueId)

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

                        val timestamp = obj.optString("timestamp", obj.optString("Timestamp", ""))

                        val item = StockOpname(
                            id = uniqueId,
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
                            timestamp = timestamp
                        )
                        list.add(item)
                    }

                    // Cache to local Room database
                    val entities = list.map { StockOpnameEntity.fromDomain(it, isSynced = true) }
                    dao.insertRecords(entities)
                    return@withContext Result.success(list)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Fallback to local Room DB
        val localRecords = dao.getAllRecords().map { it.toDomain() }
        Result.success(localRecords)
    }

    suspend fun saveRecord(record: StockOpname, isUpdate: Boolean): Result<String> = withContext(Dispatchers.IO) {
        // Save locally first for guaranteed offline safety
        val entity = StockOpnameEntity.fromDomain(record, isSynced = false)
        dao.insertRecord(entity)

        var remoteSuccess = false
        try {
            val jsonPayload = JSONObject().apply {
                put("action", if (isUpdate) "update" else "create")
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
            }

            val requestBody = jsonPayload.toString().toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(StockOpnameConstants.GAS_URL)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful || response.code in 200..399) {
                remoteSuccess = true
                dao.insertRecord(StockOpnameEntity.fromDomain(record, isSynced = true))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (remoteSuccess) {
            Result.success("Tersimpan di Google Sheets & Database Lokal")
        } else {
            Result.success("Tersimpan di Database Lokal (Akan tersinkron saat online)")
        }
    }

    suspend fun deleteRecord(id: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanId = id.replace(Regex("_\\d+$"), "").trim()
        dao.deleteByIdOrBaseId(id, cleanId)

        var remoteSuccess = false
        var remoteErrorMsg: String? = null

        // 1. Send HTTP POST with {"action":"delete","id": cleanId}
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

            val response = client.newCall(request).execute()
            val body = response.body?.string().orEmpty()
            if (response.isSuccessful && (body.contains("\"status\":\"ok\"") || body.contains("\"status\":\"success\""))) {
                remoteSuccess = true
            } else if (body.contains("\"status\":\"error\"")) {
                try {
                    val errObj = JSONObject(body)
                    remoteErrorMsg = errObj.optString("message", "")
                } catch (_: Exception) {}
            } else if (response.code in 200..399) {
                remoteSuccess = true
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Dual fallback with GET ?action=delete&id=cleanId
        if (!remoteSuccess) {
            try {
                val encodedId = java.net.URLEncoder.encode(cleanId, "UTF-8")
                val url = "${StockOpnameConstants.GAS_URL}?action=delete&id=$encodedId"
                val request = Request.Builder().url(url).get().build()
                val response = client.newCall(request).execute()
                val body = response.body?.string().orEmpty()
                if (response.isSuccessful && (body.contains("\"status\":\"ok\"") || body.contains("\"status\":\"success\""))) {
                    remoteSuccess = true
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Guarantee deletion in Room DB
        dao.deleteByIdOrBaseId(id, cleanId)

        if (remoteSuccess) {
            Result.success("Data Berita Acara ($cleanId) berhasil dihapus permanen dari Google Sheets")
        } else {
            if (!remoteErrorMsg.isNullOrBlank()) {
                Result.failure(Exception(remoteErrorMsg))
            } else {
                Result.success("Data ($cleanId) telah dihapus dari database lokal")
            }
        }
    }
}
