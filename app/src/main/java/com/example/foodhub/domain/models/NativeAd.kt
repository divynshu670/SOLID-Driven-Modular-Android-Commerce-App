package com.example.foodhub.domain.models

/**
 * Domain model representing a native ad card to be displayed in the pizza grid
 */
data class NativeAd(
    val id: String,
    val title: String,
    val description: String,
    val sponsorName: String,
    val backgroundColor: String = "#FFF3E0", // Default orange background
    val iconEmoji: String = "🎉" // Emoji for visual appeal
)
