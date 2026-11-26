package com.example.travelcopilot.infra.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import com.google.android.gms.location.FusedLocationProviderClient
import com.example.travelcopilot.utils.location.LocationData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

/**
 * Provides high-level location data and reverse geocoding.
 */
class LocationProvider(
    private val fusedClient: FusedLocationProviderClient,
    private val context: Context
) {

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(): LocationData? = withContext(Dispatchers.IO) {
        try {
            val location = fusedClient.lastLocation.await() ?: return@withContext null

            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = geocoder.getFromLocation(
                location.latitude,
                location.longitude,
                1
            )
            
            val address = addresses?.firstOrNull() ?: return@withContext LocationData(
                latitude = location.latitude,
                longitude = location.longitude,
                speed = location.speed,
                placeName = null,
                city = null,
                regionState = null
            )

            val thoroughfare = address.thoroughfare // Street name
            val subThoroughfare = address.subThoroughfare // House number
            val fullLine = address.getAddressLine(0) // Full formatted line

            // 🛠️ Robust Street Address Extraction
            val streetAddress = when {
                // If we have both, join them (e.g., "1600 Amphitheatre Pkwy")
                !thoroughfare.isNullOrBlank() -> {
                    if (!subThoroughfare.isNullOrBlank()) "$subThoroughfare $thoroughfare" else thoroughfare
                }
                // If thoroughfare is missing but fullLine has it, extract the first segment
                !fullLine.isNullOrBlank() -> {
                    val firstSegment = fullLine.split(",").firstOrNull()?.trim()
                    // If first segment is just a number, it might be the house number, try to get more
                    if (firstSegment != null && firstSegment.none { it.isLetter() }) {
                         fullLine.split(",").take(2).joinToString(" ").trim()
                    } else {
                        firstSegment ?: address.featureName
                    }
                }
                else -> address.featureName
            }

            LocationData(
                latitude = location.latitude,
                longitude = location.longitude,
                speed = location.speed,
                placeName = streetAddress,
                city = address.locality ?: address.subAdminArea ?: address.subLocality,
                regionState = address.adminArea,
                fullAddress = fullLine
            )

        } catch (e: Exception) {
            null
        }
    }
}