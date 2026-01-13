package com.example.foodhub.domain.usecases.auth

import com.example.foodhub.domain.models.UserDomain
import com.example.foodhub.domain.repository.AuthRepository
import com.example.foodhub.domain.util.Result
import javax.inject.Inject

class SignupUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        password: String,
        address: String
    ): Result<UserDomain> {
        if (name.isEmpty() || email.isEmpty() || password.isEmpty() || address.isEmpty()) {
            return Result.Error("All fields are required")
        }
        if (!email.contains("@")) {
            return Result.Error("Invalid email format")
        }
        if (password.length < 6) {
            return Result.Error("Password must be at least 6 characters")
        }
        return authRepository.signUpWithEmail(name, email, password, address)
    }
}
