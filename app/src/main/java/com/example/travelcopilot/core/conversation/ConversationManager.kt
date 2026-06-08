package com.example.travelcopilot.core.conversation

import com.example.travelcopilot.core.context.ContextProvider
import com.example.travelcopilot.core.engine.CopilotEngine
import com.example.travelcopilot.core.engine.intent.NavigationIntentParser
import com.example.travelcopilot.domain.model.Role
import com.example.travelcopilot.domain.repository.IChatRepository
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.model.ChatMessage
import com.example.travelcopilot.domain.model.CopilotEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.collect
import javax.inject.Inject

class ConversationManager @Inject constructor(
    private val chatRepository: IChatRepository,
    private val tripRepository: ITripRepository,
    private val contextProvider: ContextProvider,
    private val copilotEngine: CopilotEngine
) {

    fun processUserInput(text: String): Flow<CopilotEvent> = flow {

        val trip =
            tripRepository.getActiveTrip()
                ?: return@flow

        val now = System.currentTimeMillis()

        // =====================================================
        // 1. Persist USER message
        // =====================================================

        chatRepository.sendMessage(
            ChatMessage(
                id = now,
                tripId = trip.id,
                content = text,
                timestamp = now,
                role = Role.USER
            )
        )

        emit(CopilotEvent.UserMessage(text))

        // =====================================================
        // 2. Fast-path navigation
        // =====================================================

        NavigationIntentParser.parse(text)?.let { navEvent ->
            emit(navEvent)
            return@flow
        }

        // =====================================================
        // 3. Build context
        // =====================================================

        val context =
            contextProvider.getSnapshot(trip.id)

        // =====================================================
        // 4. Stream AI response
        // =====================================================

        var finalText = ""

        copilotEngine.streamResponse(
            text,
            context
        ).collect { partial ->

            finalText = partial

            emit(CopilotEvent.AssistantPartial(partial))

            emit(CopilotEvent.SpeakPartial(partial))
        }

        // =====================================================
        // 5. Persist FINAL AI message
        // =====================================================

        val aiTimestamp = System.currentTimeMillis()

        chatRepository.sendMessage(
            ChatMessage(
                id = aiTimestamp,
                tripId = trip.id,
                content = finalText,
                timestamp = aiTimestamp,
                role = Role.AI
            )
        )

        // =====================================================
        // 6. Final events
        // =====================================================

        emit(CopilotEvent.AssistantMessage(finalText))

        emit(CopilotEvent.Speak(finalText))
    }
}