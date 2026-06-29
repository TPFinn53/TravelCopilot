package com.example.travelcopilot.viewmodel.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.core.voice.VoiceState
import com.example.travelcopilot.core.voice.VoiceStateHolder
import com.example.travelcopilot.infra.speech.AudioAmplitudeManager
import com.example.travelcopilot.storage.StorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor() : ViewModel() {

    private val _uiState =
        MutableStateFlow(MainUiState())

    val uiState =
        _uiState.asStateFlow()

    fun onEvent(
        event: MainEvent
    ) {

        when (event) {

            is MainEvent.SetTheme -> {

                _uiState.update {
                    it.copy(
                        darkTheme = event.enabled
                    )
                }
            }

            else -> {}
        }
    }
}