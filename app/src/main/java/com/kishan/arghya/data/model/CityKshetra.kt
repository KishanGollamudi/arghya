package com.kishan.arghya.data.model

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
        CityKshetra(
            id = "hyderabad",
            displayName = "Hyderabad",
            displayNameDevanagari = "भाग्यनगरम् (हैदराबाद)",
            country = "India",
            latitude = 17.3850,
            longitude = 78.4867,
            elevationMeters = 505.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, मेरोः दक्षिणदिग्भागे, श्रीशैलस्य वायव्यप्रदेशे, गोदावरी-कृष्णयोर्मध्ये, दक्षिणापथे, भाग्यनगरे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Meroḥ Dakṣiṇadigbhāge, Śrīśailasya Vāyavyapradeśe, Godāvarī-Kṛṣṇayormadhye, Dakṣiṇāpathe, Bhāgyanagare"
        ),
        CityKshetra(
            id = "varanasi",
            displayName = "Varanasi",
            displayNameDevanagari = "वाराणसी (काशी)",
            country = "India",
            latitude = 25.3176,
            longitude = 82.9739,
            elevationMeters = 81.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, आर्यावर्तान्तर्गत, उत्तरवाहिनी भागीरथी तीरे, अविमुक्त वाराणसी महाक्षेत्रे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Āryāvartāntargata, Uttaravāhinī Bhāgīrathī Tīre, Avimukta Vārāṇasī Mahākṣetre"
        ),
        CityKshetra(
            id = "tirupati",
            displayName = "Tirupati",
            displayNameDevanagari = "तिरुपति (वेङ्कटाचलम्)",
            country = "India",
            latitude = 13.6288,
            longitude = 79.4192,
            elevationMeters = 162.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, मेरोः दक्षिणदिग्भागे, श्रीशैलस्य आग्नेयप्रदेशे, सुवर्णमुखी तीरे, श्रीवेङ्कटाचल सन्निधौ",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Meroḥ Dakṣiṇadigbhāge, Śrīśailasya Āgneyapradeśe, Suvarṇamukhī Tīre, Śrīveṅkaṭācala Sannidhau"
        ),
        CityKshetra(
            id = "bengaluru",
            displayName = "Bengaluru",
            displayNameDevanagari = "बेङ्गलूरु",
            country = "India",
            latitude = 12.9716,
            longitude = 77.5946,
            elevationMeters = 920.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, मेरोः दक्षिणदिग्भागे, श्रीशैलस्य नैऋत्यप्रदेशे, कावेरी-पिनाकिनी मध्ये, बेङ्गलूरु नगरे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Meroḥ Dakṣiṇadigbhāge, Śrīśailasya Nairṛtyapradeśe, Kāverī-Pinākinī Madhye, Beṅgalūru Nagare"
        ),
        CityKshetra(
            id = "chennai",
            displayName = "Chennai",
            displayNameDevanagari = "चेन्नपुरी",
            country = "India",
            latitude = 13.0827,
            longitude = 80.2707,
            elevationMeters = 6.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, मेरोः दक्षिणदिग्भागे, श्रीशैलस्य आग्नेयप्रदेशे, पूर्वसमुद्रतीरे, चेन्नपुर्याम्",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Meroḥ Dakṣiṇadigbhāge, Śrīśailasya Āgneyapradeśe, Pūrvasamudratīre, Cennapuryām"
        ),
        CityKshetra(
            id = "mumbai",
            displayName = "Mumbai",
            displayNameDevanagari = "मुम्बापुरी",
            country = "India",
            latitude = 19.0760,
            longitude = 72.8777,
            elevationMeters = 14.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, मेरोः दक्षिणदिग्भागे, अपरान्तदेशे, पश्चिमसमुद्रतीरे, मुम्बापुर्याम्",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Meroḥ Dakṣiṇadigbhāge, Aparāntadeśe, Paścimasamudratīre, Mumbāpuryām"
        ),
        CityKshetra(
            id = "delhi",
            displayName = "New Delhi",
            displayNameDevanagari = "इन्द्रप्रस्थम् (देहली)",
            country = "India",
            latitude = 28.6139,
            longitude = 77.2090,
            elevationMeters = 216.0,
            timeZoneId = "Asia/Kolkata",
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, आर्यावर्तान्तर्गत, यमुना नदी तीरे, इन्द्रप्रस्थ महाक्षेत्रे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Āryāvartāntargata, Yamunā Nadī Tīre, Indraprastha Mahākṣetre"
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
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, दण्डकारण्ये, सह्याद्री समीपे, मुठा नदी तीरे, पुण्यपत्तने",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Daṇḍakāraṇye, Sahyādrī Samīpe, Muṭhā Nadī Tīre, Puṇyapattane"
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
            kshetraDevanagari = "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, मेरोः दक्षिणदिग्भागे, तुङ्गा नदी तीरे, श्रीशारदापीठ शृङ्गगिरि क्षेत्रे",
            kshetraIast = "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Meroḥ Dakṣiṇadigbhāge, Tuṅgā Nadī Tīre, Śrīśāradāpīṭha Śṛṅgagiri Kṣetre"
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
            kshetraIast = "Krauncadvīpe, Paścimadeśe, Thems Nadī Tīre, Laṇḍana Nagare"
        ),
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
            kshetraIast = "Krauncadvīpe, Ramaṇakavarṣe, Aindrakhaṇḍe, Haḍasana Nadī Tīre, Nyūyōrk Mahānagare"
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
            kshetraIast = "Krauncadvīpe, Ramaṇakavarṣe, Aindrakhaṇḍe, Praśāntamahāsāgara Tīre, Sain Phrāṃsisko Nagare"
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
            kshetraIast = "Krauncadvīpe, Ramaṇakavarṣe, Uttarakhaṇḍe, Oṇṭāriyo Sarastīre, Ṭoraṇṭo Nagare"
        )
    )

    val defaultCity: CityKshetra = cities.first { it.id == DEFAULT_CITY_ID }

    fun findById(id: String): CityKshetra =
        cities.firstOrNull { it.id == id } ?: defaultCity

    fun resolveForCoordinates(
        latitude: Double,
        longitude: Double,
        elevationMeters: Double = 0.0,
        timeZoneId: String
    ): CityKshetra {
        var nearest: CityKshetra = defaultCity
        var minDistKm = Double.MAX_VALUE
        for (city in cities) {
            val dist = haversineKm(latitude, longitude, city.latitude, city.longitude)
            if (dist < minDistKm) {
                minDistKm = dist
                nearest = city
            }
        }
        if (minDistKm <= 180.0) {
            return nearest.copy(
                latitude = latitude,
                longitude = longitude,
                elevationMeters = if (elevationMeters > 0.0) elevationMeters else nearest.elevationMeters,
                timeZoneId = timeZoneId
            )
        }
        val (devKshetra, iastKshetra) = when {
            latitude in 6.0..37.0 && longitude in 68.0..98.0 ->
                "जम्बूद्वीपे, भारतवर्षे, भरतखण्डे, मेरोः दक्षिणदिग्भागे, वर्तमान निवास क्षेत्रे" to
                    "Jambūdvīpe, Bhāratavarṣe, Bharatakhaṇḍe, Meroḥ Dakṣiṇadigbhāge, Vartamāna Nivāsa Kṣetre"
            longitude in -170.0..-30.0 ->
                "क्रौञ्चद्वीपे, रमणकवर्षे, ऐन्द्रखण्डे, वर्तमान निवास क्षेत्रे" to
                    "Krauncadvīpe, Ramaṇakavarṣe, Aindrakhaṇḍe, Vartamāna Nivāsa Kṣetre"
            latitude < -10.0 && longitude > 110.0 ->
                "शाल्मलीद्वीपे, दक्षिणगोलार्धे, वर्तमान निवास क्षेत्रे" to
                    "Śālmalīdvīpe, Dakṣiṇagolārdhe, Vartamāna Nivāsa Kṣetre"
            longitude in -15.0..45.0 && latitude > 35.0 ->
                "क्रौञ्चद्वीपे, पश्चिमदेशे, वर्तमान निवास क्षेत्रे" to
                    "Krauncadvīpe, Paścimadeśe, Vartamāna Nivāsa Kṣetre"
            else ->
                "जम्बूद्वीपे, वर्तमान निवास देशे, वर्तमान क्षेत्रे" to
                    "Jambūdvīpe, Vartamāna Nivāsa Deśe, Vartamāna Kṣetre"
        }
        return CityKshetra(
            id = "gps_custom",
            displayName = "GPS (${String.format("%.2f°, %.2f°", latitude, longitude)})",
            displayNameDevanagari = "वर्तमान स्थानम् (${String.format("%.2f°, %.2f°", latitude, longitude)})",
            country = "GPS",
            latitude = latitude,
            longitude = longitude,
            elevationMeters = elevationMeters.coerceAtLeast(0.0),
            timeZoneId = timeZoneId,
            kshetraDevanagari = devKshetra,
            kshetraIast = iastKshetra
        )
    }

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
}
