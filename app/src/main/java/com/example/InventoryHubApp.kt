package com.example

import android.app.Application
import android.content.ComponentCallbacks2
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.modules.barcode.data.BarcodeDatabase
import com.example.modules.barcode.data.ItemRepository
import com.example.modules.barcode.printer.BluetoothPrinterManager
import com.example.modules.barcode.printer.PrinterPreferences
import com.example.notifications.PiReminderScheduler
import com.example.ui.theme.isLowRamDevice

class InventoryHubApp : Application(), ImageLoaderFactory {
    val barcodeDatabase by lazy { BarcodeDatabase.getDatabase(this) }
    val barcodeRepository by lazy { ItemRepository(barcodeDatabase.itemDao()) }
    val printerPreferences by lazy { PrinterPreferences(this) }
    val printerManager by lazy { BluetoothPrinterManager(this, printerPreferences) }

    override fun onCreate() {
        super.onCreate()
        instance = this
        PiReminderScheduler.syncScheduleState(this)
    }

    override fun newImageLoader(): ImageLoader {
        val lowRam = isLowRamDevice(this)
        return ImageLoader.Builder(this)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(if (lowRam) 0.12 else 0.20)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_image_cache"))
                    .maxSizeBytes(25L * 1024L * 1024L)
                    .build()
            }
            .allowRgb565(lowRam)
            .crossfade(!lowRam)
            .respectCacheHeaders(false)
            .build()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_MODERATE) {
            runCatching { Coil.imageLoader(this).memoryCache?.clear() }
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        runCatching { Coil.imageLoader(this).memoryCache?.clear() }
    }

    companion object {
        lateinit var instance: InventoryHubApp
            private set
    }
}
