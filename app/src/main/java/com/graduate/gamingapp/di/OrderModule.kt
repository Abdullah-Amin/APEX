package com.graduate.gamingapp.di

import com.graduate.gamingapp.data.remote.OrderApiService
import com.graduate.gamingapp.data.repository.OrderRepository
import com.graduate.gamingapp.data.repository.OrderRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class OrderModule {

    @Binds
    @Singleton
    abstract fun bindOrderRepository(
        orderRepositoryImpl: OrderRepositoryImpl
    ): OrderRepository

    companion object {
        @Provides
        @Singleton
        fun provideOrderApiService(retrofit: Retrofit): OrderApiService {
            return retrofit.create(OrderApiService::class.java)
        }
    }
}
