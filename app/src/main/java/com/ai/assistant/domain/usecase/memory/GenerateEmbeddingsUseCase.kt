package com.ai.assistant.domain.usecase.memory

import com.ai.assistant.data.local.dao.MessageDao
import com.ai.assistant.data.remote.openai.EmbeddingsService
import com.ai.assistant.data.remote.openai.dto.EmbeddingsRequest
import com.ai.assistant.data.remote.vector.QdrantClient
import com.ai.assistant.util.Result
import com.ai.assistant.util.resultOf
import javax.inject.Inject

/**
 * Use case for generating embeddings and storing in vector database.
 *
 * This completes the Semantic Memory architecture:
 * 1. Take message text
 * 2. Generate embedding via OpenAI Embeddings API
 * 3. Store in Qdrant with metadata
 * 4. Update message.embeddingId in Room
 *
 * Enables AI to recall relevant information from past conversations.
 */
class GenerateEmbeddingsUseCase @Inject constructor(
    private val embeddingsService: EmbeddingsService,
    private val qdrantClient: QdrantClient,
    private val messageDao: MessageDao
) {

    /**
     * Generate and store embeddings for a batch of messages.
     *
     * @param messageIds List of message IDs to process
     * @return Success/Error result
     */
    suspend operator fun invoke(messageIds: List<String>): Result<Unit> = resultOf {
        // Get messages from database
        val messages = messageIds.mapNotNull { messageDao.getMessageById(it) }

        if (messages.isEmpty()) {
            return@resultOf
        }

        // Batch texts for embedding generation (max 100 per request)
        val texts = messages.map { it.content }

        // Call OpenAI Embeddings API
        val request = EmbeddingsRequest(
            input = texts,
            model = "text-embedding-3-small" // 1536 dimensions
        )

        val response = embeddingsService.createEmbeddings(request)

        if (!response.isSuccessful) {
            throw Exception("Failed to generate embeddings: ${response.message()}")
        }

        val embeddingsData = response.body()?.data
            ?: throw Exception("Empty embeddings response")

        // Store in Qdrant and update Room
        messages.forEachIndexed { index, messageEntity ->
            val embedding = embeddingsData[index].embedding
            val embeddingId = messageEntity.id

            // Store in Qdrant
            val metadata = mapOf(
                "messageId" to messageEntity.id,
                "conversationId" to messageEntity.conversationId,
                "timestamp" to messageEntity.timestamp.toString(),
                "content_preview" to messageEntity.content.take(200)
            )

            qdrantClient.storeEmbedding(
                messageId = embeddingId,
                embedding = embedding,
                metadata = metadata
            )

            // Update Room with embedding ID
            messageDao.updateEmbeddingId(messageEntity.id, embeddingId)
        }
    }

    /**
     * Generate embedding for a single text (e.g., search query).
     */
    suspend fun generateSingle(text: String): Result<List<Float>> = resultOf {
        val request = EmbeddingsRequest(
            input = listOf(text),
            model = "text-embedding-3-small"
        )

        val response = embeddingsService.createEmbeddings(request)

        if (!response.isSuccessful) {
            throw Exception("Failed to generate embedding: ${response.message()}")
        }

        response.body()?.data?.first()?.embedding
            ?: throw Exception("Empty embedding response")
    }
}
