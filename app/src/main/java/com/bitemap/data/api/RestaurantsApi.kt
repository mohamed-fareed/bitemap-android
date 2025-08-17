package com.bitemap.data.api

import com.bitemap.data.dto.RestaurantDto
import retrofit2.http.GET

interface RestaurantsApi {
    @GET("restaurants")
    suspend fun getRestaurants(): List<RestaurantDto>
}