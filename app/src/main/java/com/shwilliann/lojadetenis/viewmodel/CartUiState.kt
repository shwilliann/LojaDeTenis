package com.shwilliann.lojadetenis.viewmodel

import com.shwilliann.lojadetenis.data.model.CartItem

data class CartUiState(
    val isLoading: Boolean = false,
    val items: List<CartItem> = emptyList(),
    val successMessage: String? = null,
    val errorMessage: String? = null
) {
    val totalItems: Int
        get() = items.sumOf { it.quantity }

    val totalPrice: Double
        get() = items.sumOf { it.totalPrice }
}