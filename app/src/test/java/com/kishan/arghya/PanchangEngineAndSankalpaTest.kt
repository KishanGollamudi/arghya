package com.kishan.arghya

import com.kishan.arghya.data.local.AchamanamCatalog
import com.kishan.arghya.data.local.RitualRepository
import com.kishan.arghya.data.model.AchamanamType
import com.kishan.arghya.data.model.AppThemeMode
import com.kishan.arghya.data.model.CityKshetraDirectory
import com.kishan.arghya.data.model.FamilyProfileEntity
import com.kishan.arghya.data.model.PanchangDataSource
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.domain.AppStrings
import com.kishan.arghya.domain.AppStringsRegional
import com.kishan.arghya.domain.BirthChartCalculator
import com.kishan.arghya.domain.DevanagariTransliterator
import com.kishan.arghya.domain.IndicLanguage
import com.kishan.arghya.domain.IndicScriptFamily
import com.kishan.arghya.domain.IndicScriptTransliterator
import com.kishan.arghya.domain.PanchangEngine
import com.kishan.arghya.domain.SankalpaGenerator
import com.kishan.arghya.domain.TeluguTransliterator
import com.kishan.arghya.ui.components.buildSwaraAnnotatedString
import com.kishan.arghya.ui.components.containsVedicSwara
import com.kishan.arghya.ui.theme.DarkSwaraPalette
import com.kishan.arghya.ui.theme.LightSwaraPalette
import com.kishan.arghya.ui.theme.resolveIsDarkTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate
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
    fun devanagariAndTeluguTransliteratorsHandleNamesAndGotraCleanly() {
        assertEquals("अर्जुन शर्मा", DevanagariTransliterator.transliterate("Arjun Sharma"))
        assertEquals("प्रिया देवी", DevanagariTransliterator.transliterate("Priya Devi"))
        assertEquals("राम कृष्ण", DevanagariTransliterator.transliterate("Rama Krishna"))
        assertFalse(containsTeluguScript(DevanagariTransliterator.transliterate("Vikram Aditya")))

        val telName = TeluguTransliterator.transliterate("Arjun Sharma")
        assertTrue("Expected Telugu script for name: $telName", containsTeluguScript(telName))
        val telSankalpa = TeluguTransliterator.devanagariToTelugu("ॐ यज्ञोपवीतं परमं पवित्रम् ॥")
        assertTrue(telSankalpa.contains("ఓం"))
        assertTrue(telSankalpa.contains("యజ్ఞోపవీతం"))
        assertTrue(telSankalpa.contains("||"))
    }

    @Test
    fun familyProfileApplyOntoPreservesIdentityAndBirthDetails() {
        val member = FamilyProfileEntity(
            id = 42L,
            relationLabel = "Self",
            nameDevanagari = "अर्जुन",
            nameTelugu = "అర్జున్",
            nameIast = "Arjun",
            ageYears = 31,
            vedaCategory = "Krishna Yajurveda",
            birthDateIso = "1995-05-14",
            birthTime24 = "06:15",
            birthPlaceName = "Hyderabad",
            birthLat = 17.385,
            birthLng = 78.4867,
            birthTimezoneId = "Asia/Kolkata"
        )
        val merged = member.applyOnto(UserProfile())
        assertEquals("అర్జున్", merged.nameTelugu)
        assertEquals(31, merged.ageYears)
        assertEquals("Krishna Yajurveda", merged.vedaCategory)
        assertEquals("1995-05-14", merged.birthDateIso)
        assertEquals("06:15", merged.birthTime24)
        assertEquals("Hyderabad", merged.birthPlaceName)
        assertEquals(17.385, merged.birthLat, 0.0001)
        assertEquals(78.4867, merged.birthLng, 0.0001)
        assertEquals("Asia/Kolkata", merged.birthTimezoneId)
        assertEquals(31, UserProfile.computeAgeFromDob("1995-05-14", LocalDate.of(2026, 12, 20)))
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
            "कालभैरवाष्टकम्"
        )
        requiredTitles.forEach { title ->
            assertTrue("Missing stotra: $title", slokasText.contains(title))
        }
        assertTrue("Missing General Smarta in gotra_pravara.json", gotrasText.contains("General Smarta"))
        assertTrue("Missing cascading vedaTree in gotra_pravara.json", gotrasText.contains("vedaTree"))
        assertTrue("Missing Atharvaveda in gotra_pravara.json", gotrasText.contains("Atharvaveda"))
        // Verify Yagnopavita Dharana entries with Devanagari, Telugu & IAST are bundled
        assertTrue("Missing yagnopavita_achamanam", slokasText.contains("yagnopavita_achamanam"))
        assertTrue("Missing yagnopavita_dharana_mantra", slokasText.contains("yagnopavita_dharana_mantra"))
        assertTrue("Missing yagnopavita_visarjana_mantra", slokasText.contains("yagnopavita_visarjana_mantra"))
        assertTrue("Missing Telugu mantra text for Yagnopavita", slokasText.contains("యజ్ఞోపవీతం పరమం పవిత్రం"))
        // Verify Vedic Swara marks (Udatta/Svarita ॑, Anudatta ॒, Dirgha Svarita ᳚) are bundled in Suktas
        assertTrue("Missing Anudatta swara mark", slokasText.contains('\u0952'))
        assertTrue("Missing Svarita swara mark", slokasText.contains('\u0951'))
        assertTrue("Missing Dirgha Svarita swara mark", slokasText.contains('\u1CDA'))
        // Telugu script is intentionally restricted to the Yagnopavita Dharana entries in slokas.json
        val nonYagnopavitaText = slokasText.substringBefore("\"id\": \"yagnopavita_achamanam\"")
        assertFalse("Unexpected Telugu script outside Yagnopavita in slokas.json", containsTeluguScript(nonYagnopavitaText))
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
        assertEquals(sunrise - 96 * 60_000L, mon.brahmaMuhurta.startEpochMillis)
        assertEquals(sunrise - 48 * 60_000L, mon.brahmaMuhurta.endEpochMillis)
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
    fun autoTwilightThemeResolutionAndUserProfileV11Defaults() {
        val sunrise = 6 * 3_600_000L
        val sunset = 18 * 3_600_000L

        assertEquals(AppThemeMode.AUTO_TWILIGHT, AppThemeMode.fromKey("auto_twilight"))
        assertFalse(resolveIsDarkTheme(AppThemeMode.LIGHT, isSystemDark = true, sunrise, sunset, 12 * 3_600_000L))
        assertTrue(resolveIsDarkTheme(AppThemeMode.DARK, isSystemDark = false, sunrise, sunset, 12 * 3_600_000L))
        assertTrue(resolveIsDarkTheme(AppThemeMode.SYSTEM, isSystemDark = true, sunrise, sunset, 12 * 3_600_000L))
        assertFalse(resolveIsDarkTheme(AppThemeMode.AUTO_TWILIGHT, isSystemDark = true, sunrise, sunset, 12 * 3_600_000L))
        assertTrue(resolveIsDarkTheme(AppThemeMode.AUTO_TWILIGHT, isSystemDark = false, sunrise, sunset, 5 * 3_600_000L))
        assertTrue(resolveIsDarkTheme(AppThemeMode.AUTO_TWILIGHT, isSystemDark = false, sunrise, sunset, 18 * 3_600_000L))
        assertTrue(resolveIsDarkTheme(AppThemeMode.AUTO_TWILIGHT, isSystemDark = false, sunrise, sunset, 21 * 3_600_000L))
        assertTrue(resolveIsDarkTheme(AppThemeMode.AUTO_TWILIGHT, isSystemDark = true, 0L, 0L, 12 * 3_600_000L))

        val defaults = UserProfile()
        assertFalse(defaults.amoledTrueBlack)
        assertTrue(defaults.swaraColorCodingEnabled)
    }

    @Test
    fun vedicSwaraAnnotatedStringDetectsAndTintsAllThreeSwaras() {
        val plain = "ॐ भूर्भुवः सुवः"
        assertFalse(containsVedicSwara(plain))
        assertTrue(buildSwaraAnnotatedString(plain, LightSwaraPalette).spanStyles.isEmpty())

        val swaraText = "अ\u0952ग्निमी\u0951ळे पुरो\u1CDAहितम्"
        assertTrue(containsVedicSwara(swaraText))
        val lightAnnotated = buildSwaraAnnotatedString(swaraText, LightSwaraPalette)
        assertEquals(swaraText, lightAnnotated.text)
        assertEquals(3, lightAnnotated.spanStyles.size)
        val lightColors = lightAnnotated.spanStyles.map { it.item.color }.toSet()
        assertTrue(lightColors.contains(LightSwaraPalette.anudatta))
        assertTrue(lightColors.contains(LightSwaraPalette.svarita))
        assertTrue(lightColors.contains(LightSwaraPalette.dirghaSvarita))

        val darkAnnotated = buildSwaraAnnotatedString(swaraText, DarkSwaraPalette)
        assertEquals(3, darkAnnotated.spanStyles.size)
        assertTrue(darkAnnotated.spanStyles.any { it.item.color == DarkSwaraPalette.svarita })
    }

    @Test
    fun indicScriptTransliteratorSupportsEnglishAndAll22Languages() {
        assertEquals(23, IndicLanguage.entries.size)
        assertTrue(IndicLanguage.KASHMIRI.isRtl)
        assertTrue(IndicLanguage.URDU.isRtl)
        assertFalse(IndicLanguage.SANSKRIT.isRtl)

        val dev = "ॐ भूर्भुवः सुवः"
        val iast = "Oṃ bhūrbhuvaḥ suvaḥ"
        val swaraDev = "अ\u0952ग्निमी\u0951ळे पुरो\u1CDAहितम्"

        assertEquals(iast, IndicScriptTransliterator.render(dev, iast, IndicLanguage.IAST))
        assertTrue(containsTeluguScript(IndicScriptTransliterator.render(dev, iast, IndicLanguage.TELUGU)))
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.KANNADA).any { it.code in 0x0C80..0x0CFF })
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.MALAYALAM).any { it.code in 0x0D00..0x0D7F })
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.TAMIL).any { it.code in 0x0B80..0x0BFF })
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.GUJARATI).any { it.code in 0x0A80..0x0AFF })
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.ODIA).any { it.code in 0x0B00..0x0B7F })
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.PUNJABI).any { it.code in 0x0A00..0x0A7F })
        assertTrue(IndicScriptTransliterator.render("वरुण", "varuṇa", IndicLanguage.BENGALI).contains('ব'))
        val assamese = IndicScriptTransliterator.render("वरुण", "varuṇa", IndicLanguage.ASSAMESE)
        assertTrue("Expected Assamese ৱ: $assamese", assamese.contains('ৱ'))
        assertTrue("Expected Assamese ৰ: $assamese", assamese.contains('ৰ'))
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.MANIPURI).any { it.code in 0xABC0..0xABFF })
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.SANTALI).any { it.code in 0x1C50..0x1C7F })
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.URDU).any { it.code in 0x0600..0x06FF })
        assertTrue(IndicScriptTransliterator.render(dev, iast, IndicLanguage.KASHMIRI).any { it.code in 0x0600..0x06FF })

        val stripped = IndicScriptTransliterator.render(swaraDev, "", IndicLanguage.HINDI, preserveVedicSwaras = false)
        assertFalse(containsVedicSwara(stripped))
        assertTrue(containsVedicSwara(IndicScriptTransliterator.render(swaraDev, "", IndicLanguage.SANSKRIT, preserveVedicSwaras = true)))
    }

    @Test
    fun ritualAndMudraJsonAssetsAreCompleteWithZeroPlaceholders() {
        val pratahText = File("src/main/assets/ritual_pratah_sandhya.json").readText(Charsets.UTF_8)
        val sayamText = File("src/main/assets/ritual_sayam_sandhya.json").readText(Charsets.UTF_8)
        val yagnoText = File("src/main/assets/ritual_yagnopavita.json").readText(Charsets.UTF_8)
        val mudrasText = File("src/main/assets/mudras.json").readText(Charsets.UTF_8)

        listOf(
            "pratah" to pratahText,
            "sayam" to sayamText,
            "yagnopavita" to yagnoText,
            "mudras" to mudrasText
        ).forEach { (name, raw) ->
            assertFalse("Placeholder '...' found in $name", raw.contains("..."))
            assertFalse("Placeholder 'recite mantra here' found in $name", raw.contains("recite mantra here", ignoreCase = true))
        }

        // Verify structural markers & evening overrides directly
        assertTrue("Pratah should contain 24 Keshava", pratahText.contains("केशवाय नमः") && pratahText.contains("\"k24\""))
        assertTrue("Pratah should contain morning Surya mantrachamanam", pratahText.contains("सूर्यश्च मा"))
        assertTrue("Pratah should contain Purva mudra group", pratahText.contains("\"purva\""))
        assertTrue("Pratah should contain Uttara mudra group", pratahText.contains("\"uttara\""))
        assertTrue("Sayam should contain evening Agni mantrachamanam", sayamText.contains("अग्निश्च मा"))
        assertTrue("Sayam should contain Varunopasthanam", IndicScriptTransliterator.stripVedicSwaras(sayamText).contains("इमं मे वरुण"))
        assertTrue("Sayam should face West", sayamText.contains("West"))
        assertTrue("Yagnopavita should have 16 Upacharas", yagnoText.contains("up_16"))
        assertTrue("Yagnopavita should have thread mode toggle", yagnoText.contains("hasThreadModeToggle"))
        assertTrue("Yagnopavita should have significance sections", yagnoText.contains("sig_story"))
        assertTrue("Mudras should have all 24 Purva + 8 Uttara", mudrasText.contains("purva_24_pallavam") && mudrasText.contains("uttara_08_niryanam"))

        // Dynamic placeholder injection test
        val hyderabad = CityKshetraDirectory.findById("hyderabad")
        val info = PanchangEngine.compute(hyderabad)
        val profile = UserProfile(
            nameDevanagari = "अर्जुन",
            nameIast = "Arjuna",
            gotraDevanagari = "कण्वस गोत्रः",
            gotraIast = "Kaṇvasa Gotraḥ",
            pravaraDevanagari = "आङ्गिरस, आजमीढ, काण्व त्रयार्षेय प्रवरान्वित",
            pravaraIast = "Āṅgirasa, Ājamīḍha, Kāṇva Trayārṣeya Pravarānvita"
        )
        val resolvedPratah = RitualRepository.resolvePlaceholders("{{SANKALPA_PRATAH}}", info, profile, false)
        assertFalse(resolvedPratah.contains("{{"))
        assertTrue(resolvedPratah.contains("अर्जुन"))
        val resolvedAbhi = RitualRepository.resolvePlaceholders("{{ABHIVADAM_IAST}}", info, profile, true)
        assertTrue(resolvedAbhi.contains("Abhivādaye"))
        assertTrue(resolvedAbhi.contains("Arjuna"))
    }

    @Test
    fun all36ManuscriptDrawablesExistAndMatchJsonAssets() {
        val drawableDir = File("src/main/res/drawable")
        assertTrue("Missing drawable directory", drawableDir.isDirectory)

        val expectedKaranyasa = listOf(
            "nyasa_karanyasa_1_angushtha",
            "nyasa_karanyasa_2_tarjani",
            "nyasa_karanyasa_3_madhyama",
            "nyasa_karanyasa_4_anamika",
            "nyasa_karanyasa_5_kanishthika",
            "nyasa_karanyasa_6_karatala"
        )
        val expectedAnganyasa = listOf(
            "nyasa_anganyasa_1_hridaya",
            "nyasa_anganyasa_2_shirah",
            "nyasa_anganyasa_3_shikha",
            "nyasa_anganyasa_4_kavacham",
            "nyasa_anganyasa_5_netratrayam",
            "nyasa_anganyasa_6_astra"
        )
        val expectedMudras = listOf(
            "mudra_01_sumukham", "mudra_02_samputam", "mudra_03_vitatam",
            "mudra_04_vistritam", "mudra_05_dvimukham", "mudra_06_trimukham",
            "mudra_07_chaturmukham", "mudra_08_panchamukham", "mudra_09_shanmukham",
            "mudra_10_adhomukham", "mudra_11_vyapakanjalikam", "mudra_12_shakatam",
            "mudra_13_yamapasham", "mudra_14_granthitam", "mudra_15_sammukhonmukham",
            "mudra_16_pralambam", "mudra_17_mushtikam", "mudra_18_matsyam",
            "mudra_19_kurmam", "mudra_20_varahakam", "mudra_21_simhakrantam",
            "mudra_22_mahakrantam", "mudra_23_mudgaram", "mudra_24_pallavam"
        )
        val all36 = expectedKaranyasa + expectedAnganyasa + expectedMudras
        assertEquals(36, all36.size)
        all36.forEach { name ->
            val f = File(drawableDir, "$name.png")
            assertTrue("Missing PNG drawable: ${f.path}", f.exists() && f.length() > 10_000L)
        }

        val mudrasText = File("src/main/assets/mudras.json").readText(Charsets.UTF_8)
        expectedMudras.forEach { name ->
            assertTrue("mudras.json missing drawableName $name", mudrasText.contains("\"drawableName\": \"$name\""))
        }
        val pratahText = File("src/main/assets/ritual_pratah_sandhya.json").readText(Charsets.UTF_8)
        val sayamText = File("src/main/assets/ritual_sayam_sandhya.json").readText(Charsets.UTF_8)
        (expectedKaranyasa + expectedAnganyasa).forEach { name ->
            assertTrue("pratah missing drawableName $name", pratahText.contains("\"drawableName\": \"$name\""))
            assertTrue("sayam missing drawableName $name", sayamText.contains("\"drawableName\": \"$name\""))
        }
    }

    @Test
    fun achamanamCatalogSupportsAllThreeTypesWithSwaraAndTeluguRendering() {
        assertEquals(AchamanamType.PURANA, AchamanamType.fromKey("purana"))
        assertEquals(AchamanamType.SMRITI, AchamanamType.fromKey("smriti"))
        assertEquals(AchamanamType.SRAUTA, AchamanamType.fromKey("srauta"))
        assertEquals(AchamanamType.PURANA, AchamanamType.fromKey("unknown"))

        val purana24 = AchamanamCatalog.sequenceFor(AchamanamType.PURANA, puranaTwelveNameVariant = false)
        val purana12 = AchamanamCatalog.sequenceFor(AchamanamType.PURANA, puranaTwelveNameVariant = true)
        val smriti = AchamanamCatalog.sequenceFor(AchamanamType.SMRITI)
        val srauta = AchamanamCatalog.sequenceFor(AchamanamType.SRAUTA)

        assertEquals(24, purana24.touchCues.size)
        assertEquals(9, purana12.touchCues.size)
        assertEquals(10, smriti.touchCues.size)
        assertEquals(12, srauta.touchCues.size)

        assertTrue(purana12.mantraIast.contains("Acyutāya"))
        assertTrue(purana12.mantraIast.contains("Anantāya"))
        assertTrue(smriti.mantraIast.contains("Hastāvavanijya"))
        assertTrue(srauta.hasSwaraMarks)
        assertTrue(containsVedicSwara(srauta.mantraDevanagari))

        val teluguSrauta = IndicScriptTransliterator.render(
            srauta.titleDevanagari,
            srauta.titleIast,
            IndicLanguage.TELUGU
        )
        assertTrue("Expected Telugu script in Srauta title: $teluguSrauta", containsTeluguScript(teluguSrauta))
        val iastPurana = IndicScriptTransliterator.render(
            purana24.titleDevanagari,
            purana24.titleIast,
            IndicLanguage.IAST
        )
        assertEquals(purana24.titleIast, iastPurana)
        assertEquals(AchamanamType.PURANA, UserProfile().achamanamType)
    }

    @Test
    fun allNonDevanagariLanguagesHaveZeroDevanagariLeaksAndCompleteAppStrings() {
        assertEquals(IndicLanguage.IAST, IndicLanguage.fromCode("en"))
        assertEquals(IndicLanguage.IAST, IndicLanguage.fromCode("iast"))
        assertEquals(IndicLanguage.IAST, IndicLanguage.fromCode("en_iast"))

        assertFalse("Punjabi abhijitMuhurta has Bengali khanda ta", AppStringsRegional.PA.abhijitMuhurta.contains('\u09CE'))
        assertFalse("Punjabi remindersAbhijit has Bengali khanda ta", AppStringsRegional.PA.remindersAbhijit.contains('\u09CE'))

        val sampleDev = "ॐ तत्स॑वि॒तुर्वरे᳚ण्य॒म् ॥ ओꣳ सुवः॑ । ओꣳ स॒त्यम् ॥"
        val sampleIast = "Oṃ tat savitur vareṇyam"

        IndicLanguage.entries.forEach { lang ->
            val s = AppStrings.forLanguage(lang)
            assertTrue("Blank appName for ${lang.code}", s.appName.isNotBlank())
            assertTrue("Blank navToday for ${lang.code}", s.navToday.isNotBlank())
            assertTrue("Blank todaysPanchangam for ${lang.code}", s.todaysPanchangam.isNotBlank())
            assertTrue("Blank pratahSandhya for ${lang.code}", s.pratahSandhya.isNotBlank())
            assertTrue("Blank sayamSandhya for ${lang.code}", s.sayamSandhya.isNotBlank())
            assertTrue("Blank achamanamPurana for ${lang.code}", s.achamanamPurana.isNotBlank())
            assertTrue("Blank achamanamSmriti for ${lang.code}", s.achamanamSmriti.isNotBlank())
            assertTrue("Blank achamanamSrauta for ${lang.code}", s.achamanamSrauta.isNotBlank())
            assertTrue("Blank endsPrefix for ${lang.code}", s.endsPrefix.isNotBlank())

            if (lang.scriptFamily != IndicScriptFamily.DEVANAGARI) {
                val out = IndicScriptTransliterator.render(sampleDev, sampleIast, lang)
                assertFalse(
                    "Devanagari leak in transliterated mantra for ${lang.englishName} (${lang.code}): $out",
                    IndicScriptTransliterator.containsDevanagari(out)
                )
                assertFalse(
                    "Devanagari leak in appName for ${lang.englishName} (${lang.code}): ${s.appName}",
                    IndicScriptTransliterator.containsDevanagari(s.appName)
                )
                assertFalse(
                    "Devanagari leak in todaysPanchangam for ${lang.englishName} (${lang.code}): ${s.todaysPanchangam}",
                    IndicScriptTransliterator.containsDevanagari(s.todaysPanchangam)
                )
                assertFalse(
                    "Devanagari leak in navToday for ${lang.englishName} (${lang.code}): ${s.navToday}",
                    IndicScriptTransliterator.containsDevanagari(s.navToday)
                )
            }
        }
    }

    private fun containsTeluguScript(text: String): Boolean =
        text.any { it.code in 0x0C00..0x0C7F }
}
