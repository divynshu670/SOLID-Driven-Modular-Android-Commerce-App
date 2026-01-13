package com.example.foodhub.data.remote

import com.example.foodhub.data.mappers.UserMappers.toDomain
import com.example.foodhub.domain.models.UserDomain
import com.example.foodhub.domain.repository.AuthRepository
import com.example.foodhub.domain.util.Result
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor() : AuthRepository {

    private val auth = Firebase.auth
    private val db = Firebase.firestore
    private val usersCollection = db.collection("users")

    override suspend fun loginWithEmail(email: String, password: String): Result<UserDomain> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.Error("User not found")
            Result.Success(getUserData(user.uid).toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Login failed")
        }
    }

    override suspend fun signUpWithEmail(
        name: String,
        email: String,
        password: String,
        address: String
    ): Result<UserDomain> {
        return try {
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user ?: return Result.Error("User creation failed")

            val newUser = User(user.uid, name, email, address)
            saveUserData(newUser)

            Result.Success(newUser.toDomain())
        } catch (e: Exception) {
            e.printStackTrace()
            Result.Error(e.message ?: "Signup failed")
        }
    }

    private suspend fun getUserData(uid: String): User {
        val document = usersCollection.document(uid).get().await()
        return document.toObject(User::class.java) ?: User(uid = uid)
    }

    private suspend fun saveUserData(user: User) {
        usersCollection.document(user.uid).set(user).await()
    }

    override suspend fun getCurrentUserWithAddress(): UserDomain? {
        val user = auth.currentUser
        return user?.let {
            try {
                // Fetch complete user data including address
                getUserData(it.uid).toDomain()
            } catch (e: Exception) {
                // Fallback if Firestore fetch fails
                User(it.uid, it.displayName ?: "", it.email ?: "", "").toDomain()
            }
        }
    }

    override fun signOut() {
        auth.signOut()
    }

    override suspend fun updateUserAddress(uid: String, newAddress: String): Result<Unit> {
        return try {
            usersCollection.document(uid)
                .update("address", newAddress)
                .await()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to update address")
        }
    }
}
