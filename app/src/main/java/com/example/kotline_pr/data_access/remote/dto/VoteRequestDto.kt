package com.example.kotline_pr.data_access.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class VoteRequestDto(
    val questionId: String,
    val optionIds: List<String>? = null,
    val textAnswer: String? = null,
    val ratingValue: Int? = null
)
