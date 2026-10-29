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
}
