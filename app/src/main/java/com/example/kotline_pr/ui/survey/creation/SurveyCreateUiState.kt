package com.example.kotline_pr.ui.survey.creation

import com.example.kotline_pr.domain.model.QuestionType
import com.example.kotline_pr.domain.model.SurveyStatus

data class SurveyCreateUiState(
    val title: String = "",
    val description: String = "",
    val status: SurveyStatus = SurveyStatus.DRAFT,
    val questions: List<QuestionFormState> = listOf(QuestionFormState()), // Start with one empty question
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

data class QuestionFormState(
    val id: String = java.util.UUID.randomUUID().toString(), // Local ID for UI tracking
    val text: String = "",
    val type: QuestionType = QuestionType.SINGLE_CHOICE,
    val options: List<OptionFormState> = listOf(OptionFormState(), OptionFormState()) // Start with 2 empty options for choice questions
)

data class OptionFormState(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String = ""
)
