package com.graduate.gamingapp.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class RegisterUiState {
    object Idle : RegisterUiState()
    object Loading : RegisterUiState()
    data class Success(val role: String) : RegisterUiState()
    data class Error(val message: String) : RegisterUiState()
}

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<RegisterUiState>(RegisterUiState.Idle)
    val uiState = _uiState.asStateFlow()

    fun register(firstName: String, lastName: String, email: String, password: String, confirmPass: String) {
        if (firstName.isBlank() || lastName.isBlank() || email.isBlank() || password.isBlank()) {
            _uiState.value = RegisterUiState.Error("Please fill all fields")
            return
        }

        if (password != confirmPass) {
            _uiState.value = RegisterUiState.Error("Passwords do not match")
            return
        }

        viewModelScope.launch {
            _uiState.value = RegisterUiState.Loading
            repository.register(firstName, lastName, email, password)
                .onSuccess { user ->
                    _uiState.value = RegisterUiState.Success(user.role)
                }
                .onFailure { error ->
                    _uiState.value = RegisterUiState.Error(error.message ?: "An error occurred")
                }
        }
    }

    fun resetState() {
        _uiState.value = RegisterUiState.Idle
    }
}
