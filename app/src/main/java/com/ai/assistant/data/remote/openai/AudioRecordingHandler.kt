package com.ai.assistant.data.remote.openai

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.coroutineContext

/**
 * Handler for recording audio from microphone.
 *
 * Captures audio in PCM16 format for gpt-realtime API.
 * Streams audio chunks in real-time for low-latency voice conversations.
 */
@Singleton
class AudioRecordingHandler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        private const val SAMPLE_RATE = 24000 // 24kHz for gpt-realtime
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_IN_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
        private const val CHUNK_SIZE_MS = 20 // 20ms chunks (480 samples at 24kHz)
        private val BUFFER_SIZE = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT
        )
    }

    private var audioRecord: AudioRecord? = null
    private var isRecording = false

    /**
     * Check if audio recording permission is granted.
     */
    fun hasPermission(): Boolean {
        return android.content.pm.PackageManager.PERMISSION_GRANTED ==
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.RECORD_AUDIO
                )
    }

    /**
     * Start recording and stream audio chunks as Base64-encoded PCM16.
     *
     * @return Flow of Base64-encoded audio chunks
     */
    fun startRecording(): Flow<String> = flow {
        if (!hasPermission()) {
            throw SecurityException("Microphone permission not granted")
        }

        audioRecord = AudioRecord(
            MediaRecorder.AudioSource.VOICE_COMMUNICATION,
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT,
            BUFFER_SIZE
        )

        audioRecord?.startRecording()
        isRecording = true

        // Calculate chunk size in bytes (20ms of PCM16 audio)
        val samplesPerChunk = (SAMPLE_RATE * CHUNK_SIZE_MS) / 1000
        val bytesPerChunk = samplesPerChunk * 2 // 16-bit = 2 bytes per sample

        val buffer = ByteArray(bytesPerChunk)

        while (coroutineContext.isActive && isRecording) {
            val readBytes = audioRecord?.read(buffer, 0, buffer.size) ?: -1

            if (readBytes > 0) {
                // Convert to Base64 for transmission
                val base64Audio = Base64.encodeToString(
                    buffer,
                    0,
                    readBytes,
                    Base64.NO_WRAP
                )
                emit(base64Audio)
            }
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Stop recording and release resources.
     */
    fun stopRecording() {
        isRecording = false
        audioRecord?.apply {
            stop()
            release()
        }
        audioRecord = null
    }

    /**
     * Record audio to file (for Whisper API transcription).
     *
     * @param outputFile Output file path
     * @param durationMs Recording duration in milliseconds
     */
    suspend fun recordToFile(outputFile: String, durationMs: Long): Result<String> {
        return try {
            if (!hasPermission()) {
                throw SecurityException("Microphone permission not granted")
            }

            // Use MediaRecorder for file recording
            val mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.VOICE_RECOGNITION)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(16000)
                setAudioEncodingBitRate(128000)
                setOutputFile(outputFile)
                prepare()
                start()
            }

            // Record for specified duration
            kotlinx.coroutines.delay(durationMs)

            mediaRecorder.apply {
                stop()
                release()
            }

            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
