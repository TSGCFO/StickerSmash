package com.ai.assistant.data.remote.openai.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTOs for OpenAI Realtime API (bidirectional voice conversations).
 *
 * WebSocket-based API for low-latency speech-to-speech interactions.
 * Model: gpt-realtime (production-ready voice model with MCP support)
 */

/**
 * Client events (sent to API).
 */
@Serializable
sealed class RealtimeClientEvent {
    abstract val type: String

    @Serializable
    @SerialName("session.update")
    data class SessionUpdate(
        override val type: String = "session.update",
        val session: SessionConfig
    ) : RealtimeClientEvent()

    @Serializable
    @SerialName("input_audio_buffer.append")
    data class InputAudioAppend(
        override val type: String = "input_audio_buffer.append",
        val audio: String // Base64-encoded audio chunk
    ) : RealtimeClientEvent()

    @Serializable
    @SerialName("input_audio_buffer.commit")
    data class InputAudioCommit(
        override val type: String = "input_audio_buffer.commit"
    ) : RealtimeClientEvent()

    @Serializable
    @SerialName("response.create")
    data class ResponseCreate(
        override val type: String = "response.create",
        val response: ResponseConfig? = null
    ) : RealtimeClientEvent()

    @Serializable
    @SerialName("conversation.item.create")
    data class ConversationItemCreate(
        override val type: String = "conversation.item.create",
        val item: ConversationItem
    ) : RealtimeClientEvent()
}

/**
 * Server events (received from API).
 */
@Serializable
sealed class RealtimeServerEvent {
    abstract val type: String

    @Serializable
    @SerialName("session.created")
    data class SessionCreated(
        override val type: String = "session.created",
        val session: SessionConfig
    ) : RealtimeServerEvent()

    @Serializable
    @SerialName("response.audio.delta")
    data class ResponseAudioDelta(
        override val type: String = "response.audio.delta",
        val delta: String // Base64-encoded audio chunk
    ) : RealtimeServerEvent()

    @Serializable
    @SerialName("response.audio_transcript.delta")
    data class ResponseTranscriptDelta(
        override val type: String = "response.audio_transcript.delta",
        val delta: String // Text transcript chunk
    ) : RealtimeServerEvent()

    @Serializable
    @SerialName("response.done")
    data class ResponseDone(
        override val type: String = "response.done",
        val response: RealtimeResponseOutput // ✅ Updated to renamed class
    ) : RealtimeServerEvent()

    @Serializable
    @SerialName("error")
    data class Error(
        override val type: String = "error",
        val error: ErrorDetail
    ) : RealtimeServerEvent()
}

@Serializable
data class SessionConfig(
    val model: String = "gpt-realtime",
    val voice: String = "alloy",
    val temperature: Float = 0.7f,
    @SerialName("max_response_output_tokens") val maxResponseOutputTokens: Int = 4096,
    val modalities: List<String> = listOf("text", "audio"),
    val instructions: String? = null,
    @SerialName("input_audio_format") val inputAudioFormat: String = "pcm16",
    @SerialName("output_audio_format") val outputAudioFormat: String = "pcm16",
    @SerialName("input_audio_transcription") val inputAudioTranscription: InputAudioTranscription? = null,
    @SerialName("turn_detection") val turnDetection: TurnDetection? = TurnDetection()
)

@Serializable
data class InputAudioTranscription(
    val model: String = "whisper-1"
)

@Serializable
data class TurnDetection(
    val type: String = "server_vad", // Voice Activity Detection
    val threshold: Float = 0.5f,
    @SerialName("prefix_padding_ms") val prefixPaddingMs: Int = 300,
    @SerialName("silence_duration_ms") val silenceDurationMs: Int = 500
)

@Serializable
data class ResponseConfig(
    val modalities: List<String> = listOf("text", "audio")
)

@Serializable
data class ConversationItem(
    val type: String = "message",
    val role: String,
    val content: List<RealtimeContentPart> // ✅ Renamed to avoid conflict
)

@Serializable
data class RealtimeContentPart( // ✅ Renamed from ContentPart
    val type: String, // "text" or "audio"
    val text: String? = null,
    val audio: String? = null // Base64-encoded
)

@Serializable
data class RealtimeResponseOutput( // ✅ Renamed from ResponseOutput
    val id: String,
    val status: String,
    @SerialName("output") val outputs: List<RealtimeOutputItem> // ✅ Renamed
)

@Serializable
data class RealtimeOutputItem( // ✅ Renamed from OutputItem
    val type: String,
    val content: String
)
