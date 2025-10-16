package com.ai.assistant.domain.repository

import com.ai.assistant.domain.model.Conversation
import com.ai.assistant.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for conversation operations (Clean Architecture).
 *
 * Domain layer interface, implemented in data layer.
 */
interface ConversationRepository {

    /**
     * Get all conversations as reactive Flow.
     */
    fun getAllConversations(): Flow<List<Conversation>>

    /**
     * Get a specific conversation.
     */
    suspend fun getConversationById(conversationId: String): Result<Conversation?>

    /**
     * Get conversation as reactive Flow.
     */
    fun getConversationFlow(conversationId: String): Flow<Conversation?>

    /**
     * Search conversations by query.
     */
    fun searchConversations(query: String): Flow<List<Conversation>>

    /**
     * Create a new conversation.
     */
    suspend fun createConversation(title: String): Result<Conversation>

    /**
     * Update conversation.
     */
    suspend fun updateConversation(conversation: Conversation): Result<Unit>

    /**
     * Delete conversation (cascade deletes messages).
     */
    suspend fun deleteConversation(conversationId: String): Result<Unit>

    /**
     * Get conversation count.
     */
    suspend fun getConversationCount(): Result<Int>
}
