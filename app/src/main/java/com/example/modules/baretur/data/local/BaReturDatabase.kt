package com.example.modules.baretur.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "master_barang_retur")
data class MasterBarangEntity(
    @PrimaryKey val sku: String,
    val barcode: String = "",
    val nama: String,
    val harga: Long,
    val imageLink: String = "",
    val kategori: String = "",
    val subkategori: String = ""
)

@Entity(tableName = "master_toko_retur")
data class MasterTokoEntity(
    @PrimaryKey val nama: String,
    val kode: String
)

@Entity(tableName = "ba_retur_draft")
data class BaDraftEntity(
    @PrimaryKey val id: Int = 1,
    val nomor: String,
    val tanggal: String,
    val toko: String,
    val kodeToko: String,
    val pic: String,
    val barangJson: String,
    val batas: String,
    val picRetur: String,
    val realisasi: String,
    val bukti: String,
    val status: String,
    val catatan: String,
    val dibuatDi: String,
    val tanggalBuat: String,
    val signerIc: String = "",
    val signerPic: String = "",
    val signerSaksi: String = ""
)

@Entity(tableName = "ba_retur_history")
data class BaHistoryEntity(
    @PrimaryKey val nomor: String,
    val tanggal: String,
    val toko: String,
    val totalQty: Int,
    val totalNilai: Long,
    val status: String,
    val realisasi: String,
    val bukti: String,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Dao
interface MasterBarangDao {
    @Query("SELECT * FROM master_barang_retur ORDER BY nama ASC")
    fun getAll(): Flow<List<MasterBarangEntity>>

    @Query("SELECT * FROM master_barang_retur WHERE sku = :sku LIMIT 1")
    suspend fun getBySku(sku: String): MasterBarangEntity?

    @Query("SELECT * FROM master_barang_retur WHERE barcode = :barcode LIMIT 1")
    suspend fun getByBarcode(barcode: String): MasterBarangEntity?

    @Query("SELECT * FROM master_barang_retur WHERE sku LIKE '%' || :query || '%' OR barcode LIKE '%' || :query || '%' OR nama LIKE '%' || :query || '%' LIMIT 100")
    suspend fun search(query: String): List<MasterBarangEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MasterBarangEntity>)

    @Query("DELETE FROM master_barang_retur")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM master_barang_retur")
    suspend fun getCount(): Int
}

@Dao
interface MasterTokoDao {
    @Query("SELECT * FROM master_toko_retur ORDER BY nama ASC")
    fun getAll(): Flow<List<MasterTokoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<MasterTokoEntity>)

    @Query("DELETE FROM master_toko_retur")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM master_toko_retur")
    suspend fun getCount(): Int
}

@Dao
interface BaDraftDao {
    @Query("SELECT * FROM ba_retur_draft WHERE id = 1 LIMIT 1")
    fun getDraft(): Flow<BaDraftEntity?>

    @Query("SELECT * FROM ba_retur_draft WHERE id = 1 LIMIT 1")
    suspend fun getDraftOnce(): BaDraftEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: BaDraftEntity)

    @Query("DELETE FROM ba_retur_draft WHERE id = 1")
    suspend fun clearDraft()
}

@Dao
interface BaHistoryDao {
    @Query("SELECT * FROM ba_retur_history ORDER BY lastUpdated DESC")
    fun getAll(): Flow<List<BaHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<BaHistoryEntity>)

    @Query("DELETE FROM ba_retur_history")
    suspend fun deleteAll()
}

@Database(
    entities = [
        MasterBarangEntity::class,
        MasterTokoEntity::class,
        BaDraftEntity::class,
        BaHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BaReturDatabase : RoomDatabase() {
    abstract fun masterBarangDao(): MasterBarangDao
    abstract fun masterTokoDao(): MasterTokoDao
    abstract fun baDraftDao(): BaDraftDao
    abstract fun baHistoryDao(): BaHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: BaReturDatabase? = null

        fun getInstance(context: Context): BaReturDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BaReturDatabase::class.java,
                    "ba_retur_database.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
