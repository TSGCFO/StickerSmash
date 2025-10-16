package com.ai.assistant.data.remote.vector

import com.ai.assistant.util.Result
import com.ai.assistant.util.resultOf
import kotlinx.serialization.json.JsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Client for interacting with Qdrant vector database.
 *
 * Semantic Memory Implementation:
 * - Stores message embeddings for similarity search
 * - Enables AI to recall relevant past conversations
 * - Uses cosine similarity for semantic matching
 *
 * Collection Schema:
 * - Vector: 1536-dimensional embedding from OpenAI
 * - Payload: { messageId, conversationId, timestamp, content_preview }
 */
@Singleton
class QdrantClient @Inject constructor(
    private val qdrantService: QdrantService
) {

    companion object {
        const val COLLECTION_NAME = "message_embeddings"
        const val EMBEDDING_DIMENSION = 1536 // text-embedding-3-small
    }

    /**
     * Initialize Qdrant by creating the collection if it doesn't exist.
     */
    suspend fun initialize(): Result<Unit> = resultOf {
        // Check if collection exists
        val existsResponse = qdrantService.getCollection(COLLECTION_NAME)

        if (!existsResponse.isSuccessful || existsResponse.code() == 404) {
            // Collection doesn't exist, create it
            val createRequest = CreateCollectionRequest(
                vectors = VectorParams(
                    size = EMBEDDING_DIMENSION,
                    distance = "Cosine"
                )
            )

            val createResponse = qdrantService.createCollection(
                collectionName = COLLECTION_NAME,
                request = createRequest
            )

            if (!createResponse.isSuccessful) {
                throw Exception("Failed to create Qdrant collection: ${createResponse.message()}")
            }
        }
    }

    /**
     * Store a message embedding in Qdrant.
     *
     * @param messageId Unique message ID
     * @param embedding Vector embedding (1536 dimensions)
     * @param metadata Additional metadata (conversationId, content, etc.)
     */
    suspend fun storeEmbedding(
        messageId: String,
        embedding: List<Float>,
        metadata: Map<String, String>
    ): Result<Unit> = resultOf {
        val payload = metadata.mapValues { (_, value) ->
            JsonPrimitive(value)
        }

        val point = PointStruct(
            id = messageId,
            vector = embedding,
            payload = payload
        )

        val response = qdrantService.upsertPoints(
            collectionName = COLLECTION_NAME,
            request = UpsertPointsRequest(points = listOf(point))
        )

        if (!response.isSuccessful) {
            throw Exception("Failed to store embedding: ${response.message()}")
        }
    }

    /**
     * Store multiple embeddings in batch.
     */
    suspend fun storeBatchEmbeddings(
        embeddings: List<Triple<String, List<Float>, Map<String, String>>>
    ): Result<Unit> = resultOf {
        val points = embeddings.map { (messageId, embedding, metadata) ->
            PointStruct(
                id = messageId,
                vector = embedding,
                payload = metadata.mapValues { (_, value) -> JsonPrimitive(value) }
            )
        }

        val response = qdrantService.upsertPoints(
            collectionName = COLLECTION_NAME,
            request = UpsertPointsRequest(points = points)
        )

        if (!response.isSuccessful) {
            throw Exception("Failed to store batch embeddings: ${response.message()}")
        }
    }

    /**
     * Search for similar messages using semantic similarity.
     *
     * @param queryEmbedding Query vector embedding
     * @param limit Number of results to return
     * @param conversationFilter Optional filter by conversation ID
     * @return List of similar message IDs with similarity scores
     */
    suspend fun searchSimilar(
        queryEmbedding: List<Float>,
        limit: Int = 5,
        conversationFilter: String? = null
    ): Result<List<SimilarMessage>> = resultOf {
        val filter = conversationFilter?.let {
            Filter(
                must = listOf(
                    Condition(
                        key = "conversationId",
                        match = Match(value = it)
                    )
                )
            )
        }

        val request = SearchRequest(
            vector = queryEmbedding,
            limit = limit,
            withPayload = true,
            withVector = false,
            filter = filter
        )

        val response = qdrantService.searchPoints(
            collectionName = COLLECTION_NAME,
            request = request
        )

        if (!response.isSuccessful) {
            throw Exception("Failed to search embeddings: ${response.message()}")
        }

        response.body()?.result?.map { scoredPoint ->
            SimilarMessage(
                messageId = scoredPoint.id,
                score = scoredPoint.score,
                conversationId = scoredPoint.payload?.get("conversationId")?.toString()?.removeSurrounding("\""),
                contentPreview = scoredPoint.payload?.get("content_preview")?.toString()?.removeSurrounding("\"")
            )
        } ?: emptyList()
    }

    /**
     * Delete embeddings by message IDs.
     */
    suspend fun deleteEmbeddings(messageIds: List<String>): Result<Unit> = resultOf {
        val response = qdrantService.deletePoints(
            collectionName = COLLECTION_NAME,
            request = DeletePointsRequest(points = messageIds)
        )

        if (!response.isSuccessful) {
            throw Exception("Failed to delete embeddings: ${response.message()}")
        }
    }

    /**
     * Get collection statistics.
     */
    suspend fun getStats(): Result<CollectionStats> = resultOf {
        val response = qdrantService.getCollection(COLLECTION_NAME)

        if (!response.isSuccessful) {
            throw Exception("Failed to get collection stats: ${response.message()}")
        }

        val details = response.body()?.result
            ?: throw Exception("Empty response from Qdrant")

        CollectionStats(
            totalPoints = details.pointsCount,
            vectorsCount = details.vectorsCount,
            indexedCount = details.indexedVectorsCount
        )
    }
}

/**
 * Result of semantic similarity search.
 */
data class SimilarMessage(
    val messageId: String,
    val score: Float, // 0.0 to 1.0 (cosine similarity)
    val conversationId: String?,
    val contentPreview: String?
)

/**
 * Collection statistics.
 */
data class CollectionStats(
    val totalPoints: Long,
    val vectorsCount: Long,
    val indexedCount: Long
)
