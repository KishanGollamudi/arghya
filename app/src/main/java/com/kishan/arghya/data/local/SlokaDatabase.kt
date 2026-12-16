package com.kishan.arghya.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.SlokaEntity
import com.kishan.arghya.data.model.SlokaFtsEntity

@Database(
    entities = [SlokaEntity::class, SlokaFtsEntity::class, FamilyProfileEntity::class],
    version = 3,
    exportSchema = false
)
abstract class SlokaDatabase : RoomDatabase() {
    abstract fun slokaDao(): SlokaDao
    abstract fun familyProfileDao(): FamilyProfileDao

    companion object {
        @Volatile
        private var INSTANCE: SlokaDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE slokas ADD COLUMN isCustom INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `family_profiles` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `relationLabel` TEXT NOT NULL,
                        `nameDevanagari` TEXT NOT NULL,
                        `nameIast` TEXT NOT NULL,
                        `suffixDevanagari` TEXT NOT NULL,
                        `suffixIast` TEXT NOT NULL,
                        `vedaShakhaDevanagari` TEXT NOT NULL,
                        `vedaShakhaIast` TEXT NOT NULL,
                        `gotraDevanagari` TEXT NOT NULL,
                        `gotraIast` TEXT NOT NULL,
                        `pravaraDevanagari` TEXT NOT NULL,
                        `pravaraIast` TEXT NOT NULL,
                        `janmaNakshatraDevanagari` TEXT NOT NULL,
                        `janmaNakshatraIast` TEXT NOT NULL,
                        `janmaNakshatraPada` INTEGER NOT NULL,
                        `janmaRashiDevanagari` TEXT NOT NULL,
                        `janmaRashiIast` TEXT NOT NULL,
                        `janmaLagnaDevanagari` TEXT NOT NULL,
                        `janmaLagnaIast` TEXT NOT NULL,
                        `birthDateIso` TEXT NOT NULL,
                        `birthTime24` TEXT NOT NULL,
                        `birthPlaceName` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): SlokaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SlokaDatabase::class.java,
                    "arghya_slokas.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
