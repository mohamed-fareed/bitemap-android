package com.bitemap.domain

import com.bitemap.data.RestaurantsRepository
import javax.inject.Inject

class SetRestaurantFavoriteUseCase @Inject constructor(
    private val repository: RestaurantsRepository
) {
    operator fun invoke(id: String, isFavorite: Boolean) {
        repository.setFavorite(id, isFavorite)
    }
}
