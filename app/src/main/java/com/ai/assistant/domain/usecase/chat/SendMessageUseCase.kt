package com.ai.assistant.domain.usecase.chat

import com.ai.assistant.domain.model.Message
import com.ai.assistant.domain.model.MessageRole
import com.ai.assistant.domain.model.ModelConfig
import com.ai.assistant.domain.repository.ChatRepository
import com.ai.assistant.domain.repository.MessageRepository
import com.ai.assistant.util.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.onEach
import java.util.UUID
import javax.inject.Inject

/**
 * Use case for sending a message to the AI assistant with streaming response.
 *
 * This orchestrates the entire chat flow:
 * 1. Save user message to database
 * 2. Call Responses API with context
 * 3. Stream AI response back
 * 4. Save complete AI response to database
 * 5. Trigger background embedding generation
 */
class SendMessageUseCase @Inject constructor(
    private val chatRepository: ChatRepository,
    private val messageRepository: MessageRepository
) {

    /**
     * Execute the use case with streaming response.
     *
     * @param conversationId Current conversation ID
     * @param userMessageText User's message text
     * @param config Model configuration
     * @return Flow of streaming response chunks
     */
    operator fun invoke(
        conversationId: String,
        userMessageText: String,
        config: ModelConfig
    ): Flow<Result<StreamingChatResult>> {
        val userMessage = Message(
            id = UUID.randomUUID().toString(),
            conversationId = conversationId,
            role = MessageRole.USER,
            content = userMessageText,
            timestamp = System.currentTimeMillis()
        )

        val assistantMessageId = UUID.randomUUID().toString()
        val assistantMessageBuilder = StringBuilder()

        return chatRepository.sendMessageStreaming(
            conversationId = conversationId,
            userMessage = userMessageText,
            config = config
        ).onEach { result ->
            when (result) {
                is Result.Success -> {
                    // Accumulate response chunks
                    assistantMessageBuilder.append(result.data)
                }
                is Result.Error -> {
                    // Handle error
                }
                Result.Loading -> {
                    // Save user message when starting
                    messageRepository.addMessage(userMessage)
                }
            }
        }.let { flow ->
            kotlinx.coroutines.flow.flow {
                val chunks = mutableListOf<String>()

                flow.collect { result ->
                    when (result) {
                        is Result.Success -> {
                            chunks.add(result.data)
                            emit(Result.Success(
                                StreamingChatResult(
                                    chunk = result.data,
                                    fullText = chunks.joinToString(""),
                                    isComplete = false,
                                    userMessageId = userMessage.id,
                                    assistantMessageId = assistantMessageId
                                )
                            ))
                        }
                        is Result.Error -> {
                            emit(Result.Error(result.exception, result.message))
                        }
                        Result.Loading -> {
                            emit(Result.Loading)
                        }
                    }
                }

                // Stream complete - save assistant message
                if (chunks.isNotEmpty()) {
                    val assistantMessage = Message(
                        id = assistantMessageId,
                        conversationId = conversationId,
                        role = MessageRole.ASSISTANT,
                        content = chunks.joinToString(""),
                        timestamp = System.currentTimeMillis(),
                        tokenCount = estimateTokens(chunks.joinToString(""))
                    )

                    messageRepository.addMessage(assistantMessage)

                    emit(Result.Success(
                        StreamingChatResult(
                            chunk = "",
                            fullText = chunks.joinToString(""),
                            isComplete = true,
                            userMessageId = userMessage.id,
                            assistantMessageId = assistantMessageId
                        )
                    ))
                }
            }
        }
    }

    /**
     * Simple token estimation (actual count should use tiktoken or API response).
     */
    private fun estimateTokens(text: String): Int {
        // Rough estimate: 1 token ≈ 4 characters
        return text.length / 4
    }
}

/**
 * Result of streaming chat interaction.
 */
data class StreamingChatResult(
    val chunk: String,
    val fullText: String,
    val isComplete: Boolean,
    val userMessageId: String,
    val assistantMessageId: String
)
