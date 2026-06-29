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
     * Primary discriminator for event type.
     */
    val type: TripEventType,
    val timestamp: Long,

    /**
     * For rejected transitions we may store the triggering event type
     * (or any related classification info).
     */
    val eventType: TripEventType? = null,

    // =========================================================
    // Typed payload storage (simple Room-safe approach)
    // =========================================================

    /** Used for speed, distance, sensor values */
    val floatValue: Float? = null,

    /** Used for durations, counters */
    val longValue: Long? = null,

    /** Used for text payloads: messages, notes, destinations */
    val textValue: String? = null
)