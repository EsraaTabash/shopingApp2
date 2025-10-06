package com.example.mainnav.model

data class CartItem(
    val id: String = "",
    val title: String = "",
    val price: Double = 0.0,
    val imageUrl: String = "",
    val qty: Int = 1
)
