package com.example.travelcopilot.ui.auto.screens

import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.model.*
import com.example.travelcopilot.viewmodel.auto.AutoWaypointViewModel

class WaypointScreen(
    carContext: CarContext,
    private val viewModel: AutoWaypointViewModel
) : Screen(carContext) {

    override fun onGetTemplate(): Template {
        val waypoints = viewModel.waypoints.value
        
        if (waypoints.isEmpty()) {
            return MessageTemplate.Builder("No waypoints planned for this trip.")
                .setTitle("Waypoints")
                .setHeaderAction(Action.BACK)
                .build()
        }

        val listBuilder = ItemList.Builder()

        // UX Hardening: Limit to 6 items for automotive compliance.
        // Provides a clear path for the driver to see the immediate stops.
        waypoints.take(6).forEach { waypoint ->
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(waypoint.name)
                    .addText(waypoint.description ?: "Planned Stop")
                    .setOnClickListener {
                        viewModel.navigateTo(waypoint)
                    }
                    .build()
            )
        }

        return ListTemplate.Builder()
            .setSingleList(listBuilder.build())
            .setTitle("Planned Waypoints")
            .setHeaderAction(Action.BACK)
            .build()
    }
}
