package com.example.travelcopilot.core.conversation

import com.example.travelcopilot.core.context.ContextProvider
import com.example.travelcopilot.core.engine.CopilotEngine
import com.example.travelcopilot.domain.model.Role
import com.example.travelcopilot.domain.repository.IChatRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.model.ChatMessage
import com.example.travelcopilot.domain.model.CopilotEvent
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.event.TripEventType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton
import com.example.travelcopilot.domain.repository.ITripEventRepository

@Singleton
class ConversationManager @Inject constructor(
    private val chatRepository: IChatRepository,
    private val tripRepository: ITripRepository,
    private val contextProvider: ContextProvider,
    private val copilotEngine: CopilotEngine,
    private val eventRepository: ITripEventRepository
) {

    fun processUserInput(text: String, isVoice: Boolean = false): Flow<CopilotEvent> = flow {

        val trip = tripRepository.getActiveTrip()
        val now = System.currentTimeMillis()

        // 1. Persist USER message
        chatRepository.sendMessage(
            ChatMessage(
                
                tripId = trip?.id,
                content = text,
                timestamp = now,
                role = Role.USER,
                isVoice = isVoice
            )
        )
        emit(CopilotEvent.UserMessage(text))

        // 2. Build context
        val context = contextProvider.getSnapshot(trip?.id, text)

        // 3. Process Logic
        val response = copilotEngine.processUserInput(text, context)
        
        // Handle Navigation Command
        response.destination?.let {
            emit(CopilotEvent.NavigateTo(it))
        }

        // Handle Trip Lifecycle Actions
        response.tripEvent?.let { event ->
            val actionType = when (event) {
                is TripEvent.TripStarted -> TripEventType.TRIP_STARTED
                is TripEvent.TripPaused -> TripEventType.TRIP_PAUSED
                is TripEvent.TripResumed -> TripEventType.TRIP_RESUMED
                is TripEvent.TripStopped -> TripEventType.TRIP_STOPPED
                is TripEvent.TripCompleted -> TripEventType.TRIP_COMPLETED
                else -> null
            }
            if (actionType != null) emit(CopilotEvent.TripAction(actionType))
            else eventRepository.addEvent(event)
        }

        val finalText = response.message

        // 5. Persist FINAL AI message
        val aiTimestamp = System.currentTimeMillis()
        chatRepository.sendMessage(
            ChatMessage(
                
                tripId = trip?.id,
                content = finalText,
                timestamp = aiTimestamp,
                role = Role.AI,
                isVoice = isVoice
            )
        )

        // 6. Final events
        emit(CopilotEvent.AssistantMessage(finalText))
        emit(CopilotEvent.Speak(finalText))
    }
}
