package com.example.modules.jamlebih.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.modules.jadwalpi.data.remote.JadwalPiRepository
import com.example.modules.pi.data.model.DefaultData
import com.example.modules.pi.data.model.StoreInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class JamLebihRepository(private val context: Context) {

    companion object {
        // Endpoint backend internal (tidak pernah ditampilkan di UI)
        private const val API_URL =
            "https://script.google.com/macros/s/AKfycbyFGU-TAD0DKKAFDmZXjl24-UYbJxj64wf0M9bqZxlFyT972BKXhism4_uLYl4bWEAELQ/exec"

        private const val SAVED_BA_FILE = "jam_lebih_saved_bas.json"
        private const val MASTER_CACHE_FILE = "jam_lebih_master_cache.json"
    }

    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun isNetworkAvailable(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    private fun savedBaFile(): File = File(context.filesDir, SAVED_BA_FILE)
    private fun masterCacheFile(): File = File(context.filesDir, MASTER_CACHE_FILE)

    /**
     * Mengambil master tim, karyawan, toko, dan beritaAcara dari Apps Script (?action=master)
     * serta menggabungkan daftar toko dengan data master toko lokal agar seluruh toko lengkap.
     */
    suspend fun fetchMasterData(): Result<JamLebihMasterData> = withContext(Dispatchers.IO) {
        try {
            val url = "$API_URL?action=master&t=${System.currentTimeMillis()}"
            val request = Request.Builder().url(url).get().build()
            val bodyStr = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@use null
                }
                resp.body?.string().orEmpty()
            } ?: return@withContext Result.failure(Exception("Gagal memuat master data dari server"))

            val jsonObj = parseJsonObjectSafe(bodyStr)
                ?: return@withContext Result.failure(Exception("Format respons server tidak valid"))

            runCatching { masterCacheFile().writeText(jsonObj.toString()) }
            Result.success(parseMasterJson(jsonObj))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loadCachedMasterData(): JamLebihMasterData = withContext(Dispatchers.IO) {
        try {
            val file = masterCacheFile()
            if (file.exists()) {
                val obj = parseJsonObjectSafe(file.readText())
                if (obj != null) return@withContext parseMasterJson(obj)
            }
        } catch (_: Exception) {
        }
        JamLebihMasterData(toko = mergeStoresWithAppCatalog(emptyList()))
    }

    private fun parseMasterJson(rootRaw: JSONObject): JamLebihMasterData {
        val root = rootRaw.optJSONObject("data") ?: rootRaw

        val timList = mutableListOf<JamLebihTeam>()
        val timArr = root.optJSONArray("tim") ?: JSONArray()
        for (i in 0 until timArr.length()) {
            val item = timArr.optJSONObject(i) ?: continue
            val timId = firstNonBlank(item, "TimID", "timId", "id", "ID")
            val namaTim = firstNonBlank(item, "NamaTim", "namaTim", "nama", "team", "Nama")
            if (namaTim.isBlank() && timId.isBlank()) continue
            val anggotaList = mutableListOf<String>()
            val anggotaArr = item.optJSONArray("Anggota") ?: item.optJSONArray("anggota")
            if (anggotaArr != null) {
                for (j in 0 until anggotaArr.length()) {
                    when (val el = anggotaArr.opt(j)) {
                        is JSONObject -> {
                            val mName = firstNonBlank(el, "Nama", "nama", "name")
                            val mNip = firstNonBlank(el, "NIP", "nip", "nik")
                            if (mName.isNotBlank()) anggotaList.add(mName)
                            if (mNip.isNotBlank()) anggotaList.add(mNip)
                        }
                        is String -> {
                            val memberStr = el.trim()
                            if (memberStr.isNotBlank()) anggotaList.add(memberStr)
                        }
                    }
                }
            } else {
                val rawStr = firstNonBlank(item, "Anggota", "anggota")
                if (rawStr.isNotBlank()) {
                    rawStr.split(",", ";", "|").map { it.trim() }.filter { it.isNotBlank() }
                        .forEach { anggotaList.add(it) }
                }
            }
            timList.add(
                JamLebihTeam(
                    timId = timId.ifBlank { namaTim },
                    namaTim = namaTim.ifBlank { timId },
                    anggota = anggotaList
                )
            )
        }

        val empList = mutableListOf<JamLebihEmployee>()
        val empArr = root.optJSONArray("karyawan") ?: JSONArray()
        for (i in 0 until empArr.length()) {
            val item = empArr.optJSONObject(i) ?: continue
            val nip = firstNonBlank(item, "NIP", "nip", "nik", "id")
            val nama = firstNonBlank(item, "Nama", "nama", "name", "NamaKaryawan")
            if (nama.isBlank()) continue
            val jabatan = firstNonBlank(item, "Jabatan", "jabatan", "role", "posisi").ifBlank { "Tim IC" }
            val timId = firstNonBlank(item, "TimID", "timId", "tim", "team", "Regu")
            empList.add(
                JamLebihEmployee(
                    nip = nip.ifBlank { "EMP-${i + 1}" },
                    nama = nama,
                    jabatan = jabatan,
                    timId = timId
                )
            )
        }

        val remoteStores = mutableListOf<JamLebihStore>()
        val tokoArr = root.optJSONArray("toko") ?: JSONArray()
        for (i in 0 until tokoArr.length()) {
            when (val rawItem = tokoArr.opt(i)) {
                is JSONObject -> {
                    val namaToko = firstNonBlank(rawItem, "NamaToko", "namaToko", "nama", "toko", "name")
                    val kodeToko = firstNonBlank(rawItem, "KodeToko", "kodeToko", "kode", "id")
                    val alamat = firstNonBlank(rawItem, "Alamat", "alamat", "address")
                    val formatted = DefaultData.formatCompleteStoreInfo(namaToko, kodeToko)
                    if (formatted != null) {
                        remoteStores.add(
                            JamLebihStore(
                                namaToko = formatted.namaToko,
                                alamat = alamat,
                                kodeToko = formatted.kodeToko
                            )
                        )
                    }
                }
                is String -> {
                    val formatted = DefaultData.formatCompleteStoreInfo(rawItem, null)
                    if (formatted != null) {
                        remoteStores.add(
                            JamLebihStore(
                                namaToko = formatted.namaToko,
                                alamat = "",
                                kodeToko = formatted.kodeToko
                            )
                        )
                    }
                }
            }
        }

        val baList = mutableListOf<JamLebihBaRecord>()
        val baArr = root.optJSONArray("beritaAcara") ?: JSONArray()
        for (i in 0 until baArr.length()) {
            val item = baArr.optJSONObject(i) ?: continue
            val baId = firstNonBlank(item, "BA_ID", "baId", "id", "nomor")
            val namaBa = firstNonBlank(item, "NamaBA", "namaBA", "nama", "judul").ifBlank { baId }
            val tanggal = firstNonBlank(item, "Tanggal", "tanggal", "date")
            val toko = firstNonBlank(item, "Toko", "toko", "NamaToko")
            val team = firstNonBlank(item, "team", "Team", "tim", "Tim", "NamaTim")
            val catatan = firstNonBlank(item, "catatan", "Catatan")
            val baEmps = parseEmployeesArray(item.optJSONArray("karyawan"))
            if (baId.isNotBlank() || namaBa.isNotBlank()) {
                baList.add(
                    JamLebihBaRecord(
                        baId = baId.ifBlank { namaBa },
                        namaBa = namaBa.ifBlank { baId },
                        tanggal = tanggal,
                        toko = toko,
                        team = team,
                        catatan = catatan,
                        karyawan = baEmps
                    )
                )
            }
        }

        return JamLebihMasterData(
            tim = timList,
            karyawan = empList,
            toko = mergeStoresWithAppCatalog(remoteStores),
            beritaAcara = baList.reversed()
        )
    }

    /**
     * Menggabungkan daftar toko dari endpoint Jam Lebih dengan Master Toko Jadwal PI & DefaultData
     * agar seluruh toko tampil lengkap dengan format KODE NAMA TOKO.
     */
    fun mergeStoresWithAppCatalog(remoteStores: List<JamLebihStore>): List<JamLebihStore> {
        val alamatByCodeOrName = mutableMapOf<String, String>()
        remoteStores.forEach { st ->
            if (st.alamat.isNotBlank()) {
                st.kodeToko?.uppercase()?.let { alamatByCodeOrName[it] = st.alamat }
                alamatByCodeOrName[st.namaToko.uppercase()] = st.alamat
            }
        }

        val remoteInfos = remoteStores.map { StoreInfo(it.namaToko, it.kodeToko) }
        val jadwalCached = runCatching {
            JadwalPiRepository(context).getCachedDataset()?.stores.orEmpty()
                .map { StoreInfo(it.nama, it.kode) }
        }.getOrDefault(emptyList())

        val merged = DefaultData.mergeAndNormalizeStores(
            remoteInfos,
            jadwalCached,
            DefaultData.DEFAULT_STORES
        )

        return merged.map { info ->
            val alamat = info.kodeToko?.uppercase()?.let { alamatByCodeOrName[it] }
                ?: alamatByCodeOrName[info.namaToko.uppercase()]
                ?: ""
            JamLebihStore(
                namaToko = info.namaToko,
                alamat = alamat,
                kodeToko = info.kodeToko
            )
        }
    }

    /**
     * Mendaftarkan nomor Berita Acara baru ke spreadsheet (?action=buatBA) saat simpan awal.
     */
    suspend fun createBeritaAcaraOnServer(
        namaBa: String,
        tanggal: String,
        toko: String
    ): Result<JamLebihBaRecord> = withContext(Dispatchers.IO) {
        try {
            val payloadObj = JSONObject().apply {
                put("namaBA", namaBa)
                put("tanggal", tanggal)
                put("toko", toko)
                put("fileId", "")
            }
            val encodedPayload = URLEncoder.encode(payloadObj.toString(), "UTF-8")
            val url = "$API_URL?action=buatBA&payload=$encodedPayload&t=${System.currentTimeMillis()}"
            val req = Request.Builder().url(url).get().build()
            val bodyStr = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${resp.code}"))
                }
                resp.body?.string().orEmpty()
            }
            val json = parseJsonObjectSafe(bodyStr)
                ?: return@withContext Result.failure(Exception("Respons buatBA tidak valid"))
            val inner = json.optJSONObject("data") ?: json
            val baId = firstNonBlank(inner, "BA_ID", "baId", "id").ifBlank { namaBa }
            val respNamaBa = firstNonBlank(inner, "NamaBA", "namaBA", "nama").ifBlank { namaBa }
            val respTanggal = firstNonBlank(inner, "Tanggal", "tanggal").ifBlank { tanggal }
            val respToko = firstNonBlank(inner, "Toko", "toko").ifBlank { toko }
            Result.success(
                JamLebihBaRecord(
                    baId = baId,
                    namaBa = respNamaBa,
                    tanggal = respTanggal,
                    toko = respToko
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Mengirim submission lengkap (data BA + karyawan + foto dokumentasi & absensi) via POST form-urlencoded.
     */
    suspend fun submitJamLebih(
        tanggal: String,
        toko: String,
        team: String,
        beritaAcara: String,
        catatan: String,
        karyawan: List<JamLebihEmployeeEntry>,
        dokumentasiPhotos: List<JamLebihPhotoDraft>,
        absensiPhotos: List<JamLebihPhotoDraft>
    ): Result<JamLebihSubmitResult> = withContext(Dispatchers.IO) {
        try {
            val payloadJson = JSONObject().apply {
                put("tanggal", tanggal)
                put("toko", toko)
                put("team", team)
                put("beritaAcara", beritaAcara)
                put("catatan", catatan)
                val empArr = JSONArray()
                karyawan.forEach { emp ->
                    empArr.put(
                        JSONObject().apply {
                            put("nip", emp.nip)
                            put("nama", emp.nama)
                            put("jabatan", emp.jabatan)
                            put("start", emp.startTime)
                            put("end", emp.endTime)
                            put("durasi", emp.durasiLabel)
                        }
                    )
                }
                put("karyawan", empArr)
            }

            val filesJson = JSONObject().apply {
                val docArr = JSONArray()
                dokumentasiPhotos.forEach { photo ->
                    val pureBase64 = photo.base64Data.substringAfter(",")
                    docArr.put(
                        JSONObject().apply {
                            put("name", photo.name)
                            put("mimeType", photo.mimeType)
                            put("data", pureBase64)
                        }
                    )
                }
                put("dokumentasi", docArr)

                val absArr = JSONArray()
                absensiPhotos.forEach { photo ->
                    val pureBase64 = photo.base64Data.substringAfter(",")
                    absArr.put(
                        JSONObject().apply {
                            put("nip", photo.nip)
                            put("nama", photo.employeeName.ifBlank { photo.name })
                            put("mimeType", photo.mimeType)
                            put("data", pureBase64)
                        }
                    )
                }
                put("absensi", absArr)
            }

            val formBody = FormBody.Builder()
                .add("payload", payloadJson.toString())
                .add("files", filesJson.toString())
                .build()

            val request = Request.Builder()
                .url(API_URL)
                .post(formBody)
                .build()

            val bodyStr = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(Exception("Server error HTTP ${resp.code}"))
                }
                resp.body?.string().orEmpty()
            }

            val json = parseJsonObjectSafe(bodyStr)
            if (json == null) {
                return@withContext Result.failure(Exception("Respons server tidak terbaca"))
            }
            val success = json.optBoolean("success", json.optBoolean("ok", false))
            if (!success && json.has("error")) {
                return@withContext Result.failure(Exception(json.optString("error", "Gagal mengirim data")))
            }

            val submissionId = firstNonBlank(json, "submissionId", "id")
            val pdfsObj = json.optJSONObject("pdfs")
            val baPdfUrl = pdfsObj?.let { firstNonBlank(it, "ba", "baUrl") }
                ?: firstNonBlank(json, "baUrl", "baPdfUrl")
            val fotoPdfUrl = pdfsObj?.let { firstNonBlank(it, "foto", "fotoUrl", "kunjunganUrl") }
                ?: firstNonBlank(json, "fotoUrl", "kunjunganUrl")

            Result.success(
                JamLebihSubmitResult(
                    success = true,
                    submissionId = submissionId,
                    baPdfUrl = baPdfUrl,
                    fotoPdfUrl = fotoPdfUrl,
                    message = json.optString("message", "Data & foto berhasil tersimpan ke Google Sheets")
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchHistory(): Result<List<JamLebihHistoryItem>> = withContext(Dispatchers.IO) {
        try {
            val url = "$API_URL?action=history&t=${System.currentTimeMillis()}"
            val request = Request.Builder().url(url).get().build()
            val bodyStr = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${resp.code}"))
                }
                resp.body?.string().orEmpty()
            }

            val json = parseJsonObjectSafe(bodyStr)
                ?: return@withContext Result.failure(Exception("Format riwayat tidak valid"))
            val inner = json.optJSONObject("data") ?: json
            val itemsArr = inner.optJSONArray("items") ?: JSONArray()

            val result = mutableListOf<JamLebihHistoryItem>()
            for (i in 0 until itemsArr.length()) {
                val obj = itemsArr.optJSONObject(i) ?: continue
                val subId = firstNonBlank(obj, "submissionId", "id")
                val baId = firstNonBlank(obj, "beritaAcara", "baId", "BA_ID", "namaBA")
                val tanggal = firstNonBlank(obj, "tanggal", "date")
                val toko = firstNonBlank(obj, "toko", "NamaToko")
                val team = firstNonBlank(obj, "team", "tim", "NamaTim")
                val totalJam = firstNonBlank(obj, "totalJam", "durasi", "total")
                val timestamp = firstNonBlank(obj, "timestamp", "createdAt", "waktu")
                val baUrl = firstNonBlank(obj, "baUrl", "ba")
                val fotoUrl = firstNonBlank(obj, "fotoUrl", "foto")
                val kunjunganUrl = firstNonBlank(obj, "kunjunganUrl", "kunjungan")

                val karyawanRawArr = obj.optJSONArray("karyawan")
                val karyawanList = parseEmployeesArray(karyawanRawArr)
                val catatan = firstNonBlank(obj, "catatan", "Catatan", "keterangan")

                val karyawanText = when (val rawEmp = obj.opt("karyawan")) {
                    is JSONArray -> {
                        val names = mutableListOf<String>()
                        for (j in 0 until rawEmp.length()) {
                            when (val el = rawEmp.opt(j)) {
                                is JSONObject -> {
                                    val n = firstNonBlank(el, "nama", "Nama", "name")
                                    val dur = firstNonBlank(el, "durasi", "duration")
                                    if (n.isNotBlank()) {
                                        names.add(if (dur.isNotBlank()) "$n ($dur)" else n)
                                    }
                                }
                                is String -> if (el.isNotBlank()) names.add(el)
                            }
                        }
                        names.joinToString(", ")
                    }
                    is String -> rawEmp.trim()
                    else -> ""
                }

                result.add(
                    JamLebihHistoryItem(
                        submissionId = subId.ifBlank { "SUB-${i + 1}" },
                        baId = baId,
                        tanggal = tanggal,
                        toko = toko,
                        team = team,
                        totalJam = totalJam,
                        timestamp = timestamp,
                        karyawanSummary = karyawanText,
                        karyawanList = karyawanList,
                        catatan = catatan,
                        baUrl = baUrl,
                        fotoUrl = fotoUrl,
                        kunjunganUrl = kunjunganUrl
                    )
                )
            }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun requestPdfUrl(
        submissionId: String,
        type: String, // "ba" or "foto"
        force: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val forceVal = if (force) 1 else 0
            val encodedId = URLEncoder.encode(submissionId, "UTF-8")
            val encodedType = URLEncoder.encode(type, "UTF-8")
            val url = "$API_URL?action=pdf&id=$encodedId&type=$encodedType&force=$forceVal&t=${System.currentTimeMillis()}"
            val request = Request.Builder().url(url).get().build()
            val bodyStr = client.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP ${resp.code}"))
                }
                resp.body?.string().orEmpty()
            }
            val json = parseJsonObjectSafe(bodyStr)
                ?: return@withContext Result.failure(Exception("Respons PDF tidak valid"))
            val inner = json.optJSONObject("data") ?: json
            val pdfUrl = firstNonBlank(inner, "url", "pdfUrl", "link")
            if (pdfUrl.isBlank()) {
                Result.failure(Exception(inner.optString("error", "Link PDF belum tersedia")))
            } else {
                Result.success(pdfUrl)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ================= PENYIMPANAN LOKAL BA MENUNGGU FOTO =================

    suspend fun loadSavedBas(): List<SavedBaJamLebih> = withContext(Dispatchers.IO) {
        try {
            val file = savedBaFile()
            if (!file.exists()) return@withContext emptyList()
            val arr = JSONArray(file.readText())
            val list = mutableListOf<SavedBaJamLebih>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val empArr = obj.optJSONArray("karyawan") ?: JSONArray()
                val empList = mutableListOf<JamLebihEmployeeEntry>()
                for (j in 0 until empArr.length()) {
                    val eo = empArr.optJSONObject(j) ?: continue
                    empList.add(
                        JamLebihEmployeeEntry(
                            nip = eo.optString("nip"),
                            nama = eo.optString("nama"),
                            jabatan = eo.optString("jabatan"),
                            timId = eo.optString("timId"),
                            selected = eo.optBoolean("selected", true),
                            startTime = eo.optString("startTime", "17:00"),
                            endTime = eo.optString("endTime", "19:30")
                        )
                    )
                }
                val uploadedAbsArr = obj.optJSONArray("uploadedAbsensiKeys") ?: JSONArray()
                val uploadedAbsList = mutableListOf<String>()
                for (k in 0 until uploadedAbsArr.length()) {
                    val keyStr = uploadedAbsArr.optString(k).trim()
                    if (keyStr.isNotBlank()) uploadedAbsList.add(keyStr)
                }
                list.add(
                    SavedBaJamLebih(
                        baId = obj.optString("baId"),
                        namaBa = obj.optString("namaBa"),
                        tanggal = obj.optString("tanggal"),
                        toko = obj.optString("toko"),
                        teamName = obj.optString("teamName"),
                        catatan = obj.optString("catatan"),
                        karyawan = empList,
                        photosUploaded = obj.optBoolean("photosUploaded", false),
                        uploadedDocCount = obj.optInt("uploadedDocCount", 0),
                        uploadedAbsensiKeys = uploadedAbsList,
                        submissionId = obj.optString("submissionId").takeIf { it.isNotBlank() },
                        baPdfUrl = obj.optString("baPdfUrl").takeIf { it.isNotBlank() },
                        fotoPdfUrl = obj.optString("fotoPdfUrl").takeIf { it.isNotBlank() },
                        syncedBaToServer = obj.optBoolean("syncedBaToServer", false),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
                    )
                )
            }
            list.sortedByDescending { it.updatedAt }
        } catch (_: Exception) {
            emptyList()
        }
    }

    suspend fun saveOrUpdateSavedBa(entry: SavedBaJamLebih): List<SavedBaJamLebih> = withContext(Dispatchers.IO) {
        val current = loadSavedBas().toMutableList()
        val existingIdx = current.indexOfFirst { it.baId.equals(entry.baId, ignoreCase = true) }
        if (existingIdx >= 0) {
            current[existingIdx] = entry.copy(updatedAt = System.currentTimeMillis())
        } else {
            current.add(0, entry)
        }
        writeSavedBas(current)
        current.sortedByDescending { it.updatedAt }
    }

    suspend fun deleteSavedBa(baId: String): List<SavedBaJamLebih> = withContext(Dispatchers.IO) {
        val filtered = loadSavedBas().filterNot { it.baId.equals(baId, ignoreCase = true) }
        writeSavedBas(filtered)
        filtered
    }

    private fun writeSavedBas(list: List<SavedBaJamLebih>) {
        val arr = JSONArray()
        list.forEach { item ->
            val empArr = JSONArray()
            item.karyawan.forEach { emp ->
                empArr.put(
                    JSONObject().apply {
                        put("nip", emp.nip)
                        put("nama", emp.nama)
                        put("jabatan", emp.jabatan)
                        put("timId", emp.timId)
                        put("selected", emp.selected)
                        put("startTime", emp.startTime)
                        put("endTime", emp.endTime)
                    }
                )
            }
            val uploadedAbsArr = JSONArray()
            item.uploadedAbsensiKeys.forEach { uploadedAbsArr.put(it) }
            arr.put(
                JSONObject().apply {
                    put("baId", item.baId)
                    put("namaBa", item.namaBa)
                    put("tanggal", item.tanggal)
                    put("toko", item.toko)
                    put("teamName", item.teamName)
                    put("catatan", item.catatan)
                    put("karyawan", empArr)
                    put("photosUploaded", item.photosUploaded)
                    put("uploadedDocCount", item.uploadedDocCount)
                    put("uploadedAbsensiKeys", uploadedAbsArr)
                    put("submissionId", item.submissionId.orEmpty())
                    put("baPdfUrl", item.baPdfUrl.orEmpty())
                    put("fotoPdfUrl", item.fotoPdfUrl.orEmpty())
                    put("syncedBaToServer", item.syncedBaToServer)
                    put("createdAt", item.createdAt)
                    put("updatedAt", item.updatedAt)
                }
            )
        }
        savedBaFile().writeText(arr.toString())
    }

    private fun parseJsonObjectSafe(rawInput: String): JSONObject? {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return null
        // Strip JSONP wrapper if present: e.g. callback({...})
        val jsonCandidate = if (!trimmed.startsWith("{") && trimmed.contains("(") && trimmed.endsWith(")")) {
            val start = trimmed.indexOf('{')
            val end = trimmed.lastIndexOf('}')
            if (start in 0 until end) trimmed.substring(start, end + 1) else trimmed
        } else {
            trimmed
        }
        return try {
            JSONObject(jsonCandidate)
        } catch (_: Exception) {
            null
        }
    }

    private fun parseEmployeesArray(arr: JSONArray?): List<JamLebihEmployeeEntry> {
        if (arr == null) return emptyList()
        val list = mutableListOf<JamLebihEmployeeEntry>()
        for (j in 0 until arr.length()) {
            when (val el = arr.opt(j)) {
                is JSONObject -> {
                    val nama = firstNonBlank(el, "nama", "Nama", "name")
                    if (nama.isNotBlank()) {
                        list.add(
                            JamLebihEmployeeEntry(
                                nip = firstNonBlank(el, "nip", "NIP", "nik"),
                                nama = nama,
                                jabatan = firstNonBlank(el, "jabatan", "Jabatan", "posisi").ifBlank { "Tim IC" },
                                timId = firstNonBlank(el, "timId", "TimID"),
                                selected = true,
                                startTime = firstNonBlank(el, "start", "startTime", "mulai").ifBlank { "17:00" },
                                endTime = firstNonBlank(el, "end", "endTime", "selesai").ifBlank { "19:30" }
                            )
                        )
                    }
                }
                is String -> {
                    val clean = el.trim()
                    if (clean.isNotBlank()) {
                        list.add(
                            JamLebihEmployeeEntry(
                                nip = "",
                                nama = clean,
                                jabatan = "Tim IC",
                                selected = true
                            )
                        )
                    }
                }
            }
        }
        return list
    }

    private fun firstNonBlank(obj: JSONObject, vararg keys: String): String {
        for (k in keys) {
            val v = obj.optString(k, "").trim()
            if (v.isNotBlank() && !v.equals("null", ignoreCase = true)) {
                return v
            }
        }
        return ""
    }
}
