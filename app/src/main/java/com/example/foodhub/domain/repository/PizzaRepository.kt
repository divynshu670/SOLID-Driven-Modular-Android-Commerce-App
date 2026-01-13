package com.example.foodhub.domain.repository

import com.example.foodhub.domain.models.PizzaDomain
import com.example.foodhub.domain.util.Result

interface PizzaRepository {
    suspend fun getPizzas(): Result<List<PizzaDomain>>
}
