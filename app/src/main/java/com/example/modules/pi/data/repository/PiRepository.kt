package com.example.modules.pi.data.repository

import android.content.Context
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
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow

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
        prefs.edit().putString("web_app_url", url.trim()).apply()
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

    suspend fun fetchMasterTokoFromSheets(): Result<List<StoreInfo>> {
        val url = getWebAppUrl()
        val result = apiService.getMasterToko(url)
        return if (result.isSuccess) {
            val stores = result.getOrNull()?.stores ?: emptyList()
            if (stores.isNotEmpty()) {
                database.piDao().insertStores(stores.map { StoreEntity(it.namaToko, it.kodeToko) })
            }
            Result.success(stores)
        } else {
            Result.failure(result.exceptionOrNull() ?: Exception("Gagal memuat master toko"))
        }
    }

    suspend fun saveCustomStores(stores: List<StoreInfo>) {
        database.piDao().insertStores(stores.map { StoreEntity(it.namaToko, it.kodeToko) })
    }

    suspend fun fetchHistoryFromSheets(): Result<List<HistoryItem>> {
        val url = getWebAppUrl()
        val result = apiService.getRiwayat(url)
        return if (result.isSuccess) {
            Result.success(result.getOrNull()?.records ?: emptyList())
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
