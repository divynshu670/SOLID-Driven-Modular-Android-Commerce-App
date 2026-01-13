package com.example.foodhub.ui.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodhub.domain.usecases.points.AddPointsUseCase
import com.example.foodhub.domain.usecases.points.GetPointsUseCase
import com.example.foodhub.domain.usecases.points.RedeemPointsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OfferWallViewModel @Inject constructor(
    private val getPointsUseCase: GetPointsUseCase,
    private val addPointsUseCase: AddPointsUseCase,
    private val redeemPointsUseCase: RedeemPointsUseCase
) : ViewModel() {

    val points: StateFlow<Int> = getPointsUseCase.points

    // Simple tasks list (id, title, points)
    val tasks = listOf(
        Triple("watch_video", "Watch pizza-making video", 50),
        Triple("install_partner", "Install partner app", 200),
        Triple("survey", "Complete pizza survey", 100),
        Triple("share_whatsapp", "Share app on WhatsApp", 25),
        Triple("rate_playstore", "Rate app on Play Store", 100)
    )

    fun completeTask(pointsAwarded: Int) {
        viewModelScope.launch { addPointsUseCase.invoke(pointsAwarded) }
    }

    /**
     * Redeem the given points amount. Returns discount dollars.
     */
    fun redeem(pointsToRedeem: Int): Double {
        return redeemPointsUseCase.invoke(pointsToRedeem)
    }
}
