package com.kishan.arghya.domain

import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.data.model.SankalpaResult
import com.kishan.arghya.data.model.UserProfile

object SankalpaGenerator {

    fun generate(
        panchang: PanchangInfo,
        profile: UserProfile,
        period: SandhyaPeriod = panchang.highlightedWindow.period
    ): SankalpaResult {
        val fullNameDev = profile.fullNameDevanagari.ifBlank { UserProfile.DEFAULT_NAME_DEV }
        val fullNameIast = profile.fullNameIast.ifBlank { UserProfile.DEFAULT_NAME_IAST }

        val janmaPartsDev = buildList {
            if (profile.janmaRashiDevanagari.isNotBlank()) add("${profile.janmaRashiDevanagari} राशौ")
            if (profile.janmaLagnaDevanagari.isNotBlank()) add("${profile.janmaLagnaDevanagari} लग्ने")
            if (profile.janmaNakshatraDevanagari.isNotBlank()) add("${profile.janmaNakshatraDevanagari} नक्षत्रे")
        }
        val janmaClauseDev = if (janmaPartsDev.isNotEmpty()) {
            "${janmaPartsDev.joinToString(" ")} जातः, "
        } else {
            ""
        }

        val janmaPartsIast = buildList {
            if (profile.janmaRashiIast.isNotBlank()) add("${profile.janmaRashiIast} Rāśau")
            if (profile.janmaLagnaIast.isNotBlank()) add("${profile.janmaLagnaIast} Lagne")
            if (profile.janmaNakshatraIast.isNotBlank()) add("${profile.janmaNakshatraIast} Nakṣatre")
        }
        val janmaClauseIast = if (janmaPartsIast.isNotEmpty()) {
            "${janmaPartsIast.joinToString(" ")} Jātaḥ, "
        } else {
            ""
        }

        val lineagePrefixDev = listOf(
            profile.pravaraDevanagari.trim(),
            profile.gotraDevanagari.trim()
        ).filter { it.isNotEmpty() }.joinToString(", ").let { combined ->
            if (combined.isNotEmpty()) "$combined उत्पन्नस्य, " else ""
        }

        val lineagePrefixIast = listOf(
            profile.pravaraIast.trim(),
            profile.gotraIast.trim()
        ).filter { it.isNotEmpty() }.joinToString(", ").let { combined ->
            if (combined.isNotEmpty()) "$combined utpannasya, " else ""
        }

        val devanagariFull = buildString {
            appendLine("ममोपात्त समस्त दुरितक्षयद्वारा श्रीपरमेश्वर प्रीत्यर्थं —")
            appendLine()
            appendLine("शुभे शोभने मुहूर्ते, अद्य ब्रह्मणः द्वितीयपरार्धे, श्रीश्वेतवाराहकल्पे, वैवस्वतमन्वन्तरे, अष्टाविंशतितमे कलियुगे, प्रथमपादे,")
            appendLine()
            appendLine("${panchang.city.kshetraDevanagari}, अस्मिन् वर्तमाने व्यावहारिके चान्द्रमानेन —")
            appendLine()
            appendLine("श्री ${panchang.samvatsara.devanagari} नाम संवत्सरे, ${panchang.ayana.devanagari}, ${panchang.ritu.devanagari}, ${panchang.masa.devanagari}, ${panchang.paksha.devanagari}, शुभतिथौ ${panchang.tithi.devanagari}, ${panchang.vasara.devanagari}, ${panchang.nakshatra.devanagari} नक्षत्रे, ${panchang.yoga.devanagari} योगे, ${panchang.karana.devanagari} करणे, एवं गुण विशेषण विशिष्टायाम् शुभतिथौ —")
            appendLine()
            if (profile.vedaShakhaDevanagari.isNotBlank()) {
                appendLine("${profile.vedaShakhaDevanagari.trim()} अध्ययिनः,")
            }
            appendLine("${lineagePrefixDev}${janmaClauseDev}${fullNameDev} नामधेयस्य मम —")
            appendLine()
            append("सकल पापक्षयार्थं, सनातन धर्म रक्षणार्थं, आयुरारोग्य ऐश्वर्याभिवृद्ध्यर्थं श्रीगायत्री महामन्त्र जपपूर्वकं ${period.karmaDevanagari} ॥")
        }

        val iastFull = buildString {
            appendLine("Mamopātta samasta duritakṣayadvārā Śrīparameśvara prītyarthaṃ —")
            appendLine()
            appendLine("Śubhe śobhane muhūrte, adya Brahmaṇaḥ dvitīyaparārdhe, Śrīśvetavārāhakalpe, Vaivasvatamanvantare, aṣṭāviṃśatitame Kaliyuge, prathamapāde,")
            appendLine()
            appendLine("${panchang.city.kshetraIast}, asmin vartamāne vyāvahārike cāndramānena —")
            appendLine()
            appendLine("Śrī ${panchang.samvatsara.iast} nāma saṃvatsare, ${panchang.ayana.iast}, ${panchang.ritu.iast}, ${panchang.masa.iast}, ${panchang.paksha.iast}, śubhatithau ${panchang.tithi.iast}, ${panchang.vasara.iast}, ${panchang.nakshatra.iast} nakṣatre, ${panchang.yoga.iast} yoge, ${panchang.karana.iast} karaṇe, evaṃ guṇa viśeṣaṇa viśiṣṭāyām śubhatithau —")
            appendLine()
            if (profile.vedaShakhaIast.isNotBlank()) {
                appendLine("${profile.vedaShakhaIast.trim()} adhyayinaḥ,")
            }
            appendLine("${lineagePrefixIast}${janmaClauseIast}${fullNameIast} nāmadheyasya mama —")
            appendLine()
            append("Sakala pāpakṣayārthaṃ, sanātana dharma rakṣaṇārthaṃ, āyurārogya aiśvaryābhivṛddhyarthaṃ Śrīgāyatrī mahāmantra japapūrvakaṃ ${period.karmaIast} ||")
        }

        val devanagariPreview =
            "अद्य ब्रह्मणः द्वितीयपरार्धे श्रीश्वेतवाराहकल्पे वैवस्वतमन्वन्तरे... ${panchang.samvatsara.devanagari} संवत्सरे, ${panchang.masa.devanagari}, ${panchang.paksha.devanagari}, ${panchang.tithi.devanagari}..."

        val iastPreview =
            "Adya Brahmaṇaḥ dvitīyaparārdhe Śrīśvetavārāhakalpe Vaivasvatamanvantare... ${panchang.samvatsara.iast} saṃvatsare, ${panchang.masa.iast}, ${panchang.paksha.iast}, ${panchang.tithi.iast}..."

        return SankalpaResult(
            period = period,
            devanagariFull = devanagariFull,
            iastFull = iastFull,
            devanagariPreview = devanagariPreview,
            iastPreview = iastPreview
        )
    }
}
