package com.example.foodhub.domain.repository

import kotlinx.coroutines.flow.StateFlow

interface PointsRepository {
    val points: StateFlow<Int>

    fun addPoints(amount: Int)
    /** Returns true if redemption succeeded (enough points) */
    fun redeemPoints(amount: Int): Boolean
    fun setPoints(amount: Int)
}
