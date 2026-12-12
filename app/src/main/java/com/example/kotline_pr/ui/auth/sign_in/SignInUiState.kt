package com.example.kotline_pr.ui.auth.sign_in

data class SignInUiState(
    val username: String = "",
    val password: String = "",
    val userRole: String? = null,
    val isShowingPassword: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false // trigger navigation once it is true
)