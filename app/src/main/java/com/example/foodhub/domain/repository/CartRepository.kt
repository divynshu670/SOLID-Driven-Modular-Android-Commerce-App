package com.example.foodhub.domain.repository

import com.example.foodhub.domain.models.CartItemDomain
import com.example.foodhub.domain.models.PizzaDomain
import kotlinx.coroutines.flow.StateFlow

interface CartRepository {
    val cartItems: StateFlow<List<CartItemDomain>>
    val totalPrice: StateFlow<Double>
    
    fun addToCart(pizza: PizzaDomain)
    fun updateQuantity(pizzaId: String, newQuantity: Int)
    fun clearCart()
}
