package com.example.modules.barcode.data

import android.util.JsonReader
import android.util.JsonToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class RemoteDocument(
    val nomor: String,
    val tanggal: String,
    val toko: String,
    val kodeToko: String,
    val pic: String,
    val totalQty: Int,
    val status: String
)

data class RemoteItem(
    val sku: String,
    val barcode: String = "",
    val nama: String,
    val qty: Int,
    val harga: Double,
    val alasan: String
)

class GoogleAppsScriptService {
    companion object {
        const val DEFAULT_ENDPOINT =
            "https://script.google.com/macros/s/AKfycbzTjHMUgx_k1qzSIgXv826RUsQehzlov363mtz4-RjizK1_YrA1TD_e7e1Qd3eM35mM/exec"
    }

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun getMasterBarang(
        baseUrl: String = DEFAULT_ENDPOINT,
        maxItems: Int = 0
    ): Result<List<RemoteItem>> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = baseUrl.trim().removeSuffix("/")
            val targetUrl = if (cleanUrl.contains("action=")) cleanUrl else "$cleanUrl?action=master"
            val request = Request.Builder()
                .url(targetUrl)
                .header("User-Agent", "Mozilla/5.0 (Android; EPPOS-Barcode)")
                .build()

            val response = httpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(IOException("HTTP Error ${response.code}: ${response.message}"))
            }

            val bodyStream = response.body?.byteStream()
                ?: return@withContext Result.failure(IOException("Respon server kosong."))

            val reader = JsonReader(bodyStream.bufferedReader())
            val items = mutableListOf<RemoteItem>()

            reader.beginObject()
            while (reader.hasNext()) {
                val key = reader.nextName()
                if (key == "data") {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        reader.beginObject()
                        var sku = ""
                        var barcode = ""
                        var nama = ""
                        var harga = 0.0

                        while (reader.hasNext()) {
                            val rawKey = reader.nextName()
                            val normKey = rawKey.lowercase().replace("_", "").replace(" ", "").replace("-", "")
                            when {
                                normKey == "sku" || normKey == "kodesku" || normKey == "kode" -> {
                                    sku = reader.nextSafeString()
                                }
                                normKey == "barcode" || normKey == "kodebarcode" || normKey == "bar" -> {
                                    barcode = reader.nextSafeString()
                                }
                                normKey == "nama" || normKey == "namabarang" || normKey == "name" || normKey == "item" || normKey == "produk" -> {
                                    nama = reader.nextSafeString()
                                }
                                normKey == "harga" || normKey == "price" || normKey == "hargajual" -> {
                                    harga = reader.nextSafeDouble()
                                }
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()

                        if (sku.isNotBlank() || barcode.isNotBlank() || nama.isNotBlank()) {
                            val finalSku = if (sku.isNotBlank()) sku else if (barcode.isNotBlank()) barcode else "SKU${items.size + 1}"
                            val finalBarcode = if (barcode.isNotBlank()) barcode else ""
                            items.add(
                                RemoteItem(
                                    sku = finalSku,
                                    barcode = finalBarcode,
                                    nama = if (nama.isNotBlank()) nama else "Item $finalSku",
                                    qty = 1,
                                    harga = harga,
                                    alasan = "MasterBarang"
                                )
                            )
                        }

                        if (maxItems in 1..items.size) {
                            break
                        }
                    }
                    try {
                        while (reader.hasNext()) {
                            reader.skipValue()
                        }
                        reader.endArray()
                    } catch (e: Exception) {
                        // End of array
                    }
                } else {
                    reader.skipValue()
                }
            }
            reader.close()
            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getDocuments(baseUrl: String = DEFAULT_ENDPOINT): Result<List<RemoteDocument>> =
        withContext(Dispatchers.IO) {
            try {
                val cleanUrl = baseUrl.trim().removeSuffix("/")
                val targetUrl = if (cleanUrl.contains("action=")) cleanUrl else "$cleanUrl?action=list"
                val request = Request.Builder()
                    .url(targetUrl)
                    .header("User-Agent", "Mozilla/5.0 (Android; EPPOS-Barcode)")
                    .build()

                val response = httpClient.newCall(request).execute()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IOException("HTTP Error ${response.code}: ${response.message}"))
                }

                val bodyStr = response.body?.string().orEmpty()
                if (bodyStr.isBlank()) {
                    return@withContext Result.failure(IOException("Respon server kosong."))
                }

                val json = JSONObject(bodyStr)
                val status = json.optString("status", "")
                if (status != "ok" && !json.has("data")) {
                    val msg = json.optString("message", "Gagal memuat dokumen")
                    return@withContext Result.failure(IOException(msg))
                }

                val dataArray = json.optJSONArray("data") ?: return@withContext Result.success(emptyList())
                val documents = mutableListOf<RemoteDocument>()
                for (i in 0 until dataArray.length()) {
                    val obj = dataArray.getJSONObject(i)
                    documents.add(
                        RemoteDocument(
                            nomor = obj.optString("nomor", ""),
                            tanggal = obj.optString("tanggal", ""),
                            toko = obj.optString("toko", ""),
                            kodeToko = obj.optString("kodeToko", ""),
                            pic = obj.optString("pic", ""),
                            totalQty = obj.optInt("totalQty", 0),
                            status = obj.optString("status", "")
                        )
                    )
                }
                Result.success(documents)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun getDocumentDetails(
        baseUrl: String = DEFAULT_ENDPOINT,
        nomor: String
    ): Result<List<RemoteItem>> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = baseUrl.trim().removeSuffix("/")
            val encodedNomor = URLEncoder.encode(nomor, "UTF-8")
            val targetUrl = "$cleanUrl?action=detail&nomor=$encodedNomor"
            val request = Request.Builder()
                .url(targetUrl)
                .header("User-Agent", "Mozilla/5.0 (Android; EPPOS-Barcode)")
                .build()

            val response = httpClient.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(IOException("HTTP Error ${response.code}: ${response.message}"))
            }

            val bodyStr = response.body?.string().orEmpty()
            val json = JSONObject(bodyStr)
            val dataArray = json.optJSONArray("data") ?: return@withContext Result.success(emptyList())
            val items = mutableListOf<RemoteItem>()

            for (i in 0 until dataArray.length()) {
                val obj = dataArray.getJSONObject(i)
                val sku = obj.optString("sku", "").trim()
                val barcode = obj.optString("barcode", obj.optString("bar_code", "")).trim()
                val nama = obj.optString("nama", "Item $sku").trim()
                val finalSku = if (sku.isNotBlank()) sku else barcode
                if (finalSku.isNotEmpty()) {
                    items.add(
                        RemoteItem(
                            sku = finalSku,
                            barcode = barcode,
                            nama = if (nama.isNotBlank()) nama else "Item $finalSku",
                            qty = obj.optInt("qty", 1).coerceAtLeast(1),
                            harga = obj.optDouble("harga", 0.0),
                            alasan = obj.optString("alasan", "")
                        )
                    )
                }
            }
            Result.success(items)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun JsonReader.nextSafeString(): String {
        return try {
            when (peek()) {
                JsonToken.NULL -> {
                    nextNull()
                    ""
                }
                JsonToken.STRING -> nextString().trim()
                JsonToken.NUMBER -> {
                    val numStr = nextString().trim()
                    if (numStr.endsWith(".0")) numStr.removeSuffix(".0") else numStr
                }
                JsonToken.BOOLEAN -> nextBoolean().toString()
                else -> {
                    skipValue()
                    ""
                }
            }
        } catch (e: Exception) {
            try { skipValue() } catch (_: Exception) {}
            ""
        }
    }

    private fun JsonReader.nextSafeDouble(): Double {
        return try {
            when (peek()) {
                JsonToken.NULL -> {
                    nextNull()
                    0.0
                }
                JsonToken.NUMBER -> nextDouble()
                JsonToken.STRING -> {
                    val str = nextString().trim()
                    val cleaned = str.replace("Rp", "", ignoreCase = true)
                        .replace("IDR", "", ignoreCase = true)
                        .replace(" ", "")
                        .replace(".", "")
                        .replace(",", ".")
                    cleaned.toDoubleOrNull() ?: 0.0
                }
                else -> {
                    skipValue()
                    0.0
                }
            }
        } catch (e: Exception) {
            try { skipValue() } catch (_: Exception) {}
            0.0
        }
    }
}
