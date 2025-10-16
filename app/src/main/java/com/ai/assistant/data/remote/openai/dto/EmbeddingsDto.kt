package com.ai.assistant.data.remote.openai.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTOs for OpenAI Embeddings API.
 *
 * Generates vector embeddings for semantic similarity search.
 * Models: text-embedding-3-small (1536D), text-embedding-3-large (3072D)
 */

/**
 * Request to generate embeddings.
 */
@Serializable
data class EmbeddingsRequest(
    val input: List<String>, // Batch of texts to embed (max 100)
    val model: String = "text-embedding-3-small",
    @SerialName("encoding_format") val encodingFormat: String = "float",
    val dimensions: Int? = null // Optional: reduce dimensions for storage efficiency
)

/**
 * Response from Embeddings API.
 */
@Serializable
data class EmbeddingsResponse(
    val data: List<EmbeddingData>,
    val model: String,
    val usage: EmbeddingUsage
)

@Serializable
data class EmbeddingData(
    val embedding: List<Float>, // Vector representation
    val index: Int,
    @SerialName("object") val objectType: String = "embedding"
)

@Serializable
data class EmbeddingUsage(
    @SerialName("prompt_tokens") val promptTokens: Int,
    @SerialName("total_tokens") val totalTokens: Int
)
