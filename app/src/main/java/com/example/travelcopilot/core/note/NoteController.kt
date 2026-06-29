package com.example.travelcopilot.core.note

import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.repository.ITripEventRepository
import com.example.travelcopilot.infra.session.TripSessionController
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteController @Inject constructor(

    private val sessionController: TripSessionController,

    private val eventRepository: ITripEventRepository

) {

    suspend fun addNote(
        text: String
    ) {

        val tripId =
            sessionController.activeTripId()
                ?: return

        val now =
            System.currentTimeMillis()

        eventRepository.addEvent(
            TripEvent.UserNote(
                timestamp = now,
                tripId = tripId,
                text = text
            )
        )
    }
}