package com.example.kotline_pr.data_access.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SignInRequestDto(
    val username: String,
    val password: String
)