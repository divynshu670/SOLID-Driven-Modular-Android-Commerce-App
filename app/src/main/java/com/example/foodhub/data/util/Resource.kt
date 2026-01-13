package com.example.foodhub.data.util

/**
 * A sealed class that represents the result of an asynchronous operation.
 * Can be Success, Error, or Loading state.
 */
sealed class Resource<T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error<T>(val message: String) : Resource<T>()
    class Loading<T> : Resource<T>()
}
