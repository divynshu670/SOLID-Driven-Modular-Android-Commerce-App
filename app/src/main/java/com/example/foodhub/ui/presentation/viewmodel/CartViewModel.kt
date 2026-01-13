package com.example.foodhub.ui.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.foodhub.domain.models.CartItemDomain
import com.example.foodhub.domain.models.PizzaDomain
import com.example.foodhub.domain.usecases.cart.AddToCartUseCase
import com.example.foodhub.domain.usecases.cart.ClearCartUseCase
import com.example.foodhub.domain.usecases.cart.UpdateCartUseCase
import com.example.foodhub.ui.base.BaseViewModel

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val addToCartUseCase: AddToCartUseCase,
    private val updateCartUseCase: UpdateCartUseCase,
    private val clearCartUseCase: ClearCartUseCase,
    private val cartRepository: com.example.foodhub.domain.repository.CartRepository
) : BaseViewModel() {

    val cartItems: StateFlow<List<CartItemDomain>> = cartRepository.cartItems
    val totalPrice: StateFlow<Double> = cartRepository.totalPrice

    // Points feature removed; applied discount remains for future use
    private val _appliedDiscount = MutableStateFlow(0.0)
    val appliedDiscount: StateFlow<Double> = _appliedDiscount.asStateFlow()

    fun addToCart(pizza: PizzaDomain) {
        viewModelScope.launch {
            addToCartUseCase(pizza)
        }
    }

    fun updateQuantity(pizzaId: String, newQuantity: Int) {
        viewModelScope.launch {
            updateCartUseCase(pizzaId, newQuantity)
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            clearCartUseCase()
        }
    }

    /**
     * Apply discount from redeemed points
     * @param discountAmount The discount amount in dollars
     */
    fun applyPointsDiscount(discountAmount: Double) {
        _appliedDiscount.value = discountAmount
    }

    /**
     * Alias to apply a generic discount amount
     */
    fun applyDiscount(amount: Double) {
        applyPointsDiscount(amount)
    }

    /**
     * Clear the applied discount
     */
    fun clearDiscount() {
        _appliedDiscount.value = 0.0
    }

    /**
     * Get final total with discount applied
     */
    fun getFinalTotal(currentTotal: Double): Double {
        return maxOf(0.0, currentTotal - _appliedDiscount.value)
    }

    /**
     * Redeem 100 points for a $5 flat discount. Returns whether redemption succeeded.
     */
    // Offerwall redemption removed; keep helper to apply discounts directly

    /**
     * Get total using the observable `totalPrice` state
     */
    fun getTotal(): Double {
        return getFinalTotal(totalPrice.value)
    }
}