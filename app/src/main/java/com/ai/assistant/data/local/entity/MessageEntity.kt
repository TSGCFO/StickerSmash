package com.ai.assistant.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ai.assistant.domain.model.Attachment
import com.ai.assistant.domain.model.Message
import com.ai.assistant.domain.model.MessageMetadata
import com.ai.assistant.domain.model.MessageRole
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Room entity for storing messages in local database.
 *
 * Foreign key relationship with ConversationEntity for data integrity.
 * Indexed on conversationId for fast queries.
 */
@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["conversationId"]),
        Index(value = ["timestamp"])
    ]
)
data class MessageEntity(
    @PrimaryKey
    val id: String,
    val conversationId: String,
    val role: String, // Stored as string for Room compatibility
    val content: String,
    val timestamp: Long,
    val tokenCount: Int = 0,
    val attachmentsJson: String, // JSON-serialized List<Attachment>
    val metadataJson: String, // JSON-serialized MessageMetadata
    val embeddingId: String? = null // Reference to vector in Qdrant
) {
    /**
     * Convert Room entity to domain model.
     */
    fun toDomainModel(): Message {
        val role = try {
            MessageRole.valueOf(this.role)
        } catch (e: Exception) {
            MessageRole.USER
        }

        val attachments = try {
            Json.decodeFromString<List<Attachment>>(attachmentsJson)
        } catch (e: Exception) {
            emptyList()
        }

        val metadata = try {
            Json.decodeFromString<MessageMetadata>(metadataJson)
        } catch (e: Exception) {
            MessageMetadata()
        }

        return Message(
            id = id,
            conversationId = conversationId,
            role = role,
            content = content,
            timestamp = timestamp,
            tokenCount = tokenCount,
            attachments = attachments,
            metadata = metadata
        )
    }

    companion object {
        /**
         * Convert domain model to Room entity.
         */
        fun fromDomainModel(message: Message, embeddingId: String? = null): MessageEntity {
            return MessageEntity(
                id = message.id,
                conversationId = message.conversationId,
                role = message.role.name,
                content = message.content,
                timestamp = message.timestamp,
                tokenCount = message.tokenCount,
                attachmentsJson = Json.encodeToString(message.attachments),
                metadataJson = Json.encodeToString(message.metadata),
                embeddingId = embeddingId
            )
        }
    }
}
