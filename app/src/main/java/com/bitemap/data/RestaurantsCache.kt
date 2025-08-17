package com.bitemap.data

import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import javax.inject.Inject
import androidx.core.content.edit
import com.bitemap.data.dto.RestaurantDto

interface RestaurantsCache {
    fun getCachedRestaurants(): List<RestaurantDto>
    fun cacheRestaurants(restaurants: List<RestaurantDto>)
}

class RestaurantsCacheImpl @Inject constructor(
    private val sharedPreferences: SharedPreferences,
    private val gson: Gson
) : RestaurantsCache {

    override fun getCachedRestaurants(): List<RestaurantDto> {
        val json = sharedPreferences.getString(RESTAURANTS_KEY, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<RestaurantDto>>() {}.type
            gson.fromJson<List<RestaurantDto>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            sharedPreferences.edit { remove(RESTAURANTS_KEY) }
            emptyList()
        }
    }

    override fun cacheRestaurants(restaurants: List<RestaurantDto>) {
        runCatching {
            val json = gson.toJson(restaurants)
            sharedPreferences.edit { putString(RESTAURANTS_KEY, json) }
        }
    }

    companion object {
        private const val RESTAURANTS_KEY = "key_restaurants"
    }
}