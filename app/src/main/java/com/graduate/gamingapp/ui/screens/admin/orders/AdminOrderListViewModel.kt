package com.graduate.gamingapp.ui.screens.admin.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.Order
import com.graduate.gamingapp.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class OrderStatusTab(val label: String, val apiValue: String?) {
    ALL("All", null),
    PENDING("Pending", "PENDING"),
    PROCESSING("Processing", "PROCESSING"),
    SHIPPED("Shipped", "SHIPPED"),
    DELIVERED("Delivered", "DELIVERED"),
    CANCELLED("Cancelled", "CANCELLED")
}

data class AdminOrderListUiState(
    val isLoading: Boolean = false,
    val orders: List<Order> = emptyList(),
    val selectedTab: OrderStatusTab = OrderStatusTab.ALL,
    val error: String? = null,
    val updatingOrderId: String? = null
)

@HiltViewModel
class AdminOrderListViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminOrderListUiState())
    val uiState: StateFlow<AdminOrderListUiState> = _uiState.asStateFlow()

    init {
        loadOrders()
    }

    fun loadOrders() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getAllOrders(status = _uiState.value.selectedTab.apiValue).onSuccess { response ->
                _uiState.update { it.copy(isLoading = false, orders = response. orders) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun onTabChange(tab: OrderStatusTab) {
        _uiState.update { it.copy(selectedTab = tab) }
        loadOrders()
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        val oldOrders = _uiState.value.orders
        _uiState.update { state -> 
            state.copy(orders = state.orders.map { 
                if (it.orderId == orderId) it.copy(status = newStatus) else it 
            }) 
        }

        viewModelScope.launch {
            repository.updateOrderStatus(orderId, newStatus).onFailure { e ->
                _uiState.update { it.copy(orders = oldOrders, error = e.message) }
            }
        }
    }

    fun retry() {
        loadOrders()
    }
}
