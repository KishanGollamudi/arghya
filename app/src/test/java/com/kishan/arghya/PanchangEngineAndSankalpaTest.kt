package com.kishan.arghya

import com.kishan.arghya.data.model.CityKshetraDirectory
import com.kishan.arghya.data.model.PanchangDataSource
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.PanchangEngine
import com.kishan.arghya.domain.SankalpaGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar
import java.util.TimeZone

class PanchangEngineAndSankalpaTest {

    @Test
    fun hyderabadVsop87TrikalaSandhyaAndTithiEndTime() {
        val hyderabad = CityKshetraDirectory.findById("hyderabad")
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(2026, Calendar.DECEMBER, 15, 6, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val info = PanchangEngine.compute(hyderabad, cal.timeInMillis)

        assertEquals(PanchangDataSource.VSOP87_OFFLINE, info.dataSource)
        assertTrue(info.sunriseEpochMillis < info.solarNoonEpochMillis)
        assertTrue(info.solarNoonEpochMillis < info.sunsetEpochMillis)
        assertEquals(3, info.sandhyaWindows.size)

        // Exact Trikala Sandhya offsets from VSOP87 topocentric rise/transit/set
        val pratah = info.sandhyaWindows[0]
        val madhya = info.sandhyaWindows[1]
        val sayam = info.sandhyaWindows[2]
        assertEquals(info.sunriseEpochMillis - 48 * 60_000L, pratah.startEpochMillis)
        assertEquals(info.sunriseEpochMillis + 24 * 60_000L, pratah.endEpochMillis)
        assertEquals(info.solarNoonEpochMillis - 24 * 60_000L, madhya.startEpochMillis)
        assertEquals(info.solarNoonEpochMillis + 24 * 60_000L, madhya.endEpochMillis)
        assertEquals(info.sunsetEpochMillis - 24 * 60_000L, sayam.startEpochMillis)
        assertEquals(info.sunsetEpochMillis + 24 * 60_000L, sayam.endEpochMillis)

        // Root-found Tithi end time from searchMoonPhase must be populated
        assertNotNull(info.formattedTithiEnd)
        assertTrue(info.formattedTithiEnd!!.startsWith("ends "))

        // Chitra Paksha (Lahiri) Ayanamsa sanity check for late 2026 (~24.22°)
        val ayanamsa = PanchangEngine.chitraPakshaAyanamsaDeg(cal.timeInMillis)
        assertTrue("Unexpected Ayanamsa: $ayanamsa", ayanamsa in 24.15..24.30)

        val sankalpa = SankalpaGenerator.generate(info, UserProfile())
        assertTrue(sankalpa.devanagariFull.contains("अद्य ब्रह्मणः द्वितीयपरार्धे"))
        assertTrue(sankalpa.devanagariFull.contains("गोल्लमूडि किशन शर्मा"))
        assertTrue(sankalpa.devanagariFull.contains("कण्वस गोत्रः"))
        assertTrue(sankalpa.devanagariFull.contains("कुम्भ राशौ मेष लग्ने शतभिषा नक्षत्रे जातः"))
        assertTrue(sankalpa.iastFull.contains("Kumbha Rāśau Meṣa Lagne Śatabhiṣā Nakṣatre Jātaḥ"))
        assertTrue(sankalpa.devanagariFull.contains("भाग्यनगरे"))
        assertTrue(sankalpa.devanagariFull.contains(info.yoga.devanagari))
        assertTrue(sankalpa.devanagariFull.contains(info.karana.devanagari))
        assertFalse(containsTeluguScript(sankalpa.devanagariFull))
    }

    @Test
    fun londonTopocentricKshetraAndSankalpa() {
        val london = CityKshetraDirectory.findById("london")
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Europe/London")).apply {
            set(2026, Calendar.DECEMBER, 15, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val info = PanchangEngine.compute(london, cal.timeInMillis)
        assertTrue(info.sunriseEpochMillis < info.solarNoonEpochMillis)
        assertTrue(info.solarNoonEpochMillis < info.sunsetEpochMillis)

        val sankalpa = SankalpaGenerator.generate(info, UserProfile())
        assertTrue(sankalpa.devanagariFull.contains("लण्डन नगरे"))
        assertTrue(sankalpa.devanagariFull.contains("क्रौञ्चद्वीपे"))
    }

    @Test
    fun bundledAssetsContainRequiredStotrasAndZeroTelugu() {
        val slokasFile = File("src/main/assets/slokas.json")
        val gotrasFile = File("src/main/assets/gotra_pravara.json")
        assertTrue(slokasFile.exists())
        assertTrue(gotrasFile.exists())

        val slokasText = slokasFile.readText(Charsets.UTF_8)
        val gotrasText = gotrasFile.readText(Charsets.UTF_8)

        val requiredTitles = listOf(
            "संकटनाशन गणेश स्तोत्रम्",
            "महालक्ष्मी अष्टकम्",
            "हनुमान चालीसा",
            "घोर कष्टोद्धारण स्तोत्रम्",
            "सिद्ध मङ्गल स्तोत्रम्",
            "श्री सूक्तम्",
            "पुरुष सूक्तम्",
            "श्री विष्णु सहस्रनाम स्तोत्रम्",
            "कालभैरवाष्टकम्"
        )
        requiredTitles.forEach { title ->
            assertTrue("Missing stotra: $title", slokasText.contains(title))
        }
        assertFalse("Telugu script found in slokas.json", containsTeluguScript(slokasText))
        assertFalse("Telugu script found in gotra_pravara.json", containsTeluguScript(gotrasText))
    }

    private fun containsTeluguScript(text: String): Boolean =
        text.any { it.code in 0x0C00..0x0C7F }
}
