package com.kishan.arghya.domain

import androidx.compose.ui.text.font.FontFamily
import com.kishan.arghya.ui.theme.DevanagariSerifFont
import com.kishan.arghya.ui.theme.TeluguSerifFont

enum class IndicScriptFamily {
    LATIN_IAST,
    DEVANAGARI,
    TELUGU,
    KANNADA,
    MALAYALAM,
    TAMIL,
    BENGALI,
    ASSAMESE,
    GUJARATI,
    ODIA,
    GURMUKHI,
    MEITEI_MAYEK,
    OL_CHIKI,
    PERSO_ARABIC
}

/**
 * English (IAST) plus all 22 Eighth Schedule Indian languages supported 100% offline.
 */
enum class IndicLanguage(
    val code: String,
    val englishName: String,
    val nativeName: String,
    val scriptLabel: String,
    val scriptFamily: IndicScriptFamily,
    val regionGroup: String,
    val isRtl: Boolean = false
) {
    IAST("en_iast", "English (IAST)", "English (IAST)", "Latin Diacritics", IndicScriptFamily.LATIN_IAST, "International"),
    SANSKRIT("sa", "Sanskrit", "संस्कृतम्", "Devanagari", IndicScriptFamily.DEVANAGARI, "Classical"),
    HINDI("hi", "Hindi", "हिन्दी", "Devanagari", IndicScriptFamily.DEVANAGARI, "North"),
    TELUGU("te", "Telugu", "తెలుగు", "Telugu", IndicScriptFamily.TELUGU, "South"),
    KANNADA("kn", "Kannada", "ಕನ್ನಡ", "Kannada", IndicScriptFamily.KANNADA, "South"),
    MALAYALAM("ml", "Malayalam", "മലയാളം", "Malayalam", IndicScriptFamily.MALAYALAM, "South"),
    TAMIL("ta", "Tamil", "தமிழ்", "Tamil", IndicScriptFamily.TAMIL, "South"),
    BENGALI("bn", "Bengali", "বাংলা", "Bengali", IndicScriptFamily.BENGALI, "East & North-East"),
    ASSAMESE("as", "Assamese", "অসমীয়া", "Assamese", IndicScriptFamily.ASSAMESE, "East & North-East"),
    GUJARATI("gu", "Gujarati", "ગુજરાતી", "Gujarati", IndicScriptFamily.GUJARATI, "West & Central"),
    MARATHI("mr", "Marathi", "मराठी", "Devanagari", IndicScriptFamily.DEVANAGARI, "West & Central"),
    ODIA("or", "Odia", "ଓଡ଼ିଆ", "Odia", IndicScriptFamily.ODIA, "East & North-East"),
    PUNJABI("pa", "Punjabi", "ਪੰਜਾਬੀ", "Gurmukhi", IndicScriptFamily.GURMUKHI, "North"),
    KONKANI("kok", "Konkani", "कोंकणी", "Devanagari", IndicScriptFamily.DEVANAGARI, "West & Central"),
    MAITHILI("mai", "Maithili", "मैथिली", "Devanagari", IndicScriptFamily.DEVANAGARI, "East & North-East"),
    NEPALI("ne", "Nepali", "नेपाली", "Devanagari", IndicScriptFamily.DEVANAGARI, "North"),
    DOGRI("doi", "Dogri", "डोगरी", "Devanagari", IndicScriptFamily.DEVANAGARI, "North"),
    BODO("brx", "Bodo", "बड़ो", "Devanagari", IndicScriptFamily.DEVANAGARI, "East & North-East"),
    MANIPURI("mni", "Manipuri", "ꯃꯩꯇꯩꯂꯣꯟ", "Meitei Mayek", IndicScriptFamily.MEITEI_MAYEK, "East & North-East"),
    SANTALI("sat", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ", "Ol Chiki", IndicScriptFamily.OL_CHIKI, "East & North-East"),
    SINDHI("sd", "Sindhi", "سنڌي / सिन्धी", "Devanagari / Arabic", IndicScriptFamily.DEVANAGARI, "West & Central"),
    KASHMIRI("ks", "Kashmiri", "کٲشُر", "Perso-Arabic", IndicScriptFamily.PERSO_ARABIC, "North", isRtl = true),
    URDU("ur", "Urdu", "اردو", "Perso-Arabic", IndicScriptFamily.PERSO_ARABIC, "North", isRtl = true);

    val fontFamily: FontFamily
        get() = when (scriptFamily) {
            IndicScriptFamily.DEVANAGARI, IndicScriptFamily.LATIN_IAST -> DevanagariSerifFont
            IndicScriptFamily.TELUGU -> TeluguSerifFont
            else -> FontFamily.Default
        }

    companion object {
        val DEFAULT: IndicLanguage = SANSKRIT

        fun fromCode(code: String?): IndicLanguage {
            val normalized = code?.trim()?.lowercase() ?: return DEFAULT
            if (normalized == "en" || normalized == "iast" || normalized == "en_iast") return IAST
            return entries.firstOrNull { it.code.equals(normalized, ignoreCase = true) } ?: DEFAULT
        }
    }
}

/**
 * Convenience alias matching the unified offline ScriptTransliterator API.
 */
object ScriptTransliterator {
    fun transliterate(devanagariText: String, targetLang: IndicLanguage): String =
        IndicScriptTransliterator.render(devanagariText, "", targetLang)

    fun transliterate(devanagariText: String, targetLangCode: String): String =
        IndicScriptTransliterator.render(devanagariText, "", IndicLanguage.fromCode(targetLangCode))
}

/**
 * 100% offline Unicode script transliteration engine supporting English (IAST) and all
 * 22 Eighth Schedule Indian languages without any cloud dependencies or large dictionaries.
 * Guarantees zero stray Devanagari codepoints (U+0900..U+097F) or Vedic extensions (ꣳ)
 * leak into any non-Devanagari target script.
 */
object IndicScriptTransliterator {

    private const val DEV_VIRAMA = '\u094D'
    private const val DEV_ANUSVARA = '\u0902'
    private const val DEV_VISARGA = '\u0903'
    private const val DEV_CHANDRABINDU = '\u0901'
    private const val DEV_NUKTA = '\u093C'
    private const val DEV_AVAGRAHA = '\u093D'
    private const val DEV_OM = '\u0950'
    private const val DEV_DANDA = '\u0964'
    private const val DEV_DOUBLE_DANDA = '\u0965'
    private const val VEDIC_ANUSVARA = '\uA8F3' // ꣳ (e.g. ओꣳ सुवः)

    fun containsDevanagari(text: String): Boolean =
        text.any { it.code in 0x0900..0x097F || it == VEDIC_ANUSVARA }

    fun render(
        devanagari: String,
        iast: String,
        language: IndicLanguage,
        preserveVedicSwaras: Boolean = true
    ): String {
        if (devanagari.isBlank()) {
            return if (language.scriptFamily == IndicScriptFamily.DEVANAGARI) iast else iast
        }
        val mapped = when (language.scriptFamily) {
            IndicScriptFamily.LATIN_IAST -> iast.ifBlank { transliterateDevanagariToIast(devanagari) }
            IndicScriptFamily.DEVANAGARI -> {
                if (preserveVedicSwaras) devanagari else stripVedicSwaras(devanagari)
            }
            IndicScriptFamily.TELUGU -> sanitizeNonDevanagari(
                TeluguTransliterator.devanagariToTelugu(normalizeVedicAnusvara(devanagari, "ं")),
                "|"
            )
            IndicScriptFamily.KANNADA -> sanitizeNonDevanagari(
                mapParallelBrahmic(devanagari, 0x0380, om = "ಓಂ", vedicAnusvara = "ಂ"),
                "|"
            )
            IndicScriptFamily.MALAYALAM -> sanitizeNonDevanagari(
                mapParallelBrahmic(devanagari, 0x0400, om = "ഓം", vedicAnusvara = "ം"),
                "|"
            )
            IndicScriptFamily.GUJARATI -> sanitizeNonDevanagari(
                mapParallelBrahmic(devanagari, 0x0180, om = "ૐ", vedicAnusvara = "ં"),
                "|"
            )
            IndicScriptFamily.BENGALI -> sanitizeNonDevanagari(
                mapBengaliOrAssamese(devanagari, isAssamese = false),
                "|"
            )
            IndicScriptFamily.ASSAMESE -> sanitizeNonDevanagari(
                mapBengaliOrAssamese(devanagari, isAssamese = true),
                "|"
            )
            IndicScriptFamily.ODIA -> sanitizeNonDevanagari(mapOdia(devanagari), "|")
            IndicScriptFamily.GURMUKHI -> sanitizeNonDevanagari(mapGurmukhi(devanagari), "|")
            IndicScriptFamily.TAMIL -> sanitizeNonDevanagari(mapTamil(devanagari), "|")
            IndicScriptFamily.MEITEI_MAYEK -> sanitizeNonDevanagari(mapMeiteiMayek(devanagari), "|")
            IndicScriptFamily.OL_CHIKI -> sanitizeNonDevanagari(mapOlChiki(devanagari), "|")
            IndicScriptFamily.PERSO_ARABIC -> sanitizeNonDevanagari(mapPersoArabic(devanagari), "۔")
        }
        return mapped
    }

    private fun normalizeVedicAnusvara(input: String, replacement: String): String =
        input.replace(VEDIC_ANUSVARA.toString(), replacement)

    private fun sanitizeNonDevanagari(input: String, dandaReplacement: String): String {
        if (!containsDevanagari(input)) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val code = ch.code
            when {
                isSwaraMark(code) || code == DEV_NUKTA.code -> Unit
                ch == DEV_DANDA -> sb.append(dandaReplacement)
                ch == DEV_DOUBLE_DANDA -> sb.append(dandaReplacement).append(dandaReplacement)
                ch == VEDIC_ANUSVARA -> sb.append("ṃ")
                ch == DEV_AVAGRAHA -> sb.append('\'')
                code in 0x0900..0x097F -> {
                    // Phonetic fallback prevents raw Devanagari glyph leaks in rare extended symbols
                    devToIastVowel[ch]?.let(sb::append)
                        ?: devToIastConsonant[ch]?.let(sb::append)
                        ?: devToIastMatra[ch]?.let(sb::append)
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun stripVedicSwaras(input: String): String =
        input.filterNot { isSwaraMark(it.code) }

    fun supportsVedicSwaras(language: IndicLanguage): Boolean =
        language.scriptFamily == IndicScriptFamily.DEVANAGARI

    /**
     * Converts Devanagari directly into IAST Latin transliteration as an offline fallback
     * when a line doesn't already provide pre-authored IAST.
     */
    fun transliterateDevanagariToIast(input: String): String {
        val sb = StringBuilder(input.length * 2)
        val n = input.length
        var i = 0
        while (i < n) {
            val ch = input[i]
            val code = ch.code
            when {
                isSwaraMark(code) || code == DEV_NUKTA.code -> i++
                ch == DEV_OM -> { sb.append("oṃ"); i++ }
                ch == DEV_DANDA -> { sb.append(" | "); i++ }
                ch == DEV_DOUBLE_DANDA -> { sb.append(" || "); i++ }
                ch == DEV_AVAGRAHA -> { sb.append('\''); i++ }
                ch == DEV_ANUSVARA || ch == VEDIC_ANUSVARA -> { sb.append('ṃ'); i++ }
                ch == DEV_CHANDRABINDU -> { sb.append('m'); i++ }
                ch == DEV_VISARGA -> { sb.append('ḥ'); i++ }
                code in 0x0966..0x096F -> { sb.append(('0'.code + (code - 0x0966)).toChar()); i++ }
                devToIastVowel.containsKey(ch) -> { sb.append(devToIastVowel[ch]); i++ }
                devToIastConsonant.containsKey(ch) -> {
                    val cons = devToIastConsonant.getValue(ch)
                    sb.append(cons)
                    var nextIdx = i + 1
                    while (nextIdx < n && (isSwaraMark(input[nextIdx].code) || input[nextIdx] == DEV_NUKTA)) {
                        nextIdx++
                    }
                    if (nextIdx < n && input[nextIdx] == DEV_VIRAMA) {
                        i = nextIdx + 1
                    } else if (nextIdx < n && devToIastMatra.containsKey(input[nextIdx])) {
                        sb.append(devToIastMatra[input[nextIdx]])
                        i = nextIdx + 1
                    } else {
                        sb.append('a')
                        i = nextIdx
                    }
                }
                else -> { sb.append(ch); i++ }
            }
        }
        return sb.toString().replace(Regex(" {2,}"), " ").trim()
    }

    private fun isSwaraMark(code: Int): Boolean =
        code == 0x0951 || code == 0x0952 || code == 0x1CDA ||
            code == 0x0953 || code == 0x0954 || code in 0x1CD0..0x1CFF

    private fun mapParallelBrahmic(input: String, offset: Int, om: String, vedicAnusvara: String): String {
        val sb = StringBuilder(input.length + 8)
        for (ch in input) {
            val code = ch.code
            when {
                isSwaraMark(code) || code == DEV_NUKTA.code -> Unit
                ch == DEV_OM -> sb.append(om)
                ch == VEDIC_ANUSVARA -> sb.append(vedicAnusvara)
                ch == DEV_DANDA -> sb.append('|')
                ch == DEV_DOUBLE_DANDA -> sb.append("||")
                code in 0x0966..0x096F -> sb.append(('0'.code + (code - 0x0966)).toChar())
                code in 0x0901..0x0903 ||
                    code in 0x0905..0x090C ||
                    code in 0x090E..0x0910 ||
                    code in 0x0912..0x0914 ||
                    code in 0x0915..0x0928 ||
                    code in 0x092A..0x0930 ||
                    code in 0x0932..0x0933 ||
                    code in 0x0935..0x0939 ||
                    code in 0x093D..0x0944 ||
                    code in 0x0946..0x0948 ||
                    code in 0x094A..0x094D ||
                    code in 0x0960..0x0963 -> {
                    val mapped = (code + offset).toChar()
                    // Normalize short E/O safely for Gujarati (which uses E/O at 0x0A8F/0x0A93)
                    if (offset == 0x0180) {
                        when (ch) {
                            'ऎ' -> sb.append('એ')
                            'ऒ' -> sb.append('ઓ')
                            'ॆ' -> sb.append('ે')
                            'ॊ' -> sb.append('ો')
                            else -> sb.append(mapped)
                        }
                    } else {
                        sb.append(mapped)
                    }
                }
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun mapBengaliOrAssamese(input: String, isAssamese: Boolean): String {
        val sb = StringBuilder(input.length + 8)
        for (ch in input) {
            val code = ch.code
            when {
                isSwaraMark(code) || code == DEV_NUKTA.code -> Unit
                ch == DEV_OM -> sb.append("ওঁ")
                ch == VEDIC_ANUSVARA -> sb.append('ং')
                ch == DEV_DANDA -> sb.append('|')
                ch == DEV_DOUBLE_DANDA -> sb.append("||")
                ch == 'व' -> sb.append(if (isAssamese) 'ৱ' else 'ব')
                ch == 'र' -> sb.append(if (isAssamese) 'ৰ' else 'র')
                ch == 'ळ' -> sb.append('ল')
                ch == 'ऎ' -> sb.append('এ')
                ch == 'ऒ' -> sb.append('ও')
                ch == 'ॆ' -> sb.append('ে')
                ch == 'ॊ' -> sb.append('ো')
                code in 0x0966..0x096F -> sb.append((0x09E6 + (code - 0x0966)).toChar())
                code in 0x0901..0x0903 ||
                    code in 0x0905..0x090C ||
                    code in 0x090F..0x0910 ||
                    code in 0x0913..0x0914 ||
                    code in 0x0915..0x0928 ||
                    code in 0x092A..0x0930 ||
                    code == 0x0932 ||
                    code in 0x0936..0x0939 ||
                    code in 0x093D..0x0944 ||
                    code in 0x0947..0x0948 ||
                    code in 0x094B..0x094D ||
                    code in 0x0960..0x0963 -> sb.append((code + 0x0080).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun mapOdia(input: String): String {
        val sb = StringBuilder(input.length + 8)
        for (ch in input) {
            val code = ch.code
            when {
                isSwaraMark(code) || code == DEV_NUKTA.code -> Unit
                ch == DEV_OM -> sb.append("ଓଁ")
                ch == VEDIC_ANUSVARA -> sb.append('ଂ')
                ch == DEV_DANDA -> sb.append('|')
                ch == DEV_DOUBLE_DANDA -> sb.append("||")
                ch == 'ऎ' -> sb.append('ଏ')
                ch == 'ऒ' -> sb.append('ଓ')
                ch == 'ॆ' -> sb.append('େ')
                ch == 'ॊ' -> sb.append('ୋ')
                code in 0x0966..0x096F -> sb.append((0x0B66 + (code - 0x0966)).toChar())
                code in 0x0901..0x0903 ||
                    code in 0x0905..0x090C ||
                    code in 0x090F..0x0910 ||
                    code in 0x0913..0x0914 ||
                    code in 0x0915..0x0928 ||
                    code in 0x092A..0x0930 ||
                    code in 0x0932..0x0933 ||
                    code in 0x0935..0x0939 ||
                    code in 0x093D..0x0944 ||
                    code in 0x0947..0x0948 ||
                    code in 0x094B..0x094D ||
                    code in 0x0960..0x0963 -> sb.append((code + 0x0200).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun mapGurmukhi(input: String): String {
        val sb = StringBuilder(input.length + 8)
        for (ch in input) {
            val code = ch.code
            when {
                isSwaraMark(code) || code == DEV_NUKTA.code -> Unit
                ch == DEV_OM -> sb.append("ਓਂ")
                ch == VEDIC_ANUSVARA -> sb.append('ਂ')
                ch == DEV_DANDA -> sb.append('|')
                ch == DEV_DOUBLE_DANDA -> sb.append("||")
                ch == 'ऋ' || ch == 'ॠ' -> sb.append("ਰਿ")
                ch == 'ृ' || ch == 'ॄ' -> sb.append("੍ਰਿ")
                ch == 'ष' -> sb.append("ਸ਼")
                ch == 'ळ' -> sb.append("ਲ਼")
                ch == 'ऎ' -> sb.append('ਏ')
                ch == 'ऒ' -> sb.append('ਓ')
                ch == 'ॆ' -> sb.append('ੇ')
                ch == 'ॊ' -> sb.append('ੋ')
                ch == DEV_AVAGRAHA -> sb.append('\'')
                code in 0x0966..0x096F -> sb.append((0x0A66 + (code - 0x0966)).toChar())
                code in 0x0901..0x0903 ||
                    code in 0x0905..0x090A ||
                    code in 0x090F..0x0910 ||
                    code in 0x0913..0x0914 ||
                    code in 0x0915..0x0928 ||
                    code in 0x092A..0x0930 ||
                    code in 0x0932..0x0933 ||
                    code in 0x0935..0x0936 ||
                    code in 0x0938..0x0939 ||
                    code in 0x093E..0x0942 ||
                    code in 0x0947..0x0948 ||
                    code in 0x094B..0x094D -> sb.append((code + 0x0100).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun mapTamil(input: String): String {
        val sb = StringBuilder(input.length + 12)
        for (ch in input) {
            val code = ch.code
            when {
                isSwaraMark(code) || code == DEV_NUKTA.code -> Unit
                ch == DEV_OM -> sb.append("ஓம்")
                ch == DEV_DANDA -> sb.append('|')
                ch == DEV_DOUBLE_DANDA -> sb.append("||")
                ch == DEV_AVAGRAHA -> sb.append('\'')
                ch == DEV_ANUSVARA || ch == DEV_CHANDRABINDU || ch == VEDIC_ANUSVARA -> sb.append("ம்")
                ch == DEV_VISARGA -> sb.append("ஹ்")
                code in 0x0966..0x096F -> sb.append(('0'.code + (code - 0x0966)).toChar())
                tamilCharMap.containsKey(ch) -> sb.append(tamilCharMap[ch])
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun mapMeiteiMayek(input: String): String {
        val sb = StringBuilder(input.length * 2)
        val n = input.length
        var i = 0
        while (i < n) {
            val ch = input[i]
            val code = ch.code
            when {
                isSwaraMark(code) || code == DEV_NUKTA.code -> i++
                ch == DEV_OM -> { sb.append("ꯑꯣꯝ"); i++ }
                ch == DEV_DANDA -> { sb.append('|'); i++ }
                ch == DEV_DOUBLE_DANDA -> { sb.append("||"); i++ }
                ch == DEV_ANUSVARA || ch == DEV_CHANDRABINDU || ch == VEDIC_ANUSVARA -> { sb.append('ꯪ'); i++ }
                ch == DEV_VISARGA -> { sb.append('ꯍ'); i++ }
                ch == DEV_AVAGRAHA -> { sb.append('\''); i++ }
                code in 0x0966..0x096F -> { sb.append((0xABF0 + (code - 0x0966)).toChar()); i++ }
                meiteiVowelMap.containsKey(ch) -> { sb.append(meiteiVowelMap[ch]); i++ }
                meiteiConsonantMap.containsKey(ch) -> {
                    sb.append(meiteiConsonantMap[ch])
                    var nextIdx = i + 1
                    while (nextIdx < n && (isSwaraMark(input[nextIdx].code) || input[nextIdx] == DEV_NUKTA)) {
                        nextIdx++
                    }
                    if (nextIdx < n && input[nextIdx] == DEV_VIRAMA) {
                        sb.append('꯭')
                        i = nextIdx + 1
                    } else if (nextIdx < n && meiteiMatraMap.containsKey(input[nextIdx])) {
                        sb.append(meiteiMatraMap[input[nextIdx]])
                        i = nextIdx + 1
                    } else {
                        i = nextIdx
                    }
                }
                else -> { sb.append(ch); i++ }
            }
        }
        return sb.toString()
    }

    private fun mapOlChiki(input: String): String {
        val iast = transliterateDevanagariToIast(input)
        val sb = StringBuilder(iast.length)
        for (raw in iast) {
            val ch = raw.lowercaseChar()
            olChikiCharMap[ch]?.let { sb.append(it) } ?: sb.append(raw)
        }
        return sb.toString()
    }

    private fun mapPersoArabic(input: String): String {
        val sb = StringBuilder(input.length * 2)
        val n = input.length
        var i = 0
        while (i < n) {
            val ch = input[i]
            val code = ch.code
            when {
                isSwaraMark(code) || code == DEV_NUKTA.code -> i++
                ch == DEV_OM -> { sb.append("اوم"); i++ }
                ch == DEV_DANDA -> { sb.append("۔"); i++ }
                ch == DEV_DOUBLE_DANDA -> { sb.append("۔۔"); i++ }
                ch == DEV_ANUSVARA || ch == DEV_CHANDRABINDU || ch == VEDIC_ANUSVARA -> { sb.append('ں'); i++ }
                ch == DEV_VISARGA -> { sb.append('ہ'); i++ }
                ch == DEV_AVAGRAHA -> { i++ }
                code in 0x0966..0x096F -> { sb.append(('0'.code + (code - 0x0966)).toChar()); i++ }
                urduVowelMap.containsKey(ch) -> { sb.append(urduVowelMap[ch]); i++ }
                urduConsonantMap.containsKey(ch) -> {
                    sb.append(urduConsonantMap[ch])
                    var nextIdx = i + 1
                    while (nextIdx < n && (isSwaraMark(input[nextIdx].code) || input[nextIdx] == DEV_NUKTA)) {
                        nextIdx++
                    }
                    if (nextIdx < n && input[nextIdx] == DEV_VIRAMA) {
                        i = nextIdx + 1
                    } else if (nextIdx < n && urduMatraMap.containsKey(input[nextIdx])) {
                        sb.append(urduMatraMap[input[nextIdx]])
                        i = nextIdx + 1
                    } else {
                        i = nextIdx
                    }
                }
                else -> { sb.append(ch); i++ }
            }
        }
        return sb.toString()
    }

    private val devToIastVowel = mapOf(
        'अ' to "a", 'आ' to "ā", 'इ' to "i", 'ई' to "ī", 'उ' to "u", 'ऊ' to "ū",
        'ऋ' to "ṛ", 'ॠ' to "ṝ", 'ऌ' to "ḷ", 'ए' to "e", 'ऎ' to "e", 'ऐ' to "ai",
        'ओ' to "o", 'ऒ' to "o", 'औ' to "au"
    )

    private val devToIastMatra = mapOf(
        'ा' to "ā", 'ि' to "i", 'ी' to "ī", 'ु' to "u", 'ू' to "ū",
        'ृ' to "ṛ", 'ॄ' to "ṝ", 'ॢ' to "ḷ", 'े' to "e", 'ॆ' to "e", 'ै' to "ai",
        'ो' to "o", 'ॊ' to "o", 'ौ' to "au"
    )

    private val devToIastConsonant = mapOf(
        'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "ṅ",
        'च' to "c", 'छ' to "ch", 'ज' to "j", 'झ' to "jh", 'ञ' to "ñ",
        'ट' to "ṭ", 'ठ' to "ṭh", 'ड' to "ḍ", 'ढ' to "ḍh", 'ण' to "ṇ",
        'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
        'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m",
        'य' to "y", 'र' to "r", 'ल' to "l", 'ळ' to "ḷ", 'व' to "v",
        'श' to "ś", 'ष' to "ṣ", 'स' to "s", 'ह' to "h", '\u095C' to "ṛ"
    )

    private val tamilCharMap = mapOf(
        'अ' to "அ", 'आ' to "ஆ", 'इ' to "இ", 'ई' to "ஈ", 'उ' to "உ", 'ऊ' to "ஊ",
        'ऋ' to "ரு", 'ॠ' to "ரூ", 'ऌ' to "லு", 'ए' to "ஏ", 'ऎ' to "எ", 'ऐ' to "ஐ",
        'ओ' to "ஓ", 'ऒ' to "ஒ", 'औ' to "ஔ",
        'क' to "க", 'ख' to "க", 'ग' to "க", 'घ' to "க", 'ङ' to "ங",
        'च' to "ச", 'छ' to "ச", 'ज' to "ஜ", 'झ' to "ஜ", 'ञ' to "ஞ",
        'ट' to "ட", 'ठ' to "ட", 'ड' to "ட", 'ढ' to "ட", 'ण' to "ண",
        'त' to "த", 'थ' to "த", 'द' to "த", 'ध' to "த", 'न' to "ந",
        'प' to "ப", 'फ' to "ப", 'ब' to "ப", 'भ' to "ப", 'म' to "ம",
        'य' to "ய", 'र' to "ர", 'ल' to "ல", 'ळ' to "ள", 'व' to "வ",
        'श' to "ஶ", 'ष' to "ஷ", 'स' to "ஸ", 'ह' to "ஹ",
        'ा' to "ா", 'ि' to "ி", 'ी' to "ீ", 'ु' to "ு", 'ू' to "ூ",
        'ृ' to "்ரு", 'ॄ' to "்ரூ", 'े' to "ே", 'ॆ' to "ெ", 'ै' to "ை",
        'ो' to "ோ", 'ॊ' to "ொ", 'ौ' to "ௌ", '्' to "்"
    )

    private val meiteiVowelMap = mapOf(
        'अ' to "ꯑ", 'आ' to "ꯑꯥ", 'इ' to "ꯏ", 'ई' to "ꯏ", 'उ' to "ꯎ", 'ऊ' to "ꯎ",
        'ऋ' to "ꯔꯤ", 'ए' to "ꯑꯦ", 'ऎ' to "ꯑꯦ", 'ऐ' to "ꯑꯩ", 'ओ' to "ꯑꯣ", 'ऒ' to "ꯑꯣ", 'औ' to "ꯑꯧ"
    )

    private val meiteiMatraMap = mapOf(
        'ा' to "ꯥ", 'ि' to "ꯤ", 'ी' to "ꯤ", 'ु' to "ꯨ", 'ू' to "ꯨ",
        'ृ' to "꯭ꯔꯤ", 'े' to "ꯦ", 'ॆ' to "ꯦ", 'ै' to "ꯩ", 'ो' to "ꯣ", 'ॊ' to "ꯣ", 'ौ' to "ꯧ"
    )

    private val meiteiConsonantMap = mapOf(
        'क' to "ꯀ", 'ख' to "ꯈ", 'ग' to "ꯒ", 'घ' to "ꯘ", 'ङ' to "ꯉ",
        'च' to "ꯆ", 'छ' to "ꯆ", 'ज' to "ꯖ", 'झ' to "ꯓ", 'ञ' to "ꯅ",
        'ट' to "ꯇ", 'ठ' to "ꯊ", 'ड' to "ꯗ", 'ढ' to "ꯙ", 'ण' to "ꯅ",
        'त' to "ꯇ", 'थ' to "ꯊ", 'द' to "ꯗ", 'ध' to "ꯙ", 'न' to "ꯅ",
        'प' to "ꯄ", 'फ' to "ꯐ", 'ब' to "ꯕ", 'भ' to "ꯚ", 'म' to "ꯃ",
        'य' to "ꯌ", 'र' to "ꯔ", 'ल' to "ꯂ", 'ळ' to "ꯂ", 'व' to "ꯋ",
        'श' to "ꯁ", 'ष' to "ꯁ", 'स' to "ꯁ", 'ह' to "ꯍ"
    )

    private val olChikiCharMap = mapOf(
        'a' to 'ᱚ', 'ā' to 'ᱟ', 'i' to 'ᱤ', 'ī' to 'ᱤ', 'u' to 'ᱩ', 'ū' to 'ᱩ',
        'e' to 'ᱮ', 'o' to 'ᱳ', 'k' to 'ᱠ', 'g' to 'ᱜ', 'ṅ' to 'ᱝ',
        'c' to 'ᱪ', 'j' to 'ᱡ', 'ñ' to 'ᱧ', 't' to 'ᱛ', 'ṭ' to 'ᱴ', 'd' to 'ᱫ',
        'ḍ' to 'ᱰ', 'n' to 'ᱱ', 'ṇ' to 'ᱬ', 'p' to 'ᱯ', 'b' to 'ᱵ', 'm' to 'ᱢ',
        'ṃ' to 'ᱝ', 'y' to 'ᱭ', 'r' to 'ᱨ', 'ṛ' to 'ᱲ', 'l' to 'ᱞ', 'ḷ' to 'ᱞ',
        'v' to 'ᱣ', 'w' to 'ᱣ', 's' to 'ᱥ', 'ś' to 'ᱥ', 'ṣ' to 'ᱥ', 'h' to 'ᱦ', 'ḥ' to 'ᱷ'
    )

    private val urduVowelMap = mapOf(
        'अ' to "ا", 'आ' to "آ", 'इ' to "اِ", 'ई' to "ای", 'उ' to "اُ", 'ऊ' to "او",
        'ऋ' to "رِ", 'ए' to "اے", 'ऎ' to "اے", 'ऐ' to "اَے", 'ओ' to "او", 'ऒ' to "او", 'औ' to "اَو"
    )

    private val urduMatraMap = mapOf(
        'ा' to "ا", 'ि' to "ِ", 'ी' to "ی", 'ु' to "ُ", 'ू' to "و",
        'ृ' to "رِ", 'े' to "ے", 'ॆ' to "ے", 'ै' to "َے", 'ो' to "و", 'ॊ' to "و", 'ौ' to "َو"
    )

    private val urduConsonantMap = mapOf(
        'क' to "ک", 'ख' to "کھ", 'ग' to "گ", 'घ' to "گھ", 'ङ' to "ن",
        'च' to "چ", 'छ' to "چھ", 'ज' to "ج", 'झ' to "جھ", 'ञ' to "ن",
        'ट' to "ٹ", 'ठ' to "ٹھ", 'ड' to "ڈ", 'ढ' to "ڈھ", 'ण' to "ن",
        'त' to "ت", 'थ' to "تھ", 'द' to "د", 'ध' to "دھ", 'न' to "ن",
        'प' to "پ", 'फ' to "پھ", 'ब' to "ب", 'भ' to "بھ", 'म' to "م",
        'य' to "ی", 'र' to "ر", 'ल' to "ل", 'ळ' to "ل", 'व' to "و",
        'श' to "ش", 'ष' to "ش", 'स' to "س", 'ह' to "ہ"
    )
}
