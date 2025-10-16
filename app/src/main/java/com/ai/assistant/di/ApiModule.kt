package com.ai.assistant.di

import com.ai.assistant.data.remote.openai.EmbeddingsService
import com.ai.assistant.data.remote.openai.ResponsesApiService
import com.ai.assistant.data.remote.openai.SseStreamHandler
import com.ai.assistant.data.remote.openai.WhisperService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import javax.inject.Singleton

/**
 * Hilt module for providing API service instances.
 */
@Module
@InstallIn(SingletonComponent::class)
object ApiModule {

    @Provides
    @Singleton
    fun provideResponsesApiService(
        @OpenAIRetrofit retrofit: Retrofit
    ): ResponsesApiService {
        return retrofit.create(ResponsesApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideWhisperService(
        @OpenAIRetrofit retrofit: Retrofit
    ): WhisperService {
        return retrofit.create(WhisperService::class.java)
    }

    @Provides
    @Singleton
    fun provideEmbeddingsService(
        @OpenAIRetrofit retrofit: Retrofit
    ): EmbeddingsService {
        return retrofit.create(EmbeddingsService::class.java)
    }

    @Provides
    @Singleton
    fun provideSseStreamHandler(
        json: Json
    ): SseStreamHandler {
        return SseStreamHandler(json)
    }
}
