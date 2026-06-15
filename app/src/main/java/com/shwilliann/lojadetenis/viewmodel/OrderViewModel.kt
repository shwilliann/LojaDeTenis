package com.shwilliann.lojadetenis.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shwilliann.lojadetenis.data.repository.OrderRepository
import kotlinx.coroutines.launch

class OrderViewModel(
    private val orderRepository: OrderRepository = OrderRepository()
) : ViewModel() {

    var uiState by mutableStateOf(OrderUiState())
        private set

    fun loadUserOrders(userId: String) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = orderRepository.getOrdersForUser(userId)

            result.onSuccess { orders ->
                uiState = uiState.copy(
                    isLoading = false,
                    orders = orders,
                    errorMessage = null
                )
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao carregar pedidos."
                )
            }
        }
    }

    fun loadAllOrders() {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = orderRepository.getAllOrders()

            result.onSuccess { orders ->
                uiState = uiState.copy(
                    isLoading = false,
                    orders = orders,
                    errorMessage = null
                )
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao carregar pedidos."
                )
            }
        }
    }
}