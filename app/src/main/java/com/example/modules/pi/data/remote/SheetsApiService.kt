package com.example.modules.pi.data.remote

import android.util.Log
import com.example.modules.pi.data.model.DefaultData
import com.example.modules.pi.data.model.DetailResponse
import com.example.modules.pi.data.model.HistoryResponse
import com.example.modules.pi.data.model.MasterTokoResponse
import com.example.modules.pi.data.model.PiPayload
import com.example.modules.pi.data.model.StoreInfo
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class SheetsApiService(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .followRedirects(false)
        .followSslRedirects(false)
        .build(),
    private val getClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build(),
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
) {
    companion object {
        const val DEFAULT_WEB_APP_URL = "https://script.google.com/macros/s/AKfycbx4q6Hu8ZbcO-JkkLi3T7aEyQsCsOsMrpxbhLzY35YU1XMLHhEIX3Nj_CRQYpZWVRhTsQ/exec"
        private const val TAG = "SheetsApiService"
    }

    private fun extractJsonFromResponse(body: String): String {
        val trimmed = body.trim()
        val firstParen = trimmed.indexOf('(')
        val lastParen = trimmed.lastIndexOf(')')
        return if (firstParen != -1 && lastParen != -1 && lastParen > firstParen && !trimmed.startsWith("{") && !trimmed.startsWith("[")) {
            trimmed.substring(firstParen + 1, lastParen).trim()
        } else {
            trimmed
        }
    }

    private fun parseMasterTokoFlexible(json: String): List<StoreInfo> {
        val list = mutableListOf<StoreInfo>()
        try {
            val trimmed = json.trim()
            val arr: JSONArray? = when {
                trimmed.startsWith("[") -> JSONArray(trimmed)
                trimmed.startsWith("{") -> {
                    val root = JSONObject(trimmed)
                    root.optJSONArray("stores")
                        ?: root.optJSONArray("toko")
                        ?: root.optJSONArray("data")
                        ?: root.optJSONArray("items")
                        ?: root.optJSONArray("records")
                }
                else -> null
            }
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val item = arr.opt(i) ?: continue
                    when (item) {
                        is String -> {
                            DefaultData.formatCompleteStoreInfo(item, null)?.let { list.add(it) }
                        }
                        is JSONObject -> {
                            val rawName = listOf(
                                "namaToko", "NamaToko", "nama_toko", "nama", "Nama",
                                "toko", "Toko", "location", "Location", "cabang", "Cabang"
                            ).firstNotNullOfOrNull { key ->
                                item.optString(key, "").trim().takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
                            }.orEmpty()

                            val rawCode = listOf(
                                "kodeToko", "KodeToko", "kode_toko", "kode", "Kode", "idToko", "id"
                            ).firstNotNullOfOrNull { key ->
                                item.optString(key, "").trim().takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
                            }

                            DefaultData.formatCompleteStoreInfo(rawName, rawCode)?.let { list.add(it) }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Flexible masterToko parse warning: ${e.message}")
        }
        return list
    }

    suspend fun getMasterToko(baseUrl: String = DEFAULT_WEB_APP_URL): Result<MasterTokoResponse> = withContext(Dispatchers.IO) {
        try {
            val delimiter = if (baseUrl.contains("?")) "&" else "?"
            val url = "$baseUrl${delimiter}action=masterToko&callback=cb&t=${System.currentTimeMillis()}"
            val request = Request.Builder().url(url).get().build()
            val response = getClient.newCall(request).execute()
            val rawBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP ${response.code}: $rawBody"))
            }
            val json = extractJsonFromResponse(rawBody)

            val flexibleStores = parseMasterTokoFlexible(json)
            if (flexibleStores.isNotEmpty()) {
                val normalized = DefaultData.mergeAndNormalizeStores(flexibleStores)
                return@withContext Result.success(
                    MasterTokoResponse(
                        ok = true,
                        stores = normalized
                    )
                )
            }

            val adapter = moshi.adapter(MasterTokoResponse::class.java)
            val parsed = adapter.fromJson(json)
                ?: return@withContext Result.failure(Exception("Gagal mengurai respons master toko"))
            val normalized = DefaultData.mergeAndNormalizeStores(parsed.stores)
            Result.success(parsed.copy(stores = normalized))
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching master toko", e)
            Result.failure(e)
        }
    }

    suspend fun getRiwayat(baseUrl: String = DEFAULT_WEB_APP_URL): Result<HistoryResponse> = withContext(Dispatchers.IO) {
        try {
            val delimiter = if (baseUrl.contains("?")) "&" else "?"
            val url = "$baseUrl${delimiter}action=riwayat&callback=cb&t=${System.currentTimeMillis()}"
            val request = Request.Builder().url(url).get().build()
            val response = getClient.newCall(request).execute()
            val rawBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP ${response.code}: $rawBody"))
            }
            val json = extractJsonFromResponse(rawBody)
            val adapter = moshi.adapter(HistoryResponse::class.java)
            val parsed = adapter.fromJson(json)
                ?: return@withContext Result.failure(Exception("Gagal mengurai respons riwayat: $rawBody"))
            Result.success(parsed)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching history", e)
            Result.failure(e)
        }
    }

    suspend fun getDetail(idPi: String, baseUrl: String = DEFAULT_WEB_APP_URL): Result<DetailResponse> = withContext(Dispatchers.IO) {
        try {
            val delimiter = if (baseUrl.contains("?")) "&" else "?"
            val url = "$baseUrl${delimiter}action=detail&idPi=$idPi&callback=cb&t=${System.currentTimeMillis()}"
            val request = Request.Builder().url(url).get().build()
            val response = getClient.newCall(request).execute()
            val rawBody = response.body?.string() ?: ""
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP ${response.code}: $rawBody"))
            }
            val json = extractJsonFromResponse(rawBody)
            val adapter = moshi.adapter(DetailResponse::class.java)
            val parsed = adapter.fromJson(json)
                ?: return@withContext Result.failure(Exception("Gagal mengurai respons detail: $rawBody"))
            Result.success(parsed)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching detail for $idPi", e)
            Result.failure(e)
        }
    }

    suspend fun submitPi(payload: PiPayload, baseUrl: String = DEFAULT_WEB_APP_URL): Result<String> = withContext(Dispatchers.IO) {
        try {
            val adapter = moshi.adapter(PiPayload::class.java)
            val jsonPayload = adapter.toJson(payload)
            val mediaType = "text/plain; charset=utf-8".toMediaType()
            val requestBody = jsonPayload.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(baseUrl)
                .post(requestBody)
                .build()
            val response = client.newCall(request).execute()
            val code = response.code
            val body = response.body?.string() ?: ""
            if (code == 200 || code == 302) {
                Result.success(payload.idPi)
            } else {
                Result.failure(Exception("HTTP $code: $body"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error submitting PI payload", e)
            Result.failure(e)
        }
    }
}
