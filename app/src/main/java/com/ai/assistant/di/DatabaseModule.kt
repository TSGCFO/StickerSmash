package com.ai.assistant.di

import android.content.Context
import androidx.room.Room
import com.ai.assistant.data.local.dao.ContextCacheDao
import com.ai.assistant.data.local.dao.ConversationDao
import com.ai.assistant.data.local.dao.MessageDao
import com.ai.assistant.data.local.database.AiAssistantDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module for providing Room database dependencies.
 *
 * Single-user app advantage: Can use application-scoped singletons
 * without memory concerns.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAiAssistantDatabase(
        @ApplicationContext context: Context
    ): AiAssistantDatabase {
        return Room.databaseBuilder(
            context,
            AiAssistantDatabase::class.java,
            AiAssistantDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration() // For development; remove in production
            .build()
    }

    @Provides
    @Singleton
    fun provideConversationDao(database: AiAssistantDatabase): ConversationDao {
        return database.conversationDao()
    }

    @Provides
    @Singleton
    fun provideMessageDao(database: AiAssistantDatabase): MessageDao {
        return database.messageDao()
    }

    @Provides
    @Singleton
    fun provideContextCacheDao(database: AiAssistantDatabase): ContextCacheDao {
        return database.contextCacheDao()
    }
}
