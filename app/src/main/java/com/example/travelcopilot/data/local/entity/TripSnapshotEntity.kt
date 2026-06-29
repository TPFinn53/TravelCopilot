package com.example.travelcopilot.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.travelcopilot.domain.state.TripStateKey
@Entity(tableName = "trip_snapshots")
data class TripSnapshotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val tripId: Long,
    val state: TripStateKey,
    val latitude: Double,
    val longitude: Double,
    val totalDistanceMeters: Double,
    val timestamp: Long
)
