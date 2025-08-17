package com.bitemap.domain

data class Restaurant(
    val id: String,
    val name: String,
    val description: String,
    val imageUrl: String,
    val estimateDeliveryTime: String,
    val rating: Float,
    val isFavorite: Boolean = false
)
