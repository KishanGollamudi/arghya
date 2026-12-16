package com.kishan.arghya.data.model

enum class AppThemeMode(val key: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: LIGHT
    }
}

enum class ScriptMode(val key: String) {
    DEVANAGARI("devanagari"),
    IAST("iast");

    companion object {
        fun fromKey(key: String?): ScriptMode =
            entries.firstOrNull { it.key == key } ?: DEVANAGARI
    }
}

enum class LocationMode(val key: String) {
    GPS("gps"),
    MANUAL("manual");

    companion object {
        fun fromKey(key: String?): LocationMode =
            entries.firstOrNull { it.key == key } ?: MANUAL
    }
}

data class UserProfile(
    val relationLabel: String = DEFAULT_RELATION,
    val nameDevanagari: String = DEFAULT_NAME_DEV,
    val nameIast: String = DEFAULT_NAME_IAST,
    val suffixDevanagari: String = DEFAULT_SUFFIX_DEV,
    val suffixIast: String = DEFAULT_SUFFIX_IAST,
    val vedaShakhaDevanagari: String = DEFAULT_VEDA_DEV,
    val vedaShakhaIast: String = DEFAULT_VEDA_IAST,
    val gotraDevanagari: String = DEFAULT_GOTRA_DEV,
    val gotraIast: String = DEFAULT_GOTRA_IAST,
    val pravaraDevanagari: String = DEFAULT_PRAVARA_DEV,
    val pravaraIast: String = DEFAULT_PRAVARA_IAST,
    val janmaNakshatraDevanagari: String = DEFAULT_NAKSHATRA_DEV,
    val janmaNakshatraIast: String = DEFAULT_NAKSHATRA_IAST,
    val janmaNakshatraPada: Int = 0,
    val janmaRashiDevanagari: String = DEFAULT_RASHI_DEV,
    val janmaRashiIast: String = DEFAULT_RASHI_IAST,
    val janmaLagnaDevanagari: String = DEFAULT_LAGNA_DEV,
    val janmaLagnaIast: String = DEFAULT_LAGNA_IAST,
    val birthDateIso: String = "",
    val birthTime24: String = "",
    val birthPlaceName: String = "",
    val birthLatitude: Double = 0.0,
    val birthLongitude: Double = 0.0,
    val birthTimezoneId: String = "",
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val scriptMode: ScriptMode = ScriptMode.DEVANAGARI,
    val locationMode: LocationMode = LocationMode.MANUAL,
    val selectedCityId: String = CityKshetraDirectory.DEFAULT_CITY_ID,
    val readerFontSizeSp: Float = 20f,
    val sandhyaRemindersEnabled: Boolean = false,
    val isOnboardingCompleted: Boolean = false,
    val activeFamilyProfileId: Long = 0L
) {
    val fullNameDevanagari: String
        get() = listOf(nameDevanagari.trim(), suffixDevanagari.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")

    val fullNameIast: String
        get() = listOf(nameIast.trim(), suffixIast.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")

    companion object {
        const val DEFAULT_RELATION = "Self"
        const val DEFAULT_NAME_DEV = "साधकः"
        const val DEFAULT_NAME_IAST = "Devotee"
        const val DEFAULT_SUFFIX_DEV = ""
        const val DEFAULT_SUFFIX_IAST = ""
        const val DEFAULT_VEDA_DEV = "कृष्ण यजुर्वेदः (आपस्तम्ब सूत्रम्)"
        const val DEFAULT_VEDA_IAST = "Kṛṣṇa Yajurveda (Āpastamba Sūtra)"
        const val DEFAULT_GOTRA_DEV = "काश्यप गोत्रः"
        const val DEFAULT_GOTRA_IAST = "Kāśyapa Gotraḥ"
        const val DEFAULT_PRAVARA_DEV = "काश्यप, आवत्सार, नैध्रुव त्रयार्षेय प्रवरान्वित"
        const val DEFAULT_PRAVARA_IAST = "Kāśyapa, Āvatsāra, Naidhruva Trayārṣeya Pravarānvita"
        const val DEFAULT_NAKSHATRA_DEV = ""
        const val DEFAULT_NAKSHATRA_IAST = ""
        const val DEFAULT_RASHI_DEV = ""
        const val DEFAULT_RASHI_IAST = ""
        const val DEFAULT_LAGNA_DEV = ""
        const val DEFAULT_LAGNA_IAST = ""
    }
}

data class GotraPravaraPreset(
    val id: String,
    val gotraDevanagari: String,
    val gotraIast: String,
    val pravaraDevanagari: String,
    val pravaraIast: String,
    val rishis: String
)

data class VedaShakhaPreset(
    val devanagari: String,
    val iast: String
)
