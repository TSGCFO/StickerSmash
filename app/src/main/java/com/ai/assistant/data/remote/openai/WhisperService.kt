package com.ai.assistant.data.remote.openai

import com.ai.assistant.data.remote.openai.dto.TranscriptionResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * Retrofit service for OpenAI Whisper API (speech-to-text).
 *
 * Converts audio files to text using state-of-the-art transcription models.
 *
 * Supported audio formats: mp3, mp4, mpeg, mpga, m4a, wav, webm
 * Max file size: 25 MB
 */
interface WhisperService {

    /**
     * Transcribe audio to text.
     *
     * @param file Audio file (multipart/form-data)
     * @param model Model to use (whisper-1 or gpt-4o-transcribe)
     * @param language Optional language code (en, es, fr, etc.) - improves accuracy
     * @param prompt Optional context to improve accuracy
     * @param responseFormat Format of response (json, text, srt, verbose_json, vtt)
     * @param temperature Sampling temperature (0-1)
     */
    @Multipart
    @POST("audio/transcriptions")
    suspend fun transcribeAudio(
        @Part file: MultipartBody.Part,
        @Part("model") model: RequestBody,
        @Part("language") language: RequestBody? = null,
        @Part("prompt") prompt: RequestBody? = null,
        @Part("response_format") responseFormat: RequestBody? = null,
        @Part("temperature") temperature: RequestBody? = null
    ): Response<TranscriptionResponse>
}
