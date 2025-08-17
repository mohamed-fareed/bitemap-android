package com.bitemap.data

import com.bitemap.data.dto.RestaurantDto
import com.bitemap.domain.Restaurant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface RestaurantsRepository {
    fun getRestaurants(): Flow<List<Restaurant>>
}

class RestaurantsRepositoryImpl @Inject constructor(
    private val restaurantsService: RestaurantsService,
    private val restaurantsCache: RestaurantsCache
) : RestaurantsRepository {

    override fun getRestaurants(): Flow<List<Restaurant>> = flow {
        // Emit cached restaurants first
        val cached = restaurantsCache.getCachedRestaurants().map { it.toDomain() }
        emit(cached)

        // Fetch remote and emit updated list
        runCatching {
            withContext(Dispatchers.IO) { restaurantsService.getRestaurants() }
        }.onSuccess { remoteDtos ->
            restaurantsCache.cacheRestaurants(remoteDtos)
            emit(remoteDtos.map { it.toDomain() })
        }.onFailure { throwable ->
            if (cached.isEmpty()) {
                // Throw if no cached data is available
                throw throwable
            }
        }
    }
}

private fun RestaurantDto.toDomain(): Restaurant =
    Restaurant(
        id = id,
        name = name,
        shortDescription = shortDescription,
        imageUrl = imageUrl
    )
