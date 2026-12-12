package com.example.kotline_pr.data_access.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import android.util.Base64
import com.example.kotline_pr.domain.model.UserRole

@Serializable
data class JwtPayload(
    val sub: String,
    val role: String,
    val iss: String,
    val userId: String,
    val username: String,
    val email: String? = null,
    val exp: Long,
    val iat: Long
) {
    // Helper property to easily get the UserRole enum
    val userRole: UserRole
        get() = try {
            UserRole.valueOf(role)
        } catch (e: IllegalArgumentException) {
            UserRole.USER // Fallback, though validation prevents this
        }

}

object JwtDecoder {
    private val json = Json { ignoreUnknownKeys = true }
    private val allowedRoles = setOf("ADMIN", "USER")

    fun decodePayload(token: String): JwtPayload? {
        return runCatching {
            val parts = token.split(".")
            // JWT must have exactly 3 segments
            require(parts.size == 3)
            // Decode the Payload (middle segment)
            val payloadJson = Base64.decode(
                parts[1],
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            ).decodeToString().trim()

            val payload = json.decodeFromString<JwtPayload>(payloadJson)
            require(isValid(payload))
            payload
        }.getOrNull()
    }

    private fun isValid(payload: JwtPayload): Boolean {
        val currentTime = System.currentTimeMillis() / 1000

        return with(payload) {
            // Required fields
            sub.isNotBlank() &&
                    userId.isNotBlank() &&
                    username.isNotBlank() &&
                    iss == "self" &&
                    (email == null || email.isNotBlank()) &&
                    // Allowed roles
                    role in allowedRoles &&
                    // Timestamp validation
                    exp > currentTime &&
                    iat <= currentTime
        }
    }
}