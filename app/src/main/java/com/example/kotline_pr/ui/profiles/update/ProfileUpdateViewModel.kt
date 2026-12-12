package com.example.kotline_pr.ui.profiles.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotline_pr.data_access.local.TokenManager
import com.example.kotline_pr.data_access.remote.ApiErrorParser
import com.example.kotline_pr.data_access.remote.JwtDecoder
import com.example.kotline_pr.data_access.remote.api.UserApi
import com.example.kotline_pr.data_access.remote.dto.UpdateProfileRequestDto
import com.example.kotline_pr.global.EventManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileUpdateViewModel @Inject constructor(
    private val userApi: UserApi,
    private val tokenManager: TokenManager,
    private val eventManager: EventManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUpdateUiState())
    val uiState: StateFlow<ProfileUpdateUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // 1. Get the current access token from DataStore
            val token = tokenManager.accessTokenFlow.first()

            // 2. Decode the token payload
            val decoded = token?.let { JwtDecoder.decodePayload(it) }

            // 3. Pre-fill the state
            if (decoded != null) {
                _uiState.update {
                    it.copy(
                        username = decoded.username,
                        email = decoded.email ?: "" // Use empty string if email is missing
                    )
                }
                println("Email: " + decoded.email)
            }
        }
    }

    fun onUsernameChange(username: String) { _uiState.update { it.copy(username = username, errorMessage = null) } }
    fun onEmailChange(email: String) { _uiState.update { it.copy(email = email, errorMessage = null) } }

    fun updateProfile() {
        val state = _uiState.value
        if (state.username.isBlank() || state.email.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Username and Email cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = userApi.updateProfile(UpdateProfileRequestDto(state.username, state.email))

                if (response.isSuccessful && response.body()?.payload != null) {
                    val newTokens = response.body()!!.payload!!
                    // CRITICAL: Save the new tokens, otherwise the user will be logged out
                    // on the next API call because their old token has the old username.
                    tokenManager.saveTokens(newTokens.accessToken, newTokens.refreshToken)

                    eventManager.showSnackbar("Profile updated successfully")
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                } else {
                    val errorMsg = ApiErrorParser.parseError(response)
                    _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Network error") }
            }
        }
    }
}
