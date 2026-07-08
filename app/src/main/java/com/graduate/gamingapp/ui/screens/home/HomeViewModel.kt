package com.graduate.gamingapp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.HomeData
import com.graduate.gamingapp.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val data: HomeData) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: ProductRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                val categoriesDeferred = async { repository.getCategories() }
                val newArrivalsDeferred = async { repository.getProducts(sort = "newest", limit = 12) }
                val bestSellersDeferred = async { repository.getProducts(sort = "rating", limit = 12) }
                val featuredDeferred = async { repository.getProducts(limit = 12) }

                val results = awaitAll(
                    categoriesDeferred,
                    newArrivalsDeferred,
                    bestSellersDeferred,
                    featuredDeferred
                )

                val categoriesResult = results[0] as Result<List<com.graduate.gamingapp.data.model.Category>>
                val newArrivalsResult = results[1] as Result<com.graduate.gamingapp.data.model.ProductListResponse>
                val bestSellersResult = results[2] as Result<com.graduate.gamingapp.data.model.ProductListResponse>
                val featuredResult = results[3] as Result<com.graduate.gamingapp.data.model.ProductListResponse>

                if (categoriesResult.isSuccess && newArrivalsResult.isSuccess && 
                    bestSellersResult.isSuccess && featuredResult.isSuccess) {
                    
                    val homeData = HomeData(
                        categories = categoriesResult.getOrThrow(),
                        newArrivals = newArrivalsResult.getOrThrow().products,
                        bestSellers = bestSellersResult.getOrThrow().products,
                        featured = featuredResult.getOrThrow().products
                    )
                    _uiState.value = HomeUiState.Success(homeData)
                } else {
                    _uiState.value = HomeUiState.Error("Failed to load some sections")
                }
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "An unexpected error occurred")
            }
        }
    }

    fun retry() {
        loadHomeData()
    }
}
