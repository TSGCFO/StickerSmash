package com.ai.assistant.data.repository

import com.ai.assistant.data.local.dao.ConversationDao
import com.ai.assistant.data.local.dao.MessageDao
import com.ai.assistant.data.local.entity.MessageEntity
import com.ai.assistant.domain.model.Message
import com.ai.assistant.domain.repository.MessageRepository
import com.ai.assistant.util.Result
import com.ai.assistant.util.resultOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of MessageRepository.
 *
 * Manages messages in Room database with automatic conversation updates.
 */
@Singleton
class MessageRepositoryImpl @Inject constructor(
    private val messageDao: MessageDao,
    private val conversationDao: ConversationDao
) : MessageRepository {

    override fun getMessagesForConversation(conversationId: String): Flow<List<Message>> {
        return messageDao.getMessagesForConversation(conversationId)
            .map { entities -> entities.map { it.toDomainModel() } }
    }

    override suspend fun getMessageById(messageId: String): Result<Message?> = resultOf {
        messageDao.getMessageById(messageId)?.toDomainModel()
    }

    override suspend fun getLastMessages(conversationId: String, limit: Int): Result<List<Message>> = resultOf {
        messageDao.getLastNMessages(conversationId, limit)
            .reversed() // DAO returns DESC, we want chronological
            .map { it.toDomainModel() }
    }

    override fun searchMessages(conversationId: String, query: String): Flow<List<Message>> {
        return messageDao.searchMessagesInConversation(conversationId, query)
            .map { entities -> entities.map { it.toDomainModel() } }
    }

    override suspend fun addMessage(message: Message): Result<Unit> = resultOf {
        val entity = MessageEntity.fromDomainModel(message)
        messageDao.insertMessage(entity)

        // Update conversation's message count and timestamp
        val messageCount = messageDao.getMessageCount(message.conversationId)
        conversationDao.updateMessageCount(
            conversationId = message.conversationId,
            count = messageCount,
            updatedAt = message.timestamp
        )
    }

    override suspend fun updateMessage(message: Message): Result<Unit> = resultOf {
        val entity = MessageEntity.fromDomainModel(message)
        messageDao.updateMessage(entity)
    }

    override suspend fun deleteMessage(messageId: String): Result<Unit> = resultOf {
        val message = messageDao.getMessageById(messageId)
        if (message != null) {
            messageDao.deleteMessage(message)

            // Update conversation's message count
            val messageCount = messageDao.getMessageCount(message.conversationId)
            conversationDao.updateMessageCount(
                conversationId = message.conversationId,
                count = messageCount,
                updatedAt = System.currentTimeMillis()
            )
        }
    }

    override suspend fun getMessagesWithoutEmbeddings(): Result<List<Message>> = resultOf {
        messageDao.getMessagesWithoutEmbeddings().map { it.toDomainModel() }
    }

    override suspend fun getMessageCount(conversationId: String): Result<Int> = resultOf {
        messageDao.getMessageCount(conversationId)
    }

    override suspend fun getTotalTokens(conversationId: String): Result<Int> = resultOf {
        messageDao.getTotalTokenCount(conversationId) ?: 0
    }
}
