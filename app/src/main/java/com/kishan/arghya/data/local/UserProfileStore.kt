package com.kishan.arghya.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.CityKshetraDirectory
import com.kishan.arghya.data.model.LocationMode
import com.kishan.arghya.data.model.ScriptMode
import com.kishan.arghya.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userProfileDataStore by preferencesDataStore(name = "arghya_user_profile")

class UserProfileStore(private val context: Context) {

    val profileFlow: Flow<UserProfile> = context.userProfileDataStore.data.map { prefs ->
        UserProfile(
            nameDevanagari = prefs[KEY_NAME_DEV] ?: UserProfile.DEFAULT_NAME_DEV,
            nameIast = prefs[KEY_NAME_IAST] ?: UserProfile.DEFAULT_NAME_IAST,
            suffixDevanagari = prefs[KEY_SUFFIX_DEV] ?: UserProfile.DEFAULT_SUFFIX_DEV,
            suffixIast = prefs[KEY_SUFFIX_IAST] ?: UserProfile.DEFAULT_SUFFIX_IAST,
            vedaShakhaDevanagari = prefs[KEY_VEDA_DEV] ?: UserProfile.DEFAULT_VEDA_DEV,
            vedaShakhaIast = prefs[KEY_VEDA_IAST] ?: UserProfile.DEFAULT_VEDA_IAST,
            gotraDevanagari = prefs[KEY_GOTRA_DEV] ?: UserProfile.DEFAULT_GOTRA_DEV,
            gotraIast = prefs[KEY_GOTRA_IAST] ?: UserProfile.DEFAULT_GOTRA_IAST,
            pravaraDevanagari = prefs[KEY_PRAVARA_DEV] ?: UserProfile.DEFAULT_PRAVARA_DEV,
            pravaraIast = prefs[KEY_PRAVARA_IAST] ?: UserProfile.DEFAULT_PRAVARA_IAST,
            janmaNakshatraDevanagari = prefs[KEY_NAKSHATRA_DEV] ?: UserProfile.DEFAULT_NAKSHATRA_DEV,
            janmaNakshatraIast = prefs[KEY_NAKSHATRA_IAST] ?: UserProfile.DEFAULT_NAKSHATRA_IAST,
            janmaRashiDevanagari = prefs[KEY_RASHI_DEV] ?: UserProfile.DEFAULT_RASHI_DEV,
            janmaRashiIast = prefs[KEY_RASHI_IAST] ?: UserProfile.DEFAULT_RASHI_IAST,
            janmaLagnaDevanagari = prefs[KEY_LAGNA_DEV] ?: UserProfile.DEFAULT_LAGNA_DEV,
            janmaLagnaIast = prefs[KEY_LAGNA_IAST] ?: UserProfile.DEFAULT_LAGNA_IAST,
            themeMode = AppThemeMode.fromKey(prefs[KEY_THEME_MODE]),
            scriptMode = ScriptMode.fromKey(prefs[KEY_SCRIPT_MODE]),
            locationMode = LocationMode.fromKey(prefs[KEY_LOCATION_MODE]),
            selectedCityId = prefs[KEY_CITY_ID] ?: CityKshetraDirectory.DEFAULT_CITY_ID,
            readerFontSizeSp = prefs[KEY_READER_FONT_SIZE] ?: 20f
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.userProfileDataStore.edit { prefs ->
            prefs[KEY_NAME_DEV] = profile.nameDevanagari
            prefs[KEY_NAME_IAST] = profile.nameIast
            prefs[KEY_SUFFIX_DEV] = profile.suffixDevanagari
            prefs[KEY_SUFFIX_IAST] = profile.suffixIast
            prefs[KEY_VEDA_DEV] = profile.vedaShakhaDevanagari
            prefs[KEY_VEDA_IAST] = profile.vedaShakhaIast
            prefs[KEY_GOTRA_DEV] = profile.gotraDevanagari
            prefs[KEY_GOTRA_IAST] = profile.gotraIast
            prefs[KEY_PRAVARA_DEV] = profile.pravaraDevanagari
            prefs[KEY_PRAVARA_IAST] = profile.pravaraIast
            prefs[KEY_NAKSHATRA_DEV] = profile.janmaNakshatraDevanagari
            prefs[KEY_NAKSHATRA_IAST] = profile.janmaNakshatraIast
            prefs[KEY_RASHI_DEV] = profile.janmaRashiDevanagari
            prefs[KEY_RASHI_IAST] = profile.janmaRashiIast
            prefs[KEY_LAGNA_DEV] = profile.janmaLagnaDevanagari
            prefs[KEY_LAGNA_IAST] = profile.janmaLagnaIast
            prefs[KEY_THEME_MODE] = profile.themeMode.key
            prefs[KEY_SCRIPT_MODE] = profile.scriptMode.key
            prefs[KEY_LOCATION_MODE] = profile.locationMode.key
            prefs[KEY_CITY_ID] = profile.selectedCityId
            prefs[KEY_READER_FONT_SIZE] = profile.readerFontSizeSp
        }
    }

    suspend fun updateScriptMode(mode: ScriptMode) {
        context.userProfileDataStore.edit { it[KEY_SCRIPT_MODE] = mode.key }
    }

    suspend fun updateThemeMode(mode: AppThemeMode) {
        context.userProfileDataStore.edit { it[KEY_THEME_MODE] = mode.key }
    }

    suspend fun updateLocationPreference(mode: LocationMode, cityId: String) {
        context.userProfileDataStore.edit {
            it[KEY_LOCATION_MODE] = mode.key
            it[KEY_CITY_ID] = cityId
        }
    }

    suspend fun updateReaderFontSize(sizeSp: Float) {
        context.userProfileDataStore.edit {
            it[KEY_READER_FONT_SIZE] = sizeSp.coerceIn(14f, 34f)
        }
    }

    companion object {
        private val KEY_NAME_DEV = stringPreferencesKey("name_dev")
        private val KEY_NAME_IAST = stringPreferencesKey("name_iast")
        private val KEY_SUFFIX_DEV = stringPreferencesKey("suffix_dev")
        private val KEY_SUFFIX_IAST = stringPreferencesKey("suffix_iast")
        private val KEY_VEDA_DEV = stringPreferencesKey("veda_dev")
        private val KEY_VEDA_IAST = stringPreferencesKey("veda_iast")
        private val KEY_GOTRA_DEV = stringPreferencesKey("gotra_dev")
        private val KEY_GOTRA_IAST = stringPreferencesKey("gotra_iast")
        private val KEY_PRAVARA_DEV = stringPreferencesKey("pravara_dev")
        private val KEY_PRAVARA_IAST = stringPreferencesKey("pravara_iast")
        private val KEY_NAKSHATRA_DEV = stringPreferencesKey("nakshatra_dev")
        private val KEY_NAKSHATRA_IAST = stringPreferencesKey("nakshatra_iast")
        private val KEY_RASHI_DEV = stringPreferencesKey("rashi_dev")
        private val KEY_RASHI_IAST = stringPreferencesKey("rashi_iast")
        private val KEY_LAGNA_DEV = stringPreferencesKey("lagna_dev")
        private val KEY_LAGNA_IAST = stringPreferencesKey("lagna_iast")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        private val KEY_SCRIPT_MODE = stringPreferencesKey("script_mode")
        private val KEY_LOCATION_MODE = stringPreferencesKey("location_mode")
        private val KEY_CITY_ID = stringPreferencesKey("city_id")
        private val KEY_READER_FONT_SIZE = floatPreferencesKey("reader_font_size")
    }
}
