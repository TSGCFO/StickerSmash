package com.ai.assistant.domain.usecase.chat

import com.ai.assistant.domain.model.Message
import com.ai.assistant.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for retrieving messages from a conversation.
 */
class GetMessagesUseCase @Inject constructor(
    private val messageRepository: MessageRepository
) {

    /**
     * Get all messages for a conversation as reactive Flow.
     */
    operator fun invoke(conversationId: String): Flow<List<Message>> {
        return messageRepository.getMessagesForConversation(conversationId)
    }
}
