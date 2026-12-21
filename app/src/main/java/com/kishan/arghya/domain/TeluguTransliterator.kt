package com.kishan.arghya.domain

import java.util.Locale

/**
 * Lightweight, 100% offline phonetic Latin-to-Telugu transliterator for Indian personal names
 * and Vedic lineage terms (e.g., "Arjun Sharma" -> "అర్జున్ శర్మ", "Kishan" -> "కిషన్").
 * Users can always edit the resulting Telugu field directly.
 */
object TeluguTransliterator {

    private val independentVowels = listOf(
        "aa" to "ఆ", "ai" to "ఐ", "au" to "ఔ", "ee" to "ఈ", "oo" to "ఊ",
        "ri" to "ఋ", "a" to "అ", "i" to "ఇ", "u" to "ఉ", "e" to "ఎ", "o" to "ఒ"
    )

    private val vowelMatras = listOf(
        "aa" to "ా", "ai" to "ై", "au" to "ౌ", "ee" to "ీ", "oo" to "ూ",
        "a" to "", "i" to "ి", "u" to "ు", "e" to "ె", "o" to "ొ"
    )

    private val consonants = listOf(
        "ksh" to "క్ష", "shr" to "శ్ర", "gya" to "జ్ఞ", "chh" to "ఛ",
        "kh" to "ఖ", "gh" to "ఘ", "ng" to "ఙ",
        "ch" to "చ", "jh" to "ఝ",
        "th" to "థ", "dh" to "ధ",
        "ph" to "ఫ", "bh" to "భ",
        "sh" to "శ", "zh" to "ఝ",
        "k" to "క", "g" to "గ", "c" to "క",
        "j" to "జ", "t" to "త", "d" to "ద", "n" to "న",
        "p" to "ప", "f" to "ఫ", "b" to "బ", "m" to "మ",
        "y" to "య", "r" to "ర", "l" to "ల", "v" to "వ", "w" to "వ",
        "s" to "స", "h" to "హ", "q" to "క", "z" to "జ", "x" to "క్స"
    )

    private val commonWordOverrides = mapOf(
        "sharma" to "శర్మ",
        "sarma" to "శర్మ",
        "verma" to "వర్మ",
        "varma" to "వర్మ",
        "devi" to "దేవి",
        "krishna" to "కృష్ణ",
        "kishan" to "కిషన్",
        "sri" to "శ్రీ",
        "shri" to "శ్రీ",
        "lakshmi" to "లక్ష్మీ",
        "vishnu" to "విష్ణు",
        "shiva" to "శివ",
        "rama" to "రామ",
        "ram" to "రామ",
        "arjun" to "అర్జున్",
        "priya" to "ప్రియా",
        "iyer" to "అయ్యర్",
        "iyengar" to "అయ్యంగార్",
        "rao" to "రావు",
        "reddy" to "రెడ్డి",
        "shastri" to "శాస్త్రి",
        "sastri" to "శాస్త్రి",
        "acharya" to "ఆచార్య",
        "bhat" to "భట్",
        "bhatt" to "భట్",
        "joshi" to "జోషి",
        "kulkarni" to "కులకర్ణి",
        "deshpande" to "దేశ్‌పాండే",
        "mishra" to "మిశ్ర",
        "tiwari" to "తివారీ",
        "pandey" to "పాండే",
        "dubey" to "దుబే",
        "singh" to "సింగ్",
        "patel" to "పటేల్",
        "nair" to "నాయర్",
        "menon" to "మీనన్",
        "pillai" to "పిళ్లై",
        "subramanian" to "సుబ్రమణ్యన్",
        "venkatesh" to "వెంకటేశ్",
        "venkata" to "వెంకట",
        "srinivas" to "శ్రీనివాస్",
        "srinivasan" to "శ్రీనివాసన్",
        "narayanan" to "నారాయణన్",
        "narayana" to "నారాయణ",
        "prasad" to "ప్రసాద్",
        "kumar" to "కుమార్",
        "kumari" to "కుమారి",
        "devotee" to "సాధకః",
        "gotram" to "గోత్రం",
        "gotra" to "గోత్రః",
        "gotrah" to "గోత్రః",
        "pravaranvita" to "ప్రవరాన్విత",
        "pravara" to "ప్రవర",
        "sutra" to "సూత్రం",
        "shakha" to "శాఖ"
    )

    fun transliterate(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        // If already Telugu script, return unchanged
        if (trimmed.any { it.code in 0x0C00..0x0C7F }) return trimmed

        return trimmed.split(Regex("\\s+")).joinToString(" ") { word ->
            transliterateWord(word)
        }
    }

    /**
     * Converts Sanskrit Devanagari text directly to Telugu script using the parallel Unicode
     * Indic block layout (+0x0300) so generated Sankalpas preserve exact Sandhi & orthography.
     * Devanagari-only Vedic swara combining marks are omitted to prevent missing glyphs in Telugu.
     */
    fun devanagariToTelugu(input: String): String {
        val sb = StringBuilder(input.length + 8)
        for (ch in input) {
            val code = ch.code
            when {
                code == 0x0950 -> sb.append("ఓం")
                code == 0x0964 -> sb.append('|')
                code == 0x0965 -> sb.append("||")
                code == 0x0951 || code == 0x0952 || code == 0x1CDA -> Unit // omit Devanagari swara marks in Telugu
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
                    code in 0x0960..0x0963 -> sb.append((code + 0x0300).toChar())
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun transliterateWord(rawWord: String): String {
        val normalized = rawWord.lowercase(Locale.US)
        commonWordOverrides[normalized]?.let { return it }

        val sb = StringBuilder()
        var i = 0
        val n = normalized.length

        while (i < n) {
            val ch = normalized[i]
            if (!ch.isLetter()) {
                sb.append(rawWord[i])
                i++
                continue
            }

            val consMatch = consonants.firstOrNull { normalized.startsWith(it.first, i) }
            if (consMatch != null) {
                sb.append(consMatch.second)
                i += consMatch.first.length

                val matraMatch = vowelMatras.firstOrNull { normalized.startsWith(it.first, i) }
                if (matraMatch != null) {
                    sb.append(matraMatch.second)
                    i += matraMatch.first.length
                } else if (i < n && normalized[i].isLetter()) {
                    sb.append('్')
                }
                continue
            }

            val vowelMatch = independentVowels.firstOrNull { normalized.startsWith(it.first, i) }
            if (vowelMatch != null) {
                sb.append(vowelMatch.second)
                i += vowelMatch.first.length
                continue
            }

            sb.append(rawWord[i])
            i++
        }
        return sb.toString()
    }
}
