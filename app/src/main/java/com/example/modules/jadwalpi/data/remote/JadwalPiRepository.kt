package com.example.modules.jadwalpi.data.remote

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.modules.jadwalpi.data.model.JadwalEventRaw
import com.example.modules.jadwalpi.data.model.JadwalMeta
import com.example.modules.jadwalpi.data.model.JadwalPiDataset
import com.example.modules.jadwalpi.data.model.JadwalStore
import com.example.modules.jadwalpi.data.model.JadwalTeam
import com.example.modules.jadwalpi.data.model.JadwalTeamMember
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class JadwalPiRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    companion object {
        private const val TAG = "JadwalPiRepository"
        private const val PREFS_NAME = "jadwal_pi_prefs"
        private const val KEY_URL = "jadwal_pi_url_v2"
        private const val KEY_TOKEN = "jadwal_pi_token_v2"
        private const val KEY_CACHE_JSON = "jadwal_pi_cache_json"
        private const val KEY_CACHE_UPDATED_AT = "jadwal_pi_cache_updated_at"

        const val DEFAULT_URL =
            "https://script.google.com/macros/s/AKfycbxynKairqBK3KqMin4nyq__w1iZbkXia8DnIoRJ65wh5PNB9mnNvEZlqcufCEEKCLrKgA/exec"
        const val DEFAULT_TOKEN =
            "58359346006d4d97acfd106d4ab7e72a9c858e532cbc4a2b96bc81e6e83dbe16"
    }

    fun getUrl(): String = prefs.getString(KEY_URL, null)?.takeIf { it.isNotBlank() } ?: DEFAULT_URL

    fun getToken(): String = prefs.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() } ?: DEFAULT_TOKEN

    fun saveConfig(url: String, token: String) {
        prefs.edit()
            .putString(KEY_URL, url.trim())
            .putString(KEY_TOKEN, token.trim())
            .apply()
    }

    fun resetConfigToDefault() {
        prefs.edit()
            .putString(KEY_URL, DEFAULT_URL)
            .putString(KEY_TOKEN, DEFAULT_TOKEN)
            .apply()
    }

    fun getCachedDataset(): JadwalPiDataset? {
        val raw = prefs.getString(KEY_CACHE_JSON, null) ?: return null
        return runCatching { parseDataset(raw) }.getOrNull()
    }

    fun getLastCacheUpdatedMillis(): Long = prefs.getLong(KEY_CACHE_UPDATED_AT, 0L)

    suspend fun fetchSchedule(forceSheet: Boolean = false): Result<JadwalPiDataset> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = getUrl().trim()
            val token = getToken().trim()
            if (baseUrl.isEmpty() || token.isEmpty()) {
                return@withContext Result.failure(Exception("URL dan Token Apps Script harus diisi di Pengaturan."))
            }
            val delimiter = if (baseUrl.contains("?")) "&" else "?"
            val forceParam = if (forceSheet) "&force=1" else ""
            val fullUrl = "$baseUrl${delimiter}api=1&token=${Uri.encode(token)}$forceParam"

            val request = Request.Builder()
                .url(fullUrl)
                .get()
                .build()

            httpClient.newCall(request).execute().use { response ->
                val rawBody = response.body?.string().orEmpty().trim()
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}: Gagal menghubungi server Jadwal PI"))
                }
                if (rawBody.isEmpty() || (!rawBody.startsWith("{") && !rawBody.startsWith("["))) {
                    return@withContext Result.failure(
                        Exception("Respons bukan JSON valid. Periksa URL deployment /exec dan izin akses Web App.")
                    )
                }

                val root = JSONObject(rawBody)
                if (root.has("error") && !root.isNull("error")) {
                    val err = root.optString("error").trim()
                    if (err.isNotEmpty()) {
                        return@withContext Result.failure(Exception(err))
                    }
                }
                if (!root.has("stores") || !root.has("events")) {
                    return@withContext Result.failure(Exception("Format data Jadwal PI dari Apps Script tidak sesuai."))
                }

                val parsed = parseDataset(rawBody)
                prefs.edit()
                    .putString(KEY_CACHE_JSON, rawBody)
                    .putLong(KEY_CACHE_UPDATED_AT, System.currentTimeMillis())
                    .apply()
                Result.success(parsed)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching Jadwal PI", e)
            Result.failure(e)
        }
    }

    private fun parseDataset(rawJson: String): JadwalPiDataset {
        val root = JSONObject(rawJson)

        val storesArr = root.optJSONArray("stores") ?: JSONArray()
        val stores = ArrayList<JadwalStore>(storesArr.length())
        for (i in 0 until storesArr.length()) {
            val obj = storesArr.optJSONObject(i) ?: continue
            stores.add(
                JadwalStore(
                    kode = obj.optStringClean("kode"),
                    nama = obj.optStringClean("nama"),
                    area = obj.optStringClean("area"),
                    aspv = obj.optStringClean("aspv"),
                    am = obj.optStringClean("am"),
                    team = obj.optStringClean("team"),
                    stok = obj.optLongOrNull("stok"),
                    real = obj.optStringClean("real"),
                    sis = obj.optLongOrNull("sis"),
                    fis = obj.optLongOrNull("fis"),
                    sel = obj.optLongOrNull("sel"),
                    kirim = obj.optStringClean("kirim"),
                    ket = obj.optStringClean("ket"),
                    jam = obj.optStringClean("jam"),
                    aktif = obj.optBooleanFlexible("aktif", defaultValue = true),
                    budget = obj.optBooleanFlexible("budget", defaultValue = false)
                )
            )
        }

        val eventsArr = root.optJSONArray("events") ?: JSONArray()
        val events = ArrayList<JadwalEventRaw>(eventsArr.length())
        for (i in 0 until eventsArr.length()) {
            val obj = eventsArr.optJSONObject(i) ?: continue
            val sIdx = obj.optInt("s", -1)
            val round = obj.optInt("n", 1)
            val dateIso = obj.optStringClean("d")
            if (sIdx in stores.indices && dateIso.length >= 10) {
                events.add(
                    JadwalEventRaw(
                        storeIndex = sIdx,
                        round = round,
                        dateIso = dateIso.take(10)
                    )
                )
            }
        }

        val teamsMap = linkedMapOf<String, JadwalTeam>()
        val teamsObj = root.optJSONObject("teams")
        if (teamsObj != null) {
            val keys = teamsObj.keys()
            while (keys.hasNext()) {
                val code = keys.next()
                val tObj = teamsObj.optJSONObject(code) ?: continue
                val label = tObj.optStringClean("label").ifBlank { code }
                val memArr = tObj.optJSONArray("members") ?: JSONArray()
                val members = ArrayList<JadwalTeamMember>(memArr.length())
                for (m in 0 until memArr.length()) {
                    val mObj = memArr.optJSONObject(m) ?: continue
                    members.add(
                        JadwalTeamMember(
                            role = mObj.optStringClean("role"),
                            name = mObj.optStringClean("name")
                        )
                    )
                }
                teamsMap[code] = JadwalTeam(code = code, label = label, members = members)
            }
        }

        val metaObj = root.optJSONObject("meta")
        val meta = if (metaObj != null) {
            JadwalMeta(
                jam = metaObj.optStringClean("jam").ifBlank { "22:00" },
                overdueDays = metaObj.optInt("overdue", 14).coerceAtLeast(1),
                stokLabel = metaObj.optStringClean("stokLabel").ifBlank { "Stok" },
                updated = metaObj.optStringClean("updated").ifBlank { "-" },
                rowsRead = if (metaObj.has("rowsRead") && !metaObj.isNull("rowsRead")) {
                    metaObj.optInt("rowsRead")
                } else null
            )
        } else {
            JadwalMeta()
        }

        return JadwalPiDataset(
            stores = stores,
            events = events,
            teams = teamsMap,
            meta = meta
        )
    }

    private fun JSONObject.optStringClean(key: String): String {
        if (!has(key) || isNull(key)) return ""
        val value = opt(key) ?: return ""
        return value.toString().trim()
    }

    private fun JSONObject.optLongOrNull(key: String): Long? {
        if (!has(key) || isNull(key)) return null
        val value = opt(key) ?: return null
        return when (value) {
            is Number -> value.toLong()
            is String -> value.trim().replace(",", "").toDoubleOrNull()?.toLong()
            else -> null
        }
    }

    private fun JSONObject.optBooleanFlexible(key: String, defaultValue: Boolean): Boolean {
        if (!has(key) || isNull(key)) return defaultValue
        val value = opt(key) ?: return defaultValue
        return when (value) {
            is Boolean -> value
            is Number -> value.toInt() != 0
            is String -> {
                val up = value.trim().uppercase()
                when {
                    up in setOf("TRUE", "1", "YA", "Y", "YES", "AKTIF") -> true
                    up in setOf("FALSE", "0", "TIDAK", "NO", "N") -> false
                    else -> defaultValue
                }
            }
            else -> defaultValue
        }
    }
}
