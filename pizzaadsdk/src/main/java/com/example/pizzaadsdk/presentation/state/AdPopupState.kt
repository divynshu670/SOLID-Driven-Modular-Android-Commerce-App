package com.example.pizzaadsdk.presentation.state

import com.example.pizzaadsdk.domain.model.AdImage


data class AdPopupState(
    val isVisible: Boolean = false,
    val ads: List<AdImage> = emptyList(),
    val currentIndex: Int = 0
)
