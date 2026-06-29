package com.example.travelcopilot.domain.command

/**
 * Domain-level user intent commands.
 *
 * These represent ONLY user intentions,
 * not system behaviors or navigation logic.
 */
sealed class TripCommand {

    /**
     * Trip lifecycle commands
     */
    data object StartTrip : TripCommand()

    data object StopTrip : TripCommand()

    data object PauseTrip : TripCommand()

    data object ResumeTrip : TripCommand()
    data object Arrived : TripCommand()

    /**
     * Domain event: user adds a note during trip
     */
    data class AddNote(
        val text: String
    ) : TripCommand()

    /**
     * Future AI chat input (does not execute behavior yet)
     */
    data class SendMessage(
        val text: String
    ) : TripCommand()
}