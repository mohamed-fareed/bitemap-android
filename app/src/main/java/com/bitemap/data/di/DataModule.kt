package com.bitemap.data.di

import android.content.Context
import android.content.SharedPreferences
import com.bitemap.data.RestaurantsCache
import com.bitemap.data.RestaurantsCacheImpl
import com.bitemap.data.RestaurantsRepository
import com.bitemap.data.RestaurantsRepositoryImpl
import com.bitemap.data.RestaurantsService
import com.bitemap.data.RestaurantsServiceImpl
import com.google.gson.Gson
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataBindsModule {
    @Binds
    @Singleton
    abstract fun bindRestaurantsRepository(impl: RestaurantsRepositoryImpl): RestaurantsRepository

    @Binds
    @Singleton
    abstract fun bindRestaurantsService(impl: RestaurantsServiceImpl): RestaurantsService

    @Binds
    @Singleton
    abstract fun bindRestaurantsCache(impl: RestaurantsCacheImpl): RestaurantsCache
}

@Module
@InstallIn(SingletonComponent::class)
object DataProvidesModule {
    private const val PREFS_NAME = "restaurants_prefs"

    @Provides
    @Singleton
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
}
