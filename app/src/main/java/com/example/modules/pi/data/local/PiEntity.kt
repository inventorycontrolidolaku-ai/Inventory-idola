package com.example.modules.pi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pi_documents")
data class PiEntity(
    @PrimaryKey val idPi: String,
    val namaToko: String,
    val tglPi: String,
    val tglPiDisplay: String,
    val perStart: String,
    val perEnd: String,
    val periodeDisplay: String,
    val groupPi: String,
    val stokSistem: Long,
    val stokFisik: Long,
    val omset: Long,
    val btk: Long,
    val selisih: Long,
    val adjustment: Long, // stores Total PBH / Reward
    val pctSebelum: String,
    val pctSaat: String,
    val catatan: String,
    val kotaTanggal: String,
    val repNamaToko: String,
    val repStokSystem: String,
    val repStokDisplay: String,
    val repStokBuffer: String,
    val repPersenBuffer: String,
    val checklistSebelumJson: String,
    val checklistSaatJson: String,
    val buffer1Base64: String,
    val buffer2Base64: String,
    val display1Base64: String,
    val display2Base64: String,
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "master_toko_pi")
data class StoreEntity(
    @PrimaryKey val namaToko: String,
    val kodeToko: String? = null
)

@Entity(tableName = "checklist_templates")
data class ChecklistTemplateEntity(
    @PrimaryKey val type: String, // "sebelum" or "saat"
    val jsonContent: String,
    val updatedAt: Long = System.currentTimeMillis()
)
