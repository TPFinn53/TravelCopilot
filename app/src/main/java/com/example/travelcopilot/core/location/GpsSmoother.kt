package com.example.travelcopilot.core.location

class GpsSmoother {

    private var lastLat: Double? = null
    private var lastLon: Double? = null

    private var lastTime = 0L

    fun smooth(location: android.location.Location): android.location.Location {

        val now = System.currentTimeMillis()

        val lat = location.latitude
        val lon = location.longitude

        val filteredLat: Double
        val filteredLon: Double

        if (lastLat == null) {
            filteredLat = lat
            filteredLon = lon
        } else {

            // simple exponential smoothing
            val alpha = 0.25

            filteredLat = (lastLat!! * (1 - alpha)) + (lat * alpha)
            filteredLon = (lastLon!! * (1 - alpha)) + (lon * alpha)
        }

        lastLat = filteredLat
        lastLon = filteredLon
        lastTime = now

        return android.location.Location(location).apply {
            latitude = filteredLat
            longitude = filteredLon
        }
    }
}