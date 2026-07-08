package com.graduate.gamingapp.di

import android.content.Context
import androidx.room.Room
import com.graduate.gamingapp.data.local.GameDao
import com.graduate.gamingapp.data.local.GameDatabase
import com.graduate.gamingapp.data.preferences.SessionManager
import com.graduate.gamingapp.data.remote.GameApiService
import com.graduate.gamingapp.data.repository.GameRepository
import com.graduate.gamingapp.data.repository.GameRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGameDatabase(@ApplicationContext context: Context): GameDatabase {
        return Room.databaseBuilder(
            context,
            GameDatabase::class.java,
            "game_db"
        ).build()
    }

    @Provides
    fun provideGameDao(database: GameDatabase): GameDao {
        return database.gameDao()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(sessionManager: SessionManager): OkHttpClient {
        val authInterceptor = Interceptor { chain ->
            val token = runBlocking { sessionManager.accessToken.first() }
            val requestBuilder = chain.request().newBuilder()
            if (!token.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
            chain.proceed(requestBuilder.build())
        }

        val sessionInterceptor = Interceptor { chain ->
            val token = runBlocking { sessionManager.accessToken.first() }
            val sessionId = runBlocking { sessionManager.sessionId.first() }
            val path = chain.request().url.encodedPath
            
            val requestBuilder = chain.request().newBuilder()
            
            // Add X-Session-ID if guest user OR if it's the merge cart endpoint
            if (token.isNullOrBlank() || path.contains("carts/merge")) {
                sessionId?.let {
                    requestBuilder.addHeader("X-Session-ID", it)
                }
            }
            
            chain.proceed(requestBuilder.build())
        }

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(sessionInterceptor)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://b197-197-50-61-88.ngrok-free.app")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideGameApiService(retrofit: Retrofit): GameApiService {
        return retrofit.create(GameApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideGameRepository(
        apiService: GameApiService,
        gameDao: GameDao
    ): GameRepository {
        return GameRepositoryImpl(apiService, gameDao)
    }
}
