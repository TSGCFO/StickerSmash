package com.ai.assistant.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.ai.assistant.presentation.navigation.AiAssistantNavGraph
import com.ai.assistant.presentation.theme.AiAssistantTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main Activity for AI Assistant application.
 *
 * Entry point for the app. Uses Jetpack Compose for UI with navigation.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AiAssistantTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AiAssistantNavGraph()
                }
            }
        }
    }
}
