package com.shwilliann.lojadetenis.data.model

data class CustomerOrder(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val userEmail: String = "",
    val items: List<OrderItem> = emptyList(),
    val totalItems: Int = 0,
    val totalPrice: Double = 0.0,
    val status: String = "finalizado",
    val createdAt: Long = System.currentTimeMillis()
)