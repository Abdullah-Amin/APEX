package com.graduate.gamingapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.graduate.gamingapp.ui.screens.auth.LoginScreen
import com.graduate.gamingapp.ui.screens.auth.RegisterScreen
import com.graduate.gamingapp.ui.screens.auth.ForgotPasswordScreen
import com.graduate.gamingapp.ui.screens.auth.ResetPasswordScreen
import com.graduate.gamingapp.ui.screens.home.HomeScreen
import com.graduate.gamingapp.ui.screens.search.SearchScreen
import com.graduate.gamingapp.ui.screens.cart.CartScreen
import com.graduate.gamingapp.ui.screens.profile.ProfileScreen
import com.graduate.gamingapp.ui.screens.products.ProductListScreen
import com.graduate.gamingapp.ui.screens.products.ProductDetailScreen
import com.graduate.gamingapp.ui.screens.checkout.CheckoutScreen
import com.graduate.gamingapp.ui.screens.orders.OrderHistoryScreen
import com.graduate.gamingapp.ui.screens.orders.OrderDetailScreen
import com.graduate.gamingapp.ui.screens.orders.WriteReviewScreen
import com.graduate.gamingapp.ui.screens.admin.dashboard.AdminDashboardScreen
import com.graduate.gamingapp.ui.screens.admin.products.AdminProductListScreen
import com.graduate.gamingapp.ui.screens.admin.products.AdminAddEditProductScreen
import com.graduate.gamingapp.ui.screens.admin.orders.AdminOrderListScreen
import com.graduate.gamingapp.ui.screens.admin.reviews.AdminReviewScreen
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun AppNavGraph(
    navController: NavHostController,
    startDestination: String
) {
    val bottomNavRoutes = listOf(
        NavRoutes.HOME, NavRoutes.SEARCH,
        NavRoutes.CART, NavRoutes.PROFILE
    )
    val currentRoute = navController
        .currentBackStackEntryAsState().value
        ?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in bottomNavRoutes) {
                BottomNavBar(navController)
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            // Auth
            composable(NavRoutes.LOGIN) {
                LoginScreen(
                    viewModel = hiltViewModel(),
                    onLoginSuccess = { role ->
                        val dest = if (role == "admin")
                            NavRoutes.ADMIN_DASHBOARD else NavRoutes.HOME
                        navController.navigate(dest) {
                            popUpTo(NavRoutes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(NavRoutes.REGISTER)
                    },
                    onNavigateToForgotPassword = {
                        navController.navigate(NavRoutes.FORGOT_PASSWORD)
                    }
                )
            }

            composable(NavRoutes.FORGOT_PASSWORD) {
                ForgotPasswordScreen(
                    viewModel = hiltViewModel(),
                    onBackClick = { navController.popBackStack() },
                    onNavigateToReset = { email ->
                        navController.navigate(NavRoutes.resetPassword(email))
                    }
                )
            }

            composable(
                route = NavRoutes.RESET_PASSWORD,
                arguments = listOf(navArgument("email") { type = NavType.StringType })
            ) { backStackEntry ->
                val email = backStackEntry.arguments?.getString("email") ?: ""
                ResetPasswordScreen(
                    email = email,
                    viewModel = hiltViewModel(),
                    onBackClick = { navController.popBackStack() },
                    onResetSuccess = {
                        navController.navigate(NavRoutes.LOGIN) {
                            popUpTo(NavRoutes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoutes.REGISTER) {
                RegisterScreen(
                    viewModel = hiltViewModel(),
                    onRegisterSuccess = { role ->
                        val dest = if (role == "ADMIN")
                            NavRoutes.ADMIN_DASHBOARD else NavRoutes.HOME
                        navController.navigate(dest) {
                            popUpTo(NavRoutes.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToLogin = { navController.popBackStack() }
                )
            }

            // Bottom nav tabs
            composable(NavRoutes.HOME) {
                HomeScreen(
                    viewModel = hiltViewModel(),
                    onProductClick = { id ->
                        navController.navigate(NavRoutes.productDetail(id))
                    },
                    onSeeAllClick = { filter ->
                        navController.navigate(NavRoutes.productList(filter = filter))
                    },
                    onCategoryClick = { categoryId ->
                        navController.navigate(NavRoutes.productList(categoryId = categoryId))
                    }
                )
            }

            composable(NavRoutes.SEARCH) {
                SearchScreen(
                    viewModel = hiltViewModel(),
                    onProductClick = { id ->
                        navController.navigate(NavRoutes.productDetail(id))
                    }
                )
            }

            composable(NavRoutes.CART) {
                CartScreen(
                    viewModel = hiltViewModel(),
                    onCheckoutClick = { subtotal, discount, total ->
                        navController.navigate(NavRoutes.checkout(subtotal, discount, total))
                    },
                    onBrowseClick = {
                        navController.navigate(NavRoutes.HOME) {
                            popUpTo(NavRoutes.HOME) { inclusive = false }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.PROFILE) {
                ProfileScreen(
                    viewModel = hiltViewModel(),
                    onOrdersClick = {
                        navController.navigate(NavRoutes.ORDER_HISTORY)
                    },
                    onAdminClick = {
                        navController.navigate(NavRoutes.ADMIN_DASHBOARD)
                    },
                    onLogoutSuccess = {
                        navController.navigate(NavRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // Product screens
            composable(
                route = NavRoutes.PRODUCT_LIST,
                arguments = listOf(
                    navArgument("categoryId") {
                        type = NavType.StringType; nullable = true; defaultValue = null
                    },
                    navArgument("filter") {
                        type = NavType.StringType; nullable = true; defaultValue = null
                    }
                )
            ) {
                ProductListScreen(
                    viewModel = hiltViewModel(),
                    onProductClick = { id ->
                        navController.navigate(NavRoutes.productDetail(id))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = NavRoutes.PRODUCT_DETAIL,
                arguments = listOf(navArgument("productId") {
                    type = NavType.StringType
                })
            ) {
                ProductDetailScreen(
                    viewModel = hiltViewModel(),
                    onBackClick = { navController.popBackStack() },
                    onCartClick = { navController.navigate(NavRoutes.CART) }
                )
            }

            // Checkout
            composable(
                route = NavRoutes.CHECKOUT,
                arguments = listOf(
                    navArgument("subtotal") { type = NavType.FloatType },
                    navArgument("discount") { type = NavType.FloatType },
                    navArgument("total")    { type = NavType.FloatType }
                )
            ) { backStackEntry ->
                CheckoutScreen(
                    cartSubtotal = backStackEntry.arguments
                        ?.getFloat("subtotal")?.toDouble() ?: 0.0,
                    cartDiscount = backStackEntry.arguments
                        ?.getFloat("discount")?.toDouble() ?: 0.0,
                    cartTotal    = backStackEntry.arguments
                        ?.getFloat("total")?.toDouble()    ?: 0.0,
                    viewModel = hiltViewModel(),
                    onOrderSuccess = { orderId ->
                        navController.navigate(NavRoutes.orderDetail(orderId)) {
                            popUpTo(NavRoutes.CART) { inclusive = true }
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Orders
            composable(NavRoutes.ORDER_HISTORY) {
                OrderHistoryScreen(
                    viewModel = hiltViewModel(),
                    onOrderClick = { id ->
                        navController.navigate(NavRoutes.orderDetail(id))
                    },
                    onBrowseClick = { navController.navigate(NavRoutes.HOME) },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = NavRoutes.ORDER_DETAIL,
                arguments = listOf(navArgument("orderId") {
                    type = NavType.StringType
                })
            ) {
                OrderDetailScreen(
                    viewModel = hiltViewModel(),
                    onWriteReviewClick = { itemId, name ->
                        navController.navigate(NavRoutes.writeReview(itemId, name))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = NavRoutes.WRITE_REVIEW,
                arguments = listOf(
                    navArgument("orderItemId")  { type = NavType.StringType },
                    navArgument("productName")  { type = NavType.StringType }
                )
            ) {
                WriteReviewScreen(
                    viewModel = hiltViewModel(),
                    onReviewSubmitted = { navController.popBackStack() },
                    onBackClick = { navController.popBackStack() }
                )
            }

            // Admin screens
            composable(NavRoutes.ADMIN_DASHBOARD) {
                AdminDashboardScreen(
                    viewModel = hiltViewModel(),
                    onProductsClick = {
                        navController.navigate(NavRoutes.ADMIN_PRODUCT_LIST)
                    },
                    onOrdersClick = {
                        navController.navigate(NavRoutes.ADMIN_ORDER_LIST)
                    },
                    onReviewsClick = {
                        navController.navigate(NavRoutes.ADMIN_REVIEW)
                    },
                    onProductClick = { id ->
                        navController.navigate(NavRoutes.adminEditProduct(id))
                    },
                    onLogoutClick = {
                        navController.navigate(NavRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable(NavRoutes.ADMIN_PRODUCT_LIST) {
                AdminProductListScreen(
                    viewModel = hiltViewModel(),
                    onAddProductClick = {
                        navController.navigate(NavRoutes.ADMIN_ADD_PRODUCT)
                    },
                    onEditClick = { id ->
                        navController.navigate(NavRoutes.adminEditProduct(id))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.ADMIN_ADD_PRODUCT) {
                AdminAddEditProductScreen(
                    viewModel = hiltViewModel(),
                    onSaveSuccess = { navController.popBackStack() },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(
                route = NavRoutes.ADMIN_EDIT_PRODUCT,
                arguments = listOf(navArgument("productId") {
                    type = NavType.StringType
                })
            ) {
                AdminAddEditProductScreen(
                    viewModel = hiltViewModel(),
                    onSaveSuccess = { navController.popBackStack() },
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.ADMIN_ORDER_LIST) {
                AdminOrderListScreen(
                    viewModel = hiltViewModel(),
                    onBackClick = { navController.popBackStack() }
                )
            }

            composable(NavRoutes.ADMIN_REVIEW) {
                AdminReviewScreen(
                    viewModel = hiltViewModel(),
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
