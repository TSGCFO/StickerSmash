package com.ai.assistant.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.assistant.domain.repository.ConversationRepository
import com.ai.assistant.domain.usecase.memory.GetConversationHistoryUseCase
import com.ai.assistant.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for HistoryScreen using MVI pattern.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getConversationHistoryUseCase: GetConversationHistoryUseCase,
    private val conversationRepository: ConversationRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HistoryState())
    val state: StateFlow<HistoryState> = _state.asStateFlow()

    init {
        loadConversations()
    }

    fun handleIntent(intent: HistoryIntent) {
        when (intent) {
            is HistoryIntent.SearchQueryChanged -> searchConversations(intent.query)
            is HistoryIntent.DeleteConversation -> deleteConversation(intent.conversationId)
            is HistoryIntent.ExportConversation -> exportConversation(intent.conversationId)
            HistoryIntent.Refresh -> loadConversations()
            HistoryIntent.ClearError -> clearError()
        }
    }

    private fun loadConversations() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            getConversationHistoryUseCase().collect { conversations ->
                _state.update {
                    it.copy(
                        conversations = conversations,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun searchConversations(query: String) {
        _state.update { it.copy(searchQuery = query) }

        if (query.isBlank()) {
            loadConversations()
            return
        }

        viewModelScope.launch {
            getConversationHistoryUseCase.search(query).collect { conversations ->
                _state.update { it.copy(conversations = conversations) }
            }
        }
    }

    private fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            when (val result = conversationRepository.deleteConversation(conversationId)) {
                is Result.Success -> {
                    // Conversation will be automatically removed from list via Flow
                }
                is Result.Error -> {
                    _state.update {
                        it.copy(error = result.message ?: "Failed to delete conversation")
                    }
                }
                Result.Loading -> {}
            }
        }
    }

    private fun exportConversation(conversationId: String) {
        // TODO: Implement export functionality
        _state.update { it.copy(error = "Export feature coming soon") }
    }

    private fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
