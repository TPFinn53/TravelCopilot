package com.example.travelcopilot.data.repository

import com.example.travelcopilot.data.local.dao.TripSnapshotDao
import com.example.travelcopilot.data.local.mapper.toDomain
import com.example.travelcopilot.data.local.mapper.toEntity
import com.example.travelcopilot.domain.model.TripSnapshot
import com.example.travelcopilot.domain.repository.ITripSnapshotRepository
import com.example.travelcopilot.infra.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripSnapshotRepository @Inject constructor(
    private val dao: TripSnapshotDao,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ITripSnapshotRepository {

    override suspend fun saveSnapshot(
        snapshot: TripSnapshot
    ): Unit = withContext(dispatcher) {

        dao.insert(
            snapshot.toEntity()
        )
    }

    override suspend fun getLatestSnapshot(
        tripId: Long
    ): TripSnapshot? = withContext(dispatcher) {

        dao.getLatestSnapshot(tripId)
            ?.toDomain()
    }

    // =========================================================
    // REQUIRED NEW METHODS
    // =========================================================

    override suspend fun getSnapshotsForTrip(
        tripId: Long
    ): List<TripSnapshot> = withContext(dispatcher) {

        dao.getSnapshotsForTrip(tripId)
            .map { it.toDomain() }
    }

    override suspend fun deleteSnapshotsForTrip(
        tripId: Long
    ) = withContext(dispatcher) {

        dao.deleteSnapshotsForTrip(tripId)
    }
}