package com.example.modules.pi.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    private val BULAN_INDO = arrayOf(
        "JANUARI", "FEBRUARI", "MARET", "APRIL", "MEI", "JUNI",
        "JULI", "AGUSTUS", "SEPTEMBER", "OKTOBER", "NOVEMBER", "DESEMBER"
    )

    fun formatTanggalIndo(isoDate: String): String {
        if (isoDate.isBlank()) return ""
        val parts = isoDate.split("-")
        if (parts.size != 3) return isoDate
        val tgl = parts[2].toIntOrNull() ?: return isoDate
        val blnIndex = (parts[1].toIntOrNull() ?: 1) - 1
        val thn = parts[0]
        val bln = if (blnIndex in BULAN_INDO.indices) BULAN_INDO[blnIndex] else parts[1]
        return "$tgl $bln $thn"
    }

    fun formatPeriodeIndo(startDate: String, endDate: String): String {
        val s = formatTanggalIndo(startDate)
        val e = formatTanggalIndo(endDate)
        return if (s.isNotBlank() && e.isNotBlank()) "$s - $e" else "$s $e".trim()
    }

    fun getCurrentIsoDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    fun getCurrentIsoDateTime(): String {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).format(Date())
    }

    fun getCityDateFormatted(city: String = "Bekasi", dateStr: String = getCurrentIsoDate()): String {
        val indo = formatTanggalIndo(dateStr)
        val shortMonth = when {
            indo.contains("OKTOBER", ignoreCase = true) -> indo.replace("OKTOBER", "Okt", ignoreCase = true)
            indo.contains("JANUARI", ignoreCase = true) -> indo.replace("JANUARI", "Jan", ignoreCase = true)
            indo.contains("FEBRUARI", ignoreCase = true) -> indo.replace("FEBRUARI", "Feb", ignoreCase = true)
            indo.contains("MARET", ignoreCase = true) -> indo.replace("MARET", "Mar", ignoreCase = true)
            indo.contains("APRIL", ignoreCase = true) -> indo.replace("APRIL", "Apr", ignoreCase = true)
            indo.contains("AGUSTUS", ignoreCase = true) -> indo.replace("AGUSTUS", "Agt", ignoreCase = true)
            indo.contains("SEPTEMBER", ignoreCase = true) -> indo.replace("SEPTEMBER", "Sep", ignoreCase = true)
            indo.contains("NOVEMBER", ignoreCase = true) -> indo.replace("NOVEMBER", "Nov", ignoreCase = true)
            indo.contains("DESEMBER", ignoreCase = true) -> indo.replace("DESEMBER", "Des", ignoreCase = true)
            else -> indo
        }
        return "$city, $shortMonth"
    }

    fun generatePiId(): String {
        val timeTag = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
        val randomChars = (1..5)
            .map { (('A'..'Z') + ('0'..'9')).random() }
            .joinToString("")
        return "PI-$timeTag-$randomChars"
    }

    fun parseSortTimeMillis(waktuSimpan: String?, tanggalPi: String?, idPi: String): Long {
        val w = waktuSimpan?.trim().orEmpty()
        if (w.isNotBlank()) {
            parseFlexibleDateTime(w)?.let { return it }
        }
        val idMatch = Regex("PI-(\\d{4})(\\d{2})(\\d{2})(\\d{2})(\\d{2})(\\d{2})").find(idPi)
        if (idMatch != null) {
            val (y, m, d, hh, mm, ss) = idMatch.destructured
            parseFlexibleDateTime("$y-$m-$d $hh:$mm:$ss")?.let { return it }
        }
        val t = tanggalPi?.trim().orEmpty()
        if (t.isNotBlank()) {
            parseFlexibleDateTime(t)?.let { return it }
        }
        return 0L
    }

    private fun parseFlexibleDateTime(raw: String): Long? {
        val utcFormats = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'"
        )
        for (pattern in utcFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }
                sdf.parse(raw)?.let { return it.time }
            } catch (_: Exception) {}
        }

        val localFormats = listOf(
            "yyyy-MM-dd HH:mm:ss",
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            "yyyy-MM-dd'T'HH:mm:ss",
            "dd/MM/yyyy HH:mm:ss",
            "dd-MM-yyyy HH:mm:ss",
            "dd/MM/yyyy HH:mm",
            "dd-MM-yyyy HH:mm",
            "yyyy-MM-dd",
            "dd/MM/yyyy",
            "dd-MM-yyyy"
        )
        for (pattern in localFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.getDefault()).apply {
                    isLenient = false
                }
                sdf.parse(raw)?.let { return it.time }
            } catch (_: Exception) {}
        }

        // Try Indonesian date display e.g. "13 NOVEMBER 2026"
        val parts = raw.trim().split(Regex("\\s+"))
        if (parts.size == 3) {
            val day = parts[0].toIntOrNull()
            val monthIdx = BULAN_INDO.indexOfFirst { it.equals(parts[1], ignoreCase = true) }
            val year = parts[2].toIntOrNull()
            if (day != null && monthIdx >= 0 && year != null) {
                val iso = String.format(Locale.US, "%04d-%02d-%02d", year, monthIdx + 1, day)
                try {
                    return SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso)?.time
                } catch (_: Exception) {}
            }
        }
        return null
    }
}
