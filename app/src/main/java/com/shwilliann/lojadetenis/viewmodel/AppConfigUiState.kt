package com.shwilliann.lojadetenis.viewmodel

import com.shwilliann.lojadetenis.data.model.AppConfig

data class AppConfigUiState(
    val isLoading: Boolean = false,
    val config: AppConfig = AppConfig(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)