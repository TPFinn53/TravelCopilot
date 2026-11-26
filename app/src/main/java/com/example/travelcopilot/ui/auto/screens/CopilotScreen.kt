package com.example.travelcopilot.ui.auto.screens

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.MessageTemplate
import androidx.car.app.model.Template
import com.example.travelcopilot.viewmodel.auto.AutoCopilotViewModel

class CopilotScreen(
    carContext: CarContext,
    private val viewModel: AutoCopilotViewModel
) : Screen(carContext) {

    override fun onGetTemplate(): Template {

        val message = buildString {
            append("Always listening for \"Bumblebee\"...\n\n")

            append("Try saying:\n")
            append("• \"Navigate to a gas station\"\n")
            append("• \"Note that the view here is great\"\n")
            append("• \"What is my trip status?\"\n\n")

            viewModel.lastResponse.value?.let {
                append("Last AI Response:\n")
                append(it)
            }
        }

        // UX Hardening: Ensure voice interaction is prominent and accessible while driving.
        // We use a simple MessageTemplate for feedback.
        return MessageTemplate.Builder(message)
            .setTitle("TravelCopilot AI")
            .setHeaderAction(Action.BACK)
            .addAction(
                Action.Builder()
                    .setTitle("Manual Listen")
                    .setOnClickListener {
                        viewModel.startVoiceSession()
                    }
                    .build()
            )
            .build()
    }
}
