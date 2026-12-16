package com.kishan.arghya.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.kishan.arghya.data.model.SlokaEntity
import com.kishan.arghya.data.model.SlokaFtsEntity

@Database(
    entities = [SlokaEntity::class, SlokaFtsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SlokaDatabase : RoomDatabase() {
    abstract fun slokaDao(): SlokaDao

    companion object {
        @Volatile
        private var INSTANCE: SlokaDatabase? = null

        fun getInstance(context: Context): SlokaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SlokaDatabase::class.java,
                    "arghya_slokas.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
