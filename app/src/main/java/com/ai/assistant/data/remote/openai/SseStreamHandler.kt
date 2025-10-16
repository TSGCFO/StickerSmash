package com.ai.assistant.data.remote.openai

import com.ai.assistant.data.remote.openai.dto.SseEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Server-Sent Events (SSE) stream handler for OpenAI Responses API streaming.
 *
 * Parses SSE format:
 * ```
 * event: message
 * data: {"id":"...","delta":{"content":"Hello"}}
 *
 * event: message
 * data: {"id":"...","delta":{"content":" world"}}
 *
 * event: done
 * data: [DONE]
 * ```
 *
 * Emits parsed chunks as Flow for reactive consumption.
 */
class SseStreamHandler(
    private val json: Json
) {

    /**
     * Parse SSE stream from ResponseBody and emit events.
     *
     * ✅ FIXED: Updated to handle official SSE event format from OpenAI Responses API
     *
     * @param responseBody OkHttp ResponseBody from streaming endpoint
     * @return Flow of parsed SSE events
     */
    fun parseStream(responseBody: ResponseBody): Flow<SseEvent> = flow {
        responseBody.byteStream().use { inputStream ->
            val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))

            var eventType: String? = null
            var data: StringBuilder = StringBuilder()

            reader.useLines { lines ->
                for (line in lines) {
                    when {
                        // Event type line
                        line.startsWith("event:") -> {
                            eventType = line.removePrefix("event:").trim()
                        }

                        // Data line
                        line.startsWith("data:") -> {
                            val dataContent = line.removePrefix("data:").trim()

                            // Check for stream end
                            if (dataContent == "[DONE]") {
                                return@useLines
                            }

                            data.append(dataContent)
                        }

                        // Empty line = end of event
                        line.isBlank() && data.isNotEmpty() -> {
                            // Parse and emit event
                            try {
                                val event = json.decodeFromString<SseEvent>(data.toString())

                                // ✅ FIXED: Only emit output_text.delta events (actual response)
                                // Ignore reasoning events and metadata events
                                if (event.type == "response.output_text.delta" && event.delta != null) {
                                    emit(event)
                                } else if (event.type == "response.failed" || event.type.contains("error")) {
                                    emit(event)
                                }
                                // Silently ignore: response.created, response.in_progress,
                                // reasoning_summary_text.delta, response.completed, etc.
                            } catch (e: Exception) {
                                // Log parsing error but continue stream
                                println("Error parsing SSE event: ${e.message} - Data: ${data.toString()}")
                            }

                            // Reset for next event
                            eventType = null
                            data = StringBuilder()
                        }
                    }
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Parse SSE stream and collect into full response text.
     *
     * Useful for simpler use cases where you just want the complete text.
     */
    suspend fun collectStreamToText(responseBody: ResponseBody): String {
        val fullText = StringBuilder()

        parseStream(responseBody).collect { event ->
            event.delta?.let { fullText.append(it) } // ✅ FIXED: delta is String
        }

        return fullText.toString()
    }
}
