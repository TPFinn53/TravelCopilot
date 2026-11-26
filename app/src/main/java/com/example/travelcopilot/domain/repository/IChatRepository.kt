package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface IChatRepository {

    suspend fun sendMessage(message: ChatMessage): Long

    fun observeMessages(tripId: Long?): Flow<List<ChatMessage>>

    suspend fun getMessages(tripId: Long?): List<ChatMessage>

    suspend fun getAllMessages(): List<ChatMessage>

    suspend fun clearChat(tripId: Long?)

    suspend fun getRecentMessages(
        tripId: Long?,
        limit: Int
    ): List<ChatMessage>

    suspend fun latestAssistantMessage(
        tripId: Long?
    ): ChatMessage?
}