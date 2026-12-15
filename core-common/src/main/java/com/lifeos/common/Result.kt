package com.lifeos.common

/**
 * Represents a result of an operation that can either be a success with a value
 * or a failure with an exception.
 * 
 * Used throughout the app for consistent error handling without exceptions.
 */
sealed class Result<T> {
    data class Success<T>(val value: T) : Result<T>()
    data class Failure(val exception: Throwable) : Result<Nothing>()
    
    companion object {
        fun <T> success(value: T): Result<T> = Success(value)
        fun <T> failure(exception: Throwable): Result<T> = Failure(exception) as Result<T>
    }
    
    @Suppress("UNCHECKED_CAST")
    fun <R> map(transform: (T) -> R): Result<R> = when (this) {
        is Success -> Success(transform(value))
        is Failure -> this as Result<R>
    }
    
    @Suppress("UNCHECKED_CAST")
    fun <R> flatMap(transform: (T) -> Result<R>): Result<R> = when (this) {
        is Success -> transform(value)
        is Failure -> this as Result<R>
    }
    
    fun onSuccess(action: (T) -> Unit): Result<T> = when (this) {
        is Success -> { action(value); this }
        is Failure -> this
    }
    
    fun onFailure(action: (Throwable) -> Unit): Result<T> = when (this) {
        is Success -> this
        is Failure -> { action(exception); this }
    }
    
    fun getOrElse(default: () -> T): T = when (this) {
        is Success -> value
        is Failure -> default()
    }

    fun getOrThrow(): T = when (this) {
        is Success -> value
        is Failure -> throw exception
    }

    /**
     * Returns the encapsulated value if this is a [Success], or null if this is a [Failure].
     */
    fun getOrNull(): T? = when (this) {
        is Success -> value
        is Failure -> null
    }

    /**
     * Returns the encapsulated exception if this is a [Failure], or null if this is a [Success].
     */
    fun exceptionOrNull(): Throwable? = when (this) {
        is Success -> null
        is Failure -> exception
    }

    /**
     * True when this instance is a [Success].
     */
    val isSuccess: Boolean get() = this is Success

    /**
     * True when this instance is a [Failure].
     */
    val isFailure: Boolean get() = this is Failure
}
