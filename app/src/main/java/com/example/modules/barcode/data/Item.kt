package com.example.modules.barcode.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "items",
    indices = [
        Index(value = ["sku"], unique = true),
        Index(value = ["barcode"]),
        Index(value = ["name"])
    ]
)
data class Item(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sku: String,
    val barcode: String = "",
    val name: String,
    val price: Double,
    val category: String = "Umum",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val effectiveBarcode: String
        get() = if (barcode.isNotBlank()) barcode.trim() else sku.trim()
}
