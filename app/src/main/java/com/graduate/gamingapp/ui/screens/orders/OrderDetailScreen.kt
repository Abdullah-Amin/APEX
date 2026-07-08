package com.graduate.gamingapp.ui.screens.orders

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.graduate.gamingapp.data.model.Order
import com.graduate.gamingapp.data.model.OrderItem
import com.graduate.gamingapp.ui.components.OrderStatusChip
import com.graduate.gamingapp.ui.components.RatingBar
import com.graduate.gamingapp.ui.components.SectionHeader
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailScreen(
    viewModel: OrderDetailViewModel,
    onWriteReviewClick: (orderItemId: String, productName: String) -> Unit,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            val title = (uiState as? OrderDetailUiState.Success)?.detail?.orderId?.takeLast(6)?.uppercase() ?: ""
            TopAppBar(
                title = { Text(if (title.isNotEmpty()) "Order #$title" else "Order Detail") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    (uiState as? OrderDetailUiState.Success)?.let {
                        OrderStatusChip(status = it.detail.status)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            )
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = Color(0xFFF8F9FA)
        ) {
            when (val state = uiState) {
                is OrderDetailUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF7C3AED))
                    }
                }
                is OrderDetailUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(state.message)
                        Button(onClick = { viewModel.retry() }) {
                            Text("Retry")
                        }
                    }
                }
                is OrderDetailUiState.Success -> {
                    OrderDetailContent(
                        detail = state.detail,
                        onWriteReviewClick = onWriteReviewClick
                    )
                }
            }
        }
    }
}

@Composable
fun OrderDetailContent(
    detail: Order,
    onWriteReviewClick: (String, String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Summary Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val formattedDate = try {
                        val date = ZonedDateTime.parse(detail.createdAt)
                        date.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm"))
                    } catch (e: Exception) {
                        detail.createdAt
                    }
                    
                    OrderDetailRow(label = "Date", value = formattedDate)
                    OrderDetailRow(label = "Payment", value = detail.paymentMethod)
                    OrderDetailRow(
                        label = "Total",
                        value = "$${String.format("%.2f", detail.totalPrice)}",
                        valueColor = Color(0xFF7C3AED),
                        isBold = true
                    )
                }
            }
        }

        // Shipping Address
        item {
            SectionHeader(title = "Shipping Address")
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = "${detail.street}, Property ${detail.propertyNumber}", fontWeight = FontWeight.Medium)
                    detail.floor?.let { Text(text = "Floor $it", color = Color.Gray) }
                    Text(text = detail.city)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Tel: ${detail.tel}", fontSize = 13.sp)
                    detail.tel2?.let { Text(text = "Tel 2: $it", fontSize = 13.sp) }
                    detail.note?.let {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Note: $it", fontSize = 13.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Items
        item {
            SectionHeader(title = "Items")
        }

        detail.items?.let { itemsList ->
            items(itemsList) { item ->
                OrderItemRow(item = item, onWriteReviewClick = onWriteReviewClick)
            }
        }
        
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun OrderItemRow(item: OrderItem, onWriteReviewClick: (String, String) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.mainImageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.nameEn, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(text = "x${item.quantity} @ $${item.priceAtTime}", fontSize = 12.sp, color = Color.Gray)
                Text(text = "$${String.format("%.2f", item.quantity * item.priceAtTime)}", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF7C3AED))
            }
            
            // Note: Review logic might need backend data alignment
            TextButton(onClick = { onWriteReviewClick(item.orderItemId, item.nameEn) }) {
                Text("Write Review", color = Color(0xFF06B6D4))
            }
        }
    }
}

@Composable
fun OrderDetailRow(label: String, value: String, valueColor: Color = Color(0xFF1A1A1A), isBold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = Color.Gray)
        Text(
            text = value,
            color = valueColor,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium
        )
    }
}
