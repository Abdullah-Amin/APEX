package com.graduate.gamingapp.data.repository

import com.graduate.gamingapp.data.local.GameDao
import com.graduate.gamingapp.data.model.Game
import com.graduate.gamingapp.data.remote.GameApiService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

interface GameRepository {
    fun getGames(): Flow<List<Game>>
    suspend fun refreshGames()
}

class GameRepositoryImpl @Inject constructor(
    private val apiService: GameApiService,
    private val gameDao: GameDao
) : GameRepository {

    override fun getGames(): Flow<List<Game>> = gameDao.getAllGames()

    override suspend fun refreshGames() {
        // TODO: Add game-specific fetching logic
        try {
            val games = apiService.getGames()
            gameDao.insertGames(games)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
