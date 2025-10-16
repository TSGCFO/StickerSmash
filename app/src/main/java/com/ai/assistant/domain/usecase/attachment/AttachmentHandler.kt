package com.ai.assistant.domain.usecase.attachment

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handler for processing image and document attachments.
 *
 * Features:
 * - Image compression and Base64 encoding for Vision API
 * - Document text extraction (PDF, DOCX)
 * - File validation and size checking
 */
@Singleton
class AttachmentHandler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val MAX_IMAGE_SIZE_MB = 20
        private const val MAX_IMAGE_DIMENSION = 2048
        private const val JPEG_QUALITY = 85
    }

    /**
     * Process image for Vision API.
     *
     * @param uri Image URI from picker
     * @return Base64-encoded image data with metadata
     */
    suspend fun processImage(uri: Uri): Result<ProcessedImage> {
        return try {
            // Load image
            val inputStream = context.contentResolver.openInputStream(uri)
                ?: throw Exception("Failed to open image")

            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            // Resize if needed
            val resizedBitmap = if (originalBitmap.width > MAX_IMAGE_DIMENSION ||
                originalBitmap.height > MAX_IMAGE_DIMENSION
            ) {
                resizeBitmap(originalBitmap, MAX_IMAGE_DIMENSION)
            } else {
                originalBitmap
            }

            // Compress to JPEG
            val outputStream = ByteArrayOutputStream()
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, outputStream)
            val imageBytes = outputStream.toByteArray()

            // Check size
            val sizeInMb = imageBytes.size / (1024f * 1024f)
            if (sizeInMb > MAX_IMAGE_SIZE_MB) {
                throw Exception("Image too large: ${String.format("%.2f", sizeInMb)} MB")
            }

            // Encode to Base64
            val base64 = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

            Result.success(
                ProcessedImage(
                    base64Data = base64,
                    mimeType = "image/jpeg",
                    width = resizedBitmap.width,
                    height = resizedBitmap.height,
                    sizeBytes = imageBytes.size.toLong()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Extract text from document (PDF, DOCX, TXT).
     *
     * @param uri Document URI
     * @return Extracted text content
     */
    suspend fun extractTextFromDocument(uri: Uri): Result<String> {
        return try {
            val mimeType = context.contentResolver.getType(uri)

            when {
                mimeType == "text/plain" -> {
                    val text = context.contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader().readText()
                    } ?: throw Exception("Failed to read file")

                    Result.success(text)
                }

                mimeType == "application/pdf" -> {
                    // TODO: Use PDFBox to extract text
                    Result.failure(Exception("PDF extraction not yet implemented"))
                }

                mimeType?.contains("word") == true -> {
                    // TODO: Use POI to extract text from DOCX
                    Result.failure(Exception("DOCX extraction not yet implemented"))
                }

                else -> {
                    Result.failure(Exception("Unsupported file type: $mimeType"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Resize bitmap to fit within max dimension while maintaining aspect ratio.
     */
    private fun resizeBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val ratio = maxDimension.toFloat() / maxOf(bitmap.width, bitmap.height)

        if (ratio >= 1.0f) {
            return bitmap
        }

        val newWidth = (bitmap.width * ratio).toInt()
        val newHeight = (bitmap.height * ratio).toInt()

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    /**
     * Get file size in bytes.
     */
    fun getFileSize(uri: Uri): Long? {
        return context.contentResolver.openFileDescriptor(uri, "r")?.use { descriptor ->
            descriptor.statSize
        }
    }

    /**
     * Get file MIME type.
     */
    fun getMimeType(uri: Uri): String? {
        return context.contentResolver.getType(uri)
    }
}

/**
 * Processed image data ready for Vision API.
 */
data class ProcessedImage(
    val base64Data: String,
    val mimeType: String,
    val width: Int,
    val height: Int,
    val sizeBytes: Long
)
