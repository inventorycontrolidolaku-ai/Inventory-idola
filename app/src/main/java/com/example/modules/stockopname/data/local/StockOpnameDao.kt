package com.example.modules.stockopname.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StockOpnameDao {
    @Query("SELECT * FROM stock_opname_records ORDER BY timestamp DESC")
    fun getAllRecordsFlow(): Flow<List<StockOpnameEntity>>

    @Query("SELECT * FROM stock_opname_records ORDER BY timestamp DESC")
    suspend fun getAllRecords(): List<StockOpnameEntity>

    @Query("SELECT * FROM stock_opname_records WHERE id = :id LIMIT 1")
    suspend fun getRecordById(id: String): StockOpnameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: StockOpnameEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<StockOpnameEntity>)

    @Update
    suspend fun updateRecord(record: StockOpnameEntity)

    @Delete
    suspend fun deleteRecord(record: StockOpnameEntity)

    @Query("DELETE FROM stock_opname_records WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM stock_opname_records WHERE id = :id OR id = :baseId OR id LIKE :baseId || '_%'")
    suspend fun deleteByIdOrBaseId(id: String, baseId: String)

    @Query("SELECT * FROM stock_opname_records WHERE isSynced = 0 ORDER BY timestamp DESC")
    suspend fun getUnsyncedRecords(): List<StockOpnameEntity>

    @Query("UPDATE stock_opname_records SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)

    @Query("DELETE FROM stock_opname_records WHERE isSynced = 1")
    suspend fun deleteAllSyncedRecords()
}
