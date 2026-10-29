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
}
