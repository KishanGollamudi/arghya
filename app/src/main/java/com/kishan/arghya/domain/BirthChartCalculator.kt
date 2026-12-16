package com.kishan.arghya.domain

import com.kishan.arghya.data.model.BilingualTerm
import com.kishan.arghya.data.model.UserProfile
import io.github.cosinekitty.astronomy.Time
import io.github.cosinekitty.astronomy.eclipticGeoMoon
import io.github.cosinekitty.astronomy.siderealTime
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class BirthPlaceCity(
    val id: String,
    val name: String,
    val region: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class BirthChartInput(
    val birthDateIso: String,
    val birthTime24: String,
    val birthPlace: BirthPlaceCity
)

data class BirthChartResult(
    val rashi: BilingualTerm,
    val rashiIndex1Based: Int,
    val nakshatra: BilingualTerm,
    val nakshatraIndex1Based: Int,
    val nakshatraPada: Int,
    val lagna: BilingualTerm,
    val lagnaIndex1Based: Int,
    val siderealMoonLongitude: Double,
    val siderealAscendantLongitude: Double,
    val ayanamsaDegrees: Double
)

/**
 * 100% offline Vedic birth-chart (Janma Kundali) calculator powered by
 * `com.github.cosinekitty:astronomy` (VSOP87 / NOVAS) and Chitra Paksha (Lahiri) Ayanamsa.
 *
 * Computes:
 * - Sidereal Moon longitude -> Janma Rashi (1–12), Janma Nakshatra (1–27), and Pada (1–4).
 * - Sidereal Ascendant (Lagna) -> Local Sidereal Time (LST) from UT & observer longitude,
 *   mean obliquity of the ecliptic, and observer latitude:
 *   `atan2(cos(LST), -(sin(LST) * cos(obliquity) + tan(lat) * sin(obliquity))) - Lahiri Ayanamsa`.
 */
object BirthChartCalculator {

    private const val J2000_JD = 2451545.0
    private const val MS_PER_DAY = 86_400_000.0
    private const val NAKSHATRA_SPAN_DEG = 360.0 / 27.0 // 13° 20'
    private const val PADA_SPAN_DEG = 360.0 / 108.0     // 3° 20'

    fun inputFor(profile: UserProfile): BirthChartInput {
        val defaultCity = offlineBirthCities.first()
        val birthPlaceName = profile.birthPlaceName.ifBlank { defaultCity.name }
        val savedCity = if (profile.birthTimezoneId.isNotBlank()) {
            offlineBirthCities.firstOrNull {
                it.name.equals(birthPlaceName, ignoreCase = true) &&
                    it.timeZoneId == profile.birthTimezoneId
            } ?: BirthPlaceCity(
                id = "saved_birth_place",
                name = birthPlaceName,
                region = profile.birthTimezoneId,
                latitude = profile.birthLatitude,
                longitude = profile.birthLongitude,
                timeZoneId = profile.birthTimezoneId
            )
        } else {
            offlineBirthCities.firstOrNull { it.name.equals(birthPlaceName, ignoreCase = true) }
                ?: defaultCity
        }
        return BirthChartInput(
            birthDateIso = profile.birthDateIso
                .takeIf { it.matches(Regex("\\d{4}-\\d{2}-\\d{2}")) }
                ?: "1995-01-15",
            birthTime24 = profile.birthTime24
                .takeIf { it.matches(Regex("\\d{2}:\\d{2}")) }
                ?: "06:30",
            birthPlace = savedCity
        )
    }

    fun calculate(input: BirthChartInput): BirthChartResult {
        val date = input.birthDateIso.split('-')
        val time = input.birthTime24.split(':')
        require(date.size == 3 && time.size == 2) {
            "Birth date must be YYYY-MM-DD and birth time must be HH:mm"
        }
        return calculate(
            year = requireNotNull(date[0].toIntOrNull()) { "Invalid birth year" },
            month1Based = requireNotNull(date[1].toIntOrNull()) { "Invalid birth month" },
            dayOfMonth = requireNotNull(date[2].toIntOrNull()) { "Invalid birth day" },
            hour24 = requireNotNull(time[0].toIntOrNull()) { "Invalid birth hour" },
            minute = requireNotNull(time[1].toIntOrNull()) { "Invalid birth minute" },
            latitude = input.birthPlace.latitude,
            longitude = input.birthPlace.longitude,
            timeZoneId = input.birthPlace.timeZoneId
        )
    }

    fun calculate(
        year: Int,
        month1Based: Int,
        dayOfMonth: Int,
        hour24: Int,
        minute: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String
    ): BirthChartResult {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month1Based - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, dayOfMonth.coerceIn(1, 31))
            set(Calendar.HOUR_OF_DAY, hour24.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return calculateFromEpochMillis(
            epochMillis = cal.timeInMillis,
            latitude = latitude,
            longitude = longitude
        )
    }

    fun calculateFromEpochMillis(
        epochMillis: Long,
        latitude: Double,
        longitude: Double
    ): BirthChartResult {
        val astroTime = Time.fromMillisecondsSince1970(epochMillis)
        val ayanamsa = PanchangEngine.chitraPakshaAyanamsaDeg(epochMillis)

        // 1. Sidereal Moon -> Janma Rashi (1..12), Janma Nakshatra (1..27), Pada (1..4)
        val tropicalMoonLon = eclipticGeoMoon(astroTime).lon
        val siderealMoonLon = norm360(tropicalMoonLon - ayanamsa)

        val rashiIdx0 = floor(siderealMoonLon / 30.0).toInt().coerceIn(0, 11)
        val nakshatraIdx0 = floor(siderealMoonLon / NAKSHATRA_SPAN_DEG).toInt().coerceIn(0, 26)
        val offsetInNakshatra = siderealMoonLon - (nakshatraIdx0 * NAKSHATRA_SPAN_DEG)
        val pada = (floor(offsetInNakshatra / PADA_SPAN_DEG).toInt() + 1).coerceIn(1, 4)

        // 2. Sidereal Ascendant (Lagna)
        // GMST in hours (0..24) from CosineKitty -> convert to degrees (x 15) + East longitude = LST
        val gmstHours = siderealTime(astroTime)
        val lstDeg = norm360(gmstHours * 15.0 + longitude)
        val lstRad = lstDeg * PI / 180.0

        // Mean obliquity of the ecliptic (IAU 2006 / Laskar)
        val jd = epochMillis / MS_PER_DAY + 2440587.5
        val julianCenturies = (jd - J2000_JD) / 36525.0
        val obliquityDeg = 23.4392911 -
            0.013004167 * julianCenturies -
            0.0000001639 * julianCenturies * julianCenturies +
            0.0000005036 * julianCenturies * julianCenturies * julianCenturies
        val epsRad = obliquityDeg * PI / 180.0

        // Clamp latitude safely away from exact poles (±89.5°)
        val latRad = latitude.coerceIn(-89.5, 89.5) * PI / 180.0

        val tropicalAscRad = atan2(
            cos(lstRad),
            -(sin(lstRad) * cos(epsRad) + tan(latRad) * sin(epsRad))
        )
        val tropicalAscDeg = norm360(tropicalAscRad * 180.0 / PI)
        val siderealAscDeg = norm360(tropicalAscDeg - ayanamsa)
        val lagnaIdx0 = floor(siderealAscDeg / 30.0).toInt().coerceIn(0, 11)

        return BirthChartResult(
            rashi = PanchangEngine.RASHIS[rashiIdx0],
            rashiIndex1Based = rashiIdx0 + 1,
            nakshatra = PanchangEngine.NAKSHATRAS[nakshatraIdx0],
            nakshatraIndex1Based = nakshatraIdx0 + 1,
            nakshatraPada = pada,
            lagna = PanchangEngine.RASHIS[lagnaIdx0],
            lagnaIndex1Based = lagnaIdx0 + 1,
            siderealMoonLongitude = siderealMoonLon,
            siderealAscendantLongitude = siderealAscDeg,
            ayanamsaDegrees = ayanamsa
        )
    }

    private fun norm360(deg: Double): Double = ((deg % 360.0) + 360.0) % 360.0

    /**
     * Curated offline database of major Indian, UK/European, North American, and APAC cities
     * with exact coordinates and IANA time zones for offline birth-chart calculation.
     */
    val offlineBirthCities: List<BirthPlaceCity> = listOf(
        // India
        BirthPlaceCity("hyderabad", "Hyderabad", "Telangana, India", 17.3850, 78.4867, "Asia/Kolkata"),
        BirthPlaceCity("warangal", "Warangal", "Telangana, India", 17.9689, 79.5941, "Asia/Kolkata"),
        BirthPlaceCity("vijayawada", "Vijayawada", "Andhra Pradesh, India", 16.5062, 80.6480, "Asia/Kolkata"),
        BirthPlaceCity("visakhapatnam", "Visakhapatnam", "Andhra Pradesh, India", 17.6868, 83.2185, "Asia/Kolkata"),
        BirthPlaceCity("guntur", "Guntur", "Andhra Pradesh, India", 16.3067, 80.4365, "Asia/Kolkata"),
        BirthPlaceCity("tirupati", "Tirupati", "Andhra Pradesh, India", 13.6288, 79.4192, "Asia/Kolkata"),
        BirthPlaceCity("rajahmundry", "Rajahmundry", "Andhra Pradesh, India", 17.0005, 81.8040, "Asia/Kolkata"),
        BirthPlaceCity("kakinada", "Kakinada", "Andhra Pradesh, India", 16.9891, 82.2475, "Asia/Kolkata"),
        BirthPlaceCity("nellore", "Nellore", "Andhra Pradesh, India", 14.4426, 79.9865, "Asia/Kolkata"),
        BirthPlaceCity("bengaluru", "Bengaluru", "Karnataka, India", 12.9716, 77.5946, "Asia/Kolkata"),
        BirthPlaceCity("mysuru", "Mysuru", "Karnataka, India", 12.2958, 76.6394, "Asia/Kolkata"),
        BirthPlaceCity("mangaluru", "Mangaluru", "Karnataka, India", 12.9141, 74.8560, "Asia/Kolkata"),
        BirthPlaceCity("hubballi", "Hubballi", "Karnataka, India", 15.3647, 75.1240, "Asia/Kolkata"),
        BirthPlaceCity("chennai", "Chennai", "Tamil Nadu, India", 13.0827, 80.2707, "Asia/Kolkata"),
        BirthPlaceCity("madurai", "Madurai", "Tamil Nadu, India", 9.9252, 78.1198, "Asia/Kolkata"),
        BirthPlaceCity("coimbatore", "Coimbatore", "Tamil Nadu, India", 11.0168, 76.9558, "Asia/Kolkata"),
        BirthPlaceCity("trichy", "Tiruchirappalli", "Tamil Nadu, India", 10.7905, 78.7047, "Asia/Kolkata"),
        BirthPlaceCity("kanchipuram", "Kanchipuram", "Tamil Nadu, India", 12.8342, 79.7036, "Asia/Kolkata"),
        BirthPlaceCity("kochi", "Kochi", "Kerala, India", 9.9312, 76.2673, "Asia/Kolkata"),
        BirthPlaceCity("thiruvananthapuram", "Thiruvananthapuram", "Kerala, India", 8.5241, 76.9366, "Asia/Kolkata"),
        BirthPlaceCity("mumbai", "Mumbai", "Maharashtra, India", 19.0760, 72.8777, "Asia/Kolkata"),
        BirthPlaceCity("pune", "Pune", "Maharashtra, India", 18.5204, 73.8567, "Asia/Kolkata"),
        BirthPlaceCity("nagpur", "Nagpur", "Maharashtra, India", 21.1458, 79.0882, "Asia/Kolkata"),
        BirthPlaceCity("nashik", "Nashik", "Maharashtra, India", 19.9975, 73.7898, "Asia/Kolkata"),
        BirthPlaceCity("ahmedabad", "Ahmedabad", "Gujarat, India", 23.0225, 72.5714, "Asia/Kolkata"),
        BirthPlaceCity("surat", "Surat", "Gujarat, India", 21.1702, 72.8311, "Asia/Kolkata"),
        BirthPlaceCity("vadodara", "Vadodara", "Gujarat, India", 22.3072, 73.1812, "Asia/Kolkata"),
        BirthPlaceCity("delhi", "New Delhi", "Delhi NCR, India", 28.6139, 77.2090, "Asia/Kolkata"),
        BirthPlaceCity("jaipur", "Jaipur", "Rajasthan, India", 26.9124, 75.7873, "Asia/Kolkata"),
        BirthPlaceCity("lucknow", "Lucknow", "Uttar Pradesh, India", 26.8467, 80.9462, "Asia/Kolkata"),
        BirthPlaceCity("varanasi", "Varanasi (Kashi)", "Uttar Pradesh, India", 25.3176, 82.9739, "Asia/Kolkata"),
        BirthPlaceCity("prayagraj", "Prayagraj", "Uttar Pradesh, India", 25.4358, 81.8463, "Asia/Kolkata"),
        BirthPlaceCity("ayodhya", "Ayodhya", "Uttar Pradesh, India", 26.7922, 82.1998, "Asia/Kolkata"),
        BirthPlaceCity("indore", "Indore", "Madhya Pradesh, India", 22.7196, 75.8577, "Asia/Kolkata"),
        BirthPlaceCity("bhopal", "Bhopal", "Madhya Pradesh, India", 23.2599, 77.4126, "Asia/Kolkata"),
        BirthPlaceCity("ujjain", "Ujjain", "Madhya Pradesh, India", 23.1765, 75.7885, "Asia/Kolkata"),
        BirthPlaceCity("kolkata", "Kolkata", "West Bengal, India", 22.5726, 88.3639, "Asia/Kolkata"),
        BirthPlaceCity("bhubaneswar", "Bhubaneswar", "Odisha, India", 20.2961, 85.8245, "Asia/Kolkata"),
        BirthPlaceCity("patna", "Patna", "Bihar, India", 25.5941, 85.1376, "Asia/Kolkata"),
        BirthPlaceCity("chandigarh", "Chandigarh", "Punjab/Haryana, India", 30.7333, 76.7794, "Asia/Kolkata"),
        BirthPlaceCity("guwahati", "Guwahati", "Assam, India", 26.1445, 91.7362, "Asia/Kolkata"),

        // UK & Europe
        BirthPlaceCity("london", "London", "United Kingdom", 51.5072, -0.1276, "Europe/London"),
        BirthPlaceCity("manchester", "Manchester", "United Kingdom", 53.4808, -2.2426, "Europe/London"),
        BirthPlaceCity("birmingham", "Birmingham", "United Kingdom", 52.4862, -1.8904, "Europe/London"),
        BirthPlaceCity("edinburgh", "Edinburgh", "United Kingdom", 55.9533, -3.1883, "Europe/London"),
        BirthPlaceCity("dublin", "Dublin", "Ireland", 53.3498, -6.2603, "Europe/Dublin"),
        BirthPlaceCity("frankfurt", "Frankfurt", "Germany", 50.1109, 8.6821, "Europe/Berlin"),
        BirthPlaceCity("berlin", "Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
        BirthPlaceCity("amsterdam", "Amsterdam", "Netherlands", 52.3676, 4.9041, "Europe/Amsterdam"),
        BirthPlaceCity("paris", "Paris", "France", 48.8566, 2.3522, "Europe/Paris"),
        BirthPlaceCity("zurich", "Zurich", "Switzerland", 47.3769, 8.5417, "Europe/Zurich"),
        BirthPlaceCity("stockholm", "Stockholm", "Sweden", 59.3293, 18.0686, "Europe/Stockholm"),

        // Americas, Middle East & APAC
        BirthPlaceCity("new_york", "New York", "USA", 40.7128, -74.0060, "America/New_York"),
        BirthPlaceCity("chicago", "Chicago", "USA", 41.8781, -87.6298, "America/Chicago"),
        BirthPlaceCity("dallas", "Dallas", "USA", 32.7767, -96.7970, "America/Chicago"),
        BirthPlaceCity("san_francisco", "San Francisco", "USA", 37.7749, -122.4194, "America/Los_Angeles"),
        BirthPlaceCity("seattle", "Seattle", "USA", 47.6062, -122.3321, "America/Los_Angeles"),
        BirthPlaceCity("toronto", "Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
        BirthPlaceCity("dubai", "Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        BirthPlaceCity("singapore", "Singapore", "Singapore", 1.3521, 103.8198, "Asia/Singapore"),
        BirthPlaceCity("sydney", "Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        BirthPlaceCity("melbourne", "Melbourne", "Australia", -37.8136, 144.9631, "Australia/Melbourne")
    )
}
