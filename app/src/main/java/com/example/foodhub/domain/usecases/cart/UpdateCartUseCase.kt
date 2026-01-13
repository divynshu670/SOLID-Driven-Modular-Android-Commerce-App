package com.example.foodhub.domain.usecases.cart

import com.example.foodhub.domain.repository.CartRepository
import javax.inject.Inject

class UpdateCartUseCase @Inject constructor(
    private val cartRepository: CartRepository
) {
    operator fun invoke(pizzaId: String, newQuantity: Int) {
        cartRepository.updateQuantity(pizzaId, newQuantity)
    }
}
