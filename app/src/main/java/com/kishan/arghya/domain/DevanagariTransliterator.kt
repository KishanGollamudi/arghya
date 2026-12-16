package com.kishan.arghya.domain

import java.util.Locale

/**
 * Lightweight, 100% offline phonetic Latin-to-Devanagari transliterator for Indian personal names
 * and Upadhis (e.g., "Arjun Sharma" -> "अर्जुन शर्मा", "Priya Devi" -> "प्रिया देवी").
 * Users can always fine-tune the resulting Devanagari field directly.
 */
object DevanagariTransliterator {

    private val independentVowels = listOf(
        "aa" to "आ", "ii" to "ई", "uu" to "ऊ", "ai" to "ऐ", "au" to "औ", "ee" to "ई", "oo" to "ऊ",
        "ri" to "ऋ", "a" to "अ", "i" to "इ", "u" to "उ", "e" to "ए", "o" to "ओ"
    )

    private val vowelMatras = listOf(
        "aa" to "ा", "ii" to "ी", "uu" to "ू", "ai" to "ै", "au" to "ौ", "ee" to "ी", "oo" to "ू",
        "a" to "", "i" to "ि", "u" to "ु", "e" to "े", "o" to "ो"
    )

    private val consonants = listOf(
        "ksh" to "क्ष", "shr" to "श्र", "gya" to "ज्ञ", "chh" to "छ",
        "kh" to "ख", "gh" to "घ", "ng" to "ङ",
        "ch" to "च", "jh" to "झ",
        "th" to "थ", "dh" to "ध",
        "ph" to "फ", "bh" to "भ",
        "sh" to "श", "zh" to "झ",
        "k" to "क", "g" to "ग", "c" to "क",
        "j" to "ज", "t" to "त", "d" to "द", "n" to "न",
        "p" to "प", "f" to "फ", "b" to "ब", "m" to "म",
        "y" to "य", "r" to "र", "l" to "ल", "v" to "व", "w" to "व",
        "s" to "स", "h" to "ह", "q" to "क", "z" to "ज", "x" to "क्स"
    )

    private val commonWordOverrides = mapOf(
        "sharma" to "शर्मा",
        "sarma" to "शर्मा",
        "verma" to "वर्मा",
        "varma" to "वर्मा",
        "devi" to "देवी",
        "krishna" to "कृष्ण",
        "kishan" to "किशन",
        "sri" to "श्री",
        "shri" to "श्री",
        "lakshmi" to "लक्ष्मी",
        "vishnu" to "विष्णु",
        "shiva" to "शिव",
        "rama" to "राम",
        "ram" to "राम",
        "arjun" to "अर्जुन",
        "priya" to "प्रिया",
        "iyer" to "अय्यर",
        "iyengar" to "अय्यंगार",
        "rao" to "राव",
        "reddy" to "रेड्डी",
        "shastri" to "शास्त्री",
        "sastri" to "शास्त्री",
        "acharya" to "आचार्य",
        "bhat" to "भट्ट",
        "bhatt" to "भट्ट",
        "joshi" to "जोशी",
        "kulkarni" to "कुलकर्णी",
        "deshpande" to "देशपाण्डे",
        "mishra" to "मिश्र",
        "tiwari" to "तिवारी",
        "pandey" to "पाण्डेय",
        "dubey" to "दुबे",
        "singh" to "सिंह",
        "patel" to "पटेल",
        "nair" to "नायर",
        "menon" to "मेनन",
        "pillai" to "पिल्लै",
        "subramanian" to "सुब्रमण्यन्",
        "kanvasa" to "कण्वस",
        "kaashyapa" to "काश्यप",
        "kashyapa" to "काश्यप",
        "gotram" to "गोत्रम्",
        "gotra" to "गोत्रः",
        "gotrah" to "गोत्रः",
        "pravaranvita" to "प्रवरान्वित",
        "trayarsheya" to "त्रयार्षेय",
        "rishi" to "ऋषि",
        "venkatesh" to "वेङ्कटेश",
        "venkata" to "वेङ्कट",
        "srinivas" to "श्रीनिवास",
        "srinivasan" to "श्रीनिवासन्",
        "narayanan" to "नारायणन्",
        "narayana" to "नारायण",
        "prasad" to "प्रसाद",
        "kumar" to "कुमार",
        "kumari" to "कुमारी"
    )

    fun transliterate(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        // If already Devanagari, return unchanged
        if (trimmed.any { it.code in 0x0900..0x097F }) return trimmed

        val normalized = normalizeIast(trimmed)
        return normalized.split(Regex("\\s+")).joinToString(" ") { word ->
            transliterateWord(word)
        }
    }

    fun transliterateToDevanagari(input: String): String = transliterate(input)

    fun devanagariToTelugu(input: String): String = buildString(input.length) {
        input.forEach { char ->
            val code = char.code
            append(
                when (code) {
                    0x0950 -> "ఓం"
                    in 0x0900..0x094F, in 0x0966..0x096F -> (code + 0x300).toChar()
                    else -> char
                }
            )
        }
    }

    private fun transliterateWord(rawWord: String): String {
        val lower = rawWord.lowercase(Locale.US)
        commonWordOverrides[lower]?.let { return it }

        val sb = StringBuilder()
        var i = 0
        val n = lower.length

        while (i < n) {
            val ch = lower[i]
            if (!ch.isLetter()) {
                sb.append(rawWord[i])
                i++
                continue
            }

            // Check consonant match first
            val consMatch = consonants.firstOrNull { lower.startsWith(it.first, i) }
            if (consMatch != null) {
                sb.append(consMatch.second)
                i += consMatch.first.length

                // Check following vowel matra
                val matraMatch = vowelMatras.firstOrNull { lower.startsWith(it.first, i) }
                if (matraMatch != null) {
                    sb.append(matraMatch.second)
                    i += matraMatch.first.length
                } else if (i < n && lower[i].isLetter()) {
                    // Consonant cluster -> add halant (virama)
                    sb.append('्')
                }
                continue
            }

            // Independent vowel
            val vowelMatch = independentVowels.firstOrNull { lower.startsWith(it.first, i) }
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

    private fun normalizeIast(input: String): String = buildString(input.length) {
        input.forEach { char ->
            append(
                when (char) {
                    'ā', 'Ā' -> "aa"
                    'ī', 'Ī' -> "ii"
                    'ū', 'Ū' -> "uu"
                    'ṛ', 'Ṛ' -> "ri"
                    'ṝ', 'Ṝ' -> "rii"
                    'ḷ', 'Ḷ' -> "li"
                    'ḹ', 'Ḹ' -> "lii"
                    'ṅ', 'Ṅ' -> "ng"
                    'ñ', 'Ñ' -> "ny"
                    'ṭ', 'Ṭ' -> "t"
                    'ḍ', 'Ḍ' -> "d"
                    'ṇ', 'Ṇ' -> "n"
                    'ś', 'Ś', 'ṣ', 'Ṣ' -> "sh"
                    'ḥ', 'Ḥ' -> "h"
                    'ṃ', 'Ṃ', 'ṁ', 'Ṁ' -> "m"
                    else -> char
                }
            )
        }
    }
}
