package com.kishan.arghya.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kishan.arghya.data.model.AchamanamType
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.CityKshetraDirectory
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.userProfileDataStore by preferencesDataStore(name = "arghya_user_profile")

class UserProfileStore(private val context: Context) {

    val profileFlow: Flow<UserProfile> = context.userProfileDataStore.data.map { prefs ->
        val rawAge = prefs[KEY_AGE_YEARS] ?: -1
        UserProfile(
            relationLabel = prefs[KEY_RELATION] ?: UserProfile.DEFAULT_RELATION,
            nameDevanagari = prefs[KEY_NAME_DEV] ?: UserProfile.DEFAULT_NAME_DEV,
            nameTelugu = prefs[KEY_NAME_TEL] ?: UserProfile.DEFAULT_NAME_TEL,
            nameIast = prefs[KEY_NAME_IAST] ?: UserProfile.DEFAULT_NAME_IAST,
            ageYears = rawAge.takeIf { it >= 0 },
            suffixDevanagari = prefs[KEY_SUFFIX_DEV] ?: UserProfile.DEFAULT_SUFFIX_DEV,
            suffixIast = prefs[KEY_SUFFIX_IAST] ?: UserProfile.DEFAULT_SUFFIX_IAST,
            vedaCategory = prefs[KEY_VEDA_CATEGORY] ?: UserProfile.DEFAULT_VEDA_CATEGORY,
            vedaShakhaDevanagari = prefs[KEY_VEDA_DEV] ?: UserProfile.DEFAULT_VEDA_DEV,
            vedaShakhaIast = prefs[KEY_VEDA_IAST] ?: UserProfile.DEFAULT_VEDA_IAST,
            gotraDevanagari = prefs[KEY_GOTRA_DEV] ?: UserProfile.DEFAULT_GOTRA_DEV,
            gotraIast = prefs[KEY_GOTRA_IAST] ?: UserProfile.DEFAULT_GOTRA_IAST,
            pravaraDevanagari = prefs[KEY_PRAVARA_DEV] ?: UserProfile.DEFAULT_PRAVARA_DEV,
            pravaraIast = prefs[KEY_PRAVARA_IAST] ?: UserProfile.DEFAULT_PRAVARA_IAST,
            janmaNakshatraDevanagari = prefs[KEY_NAKSHATRA_DEV] ?: UserProfile.DEFAULT_NAKSHATRA_DEV,
            janmaNakshatraIast = prefs[KEY_NAKSHATRA_IAST] ?: UserProfile.DEFAULT_NAKSHATRA_IAST,
            janmaNakshatraPada = prefs[KEY_NAKSHATRA_PADA] ?: 0,
            janmaRashiDevanagari = prefs[KEY_RASHI_DEV] ?: UserProfile.DEFAULT_RASHI_DEV,
            janmaRashiIast = prefs[KEY_RASHI_IAST] ?: UserProfile.DEFAULT_RASHI_IAST,
            janmaLagnaDevanagari = prefs[KEY_LAGNA_DEV] ?: UserProfile.DEFAULT_LAGNA_DEV,
            janmaLagnaIast = prefs[KEY_LAGNA_IAST] ?: UserProfile.DEFAULT_LAGNA_IAST,
            birthDateIso = prefs[KEY_BIRTH_DATE_ISO] ?: "",
            birthTime24 = prefs[KEY_BIRTH_TIME_24] ?: "",
            birthPlaceName = prefs[KEY_BIRTH_PLACE_NAME] ?: "",
            birthLat = prefs[KEY_BIRTH_LAT] ?: 0.0,
            birthLng = prefs[KEY_BIRTH_LNG] ?: 0.0,
            birthTimezoneId = prefs[KEY_BIRTH_TZ] ?: "",
            themeMode = AppThemeMode.fromKey(prefs[KEY_THEME_MODE]),
            amoledTrueBlack = prefs[KEY_AMOLED_TRUE_BLACK] ?: false,
            swaraColorCodingEnabled = prefs[KEY_SWARA_COLOR_CODING] ?: true,
            scriptMode = ScriptMode.fromKey(prefs[KEY_SCRIPT_MODE]),
            preferredLanguageCode = prefs[KEY_PREFERRED_LANG] ?: if (ScriptMode.fromKey(prefs[KEY_SCRIPT_MODE]) == ScriptMode.IAST) "en_iast" else "sa",
            showBilingualSideBySide = prefs[KEY_SHOW_BILINGUAL] ?: true,
            yagnopavitaThreadMode = prefs[KEY_YAGNOPAVITA_MODE] ?: "grihastha",
            achamanamType = AchamanamType.fromKey(prefs[KEY_ACHAMANAM_TYPE]),
            practicedMudraIds = prefs[KEY_PRACTICED_MUDRAS]
                ?.split(',')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                ?: emptySet(),
            locationMode = LocationMode.fromKey(prefs[KEY_LOCATION_MODE]),
            selectedCityId = prefs[KEY_CITY_ID] ?: CityKshetraDirectory.DEFAULT_CITY_ID,
            readerFontSizeSp = prefs[KEY_READER_FONT_SIZE] ?: 20f,
            sandhyaRemindersEnabled = prefs[KEY_SANDHYA_REMINDERS] ?: false,
            sandhyaLeadMinutes = prefs[KEY_SANDHYA_LEAD_MIN] ?: 10,
            brahmaMuhurtaEnabled = prefs[KEY_BRAHMA_ENABLED] ?: false,
            brahmaMuhurtaLeadMinutes = prefs[KEY_BRAHMA_LEAD_MIN] ?: 10,
            abhijitMuhurtaEnabled = prefs[KEY_ABHIJIT_ENABLED] ?: false,
            abhijitLeadMinutes = prefs[KEY_ABHIJIT_LEAD_MIN] ?: 10,
            rahuKaalEnabled = prefs[KEY_RAHU_ENABLED] ?: false,
            rahuKaalLeadMinutes = prefs[KEY_RAHU_LEAD_MIN] ?: 10,
            vrataAlertsEnabled = prefs[KEY_VRATA_ENABLED] ?: false,
            vrataEveningAlertEnabled = prefs[KEY_VRATA_EVENING_ENABLED] ?: true,
            vrataMorningAlertEnabled = prefs[KEY_VRATA_MORNING_ENABLED] ?: true,
            isOnboardingCompleted = prefs[KEY_ONBOARDING_COMPLETED] ?: false,
            activeFamilyProfileId = prefs[KEY_ACTIVE_FAMILY_ID] ?: 0L
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.userProfileDataStore.edit { prefs ->
            prefs[KEY_RELATION] = profile.relationLabel
            prefs[KEY_NAME_DEV] = profile.nameDevanagari
            prefs[KEY_NAME_TEL] = profile.nameTelugu
            prefs[KEY_NAME_IAST] = profile.nameIast
            prefs[KEY_AGE_YEARS] = profile.ageYears ?: -1
            prefs[KEY_SUFFIX_DEV] = profile.suffixDevanagari
            prefs[KEY_SUFFIX_IAST] = profile.suffixIast
            prefs[KEY_VEDA_CATEGORY] = profile.vedaCategory
            prefs[KEY_VEDA_DEV] = profile.vedaShakhaDevanagari
            prefs[KEY_VEDA_IAST] = profile.vedaShakhaIast
            prefs[KEY_GOTRA_DEV] = profile.gotraDevanagari
            prefs[KEY_GOTRA_IAST] = profile.gotraIast
            prefs[KEY_PRAVARA_DEV] = profile.pravaraDevanagari
            prefs[KEY_PRAVARA_IAST] = profile.pravaraIast
            prefs[KEY_NAKSHATRA_DEV] = profile.janmaNakshatraDevanagari
            prefs[KEY_NAKSHATRA_IAST] = profile.janmaNakshatraIast
            prefs[KEY_NAKSHATRA_PADA] = profile.janmaNakshatraPada
            prefs[KEY_RASHI_DEV] = profile.janmaRashiDevanagari
            prefs[KEY_RASHI_IAST] = profile.janmaRashiIast
            prefs[KEY_LAGNA_DEV] = profile.janmaLagnaDevanagari
            prefs[KEY_LAGNA_IAST] = profile.janmaLagnaIast
            prefs[KEY_BIRTH_DATE_ISO] = profile.birthDateIso
            prefs[KEY_BIRTH_TIME_24] = profile.birthTime24
            prefs[KEY_BIRTH_PLACE_NAME] = profile.birthPlaceName
            prefs[KEY_BIRTH_LAT] = profile.birthLat
            prefs[KEY_BIRTH_LNG] = profile.birthLng
            prefs[KEY_BIRTH_TZ] = profile.birthTimezoneId
            prefs[KEY_THEME_MODE] = profile.themeMode.key
            prefs[KEY_AMOLED_TRUE_BLACK] = profile.amoledTrueBlack
            prefs[KEY_SWARA_COLOR_CODING] = profile.swaraColorCodingEnabled
            prefs[KEY_SCRIPT_MODE] = profile.scriptMode.key
            prefs[KEY_PREFERRED_LANG] = profile.preferredLanguageCode
            prefs[KEY_SHOW_BILINGUAL] = profile.showBilingualSideBySide
            prefs[KEY_YAGNOPAVITA_MODE] = profile.yagnopavitaThreadMode
            prefs[KEY_ACHAMANAM_TYPE] = profile.achamanamType.key
            prefs[KEY_PRACTICED_MUDRAS] = profile.practicedMudraIds.joinToString(",")
            prefs[KEY_LOCATION_MODE] = profile.locationMode.key
            prefs[KEY_CITY_ID] = profile.selectedCityId
            prefs[KEY_READER_FONT_SIZE] = profile.readerFontSizeSp
            prefs[KEY_SANDHYA_REMINDERS] = profile.sandhyaRemindersEnabled
            prefs[KEY_SANDHYA_LEAD_MIN] = profile.sandhyaLeadMinutes
            prefs[KEY_BRAHMA_ENABLED] = profile.brahmaMuhurtaEnabled
            prefs[KEY_BRAHMA_LEAD_MIN] = profile.brahmaMuhurtaLeadMinutes
            prefs[KEY_ABHIJIT_ENABLED] = profile.abhijitMuhurtaEnabled
            prefs[KEY_ABHIJIT_LEAD_MIN] = profile.abhijitLeadMinutes
            prefs[KEY_RAHU_ENABLED] = profile.rahuKaalEnabled
            prefs[KEY_RAHU_LEAD_MIN] = profile.rahuKaalLeadMinutes
            prefs[KEY_VRATA_ENABLED] = profile.vrataAlertsEnabled
            prefs[KEY_VRATA_EVENING_ENABLED] = profile.vrataEveningAlertEnabled
            prefs[KEY_VRATA_MORNING_ENABLED] = profile.vrataMorningAlertEnabled
            prefs[KEY_ONBOARDING_COMPLETED] = profile.isOnboardingCompleted
            prefs[KEY_ACTIVE_FAMILY_ID] = profile.activeFamilyProfileId
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.userProfileDataStore.edit { it[KEY_ONBOARDING_COMPLETED] = completed }
    }

    suspend fun updateScriptMode(mode: ScriptMode) {
        context.userProfileDataStore.edit { it[KEY_SCRIPT_MODE] = mode.key }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.userProfileDataStore.edit { it[KEY_THEME_MODE] = mode.key }
    }

    suspend fun updateAmoledTrueBlack(enabled: Boolean) {
        context.userProfileDataStore.edit { it[KEY_AMOLED_TRUE_BLACK] = enabled }
    }

    suspend fun updateSwaraColorCoding(enabled: Boolean) {
        context.userProfileDataStore.edit { it[KEY_SWARA_COLOR_CODING] = enabled }
    }

    suspend fun updatePreferredLanguage(languageCode: String) {
        context.userProfileDataStore.edit {
            it[KEY_PREFERRED_LANG] = languageCode
            it[KEY_SCRIPT_MODE] = if (languageCode == "en_iast") ScriptMode.IAST.key else ScriptMode.DEVANAGARI.key
        }
    }

    suspend fun updateShowBilingualSideBySide(enabled: Boolean) {
        context.userProfileDataStore.edit { it[KEY_SHOW_BILINGUAL] = enabled }
    }

    suspend fun updateYagnopavitaThreadMode(mode: String) {
        context.userProfileDataStore.edit { it[KEY_YAGNOPAVITA_MODE] = mode }
    }

    suspend fun updateAchamanamType(type: AchamanamType) {
        context.userProfileDataStore.edit { it[KEY_ACHAMANAM_TYPE] = type.key }
    }

    suspend fun updatePracticedMudras(ids: Set<String>) {
        context.userProfileDataStore.edit { it[KEY_PRACTICED_MUDRAS] = ids.joinToString(",") }
    }

    suspend fun updateLocationPreference(mode: LocationMode, cityId: String) {
        context.userProfileDataStore.edit {
            it[KEY_LOCATION_MODE] = mode.key
            it[KEY_CITY_ID] = cityId
        }
    }

    suspend fun updateSandhyaRemindersEnabled(enabled: Boolean) {
        context.userProfileDataStore.edit { it[KEY_SANDHYA_REMINDERS] = enabled }
    }

    suspend fun saveLastResolvedCity(city: CityKshetra) {
        context.userProfileDataStore.edit {
            it[KEY_LAST_LAT] = city.latitude
            it[KEY_LAST_LON] = city.longitude
            it[KEY_LAST_TZ] = city.timeZoneId
            it[KEY_LAST_CITY_NAME] = city.displayName
        }
    }

    suspend fun readLastResolvedCityOrManual(profile: UserProfile): CityKshetra {
        if (profile.locationMode != LocationMode.GPS) {
            return CityKshetraDirectory.findById(profile.selectedCityId)
        }
        val p = context.userProfileDataStore.data.first()
        val lat = p[KEY_LAST_LAT]
        val lon = p[KEY_LAST_LON]
        val tz = p[KEY_LAST_TZ]
        val locality = p[KEY_LAST_CITY_NAME]
        return if (lat != null && lon != null && !tz.isNullOrBlank()) {
            CityKshetraDirectory.resolveForCoordinates(
                latitude = lat,
                longitude = lon,
                timeZoneId = tz,
                locality = locality
            )
        } else {
            CityKshetraDirectory.findById(profile.selectedCityId)
        }
    }

    suspend fun updateReaderFontSize(sizeSp: Float) {
        context.userProfileDataStore.edit {
            it[KEY_READER_FONT_SIZE] = sizeSp.coerceIn(14f, 34f)
        }
    }

    companion object {
        private val KEY_RELATION = stringPreferencesKey("relation_label")
        private val KEY_NAME_DEV = stringPreferencesKey("name_dev")
        private val KEY_NAME_TEL = stringPreferencesKey("name_tel")
        private val KEY_NAME_IAST = stringPreferencesKey("name_iast")
        private val KEY_AGE_YEARS = intPreferencesKey("age_years")
        private val KEY_SUFFIX_DEV = stringPreferencesKey("suffix_dev")
        private val KEY_SUFFIX_IAST = stringPreferencesKey("suffix_iast")
        private val KEY_VEDA_CATEGORY = stringPreferencesKey("veda_category")
        private val KEY_VEDA_DEV = stringPreferencesKey("veda_dev")
        private val KEY_VEDA_IAST = stringPreferencesKey("veda_iast")
        private val KEY_GOTRA_DEV = stringPreferencesKey("gotra_dev")
        private val KEY_GOTRA_IAST = stringPreferencesKey("gotra_iast")
        private val KEY_PRAVARA_DEV = stringPreferencesKey("pravara_dev")
        private val KEY_PRAVARA_IAST = stringPreferencesKey("pravara_iast")
        private val KEY_NAKSHATRA_DEV = stringPreferencesKey("nakshatra_dev")
        private val KEY_NAKSHATRA_IAST = stringPreferencesKey("nakshatra_iast")
        private val KEY_NAKSHATRA_PADA = intPreferencesKey("nakshatra_pada")
        private val KEY_RASHI_DEV = stringPreferencesKey("rashi_dev")
        private val KEY_RASHI_IAST = stringPreferencesKey("rashi_iast")
        private val KEY_LAGNA_DEV = stringPreferencesKey("lagna_dev")
        private val KEY_LAGNA_IAST = stringPreferencesKey("lagna_iast")
        private val KEY_BIRTH_DATE_ISO = stringPreferencesKey("birth_date_iso")
        private val KEY_BIRTH_TIME_24 = stringPreferencesKey("birth_time_24")
        private val KEY_BIRTH_PLACE_NAME = stringPreferencesKey("birth_place_name")
        private val KEY_BIRTH_LAT = doublePreferencesKey("birth_lat")
        private val KEY_BIRTH_LNG = doublePreferencesKey("birth_lng")
        private val KEY_BIRTH_TZ = stringPreferencesKey("birth_tz")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_AMOLED_TRUE_BLACK = booleanPreferencesKey("amoled_true_black")
        private val KEY_SWARA_COLOR_CODING = booleanPreferencesKey("swara_color_coding")
        private val KEY_SCRIPT_MODE = stringPreferencesKey("script_mode")
        private val KEY_PREFERRED_LANG = stringPreferencesKey("preferred_language_code")
        private val KEY_SHOW_BILINGUAL = booleanPreferencesKey("show_bilingual_side_by_side")
        private val KEY_YAGNOPAVITA_MODE = stringPreferencesKey("yagnopavita_thread_mode")
        private val KEY_ACHAMANAM_TYPE = stringPreferencesKey("achamanam_type")
        private val KEY_PRACTICED_MUDRAS = stringPreferencesKey("practiced_mudra_ids")
        private val KEY_LOCATION_MODE = stringPreferencesKey("location_mode")
        private val KEY_CITY_ID = stringPreferencesKey("city_id")
        private val KEY_READER_FONT_SIZE = floatPreferencesKey("reader_font_size")
        private val KEY_SANDHYA_REMINDERS = booleanPreferencesKey("sandhya_reminders_enabled")
        private val KEY_SANDHYA_LEAD_MIN = intPreferencesKey("sandhya_lead_minutes")
        private val KEY_BRAHMA_ENABLED = booleanPreferencesKey("brahma_muhurta_enabled")
        private val KEY_BRAHMA_LEAD_MIN = intPreferencesKey("brahma_muhurta_lead_minutes")
        private val KEY_ABHIJIT_ENABLED = booleanPreferencesKey("abhijit_muhurta_enabled")
        private val KEY_ABHIJIT_LEAD_MIN = intPreferencesKey("abhijit_lead_minutes")
        private val KEY_RAHU_ENABLED = booleanPreferencesKey("rahu_kaal_enabled")
        private val KEY_RAHU_LEAD_MIN = intPreferencesKey("rahu_kaal_lead_minutes")
        private val KEY_VRATA_ENABLED = booleanPreferencesKey("vrata_alerts_enabled")
        private val KEY_VRATA_EVENING_ENABLED = booleanPreferencesKey("vrata_evening_alert_enabled")
        private val KEY_VRATA_MORNING_ENABLED = booleanPreferencesKey("vrata_morning_alert_enabled")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")
        private val KEY_ACTIVE_FAMILY_ID = longPreferencesKey("active_family_profile_id")
        private val KEY_LAST_LAT = doublePreferencesKey("last_resolved_lat")
        private val KEY_LAST_LON = doublePreferencesKey("last_resolved_lon")
        private val KEY_LAST_TZ = stringPreferencesKey("last_resolved_tz")
        private val KEY_LAST_CITY_NAME = stringPreferencesKey("last_resolved_city_name")
    }
}
