package com.example.travelmate.data.model

data class Destination(
    val id: Int,
    val name: String,
    val country: String,
    val category: Category,
    val price: Int,
    val rating: Double,
    val durationHours: Int,
    val description: String,
    val imageName: String,
    val tags: Set<String>
)
