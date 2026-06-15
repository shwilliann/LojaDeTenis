package com.shwilliann.lojadetenis.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shwilliann.lojadetenis.data.model.Product
import com.shwilliann.lojadetenis.data.repository.ProductRepository
import kotlinx.coroutines.launch

class ProductViewModel(
    private val productRepository: ProductRepository = ProductRepository()
) : ViewModel() {

    var uiState by mutableStateOf(ProductUiState())
        private set

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = productRepository.getProducts()

            result.onSuccess { products ->
                uiState = uiState.copy(
                    isLoading = false,
                    products = products,
                    errorMessage = null
                )
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao carregar produtos."
                )
            }
        }
    }

    fun seedSampleProducts() {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = productRepository.seedSampleProducts()

            result.onSuccess {
                uiState = uiState.copy(
                    isLoading = false,
                    successMessage = "Produtos de exemplo adicionados."
                )

                loadProducts()
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao adicionar produtos de exemplo."
                )
            }
        }
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = productRepository.addProduct(product)

            result.onSuccess {
                uiState = uiState.copy(
                    isLoading = false,
                    successMessage = "Produto adicionado com sucesso."
                )

                loadProducts()
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao adicionar produto."
                )
            }
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = productRepository.updateProduct(product)

            result.onSuccess {
                uiState = uiState.copy(
                    isLoading = false,
                    successMessage = "Produto atualizado com sucesso."
                )

                loadProducts()
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao atualizar produto."
                )
            }
        }
    }

    fun updateQuantity(productId: String, newQuantity: Int) {
        viewModelScope.launch {
            val safeQuantity = if (newQuantity < 0) 0 else newQuantity

            val result = productRepository.updateQuantity(
                productId = productId,
                newQuantity = safeQuantity
            )

            result.onSuccess {
                uiState = uiState.copy(
                    successMessage = "Quantidade atualizada.",
                    errorMessage = null
                )

                loadProducts()
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    errorMessage = exception.message ?: "Erro ao atualizar quantidade."
                )
            }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = productRepository.deleteProduct(productId)

            result.onSuccess {
                uiState = uiState.copy(
                    isLoading = false,
                    successMessage = "Produto excluído com sucesso."
                )

                loadProducts()
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao excluir produto."
                )
            }
        }
    }

    fun selectCategory(category: String) {
        uiState = uiState.copy(selectedCategory = category)
    }

    fun updateSearchQuery(query: String) {
        uiState = uiState.copy(searchQuery = query)
    }

    fun clearMessages() {
        uiState = uiState.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}