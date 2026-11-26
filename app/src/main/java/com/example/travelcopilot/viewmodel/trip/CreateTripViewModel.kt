package com.example.travelcopilot.viewmodel.trip

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.domain.model.Trip
import com.example.travelcopilot.domain.repository.ITripRepository
import com.example.travelcopilot.domain.state.TripState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CreateTripViewModel @Inject constructor(
    private val tripRepository: ITripRepository
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name = _name.asStateFlow()

    private val _destination = MutableStateFlow("")
    val destination = _destination.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<Long>()
    val navigationEvent = _navigationEvent.asSharedFlow()

    fun onNameChange(newName: String) {
        _name.value = newName
    }

    fun onDestinationChange(newDest: String) {
        _destination.value = newDest
    }

    fun createTrip() {
        viewModelScope.launch {
            val trip = Trip(
                name = _name.value.ifBlank { "New Trip" },
                state = TripState.Idle,
                createdAt = System.currentTimeMillis()
                // destination implementation might need more detail depending on the model, 
                // but for now we follow the existing Trip model structure.
            )
            val id = tripRepository.createTrip(trip)
            _navigationEvent.emit(id)
        }
    }
}