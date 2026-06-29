package com.example.travelcopilot.ai.prompt

import com.example.travelcopilot.ai.memory.TripAIContext

object PromptAssembler {

    fun assemble(
        context: TripAIContext,
        userMessage: String
    ): PromptBundle {

        val systemPrompt = buildSystemPrompt(context)

        val conversation =
            context.recentConversation.map { turn ->
                PromptMessage(
                    role = turn.role,
                    content = turn.content
                )
            }

        val finalMessages =
            conversation + PromptMessage(
                role = PromptRole.USER,
                content = userMessage
            )

        return PromptBundle(
            systemPrompt = systemPrompt,
            messages = finalMessages
        )
    }

    private fun buildSystemPrompt(
        context: TripAIContext
    ): String {

        val events =
            context.recentEvents.joinToString("\n") {
                "- $it"
            }

        return buildString {

            appendLine("You are TravelCopilot.")
            appendLine()

            appendLine(
                "You are a voice-first AI companion helping the user during a road trip."
            )
            appendLine()

            appendLine("Trip State:")
            appendLine(context.lifecycleState)
            appendLine()

            appendLine("Location:")
            appendLine(
                context.locationSummary ?: "Unknown"
            )
            appendLine()

            appendLine("Distance Traveled:")
            appendLine(
                "${context.totalDistanceMeters.toLong()} meters"
            )
            appendLine()

            appendLine("Recent Events:")
            appendLine(events)
            appendLine()

            appendLine(
                "Provide concise, helpful, context-aware responses."
            )

            appendLine(
                "When discussing the trip, use available trip context."
            )

            appendLine(
                "When trip context is insufficient, ask clarifying questions."
            )
        }
    }
}