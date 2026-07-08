package com.graduate.gamingapp.ui.screens.products

enum class SortOption(val apiValue: String, val label: String) {
    NEWEST("newest", "Newest"),
    PRICE_LOW("price_asc", "Price: Low to High"),
    PRICE_HIGH("price_desc", "Price: High to Low"),
    RATING("rating", "Top Rated")
}
