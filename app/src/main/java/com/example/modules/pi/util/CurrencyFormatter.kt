package com.example.modules.pi.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyFormatter {
    private val idSymbols = DecimalFormatSymbols(Locale("id", "ID")).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val numberFormat = DecimalFormat("#,###", idSymbols)

    fun formatRupiah(value: Long): String {
        return if (value < 0) {
            "-" + numberFormat.format(-value)
        } else {
            numberFormat.format(value)
        }
    }

    fun formatRupiah(value: Double): String {
        return formatRupiah(value.toLong())
    }

    fun parseRupiah(text: String): Long {
        if (text.isBlank()) return 0L
        val trimmed = text.trim()
        val isNegative = trimmed.startsWith("-") || (trimmed.startsWith("(") && trimmed.endsWith(")"))
        val digitsOnly = trimmed.replace("[^0-9]".toRegex(), "")
        val num = digitsOnly.toLongOrNull() ?: 0L
        return if (isNegative) -num else num
    }

    fun cleanDigits(input: String): String {
        if (input.isBlank()) return ""
        val isNeg = input.trim().startsWith("-")
        val parsed = parseRupiah(input)
        return if (parsed == 0L && !isNeg) "" else formatRupiah(parsed)
    }
}
