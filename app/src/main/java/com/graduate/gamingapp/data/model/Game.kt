package com.graduate.gamingapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class Game(
    @PrimaryKey val id: Int,
    val title: String,
    val imageUrl: String,
    val rating: Double
)
