package com.graduate.gamingapp.ui.screens.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.Cart
import com.graduate.gamingapp.data.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CartUiState(
    val isLoading: Boolean = false,
    val cart: Cart? = null,
    val error: String? = null
)

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    init {
        loadCart()
    }

    fun loadCart() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            cartRepository.getCart().onSuccess { cart ->
                _uiState.update { it.copy(isLoading = false, cart = cart) }
                recomputeTotals()
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun incrementItem(productId: String, currentQty: Int, maxAvailable: Int) {
        if (currentQty >= maxAvailable) return
        updateItemOptimistically(productId, currentQty + 1)
    }

    fun decrementItem(productId: String, currentQty: Int) {
        if (currentQty <= 1) {
            removeItem(productId)
        } else {
            updateItemOptimistically(productId, currentQty - 1)
        }
    }

    private fun updateItemOptimistically(productId: String, newQty: Int) {
        val oldCart = _uiState.value.cart ?: return
        
        // Optimistic update
        val updatedItems = oldCart.items.map {
            if (it.productId == productId) it.copy(quantity = newQty) else it
        }
        _uiState.update { it.copy(cart = oldCart.copy(items = updatedItems)) }
        recomputeTotals()

        viewModelScope.launch {
            cartRepository.updateItem(productId, newQty).onFailure {
                // Revert on failure
                _uiState.update { it.copy(cart = oldCart) }
                recomputeTotals()
            }
        }
    }

    fun removeItem(productId: String) {
        val oldCart = _uiState.value.cart ?: return
        
        // Optimistic remove
        val updatedItems = oldCart.items.filter { it.productId != productId }
        _uiState.update { it.copy(cart = oldCart.copy(items = updatedItems)) }
        recomputeTotals()

        viewModelScope.launch {
            cartRepository.removeItem(productId).onFailure {
                _uiState.update { it.copy(cart = oldCart) }
                recomputeTotals()
            }
        }
    }

    private fun recomputeTotals() {
        val currentCart = _uiState.value.cart ?: return
        val subtotal = currentCart.items.sumOf { it.price * it.quantity }
        _uiState.update { it.copy(
            cart = currentCart.copy(
                subtotal = subtotal,
                discount = 0.0,
                total = subtotal
            )
        ) }
    }

    fun retry() {
        loadCart()
    }
}
