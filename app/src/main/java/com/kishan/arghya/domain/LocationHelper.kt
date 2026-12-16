package com.kishan.arghya.domain

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.CityKshetraDirectory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume

class LocationHelper(private val context: Context) {

    fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentCityOrFallback(
        fallbackCityId: String = CityKshetraDirectory.DEFAULT_CITY_ID
    ): Pair<CityKshetra, Boolean> {
        val fallback = CityKshetraDirectory.findById(fallbackCityId)
        if (!hasLocationPermission()) {
            return fallback to false
        }

        val fusedClient = LocationServices.getFusedLocationProviderClient(context)

        val lastLoc = suspendCancellableCoroutine<android.location.Location?> { cont ->
            fusedClient.lastLocation
                .addOnSuccessListener { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        }

        val resolvedLoc = lastLoc ?: suspendCancellableCoroutine<android.location.Location?> { cont ->
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }
            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { loc ->
                    if (cont.isActive) cont.resume(loc)
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        }

        return if (resolvedLoc != null) {
            val tzId = TimeZone.getDefault().id
            val elevation = if (resolvedLoc.hasAltitude()) resolvedLoc.altitude else 0.0
            val address = reverseGeocodeSafely(resolvedLoc.latitude, resolvedLoc.longitude)
            CityKshetraDirectory.resolveForCoordinates(
                latitude = resolvedLoc.latitude,
                longitude = resolvedLoc.longitude,
                elevationMeters = elevation,
                timeZoneId = tzId,
                locality = address?.locality ?: address?.subAdminArea,
                adminArea = address?.adminArea,
                countryCode = address?.countryCode
            ) to true
        } else {
            fallback to false
        }
    }

    /**
     * Reverse-geocodes latitude/longitude using Android's [Geocoder] when available.
     * Silently returns `null` when offline or unsupported so coordinate bounding-box fallback engages.
     */
    private suspend fun reverseGeocodeSafely(latitude: Double, longitude: Double): Address? =
        withContext(Dispatchers.IO) {
            if (!Geocoder.isPresent()) return@withContext null
            try {
                val geocoder = Geocoder(context, Locale.US)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(
                            latitude,
                            longitude,
                            1,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (cont.isActive) cont.resume(addresses.firstOrNull())
                                }

                                override fun onError(errorMessage: String?) {
                                    if (cont.isActive) cont.resume(null)
                                }
                            }
                        )
                    }
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
                }
            } catch (_: Exception) {
                null
            }
        }

    /**
     * Forward-geocodes a user-entered city/town name for Place of Birth selection when online.
     * Estimates timezone from longitude / country code cleanly when offline or missing.
     */
    suspend fun geocodeBirthPlace(query: String): BirthPlaceCity? = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2 || !Geocoder.isPresent()) return@withContext null
        try {
            val geocoder = Geocoder(context, Locale.US)
            val addr: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocationName(
                        trimmed,
                        1,
                        object : Geocoder.GeocodeListener {
                            override fun onGeocode(addresses: MutableList<Address>) {
                                if (cont.isActive) cont.resume(addresses.firstOrNull())
                            }

                            override fun onError(errorMessage: String?) {
                                if (cont.isActive) cont.resume(null)
                            }
                        }
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocationName(trimmed, 1)?.firstOrNull()
            }
            if (addr == null) return@withContext null
            val displayName = addr.locality ?: addr.subAdminArea ?: addr.featureName ?: trimmed
            val region = listOfNotNull(addr.adminArea, addr.countryName)
                .filter { it.isNotBlank() }
                .joinToString(", ")
                .ifBlank { "Geocoded Location" }
            val tzId = estimateTimeZoneId(addr.countryCode, addr.latitude, addr.longitude)
            BirthPlaceCity(
                id = "geo_${displayName.lowercase(Locale.US).replace(" ", "_")}",
                name = displayName,
                region = region,
                latitude = addr.latitude,
                longitude = addr.longitude,
                timeZoneId = tzId
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun estimateTimeZoneId(countryCode: String?, lat: Double, lon: Double): String {
        return when (countryCode?.uppercase(Locale.US)) {
            "IN" -> "Asia/Kolkata"
            "GB", "UK" -> "Europe/London"
            "IE" -> "Europe/Dublin"
            "DE", "FR", "NL", "CH", "SE", "IT", "ES", "BE", "AT" -> "Europe/Berlin"
            "AE" -> "Asia/Dubai"
            "SG" -> "Asia/Singapore"
            "AU" -> if (lon > 140.0) "Australia/Sydney" else "Australia/Perth"
            "US", "CA" -> when {
                lon > -85.0 -> "America/New_York"
                lon > -102.0 -> "America/Chicago"
                lon > -115.0 -> "America/Denver"
                else -> "America/Los_Angeles"
            }
            else -> {
                if (lat in 6.0..37.0 && lon in 68.0..98.0) "Asia/Kolkata"
                else {
                    val offsetHours = kotlin.math.round(lon / 15.0).toInt().coerceIn(-12, 14)
                    if (offsetHours >= 0) "GMT+$offsetHours" else "GMT$offsetHours"
                }
            }
        }
    }
}
