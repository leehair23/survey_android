package com.example.kotline_pr.data_access.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse<T>(
    val status: Int,
    val message: String,
    val payload: T? = null,
    val path: String
)