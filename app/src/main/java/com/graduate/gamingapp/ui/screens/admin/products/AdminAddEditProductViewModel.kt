package com.graduate.gamingapp.ui.screens.admin.products

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.graduate.gamingapp.data.model.*
import com.graduate.gamingapp.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AddEditField {
    NAME_EN, NAME_AR, DESC_EN, DESC_AR, PRICE, STOCK
}

enum class ToggleField {
    IS_FEATURED, IS_NEW_ARRIVAL
}

data class AdminAddEditUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null,
    val nameEn: String = "",
    val nameAr: String = "",
    val descriptionEn: String = "",
    val descriptionAr: String = "",
    val price: String = "",
    val currentStock: String = "",
    val status: String = "ACTIVE",
    val isFeatured: Boolean = false,
    val isNewArrival: Boolean = false,
    val selectedCategoryId: String = "",
    val existingImages: List<ProductImage> = emptyList(),
    val newImageUris: List<Uri> = emptyList(),
    val mainImageId: String? = null,
    val categories: List<Category> = emptyList(),
    val nameEnError: String? = null,
    val nameArError: String? = null,
    val priceError: String? = null,
    val stockError: String? = null,
    val categoryError: String? = null
)

@HiltViewModel
class AdminAddEditProductViewModel @Inject constructor(
    private val repository: ProductRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productId: String? = savedStateHandle["productId"]

    private val _uiState = MutableStateFlow(AdminAddEditUiState())
    val uiState: StateFlow<AdminAddEditUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            
            repository.getCategories().onSuccess { cats ->
                _uiState.update { it.copy(categories = cats) }
            }

            if (productId != null) {
                repository.getProductById(productId).onSuccess { product ->
                    _uiState.update { it.copy(
                        nameEn = product.nameEn,
                        nameAr = product.nameAr,
                        price = product.price.toString(),
                        currentStock = product.currentStock.toString(),
                        status = product.status,
                        isFeatured = product.isFeatured,
                        isNewArrival = product.isNewArrival,
                        selectedCategoryId = product.categoryId ?: "",
                        existingImages = product.images,
                        mainImageId = product.images.find { img -> img.isMain }?.imageId
                    ) }
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun onFieldChange(field: AddEditField, value: String) {
        _uiState.update { state ->
            when (field) {
                AddEditField.NAME_EN -> state.copy(nameEn = value, nameEnError = null)
                AddEditField.NAME_AR -> state.copy(nameAr = value, nameArError = null)
                AddEditField.DESC_EN -> state.copy(descriptionEn = value)
                AddEditField.DESC_AR -> state.copy(descriptionAr = value)
                AddEditField.PRICE -> state.copy(price = value, priceError = null)
                AddEditField.STOCK -> state.copy(currentStock = value, stockError = null)
            }
        }
    }

    fun onToggle(field: ToggleField, value: Boolean) {
        _uiState.update { state ->
            when (field) {
                ToggleField.IS_FEATURED -> state.copy(isFeatured = value)
                ToggleField.IS_NEW_ARRIVAL -> state.copy(isNewArrival = value)
            }
        }
    }

    fun onStatusChange(status: String) {
        _uiState.update { it.copy(status = status) }
    }

    fun onCategorySelect(categoryId: String) {
        _uiState.update { it.copy(selectedCategoryId = categoryId, categoryError = null) }
    }

    fun onImagesSelected(uris: List<Uri>) {
        _uiState.update { it.copy(newImageUris = it.newImageUris + uris) }
    }

    fun onRemoveNewImage(uri: Uri) {
        _uiState.update { it.copy(newImageUris = it.newImageUris - uri) }
    }

    fun onSetMainImage(imageId: String) {
        _uiState.update { it.copy(mainImageId = imageId) }
    }

    fun validateAndSave() {
        // Mocking save for now
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            kotlinx.coroutines.delay(2000)
            _uiState.update { it.copy(isSaving = false, saveSuccess = true) }
        }
    }

    fun onSaveConsumed() {
        _uiState.update { it.copy(saveSuccess = false) }
    }
}
