package com.example.modules.jamlebih.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class JamLebihTeam(
    val timId: String,
    val namaTim: String,
    val anggota: List<String> = emptyList()
)

data class JamLebihEmployee(
    val nip: String,
    val nama: String,
    val jabatan: String,
    val timId: String = ""
)

data class JamLebihStore(
    val namaToko: String,
    val alamat: String = "",
    val kodeToko: String? = null
)

data class JamLebihBaRecord(
    val baId: String,
    val namaBa: String,
    val tanggal: String,
    val toko: String,
    val team: String = "",
    val catatan: String = "",
    val karyawan: List<JamLebihEmployeeEntry> = emptyList()
)

data class JamLebihMasterData(
    val tim: List<JamLebihTeam> = emptyList(),
    val karyawan: List<JamLebihEmployee> = emptyList(),
    val toko: List<JamLebihStore> = emptyList(),
    val beritaAcara: List<JamLebihBaRecord> = emptyList()
)

data class JamLebihEmployeeEntry(
    val nip: String,
    val nama: String,
    val jabatan: String,
    val timId: String = "",
    val selected: Boolean = false,
    val startTime: String = "17:00",
    val endTime: String = "19:30"
) {
    val durasiMenit: Int
        get() = JamLebihTimeUtils.calculateDurationMinutes(startTime, endTime)

    val durasiLabel: String
        get() = JamLebihTimeUtils.formatDurationLabel(durasiMenit)
}

data class JamLebihPhotoDraft(
    val id: String,
    val name: String,
    val mimeType: String = "image/jpeg",
    val base64Data: String,
    val nip: String = "",
    val employeeName: String = ""
)

/**
 * Berita Acara Jam Lebih yang sudah di-input & disimpan terlebih dahulu
 * sehingga foto kunjungan dan foto absensi dapat di-upload menyusul.
 */
data class SavedBaJamLebih(
    val baId: String,
    val namaBa: String,
    val tanggal: String,
    val toko: String,
    val teamName: String,
    val catatan: String = "",
    val karyawan: List<JamLebihEmployeeEntry> = emptyList(),
    val photosUploaded: Boolean = false,
    val uploadedDocCount: Int = 0,
    val uploadedAbsensiKeys: List<String> = emptyList(),
    val submissionId: String? = null,
    val baPdfUrl: String? = null,
    val fotoPdfUrl: String? = null,
    val syncedBaToServer: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalMinutes: Int
        get() = karyawan.sumOf { it.durasiMenit }

    val totalJamLabel: String
        get() = JamLebihTimeUtils.formatDurationLabel(totalMinutes)

    fun isEmployeePhotoUploaded(emp: JamLebihEmployeeEntry): Boolean {
        if (uploadedAbsensiKeys.isEmpty()) return false
        val exactKey = "${emp.nip}|${emp.nama}".trim()
        val empName = emp.nama.trim()
        val empNip = emp.nip.trim()
        return uploadedAbsensiKeys.any { raw ->
            val clean = raw.trim()
            if (clean.equals(exactKey, ignoreCase = true)) return@any true
            val parts = clean.split("|", limit = 2)
            val savedNip = parts.getOrNull(0)?.trim().orEmpty()
            val savedName = parts.getOrNull(1)?.trim().orEmpty()
            (empName.isNotBlank() && savedName.equals(empName, ignoreCase = true)) ||
                (empNip.isNotBlank() && savedNip.equals(empNip, ignoreCase = true))
        }
    }
}

data class JamLebihHistoryItem(
    val submissionId: String,
    val baId: String = "",
    val tanggal: String,
    val toko: String,
    val team: String,
    val totalJam: String,
    val timestamp: String,
    val karyawanSummary: String = "",
    val karyawanList: List<JamLebihEmployeeEntry> = emptyList(),
    val catatan: String = "",
    val baUrl: String = "",
    val fotoUrl: String = "",
    val kunjunganUrl: String = ""
) {
    val effectiveFotoPdfUrl: String
        get() = fotoUrl.ifBlank { kunjunganUrl }
}

data class JamLebihSubmitResult(
    val success: Boolean,
    val submissionId: String = "",
    val baId: String = "",
    val tanggal: String = "",
    val toko: String = "",
    val teamName: String = "",
    val catatan: String = "",
    val karyawan: List<JamLebihEmployeeEntry> = emptyList(),
    val docPhotos: List<JamLebihPhotoDraft> = emptyList(),
    val absensiPhotos: List<JamLebihPhotoDraft> = emptyList(),
    val baPdfUrl: String = "",
    val fotoPdfUrl: String = "",
    val message: String = ""
)

/**
 * Helper pencocokan karyawan terhadap Tim (mendukung Tim GBG sebagai gabungan Tim ISN + Tim ZAE).
 */
object JamLebihTeamMatcher {
    private fun normalizeToken(raw: String): String {
        return raw.trim()
            .uppercase()
            .replace(Regex("^TIM\\s*[-_:]?\\s*"), "")
            .replace(Regex("[^A-Z0-9]"), "")
    }

    fun isGbgTeam(team: JamLebihTeam?): Boolean {
        if (team == null) return false
        val idNorm = normalizeToken(team.timId)
        val nameNorm = normalizeToken(team.namaTim)
        return idNorm.contains("GBG") ||
            nameNorm.contains("GBG") ||
            nameNorm.contains("GABUNG")
    }

    private fun matchesSingleTeam(emp: JamLebihEmployeeEntry, team: JamLebihTeam): Boolean {
        val empTimNorm = normalizeToken(emp.timId)
        val teamIdNorm = normalizeToken(team.timId)
        val teamNameNorm = normalizeToken(team.namaTim)

        val idMatch = empTimNorm.isNotBlank() && (
            empTimNorm == teamIdNorm ||
                empTimNorm == teamNameNorm ||
                (teamIdNorm.isNotBlank() && empTimNorm.contains(teamIdNorm)) ||
                (teamNameNorm.isNotBlank() && empTimNorm.contains(teamNameNorm))
            )

        val memberMatch = team.anggota.any { member ->
            val m = member.trim()
            m.isNotBlank() && (
                m.equals(emp.nama.trim(), ignoreCase = true) ||
                    m.equals(emp.nip.trim(), ignoreCase = true) ||
                    (emp.nama.isNotBlank() && m.contains(emp.nama.trim(), ignoreCase = true)) ||
                    (emp.nip.isNotBlank() && m.contains(emp.nip.trim(), ignoreCase = true))
                )
        }

        return idMatch || memberMatch
    }

    fun filterEmployeesForTeam(
        allEmployees: List<JamLebihEmployeeEntry>,
        selectedTeam: JamLebihTeam?,
        allTeams: List<JamLebihTeam>,
        includeAlreadySelected: Boolean = true
    ): List<JamLebihEmployeeEntry> {
        if (selectedTeam == null) return allEmployees

        if (isGbgTeam(selectedTeam)) {
            val gbgAndComponentTeams = allTeams.filter { team ->
                val idN = normalizeToken(team.timId)
                val nameN = normalizeToken(team.namaTim)
                idN.contains("ISN") || nameN.contains("ISN") ||
                    idN.contains("ZAE") || nameN.contains("ZAE") ||
                    idN.contains("GBG") || nameN.contains("GBG") ||
                    nameN.contains("GABUNG") ||
                    idN.contains("IHSAN") || nameN.contains("IHSAN") ||
                    idN.contains("ZAENAL") || nameN.contains("ZAENAL")
            }.ifEmpty { listOf(selectedTeam) }

            val matched = allEmployees.filter { emp ->
                val empTim = normalizeToken(emp.timId)
                val directTeamTokenMatch = empTim.contains("ISN") ||
                    empTim.contains("ZAE") ||
                    empTim.contains("GBG") ||
                    empTim.contains("IHSAN") ||
                    empTim.contains("ZAENAL") ||
                    empTim.contains("GABUNG")

                val anyComponentMatch = gbgAndComponentTeams.any { matchesSingleTeam(emp, it) }

                (includeAlreadySelected && emp.selected) || directTeamTokenMatch || anyComponentMatch
            }

            // Jika server tidak mengisi TimID atau Anggota, tampilkan semua karyawan agar Tim GBG tidak pernah kosong
            return if (matched.isNotEmpty()) matched else allEmployees
        }

        val matched = allEmployees.filter { emp ->
            (includeAlreadySelected && emp.selected) || matchesSingleTeam(emp, selectedTeam)
        }
        return if (matched.isNotEmpty()) matched else allEmployees
    }
}

object JamLebihTimeUtils {
    fun todayIso(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun formatDateIndo(isoDate: String): String {
        return try {
            val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = parser.parse(isoDate.trim()) ?: return isoDate
            SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(date)
        } catch (_: Exception) {
            isoDate
        }
    }

    /**
     * Membuat Nomor Berita Acara otomatis format: BA-YYYYMMDD-XXX
     * Menghindari bentrok dengan BA yang sudah tersimpan di lokal maupun spreadsheet.
     */
    fun generateAutoBaNumber(
        dateIso: String,
        existingBaIds: Collection<String>
    ): String {
        val cleanDate = dateIso.replace("-", "").take(8).let {
            if (it.length == 8 && it.all { c -> c.isDigit() }) it
            else SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        }
        val prefix = "BA-$cleanDate-"
        val existingSet = existingBaIds.map { it.trim().uppercase() }.toSet()
        var seq = 1
        while (seq <= 999) {
            val candidate = prefix + seq.toString().padStart(3, '0')
            if (!existingSet.contains(candidate.uppercase())) {
                return candidate
            }
            seq++
        }
        val suffix = (System.currentTimeMillis() % 1000).toString().padStart(3, '0')
        return "$prefix$suffix"
    }

    fun parseMinutesOfDay(hhMm: String): Int? {
        val cleaned = hhMm.trim().replace('.', ':')
        val parts = cleaned.split(":")
        if (parts.size < 2) return null
        val h = parts[0].trim().toIntOrNull() ?: return null
        val m = parts[1].trim().take(2).toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    fun calculateDurationMinutes(startTime: String, endTime: String): Int {
        val startMin = parseMinutesOfDay(startTime) ?: return 0
        val endMin = parseMinutesOfDay(endTime) ?: return 0
        return if (endMin >= startMin) {
            endMin - startMin
        } else {
            (24 * 60 - startMin) + endMin
        }
    }

    fun formatDurationLabel(totalMinutes: Int): String {
        if (totalMinutes <= 0) return "0 jam"
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return when {
            hours > 0 && mins > 0 -> "$hours jam $mins mnt"
            hours > 0 -> "$hours jam"
            else -> "$mins menit"
        }
    }

    fun formatDurationDecimal(totalMinutes: Int): String {
        if (totalMinutes <= 0) return "0"
        val decimal = ((totalMinutes / 60.0) * 100.0).roundToInt() / 100.0
        return if (decimal % 1.0 == 0.0) "${decimal.toInt()} jam" else "$decimal jam"
    }

    fun nowTimestampDisplay(): String {
        return SimpleDateFormat("dd/MM/yyyy HH:mm", Locale("id", "ID")).format(Calendar.getInstance().time)
    }
}
