package com.shwilliann.lojadetenis.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.shwilliann.lojadetenis.data.model.AppConfig
import com.shwilliann.lojadetenis.utils.Constants
import kotlinx.coroutines.tasks.await

class AppConfigRepository {

    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    suspend fun getAppConfig(): Result<AppConfig> {
        return try {
            val document = firestore
                .collection(Constants.APP_CONFIG_COLLECTION)
                .document("main")
                .get()
                .await()

            if (document.exists()) {
                val config = document.toObject(AppConfig::class.java)
                    ?: AppConfig()

                Result.success(
                    config.copy(id = document.id)
                )
            } else {
                Result.success(AppConfig())
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao carregar informações da loja."))
        }
    }

    suspend fun updateAppConfig(config: AppConfig): Result<Unit> {
        return try {
            val configToSave = config.copy(
                id = "main",
                updatedAt = System.currentTimeMillis()
            )

            firestore
                .collection(Constants.APP_CONFIG_COLLECTION)
                .document("main")
                .set(configToSave)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "Erro ao atualizar informações da loja."))
        }
    }
}