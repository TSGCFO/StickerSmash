package com.ai.assistant.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ai.assistant.domain.model.Conversation
import com.ai.assistant.domain.model.ConversationMetadata
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Room entity for storing conversations in local database.
 *
 * Episodic Memory: Each conversation is an episode in the user's interaction history.
 */
@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val createdAt: Long,
    val updatedAt: Long,
    val messageCount: Int = 0,
    val metadataJson: String // JSON-serialized ConversationMetadata
) {
    /**
     * Convert Room entity to domain model.
     */
    fun toDomainModel(): Conversation {
        val metadata = try {
            Json.decodeFromString<ConversationMetadata>(metadataJson)
        } catch (e: Exception) {
            ConversationMetadata()
        }

        return Conversation(
            id = id,
            title = title,
            createdAt = createdAt,
            updatedAt = updatedAt,
            messageCount = messageCount,
            metadata = metadata
        )
    }

    companion object {
        /**
         * Convert domain model to Room entity.
         */
        fun fromDomainModel(conversation: Conversation): ConversationEntity {
            return ConversationEntity(
                id = conversation.id,
                title = conversation.title,
                createdAt = conversation.createdAt,
                updatedAt = conversation.updatedAt,
                messageCount = conversation.messageCount,
                metadataJson = Json.encodeToString(conversation.metadata)
            )
        }
    }
}
