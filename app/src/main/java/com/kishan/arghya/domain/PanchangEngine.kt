package com.kishan.arghya.domain

import com.kishan.arghya.data.model.BilingualTerm
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.MuhurtaKaala
import com.kishan.arghya.data.model.PanchangDataSource
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.model.SandhyaPeriod
import com.kishan.arghya.data.model.SandhyaWindow
import com.kishan.arghya.data.model.TimeWindow
import com.kishan.arghya.data.model.UserProfile
import com.kishan.arghya.data.model.VrataAlert
import com.kishan.arghya.data.model.WindowStatus
import io.github.cosinekitty.astronomy.Body
import io.github.cosinekitty.astronomy.Direction
import io.github.cosinekitty.astronomy.Observer
import io.github.cosinekitty.astronomy.Time
import io.github.cosinekitty.astronomy.eclipticGeoMoon
import io.github.cosinekitty.astronomy.searchHourAngle
import io.github.cosinekitty.astronomy.searchMoonPhase
import io.github.cosinekitty.astronomy.searchRiseSet
import io.github.cosinekitty.astronomy.sunPosition
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor

data class PersonalAlignment(
    val tarabalam: Int?,
    val chandrabalam: Int?
)

/**
 * High-precision local astronomical engine built on CosineKitty Astronomy Engine
 * (VSOP87 / NOVAS C 3.1, accurate to ±1 arcminute).
 *
 * Computes topocentric Sunrise, Solar Transit (Noon), and Sunset via [searchRiseSet] &
 * [searchHourAngle], exact geocentric Moon & Sun ecliptic longitudes via [eclipticGeoMoon] &
 * [sunPosition], exact Tithi transition times via [searchMoonPhase], and Chitra Paksha (Lahiri)
 * sidereal Nakshatra, Yoga, Karana, Ayana, Ritu, Masa, Samvatsara, and Vasara offline.
 */
object PanchangEngine {

    private const val MS_PER_MINUTE = 60_000L
    private const val MS_PER_DAY = 86_400_000.0
    private const val J2000_EPOCH_MS = 946_728_000_000L // 2000-01-01T12:00:00Z

    fun compute(
        city: CityKshetra,
        nowMillis: Long = System.currentTimeMillis(),
        isUsingGps: Boolean = false
    ): PanchangInfo {
        val tz = TimeZone.getTimeZone(city.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }

        val midnightCal = Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, cal.get(Calendar.YEAR))
            set(Calendar.MONTH, cal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, cal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val localMidnightMillis = midnightCal.timeInMillis

        val observer = Observer(city.latitude, city.longitude, city.elevationMeters)
        val startOfDayTime = Time.fromMillisecondsSince1970(localMidnightMillis)

        // Topocentric Sunrise, Solar Transit (Hour Angle 0° = local meridian culmination), and Sunset
        val sunriseTime = searchRiseSet(Body.Sun, observer, Direction.Rise, startOfDayTime, 1.0)
        val sunsetTime = searchRiseSet(Body.Sun, observer, Direction.Set, startOfDayTime, 1.0)
        val solarTransitEvent = searchHourAngle(Body.Sun, observer, 0.0, startOfDayTime)

        val sunriseMillis = sunriseTime?.toMillisecondsSince1970()
            ?: (localMidnightMillis + 6 * 3_600_000L)
        val sunsetMillis = sunsetTime?.toMillisecondsSince1970()
            ?: (localMidnightMillis + 18 * 3_600_000L)
        val solarNoonMillis = solarTransitEvent.time.toMillisecondsSince1970()

        val (windows, highlightedWindow, statusDetail) = buildSandhyaSchedule(
            sunriseMillis = sunriseMillis,
            solarNoonMillis = solarNoonMillis,
            sunsetMillis = sunsetMillis,
            nowMillis = nowMillis,
            tz = tz
        )

        val timeFmt = SimpleDateFormat("h:mm a", Locale.US).apply { timeZone = tz }
        val dateFmt = SimpleDateFormat("EEE, d MMM yyyy", Locale.US).apply { timeZone = tz }

        // True geocentric ecliptic longitudes from VSOP87 / NOVAS
        val nowTime = Time.fromMillisecondsSince1970(nowMillis)
        val moonLon = eclipticGeoMoon(nowTime).lon
        val sunLon = sunPosition(nowTime).elon

        // Exact Tithi angle & 1..30 index (1-15 Shukla Paksha, 16-30 Krishna Paksha)
        val tithiAngle = norm360(moonLon - sunLon)
        val tithiIndex1Based = (floor(tithiAngle / 12.0).toInt() + 1).coerceIn(1, 30)
        val tithiZeroBased = tithiIndex1Based - 1
        val isShukla = tithiIndex1Based <= 15
        val paksha = if (isShukla) {
            BilingualTerm("शुक्ल पक्षे", "Śukla Pakṣe")
        } else {
            BilingualTerm("कृष्ण पक्षे", "Kṛṣṇa Pakṣe")
        }
        val tithi = tithiTermForIndex(tithiZeroBased)

        // Exact Tithi end-time via root-finding (searchMoonPhase)
        val nextTithiTargetPhase = (tithiIndex1Based * 12.0) % 360.0
        val tithiEndTime = searchMoonPhase(nextTithiTargetPhase, nowTime, 2.0)
        val formattedTithiEnd = tithiEndTime?.let { endTime ->
            formatTransitionTime(endTime.toMillisecondsSince1970(), localMidnightMillis, tz)
        }

        // Exact Chitra Paksha (Lahiri) Ayanamsa: 23.85° + 0.01396° * (year - 2000)
        val ayanamsa = chitraPakshaAyanamsaDeg(nowMillis)
        val sunSidereal = norm360(sunLon - ayanamsa)
        val moonSidereal = norm360(moonLon - ayanamsa)

        // Sidereal Nakshatra (27 nakshatras, 13.3333333° each)
        val nakshatraIndex = floor(moonSidereal / 13.333333333333334).toInt().coerceIn(0, 26)
        val nakshatra = NAKSHATRAS[nakshatraIndex]

        // Sidereal Yoga (27 yogas of 13°20' from sum of sidereal Sun + Moon)
        val yogaIndex = floor(norm360(sunSidereal + moonSidereal) / 13.333333333333334).toInt().coerceIn(0, 26)
        val yoga = YOGAS[yogaIndex]

        // Karana (60 half-tithis of 6° each)
        val karanaHalfIndex = floor(tithiAngle / 6.0).toInt().coerceIn(0, 59)
        val karana = karanaTermForHalfTithi(karanaHalfIndex)

        // Sidereal Ayana (Makara Sankranti 270° -> Karka Sankranti 90° is Uttarayana)
        val ayana = if (sunSidereal >= 270.0 || sunSidereal < 90.0) {
            BilingualTerm("उत्तरायणे", "Uttarāyaṇe")
        } else {
            BilingualTerm("दक्षिणायने", "Dakṣiṇāyane")
        }

        // Amanta Masa via exact preceding Amavasya using searchMoonPhase(0.0, ...)
        val masaIndex = computeAmantaMasaIndex(nowMillis, tithiAngle)
        val masa = MASAS[masaIndex]
        val ritu = RITUS[(masaIndex / 2).coerceIn(0, 5)]

        // Samvatsara (60-year South Indian Jovian cycle anchored on Shaka era)
        val gregorianYear = cal.get(Calendar.YEAR)
        val gregorianMonth = cal.get(Calendar.MONTH)
        val shakaYear = if (gregorianMonth <= 3 && masaIndex >= 9) {
            gregorianYear - 79
        } else {
            gregorianYear - 78
        }
        val samvatsaraIndex = ((shakaYear + 11) % 60 + 60) % 60
        val samvatsara = SAMVATSARAS[samvatsaraIndex]

        // Vasara (Vedic sunrise-to-sunrise weekday)
        val vasaraCal = Calendar.getInstance(tz).apply {
            timeInMillis = if (nowMillis < sunriseMillis) nowMillis - 12 * 3_600_000L else nowMillis
        }
        val dayOfWeek = vasaraCal.get(Calendar.DAY_OF_WEEK)
        val vasara = VASARAS[(dayOfWeek - 1).coerceIn(0, 6)]

        val vrataAlert = detectVrataAlert(tithiIndex1Based)
        val muhurtaKaala = computeMuhurtaKaala(
            sunriseMillis = sunriseMillis,
            solarNoonMillis = solarNoonMillis,
            sunsetMillis = sunsetMillis,
            nowMillis = nowMillis,
            dayOfWeek = cal.get(Calendar.DAY_OF_WEEK),
            tz = tz
        )

        return PanchangInfo(
            city = city,
            isUsingGps = isUsingGps,
            dataSource = PanchangDataSource.VSOP87_OFFLINE,
            computedAtEpochMillis = nowMillis,
            formattedDate = dateFmt.format(Date(nowMillis)),
            sunriseEpochMillis = sunriseMillis,
            solarNoonEpochMillis = solarNoonMillis,
            sunsetEpochMillis = sunsetMillis,
            formattedSunrise = timeFmt.format(Date(sunriseMillis)),
            formattedSolarNoon = timeFmt.format(Date(solarNoonMillis)),
            formattedSunset = timeFmt.format(Date(sunsetMillis)),
            sandhyaWindows = windows,
            highlightedWindow = highlightedWindow,
            statusDetailText = statusDetail,
            samvatsara = samvatsara,
            ayana = ayana,
            ritu = ritu,
            masa = masa,
            paksha = paksha,
            tithi = tithi,
            tithiNumber = ((tithiIndex1Based - 1) % 15) + 1,
            tithiIndex30 = tithiIndex1Based,
            formattedTithiEnd = formattedTithiEnd,
            vasara = vasara,
            nakshatra = nakshatra,
            yoga = yoga,
            karana = karana,
            vrataAlert = vrataAlert,
            muhurtaKaala = muhurtaKaala,
            sunSiderealLongitude = sunSidereal,
            moonSiderealLongitude = moonSidereal
        )
    }

    fun personalAlignment(profile: UserProfile, panchang: PanchangInfo): PersonalAlignment? {
        val janmaNakshatra = NAKSHATRAS.indexOfFirst {
            it.devanagari == profile.janmaNakshatraDevanagari.trim() ||
                it.iast.equals(profile.janmaNakshatraIast.trim(), ignoreCase = true)
        }.takeIf { profile.janmaNakshatraDevanagari.isNotBlank() || profile.janmaNakshatraIast.isNotBlank() }
        val janmaRashi = RASHIS.indexOfFirst {
            it.devanagari == profile.janmaRashiDevanagari.trim() ||
                it.iast.equals(profile.janmaRashiIast.trim(), ignoreCase = true)
        }.takeIf { profile.janmaRashiDevanagari.isNotBlank() || profile.janmaRashiIast.isNotBlank() }

        val tara = janmaNakshatra?.takeIf { it >= 0 }?.let { janma ->
            val today = NAKSHATRAS.indexOf(panchang.nakshatra)
            if (today >= 0) ((today - janma + NAKSHATRAS.size) % NAKSHATRAS.size) % 9 + 1 else null
        }
        val chandra = janmaRashi?.takeIf { it >= 0 }?.let { janma ->
            val today = floor(norm360(panchang.moonSiderealLongitude) / 30.0).toInt().coerceIn(0, 11)
            (today - janma + RASHIS.size) % RASHIS.size + 1
        }
        return if (tara == null && chandra == null) null else PersonalAlignment(tara, chandra)
    }

    /**
     * Detects major lunar Vrata & Parva observances directly from the 1..30 lunar Tithi index
     * (1..15 Shukla Paksha, 16..30 Krishna Paksha).
     */
    fun detectVrataAlert(tithiIndex1Based: Int): VrataAlert? = when (tithiIndex1Based) {
        11 -> VrataAlert(
            nameDevanagari = "एकादशी",
            nameIast = "Ekādaśī",
            detailDevanagari = "शुक्ल एकादशी व्रतम्",
            detailIast = "Śukla Ekādaśī Vrata"
        )
        26 -> VrataAlert(
            nameDevanagari = "एकादशी",
            nameIast = "Ekādaśī",
            detailDevanagari = "कृष्ण एकादशी व्रतम्",
            detailIast = "Kṛṣṇa Ekādaśī Vrata"
        )
        13 -> VrataAlert(
            nameDevanagari = "प्रदोष व्रत",
            nameIast = "Pradoṣa Vrata",
            detailDevanagari = "शुक्ल त्रयोदशी प्रदोषः",
            detailIast = "Śukla Trayodaśī Pradoṣam"
        )
        28 -> VrataAlert(
            nameDevanagari = "प्रदोष व्रत",
            nameIast = "Pradoṣa Vrata",
            detailDevanagari = "कृष्ण त्रयोदशी प्रदोषः",
            detailIast = "Kṛṣṇa Trayodaśī Pradoṣam"
        )
        15 -> VrataAlert(
            nameDevanagari = "पूर्णिमा",
            nameIast = "Pūrṇimā",
            detailDevanagari = "पूर्णिमा पर्व",
            detailIast = "Pūrṇimā Parva"
        )
        30 -> VrataAlert(
            nameDevanagari = "अमावस्या",
            nameIast = "Amāvāsyā",
            detailDevanagari = "अमावस्या दर्शपर्व",
            detailIast = "Amāvāsyā Parva"
        )
        19 -> VrataAlert(
            nameDevanagari = "संकष्टी चतुर्थी",
            nameIast = "Saṅkaṣṭī Caturthī",
            detailDevanagari = "कृष्ण चतुर्थी व्रतम्",
            detailIast = "Kṛṣṇa Caturthī Vrata"
        )
        29 -> VrataAlert(
            nameDevanagari = "मासिक शिवरात्रि",
            nameIast = "Māsika Śivarātri",
            detailDevanagari = "कृष्ण चतुर्दशी शिवरात्रिः",
            detailIast = "Kṛṣṇa Caturdaśī Śivarātri"
        )
        else -> null
    }

    /**
     * Resolves the 1..30 Tithi index from canonical Paksha and Tithi terms (used when merging Drik API data).
     */
    fun tithiIndex30FromPakshaAndTithi(paksha: BilingualTerm, tithi: BilingualTerm): Int? {
        if (tithi.devanagari == "पूर्णिमायाम्") return 15
        if (tithi.devanagari == "अमावास्यायाम्") return 30
        val idxInPaksha = TITHIS_1_TO_14.indexOfFirst { it.devanagari == tithi.devanagari }
        if (idxInPaksha < 0) return null
        val isKrishna = paksha.devanagari.contains("कृष्ण")
        return (if (isKrishna) 15 else 0) + idxInPaksha + 1
    }

    /**
     * Divides local daytime (`sunset - sunrise`) into 8 equal segments to compute Rahu Kaal,
     * Yamagandam, and Gulika Kaal by weekday (`Calendar.DAY_OF_WEEK`: 1=Sun..7=Sat),
     * plus Abhijit Muhurta centered on Solar Noon (`solarNoon ± dayDuration / 30`).
     */
    fun computeMuhurtaKaala(
        sunriseMillis: Long,
        solarNoonMillis: Long,
        sunsetMillis: Long,
        nowMillis: Long,
        dayOfWeek: Int,
        tz: TimeZone
    ): MuhurtaKaala {
        val dayDuration = (sunsetMillis - sunriseMillis).coerceAtLeast(3_600_000L)
        val segment = dayDuration / 8L
        val timeFmt = SimpleDateFormat("h:mm a", Locale.US).apply { timeZone = tz }

        // 1-indexed segments mapped by Calendar.DAY_OF_WEEK (1=Sun..7=Sat)
        val rahuSeg = when (dayOfWeek) {
            Calendar.SUNDAY -> 8
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 7
            Calendar.WEDNESDAY -> 5
            Calendar.THURSDAY -> 6
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 3
            else -> 8
        }
        val yamaSeg = when (dayOfWeek) {
            Calendar.SUNDAY -> 5
            Calendar.MONDAY -> 4
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 1
            Calendar.FRIDAY -> 7
            Calendar.SATURDAY -> 6
            else -> 5
        }
        val gulikaSeg = when (dayOfWeek) {
            Calendar.SUNDAY -> 7
            Calendar.MONDAY -> 6
            Calendar.TUESDAY -> 5
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 2
            Calendar.SATURDAY -> 1
            else -> 7
        }

        fun segmentWindow(oneBasedSegment: Int): TimeWindow {
            val start = sunriseMillis + (oneBasedSegment - 1) * segment
            val end = sunriseMillis + oneBasedSegment * segment
            return TimeWindow(
                startEpochMillis = start,
                endEpochMillis = end,
                formattedStart = timeFmt.format(Date(start)),
                formattedEnd = timeFmt.format(Date(end)),
                isActive = nowMillis in start..end
            )
        }

        val abhijitHalfWidth = dayDuration / 30L
        val abhijitStart = solarNoonMillis - abhijitHalfWidth
        val abhijitEnd = solarNoonMillis + abhijitHalfWidth
        val abhijit = TimeWindow(
            startEpochMillis = abhijitStart,
            endEpochMillis = abhijitEnd,
            formattedStart = timeFmt.format(Date(abhijitStart)),
            formattedEnd = timeFmt.format(Date(abhijitEnd)),
            isActive = nowMillis in abhijitStart..abhijitEnd
        )

        return MuhurtaKaala(
            rahuKaal = segmentWindow(rahuSeg),
            yamagandam = segmentWindow(yamaSeg),
            gulikaKaal = segmentWindow(gulikaSeg),
            abhijitMuhurta = abhijit
        )
    }

    /**
     * Exact Chitra Paksha (Lahiri) Ayanamsa: `23.85° + 0.01396° * (year - 2000)`.
     */
    fun chitraPakshaAyanamsaDeg(epochMillis: Long): Double {
        val yearsSince2000 = (epochMillis - J2000_EPOCH_MS) / (365.25 * MS_PER_DAY)
        return 23.85 + 0.01396 * yearsSince2000
    }

    private fun computeAmantaMasaIndex(nowMillis: Long, currentTithiAngle: Double): Int {
        // Search forward from ~3 days before estimated preceding Amavasya using CosineKitty root-finder
        val estDaysSinceNewMoon = currentTithiAngle / 12.190749
        val searchStartMs = nowMillis - ((estDaysSinceNewMoon + 2.5) * MS_PER_DAY).toLong()
        val amavasyaTime = searchMoonPhase(0.0, Time.fromMillisecondsSince1970(searchStartMs), 6.0)
            ?: Time.fromMillisecondsSince1970(nowMillis - (estDaysSinceNewMoon * MS_PER_DAY).toLong())
        val amavasyaMs = amavasyaTime.toMillisecondsSince1970()
        val sunSiderealAtNewMoon = norm360(
            sunPosition(amavasyaTime).elon - chitraPakshaAyanamsaDeg(amavasyaMs)
        )
        val rashiAtNewMoon = floor(sunSiderealAtNewMoon / 30.0).toInt().coerceIn(0, 11)
        return (rashiAtNewMoon + 1) % 12
    }

    private fun formatTransitionTime(
        eventMillis: Long,
        localMidnightMillis: Long,
        tz: TimeZone
    ): String {
        val timeFmt = SimpleDateFormat("h:mm a", Locale.US).apply { timeZone = tz }
        val formatted = timeFmt.format(Date(eventMillis))
        val isNextDay = eventMillis >= localMidnightMillis + 86_400_000L
        return if (isNextDay) "ends $formatted (+1d)" else "ends $formatted"
    }

    /**
     * Derives Pratah, Madhyahnika, and Sayam Sandhya windows from Sunrise, Solar Noon, and Sunset.
     * Shared by both the primary online Drik API and the local VSOP87 engine.
     */
    fun buildSandhyaSchedule(
        sunriseMillis: Long,
        solarNoonMillis: Long,
        sunsetMillis: Long,
        nowMillis: Long,
        tz: TimeZone
    ): Triple<List<SandhyaWindow>, SandhyaWindow, String> {
        val timeFmt = SimpleDateFormat("h:mm a", Locale.US).apply { timeZone = tz }
        val windows = listOf(
            buildWindow(
                period = SandhyaPeriod.PRATAH,
                startMillis = sunriseMillis - 48 * MS_PER_MINUTE,
                endMillis = sunriseMillis + 24 * MS_PER_MINUTE,
                nowMillis = nowMillis,
                fmt = timeFmt
            ),
            buildWindow(
                period = SandhyaPeriod.MADHYAHNIKA,
                startMillis = solarNoonMillis - 24 * MS_PER_MINUTE,
                endMillis = solarNoonMillis + 24 * MS_PER_MINUTE,
                nowMillis = nowMillis,
                fmt = timeFmt
            ),
            buildWindow(
                period = SandhyaPeriod.SAYAM,
                startMillis = sunsetMillis - 24 * MS_PER_MINUTE,
                endMillis = sunsetMillis + 24 * MS_PER_MINUTE,
                nowMillis = nowMillis,
                fmt = timeFmt
            )
        )

        val activeWindow = windows.firstOrNull { it.status == WindowStatus.ACTIVE }
        val upcomingWindow = windows.firstOrNull { it.status == WindowStatus.UPCOMING }
        val highlightedWindow = activeWindow ?: upcomingWindow ?: windows.first()

        val statusDetail = when {
            activeWindow != null -> {
                val minsLeft = ((activeWindow.endEpochMillis - nowMillis) / MS_PER_MINUTE).coerceAtLeast(1)
                "Active now · Ends in ${formatDuration(minsLeft)}"
            }
            upcomingWindow != null -> {
                val minsUntil = ((upcomingWindow.startEpochMillis - nowMillis) / MS_PER_MINUTE).coerceAtLeast(1)
                "Starts in ${formatDuration(minsUntil)}"
            }
            else -> {
                val tomorrowPratahStart = (sunriseMillis + 86_400_000L) - 48 * MS_PER_MINUTE
                val minsUntil = ((tomorrowPratahStart - nowMillis) / MS_PER_MINUTE).coerceAtLeast(1)
                "Next Prātaḥ Sandhyā in ${formatDuration(minsUntil)}"
            }
        }
        return Triple(windows, highlightedWindow, statusDetail)
    }

    private fun buildWindow(
        period: SandhyaPeriod,
        startMillis: Long,
        endMillis: Long,
        nowMillis: Long,
        fmt: SimpleDateFormat
    ): SandhyaWindow {
        val status = when {
            nowMillis in startMillis..endMillis -> WindowStatus.ACTIVE
            nowMillis < startMillis -> WindowStatus.UPCOMING
            else -> WindowStatus.COMPLETED
        }
        return SandhyaWindow(
            period = period,
            startEpochMillis = startMillis,
            endEpochMillis = endMillis,
            formattedStart = fmt.format(Date(startMillis)),
            formattedEnd = fmt.format(Date(endMillis)),
            status = status
        )
    }

    private fun formatDuration(totalMinutes: Long): String {
        val hrs = totalMinutes / 60
        val mins = totalMinutes % 60
        return when {
            hrs > 0 && mins > 0 -> "${hrs}h ${mins}m"
            hrs > 0 -> "${hrs}h"
            else -> "${mins}m"
        }
    }

    private fun norm360(deg: Double): Double = ((deg % 360.0) + 360.0) % 360.0

    fun tithiTermForIndex(index: Int): BilingualTerm = when (index) {
        14 -> BilingualTerm("पूर्णिमायाम्", "Pūrṇimāyām")
        29 -> BilingualTerm("अमावास्यायाम्", "Amāvāsyāyām")
        else -> TITHIS_1_TO_14[index % 15]
    }

    fun karanaTermForHalfTithi(halfIndex: Int): BilingualTerm = when (halfIndex) {
        0 -> BilingualTerm("किंस्तुघ्न", "Kiṃstughna")
        57 -> BilingualTerm("शकुनि", "Śakuni")
        58 -> BilingualTerm("चतुष्पाद", "Catuṣpāda")
        59 -> BilingualTerm("नाग", "Nāga")
        else -> MOVABLE_KARANAS[(halfIndex - 1) % 7]
    }

    private val MOVABLE_KARANAS = listOf(
        BilingualTerm("बव", "Bava"),
        BilingualTerm("बालव", "Bālava"),
        BilingualTerm("कौलव", "Kaulava"),
        BilingualTerm("तैतिल", "Taitila"),
        BilingualTerm("गरज", "Garaja"),
        BilingualTerm("वणिज", "Vaṇija"),
        BilingualTerm("विष्टि", "Viṣṭi")
    )

    val ALL_KARANAS: List<BilingualTerm> = MOVABLE_KARANAS + listOf(
        BilingualTerm("किंस्तुघ्न", "Kiṃstughna"),
        BilingualTerm("शकुनि", "Śakuni"),
        BilingualTerm("चतुष्पाद", "Catuṣpāda"),
        BilingualTerm("नाग", "Nāga")
    )

    val YOGAS: List<BilingualTerm> = listOf(
        BilingualTerm("विष्कम्भ", "Viṣkambha"),
        BilingualTerm("प्रीति", "Prīti"),
        BilingualTerm("आयुष्मान्", "Āyuṣmān"),
        BilingualTerm("सौभाग्य", "Saubhāgya"),
        BilingualTerm("शोभन", "Śobhana"),
        BilingualTerm("अतिगण्ड", "Atigaṇḍa"),
        BilingualTerm("सुकर्मा", "Sukarmā"),
        BilingualTerm("धृति", "Dhṛti"),
        BilingualTerm("शूल", "Śūla"),
        BilingualTerm("गण्ड", "Gaṇḍa"),
        BilingualTerm("वृद्धि", "Vṛddhi"),
        BilingualTerm("ध्रुव", "Dhruva"),
        BilingualTerm("व्याघात", "Vyāghāta"),
        BilingualTerm("हर्षण", "Harṣaṇa"),
        BilingualTerm("वज्र", "Vajra"),
        BilingualTerm("सिद्धि", "Siddhi"),
        BilingualTerm("व्यतीपात", "Vyatīpāta"),
        BilingualTerm("वरीयान्", "Varīyān"),
        BilingualTerm("परिघ", "Parigha"),
        BilingualTerm("शिव", "Śiva"),
        BilingualTerm("सिद्ध", "Siddha"),
        BilingualTerm("साध्य", "Sādhya"),
        BilingualTerm("शुभ", "Śubha"),
        BilingualTerm("शुक्ल", "Śukla"),
        BilingualTerm("ब्रह्म", "Brahma"),
        BilingualTerm("ऐन्द्र", "Aindra"),
        BilingualTerm("वैधृति", "Vaidhṛti")
    )

    val TITHIS_1_TO_14 = listOf(
        BilingualTerm("प्रतिपदायाम्", "Pratipadāyām"),
        BilingualTerm("द्वितीयायाम्", "Dvitīyāyām"),
        BilingualTerm("तृतीयायाम्", "Tṛtīyāyām"),
        BilingualTerm("चतुर्थ्याम्", "Caturthyām"),
        BilingualTerm("पञ्चम्याम्", "Pañcamyām"),
        BilingualTerm("षष्ठ्याम्", "Ṣaṣṭhyām"),
        BilingualTerm("सप्तम्याम्", "Saptamyām"),
        BilingualTerm("अष्टम्याम्", "Aṣṭamyām"),
        BilingualTerm("नवम्याम्", "Navamyām"),
        BilingualTerm("दशम्याम्", "Daśamyām"),
        BilingualTerm("एकादश्याम्", "Ekādaśyām"),
        BilingualTerm("द्वादश्याम्", "Dvādaśyām"),
        BilingualTerm("त्रयोदश्याम्", "Trayodaśyām"),
        BilingualTerm("चतुर्दश्याम्", "Caturdaśyām")
    )

    val NAKSHATRAS: List<BilingualTerm> = listOf(
        BilingualTerm("अश्विनी", "Aśvinī"),
        BilingualTerm("भरणी", "Bharaṇī"),
        BilingualTerm("कृत्तिका", "Kṛttikā"),
        BilingualTerm("रोहिणी", "Rohiṇī"),
        BilingualTerm("मृगशीर्षा", "Mṛgaśīrṣā"),
        BilingualTerm("आर्द्रा", "Ārdrā"),
        BilingualTerm("पुनर्वसु", "Punarvasu"),
        BilingualTerm("पुष्य", "Puṣya"),
        BilingualTerm("आश्लेषा", "Āśleṣā"),
        BilingualTerm("मघा", "Maghā"),
        BilingualTerm("पूर्वफल्गुनी", "Pūrvaphalgunī"),
        BilingualTerm("उत्तरफल्गुनी", "Uttaraphalgunī"),
        BilingualTerm("हस्त", "Hasta"),
        BilingualTerm("चित्रा", "Citrā"),
        BilingualTerm("स्वाती", "Svātī"),
        BilingualTerm("विशाखा", "Viśākhā"),
        BilingualTerm("अनुराधा", "Anurādhā"),
        BilingualTerm("ज्येष्ठा", "Jyeṣṭhā"),
        BilingualTerm("मूल", "Mūla"),
        BilingualTerm("पूर्वाषाढा", "Pūrvāṣāḍhā"),
        BilingualTerm("उत्तराषाढा", "Uttarāṣāḍhā"),
        BilingualTerm("श्रवण", "Śravaṇa"),
        BilingualTerm("धनिष्ठा", "Dhaniṣṭhā"),
        BilingualTerm("शतभिषा", "Śatabhiṣā"),
        BilingualTerm("पूर्वभाद्रपदा", "Pūrvabhādrapadā"),
        BilingualTerm("उत्तरभाद्रपदा", "Uttarabhādrapadā"),
        BilingualTerm("रेवती", "Revatī")
    )

    val RASHIS: List<BilingualTerm> = listOf(
        BilingualTerm("मेष", "Meṣa"),
        BilingualTerm("वृषभ", "Vṛṣabha"),
        BilingualTerm("मिथुन", "Mithuna"),
        BilingualTerm("कर्क", "Karka"),
        BilingualTerm("सिंह", "Siṃha"),
        BilingualTerm("कन्या", "Kanyā"),
        BilingualTerm("तुला", "Tulā"),
        BilingualTerm("वृश्चिक", "Vṛścika"),
        BilingualTerm("धनु", "Dhanu"),
        BilingualTerm("मकर", "Makara"),
        BilingualTerm("कुम्भ", "Kumbha"),
        BilingualTerm("मीन", "Mīna")
    )

    val VASARAS: List<BilingualTerm> = listOf(
        BilingualTerm("भानुवासरे", "Bhānuvāsare"),
        BilingualTerm("इन्दुवासरे", "Induvāsare"),
        BilingualTerm("भौमवासरे", "Bhaumavāsare"),
        BilingualTerm("सौम्यवासरे", "Saumyavāsare"),
        BilingualTerm("गुरुवासरे", "Guruvāsare"),
        BilingualTerm("भृगुवासरे", "Bhṛguvāsare"),
        BilingualTerm("स्थिरवासरे", "Sthiravāsare")
    )

    private val MASAS = listOf(
        BilingualTerm("चैत्र मासे", "Caitra Māse"),
        BilingualTerm("वैशाख मासे", "Vaiśākha Māse"),
        BilingualTerm("ज्येष्ठ मासे", "Jyeṣṭha Māse"),
        BilingualTerm("आषाढ मासे", "Āṣāḍha Māse"),
        BilingualTerm("श्रावण मासे", "Śrāvaṇa Māse"),
        BilingualTerm("भाद्रपद मासे", "Bhādrapada Māse"),
        BilingualTerm("आश्विन मासे", "Āśvina Māse"),
        BilingualTerm("कार्तिक मासे", "Kārtika Māse"),
        BilingualTerm("मार्गशीर्ष मासे", "Mārgaśīrṣa Māse"),
        BilingualTerm("पौष मासे", "Pauṣa Māse"),
        BilingualTerm("माघ मासे", "Māgha Māse"),
        BilingualTerm("फाल्गुन मासे", "Phālguna Māse")
    )

    private val RITUS = listOf(
        BilingualTerm("वसन्त ऋतौ", "Vasanta Ṛtau"),
        BilingualTerm("ग्रीष्म ऋतौ", "Grīṣma Ṛtau"),
        BilingualTerm("वर्षा ऋतौ", "Varṣā Ṛtau"),
        BilingualTerm("शारद ऋतौ", "Śārada Ṛtau"),
        BilingualTerm("हेमन्त ऋतौ", "Hemanta Ṛtau"),
        BilingualTerm("शिशिर ऋतौ", "Śiśira Ṛtau")
    )

    private val SAMVATSARAS = listOf(
        BilingualTerm("प्रभव", "Prabhava"),
        BilingualTerm("विभव", "Vibhava"),
        BilingualTerm("शुक्ल", "Śukla"),
        BilingualTerm("प्रमोदूत", "Pramodūta"),
        BilingualTerm("प्रजोत्पत्ति", "Prajotpatti"),
        BilingualTerm("आङ्गिरस", "Āṅgirasa"),
        BilingualTerm("श्रीमुख", "Śrīmukha"),
        BilingualTerm("भाव", "Bhāva"),
        BilingualTerm("युव", "Yuva"),
        BilingualTerm("धातु", "Dhātu"),
        BilingualTerm("ईश्वर", "Īśvara"),
        BilingualTerm("बहुधान्य", "Bahudhānya"),
        BilingualTerm("प्रमाथि", "Pramāthi"),
        BilingualTerm("विक्रम", "Vikrama"),
        BilingualTerm("वृष", "Vṛṣa"),
        BilingualTerm("चित्रभानु", "Citrabhānu"),
        BilingualTerm("स्वभानु", "Svabhānu"),
        BilingualTerm("तारण", "Tāraṇa"),
        BilingualTerm("पार्थिव", "Pārthiva"),
        BilingualTerm("व्यय", "Vyaya"),
        BilingualTerm("सर्वजित्", "Sarvajit"),
        BilingualTerm("सर्वधारि", "Sarvadhāri"),
        BilingualTerm("विरोधि", "Virodhi"),
        BilingualTerm("विकृति", "Vikṛti"),
        BilingualTerm("खर", "Khara"),
        BilingualTerm("नन्दन", "Nandana"),
        BilingualTerm("विजय", "Vijaya"),
        BilingualTerm("जय", "Jaya"),
        BilingualTerm("मन्मथ", "Manmatha"),
        BilingualTerm("दुर्मुखि", "Durmukhi"),
        BilingualTerm("हेविलम्बि", "Hevilambi"),
        BilingualTerm("विलम्बि", "Vilambi"),
        BilingualTerm("विकारि", "Vikāri"),
        BilingualTerm("शार्वरि", "Śārvari"),
        BilingualTerm("प्लव", "Plava"),
        BilingualTerm("शुभकृत्", "Śubhakṛt"),
        BilingualTerm("शोभकृत्", "Śobhakṛt"),
        BilingualTerm("क्रोधि", "Krodhi"),
        BilingualTerm("विश्वावसु", "Viśvāvasu"),
        BilingualTerm("पराभव", "Parābhava"),
        BilingualTerm("प्लवङ्ग", "Plavaṅga"),
        BilingualTerm("कीलक", "Kīlaka"),
        BilingualTerm("सौम्य", "Saumya"),
        BilingualTerm("साधारण", "Sādhāraṇa"),
        BilingualTerm("विरोधिकृत्", "Virodhikṛt"),
        BilingualTerm("परिधावि", "Paridhāvi"),
        BilingualTerm("प्रमादीच", "Pramādīca"),
        BilingualTerm("आनन्द", "Ānanda"),
        BilingualTerm("राक्षस", "Rākṣasa"),
        BilingualTerm("नल", "Nala"),
        BilingualTerm("पिङ्गल", "Piṅgala"),
        BilingualTerm("कालयुक्त", "Kālayukta"),
        BilingualTerm("सिद्धार्थि", "Siddhārthi"),
        BilingualTerm("रौद्रि", "Raudri"),
        BilingualTerm("दुर्मति", "Durmati"),
        BilingualTerm("दुन्दुभि", "Dundubhi"),
        BilingualTerm("रुधिरोद्गारि", "Rudhirodgāri"),
        BilingualTerm("रक्ताक्षि", "Raktākṣi"),
        BilingualTerm("क्रोधन", "Krodhana"),
        BilingualTerm("अक्षय", "Akṣaya")
    )
}
