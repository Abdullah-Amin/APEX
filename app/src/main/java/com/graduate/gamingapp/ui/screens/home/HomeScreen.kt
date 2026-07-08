package com.graduate.gamingapp.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graduate.gamingapp.data.model.Category
import com.graduate.gamingapp.data.model.Product
import com.graduate.gamingapp.ui.components.CategoryChip
import com.graduate.gamingapp.ui.components.ProductCard
import com.graduate.gamingapp.ui.components.SectionHeader

private object HomeConstants {
    val Background = Color(0xFF0D0D0D)
    val Surface = Color(0xFF1A1A2E)
    val Primary = Color(0xFF7C3AED)
}

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onProductClick: (String) -> Unit,
    onSeeAllClick: (String) -> Unit,
    onCategoryClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = HomeConstants.Background
    ) {
        when (val state = uiState) {
            is HomeUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = HomeConstants.Primary)
                }
            }
            is HomeUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = state.message, color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedButton(
                        onClick = { viewModel.retry() },
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White)
                    ) {
                        Text(text = "Retry", color = Color.White)
                    }
                }
            }
            is HomeUiState.Success -> {
                HomeContent(
                    data = state.data,
                    onProductClick = onProductClick,
                    onSeeAllClick = onSeeAllClick,
                    onCategoryClick = onCategoryClick
                )
            }
        }
    }
}

@Composable
fun HomeContent(
    data: com.graduate.gamingapp.data.model.HomeData,
    onProductClick: (String) -> Unit,
    onSeeAllClick: (String) -> Unit,
    onCategoryClick: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp, top = 16.dp)
    ) {
        // Categories
        item {
            SectionHeader(title = "Categories")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(data.categories) { category ->
                    CategoryChip(
                        category = category,
                        onClick = { onCategoryClick(category.categoryId) }
                    )
                }
            }
        }

        // New Arrivals
        item {
            ProductSection(
                title = "New Arrivals",
                products = data.newArrivals,
                onSeeAll = { onSeeAllClick("new_arrivals") },
                onProductClick = onProductClick
            )
        }

        // Best Sellers
        item {
            ProductSection(
                title = "Best Sellers",
                products = data.bestSellers,
                onSeeAll = { onSeeAllClick("best_sellers") },
                onProductClick = onProductClick
            )
        }

        // Featured
        item {
            ProductSection(
                title = "Featured",
                products = data.featured,
                onSeeAll = { onSeeAllClick("featured") },
                onProductClick = onProductClick
            )
        }
    }
}

@Composable
fun ProductSection(
    title: String,
    products: List<Product>,
    onSeeAll: () -> Unit,
    onProductClick: (String) -> Unit
) {
    Column {
        SectionHeader(title = title, onSeeAllClick = onSeeAll)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(products) { product ->
                ProductCard(
                    product = product,
                    onClick = { onProductClick(product.productId) },
                    modifier = Modifier
                        .width(160.dp)
                        .height(240.dp) // Fixed height to prevent collapse in LazyRow
                )
            }
        }
    }
}
