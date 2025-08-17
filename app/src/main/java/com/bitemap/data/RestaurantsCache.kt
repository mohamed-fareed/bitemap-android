package com.bitemap.data

import android.content.SharedPreferences
import com.bitemap.data.dto.RestaurantDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import androidx.core.content.edit

interface RestaurantsCache {
    fun getCachedRestaurants(): List<RestaurantDto>
    fun cacheRestaurants(restaurants: List<RestaurantDto>)
    fun observeFavoriteIds(): Flow<Set<String>>
    fun isFavorite(id: String): Boolean
    fun setFavorite(id: String, favorite: Boolean)
    fun toggleFavorite(id: String) = setFavorite(id, !isFavorite(id))
}

internal class RestaurantsCacheImpl @Inject constructor(
    private val sharedPreferences: SharedPreferences,
    private val gson: Gson
) : RestaurantsCache {

    private val favoritesFlow = MutableStateFlow(loadFavorites())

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

    override fun observeFavoriteIds(): Flow<Set<String>> = favoritesFlow.asStateFlow()

    override fun isFavorite(id: String): Boolean = favoritesFlow.value.contains(id)

    override fun setFavorite(id: String, favorite: Boolean) {
        val current = favoritesFlow.value.toMutableSet()
        val changed = if (favorite) current.apply { add(id) } else current.apply { remove(id) }
        if (changed != favoritesFlow.value) {
            favoritesFlow.value = changed.toSet()
            persistFavorites(favoritesFlow.value)
        }
    }

    private fun loadFavorites(): Set<String> =
        sharedPreferences.getStringSet(FAVORITES_KEY, emptySet()) ?: emptySet()

    private fun persistFavorites(ids: Set<String>) {
        sharedPreferences.edit { putStringSet(FAVORITES_KEY, ids) }
    }

    companion object {
        private const val RESTAURANTS_KEY = "key_restaurants"
        private const val FAVORITES_KEY = "key_favorite_ids"
    }
}