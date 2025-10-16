package com.ai.assistant.domain.repository

import com.ai.assistant.domain.model.Message
import com.ai.assistant.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for message operations (Clean Architecture).
 */
interface MessageRepository {

    /**
     * Get all messages for a conversation as reactive Flow.
     */
    fun getMessagesForConversation(conversationId: String): Flow<List<Message>>

    /**
     * Get specific message by ID.
     */
    suspend fun getMessageById(messageId: String): Result<Message?>

    /**
     * Get last N messages from conversation.
     */
    suspend fun getLastMessages(conversationId: String, limit: Int): Result<List<Message>>

    /**
     * Search messages in conversation.
     */
    fun searchMessages(conversationId: String, query: String): Flow<List<Message>>

    /**
     * Add a new message to conversation.
     */
    suspend fun addMessage(message: Message): Result<Unit>

    /**
     * Update message (e.g., add embedding ID).
     */
    suspend fun updateMessage(message: Message): Result<Unit>

    /**
     * Delete message.
     */
    suspend fun deleteMessage(messageId: String): Result<Unit>

    /**
     * Get messages without embeddings (for background processing).
     */
    suspend fun getMessagesWithoutEmbeddings(): Result<List<Message>>

    /**
     * Get total message count for conversation.
     */
    suspend fun getMessageCount(conversationId: String): Result<Int>

    /**
     * Get total token usage for conversation.
     */
    suspend fun getTotalTokens(conversationId: String): Result<Int>
}
