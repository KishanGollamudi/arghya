package com.kishan.arghya.data.local

import android.content.Context
import com.kishan.arghya.data.model.BodyTouchCue
import com.kishan.arghya.data.model.MudraGroup
import com.kishan.arghya.data.model.MudraItem
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.RitualChecklistItem
import com.kishan.arghya.data.model.RitualDocument
import com.kishan.arghya.data.model.RitualKind
import com.kishan.arghya.data.model.RitualSignificanceSection
import com.kishan.arghya.data.model.RitualStep
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.SankalpaGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

data class MudraCatalog(
    val purvaShlokaDevanagari: String = "",
    val purvaShlokaIast: String = "",
    val uttaraShlokaDevanagari: String = "",
    val uttaraShlokaIast: String = "",
    val mudras: List<MudraItem> = emptyList()
) {
    val purvaMudras: List<MudraItem> get() = mudras.filter { it.group == MudraGroup.PURVA }.sortedBy { it.number }
    val uttaraMudras: List<MudraItem> get() = mudras.filter { it.group == MudraGroup.UTTARA }.sortedBy { it.number }
}

class RitualRepository(private val context: Context) {

    private val ritualCache = mutableMapOf<RitualKind, RitualDocument>()
    private var mudraCache: MudraCatalog? = null

    suspend fun loadRitual(kind: RitualKind): RitualDocument = withContext(Dispatchers.IO) {
        ritualCache[kind]?.let { return@withContext it }
        val raw = context.assets.open(kind.assetFileName).bufferedReader(Charsets.UTF_8).use { it.readText() }
        val parsed = parseRitualJson(raw)
        ritualCache[kind] = parsed
        parsed
    }

    suspend fun loadMudras(): MudraCatalog = withContext(Dispatchers.IO) {
        mudraCache?.let { return@withContext it }
        val raw = context.assets.open("mudras.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        val parsed = parseMudraCatalogJson(raw)
        mudraCache = parsed
        parsed
    }

    companion object {
        fun parseRitualJson(rawJson: String): RitualDocument {
            val obj = JSONObject(rawJson)
            val stepsArr = obj.optJSONArray("steps") ?: JSONArray()
            val steps = buildList {
                for (i in 0 until stepsArr.length()) {
                    val s = stepsArr.getJSONObject(i)
                    add(
                        RitualStep(
                            number = s.optInt("number", i + 1),
                            id = s.optString("id", "step_$i"),
                            chipLabel = s.optString("chipLabel", "Step ${i + 1}"),
                            titleDevanagari = s.optString("titleDevanagari", ""),
                            titleIast = s.optString("titleIast", ""),
                            actionBadges = s.optJSONArray("actionBadges").toStringList(),
                            mantraDevanagari = s.optString("mantraDevanagari", ""),
                            mantraIast = s.optString("mantraIast", ""),
                            alternateBrahmachariDevanagari = s.optString("alternateBrahmachariDevanagari", ""),
                            alternateBrahmachariIast = s.optString("alternateBrahmachariIast", ""),
                            hasThreadModeToggle = s.optBoolean("hasThreadModeToggle", false),
                            instruction = s.optString("instruction", ""),
                            counterTargetOptions = s.optJSONArray("counterTargetOptions").toIntList(),
                            defaultCounterTarget = s.optInt("defaultCounterTarget", 0),
                            counterLabel = s.optString("counterLabel", ""),
                            mudraGroup = s.optString("mudraGroup", ""),
                            touchCues = s.optJSONArray("touchCues").toTouchCueList(),
                            checklist = s.optJSONArray("checklist").toChecklistList(),
                            shlokaDevanagari = s.optString("shlokaDevanagari", ""),
                            shlokaIast = s.optString("shlokaIast", ""),
                            hasSwaraMarks = s.optBoolean("hasSwaraMarks", false)
                        )
                    )
                }
            }
            val sigArr = obj.optJSONArray("significance") ?: JSONArray()
            val significance = buildList {
                for (i in 0 until sigArr.length()) {
                    val sec = sigArr.getJSONObject(i)
                    add(
                        RitualSignificanceSection(
                            id = sec.optString("id", "sig_$i"),
                            titleDevanagari = sec.optString("titleDevanagari", ""),
                            titleIast = sec.optString("titleIast", ""),
                            bodyDevanagari = sec.optString("bodyDevanagari", ""),
                            bodyIast = sec.optString("bodyIast", "")
                        )
                    )
                }
            }
            return RitualDocument(
                id = obj.optString("id", ""),
                titleDevanagari = obj.optString("titleDevanagari", ""),
                titleIast = obj.optString("titleIast", ""),
                subtitle = obj.optString("subtitle", ""),
                traditon = obj.optString("tradition", "Krishna Yajurveda · Taittirīya (Āpastamba)"),
                defaultDirection = obj.optString("defaultDirection", ""),
                steps = steps,
                significance = significance
            )
        }

        fun parseMudraCatalogJson(rawJson: String): MudraCatalog {
            val obj = JSONObject(rawJson)
            val arr = obj.optJSONArray("mudras") ?: JSONArray()
            val list = buildList {
                for (i in 0 until arr.length()) {
                    val m = arr.getJSONObject(i)
                    add(
                        MudraItem(
                            id = m.optString("id", "mudra_$i"),
                            number = m.optInt("number", i + 1),
                            group = MudraGroup.fromKey(m.optString("group", "purva")),
                            nameDevanagari = m.optString("nameDevanagari", ""),
                            nameIast = m.optString("nameIast", ""),
                            mantraPhraseDevanagari = m.optString("mantraPhraseDevanagari", ""),
                            mantraPhraseIast = m.optString("mantraPhraseIast", ""),
                            meaning = m.optString("meaning", ""),
                            placementInstructions = m.optJSONArray("placementInstructions").toStringList(),
                            gestureType = m.optString("gestureType", "cup_open"),
                            symbolism = m.optString("symbolism", ""),
                            drawableName = m.optString("drawableName", "")
                        )
                    )
                }
            }
            return MudraCatalog(
                purvaShlokaDevanagari = obj.optString("purvaShlokaDevanagari", ""),
                purvaShlokaIast = obj.optString("purvaShlokaIast", ""),
                uttaraShlokaDevanagari = obj.optString("uttaraShlokaDevanagari", ""),
                uttaraShlokaIast = obj.optString("uttaraShlokaIast", ""),
                mudras = list
            )
        }

        fun resolvePlaceholders(
            rawText: String,
            panchang: PanchangInfo,
            profile: UserProfile,
            isIast: Boolean
        ): String {
            if (!rawText.contains("{{")) return rawText
            var out = rawText
            if (out.contains("{{SANKALPA_PRATAH")) {
                val res = SankalpaGenerator.generate(panchang, profile, SandhyaPeriod.PRATAH)
                out = out.replace("{{SANKALPA_PRATAH}}", res.devanagariFull)
                    .replace("{{SANKALPA_PRATAH_IAST}}", res.iastFull)
            }
            if (out.contains("{{SANKALPA_SAYAM")) {
                val res = SankalpaGenerator.generate(panchang, profile, SandhyaPeriod.SAYAM)
                out = out.replace("{{SANKALPA_SAYAM}}", res.devanagariFull)
                    .replace("{{SANKALPA_SAYAM_IAST}}", res.iastFull)
            }
            if (out.contains("{{SANKALPA_YAGNOPAVITA")) {
                val pratahBase = SankalpaGenerator.generate(panchang, profile, SandhyaPeriod.PRATAH)
                val yagnoDev = pratahBase.devanagariFull.replace(
                    SandhyaPeriod.PRATAH.karmaDevanagari,
                    "ब्रह्मवर्चस अभिवृद्ध्यर्थं, नूतन यज्ञोपवीत धारणम् अहं करिष्ये"
                )
                val yagnoIast = pratahBase.iastFull.replace(
                    SandhyaPeriod.PRATAH.karmaIast,
                    "brahmavarcasa abhivṛddhyarthaṃ, nūtana yajñopavīta dhāraṇam ahaṃ kariṣye"
                )
                out = out.replace("{{SANKALPA_YAGNOPAVITA}}", yagnoDev)
                    .replace("{{SANKALPA_YAGNOPAVITA_IAST}}", yagnoIast)
            }
            if (out.contains("{{ABHIVADAM")) {
                val abhiDev = buildAbhivadam(profile, isIast = false)
                val abhiIast = buildAbhivadam(profile, isIast = true)
                out = out.replace("{{ABHIVADAM}}", abhiDev)
                    .replace("{{ABHIVADAM_IAST}}", abhiIast)
            }
            return out
        }

        fun buildAbhivadam(profile: UserProfile, isIast: Boolean): String {
            return if (isIast) {
                val pravara = profile.pravaraIast.ifBlank { "Kāśyapa, Āvatsāra, Naidhruva Trayārṣeya Pravarānvita" }
                val gotra = profile.gotraIast.ifBlank { "Kāśyapa Gotraḥ" }
                val veda = profile.vedaShakhaIast.ifBlank { "Kṛṣṇa Yajurveda · Taittirīya (Āpastamba Sūtra)" }
                val name = profile.fullNameIast.ifBlank { "Devotee" }
                "Abhivādaye $pravara, $gotra, $veda adhyāyī, $name śarmāhamasmi bhoḥ ||"
            } else {
                val pravara = profile.pravaraDevanagari.ifBlank { "काश्यप, आवत्सार, नैध्रुव त्रयार्षेय प्रवरान्वित" }
                val gotra = profile.gotraDevanagari.ifBlank { "काश्यप गोत्रः" }
                val veda = profile.vedaShakhaDevanagari.ifBlank { "कृष्ण यजुर्वेदः (तैत्तिरीय · आपस्तम्ब सूत्रम्)" }
                val name = profile.fullNameDevanagari.ifBlank { "साधकः" }
                "अभिवादये $pravara, $gotra, $veda अध्यायी, $name शर्माहमस्मि भोः ॥"
            }
        }

        private fun JSONArray?.toStringList(): List<String> {
            if (this == null) return emptyList()
            return buildList {
                for (i in 0 until length()) {
                    optString(i).takeIf { it.isNotBlank() }?.let(::add)
                }
            }
        }

        private fun JSONArray?.toIntList(): List<Int> {
            if (this == null) return emptyList()
            return buildList {
                for (i in 0 until length()) {
                    add(optInt(i))
                }
            }
        }

        private fun JSONArray?.toTouchCueList(): List<BodyTouchCue> {
            if (this == null) return emptyList()
            return buildList {
                for (i in 0 until length()) {
                    val o = optJSONObject(i) ?: continue
                    add(
                        BodyTouchCue(
                            id = o.optString("id", "tc_$i"),
                            nameDevanagari = o.optString("nameDevanagari", ""),
                            nameIast = o.optString("nameIast", ""),
                            action = o.optString("action", ""),
                            drawableName = o.optString("drawableName", "")
                        )
                    )
                }
            }
        }

        private fun JSONArray?.toChecklistList(): List<RitualChecklistItem> {
            if (this == null) return emptyList()
            return buildList {
                for (i in 0 until length()) {
                    val o = optJSONObject(i) ?: continue
                    add(
                        RitualChecklistItem(
                            id = o.optString("id", "cl_$i"),
                            titleDevanagari = o.optString("titleDevanagari", ""),
                            titleIast = o.optString("titleIast", ""),
                            detail = o.optString("detail", "")
                        )
                    )
                }
            }
        }
    }
}
