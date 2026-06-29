package com.example.travelcopilot.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.travelcopilot.domain.state.TripStateKey

@Entity(
    tableName = "trips",
    indices = [
        Index("stateKey"),
        Index("createdAt"),
        Index("startedAt")
    ]
)
data class TripEntity(

    // =========================================================
    // Primary key
    // =========================================================
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    // =========================================================
    // State (persistence-safe ONLY)
    // =========================================================
    val stateKey: TripStateKey,

    // =========================================================
    // Basic trip info
    // =========================================================
    val name: String,
    val destinationName: String? = null,
    val destinationLatitude: Double? = null,
    val destinationLongitude: Double? = null,

    // =========================================================
    // Lifecycle timestamps
    // =========================================================
    val createdAt: Long = System.currentTimeMillis(),
    val startedAt: Long? = null,
    val stoppedAt: Long? = null,
    val lastUpdatedAt: Long? = null,
    val completedAt: Long? = null,

    // =========================================================
    // Live location snapshot
    // =========================================================
    val currentLat: Double? = null,
    val currentLng: Double? = null,
    val currentLocationName: String? = null,

    // =========================================================
    // Metrics
    // =========================================================
    val totalDistanceMeters: Float = 0f,
    val driveTimeMs: Long = 0L,
    val idleTimeMs: Long = 0L,

    // =========================================================
    // Metadata
    // =========================================================
    val notes: String? = null,
    val isActive: Boolean = false
)