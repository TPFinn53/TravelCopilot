package com.example.travelcopilot.data.repository

import android.location.Location
import com.example.travelcopilot.data.local.dao.TripLocationDao
import com.example.travelcopilot.data.local.entity.TripLocationEntity
import com.example.travelcopilot.data.local.mapper.toDomain
import com.example.travelcopilot.data.local.mapper.toEntity
import com.example.travelcopilot.domain.repository.ILocationRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import com.example.travelcopilot.domain.model.TripLocation
import com.example.travelcopilot.infra.di.IoDispatcher
import com.google.android.gms.maps.model.LatLng

@Singleton
class LocationRepository @Inject constructor(
    private val dao: TripLocationDao,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ILocationRepository {

    override suspend fun insertLocation(tripId: Long, location: Location) {
        dao.insert(
            TripLocationEntity(
                tripId = tripId,
                timestamp = System.currentTimeMillis(),
                latitude = location.latitude,
                longitude = location.longitude,
                altitudeMeters = location.altitude,
                speedMps = location.speed,
                bearing = location.bearing,
                accuracyMeters = location.accuracy
            )
        )
    }
    fun observeTripPath(
        tripId: Long
    ): Flow<List<LatLng>> = dao.observeTripLocations(tripId)
        .map { points ->

            points.map {
                LatLng(
                    it.latitude,
                    it.longitude
                )
            }
        }

    override fun observeTripLocations(
        tripId: Long
    ): Flow<List<TripLocation>> =
        dao.observeTripLocations(tripId)
            .map { entities ->
                entities.map { it.toDomain() }
            }

    override suspend fun addLocationPoint(
        point: TripLocation
    ): Long =
        withContext(dispatcher) {
            dao.insert(point.toEntity())
        }

    override suspend fun addLocationPoints(
        locations: List<TripLocation>
    ) {
        dao.insertLocations(
            locations.map { it.toEntity() }
        )
    }

    override suspend fun clearTripLocations(
        tripId: Long
    ) =
        withContext(dispatcher) {
            dao.deleteTripLocations(tripId)
        }

    override suspend fun getLatestLocation(
        tripId: Long
    ): TripLocation? =
        withContext(dispatcher) {
            dao.getLatestLocation(tripId)?.toDomain()
        }
}