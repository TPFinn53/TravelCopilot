package com.example.travelcopilot.data.local.mapper

import com.example.travelcopilot.domain.model.ChatMessage
import com.example.travelcopilot.data.local.entity.ChatMessageEntity

fun ChatMessageEntity.toDomain(): ChatMessage {
    return ChatMessage(
        id = id,
        tripId = tripId,
        role = role,
        content = text,
        timestamp = timestamp,
        isVoice = isVoice
    )
}

fun ChatMessage.toEntity(): ChatMessageEntity {
    return ChatMessageEntity(
        id = id,
        tripId = tripId,
        role = role,
        text = content,
        timestamp = timestamp,
        isVoice = isVoice
    )
}