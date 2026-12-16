package com.kishan.arghya.data.local

import android.content.Context
import com.kishan.arghya.data.model.SlokaEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

class SlokaRepository(
    private val context: Context,
    private val dao: SlokaDao
) {
    private val seedMutex = Mutex()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            if (dao.count() > 0) return@withLock
            val jsonText = context.assets.open("slokas.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val array = JSONArray(jsonText)
            val entities = ArrayList<SlokaEntity>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                entities.add(
                    SlokaEntity(
                        slug = obj.getString("id"),
                        titleDevanagari = obj.getString("titleDevanagari"),
                        titleIast = obj.getString("titleIast"),
                        deity = obj.getString("deity"),
                        category = obj.getString("category"),
                        verseCount = obj.optInt("verseCount", 0),
                        contentDevanagari = obj.getString("contentDevanagari"),
                        contentIast = obj.getString("contentIast"),
                        isFavorite = obj.optBoolean("isDefaultFavorite", false),
                        sortOrder = i
                    )
                )
            }
            dao.insertAll(entities)
        }
    }

    fun observeSlokas(query: String, onlyFavorites: Boolean): Flow<List<SlokaEntity>> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return if (onlyFavorites) dao.observeFavorites() else dao.observeAll()
        }

        // Pure ASCII tokens use SQLite FTS4 prefix MATCH for instant full-text indexing;
        // Devanagari or diacritic queries use substring LIKE so combining matras match cleanly.
        val isPureAscii = trimmed.all { it.code < 128 }
        return if (isPureAscii) {
            val sanitizedTokens = trimmed
                .replace(Regex("[^A-Za-z0-9\\s]"), " ")
                .trim()
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
            if (sanitizedTokens.isEmpty()) {
                if (onlyFavorites) dao.observeFavorites() else dao.observeAll()
            } else {
                val ftsQuery = sanitizedTokens.joinToString(" ") { "$it*" }
                if (onlyFavorites) dao.searchFtsFavorites(ftsQuery) else dao.searchFtsAll(ftsQuery)
            }
        } else {
            if (onlyFavorites) dao.searchSubstringFavorites(trimmed) else dao.searchSubstringAll(trimmed)
        }
    }

    fun observeBySlug(slug: String): Flow<SlokaEntity?> = dao.observeBySlug(slug)

    suspend fun toggleFavorite(slug: String) = dao.toggleFavorite(slug)
}
