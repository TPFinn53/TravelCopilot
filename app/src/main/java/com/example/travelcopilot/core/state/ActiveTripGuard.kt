package com.example.travelcopilot.core.state

import com.example.travelcopilot.domain.repository.ITripRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActiveTripGuard @Inject constructor(
    private val repository: ITripRepository
) {

    suspend fun canStartTrip(
        tripId: Long
    ): Boolean {

        val activeTrip =
            repository.getActiveTrip()

        return activeTrip == null ||
                activeTrip.id == tripId
    }
}