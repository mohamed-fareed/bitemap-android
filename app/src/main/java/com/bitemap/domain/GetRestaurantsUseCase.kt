package com.bitemap.domain

import com.bitemap.data.RestaurantsRepository
import com.bitemap.data.dto.RestaurantDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetRestaurantsUseCase @Inject constructor(
    private val repository: RestaurantsRepository
) {
    operator fun invoke(): Flow<List<Restaurant>> =
        repository.streamRestaurantDtos()
            .combine(repository.observeFavoriteIds()) { dtos, favorites ->
                dtos.map { it.toDomain(isFavorite = it.id in favorites) }
            }
}

private fun RestaurantDto.toDomain(isFavorite: Boolean) = Restaurant(
    id = id,
    name = name,
    description = shortDescription,
    imageUrl = imageUrl,
    estimateDeliveryTime = estimateDeliveryTime,
    rating = rating,
    isFavorite = isFavorite
)
