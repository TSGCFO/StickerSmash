package com.ai.assistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for caching full conversation context.
 *
 * Working Memory: Stores the complete context (all messages) for active conversations
 * to avoid reconstructing from individual messages on every API call.
 *
 * This cache is invalidated when:
 * - A new message is added
 * - User modifies settings (e.g., context length)
 * - Cache exceeds max age (e.g., 30 minutes)
 */
@Entity(tableName = "context_cache")
data class ContextCacheEntity(
    @PrimaryKey
    val conversationId: String,
    val fullContextJson: String, // JSON array of all messages formatted for API
    val lastUpdated: Long,
    val messageCount: Int,
    val tokenCount: Int
)
