package com.ai.assistant.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.ai.assistant.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Secure storage for sensitive data like API keys using EncryptedSharedPreferences.
 *
 * Uses AES256-GCM encryption with keys stored in Android Keystore (hardware-backed when available).
 *
 * Single-user app advantage: Can store API key persistently without multi-user concerns.
 */
@Singleton
class SecurePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val masterKey: MasterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    private val encryptedPrefs: SharedPreferences by lazy {
        EncryptedSharedPreferences.create(
            context,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    // API Key
    fun setApiKey(apiKey: String) {
        encryptedPrefs.edit().putString(KEY_API_KEY, apiKey).apply()
    }

    fun getApiKey(): String? {
        // Priority 1: Check encrypted storage (user override in Settings)
        val storedKey = encryptedPrefs.getString(KEY_API_KEY, null)
        if (!storedKey.isNullOrEmpty()) {
            return storedKey
        }

        // Priority 2: Check BuildConfig (from local.properties)
        if (BuildConfig.OPENAI_API_KEY.isNotEmpty()) {
            return BuildConfig.OPENAI_API_KEY
        }

        // Priority 3: No key configured
        return null
    }

    fun hasApiKey(): Boolean {
        return !getApiKey().isNullOrEmpty()
    }

    fun clearApiKey() {
        encryptedPrefs.edit().remove(KEY_API_KEY).apply()
    }

    // Qdrant Configuration
    fun setQdrantUrl(url: String) {
        encryptedPrefs.edit().putString(KEY_QDRANT_URL, url).apply()
    }

    fun getQdrantUrl(): String {
        // Priority 1: Check encrypted storage (user override)
        val storedUrl = encryptedPrefs.getString(KEY_QDRANT_URL, null)
        if (!storedUrl.isNullOrEmpty()) {
            return storedUrl
        }

        // Priority 2: Check BuildConfig (from local.properties)
        if (BuildConfig.QDRANT_URL.isNotEmpty()) {
            return BuildConfig.QDRANT_URL
        }

        // Priority 3: Hardcoded default
        return DEFAULT_QDRANT_URL
    }

    fun setQdrantApiKey(apiKey: String) {
        encryptedPrefs.edit().putString(KEY_QDRANT_API_KEY, apiKey).apply()
    }

    fun getQdrantApiKey(): String? {
        // Priority 1: Check encrypted storage
        val storedKey = encryptedPrefs.getString(KEY_QDRANT_API_KEY, null)
        if (!storedKey.isNullOrEmpty()) {
            return storedKey
        }

        // Priority 2: Check BuildConfig
        if (BuildConfig.QDRANT_API_KEY.isNotEmpty()) {
            return BuildConfig.QDRANT_API_KEY
        }

        // Priority 3: No key (Qdrant might not require auth)
        return null
    }

    // Model Configuration
    fun setPreferredModel(modelId: String) {
        encryptedPrefs.edit().putString(KEY_PREFERRED_MODEL, modelId).apply()
    }

    fun getPreferredModel(): String {
        return encryptedPrefs.getString(KEY_PREFERRED_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL
    }

    fun setTemperature(temperature: Float) {
        encryptedPrefs.edit().putFloat(KEY_TEMPERATURE, temperature).apply()
    }

    fun getTemperature(): Float {
        return encryptedPrefs.getFloat(KEY_TEMPERATURE, DEFAULT_TEMPERATURE)
    }

    fun setMaxTokens(maxTokens: Int) {
        encryptedPrefs.edit().putInt(KEY_MAX_TOKENS, maxTokens).apply()
    }

    fun getMaxTokens(): Int {
        return encryptedPrefs.getInt(KEY_MAX_TOKENS, DEFAULT_MAX_TOKENS)
    }

    // Voice Configuration
    fun setPreferredVoice(voiceId: String) {
        encryptedPrefs.edit().putString(KEY_PREFERRED_VOICE, voiceId).apply()
    }

    fun getPreferredVoice(): String {
        return encryptedPrefs.getString(KEY_PREFERRED_VOICE, DEFAULT_VOICE) ?: DEFAULT_VOICE
    }

    fun setTtsSpeed(speed: Float) {
        encryptedPrefs.edit().putFloat(KEY_TTS_SPEED, speed).apply()
    }

    fun getTtsSpeed(): Float {
        return encryptedPrefs.getFloat(KEY_TTS_SPEED, DEFAULT_TTS_SPEED)
    }

    // Memory Configuration
    fun setContextLength(length: Int) {
        encryptedPrefs.edit().putInt(KEY_CONTEXT_LENGTH, length).apply()
    }

    fun getContextLength(): Int {
        return encryptedPrefs.getInt(KEY_CONTEXT_LENGTH, DEFAULT_CONTEXT_LENGTH)
    }

    fun setSemanticSearchDepth(depth: Int) {
        encryptedPrefs.edit().putInt(KEY_SEMANTIC_SEARCH_DEPTH, depth).apply()
    }

    fun getSemanticSearchDepth(): Int {
        return encryptedPrefs.getInt(KEY_SEMANTIC_SEARCH_DEPTH, DEFAULT_SEMANTIC_SEARCH_DEPTH)
    }

    // Clear all preferences
    fun clearAll() {
        encryptedPrefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "encrypted_prefs"

        // Keys
        private const val KEY_API_KEY = "openai_api_key"
        private const val KEY_QDRANT_URL = "qdrant_url"
        private const val KEY_QDRANT_API_KEY = "qdrant_api_key"
        private const val KEY_PREFERRED_MODEL = "preferred_model"
        private const val KEY_TEMPERATURE = "temperature"
        private const val KEY_MAX_TOKENS = "max_tokens"
        private const val KEY_PREFERRED_VOICE = "preferred_voice"
        private const val KEY_TTS_SPEED = "tts_speed"
        private const val KEY_CONTEXT_LENGTH = "context_length"
        private const val KEY_SEMANTIC_SEARCH_DEPTH = "semantic_search_depth"

        // Defaults
        private const val DEFAULT_QDRANT_URL = "http://localhost:6333"
        private const val DEFAULT_MODEL = "gpt-5"
        private const val DEFAULT_TEMPERATURE = 0.7f
        private const val DEFAULT_MAX_TOKENS = 4096
        private const val DEFAULT_VOICE = "alloy"
        private const val DEFAULT_TTS_SPEED = 1.0f
        private const val DEFAULT_CONTEXT_LENGTH = 20
        private const val DEFAULT_SEMANTIC_SEARCH_DEPTH = 5
    }
}
