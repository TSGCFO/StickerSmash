package com.ai.assistant.data.remote.openai

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Handler for playing AI-generated audio from TTS or gpt-realtime.
 *
 * Uses AudioTrack for low-latency playback of PCM16 audio streams.
 */
@Singleton
class AudioPlaybackHandler @Inject constructor() {

    companion object {
        private const val SAMPLE_RATE = 24000 // Match gpt-realtime output
        private const val CHANNEL_CONFIG = AudioFormat.CHANNEL_OUT_MONO
        private const val AUDIO_FORMAT = AudioFormat.ENCODING_PCM_16BIT
    }

    private var audioTrack: AudioTrack? = null
    private var isPlaying = false

    /**
     * Initialize AudioTrack for playback.
     */
    fun initialize() {
        val bufferSize = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            CHANNEL_CONFIG,
            AUDIO_FORMAT
        )

        audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(CHANNEL_CONFIG)
                    .setEncoding(AUDIO_FORMAT)
                    .build()
            )
            .setBufferSizeInBytes(bufferSize)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
    }

    /**
     * Play a Base64-encoded PCM16 audio chunk.
     *
     * @param audioBase64 Base64-encoded PCM16 audio data
     */
    suspend fun playAudioChunk(audioBase64: String) = withContext(Dispatchers.IO) {
        try {
            if (audioTrack == null) {
                initialize()
            }

            // Decode Base64 to byte array
            val audioBytes = Base64.decode(audioBase64, Base64.NO_WRAP)

            // Ensure AudioTrack is playing
            if (audioTrack?.playState != AudioTrack.PLAYSTATE_PLAYING) {
                audioTrack?.play()
                isPlaying = true
            }

            // Write audio data to track
            audioTrack?.write(audioBytes, 0, audioBytes.size)

        } catch (e: Exception) {
            println("Error playing audio chunk: ${e.message}")
        }
    }

    /**
     * Play a complete audio file.
     *
     * @param audioBytes Raw PCM16 audio data
     */
    suspend fun playAudio(audioBytes: ByteArray) = withContext(Dispatchers.IO) {
        try {
            if (audioTrack == null) {
                initialize()
            }

            audioTrack?.play()
            isPlaying = true

            // Write all audio data
            var offset = 0
            while (offset < audioBytes.size) {
                val written = audioTrack?.write(
                    audioBytes,
                    offset,
                    audioBytes.size - offset
                ) ?: break

                if (written <= 0) break
                offset += written
            }

            // Wait for playback to finish
            audioTrack?.stop()
            isPlaying = false

        } catch (e: Exception) {
            println("Error playing audio: ${e.message}")
            stop()
        }
    }

    /**
     * Stop playback and release resources.
     */
    fun stop() {
        isPlaying = false
        audioTrack?.apply {
            stop()
            release()
        }
        audioTrack = null
    }

    /**
     * Pause playback.
     */
    fun pause() {
        audioTrack?.pause()
        isPlaying = false
    }

    /**
     * Resume playback.
     */
    fun resume() {
        audioTrack?.play()
        isPlaying = true
    }

    /**
     * Check if currently playing.
     */
    fun isPlaying(): Boolean = isPlaying
}
