package com.ai.assistant.domain.model

import kotlinx.serialization.Serializable

/**
 * Domain model representing a single message in a conversation.
 *
 * Supports text, voice, and multimodal content (images/documents).
 */
@Serializable
data class Message(
    val id: String,
    val conversationId: String,
    val role: MessageRole,
    val content: String,
    val timestamp: Long,
    val tokenCount: Int = 0,
    val attachments: List<Attachment> = emptyList(),
    val metadata: MessageMetadata = MessageMetadata()
)

@Serializable
enum class MessageRole {
    USER,
    ASSISTANT,
    SYSTEM,
    TOOL // For MCP tool responses
}

@Serializable
data class Attachment(
    val id: String,
    val type: AttachmentType,
    val uri: String,
    val mimeType: String,
    val size: Long,
    val description: String? = null
)

@Serializable
enum class AttachmentType {
    IMAGE,
    DOCUMENT,
    AUDIO,
    VIDEO
}

@Serializable
data class MessageMetadata(
    val isStreaming: Boolean = false,
    val streamingComplete: Boolean = true,
    val error: String? = null,
    val toolCalls: List<ToolCall> = emptyList(),
    val voiceTranscript: String? = null
)

@Serializable
data class ToolCall(
    val id: String,
    val name: String,
    val arguments: String,
    val result: String? = null
)
