package com.kishan.arghya.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.PrimaryKey

@Entity(tableName = "slokas")
data class SlokaEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "rowid")
    val rowId: Int = 0,
    val slug: String,
    val titleDevanagari: String,
    val titleIast: String,
    val deity: String,
    val category: String,
    val verseCount: Int,
    val contentDevanagari: String,
    val contentIast: String,
    val isFavorite: Boolean,
    val sortOrder: Int,
    val isCustom: Boolean = false
)

@Fts4(contentEntity = SlokaEntity::class)
@Entity(tableName = "slokas_fts")
data class SlokaFtsEntity(
    val titleDevanagari: String,
    val titleIast: String,
    val deity: String,
    val category: String,
    val contentDevanagari: String,
    val contentIast: String
)
