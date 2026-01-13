package com.example.foodhub.domain.usecases.cart

import com.example.foodhub.domain.models.PizzaDomain
import com.example.foodhub.domain.repository.CartRepository
import javax.inject.Inject

class AddToCartUseCase @Inject constructor(
    private val cartRepository: CartRepository
) {
    operator fun invoke(pizza: PizzaDomain) {
        cartRepository.addToCart(pizza)
    }
}
