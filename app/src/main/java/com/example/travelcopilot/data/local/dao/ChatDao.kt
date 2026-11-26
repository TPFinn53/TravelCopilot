package com.example.travelcopilot.data.local.dao

import androidx.room.*
import com.example.travelcopilot.data.local.entity.ChatMessageEntity
import com.example.travelcopilot.domain.model.Role
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {

    // 📡 Observe chat stream for a trip
    @Query("""
        SELECT * FROM chat_messages
        WHERE tripId IS :tripId
        ORDER BY timestamp ASC
    """)
    fun observeMessages(tripId: Long?): Flow<List<ChatMessageEntity>>

    // 🔎 Recent messages for AI context injection
    @Query("""
        SELECT * FROM chat_messages
        WHERE tripId IS :tripId
        ORDER BY timestamp DESC
        LIMIT :limit
    """)
    suspend fun getRecentMessages(
        tripId: Long?,
        limit: Int = 100
    ): List<ChatMessageEntity>

    // ➕ Insert message
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity): Long

    // ✏️ Update existing message
    @Update
    suspend fun update(message: ChatMessageEntity)

    // 🗑 Delete single message
    @Delete
    suspend fun delete(message: ChatMessageEntity)

    // 🧹 Clear all messages for a trip
    @Query("""
        DELETE FROM chat_messages
        WHERE tripId IS :tripId
    """)
    suspend fun deleteForTrip(tripId: Long?)

    // 🧹 Full wipe
    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()

    @Query("""
        SELECT * FROM chat_messages
        WHERE tripId IS :tripId
        ORDER BY timestamp DESC
    """)
    suspend fun getMessages(
        tripId: Long?
    ): List<ChatMessageEntity>
    @Query("""
        SELECT * FROM chat_messages
        ORDER BY timestamp DESC
    """)
    suspend fun getAllMessages(): List<ChatMessageEntity>

    @Query("""
    SELECT *
    FROM chat_messages
    WHERE tripId IS :tripId
      AND role = :role
    ORDER BY timestamp DESC
    LIMIT 1
""")
    suspend fun getLatestMessageByRole(
        tripId: Long?,
        role: Role
    ): ChatMessageEntity?
}