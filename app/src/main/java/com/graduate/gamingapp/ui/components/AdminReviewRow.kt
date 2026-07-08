package com.graduate.gamingapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graduate.gamingapp.data.model.Review

@Composable
fun AdminReviewRow(
    review: Review,
    isProcessing: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color(0xFF1A1A2E),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (review.displayProductName.isNotBlank()) {
                Text(
                    text = review.displayProductName,
                    color = Color(0xFF06B6D4),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = review.displayUserName,
                    color = Color(0xFFF1F5F9),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                
                val formattedDate = try {
                    review.createdAt.take(10) // Simply show YYYY-MM-DD
                } catch (e: Exception) {
                    review.createdAt
                }
                Text(text = formattedDate, color = Color(0xFF94A3B8).copy(alpha = 0.8f), fontSize = 11.sp)
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            RatingBar(rating = review.rating.toDouble(), size = 12)
            
            review.comment?.let {
                if (it.isNotBlank()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = it,
                        color = Color(0xFF94A3B8),
                        fontSize = 13.sp,
                        maxLines = 3
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Approve", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    enabled = !isProcessing,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Reject", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
            
            if (isProcessing) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Color(0xFF7C3AED))
            }
        }
    }
}
