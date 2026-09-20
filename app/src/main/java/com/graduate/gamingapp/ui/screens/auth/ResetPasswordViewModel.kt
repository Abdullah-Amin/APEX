package com.graduate.gamingapp.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class ResetPasswordUiState {
    object Idle : ResetPasswordUiState()
    object Loading : ResetPasswordUiState()
    data class Success(val message: String) : ResetPasswordUiState()
    data class Error(val message: String) : ResetPasswordUiState()
}

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<ResetPasswordUiState>(ResetPasswordUiState.Idle)
    val uiState: StateFlow<ResetPasswordUiState> = _uiState.asStateFlow()

    fun resetPassword(email: String, token: String, password: String) {
        if (password.length < 6) {
            _uiState.value = ResetPasswordUiState.Error("Password must be at least 6 characters")
            return
        }

        viewModelScope.launch {
            _uiState.value = ResetPasswordUiState.Loading
            repository.resetPassword(email, token, password).onSuccess { response ->
                _uiState.value = ResetPasswordUiState.Success(response.message)
            }.onFailure { error ->
                _uiState.value = ResetPasswordUiState.Error(error.message ?: "Something went wrong")
            }
        }
    }

    fun resetState() {
        _uiState.value = ResetPasswordUiState.Idle
    }
}
