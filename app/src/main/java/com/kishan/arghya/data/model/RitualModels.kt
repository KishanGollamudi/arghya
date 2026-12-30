package com.kishan.arghya.data.model

enum class RitualKind(val key: String, val assetFileName: String) {
    PRATAH_SANDHYA("pratah_sandhya", "ritual_pratah_sandhya.json"),
    SAYAM_SANDHYA("sayam_sandhya", "ritual_sayam_sandhya.json"),
    YAGNOPAVITA("yagnopavita", "ritual_yagnopavita.json")
}

enum class AchamanamType(
    val key: String,
    val shortLabelDevanagari: String,
    val shortLabelIast: String,
    val titleDevanagari: String,
    val titleIast: String
) {
    PURANA(
        key = "purana",
        shortLabelDevanagari = "पुराण",
        shortLabelIast = "Purāṇa",
        titleDevanagari = "पुराणाचमनम्",
        titleIast = "Purāṇācamanam"
    ),
    SMRITI(
        key = "smriti",
        shortLabelDevanagari = "स्मृति",
        shortLabelIast = "Smṛti",
        titleDevanagari = "स्मृत्याचमनम्",
        titleIast = "Smṛtyācamanam"
    ),
    SRAUTA(
        key = "srauta",
        shortLabelDevanagari = "श्रौत",
        shortLabelIast = "Śrauta",
        titleDevanagari = "श्रौताचमनम्",
        titleIast = "Śrautācamanam"
    );

    companion object {
        fun fromKey(key: String?): AchamanamType =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: PURANA
    }
}

data class RitualDocument(
    val id: String,
    val titleDevanagari: String,
    val titleIast: String,
    val subtitle: String,
    val traditon: String = "Krishna Yajurveda · Taittirīya (Āpastamba)",
    val defaultDirection: String = "",
    val steps: List<RitualStep> = emptyList(),
    val significance: List<RitualSignificanceSection> = emptyList()
)

data class RitualStep(
    val number: Int,
    val id: String,
    val chipLabel: String,
    val titleDevanagari: String,
    val titleIast: String,
    val actionBadges: List<String> = emptyList(),
    val mantraDevanagari: String = "",
    val mantraIast: String = "",
    val alternateBrahmachariDevanagari: String = "",
    val alternateBrahmachariIast: String = "",
    val hasThreadModeToggle: Boolean = false,
    val instruction: String = "",
    val counterTargetOptions: List<Int> = emptyList(),
    val defaultCounterTarget: Int = 0,
    val counterLabel: String = "",
    val mudraGroup: String = "",
    val touchCues: List<BodyTouchCue> = emptyList(),
    val checklist: List<RitualChecklistItem> = emptyList(),
    val shlokaDevanagari: String = "",
    val shlokaIast: String = "",
    val hasSwaraMarks: Boolean = false
)

data class BodyTouchCue(
    val id: String,
    val nameDevanagari: String,
    val nameIast: String,
    val action: String,
    val drawableName: String = ""
)

data class RitualChecklistItem(
    val id: String,
    val titleDevanagari: String,
    val titleIast: String,
    val detail: String
)

data class RitualSignificanceSection(
    val id: String,
    val titleDevanagari: String,
    val titleIast: String,
    val bodyDevanagari: String = "",
    val bodyIast: String
)

enum class MudraGroup(val key: String, val titleDevanagari: String, val titleIast: String) {
    PURVA("purva", "२४ पूर्व मुद्राः", "24 Pūrva Mudrās (Before Japa)"),
    UTTARA("uttara", "८ उत्तर मुद्राः", "8 Uttara Mudrās (After Japa)");

    companion object {
        fun fromKey(key: String?): MudraGroup =
            if (key.equals("uttara", ignoreCase = true)) UTTARA else PURVA
    }
}

data class MudraItem(
    val id: String,
    val number: Int,
    val group: MudraGroup,
    val nameDevanagari: String,
    val nameIast: String,
    val mantraPhraseDevanagari: String = "",
    val mantraPhraseIast: String = "",
    val meaning: String,
    val placementInstructions: List<String>,
    val gestureType: String,
    val symbolism: String = "",
    val drawableName: String = ""
)
