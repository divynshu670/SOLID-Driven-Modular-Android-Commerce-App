package com.example.pizzaadsdk.domain.repository

import com.example.pizzaadsdk.domain.model.AdImage


interface AdRepository {
    suspend fun fetchAdImages(): List<AdImage>
}
