package com.example.kotline_pr.ui.auth.sign_up

data class SignUpUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isShowingPassword: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)