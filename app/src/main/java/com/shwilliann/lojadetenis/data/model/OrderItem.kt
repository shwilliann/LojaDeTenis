package com.shwilliann.lojadetenis.data.model

data class OrderItem(
    val productId: String = "",
    val productName: String = "",
    val brand: String = "",
    val category: String = "",
    val imageUrl: String = "",
    val unitPrice: Double = 0.0,
    val quantity: Int = 0,
    val totalPrice: Double = 0.0
)