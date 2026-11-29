package com.example.modules.baretur.data.remote

import com.example.modules.baretur.data.model.ApiResponse
import com.example.modules.baretur.data.model.BaDetailItem
import com.example.modules.baretur.data.model.BaListItem
import com.example.modules.baretur.data.model.MasterItem
import com.example.modules.baretur.data.model.MasterToko
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class GasApiService(
    private var baseUrl: String = DEFAULT_URL
) {
    companion object {
        const val DEFAULT_URL = "https://script.google.com/macros/s/AKfycbzTjHMUgx_k1qzSIgXv826RUsQehzlov363mtz4-RjizK1_YrA1TD_e7e1Qd3eM35mM/exec"
    }

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun updateUrl(newUrl: String) {
        if (newUrl.isNotBlank()) {
            baseUrl = newUrl.trim()
        }
    }

    fun getUrl(): String = baseUrl

    suspend fun getMasterBarang(): Result<List<MasterItem>> = withContext(Dispatchers.IO) {
        try {
            val url = "$baseUrl?action=master"
            val request = Request.Builder().url(url).get().build()
            val response = okHttpClient.newCall(request).execute()
            val body = response.body?.string().orEmpty()

            // 1. Coba parsing fleksibel untuk mendukung variasi format key dari GAS (Kategori, Subkategori, Image Link, dsb)
            val flexibleItems = parseMasterItemsFlexible(body)
            if (flexibleItems.isNotEmpty()) {
                return@withContext Result.success(flexibleItems)
            }

            // 2. Fallback parsing Moshi standar
            val type = Types.newParameterizedType(ApiResponse::class.java, Types.newParameterizedType(List::class.java, MasterItem::class.java))
            val adapter = moshi.adapter<ApiResponse<List<MasterItem>>>(type)
            val apiRes = adapter.fromJson(body)

            if (apiRes?.status == "ok" && apiRes.data != null) {
                Result.success(apiRes.data)
            } else {
                Result.failure(Exception(apiRes?.message ?: "Gagal memuat master data barang"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun parseMasterItemsFlexible(jsonStr: String): List<MasterItem> {
        val list = mutableListOf<MasterItem>()
        if (jsonStr.isBlank()) return list
        try {
            val root = org.json.JSONObject(jsonStr)
            val arr = root.optJSONArray("data") ?: root.optJSONArray("items") ?: return emptyList()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue

                fun getField(vararg candidateKeys: String): String {
                    for (k in candidateKeys) {
                        if (obj.has(k)) {
                            val v = obj.optString(k, "").trim()
                            if (v.isNotEmpty() && !v.equals("null", ignoreCase = true)) return v
                        }
                    }
                    val keys = obj.keys()
                    while (keys.hasNext()) {
                        val actualKey = keys.next()
                        val normActual = actualKey.lowercase().replace(" ", "").replace("_", "").replace("-", "")
                        for (k in candidateKeys) {
                            val normCand = k.lowercase().replace(" ", "").replace("_", "").replace("-", "")
                            if (normActual == normCand) {
                                val v = obj.optString(actualKey, "").trim()
                                if (v.isNotEmpty() && !v.equals("null", ignoreCase = true)) return v
                            }
                        }
                    }
                    return ""
                }

                val sku = getField("sku", "SKU", "kode", "kodesku")
                val barcode = getField("barcode", "Barcode", "bar")
                val nama = getField("nama", "Nama Item", "Nama", "nama_item", "namaItem", "item", "produk")
                val kategori = getField("kategori", "Kategori", "category", "dept")
                val subkategori = getField("subkategori", "Subkategori", "SubKategori", "sub_kategori", "subcat")

                var rawLink = getField("Image Link", "imageLink", "image_link", "ImageLink", "link_gambar", "Link Gambar", "link", "url", "foto")
                if (rawLink == "0" || rawLink == "-" || rawLink.equals("null", ignoreCase = true)) {
                    rawLink = ""
                }

                val harga = when {
                    obj.has("harga") -> obj.optLong("harga", 0L)
                    obj.has("Harga") -> obj.optLong("Harga", 0L)
                    obj.has("price") -> obj.optLong("price", 0L)
                    else -> 0L
                }

                if (sku.isNotEmpty() || nama.isNotEmpty() || barcode.isNotEmpty()) {
                    list.add(
                        MasterItem(
                            sku = sku,
                            barcode = barcode,
                            nama = nama,
                            harga = harga,
                            imageLink = rawLink,
                            kategori = kategori,
                            subkategori = subkategori
                        )
                    )
                }
            }
        } catch (e: Exception) {
            // Abaikan kesalahan parsial dan kembalikan item yang terkumpul
        }
        return list
    }

    suspend fun getMasterToko(): Result<List<MasterToko>> = withContext(Dispatchers.IO) {
        try {
            val url = "$baseUrl?action=toko"
            val request = Request.Builder().url(url).get().build()
            val response = okHttpClient.newCall(request).execute()
            val body = response.body?.string().orEmpty()

            val type = Types.newParameterizedType(ApiResponse::class.java, Types.newParameterizedType(List::class.java, MasterToko::class.java))
            val adapter = moshi.adapter<ApiResponse<List<MasterToko>>>(type)
            val apiRes = adapter.fromJson(body)

            if (apiRes?.status == "ok" && apiRes.data != null) {
                Result.success(apiRes.data)
            } else {
                Result.failure(Exception(apiRes?.message ?: "Gagal memuat master data toko"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBaList(): Result<List<BaListItem>> = withContext(Dispatchers.IO) {
        try {
            val url = "$baseUrl?action=list"
            val request = Request.Builder().url(url).get().build()
            val response = okHttpClient.newCall(request).execute()
            val body = response.body?.string().orEmpty()

            val type = Types.newParameterizedType(ApiResponse::class.java, Types.newParameterizedType(List::class.java, BaListItem::class.java))
            val adapter = moshi.adapter<ApiResponse<List<BaListItem>>>(type)
            val apiRes = adapter.fromJson(body)

            if (apiRes?.status == "ok" && apiRes.data != null) {
                Result.success(apiRes.data)
            } else {
                Result.failure(Exception(apiRes?.message ?: "Gagal memuat daftar Berita Acara"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getBaDetail(nomor: String): Result<List<BaDetailItem>> = withContext(Dispatchers.IO) {
        try {
            val encodedNomor = java.net.URLEncoder.encode(nomor, "UTF-8")
            val url = "$baseUrl?action=detail&nomor=$encodedNomor"
            val request = Request.Builder().url(url).get().build()
            val response = okHttpClient.newCall(request).execute()
            val body = response.body?.string().orEmpty()

            val type = Types.newParameterizedType(ApiResponse::class.java, Types.newParameterizedType(List::class.java, BaDetailItem::class.java))
            val adapter = moshi.adapter<ApiResponse<List<BaDetailItem>>>(type)
            val apiRes = adapter.fromJson(body)

            if (apiRes?.status == "ok" && apiRes.data != null) {
                Result.success(apiRes.data)
            } else {
                Result.failure(Exception(apiRes?.message ?: "Gagal memuat rincian item"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun submitBa(jsonPayload: String): Result<SubmitResult> = withContext(Dispatchers.IO) {
        try {
            val mediaType = "text/plain; charset=utf-8".toMediaType()
            val requestBody = jsonPayload.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(baseUrl)
                .post(requestBody)
                .build()

            val response = okHttpClient.newCall(request).execute()
            val body = response.body?.string().orEmpty()

            val type = Types.newParameterizedType(ApiResponse::class.java, Any::class.java)
            val adapter = moshi.adapter<ApiResponse<Any>>(type)
            val apiRes = adapter.fromJson(body)

            if (apiRes?.status == "ok") {
                Result.success(
                    SubmitResult(
                        nomor = apiRes.nomor.orEmpty(),
                        emailStatus = apiRes.emailStatus,
                        message = apiRes.message
                    )
                )
            } else {
                Result.failure(Exception(apiRes?.message ?: "Gagal menyimpan ke spreadsheet"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateStatus(jsonPayload: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val mediaType = "text/plain; charset=utf-8".toMediaType()
            val requestBody = jsonPayload.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(baseUrl)
                .post(requestBody)
                .build()

            val response = okHttpClient.newCall(request).execute()
            val body = response.body?.string().orEmpty()

            val type = Types.newParameterizedType(ApiResponse::class.java, Any::class.java)
            val adapter = moshi.adapter<ApiResponse<Any>>(type)
            val apiRes = adapter.fromJson(body)

            if (apiRes?.status == "ok") {
                Result.success(apiRes.message ?: "Status berhasil diperbarui")
            } else {
                Result.failure(Exception(apiRes?.message ?: "Gagal memperbarui status"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

data class SubmitResult(
    val nomor: String,
    val emailStatus: String?,
    val message: String?
)
