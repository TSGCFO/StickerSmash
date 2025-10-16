package com.ai.assistant.domain.usecase.export

import android.content.Context
import com.ai.assistant.domain.model.Conversation
import com.ai.assistant.domain.repository.ConversationRepository
import com.ai.assistant.domain.repository.MessageRepository
import com.ai.assistant.util.ExportUtils
import com.ai.assistant.util.Result
import com.ai.assistant.util.resultOf
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject

/**
 * Use case for exporting conversations in various formats.
 */
class ExportConversationUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val conversationRepository: ConversationRepository,
    private val messageRepository: MessageRepository,
    private val json: Json
) {

    enum class ExportFormat {
        JSON, TXT, PDF
    }

    /**
     * Export a conversation to a file.
     *
     * @param conversationId Conversation to export
     * @param format Export format
     * @return Result with exported file
     */
    suspend operator fun invoke(
        conversationId: String,
        format: ExportFormat
    ): Result<File> = resultOf {
        // Get conversation
        val conversation = conversationRepository.getConversationById(conversationId)
            .getOrNull() ?: throw Exception("Conversation not found")

        // Get all messages
        val messages = messageRepository.getMessagesForConversation(conversationId)
            .first() // Get current snapshot

        // Create export directory
        val exportsDir = File(context.filesDir, "exports")
        exportsDir.mkdirs()

        // Generate filename
        val timestamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault())
            .format(java.util.Date())
        val sanitizedTitle = conversation.title.replace(Regex("[^a-zA-Z0-9]"), "_")
        val extension = when (format) {
            ExportFormat.JSON -> "json"
            ExportFormat.TXT -> "txt"
            ExportFormat.PDF -> "pdf"
        }

        val outputFile = File(exportsDir, "${sanitizedTitle}_$timestamp.$extension")

        // Export based on format
        val result = when (format) {
            ExportFormat.JSON -> ExportUtils.exportAsJson(conversation, messages, outputFile, json)
            ExportFormat.TXT -> ExportUtils.exportAsText(conversation, messages, outputFile)
            ExportFormat.PDF -> ExportUtils.exportAsPdf(context, conversation, messages, outputFile)
        }

        result.getOrThrow()
    }
}
