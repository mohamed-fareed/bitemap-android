package com.bitemap.data

import com.bitemap.data.dto.RestaurantDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface RestaurantsRepository {
    fun streamRestaurantDtos(): Flow<List<RestaurantDto>>
    fun observeFavoriteIds(): Flow<Set<String>>
    fun setFavorite(id: String, favorite: Boolean)
    fun toggleFavorite(id: String)
}

class RestaurantsRepositoryImpl @Inject constructor(
    private val restaurantsService: RestaurantsService,
    private val restaurantsCache: RestaurantsCache
) : RestaurantsRepository {

    override fun streamRestaurantDtos(): Flow<List<RestaurantDto>> = flow {
        val cached = restaurantsCache.getCachedRestaurants()
        if (cached.isNotEmpty()) {
            emit(cached)
        }
        runCatching { withContext(Dispatchers.IO) { restaurantsService.getRestaurants() } }
            .onSuccess { remote ->
                restaurantsCache.cacheRestaurants(remote)
                emit(remote)
            }.onFailure { throwable ->
                if (cached.isEmpty()) throw throwable
            }
    }

    override fun observeFavoriteIds(): Flow<Set<String>> = restaurantsCache.observeFavoriteIds()
    override fun setFavorite(id: String, favorite: Boolean) =
        restaurantsCache.setFavorite(id, favorite)

    override fun toggleFavorite(id: String) = restaurantsCache.toggleFavorite(id)
}
