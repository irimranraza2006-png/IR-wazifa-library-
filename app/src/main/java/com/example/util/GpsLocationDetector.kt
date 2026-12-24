package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class DetectedGpsResult(
    val latitude: Double,
    val longitude: Double,
    val hierarchy: SelectedLocationHierarchy,
    val geocoderHint: String? = null
)

object GpsLocationDetector {

    @SuppressLint("MissingPermission")
    suspend fun detect(context: Context): DetectedGpsResult? {
        val loc = readBestLocation(context) ?: return null
        val hint = reverseGeocodeHint(context, loc.latitude, loc.longitude)
        val hierarchy = LocationHierarchy.findNearestHierarchy(
            latitude = loc.latitude,
            longitude = loc.longitude,
            areaHint = hint
        )
        return DetectedGpsResult(
            latitude = loc.latitude,
            longitude = loc.longitude,
            hierarchy = hierarchy,
            geocoderHint = hint
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun readBestLocation(context: Context): Location? {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = buildList {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.GPS_PROVIDER)
            add(LocationManager.NETWORK_PROVIDER)
            add(LocationManager.PASSIVE_PROVIDER)
        }

        val now = System.currentTimeMillis()
        val lastKnownList = providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }
                .onFailure { err -> Log.w("GpsLocationDetector", "Last known location failed for $provider", err) }
                .getOrNull()
        }
        val freshAccurate = lastKnownList
            .filter { now - it.time <= 90_000L && it.accuracy <= 600f }
            .minByOrNull { it.accuracy }

        if (freshAccurate != null) {
            return freshAccurate
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val activeProviders = providers.filter { provider ->
                runCatching { lm.isProviderEnabled(provider) }
                    .onFailure { err -> Log.w("GpsLocationDetector", "Provider enabled check failed for $provider", err) }
                    .getOrDefault(false)
            }
            for (provider in activeProviders) {
                val current = withTimeoutOrNull(3_000L) {
                    requestCurrentLocationApi30(context, lm, provider)
                }
                if (current != null) return current
            }
        }

        // Fall back to most accurate recent cached location
        return lastKnownList
            .sortedWith(compareByDescending<Location> { it.time / 120_000L }.thenBy { it.accuracy })
            .firstOrNull()
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestCurrentLocationApi30(
        context: Context,
        lm: LocationManager,
        provider: String
    ): Location? = suspendCancellableCoroutine { cont ->
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            if (cont.isActive) cont.resume(null)
            return@suspendCancellableCoroutine
        }
        val signal = CancellationSignal()
        cont.invokeOnCancellation { signal.cancel() }
        runCatching {
            lm.getCurrentLocation(
                provider,
                signal,
                ContextCompat.getMainExecutor(context)
            ) { location ->
                if (cont.isActive) cont.resume(location)
            }
        }.onFailure { err ->
            Log.w("GpsLocationDetector", "getCurrentLocation failed for $provider", err)
            if (cont.isActive) cont.resume(null)
        }
    }

    private suspend fun reverseGeocodeHint(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String? = withTimeoutOrNull(2_800L) {
        withContext(Dispatchers.IO) {
            runCatching {
                if (!Geocoder.isPresent()) return@runCatching null
                val parts = linkedSetOf<String>()
                for (locale in listOf(Locale.ENGLISH, Locale("bn", "BD"))) {
                    val geocoder = Geocoder(context, locale)
                    val addresses: List<Address>? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        suspendCancellableCoroutine { cont ->
                            geocoder.getFromLocation(latitude, longitude, 1) { list ->
                                if (cont.isActive) cont.resume(list)
                            }
                        }
                    } else {
                        @Suppress("DEPRECATION")
                        geocoder.getFromLocation(latitude, longitude, 1)
                    }
                    val addr = addresses?.firstOrNull() ?: continue
                    listOfNotNull(
                        addr.featureName,
                        addr.subLocality,
                        addr.locality,
                        addr.subAdminArea,
                        addr.adminArea
                    ).map { it.trim() }
                        .filter { it.isNotEmpty() && !it.all { ch -> ch.isDigit() || ch == '+' || ch == '-' } }
                        .forEach { parts.add(it) }
                }
                parts.joinToString(", ").ifBlank { null }
            }.onFailure { err ->
                Log.w("GpsLocationDetector", "Reverse geocoding failed", err)
            }.getOrNull()
        }
    }
}
