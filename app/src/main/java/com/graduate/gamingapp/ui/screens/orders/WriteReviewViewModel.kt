package com.graduate.gamingapp.ui.screens.orders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.repository.ReviewRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class WriteReviewUiState {
    object Idle : WriteReviewUiState()
    object Loading : WriteReviewUiState()
    object Success : WriteReviewUiState()
    data class Error(val message: String) : WriteReviewUiState()
}

@HiltViewModel
class WriteReviewViewModel @Inject constructor(
    private val repository: ReviewRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val orderItemId: String = savedStateHandle["orderItemId"] ?: ""
    val productName: String = savedStateHandle["productName"] ?: ""

    private val _uiState = MutableStateFlow<WriteReviewUiState>(WriteReviewUiState.Idle)
    val uiState: StateFlow<WriteReviewUiState> = _uiState.asStateFlow()

    private val _rating = MutableStateFlow(0)
    val rating: StateFlow<Int> = _rating.asStateFlow()

    private val _comment = MutableStateFlow("")
    val comment: StateFlow<String> = _comment.asStateFlow()

    fun onRatingChange(stars: Int) {
        _rating.value = stars
    }

    fun onCommentChange(text: String) {
        _comment.value = text
    }

    fun submitReview() {
        if (_rating.value == 0) return

        viewModelScope.launch {
            _uiState.value = WriteReviewUiState.Loading
            repository.submitReview(orderItemId, _rating.value, _comment.value)
                .onSuccess {
                    _uiState.value = WriteReviewUiState.Success
                }
                .onFailure { e ->
                    _uiState.value = WriteReviewUiState.Error(e.message ?: "Failed to submit review")
                }
        }
    }

    fun onSuccessConsumed() {
        _uiState.value = WriteReviewUiState.Idle
    }
}
