package com.example.travelcopilot.data.repository

import com.example.travelcopilot.domain.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Centralized application settings repository.
 *
 * NOTE:
 * This is currently in-memory.
 *
 * Next evolution:
 * migrate to Android DataStore persistence.
 */
@Singleton
class SettingsRepository @Inject constructor() {

    private val _settings =
        MutableStateFlow(
            Settings()
        )

    /**
     * Reactive settings stream.
     */
    fun observeSettings(): Flow<Settings> {
        return _settings.asStateFlow()
    }

    /**
     * Snapshot access.
     */
    fun getCurrentSettings(): Settings {
        return _settings.value
    }

    // =========================================================
    // THEME
    // =========================================================

    suspend fun setDarkModeEnabled(
        enabled: Boolean
    ) {

        _settings.value =
            _settings.value.copy(
                darkModeEnabled = enabled
            )
    }

    // =========================================================
    // SPEECH
    // =========================================================

    suspend fun setSpeechEnabled(
        enabled: Boolean
    ) {

        _settings.value =
            _settings.value.copy(
                speechEnabled = enabled
            )
    }

    suspend fun setContinuousListeningEnabled(
        enabled: Boolean
    ) {

        _settings.value =
            _settings.value.copy(
                continuousListeningEnabled = enabled
            )
    }

    // =========================================================
    // LOCATION / GPS
    // =========================================================

    suspend fun setBackgroundTrackingEnabled(
        enabled: Boolean
    ) {

        _settings.value =
            _settings.value.copy(
                backgroundTrackingEnabled = enabled
            )
    }

    suspend fun setGpsPollingIntervalSeconds(
        seconds: Int
    ) {

        _settings.value =
            _settings.value.copy(
                gpsPollingIntervalSeconds = seconds
            )
    }

    suspend fun setMinUpdateDistanceMeters(
        distance: Float
    ) {
        _settings.value =
            _settings.value.copy(
                minUpdateDistanceMeters = distance
            )
    }

    suspend fun setLocationAccuracyPriority(
        priority: Int
    ) {
        _settings.value =
            _settings.value.copy(
                locationAccuracyPriority = priority
            )
    }

    // =========================================================
    // AI
    // =========================================================

    suspend fun setAiDailySummariesEnabled(
        enabled: Boolean
    ) {

        _settings.value =
            _settings.value.copy(
                aiDailySummariesEnabled = enabled
            )
    }

    // =========================================================
    // UNITS
    // =========================================================

    suspend fun setMetricUnitsEnabled(
        enabled: Boolean
    ) {

        _settings.value =
            _settings.value.copy(
                metricUnitsEnabled = enabled
            )
    }
}
