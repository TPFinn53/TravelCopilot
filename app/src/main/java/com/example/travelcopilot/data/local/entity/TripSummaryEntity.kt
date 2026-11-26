package com.example.travelcopilot.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "trip_summaries",
    foreignKeys = [
        ForeignKey(
            entity = TripEntity::class,
            parentColumns = ["id"],
            childColumns = ["tripId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("tripId")]
)
data class TripSummaryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tripId: Long,
    val generatedAt: Long = System.currentTimeMillis(),
    val summaryType: String, // DAILY, FINAL, CUSTOM
    val content: String,
    val metadataJson: String? = null,
    
    // Analytics cache
    val totalDistanceMeters: Double = 0.0,
    val driveTimeMs: Long = 0,
    val idleTimeMs: Long = 0,
    val stopCount: Int = 0,
    val noteCount: Int = 0
)
