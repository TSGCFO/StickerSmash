package com.ai.assistant.data.remote.vector

import retrofit2.Response
import retrofit2.http.*

/**
 * Retrofit service for Qdrant vector database REST API.
 *
 * Semantic Memory: Stores embeddings of all messages for similarity search.
 * Enables the AI to recall relevant information from past conversations.
 */
interface QdrantService {

    /**
     * Create a new collection for storing vectors.
     */
    @PUT("collections/{collection_name}")
    suspend fun createCollection(
        @Path("collection_name") collectionName: String,
        @Body request: CreateCollectionRequest
    ): Response<kotlinx.serialization.json.JsonObject>

    /**
     * Get collection info.
     */
    @GET("collections/{collection_name}")
    suspend fun getCollection(
        @Path("collection_name") collectionName: String
    ): Response<CollectionInfo>

    /**
     * Delete a collection.
     */
    @DELETE("collections/{collection_name}")
    suspend fun deleteCollection(
        @Path("collection_name") collectionName: String
    ): Response<kotlinx.serialization.json.JsonObject>

    /**
     * Upsert (insert/update) points in a collection.
     */
    @PUT("collections/{collection_name}/points")
    suspend fun upsertPoints(
        @Path("collection_name") collectionName: String,
        @Body request: UpsertPointsRequest
    ): Response<kotlinx.serialization.json.JsonObject>

    /**
     * Search for similar vectors.
     */
    @POST("collections/{collection_name}/points/search")
    suspend fun searchPoints(
        @Path("collection_name") collectionName: String,
        @Body request: SearchRequest
    ): Response<SearchResponse>

    /**
     * Delete points by IDs.
     */
    @POST("collections/{collection_name}/points/delete")
    suspend fun deletePoints(
        @Path("collection_name") collectionName: String,
        @Body request: DeletePointsRequest
    ): Response<kotlinx.serialization.json.JsonObject>
}

@kotlinx.serialization.Serializable
data class DeletePointsRequest(
    val points: List<String>
)
