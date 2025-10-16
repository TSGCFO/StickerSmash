package com.ai.assistant.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.assistant.data.local.preferences.SecurePreferences
import com.ai.assistant.domain.model.GPT5Model
import com.ai.assistant.domain.model.ModelConfig
import com.ai.assistant.domain.model.ReasoningEffort
import com.ai.assistant.domain.model.Verbosity
import com.ai.assistant.domain.usecase.chat.CreateConversationUseCase
import com.ai.assistant.domain.usecase.chat.GetConversationUseCase
import com.ai.assistant.domain.usecase.chat.GetMessagesUseCase
import com.ai.assistant.domain.usecase.chat.SendMessageUseCase
import com.ai.assistant.util.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for ChatScreen using MVI pattern.
 *
 * State: ChatState (immutable UI state)
 * Intent: ChatIntent (user actions)
 * ViewState: Exposed as StateFlow for Compose
 */
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val sendMessageUseCase: SendMessageUseCase,
    private val getMessagesUseCase: GetMessagesUseCase,
    private val getConversationUseCase: GetConversationUseCase,
    private val createConversationUseCase: CreateConversationUseCase,
    private val securePreferences: SecurePreferences
) : ViewModel() {

    // MVI State
    private val _state = MutableStateFlow(ChatState())
    val state: StateFlow<ChatState> = _state.asStateFlow()

    // Current conversation ID
    private var currentConversationId: String? = null

    // Streaming job (to cancel if needed)
    private var streamingJob: Job? = null

    init {
        // Load model config from preferences
        loadModelConfig()
    }

    /**
     * Handle user intents.
     */
    fun handleIntent(intent: ChatIntent) {
        when (intent) {
            is ChatIntent.MessageChanged -> updateMessage(intent.message)
            ChatIntent.SendMessage -> sendMessage()
            ChatIntent.StartVoiceRecording -> startVoiceRecording()
            ChatIntent.StopVoiceRecording -> stopVoiceRecording()
            ChatIntent.ToggleAttachmentOptions -> toggleAttachmentOptions()
            is ChatIntent.AttachImage -> attachImage(intent.uri)
            is ChatIntent.AttachDocument -> attachDocument(intent.uri)
            ChatIntent.StopStreaming -> stopStreaming()
            ChatIntent.ClearError -> clearError()
            is ChatIntent.LoadConversation -> loadConversation(intent.conversationId)
        }
    }

    /**
     * Load or create conversation.
     */
    private fun loadConversation(conversationId: String?) {
        viewModelScope.launch {
            if (conversationId != null) {
                currentConversationId = conversationId

                // Load conversation details
                getConversationUseCase(conversationId).collect { conversation ->
                    _state.update { it.copy(conversation = conversation) }
                }

                // Load messages
                getMessagesUseCase(conversationId).collect { messages ->
                    _state.update { it.copy(messages = messages) }
                }
            } else {
                // Create new conversation
                when (val result = createConversationUseCase()) {
                    is Result.Success -> {
                        currentConversationId = result.data.id
                        _state.update { it.copy(conversation = result.data) }
                    }
                    is Result.Error -> {
                        _state.update { it.copy(error = result.message ?: "Failed to create conversation") }
                    }
                    Result.Loading -> {}
                }
            }
        }
    }

    private fun updateMessage(message: String) {
        _state.update { it.copy(currentMessage = message) }
    }

    private fun sendMessage() {
        val message = _state.value.currentMessage.trim()
        if (message.isEmpty()) return

        // Check API key
        if (!securePreferences.hasApiKey()) {
            _state.update { it.copy(error = "Please set your OpenAI API key in Settings") }
            return
        }

        // Create conversation if needed
        val convId = currentConversationId
        if (convId == null) {
            viewModelScope.launch {
                when (val result = createConversationUseCase()) {
                    is Result.Success -> {
                        currentConversationId = result.data.id
                        executeSendMessage(result.data.id, message)
                    }
                    is Result.Error -> {
                        _state.update { it.copy(error = result.message ?: "Failed to create conversation") }
                    }
                    Result.Loading -> {}
                }
            }
        } else {
            executeSendMessage(convId, message)
        }
    }

    private fun executeSendMessage(conversationId: String, message: String) {
        streamingJob?.cancel()

        _state.update {
            it.copy(
                currentMessage = "",
                isStreaming = true,
                streamingText = "",
                error = null
            )
        }

        streamingJob = viewModelScope.launch {
            sendMessageUseCase(
                conversationId = conversationId,
                userMessageText = message,
                config = _state.value.modelConfig
            ).collect { result ->
                when (result) {
                    is Result.Success -> {
                        _state.update {
                            it.copy(
                                streamingText = result.data.fullText,
                                isStreaming = !result.data.isComplete
                            )
                        }
                    }
                    is Result.Error -> {
                        _state.update {
                            it.copy(
                                isStreaming = false,
                                error = result.message ?: "An error occurred"
                            )
                        }
                    }
                    Result.Loading -> {
                        _state.update { it.copy(isLoading = true) }
                    }
                }
            }

            _state.update { it.copy(isLoading = false) }
        }
    }

    private fun stopStreaming() {
        streamingJob?.cancel()
        _state.update { it.copy(isStreaming = false) }
    }

    private fun startVoiceRecording() {
        // TODO: Implement voice recording
        _state.update { it.copy(isVoiceRecording = true) }
    }

    private fun stopVoiceRecording() {
        // TODO: Implement voice recording
        _state.update { it.copy(isVoiceRecording = false) }
    }

    private fun toggleAttachmentOptions() {
        _state.update { it.copy(showAttachmentOptions = !it.showAttachmentOptions) }
    }

    private fun attachImage(uri: String) {
        // TODO: Implement image attachment
        _state.update { it.copy(showAttachmentOptions = false) }
    }

    private fun attachDocument(uri: String) {
        // TODO: Implement document attachment
        _state.update { it.copy(showAttachmentOptions = false) }
    }

    private fun clearError() {
        _state.update { it.copy(error = null) }
    }

    private fun loadModelConfig() {
        val modelId = securePreferences.getPreferredModel()
        val temperature = securePreferences.getTemperature()
        val maxTokens = securePreferences.getMaxTokens()

        _state.update {
            it.copy(
                modelConfig = ModelConfig(
                    model = GPT5Model.fromString(modelId),
                    temperature = temperature,
                    maxTokens = maxTokens,
                    verbosity = Verbosity.MEDIUM,
                    reasoningEffort = ReasoningEffort.MEDIUM
                )
            )
        }
    }
}
