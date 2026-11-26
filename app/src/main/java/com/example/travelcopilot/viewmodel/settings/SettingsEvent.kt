package com.example.travelcopilot.viewmodel.settings

sealed interface SettingsEvent {

    data class SetDarkMode(val enabled: Boolean) : SettingsEvent
    data class SetSpeechEnabled(val enabled: Boolean) : SettingsEvent
    data class SetContinuousListeningEnabled(val enabled: Boolean) : SettingsEvent
    data class SetBackgroundTrackingEnabled(val enabled: Boolean) : SettingsEvent
    data class SetMetricUnitsEnabled(val enabled: Boolean) : SettingsEvent
    data class SetAiDailySummariesEnabled(val enabled: Boolean) : SettingsEvent
    data class SetGpsPollingInterval(val seconds: Int) : SettingsEvent
    data class SetMinUpdateDistance(val meters: Float) : SettingsEvent
    data class SetLocationAccuracyPriority(val priority: Int) : SettingsEvent

    data class SetVoiceEnabled(val enabled: Boolean) : SettingsEvent

    data object OpenStorageSettings : SettingsEvent
    data object ClearMessage : SettingsEvent
}
