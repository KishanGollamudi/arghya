package com.kishan.arghya.data.local

import android.content.Context
import android.net.Uri
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.CityKshetraDirectory
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.SlokaEntity
import com.kishan.arghya.data.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class BackupRestoreSummary(
    val restoredProfile: UserProfile,
    val familyProfileCount: Int,
    val bookmarkCount: Int,
    val customSlokaCount: Int
)

/**
 * Lightweight, R8-safe JSON backup and restore manager using Android's Storage Access Framework (SAF).
 * Exports and restores all saved family profiles, app preferences, bookmarked "My Slokas", and custom slokas.
 */
object BackupManager {

    private const val BACKUP_SCHEMA_VERSION = 2

    suspend fun exportToUri(
        context: Context,
        uri: Uri,
        profileStore: UserProfileStore,
        familyProfileRepository: FamilyProfileRepository,
        slokaRepository: SlokaRepository
    ): BackupRestoreSummary = withContext(Dispatchers.IO) {
        val profile = profileStore.profileFlow.first()
        val familyProfiles = familyProfileRepository.getAllOnce()
        val allSlokas = slokaRepository.getAllOnce()
        val json = serializeBackupJson(profile, familyProfiles, allSlokas)

        context.contentResolver.openOutputStream(uri)?.use { out ->
            out.bufferedWriter(Charsets.UTF_8).use { writer ->
                writer.write(json)
            }
        } ?: error("Unable to open destination file for writing")

        BackupRestoreSummary(
            restoredProfile = profile,
            familyProfileCount = familyProfiles.size.coerceAtLeast(1),
            bookmarkCount = allSlokas.count { it.isFavorite },
            customSlokaCount = allSlokas.count { it.isCustom }
        )
    }

    suspend fun importFromUri(
        context: Context,
        uri: Uri,
        profileStore: UserProfileStore,
        familyProfileRepository: FamilyProfileRepository,
        slokaRepository: SlokaRepository
    ): BackupRestoreSummary = withContext(Dispatchers.IO) {
        val rawJson = context.contentResolver.openInputStream(uri)?.use { input ->
            input.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } ?: error("Unable to read selected backup file")

        val parsed = deserializeBackupJson(rawJson)

        val finalProfile = if (parsed.familyProfiles.isNotEmpty()) {
            val insertedIds = familyProfileRepository.replaceAllFromBackup(parsed.familyProfiles)
            val firstId = insertedIds.firstOrNull() ?: 0L
            parsed.profile.copy(
                activeFamilyProfileId = firstId,
                isOnboardingCompleted = true
            )
        } else {
            val syncedId = familyProfileRepository.syncActiveProfile(parsed.profile)
            parsed.profile.copy(
                activeFamilyProfileId = syncedId,
                isOnboardingCompleted = true
            )
        }

        profileStore.saveProfile(finalProfile)
        slokaRepository.ensureSeeded()
        parsed.customSlokas.forEach { custom ->
            slokaRepository.upsertCustomSlokaFromBackup(custom)
        }
        slokaRepository.applyFavoriteSlugsFromBackup(parsed.favoriteSlugs)

        BackupRestoreSummary(
            restoredProfile = finalProfile,
            familyProfileCount = parsed.familyProfiles.size.coerceAtLeast(1),
            bookmarkCount = parsed.favoriteSlugs.size,
            customSlokaCount = parsed.customSlokas.size
        )
    }

    internal data class ParsedBackupPayload(
        val profile: UserProfile,
        val familyProfiles: List<FamilyProfileEntity>,
        val favoriteSlugs: Set<String>,
        val customSlokas: List<SlokaEntity>
    )

    internal fun serializeBackupJson(
        profile: UserProfile,
        familyProfiles: List<FamilyProfileEntity>,
        allSlokas: List<SlokaEntity>
    ): String {
        val root = JSONObject()
        root.put("app", "Arghya")
        root.put("schemaVersion", BACKUP_SCHEMA_VERSION)
        root.put("exportedAtEpochMillis", System.currentTimeMillis())

        val profileObj = JSONObject().apply {
            put("relationLabel", profile.relationLabel)
            put("nameDevanagari", profile.nameDevanagari)
            put("nameTelugu", profile.nameTelugu)
            put("nameIast", profile.nameIast)
            put("ageYears", profile.ageYears ?: -1)
            put("suffixDevanagari", profile.suffixDevanagari)
            put("suffixIast", profile.suffixIast)
            put("vedaCategory", profile.vedaCategory)
            put("vedaShakhaDevanagari", profile.vedaShakhaDevanagari)
            put("vedaShakhaIast", profile.vedaShakhaIast)
            put("gotraDevanagari", profile.gotraDevanagari)
            put("gotraIast", profile.gotraIast)
            put("pravaraDevanagari", profile.pravaraDevanagari)
            put("pravaraIast", profile.pravaraIast)
            put("janmaNakshatraDevanagari", profile.janmaNakshatraDevanagari)
            put("janmaNakshatraIast", profile.janmaNakshatraIast)
            put("janmaNakshatraPada", profile.janmaNakshatraPada)
            put("janmaRashiDevanagari", profile.janmaRashiDevanagari)
            put("janmaRashiIast", profile.janmaRashiIast)
            put("janmaLagnaDevanagari", profile.janmaLagnaDevanagari)
            put("janmaLagnaIast", profile.janmaLagnaIast)
            put("birthDateIso", profile.birthDateIso)
            put("birthTime24", profile.birthTime24)
            put("birthPlaceName", profile.birthPlaceName)
            put("birthLat", profile.birthLat)
            put("birthLng", profile.birthLng)
            put("birthTimezoneId", profile.birthTimezoneId)
            put("themeMode", profile.themeMode.key)
            put("amoledTrueBlack", profile.amoledTrueBlack)
            put("swaraColorCodingEnabled", profile.swaraColorCodingEnabled)
            put("scriptMode", profile.scriptMode.key)
            put("preferredLanguageCode", profile.preferredLanguageCode)
            put("showBilingualSideBySide", profile.showBilingualSideBySide)
            put("yagnopavitaThreadMode", profile.yagnopavitaThreadMode)
            put("practicedMudraIds", JSONArray(profile.practicedMudraIds.toList()))
            put("locationMode", profile.locationMode.key)
            put("selectedCityId", profile.selectedCityId)
            put("readerFontSizeSp", profile.readerFontSizeSp.toDouble())
            put("sandhyaRemindersEnabled", profile.sandhyaRemindersEnabled)
            put("sandhyaLeadMinutes", profile.sandhyaLeadMinutes)
            put("brahmaMuhurtaEnabled", profile.brahmaMuhurtaEnabled)
            put("brahmaMuhurtaLeadMinutes", profile.brahmaMuhurtaLeadMinutes)
            put("abhijitMuhurtaEnabled", profile.abhijitMuhurtaEnabled)
            put("abhijitLeadMinutes", profile.abhijitLeadMinutes)
            put("rahuKaalEnabled", profile.rahuKaalEnabled)
            put("rahuKaalLeadMinutes", profile.rahuKaalLeadMinutes)
            put("vrataAlertsEnabled", profile.vrataAlertsEnabled)
            put("vrataEveningAlertEnabled", profile.vrataEveningAlertEnabled)
            put("vrataMorningAlertEnabled", profile.vrataMorningAlertEnabled)
            put("isOnboardingCompleted", profile.isOnboardingCompleted)
        }
        root.put("profile", profileObj)

        val familyArray = JSONArray()
        familyProfiles.forEach { member ->
            familyArray.put(
                JSONObject().apply {
                    put("relationLabel", member.relationLabel)
                    put("nameDevanagari", member.nameDevanagari)
                    put("nameTelugu", member.nameTelugu)
                    put("nameIast", member.nameIast)
                    put("ageYears", member.ageYears)
                    put("suffixDevanagari", member.suffixDevanagari)
                    put("suffixIast", member.suffixIast)
                    put("vedaCategory", member.vedaCategory)
                    put("vedaShakhaDevanagari", member.vedaShakhaDevanagari)
                    put("vedaShakhaIast", member.vedaShakhaIast)
                    put("gotraDevanagari", member.gotraDevanagari)
                    put("gotraIast", member.gotraIast)
                    put("pravaraDevanagari", member.pravaraDevanagari)
                    put("pravaraIast", member.pravaraIast)
                    put("janmaNakshatraDevanagari", member.janmaNakshatraDevanagari)
                    put("janmaNakshatraIast", member.janmaNakshatraIast)
                    put("janmaNakshatraPada", member.janmaNakshatraPada)
                    put("janmaRashiDevanagari", member.janmaRashiDevanagari)
                    put("janmaRashiIast", member.janmaRashiIast)
                    put("janmaLagnaDevanagari", member.janmaLagnaDevanagari)
                    put("janmaLagnaIast", member.janmaLagnaIast)
                    put("birthDateIso", member.birthDateIso)
                    put("birthTime24", member.birthTime24)
                    put("birthPlaceName", member.birthPlaceName)
                    put("birthLat", member.birthLat)
                    put("birthLng", member.birthLng)
                    put("birthTimezoneId", member.birthTimezoneId)
                }
            )
        }
        root.put("familyProfiles", familyArray)

        val favArray = JSONArray()
        allSlokas.filter { it.isFavorite }.forEach { favArray.put(it.slug) }
        root.put("favoriteSlokaSlugs", favArray)

        val customArray = JSONArray()
        allSlokas.filter { it.isCustom }.forEach { sloka ->
            customArray.put(
                JSONObject().apply {
                    put("slug", sloka.slug)
                    put("titleDevanagari", sloka.titleDevanagari)
                    put("titleIast", sloka.titleIast)
                    put("deity", sloka.deity)
                    put("category", sloka.category)
                    put("verseCount", sloka.verseCount)
                    put("contentDevanagari", sloka.contentDevanagari)
                    put("contentIast", sloka.contentIast)
                    put("isFavorite", sloka.isFavorite)
                }
            )
        }
        root.put("customSlokas", customArray)

        return root.toString(2)
    }

    internal fun deserializeBackupJson(jsonText: String): ParsedBackupPayload {
        val root = JSONObject(jsonText)
        val p = root.optJSONObject("profile") ?: JSONObject()

        val rawAge = p.optInt("ageYears", -1)
        val profile = UserProfile(
            relationLabel = p.optString("relationLabel", UserProfile.DEFAULT_RELATION),
            nameDevanagari = p.optString("nameDevanagari", UserProfile.DEFAULT_NAME_DEV),
            nameTelugu = p.optString("nameTelugu", UserProfile.DEFAULT_NAME_TEL),
            nameIast = p.optString("nameIast", UserProfile.DEFAULT_NAME_IAST),
            ageYears = rawAge.takeIf { it >= 0 },
            suffixDevanagari = p.optString("suffixDevanagari", UserProfile.DEFAULT_SUFFIX_DEV),
            suffixIast = p.optString("suffixIast", UserProfile.DEFAULT_SUFFIX_IAST),
            vedaCategory = p.optString("vedaCategory", UserProfile.DEFAULT_VEDA_CATEGORY),
            vedaShakhaDevanagari = p.optString("vedaShakhaDevanagari", UserProfile.DEFAULT_VEDA_DEV),
            vedaShakhaIast = p.optString("vedaShakhaIast", UserProfile.DEFAULT_VEDA_IAST),
            gotraDevanagari = p.optString("gotraDevanagari", UserProfile.DEFAULT_GOTRA_DEV),
            gotraIast = p.optString("gotraIast", UserProfile.DEFAULT_GOTRA_IAST),
            pravaraDevanagari = p.optString("pravaraDevanagari", UserProfile.DEFAULT_PRAVARA_DEV),
            pravaraIast = p.optString("pravaraIast", UserProfile.DEFAULT_PRAVARA_IAST),
            janmaNakshatraDevanagari = p.optString("janmaNakshatraDevanagari", UserProfile.DEFAULT_NAKSHATRA_DEV),
            janmaNakshatraIast = p.optString("janmaNakshatraIast", UserProfile.DEFAULT_NAKSHATRA_IAST),
            janmaNakshatraPada = p.optInt("janmaNakshatraPada", 0).coerceIn(0, 4),
            janmaRashiDevanagari = p.optString("janmaRashiDevanagari", UserProfile.DEFAULT_RASHI_DEV),
            janmaRashiIast = p.optString("janmaRashiIast", UserProfile.DEFAULT_RASHI_IAST),
            janmaLagnaDevanagari = p.optString("janmaLagnaDevanagari", UserProfile.DEFAULT_LAGNA_DEV),
            janmaLagnaIast = p.optString("janmaLagnaIast", UserProfile.DEFAULT_LAGNA_IAST),
            birthDateIso = p.optString("birthDateIso", ""),
            birthTime24 = p.optString("birthTime24", ""),
            birthPlaceName = p.optString("birthPlaceName", ""),
            birthLat = p.optDouble("birthLat", 0.0),
            birthLng = p.optDouble("birthLng", 0.0),
            birthTimezoneId = p.optString("birthTimezoneId", ""),
            themeMode = AppThemeMode.fromKey(p.optString("themeMode", AppThemeMode.LIGHT.key)),
            amoledTrueBlack = p.optBoolean("amoledTrueBlack", false),
            swaraColorCodingEnabled = p.optBoolean("swaraColorCodingEnabled", true),
            scriptMode = ScriptMode.fromKey(p.optString("scriptMode", ScriptMode.DEVANAGARI.key)),
            preferredLanguageCode = p.optString("preferredLanguageCode", if (p.optString("scriptMode") == "iast") "en_iast" else "sa"),
            showBilingualSideBySide = p.optBoolean("showBilingualSideBySide", true),
            yagnopavitaThreadMode = p.optString("yagnopavitaThreadMode", "grihastha"),
            practicedMudraIds = buildSet {
                val arr = p.optJSONArray("practicedMudraIds")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        arr.optString(i).trim().takeIf { it.isNotEmpty() }?.let(::add)
                    }
                }
            },
            locationMode = LocationMode.fromKey(p.optString("locationMode", LocationMode.MANUAL.key)),
            selectedCityId = p.optString("selectedCityId", CityKshetraDirectory.DEFAULT_CITY_ID),
            readerFontSizeSp = p.optDouble("readerFontSizeSp", 20.0).toFloat().coerceIn(14f, 34f),
            sandhyaRemindersEnabled = p.optBoolean("sandhyaRemindersEnabled", false),
            sandhyaLeadMinutes = p.optInt("sandhyaLeadMinutes", 10),
            brahmaMuhurtaEnabled = p.optBoolean("brahmaMuhurtaEnabled", false),
            brahmaMuhurtaLeadMinutes = p.optInt("brahmaMuhurtaLeadMinutes", 10),
            abhijitMuhurtaEnabled = p.optBoolean("abhijitMuhurtaEnabled", false),
            abhijitLeadMinutes = p.optInt("abhijitLeadMinutes", 10),
            rahuKaalEnabled = p.optBoolean("rahuKaalEnabled", false),
            rahuKaalLeadMinutes = p.optInt("rahuKaalLeadMinutes", 10),
            vrataAlertsEnabled = p.optBoolean("vrataAlertsEnabled", false),
            vrataEveningAlertEnabled = p.optBoolean("vrataEveningAlertEnabled", true),
            vrataMorningAlertEnabled = p.optBoolean("vrataMorningAlertEnabled", true),
            isOnboardingCompleted = p.optBoolean("isOnboardingCompleted", true)
        )

        val familyProfiles = ArrayList<FamilyProfileEntity>()
        val familyArray = root.optJSONArray("familyProfiles")
        if (familyArray != null) {
            for (i in 0 until familyArray.length()) {
                val m = familyArray.optJSONObject(i) ?: continue
                familyProfiles.add(
                    FamilyProfileEntity(
                        relationLabel = m.optString("relationLabel", "Self"),
                        nameDevanagari = m.optString("nameDevanagari", UserProfile.DEFAULT_NAME_DEV),
                        nameTelugu = m.optString("nameTelugu", ""),
                        nameIast = m.optString("nameIast", UserProfile.DEFAULT_NAME_IAST),
                        ageYears = m.optInt("ageYears", -1),
                        suffixDevanagari = m.optString("suffixDevanagari", ""),
                        suffixIast = m.optString("suffixIast", ""),
                        vedaCategory = m.optString("vedaCategory", UserProfile.DEFAULT_VEDA_CATEGORY),
                        vedaShakhaDevanagari = m.optString("vedaShakhaDevanagari", ""),
                        vedaShakhaIast = m.optString("vedaShakhaIast", ""),
                        gotraDevanagari = m.optString("gotraDevanagari", ""),
                        gotraIast = m.optString("gotraIast", ""),
                        pravaraDevanagari = m.optString("pravaraDevanagari", ""),
                        pravaraIast = m.optString("pravaraIast", ""),
                        janmaNakshatraDevanagari = m.optString("janmaNakshatraDevanagari", ""),
                        janmaNakshatraIast = m.optString("janmaNakshatraIast", ""),
                        janmaNakshatraPada = m.optInt("janmaNakshatraPada", 0).coerceIn(0, 4),
                        janmaRashiDevanagari = m.optString("janmaRashiDevanagari", ""),
                        janmaRashiIast = m.optString("janmaRashiIast", ""),
                        janmaLagnaDevanagari = m.optString("janmaLagnaDevanagari", ""),
                        janmaLagnaIast = m.optString("janmaLagnaIast", ""),
                        birthDateIso = m.optString("birthDateIso", ""),
                        birthTime24 = m.optString("birthTime24", ""),
                        birthPlaceName = m.optString("birthPlaceName", ""),
                        birthLat = m.optDouble("birthLat", 0.0),
                        birthLng = m.optDouble("birthLng", 0.0),
                        birthTimezoneId = m.optString("birthTimezoneId", "")
                    )
                )
            }
        }

        val favSet = LinkedHashSet<String>()
        val favArray = root.optJSONArray("favoriteSlokaSlugs")
        if (favArray != null) {
            for (i in 0 until favArray.length()) {
                val slug = favArray.optString(i).trim()
                if (slug.isNotEmpty()) favSet.add(slug)
            }
        }

        val customSlokas = ArrayList<SlokaEntity>()
        val customArray = root.optJSONArray("customSlokas")
        if (customArray != null) {
            for (i in 0 until customArray.length()) {
                val obj = customArray.optJSONObject(i) ?: continue
                val slug = obj.optString("slug").trim().ifEmpty { "custom_restored_$i" }
                val titleDev = obj.optString("titleDevanagari").trim()
                val contentDev = obj.optString("contentDevanagari").trim()
                if (titleDev.isEmpty() || contentDev.isEmpty()) continue
                val isFav = obj.optBoolean("isFavorite", true)
                if (isFav) favSet.add(slug)
                customSlokas.add(
                    SlokaEntity(
                        slug = slug,
                        titleDevanagari = titleDev,
                        titleIast = obj.optString("titleIast", titleDev).ifBlank { titleDev },
                        deity = obj.optString("deity", "Personal").ifBlank { "Personal" },
                        category = obj.optString("category", "Custom").ifBlank { "Custom" },
                        verseCount = obj.optInt("verseCount", 1).coerceAtLeast(1),
                        contentDevanagari = contentDev,
                        contentIast = obj.optString("contentIast", contentDev).ifBlank { contentDev },
                        isFavorite = isFav,
                        sortOrder = 1000 + i,
                        isCustom = true
                    )
                )
            }
        }

        return ParsedBackupPayload(
            profile = profile,
            familyProfiles = familyProfiles,
            favoriteSlugs = favSet,
            customSlokas = customSlokas
        )
    }
}
