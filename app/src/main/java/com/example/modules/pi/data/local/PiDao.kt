package com.example.modules.pi.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PiDao {
    @Query("SELECT * FROM pi_documents ORDER BY updatedAt DESC")
    fun getAllDocuments(): Flow<List<PiEntity>>

    @Query("SELECT * FROM pi_documents WHERE idPi = :idPi LIMIT 1")
    suspend fun getDocumentById(idPi: String): PiEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDocument(doc: PiEntity)

    @Query("DELETE FROM pi_documents WHERE idPi = :idPi")
    suspend fun deleteDocument(idPi: String)

    @Query("SELECT * FROM pi_documents WHERE isSynced = 0 ORDER BY updatedAt DESC")
    suspend fun getUnsyncedDocuments(): List<PiEntity>

    @Query("UPDATE pi_documents SET isSynced = 1, updatedAt = :updatedAt WHERE idPi = :idPi")
    suspend fun markAsSynced(idPi: String, updatedAt: Long = System.currentTimeMillis())

    @Query("SELECT * FROM master_toko_pi ORDER BY namaToko ASC")
    fun getAllStores(): Flow<List<StoreEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStores(stores: List<StoreEntity>)

    @Query("DELETE FROM master_toko_pi")
    suspend fun clearStores()

    @Query("SELECT * FROM checklist_templates WHERE type = :type LIMIT 1")
    suspend fun getChecklistTemplate(type: String): ChecklistTemplateEntity?

    @Query("SELECT * FROM checklist_templates")
    fun getAllChecklistTemplates(): Flow<List<ChecklistTemplateEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveChecklistTemplate(template: ChecklistTemplateEntity)

    @Query("DELETE FROM checklist_templates WHERE type = :type")
    suspend fun deleteChecklistTemplate(type: String)
}
