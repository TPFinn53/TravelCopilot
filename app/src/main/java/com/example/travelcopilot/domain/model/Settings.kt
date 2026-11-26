package com.example.travelcopilot.domain.model

/**
 * Persistent application settings model.
 *
 * NOTE:
 * Currently backed by in-memory repository state.
 *
 * Planned migration:
 * Android DataStore persistence.
 */
data class Settings(

    // =========================================================
    // Appearance
    // =========================================================

    val darkModeEnabled: Boolean = false,

    // =========================================================
    // Voice / Speech
    // =========================================================

    val speechEnabled: Boolean = true,

    val continuousListeningEnabled: Boolean = true,

    // =========================================================
    // Location / GPS
    // =========================================================

    val backgroundTrackingEnabled: Boolean = true,

    /**
     * GPS sampling interval while driving.
     */
    val gpsPollingIntervalSeconds: Int = 15,

    /**
     * Minimum distance in meters before a new location update is triggered.
     */
    val minUpdateDistanceMeters: Float = 0f,

    /**
     * Priority for location accuracy.
     * Uses com.google.android.gms.location.Priority constants.
     */
    val locationAccuracyPriority: Int = 100, // Priority.PRIORITY_HIGH_ACCURACY

    // =========================================================
    // AI Features
    // =========================================================

    val aiDailySummariesEnabled: Boolean = true,

    // =========================================================
    // Units
    // =========================================================

    /**
     * true  = metric
     * false = imperial
     */
    val metricUnitsEnabled: Boolean = false
)
