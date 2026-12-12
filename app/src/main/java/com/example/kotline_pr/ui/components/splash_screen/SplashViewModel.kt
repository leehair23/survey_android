package com.example.kotline_pr.ui.components.splash_screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotline_pr.data_access.local.TokenManager
import com.example.kotline_pr.data_access.remote.api.UserApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val userApi: UserApi
): ViewModel() {
    fun checkSession(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            // Check if access token is saved in Datastore
            val accessToken = tokenManager.accessTokenFlow.first()
            if(accessToken.isNullOrEmpty()) {
                // Redirect to Login page
                onResult(false)
                return@launch
            }
            // Verify access token
            try {
                val response = userApi.getMe()
                if (response.isSuccessful) {
                    // Token is valid, go to Home
                    onResult(true)
                } else {
                    // Token is expired/invalid (e.g., 401), clear it and redirect to Login
                    tokenManager.clearTokens()
                    onResult(false)
                }
            } catch (e: Exception) {
                onResult(false)
            }
        }
    }
}