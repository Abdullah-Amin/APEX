package com.graduate.gamingapp.ui.screens.admin.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graduate.gamingapp.data.model.DashboardStats
import com.graduate.gamingapp.ui.components.AdminStatCard
import com.graduate.gamingapp.ui.components.SectionHeader
import com.graduate.gamingapp.ui.components.StockBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminDashboardViewModel,
    onProductsClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onReviewsClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onLogoutClick: () -> Unit
) {
    // TODO: Guard screen with role check in NavGraph
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard") },
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { padding ->
        Surface(
            modifier = Modifier.fillMaxSize().padding(padding),
            color = Color(0xFFF8F9FA)
        ) {
            when (val state = uiState) {
                is AdminDashboardUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF7C3AED))
                    }
                }
                is AdminDashboardUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(state.message)
                        Button(onClick = { viewModel.retry() }) { Text("Retry") }
                    }
                }
                is AdminDashboardUiState.Success -> {
                    DashboardContent(
                        stats = state.stats,
                        onProductsClick = onProductsClick,
                        onOrdersClick = onOrdersClick,
                        onReviewsClick = onReviewsClick,
                        onProductClick = onProductClick
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardContent(
    stats: DashboardStats,
    onProductsClick: () -> Unit,
    onOrdersClick: () -> Unit,
    onReviewsClick: () -> Unit,
    onProductClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Stats Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    AdminStatCard(
                        label = "Total Orders",
                        value = stats.totalOrders.toString(),
                        icon = Icons.Default.ShoppingBag,
                        statColor = Color(0xFF06B6D4)
                    )
                    AdminStatCard(
                        label = "Revenue",
                        value = "$${stats.totalRevenue}",
                        icon = Icons.Default.Payments,
                        statColor = Color(0xFF10B981)
                    )
                }
                AdminStatCard(
                    label = "Pending Reviews",
                    value = stats.pendingReviewsCount.toString(),
                    icon = Icons.Default.RateReview,
                    statColor = Color(0xFFF59E0B)
                )
            }
        }

        // Manage Navigation
        item {
            SectionHeader(title = "Manage")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { NavCard("Products", Icons.Default.Inventory, onProductsClick) }
                item { NavCard("Orders", Icons.Default.ListAlt, onOrdersClick) }
                item { NavCard("Reviews", Icons.Default.RateReview, onReviewsClick) }
            }
        }

        // Low Stock Alerts
        if (stats.lowStockProducts.isNotEmpty()) {
            item {
                SectionHeader(title = "Low Stock Alerts")
            }
            items(stats.lowStockProducts) { product ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onProductClick(product.productId) },
                    color = Color.White,
                    shape = RoundedCornerShape(12.dp),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = product.nameEn, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Column(horizontalAlignment = Alignment.End) {
                            StockBadge(stock = product.currentStock)
                            Text(text = "${product.currentStock} remaining", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NavCard(label: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(width = 120.dp, height = 80.dp)
            .clickable { onClick() },
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Color(0xFF7C3AED))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
