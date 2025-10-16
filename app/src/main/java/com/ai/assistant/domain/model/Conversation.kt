package com.ai.assistant.domain.model

import kotlinx.serialization.Serializable

/**
 * Domain model representing a conversation with the AI assistant.
 *
 * This is the clean architecture domain layer representation,
 * separate from Room entities and API DTOs.
 */
@Serializable
data class Conversation(
    val id: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val messageCount: Int = 0,
    val metadata: ConversationMetadata = ConversationMetadata()
)

@Serializable
data class ConversationMetadata(
    val tags: List<String> = emptyList(),
    val summary: String? = null,
    val model: String = "gpt-5",
    val temperature: Float = 0.7f,
    val totalTokens: Int = 0
)
