package com.example.modules.barcode.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items ORDER BY name ASC")
    fun getAllItems(): Flow<List<Item>>

    @Query(
        """
        SELECT * FROM items 
        WHERE sku LIKE '%' || :query || '%' 
           OR barcode LIKE '%' || :query || '%' 
           OR name LIKE '%' || :query || '%' 
           OR category LIKE '%' || :query || '%' 
        ORDER BY
            CASE 
              WHEN barcode = :query THEN 0
              WHEN sku = :query THEN 1
              WHEN barcode LIKE :query || '%' THEN 2
              WHEN sku LIKE :query || '%' THEN 3
              WHEN name LIKE :query || '%' THEN 4
              ELSE 5
            END,
            name ASC
        """
    )
    fun searchItems(query: String): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE sku = :sku LIMIT 1")
    suspend fun getItemBySku(sku: String): Item?

    @Query("SELECT * FROM items WHERE barcode = :barcode LIMIT 1")
    suspend fun getItemByBarcode(barcode: String): Item?

    @Query("SELECT * FROM items WHERE barcode = :code OR sku = :code LIMIT 1")
    suspend fun getItemByBarcodeOrSku(code: String): Item?

    @Query("SELECT * FROM items WHERE id = :id LIMIT 1")
    suspend fun getItemById(id: Long): Item?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: Item): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItems(items: List<Item>): List<Long>

    @Update
    suspend fun updateItem(item: Item)

    @Delete
    suspend fun deleteItem(item: Item)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun deleteItemById(id: Long)

    @Query("DELETE FROM items")
    suspend fun deleteAllItems()

    @Query("SELECT COUNT(*) FROM items")
    suspend fun getItemCount(): Int

    @Query("SELECT COUNT(*) FROM items WHERE barcode != ''")
    suspend fun getItemsWithBarcodeCount(): Int
}
