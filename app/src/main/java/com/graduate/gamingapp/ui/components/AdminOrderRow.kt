package com.graduate.gamingapp.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.graduate.gamingapp.data.model.Order
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@Composable
fun AdminOrderRow(
    order: Order,
    onStatusChange: (String) -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { isExpanded = !isExpanded },
        color = Color(0xFF1A1A2E),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Order #${order.orderId.takeLast(6).uppercase()}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF1F5F9)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.ExpandMore else Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    
                    val customerName = order.customer?.let { "${it.firstName} ${it.lastName}" } ?: "Guest Customer"
                    Text(
                        text = customerName,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF94A3B8)
                    )

                    val formattedDate = try {
                        val date = ZonedDateTime.parse(order.createdAt)
                        date.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
                    } catch (e: Exception) {
                        order.createdAt
                    }
                    
                    Text(text = formattedDate, fontSize = 11.sp, color = Color(0xFF94A3B8).copy(alpha = 0.7f))
                    Text(
                        text = "$${String.format("%.2f", order.totalPrice)}",
                        fontSize = 15.sp,
                        color = Color(0xFF06B6D4),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Box {
                        val isInteractable = order.status != "DELIVERED" && order.status != "CANCELLED"
                        TextButton(
                            onClick = { if (isInteractable) showMenu = true },
                            enabled = isInteractable,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Unspecified)
                        ) {
                            OrderStatusChip(status = order.status)
                        }
                        
                        val nextStatuses = when (order.status) {
                            "PENDING" -> listOf("PROCESSING", "CANCELLED")
                            "PROCESSING" -> listOf("SHIPPED", "CANCELLED")
                            "SHIPPED" -> listOf("DELIVERED")
                            else -> emptyList()
                        }

                        if (nextStatuses.isNotEmpty()) {
                            DropdownMenu(
                                expanded = showMenu,
                                onDismissRequest = { showMenu = false },
                                modifier = Modifier.clip(RoundedCornerShape(8.dp))
                            ) {
                                nextStatuses.forEach { status ->
                                    DropdownMenuItem(
                                        text = { Text(status, color = Color.White) },
                                        onClick = {
                                            onStatusChange(status)
                                            showMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp)
                ) {
                    HorizontalDivider(color = Color(0xFF94A3B8).copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Shipping Details
                    Text(text = "Shipping Details", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Address: ${order.propertyNumber} ${order.street}${if (!order.floor.isNullOrBlank()) ", Floor ${order.floor}" else ""}, ${order.city}",
                        fontSize = 12.sp,
                        color = Color(0xFFF1F5F9)
                    )
                    order.note?.let {
                        if (it.isNotBlank()) {
                            Text(text = "Note: $it", fontSize = 12.sp, color = Color(0xFF94A3B8))
                        }
                    }
                    Text(text = "Phone: ${order.tel}${if (!order.tel2.isNullOrBlank()) " / ${order.tel2}" else ""}", fontSize = 12.sp, color = Color(0xFFF1F5F9))
                    Text(text = "Payment Method: ${order.paymentMethod}", fontSize = 12.sp, color = Color(0xFFF1F5F9))

                    Spacer(modifier = Modifier.height(12.dp))

                    // Customer Details
                    order.customer?.let {
                        Text(text = "Customer Info", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Email: ${it.email}", fontSize = 12.sp, color = Color(0xFFF1F5F9))
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Items List
                    Text(text = "Items", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
                    Spacer(modifier = Modifier.height(4.dp))
                    order.items?.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!item.mainImageUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = item.mainImageUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.nameEn, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFF1F5F9))
                                Text(text = "Qty: ${item.quantity} x $${item.priceAtTime}", fontSize = 11.sp, color = Color(0xFF94A3B8))
                            }
                        }
                    }
                }
            }
        }
    }
}
