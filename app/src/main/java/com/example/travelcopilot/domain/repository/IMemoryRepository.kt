package com.example.travelcopilot.domain.repository

import com.example.travelcopilot.data.local.MemoryItem
import kotlinx.coroutines.flow.Flow

interface IMemoryRepository {
    fun getAllMemories(): Flow<List<MemoryItem>>
    suspend fun saveMemory(content: String)
    suspend fun clearMemories()
    suspend fun getRelevantMemories(query: String): List<MemoryItem>
}
