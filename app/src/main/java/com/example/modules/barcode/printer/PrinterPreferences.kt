package com.example.modules.barcode.printer

import android.content.Context
import android.content.SharedPreferences

class PrinterPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("barcode_printer_prefs", Context.MODE_PRIVATE)

    var lastDeviceAddress: String?
        get() = prefs.getString("last_device_address", null)
        set(value) = prefs.edit().putString("last_device_address", value).apply()

    var lastDeviceName: String?
        get() = prefs.getString("last_device_name", null)
        set(value) = prefs.edit().putString("last_device_name", value).apply()

    var labelWidthMm: Int
        get() = prefs.getInt("label_width_mm", 33)
        set(value) {
            prefs.edit().putInt("label_width_mm", value).apply()
        }

    var labelHeightMm: Int
        get() = prefs.getInt("label_height_mm", 15)
        set(value) {
            prefs.edit().putInt("label_height_mm", value).apply()
        }

    var gapMm: Int
        get() = prefs.getInt("gap_mm", 2)
        set(value) = prefs.edit().putInt("gap_mm", value).apply()

    var antiJumpMode: Boolean
        get() = prefs.getBoolean("anti_jump_mode", true)
        set(value) = prefs.edit().putBoolean("anti_jump_mode", value).apply()

    /**
     * Protokol perintah printer:
     * "ESC_POS" -> Mode ESC1 untuk printer Rongta / RPP02 (Sesuai OpenLabel). Menggunakan Gap GS FF agar pas 15mm.
     * "TSPL"    -> Mode TSPL untuk printer barcode label khusus (TSC, Zebra, Panda, Xprinter).
     */
    var printerProtocol: String
        get() = prefs.getString("printer_protocol", "ESC_POS") ?: "ESC_POS"
        set(value) = prefs.edit().putString("printer_protocol", value).apply()

    init {
        // Otomatis arahkan ke standar 33x15 mm jika masih menyimpan nilai lama 40x30 mm
        // untuk mencegah printer melompat 2 label ke bawah
        if (!prefs.contains("user_explicitly_set_size") && prefs.getInt("label_height_mm", 15) == 30) {
            prefs.edit()
                .putInt("label_width_mm", 33)
                .putInt("label_height_mm", 15)
                .putInt("gap_mm", 2)
                .putBoolean("anti_jump_mode", true)
                .apply()
        }

        // Sesuai konfirmasi printer pengguna (RPP02 di OpenLabel): default adalah ESC1
        if (!prefs.contains("user_explicitly_set_protocol")) {
            prefs.edit().putString("printer_protocol", "ESC_POS").apply()
        }
    }

    fun markProtocolExplicitlySet(protocol: String) {
        printerProtocol = protocol
        prefs.edit().putBoolean("user_explicitly_set_protocol", true).apply()
    }

    fun markSizeExplicitlySet(width: Int, height: Int) {
        labelWidthMm = width
        labelHeightMm = height
        prefs.edit().putBoolean("user_explicitly_set_size", true).apply()
    }

    fun resetToStandard33x15() {
        labelWidthMm = 33
        labelHeightMm = 15
        gapMm = 2
        offsetX = 0
        offsetY = 0
        antiJumpMode = true
        printerProtocol = "ESC_POS"
        prefs.edit()
            .putInt("label_width_mm", 33)
            .putInt("label_height_mm", 15)
            .putInt("gap_mm", 2)
            .putInt("offset_x", 0)
            .putInt("offset_y", 0)
            .putBoolean("anti_jump_mode", true)
            .putString("printer_protocol", "ESC_POS")
            .putBoolean("user_explicitly_set_size", true)
            .putBoolean("user_explicitly_set_protocol", true)
            .apply()
    }

    var printDensity: Int
        get() = prefs.getInt("print_density", 8)
        set(value) = prefs.edit().putInt("print_density", value).apply()

    var defaultCopies: Int
        get() = prefs.getInt("default_copies", 1)
        set(value) = prefs.edit().putInt("default_copies", value).apply()

    var showPrice: Boolean
        get() = prefs.getBoolean("show_price", true)
        set(value) = prefs.edit().putBoolean("show_price", value).apply()

    var showStoreName: Boolean
        get() = prefs.getBoolean("show_store_name", true)
        set(value) = prefs.edit().putBoolean("show_store_name", value).apply()

    var storeHeader: String
        get() = prefs.getString("store_header", "IDOLMART") ?: "IDOLMART"
        set(value) = prefs.edit().putString("store_header", value).apply()

    var offsetX: Int
        get() = prefs.getInt("offset_x", 0)
        set(value) = prefs.edit().putInt("offset_x", value).apply()

    var offsetY: Int
        get() = prefs.getInt("offset_y", 0)
        set(value) = prefs.edit().putInt("offset_y", value).apply()

    var barcodeHeightDots: Int
        get() = prefs.getInt("barcode_height_dots", 54)
        set(value) = prefs.edit().putInt("barcode_height_dots", value).apply()

    var fontSizeLevel: Int
        get() = prefs.getInt("font_size_level", 2)
        set(value) = prefs.edit().putInt("font_size_level", value).apply()
}
