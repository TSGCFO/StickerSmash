package com.ai.assistant.data.local.dao

import androidx.room.*
import com.ai.assistant.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for conversation operations.
 *
 * Uses Flow for reactive updates - UI automatically updates when data changes.
 */
@Dao
interface ConversationDao {

    /**
     * Get all conversations ordered by most recent first.
     * Returns Flow for reactive updates.
     */
    @Query("SELECT * FROM conversations ORDER BY updatedAt DESC")
    fun getAllConversations(): Flow<List<ConversationEntity>>

    /**
     * Get a specific conversation by ID.
     */
    @Query("SELECT * FROM conversations WHERE id = :conversationId")
    suspend fun getConversationById(conversationId: String): ConversationEntity?

    /**
     * Get a specific conversation as Flow for reactive updates.
     */
    @Query("SELECT * FROM conversations WHERE id = :conversationId")
    fun getConversationByIdFlow(conversationId: String): Flow<ConversationEntity?>

    /**
     * Search conversations by title or metadata.
     */
    @Query(
        """
        SELECT * FROM conversations
        WHERE title LIKE '%' || :query || '%'
           OR metadataJson LIKE '%' || :query || '%'
        ORDER BY updatedAt DESC
        """
    )
    fun searchConversations(query: String): Flow<List<ConversationEntity>>

    /**
     * Get conversations within a date range.
     */
    @Query(
        """
        SELECT * FROM conversations
        WHERE createdAt BETWEEN :startDate AND :endDate
        ORDER BY updatedAt DESC
        """
    )
    fun getConversationsByDateRange(
        startDate: Long,
        endDate: Long
    ): Flow<List<ConversationEntity>>

    /**
     * Insert a new conversation.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity)

    /**
     * Update an existing conversation.
     */
    @Update
    suspend fun updateConversation(conversation: ConversationEntity)

    /**
     * Delete a conversation (cascade deletes messages due to foreign key).
     */
    @Delete
    suspend fun deleteConversation(conversation: ConversationEntity)

    /**
     * Delete conversation by ID.
     */
    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversationById(conversationId: String)

    /**
     * Get total conversation count.
     */
    @Query("SELECT COUNT(*) FROM conversations")
    suspend fun getConversationCount(): Int

    /**
     * Update conversation message count.
     */
    @Query("UPDATE conversations SET messageCount = :count, updatedAt = :updatedAt WHERE id = :conversationId")
    suspend fun updateMessageCount(conversationId: String, count: Int, updatedAt: Long)
}
