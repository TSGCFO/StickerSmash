package com.ai.assistant.di

import com.ai.assistant.data.remote.vector.QdrantService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

/**
 * Hilt module for vector database dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object VectorModule {

    @Provides
    @Singleton
    fun provideQdrantService(
        @QdrantRetrofit retrofit: Retrofit
    ): QdrantService {
        return retrofit.create(QdrantService::class.java)
    }
}
