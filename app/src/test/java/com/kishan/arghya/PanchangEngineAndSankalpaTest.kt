package com.kishan.arghya

import com.kishan.arghya.data.model.CityKshetraDirectory
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.PanchangDataSource
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.BirthChartCalculator
import com.kishan.arghya.domain.DevanagariTransliterator
import com.kishan.arghya.domain.PanchangEngine
import com.kishan.arghya.domain.SankalpaGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

        // Verify personalized Sankalpa with Rashi, Lagna & Nakshatra
        val customProfile = UserProfile(
            nameDevanagari = "अर्जुन",
            nameIast = "Arjuna",
            suffixDevanagari = "शर्मा",
            suffixIast = "Śarmā",
            gotraDevanagari = "कण्वस गोत्रः",
            gotraIast = "Kaṇvasa Gotraḥ",
            pravaraDevanagari = "आङ्गिरस, आजमीढ, काण्व त्रयार्षेय प्रवरान्वित",
            pravaraIast = "Āṅgirasa, Ājamīḍha, Kāṇva Trayārṣeya Pravarānvita",
            janmaRashiDevanagari = "कुम्भ",
            janmaRashiIast = "Kumbha",
            janmaLagnaDevanagari = "मेष",
            janmaLagnaIast = "Meṣa",
            janmaNakshatraDevanagari = "शतभिषा",
            janmaNakshatraIast = "Śatabhiṣā"
        )
        val sankalpa = SankalpaGenerator.generate(info, customProfile)
        assertTrue(sankalpa.devanagariFull.contains("अद्य ब्रह्मणः द्वितीयपरार्धे"))
        assertTrue(sankalpa.devanagariFull.contains("अर्जुन शर्मा"))
        assertTrue(sankalpa.devanagariFull.contains("कण्वस गोत्रः"))
        assertTrue(sankalpa.devanagariFull.contains("कुम्भ राशौ मेष लग्ने शतभिषा नक्षत्रे जातः"))
        assertTrue(sankalpa.iastFull.contains("Kumbha Rāśau Meṣa Lagne Śatabhiṣā Nakṣatre Jātaḥ"))
        assertTrue(sankalpa.devanagariFull.contains("भाग्यनगरे"))
        assertTrue(sankalpa.devanagariFull.contains(info.yoga.devanagari))
        assertTrue(sankalpa.devanagariFull.contains(info.karana.devanagari))
        assertFalse(containsTeluguScript(sankalpa.devanagariFull))

        // Verify neutral default UserProfile (when onboarding is skipped) formats cleanly with no dangling punctuation
        val defaultSankalpa = SankalpaGenerator.generate(info, UserProfile())
        assertTrue(defaultSankalpa.devanagariFull.contains("साधकः नामधेयस्य मम"))
        assertFalse(defaultSankalpa.devanagariFull.contains(", ,"))
        assertFalse(defaultSankalpa.devanagariFull.contains("जातः"))
    }

    @Test
    fun offlineBirthChartCalculatorComputesSiderealRashiNakshatraPadaAndLagna() {
        val morningChart = BirthChartCalculator.calculate(
            year = 1995,
            month1Based = 5,
            dayOfMonth = 14,
            hour24 = 6,
            minute = 15,
            latitude = 17.3850,
            longitude = 78.4867,
            timeZoneId = "Asia/Kolkata"
        )
        assertTrue(morningChart.rashiIndex1Based in 1..12)
        assertTrue(morningChart.nakshatraIndex1Based in 1..27)
        assertTrue(morningChart.nakshatraPada in 1..4)
        assertTrue(morningChart.lagnaIndex1Based in 1..12)
        assertTrue(morningChart.ayanamsaDegrees in 23.5..24.1)

        // 12 hours later at the same location, Lagna must have moved ~6 signs across the zodiac
        val eveningChart = BirthChartCalculator.calculate(
            year = 1995,
            month1Based = 5,
            dayOfMonth = 14,
            hour24 = 18,
            minute = 15,
            latitude = 17.3850,
            longitude = 78.4867,
            timeZoneId = "Asia/Kolkata"
        )
        assertNotEquals(morningChart.lagnaIndex1Based, eveningChart.lagnaIndex1Based)

        // High-latitude London birth chart calculation must also succeed cleanly
        val londonChart = BirthChartCalculator.calculate(
            year = 2000,
            month1Based = 1,
            dayOfMonth = 1,
            hour24 = 12,
            minute = 0,
            latitude = 51.5072,
            longitude = -0.1276,
            timeZoneId = "Europe/London"
        )
        assertTrue(londonChart.rashiIndex1Based in 1..12)
        assertTrue(londonChart.nakshatraIndex1Based in 1..27)
        assertTrue(londonChart.nakshatraPada in 1..4)
        assertTrue(londonChart.lagnaIndex1Based in 1..12)
    }

    @Test
    fun devanagariTransliteratorHandlesCommonNamesCleanly() {
        assertEquals("अर्जुन शर्मा", DevanagariTransliterator.transliterate("Arjun Sharma"))
        assertEquals("प्रिया देवी", DevanagariTransliterator.transliterate("Priya Devi"))
        assertEquals("राम कृष्ण", DevanagariTransliterator.transliterate("Rama Krishna"))
        assertFalse(containsTeluguScript(DevanagariTransliterator.transliterate("Vikram Aditya")))
        assertEquals(
            "कण्वस गोत्रम्",
            DevanagariTransliterator.transliterateToDevanagari("Kanvasa gotram")
        )
        assertEquals(
            "कण्वस गोत्रः",
            DevanagariTransliterator.transliterateToDevanagari("Kanvasa gotra")
        )
        assertEquals(
            "प्रवरान्वित",
            DevanagariTransliterator.transliterateToDevanagari("pravaranvita")
        )
        assertEquals(
            "काश्यप",
            DevanagariTransliterator.transliterateToDevanagari("Kāśyapa")
        )
    }

    @Test
    fun birthChartInputAndFamilyProfilePreserveBirthDetails() {
        val profile = UserProfile(
            birthDateIso = "2001-08-19",
            birthTime24 = "14:25",
            birthPlaceName = "London",
            birthLatitude = 51.5072,
            birthLongitude = -0.1276,
            birthTimezoneId = "Europe/London"
        )
        val input = BirthChartCalculator.inputFor(profile)

        assertEquals(profile.birthDateIso, input.birthDateIso)
        assertEquals(profile.birthTime24, input.birthTime24)
        assertEquals(profile.birthPlaceName, input.birthPlace.name)
        assertEquals(profile.birthLatitude, input.birthPlace.latitude, 0.0)
        assertEquals(profile.birthLongitude, input.birthPlace.longitude, 0.0)
        assertEquals(profile.birthTimezoneId, input.birthPlace.timeZoneId)

        val chart = BirthChartCalculator.calculate(input)
        val familyProfile = FamilyProfileEntity(
            nameDevanagari = "अर्जुन",
            nameIast = "Arjuna",
            janmaNakshatraDevanagari = chart.nakshatra.devanagari,
            janmaNakshatraIast = chart.nakshatra.iast,
            janmaNakshatraPada = chart.nakshatraPada,
            janmaRashiDevanagari = chart.rashi.devanagari,
            janmaRashiIast = chart.rashi.iast,
            janmaLagnaDevanagari = chart.lagna.devanagari,
            janmaLagnaIast = chart.lagna.iast,
            birthDateIso = input.birthDateIso,
            birthTime24 = input.birthTime24,
            birthPlaceName = input.birthPlace.name,
            birthLatitude = input.birthPlace.latitude,
            birthLongitude = input.birthPlace.longitude,
            birthTimezoneId = input.birthPlace.timeZoneId
        ).applyOnto(UserProfile())

        assertEquals(profile.birthDateIso, familyProfile.birthDateIso)
        assertEquals(profile.birthTime24, familyProfile.birthTime24)
        assertEquals(profile.birthPlaceName, familyProfile.birthPlaceName)
        assertEquals(profile.birthLatitude, familyProfile.birthLatitude, 0.0)
        assertEquals(profile.birthLongitude, familyProfile.birthLongitude, 0.0)
        assertEquals(profile.birthTimezoneId, familyProfile.birthTimezoneId)
        assertEquals(chart.nakshatraPada, familyProfile.janmaNakshatraPada)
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
    fun bundledAssetsContainRequiredStotrasGeneralSmartaAndZeroTelugu() {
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
            "कालभैरवाष्टकम्",
            "गायत्री ध्यानम् (स्मरणम्)"
        )
        requiredTitles.forEach { title ->
            assertTrue("Missing stotra: $title", slokasText.contains(title))
        }
        assertTrue(slokasText.contains("\"id\": \"gayatri_dhyana_smarana\""))
        assertTrue(slokasText.contains("Sandhya Vandana · Before Gayatri Japa"))
        assertTrue(slokasText.contains("muktāvidrumahemanīladhavalacchāyair mukhaistrīkṣaṇair-"))
        assertTrue(slokasText.contains("शङ्खं चक्रमथारविन्दयुगलं हस्तैर्वहन्तीं भजे ॥"))
        assertTrue("Missing General Smarta in gotra_pravara.json", gotrasText.contains("General Smarta"))
        // Verify Vedic Swara marks (Udatta/Svarita ॑, Anudatta ॒, Dirgha Svarita ᳚) are bundled in Suktas
        assertTrue("Missing Anudatta swara mark", slokasText.contains('\u0952'))
        assertTrue("Missing Svarita swara mark", slokasText.contains('\u0951'))
        assertTrue("Missing Dirgha Svarita swara mark", slokasText.contains('\u1CDA'))
        assertFalse("Telugu script found in slokas.json", containsTeluguScript(slokasText))
        assertFalse("Telugu script found in gotra_pravara.json", containsTeluguScript(gotrasText))
    }

    @Test
    fun vrataAlertsDetectAllSixObservances() {
        assertEquals("एकादशी", PanchangEngine.detectVrataAlert(11)?.nameDevanagari)
        assertEquals("एकादशी", PanchangEngine.detectVrataAlert(26)?.nameDevanagari)
        assertEquals("प्रदोष व्रत", PanchangEngine.detectVrataAlert(13)?.nameDevanagari)
        assertEquals("प्रदोष व्रत", PanchangEngine.detectVrataAlert(28)?.nameDevanagari)
        assertEquals("पूर्णिमा", PanchangEngine.detectVrataAlert(15)?.nameDevanagari)
        assertEquals("अमावस्या", PanchangEngine.detectVrataAlert(30)?.nameDevanagari)
        assertEquals("संकष्टी चतुर्थी", PanchangEngine.detectVrataAlert(19)?.nameDevanagari)
        assertEquals("मासिक शिवरात्रि", PanchangEngine.detectVrataAlert(29)?.nameDevanagari)
        assertEquals(null, PanchangEngine.detectVrataAlert(2))
    }

    @Test
    fun muhurtaKaalaWeekdaySegmentsAndAbhijitExact() {
        val tz = TimeZone.getTimeZone("Asia/Kolkata")
        val sunrise = 6 * 3_600_000L
        val sunset = 18 * 3_600_000L // 12-hour daytime => segment = 90 mins, abhijit half-width = 24 mins
        val noon = 12 * 3_600_000L
        val dayDur = sunset - sunrise
        val seg = dayDur / 8L

        // Monday: Rahu=2nd, Yama=4th, Gulika=6th
        val mon = PanchangEngine.computeMuhurtaKaala(sunrise, noon, sunset, noon, Calendar.MONDAY, tz)
        assertEquals(sunrise + 1 * seg, mon.rahuKaal.startEpochMillis)
        assertEquals(sunrise + 2 * seg, mon.rahuKaal.endEpochMillis)
        assertEquals(sunrise + 3 * seg, mon.yamagandam.startEpochMillis)
        assertEquals(sunrise + 4 * seg, mon.yamagandam.endEpochMillis)
        assertEquals(sunrise + 5 * seg, mon.gulikaKaal.startEpochMillis)
        assertEquals(sunrise + 6 * seg, mon.gulikaKaal.endEpochMillis)
        assertEquals(noon - dayDur / 30L, mon.abhijitMuhurta.startEpochMillis)
        assertEquals(noon + dayDur / 30L, mon.abhijitMuhurta.endEpochMillis)
        assertTrue(mon.abhijitMuhurta.isActive)

        // Sunday: Rahu=8th, Yama=5th, Gulika=7th
        val sun = PanchangEngine.computeMuhurtaKaala(sunrise, noon, sunset, sunrise, Calendar.SUNDAY, tz)
        assertEquals(sunrise + 7 * seg, sun.rahuKaal.startEpochMillis)
        assertEquals(sunrise + 4 * seg, sun.yamagandam.startEpochMillis)
        assertEquals(sunrise + 6 * seg, sun.gulikaKaal.startEpochMillis)
    }

    @Test
    fun travelAutoKshetraMappingIndiaAndUkEurope() {
        assertTrue(CityKshetraDirectory.findById("hyderabad").kshetraDevanagari.contains("गोदावरी-कृष्णयोर्मध्ये, भाग्यनगरे"))
        assertTrue(CityKshetraDirectory.findById("bengaluru").kshetraDevanagari.contains("कावेरी-पिनाकिनी मध्ये, बेङ्गलूरु नगरे"))
        assertTrue(CityKshetraDirectory.findById("chennai").kshetraDevanagari.contains("वेगवती-पयस्विनी मध्ये, चेन्नपुरी नगरे"))
        assertTrue(CityKshetraDirectory.findById("mumbai").kshetraDevanagari.contains("अपरान्ते, मुम्बापुरी नगरे"))
        assertTrue(CityKshetraDirectory.findById("delhi").kshetraDevanagari.contains("इन्द्रप्रस्थ (देहली) नगरे"))
        assertTrue(CityKshetraDirectory.findById("varanasi").kshetraDevanagari.contains("वाराणसी महाक्षेत्रे"))
        assertTrue(CityKshetraDirectory.findById("tirupati").kshetraDevanagari.contains("सुवर्णमुखरी तीरे, श्रीवेङ्कटाचल क्षेत्रे"))

        val euIds = listOf(
            "london", "manchester", "birmingham", "edinburgh", "dublin",
            "frankfurt", "berlin", "amsterdam", "paris", "zurich", "stockholm"
        )
        euIds.forEach { id ->
            val city = CityKshetraDirectory.findById(id)
            assertEquals(id, city.id)
            assertTrue("Missing क्रौञ्चद्वीपे for $id", city.kshetraDevanagari.contains("क्रौञ्चद्वीपे"))
            assertTrue("Missing पश्चिमदेशे for $id", city.kshetraDevanagari.contains("पश्चिमदेशे"))
        }

        // Reverse-geocoded European city not in catalog falls back cleanly to क्रौञ्चद्वीपे, पश्चिमदेशे
        val vienna = CityKshetraDirectory.resolveForCoordinates(
            latitude = 48.2082,
            longitude = 16.3738,
            timeZoneId = "Europe/Vienna",
            locality = "Vienna",
            countryCode = "AT"
        )
        assertTrue(vienna.kshetraDevanagari.contains("क्रौञ्चद्वीपे, पश्चिमदेशे"))
    }

    @Test
    fun personalAlignmentWrapsTaraAndChandraCounts() {
        val city = CityKshetraDirectory.findById("hyderabad")
        val at = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(2026, Calendar.DECEMBER, 16, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val panchang = PanchangEngine.compute(city, at)
        val nakshatraIndex = PanchangEngine.NAKSHATRAS.indexOf(panchang.nakshatra)
        val rashiIndex = (panchang.moonSiderealLongitude / 30.0).toInt()
        val sameDayProfile = UserProfile(
            janmaNakshatraIast = panchang.nakshatra.iast,
            janmaRashiDevanagari = PanchangEngine.RASHIS[rashiIndex].devanagari
        )
        val sameDayAlignment = requireNotNull(PanchangEngine.personalAlignment(sameDayProfile, panchang))
        assertEquals(1, sameDayAlignment.tarabalam)
        assertEquals(1, sameDayAlignment.chandrabalam)

        val profile = UserProfile(
            janmaNakshatraDevanagari = PanchangEngine.NAKSHATRAS[(nakshatraIndex + 1) % 27].devanagari,
            janmaRashiIast = PanchangEngine.RASHIS[(rashiIndex + 1) % 12].iast
        )

        val alignment = requireNotNull(PanchangEngine.personalAlignment(profile, panchang))
        assertEquals(9, alignment.tarabalam)
        assertEquals(12, alignment.chandrabalam)
        assertNull(PanchangEngine.personalAlignment(UserProfile(), panchang))
    }

    @Test
    fun devanagariToTeluguMapsScriptCharactersAndPreservesLatin() {
        assertEquals("నమః। · 108", DevanagariTransliterator.devanagariToTelugu("नमः। · 108"))
        assertEquals("ఓం", DevanagariTransliterator.devanagariToTelugu("ॐ"))
        val gayatriDhyanaTelugu = DevanagariTransliterator.devanagariToTelugu(
            "मुक्ताविद्रुमहेमनीलधवलच्छायैर्मुखैस्त्रीक्षणै-\n" +
                "र्युक्तामिन्दुनिबद्धरत्नमुकुटां तत्त्वार्थवर्णात्मिकाम् ।\n" +
                "गायत्रीं वरदाभयाङ्कुशकशाः शुभ्रं कपालं गुणं\n" +
                "शङ्खं चक्रमथारविन्दयुगलं हस्तैर्वहन्तीं भजे ॥"
        )
        assertTrue(containsTeluguScript(gayatriDhyanaTelugu))
    }

    private fun containsTeluguScript(text: String): Boolean =
        text.any { it.code in 0x0C00..0x0C7F }
}
