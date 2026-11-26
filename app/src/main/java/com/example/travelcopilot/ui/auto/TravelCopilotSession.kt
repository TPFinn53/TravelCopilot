package com.example.travelcopilot.ui.auto

import android.content.Intent
import androidx.car.app.Session
import androidx.car.app.Screen
import com.example.travelcopilot.ui.auto.screens.AutoHomeScreen
import com.example.travelcopilot.viewmodel.auto.AutoTripViewModel
import com.example.travelcopilot.viewmodel.auto.AutoCopilotViewModel
import com.example.travelcopilot.viewmodel.auto.AutoWaypointViewModel
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

class TravelCopilotSession : Session() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface AutoViewModelEntryPoint {
        fun tripViewModel(): AutoTripViewModel
        fun copilotViewModel(): AutoCopilotViewModel
        fun waypointViewModel(): AutoWaypointViewModel
    }

    override fun onCreateScreen(intent: Intent): Screen {
        val entryPoint = EntryPointAccessors.fromApplication(
            carContext.applicationContext,
            AutoViewModelEntryPoint::class.java
        )

        return AutoHomeScreen(
            carContext,
            entryPoint.tripViewModel(),
            entryPoint.copilotViewModel(),
            entryPoint.waypointViewModel()
        )
    }
}
