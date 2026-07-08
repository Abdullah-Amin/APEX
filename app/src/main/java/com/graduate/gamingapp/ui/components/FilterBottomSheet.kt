package com.graduate.gamingapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graduate.gamingapp.data.model.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterBottomSheet(
    categories: List<Category>,
    selectedCategoryId: String?,
    minPrice: Double?,
    maxPrice: Double?,
    inStockOnly: Boolean,
    onApply: (categoryId: String?, minPrice: Double?, maxPrice: Double?, inStockOnly: Boolean) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var tempCategoryId by remember { mutableStateOf(selectedCategoryId) }
    var tempInStockOnly by remember { mutableStateOf(inStockOnly) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Filters", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                TextButton(onClick = onClear) {
                    Text("Clear All", color = Color.Gray)
                }
            }

            // Categories
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Category", fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { category ->
                        FilterChip(
                            selected = tempCategoryId == category.categoryId,
                            onClick = {
                                tempCategoryId = if (tempCategoryId == category.categoryId) null else category.categoryId
                            },
                            label = { Text(category.nameEn) }
                        )
                    }
                }
            }

            // Availability
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("In Stock Only", fontWeight = FontWeight.SemiBold)
                Switch(
                    checked = tempInStockOnly,
                    onCheckedChange = { tempInStockOnly = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF7C3AED))
                )
            }

            Button(
                onClick = {
                    onApply(tempCategoryId, null, null, tempInStockOnly)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
            ) {
                Text("Apply Filters", fontWeight = FontWeight.Bold)
            }
        }
    }
}
