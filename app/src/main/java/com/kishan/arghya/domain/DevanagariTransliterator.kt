package com.kishan.arghya.domain

import java.util.Locale

/**
 * Lightweight, 100% offline phonetic Latin-to-Devanagari transliterator for Indian personal names
 * and Upadhis (e.g., "Arjun Sharma" -> "अर्जुन शर्मा", "Priya Devi" -> "प्रिया देवी").
 * Users can always fine-tune the resulting Devanagari field directly.
 */
object DevanagariTransliterator {

    private val independentVowels = listOf(
        "aa" to "आ", "ai" to "ऐ", "au" to "औ", "ee" to "ई", "oo" to "ऊ",
        "ri" to "ऋ", "a" to "अ", "i" to "इ", "u" to "उ", "e" to "ए", "o" to "ओ"
    )

    private val vowelMatras = listOf(
        "aa" to "ा", "ai" to "ै", "au" to "ौ", "ee" to "ी", "oo" to "ू",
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
        "venkatesh" to "वेङ्कटेश",
        "venkata" to "वेङ्कट",
        "srinivas" to "श्रीनिवास",
        "srinivasan" to "श्रीनिवासन्",
        "narayanan" to "नारायणन्",
        "narayana" to "नारायण",
        "prasad" to "प्रसाद",
        "kumar" to "कुमार",
        "kumari" to "कुमारी",
        "devotee" to "साधकः",
        // Vedic lineage, Gotra & Pravara terms
        "gotram" to "गोत्रम्",
        "gotra" to "गोत्रः",
        "gotrah" to "गोत्रः",
        "gotraḥ" to "गोत्रः",
        "pravaranvita" to "प्रवरान्वित",
        "pravaranvitah" to "प्रवरान्वितः",
        "pravara" to "प्रवर",
        "trayarsheya" to "त्रयार्षेय",
        "trayarshaya" to "त्रयार्षेय",
        "pancharsheya" to "पञ्चार्षेय",
        "pancharshaya" to "पञ्चार्षेय",
        "saptarsheya" to "सप्तार्षेय",
        "ekarsheya" to "एकार्षेय",
        "sutra" to "सूत्रम्",
        "sutram" to "सूत्रम्",
        "shakha" to "शाखा",
        "sakha" to "शाखा",
        "kanvasa" to "कण्वस",
        "kashyapa" to "काश्यप",
        "bharadwaja" to "भारद्वाज",
        "bharadvaja" to "भारद्वाज",
        "vasishta" to "वसिष्ठ",
        "vasishtha" to "वसिष्ठ",
        "vasistha" to "वसिष्ठ",
        "kaundinya" to "कौण्डिन्य",
        "atreya" to "आत्रेय",
        "srivatsa" to "श्रीवत्स",
        "harita" to "हरित",
        "haritasa" to "हरितस",
        "kaushika" to "कौशिक",
        "kausika" to "कौशिक",
        "gautama" to "गौतम",
        "sandilya" to "शाण्डिल्य",
        "shandilya" to "शाण्डिल्य",
        "gargya" to "गार्ग्य",
        "maudgalya" to "मौद्गल्य",
        "mudgala" to "मुद्गल",
        "vishwamitra" to "विश्वामित्र",
        "visvamitra" to "विश्वामित्र",
        "jamadagni" to "जमदग्नि",
        "angirasa" to "आङ्गिरस",
        "barhaspatya" to "बार्हस्पत्य",
        "avatsara" to "आवत्सार",
        "naidhruva" to "नैध्रुव",
        "bhargava" to "भार्गव",
        "cyavana" to "च्यावन",
        "chyavana" to "च्यावन",
        "apnavana" to "आप्नवान",
        "aurva" to "और्व",
        "jamadagnya" to "जामदग्न्य",
        "maitravaruna" to "मैत्रावरुण"
    )

    fun transliterate(input: String): String {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return ""
        // If already Devanagari, return unchanged
        if (trimmed.any { it.code in 0x0900..0x097F }) return trimmed

        return trimmed.split(Regex("\\s+")).joinToString(" ") { word ->
            // Preserve trailing comma/punctuation while transliterating the word stem
            val leading = word.takeWhile { !it.isLetter() }
            val trailing = word.takeLastWhile { !it.isLetter() }
            val stem = word.drop(leading.length).dropLast(trailing.length)
            if (stem.isEmpty()) word else leading + transliterateWord(stem) + trailing
        }
    }

    private fun foldIastToAscii(input: String): String = input
        .lowercase(Locale.US)
        .replace('ā', 'a')
        .replace('ī', 'i')
        .replace('ū', 'u')
        .replace('ṛ', 'r')
        .replace('ṝ', 'r')
        .replace('ḷ', 'l')
        .replace('ṅ', 'n')
        .replace('ñ', 'n')
        .replace('ṭ', 't')
        .replace('ḍ', 'd')
        .replace('ṇ', 'n')
        .replace('ś', 's')
        .replace('ṣ', 's')
        .replace('ḥ', 'h')
        .replace('ṃ', 'm')
        .replace('ṁ', 'm')

    private fun transliterateWord(rawWord: String): String {
        val exactLower = rawWord.lowercase(Locale.US)
        commonWordOverrides[exactLower]?.let { return it }
        val lower = foldIastToAscii(rawWord)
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
}
