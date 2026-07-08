package com.graduate.gamingapp.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OrderStatusChip(status: String) {
    val backgroundColor = when (status) {
        "PENDING" -> Color(0xFFF59E0B)    // Amber
        "PROCESSING" -> Color(0xFF3B82F6) // Blue
        "SHIPPED" -> Color(0xFF06B6D4)    // Cyan
        "DELIVERED" -> Color(0xFF10B981)  // Green
        "CANCELLED" -> Color(0xFFEF4444)  // Red
        "RETURNED" -> Color(0xFF94A3B8)   // Grey
        else -> Color.Gray
    }

    Surface(
        color = backgroundColor.copy(alpha = 0.15f),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, backgroundColor)
    ) {
        Text(
            text = status,
            color = backgroundColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
