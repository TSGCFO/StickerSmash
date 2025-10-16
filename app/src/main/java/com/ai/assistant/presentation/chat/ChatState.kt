package com.ai.assistant.presentation.chat

import com.ai.assistant.domain.model.Conversation
import com.ai.assistant.domain.model.Message
import com.ai.assistant.domain.model.ModelConfig

/**
 * MVI State for ChatScreen.
 *
 * Immutable data class containing all UI state.
 * ViewModels emit new state instances, Compose recomposes automatically.
 */
data class ChatState(
    val conversation: Conversation? = null,
    val messages: List<Message> = emptyList(),
    val currentMessage: String = "",
    val isLoading: Boolean = false,
    val isStreaming: Boolean = false,
    val streamingText: String = "",
    val error: String? = null,
    val modelConfig: ModelConfig = ModelConfig(),
    val isVoiceRecording: Boolean = false,
    val showAttachmentOptions: Boolean = false
)

/**
 * MVI Intents (user actions) for ChatScreen.
 *
 * Sealed class ensures all possible actions are handled.
 */
sealed class ChatIntent {
    data class MessageChanged(val message: String) : ChatIntent()
    data object SendMessage : ChatIntent()
    data object StartVoiceRecording : ChatIntent()
    data object StopVoiceRecording : ChatIntent()
    data object ToggleAttachmentOptions : ChatIntent()
    data class AttachImage(val uri: String) : ChatIntent()
    data class AttachDocument(val uri: String) : ChatIntent()
    data object StopStreaming : ChatIntent()
    data object ClearError : ChatIntent()
    data class LoadConversation(val conversationId: String?) : ChatIntent()
}
