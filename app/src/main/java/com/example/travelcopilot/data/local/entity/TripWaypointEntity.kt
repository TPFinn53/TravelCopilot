package com.example.travelcopilot.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trip_waypoints")
data class TripWaypointEntity(
    @PrimaryKey val id: Long,
    val tripId: Long,
    val catalogId: Long?,
    val orderIndex: Int,
    val name: String,
    val lat: Double,
    val lng: Double,
    val category: String,
    val notes: String? = null,
    val isPinned: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
)