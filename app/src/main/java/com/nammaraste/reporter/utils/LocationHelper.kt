package com.nammaraste.reporter.utils

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.Locale
import kotlin.coroutines.resume

/**
 * Helper class for fetching GPS coordinates using FusedLocationProviderClient.
 * Provides a human-readable address from coordinates via Geocoder.
 */
class LocationHelper(private val context: Context) {

    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    data class LocationResult(
        val latitude: Double,
        val longitude: Double,
        val address: String
    )

    /**
     * Fetches the current GPS location as a suspend function.
     * Requires ACCESS_FINE_LOCATION permission to be granted before calling.
     */
    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LocationResult? =
        suspendCancellableCoroutine { continuation ->
            val cancellationToken = CancellationTokenSource()

            fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationToken.token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    val address = getAddressFromCoordinates(location.latitude, location.longitude)
                    continuation.resume(
                        LocationResult(
                            latitude = location.latitude,
                            longitude = location.longitude,
                            address = address
                        )
                    )
                } else {
                    continuation.resume(null)
                }
            }.addOnFailureListener {
                continuation.resume(null)
            }

            continuation.invokeOnCancellation {
                cancellationToken.cancel()
            }
        }

    /**
     * Reverse geocodes coordinates to a human-readable address string.
     * e.g. "Jayanagar 4th Block, Bengaluru, Karnataka"
     */
    private fun getAddressFromCoordinates(latitude: Double, longitude: Double): String {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // Modern API (Android 13+)
                var result = "Lat: ${"%.4f".format(latitude)}, Lng: ${"%.4f".format(longitude)}"
                geocoder.getFromLocation(latitude, longitude, 1) { addresses ->
                    if (addresses.isNotEmpty()) {
                        val addr = addresses[0]
                        result = buildString {
                            addr.subThoroughfare?.let { append("$it, ") }
                            addr.thoroughfare?.let { append("$it, ") }
                            addr.locality?.let { append(it) }
                        }
                    }
                }
                result
            } else {
                // Legacy API
                @Suppress("DEPRECATION")
                val addresses = geocoder.getFromLocation(latitude, longitude, 1)
                if (!addresses.isNullOrEmpty()) {
                    val addr = addresses[0]
                    buildString {
                        addr.subThoroughfare?.let { append("$it, ") }
                        addr.thoroughfare?.let { append("$it, ") }
                        addr.locality?.let { append(it) }
                    }
                } else {
                    "Lat: ${"%.4f".format(latitude)}, Lng: ${"%.4f".format(longitude)}"
                }
            }
        } catch (e: Exception) {
            "Location acquired (geocoding unavailable)"
        }
    }
}
