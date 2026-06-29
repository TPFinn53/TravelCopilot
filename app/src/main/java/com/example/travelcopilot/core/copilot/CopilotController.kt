package com.example.travelcopilot.core.copilot

import com.example.travelcopilot.core.context.ContextSnapshot
import com.example.travelcopilot.core.engine.CopilotEngine
import com.example.travelcopilot.core.model.CopilotResponse
import com.example.travelcopilot.domain.repository.ITripEventRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CopilotController @Inject constructor(
    private val copilotEngine: CopilotEngine,
    private val eventRepository: ITripEventRepository
) {

    suspend fun processInput(

        input: String,

        context: ContextSnapshot

    ): CopilotResponse {

        val response =

            copilotEngine.processUserInput(

                input = input,

                context = context
            )

        response.tripEvent?.let {

            eventRepository.addEvent(
                it
            )
        }

        return response
    }
}