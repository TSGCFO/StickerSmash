package com.ai.assistant.util

import android.content.Context
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.ai.assistant.domain.model.Conversation
import com.ai.assistant.domain.model.Message
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

/**
 * Utilities for exporting conversations in various formats.
 *
 * Supports:
 * - JSON: Machine-readable format with complete data
 * - TXT: Human-readable plain text
 * - PDF: Formatted document for sharing/printing
 */
object ExportUtils {

    /**
     * Export conversation as JSON.
     */
    suspend fun exportAsJson(
        conversation: Conversation,
        messages: List<Message>,
        outputFile: File,
        json: Json
    ): Result<File> = resultOf {
        val exportData = ConversationExport(
            conversation = conversation,
            messages = messages,
            exportedAt = System.currentTimeMillis()
        )

        val jsonString = json.encodeToString(exportData)
        outputFile.writeText(jsonString)

        outputFile
    }

    /**
     * Export conversation as plain text.
     */
    suspend fun exportAsText(
        conversation: Conversation,
        messages: List<Message>,
        outputFile: File
    ): Result<File> = resultOf {
        val dateFormat = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm:ss", Locale.getDefault())

        val textBuilder = StringBuilder()
        textBuilder.append("Conversation: ${conversation.title}\n")
        textBuilder.append("Created: ${dateFormat.format(Date(conversation.createdAt))}\n")
        textBuilder.append("Messages: ${conversation.messageCount}\n")
        textBuilder.append("\n")
        textBuilder.append("=" .repeat(50))
        textBuilder.append("\n\n")

        messages.forEach { message ->
            val role = when (message.role) {
                com.ai.assistant.domain.model.MessageRole.USER -> "User"
                com.ai.assistant.domain.model.MessageRole.ASSISTANT -> "AI Assistant"
                com.ai.assistant.domain.model.MessageRole.SYSTEM -> "System"
                com.ai.assistant.domain.model.MessageRole.TOOL -> "Tool"
            }

            textBuilder.append("[$role - ${dateFormat.format(Date(message.timestamp))}]\n")
            textBuilder.append("${message.content}\n\n")
            textBuilder.append("-".repeat(50))
            textBuilder.append("\n\n")
        }

        outputFile.writeText(textBuilder.toString())
        outputFile
    }

    /**
     * Export conversation as PDF.
     */
    suspend fun exportAsPdf(
        context: Context,
        conversation: Conversation,
        messages: List<Message>,
        outputFile: File
    ): Result<File> = resultOf {
        val document = PdfDocument()
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

        // Page configuration
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points
        val margin = 50
        val contentWidth = pageWidth - (2 * margin)

        var pageNumber = 1
        var yPosition = margin + 50

        // Text paint
        val titlePaint = TextPaint().apply {
            textSize = 20f
            isFakeBoldText = true
        }

        val bodyPaint = TextPaint().apply {
            textSize = 12f
        }

        // Create first page
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas

        // Title
        canvas.drawText(conversation.title, margin.toFloat(), yPosition.toFloat(), titlePaint)
        yPosition += 40

        canvas.drawText(
            "Created: ${dateFormat.format(Date(conversation.createdAt))}",
            margin.toFloat(),
            yPosition.toFloat(),
            bodyPaint
        )
        yPosition += 40

        // Messages
        messages.forEach { message ->
            val role = when (message.role) {
                com.ai.assistant.domain.model.MessageRole.USER -> "You"
                com.ai.assistant.domain.model.MessageRole.ASSISTANT -> "AI"
                else -> message.role.name
            }

            // Check if we need a new page
            if (yPosition > pageHeight - margin - 100) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                yPosition = margin + 50
            }

            // Draw role and message
            canvas.drawText("$role:", margin.toFloat(), yPosition.toFloat(), titlePaint)
            yPosition += 25

            // Wrap text to fit page width
            val layout = StaticLayout.Builder.obtain(
                message.content,
                0,
                message.content.length,
                bodyPaint,
                contentWidth
            ).build()

            canvas.save()
            canvas.translate(margin.toFloat(), yPosition.toFloat())
            layout.draw(canvas)
            canvas.restore()

            yPosition += layout.height + 30
        }

        document.finishPage(page)

        // Write to file
        FileOutputStream(outputFile).use { fos ->
            document.writeTo(fos)
        }

        document.close()
        outputFile
    }

    @kotlinx.serialization.Serializable
    private data class ConversationExport(
        val conversation: Conversation,
        val messages: List<Message>,
        val exportedAt: Long
    )
}
