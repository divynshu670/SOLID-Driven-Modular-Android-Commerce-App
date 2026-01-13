package com.example.foodhub.domain.usecases.pizza

import com.example.foodhub.domain.models.PizzaDomain
import com.example.foodhub.domain.repository.PizzaRepository
import com.example.foodhub.domain.util.Result
import javax.inject.Inject

class GetPizzasUseCase @Inject constructor(
    private val pizzaRepository: PizzaRepository
) {
    suspend operator fun invoke(): Result<List<PizzaDomain>> {
        return pizzaRepository.getPizzas()
    }
}
