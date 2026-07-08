package com.graduate.gamingapp.ui.screens.admin.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.Review
import com.graduate.gamingapp.data.repository.AdminRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminReviewUiState(
    val isLoading: Boolean = false,
    val reviews: List<Review> = emptyList(),
    val error: String? = null,
    val processingReviewId: String? = null
)

@HiltViewModel
class AdminReviewViewModel @Inject constructor(
    private val repository: AdminRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminReviewUiState())
    val uiState: StateFlow<AdminReviewUiState> = _uiState.asStateFlow()

    init {
        loadPendingReviews()
    }

    fun loadPendingReviews() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            repository.getPendingReviews().onSuccess { reviews ->
                _uiState.update { it.copy(isLoading = false, reviews = reviews) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun approveReview(reviewId: String) {
        processReview(reviewId, "APPROVED")
    }

    fun rejectReview(reviewId: String) {
        processReview(reviewId, "REJECTED")
    }

    private fun processReview(reviewId: String, status: String) {
        _uiState.update { it.copy(processingReviewId = reviewId) }
        viewModelScope.launch {
            repository.moderateReview(reviewId, status).onSuccess {
                _uiState.update { state -> 
                    state.copy(
                        processingReviewId = null,
                        reviews = state.reviews.filter { it.reviewId != reviewId }
                    )
                }
            }.onFailure { e ->
                _uiState.update { it.copy(processingReviewId = null, error = e.message) }
            }
        }
    }

    fun retry() {
        loadPendingReviews()
    }
}
