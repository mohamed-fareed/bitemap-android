package com.bitemap.data.dto

import com.google.gson.annotations.SerializedName

data class RestaurantDto(
    val id: String,
    val name: String,
    @SerializedName("short_description") val shortDescription: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("estimate_range") val estimateDeliveryTime: String,
    val rating: Float
)