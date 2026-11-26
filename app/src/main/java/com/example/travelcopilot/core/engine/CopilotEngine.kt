package com.example.travelcopilot.core.engine

import com.example.travelcopilot.core.context.ContextSnapshot
import com.example.travelcopilot.core.engine.VoiceCommandParser.extractDestination
import com.example.travelcopilot.core.engine.VoiceCommandParser.extractNote
import com.example.travelcopilot.core.model.CopilotResponse
import com.example.travelcopilot.core.model.VoiceCommand
import com.example.travelcopilot.domain.event.TripEvent
import com.example.travelcopilot.domain.state.TripState
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

class CopilotEngine @Inject constructor() {

    // =========================================================
    // Voice command handling
    // =========================================================

    fun handleCommand(
        currentState: TripState,
        command: VoiceCommand,
        rawInput: String,
        tripId: Long
    ): CopilotResponse {

        return when (command) {
            VoiceCommand.LOG_NOTE -> {
                val text = extractNote(rawInput)
                if (text.isBlank()) {
                    CopilotResponse(message = "What would you like me to note?")
                } else {
                    CopilotResponse(
                        message = "Got it, saved your note",
                        tripEvent = TripEvent.UserNote(
                            tripId = tripId,
                            timestamp = System.currentTimeMillis(),
                            text = text
                        )
                    )
                }
            }
            VoiceCommand.NAVIGATE_TO -> {
                val dest = extractDestination(rawInput)
                if (dest.isBlank()) {
                    CopilotResponse(message = "Where would you like to go?")
                } else {
                    CopilotResponse(
                        message = "Searching for directions to $dest",
                        destination = dest
                    )
                }
            }
            else -> {
                CopilotResponse(message = "I didn't understand that command.")
            }
        }
    }

    // =========================================================
    // Natural language processing
    // =========================================================

    fun processUserInput(
        input: String,
        context: ContextSnapshot
    ): CopilotResponse {
        val normalized = input.lowercase()
        val tripId = context.trip?.tripId
        val timestamp = System.currentTimeMillis()

        return when {
            // =================================================
            // Navigation
            // =================================================
            normalized.contains("navigate to") || normalized.contains("go to") || normalized.contains("directions to") -> {
                val dest = extractDestination(input)
                if (dest.isBlank()) {
                    CopilotResponse(message = "Where would you like to go?")
                } else {
                    CopilotResponse(
                        message = "Setting course for $dest",
                        destination = dest
                    )
                }
            }

            // =================================================
            // Trip lifecycle
            // =================================================
            normalized.contains("start trip") -> {
                if (tripId == null) return CopilotResponse(message = "No active trip. Please select or create a trip first.")
                CopilotResponse(
                    message = "Starting your trip",
                    tripEvent = TripEvent.TripStarted(tripId = tripId, timestamp = timestamp)
                )
            }
            normalized.contains("stop trip") -> {
                if (tripId == null) return CopilotResponse(message = "No active trip. Please select or create a trip first.")
                CopilotResponse(
                    message = "Stopping your trip",
                    tripEvent = TripEvent.TripStopped(tripId = tripId, timestamp = timestamp)
                )
            }
            normalized.contains("complete trip") || normalized.contains("end trip") -> {
                if (tripId == null) return CopilotResponse(message = "No active trip. Please select or create a trip first.")
                CopilotResponse(
                    message = "Trip completed",
                    tripEvent = TripEvent.TripCompleted(tripId = tripId, timestamp = timestamp)
                )
            }

            // =================================================
            // Journey events
            // =================================================
            normalized.contains("fuel") || normalized.contains("gas station") -> {
                if (tripId == null) return CopilotResponse(message = "No active trip. Please select or create a trip first.")
                CopilotResponse(
                    message = "Logged fuel stop",
                    tripEvent = TripEvent.FuelStop(
                        tripId = tripId,
                        timestamp = timestamp,
                        locationName = context.location.placeName
                    )
                )
            }
            normalized.contains("rest stop") || normalized.contains("taking a break") -> {
                if (tripId == null) return CopilotResponse(message = "No active trip. Please select or create a trip first.")
                CopilotResponse(
                    message = "Logged rest stop",
                    tripEvent = TripEvent.RestStop(
                        tripId = tripId,
                        timestamp = timestamp,
                        locationName = context.location.placeName
                    )
                )
            }

            // =================================================
            // Notes
            // =================================================
            normalized.startsWith("log") || normalized.startsWith("note") -> {
                if (tripId == null) return CopilotResponse(message = "No active trip. Please select or create a trip first.")
                val noteText = extractNote(input)
                if (noteText.isBlank()) {
                    CopilotResponse(message = "What would you like me to note?")
                } else {
                    CopilotResponse(
                        message = "Got it, saved your note",
                        tripEvent = TripEvent.UserNote(
                            tripId = tripId,
                            timestamp = timestamp,
                            text = noteText
                        )
                    )
                }
            }

            // =================================================
            // Default fallback
            // =================================================
            else -> {
                CopilotResponse(
                    message = generateResponse(input = input, context = context)
                )
            }
        }
    }

    // =========================================================
    // Proactive AI
    // =========================================================

    fun shouldGenerateProactiveResponse(context: ContextSnapshot): Boolean {
        if (context.trip == null) return false
        val now = context.time.currentTime
        val hour = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).hour
        val lastAiResponse = context.time.lastAiResponseTime ?: 0L
        val cooldownMs = 5 * 60 * 1000L // 5 minutes cooldown for proactive

        if (now - lastAiResponse < cooldownMs) return false

        // Logic for triggering proactive responses
        if (!context.location.isStopped && context.time.driveDurationMs > 2 * 60 * 60 * 1000) return true
        if (context.location.isStopped && context.time.idleDurationMs > 10 * 60 * 1000) return true
        if (hour >= 22 || hour <= 5) return true
        
        return false
    }

    fun generateProactiveResponse(context: ContextSnapshot): CopilotResponse {
        val now = context.time.currentTime
        val hour = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).hour

        return when {
            !context.location.isStopped && context.time.driveDurationMs > 2 * 60 * 60 * 1000 -> {
                CopilotResponse(message = "You've been driving for two hours. Need a break?")
            }
            context.location.isStopped && context.time.idleDurationMs > 10 * 60 * 1000 -> {
                CopilotResponse(message = "You've been stopped for 10 minutes. Should I mark this as a rest stop?")
            }
            hour !in 6..21 -> {
                CopilotResponse(message = "It's getting late. Maybe we should find a place to stay?")
            }
            else -> CopilotResponse(message = "Everything looks good. How are you feeling?")
        }
    }

    // =========================================================
    // AI response generation
    // =========================================================

    private fun generateResponse(input: String, context: ContextSnapshot): String {
        val lower = input.lowercase()
        val tripName = context.trip?.tripName
        val city = context.location.city ?: "your current area"
        
        // Memory Integration: If we found relevant memories, reference them!
        val memoryReference = if (context.memory.relevantMemories.isNotEmpty()) {
            val mostRecent = context.memory.relevantMemories.first().content
            "\n(By the way, I remember you noted: \"$mostRecent\")"
        } else ""

        return when {
            lower.contains("what time") -> {
                "It is " + java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.US).format(Instant.ofEpochMilli(context.time.currentTime).atZone(ZoneId.systemDefault()))
            }
            lower.contains("what day") || lower.contains("date") -> {
                "Today is " + java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", java.util.Locale.US).format(Instant.ofEpochMilli(context.time.currentTime).atZone(ZoneId.systemDefault()))
            }
            lower.contains("status") || lower.contains("active trip") -> {
                if (tripName == null) return "There is no active trip."
                "You're on \"$tripName\" near $city. Everything is tracked." + memoryReference
            }
            lower.contains("where am i") -> {
                context.location.city?.let { "Your last available location is near $it." } ?: "I do not have a city location available."
            }
            lower.contains("remember") -> {
                if (context.memory.relevantMemories.isNotEmpty()) {
                    "Yes, I remember: " + context.memory.relevantMemories.joinToString("; ") { it.content }
                } else {
                    "I don't have any specific memories about that yet."
                }
            }
            else -> {
                if (tripName == null) return "I can help with time, date, location and trip commands. A local language model is not installed yet."
                "I'm here on \"$tripName\" with you. We're near $city." + memoryReference
            }
        }
    }

}
