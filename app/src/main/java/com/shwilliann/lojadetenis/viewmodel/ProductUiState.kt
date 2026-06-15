package com.shwilliann.lojadetenis.viewmodel

import com.shwilliann.lojadetenis.data.model.Product

data class ProductUiState(
    val isLoading: Boolean = false,
    val products: List<Product> = emptyList(),
    val selectedCategory: String = "Todos",
    val searchQuery: String = "",
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val filteredProducts: List<Product>
        get() {
            return products.filter { product ->
                val matchesCategory = selectedCategory == "Todos" ||
                        product.category.equals(selectedCategory, ignoreCase = true)

                val matchesSearch = searchQuery.isBlank() ||
                        product.name.contains(searchQuery, ignoreCase = true) ||
                        product.brand.contains(searchQuery, ignoreCase = true) ||
                        product.category.contains(searchQuery, ignoreCase = true)

                matchesCategory && matchesSearch
            }
        }

    val featuredProducts: List<Product>
        get() {
            return products.filter { it.featured }
        }
}