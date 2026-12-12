package com.example.kotline_pr.data_access.remote.dto

import com.example.kotline_pr.domain.model.SurveyStatus
import kotlinx.serialization.Serializable

@Serializable
data class SurveyDto(
    val id: String,
    val title: String,
    val description: String? = null,
    val status: String,
    val createdAt: String? = null,
    val updatedAt: String? = null,
    val publishedAt: String? = null,
    val questions: List<QuestionDto> = emptyList()
)

@Serializable
data class QuestionDto(
    val id: String,
    val text: String,
    val type: String,
    val orderIndex: Int,
    val options: List<OptionDto> = emptyList()
)

@Serializable
data class OptionDto(
    val id: String,
    val text: String,
    val orderIndex: Int
)
