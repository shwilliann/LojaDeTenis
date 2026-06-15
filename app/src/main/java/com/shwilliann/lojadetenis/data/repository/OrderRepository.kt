package com.shwilliann.lojadetenis.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.shwilliann.lojadetenis.data.model.AppUser
import com.shwilliann.lojadetenis.data.model.CartItem
import com.shwilliann.lojadetenis.data.model.CustomerOrder
import com.shwilliann.lojadetenis.data.model.OrderItem
import com.shwilliann.lojadetenis.utils.Constants
import kotlinx.coroutines.tasks.await

class OrderRepository {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    suspend fun finishOrder(
        user: AppUser?,
        cartItems: List<CartItem>
    ): Result<String> {
        return try {
            if (user == null) {
                return Result.failure(Exception("Usuário não encontrado. Faça login novamente."))
            }

            if (cartItems.isEmpty()) {
                return Result.failure(Exception("Carrinho vazio."))
            }

            val orderDocument = firestore
                .collection(Constants.ORDERS_COLLECTION)
                .document()

            val orderItems = cartItems.map { cartItem ->
                OrderItem(
                    productId = cartItem.product.id,
                    productName = cartItem.product.name,
                    brand = cartItem.product.brand,
                    category = cartItem.product.category,
                    imageUrl = cartItem.product.imageUrl,
                    unitPrice = cartItem.product.price,
                    quantity = cartItem.quantity,
                    totalPrice = cartItem.totalPrice
                )
            }

            val order = CustomerOrder(
                id = orderDocument.id,
                userId = user.uid,
                userName = user.name,
                userEmail = user.email,
                items = orderItems,
                totalItems = cartItems.sumOf { it.quantity },
                totalPrice = cartItems.sumOf { it.totalPrice },
                status = "finalizado",
                createdAt = System.currentTimeMillis()
            )

            firestore.runTransaction { transaction ->
                cartItems.forEach { cartItem ->
                    val productRef = firestore
                        .collection(Constants.PRODUCTS_COLLECTION)
                        .document(cartItem.product.id)

                    val snapshot = transaction.get(productRef)

                    val currentQuantity = snapshot.getLong("quantity")?.toInt() ?: 0

                    if (currentQuantity < cartItem.quantity) {
                        throw Exception("Estoque insuficiente para ${cartItem.product.name}.")
                    }

                    val newQuantity = currentQuantity - cartItem.quantity

                    transaction.update(
                        productRef,
                        mapOf(
                            "quantity" to newQuantity,
                            "updatedAt" to System.currentTimeMillis()
                        )
                    )
                }

                transaction.set(orderDocument, order)

                orderDocument.id
            }.await()

            Result.success(orderDocument.id)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao finalizar pedido."))
        }
    }

    suspend fun getOrdersForUser(userId: String): Result<List<CustomerOrder>> {
        return try {
            if (userId.isBlank()) {
                return Result.failure(Exception("Usuário inválido."))
            }

            val snapshot = firestore
                .collection(Constants.ORDERS_COLLECTION)
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val orders = snapshot.documents.mapNotNull { document ->
                document.toObject(CustomerOrder::class.java)?.copy(
                    id = document.id
                )
            }.sortedByDescending { it.createdAt }

            Result.success(orders)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao buscar pedidos."))
        }
    }

    suspend fun getAllOrders(): Result<List<CustomerOrder>> {
        return try {
            val snapshot = firestore
                .collection(Constants.ORDERS_COLLECTION)
                .get()
                .await()

            val orders = snapshot.documents.mapNotNull { document ->
                document.toObject(CustomerOrder::class.java)?.copy(
                    id = document.id
                )
            }.sortedByDescending { it.createdAt }

            Result.success(orders)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao buscar pedidos da loja."))
        }
    }
}