package com.example.foodhub.domain.models

data class PizzaDomain(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String
)
