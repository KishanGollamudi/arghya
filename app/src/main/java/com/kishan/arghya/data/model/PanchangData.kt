package com.kishan.arghya.data.model

data class BilingualTerm(
    val devanagari: String,
    val iast: String
) {
    fun forScript(script: ScriptMode): String =
        if (script == ScriptMode.DEVANAGARI) devanagari else iast
}

enum class PanchangDataSource(val label: String) {
    DRIK_API("Drik · DE421"),
    DRIK_CACHED("Drik · Cached"),
    VSOP87_OFFLINE("VSOP87 · Offline")
}

enum class SandhyaPeriod(
    val titleDevanagari: String,
    val titleIast: String,
    val karmaDevanagari: String,
    val karmaIast: String
) {
    PRATAH(
        titleDevanagari = "प्रातः सन्ध्या",
        titleIast = "Prātaḥ Sandhyā",
        karmaDevanagari = "प्रातः सन्ध्यामुपासिष्ये",
        karmaIast = "Prātaḥ Sandhyāmupāsiṣye"
    ),
    MADHYAHNIKA(
        titleDevanagari = "माध्याह्निक सन्ध्या",
        titleIast = "Mādhyāhnika Sandhyā",
        karmaDevanagari = "माध्याह्निकं करिष्ये",
        karmaIast = "Mādhyāhnikam Kariṣye"
    ),
    SAYAM(
        titleDevanagari = "सायं सन्ध्या",
        titleIast = "Sāyaṃ Sandhyā",
        karmaDevanagari = "सायं सन्ध्यामुपासिष्ये",
        karmaIast = "Sāyaṃ Sandhyāmupāsiṣye"
    )
}

enum class WindowStatus {
    ACTIVE,
    UPCOMING,
    COMPLETED
}

data class SandhyaWindow(
    val period: SandhyaPeriod,
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val formattedStart: String,
    val formattedEnd: String,
    val status: WindowStatus
)

data class VrataAlert(
    val nameDevanagari: String,
    val nameIast: String,
    val detailDevanagari: String,
    val detailIast: String
) {
    fun nameForScript(script: ScriptMode): String =
        if (script == ScriptMode.DEVANAGARI) nameDevanagari else nameIast

    fun detailForScript(script: ScriptMode): String =
        if (script == ScriptMode.DEVANAGARI) detailDevanagari else detailIast
}

data class TimeWindow(
    val startEpochMillis: Long,
    val endEpochMillis: Long,
    val formattedStart: String,
    val formattedEnd: String,
    val isActive: Boolean
)

data class MuhurtaKaala(
    val brahmaMuhurta: TimeWindow,
    val rahuKaal: TimeWindow,
    val yamagandam: TimeWindow,
    val gulikaKaal: TimeWindow,
    val abhijitMuhurta: TimeWindow
)

data class PanchangInfo(
    val city: CityKshetra,
    val isUsingGps: Boolean,
    val dataSource: PanchangDataSource = PanchangDataSource.VSOP87_OFFLINE,
    val computedAtEpochMillis: Long,
    val formattedDate: String,
    val sunriseEpochMillis: Long,
    val solarNoonEpochMillis: Long,
    val sunsetEpochMillis: Long,
    val formattedSunrise: String,
    val formattedSolarNoon: String,
    val formattedSunset: String,
    val sandhyaWindows: List<SandhyaWindow>,
    val highlightedWindow: SandhyaWindow,
    val statusDetailText: String,
    val samvatsara: BilingualTerm,
    val ayana: BilingualTerm,
    val ritu: BilingualTerm,
    val masa: BilingualTerm,
    val paksha: BilingualTerm,
    val tithi: BilingualTerm,
    val tithiNumber: Int,
    val tithiIndex30: Int,
    val formattedTithiEnd: String? = null,
    val vasara: BilingualTerm,
    val nakshatra: BilingualTerm,
    val yoga: BilingualTerm,
    val karana: BilingualTerm,
    val vrataAlert: VrataAlert? = null,
    val isShravanaPurnima: Boolean = false,
    val muhurtaKaala: MuhurtaKaala,
    val sunSiderealLongitude: Double,
    val moonSiderealLongitude: Double
)

data class SankalpaResult(
    val period: SandhyaPeriod,
    val devanagariFull: String,
    val iastFull: String,
    val devanagariPreview: String,
    val iastPreview: String
) {
    fun fullText(script: ScriptMode): String =
        if (script == ScriptMode.DEVANAGARI) devanagariFull else iastFull

    fun previewText(script: ScriptMode): String =
        if (script == ScriptMode.DEVANAGARI) devanagariPreview else iastPreview
}
