package com.ai.assistant.domain.usecase.chat

import com.ai.assistant.domain.model.Conversation
import com.ai.assistant.domain.repository.ConversationRepository
import com.ai.assistant.util.Result
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for retrieving a conversation.
 */
class GetConversationUseCase @Inject constructor(
    private val conversationRepository: ConversationRepository
) {

    /**
     * Get conversation as reactive Flow.
     */
    operator fun invoke(conversationId: String): Flow<Conversation?> {
        return conversationRepository.getConversationFlow(conversationId)
    }

    /**
     * Get conversation once.
     */
    suspend fun getOnce(conversationId: String): Result<Conversation?> {
        return conversationRepository.getConversationById(conversationId)
    }
}
