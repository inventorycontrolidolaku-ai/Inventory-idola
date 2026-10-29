package com.example.modules.barcode.printer

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStream
import java.util.UUID

sealed class PrinterStatus {
    object Disconnected : PrinterStatus()
    object Connecting : PrinterStatus()
    data class Connected(val deviceName: String, val deviceAddress: String) : PrinterStatus()
    data class Error(val message: String) : PrinterStatus()
}

class BluetoothPrinterManager(
    private val context: Context,
    private val preferences: PrinterPreferences
) {
    private val bluetoothAdapter: BluetoothAdapter? = BluetoothAdapter.getDefaultAdapter()
    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null

    private val _status = MutableStateFlow<PrinterStatus>(PrinterStatus.Disconnected)
    val status: StateFlow<PrinterStatus> = _status.asStateFlow()

    private val SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    val isBluetoothSupported: Boolean
        get() = bluetoothAdapter != null

    val isBluetoothEnabled: Boolean
        get() = bluetoothAdapter?.isEnabled == true

    @SuppressLint("MissingPermission")
    fun getPairedDevices(): List<BluetoothDevice> {
        if (!isBluetoothSupported || !isBluetoothEnabled) return emptyList()
        return try {
            bluetoothAdapter?.bondedDevices?.toList() ?: emptyList()
        } catch (e: SecurityException) {
            emptyList()
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun connect(device: BluetoothDevice): Result<Unit> = withContext(Dispatchers.IO) {
        _status.value = PrinterStatus.Connecting
        disconnect()

        try {
            val sock = device.createRfcommSocketToServiceRecord(SPP_UUID)
            sock.connect()
            socket = sock
            outputStream = sock.outputStream

            preferences.lastDeviceAddress = device.address
            preferences.lastDeviceName = device.name ?: "Printer"

            _status.value = PrinterStatus.Connected(
                deviceName = device.name ?: "Printer EPPOS",
                deviceAddress = device.address
            )
            Result.success(Unit)
        } catch (e: Exception) {
            disconnect()
            val msg = e.localizedMessage ?: "Gagal terhubung ke printer"
            _status.value = PrinterStatus.Error(msg)
            Result.failure(e)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun reconnectLast(): Result<Unit> = withContext(Dispatchers.IO) {
        val address = preferences.lastDeviceAddress
        if (address.isNullOrBlank() || bluetoothAdapter == null) {
            return@withContext Result.failure(IllegalStateException("Belum ada printer yang tersimpan"))
        }

        try {
            val device = bluetoothAdapter.getRemoteDevice(address)
            connect(device)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun isConnected(): Boolean {
        return socket?.isConnected == true && outputStream != null
    }

    suspend fun sendBytes(bytes: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        if (!isConnected()) {
            val reconnectResult = reconnectLast()
            if (reconnectResult.isFailure) {
                return@withContext Result.failure(IOException("Printer belum terhubung via Bluetooth"))
            }
        }

        try {
            outputStream?.write(bytes)
            outputStream?.flush()
            Result.success(Unit)
        } catch (e: Exception) {
            disconnect()
            _status.value = PrinterStatus.Error("Koneksi printer terputus: ${e.message}")
            Result.failure(e)
        }
    }

    fun disconnect() {
        try {
            outputStream?.close()
        } catch (_: Exception) {}
        try {
            socket?.close()
        } catch (_: Exception) {}
        outputStream = null
        socket = null
        if (_status.value !is PrinterStatus.Error) {
            _status.value = PrinterStatus.Disconnected
        }
    }
}
