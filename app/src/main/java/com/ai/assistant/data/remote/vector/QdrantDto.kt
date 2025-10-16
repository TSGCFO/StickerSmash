package com.ai.assistant.data.remote.vector

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTOs for Qdrant vector database REST API.
 *
 * Qdrant is used for Semantic Memory - storing and searching message embeddings.
 * Running locally in Docker at localhost:6333
 */

/**
 * Request to create a collection in Qdrant.
 */
@Serializable
data class CreateCollectionRequest(
    val vectors: VectorParams
)

@Serializable
data class VectorParams(
    val size: Int, // Dimension of vectors (1536 for OpenAI text-embedding-3-small)
    val distance: String = "Cosine" // Cosine, Euclid, Dot
)

/**
 * Request to upsert (insert/update) points in Qdrant.
 */
@Serializable
data class UpsertPointsRequest(
    val points: List<PointStruct>
)

@Serializable
data class PointStruct(
    val id: String, // Message ID or generated UUID
    val vector: List<Float>, // Embedding vector
    val payload: Map<String, kotlinx.serialization.json.JsonElement>? = null // Metadata
)

/**
 * Request to search for similar vectors.
 */
@Serializable
data class SearchRequest(
    val vector: List<Float>, // Query embedding
    val limit: Int = 5, // Number of results
    @SerialName("with_payload") val withPayload: Boolean = true,
    @SerialName("with_vector") val withVector: Boolean = false,
    val filter: Filter? = null
)

@Serializable
data class Filter(
    val must: List<Condition>? = null,
    val should: List<Condition>? = null
)

@Serializable
data class Condition(
    val key: String,
    val match: Match
)

@Serializable
data class Match(
    val value: String
)

/**
 * Search response from Qdrant.
 */
@Serializable
data class SearchResponse(
    val result: List<ScoredPoint>,
    val status: String,
    val time: Double
)

@Serializable
data class ScoredPoint(
    val id: String,
    val score: Float, // Similarity score
    val payload: Map<String, kotlinx.serialization.json.JsonElement>? = null,
    val vector: List<Float>? = null
)

/**
 * Collection info response.
 */
@Serializable
data class CollectionInfo(
    val status: String,
    val result: CollectionDetails
)

@Serializable
data class CollectionDetails(
    val status: String,
    @SerialName("vectors_count") val vectorsCount: Long,
    @SerialName("indexed_vectors_count") val indexedVectorsCount: Long,
    @SerialName("points_count") val pointsCount: Long
)
