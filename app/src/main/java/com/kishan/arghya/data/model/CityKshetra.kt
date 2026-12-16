package com.kishan.arghya.data.model

import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class CityKshetra(
    val id: String,
    val displayName: String,
    val displayNameDevanagari: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val elevationMeters: Double,
    val timeZoneId: String,
    val kshetraDevanagari: String,
    val kshetraIast: String
)

object CityKshetraDirectory {
    const val DEFAULT_CITY_ID = "hyderabad"

    val cities: List<CityKshetra> = listOf(
        // Major Indian Regions & Kshetras
        CityKshetra(
            id = "hyderabad",
            displayName = "Hyderabad",
            displayNameDevanagari = "भाग्यनगरम् (हैदराबाद)",
            country = "India",
            latitude = 17.3850,
            longitude = 78.4867,
            elevationMeters = 505.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, दक्षिणापथे, गोदावरी-कृष्णयोर्मध्ये, भाग्यनगरे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Dakṣiṇāpathe, Godāvarī-Kṛṣṇayormadhye, Bhāgyanagare"
        ),
        CityKshetra(
            id = "bengaluru",
            displayName = "Bengaluru",
            displayNameDevanagari = "बेङ्गलूरु नगरम्",
            country = "India",
            latitude = 12.9716,
            longitude = 77.5946,
            elevationMeters = 920.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, दक्षिणापथे, कावेरी-पिनाकिनी मध्ये, बेङ्गलूरु नगरे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Dakṣiṇāpathe, Kāverī-Pinākinī Madhye, Beṅgalūru Nagare"
        ),
        CityKshetra(
            id = "chennai",
            displayName = "Chennai",
            displayNameDevanagari = "चेन्नपुरी नगरम्",
            country = "India",
            latitude = 13.0827,
            longitude = 80.2707,
            elevationMeters = 6.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, दक्षिणापथे, वेगवती-पयस्विनी मध्ये, चेन्नपुरी नगरे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Dakṣiṇāpathe, Vegavatī-Payasvinī Madhye, Cennapurī Nagare"
        ),
        CityKshetra(
            id = "mumbai",
            displayName = "Mumbai",
            displayNameDevanagari = "मुम्बापुरी नगरम्",
            country = "India",
            latitude = 19.0760,
            longitude = 72.8777,
            elevationMeters = 14.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, अपरान्ते, मुम्बापुरी नगरे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Aparānte, Mumbāpurī Nagare"
        ),
        CityKshetra(
            id = "delhi",
            displayName = "Delhi / NCR",
            displayNameDevanagari = "इन्द्रप्रस्थ (देहली)",
            country = "India",
            latitude = 28.6139,
            longitude = 77.2090,
            elevationMeters = 216.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, आर्यावर्ते, यमुना तीरे, इन्द्रप्रस्थ (देहली) नगरे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Āryāvarte, Yamunā Tīre, Indraprastha (Dehalī) Nagare"
        ),
        CityKshetra(
            id = "varanasi",
            displayName = "Kashi / Varanasi",
            displayNameDevanagari = "वाराणसी (काशी)",
            country = "India",
            latitude = 25.3176,
            longitude = 82.9739,
            elevationMeters = 81.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, आर्यावर्ते, भागीरथी तीरे, वाराणसी महाक्षेत्रे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Āryāvarte, Bhāgīrathī Tīre, Vārāṇasī Mahākṣetre"
        ),
        CityKshetra(
            id = "tirupati",
            displayName = "Tirupati",
            displayNameDevanagari = "तिरुपति (श्रीवेङ्कटाचलम्)",
            country = "India",
            latitude = 13.6288,
            longitude = 79.4192,
            elevationMeters = 162.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, दक्षिणापथे, सुवर्णमुखरी तीरे, श्रीवेङ्कटाचल क्षेत्रे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Dakṣiṇāpathe, Suvarṇamukharī Tīre, Śrīveṅkaṭācala Kṣetre"
        ),
        CityKshetra(
            id = "pune",
            displayName = "Pune",
            displayNameDevanagari = "पुण्यपत्तनम् (पुणे)",
            country = "India",
            latitude = 18.5204,
            longitude = 73.8567,
            elevationMeters = 560.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, दक्षिणापथे, मुठा नदी तीरे, पुण्यपत्तन नगरे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Dakṣiṇāpathe, Muṭhā Nadī Tīre, Puṇyapattana Nagare"
        ),
        CityKshetra(
            id = "sringeri",
            displayName = "Sringeri",
            displayNameDevanagari = "शृङ्गेरी",
            country = "India",
            latitude = 13.4198,
            longitude = 75.2567,
            elevationMeters = 672.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, दक्षिणापथे, तुङ्गा नदी तीरे, श्रीशारदापीठ शृङ्गगिरि क्षेत्रे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Dakṣiṇāpathe, Tuṅgā Nadī Tīre, Śrīśāradāpīṭha Śṛṅgagiri Kṣetre"
        ),
        CityKshetra(
            id = "kolkata",
            displayName = "Kolkata",
            displayNameDevanagari = "कलिकाता",
            country = "India",
            latitude = 22.5726,
            longitude = 88.3639,
            elevationMeters = 9.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, वङ्गदेशे, भागीरथी तीरे, कलिकाता महानगरे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Vaṅgadeśe, Bhāgīrathī Tīre, Kalikātā Mahānagare"
        ),

        // UK & Europe
        CityKshetra(
            id = "london",
            displayName = "London",
            displayNameDevanagari = "लण्डन नगरम्",
            country = "United Kingdom",
            latitude = 51.5072,
            longitude = -0.1276,
            elevationMeters = 11.0,
            timeZoneId = "Europe/London",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, थेम्स नदी तीरे, लण्डन नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Thems Nadī Tīre, Laṇḍana Nagare"
        ),
        CityKshetra(
            id = "manchester",
            displayName = "Manchester",
            displayNameDevanagari = "मैनचेस्टर नगरम्",
            country = "United Kingdom",
            latitude = 53.4808,
            longitude = -2.2426,
            elevationMeters = 38.0,
            timeZoneId = "Europe/London",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, इरवेल नदी तीरे, मैनचेस्टर नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Irvel Nadī Tīre, Mainceṣṭara Nagare"
        ),
        CityKshetra(
            id = "birmingham",
            displayName = "Birmingham",
            displayNameDevanagari = "बर्मिंघम नगरम्",
            country = "United Kingdom",
            latitude = 52.4862,
            longitude = -1.8904,
            elevationMeters = 140.0,
            timeZoneId = "Europe/London",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, रिया नदी तीरे, बर्मिंघम नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Riyā Nadī Tīre, Barmiṅghama Nagare"
        ),
        CityKshetra(
            id = "edinburgh",
            displayName = "Edinburgh",
            displayNameDevanagari = "एडिनबरा नगरम्",
            country = "United Kingdom",
            latitude = 55.9533,
            longitude = -3.1883,
            elevationMeters = 47.0,
            timeZoneId = "Europe/London",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, फोर्थ नदी तीरे, एडिनबरा नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Phorth Nadī Tīre, Eḍinabarā Nagare"
        ),
        CityKshetra(
            id = "dublin",
            displayName = "Dublin",
            displayNameDevanagari = "डबलिन नगरम्",
            country = "Ireland",
            latitude = 53.3498,
            longitude = -6.2603,
            elevationMeters = 20.0,
            timeZoneId = "Europe/Dublin",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, लिफी नदी तीरे, डबलिन नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Liphī Nadī Tīre, Ḍabalina Nagare"
        ),
        CityKshetra(
            id = "frankfurt",
            displayName = "Frankfurt",
            displayNameDevanagari = "फ्रैंकफर्ट नगरम्",
            country = "Germany",
            latitude = 50.1109,
            longitude = 8.6821,
            elevationMeters = 112.0,
            timeZoneId = "Europe/Berlin",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, माइन नदी तीरे, फ्रैंकफर्ट नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Māina Nadī Tīre, Phraiṅkapharṭa Nagare"
        ),
        CityKshetra(
            id = "berlin",
            displayName = "Berlin",
            displayNameDevanagari = "बर्लिन नगरम्",
            country = "Germany",
            latitude = 52.5200,
            longitude = 13.4050,
            elevationMeters = 34.0,
            timeZoneId = "Europe/Berlin",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, स्प्री नदी तीरे, बर्लिन नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Sprī Nadī Tīre, Barlina Nagare"
        ),
        CityKshetra(
            id = "amsterdam",
            displayName = "Amsterdam",
            displayNameDevanagari = "एम्सटर्डम नगरम्",
            country = "Netherlands",
            latitude = 52.3676,
            longitude = 4.9041,
            elevationMeters = 2.0,
            timeZoneId = "Europe/Amsterdam",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, आमस्टेल नदी तीरे, एम्सटर्डम नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Āmasṭela Nadī Tīre, Emsaṭarḍama Nagare"
        ),
        CityKshetra(
            id = "paris",
            displayName = "Paris",
            displayNameDevanagari = "पेरिस नगरम्",
            country = "France",
            latitude = 48.8566,
            longitude = 2.3522,
            elevationMeters = 35.0,
            timeZoneId = "Europe/Paris",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, सीन नदी तीरे, पेरिस नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Sīna Nadī Tīre, Perisa Nagare"
        ),
        CityKshetra(
            id = "zurich",
            displayName = "Zurich",
            displayNameDevanagari = "ज्यूरिख नगरम्",
            country = "Switzerland",
            latitude = 47.3769,
            longitude = 8.5417,
            elevationMeters = 408.0,
            timeZoneId = "Europe/Zurich",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, लिमाट नदी तीरे, ज्यूरिख नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Limāṭa Nadī Tīre, Jyūrikha Nagare"
        ),
        CityKshetra(
            id = "stockholm",
            displayName = "Stockholm",
            displayNameDevanagari = "स्टॉकहोम नगरम्",
            country = "Sweden",
            latitude = 59.3293,
            longitude = 18.0686,
            elevationMeters = 28.0,
            timeZoneId = "Europe/Stockholm",
            kshetraDevanagari = "क्रौञ्चद्वीपे, पश्चिमदेशे, मेलारेन तीरे, स्टॉकहोम नगरे",
            kshetraIast = "Krauñcadvīpe, Paścimadeśe, Melārena Tīre, Sṭōkahōma Nagare"
        ),

        // Global Cities
        CityKshetra(
            id = "new_york",
            displayName = "New York",
            displayNameDevanagari = "न्यूयॉर्क नगरम्",
            country = "United States",
            latitude = 40.7128,
            longitude = -74.0060,
            elevationMeters = 10.0,
            timeZoneId = "America/New_York",
            kshetraDevanagari = "क्रौञ्चद्वीपे, रमणकवर्षे, ऐन्द्रखण्डे, हडसन नदी तीरे, न्यूयॉर्क महानगरे",
            kshetraIast = "Krauñcadvīpe, Ramaṇakavarṣe, Aindrakhaṇḍe, Haḍasana Nadī Tīre, Nyūyōrk Mahānagare"
        ),
        CityKshetra(
            id = "san_francisco",
            displayName = "San Francisco",
            displayNameDevanagari = "सैन फ्रांसिस्को",
            country = "United States",
            latitude = 37.7749,
            longitude = -122.4194,
            elevationMeters = 16.0,
            timeZoneId = "America/Los_Angeles",
            kshetraDevanagari = "क्रौञ्चद्वीपे, रमणकवर्षे, ऐन्द्रखण्डे, प्रशान्तमहासागर तीरे, सैन फ्रांसिस्को नगरे",
            kshetraIast = "Krauñcadvīpe, Ramaṇakavarṣe, Aindrakhaṇḍe, Praśāntamahāsāgara Tīre, Sain Phrāṃsisko Nagare"
        ),
        CityKshetra(
            id = "singapore",
            displayName = "Singapore",
            displayNameDevanagari = "सिंहपुरम्",
            country = "Singapore",
            latitude = 1.3521,
            longitude = 103.8198,
            elevationMeters = 15.0,
            timeZoneId = "Asia/Singapore",
            kshetraDevanagari = "जम्बूद्वीपे, सुवर्णभूमौ, पूर्वसमुद्रमध्ये, सिंहपुर महानगरे",
            kshetraIast = "Jambūdvīpe, Suvarṇabhūmau, Pūrvasamudramadhye, Siṃhapura Mahānagare"
        ),
        CityKshetra(
            id = "dubai",
            displayName = "Dubai",
            displayNameDevanagari = "दुबई नगरम्",
            country = "UAE",
            latitude = 25.2048,
            longitude = 55.2708,
            elevationMeters = 5.0,
            timeZoneId = "Asia/Dubai",
            kshetraDevanagari = "जम्बूद्वीपे, केतुमालवर्षे, पश्चिमसागर तीरे, दुबई नगरे",
            kshetraIast = "Jambūdvīpe, Ketumālavarṣe, Paścimasāgara Tīre, Dubaī Nagare"
        ),
        CityKshetra(
            id = "sydney",
            displayName = "Sydney",
            displayNameDevanagari = "सिडनी नगरम्",
            country = "Australia",
            latitude = -33.8688,
            longitude = 151.2093,
            elevationMeters = 19.0,
            timeZoneId = "Australia/Sydney",
            kshetraDevanagari = "शाल्मलीद्वीपे, दक्षिणगोलार्धे, प्रशान्तमहासागर तीरे, सिडनी नगरे",
            kshetraIast = "Śālmalīdvīpe, Dakṣiṇagolārdhe, Praśāntamahāsāgara Tīre, Siḍanī Nagare"
        ),
        CityKshetra(
            id = "toronto",
            displayName = "Toronto",
            displayNameDevanagari = "टोरंटो नगरम्",
            country = "Canada",
            latitude = 43.6532,
            longitude = -79.3832,
            elevationMeters = 76.0,
            timeZoneId = "America/Toronto",
            kshetraDevanagari = "क्रौञ्चद्वीपे, रमणकवर्षे, उत्तरखण्डे, ओंटारियो सरस्तीरे, टोरंटो नगरे",
            kshetraIast = "Krauñcadvīpe, Ramaṇakavarṣe, Uttarakhaṇḍe, Oṇṭāriyo Sarastīre, Ṭoraṇṭo Nagare"
        )
    )

    val defaultCity: CityKshetra = cities.first { it.id == DEFAULT_CITY_ID }

    fun findById(id: String): CityKshetra =
        cities.firstOrNull { it.id == id } ?: defaultCity

    /**
     * Resolves GPS coordinates (plus optional reverse-geocoded locality/adminArea/countryCode)
     * into a traditional Sanskrit Kshetra identifier for Sankalpa generation.
     * Priority:
     * 1. Reverse-geocoded city/region match against known Indian & UK/EU Kshetras
     * 2. Nearest catalog city within 120 km (exact GPS coordinates preserved for astronomical math)
     * 3. Regional Indian state / UK-EU bounding-box fallback (100% offline-capable)
     */
    fun resolveForCoordinates(
        latitude: Double,
        longitude: Double,
        elevationMeters: Double = 0.0,
        timeZoneId: String,
        locality: String? = null,
        adminArea: String? = null,
        countryCode: String? = null
    ): CityKshetra {
        // 1. Direct reverse-geocoded locality or region match
        val matchedByGeo = matchByReverseGeocode(locality, adminArea)
        if (matchedByGeo != null) {
            return matchedByGeo.copy(
                latitude = latitude,
                longitude = longitude,
                elevationMeters = if (elevationMeters > 0.0) elevationMeters else matchedByGeo.elevationMeters,
                timeZoneId = timeZoneId
            )
        }

        // 2. Nearest catalog city within 120 km
        var nearest: CityKshetra = defaultCity
        var minDistKm = Double.MAX_VALUE
        for (city in cities) {
            val dist = haversineKm(latitude, longitude, city.latitude, city.longitude)
            if (dist < minDistKm) {
                minDistKm = dist
                nearest = city
            }
        }
        if (minDistKm <= 120.0) {
            return nearest.copy(
                latitude = latitude,
                longitude = longitude,
                elevationMeters = if (elevationMeters > 0.0) elevationMeters else nearest.elevationMeters,
                timeZoneId = timeZoneId
            )
        }

        // 3. Offline coordinate bounding-box / regional fallback (India states + UK/Europe + World)
        val cleanLocality = locality?.trim()?.takeIf { it.isNotEmpty() }
        val cleanAdmin = adminArea?.trim()?.takeIf { it.isNotEmpty() }
        val cc = countryCode?.uppercase(Locale.US)

        // Regional Indian bounding boxes (Telangana, Karnataka, Tamil Nadu, Maharashtra, Delhi NCR, Varanasi, Tirupati)
        val indianRegionFallback = resolveIndianRegionByCoordsOrAdmin(latitude, longitude, cleanAdmin, cc)
        if (indianRegionFallback != null) {
            val displayLabel = cleanLocality ?: indianRegionFallback.displayName
            return indianRegionFallback.copy(
                displayName = displayLabel,
                latitude = latitude,
                longitude = longitude,
                elevationMeters = elevationMeters.coerceAtLeast(0.0),
                timeZoneId = timeZoneId
            )
        }

        val (devKshetra, iastKshetra, displayName, displayDev) = when {
            cc == "IN" || (latitude in 6.0..37.0 && longitude in 68.0..98.0) -> {
                val label = cleanLocality ?: "India (${formatCoords(latitude, longitude)})"
                Quad(
                    "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, ${if (latitude < 22.0) "दक्षिणापथे" else "आर्यावर्ते"}, वर्तमान निवास क्षेत्रे",
                    "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, ${if (latitude < 22.0) "Dakṣiṇāpathe" else "Āryāvarte"}, ${cleanLocality ?: "Vartamāna Nivāsa"} Kṣetre",
                    label,
                    cleanLocality ?: "भारतवर्ष स्थानम्"
                )
            }
            (cc in EUROPEAN_COUNTRY_CODES) || (latitude in 35.0..71.0 && longitude in -12.0..35.0) -> {
                val cityLabel = cleanLocality ?: "Europe (${formatCoords(latitude, longitude)})"
                Quad(
                    "क्रौञ्चद्वीपे, पश्चिमदेशे, ${if (cleanLocality != null) "$cleanLocality नगरे" else "वर्तमान निवास क्षेत्रे"}",
                    "Krauñcadvīpe, Paścimadeśe, ${if (cleanLocality != null) "$cleanLocality Nagare" else "Vartamāna Nivāsa Kṣetre"}",
                    cityLabel,
                    cleanLocality ?: "पश्चिमदेश स्थानम्"
                )
            }
            longitude in -170.0..-30.0 -> {
                val cityLabel = cleanLocality ?: "GPS (${formatCoords(latitude, longitude)})"
                Quad(
                    "क्रौञ्चद्वीपे, रमणकवर्षे, ऐन्द्रखण्डे, वर्तमान निवास क्षेत्रे",
                    "Krauñcadvīpe, Ramaṇakavarṣe, Aindrakhaṇḍe, ${cleanLocality ?: "Vartamāna Nivāsa"} Kṣetre",
                    cityLabel,
                    cleanLocality ?: "वर्तमान स्थानम्"
                )
            }
            latitude < -10.0 && longitude > 110.0 -> {
                val cityLabel = cleanLocality ?: "GPS (${formatCoords(latitude, longitude)})"
                Quad(
                    "शाल्मलीद्वीपे, दक्षिणगोलार्धे, वर्तमान निवास क्षेत्रे",
                    "Śālmalīdvīpe, Dakṣiṇagolārdhe, ${cleanLocality ?: "Vartamāna Nivāsa"} Kṣetre",
                    cityLabel,
                    cleanLocality ?: "वर्तमान स्थानम्"
                )
            }
            else -> {
                val cityLabel = cleanLocality ?: "GPS (${formatCoords(latitude, longitude)})"
                Quad(
                    "जम्बूद्वीपे, वर्तमान निवास देशे, वर्तमान क्षेत्रे",
                    "Jambūdvīpe, Vartamāna Nivāsa Deśe, ${cleanLocality ?: "Vartamāna"} Kṣetre",
                    cityLabel,
                    cleanLocality ?: "वर्तमान स्थानम्"
                )
            }
        }

        return CityKshetra(
            id = "gps_custom",
            displayName = displayName,
            displayNameDevanagari = displayDev,
            country = countryCode ?: "GPS",
            latitude = latitude,
            longitude = longitude,
            elevationMeters = elevationMeters.coerceAtLeast(0.0),
            timeZoneId = timeZoneId,
            kshetraDevanagari = devKshetra,
            kshetraIast = iastKshetra
        )
    }

    private fun matchByReverseGeocode(locality: String?, adminArea: String?): CityKshetra? {
        val loc = locality?.lowercase(Locale.US).orEmpty()
        val admin = adminArea?.lowercase(Locale.US).orEmpty()
        if (loc.isBlank() && admin.isBlank()) return null

        val cityMatchId = when {
            loc.contains("hyderabad") || loc.contains("secunderabad") -> "hyderabad"
            loc.contains("bengaluru") || loc.contains("bangalore") -> "bengaluru"
            loc.contains("chennai") || loc.contains("madras") -> "chennai"
            loc.contains("mumbai") || loc.contains("bombay") || loc.contains("thane") || loc.contains("navi mumbai") -> "mumbai"
            loc.contains("delhi") || loc.contains("noida") || loc.contains("gurugram") || loc.contains("gurgaon") || loc.contains("faridabad") -> "delhi"
            loc.contains("varanasi") || loc.contains("kashi") || loc.contains("benares") -> "varanasi"
            loc.contains("tirupati") || loc.contains("tirumala") -> "tirupati"
            loc.contains("pune") -> "pune"
            loc.contains("sringeri") -> "sringeri"
            loc.contains("kolkata") || loc.contains("calcutta") -> "kolkata"
            loc.contains("london") -> "london"
            loc.contains("manchester") || loc.contains("salford") -> "manchester"
            loc.contains("birmingham") -> "birmingham"
            loc.contains("edinburgh") -> "edinburgh"
            loc.contains("dublin") -> "dublin"
            loc.contains("frankfurt") -> "frankfurt"
            loc.contains("berlin") -> "berlin"
            loc.contains("amsterdam") -> "amsterdam"
            loc.contains("paris") -> "paris"
            loc.contains("zurich") || loc.contains("zürich") -> "zurich"
            loc.contains("stockholm") -> "stockholm"
            loc.contains("new york") || loc.contains("manhattan") || loc.contains("brooklyn") -> "new_york"
            loc.contains("san francisco") || loc.contains("san jose") || loc.contains("oakland") -> "san_francisco"
            loc.contains("singapore") -> "singapore"
            loc.contains("dubai") -> "dubai"
            loc.contains("sydney") -> "sydney"
            loc.contains("toronto") -> "toronto"
            else -> null
        }
        return cityMatchId?.let { findById(it) }
    }

    private fun resolveIndianRegionByCoordsOrAdmin(
        lat: Double,
        lon: Double,
        adminArea: String?,
        countryCode: String?
    ): CityKshetra? {
        if (countryCode != null && countryCode != "IN") return null
        val admin = adminArea?.lowercase(Locale.US).orEmpty()
        return when {
            admin.contains("telangana") || (lat in 15.8..19.9 && lon in 77.2..81.3) -> findById("hyderabad")
            admin.contains("karnataka") || (lat in 11.6..18.4 && lon in 74.0..78.5) -> findById("bengaluru")
            admin.contains("tamil nadu") || (lat in 8.0..13.6 && lon in 76.2..80.4) -> findById("chennai")
            admin.contains("maharashtra") || (lat in 15.6..22.0 && lon in 72.6..80.9) -> findById("mumbai")
            admin.contains("delhi") || (lat in 28.2..29.0 && lon in 76.8..77.6) -> findById("delhi")
            else -> null
        }
    }

    private fun formatCoords(lat: Double, lon: Double): String =
        String.format(Locale.US, "%.2f°, %.2f°", lat, lon)

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    private data class Quad(
        val dev: String,
        val iast: String,
        val display: String,
        val displayDev: String
    )

    private val EUROPEAN_COUNTRY_CODES = setOf(
        "GB", "UK", "IE", "DE", "NL", "FR", "CH", "SE", "BE", "AT", "IT", "ES", "PT", "DK", "NO", "FI", "PL", "CZ"
    )
}
