package com.example.modules.jadwalpi.data.model

import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

data class JadwalStore(
    val kode: String,
    val nama: String,
    val area: String,
    val aspv: String,
    val am: String,
    val team: String,
    val stok: Long?,
    val real: String,
    val sis: Long?,
    val fis: Long?,
    val sel: Long?,
    val kirim: String,
    val ket: String,
    val jam: String,
    val aktif: Boolean,
    val budget: Boolean
)

data class JadwalEventRaw(
    val storeIndex: Int,
    val round: Int,
    val dateIso: String
)

data class JadwalTeamMember(
    val role: String,
    val name: String
)

data class JadwalTeam(
    val code: String,
    val label: String,
    val members: List<JadwalTeamMember>
)

data class JadwalMeta(
    val jam: String = "22:00",
    val overdueDays: Int = 14,
    val stokLabel: String = "Stok",
    val updated: String = "-",
    val rowsRead: Int? = null
)

data class JadwalPiDataset(
    val stores: List<JadwalStore> = emptyList(),
    val events: List<JadwalEventRaw> = emptyList(),
    val teams: Map<String, JadwalTeam> = emptyMap(),
    val meta: JadwalMeta = JadwalMeta()
)

data class MatchedBaSebelumInfo(
    val idPi: String,
    val namaToko: String,
    val dateIso: String,
    val groupPi: String,
    val isLocalOnly: Boolean
)

data class MatchedBaSetelahInfo(
    val id: String,
    val toko: String,
    val dateIso: String,
    val stokSistem: Long,
    val stokHitung: Long,
    val selisih: Long,
    val isSynced: Boolean
)

data class MatchedMonitoringPiInfo(
    val location: String,
    val dateIso: String,
    val enteredCategoryCount: Int,
    val expectedCategoryCount: Int,
    val totalSistem: Long,
    val totalFisik: Long,
    val totalSelisih: Long,
    val isAllCategoriesComplete: Boolean,
    val hasPending: Boolean
)

data class MatchedIdentifikasiPiInfo(
    val toko: String,
    val dateIso: String,
    val skuCount: Int,
    val totalSelisihRp: Long,
    val topKriteria: String,
    val hasLocalOnly: Boolean
)

enum class JadwalStatus(val label: String) {
    DONE("Terealisasi"),
    TODAY("Hari Ini"),
    PLAN("Terjadwal"),
    LATE("Belum Realisasi"),
    HIST("Riwayat")
}

data class EnrichedJadwalEvent(
    val key: String,
    val storeIndex: Int,
    val store: JadwalStore,
    val round: Int,
    val dateIso: String,
    val status: JadwalStatus,
    val dayDiffFromToday: Int,
    val countdownLabel: String,
    val jamWib: String,
    val teamInfo: JadwalTeam?,
    val leaderNames: String,
    val matchedBaSebelum: MatchedBaSebelumInfo?,
    val matchedBaSetelah: MatchedBaSetelahInfo?,
    val matchedMonitoringPi: MatchedMonitoringPiInfo?,
    val matchedIdentifikasiPi: MatchedIdentifikasiPiInfo?,
    val realisasiSheetDate: String?,
    val realisasiSourceLabel: String?
) {
    val hasBaSebelum: Boolean get() = matchedBaSebelum != null
    val hasBaSetelah: Boolean get() = matchedBaSetelah != null
    val hasMonitoringPi: Boolean get() = matchedMonitoringPi != null
    val hasIdentifikasiPi: Boolean get() = matchedIdentifikasiPi != null
    val completedDocCount: Int
        get() = (if (hasBaSebelum) 1 else 0) +
            (if (hasBaSetelah) 1 else 0) +
            (if (hasMonitoringPi) 1 else 0) +
            (if (hasIdentifikasiPi) 1 else 0)
    val isRealizedByAppInput: Boolean
        get() = hasBaSebelum || hasBaSetelah || hasMonitoringPi || hasIdentifikasiPi
    val effectiveRealisasiDate: String?
        get() = matchedBaSetelah?.dateIso
            ?: matchedMonitoringPi?.dateIso
            ?: matchedIdentifikasiPi?.dateIso
            ?: matchedBaSebelum?.dateIso
            ?: realisasiSheetDate
    val effectiveStokSistem: Long?
        get() = matchedBaSetelah?.stokSistem ?: matchedMonitoringPi?.totalSistem ?: store.sis
    val effectiveStokFisik: Long?
        get() = matchedBaSetelah?.stokHitung ?: matchedMonitoringPi?.totalFisik ?: store.fis
    val effectiveSelisih: Long?
        get() = matchedBaSetelah?.selisih ?: matchedMonitoringPi?.totalSelisih ?: store.sel
}

object StoreMatchUtils {
    private val STORE_CODE_REGEX = Regex("""\b([A-Z]{2,5}\d{1,4})\b""")
    private val NON_ALNUM_REGEX = Regex("""[^A-Z0-9\s]""")
    private val MULTI_SPACE_REGEX = Regex("""\s+""")

    fun extractCode(vararg texts: String?): String {
        for (raw in texts) {
            val upper = raw?.trim()?.uppercase(Locale.ROOT).orEmpty()
            if (upper.isEmpty()) continue
            val m = STORE_CODE_REGEX.find(upper)
            if (m != null) return m.groupValues[1]
        }
        return ""
    }

    fun normalizeStoreName(raw: String?, codeToStrip: String = ""): String {
        var upper = raw?.trim()?.uppercase(Locale.ROOT).orEmpty()
        if (upper.isEmpty()) return ""
        if (codeToStrip.isNotEmpty()) {
            upper = upper.replace(codeToStrip, " ")
        }
        upper = STORE_CODE_REGEX.replace(upper, " ")
        upper = NON_ALNUM_REGEX.replace(upper, " ")
        return MULTI_SPACE_REGEX.replace(upper, " ").trim()
    }

    fun isSameStore(
        scheduleCode: String,
        scheduleName: String,
        baCode: String?,
        baName: String?
    ): Boolean {
        val sCode = extractCode(scheduleCode, scheduleName)
        val bCode = extractCode(baCode, baName)
        if (sCode.isNotEmpty() && bCode.isNotEmpty()) {
            return sCode == bCode
        }
        val sNorm = normalizeStoreName(scheduleName, sCode)
        val bNorm = normalizeStoreName(baName, bCode)
        if (sNorm.isEmpty() || bNorm.isEmpty()) return false
        if (sNorm == bNorm) return true
        if (sNorm.length >= 4 && bNorm.length >= 4) {
            return sNorm.contains(bNorm) || bNorm.contains(sNorm)
        }
        return false
    }
}

object JadwalDateUtils {
    private val JAKARTA_TZ: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")
    private val ISO_REGEX = Regex("""(\d{4})-(\d{1,2})-(\d{1,2})""")
    private val DMY_REGEX = Regex("""(\d{1,2})[/-](\d{1,2})[/-](\d{4})""")
    private val TEXT_MONTH_REGEX = Regex("""(\d{1,2})\s+([A-Za-z]+)\s+(\d{4})""")
    private val COMPACT_ID_REGEX = Regex("""(20\d{2})(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])""")

    private val MONTH_MAP = mapOf(
        "jan" to 1, "januari" to 1, "january" to 1,
        "feb" to 2, "februari" to 2, "february" to 2,
        "mar" to 3, "maret" to 3, "march" to 3,
        "apr" to 4, "april" to 4,
        "mei" to 5, "may" to 5,
        "jun" to 6, "juni" to 6, "june" to 6,
        "jul" to 7, "juli" to 7, "july" to 7,
        "agu" to 8, "ags" to 8, "agustus" to 8, "aug" to 8, "august" to 8,
        "sep" to 9, "sept" to 9, "september" to 9,
        "okt" to 10, "oktober" to 10, "oct" to 10, "october" to 10,
        "nov" to 11, "november" to 11,
        "des" to 12, "desember" to 12, "dec" to 12, "december" to 12
    )

    fun todayIso(): String {
        val cal = Calendar.getInstance(JAKARTA_TZ)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun parseToIso(vararg candidates: String?): String {
        for (raw in candidates) {
            val text = raw?.trim().orEmpty()
            if (text.isEmpty()) continue

            ISO_REGEX.find(text)?.let { m ->
                val y = m.groupValues[1].toIntOrNull()
                val mo = m.groupValues[2].toIntOrNull()
                val d = m.groupValues[3].toIntOrNull()
                if (isValid(y, mo, d)) return formatIso(y!!, mo!!, d!!)
            }

            DMY_REGEX.find(text)?.let { m ->
                val d = m.groupValues[1].toIntOrNull()
                val mo = m.groupValues[2].toIntOrNull()
                val y = m.groupValues[3].toIntOrNull()
                if (isValid(y, mo, d)) return formatIso(y!!, mo!!, d!!)
            }

            TEXT_MONTH_REGEX.find(text)?.let { m ->
                val d = m.groupValues[1].toIntOrNull()
                val mo = MONTH_MAP[m.groupValues[2].lowercase(Locale.ROOT)]
                val y = m.groupValues[3].toIntOrNull()
                if (isValid(y, mo, d)) return formatIso(y!!, mo!!, d!!)
            }

            COMPACT_ID_REGEX.find(text)?.let { m ->
                val y = m.groupValues[1].toIntOrNull()
                val mo = m.groupValues[2].toIntOrNull()
                val d = m.groupValues[3].toIntOrNull()
                if (isValid(y, mo, d)) return formatIso(y!!, mo!!, d!!)
            }
        }
        return ""
    }

    private fun isValid(y: Int?, mo: Int?, d: Int?): Boolean {
        return y != null && mo != null && d != null && y in 2000..2100 && mo in 1..12 && d in 1..31
    }

    private fun formatIso(y: Int, mo: Int, d: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", y, mo, d)

    fun toCalendar(iso: String): Calendar {
        val parts = iso.split("-")
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        val y = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance(JAKARTA_TZ).get(Calendar.YEAR)
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val d = parts.getOrNull(2)?.toIntOrNull() ?: 1
        cal.set(y, m, d, 0, 0, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }

    fun addDays(iso: String, delta: Int): String {
        val cal = toCalendar(iso)
        cal.add(Calendar.DAY_OF_MONTH, delta)
        return formatIso(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun dayDiff(aIso: String, bIso: String): Int {
        if (aIso.length < 10 || bIso.length < 10) return Int.MAX_VALUE / 2
        val aMillis = toCalendar(aIso).timeInMillis
        val bMillis = toCalendar(bIso).timeInMillis
        return ((aMillis - bMillis) / 86_400_000L).toInt()
    }

    fun countdownLabel(diffFromToday: Int): String = when {
        diffFromToday == 0 -> "Hari ini • H-0"
        diffFromToday == 1 -> "Besok • H-1"
        diffFromToday > 1 -> "H-$diffFromToday"
        else -> "H+${abs(diffFromToday)}"
    }

    fun shortWeekday(iso: String): String = when (toCalendar(iso).get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> "Min"
        Calendar.MONDAY -> "Sen"
        Calendar.TUESDAY -> "Sel"
        Calendar.WEDNESDAY -> "Rab"
        Calendar.THURSDAY -> "Kam"
        Calendar.FRIDAY -> "Jum"
        Calendar.SATURDAY -> "Sab"
        else -> ""
    }

    fun fullWeekday(iso: String): String = when (toCalendar(iso).get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> "Minggu"
        Calendar.MONDAY -> "Senin"
        Calendar.TUESDAY -> "Selasa"
        Calendar.WEDNESDAY -> "Rabu"
        Calendar.THURSDAY -> "Kamis"
        Calendar.FRIDAY -> "Jumat"
        Calendar.SATURDAY -> "Sabtu"
        else -> ""
    }

    fun shortMonth(monthZeroBased: Int): String = when (monthZeroBased) {
        0 -> "Jan"
        1 -> "Feb"
        2 -> "Mar"
        3 -> "Apr"
        4 -> "Mei"
        5 -> "Jun"
        6 -> "Jul"
        7 -> "Agu"
        8 -> "Sep"
        9 -> "Okt"
        10 -> "Nov"
        11 -> "Des"
        else -> ""
    }

    fun fullMonth(monthZeroBased: Int): String = when (monthZeroBased) {
        0 -> "Januari"
        1 -> "Februari"
        2 -> "Maret"
        3 -> "April"
        4 -> "Mei"
        5 -> "Juni"
        6 -> "Juli"
        7 -> "Agustus"
        8 -> "September"
        9 -> "Oktober"
        10 -> "November"
        11 -> "Desember"
        else -> ""
    }

    fun dayNumber(iso: String): String = toCalendar(iso).get(Calendar.DAY_OF_MONTH).toString()

    fun shortMonthUpper(iso: String): String =
        shortMonth(toCalendar(iso).get(Calendar.MONTH)).uppercase(Locale.ROOT)

    fun formatFullDateId(iso: String): String {
        if (iso.length < 10) return "-"
        val cal = toCalendar(iso)
        return "${fullWeekday(iso)}, ${cal.get(Calendar.DAY_OF_MONTH)} ${fullMonth(cal.get(Calendar.MONTH))} ${cal.get(Calendar.YEAR)}"
    }

    fun formatMediumDateId(iso: String): String {
        if (iso.length < 10) return "-"
        val cal = toCalendar(iso)
        return "${cal.get(Calendar.DAY_OF_MONTH)} ${shortMonth(cal.get(Calendar.MONTH))} ${cal.get(Calendar.YEAR)}"
    }

    fun formatShortDateYear2(iso: String): String {
        if (iso.length < 10) return "-"
        val cal = toCalendar(iso)
        val yy = (cal.get(Calendar.YEAR) % 100).toString().padStart(2, '0')
        return "${cal.get(Calendar.DAY_OF_MONTH)} ${shortMonth(cal.get(Calendar.MONTH))} $yy"
    }

    fun formatMonthKeyTitle(monthKey: String): String {
        val parts = monthKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: return monthKey
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        return "${fullMonth(m)} $y"
    }

    fun formatRupiah(value: Long?): String {
        if (value == null) return "-"
        val sign = if (value < 0) "-" else ""
        val formatted = NumberFormat.getNumberInstance(Locale("id", "ID")).format(abs(value))
        return "${sign}Rp $formatted"
    }
}
