package com.ai.assistant.data.remote.openai.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTOs for OpenAI Whisper API (speech-to-text transcription).
 *
 * Latest models: whisper-1 (general), gpt-4o-transcribe (real-time)
 */

/**
 * Response from Whisper transcription API.
 */
@Serializable
data class TranscriptionResponse(
    val text: String,
    val language: String? = null,
    val duration: Float? = null,
    val segments: List<TranscriptionSegment>? = null
)

@Serializable
data class TranscriptionSegment(
    val id: Int,
    val start: Float,
    val end: Float,
    val text: String,
    @SerialName("avg_logprob") val avgLogprob: Float? = null
)

/**
 * Response format options for Whisper API.
 */
enum class TranscriptionFormat(val value: String) {
    JSON("json"),
    TEXT("text"),
    SRT("srt"),
    VERBOSE_JSON("verbose_json"),
    VTT("vtt")
}
