package com.example.travelcopilot.data.repository

import com.example.travelcopilot.data.local.dao.ChatDao
import com.example.travelcopilot.data.local.mapper.toDomain
import com.example.travelcopilot.data.local.mapper.toEntity
import com.example.travelcopilot.domain.model.ChatMessage
import com.example.travelcopilot.domain.model.Role
import com.example.travelcopilot.domain.repository.IChatRepository
import com.example.travelcopilot.infra.di.IoDispatcher
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ChatRepository @Inject constructor(
    private val dao: ChatDao,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) : IChatRepository {

    // =========================================================
    // REQUIRED INTERFACE OVERRIDES
    // =========================================================
    override suspend fun sendMessage(message: ChatMessage): Long =
        withContext(dispatcher) {
            dao.insert(message.toEntity())
        }

    override fun observeMessages(tripId: Long?): Flow<List<ChatMessage>> =
        dao.observeMessages(tripId).map { it.map { m -> m.toDomain() } }

    override suspend fun getMessages(tripId: Long?): List<ChatMessage> =
        withContext(dispatcher) {
            dao.getMessages(tripId).map { it.toDomain() }
        }

    override suspend fun clearChat(tripId: Long?) =
        withContext(dispatcher) {
            dao.deleteForTrip(tripId)
        }

    override suspend fun getAllMessages(): List<ChatMessage> =
        withContext(dispatcher) {
            dao.getAllMessages().map { it.toDomain() }
        }

    override suspend fun getRecentMessages(tripId: Long?, limit: Int): List<ChatMessage> =
        withContext(dispatcher) {
            dao.getRecentMessages(tripId, limit).map { it.toDomain() }
        }

    override suspend fun latestAssistantMessage(
        tripId: Long?
    ): ChatMessage? =
        withContext(dispatcher) {
            dao.getLatestMessageByRole(
                tripId,
                Role.AI
            )?.toDomain()
        }
}