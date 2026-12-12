package com.example.kotline_pr.ui.survey.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotline_pr.data_access.local.TokenManager
import com.example.kotline_pr.data_access.remote.api.SurveyApi
import com.example.kotline_pr.data_access.remote.dto.VoteRequestDto
import com.example.kotline_pr.domain.model.QuestionType
import com.example.kotline_pr.domain.model.UserRole
import com.example.kotline_pr.global.EventManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SurveyDetailViewModel @Inject constructor(
    private val surveyApi: SurveyApi,
    private val tokenManager: TokenManager,
    private val eventManager: EventManager,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val surveyId: String =
        checkNotNull(savedStateHandle["surveyId"])

    private val _uiState = MutableStateFlow(
        SurveyDetailUiState(isLoading = true)
    )

    val uiState: StateFlow<SurveyDetailUiState> =
        _uiState.asStateFlow()

    init {
        fetchSurveyDetails()
    }

    fun submitVotes(answers: Map<String, List<String>>) {
        val currentState = _uiState.value

        if (currentState.questions.isEmpty()) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    submitErrorMessage = null,
                    isSubmitSuccess = false
                )
            }

            try {
                var allSuccessful = true
                var errorMessage = ""

                for (question in currentState.questions) {
                    val answer = answers[question.id]
                        ?.takeIf { it.isNotEmpty() }
                        ?: continue

                    val voteRequest = when (question.type) {
                        QuestionType.SINGLE_CHOICE -> {
                            VoteRequestDto(
                                questionId = question.id,
                                optionIds = answer
                            )
                        }
                        QuestionType.MULTIPLE_CHOICE -> {
                            VoteRequestDto(
                                questionId = question.id,
                                optionIds = answer
                            )
                        }
                        QuestionType.TEXT_ANSWER -> {
                            VoteRequestDto(
                                questionId = question.id,
                                textAnswer = answer.firstOrNull()
                            )
                        }
                        QuestionType.RATING -> {
                            val rating = answer.firstOrNull()?.toIntOrNull()
                            if (rating == null || rating !in 1..10) {
                                allSuccessful = false
                                errorMessage = "Invalid rating for question: ${question.text}"
                                break
                            }
                            VoteRequestDto(
                                questionId = question.id,
                                ratingValue = rating
                            )
                        }
                    }
                    val response = surveyApi.castVote(voteRequest)
                    if (!response.isSuccessful) {
                        allSuccessful = false
                        errorMessage =
                            com.example.kotline_pr.data_access.remote.ApiErrorParser
                                .parseError(response)
                        break
                    }
                }
                if (allSuccessful) {
                    eventManager.showSnackbar("Vote submitted successfully")
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isSubmitSuccess = true
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            submitErrorMessage = errorMessage
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        submitErrorMessage = e.message ?: "Network error"
                    )
                }
            }
        }
    }

    private fun fetchSurveyDetails() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    survey = null,
                    questions = emptyList()
                )
            }

            try {
                // 1. Get authenticated user's role
                val role = checkNotNull(tokenManager.userRoleFlow.first()) {
                    "User role not found"
                }

                // 2. Fetch surveys based on role
                val response = when (role) {
                    UserRole.ADMIN -> surveyApi.getAllSurveysForAdmin()
                    UserRole.USER -> surveyApi.getAvailableSurveys()
                }

                // 3. Validate API response
                if (!response.isSuccessful) {
                    error("Failed to fetch survey: ${response.code()} ${response.message()}")
                }

                val surveys = checkNotNull(response.body()?.payload) {
                    "Survey response is empty"
                }

                // 4. Find requested survey
                val targetSurvey = surveys.find {
                    it.id == surveyId
                } ?: error("Survey not found")

                // 5. Map DTOs to UI models
                val questionItems = targetSurvey.questions
                    .sortedBy { it.orderIndex }
                    .map { question ->
                        QuestionDetailItem(
                            id = question.id,
                            text = question.text,
                            type = QuestionType.entries.firstOrNull {
                                it.name == question.type
                            } ?: QuestionType.TEXT_ANSWER,
                            options = question.options
                                .sortedBy { it.orderIndex }
                                .map { option ->
                                    OptionDetailItem(
                                        id = option.id,
                                        text = option.text
                                    )
                                }
                        )
                    }

                // 6. Update UI state
                _uiState.update {
                    it.copy(
                        survey = targetSurvey,
                        questions = questionItems
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        errorMessage = e.message ?: "Unable to load survey"
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }
}