package com.example.kotline_pr.ui.profiles.update

data class ProfileUpdateUiState(
    val username: String = "",
    val email: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)
