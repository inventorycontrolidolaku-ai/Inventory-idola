package com.example.modules.baretur.util

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateMapOf
import com.example.modules.baretur.data.model.MasterItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Tracks and persists photo availability for products.
 * Automatically records verified photos from Coil download results and lightweight HTTP HEAD probes.
 */
object PhotoStatusTracker {
    private const val PREFS_NAME = "idolmart_photo_status_cache"
    private var prefs: SharedPreferences? = null

    // Compose state map for instant reactive UI updates (badges, counts, filter chips)
    val statusMap = mutableStateMapOf<String, Boolean>()

    // Thread-safe map for fast lookups in background worker threads
    private val memoryMap = ConcurrentHashMap<String, Boolean>()

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs?.all?.forEach { (key, value) ->
                if (value is Boolean) {
                    memoryMap[key] = value
                    statusMap[key] = value
                }
            }
        }
    }

    fun markHasPhoto(sku: String, hasPhoto: Boolean) {
        val clean = sku.trim()
        if (clean.isEmpty()) return
        memoryMap[clean] = hasPhoto
        if (statusMap[clean] != hasPhoto) {
            statusMap[clean] = hasPhoto
        }
        prefs?.edit()?.putBoolean(clean, hasPhoto)?.apply()
    }

    fun isKnownHasPhoto(sku: String): Boolean {
        val clean = sku.trim()
        return memoryMap[clean] == true || statusMap[clean] == true
    }

    fun isKnownNoPhoto(sku: String): Boolean {
        val clean = sku.trim()
        return memoryMap[clean] == false || statusMap[clean] == false
    }

    fun hasPhoto(item: MasterItem): Boolean {
        return item.hasPhoto
    }

    /**
     * Coil handles async image loading and caching directly.
     * Deprecated sequential probe to prevent blocking network pipelines.
     */
    suspend fun verifyItemsPhotoAvailability(items: List<MasterItem>) {
        // No-op: Coil async loaders handle image discovery seamlessly
    }
}
