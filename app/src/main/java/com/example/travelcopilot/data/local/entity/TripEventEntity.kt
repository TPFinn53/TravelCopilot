package com.example.travelcopilot.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.travelcopilot.domain.event.TripEventType
import com.example.travelcopilot.domain.state.TripStateKey

@Entity(tableName = "trip_events")
data class TripEventEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val tripId: Long,

    /**
     * Primary event discriminator.
     */
    val type: TripEventType,

    val timestamp: Long,

    // =========================================================
    // Structured transition data
    // =========================================================

    val fromState: TripStateKey? = null,

    val toState: TripStateKey? = null,

    val eventType: TripEventType? = null,

    // =========================================================
    // Numeric payloads
    // =========================================================

    val floatValue: Float? = null,

    val longValue: Long? = null,

    // =========================================================
    // Optional text payload
    // =========================================================

    val textValue: String? = null
)