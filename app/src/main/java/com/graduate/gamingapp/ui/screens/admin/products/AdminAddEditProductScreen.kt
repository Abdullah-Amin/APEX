package com.graduate.gamingapp.ui.screens.admin.products

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.graduate.gamingapp.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddEditProductScreen(
    viewModel: AdminAddEditProductViewModel,
    onSaveSuccess: () -> Unit,
    onBackClick: () -> Unit
) {
    // TODO: Guard screen with role check in NavGraph
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.saveSuccess) {
        if (uiState.saveSuccess) {
            viewModel.onSaveConsumed()
            onSaveSuccess()
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        viewModel.onImagesSelected(uris)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.existingImages.isEmpty()) "Add Product" else "Edit Product") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    } else {
                        IconButton(onClick = { viewModel.validateAndSave() }) {
                            Icon(Icons.Default.Check, contentDescription = "Save")
                        }
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Basic Info
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionHeader(title = "Basic Info")
                    AdminTextField(
                        value = uiState.nameEn,
                        onValueChange = { viewModel.onFieldChange(AddEditField.NAME_EN, it) },
                        label = "Name (EN)*",
                        error = uiState.nameEnError
                    )
                    AdminTextField(
                        value = uiState.nameAr,
                        onValueChange = { viewModel.onFieldChange(AddEditField.NAME_AR, it) },
                        label = "Name (AR)*",
                        error = uiState.nameArError
                    )
                    AdminTextField(
                        value = uiState.descriptionEn,
                        onValueChange = { viewModel.onFieldChange(AddEditField.DESC_EN, it) },
                        label = "Description (EN)",
                        singleLine = false,
                        maxLines = 4
                    )
                }
            }

            // Pricing & Stock
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    SectionHeader(title = "Pricing & Stock")
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        AdminTextField(
                            value = uiState.price,
                            onValueChange = { viewModel.onFieldChange(AddEditField.PRICE, it) },
                            label = "Price*",
                            error = uiState.priceError,
                            keyboardType = KeyboardType.Decimal,
                            modifier = Modifier.weight(1f)
                        )
                        AdminTextField(
                            value = uiState.currentStock,
                            onValueChange = { viewModel.onFieldChange(AddEditField.STOCK, it) },
                            label = "Stock*",
                            error = uiState.stockError,
                            keyboardType = KeyboardType.Number,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Status & Toggles
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = "Status")
                    
                    var expandedStatus by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = expandedStatus,
                        onExpandedChange = { expandedStatus = !expandedStatus }
                    ) {
                        OutlinedTextField(
                            value = uiState.status,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Status") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedStatus) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        ExposedDropdownMenu(
                            expanded = expandedStatus,
                            onDismissRequest = { expandedStatus = false }
                        ) {
                            listOf("ACTIVE", "INACTIVE").forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status) },
                                    onClick = {
                                        viewModel.onStatusChange(status)
                                        expandedStatus = false
                                    }
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = uiState.isFeatured,
                            onCheckedChange = { viewModel.onToggle(ToggleField.IS_FEATURED, it) }
                        )
                        Text("Featured Product")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = uiState.isNewArrival,
                            onCheckedChange = { viewModel.onToggle(ToggleField.IS_NEW_ARRIVAL, it) }
                        )
                        Text("New Arrival")
                    }
                }
            }

            // Category
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = "Category")
                    var expandedCat by remember { mutableStateOf(false) }
                    val selectedCategoryName = uiState.categories.find { it.categoryId == uiState.selectedCategoryId }?.nameEn ?: "Select Category"
                    
                    ExposedDropdownMenuBox(
                        expanded = expandedCat,
                        onExpandedChange = { expandedCat = !expandedCat }
                    ) {
                        OutlinedTextField(
                            value = selectedCategoryName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category*") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCat) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                            shape = RoundedCornerShape(12.dp),
                            isError = uiState.categoryError != null
                        )
                        ExposedDropdownMenu(
                            expanded = expandedCat,
                            onDismissRequest = { expandedCat = false }
                        ) {
                            uiState.categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat.nameEn) },
                                    onClick = {
                                        viewModel.onCategorySelect(cat.categoryId)
                                        expandedCat = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Images
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionHeader(title = "Images")
                    Text("Tap image to set as main", fontSize = 12.sp, color = Color.Gray)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(uiState.existingImages) { img ->
                            Box {
                                AsyncImage(
                                    model = img.url,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(
                                            width = if (img.imageId == uiState.mainImageId) 2.dp else 0.dp,
                                            color = Color(0xFF7C3AED),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { viewModel.onSetMainImage(img.imageId) },
                                    contentScale = ContentScale.Crop
                                )
                                // TODO: Add remove button for existing images
                            }
                        }
                        items(uiState.newImageUris) { uri ->
                            Box {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(RoundedCornerShape(12.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                IconButton(
                                    onClick = { viewModel.onRemoveNewImage(uri) },
                                    modifier = Modifier.size(24.dp).align(Alignment.TopEnd)
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.Red)
                                }
                            }
                        }
                        item {
                            Surface(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clickable { imagePicker.launch("image/*") },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.LightGray.copy(alpha = 0.2f),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color.Gray)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.padding(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            isError = error != null,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            singleLine = singleLine,
            maxLines = maxLines
        )
        if (error != null) {
            Text(text = error, color = Color.Red, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp, top = 2.dp))
        }
    }
}
