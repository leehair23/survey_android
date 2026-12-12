package com.example.kotline_pr.ui.profiles.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.example.kotline_pr.data_access.local.TokenManager
import com.example.kotline_pr.data_access.remote.ApiErrorParser
import com.example.kotline_pr.data_access.remote.api.UserApi
import com.example.kotline_pr.global.EventManager
import com.example.kotline_pr.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userApi: UserApi,
    private val tokenManager: TokenManager,
    private val eventManager: EventManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        fetchProfile()
    }

    fun fetchProfile() {
        viewModelScope.launch {
            // Don't show a huge loading spinner if we already have data
            _uiState.update { it.copy(isLoading = it.user == null, errorMessage = null) }
            try {
                val response = userApi.getMe()
                if (response.isSuccessful && response.body()?.payload != null) {
                    _uiState.update {
                        it.copy(isLoading = false, user = response.body()!!.payload)
                    }
                } else {
                    val errorMsg = ApiErrorParser.parseError(response)
                    _uiState.update { it.copy(isLoading = false, errorMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Network error") }
            }
        }
    }


    fun logout(navController: NavController) {
        viewModelScope.launch {
            // Clear tokens locally
            tokenManager.clearTokens()
            eventManager.showSnackbar("Logged out successfully")

            // Navigate to Login and clear the backstack
            navController.navigate(Routes.SIGN_IN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    fun deleteProfile(navController: NavController) {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, errorMessage = null) }
            try {
                val response = userApi.deleteProfile()
                if (response.isSuccessful) {
                    eventManager.showSnackbar("Account deleted successfully")
                    // Once deleted, the user should be logged out
                    logout(navController)
                } else {
                    val errorMsg = ApiErrorParser.parseError(response)
                    _uiState.update { it.copy(isActionLoading = false, errorMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isActionLoading = false, errorMessage = e.message ?: "Network error") }
            }
        }
    }
}
