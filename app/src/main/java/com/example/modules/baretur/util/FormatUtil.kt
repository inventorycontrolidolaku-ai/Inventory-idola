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

    fun parseDateMillis(raw: String): Long {
        val clean = raw.trim()
        if (clean.isBlank()) return 0L
        val utcFormats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in utcFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }
                sdf.parse(clean)?.let { return it.time }
            } catch (_: Exception) {}
        }

        val localFormats = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss",
            "dd/MM/yyyy HH:mm:ss",
            "dd-MM-yyyy HH:mm:ss",
            "yyyy-MM-dd",
            "dd/MM/yyyy",
            "dd-MM-yyyy"
        )
        for (pattern in localFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.getDefault()).apply {
                    isLenient = false
                }
                sdf.parse(clean)?.let { return it.time }
            } catch (_: Exception) {}
        }

        // Indonesian display e.g. "13 November 2026"
        val parts = clean.split(Regex("\\s+"))
        if (parts.size == 3) {
            val day = parts[0].toIntOrNull()
            val monthIdx = BULAN_INDONESIA.indexOfFirst { it.equals(parts[1], ignoreCase = true) }
            val year = parts[2].toIntOrNull()
            if (day != null && monthIdx >= 0 && year != null) {
                val iso = String.format(Locale.US, "%04d-%02d-%02d", year, monthIdx + 1, day)
                try {
                    return SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)?.time ?: 0L
                } catch (_: Exception) {}
            }
        }
        return 0L
    }

    fun extractBaSequence(nomor: String): Long {
        val nums = Regex("\\d+").findAll(nomor).mapNotNull { it.value.toLongOrNull() }.toList()
        if (nums.isEmpty()) return 0L
        // Prefer trailing or leading sequence numbers; combine largest date-like number + last seq
        val last = nums.last()
        val first = nums.first()
        return maxOf(last, first)
    }
}
