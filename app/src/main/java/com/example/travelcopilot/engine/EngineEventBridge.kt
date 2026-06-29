package com.example.travelcopilot.engine

import com.example.travelcopilot.location.LocationSample
import com.example.travelcopilot.trips.AutoTripEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class EngineEventBridge(
    private val engine: AutoEventDetectionEngine,
    private val scope: CoroutineScope
) {

    private var onEvent: ((AutoTripEvent) -> Unit)? = null

    fun bind(callback: (AutoTripEvent) -> Unit) {
        onEvent = callback
    }

    fun start() {
        scope.launch {
            engine.events.collect { event ->
                onEvent?.invoke(event)
            }
        }
    }

    suspend fun onLocationUpdate(sample: LocationSample) {
        engine.onLocationUpdate(sample)
    }
}