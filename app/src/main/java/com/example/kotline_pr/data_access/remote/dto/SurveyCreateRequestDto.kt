package com.example.kotline_pr.data_access.remote.dto

import com.example.kotline_pr.domain.model.SurveyStatus
import kotlinx.serialization.Serializable

@Serializable
data class SurveyCreateRequestDto(
    val title: String,
    val description: String? = null,
    val status: SurveyStatus, // "DRAFT" or "PUBLISHED"
    val questions: List<QuestionRequest>
)

@Serializable
data class QuestionRequest(
    val text: String,
    val type: String, // "SINGLE_CHOICE", "MULTIPLE_CHOICE", "TEXT_ANSWER", "RATING"
    val orderIndex: Int,
    val options: List<OptionRequest> = emptyList()
)

@Serializable
data class OptionRequest(
    val text: String,
    val orderIndex: Int
)
