package com.example.foodhub.domain.usecases.auth

import com.example.foodhub.domain.models.UserDomain
import com.example.foodhub.domain.repository.AuthRepository
import com.example.foodhub.domain.util.Result
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<UserDomain> {
        if (email.isEmpty() || password.isEmpty()) {
            return Result.Error("Email and password cannot be empty")
        }
        return authRepository.loginWithEmail(email, password)
    }
}
