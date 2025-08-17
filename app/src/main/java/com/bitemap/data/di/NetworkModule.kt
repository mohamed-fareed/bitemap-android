package com.bitemap.data.di

import com.bitemap.data.api.RestaurantsApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    private const val BASE_URL = "https://324296d0-b594-4c11-a965-1dc65ad2f8ff.mock.pstmn.io/"

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideNearbyRestaurantsService(retrofit: Retrofit): RestaurantsApi =
        retrofit.create(RestaurantsApi::class.java)
}