package com.example.travelcopilot.ui.auto.screens

import androidx.car.app.Screen
import androidx.car.app.CarContext
import androidx.car.app.model.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.travelcopilot.viewmodel.auto.AutoTripViewModel
import com.example.travelcopilot.viewmodel.auto.AutoCopilotViewModel
import com.example.travelcopilot.viewmodel.auto.AutoWaypointViewModel

class AutoHomeScreen(
    carContext: CarContext,
    private val tripViewModel: AutoTripViewModel,
    private val copilotViewModel: AutoCopilotViewModel,
    private val waypointViewModel: AutoWaypointViewModel
) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val trip = tripViewModel.activeTrip.value
        
        val listBuilder = ItemList.Builder()
        
        // 1. TRIP STATUS ROW
        if (trip == null) {
            listBuilder.addItem(
                Row.Builder()
                    .setTitle("No Active Trip")
                    .addText("Tap to view past trips or settings")
                    .build()
            )
        } else {
            listBuilder.addItem(
                Row.Builder()
                    .setTitle("Active Trip: ${trip.name}")
                    .addText("Status: ${trip.state}")
                    .setOnClickListener {
                        screenManager.push(TripScreen(carContext, tripViewModel))
                    }
                    .build()
            )
        }

        // 2. AI CO-PILOT ROW
        listBuilder.addItem(
            Row.Builder()
                .setTitle("AI Co-pilot")
                .addText("Voice commands and trip intelligence")
                .setOnClickListener {
                    screenManager.push(CopilotScreen(carContext, copilotViewModel))
                }
                .build()
        )

        // 3. WAYPOINTS ROW
        if (trip != null) {
            listBuilder.addItem(
                Row.Builder()
                    .setTitle("Route & Waypoints")
                    .addText("${trip.waypoints.size} stops planned")
                    .setOnClickListener {
                        screenManager.push(WaypointScreen(carContext, waypointViewModel))
                    }
                    .build()
            )
        }

        // 4. TRIP SUMMARIES ROW
        listBuilder.addItem(
            Row.Builder()
                .setTitle("Trip Summaries")
                .addText("View AI-generated insights and history")
                .setOnClickListener {
                    screenManager.push(SummaryScreen(carContext, tripViewModel))
                }
                .build()
        )

        val actionStrip = ActionStrip.Builder()
            .addAction(
                Action.Builder()
                    .setTitle("Settings")
                    .setOnClickListener { /* Future: Push Settings Screen */ }
                    .build()
            )
            .build()

        val header = Header.Builder()
            .setTitle("TravelCopilot")
            .setStartHeaderAction(Action.APP_ICON)
            .build()

        return ListTemplate.Builder()
            .setSingleList(listBuilder.build())
            .setHeader(header)
            .setActionStrip(actionStrip)
            .build()
    }
}
