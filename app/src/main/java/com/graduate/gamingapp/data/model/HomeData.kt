package com.graduate.gamingapp.data.model

data class HomeData(
    val categories: List<Category>,
    val newArrivals: List<Product>,
    val bestSellers: List<Product>,
    val featured: List<Product>
)
