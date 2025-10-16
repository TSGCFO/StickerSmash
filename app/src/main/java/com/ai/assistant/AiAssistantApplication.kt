package com.ai.assistant

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

/**
 * Main Application class for AI Assistant.
 *
 * Single-user productivity application with:
 * - OpenAI GPT-5 integration via Responses API
 * - Multi-tiered memory architecture (Working, Episodic, Semantic)
 * - Real-time voice conversations via gpt-realtime
 * - MCP (Model Context Protocol) integration for external tools
 * - Offline-first architecture with Room database
 * - Qdrant vector database for semantic memory
 */
@HiltAndroidApp
class AiAssistantApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Create notification channels for Android O+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannels()
        }
    }

    private fun createNotificationChannels() {
        val notificationManager = getSystemService(NotificationManager::class.java)

        // Real-time audio notification channel
        val audioChannel = NotificationChannel(
            CHANNEL_ID_AUDIO,
            getString(R.string.notification_channel_audio),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_audio_desc)
            setShowBadge(false)
        }

        // Background processing channel
        val backgroundChannel = NotificationChannel(
            CHANNEL_ID_BACKGROUND,
            getString(R.string.notification_channel_background),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_background_desc)
            setShowBadge(false)
        }

        notificationManager.createNotificationChannels(listOf(audioChannel, backgroundChannel))
    }

    companion object {
        const val CHANNEL_ID_AUDIO = "audio_channel"
        const val CHANNEL_ID_BACKGROUND = "background_channel"
    }
}
