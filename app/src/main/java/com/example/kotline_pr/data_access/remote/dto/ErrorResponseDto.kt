package com.example.kotline_pr.data_access.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponseDto(
    val timestamp: String? = null,
    val status: Int,
    val error: String? = null,
    val errorCode: String? = null,
    val message: String,
    val path: String? = null
)
