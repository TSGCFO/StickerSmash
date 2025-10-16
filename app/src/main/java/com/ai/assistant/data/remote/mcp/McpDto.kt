package com.ai.assistant.data.remote.mcp

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTOs for Model Context Protocol (MCP).
 *
 * MCP enables AI to interact with external tools and services:
 * - File system operations
 * - Calendar integration
 * - Email sending
 * - Web browsing
 * - Code execution
 * - Database queries
 */

/**
 * MCP Server manifest (tools/resources exposed by server).
 */
@Serializable
data class McpServerManifest(
    val name: String,
    val version: String,
    val description: String? = null,
    val tools: List<McpTool> = emptyList(),
    val resources: List<McpResource> = emptyList()
)

/**
 * MCP Tool definition.
 */
@Serializable
data class McpTool(
    val name: String,
    val description: String,
    val inputSchema: kotlinx.serialization.json.JsonObject,
    val outputSchema: kotlinx.serialization.json.JsonObject? = null
)

/**
 * MCP Resource definition.
 */
@Serializable
data class McpResource(
    val uri: String,
    val name: String,
    val description: String? = null,
    val mimeType: String? = null
)

/**
 * MCP Tool call request.
 */
@Serializable
data class McpToolCallRequest(
    val name: String,
    val arguments: kotlinx.serialization.json.JsonObject
)

/**
 * MCP Tool call response.
 */
@Serializable
data class McpToolCallResponse(
    val content: List<McpContent>,
    val isError: Boolean = false
)

@Serializable
data class McpContent(
    val type: String, // "text", "image", "resource"
    val text: String? = null,
    val data: String? = null, // Base64-encoded for images
    @SerialName("mimeType") val mimeType: String? = null
)

/**
 * MCP Server connection configuration.
 */
@Serializable
data class McpServerConfig(
    val name: String,
    val transport: McpTransport,
    val enabled: Boolean = true
)

@Serializable
sealed class McpTransport {
    @Serializable
    @SerialName("stdio")
    data class Stdio(
        val command: String,
        val args: List<String> = emptyList(),
        @SerialName("env") val environment: Map<String, String> = emptyMap()
    ) : McpTransport()

    @Serializable
    @SerialName("sse")
    data class SSE(
        val url: String,
        val headers: Map<String, String> = emptyMap()
    ) : McpTransport()
}
