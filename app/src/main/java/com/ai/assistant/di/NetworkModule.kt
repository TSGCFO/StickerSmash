package com.ai.assistant.di

import com.ai.assistant.data.local.preferences.SecurePreferences
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.plugins.websocket.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlin.time.Duration.Companion.milliseconds

/**
 * Hilt module for providing network dependencies.
 *
 * Provides:
 * - OkHttp client for REST APIs
 * - Retrofit for OpenAI Responses API, Whisper, Embeddings
 * - Ktor client for WebSocket (gpt-realtime)
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
            prettyPrint = false
        }
    }

    @Provides
    @Singleton
    @OpenAIHttpClient
    fun provideOkHttpClient(
        securePreferences: SecurePreferences
    ): OkHttpClient {
        // ✅ IMPROVED: Better logging with error details
        val loggingInterceptor = HttpLoggingInterceptor { message ->
            println("OpenAI API: $message")
        }.apply {
            level = if (com.ai.assistant.BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.BASIC // Don't log bodies in production
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val apiKey = securePreferences.getApiKey()

                // ✅ IMPROVED: Log if API key is missing
                if (apiKey.isNullOrEmpty()) {
                    println("ERROR: OpenAI API key is not configured!")
                }

                val request = chain.request().newBuilder()
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Authorization", "Bearer ${apiKey ?: ""}")
                    .build()

                val response = chain.proceed(request)

                // ✅ IMPROVED: Log response status for debugging
                println("OpenAI API Response: ${response.code} ${response.message}")

                response
            }
            .addInterceptor(loggingInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS) // Longer for streaming
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @QdrantHttpClient
    fun provideQdrantOkHttpClient(
        securePreferences: SecurePreferences
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                    .addHeader("Content-Type", "application/json")

                // Add API key if configured
                securePreferences.getQdrantApiKey()?.let { apiKey ->
                    requestBuilder.addHeader("api-key", apiKey)
                }

                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(loggingInterceptor)
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    @OpenAIRetrofit
    fun provideOpenAIRetrofit(
        @OpenAIHttpClient okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        val contentType = "application/json".toMediaType()

        return Retrofit.Builder()
            .baseUrl("https://api.openai.com/v1/")
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    @QdrantRetrofit
    fun provideQdrantRetrofit(
        @QdrantHttpClient okHttpClient: OkHttpClient,
        json: Json,
        securePreferences: SecurePreferences
    ): Retrofit {
        val contentType = "application/json".toMediaType()

        return Retrofit.Builder()
            .baseUrl(securePreferences.getQdrantUrl())
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    @Provides
    @Singleton
    fun provideKtorClient(
        json: Json,
        securePreferences: SecurePreferences
    ): HttpClient {
        return HttpClient(OkHttp) {
            // WebSocket support
            install(WebSockets) {
                pingInterval = 20_000.milliseconds
                maxFrameSize = Long.MAX_VALUE
            }

            // Content negotiation for REST
            install(ContentNegotiation) {
                json(json)
            }

            // Logging
            install(Logging) {
                logger = Logger.ANDROID
                level = LogLevel.INFO
            }

            // Default timeouts
            engine {
                config {
                    connectTimeout(30, TimeUnit.SECONDS)
                    readTimeout(0, TimeUnit.SECONDS) // No timeout for WebSocket
                    writeTimeout(30, TimeUnit.SECONDS)
                }
            }
        }
    }
}

// Qualifiers for different HTTP clients
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenAIHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class QdrantHttpClient

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenAIRetrofit

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class QdrantRetrofit
