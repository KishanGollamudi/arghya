package com.kishan.arghya.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo

@Entity(tableName = "family_profiles")
data class FamilyProfileEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val relationLabel: String = "Self",
    val nameDevanagari: String,
    val nameIast: String,
    val suffixDevanagari: String = "",
    val suffixIast: String = "",
    val vedaShakhaDevanagari: String = "",
    val vedaShakhaIast: String = "",
    val gotraDevanagari: String = "",
    val gotraIast: String = "",
    val pravaraDevanagari: String = "",
    val pravaraIast: String = "",
    val janmaNakshatraDevanagari: String = "",
    val janmaNakshatraIast: String = "",
    val janmaNakshatraPada: Int = 0,
    val janmaRashiDevanagari: String = "",
    val janmaRashiIast: String = "",
    val janmaLagnaDevanagari: String = "",
    val janmaLagnaIast: String = "",
    val birthDateIso: String = "",
    val birthTime24: String = "",
    val birthPlaceName: String = "",
    @ColumnInfo(defaultValue = "0.0")
    val birthLatitude: Double = 0.0,
    @ColumnInfo(defaultValue = "0.0")
    val birthLongitude: Double = 0.0,
    @ColumnInfo(defaultValue = "''")
    val birthTimezoneId: String = ""
) {
    val displayTitle: String
        get() = listOf(nameIast.trim(), suffixIast.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .ifBlank { nameDevanagari.ifBlank { relationLabel } }

    fun applyOnto(base: UserProfile): UserProfile = base.copy(
        activeFamilyProfileId = id,
        relationLabel = relationLabel,
        nameDevanagari = nameDevanagari,
        nameIast = nameIast,
        suffixDevanagari = suffixDevanagari,
        suffixIast = suffixIast,
        vedaShakhaDevanagari = vedaShakhaDevanagari,
        vedaShakhaIast = vedaShakhaIast,
        gotraDevanagari = gotraDevanagari,
        gotraIast = gotraIast,
        pravaraDevanagari = pravaraDevanagari,
        pravaraIast = pravaraIast,
        janmaNakshatraDevanagari = janmaNakshatraDevanagari,
        janmaNakshatraIast = janmaNakshatraIast,
        janmaNakshatraPada = janmaNakshatraPada,
        janmaRashiDevanagari = janmaRashiDevanagari,
        janmaRashiIast = janmaRashiIast,
        janmaLagnaDevanagari = janmaLagnaDevanagari,
        janmaLagnaIast = janmaLagnaIast,
        birthDateIso = birthDateIso,
        birthTime24 = birthTime24,
        birthPlaceName = birthPlaceName,
        birthLatitude = birthLatitude,
        birthLongitude = birthLongitude,
        birthTimezoneId = birthTimezoneId
    )
}
