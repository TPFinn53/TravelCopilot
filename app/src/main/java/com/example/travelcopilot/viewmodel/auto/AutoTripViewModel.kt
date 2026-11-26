package com.example.travelcopilot.viewmodel.auto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.data.local.entity.TripSummaryEntity
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.repository.ITripSummaryRepository
import com.example.travelcopilot.domain.state.ITripStateMachine
import com.example.travelcopilot.domain.state.ITripStateMachineFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AutoTripViewModel @Inject constructor(
    val tripRepository: ITripRepository,
    val tripStateMachineFactory: ITripStateMachineFactory,
    val summaryRepository: ITripSummaryRepository
) : ViewModel() {

    val activeTrip: StateFlow<Trip?> =
        tripRepository.observeActiveTrip()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = null
            )

    val summaries: StateFlow<List<TripSummaryEntity>> =
        activeTrip.flatMapLatest { trip ->
            if (trip != null) {
                summaryRepository.observeSummaries(trip.id)
            } else {
                flowOf(emptyList())
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun pauseTrip() {
        execute { it.pause() }
    }

    fun resumeTrip() {
        execute { it.resume() }
    }

    fun stopTrip() {
        execute { it.stop() }
    }

    private fun execute(
        action: suspend (ITripStateMachine) -> Unit
    ) {
        val tripId = activeTrip.value?.id ?: return

        viewModelScope.launch {
            val machine =
                tripStateMachineFactory.create(tripId)
            action(machine)
        }
    }
}