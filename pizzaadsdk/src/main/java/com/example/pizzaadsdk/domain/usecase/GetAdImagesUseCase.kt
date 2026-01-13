package com.example.pizzaadsdk.domain.usecase

import com.example.pizzaadsdk.domain.repository.AdRepository


class GetAdImagesUseCase(
    private val repository: AdRepository
) {
    suspend operator fun invoke() = repository.fetchAdImages()
}
