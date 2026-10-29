package com.example.modules.baretur.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object FormatUtil {
    private val localeId = Locale("id", "ID")

    val BULAN_INDONESIA = listOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(localeId)
        formatter.maximumFractionDigits = 0
        return formatter.format(amount)
    }

    fun formatNumber(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(localeId)
        return formatter.format(amount)
    }

    fun parseNumber(text: String): Long {
        val clean = text.replace(".", "").replace(",", "").replace(Regex("[^0-9]"), "")
        return clean.toLongOrNull() ?: 0L
    }

    fun todayIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatIndonesianDate(isoString: String): String {
        if (isoString.isBlank()) return ""
        return try {
            val parts = isoString.trim().split("-")
            if (parts.size == 3) {
                val year = parts[0].toIntOrNull() ?: return isoString
                val month = parts[1].toIntOrNull() ?: return isoString
                val day = parts[2].toIntOrNull() ?: return isoString
                val monthName = if (month in 1..12) BULAN_INDONESIA[month - 1] else parts[1]
                String.format(Locale.getDefault(), "%02d %s %04d", day, monthName, year)
            } else {
                isoString
            }
        } catch (e: Exception) {
            isoString
        }
    }
}
