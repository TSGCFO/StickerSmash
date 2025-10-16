package com.ai.assistant.data.local.dao

import androidx.room.*
import com.ai.assistant.data.local.entity.ContextCacheEntity

/**
 * Data Access Object for context cache operations.
 *
 * Working Memory: Fast access to full conversation context.
 */
@Dao
interface ContextCacheDao {

    /**
     * Get cached context for a conversation.
     */
    @Query("SELECT * FROM context_cache WHERE conversationId = :conversationId")
    suspend fun getCachedContext(conversationId: String): ContextCacheEntity?

    /**
     * Check if cache exists and is fresh (within maxAge).
     */
    @Query(
        """
        SELECT * FROM context_cache
        WHERE conversationId = :conversationId
          AND lastUpdated > :minTimestamp
        """
    )
    suspend fun getFreshCache(conversationId: String, minTimestamp: Long): ContextCacheEntity?

    /**
     * Insert or update cached context.
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCache(cache: ContextCacheEntity)

    /**
     * Delete cached context for a conversation.
     */
    @Query("DELETE FROM context_cache WHERE conversationId = :conversationId")
    suspend fun deleteCache(conversationId: String)

    /**
     * Delete all stale caches (older than maxAge).
     */
    @Query("DELETE FROM context_cache WHERE lastUpdated < :maxAge")
    suspend fun deleteStaleCaches(maxAge: Long)

    /**
     * Clear all caches.
     */
    @Query("DELETE FROM context_cache")
    suspend fun clearAllCaches()
}
