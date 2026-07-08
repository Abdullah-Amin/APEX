package com.graduate.gamingapp.di

import com.graduate.gamingapp.data.remote.CartApiService
import com.graduate.gamingapp.data.repository.CartRepository
import com.graduate.gamingapp.data.repository.CartRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CartModule {

    @Binds
    @Singleton
    abstract fun bindCartRepository(
        cartRepositoryImpl: CartRepositoryImpl
    ): CartRepository

    companion object {
        @Provides
        @Singleton
        fun provideCartApiService(retrofit: Retrofit): CartApiService {
            return retrofit.create(CartApiService::class.java)
        }
    }
}
