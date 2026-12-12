package com.example.kotline_pr.data_access.remote.dto

import kotlinx.serialization.Serializable
import java.util.UUID
@Serializable
data class UserDto(
    val id: String,
    val username: String,
    val email: String,
    val enabled: Boolean? = null,
    val role: String
)
