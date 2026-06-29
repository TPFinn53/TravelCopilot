package com.example.travelcopilot.infra.location

import android.location.Location
import kotlinx.coroutines.flow.Flow

interface ILocationTracker {

    val locationStream: Flow<Location>

    fun startTracking()

    fun stopTracking()

    fun isTracking(): Boolean
}