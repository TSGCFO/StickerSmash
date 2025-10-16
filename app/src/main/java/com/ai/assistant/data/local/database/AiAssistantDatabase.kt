package com.ai.assistant.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ai.assistant.data.local.dao.ContextCacheDao
import com.ai.assistant.data.local.dao.ConversationDao
import com.ai.assistant.data.local.dao.MessageDao
import com.ai.assistant.data.local.entity.ContextCacheEntity
import com.ai.assistant.data.local.entity.ConversationEntity
import com.ai.assistant.data.local.entity.MessageEntity

/**
 * Main Room database for AI Assistant application.
 *
 * Implements Episodic Memory (conversations/messages) and
 * Working Memory (context cache) storage.
 *
 * Semantic Memory is handled by Qdrant vector database.
 *
 * Version 1: Initial schema with conversations, messages, and context cache
 */
@Database(
    entities = [
        ConversationEntity::class,
        MessageEntity::class,
        ContextCacheEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AiAssistantDatabase : RoomDatabase() {

    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao
    abstract fun contextCacheDao(): ContextCacheDao

    companion object {
        const val DATABASE_NAME = "ai_assistant.db"
    }
}
