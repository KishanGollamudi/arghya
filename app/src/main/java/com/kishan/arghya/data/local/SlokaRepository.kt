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
            val jsonText = context.assets.open("slokas.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val array = JSONArray(jsonText)

            if (dao.count() == 0) {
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
                            sortOrder = i,
                            isCustom = false
                        )
                    )
                }
                dao.insertAll(entities)
            } else {
                // Non-destructively insert any newly bundled entries (e.g., Yagnopavita mantras)
                // and upgrade bundled Suktas with Vedic Swaras while preserving bookmarks & custom slokas.
                val existingSlugs = dao.getAllOnce().map { it.slug }.toHashSet()
                val missingEntities = ArrayList<SlokaEntity>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val slug = obj.getString("id")
                    if (slug !in existingSlugs) {
                        missingEntities.add(
                            SlokaEntity(
                                slug = slug,
                                titleDevanagari = obj.getString("titleDevanagari"),
                                titleIast = obj.getString("titleIast"),
                                deity = obj.getString("deity"),
                                category = obj.getString("category"),
                                verseCount = obj.optInt("verseCount", 0),
                                contentDevanagari = obj.getString("contentDevanagari"),
                                contentIast = obj.getString("contentIast"),
                                isFavorite = obj.optBoolean("isDefaultFavorite", false),
                                sortOrder = i,
                                isCustom = false
                            )
                        )
                    }
                }
                if (missingEntities.isNotEmpty()) {
                    dao.insertAll(missingEntities)
                }

                val sriExisting = dao.getBySlugOnce("sri_suktam")
                val needsSwaraRefresh = sriExisting != null && !sriExisting.contentDevanagari.contains('\u0952')
                if (needsSwaraRefresh) {
                    for (i in 0 until array.length()) {
                        val obj = array.getJSONObject(i)
                        val slug = obj.getString("id")
                        if (slug == "sri_suktam" || slug == "purusha_suktam") {
                            dao.updateBundledContent(
                                slug = slug,
                                contentDev = obj.getString("contentDevanagari"),
                                contentIast = obj.getString("contentIast")
                            )
                        }
                    }
                }
            }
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

    suspend fun addCustomSloka(
        titleDevanagari: String,
        titleIast: String,
        category: String,
        deity: String,
        contentDevanagari: String,
        contentIast: String
    ): SlokaEntity = withContext(Dispatchers.IO) {
        val cleanTitleDev = titleDevanagari.trim()
        val cleanTitleIast = titleIast.trim().ifEmpty { cleanTitleDev }
        val cleanCategory = category.trim().ifEmpty { "Custom" }
        val cleanDeity = deity.trim().ifEmpty { "Personal" }
        val cleanContentDev = contentDevanagari.trim()
        val cleanContentIast = contentIast.trim().ifEmpty { cleanContentDev }
        val estimatedVerses = cleanContentDev
            .split(Regex("॥|\\n\\s*\\n"))
            .count { it.trim().isNotEmpty() }
            .coerceAtLeast(1)

        val slug = "custom_${System.currentTimeMillis()}"
        val nextSort = dao.maxSortOrder() + 1
        val entity = SlokaEntity(
            slug = slug,
            titleDevanagari = cleanTitleDev,
            titleIast = cleanTitleIast,
            deity = cleanDeity,
            category = cleanCategory,
            verseCount = estimatedVerses,
            contentDevanagari = cleanContentDev,
            contentIast = cleanContentIast,
            isFavorite = true,
            sortOrder = nextSort,
            isCustom = true
        )
        dao.insertOne(entity)
        entity
    }

    suspend fun getAllOnce(): List<SlokaEntity> = withContext(Dispatchers.IO) {
        dao.getAllOnce()
    }

    suspend fun upsertCustomSlokaFromBackup(sloka: SlokaEntity) = withContext(Dispatchers.IO) {
        val existing = dao.getBySlugOnce(sloka.slug)
        val sortOrder = existing?.sortOrder ?: (dao.maxSortOrder() + 1)
        dao.insertOne(
            sloka.copy(
                rowId = existing?.rowId ?: 0,
                sortOrder = sortOrder,
                isCustom = true
            )
        )
    }

    suspend fun applyFavoriteSlugsFromBackup(favoriteSlugs: Set<String>) = withContext(Dispatchers.IO) {
        val all = dao.getAllOnce()
        for (item in all) {
            val shouldBeFav = item.slug in favoriteSlugs
            if (item.isFavorite != shouldBeFav) {
                dao.setFavoriteBySlug(item.slug, shouldBeFav)
            }
        }
    }
}
