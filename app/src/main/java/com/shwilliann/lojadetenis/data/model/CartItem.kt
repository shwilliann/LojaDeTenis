package com.shwilliann.lojadetenis.data.model

data class CartItem(
    val product: Product = Product(),
    val quantity: Int = 1
) {
    val totalPrice: Double
        get() = product.price * quantity
}