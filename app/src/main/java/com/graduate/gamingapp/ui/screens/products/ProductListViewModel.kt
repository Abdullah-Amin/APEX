package com.graduate.gamingapp.ui.screens.products

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.Category
import com.graduate.gamingapp.data.model.Product
import com.graduate.gamingapp.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductListUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val selectedCategoryId: String? = null,
    val inStockOnly: Boolean = false,
    val sortOption: SortOption = SortOption.NEWEST,
    val initialFilter: String? = null
)

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val repository: ProductRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    private val categoryId: String? = savedStateHandle["categoryId"]
    private val initialFilter: String? = savedStateHandle["initialFilter"]

    init {
        _uiState.update { it.copy(
            selectedCategoryId = categoryId,
            initialFilter = initialFilter
        ) }
        loadInitial()
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            repository.getCategories().onSuccess { cats ->
                _uiState.update { it.copy(categories = cats) }
            }
        }
    }

    fun loadInitial() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, products = emptyList(), currentPage = 1, error = null) }
            fetchProducts()
        }
    }

    fun loadMore() {
        val state = _uiState.value
        if (state.isLoadingMore || state.currentPage >= state.totalPages) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            fetchProducts(page = state.currentPage + 1, append = true)
        }
    }

    private suspend fun fetchProducts(page: Int = 1, append: Boolean = false) {
        val state = _uiState.value
        
        val sort = when (state.initialFilter) {
            "new_arrivals" -> "newest"
            "best_sellers" -> "rating"
            else -> state.sortOption.apiValue
        }

        val result = repository.getProducts(
            categoryId = state.selectedCategoryId,
            sort = sort,
            page = page,
            inStock = if (state.inStockOnly) true else null
        )

        result.onSuccess { response ->
            _uiState.update { it.copy(
                isLoading = false,
                isLoadingMore = false,
                products = if (append) it.products + response.products else response.products,
                currentPage = response.pagination.page,
                totalPages = response.pagination.totalPages
            ) }
        }.onFailure { e ->
            _uiState.update { it.copy(
                isLoading = false,
                isLoadingMore = false,
                error = e.message ?: "An error occurred"
            ) }
        }
    }

    fun applyFilters(categoryId: String?, minPrice: Double?, maxPrice: Double?, inStockOnly: Boolean) {
        _uiState.update { it.copy(
            selectedCategoryId = categoryId,
            inStockOnly = inStockOnly
        ) }
        loadInitial()
    }

    fun applySort(option: SortOption) {
        _uiState.update { it.copy(sortOption = option) }
        loadInitial()
    }

    fun clearFilters() {
        _uiState.update { it.copy(
            selectedCategoryId = null,
            inStockOnly = false
        ) }
        loadInitial()
    }

    fun retry() {
        loadInitial()
    }
}
