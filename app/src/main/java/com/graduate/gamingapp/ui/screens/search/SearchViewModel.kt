package com.graduate.gamingapp.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.Product
import com.graduate.gamingapp.data.repository.ProductRepository
import com.graduate.gamingapp.ui.screens.products.SortOption
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val selectedCategoryId: String? = null,
    val inStockOnly: Boolean = false,
    val sortOption: SortOption = SortOption.NEWEST
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        
        searchJob?.cancel()
        if (query.length < 2) {
            _uiState.update { it.copy(products = emptyList(), isLoading = false) }
            return
        }

        searchJob = viewModelScope.launch {
            delay(500)
            loadInitial()
        }
    }

    fun loadInitial() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, currentPage = 1, error = null) }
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
        if (state.query.length < 2) return

        val result = repository.getProducts(
            search = state.query,
            categoryId = state.selectedCategoryId,
            sort = state.sortOption.apiValue,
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
}
