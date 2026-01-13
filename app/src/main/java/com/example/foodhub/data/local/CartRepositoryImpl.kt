package com.example.foodhub.data.local

import com.example.foodhub.domain.models.CartItemDomain
import com.example.foodhub.domain.models.PizzaDomain
import com.example.foodhub.domain.repository.CartRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartRepositoryImpl @Inject constructor() : CartRepository {

    private val _cartItems = MutableStateFlow<List<CartItemDomain>>(emptyList())
    override val cartItems: StateFlow<List<CartItemDomain>> = _cartItems.asStateFlow()

    private val _totalPrice = MutableStateFlow(0.0)
    override val totalPrice: StateFlow<Double> = _totalPrice.asStateFlow()

    override fun addToCart(pizza: PizzaDomain) {
        _cartItems.update { currentList ->
            val existingIndex = currentList.indexOfFirst { it.pizza.id == pizza.id }
            if (existingIndex != -1) {
                // Update existing item
                currentList.toMutableList().apply {
                    val existingItem = this[existingIndex]
                    this[existingIndex] = existingItem.copy(quantity = existingItem.quantity + 1)
                }
            } else {
                // Add new item
                currentList + CartItemDomain(pizza)
            }
        }
        updateTotalPrice()
    }

    override fun updateQuantity(pizzaId: String, newQuantity: Int) {
        _cartItems.update { currentList ->
            val existingIndex = currentList.indexOfFirst { it.pizza.id == pizzaId }
            if (existingIndex != -1) {
                if (newQuantity > 0) {
                    // Update quantity
                    currentList.toMutableList().apply {
                        val existingItem = this[existingIndex]
                        this[existingIndex] = existingItem.copy(quantity = newQuantity)
                    }
                } else {
                    // Remove item
                    currentList.toMutableList().apply { removeAt(existingIndex) }
                }
            } else {
                currentList
            }
        }
        updateTotalPrice()
    }

    override fun clearCart() {
        _cartItems.value = emptyList()
        updateTotalPrice()
    }

    private fun updateTotalPrice() {
        _totalPrice.value = _cartItems.value.sumOf { it.totalPrice }
    }
}
