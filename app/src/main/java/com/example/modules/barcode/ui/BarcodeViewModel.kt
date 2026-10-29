package com.example.modules.barcode.ui

import android.app.Application
import android.bluetooth.BluetoothDevice
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.InventoryHubApp
import com.example.modules.barcode.data.Item
import com.example.modules.barcode.printer.EscPosCommands
import com.example.modules.barcode.printer.PrinterStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

data class QueueItem(
    val item: Item,
    var copies: Int = 1
)

class BarcodeViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as InventoryHubApp
    private val repository = app.barcodeRepository
    val printerManager = app.printerManager
    val preferences = app.printerPreferences

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val printerStatus = printerManager.status

    private val _printQueue = MutableStateFlow<List<QueueItem>>(emptyList())
    val printQueue = _printQueue.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing = _isSyncing.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage = _statusMessage.asStateFlow()

    val items: StateFlow<List<Item>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) repository.getAllItems() else repository.searchItems(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChanged(q: String) {
        _searchQuery.value = q
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun addItemToQueue(item: Item, copies: Int = preferences.defaultCopies) {
        val current = _printQueue.value.toMutableList()
        val index = current.indexOfFirst { it.item.id == item.id }
        if (index != -1) {
            val existing = current[index]
            current[index] = existing.copy(copies = existing.copies + copies)
        } else {
            current.add(QueueItem(item, copies))
        }
        _printQueue.value = current
        _statusMessage.value = "Ditambahkan ke antrean cetak (${item.name})"
    }

    fun removeFromQueue(item: Item) {
        _printQueue.value = _printQueue.value.filter { it.item.id != item.id }
    }

    fun updateQueueCopies(item: Item, newCopies: Int) {
        if (newCopies <= 0) {
            removeFromQueue(item)
            return
        }
        _printQueue.value = _printQueue.value.map {
            if (it.item.id == item.id) it.copy(copies = newCopies) else it
        }
    }

    fun clearQueue() {
        _printQueue.value = emptyList()
    }

    fun saveItem(item: Item) {
        viewModelScope.launch {
            if (item.id == 0L) {
                repository.insertItem(item)
                _statusMessage.value = "Item baru berhasil disimpan"
            } else {
                repository.updateItem(item)
                _statusMessage.value = "Item berhasil diperbarui"
            }
        }
    }

    fun deleteItem(item: Item) {
        viewModelScope.launch {
            repository.deleteItem(item)
            removeFromQueue(item)
            _statusMessage.value = "Item ${item.name} berhasil dihapus"
        }
    }

    fun syncFromGas(endpoint: String? = null) {
        viewModelScope.launch {
            _isSyncing.value = true
            val ep = endpoint ?: com.example.modules.barcode.data.GoogleAppsScriptService.DEFAULT_ENDPOINT
            val result = repository.syncFromGas(ep)
            _isSyncing.value = false
            if (result.isSuccess) {
                _statusMessage.value = "Berhasil menyinkronkan ${result.getOrNull()} item dari Cloud GAS"
            } else {
                _statusMessage.value = "Gagal sinkronisasi: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun updateQueueItemPrice(item: Item, newPrice: Double) {
        _printQueue.value = _printQueue.value.map {
            if (it.item.id == item.id) it.copy(item = it.item.copy(price = newPrice)) else it
        }
    }

    private fun getLabelBytes(
        storeStr: String,
        item: Item,
        priceStr: String,
        copies: Int
    ): ByteArray {
        return if (preferences.printerProtocol == "ESC_POS") {
            EscPosCommands.buildEscPosLabel(
                storeName = storeStr,
                itemName = item.name,
                barcodeValue = item.effectiveBarcode,
                sku = item.sku,
                priceFormatted = priceStr,
                copies = copies,
                barcodeHeightDots = preferences.barcodeHeightDots.coerceIn(24, 36)
            )
        } else {
            EscPosCommands.buildTsplLabel(
                storeName = storeStr,
                itemName = item.name,
                barcodeValue = item.effectiveBarcode,
                sku = item.sku,
                priceFormatted = priceStr,
                copies = copies,
                widthMm = preferences.labelWidthMm,
                heightMm = preferences.labelHeightMm,
                density = preferences.printDensity,
                offsetX = preferences.offsetX,
                offsetY = preferences.offsetY,
                barcodeHeightDots = preferences.barcodeHeightDots,
                fontSizeLevel = preferences.fontSizeLevel,
                gapMm = preferences.gapMm,
                antiJumpMode = preferences.antiJumpMode
            )
        }
    }

    fun printSingleItem(item: Item, copies: Int, customPrice: Double? = null) {
        viewModelScope.launch {
            val effectivePrice = customPrice ?: item.price
            val priceStr = if (preferences.showPrice) formatRupiah(effectivePrice) else ""
            val storeStr = if (preferences.showStoreName) preferences.storeHeader else ""

            val bytes = getLabelBytes(storeStr, item, priceStr, copies)
            val result = printerManager.sendBytes(bytes)
            val modeName = if (preferences.printerProtocol == "ESC_POS") "ESC1 (RPP02)" else "TSPL"
            if (result.isSuccess) {
                _statusMessage.value = "Berhasil cetak ($modeName): ${item.name}"
            } else {
                _statusMessage.value = "Gagal mencetak: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun printAllQueue() {
        val list = _printQueue.value
        if (list.isEmpty()) {
            _statusMessage.value = "Antrean cetak kosong"
            return
        }

        viewModelScope.launch {
            var successCount = 0
            val priceShow = preferences.showPrice
            val storeStr = if (preferences.showStoreName) preferences.storeHeader else ""

            for (q in list) {
                val priceStr = if (priceShow) formatRupiah(q.item.price) else ""
                val bytes = getLabelBytes(storeStr, q.item, priceStr, q.copies)
                val res = printerManager.sendBytes(bytes)
                if (res.isSuccess) {
                    successCount++
                } else {
                    _statusMessage.value = "Gagal mencetak pada item ${q.item.name}: ${res.exceptionOrNull()?.message}"
                    return@launch
                }
            }

            clearQueue()
            val modeName = if (preferences.printerProtocol == "ESC_POS") "ESC1 (RPP02)" else "TSPL"
            _statusMessage.value = "Selesai cetak $successCount jenis item ($modeName)!"
        }
    }

    fun printTestCalibrationLabel() {
        viewModelScope.launch {
            val priceStr = if (preferences.showPrice) "Rp 99.000" else ""
            val storeStr = if (preferences.showStoreName) preferences.storeHeader else ""
            val testItem = Item(
                id = 9999L,
                sku = "KM/ 5557",
                barcode = "081700000555",
                name = "TEST LABEL 33x15",
                price = 99000.0
            )

            val bytes = getLabelBytes(storeStr, testItem, priceStr, 1)
            val res = printerManager.sendBytes(bytes)
            val modeName = if (preferences.printerProtocol == "ESC_POS") "ESC1 (RPP02)" else "TSPL"
            if (res.isSuccess) {
                _statusMessage.value = "Berhasil mencetak uji ($modeName)"
            } else {
                _statusMessage.value = "Gagal mencetak tes: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun calibrateLabelSensor() {
        viewModelScope.launch {
            val bytes = if (preferences.printerProtocol == "ESC_POS") {
                byteArrayOf(0x1B, 0x40, 0x1D, 0x0C)
            } else {
                EscPosCommands.buildGapCalibrationCommand(
                    widthMm = preferences.labelWidthMm,
                    heightMm = preferences.labelHeightMm,
                    gapMm = preferences.gapMm
                )
            }
            val res = printerManager.sendBytes(bytes)
            if (res.isSuccess) {
                val mode = if (preferences.printerProtocol == "ESC_POS") "ESC1 (RPP02)" else "TSPL"
                _statusMessage.value = "Sensor printer berhasil dikalibrasi ($mode)"
            } else {
                _statusMessage.value = "Gagal kalibrasi: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun feedOneLabel() {
        viewModelScope.launch {
            val bytes = if (preferences.printerProtocol == "ESC_POS") {
                EscPosCommands.buildEsc1FeedCommand()
            } else {
                EscPosCommands.buildFeedOneLabelCommand(
                    widthMm = preferences.labelWidthMm,
                    heightMm = preferences.labelHeightMm,
                    gapMm = preferences.gapMm
                )
            }
            val res = printerManager.sendBytes(bytes)
            if (res.isSuccess) {
                val mode = if (preferences.printerProtocol == "ESC_POS") "ESC1 (RPP02 GS FF)" else "TSPL HOME"
                _statusMessage.value = "Berhasil memajukan tepat 1 label ($mode)"
            } else {
                _statusMessage.value = "Gagal memajukan kertas: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun resetToStandard33x15() {
        preferences.resetToStandard33x15()
        calibrateLabelSensor()
        _statusMessage.value = "Ukuran direset ke standar 33x15 mm ESC1 RPP02 (Gap GS FF aktif)"
    }

    fun setPrinterProtocol(protocol: String) {
        preferences.markProtocolExplicitlySet(protocol)
        _statusMessage.value = "Mode printer diubah ke ${if (protocol == "ESC_POS") "ESC1 (RPP02 / OpenLabel)" else "TSPL"}"
    }

    fun connectToDevice(device: BluetoothDevice) {
        viewModelScope.launch {
            val res = printerManager.connect(device)
            if (res.isSuccess) {
                _statusMessage.value = "Terhubung ke printer ${device.name ?: device.address}"
            } else {
                _statusMessage.value = "Koneksi gagal: ${res.exceptionOrNull()?.message}"
            }
        }
    }

    fun disconnectPrinter() {
        printerManager.disconnect()
        _statusMessage.value = "Printer terputus"
    }

    private fun formatRupiah(amount: Double): String {
        val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        return format.format(amount).replace("Rp", "Rp ").substringBefore(",")
    }
}
