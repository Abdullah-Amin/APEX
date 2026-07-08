package com.graduate.gamingapp.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarHalf
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.floor

@Composable
fun RatingBar(
    rating: Double,
    maxStars: Int = 5,
    size: Int = 16
) {
    val filledStars = floor(rating).toInt()
    val hasHalfStar = (rating - filledStars) >= 0.5
    val emptyStars = maxStars - filledStars - (if (hasHalfStar) 1 else 0)

    Row {
        repeat(filledStars) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(size.dp)
            )
        }
        if (hasHalfStar) {
            Icon(
                imageVector = Icons.Default.StarHalf,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(size.dp)
            )
        }
        repeat(emptyStars) {
            Icon(
                imageVector = Icons.Default.StarOutline,
                contentDescription = null,
                tint = Color(0xFFF59E0B),
                modifier = Modifier.size(size.dp)
            )
        }
    }
}
