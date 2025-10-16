package com.ai.assistant.data.local.dao

import androidx.room.*
import com.ai.assistant.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for message operations.
 */
@Dao
interface MessageDao {

    /**
     * Get all messages for a conversation, ordered chronologically.
     */
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesForConversation(conversationId: String): Flow<List<MessageEntity>>

    /**
     * Get messages with pagination (for large conversations).
     */
    @Query(
        """
        SELECT * FROM messages
        WHERE conversationId = :conversationId
        ORDER BY timestamp ASC
        LIMIT :limit OFFSET :offset
        """
    )
    suspend fun getMessagesPaginated(
        conversationId: String,
        limit: Int,
        offset: Int
    ): List<MessageEntity>

    /**
     * Get a specific message by ID.
     */
    @Query("SELECT * FROM messages WHERE id = :messageId")
    suspend fun getMessageById(messageId: String): MessageEntity?

    /**
     * Get the last N messages from a conversation (for context).
     */
    @Query(
        """
        SELECT * FROM messages
        WHERE conversationId = :conversationId
        ORDER BY timestamp DESC
        LIMIT :limit
        """
    )
    suspend fun getLastNMessages(conversationId: String, limit: Int): List<MessageEntity>

    /**
     * Search messages by content.
     */
    @Query(
        """
        SELECT * FROM messages
        WHERE conversationId = :conversationId
          AND content LIKE '%' || :query || '%'
        ORDER BY timestamp DESC
        """
    )
    fun searchMessagesInConversation(conversationId: String, query: String): Flow<List<MessageEntity>>

    /**
     * Get messages with embeddings (for semantic memory).
     */
    @Query("SELECT * FROM messages WHERE embeddingId IS NOT NULL ORDER BY timestamp DESC")
    suspend fun getMessagesWithEmbeddings(): List<MessageEntity>

    /**
     * Get messages without embeddings (need to generate).
     */
    @Query("SELECT * FROM messages WHERE embeddingId IS NULL ORDER BY timestamp DESC")
    suspend fun getMessagesWithoutEmbeddings(): List<MessageEntity>

    /**
     * Insert a new message.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    /**
     * Insert multiple messages (for bulk operations).
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    /**
     * Update a message (e.g., add embedding ID).
     */
    @Update
    suspend fun updateMessage(message: MessageEntity)

    /**
     * Update embedding ID for a message.
     */
    @Query("UPDATE messages SET embeddingId = :embeddingId WHERE id = :messageId")
    suspend fun updateEmbeddingId(messageId: String, embeddingId: String)

    /**
     * Delete a message.
     */
    @Delete
    suspend fun deleteMessage(message: MessageEntity)

    /**
     * Delete all messages in a conversation.
     */
    @Query("DELETE FROM messages WHERE conversationId = :conversationId")
    suspend fun deleteMessagesForConversation(conversationId: String)

    /**
     * Get message count for a conversation.
     */
    @Query("SELECT COUNT(*) FROM messages WHERE conversationId = :conversationId")
    suspend fun getMessageCount(conversationId: String): Int

    /**
     * Get total token count for a conversation.
     */
    @Query("SELECT SUM(tokenCount) FROM messages WHERE conversationId = :conversationId")
    suspend fun getTotalTokenCount(conversationId: String): Int?
}
