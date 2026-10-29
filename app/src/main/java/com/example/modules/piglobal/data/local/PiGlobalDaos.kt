package com.example.modules.piglobal.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.modules.piglobal.data.model.AppConfig
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.data.model.MonitoringRecord
import com.example.modules.piglobal.data.model.SkuMasterItem
import com.example.modules.piglobal.data.model.StoreItem
import kotlinx.coroutines.flow.Flow

@Dao
interface MonitoringDao {
    @Query("SELECT * FROM monitoring_records ORDER BY id DESC")
    fun getAllFlow(): Flow<List<MonitoringRecord>>

    @Query("SELECT * FROM monitoring_records WHERE status = 'PENDING' ORDER BY id ASC")
    fun getPendingFlow(): Flow<List<MonitoringRecord>>

    @Query("SELECT * FROM monitoring_records WHERE status = 'SYNCED' ORDER BY id DESC")
    fun getSyncedHistoryFlow(): Flow<List<MonitoringRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: MonitoringRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<MonitoringRecord>): List<Long>

    @Update
    suspend fun update(record: MonitoringRecord)

    @Query("UPDATE monitoring_records SET status = 'SYNCED' WHERE id IN (:ids)")
    suspend fun markAsSynced(ids: List<Long>)

    @Query("SELECT * FROM monitoring_records WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MonitoringRecord?

    @Query("DELETE FROM monitoring_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM monitoring_records WHERE status = 'PENDING'")
    suspend fun clearPending()

    @Query("DELETE FROM monitoring_records")
    suspend fun clearAll()
}

@Dao
interface IdentifikasiDao {
    @Query("SELECT * FROM identifikasi_records ORDER BY id DESC")
    fun getAllFlow(): Flow<List<IdentifikasiRecord>>

    @Query("SELECT * FROM identifikasi_records ORDER BY id DESC LIMIT :limit")
    fun getRecentFlow(limit: Int = 5): Flow<List<IdentifikasiRecord>>

    @Query("SELECT * FROM identifikasi_records WHERE status = 'LOCAL'")
    suspend fun getLocalRecords(): List<IdentifikasiRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: IdentifikasiRecord): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<IdentifikasiRecord>): List<Long>

    @Update
    suspend fun update(record: IdentifikasiRecord)

    @Query("UPDATE identifikasi_records SET status = 'SYNCED', remoteRow = :remoteRow WHERE id = :id")
    suspend fun markAsSynced(id: Long, remoteRow: Int)

    @Query("DELETE FROM identifikasi_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM identifikasi_records WHERE status = 'SYNCED'")
    suspend fun clearSyncedOnly()

    @Query("DELETE FROM identifikasi_records")
    suspend fun clearAll()
}

@Dao
interface MasterDao {
    @Query("SELECT * FROM store_items ORDER BY nama ASC")
    fun getAllStoresFlow(): Flow<List<StoreItem>>

    @Query("DELETE FROM store_items")
    suspend fun clearStores()

    @Query("DELETE FROM store_items WHERE id LIKE 'TKO0%' OR id LIKE 'TKO1%'")
    suspend fun deleteDummyStores()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStores(stores: List<StoreItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStore(store: StoreItem)

    @Query("SELECT COUNT(*) FROM store_items")
    suspend fun getStoreCount(): Int

    @Query("SELECT * FROM store_items ORDER BY nama ASC")
    suspend fun getAllStoresList(): List<StoreItem>

    @Query("SELECT * FROM sku_master_items ORDER BY sku ASC")
    fun getAllSkusFlow(): Flow<List<SkuMasterItem>>

    @Query("SELECT COUNT(*) FROM sku_master_items")
    suspend fun getSkuCount(): Int

    @Query("""
        SELECT * FROM sku_master_items 
        WHERE sku LIKE :query || '%' 
           OR sku LIKE '%' || :query || '%' 
           OR nama LIKE '%' || :query || '%' 
        ORDER BY 
           CASE 
             WHEN sku LIKE :query || '%' THEN 1 
             WHEN nama LIKE :query || '%' THEN 2 
             ELSE 3 
           END, sku ASC 
        LIMIT 35
    """)
    suspend fun searchSkus(query: String): List<SkuMasterItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSkus(skus: List<SkuMasterItem>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSku(sku: SkuMasterItem)

    @Query("DELETE FROM sku_master_items WHERE sku LIKE 'SKU-010%' OR sku LIKE 'SKU-BD%' OR sku LIKE 'sku-010%' OR sku LIKE 'SKU-0%'")
    suspend fun deleteDummySkus()

    @Query("SELECT * FROM sku_master_items ORDER BY sku ASC")
    suspend fun getAllSkusList(): List<SkuMasterItem>

    @Query("DELETE FROM sku_master_items")
    suspend fun clearSkus()

    @Query("SELECT value FROM app_configs WHERE `key` = :key LIMIT 1")
    suspend fun getConfig(key: String): String?

    @Query("SELECT * FROM app_configs")
    fun getAllConfigsFlow(): Flow<List<AppConfig>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setConfig(config: AppConfig)
}
