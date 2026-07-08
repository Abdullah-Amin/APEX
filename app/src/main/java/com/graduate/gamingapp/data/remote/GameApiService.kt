package com.graduate.gamingapp.data.remote

import com.graduate.gamingapp.data.model.Game
import retrofit2.http.GET

interface GameApiService {
    @GET("games") // Placeholder endpoint
    suspend fun getGames(): List<Game>
}
