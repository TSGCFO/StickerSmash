package com.ai.assistant.domain.model

import kotlinx.serialization.Serializable

/**
 * Configuration for OpenAI GPT-5 models and Responses API.
 */
@Serializable
data class ModelConfig(
    val model: GPT5Model = GPT5Model.GPT_5,
    val temperature: Float = 0.7f,
    val maxTokens: Int = 4096,
    val topP: Float = 1.0f,
    val verbosity: Verbosity = Verbosity.MEDIUM,
    val reasoningEffort: ReasoningEffort = ReasoningEffort.MEDIUM,
    val systemPrompt: String? = null
)

/**
 * GPT-5 model variants available via Responses API.
 */
@Serializable
enum class GPT5Model(val modelId: String) {
    GPT_5("gpt-5"), // Full model with 400k context
    GPT_5_MINI("gpt-5-mini"), // Faster, lower cost
    GPT_5_NANO("gpt-5-nano"), // Most efficient
    GPT_5_PRO("gpt-5-pro"), // Best performance
    GPT_5_CODEX("gpt-5-codex"); // Specialized for code

    companion object {
        fun fromString(value: String): GPT5Model {
            return entries.find { it.modelId == value } ?: GPT_5
        }
    }
}

/**
 * GPT-5 verbosity parameter: controls response length.
 */
@Serializable
enum class Verbosity {
    LOW,    // Short, concise answers
    MEDIUM, // Balanced responses
    HIGH    // Detailed, comprehensive answers
}

/**
 * GPT-5 reasoning effort parameter: controls depth of reasoning.
 */
@Serializable
enum class ReasoningEffort {
    MINIMAL, // Fast responses, less reasoning
    MEDIUM,  // Balanced
    HIGH     // Deep reasoning for complex tasks
}

/**
 * Voice configuration for TTS and real-time audio.
 */
@Serializable
data class VoiceConfig(
    val ttsVoice: TTSVoice = TTSVoice.ALLOY,
    val ttsSpeed: Float = 1.0f,
    val enableRealtimeAudio: Boolean = true
)

@Serializable
enum class TTSVoice(val voiceId: String) {
    ALLOY("alloy"),
    ECHO("echo"),
    FABLE("fable"),
    ONYX("onyx"),
    NOVA("nova"),
    SHIMMER("shimmer");

    companion object {
        fun fromString(value: String): TTSVoice {
            return entries.find { it.voiceId == value } ?: ALLOY
        }
    }
}
