package com.example.foodhub.domain.usecases.cart

import com.example.foodhub.domain.repository.CartRepository
import javax.inject.Inject

class ClearCartUseCase @Inject constructor(
    private val cartRepository: CartRepository
) {
    operator fun invoke() {
        cartRepository.clearCart()
    }
}
