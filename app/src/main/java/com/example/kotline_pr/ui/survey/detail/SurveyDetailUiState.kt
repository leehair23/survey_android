package com.example.kotline_pr.ui.survey.detail

import com.example.kotline_pr.data_access.remote.dto.SurveyDto
import com.example.kotline_pr.domain.model.QuestionType

data class SurveyDetailUiState(
    val isLoading: Boolean = false,
    val survey: SurveyDto? = null,
    val questions: List<QuestionDetailItem> = emptyList(),
    val errorMessage: String? = null,

    // Tracks user answers: Map<QuestionId, Answer>
    // For TEXT_ANSWER: "My text"
    // For SINGLE_CHOICE / RATING: "OptionId"
    // For MULTIPLE_CHOICE: "OptionId1,OptionId2"
    val answers: Map<String, String> = emptyMap(),
    val isSubmitting: Boolean = false,
    val isSubmitSuccess: Boolean = false,
    val submitErrorMessage: String? = null,
    val submittedQuestionIds: Set<String> = emptySet()
)

data class QuestionDetailItem(
    val id: String,
    val text: String,
    val type: QuestionType,
    val options: List<OptionDetailItem>
)

data class OptionDetailItem(
    val id: String,
    val text: String
)

