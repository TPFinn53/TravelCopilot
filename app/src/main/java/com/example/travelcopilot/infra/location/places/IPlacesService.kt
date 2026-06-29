package com.example.travelcopilot.infra.location.places

import com.example.travelcopilot.domain.model.PlaceCandidate

interface IPlacesService {

    /**
     * Search for place candidates based on a free-form query.
     *
     * Example queries:
     * - "Planet Fitness near Madison"
     * - "gas station I-90"
     * - "Starbucks"
     */
    suspend fun searchPlaces(
        query: String,
        limit: Int = 5
    ): List<PlaceCandidate>
}