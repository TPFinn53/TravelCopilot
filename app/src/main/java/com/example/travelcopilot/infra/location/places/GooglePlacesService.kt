package com.example.travelcopilot.infra.location.places

import android.content.Context
import com.example.travelcopilot.domain.model.PlaceCandidate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GooglePlacesService @Inject constructor(
    private val context: Context
) : IPlacesService {

    override suspend fun searchPlaces(
        query: String,
        limit: Int
    ): List<PlaceCandidate> {

        return withContext(Dispatchers.IO) {

            try {
                // ⚠️ Placeholder: Replace with real Places SDK / HTTP client
                val results = fakeGooglePlacesSearch(query, limit)

                results.map {
                    PlaceCandidate(
                        name = it.name,
                        latitude = it.lat,
                        longitude = it.lng,
                        placeId = it.placeId,
                        address = it.address,
                        confidence = it.score
                    )
                }

            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    // TEMP MOCK (replace with real API)
    private fun fakeGooglePlacesSearch(
        query: String,
        limit: Int
    ): List<FakePlace> {
        return listOf(
            FakePlace(
                name = "Sample Place for: $query",
                lat = 43.0731,
                lng = -89.4012,
                placeId = "mock_1",
                address = "Madison, WI",
                score = 0.85f
            )
        ).take(limit)
    }

    private data class FakePlace(
        val name: String,
        val lat: Double,
        val lng: Double,
        val placeId: String?,
        val address: String?,
        val score: Float
    )
}