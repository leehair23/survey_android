package com.example.kotline_pr.ui.survey.list

import com.example.kotline_pr.data_access.remote.dto.SurveyDto
import com.example.kotline_pr.domain.model.UserRole

data class SurveyListUiState(
    val isLoading: Boolean = false,
    val userRole: UserRole? = UserRole.USER,
    val surveys: List<SurveyDto> = emptyList(),
    val votedSurveyIds: Set<String> = emptySet(),
    val errorMessage: String? = null,
    val deletingSurveyId: String? = null
)
