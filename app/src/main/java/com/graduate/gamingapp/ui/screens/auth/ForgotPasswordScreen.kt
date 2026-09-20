package com.graduate.gamingapp.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private object ForgotConstants {
    val Background = Color(0xFFF8F9FA)
    val Primary = Color(0xFF7C3AED)
    val Secondary = Color(0xFF06B6D4)
    val TextColor = Color(0xFF1A1A1A)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel,
    onBackClick: () -> Unit,
    onNavigateToReset: (email: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Forgot Password", fontSize = 20.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ForgotConstants.Background)
            )
        }
    ) { padding ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            color = ForgotConstants.Background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Enter your email to receive a password reset token.",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 32.dp)
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email", color = ForgotConstants.TextColor) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForgotConstants.Primary,
                        unfocusedBorderColor = Color.Gray,
                        focusedTextColor = ForgotConstants.TextColor,
                        unfocusedTextColor = ForgotConstants.TextColor
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.sendForgotPasswordEmail(email) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ForgotConstants.Primary),
                    enabled = uiState !is ForgotPasswordUiState.Loading
                ) {
                    if (uiState is ForgotPasswordUiState.Loading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                    } else {
                        Text("Send Reset Token", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                when (val state = uiState) {
                    is ForgotPasswordUiState.Success -> {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = state.message, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
                        Button(
                            onClick = { 
                                onNavigateToReset(email)
                                viewModel.resetState()
                            },
                            modifier = Modifier.padding(top = 16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ForgotConstants.Secondary)
                        ) {
                            Text("Go to Reset Password")
                        }
                    }
                    is ForgotPasswordUiState.Error -> {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = state.message, color = Color.Red)
                    }
                    else -> {}
                }
            }
        }
    }
}
