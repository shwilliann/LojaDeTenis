package com.shwilliann.lojadetenis.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shwilliann.lojadetenis.data.repository.AuthRepository
import com.shwilliann.lojadetenis.utils.ValidationUtils
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    var uiState by mutableStateOf(AuthUiState())
        private set

    init {
        checkLoggedUser()
    }

    fun checkLoggedUser() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true)

            val result = authRepository.getCurrentAppUser()

            result.onSuccess { user ->
                uiState = uiState.copy(
                    isAuthenticated = user != null,
                    user = user,
                    isLoading = false,
                    errorMessage = null
                )
            }

            result.onFailure {
                uiState = uiState.copy(
                    isAuthenticated = false,
                    user = null,
                    isLoading = false
                )
            }
        }
    }

    fun login(email: String, password: String) {
        val emailError = ValidationUtils.validateEmail(email)
        val passwordError = ValidationUtils.validatePassword(password)

        if (emailError != null) {
            uiState = uiState.copy(errorMessage = emailError)
            return
        }

        if (passwordError != null) {
            uiState = uiState.copy(errorMessage = passwordError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = authRepository.login(email, password)

            result.onSuccess { user ->
                uiState = uiState.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    user = user,
                    successMessage = "Login realizado com sucesso.",
                    errorMessage = null
                )
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    isAuthenticated = false,
                    user = null,
                    errorMessage = exception.message ?: "Erro ao fazer login.",
                    successMessage = null
                )
            }
        }
    }

    fun register(name: String, email: String, password: String) {
        val nameError = ValidationUtils.validateName(name)
        val emailError = ValidationUtils.validateEmail(email)
        val passwordError = ValidationUtils.validatePassword(password)

        if (nameError != null) {
            uiState = uiState.copy(errorMessage = nameError)
            return
        }

        if (emailError != null) {
            uiState = uiState.copy(errorMessage = emailError)
            return
        }

        if (passwordError != null) {
            uiState = uiState.copy(errorMessage = passwordError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = authRepository.register(name, email, password)

            result.onSuccess { user ->
                uiState = uiState.copy(
                    isLoading = false,
                    isAuthenticated = true,
                    user = user,
                    successMessage = "Conta criada com sucesso.",
                    errorMessage = null
                )
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    isAuthenticated = false,
                    user = null,
                    errorMessage = exception.message ?: "Erro ao criar conta.",
                    successMessage = null
                )
            }
        }
    }

    fun resetPassword(email: String) {
        val emailError = ValidationUtils.validateEmail(email)

        if (emailError != null) {
            uiState = uiState.copy(errorMessage = emailError)
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = authRepository.resetPassword(email)

            result.onSuccess {
                uiState = uiState.copy(
                    isLoading = false,
                    successMessage = "Enviamos um email para redefinir sua senha.",
                    errorMessage = null
                )
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao enviar email de recuperação.",
                    successMessage = null
                )
            }
        }
    }

    fun logout() {
        authRepository.logout()

        uiState = AuthUiState(
            isLoading = false,
            isAuthenticated = false,
            user = null
        )
    }

    fun clearMessages() {
        uiState = uiState.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}