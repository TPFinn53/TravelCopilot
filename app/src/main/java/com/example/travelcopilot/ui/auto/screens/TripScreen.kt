package com.example.travelcopilot.ui.auto.screens

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.Pane
import androidx.car.app.model.PaneTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import com.example.travelcopilot.domain.state.TripState
import com.example.travelcopilot.domain.state.displayName
import com.example.travelcopilot.viewmodel.auto.AutoTripViewModel

class TripScreen(
    carContext: CarContext,
    private val viewModel: AutoTripViewModel
) : Screen(carContext) {

    override fun onGetTemplate(): Template {

        val pane = Pane.Builder()
        val trip = viewModel.activeTrip.value

        if (trip == null) {

            pane.addRow(
                Row.Builder()
                    .setTitle("No Active Trip")
                    .addText("Start a trip from your phone.")
                    .build()
            )

        } else {

            pane.addRow(
                Row.Builder()
                    .setTitle("Trip")
                    .addText(trip.name)
                    .build()
            )

            pane.addRow(
                Row.Builder()
                    .setTitle("Status")
                    .addText(getStateText(trip.state))
                    .build()
            )

            pane.addRow(
                Row.Builder()
                    .setTitle("Destination")
                    .addText(trip.destination?.name ?: "Not Set")
                    .build()
            )

            pane.addRow(
                Row.Builder()
                    .setTitle("Waypoints")
                    .addText("${trip.waypoints.size}")
                    .build()
            )

            pane.addRow(
                Row.Builder()
                    .setTitle("Distance")
                    .addText(String.format("%.1f km", trip.totalDistanceMeters / 1000.0))
                    .build()
            )

            pane.addRow(
                Row.Builder()
                    .setTitle("Drive Time")
                    .addText(formatDuration(trip.driveTimeMs))
                    .build()
            )
        }

        return PaneTemplate.Builder(pane.build())
            .setTitle("Current Trip")
            .setHeaderAction(Action.BACK)
            .build()
    }

    private fun formatDuration(ms: Long): String {
        val hours = ms / 3_600_000
        val minutes = (ms % 3_600_000) / 60_000
        return String.format("%dh %02dm", hours, minutes)
    }

    private fun getStateText(state: TripState): String =
        when (state) {
            TripState.Idle -> "Idle"
            TripState.Starting -> "Starting"
            TripState.Active -> "Active"
            TripState.Pausing -> "Pausing"
            TripState.Paused -> "Paused"
            TripState.Resuming -> "Resuming"
            TripState.Stopping -> "Stopping"
            TripState.Completed -> "Completed"
            is TripState.Error -> "Error"
        }
}