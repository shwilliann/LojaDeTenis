package com.shwilliann.lojadetenis.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shwilliann.lojadetenis.data.model.AppUser
import com.shwilliann.lojadetenis.data.model.CartItem
import com.shwilliann.lojadetenis.data.model.Product
import com.shwilliann.lojadetenis.data.repository.OrderRepository
import kotlinx.coroutines.launch

class CartViewModel(
    private val orderRepository: OrderRepository = OrderRepository()
) : ViewModel() {

    var uiState by mutableStateOf(CartUiState())
        private set

    fun addProduct(product: Product) {
        if (product.quantity <= 0) {
            uiState = uiState.copy(
                errorMessage = "Produto sem estoque.",
                successMessage = null
            )
            return
        }

        val existingItem = uiState.items.firstOrNull {
            it.product.id == product.id
        }

        val updatedItems = if (existingItem == null) {
            uiState.items + CartItem(
                product = product,
                quantity = 1
            )
        } else {
            uiState.items.map { item ->
                if (item.product.id == product.id) {
                    val newQuantity = (item.quantity + 1).coerceAtMost(product.quantity)
                    item.copy(quantity = newQuantity)
                } else {
                    item
                }
            }
        }

        uiState = uiState.copy(
            items = updatedItems,
            successMessage = "${product.name} adicionado ao carrinho.",
            errorMessage = null
        )
    }

    fun increaseQuantity(productId: String) {
        val updatedItems = uiState.items.map { item ->
            if (item.product.id == productId) {
                val newQuantity = (item.quantity + 1).coerceAtMost(item.product.quantity)
                item.copy(quantity = newQuantity)
            } else {
                item
            }
        }

        uiState = uiState.copy(
            items = updatedItems,
            successMessage = null,
            errorMessage = null
        )
    }

    fun decreaseQuantity(productId: String) {
        val updatedItems = uiState.items.mapNotNull { item ->
            if (item.product.id == productId) {
                val newQuantity = item.quantity - 1

                if (newQuantity <= 0) {
                    null
                } else {
                    item.copy(quantity = newQuantity)
                }
            } else {
                item
            }
        }

        uiState = uiState.copy(
            items = updatedItems,
            successMessage = null,
            errorMessage = null
        )
    }

    fun removeProduct(productId: String) {
        val updatedItems = uiState.items.filterNot {
            it.product.id == productId
        }

        uiState = uiState.copy(
            items = updatedItems,
            successMessage = "Produto removido do carrinho.",
            errorMessage = null
        )
    }

    fun finishOrder(user: AppUser?, onFinished: () -> Unit) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                successMessage = null,
                errorMessage = null
            )

            val result = orderRepository.finishOrder(
                user = user,
                cartItems = uiState.items
            )

            result.onSuccess { orderId ->
                uiState = CartUiState(
                    successMessage = "Pedido finalizado com sucesso. Código: $orderId"
                )

                onFinished()
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao finalizar pedido.",
                    successMessage = null
                )
            }
        }
    }

    fun clearMessages() {
        uiState = uiState.copy(
            successMessage = null,
            errorMessage = null
        )
    }
}