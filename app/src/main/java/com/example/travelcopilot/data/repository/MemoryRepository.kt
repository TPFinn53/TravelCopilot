package com.example.travelcopilot.data.repository

import com.example.travelcopilot.data.local.MemoryItem
import com.example.travelcopilot.data.local.dao.MemoryDao
import com.example.travelcopilot.domain.repository.IMemoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryRepository @Inject constructor(
    private val memoryDao: MemoryDao
) : IMemoryRepository {

    override fun getAllMemories(): Flow<List<MemoryItem>> {
        return memoryDao.getAllMemories()
    }

    override suspend fun saveMemory(content: String) {
        val memory = MemoryItem(
            content = content,
            timestamp = System.currentTimeMillis()
        )
        memoryDao.insert(memory)
    }

    override suspend fun clearMemories() {
        memoryDao.clearAll()
    }

    override suspend fun getRelevantMemories(query: String): List<MemoryItem> {
        // Basic keyword-based matching using SQL LIKE via DAO.
        return memoryDao.findMemoriesByText(query)
    }
}
