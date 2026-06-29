package com.example.travelcopilot.viewmodel.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelcopilot.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            SettingsUiState()
        )

    val uiState: StateFlow<SettingsUiState> =
        _uiState.asStateFlow()

    init {
        observeSettings()
    }

    // =========================================================
    // SETTINGS OBSERVATION
    // =========================================================

    private fun observeSettings() {

        viewModelScope.launch {

            settingsRepository
                .observeSettings()
                .collectLatest { settings ->

                    _uiState.value =
                        SettingsUiState(

                            darkModeEnabled =
                                settings.darkModeEnabled,

                            speechEnabled =
                                settings.speechEnabled,

                            continuousListeningEnabled =
                                settings.continuousListeningEnabled,

                            backgroundTrackingEnabled =
                                settings.backgroundTrackingEnabled,

                            metricUnitsEnabled =
                                settings.metricUnitsEnabled,

                            aiDailySummariesEnabled =
                                settings.aiDailySummariesEnabled,

                            gpsPollingIntervalSeconds =
                                settings.gpsPollingIntervalSeconds,

                            isLoading = false
                        )
                }
        }
    }
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

    // =========================================================
    // EVENT HANDLER
    // =========================================================

    fun onEvent(
        event: SettingsEvent
    ) {

        when (event) {

            is SettingsEvent.ClearMessage -> {
                _uiState.update {
                    it.copy(message = null)
                }
            }
            is SettingsEvent.SetVoiceEnabled -> {

                _uiState.update {
                    it.copy(voiceEnabled = event.enabled)
                }
            }
            is SettingsEvent.OpenStorageSettings -> {
                _uiState.update {
                    it.copy(
                        message = "Navigate to Storage Screen"
                    )
                }
            }

            is SettingsEvent.SetDarkMode -> {

                updateDarkMode(
                    enabled = event.enabled
                )
            }

            is SettingsEvent.SetSpeechEnabled -> {

                updateSpeechEnabled(
                    enabled = event.enabled
                )
            }

            is SettingsEvent.SetContinuousListeningEnabled -> {

                updateContinuousListening(
                    enabled = event.enabled
                )
            }

            is SettingsEvent.SetBackgroundTrackingEnabled -> {

                updateBackgroundTracking(
                    enabled = event.enabled
                )
            }

            is SettingsEvent.SetMetricUnitsEnabled -> {

                updateMetricUnits(
                    enabled = event.enabled
                )
            }

            is SettingsEvent.SetAiDailySummariesEnabled -> {

                updateAiDailySummaries(
                    enabled = event.enabled
                )
            }

            is SettingsEvent.SetGpsPollingInterval -> {

                updateGpsPollingInterval(
                    seconds = event.seconds
                )
            }
        }
    }

    // =========================================================
    // PRIVATE HELPERS
    // =========================================================



    private fun updateDarkMode(
        enabled: Boolean
    ) {

        viewModelScope.launch {

            settingsRepository.setDarkModeEnabled(
                enabled
            )
        }
    }

    private fun updateSpeechEnabled(
        enabled: Boolean
    ) {

        viewModelScope.launch {

            settingsRepository.setSpeechEnabled(
                enabled
            )
        }
    }

    private fun updateContinuousListening(
        enabled: Boolean
    ) {

        viewModelScope.launch {

            settingsRepository.setContinuousListeningEnabled(
                enabled
            )
        }
    }

    private fun updateBackgroundTracking(
        enabled: Boolean
    ) {

        viewModelScope.launch {

            settingsRepository.setBackgroundTrackingEnabled(
                enabled
            )
        }
    }

    private fun updateMetricUnits(
        enabled: Boolean
    ) {

        viewModelScope.launch {

            settingsRepository.setMetricUnitsEnabled(
                enabled
            )
        }
    }

    private fun updateAiDailySummaries(
        enabled: Boolean
    ) {

        viewModelScope.launch {

            settingsRepository.setAiDailySummariesEnabled(
                enabled
            )
        }
    }

    private fun updateGpsPollingInterval(
        seconds: Int
    ) {

        viewModelScope.launch {

            settingsRepository.setGpsPollingIntervalSeconds(
                seconds
            )
        }
    }
}