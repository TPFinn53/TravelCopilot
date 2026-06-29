package com.example.travelcopilot.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.travelcopilot.domain.model.WaypointCategory

@Entity(tableName = "waypoint_catalog")
data class CatalogWaypointEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val lat: Double,
    val lng: Double,
    val category: WaypointCategory
)