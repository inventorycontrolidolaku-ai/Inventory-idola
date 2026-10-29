package com.example.modules.piglobal.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.modules.piglobal.data.model.AppConfig
import com.example.modules.piglobal.data.model.IdentifikasiRecord
import com.example.modules.piglobal.data.model.MonitoringRecord
import com.example.modules.piglobal.data.model.SkuMasterItem
import com.example.modules.piglobal.data.model.StoreItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        MonitoringRecord::class,
        IdentifikasiRecord::class,
        StoreItem::class,
        SkuMasterItem::class,
        AppConfig::class
    ],
    version = 4,
    exportSchema = false
)
abstract class PiGlobalDatabase : RoomDatabase() {
    abstract fun monitoringDao(): MonitoringDao
    abstract fun identifikasiDao(): IdentifikasiDao
    abstract fun masterDao(): MasterDao

    companion object {
        @Volatile
        private var INSTANCE: PiGlobalDatabase? = null

        fun getDatabase(context: Context): PiGlobalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PiGlobalDatabase::class.java,
                    "pi_global_database"
                )
                    .addCallback(DatabaseCallback())
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateInitialData(database)
                }
            }
        }

        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    val masterDao = database.masterDao()
                    masterDao.deleteDummyStores()
                    masterDao.deleteDummySkus()
                    if (masterDao.getStoreCount() == 0) {
                        masterDao.insertStores(com.example.modules.piglobal.util.PiGlobalConstants.DEFAULT_STORES)
                    }
                    if (masterDao.getSkuCount() == 0) {
                        masterDao.insertSkus(com.example.modules.piglobal.util.PiGlobalConstants.DEFAULT_REAL_SKUS)
                    }
                }
            }
        }

        private suspend fun populateInitialData(db: PiGlobalDatabase) {
            val masterDao = db.masterDao()
            // Clean dummy data
            masterDao.deleteDummyStores()
            masterDao.deleteDummySkus()

            // Pre-seed bundled local store and real sku data for fast offline execution
            masterDao.insertStores(com.example.modules.piglobal.util.PiGlobalConstants.DEFAULT_STORES)
            masterDao.insertSkus(com.example.modules.piglobal.util.PiGlobalConstants.DEFAULT_REAL_SKUS)

            // Default configurations
            masterDao.setConfig(
                AppConfig(
                    "monitoring_api_url",
                    "https://script.google.com/macros/s/AKfycbyMSf3MB5_3F_OTDaOhQfi-ghVBrboJodJTAnF92EQOejerQ_iSBrUgrdPtUzvL2Y5aeQ/exec"
                )
            )
            masterDao.setConfig(
                AppConfig(
                    "identifikasi_api_url",
                    "https://script.google.com/macros/s/AKfycbz4fbxDeQ4xezFsRKwhIAJEgik4VXP7jfM9aXNU_F5mPyNAzd94RTpbJEJy1HsjJwX0yQ/exec"
                )
            )
        }
    }
}
