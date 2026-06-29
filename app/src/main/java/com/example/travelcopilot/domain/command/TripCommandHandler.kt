package com.example.travelcopilot.domain.command

import com.example.travelcopilot.domain.event.TripEvent

object TripCommandHandler {

    fun toEvent(
        command: TripCommand,
        tripId: Long,
        timestamp: Long
    ): TripEvent {

        return when (command) {

            TripCommand.StartTrip ->
                TripEvent.TripStarted(timestamp, tripId)

            TripCommand.StopTrip ->
                TripEvent.TripStopped(timestamp, tripId)

            TripCommand.PauseTrip ->
                TripEvent.IdleDetected(timestamp, tripId, durationMs = 0L)

            TripCommand.ResumeTrip ->
                TripEvent.DrivingDetected(timestamp, tripId, speedMps = 0f)

            is TripCommand.AddNote ->
                TripEvent.UserNote(timestamp,tripId, command.text)

            is TripCommand.SendMessage ->
                TripEvent.UserMessage(timestamp, tripId, command.text)

            TripCommand.Arrived ->
                TripEvent.DestinationArrived(timestamp, tripId, null)
        }
    }
}