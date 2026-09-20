package com.graduate.gamingapp.ui.navigation

import android.net.Uri

object NavRoutes {
    // Auth
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val FORGOT_PASSWORD = "forgot_password"
    const val RESET_PASSWORD = "reset_password/{email}"

    // Customer bottom nav tabs
    const val HOME = "home"
    const val SEARCH = "search"
    const val CART = "cart"
    const val PROFILE = "profile"

    // Customer screens
    const val PRODUCT_LIST = "product_list?categoryId={categoryId}&filter={filter}"
    const val PRODUCT_DETAIL = "product_detail/{productId}"
    const val CHECKOUT = "checkout/{subtotal}/{discount}/{total}"
    const val ORDER_HISTORY = "order_history"
    const val ORDER_DETAIL = "order_detail/{orderId}"
    const val WRITE_REVIEW = "write_review/{orderItemId}/{productName}"

    // Admin screens
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val ADMIN_PRODUCT_LIST = "admin_product_list"
    const val ADMIN_ADD_PRODUCT = "admin_add_product"
    const val ADMIN_EDIT_PRODUCT = "admin_edit_product/{productId}"
    const val ADMIN_ORDER_LIST = "admin_order_list"
    const val ADMIN_REVIEW = "admin_review"

    // Builder helpers
    fun productDetail(productId: String) = "product_detail/$productId"
    fun productList(categoryId: String? = null, filter: String? = null) =
        "product_list?categoryId=${categoryId ?: ""}&filter=${filter ?: ""}"
    fun checkout(subtotal: Double, discount: Double, total: Double) =
        "checkout/$subtotal/$discount/$total"
    fun orderDetail(orderId: String) = "order_detail/$orderId"
    fun writeReview(orderItemId: String, productName: String) =
        "write_review/$orderItemId/${Uri.encode(productName)}"
    fun adminEditProduct(productId: String) = "admin_edit_product/$productId"
    fun resetPassword(email: String) = "reset_password/$email"
}
