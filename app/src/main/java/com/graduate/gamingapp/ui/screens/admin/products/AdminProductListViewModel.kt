package com.graduate.gamingapp.ui.screens.admin.products

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.Product
import com.graduate.gamingapp.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminProductListUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val searchQuery: String = "",
    val currentPage: Int = 1,
    val totalPages: Int = 1,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val deleteSuccess: Boolean = false,
    val deletingProductId: String? = null
)

@HiltViewModel
class AdminProductListViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminProductListUiState())
    val uiState: StateFlow<AdminProductListUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, products = emptyList(), currentPage = 1, error = null) }
            fetchProducts()
        }
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(500)
            loadProducts()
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
        repository.getAllProducts(search = _uiState.value.searchQuery, page = page).onSuccess { response ->
            _uiState.update { it.copy(
                isLoading = false,
                isLoadingMore = false,
                products = if (append) it.products + response.products else response.products,
                currentPage = response.pagination.page,
                totalPages = response.pagination.totalPages
            ) }
        }.onFailure { e ->
            _uiState.update { it.copy(isLoading = false, isLoadingMore = false, error = e.message) }
        }
    }

    fun deleteProduct(productId: String) {
        val oldProducts = _uiState.value.products
        _uiState.update { it.copy(products = oldProducts.filter { p -> p.productId != productId }) }

        viewModelScope.launch {
            repository.deleteProduct(productId).onFailure { e ->
                _uiState.update { it.copy(products = oldProducts, error = e.message) }
            }
        }
    }

    fun retry() {
        loadProducts()
    }
}
