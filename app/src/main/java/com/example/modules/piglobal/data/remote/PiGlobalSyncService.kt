package com.example.modules.piglobal.data.remote

import android.util.Log
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.data.model.MonitoringRecord
import com.example.modules.piglobal.data.model.SkuMasterItem
import com.example.modules.piglobal.data.model.StoreItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class IdentifikasiBootstrapResult(
    val stores: List<StoreItem>,
    val records: List<IdentifikasiRecord>,
    val skus: List<SkuMasterItem> = emptyList()
)

class PiGlobalSyncService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(90, TimeUnit.SECONDS)
        .callTimeout(120, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .retryOnConnectionFailure(true)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val plainMediaType = "text/plain; charset=utf-8".toMediaType()

    private fun parseJsonResponse(raw: String): JSONObject {
        var str = raw.trim()
        if (str.startsWith("/**/")) {
            str = str.removePrefix("/**/").trim()
        }
        if (str.contains("(") && str.endsWith(")")) {
            str = str.substringAfter("(").substringBeforeLast(")").trim()
        }
        return JSONObject(str)
    }

    suspend fun ping(url: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            if (url.isBlank()) return@withContext Result.failure(Exception("URL belum diatur"))
            val targetUrl = if (url.contains("?")) "$url&action=ping&t=${System.currentTimeMillis()}"
            else "$url?action=ping&t=${System.currentTimeMillis()}"

            val request = Request.Builder().url(targetUrl).get().build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    Result.success(true)
                } else {
                    Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
                }
            }
        } catch (e: Exception) {
            Log.e("SyncService", "Ping error", e)
            Result.failure(e)
        }
    }

    suspend fun sendMonitoringRows(url: String, records: List<MonitoringRecord>): Result<Int> =
        withContext(Dispatchers.IO) {
            try {
                if (url.isBlank()) return@withContext Result.failure(Exception("URL Spreadsheet Monitoring belum diisi"))
                val rowsArray = JSONArray()
                for (r in records) {
                    val obj = JSONObject()
                    obj.put("tanggal", r.tanggalTxt)
                    obj.put("location", r.location)
                    obj.put("kategori", r.kategori)
                    obj.put("sistem", r.sistem)
                    obj.put("fisik", r.fisik)
                    obj.put("pic", r.pic)
                    rowsArray.put(obj)
                }

                val payload = JSONObject()
                payload.put("rows", rowsArray)

                val body = payload.toString().toRequestBody(plainMediaType)
                val request = Request.Builder()
                    .url(url)
                    .post(body)
                    .build()

                client.newCall(request).execute().use { response ->
                    val respStr = response.body?.string() ?: ""
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(Exception("HTTP ${response.code}: $respStr"))
                    }
                    val json = JSONObject(respStr)
                    if (json.optBoolean("ok", false) || json.has("inserted")) {
                        val count = json.optInt("inserted", records.size)
                        Result.success(count)
                    } else {
                        val errMsg = json.optString("message", "Gagal menyimpan ke Google Sheets")
                        Result.failure(Exception(errMsg))
                    }
                }
            } catch (e: Exception) {
                Log.e("SyncService", "Send monitoring error", e)
                Result.failure(e)
            }
        }

    suspend fun updateMonitoringRow(url: String, record: MonitoringRecord): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                if (url.isBlank()) return@withContext Result.failure(Exception("URL Spreadsheet Monitoring belum diisi"))

                val payload = JSONObject().apply {
                    put("action", "update")
                    if (record.remoteNo > 0) put("no", record.remoteNo)
                    put("tanggal", record.tanggalTxt)
                    put("location", record.location)
                    put("kategori", record.kategori)
                    put("sistem", record.sistem)
                    put("fisik", record.fisik)
                    put("pic", record.pic)
                }

                // Try POST first
                var success = false
                var errorMsg = ""

                try {
                    val body = payload.toString().toRequestBody(plainMediaType)
                    val request = Request.Builder().url(url).post(body).build()
                    client.newCall(request).execute().use { response ->
                        val respStr = response.body?.string() ?: ""
                        if (response.isSuccessful) {
                            val json = parseJsonResponse(respStr)
                            if (json.optBoolean("ok", false) || json.has("updatedRow") || !json.has("message")) {
                                success = true
                            } else {
                                errorMsg = json.optString("message", "Gagal memperbarui")
                            }
                        } else {
                            errorMsg = "HTTP ${response.code}: $respStr"
                        }
                    }
                } catch (e: Exception) {
                    Log.w("SyncService", "POST update failed: ${e.message}, trying GET...")
                }

                // If POST failed, try GET
                if (!success) {
                    val sep = if (url.contains("?")) "&" else "?"
                    val getUrl = "$url${sep}action=update&no=${record.remoteNo}&location=${java.net.URLEncoder.encode(record.location, "UTF-8")}&kategori=${java.net.URLEncoder.encode(record.kategori, "UTF-8")}&sistem=${record.sistem}&fisik=${record.fisik}&pic=${java.net.URLEncoder.encode(record.pic, "UTF-8")}&tanggal=${java.net.URLEncoder.encode(record.tanggalTxt, "UTF-8")}&t=${System.currentTimeMillis()}"
                    val getRequest = Request.Builder().url(getUrl).get().build()
                    client.newCall(getRequest).execute().use { response ->
                        val respStr = response.body?.string() ?: ""
                        if (response.isSuccessful) {
                            val json = parseJsonResponse(respStr)
                            if (json.optBoolean("ok", false) || json.has("updatedRow")) {
                                success = true
                            } else {
                                errorMsg = json.optString("message", "Gagal update baris monitoring")
                            }
                        }
                    }
                }

                if (success) Result.success(true)
                else Result.failure(Exception(errorMsg.ifBlank { "Gagal update monitoring di Google Sheets" }))
            } catch (e: Exception) {
                Log.e("SyncService", "updateMonitoringRow error", e)
                Result.failure(e)
            }
        }

    suspend fun deleteMonitoringRow(url: String, record: MonitoringRecord): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                if (url.isBlank()) return@withContext Result.failure(Exception("URL Spreadsheet Monitoring belum diisi"))

                val payload = JSONObject().apply {
                    put("action", "delete")
                    if (record.remoteNo > 0) put("no", record.remoteNo)
                    put("tanggal", record.tanggalTxt)
                    put("location", record.location)
                    put("kategori", record.kategori)
                }

                var success = false
                var errorMsg = ""

                try {
                    val body = payload.toString().toRequestBody(plainMediaType)
                    val request = Request.Builder().url(url).post(body).build()
                    client.newCall(request).execute().use { response ->
                        val respStr = response.body?.string() ?: ""
                        if (response.isSuccessful) {
                            val json = parseJsonResponse(respStr)
                            if (json.optBoolean("ok", false) || json.has("deletedRow")) {
                                success = true
                            } else {
                                errorMsg = json.optString("message", "Gagal menghapus baris")
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.w("SyncService", "POST delete failed: ${e.message}, trying GET...")
                }

                if (!success) {
                    val sep = if (url.contains("?")) "&" else "?"
                    val getUrl = "$url${sep}action=delete&no=${record.remoteNo}&location=${java.net.URLEncoder.encode(record.location, "UTF-8")}&kategori=${java.net.URLEncoder.encode(record.kategori, "UTF-8")}&tanggal=${java.net.URLEncoder.encode(record.tanggalTxt, "UTF-8")}&t=${System.currentTimeMillis()}"
                    val getRequest = Request.Builder().url(getUrl).get().build()
                    client.newCall(getRequest).execute().use { response ->
                        val respStr = response.body?.string() ?: ""
                        if (response.isSuccessful) {
                            val json = parseJsonResponse(respStr)
                            if (json.optBoolean("ok", false) || json.has("deletedRow")) {
                                success = true
                            }
                        }
                    }
                }

                if (success) Result.success(true)
                else Result.failure(Exception(errorMsg.ifBlank { "Gagal menghapus data monitoring di Google Sheets" }))
            } catch (e: Exception) {
                Log.e("SyncService", "deleteMonitoringRow error", e)
                Result.failure(e)
            }
        }

    suspend fun sendIdentifikasiBatch(
        url: String,
        timestamp: String,
        tim: String,
        pic: String,
        toko: String,
        sumber: String,
        items: List<IdentifikasiRecord>
    ): Result<Int> = withContext(Dispatchers.IO) {
        try {
            if (url.isBlank()) return@withContext Result.failure(Exception("URL Spreadsheet Identifikasi belum diisi"))

            val itemsArray = JSONArray()
            for (item in items) {
                val itObj = JSONObject()
                itObj.put("sku", item.sku)
                itObj.put("nama", item.nama)
                itObj.put("qtySistem", item.qtySistem)
                itObj.put("qtyFisik", item.qtyFisik)
                itObj.put("kriteria", item.kriteria)
                itObj.put("keterangan", item.keterangan)
                itemsArray.put(itObj)
            }

            val dataObj = JSONObject()
            dataObj.put("timestamp", timestamp)
            dataObj.put("tim", tim)
            dataObj.put("pic", pic)
            dataObj.put("toko", toko)
            dataObj.put("sumber", sumber)
            dataObj.put("items", itemsArray)

            var sendSuccess = false
            var countResult = items.size
            var lastError: Exception? = null

            // Method 1: Primary POST (fast, supports large payloads, no URL length limits)
            try {
                val postPayload = JSONObject().apply {
                    put("action", "saveRecord")
                    put("timestamp", timestamp)
                    put("tim", tim)
                    put("pic", pic)
                    put("toko", toko)
                    put("sumber", sumber)
                    put("items", itemsArray)
                }
                val body = postPayload.toString().toRequestBody(plainMediaType)
                val postRequest = Request.Builder()
                    .url(url)
                    .post(body)
                    .build()

                client.newCall(postRequest).execute().use { response ->
                    val respStr = response.body?.string() ?: ""
                    if (response.isSuccessful) {
                        try {
                            val json = parseJsonResponse(respStr)
                            if (json.optBoolean("ok", false) || json.has("count") || !json.has("error")) {
                                sendSuccess = true
                                countResult = json.optInt("count", items.size)
                            } else {
                                val errMsg = json.optString("error", "Gagal menyimpan")
                                lastError = Exception(errMsg)
                            }
                        } catch (e: Exception) {
                            if (response.code in 200..299) {
                                sendSuccess = true
                            } else {
                                lastError = e
                            }
                        }
                    } else {
                        lastError = Exception("HTTP ${response.code}: $respStr")
                    }
                }
            } catch (e: Exception) {
                Log.w("SyncService", "POST saveRecord failed: ${e.message}, trying GET fallback...")
                lastError = e
            }

            // Method 2: GET fallback if POST failed
            if (!sendSuccess) {
                try {
                    val encodedData = java.net.URLEncoder.encode(dataObj.toString(), "UTF-8")
                    val sep = if (url.contains("?")) "&" else "?"
                    val getUrl = "$url${sep}action=saveRecord&data=$encodedData&t=${System.currentTimeMillis()}"

                    val request = Request.Builder()
                        .url(getUrl)
                        .get()
                        .build()

                    client.newCall(request).execute().use { response ->
                        val respStr = response.body?.string() ?: ""
                        if (response.isSuccessful) {
                            try {
                                val json = parseJsonResponse(respStr)
                                if (json.optBoolean("ok", false) || json.has("count") || !json.has("error")) {
                                    sendSuccess = true
                                    countResult = json.optInt("count", items.size)
                                }
                            } catch (e: Exception) {
                                if (response.code in 200..299) {
                                    sendSuccess = true
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("SyncService", "GET fallback error: ${e.message}")
                }
            }

            if (sendSuccess) {
                Result.success(countResult)
            } else {
                Result.failure(lastError ?: Exception("Gagal menyimpan rekaman identifikasi ke Spreadsheet"))
            }
        } catch (e: Exception) {
            Log.e("SyncService", "Send identifikasi error", e)
            Result.failure(e)
        }
    }

    suspend fun fetchMonitoringInit(url: String): Result<Pair<List<StoreItem>, List<MonitoringRecord>>> =
        withContext(Dispatchers.IO) {
            try {
                if (url.isBlank()) return@withContext Result.failure(Exception("URL belum diatur"))
                val targetUrl = if (url.contains("?")) "$url&action=init&t=${System.currentTimeMillis()}"
                else "$url?action=init&t=${System.currentTimeMillis()}"

                val request = Request.Builder().url(targetUrl).get().build()
                client.newCall(request).execute().use { response ->
                    val respStr = response.body?.string() ?: ""
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(Exception("HTTP ${response.code}: $respStr"))
                    }
                    val json = parseJsonResponse(respStr)
                    val stores = mutableListOf<StoreItem>()
                    val tokoArr = json.optJSONArray("toko")
                    if (tokoArr != null) {
                        for (i in 0 until tokoArr.length()) {
                            val t = tokoArr.getJSONObject(i)
                            val rawId = t.optString("id", "").trim()
                            val rawName = t.optString("nama", "").trim()
                            val info = com.example.modules.pi.data.model.DefaultData.formatCompleteStoreInfo(rawName, rawId)
                            if (info != null) {
                                stores.add(
                                    StoreItem(
                                        id = info.kodeToko ?: rawId.ifBlank { "TKO-$i" },
                                        nama = info.namaToko,
                                        spv = t.optString("spv", ""),
                                        region = t.optString("region", ""),
                                        status = t.optString("status", "AKTIF")
                                    )
                                )
                            }
                        }
                    }

                    val records = mutableListOf<MonitoringRecord>()
                    val dataArr = json.optJSONArray("data")
                    if (dataArr != null) {
                        for (i in 0 until dataArr.length()) {
                            val d = dataArr.getJSONObject(i)
                            val s = d.optLong("sistem", 0)
                            val f = d.optLong("fisik", 0)
                            val no = d.optLong("no", 0L)
                            records.add(
                                MonitoringRecord(
                                    tanggal = d.optString("tanggal", ""),
                                    tanggalTxt = d.optString("tanggal", ""),
                                    idToko = "",
                                    location = d.optString("location", ""),
                                    kategori = d.optString("kategori", ""),
                                    sistem = s,
                                    fisik = f,
                                    selisih = f - s,
                                    pic = d.optString("pic", ""),
                                    status = "SYNCED",
                                    remoteNo = no
                                )
                            )
                        }
                    }

                    Result.success(Pair(stores, records))
                }
            } catch (e: Exception) {
                Log.e("SyncService", "Fetch monitoring init error", e)
                Result.failure(e)
            }
        }

    suspend fun searchMasterRemote(url: String, query: String): Result<List<SkuMasterItem>> =
        withContext(Dispatchers.IO) {
            try {
                if (url.isBlank()) return@withContext Result.failure(Exception("URL belum diatur"))
                val targetUrl = if (url.contains("?")) "$url&action=searchMaster&q=${java.net.URLEncoder.encode(query, "UTF-8")}&limit=20"
                else "$url?action=searchMaster&q=${java.net.URLEncoder.encode(query, "UTF-8")}&limit=20"

                val request = Request.Builder().url(targetUrl).get().build()
                client.newCall(request).execute().use { response ->
                    val respStr = response.body?.string() ?: ""
                    if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}"))
                    val json = parseJsonResponse(respStr)
                    val items = mutableListOf<SkuMasterItem>()
                    val arr = json.optJSONArray("items")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val itm = arr.getJSONObject(i)
                            items.add(
                                SkuMasterItem(
                                    sku = itm.optString("sku", ""),
                                    nama = itm.optString("nama", ""),
                                    harga = itm.optLong("harga", 0)
                                )
                            )
                        }
                    }
                    Result.success(items)
                }
            } catch (e: Exception) {
                Log.e("SyncService", "searchMasterRemote error", e)
                Result.failure(e)
            }
        }

    suspend fun fetchMasterSkus(url: String): Result<List<SkuMasterItem>> =
        withContext(Dispatchers.IO) {
            try {
                if (url.isBlank()) return@withContext Result.failure(Exception("URL Spreadsheet belum diisi"))
                val targetUrl = if (url.contains("?")) "$url&action=master&t=${System.currentTimeMillis()}"
                else "$url?action=master&t=${System.currentTimeMillis()}"

                val request = Request.Builder().url(targetUrl).get().build()
                client.newCall(request).execute().use { response ->
                    val respStr = response.body?.string() ?: ""
                    if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}: $respStr"))
                    val json = parseJsonResponse(respStr)
                    val items = mutableListOf<SkuMasterItem>()
                    val arr = json.optJSONArray("items") ?: json.optJSONArray("data") ?: json.optJSONArray("master")
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            val itm = arr.getJSONObject(i)
                            val skuCode = itm.optString("sku", "").trim().ifEmpty { itm.optString("barcode", "").trim() }
                            if (skuCode.isNotEmpty()) {
                                items.add(
                                    SkuMasterItem(
                                        sku = skuCode,
                                        nama = itm.optString("nama", "").trim(),
                                        harga = itm.optLong("harga", 0L)
                                    )
                                )
                            }
                        }
                    }

                    // Fallback to primary MasterBarang GAS if configured URL returned 0 items
                    if (items.isEmpty() && !url.contains("AKfycbzTjHMUgx_k1qzSIgXv826RUsQehzlov363mtz4-RjizK1_YrA1TD_e7e1Qd3eM35mM")) {
                        try {
                            val fallbackUrl = "https://script.google.com/macros/s/AKfycbzTjHMUgx_k1qzSIgXv826RUsQehzlov363mtz4-RjizK1_YrA1TD_e7e1Qd3eM35mM/exec?action=master&t=${System.currentTimeMillis()}"
                            val fallbackReq = Request.Builder().url(fallbackUrl).get().build()
                            client.newCall(fallbackReq).execute().use { fbResp ->
                                val fbStr = fbResp.body?.string() ?: ""
                                if (fbResp.isSuccessful) {
                                    val fbJson = parseJsonResponse(fbStr)
                                    val fbArr = fbJson.optJSONArray("data") ?: fbJson.optJSONArray("items")
                                    if (fbArr != null) {
                                        for (i in 0 until fbArr.length()) {
                                            val itm = fbArr.getJSONObject(i)
                                            val s = itm.optString("sku", "").trim().ifEmpty { itm.optString("barcode", "").trim() }
                                            if (s.isNotEmpty()) {
                                                items.add(
                                                    SkuMasterItem(
                                                        sku = s,
                                                        nama = itm.optString("nama", "").trim(),
                                                        harga = itm.optLong("harga", 0L)
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            Log.w("SyncService", "Fallback MasterBarang GAS failed: ${e.message}")
                        }
                    }

                    Result.success(items)
                }
            } catch (e: Exception) {
                Log.e("SyncService", "fetchMasterSkus error", e)
                Result.failure(e)
            }
        }

    suspend fun fetchIdentifikasiRecords(url: String): Result<List<IdentifikasiRecord>> =
        withContext(Dispatchers.IO) {
            try {
                if (url.isBlank()) return@withContext Result.failure(Exception("URL belum diatur"))
                val targetUrl = if (url.contains("?")) "$url&action=records&t=${System.currentTimeMillis()}"
                else "$url?action=records&t=${System.currentTimeMillis()}"

                val request = Request.Builder().url(targetUrl).get().build()
                client.newCall(request).execute().use { response ->
                    val respStr = response.body?.string() ?: ""
                    if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}: $respStr"))
                    val json = parseJsonResponse(respStr)
                    val records = mutableListOf<IdentifikasiRecord>()
                    val recsArr = json.optJSONArray("records")
                    if (recsArr != null) {
                        for (i in 0 until recsArr.length()) {
                            val r = recsArr.getJSONObject(i)
                            val s = r.optLong("qtySistem", 0)
                            val f = r.optLong("qtyFisik", 0)
                            records.add(
                                IdentifikasiRecord(
                                    timestamp = r.optString("timestamp", ""),
                                    tim = r.optString("tim", ""),
                                    pic = r.optString("pic", ""),
                                    toko = r.optString("toko", ""),
                                    sumber = r.optString("sumber", ""),
                                    sku = r.optString("sku", ""),
                                    nama = r.optString("nama", ""),
                                    qtySistem = s,
                                    qtyFisik = f,
                                    selisih = f - s,
                                    hargaSatuan = 0,
                                    selisihRp = r.optLong("selisihRp", 0),
                                    kriteria = r.optString("kriteria", ""),
                                    keterangan = r.optString("keterangan", ""),
                                    status = "SYNCED",
                                    remoteRow = r.optInt("row", 0)
                                )
                            )
                        }
                    }
                    Result.success(records)
                }
            } catch (e: Exception) {
                Log.e("SyncService", "fetchIdentifikasiRecords error", e)
                Result.failure(e)
            }
        }

    suspend fun fetchIdentifikasiBootstrap(url: String): Result<IdentifikasiBootstrapResult> =
        withContext(Dispatchers.IO) {
            try {
                if (url.isBlank()) return@withContext Result.failure(Exception("URL belum diatur"))
                val targetUrl = if (url.contains("?")) "$url&action=bootstrap&t=${System.currentTimeMillis()}"
                else "$url?action=bootstrap&t=${System.currentTimeMillis()}"

                val request = Request.Builder().url(targetUrl).get().build()
                client.newCall(request).execute().use { response ->
                    val respStr = response.body?.string() ?: ""
                    if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}"))
                    val json = parseJsonResponse(respStr)
                    val stores = mutableListOf<StoreItem>()
                    val tokosArr = json.optJSONArray("tokos")
                    if (tokosArr != null) {
                        for (i in 0 until tokosArr.length()) {
                            val name = tokosArr.getString(i).trim()
                            val info = com.example.modules.pi.data.model.DefaultData.formatCompleteStoreInfo(name, null)
                            if (info != null) {
                                stores.add(
                                    StoreItem(
                                        id = info.kodeToko ?: "STORE-$i",
                                        nama = info.namaToko,
                                        status = "AKTIF"
                                    )
                                )
                            }
                        }
                    }

                    val skus = mutableListOf<SkuMasterItem>()
                    val masterArr = json.optJSONArray("items") ?: json.optJSONArray("master")
                    if (masterArr != null) {
                        for (i in 0 until masterArr.length()) {
                            val itm = masterArr.getJSONObject(i)
                            val skuCode = itm.optString("sku", "").trim()
                            if (skuCode.isNotEmpty()) {
                                skus.add(
                                    SkuMasterItem(
                                        sku = skuCode,
                                        nama = itm.optString("nama", "").trim(),
                                        harga = itm.optLong("harga", 0L)
                                    )
                                )
                            }
                        }
                    }

                    val records = mutableListOf<IdentifikasiRecord>()
                    var recsArr = json.optJSONArray("records")

                    // Fallback to action=records only if bootstrap records is empty
                    if (recsArr == null || recsArr.length() == 0) {
                        try {
                            val recRes = fetchIdentifikasiRecords(url)
                            if (recRes.isSuccess) {
                                records.addAll(recRes.getOrNull() ?: emptyList())
                            }
                        } catch (e: Exception) {
                            Log.w("SyncService", "Fallback action=records error: ${e.message}")
                        }
                    } else {
                        for (i in 0 until recsArr.length()) {
                            val r = recsArr.getJSONObject(i)
                            val s = r.optLong("qtySistem", 0)
                            val f = r.optLong("qtyFisik", 0)
                            records.add(
                                IdentifikasiRecord(
                                    timestamp = r.optString("timestamp", ""),
                                    tim = r.optString("tim", ""),
                                    pic = r.optString("pic", ""),
                                    toko = r.optString("toko", ""),
                                    sumber = r.optString("sumber", ""),
                                    sku = r.optString("sku", ""),
                                    nama = r.optString("nama", ""),
                                    qtySistem = s,
                                    qtyFisik = f,
                                    selisih = f - s,
                                    hargaSatuan = 0,
                                    selisihRp = r.optLong("selisihRp", 0),
                                    kriteria = r.optString("kriteria", ""),
                                    keterangan = r.optString("keterangan", ""),
                                    status = "SYNCED",
                                    remoteRow = r.optInt("row", 0)
                                )
                            )
                        }
                    }

                    Result.success(IdentifikasiBootstrapResult(stores, records, skus))
                }
            } catch (e: Exception) {
                Log.e("SyncService", "fetchIdentifikasiBootstrap error", e)
                Result.failure(e)
            }
        }

    suspend fun deleteIdentifikasiRemote(url: String, row: Int): Result<Boolean> =
        withContext(Dispatchers.IO) {
            try {
                if (url.isBlank()) return@withContext Result.failure(Exception("URL belum diatur"))
                if (row <= 0) return@withContext Result.success(true)
                val sep = if (url.contains("?")) "&" else "?"
                val targetUrl = "$url${sep}action=deleteRecord&row=$row&t=${System.currentTimeMillis()}"
                val request = Request.Builder().url(targetUrl).get().build()
                client.newCall(request).execute().use { response ->
                    val respStr = response.body?.string() ?: ""
                    if (!response.isSuccessful) {
                        return@withContext Result.failure(Exception("HTTP ${response.code}: $respStr"))
                    }
                    val json = parseJsonResponse(respStr)
                    if (json.optBoolean("ok", false) || !json.has("error")) {
                        Result.success(true)
                    } else {
                        val errMsg = json.optString("error", "Gagal menghapus baris di Google Sheets")
                        Result.failure(Exception(errMsg))
                    }
                }
            } catch (e: Exception) {
                Log.e("SyncService", "deleteIdentifikasiRemote error", e)
                Result.failure(e)
            }
        }

    suspend fun updateIdentifikasiRecord(
        url: String,
        record: IdentifikasiRecord
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            if (url.isBlank()) return@withContext Result.failure(Exception("URL Spreadsheet Identifikasi belum diisi"))
            if (record.remoteRow > 0) {
                val delRes = deleteIdentifikasiRemote(url, record.remoteRow)
                if (delRes.isFailure) {
                    Log.w("SyncService", "Delete old row warning: ${delRes.exceptionOrNull()?.message}")
                }
            }
            val itemsArray = JSONArray()
            val itObj = JSONObject()
            itObj.put("sku", record.sku)
            itObj.put("nama", record.nama)
            itObj.put("qtySistem", record.qtySistem)
            itObj.put("qtyFisik", record.qtyFisik)
            itObj.put("kriteria", record.kriteria)
            itObj.put("keterangan", record.keterangan)
            itemsArray.put(itObj)

            val dataObj = JSONObject()
            dataObj.put("timestamp", record.timestamp)
            dataObj.put("tim", record.tim)
            dataObj.put("pic", record.pic)
            dataObj.put("toko", record.toko)
            dataObj.put("sumber", record.sumber)
            dataObj.put("items", itemsArray)
            if (record.remoteRow > 0) {
                dataObj.put("row", record.remoteRow)
            }

            val encodedData = java.net.URLEncoder.encode(dataObj.toString(), "UTF-8")
            val sep = if (url.contains("?")) "&" else "?"
            val getUrl = "$url${sep}action=saveRecord&data=$encodedData&t=${System.currentTimeMillis()}"

            val request = Request.Builder().url(getUrl).get().build()
            client.newCall(request).execute().use { response ->
                val respStr = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}: $respStr"))
                }
                val json = parseJsonResponse(respStr)
                if (json.optBoolean("ok", false) || json.has("count") || !json.has("error")) {
                    Result.success(true)
                } else {
                    val errMsg = json.optString("error", "Gagal memperbarui rekaman di spreadsheet")
                    Result.failure(Exception(errMsg))
                }
            }
        } catch (e: Exception) {
            Log.e("SyncService", "updateIdentifikasiRecord error", e)
            Result.failure(e)
        }
    }
}
