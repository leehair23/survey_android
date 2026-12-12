package com.example.kotline_pr.data_access.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RoleDto(
    val id: Int,
    val name: String // e.g., "ADMIN" or "USER"
)
