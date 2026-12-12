package com.example.kotline_pr.data_access.remote.dto

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable

@Serializable
data class SignUpRequestDto(
    val username: String,
    val email: String,
    val password: String
) {
    companion object {
    }
}
