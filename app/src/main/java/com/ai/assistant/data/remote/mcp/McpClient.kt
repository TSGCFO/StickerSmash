package com.ai.assistant.data.remote.mcp

import com.ai.assistant.util.Result
import com.ai.assistant.util.resultOf
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Client for interacting with Model Context Protocol (MCP) servers.
 *
 * MCP Integration Strategy:
 * - Discover tools from pre-configured MCP servers
 * - GPT-5 requests tool execution via Responses API
 * - Execute tool via MCP server
 * - Return result to GPT-5 for continued conversation
 *
 * Supported MCP Servers:
 * - Filesystem: Read/write files, search documents
 * - Calendar: Google Calendar integration
 * - Email: Gmail integration
 * - Browser: Web automation with Playwright
 * - Code: Execute Python/Node.js scripts
 * - Database: Query databases
 *
 * Transport Modes:
 * - stdio: Launch process, communicate via stdin/stdout
 * - SSE: HTTP Server-Sent Events for remote servers
 */
@Singleton
class McpClient @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {

    private val configuredServers = mutableMapOf<String, McpServerConfig>()
    private val serverManifests = mutableMapOf<String, McpServerManifest>()

    /**
     * Register an MCP server for use.
     */
    suspend fun registerServer(config: McpServerConfig): Result<Unit> = resultOf {
        configuredServers[config.name] = config

        // Discover tools from server
        when (config.transport) {
            is McpTransport.SSE -> {
                discoverToolsSSE(config.name, config.transport.url)
            }
            is McpTransport.Stdio -> {
                discoverToolsStdio(config.name, config.transport)
            }
        }
    }

    /**
     * Get all available tools from all registered servers.
     */
    fun getAllTools(): List<McpTool> {
        return serverManifests.values.flatMap { it.tools }
    }

    /**
     * Get tools from a specific server.
     */
    fun getToolsFromServer(serverName: String): List<McpTool>? {
        return serverManifests[serverName]?.tools
    }

    /**
     * Execute a tool on an MCP server.
     *
     * @param toolName Name of the tool to execute
     * @param arguments Tool arguments as JSON object
     * @return Tool execution result
     */
    suspend fun executeTool(
        toolName: String,
        arguments: kotlinx.serialization.json.JsonObject
    ): Result<McpToolCallResponse> = resultOf {
        // Find which server has this tool
        val serverEntry = serverManifests.entries.find { (_, manifest) ->
            manifest.tools.any { it.name == toolName }
        } ?: throw IllegalArgumentException("Tool not found: $toolName")

        val serverName = serverEntry.key
        val config = configuredServers[serverName]
            ?: throw IllegalStateException("Server not configured: $serverName")

        // Execute based on transport
        when (val transport = config.transport) {
            is McpTransport.SSE -> {
                executeToolSSE(transport.url, toolName, arguments)
            }
            is McpTransport.Stdio -> {
                executeToolStdio(transport, toolName, arguments)
            }
        }
    }

    /**
     * Discover tools from SSE-based MCP server.
     */
    private suspend fun discoverToolsSSE(serverName: String, url: String) {
        val response: HttpResponse = httpClient.get("$url/manifest")
        val manifestJson = response.bodyAsText()
        val manifest = json.decodeFromString<McpServerManifest>(manifestJson)

        serverManifests[serverName] = manifest
    }

    /**
     * Execute tool on SSE-based MCP server.
     */
    private suspend fun executeToolSSE(
        url: String,
        toolName: String,
        arguments: kotlinx.serialization.json.JsonObject
    ): McpToolCallResponse {
        val request = McpToolCallRequest(name = toolName, arguments = arguments)
        val requestJson = json.encodeToString(McpToolCallRequest.serializer(), request)

        val response: HttpResponse = httpClient.post("$url/tools/$toolName") {
            setBody(requestJson)
            header("Content-Type", "application/json")
        }

        val responseJson = response.bodyAsText()
        return json.decodeFromString(responseJson)
    }

    /**
     * Discover tools from stdio-based MCP server.
     * (Simplified - full implementation requires process management)
     */
    private suspend fun discoverToolsStdio(
        serverName: String,
        transport: McpTransport.Stdio
    ) {
        // TODO: Launch process, communicate via stdin/stdout
        // For Android, this is complex and may require:
        // - Termux or similar terminal emulator
        // - Pre-packaged Node.js/Python runtimes
        // - Or use SSE servers exclusively

        // Placeholder manifest
        serverManifests[serverName] = McpServerManifest(
            name = serverName,
            version = "1.0.0",
            tools = emptyList()
        )
    }

    /**
     * Execute tool on stdio-based MCP server.
     */
    private suspend fun executeToolStdio(
        transport: McpTransport.Stdio,
        toolName: String,
        arguments: kotlinx.serialization.json.JsonObject
    ): McpToolCallResponse {
        // TODO: Implement stdio communication
        // Placeholder response
        return McpToolCallResponse(
            content = listOf(
                McpContent(
                    type = "text",
                    text = "Stdio MCP not yet implemented on Android"
                )
            ),
            isError = true
        )
    }

    /**
     * Unregister an MCP server.
     */
    fun unregisterServer(serverName: String) {
        configuredServers.remove(serverName)
        serverManifests.remove(serverName)
    }

    /**
     * Clear all registered servers.
     */
    fun clearAllServers() {
        configuredServers.clear()
        serverManifests.clear()
    }
}
