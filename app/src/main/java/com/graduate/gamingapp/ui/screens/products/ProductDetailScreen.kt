package com.graduate.gamingapp.ui.screens.products

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.graduate.gamingapp.data.model.Product
import com.graduate.gamingapp.data.model.Review
import com.graduate.gamingapp.ui.components.RatingBar
import com.graduate.gamingapp.ui.components.SectionHeader
import com.graduate.gamingapp.ui.components.StockBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    viewModel: ProductDetailViewModel,
    onBackClick: () -> Unit,
    onCartClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isInCart by viewModel.isInCart.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            val title = (uiState as? ProductDetailUiState.Success)?.data?.product?.nameEn ?: ""
            TopAppBar(
                title = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (uiState is ProductDetailUiState.Success) {
                val product = (uiState as ProductDetailUiState.Success).data.product
                ProductBottomBar(
                    stock = product.currentStock,
                    isInCart = isInCart,
                    onAddToCart = { viewModel.onAddToCart() },
                    onCartClick = onCartClick
                )
            }
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = Color(0xFFF8F9FA) // Light theme background
        ) {
            when (val state = uiState) {
                is ProductDetailUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFF7C3AED))
                    }
                }
                is ProductDetailUiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(state.message)
                        Button(onClick = { viewModel.retry() }) {
                            Text("Retry")
                        }
                    }
                }
                is ProductDetailUiState.Success -> {
                    ProductDetailContent(state.data.product, state.data.reviews)
                }
            }
        }
    }
}

@Composable
fun ProductDetailContent(product: Product, reviews: List<Review>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Image Gallery
        item {
            ImageGallery(product.images.sortedByDescending { it.isMain }.map { it.url })
        }

        // Product Info
        item {
            ProductInfo(product, reviews.size)
        }

        // Description
        item {
            ExpandableDescription(product.descriptionEn ?: "No description available.")
        }

        // Reviews
        item {
            SectionHeader(title = "Reviews (${reviews.size})")
        }

        if (reviews.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No reviews yet", color = Color.Gray)
                }
            }
        } else {
            items(reviews) { review ->
                ReviewItem(review)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = Color.LightGray.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
fun ImageGallery(urls: List<String>) {
    if (urls.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { urls.size })
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        ) { page ->
            AsyncImage(
                model = urls[page],
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        
        if (urls.size > 1) {
            Row(
                Modifier
                    .height(32.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(urls.size) { iteration ->
                    val color = if (pagerState.currentPage == iteration) Color(0xFF7C3AED) else Color.LightGray
                    Box(
                        modifier = Modifier
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(color)
                            .size(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ProductInfo(product: Product, reviewCount: Int) {
    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = product.nameEn,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "$${String.format("%.2f", product.price)}",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF7C3AED)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(verticalAlignment = Alignment.CenterVertically) {
            RatingBar(rating = product.averageRating, size = 16)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "($reviewCount reviews)", color = Color(0xFF06B6D4), fontSize = 14.sp)
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        StockBadge(stock = product.currentStock)
        
        product.category?.let { category ->
            Spacer(modifier = Modifier.height(8.dp))
            AssistChip(
                onClick = {},
                label = { Text(category.nameEn) },
                colors = AssistChipDefaults.assistChipColors(labelColor = Color(0xFF06B6D4))
            )
        }
    }
}

@Composable
fun ExpandableDescription(description: String) {
    var expanded by remember { mutableStateOf(false) }
    
    Column(modifier = Modifier.padding(16.dp)) {
        SectionHeader(title = "Description")
        
        Text(
            text = description,
            color = Color(0xFF64748B),
            maxLines = if (expanded) Int.MAX_VALUE else 3,
            overflow = TextOverflow.Ellipsis
        )
        
        TextButton(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Show less" else "Show more", color = Color(0xFF7C3AED))
        }
    }
}

@Composable
fun ReviewItem(review: Review) {
    Column(modifier = Modifier.padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = review.userName ?: "Anonymous", fontWeight = FontWeight.Bold)
            Text(text = review.createdAt, color = Color.Gray, fontSize = 12.sp)
        }
        
        RatingBar(rating = review.rating.toDouble(), size = 12)
        
        review.comment?.let {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = it, color = Color(0xFF64748B), fontSize = 14.sp)
        }
    }
}

@Composable
fun ProductBottomBar(
    stock: Int,
    isInCart: Boolean,
    onAddToCart: () -> Unit,
    onCartClick: () -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp)
        ) {
            if (stock == 0) {
                Button(
                    onClick = {},
                    modifier = Modifier.fillMaxSize(),
                    enabled = false,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Out of Stock")
                }
            } else if (!isInCart) {
                Button(
                    onClick = onAddToCart,
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                ) {
                    Text("Add to Cart")
                }
            } else {
                OutlinedButton(
                    onClick = onCartClick,
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF7C3AED))
                ) {
                    Text("Go to Cart", color = Color(0xFF7C3AED))
                }
            }
        }
    }
}
