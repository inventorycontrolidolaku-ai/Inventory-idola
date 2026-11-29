package com.example.modules.stockopname.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object FormatUtils {
    fun formatRibuan(amount: Long): String {
        val symbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
            groupingSeparator = '.'
            decimalSeparator = ','
        }
        val df = DecimalFormat("#,###", symbols)
        return df.format(amount)
    }

    fun parseRibuan(text: String): Long {
        val clean = text.replace(".", "").replace(",", "").replace(" ", "").trim()
        return clean.toLongOrNull() ?: 0L
    }

    fun generateRecordId(): String {
        val now = Date()
        val sdf = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.getDefault())
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
        val randomSuffix = (1..4)
            .map { chars[Random.nextInt(chars.length)] }
            .joinToString("")
        return "BA-${sdf.format(now)}-$randomSuffix"
    }

    fun getTodayDateIso(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }

    fun getNowTimestamp(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatDateIndonesian(isoDate: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = parser.parse(isoDate) ?: Date()
            val formatter = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))
            formatter.format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun extractTimestampFromId(id: String): String? {
        val match = Regex("(\\d{4})(\\d{2})(\\d{2})-?(\\d{2})(\\d{2})(\\d{2})").find(id) ?: return null
        val (y, m, d, hh, mm, ss) = match.destructured
        return "$y-$m-$d $hh:$mm:$ss"
    }

    fun parseSortTimeMillis(timestamp: String, id: String = "", tanggal: String = ""): Long {
        val tsClean = timestamp.trim()
        if (tsClean.isNotBlank()) {
            parseFlexibleDateTime(tsClean)?.let { return it }
        }
        val fromId = extractTimestampFromId(id)
        if (fromId != null) {
            parseFlexibleDateTime(fromId)?.let { return it }
        }
        val tglClean = tanggal.trim()
        if (tglClean.isNotBlank()) {
            parseFlexibleDateTime(tglClean)?.let { return it }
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
            "yyyy/MM/dd HH:mm:ss",
            "dd/MM/yyyy HH:mm",
            "dd-MM-yyyy HH:mm",
            "yyyy-MM-dd HH:mm",
            "yyyy-MM-dd",
            "dd/MM/yyyy",
            "dd-MM-yyyy",
            "yyyy/MM/dd"
        )
        for (pattern in localFormats) {
            try {
                val sdf = SimpleDateFormat(pattern, Locale.getDefault()).apply {
                    isLenient = false
                }
                sdf.parse(raw)?.let { return it.time }
            } catch (_: Exception) {}
        }
        return null
    }
}
