package com.example.foodhub.domain.models

data class CartItemDomain(
    val pizza: PizzaDomain,
    val quantity: Int = 1
) {
    val totalPrice: Double get() = pizza.price * quantity
}
