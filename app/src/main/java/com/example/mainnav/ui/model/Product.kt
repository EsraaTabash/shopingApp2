package com.example.mainnav.model

data class Product(
    val id: String = "",
    val title: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val category: String = "",
    val requestCount: Long = 0
)
