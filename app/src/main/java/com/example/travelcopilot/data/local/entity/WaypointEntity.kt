package com.example.travelcopilot.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "waypoints"
)
data class WaypointEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val tripId: Long,

    val query: String,

    val name: String = "",

    val latitude: Double? = null,

    val longitude: Double? = null,

    val category: String? = null,

    val placeId: String? = null,

    val orderIndex: Int = 0,

    val isPinned: Boolean = false
)