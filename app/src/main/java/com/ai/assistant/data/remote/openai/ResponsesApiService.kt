package com.ai.assistant.data.remote.openai

import com.ai.assistant.data.remote.openai.dto.ResponsesApiRequest
import com.ai.assistant.data.remote.openai.dto.ResponsesApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Streaming

/**
 * Retrofit service for OpenAI Responses API.
 *
 * The Responses API is a modern, stateful API supporting:
 * - GPT-5 models with 400k context window
 * - Streaming responses via Server-Sent Events (SSE)
 * - Tool calling including MCP integration
 * - Advanced reasoning modes
 * - Multi-modal inputs (text, images, audio)
 *
 * Documentation: https://platform.openai.com/docs/api-reference/responses
 */
interface ResponsesApiService {

    /**
     * Create a completion (non-streaming).
     *
     * Use for short responses where streaming is not needed.
     */
    @POST("responses")
    @Headers("Accept: application/json")
    suspend fun createResponse(
        @Body request: ResponsesApiRequest
    ): Response<ResponsesApiResponse>

    /**
     * Create a streaming completion via Server-Sent Events.
     *
     * Set request.stream = true
     *
     * The response body is a stream of SSE events, each containing a
     * ResponsesApiStreamChunk JSON object.
     *
     * Use OkHttp's EventSource or manual SSE parsing.
     */
    @Streaming
    @POST("responses")
    @Headers("Accept: text/event-stream")
    suspend fun createStreamingResponse(
        @Body request: ResponsesApiRequest
    ): Response<okhttp3.ResponseBody>
}
