package com.graduate.gamingapp.di

import com.graduate.gamingapp.data.remote.AdminApiService
import com.graduate.gamingapp.data.repository.AdminRepository
import com.graduate.gamingapp.data.repository.AdminRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AdminModule {

    @Binds
    @Singleton
    abstract fun bindAdminRepository(
        adminRepositoryImpl: AdminRepositoryImpl
    ): AdminRepository

    companion object {
        @Provides
        @Singleton
        fun provideAdminApiService(retrofit: Retrofit): AdminApiService {
            return retrofit.create(AdminApiService::class.java)
        }
    }
}
