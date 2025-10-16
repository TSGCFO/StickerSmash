package com.ai.assistant.data.repository

import com.ai.assistant.data.local.dao.ConversationDao
import com.ai.assistant.data.local.entity.ConversationEntity
import com.ai.assistant.domain.model.Conversation
import com.ai.assistant.domain.model.ConversationMetadata
import com.ai.assistant.domain.repository.ConversationRepository
import com.ai.assistant.util.Result
import com.ai.assistant.util.resultOf
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of ConversationRepository.
 *
 * Single source of truth: Room database (offline-first).
 */
@Singleton
class ConversationRepositoryImpl @Inject constructor(
    private val conversationDao: ConversationDao
) : ConversationRepository {

    override fun getAllConversations(): Flow<List<Conversation>> {
        return conversationDao.getAllConversations()
            .map { entities -> entities.map { it.toDomainModel() } }
    }

    override suspend fun getConversationById(conversationId: String): Result<Conversation?> = resultOf {
        conversationDao.getConversationById(conversationId)?.toDomainModel()
    }

    override fun getConversationFlow(conversationId: String): Flow<Conversation?> {
        return conversationDao.getConversationByIdFlow(conversationId)
            .map { it?.toDomainModel() }
    }

    override fun searchConversations(query: String): Flow<List<Conversation>> {
        return conversationDao.searchConversations(query)
            .map { entities -> entities.map { it.toDomainModel() } }
    }

    override suspend fun createConversation(title: String): Result<Conversation> = resultOf {
        val now = System.currentTimeMillis()
        val conversation = Conversation(
            id = UUID.randomUUID().toString(),
            title = title,
            createdAt = now,
            updatedAt = now,
            messageCount = 0,
            metadata = ConversationMetadata()
        )

        val entity = ConversationEntity.fromDomainModel(conversation)
        conversationDao.insertConversation(entity)

        conversation
    }

    override suspend fun updateConversation(conversation: Conversation): Result<Unit> = resultOf {
        val entity = ConversationEntity.fromDomainModel(conversation)
        conversationDao.updateConversation(entity)
    }

    override suspend fun deleteConversation(conversationId: String): Result<Unit> = resultOf {
        conversationDao.deleteConversationById(conversationId)
    }

    override suspend fun getConversationCount(): Result<Int> = resultOf {
        conversationDao.getConversationCount()
    }
}
