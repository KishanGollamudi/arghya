package com.kishan.arghya.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

/**
 * Keyless primary online Drik Panchang client powered by JPL DE421 endpoints
 * (zero API keys, zero OAuth2, zero login required):
 * - GET https://freehoroscopeapi.com/api/v1/panchang?lat={lat}&lng={lng}
 * - GET https://freehoroscopeapi.com/api/v1/times?lat={lat}&lng={lng}
 */
class DrikPanchangApiClient {

    suspend fun fetchDailyBundleJson(
        latitude: Double,
        longitude: Double,
        dateIso: String
    ): String? = coroutineScope {
        val latStr = String.format(Locale.US, "%.4f", latitude)
        val lngStr = String.format(Locale.US, "%.4f", longitude)

        val panchangDeferred = async(Dispatchers.IO) {
            httpGetJson("$PANCHANG_URL?lat=$latStr&lng=$lngStr&date=$dateIso")
        }
        val timesDeferred = async(Dispatchers.IO) {
            httpGetJson("$TIMES_URL?lat=$latStr&lng=$lngStr&date=$dateIso")
        }

        val panchangObj = panchangDeferred.await()
        val timesObj = timesDeferred.await()
        if (panchangObj == null && timesObj == null) {
            return@coroutineScope null
        }

        JSONObject().apply {
            if (panchangObj != null) put("panchang", panchangObj)
            if (timesObj != null) put("times", timesObj)
        }.toString()
    }

    private suspend fun httpGetJson(urlString: String): JSONObject? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "Arghya-Android/1.0")
            }
            if (conn.responseCode !in 200..299) {
                return@withContext null
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8))
                .use { it.readText() }
            if (body.isBlank()) return@withContext null
            JSONObject(body)
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    companion object {
        private const val PANCHANG_URL = "https://freehoroscopeapi.com/api/v1/panchang"
        private const val TIMES_URL = "https://freehoroscopeapi.com/api/v1/times"
        private const val TIMEOUT_MS = 7_500
    }
}
