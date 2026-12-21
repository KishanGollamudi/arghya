package com.kishan.arghya.data.local

import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class FamilyProfileRepository(private val dao: FamilyProfileDao) {

    fun observeProfiles(): Flow<List<FamilyProfileEntity>> = dao.observeAll()

    suspend fun getAllOnce(): List<FamilyProfileEntity> = withContext(Dispatchers.IO) {
        dao.getAllOnce()
    }

    suspend fun getById(id: Long): FamilyProfileEntity? = withContext(Dispatchers.IO) {
        dao.getById(id)
    }

    suspend fun saveOrUpdate(profile: FamilyProfileEntity): Long = withContext(Dispatchers.IO) {
        if (profile.id > 0L) {
            dao.update(profile)
            profile.id
        } else {
            dao.insert(profile)
        }
    }

    suspend fun syncActiveProfile(userProfile: UserProfile): Long = withContext(Dispatchers.IO) {
        val existing = if (userProfile.activeFamilyProfileId > 0L) {
            dao.getById(userProfile.activeFamilyProfileId)
        } else {
            null
        }
        val entity = FamilyProfileEntity(
            id = existing?.id ?: 0L,
            relationLabel = userProfile.relationLabel.ifBlank { "Self" },
            nameDevanagari = userProfile.nameDevanagari,
            nameTelugu = userProfile.nameTelugu,
            nameIast = userProfile.nameIast,
            ageYears = userProfile.ageYears ?: -1,
            suffixDevanagari = userProfile.suffixDevanagari,
            suffixIast = userProfile.suffixIast,
            vedaCategory = userProfile.vedaCategory.ifBlank { UserProfile.DEFAULT_VEDA_CATEGORY },
            vedaShakhaDevanagari = userProfile.vedaShakhaDevanagari,
            vedaShakhaIast = userProfile.vedaShakhaIast,
            gotraDevanagari = userProfile.gotraDevanagari,
            gotraIast = userProfile.gotraIast,
            pravaraDevanagari = userProfile.pravaraDevanagari,
            pravaraIast = userProfile.pravaraIast,
            janmaNakshatraDevanagari = userProfile.janmaNakshatraDevanagari,
            janmaNakshatraIast = userProfile.janmaNakshatraIast,
            janmaNakshatraPada = userProfile.janmaNakshatraPada,
            janmaRashiDevanagari = userProfile.janmaRashiDevanagari,
            janmaRashiIast = userProfile.janmaRashiIast,
            janmaLagnaDevanagari = userProfile.janmaLagnaDevanagari,
            janmaLagnaIast = userProfile.janmaLagnaIast,
            birthDateIso = userProfile.birthDateIso,
            birthTime24 = userProfile.birthTime24,
            birthPlaceName = userProfile.birthPlaceName,
            birthLat = userProfile.birthLat,
            birthLng = userProfile.birthLng,
            birthTimezoneId = userProfile.birthTimezoneId
        )
        if (entity.id > 0L) {
            dao.update(entity)
            entity.id
        } else {
            dao.insert(entity)
        }
    }

    suspend fun deleteById(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteById(id)
    }

    suspend fun replaceAllFromBackup(profiles: List<FamilyProfileEntity>): List<Long> =
        withContext(Dispatchers.IO) {
            dao.deleteAll()
            profiles.map { dao.insert(it.copy(id = 0L)) }
        }
}
