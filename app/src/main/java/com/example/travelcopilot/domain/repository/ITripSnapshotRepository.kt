package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.domain.model.TripSnapshot

interface ITripSnapshotRepository {

    suspend fun saveSnapshot(
        snapshot: TripSnapshot
    )

    suspend fun getLatestSnapshot(
        tripId: Long
    ): TripSnapshot?

    suspend fun getSnapshotsForTrip(
        tripId: Long
    ): List<TripSnapshot>

    suspend fun deleteSnapshotsForTrip(
        tripId: Long
    )
}