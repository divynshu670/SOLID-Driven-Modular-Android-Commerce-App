package com.example.foodhub.ui.theme

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Typography

val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        ),
        headlineLarge = headlineLarge.copy(
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold
        ),
        headlineMedium = headlineMedium.copy(
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold
        ),
        bodyLarge = bodyLarge.copy(
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal
        ),
        bodyMedium = bodyMedium.copy(
            fontSize = 14.sp
        ),
        labelLarge = labelLarge.copy(
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    )
}
