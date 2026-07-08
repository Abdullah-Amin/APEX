package com.graduate.gamingapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.graduate.gamingapp.data.model.Game

@Database(entities = [Game::class], version = 1, exportSchema = false)
abstract class GameDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao
}
