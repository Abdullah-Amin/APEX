package com.graduate.gamingapp.di

import com.graduate.gamingapp.data.remote.ReviewApiService
import com.graduate.gamingapp.data.repository.ReviewRepository
import com.graduate.gamingapp.data.repository.ReviewRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ReviewModule {

    @Binds
    @Singleton
    abstract fun bindReviewRepository(
        reviewRepositoryImpl: ReviewRepositoryImpl
    ): ReviewRepository

    companion object {
        @Provides
        @Singleton
        fun provideReviewApiService(retrofit: Retrofit): ReviewApiService {
            return retrofit.create(ReviewApiService::class.java)
        }
    }
}
