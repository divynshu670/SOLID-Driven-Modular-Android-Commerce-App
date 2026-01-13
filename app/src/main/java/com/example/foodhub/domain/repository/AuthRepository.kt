package com.example.foodhub.domain.repository

import com.example.foodhub.domain.models.UserDomain
import com.example.foodhub.domain.util.Result

interface AuthRepository {
    suspend fun loginWithEmail(email: String, password: String): Result<UserDomain>
    suspend fun signUpWithEmail(name: String, email: String, password: String, address: String): Result<UserDomain>
    suspend fun getCurrentUserWithAddress(): UserDomain?
    suspend fun updateUserAddress(uid: String, newAddress: String): Result<Unit>
    fun signOut()
}
