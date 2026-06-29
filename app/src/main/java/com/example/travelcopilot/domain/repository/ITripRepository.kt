package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.domain.model.Trip
import kotlinx.coroutines.flow.Flow
interface ITripRepository {

    suspend fun createTrip(trip: Trip): Long

    suspend fun getTrip(tripId: Long): Trip?

    suspend fun getAllTrips(): List<Trip>

    suspend fun getActiveTrip(): Trip?

    suspend fun updateTrip(trip: Trip)

    suspend fun deleteTrip(tripId: Long)

    fun observeActiveTripId(): Flow<Long?>

    fun observeActiveTrip(): Flow<Trip?>
}