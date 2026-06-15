package com.shwilliann.lojadetenis.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.shwilliann.lojadetenis.data.model.Product
import com.shwilliann.lojadetenis.utils.Constants
import kotlinx.coroutines.tasks.await

class ProductRepository {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    suspend fun getProducts(): Result<List<Product>> {
        return try {
            val snapshot = firestore
                .collection(Constants.PRODUCTS_COLLECTION)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val products = snapshot.documents.mapNotNull { document ->
                document.toObject(Product::class.java)?.copy(
                    id = document.id
                )
            }

            Result.success(products)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao buscar produtos."))
        }
    }

    suspend fun addProduct(product: Product): Result<Unit> {
        return try {
            val document = firestore
                .collection(Constants.PRODUCTS_COLLECTION)
                .document()

            val productToSave = product.copy(
                id = document.id,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            )

            document.set(productToSave).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao adicionar produto."))
        }
    }

    suspend fun updateProduct(product: Product): Result<Unit> {
        return try {
            if (product.id.isBlank()) {
                return Result.failure(Exception("Produto inválido."))
            }

            val productToUpdate = product.copy(
                updatedAt = System.currentTimeMillis()
            )

            firestore
                .collection(Constants.PRODUCTS_COLLECTION)
                .document(product.id)
                .set(productToUpdate)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao atualizar produto."))
        }
    }

    suspend fun updateQuantity(
        productId: String,
        newQuantity: Int
    ): Result<Unit> {
        return try {
            if (productId.isBlank()) {
                return Result.failure(Exception("Produto inválido."))
            }

            firestore
                .collection(Constants.PRODUCTS_COLLECTION)
                .document(productId)
                .update(
                    mapOf(
                        "quantity" to newQuantity,
                        "updatedAt" to System.currentTimeMillis()
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao atualizar quantidade."))
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        return try {
            if (productId.isBlank()) {
                return Result.failure(Exception("Produto inválido."))
            }

            firestore
                .collection(Constants.PRODUCTS_COLLECTION)
                .document(productId)
                .delete()
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao excluir produto."))
        }
    }

    suspend fun seedSampleProducts(): Result<Unit> {
        return try {
            val existingProducts = firestore
                .collection(Constants.PRODUCTS_COLLECTION)
                .limit(1)
                .get()
                .await()

            if (!existingProducts.isEmpty) {
                return Result.success(Unit)
            }

            val sampleProducts = listOf(
                Product(
                    name = "Nike Air Max Urban",
                    brand = "Nike",
                    category = "Tênis",
                    description = "Tênis urbano confortável, ideal para uso casual e caminhadas.",
                    price = 399.90,
                    oldPrice = 499.90,
                    quantity = 15,
                    imageUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80",
                    sizes = listOf("38", "39", "40", "41", "42"),
                    colors = listOf("Vermelho", "Branco", "Preto"),
                    featured = true
                ),
                Product(
                    name = "Adidas Runner Street",
                    brand = "Adidas",
                    category = "Tênis",
                    description = "Modelo esportivo leve para treino, corrida leve e dia a dia.",
                    price = 349.90,
                    oldPrice = 429.90,
                    quantity = 20,
                    imageUrl = "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=900&q=80",
                    sizes = listOf("37", "38", "39", "40", "41", "42", "43"),
                    colors = listOf("Branco", "Cinza"),
                    featured = true
                ),
                Product(
                    name = "Puma Smash Classic",
                    brand = "Puma",
                    category = "Tênis",
                    description = "Tênis casual clássico com acabamento moderno e confortável.",
                    price = 279.90,
                    oldPrice = 329.90,
                    quantity = 12,
                    imageUrl = "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?auto=format&fit=crop&w=900&q=80",
                    sizes = listOf("38", "39", "40", "41"),
                    colors = listOf("Preto", "Branco"),
                    featured = false
                ),
                Product(
                    name = "Mizuno Wave Pro",
                    brand = "Mizuno",
                    category = "Tênis",
                    description = "Tênis premium para conforto, estabilidade e performance.",
                    price = 599.90,
                    oldPrice = 699.90,
                    quantity = 8,
                    imageUrl = "https://images.unsplash.com/photo-1515955656352-a1fa3ffcd111?auto=format&fit=crop&w=900&q=80",
                    sizes = listOf("39", "40", "41", "42", "43"),
                    colors = listOf("Azul", "Branco"),
                    featured = true
                ),
                Product(
                    name = "Meia Cano Alto Sport",
                    brand = "Urban Socks",
                    category = "Meias",
                    description = "Meia confortável com tecido respirável para treino e casual.",
                    price = 39.90,
                    oldPrice = 49.90,
                    quantity = 35,
                    imageUrl = "https://images.unsplash.com/photo-1586350977771-b3b0abd50c82?auto=format&fit=crop&w=900&q=80",
                    sizes = listOf("P", "M", "G"),
                    colors = listOf("Branco", "Preto"),
                    featured = false
                ),
                Product(
                    name = "Cinto Couro Casual",
                    brand = "Classic Wear",
                    category = "Cintos",
                    description = "Cinto casual em couro sintético com fivela metálica.",
                    price = 89.90,
                    oldPrice = 119.90,
                    quantity = 18,
                    imageUrl = "https://images.unsplash.com/photo-1624222247344-550fb60583dc?auto=format&fit=crop&w=900&q=80",
                    sizes = listOf("M", "G", "GG"),
                    colors = listOf("Preto", "Marrom"),
                    featured = false
                ),
                Product(
                    name = "Relógio Esportivo Digital",
                    brand = "Sport Time",
                    category = "Relógios",
                    description = "Relógio digital resistente, moderno e ideal para rotina esportiva.",
                    price = 149.90,
                    oldPrice = 199.90,
                    quantity = 10,
                    imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=900&q=80",
                    sizes = listOf("Único"),
                    colors = listOf("Preto"),
                    featured = true
                ),
                Product(
                    name = "Relógio Casual Premium",
                    brand = "Gold Time",
                    category = "Relógios",
                    description = "Relógio elegante para combinar com looks casuais e sociais.",
                    price = 249.90,
                    oldPrice = 319.90,
                    quantity = 6,
                    imageUrl = "https://images.unsplash.com/photo-1533139502658-0198f920d8e8?auto=format&fit=crop&w=900&q=80",
                    sizes = listOf("Único"),
                    colors = listOf("Prata", "Preto"),
                    featured = false
                )
            )

            sampleProducts.forEach { product ->
                addProduct(product).getOrThrow()
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao criar produtos de exemplo."))
        }
    }
}