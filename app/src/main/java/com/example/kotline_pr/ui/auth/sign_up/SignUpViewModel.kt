package com.example.kotline_pr.ui.auth.sign_up

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotline_pr.data_access.local.TokenManager
import com.example.kotline_pr.data_access.remote.ApiErrorParser
import com.example.kotline_pr.data_access.remote.api.AuthApi
import com.example.kotline_pr.data_access.remote.dto.SignUpRequestDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val authApi: AuthApi
) : ViewModel() {
    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun onUsernameChange(username: String) {
        _uiState.update { it.copy(username = username, errorMessage = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun togglePasswordVisibility() {
        _uiState.update { currentState ->
            currentState.copy(isShowingPassword = !currentState.isShowingPassword)
        }
    }

    fun signUp() {
        val currentState = _uiState.value
        if (currentState.username.isBlank() || currentState.password.isBlank() || currentState.email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Username, email and password cannot be empty") }
            return
        }
        viewModelScope.launch {
            // Update state for requesting API
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = authApi.signUp(
                    SignUpRequestDto(
                        username = currentState.username,
                        email =  currentState.email,
                        password = currentState.password
                    )
                )
                val authPayload = response.body()?.payload
                if (response.isSuccessful && authPayload != null) {
                    // Save tokens to DataStore
                    tokenManager.saveTokens(authPayload.accessToken, authPayload.refreshToken)
                    // Update state to trigger navigation
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                } else {
                    val errorMsg = ApiErrorParser.parseError(response)
                    _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Unknown error occurred"
                    )
                }
            }
        }
    }
}