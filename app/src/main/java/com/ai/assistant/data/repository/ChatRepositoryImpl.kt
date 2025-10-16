package com.ai.assistant.data.repository

import com.ai.assistant.data.local.dao.MessageDao
import com.ai.assistant.data.remote.openai.ResponsesApiService
import com.ai.assistant.data.remote.openai.SseStreamHandler
import com.ai.assistant.data.remote.openai.dto.ReasoningRequest
import com.ai.assistant.data.remote.openai.dto.ResponsesApiRequest
import com.ai.assistant.data.remote.openai.dto.TextConfig
import com.ai.assistant.data.remote.openai.dto.TextFormat
import com.ai.assistant.data.remote.vector.QdrantClient
import com.ai.assistant.domain.model.Message
import com.ai.assistant.domain.model.MessageRole
import com.ai.assistant.domain.model.ModelConfig
import com.ai.assistant.domain.repository.ChatRepository
import com.ai.assistant.util.Result
import com.ai.assistant.util.resultOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ChatRepository.
 *
 * Integrates:
 * - OpenAI Responses API (GPT-5)
 * - Room database (episodic memory)
 * - Qdrant (semantic memory)
 *
 * This is the core of the AI interaction layer.
 */
@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val responsesApiService: ResponsesApiService,
    private val sseStreamHandler: SseStreamHandler,
    private val messageDao: MessageDao,
    private val qdrantClient: QdrantClient
) : ChatRepository {

    override fun sendMessageStreaming(
        conversationId: String,
        userMessage: String,
        config: ModelConfig
    ): Flow<Result<String>> = flow {
        try {
            emit(Result.Loading)

            // 1. Build context from conversation history
            val context = buildContext(conversationId, config)

            // 2. Search semantic memory for relevant past information
            val semanticContext = searchRelevantContext(userMessage)

            // 3. Construct Responses API request
            // ✅ FIXED: Updated to match official API format with proper nesting
            // ✅ FIXED: GPT-5 doesn't support temperature/top_p - only reasoning models use these
            val request = ResponsesApiRequest(
                model = config.model.modelId,
                input = buildInputWithContext(userMessage, context, semanticContext),
                // temperature = config.temperature,  // ✅ REMOVED: Not supported with gpt-5
                maxTokens = config.maxTokens,
                // topP = config.topP,  // ✅ REMOVED: Not supported with gpt-5
                text = TextConfig(
                    format = TextFormat(type = "text"),
                    verbosity = config.verbosity.name.lowercase()
                ),
                reasoning = ReasoningRequest(
                    effort = config.reasoningEffort.name.lowercase(),
                    summary = "auto"
                ),
                instructions = config.systemPrompt,
                stream = true,
                store = true
            )

            // 4. Make streaming API call
            val response = responsesApiService.createStreamingResponse(request)

            if (!response.isSuccessful) {
                emit(Result.Error(
                    Exception("API error: ${response.message()}"),
                    "Failed to get response from AI"
                ))
                return@flow
            }

            // 5. Parse SSE stream and emit chunks
            val responseBody = response.body()
                ?: throw Exception("Empty response body")

            sseStreamHandler.parseStream(responseBody).collect { event ->
                // ✅ FIXED: Handle SSE events correctly
                // Only emit output_text.delta events (the actual response text)
                when (event.type) {
                    "response.output_text.delta" -> {
                        // delta is a String containing the text chunk
                        event.delta?.let { text ->
                            emit(Result.Success(text))
                        }
                    }
                    "response.failed" -> {
                        val errorMsg = event.error?.error?.message ?: "Unknown error"
                        emit(Result.Error(Exception(errorMsg), errorMsg))
                    }
                    // Ignore: response.created, response.in_progress,
                    // reasoning_summary_text.delta, response.completed, etc.
                }
            }

        } catch (e: Exception) {
            emit(Result.Error(e, e.message))
        }
    }

    override suspend fun sendMessage(
        conversationId: String,
        userMessage: String,
        config: ModelConfig
    ): Result<Message> = resultOf {
        // Build context
        val context = buildContext(conversationId, config)
        val semanticContext = searchRelevantContext(userMessage)

        // Construct request
        // ✅ FIXED: Updated to match official API format with proper nesting
        // ✅ FIXED: GPT-5 doesn't support temperature/top_p
        val request = ResponsesApiRequest(
            model = config.model.modelId,
            input = buildInputWithContext(userMessage, context, semanticContext),
            // temperature = config.temperature,  // ✅ REMOVED: Not supported with gpt-5
            maxTokens = config.maxTokens,
            // topP = config.topP,  // ✅ REMOVED: Not supported with gpt-5
            text = TextConfig(
                format = TextFormat(type = "text"),
                verbosity = config.verbosity.name.lowercase()
            ),
            reasoning = ReasoningRequest(
                effort = config.reasoningEffort.name.lowercase(),
                summary = "auto"
            ),
            instructions = config.systemPrompt,
            stream = false,
            store = true
        )

        // Make API call
        val response = responsesApiService.createResponse(request)

        if (!response.isSuccessful) {
            throw Exception("API error: ${response.message()}")
        }

        val apiResponse = response.body()
            ?: throw Exception("Empty response body")

        // ✅ FIXED: Extract text from nested output structure
        val outputText = apiResponse.output
            .firstOrNull()  // Get first output item
            ?.content  // Get content array
            ?.firstOrNull()  // Get first content part
            ?.text  // Extract text
            ?: throw Exception("No output text in response")

        // Create Message domain model
        Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            role = MessageRole.ASSISTANT,
            content = outputText, // ✅ FIXED: Use extracted text
            timestamp = System.currentTimeMillis(),
            tokenCount = apiResponse.usage.outputTokens // ✅ FIXED: Use correct field name
        )
    }

    override suspend fun generateEmbeddings(messages: List<Message>): Result<Map<String, List<Float>>> = resultOf {
        // TODO: Implement using OpenAI Embeddings API
        // For now, return empty map (will be implemented in embeddings service)
        emptyMap()
    }

    override suspend fun searchSemanticMemory(
        query: String,
        limit: Int,
        conversationFilter: String?
    ): Result<List<Message>> = resultOf {
        // TODO: First generate embedding for query, then search Qdrant
        // For now, return empty list (requires embeddings service)
        emptyList()
    }

    /**
     * Build conversation context from recent messages.
     */
    private suspend fun buildContext(conversationId: String, config: ModelConfig): List<Message> {
        // Get last N messages based on config.contextLength
        // Default to 20 messages if not specified
        val contextLength = 20 // TODO: Get from config/preferences

        return messageDao.getLastNMessages(conversationId, contextLength)
            .reversed()
            .map { it.toDomainModel() }
    }

    /**
     * Search semantic memory for relevant context.
     */
    private suspend fun searchRelevantContext(query: String): String {
        // TODO: Implement semantic search
        // 1. Generate embedding for query
        // 2. Search Qdrant for similar messages
        // 3. Format as context string

        return "" // For now, no semantic context
    }

    /**
     * Build final input string with conversation history and semantic context.
     */
    private fun buildInputWithContext(
        userMessage: String,
        conversationHistory: List<Message>,
        semanticContext: String
    ): String {
        val contextBuilder = StringBuilder()

        // Add semantic context if available
        if (semanticContext.isNotEmpty()) {
            contextBuilder.append("Relevant information from past conversations:\n")
            contextBuilder.append(semanticContext)
            contextBuilder.append("\n\n")
        }

        // Add conversation history
        if (conversationHistory.isNotEmpty()) {
            contextBuilder.append("Recent conversation:\n")
            conversationHistory.forEach { message ->
                val role = if (message.role == MessageRole.USER) "User" else "Assistant"
                contextBuilder.append("$role: ${message.content}\n")
            }
            contextBuilder.append("\n")
        }

        // Add current user message
        contextBuilder.append("User: $userMessage")

        return contextBuilder.toString()
    }
}
