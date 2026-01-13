package com.example.foodhub.domain.usecases.auth

import com.example.foodhub.domain.models.UserDomain
import com.example.foodhub.domain.repository.AuthRepository
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): UserDomain? {
        return authRepository.getCurrentUserWithAddress()
    }
}
