package com.example.travelcopilot.data.repository

import com.example.travelcopilot.data.local.dao.TripDao
import com.example.travelcopilot.data.local.mapper.toDomain
import com.example.travelcopilot.data.local.mapper.toEntity
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.model.Waypoint
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.infra.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class TripRepository @Inject constructor(
    private val tripDao: TripDao,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) : ITripRepository {


    // =========================================================
    // CRUD
    // =========================================================

    override suspend fun createTrip(
        trip: Trip
    ): Long =
        withContext(dispatcher) {
            tripDao.insert(
                trip.toEntity()
            )
        }


    override suspend fun getTrip(
        tripId: Long
    ): Trip? =
        withContext(dispatcher) {
            tripDao
                .getById(tripId)
                ?.toDomain()
        }


    override suspend fun updateTrip(
        trip: Trip
    ) =
        withContext(dispatcher) {
            tripDao.update(
                trip.toEntity()
            )
        }


    override suspend fun deleteTrip(
        tripId: Long
    ) =
        withContext(dispatcher) {
            tripDao.deleteById(tripId)
        }


    override suspend fun getAllTrips(): List<Trip> =
        withContext(dispatcher) {
            tripDao
                .getAllTrips()
                .map {
                    it.toDomain()
                }
        }



    // =========================================================
    // ACTIVE TRIP
    // =========================================================

    override suspend fun getActiveTrip(): Trip? =
        withContext(dispatcher) {
            tripDao
                .getActiveTrip()
                ?.toDomain()
        }



    override fun observeActiveTrip(): Flow<Trip?> {

        return tripDao
            .observeActiveTrip()
            .map { entity ->

                entity?.toDomain()
            }
    }



    override fun observeActiveTripId(): Flow<Long?> {

        return tripDao
            .observeActiveTripId()
    }

    override fun observeTrip(tripId: Long): Flow<Trip?> {
        return tripDao.observeTripById(tripId).map { it?.toDomain() }
    }

    override suspend fun updateWaypoint(waypoint: Waypoint) {
        TODO("Not yet implemented")
    }

    override suspend fun updateWaypoints(waypoints: List<Waypoint>) {
        TODO("Not yet implemented")
    }


    override fun observeTrips(): Flow<List<Trip>> {

        return tripDao
            .observeAllTrips()
            .map { entities ->

                entities.map {
                    it.toDomain()
                }
            }
    }



    suspend fun getTripById(
        tripId: Long
    ): Trip? =
        getTrip(tripId)



    // =========================================================
    // ACTIVE TRIP CONTROL
    // =========================================================

    override suspend fun setActiveTrip(
        tripId: Long?
    ) =
        withContext(dispatcher) {

            tripDao.clearActiveFlag()

            if (tripId != null) {

                tripDao.setActive(
                    tripId
                )
            }
        }



    suspend fun clearAll() =
        withContext(dispatcher) {

            tripDao.clearAll()
        }
}
