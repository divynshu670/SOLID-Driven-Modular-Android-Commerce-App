package com.example.foodhub.domain.usecases.auth

import com.example.foodhub.domain.repository.AuthRepository
import com.example.foodhub.domain.util.Result
import javax.inject.Inject

class UpdateUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(uid: String, newAddress: String): Result<Unit> {
        if (uid.isEmpty() || newAddress.isEmpty()) {
            return Result.Error("UID and address cannot be empty")
        }
        return authRepository.updateUserAddress(uid, newAddress)
    }
}
