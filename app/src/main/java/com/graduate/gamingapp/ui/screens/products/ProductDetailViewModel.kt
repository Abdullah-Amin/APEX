package com.graduate.gamingapp.ui.screens.products

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.ProductDetailData
import com.graduate.gamingapp.data.repository.CartRepository
import com.graduate.gamingapp.data.repository.ProductRepository
import com.graduate.gamingapp.data.repository.ReviewRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ProductDetailUiState {
    object Loading : ProductDetailUiState()
    data class Success(val data: ProductDetailData) : ProductDetailUiState()
    data class Error(val message: String) : ProductDetailUiState()
}

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
    private val reviewRepository: ReviewRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productId: String = savedStateHandle["productId"] ?: ""

    private val _uiState = MutableStateFlow<ProductDetailUiState>(ProductDetailUiState.Loading)
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    private val _isInCart = MutableStateFlow(false)
    val isInCart: StateFlow<Boolean> = _isInCart.asStateFlow()

    init {
        loadProductDetail()
    }

    fun loadProductDetail() {
        viewModelScope.launch {
            _uiState.value = ProductDetailUiState.Loading
            try {
                val productDeferred = async { productRepository.getProductById(productId) }
                val reviewsDeferred = async { reviewRepository.getProductReviews(productId) }

                val productResult = productDeferred.await()
                val reviewsResult = reviewsDeferred.await()

                if (productResult.isSuccess) {
                    _uiState.value = ProductDetailUiState.Success(
                        ProductDetailData(
                            product = productResult.getOrThrow(),
                            reviews = reviewsResult.getOrDefault(emptyList())
                        )
                    )
                } else {
                    val errorMessage = productResult.exceptionOrNull()?.message ?: "Failed to load product details"
                    _uiState.value = ProductDetailUiState.Error(errorMessage)
                }
            } catch (e: Exception) {
                _uiState.value = ProductDetailUiState.Error(e.message ?: "An unexpected error occurred")
            }
        }
    }

    fun onAddToCart() {
        viewModelScope.launch {
            cartRepository.addItem(productId, 1)
            _isInCart.value = true
        }
    }

    fun retry() {
        loadProductDetail()
    }
}
