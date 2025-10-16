package com.ai.assistant.data.remote.openai.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTOs for OpenAI Responses API.
 *
 * The Responses API is OpenAI's modern stateful API that replaces chat completions.
 * It supports GPT-5 models with extended context (400k tokens), streaming,
 * tool calling (including MCP), and advanced reasoning modes.
 */

/**
 * Request to create a response via Responses API.
 *
 * ✅ FIXED: Updated to match official API specification (October 2025)
 */
@Serializable
data class ResponsesApiRequest(
    val model: String, // e.g., "gpt-4.1", "gpt-5", "o3-mini"
    val input: String, // User's message (can also be array for multi-turn)
    @SerialName("modalities") val modalities: List<String>? = null, // ["text", "audio", "image"]
    val temperature: Float? = null, // 0-2, default 1
    @SerialName("max_output_tokens") val maxTokens: Int? = null, // ✅ FIXED: was max_tokens
    @SerialName("top_p") val topP: Float? = null,
    val text: TextConfig? = null, // ✅ ADDED: Nested text configuration with verbosity
    val reasoning: ReasoningRequest? = null, // ✅ FIXED: Use reasoning object for gpt-5/o-series
    val instructions: String? = null, // ✅ FIXED: was systemInstruction
    val tools: List<Tool>? = null, // MCP tools
    val stream: Boolean? = false,
    @SerialName("previous_response_id") val previousResponseId: String? = null,
    val metadata: Map<String, String>? = null,
    val store: Boolean? = null, // Store response for retrieval
    val include: List<String>? = null // Additional data to include in response
)

/**
 * Reasoning configuration for gpt-5 and o-series models.
 */
@Serializable
data class ReasoningRequest(
    val effort: String, // "minimal", "medium", "high"
    val summary: String? = null // "auto" or null
)

/**
 * Text output configuration.
 */
@Serializable
data class TextConfig(
    val format: TextFormat,
    val verbosity: String? = null  // "low", "medium", "high"
)

/**
 * Text format specification.
 *
 * ✅ CRITICAL FIX: Removed default value to ensure serialization includes the field
 */
@Serializable
data class TextFormat(
    val type: String  // "text" or "json_object" - NO DEFAULT to force serialization
)

/**
 * Tool definition for MCP integration.
 */
@Serializable
data class Tool(
    val type: String, // "function", "code_interpreter", "mcp"
    val function: FunctionDefinition? = null,
    @SerialName("mcp_server") val mcpServer: McpServerDefinition? = null
)

@Serializable
data class FunctionDefinition(
    val name: String,
    val description: String,
    val parameters: kotlinx.serialization.json.JsonObject
)

@Serializable
data class McpServerDefinition(
    val uri: String,
    val tools: List<String>? = null // Specific tools to expose, or null for all
)

/**
 * Response from Responses API (non-streaming).
 *
 * Official API format (October 2025)
 */
@Serializable
data class ResponsesApiResponse(
    val id: String,
    @SerialName("object") val objectType: String = "response",
    @SerialName("created_at") val createdAt: Long,
    val model: String,
    val status: String, // "completed", "in_progress", "failed", "incomplete"
    val output: List<OutputItem>, // ✅ FIXED: Array of output items
    val usage: Usage,
    val error: ApiError? = null,
    @SerialName("previous_response_id") val previousResponseId: String? = null,
    val metadata: Map<String, String>? = null,
    val reasoning: ReasoningInfo? = null
)

/**
 * Output item in response.
 */
@Serializable
data class OutputItem(
    val type: String, // "message"
    val id: String,
    val status: String? = null,
    val role: String, // "assistant"
    val content: List<ContentPart>
)

/**
 * Content part within output item.
 */
@Serializable
data class ContentPart(
    val type: String, // "output_text", "reasoning_text", etc.
    val text: String,
    val annotations: List<kotlinx.serialization.json.JsonElement>? = null
)

/**
 * Reasoning information for gpt-5 and o-series models.
 */
@Serializable
data class ReasoningInfo(
    val effort: String? = null, // "minimal", "medium", "high"
    val summary: String? = null
)

/**
 * Server-Sent Event from streaming Responses API.
 *
 * Official SSE format (October 2025):
 * event: output_text.delta
 * data: {"type":"output_text.delta","delta":"text chunk","sequence_number":5}
 *
 * ✅ CRITICAL FIX: delta can be STRING or OBJECT depending on event type!
 */
@Serializable
data class SseEvent(
    val type: String, // Event type (e.g., "output_text.delta", "response.completed")
    val delta: String? = null, // ✅ FIXED: delta is a STRING (not object) in most events
    val text: String? = null, // For .done events (complete text)
    @SerialName("item_id") val itemId: String? = null,
    @SerialName("output_index") val outputIndex: Int? = null,
    @SerialName("content_index") val contentIndex: Int? = null,
    @SerialName("summary_index") val summaryIndex: Int? = null,
    @SerialName("sequence_number") val sequenceNumber: Int? = null,
    val logprobs: List<kotlinx.serialization.json.JsonElement>? = null,
    val obfuscation: String? = null,
    val response: kotlinx.serialization.json.JsonElement? = null, // ✅ Use JsonElement for flexible parsing
    val error: ApiError? = null
)

/**
 * Tool call from AI (MCP function invocation).
 */
@Serializable
data class ToolCall(
    val id: String,
    val type: String, // "function", "mcp"
    val function: FunctionCall
)

@Serializable
data class FunctionCall(
    val name: String,
    val arguments: String // JSON string
)

/**
 * Token usage statistics.
 * ✅ FIXED: Updated field names to match official API (input_tokens, output_tokens)
 */
@Serializable
data class Usage(
    @SerialName("input_tokens") val inputTokens: Int, // ✅ FIXED: was "prompt_tokens"
    @SerialName("output_tokens") val outputTokens: Int, // ✅ FIXED: was "completion_tokens"
    @SerialName("total_tokens") val totalTokens: Int,
    @SerialName("input_tokens_details") val inputTokensDetails: TokenDetails? = null,
    @SerialName("output_tokens_details") val outputTokensDetails: TokenDetails? = null
)

/**
 * Detailed token breakdown.
 */
@Serializable
data class TokenDetails(
    @SerialName("cached_tokens") val cachedTokens: Int? = null,
    @SerialName("reasoning_tokens") val reasoningTokens: Int? = null
)

/**
 * Error response from OpenAI API.
 */
@Serializable
data class ApiError(
    val error: ErrorDetail
)

@Serializable
data class ErrorDetail(
    val message: String,
    val type: String,
    val code: String? = null
)
