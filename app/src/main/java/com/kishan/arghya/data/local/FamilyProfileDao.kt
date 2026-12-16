package com.kishan.arghya.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.kishan.arghya.data.model.FamilyProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyProfileDao {

    @Query("SELECT * FROM family_profiles ORDER BY id ASC")
    fun observeAll(): Flow<List<FamilyProfileEntity>>

    @Query("SELECT * FROM family_profiles ORDER BY id ASC")
    suspend fun getAllOnce(): List<FamilyProfileEntity>

    @Query("SELECT * FROM family_profiles WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): FamilyProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: FamilyProfileEntity): Long

    @Update
    suspend fun update(profile: FamilyProfileEntity)

    @Query("DELETE FROM family_profiles WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM family_profiles")
    suspend fun deleteAll()
}
