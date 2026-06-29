package com.example.travelcopilot.infra.location.geocoding


import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AndroidGeoCoderService @Inject constructor(
    private val geocoder: Geocoder
) : GeoCoderService {

    override suspend fun geocode(query: String): GeoCodeResult? {
        return withContext(Dispatchers.IO) {
            try {
                val results = geocoder.getFromLocationName(query, 1)

                val first = results?.firstOrNull() ?: return@withContext null

                GeoCodeResult(
                    latitude = first.latitude,
                    longitude = first.longitude,
                    formattedAddress = first.getAddressLine(0),
                    placeId = null
                )

            } catch (e: Exception) {
                null
            }
        }
    }
}