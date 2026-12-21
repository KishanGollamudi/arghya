package com.kishan.arghya.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kishan.arghya.data.model.BilingualTerm
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.PanchangDataSource
import com.kishan.arghya.data.model.PanchangInfo
import com.kishan.arghya.data.remote.DrikPanchangApiClient
import com.kishan.arghya.domain.PanchangEngine
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val Context.panchangCacheStore by preferencesDataStore(name = "arghya_drik_cache")

/**
 * Dual-engine Drik Panchang provider with zero API keys or logins:
 * 1. Primary Online Source: Keyless JPL DE421 FreeHoroscopeAPI (`/api/v1/panchang` & `/api/v1/times`),
 *    cached once per day per city in Jetpack DataStore keyed by `YYYY-MM-DD_lat_lng`.
 * 2. Offline Fallback & Real-Time Transition Math: High-precision CosineKitty Astronomy Engine
 *    (VSOP87 / NOVAS C 3.1) via [PanchangEngine], engaged silently with zero error popups.
 */
class PanchangRepository(
    private val context: Context,
    private val apiClient: DrikPanchangApiClient = DrikPanchangApiClient()
) {

    suspend fun getPanchang(
        city: CityKshetra,
        nowMillis: Long = System.currentTimeMillis(),
        isUsingGps: Boolean = false
    ): PanchangInfo {
        // Compute local VSOP87 baseline immediately (provides Samvatsara, Ayana, Ritu, Masa,
        // exact searchMoonPhase transitions, and seamless offline fallback)
        val vsopBaseline = PanchangEngine.compute(city, nowMillis, isUsingGps)

        val dateIso = formatLocalDateIso(city.timeZoneId, nowMillis)
        val cacheKey = buildDailyCacheKey(dateIso, city.latitude, city.longitude)

        val cachedBundle = readCachedPayload(cacheKey)
        if (cachedBundle != null) {
            val parsed = parseDrikBundleIntoPanchang(
                bundleJson = cachedBundle,
                baseline = vsopBaseline,
                nowMillis = nowMillis,
                source = PanchangDataSource.DRIK_CACHED
            )
            if (parsed != null) return parsed
        }

        val freshBundle = apiClient.fetchDailyBundleJson(
            latitude = city.latitude,
            longitude = city.longitude,
            dateIso = dateIso
        ) ?: return vsopBaseline

        val parsedFresh = parseDrikBundleIntoPanchang(
            bundleJson = freshBundle,
            baseline = vsopBaseline,
            nowMillis = nowMillis,
            source = PanchangDataSource.DRIK_API
        ) ?: return vsopBaseline

        saveCachedPayload(cacheKey, freshBundle)
        return parsedFresh
    }

    private suspend fun readCachedPayload(cacheKey: String): String? {
        val prefs = context.panchangCacheStore.data.first()
        return if (prefs[KEY_CACHE_KEY] == cacheKey) prefs[KEY_CACHE_PAYLOAD] else null
    }

    private suspend fun saveCachedPayload(cacheKey: String, payloadJson: String) {
        context.panchangCacheStore.edit { p ->
            p[KEY_CACHE_KEY] = cacheKey
            p[KEY_CACHE_PAYLOAD] = payloadJson
        }
    }

    private fun formatLocalDateIso(timeZoneId: String, epochMillis: Long): String {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
        return dateFmt.format(Date(epochMillis))
    }

    internal fun buildDailyCacheKey(dateIso: String, latitude: Double, longitude: Double): String {
        val roundedLat = String.format(Locale.US, "%.2f", latitude)
        val roundedLon = String.format(Locale.US, "%.2f", longitude)
        return "${dateIso}_${roundedLat}_${roundedLon}"
    }

    internal fun parseDrikBundleIntoPanchang(
        bundleJson: String,
        baseline: PanchangInfo,
        nowMillis: Long,
        source: PanchangDataSource
    ): PanchangInfo? {
        return try {
            val root = JSONObject(bundleJson)
            val panchangObj = root.optJSONObject("panchang")?.let { it.optJSONObject("data") ?: it }
            val timesObj = root.optJSONObject("times")?.let { it.optJSONObject("data") ?: it }
            if (panchangObj == null && timesObj == null) return null

            val tz = TimeZone.getTimeZone(baseline.city.timeZoneId)
            val timeFmt = SimpleDateFormat("h:mm a", Locale.US).apply { timeZone = tz }

            // Extract Sunrise, Sunset, Solar Noon from /api/v1/times (preferred) or /api/v1/panchang
            val sunObj = timesObj?.optJSONObject("sun")
            val rawSunrise = firstNonBlank(
                sunObj?.optString("sunrise"),
                timesObj?.optString("sunrise"),
                panchangObj?.optString("sunrise")
            )
            val rawSunset = firstNonBlank(
                sunObj?.optString("sunset"),
                timesObj?.optString("sunset"),
                panchangObj?.optString("sunset")
            )
            val rawSolarNoon = firstNonBlank(
                sunObj?.optString("solar_noon"),
                sunObj?.optString("solarNoon"),
                timesObj?.optString("solar_noon"),
                timesObj?.optString("solarNoon")
            )

            val sunriseMillis = parseFlexibleTime(rawSunrise, nowMillis, tz) ?: baseline.sunriseEpochMillis
            val sunsetMillis = parseFlexibleTime(rawSunset, nowMillis, tz) ?: baseline.sunsetEpochMillis
            val solarNoonMillis = parseFlexibleTime(rawSolarNoon, nowMillis, tz)
                ?: ((sunriseMillis + sunsetMillis) / 2L)

            val (windows, highlighted, statusDetail) = PanchangEngine.buildSandhyaSchedule(
                sunriseMillis = sunriseMillis,
                solarNoonMillis = solarNoonMillis,
                sunsetMillis = sunsetMillis,
                nowMillis = nowMillis,
                tz = tz
            )

            // Parse Tithi, Paksha, and optional end transition time
            val tithiNode = extractActiveElement(panchangObj, "tithi", nowMillis, tz)
            val tithiRawName = extractFieldString(tithiNode, "name")
                ?: panchangObj?.optString("tithi").takeUnless { it.isNullOrBlank() || it.startsWith("{") || it.startsWith("[") }
                ?: ""
            val pakshaRaw = extractFieldString(tithiNode, "paksha")
                ?: panchangObj?.optString("paksha").orEmpty()
            val tithiEndRaw = firstNonBlank(
                extractFieldString(tithiNode, "end"),
                extractFieldString(tithiNode, "end_time"),
                extractFieldString(tithiNode, "ends_at")
            )
            val parsedTithiEnd = parseFlexibleTime(tithiEndRaw, nowMillis, tz)?.let { endMs ->
                "ends ${timeFmt.format(Date(endMs))}"
            } ?: baseline.formattedTithiEnd

            val tithiTerm = mapTithi(tithiRawName) ?: baseline.tithi
            val pakshaTerm = mapPaksha(pakshaRaw)
                ?: mapPaksha(tithiRawName)
                ?: baseline.paksha

            // Parse Nakshatra, Yoga, Karana, Weekday
            val nakshatraNode = extractActiveElement(panchangObj, "nakshatra", nowMillis, tz)
            val nakshatraRaw = extractFieldString(nakshatraNode, "name")
                ?: panchangObj?.optString("nakshatra").takeUnless { it.isNullOrBlank() || it.startsWith("{") || it.startsWith("[") }
                ?: ""
            val nakshatraTerm = mapNakshatra(nakshatraRaw) ?: baseline.nakshatra

            val yogaNode = extractActiveElement(panchangObj, "yoga", nowMillis, tz)
            val yogaRaw = extractFieldString(yogaNode, "name")
                ?: panchangObj?.optString("yoga").takeUnless { it.isNullOrBlank() || it.startsWith("{") || it.startsWith("[") }
                ?: ""
            val yogaTerm = mapYoga(yogaRaw) ?: baseline.yoga

            val karanaNode = extractActiveElement(panchangObj, "karana", nowMillis, tz)
            val karanaRaw = extractFieldString(karanaNode, "name")
                ?: panchangObj?.optString("karana").takeUnless { it.isNullOrBlank() || it.startsWith("{") || it.startsWith("[") }
                ?: ""
            val karanaTerm = mapKarana(karanaRaw) ?: baseline.karana

            val weekdayObj = panchangObj?.optJSONObject("weekday")
            val weekdayRaw = firstNonBlank(
                weekdayObj?.optString("name"),
                panchangObj?.optString("weekday").takeUnless { it.isNullOrBlank() || it.startsWith("{") },
                panchangObj?.optString("vaara"),
                panchangObj?.optString("vara"),
                panchangObj?.optString("day")
            ).orEmpty()
            val vasaraTerm = mapVaara(weekdayRaw) ?: baseline.vasara

            val tithiIndex30 = PanchangEngine.tithiIndex30FromPakshaAndTithi(pakshaTerm, tithiTerm)
                ?: baseline.tithiIndex30
            val vrataAlert = PanchangEngine.detectVrataAlert(tithiIndex30)
            val localCal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
            val muhurtaKaala = PanchangEngine.computeMuhurtaKaala(
                sunriseMillis = sunriseMillis,
                solarNoonMillis = solarNoonMillis,
                sunsetMillis = sunsetMillis,
                nowMillis = nowMillis,
                dayOfWeek = localCal.get(Calendar.DAY_OF_WEEK),
                tz = tz
            )

            baseline.copy(
                dataSource = source,
                sunriseEpochMillis = sunriseMillis,
                solarNoonEpochMillis = solarNoonMillis,
                sunsetEpochMillis = sunsetMillis,
                formattedSunrise = timeFmt.format(Date(sunriseMillis)),
                formattedSolarNoon = timeFmt.format(Date(solarNoonMillis)),
                formattedSunset = timeFmt.format(Date(sunsetMillis)),
                sandhyaWindows = windows,
                highlightedWindow = highlighted,
                statusDetailText = statusDetail,
                paksha = pakshaTerm,
                tithi = tithiTerm,
                tithiNumber = ((tithiIndex30 - 1) % 15) + 1,
                tithiIndex30 = tithiIndex30,
                formattedTithiEnd = parsedTithiEnd,
                vasara = vasaraTerm,
                nakshatra = nakshatraTerm,
                yoga = yogaTerm,
                karana = karanaTerm,
                vrataAlert = vrataAlert,
                isShravanaPurnima = baseline.masa.iast.contains("Śrāvaṇa") && tithiIndex30 == 15,
                muhurtaKaala = muhurtaKaala
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun extractActiveElement(
        parent: JSONObject?,
        key: String,
        nowMillis: Long,
        tz: TimeZone
    ): JSONObject? {
        if (parent == null || !parent.has(key)) return null
        val obj = parent.optJSONObject(key)
        if (obj != null) return obj
        val arr: JSONArray = parent.optJSONArray(key) ?: return null
        if (arr.length() == 0) return null
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            val start = parseFlexibleTime(item.optString("start"), nowMillis, tz)
            val end = parseFlexibleTime(item.optString("end"), nowMillis, tz)
            if (start != null && end != null && nowMillis in start..end) {
                return item
            }
        }
        return arr.optJSONObject(0)
    }

    private fun extractFieldString(obj: JSONObject?, key: String): String? =
        obj?.optString(key)?.takeIf { it.isNotBlank() && it != "null" }

    private fun firstNonBlank(vararg values: String?): String? =
        values.firstOrNull { !it.isNullOrBlank() && it != "null" }

    /**
     * Parses full ISO-8601 timestamps (with Z or offset) as well as local `HH:mm:ss` / `HH:mm` / `h:mm a`
     * strings relative to the observer's current local calendar date.
     */
    internal fun parseFlexibleTime(raw: String?, referenceEpochMillis: Long, tz: TimeZone): Long? {
        if (raw.isNullOrBlank() || raw == "null") return null
        val trimmed = raw.trim()

        // 1. Try ISO-8601 full datetime
        if (trimmed.contains("T")) {
            val normalized = trimmed
                .replace(Regex("\\.\\d+"), "")
                .replace(Regex("Z$"), "+0000")
                .replace(Regex("([+-]\\d{2}):(\\d{2})$"), "$1$2")
            for (pattern in listOf("yyyy-MM-dd'T'HH:mm:ssZ", "yyyy-MM-dd'T'HH:mmZ", "yyyy-MM-dd'T'HH:mm:ss")) {
                try {
                    val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                        if (!pattern.endsWith("Z")) timeZone = tz
                    }
                    val parsed = fmt.parse(normalized)
                    if (parsed != null) return parsed.time
                } catch (_: Exception) {
                    // try next pattern
                }
            }
        }

        // 2. Try HH:mm:ss / HH:mm / h:mm a anchored on reference local date
        val cal = Calendar.getInstance(tz).apply { timeInMillis = referenceEpochMillis }
        val localPatterns = listOf("HH:mm:ss", "HH:mm", "h:mm:ss a", "h:mm a")
        for (pattern in localPatterns) {
            try {
                val fmt = SimpleDateFormat(pattern, Locale.US).apply { timeZone = tz }
                val parsed = fmt.parse(trimmed) ?: continue
                val timeCal = Calendar.getInstance(tz).apply { time = parsed }
                cal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
                cal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
                cal.set(Calendar.SECOND, timeCal.get(Calendar.SECOND))
                cal.set(Calendar.MILLISECOND, 0)
                return cal.timeInMillis
            } catch (_: Exception) {
                // try next pattern
            }
        }
        return null
    }

    private fun mapPaksha(raw: String): BilingualTerm? {
        val norm = raw.lowercase(Locale.US)
        return when {
            norm.contains("shukla") || norm.contains("sukla") ->
                BilingualTerm("शुक्ल पक्षे", "Śukla Pakṣe")
            norm.contains("krishna") || norm.contains("krsna") ->
                BilingualTerm("कृष्ण पक्षे", "Kṛṣṇa Pakṣe")
            else -> null
        }
    }

    private fun mapVaara(raw: String): BilingualTerm? {
        val norm = raw.lowercase(Locale.US)
        return when {
            norm.contains("sun") || norm.contains("ravi") || norm.contains("bhanu") -> PanchangEngine.VASARAS[0]
            norm.contains("mon") || norm.contains("som") || norm.contains("indu") -> PanchangEngine.VASARAS[1]
            norm.contains("tue") || norm.contains("mangal") || norm.contains("bhaum") -> PanchangEngine.VASARAS[2]
            norm.contains("wed") || norm.contains("budh") || norm.contains("saumya") -> PanchangEngine.VASARAS[3]
            norm.contains("thu") || norm.contains("guru") || norm.contains("brihaspati") -> PanchangEngine.VASARAS[4]
            norm.contains("fri") || norm.contains("shukra") || norm.contains("bhrigu") -> PanchangEngine.VASARAS[5]
            norm.contains("sat") || norm.contains("shani") || norm.contains("sthira") -> PanchangEngine.VASARAS[6]
            else -> null
        }
    }

    private fun mapTithi(raw: String): BilingualTerm? {
        val norm = normalizeAscii(raw)
        if (norm.isBlank()) return null
        return when {
            norm.contains("pratipad") -> PanchangEngine.TITHIS_1_TO_14[0]
            norm.contains("dvitiya") || norm.contains("dwitiya") -> PanchangEngine.TITHIS_1_TO_14[1]
            norm.contains("tritiya") -> PanchangEngine.TITHIS_1_TO_14[2]
            norm.contains("chaturth") && !norm.contains("dash") -> PanchangEngine.TITHIS_1_TO_14[3]
            norm.contains("pancham") -> PanchangEngine.TITHIS_1_TO_14[4]
            norm.contains("shasht") || norm.contains("sast") -> PanchangEngine.TITHIS_1_TO_14[5]
            norm.contains("saptam") -> PanchangEngine.TITHIS_1_TO_14[6]
            norm.contains("ashtam") || norm.contains("astam") -> PanchangEngine.TITHIS_1_TO_14[7]
            norm.contains("navam") -> PanchangEngine.TITHIS_1_TO_14[8]
            norm.contains("ekadash") -> PanchangEngine.TITHIS_1_TO_14[10]
            norm.contains("dwadash") || norm.contains("dvadash") -> PanchangEngine.TITHIS_1_TO_14[11]
            norm.contains("trayodash") -> PanchangEngine.TITHIS_1_TO_14[12]
            norm.contains("chaturdash") -> PanchangEngine.TITHIS_1_TO_14[13]
            norm.contains("dasham") -> PanchangEngine.TITHIS_1_TO_14[9]
            norm.contains("purnima") || norm.contains("poornima") -> BilingualTerm("पूर्णिमायाम्", "Pūrṇimāyām")
            norm.contains("amavas") -> BilingualTerm("अमावास्यायाम्", "Amāvāsyāyām")
            else -> null
        }
    }

    private fun mapNakshatra(raw: String): BilingualTerm? {
        val norm = normalizeAscii(raw)
        if (norm.isBlank()) return null
        val matchers = listOf(
            "ashwini", "bharani", "krittika", "rohini", "mrigashir", "ardra", "punarvasu",
            "pushya", "ashlesha", "magha", "purvaphalguni", "uttaraphalguni", "hasta", "chitra",
            "swati", "vishakha", "anuradha", "jyeshtha", "mula", "purvashadha", "uttarashadha",
            "shravana", "dhanishtha", "shatabhisha", "purvabhadrapada", "uttarabhadrapada", "revati"
        )
        val idx = matchers.indexOfFirst { key ->
            norm.contains(key) ||
                (key == "mula" && norm.contains("moola")) ||
                (key == "ardra" && norm.contains("thiruvathira")) ||
                (key == "shravana" && norm.contains("sravana")) ||
                (key == "purvaphalguni" && norm.contains("purva") && norm.contains("phalguni")) ||
                (key == "uttaraphalguni" && norm.contains("uttara") && norm.contains("phalguni")) ||
                (key == "purvashadha" && norm.contains("purva") && norm.contains("shadha")) ||
                (key == "uttarashadha" && norm.contains("uttara") && norm.contains("shadha")) ||
                (key == "purvabhadrapada" && norm.contains("purva") && norm.contains("bhadra")) ||
                (key == "uttarabhadrapada" && norm.contains("uttara") && norm.contains("bhadra"))
        }
        return if (idx in PanchangEngine.NAKSHATRAS.indices) PanchangEngine.NAKSHATRAS[idx] else null
    }

    private fun mapYoga(raw: String): BilingualTerm? {
        val norm = normalizeAscii(raw)
        if (norm.isBlank()) return null
        val matchers = listOf(
            "vishkambh", "priti", "ayushman", "saubhagy", "shobhan", "atigand", "sukarm",
            "dhriti", "shool", "gand", "vriddhi", "dhruva", "vyaghat", "harshan", "vajra",
            "siddhi", "vyatipat", "variyan", "parigh", "shiva", "siddha", "sadhya", "shubha",
            "shukla", "brahma", "aindra", "vaidhriti"
        )
        val idx = matchers.indexOfFirst { key ->
            norm.contains(key) ||
                (key == "shool" && norm.contains("shula")) ||
                (key == "aindra" && norm.contains("indra")) ||
                (key == "priti" && norm.contains("preeti"))
        }
        return if (idx in PanchangEngine.YOGAS.indices) PanchangEngine.YOGAS[idx] else null
    }

    private fun mapKarana(raw: String): BilingualTerm? {
        val norm = normalizeAscii(raw)
        if (norm.isBlank()) return null
        return when {
            norm.contains("bava") -> PanchangEngine.ALL_KARANAS[0]
            norm.contains("balava") -> PanchangEngine.ALL_KARANAS[1]
            norm.contains("kaulava") -> PanchangEngine.ALL_KARANAS[2]
            norm.contains("taitila") -> PanchangEngine.ALL_KARANAS[3]
            norm.contains("garaja") || norm.contains("gara") -> PanchangEngine.ALL_KARANAS[4]
            norm.contains("vanija") -> PanchangEngine.ALL_KARANAS[5]
            norm.contains("vishti") || norm.contains("bhadra") -> PanchangEngine.ALL_KARANAS[6]
            norm.contains("kimstughna") || norm.contains("kinstughna") -> PanchangEngine.ALL_KARANAS[7]
            norm.contains("shakuni") -> PanchangEngine.ALL_KARANAS[8]
            norm.contains("chatushpad") -> PanchangEngine.ALL_KARANAS[9]
            norm.contains("naga") -> PanchangEngine.ALL_KARANAS[10]
            else -> null
        }
    }

    private fun normalizeAscii(raw: String): String =
        raw.lowercase(Locale.US).replace(" ", "").replace("-", "").replace("_", "")

    companion object {
        private val KEY_CACHE_KEY = stringPreferencesKey("drik_cache_key")
        private val KEY_CACHE_PAYLOAD = stringPreferencesKey("drik_cache_payload")
    }
}
