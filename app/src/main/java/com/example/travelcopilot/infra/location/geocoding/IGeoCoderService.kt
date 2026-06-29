package com.example.travelcopilot.infra.location.geocoding

interface GeoCoderService {

    suspend fun geocode(query: String): GeoCodeResult?
}