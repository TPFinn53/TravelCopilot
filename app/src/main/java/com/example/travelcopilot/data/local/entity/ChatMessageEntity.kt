package com.example.travelcopilot.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.travelcopilot.domain.model.Role

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long,
    val tripId: Long?,
    val text: String,
    val role: Role,
    val timestamp: Long,
    @ColumnInfo(defaultValue = "0") val isVoice: Boolean = false
)