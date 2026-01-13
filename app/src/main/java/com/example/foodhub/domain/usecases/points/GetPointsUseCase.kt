package com.example.foodhub.domain.usecases.points

import com.example.foodhub.domain.repository.PointsRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class GetPointsUseCase @Inject constructor(
    private val repository: PointsRepository
) {
    val points: StateFlow<Int> = repository.points
}
