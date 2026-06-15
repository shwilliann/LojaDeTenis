package com.shwilliann.lojadetenis.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shwilliann.lojadetenis.data.model.AppConfig
import com.shwilliann.lojadetenis.data.repository.AppConfigRepository
import kotlinx.coroutines.launch

class AppConfigViewModel(
    private val appConfigRepository: AppConfigRepository = AppConfigRepository()
) : ViewModel() {

    var uiState by mutableStateOf(AppConfigUiState())
        private set

    init {
        loadAppConfig()
    }

    fun loadAppConfig() {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null
            )

            val result = appConfigRepository.getAppConfig()

            result.onSuccess { config ->
                uiState = uiState.copy(
                    isLoading = false,
                    config = config,
                    errorMessage = null
                )
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao carregar informações da loja."
                )
            }
        }
    }

    fun updateAppConfig(config: AppConfig) {
        viewModelScope.launch {
            uiState = uiState.copy(
                isLoading = true,
                errorMessage = null,
                successMessage = null
            )

            val result = appConfigRepository.updateAppConfig(config)

            result.onSuccess {
                uiState = uiState.copy(
                    isLoading = false,
                    config = config,
                    successMessage = "Informações da loja atualizadas.",
                    errorMessage = null
                )
            }

            result.onFailure { exception ->
                uiState = uiState.copy(
                    isLoading = false,
                    errorMessage = exception.message ?: "Erro ao atualizar informações.",
                    successMessage = null
                )
            }
        }
    }

    fun clearMessages() {
        uiState = uiState.copy(
            errorMessage = null,
            successMessage = null
        )
    }
}