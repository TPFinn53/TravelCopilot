package com.example.travelcopilot.infra.network.directions

import retrofit2.http.GET
import retrofit2.http.Query

interface DirectionsApi {

    /**
     * Google Directions REST API (legacy but widely used)
     *
     * Docs:
     * https://developers.google.com/maps/documentation/directions/overview
     */
    @GET("maps/api/directions/json")
    suspend fun getRoute(
        @Query("origin") origin: String,
        @Query("destination") destination: String,
        @Query("key") apiKey: String,
        @Query("mode") mode: String = "driving",
        @Query("alternatives") alternatives: Boolean = false,
        @Query("departure_time") departureTime: String = "now",
        @Query("traffic_model") trafficModel: String = "best_guess"
    ): DirectionsResponse
}