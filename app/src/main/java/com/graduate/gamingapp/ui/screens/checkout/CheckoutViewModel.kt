package com.graduate.gamingapp.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.OrderRequest
import com.graduate.gamingapp.data.model.PlaceOrderResponse
import com.graduate.gamingapp.data.repository.OrderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class CheckoutField {
    STREET, CITY, PROPERTY_NUMBER, FLOOR, NOTE, TEL
}

data class CheckoutUiState(
    val isLoading: Boolean = false,
    val orderSuccess: PlaceOrderResponse? = null,
    val error: String? = null,
    val street: String = "",
    val city: String = "",
    val propertyNumber: String = "",
    val floor: String = "",
    val note: String = "",
    val tel: String = "",
    val paymentMethod: String = "COD",
    val streetError: String? = null,
    val cityError: String? = null,
    val propertyNumberError: String? = null,
    val telError: String? = null
)

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val repository: OrderRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckoutUiState())
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    fun onFieldChange(field: CheckoutField, value: String) {
        _uiState.update { state ->
            when (field) {
                CheckoutField.STREET -> state.copy(street = value, streetError = null)
                CheckoutField.CITY -> state.copy(city = value, cityError = null)
                CheckoutField.PROPERTY_NUMBER -> state.copy(propertyNumber = value, propertyNumberError = null)
                CheckoutField.FLOOR -> state.copy(floor = value)
                CheckoutField.NOTE -> state.copy(note = value)
                CheckoutField.TEL -> state.copy(tel = value, telError = null)
            }
        }
    }

    fun onPaymentMethodChange(method: String) {
        _uiState.update { it.copy(paymentMethod = method) }
    }

    fun validateAndPlaceOrder() {
        if (!validateForm()) return

        val state = _uiState.value
        val request = OrderRequest(
            street = state.street,
            city = state.city,
            propertyNumber = state.propertyNumber,
            floor = state.floor.ifBlank { null },
            note = state.note.ifBlank { null },
            tel = state.tel,
            paymentMethod = state.paymentMethod
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.placeOrder(request).onSuccess { response ->
                _uiState.update { it.copy(isLoading = false, orderSuccess = response) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private fun validateForm(): Boolean {
        val state = _uiState.value
        var isValid = true

        if (state.street.isBlank()) {
            _uiState.update { it.copy(streetError = "Required") }
            isValid = false
        }
        if (state.city.isBlank()) {
            _uiState.update { it.copy(cityError = "Required") }
            isValid = false
        }
        if (state.propertyNumber.isBlank()) {
            _uiState.update { it.copy(propertyNumberError = "Required") }
            isValid = false
        }
        if (state.tel.isBlank() || state.tel.length < 10 || !state.tel.all { it.isDigit() }) {
            _uiState.update { it.copy(telError = "Invalid phone number") }
            isValid = false
        }

        return isValid
    }

    fun onOrderConsumed() {
        _uiState.update { it.copy(orderSuccess = null) }
    }
}
