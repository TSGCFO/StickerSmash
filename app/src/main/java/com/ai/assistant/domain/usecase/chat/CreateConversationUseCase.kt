package com.ai.assistant.domain.usecase.chat

import com.ai.assistant.domain.model.Conversation
import com.ai.assistant.domain.repository.ConversationRepository
import com.ai.assistant.util.Result
import javax.inject.Inject

/**
 * Use case for creating a new conversation.
 */
class CreateConversationUseCase @Inject constructor(
    private val conversationRepository: ConversationRepository
) {

    /**
     * Create a new conversation with auto-generated or custom title.
     */
    suspend operator fun invoke(title: String? = null): Result<Conversation> {
        val conversationTitle = title ?: generateDefaultTitle()
        return conversationRepository.createConversation(conversationTitle)
    }

    private fun generateDefaultTitle(): String {
        val now = java.text.SimpleDateFormat(
            "MMM dd, yyyy 'at' HH:mm",
            java.util.Locale.getDefault()
        ).format(java.util.Date())

        return "Conversation - $now"
    }
}
