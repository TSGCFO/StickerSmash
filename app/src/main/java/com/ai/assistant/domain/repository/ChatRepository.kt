package com.ai.assistant.domain.repository

import com.ai.assistant.domain.model.Message
import com.ai.assistant.domain.model.ModelConfig
import com.ai.assistant.util.Result
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for AI chat operations via OpenAI Responses API.
 */
interface ChatRepository {

    /**
     * Send a message to GPT-5 and get streaming response.
     *
     * @param conversationId Conversation ID for context retrieval
     * @param userMessage User's message text
     * @param config Model configuration (temperature, verbosity, etc.)
     * @return Flow of response text chunks
     */
    fun sendMessageStreaming(
        conversationId: String,
        userMessage: String,
        config: ModelConfig
    ): Flow<Result<String>>

    /**
     * Send message and get complete response (non-streaming).
     */
    suspend fun sendMessage(
        conversationId: String,
        userMessage: String,
        config: ModelConfig
    ): Result<Message>

    /**
     * Generate embeddings for messages (batch).
     */
    suspend fun generateEmbeddings(messages: List<Message>): Result<Map<String, List<Float>>>

    /**
     * Search semantic memory for relevant past conversations.
     */
    suspend fun searchSemanticMemory(
        query: String,
        limit: Int = 5,
        conversationFilter: String? = null
    ): Result<List<Message>>
}
