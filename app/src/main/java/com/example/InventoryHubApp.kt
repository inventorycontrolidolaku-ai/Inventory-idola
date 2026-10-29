package com.example

import android.app.Application
import com.example.modules.barcode.data.BarcodeDatabase
import com.example.modules.barcode.data.ItemRepository
import com.example.modules.barcode.printer.BluetoothPrinterManager
import com.example.modules.barcode.printer.PrinterPreferences

class InventoryHubApp : Application() {
    val barcodeDatabase by lazy { BarcodeDatabase.getDatabase(this) }
    val barcodeRepository by lazy { ItemRepository(barcodeDatabase.itemDao()) }
    val printerPreferences by lazy { PrinterPreferences(this) }
    val printerManager by lazy { BluetoothPrinterManager(this, printerPreferences) }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: InventoryHubApp
            private set
    }
}
