package com.ai.assistant.presentation.settings

import com.ai.assistant.domain.model.GPT5Model
import com.ai.assistant.domain.model.ReasoningEffort
import com.ai.assistant.domain.model.TTSVoice
import com.ai.assistant.domain.model.Verbosity

/**
 * MVI State for SettingsScreen.
 */
data class SettingsState(
    val apiKey: String = "",
    val qdrantUrl: String = "http://localhost:6333",
    val selectedModel: GPT5Model = GPT5Model.GPT_5,
    val temperature: Float = 0.7f,
    val maxTokens: Int = 4096,
    val verbosity: Verbosity = Verbosity.MEDIUM,
    val reasoningEffort: ReasoningEffort = ReasoningEffort.MEDIUM,
    val ttsVoice: TTSVoice = TTSVoice.ALLOY,
    val ttsSpeed: Float = 1.0f,
    val contextLength: Int = 20,
    val semanticSearchDepth: Int = 5,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

/**
 * MVI Intents for SettingsScreen.
 */
sealed class SettingsIntent {
    data class ApiKeyChanged(val apiKey: String) : SettingsIntent()
    data class QdrantUrlChanged(val url: String) : SettingsIntent()
    data class ModelChanged(val model: GPT5Model) : SettingsIntent()
    data class TemperatureChanged(val temperature: Float) : SettingsIntent()
    data class MaxTokensChanged(val maxTokens: Int) : SettingsIntent()
    data class VerbosityChanged(val verbosity: Verbosity) : SettingsIntent()
    data class ReasoningEffortChanged(val effort: ReasoningEffort) : SettingsIntent()
    data class TtsVoiceChanged(val voice: TTSVoice) : SettingsIntent()
    data class TtsSpeedChanged(val speed: Float) : SettingsIntent()
    data class ContextLengthChanged(val length: Int) : SettingsIntent()
    data class SemanticSearchDepthChanged(val depth: Int) : SettingsIntent()
    data object SaveSettings : SettingsIntent()
    data object ClearError : SettingsIntent()
}
