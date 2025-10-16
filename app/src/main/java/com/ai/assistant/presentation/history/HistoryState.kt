package com.ai.assistant.presentation.history

import com.ai.assistant.domain.model.Conversation

/**
 * MVI State for HistoryScreen.
 */
data class HistoryState(
    val conversations: List<Conversation> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * MVI Intents for HistoryScreen.
 */
sealed class HistoryIntent {
    data class SearchQueryChanged(val query: String) : HistoryIntent()
    data class DeleteConversation(val conversationId: String) : HistoryIntent()
    data class ExportConversation(val conversationId: String) : HistoryIntent()
    data object Refresh : HistoryIntent()
    data object ClearError : HistoryIntent()
}
