package com.example.kotline_pr.data_access.remote

import com.example.kotline_pr.data_access.local.TokenManager
import com.example.kotline_pr.global.EventManager
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val eventManager: EventManager
) : Authenticator {
    override fun authenticate(route: Route?, response: Response): Request? {
        // Only handle 401 Unauthorized errors
        if (response.code != 401) return null
        // Stop triggering force logout if the user tries to login or register
        val url = response.request.url.toString()
        val isAuthEndpoint = url.contains(ApiRoutes.SIGN_IN) || url.contains(ApiRoutes.SIGN_UP)
        if (isAuthEndpoint) {
            // Let the LoginViewModel handle the error message
            return null
        }

        runBlocking {
            tokenManager.clearTokens()
            eventManager.triggerForceLogout()
        }

        // Return null to tell OkHttp that we cannot retry the request
        return null
    }
}