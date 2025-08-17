package com.bitemap.data

import retrofit2.http.GET

interface RestaurantsService {
    @GET("restaurants")
    suspend fun getRestaurants(): List<RestaurantDto>
}