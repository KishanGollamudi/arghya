package com.kishan.arghya.domain

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.kishan.arghya.data.model.CityKshetra
import com.kishan.arghya.data.model.CityKshetraDirectory
import kotlinx.coroutines.suspendCancellableCoroutine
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
    suspend fun fetchCurrentCityOrFallback(fallbackCityId: String = CityKshetraDirectory.DEFAULT_CITY_ID): Pair<CityKshetra, Boolean> {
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
            CityKshetraDirectory.resolveForCoordinates(
                latitude = resolvedLoc.latitude,
                longitude = resolvedLoc.longitude,
                elevationMeters = elevation,
                timeZoneId = tzId
            ) to true
        } else {
            fallback to false
        }
    }
}
