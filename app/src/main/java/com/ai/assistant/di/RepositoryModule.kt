package com.ai.assistant.di

import com.ai.assistant.data.repository.ChatRepositoryImpl
import com.ai.assistant.data.repository.ConversationRepositoryImpl
import com.ai.assistant.data.repository.MessageRepositoryImpl
import com.ai.assistant.domain.repository.ChatRepository
import com.ai.assistant.domain.repository.ConversationRepository
import com.ai.assistant.domain.repository.MessageRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing repository implementations.
 *
 * Uses @Binds for efficient dependency injection (no runtime overhead).
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindConversationRepository(
        impl: ConversationRepositoryImpl
    ): ConversationRepository

    @Binds
    @Singleton
    abstract fun bindMessageRepository(
        impl: MessageRepositoryImpl
    ): MessageRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        impl: ChatRepositoryImpl
    ): ChatRepository
}
