package com.ai.assistant.domain.usecase.memory

import com.ai.assistant.domain.model.Conversation
import com.ai.assistant.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for retrieving conversation history.
 *
 * Episodic Memory: Access to all past conversations.
 */
class GetConversationHistoryUseCase @Inject constructor(
    private val conversationRepository: ConversationRepository
) {

    /**
     * Get all conversations ordered by most recent.
     */
    operator fun invoke(): Flow<List<Conversation>> {
        return conversationRepository.getAllConversations()
    }

    /**
     * Search conversations by query.
     */
    fun search(query: String): Flow<List<Conversation>> {
        return conversationRepository.searchConversations(query)
    }
}
