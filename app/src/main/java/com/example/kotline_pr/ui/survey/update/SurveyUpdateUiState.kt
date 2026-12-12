package com.example.kotline_pr.ui.survey.update

import com.example.kotline_pr.domain.model.SurveyStatus
import com.example.kotline_pr.ui.survey.creation.QuestionFormState

data class SurveyUpdateUiState(
    val title: String = "",
    val description: String = "",
    val status: SurveyStatus = SurveyStatus.DRAFT,
    val questions: List<QuestionFormState> = emptyList(),

    val isLoading: Boolean = true, // True initially while fetching the survey
    val errorMessage: String? = null,

    // Submit states
    val isSubmitting: Boolean = false,
    val isSuccess: Boolean = false,
    val submitErrorMessage: String? = null
)
