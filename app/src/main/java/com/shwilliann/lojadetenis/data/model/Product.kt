package com.shwilliann.lojadetenis.data.model

data class Product(
    val id: String = "",
    val name: String = "",
    val brand: String = "",
    val category: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val oldPrice: Double? = null,
    val quantity: Int = 0,
    val imageUrl: String = "",
    val sizes: List<String> = emptyList(),
    val colors: List<String> = emptyList(),
    val featured: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)