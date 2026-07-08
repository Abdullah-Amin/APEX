package com.graduate.gamingapp.ui.screens.checkout

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graduate.gamingapp.ui.components.OrderSummaryCard
import com.graduate.gamingapp.ui.components.SectionHeader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    cartSubtotal: Double,
    cartDiscount: Double,
    cartTotal: Double,
    viewModel: CheckoutViewModel,
    onOrderSuccess: (orderId: String) -> Unit,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.orderSuccess) {
        uiState.orderSuccess?.let {
            onOrderSuccess(it.orderId)
            viewModel.onOrderConsumed()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = Color(0xFFF8F9FA)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item { SectionHeader(title = "Shipping Details") }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CheckoutTextField(
                            value = uiState.street,
                            onValueChange = { viewModel.onFieldChange(CheckoutField.STREET, it) },
                            label = "Street*",
                            error = uiState.streetError
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CheckoutTextField(
                                value = uiState.city,
                                onValueChange = { viewModel.onFieldChange(CheckoutField.CITY, it) },
                                label = "City*",
                                error = uiState.cityError,
                                modifier = Modifier.weight(1f)
                            )
                            CheckoutTextField(
                                value = uiState.propertyNumber,
                                onValueChange = { viewModel.onFieldChange(CheckoutField.PROPERTY_NUMBER, it) },
                                label = "Property #*",
                                error = uiState.propertyNumberError,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            CheckoutTextField(
                                value = uiState.floor,
                                onValueChange = { viewModel.onFieldChange(CheckoutField.FLOOR, it) },
                                label = "Floor (Optional)",
                                modifier = Modifier.weight(0.4f)
                            )
                            CheckoutTextField(
                                value = uiState.note,
                                onValueChange = { viewModel.onFieldChange(CheckoutField.NOTE, it) },
                                label = "Note (Optional)",
                                modifier = Modifier.weight(0.6f),
                                singleLine = false,
                                maxLines = 3
                            )
                        }

                        CheckoutTextField(
                            value = uiState.tel,
                            onValueChange = { viewModel.onFieldChange(CheckoutField.TEL, it) },
                            label = "Phone*",
                            error = uiState.telError,
                            keyboardType = KeyboardType.Phone
                        )
                    }
                }

                item { SectionHeader(title = "Payment Method") }

                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PaymentMethodCard(
                            title = "Cash on Delivery",
                            icon = Icons.Default.Payments,
                            selected = uiState.paymentMethod == "COD",
                            onClick = { viewModel.onPaymentMethodChange("COD") },
                            modifier = Modifier.weight(1f)
                        )
                        PaymentMethodCard(
                            title = "Credit Card",
                            icon = Icons.Default.CreditCard,
                            selected = uiState.paymentMethod == "CREDIT_CARD",
                            onClick = { viewModel.onPaymentMethodChange("CREDIT_CARD") },
                            modifier = Modifier.weight(1f),
                            enabled = false // Not supported yet by backend
                        )
                    }
                }

                item {
                    OrderSummaryCard(
                        subtotal = cartSubtotal,
                        discount = cartDiscount,
                        total = cartTotal
                    )
                }

                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Button(
                            onClick = { viewModel.validateAndPlaceOrder() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                            enabled = !uiState.isLoading
                        ) {
                            if (uiState.isLoading) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                            } else {
                                Text("Place Order", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        
                        if (uiState.error != null) {
                            Text(
                                text = uiState.error!!,
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
                
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun CheckoutTextField(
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

@Composable
fun PaymentMethodCard(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val borderColor = if (selected) Color(0xFF7C3AED) else Color.LightGray.copy(alpha = 0.5f)
    val iconColor = if (selected) Color(0xFF7C3AED) else Color.Gray

    Card(
        onClick = if (enabled) onClick else ({}),
        modifier = modifier.height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (enabled) Color.White else Color.White.copy(alpha = 0.5f)
        ),
        border = BorderStroke(2.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (selected) 4.dp else 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon, 
                contentDescription = null, 
                tint = if (enabled) iconColor else iconColor.copy(alpha = 0.3f),
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title, 
                fontSize = 12.sp, 
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                color = if (enabled) Color.Black else Color.Gray
            )
        }
    }
}
