package com.graduate.gamingapp.ui.screens.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graduate.gamingapp.ui.components.FilterBottomSheet
import com.graduate.gamingapp.ui.components.ProductCard
import com.graduate.gamingapp.ui.components.SortDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel,
    onProductClick: (String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortDropdown by remember { mutableStateOf(false) }

    val activeFilterCount = remember(uiState) {
        listOf(
            uiState.selectedCategoryId != null,
            uiState.inStockOnly
        ).count { it }
    }

    Scaffold { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Search Bar
            SearchBar(
                query = uiState.query,
                onQueryChange = { viewModel.onQueryChange(it) },
                onSearch = { },
                active = false,
                onActiveChange = { },
                placeholder = { Text("Search games...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    Row {
                        if (uiState.query.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                        IconButton(onClick = { showFilterSheet = true }) {
                            BadgedBox(badge = {
                                if (activeFilterCount > 0) {
                                    Badge { Text(activeFilterCount.toString()) }
                                }
                            }) {
                                Icon(Icons.Default.FilterList, contentDescription = "Filter")
                            }
                        }
                        Box {
                            IconButton(onClick = { showSortDropdown = true }) {
                                Icon(Icons.Default.Sort, contentDescription = "Sort")
                            }
                            SortDropdown(
                                expanded = showSortDropdown,
                                selectedOption = uiState.sortOption,
                                onOptionSelected = {
                                    viewModel.applySort(it)
                                    showSortDropdown = false
                                },
                                onDismiss = { showSortDropdown = false }
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) { }

            // Results
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.query.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Start typing to search")
                        }
                    }
                    uiState.query.length < 2 -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Enter at least 2 characters")
                        }
                    }
                    uiState.isLoading && uiState.products.isEmpty() -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    uiState.products.isEmpty() -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("No results for '${uiState.query}'")
                            if (activeFilterCount > 0) {
                                Button(onClick = { viewModel.clearFilters() }) {
                                    Text("Clear Filters")
                                }
                            }
                        }
                    }
                    else -> {
                        val gridState = rememberLazyGridState()
                        
                        // Pagination Trigger
                        val shouldLoadMore = remember {
                            derivedStateOf {
                                val lastVisibleItemIndex = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                                lastVisibleItemIndex >= uiState.products.size - 4
                            }
                        }
                        
                        LaunchedEffect(shouldLoadMore.value) {
                            if (shouldLoadMore.value) {
                                viewModel.loadMore()
                            }
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            state = gridState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(uiState.products) { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onProductClick(product.productId) },
                                    modifier = Modifier.height(240.dp) // Fixed height to prevent collapse
                                )
                            }
                            
                            if (uiState.isLoadingMore) {
                                item(span = { GridItemSpan(2) }) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            categories = emptyList(),
            selectedCategoryId = uiState.selectedCategoryId,
            minPrice = null,
            maxPrice = null,
            inStockOnly = uiState.inStockOnly,
            onApply = { cat, min, max, stock ->
                viewModel.applyFilters(cat, min, max, stock)
                showFilterSheet = false
            },
            onClear = {
                viewModel.clearFilters()
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }
}
