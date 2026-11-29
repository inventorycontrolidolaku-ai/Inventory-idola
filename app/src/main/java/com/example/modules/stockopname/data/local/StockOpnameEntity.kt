package com.example.modules.stockopname.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.modules.stockopname.data.model.StockOpname

@Entity(tableName = "stock_opname_records")
data class StockOpnameEntity(
    @PrimaryKey
    val id: String,
    val tanggal: String,
    val toko: String,
    val timToko: String,
    val timIC: String,
    val spvArea: String,
    val keteranganSpv: String,
    val stokSistem: Long,
    val stokHitung: Long,
    val selisih: Long,
    val checklistJson: String,
    val lainnyaJson: String,
    val usulanJson: String,
    val timestamp: String,
    val isSynced: Boolean = true
) {
    fun toDomain(): StockOpname {
        val clList = try {
            if (checklistJson.isBlank()) List(11) { "" }
            else checklistJson.split("###")
        } catch (_: Exception) {
            List(11) { "" }
        }
        val paddedCl = if (clList.size < 11) {
            clList + List(11 - clList.size) { "" }
        } else clList

        val lainnyaList = if (lainnyaJson.isBlank()) emptyList() else lainnyaJson.split(" | ")
        val usulanList = if (usulanJson.isBlank()) listOf("") else usulanJson.split(" | ")

        return StockOpname(
            id = id,
            tanggal = tanggal,
            toko = toko,
            timToko = timToko,
            timIC = timIC,
            spvArea = spvArea,
            keteranganSpv = keteranganSpv,
            stokSistem = stokSistem,
            stokHitung = stokHitung,
            selisih = selisih,
            checklist = paddedCl,
            lainnya = lainnyaList,
            usulan = if (usulanList.isEmpty()) listOf("") else usulanList,
            timestamp = timestamp,
            isSynced = isSynced
        )
    }

    companion object {
        fun fromDomain(domain: StockOpname, isSynced: Boolean = true): StockOpnameEntity {
            return StockOpnameEntity(
                id = domain.id,
                tanggal = domain.tanggal,
                toko = domain.toko,
                timToko = domain.timToko,
                timIC = domain.timIC,
                spvArea = domain.spvArea,
                keteranganSpv = domain.keteranganSpv,
                stokSistem = domain.stokSistem,
                stokHitung = domain.stokHitung,
                selisih = domain.selisih,
                checklistJson = domain.checklist.joinToString("###"),
                lainnyaJson = domain.lainnya.filter { it.isNotBlank() }.joinToString(" | "),
                usulanJson = domain.usulan.filter { it.isNotBlank() }.joinToString(" | "),
                timestamp = domain.timestamp,
                isSynced = isSynced
            )
        }
    }
}
