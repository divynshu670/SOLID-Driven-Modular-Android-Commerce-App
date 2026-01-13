package com.example.foodhub.ui.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.foodhub.domain.models.NativeAd

/**
 * Composable for displaying a native ad card in the pizza grid
 * Every 4th item in the grid will be an ad card
 */
@Composable
fun NativeAdCard(
    ad: NativeAd,
    onAdClick: (NativeAd) -> Unit
) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .clickable(onClick = { onAdClick(ad) }),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .background(
                    color = parseColorString(ad.backgroundColor),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Small sponsored badge
            Text(
                text = ad.sponsorName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Row with icon + title
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = ad.iconEmoji,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(end = 8.dp)
                )

                Text(
                    text = ad.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Short description
            Text(
                text = ad.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // CTA (subtle)
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Text(
                    text = "Learn more",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Helper function to convert hex color string to Color object
 * Handles both #RRGGBB and #AARRGGBB formats
 */
private fun parseColorString(colorString: String): Color {
    return try {
        val colorLong = colorString.removePrefix("#").toLong(16)
        if (colorString.length == 7) {
            // #RRGGBB format
            Color(colorLong or 0xFF000000)
        } else {
            // #AARRGGBB format
            Color(colorLong)
        }
    } catch (e: Exception) {
        // Default to light orange if parsing fails
        Color(0xFFFFF3E0)
    }
}
