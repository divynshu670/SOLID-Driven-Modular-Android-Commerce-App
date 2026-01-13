package com.example.foodhub.domain.util

sealed class Result<T> {
    class Success<T>(val data: T) : Result<T>()
    class Error<T>(val message: String) : Result<T>()
    class Loading<T> : Result<T>()
}
