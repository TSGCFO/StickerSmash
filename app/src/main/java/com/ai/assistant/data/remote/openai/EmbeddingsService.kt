package com.ai.assistant.data.remote.openai

import com.ai.assistant.data.remote.openai.dto.EmbeddingsRequest
import com.ai.assistant.data.remote.openai.dto.EmbeddingsResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit service for OpenAI Embeddings API.
 *
 * Generates vector embeddings for semantic memory.
 */
interface EmbeddingsService {

    /**
     * Generate embeddings for text inputs.
     *
     * @param request Embedding request with input texts
     * @return Response with embedding vectors
     */
    @POST("embeddings")
    suspend fun createEmbeddings(
        @Body request: EmbeddingsRequest
    ): Response<EmbeddingsResponse>
}
