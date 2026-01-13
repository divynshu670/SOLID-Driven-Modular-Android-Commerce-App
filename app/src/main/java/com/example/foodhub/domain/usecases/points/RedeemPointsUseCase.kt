package com.example.foodhub.domain.usecases.points

import com.example.foodhub.domain.repository.PointsRepository
import javax.inject.Inject

class RedeemPointsUseCase @Inject constructor(
    private val repository: PointsRepository
) {
    /**
     * Redeem points, return discount dollars (e.g., 100 pts -> $5)
     */
    fun invoke(pointsToRedeem: Int): Double {
        val success = repository.redeemPoints(pointsToRedeem)
        return if (success) {
            // conversion: 100 points = $5
            (pointsToRedeem / 100) * 5.0
        } else {
            0.0
        }
    }
}
