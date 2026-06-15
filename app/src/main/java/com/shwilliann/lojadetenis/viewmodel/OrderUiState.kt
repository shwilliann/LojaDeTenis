package com.shwilliann.lojadetenis.viewmodel

import com.shwilliann.lojadetenis.data.model.CustomerOrder

data class OrderUiState(
    val isLoading: Boolean = false,
    val orders: List<CustomerOrder> = emptyList(),
    val errorMessage: String? = null
) {
    val totalOrders: Int
        get() = orders.size

    val totalSales: Double
        get() = orders.sumOf { it.totalPrice }

    val totalItemsSold: Int
        get() = orders.sumOf { it.totalItems }
}