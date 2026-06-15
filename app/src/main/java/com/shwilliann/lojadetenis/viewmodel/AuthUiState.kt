package com.shwilliann.lojadetenis.viewmodel

import com.shwilliann.lojadetenis.data.model.AppUser

data class AuthUiState(
    val isLoading: Boolean = true,
    val isAuthenticated: Boolean = false,
    val user: AppUser? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)