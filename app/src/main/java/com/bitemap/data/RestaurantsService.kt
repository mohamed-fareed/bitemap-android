package com.bitemap.data

import com.bitemap.data.api.RestaurantsApi
import com.bitemap.data.dto.RestaurantDto
import javax.inject.Inject

interface RestaurantsService {
    suspend fun getRestaurants(): List<RestaurantDto>
}

class RestaurantsServiceImpl @Inject constructor(
    private val restaurantsApi: RestaurantsApi
) : RestaurantsService {

    override suspend fun getRestaurants(): List<RestaurantDto> {
        return restaurantsApi.getRestaurants()
    }
}