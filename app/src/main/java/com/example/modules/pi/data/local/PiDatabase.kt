package com.example.modules.pi.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [PiEntity::class, StoreEntity::class, ChecklistTemplateEntity::class], version = 2, exportSchema = false)
abstract class PiDatabase : RoomDatabase() {
    abstract fun piDao(): PiDao

    companion object {
        @Volatile
        private var INSTANCE: PiDatabase? = null

        fun getInstance(context: Context): PiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PiDatabase::class.java,
                    "physical_inventory.db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
