package com.ai.assistant.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ai.assistant.data.local.preferences.SecurePreferences
import com.ai.assistant.domain.model.GPT5Model
import com.ai.assistant.domain.model.ReasoningEffort
import com.ai.assistant.domain.model.TTSVoice
import com.ai.assistant.domain.model.Verbosity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for SettingsScreen using MVI pattern.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val securePreferences: SecurePreferences
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    init {
        loadSettings()
    }

    fun handleIntent(intent: SettingsIntent) {
        when (intent) {
            is SettingsIntent.ApiKeyChanged -> updateApiKey(intent.apiKey)
            is SettingsIntent.QdrantUrlChanged -> updateQdrantUrl(intent.url)
            is SettingsIntent.ModelChanged -> updateModel(intent.model)
            is SettingsIntent.TemperatureChanged -> updateTemperature(intent.temperature)
            is SettingsIntent.MaxTokensChanged -> updateMaxTokens(intent.maxTokens)
            is SettingsIntent.VerbosityChanged -> updateVerbosity(intent.verbosity)
            is SettingsIntent.ReasoningEffortChanged -> updateReasoningEffort(intent.effort)
            is SettingsIntent.TtsVoiceChanged -> updateTtsVoice(intent.voice)
            is SettingsIntent.TtsSpeedChanged -> updateTtsSpeed(intent.speed)
            is SettingsIntent.ContextLengthChanged -> updateContextLength(intent.length)
            is SettingsIntent.SemanticSearchDepthChanged -> updateSemanticSearchDepth(intent.depth)
            SettingsIntent.SaveSettings -> saveSettings()
            SettingsIntent.ClearError -> clearError()
        }
    }

    private fun loadSettings() {
        _state.update {
            it.copy(
                apiKey = securePreferences.getApiKey() ?: "",
                qdrantUrl = securePreferences.getQdrantUrl(),
                selectedModel = GPT5Model.fromString(securePreferences.getPreferredModel()),
                temperature = securePreferences.getTemperature(),
                maxTokens = securePreferences.getMaxTokens(),
                ttsVoice = TTSVoice.fromString(securePreferences.getPreferredVoice()),
                ttsSpeed = securePreferences.getTtsSpeed(),
                contextLength = securePreferences.getContextLength(),
                semanticSearchDepth = securePreferences.getSemanticSearchDepth()
            )
        }
    }

    private fun updateApiKey(apiKey: String) {
        _state.update { it.copy(apiKey = apiKey) }
    }

    private fun updateQdrantUrl(url: String) {
        _state.update { it.copy(qdrantUrl = url) }
    }

    private fun updateModel(model: GPT5Model) {
        _state.update { it.copy(selectedModel = model) }
    }

    private fun updateTemperature(temperature: Float) {
        _state.update { it.copy(temperature = temperature) }
    }

    private fun updateMaxTokens(maxTokens: Int) {
        _state.update { it.copy(maxTokens = maxTokens) }
    }

    private fun updateVerbosity(verbosity: Verbosity) {
        _state.update { it.copy(verbosity = verbosity) }
    }

    private fun updateReasoningEffort(effort: ReasoningEffort) {
        _state.update { it.copy(reasoningEffort = effort) }
    }

    private fun updateTtsVoice(voice: TTSVoice) {
        _state.update { it.copy(ttsVoice = voice) }
    }

    private fun updateTtsSpeed(speed: Float) {
        _state.update { it.copy(ttsSpeed = speed) }
    }

    private fun updateContextLength(length: Int) {
        _state.update { it.copy(contextLength = length) }
    }

    private fun updateSemanticSearchDepth(depth: Int) {
        _state.update { it.copy(semanticSearchDepth = depth) }
    }

    private fun saveSettings() {
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, error = null) }

            try {
                val currentState = _state.value

                // Save API key
                if (currentState.apiKey.isNotBlank()) {
                    securePreferences.setApiKey(currentState.apiKey)
                }

                // Save Qdrant config
                securePreferences.setQdrantUrl(currentState.qdrantUrl)

                // Save model config
                securePreferences.setPreferredModel(currentState.selectedModel.modelId)
                securePreferences.setTemperature(currentState.temperature)
                securePreferences.setMaxTokens(currentState.maxTokens)

                // Save voice config
                securePreferences.setPreferredVoice(currentState.ttsVoice.voiceId)
                securePreferences.setTtsSpeed(currentState.ttsSpeed)

                // Save memory config
                securePreferences.setContextLength(currentState.contextLength)
                securePreferences.setSemanticSearchDepth(currentState.semanticSearchDepth)

                _state.update {
                    it.copy(
                        isSaving = false,
                        saveSuccess = true
                    )
                }

                // Reset success flag after delay
                kotlinx.coroutines.delay(2000)
                _state.update { it.copy(saveSuccess = false) }

            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        error = "Failed to save settings: ${e.message}"
                    )
                }
            }
        }
    }

    private fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
