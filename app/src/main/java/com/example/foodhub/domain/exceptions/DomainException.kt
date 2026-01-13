package com.example.foodhub.domain.exceptions

sealed class DomainException(message: String) : Exception(message) {
    class AuthException(message: String) : DomainException(message)
    class ValidationException(message: String) : DomainException(message)
    class NotFoundException(message: String) : DomainException(message)
    class NetworkException(message: String) : DomainException(message)
    class UnknownException(message: String) : DomainException(message)
}
