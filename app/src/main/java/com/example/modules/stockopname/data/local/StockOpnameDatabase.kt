package com.example.modules.stockopname.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [StockOpnameEntity::class], version = 1, exportSchema = false)
abstract class StockOpnameDatabase : RoomDatabase() {
    abstract fun stockOpnameDao(): StockOpnameDao

    companion object {
        @Volatile
        private var INSTANCE: StockOpnameDatabase? = null

        fun getDatabase(context: Context): StockOpnameDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StockOpnameDatabase::class.java,
                    "stock_opname_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
