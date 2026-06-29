package com.example.travelcopilot.core.command

import com.example.travelcopilot.core.note.NoteController
import com.example.travelcopilot.domain.command.TripCommand
import com.example.travelcopilot.infra.session.TripSessionController
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TripCommandRouter @Inject constructor(
    private val sessionController: TripSessionController,
    private val noteController: NoteController
) {

    suspend fun route(command: TripCommand) {

        when (command) {

            /**
             * Trip lifecycle commands are fully owned by SessionController
             */
            TripCommand.StartTrip -> {
                sessionController.bindIfNeeded()
            }

            TripCommand.StopTrip -> {
                sessionController.stopTrip()
            }

            TripCommand.PauseTrip -> {
                sessionController.pauseTrip()
            }

            TripCommand.ResumeTrip -> {
                sessionController.resumeTrip()
            }

            /**
             * Arrival should be interpreted as a session-level event,
             * not navigation-layer logic.
             */
            TripCommand.Arrived -> {
                sessionController.markArrived()
            }

            /**
             * Domain feature: notes
             */
            is TripCommand.AddNote -> {
                noteController.addNote(command.text)
            }

            /**
             * Future chat system (intentionally ignored)
             */
            is TripCommand.SendMessage -> {
                // No-op for now
            }
        }
    }
}