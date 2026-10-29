package com.example.modules.piglobal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "monitoring_records")
data class MonitoringRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tanggal: String,
    val tanggalTxt: String,
    val idToko: String,
    val location: String,
    val kategori: String,
    val sistem: Long,
    val fisik: Long,
    val selisih: Long,
    val pic: String,
    val status: String = "PENDING", // PENDING or SYNCED
    val remoteNo: Long = 0, // No row in Google Sheets
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "identifikasi_records")
data class IdentifikasiRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: String,
    val tim: String,
    val pic: String,
    val toko: String,
    val sumber: String,
    val sku: String,
    val nama: String,
    val qtySistem: Long,
    val qtyFisik: Long,
    val selisih: Long,
    val hargaSatuan: Long,
    val selisihRp: Long,
    val kriteria: String,
    val keterangan: String,
    val status: String = "LOCAL", // LOCAL or SYNCED
    val remoteRow: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "store_items")
data class StoreItem(
    @PrimaryKey val id: String,
    val nama: String,
    val spv: String = "",
    val region: String = "",
    val status: String = "AKTIF"
)

@Entity(
    tableName = "sku_master_items",
    indices = [
        androidx.room.Index(value = ["sku"]),
        androidx.room.Index(value = ["nama"])
    ]
)
data class SkuMasterItem(
    @PrimaryKey val sku: String,
    val nama: String,
    val harga: Long = 0
)

@Entity(tableName = "app_configs")
data class AppConfig(
    @PrimaryKey val key: String,
    val value: String
)
