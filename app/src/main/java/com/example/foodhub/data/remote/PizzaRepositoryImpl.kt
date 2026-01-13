package com.example.foodhub.data.remote

import com.example.foodhub.data.local.PizzaDao
import com.example.foodhub.data.mappers.PizzaMappers.toDomain
import com.example.foodhub.data.mappers.PizzaMappers.toEntity
import com.example.foodhub.domain.models.PizzaDomain
import com.example.foodhub.domain.repository.PizzaRepository
import com.example.foodhub.domain.util.Result
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class PizzaRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val pizzaDao: PizzaDao
) : PizzaRepository {
    
    override suspend fun getPizzas(): Result<List<PizzaDomain>> {
        return try {
            // Fetch from network
            val remotePizzas = firestore.collection("pizzas")
                .get()
                .await()
                .toObjects(Pizza::class.java)

            // Cache to local DB
            pizzaDao.insertAll(remotePizzas.map { it.toEntity() })

            Result.Success(remotePizzas.map { it.toDomain() })
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to local database
            try {
                val localPizzas = pizzaDao.getAllPizzas().map { it.toDomain() }
                Result.Success(localPizzas)
            } catch (localError: Exception) {
                Result.Error(localError.message ?: "Failed to fetch pizzas")
            }
        }
    }
}
