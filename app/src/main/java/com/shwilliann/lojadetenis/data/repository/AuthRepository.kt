package com.shwilliann.lojadetenis.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.shwilliann.lojadetenis.data.model.AppUser
import com.shwilliann.lojadetenis.utils.Constants
import kotlinx.coroutines.tasks.await

class AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()

    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    fun getCurrentUserUid(): String? {
        return auth.currentUser?.uid
    }

    suspend fun login(email: String, password: String): Result<AppUser> {
        return try {
            val authResult = auth
                .signInWithEmailAndPassword(email.trim(), password)
                .await()

            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Usuário não encontrado."))

            val userDoc = firestore
                .collection(Constants.USERS_COLLECTION)
                .document(firebaseUser.uid)
                .get()
                .await()

            val appUser = if (userDoc.exists()) {
                userDoc.toObject(AppUser::class.java)?.copy(uid = firebaseUser.uid)
                    ?: AppUser(
                        uid = firebaseUser.uid,
                        name = firebaseUser.email ?: "",
                        email = firebaseUser.email ?: "",
                        role = Constants.ROLE_CLIENTE
                    )
            } else {
                val newUser = AppUser(
                    uid = firebaseUser.uid,
                    name = firebaseUser.email ?: "",
                    email = firebaseUser.email ?: "",
                    role = Constants.ROLE_CLIENTE
                )

                firestore
                    .collection(Constants.USERS_COLLECTION)
                    .document(firebaseUser.uid)
                    .set(newUser)
                    .await()

                newUser
            }

            Result.success(appUser)
        } catch (e: Exception) {
            Result.failure(Exception(getFirebaseErrorMessage(e)))
        }
    }

    suspend fun register(
        name: String,
        email: String,
        password: String
    ): Result<AppUser> {
        return try {
            val authResult = auth
                .createUserWithEmailAndPassword(email.trim(), password)
                .await()

            val firebaseUser = authResult.user
                ?: return Result.failure(Exception("Não foi possível criar o usuário."))

            val appUser = AppUser(
                uid = firebaseUser.uid,
                name = name.trim(),
                email = email.trim(),
                role = Constants.ROLE_CLIENTE,
                createdAt = System.currentTimeMillis()
            )

            firestore
                .collection(Constants.USERS_COLLECTION)
                .document(firebaseUser.uid)
                .set(appUser)
                .await()

            Result.success(appUser)
        } catch (e: Exception) {
            Result.failure(Exception(getFirebaseErrorMessage(e)))
        }
    }

    suspend fun getCurrentAppUser(): Result<AppUser?> {
        return try {
            val firebaseUser = auth.currentUser
                ?: return Result.success(null)

            val userDoc = firestore
                .collection(Constants.USERS_COLLECTION)
                .document(firebaseUser.uid)
                .get()
                .await()

            val appUser = userDoc.toObject(AppUser::class.java)?.copy(
                uid = firebaseUser.uid
            )

            Result.success(appUser)
        } catch (e: Exception) {
            Result.failure(Exception(getFirebaseErrorMessage(e)))
        }
    }

    suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth
                .sendPasswordResetEmail(email.trim())
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(Exception(getFirebaseErrorMessage(e)))
        }
    }

    fun logout() {
        auth.signOut()
    }

    private fun getFirebaseErrorMessage(exception: Exception): String {
        val message = exception.message ?: ""

        return when {
            message.contains("password is invalid", ignoreCase = true) ->
                "Senha incorreta."

            message.contains("no user record", ignoreCase = true) ->
                "Usuário não encontrado."

            message.contains("email address is already in use", ignoreCase = true) ->
                "Este email já está cadastrado."

            message.contains("badly formatted", ignoreCase = true) ->
                "Email inválido."

            message.contains("network error", ignoreCase = true) ->
                "Erro de conexão. Verifique sua internet."

            message.contains("There is no user record", ignoreCase = true) ->
                "Não existe uma conta com este email."

            else ->
                message.ifBlank { "Ocorreu um erro. Tente novamente." }
        }
    }
}