package com.example.travelcopilot.viewmodel.settings

data class SettingsUiState(

    val darkModeEnabled: Boolean = false,
    val speechEnabled: Boolean = true,
    val continuousListeningEnabled: Boolean = true,
    val backgroundTrackingEnabled: Boolean = true,
    val metricUnitsEnabled: Boolean = false,
    val aiDailySummariesEnabled: Boolean = true,
    val gpsPollingIntervalSeconds: Int = 15,
    val minUpdateDistanceMeters: Float = 0f,
    val locationAccuracyPriority: Int = 100, // Priority.PRIORITY_HIGH_ACCURACY

    val offlineModeEnabled: Boolean = false,
    val followModeEnabled: Boolean = true,
    val voiceEnabled: Boolean = true,

    val isLoading: Boolean = false,
    val message: String? = null
)
