package com.example.kotline_pr.ui.survey.creation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotline_pr.data_access.local.TokenManager
import com.example.kotline_pr.data_access.remote.api.SurveyApi
import com.example.kotline_pr.data_access.remote.dto.OptionRequest
import com.example.kotline_pr.data_access.remote.dto.QuestionRequest
import com.example.kotline_pr.data_access.remote.dto.SurveyCreateRequestDto
import com.example.kotline_pr.domain.model.QuestionType
import com.example.kotline_pr.domain.model.SurveyStatus
import com.example.kotline_pr.global.EventManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SurveyCreateViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val surveyApi: SurveyApi,
    private val eventManager: EventManager
): ViewModel() {
    private val _uiState = MutableStateFlow(SurveyCreateUiState())
    val uiState: StateFlow<SurveyCreateUiState> = _uiState.asStateFlow()

    // --- Survey Details ---
    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, errorMessage = null) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onStatusChange(status: SurveyStatus) {
        _uiState.update { it.copy(status = status) }
    }

    // --- Question Actions ---
    fun addQuestion() {
        _uiState.update {
            it.copy(questions = it.questions + QuestionFormState())
        }
    }

    fun removeQuestion(questionId: String) {
        _uiState.update { state ->
            // Don't allow removing the last question
            if (state.questions.size <= 1) state
            else state.copy(questions = state.questions.filterNot { it.id == questionId })
        }
    }

    fun onQuestionTextChange(questionId: String, text: String) {
        updateQuestion(questionId) { it.copy(text = text) }
    }

    fun onQuestionTypeChange(questionId: String, type: QuestionType) {
        updateQuestion(questionId) { question ->
            // If switching to TEXT_ANSWER or RATING, clear the options
            if (type == QuestionType.TEXT_ANSWER || type == QuestionType.RATING) {
                question.copy(type = type, options = emptyList())
            } else {
                // If switching back to choice, ensure there are at least 2 options
                val newOptions = if (question.options.isEmpty()) {
                    listOf(OptionFormState(), OptionFormState())
                } else {
                    question.options
                }
                question.copy(type = type, options = newOptions)
            }
        }
    }

    fun addOption(questionId: String) {
        updateQuestion(questionId) { question ->
            question.copy(options = question.options + OptionFormState())
        }
    }

    fun removeOption(questionId: String, optionId: String) {
        updateQuestion(questionId) { question ->
            // Don't allow removing if there are 2 or fewer options (a choice needs at least 2)
            if (question.options.size <= 2) question
            else question.copy(options = question.options.filterNot { it.id == optionId })
        }
    }

    fun onOptionTextChange(questionId: String, optionId: String, text: String) {
        updateQuestion(questionId) { question ->
            val updatedOptions = question.options.map { option ->
                if (option.id == optionId) option.copy(text = text) else option
            }
            question.copy(options = updatedOptions)
        }
    }

    // --- Submit to Server ---
    fun createSurvey() {
        val currentState = _uiState.value

        // 1. Basic Validation
        if (currentState.title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Survey title cannot be empty") }
            return
        }
        if (currentState.questions.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Survey must have at least one question") }
            return
        }

        // 2. Map UI State to Request DTO
        val questionRequests = currentState.questions.mapIndexed { qIndex, qForm ->
            val optionRequests = qForm.options
                .filter { it.text.isNotBlank() } // Ignore empty options
                .mapIndexed { oIndex, oForm ->
                    OptionRequest(
                        text = oForm.text,
                        orderIndex = oIndex + 1
                    )
                }

            QuestionRequest(
                text = qForm.text,
                type = qForm.type.name,
                orderIndex = qIndex + 1,
                options = optionRequests
            )
        }

        val request = SurveyCreateRequestDto(
            title = currentState.title,
            description = currentState.description.ifBlank { null },
            status = currentState.status,
            questions = questionRequests
        )

        // Send request to server
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            try {
                val response = surveyApi.createSurvey(request)

                if (response.isSuccessful) {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                    eventManager.showSnackbar("Survey created successfully")
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = "Failed: ${response.code()} - ${response.message()}"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.message ?: "Network error")
                }
            }
        }
    }

    // Helper function to reduce boilerplate when updating a specific question
    private fun updateQuestion(questionId: String, updateLogic: (QuestionFormState) -> QuestionFormState) {
        _uiState.update { state ->
            val updatedQuestions = state.questions.map { question ->
                if (question.id == questionId) updateLogic(question) else question
            }
            state.copy(questions = updatedQuestions)
        }
    }
}