package com.example.kotline_pr.data_access.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class VoteResponseDto(
    val voteId: Long,
    val message: String
)
