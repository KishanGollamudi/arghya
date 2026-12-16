package com.kishan.arghya.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kishan.arghya.data.model.SlokaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SlokaDao {

    @Query("SELECT * FROM slokas ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<SlokaEntity>>

    @Query("SELECT * FROM slokas WHERE isFavorite = 1 ORDER BY sortOrder ASC")
    fun observeFavorites(): Flow<List<SlokaEntity>>

    @Query(
        """
        SELECT slokas.* FROM slokas
        JOIN slokas_fts ON slokas.rowid = slokas_fts.rowid
        WHERE slokas_fts MATCH :ftsQuery
        ORDER BY slokas.sortOrder ASC
        """
    )
    fun searchFtsAll(ftsQuery: String): Flow<List<SlokaEntity>>

    @Query(
        """
        SELECT slokas.* FROM slokas
        JOIN slokas_fts ON slokas.rowid = slokas_fts.rowid
        WHERE slokas_fts MATCH :ftsQuery AND slokas.isFavorite = 1
        ORDER BY slokas.sortOrder ASC
        """
    )
    fun searchFtsFavorites(ftsQuery: String): Flow<List<SlokaEntity>>

    @Query(
        """
        SELECT * FROM slokas
        WHERE (titleDevanagari LIKE '%' || :query || '%'
            OR titleIast LIKE '%' || :query || '%'
            OR deity LIKE '%' || :query || '%'
            OR category LIKE '%' || :query || '%'
            OR contentDevanagari LIKE '%' || :query || '%'
            OR contentIast LIKE '%' || :query || '%')
        ORDER BY sortOrder ASC
        """
    )
    fun searchSubstringAll(query: String): Flow<List<SlokaEntity>>

    @Query(
        """
        SELECT * FROM slokas
        WHERE isFavorite = 1
          AND (titleDevanagari LIKE '%' || :query || '%'
            OR titleIast LIKE '%' || :query || '%'
            OR deity LIKE '%' || :query || '%'
            OR category LIKE '%' || :query || '%'
            OR contentDevanagari LIKE '%' || :query || '%'
            OR contentIast LIKE '%' || :query || '%')
        ORDER BY sortOrder ASC
        """
    )
    fun searchSubstringFavorites(query: String): Flow<List<SlokaEntity>>

    @Query("SELECT * FROM slokas WHERE slug = :slug LIMIT 1")
    fun observeBySlug(slug: String): Flow<SlokaEntity?>

    @Query("UPDATE slokas SET isFavorite = NOT isFavorite WHERE slug = :slug")
    suspend fun toggleFavorite(slug: String)

    @Query("SELECT COUNT(*) FROM slokas")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(slokas: List<SlokaEntity>)
}
