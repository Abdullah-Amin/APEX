package com.graduate.gamingapp.data.model

// TODO: update DashboardStats fields once GET /api/admin/dashboard
// response is confirmed from the backend team
data class DashboardStats(
    val totalOrders: Int = 0,
    val totalRevenue: Double = 0.0,
    val pendingReviewsCount: Int = 0,
    val lowStockProducts: List<Product> = emptyList()
)
