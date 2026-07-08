package com.graduate.gamingapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.compose.rememberNavController
import com.graduate.gamingapp.data.preferences.SessionManager
import com.graduate.gamingapp.ui.navigation.AppNavGraph
import com.graduate.gamingapp.ui.navigation.NavRoutes
import com.graduate.gamingapp.ui.theme.GamingAppTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val session: SessionManager
) : ViewModel() {
    sealed class StartDestination {
        object Loading : StartDestination()
        object Login : StartDestination()
        data class Authenticated(val role: String) : StartDestination()
    }

    private val _startDestination = MutableStateFlow<StartDestination>(StartDestination.Loading)
    val startDestination: StateFlow<StartDestination> = _startDestination.asStateFlow()

    init {
        viewModelScope.launch {
            val token = session.accessToken.first()
            val role = session.userRole.first()
            _startDestination.value = if (token.isNullOrBlank()) {
                StartDestination.Login
            } else {
                StartDestination.Authenticated(role ?: "CUSTOMER")
            }
        }
    }
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GamingAppTheme {
                val splashVm: SplashViewModel = hiltViewModel()
                val startDest by splashVm.startDestination.collectAsStateWithLifecycle()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (val dest = startDest) {
                        is SplashViewModel.StartDestination.Loading -> {
                            SplashScreen()
                        }
                        is SplashViewModel.StartDestination.Login -> {
                            val navController = rememberNavController()
                            AppNavGraph(
                                navController = navController,
                                startDestination = NavRoutes.LOGIN
                            )
                        }
                        is SplashViewModel.StartDestination.Authenticated -> {
                            val navController = rememberNavController()
                            AppNavGraph(
                                navController = navController,
                                startDestination = if (dest.role == "ADMIN")
                                    NavRoutes.ADMIN_DASHBOARD else NavRoutes.HOME
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "APEX",
                fontSize = 48.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF7C3AED)
            )
            Text(
                text = "Your Gaming Store",
                fontSize = 16.sp,
                color = Color(0xFF06B6D4)
            )
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator(color = Color(0xFF7C3AED))
        }
    }
}
