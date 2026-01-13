package com.example.foodhub.domain.usecases.points

import com.example.foodhub.domain.repository.PointsRepository
import javax.inject.Inject

class AddPointsUseCase @Inject constructor(
    private val repository: PointsRepository
) {
    fun invoke(amount: Int) {
        repository.addPoints(amount)
    }
}
