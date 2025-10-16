package com.ai.assistant.util

/**
 * A generic wrapper for operation results that can succeed or fail.
 *
 * Used throughout the app for consistent error handling in repositories and use cases.
 *
 * Clean Architecture pattern: Domain and data layers return Result,
 * presentation layer handles success/failure states.
 */
sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Exception, val message: String? = null) : Result<Nothing>()
    data object Loading : Result<Nothing>()

    val isSuccess: Boolean
        get() = this is Success

    val isError: Boolean
        get() = this is Error

    val isLoading: Boolean
        get() = this is Loading

    /**
     * Get data if success, otherwise null.
     */
    fun getOrNull(): T? {
        return when (this) {
            is Success -> data
            else -> null
        }
    }

    /**
     * Get data if success, otherwise throw exception.
     */
    fun getOrThrow(): T {
        return when (this) {
            is Success -> data
            is Error -> throw exception
            Loading -> throw IllegalStateException("Result is still loading")
        }
    }

    /**
     * Transform success value with given function.
     */
    inline fun <R> map(transform: (T) -> R): Result<R> {
        return when (this) {
            is Success -> Success(transform(data))
            is Error -> Error(exception, message)
            Loading -> Loading
        }
    }

    /**
     * Flat map for chaining operations that return Result.
     */
    inline fun <R> flatMap(transform: (T) -> Result<R>): Result<R> {
        return when (this) {
            is Success -> transform(data)
            is Error -> Error(exception, message)
            Loading -> Loading
        }
    }

    /**
     * Execute action on success.
     */
    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) {
            action(data)
        }
        return this
    }

    /**
     * Execute action on error.
     */
    inline fun onError(action: (Exception, String?) -> Unit): Result<T> {
        if (this is Error) {
            action(exception, message)
        }
        return this
    }

    /**
     * Execute action on loading.
     */
    inline fun onLoading(action: () -> Unit): Result<T> {
        if (this is Loading) {
            action()
        }
        return this
    }
}

/**
 * Create a Result from a suspending block that may throw exceptions.
 */
suspend fun <T> resultOf(block: suspend () -> T): Result<T> {
    return try {
        Result.Success(block())
    } catch (e: Exception) {
        Result.Error(e, e.message)
    }
}
