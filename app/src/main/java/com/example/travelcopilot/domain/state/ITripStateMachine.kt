package com.example.travelcopilot.domain.state

import com.example.travelcopilot.domain.event.TripEventType
import kotlinx.coroutines.flow.StateFlow

interface ITripStateMachine {

    /**
     * Current trip lifecycle state.
     *
     * Backed by the state machine implementation.
     */
    val state: StateFlow<TripState>

    fun create(tripId: Long): ITripStateMachine


    /**
     * Begin trip startup.
     *
     * Expected transition:
     * Idle -> Starting -> Active
     */
    suspend fun start()


    /**
     * Pause an active trip.
     *
     * Expected transition:
     * Active -> Pausing -> Paused
     */
    suspend fun pause()


    /**
     * Resume a paused trip.
     *
     * Expected transition:
     * Paused -> Resuming -> Active
     */
    suspend fun resume()


    /**
     * Stop the current trip.
     *
     * Expected transition:
     * Active/Paused -> Stopping -> Stopped
     */
    suspend fun stop()


    /**
     * Recover state after process death,
     * service restart, or reboot.
     */
    suspend fun recover()

    /**
     * Close the current trip.
     *
     * Expected transition:
     * Active/Paused -> Stopping -> Stopped ->Completed
     */
    suspend fun completed()

    /**
     * deliver domain events to the state machine
     */

    suspend fun handleEvent(event: TripEventType)
}