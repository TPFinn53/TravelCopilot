package com.example.travelcopilot.viewmodel.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.core.voice.VoiceState
import com.example.travelcopilot.core.voice.VoiceStateHolder
import com.example.travelcopilot.infra.location.ILocationTracker
import com.example.travelcopilot.infra.location.LocationProvider
import com.example.travelcopilot.infra.speech.AudioAmplitudeManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import java.util.Locale

@HiltViewModel
class MainViewModel @Inject constructor(
    val voiceStateHolder: VoiceStateHolder,
    val audioAmplitudeManager: AudioAmplitudeManager,
    val locationTracker: ILocationTracker,
    val locationProvider: LocationProvider
) : ViewModel() {

    val voiceState: StateFlow<VoiceState> = voiceStateHolder.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), VoiceState.IDLE)

    val amplitude: StateFlow<Float> = audioAmplitudeManager.amplitude
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    private val _currentLocationName = MutableStateFlow<String?>(null)
    val currentLocationName: StateFlow<String?> = _currentLocationName.asStateFlow()

    val isLocationTracking: StateFlow<Boolean> = flow {
        while (true) {
            emit(locationTracker.isTracking())
            kotlinx.coroutines.delay(2000)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    init {
        updateLocationName()
        
        // Also update whenever location changes if tracking is active
        viewModelScope.launch {
            locationTracker.locationStream.collect {
                updateLocationName()
            }
        }
    }

    private fun updateLocationName() {
        viewModelScope.launch {
            val location = locationProvider.getCurrentLocation()
            if (location == null) {
                _currentLocationName.value = "Locating..."
                return@launch
            }

            val latLon = String.format(Locale.US, "%.4f, %.4f", location.latitude, location.longitude)
            
            // 🛠️ Priority 1: Use the full address string from geocoder if substantial
            val fullAddr = location.fullAddress?.trim()
            
            // 🛠️ Priority 2: Reconstruct from components
            val components = listOfNotNull(
                location.placeName,
                location.city,
                location.regionState
            ).filter { it.isNotBlank() }
            val joined = components.joinToString(", ")

            val bestName = when {
                !fullAddr.isNullOrBlank() && fullAddr.length >= joined.length -> fullAddr
                joined.isNotBlank() -> joined
                else -> ""
            }

            _currentLocationName.value = if (bestName.isNotBlank()) {
                "$bestName ($latLon)"
            } else {
                latLon
            }
        }
    }
}