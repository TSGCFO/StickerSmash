package com.ai.assistant.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ai.assistant.domain.model.GPT5Model
import com.ai.assistant.domain.model.ReasoningEffort
import com.ai.assistant.domain.model.TTSVoice
import com.ai.assistant.domain.model.Verbosity

/**
 * Settings screen for configuring the AI assistant.
 *
 * Features:
 * - API key configuration
 * - Model selection and parameters
 * - Voice settings
 * - Memory settings
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // API Configuration
            SettingsSection(title = "API Configuration") {
                OutlinedTextField(
                    value = state.apiKey,
                    onValueChange = { viewModel.handleIntent(SettingsIntent.ApiKeyChanged(it)) },
                    label = { Text("OpenAI API Key") },
                    placeholder = { Text("sk-...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = state.qdrantUrl,
                    onValueChange = { viewModel.handleIntent(SettingsIntent.QdrantUrlChanged(it)) },
                    label = { Text("Qdrant URL") },
                    placeholder = { Text("http://localhost:6333") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            // Model Settings
            SettingsSection(title = "Model Configuration") {
                var expandedModel by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expandedModel,
                    onExpandedChange = { expandedModel = it }
                ) {
                    OutlinedTextField(
                        value = state.selectedModel.modelId,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Model") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedModel) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedModel,
                        onDismissRequest = { expandedModel = false }
                    ) {
                        GPT5Model.entries.forEach { model ->
                            DropdownMenuItem(
                                text = { Text(model.modelId) },
                                onClick = {
                                    viewModel.handleIntent(SettingsIntent.ModelChanged(model))
                                    expandedModel = false
                                }
                            )
                        }
                    }
                }

                Text("Temperature: ${String.format("%.2f", state.temperature)}")
                Slider(
                    value = state.temperature,
                    onValueChange = { viewModel.handleIntent(SettingsIntent.TemperatureChanged(it)) },
                    valueRange = 0f..2f
                )

                OutlinedTextField(
                    value = state.maxTokens.toString(),
                    onValueChange = {
                        it.toIntOrNull()?.let { tokens ->
                            viewModel.handleIntent(SettingsIntent.MaxTokensChanged(tokens))
                        }
                    },
                    label = { Text("Max Tokens") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Voice Settings
            SettingsSection(title = "Voice Configuration") {
                var expandedVoice by remember { mutableStateOf(false) }

                ExposedDropdownMenuBox(
                    expanded = expandedVoice,
                    onExpandedChange = { expandedVoice = it }
                ) {
                    OutlinedTextField(
                        value = state.ttsVoice.voiceId,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("TTS Voice") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expandedVoice) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )

                    ExposedDropdownMenu(
                        expanded = expandedVoice,
                        onDismissRequest = { expandedVoice = false }
                    ) {
                        TTSVoice.entries.forEach { voice ->
                            DropdownMenuItem(
                                text = { Text(voice.voiceId) },
                                onClick = {
                                    viewModel.handleIntent(SettingsIntent.TtsVoiceChanged(voice))
                                    expandedVoice = false
                                }
                            )
                        }
                    }
                }

                Text("Speech Speed: ${String.format("%.2f", state.ttsSpeed)}")
                Slider(
                    value = state.ttsSpeed,
                    onValueChange = { viewModel.handleIntent(SettingsIntent.TtsSpeedChanged(it)) },
                    valueRange = 0.5f..2.0f
                )
            }

            // Memory Settings
            SettingsSection(title = "Memory Configuration") {
                OutlinedTextField(
                    value = state.contextLength.toString(),
                    onValueChange = {
                        it.toIntOrNull()?.let { length ->
                            viewModel.handleIntent(SettingsIntent.ContextLengthChanged(length))
                        }
                    },
                    label = { Text("Context Length (messages)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.semanticSearchDepth.toString(),
                    onValueChange = {
                        it.toIntOrNull()?.let { depth ->
                            viewModel.handleIntent(SettingsIntent.SemanticSearchDepthChanged(depth))
                        }
                    },
                    label = { Text("Semantic Search Depth") },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Save Button
            Button(
                onClick = { viewModel.handleIntent(SettingsIntent.SaveSettings) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSaving
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save Settings")
                }
            }

            // Success/Error messages
            if (state.saveSuccess) {
                Text(
                    text = "Settings saved successfully!",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            state.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary
        )
        content()
    }
}
