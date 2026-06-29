package com.example.travelcopilot.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transition_logs")
data class TransitionLogEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val tripId: Long,

    val fromState: String,

    val event: String,

    val toState: String,

    val timestamp: Long,

    val accepted: Boolean,

    val reason: String?
)
