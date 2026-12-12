package com.example.kotline_pr.ui.survey.update

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotline_pr.data_access.remote.ApiErrorParser
import com.example.kotline_pr.data_access.remote.api.SurveyApi
import com.example.kotline_pr.data_access.remote.dto.OptionRequest
import com.example.kotline_pr.data_access.remote.dto.QuestionRequest
import com.example.kotline_pr.data_access.remote.dto.SurveyCreateRequestDto
import com.example.kotline_pr.domain.model.QuestionType
import com.example.kotline_pr.domain.model.SurveyStatus
import com.example.kotline_pr.global.EventManager
import com.example.kotline_pr.ui.survey.creation.OptionFormState
import com.example.kotline_pr.ui.survey.creation.QuestionFormState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SurveyUpdateViewModel @Inject constructor(
    private val surveyApi: SurveyApi,
    private val eventManager: EventManager,
    savedStateHandle: SavedStateHandle
): ViewModel() {
    // Retrieve the ID passed from the NavHost
    private val surveyId: String = checkNotNull(savedStateHandle["surveyId"])

    private val _uiState = MutableStateFlow(SurveyUpdateUiState())
    val uiState: StateFlow<SurveyUpdateUiState> = _uiState.asStateFlow()

    init {
        fetchSurveyForUpdate()
    }

    private fun fetchSurveyForUpdate() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = surveyApi.getSurveyById(surveyId)
                if (response.isSuccessful && response.body()?.payload != null) {
                    val surveyDto = response.body()!!.payload!!

                    // Map the DTO back into the Form UI State
                    val questionStates = surveyDto.questions
                        .sortedBy { it.orderIndex }
                        .map { qDto ->
                            QuestionFormState(
                                id = qDto.id,
                                text = qDto.text,
                                type = try { QuestionType.valueOf(qDto.type) } catch (e: Exception) { QuestionType.TEXT_ANSWER },
                                options = qDto.options
                                    .sortedBy { it.orderIndex }
                                    .map { oDto -> OptionFormState(id = oDto.id, text = oDto.text) }
                            )
                        }

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            title = surveyDto.title,
                            description = surveyDto.description ?: "",
                            status = try { SurveyStatus.valueOf(surveyDto.status) } catch (e: Exception) { SurveyStatus.DRAFT },
                            questions = if (questionStates.isEmpty()) listOf(QuestionFormState()) else questionStates
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoading = false, errorMessage = "Failed to load survey data") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Network error") }
            }
        }
    }

    // --- Form Actions (Reusing the same logic from Create ViewModel) ---
    fun onTitleChange(title: String) { _uiState.update { it.copy(title = title, submitErrorMessage = null) } }
    fun onDescriptionChange(description: String) { _uiState.update { it.copy(description = description) } }
    fun onStatusChange(status: SurveyStatus) { _uiState.update { it.copy(status = status) } }

    fun addQuestion() { _uiState.update { it.copy(questions = it.questions + QuestionFormState()) } }

    fun removeQuestion(questionId: String) {
        _uiState.update { state ->
            if (state.questions.size <= 1) state
            else state.copy(questions = state.questions.filterNot { it.id == questionId })
        }
    }

    fun onQuestionTextChange(questionId: String, text: String) {
        updateQuestion(questionId) { it.copy(text = text) }
    }

    fun onQuestionTypeChange(questionId: String, type: QuestionType) {
        updateQuestion(questionId) { question ->
            if (type == QuestionType.TEXT_ANSWER || type == QuestionType.RATING) {
                question.copy(type = type, options = emptyList())
            } else {
                val newOptions = if (question.options.isEmpty()) listOf(OptionFormState(), OptionFormState()) else question.options
                question.copy(type = type, options = newOptions)
            }
        }
    }

    fun addOption(questionId: String) {
        updateQuestion(questionId) { it.copy(options = it.options + OptionFormState()) }
    }

    fun removeOption(questionId: String, optionId: String) {
        updateQuestion(questionId) { question ->
            if (question.options.size <= 2) question
            else question.copy(options = question.options.filterNot { it.id == optionId })
        }
    }

    fun onOptionTextChange(questionId: String, optionId: String, text: String) {
        updateQuestion(questionId) { question ->
            val updatedOptions = question.options.map { if (it.id == optionId) it.copy(text = text) else it }
            question.copy(options = updatedOptions)
        }
    }

    private fun updateQuestion(questionId: String, updateLogic: (QuestionFormState) -> QuestionFormState) {
        _uiState.update { state ->
            val updatedQuestions = state.questions.map { if (it.id == questionId) updateLogic(it) else it }
            state.copy(questions = updatedQuestions)
        }
    }

    // --- Submit Update to Server ---
    fun updateSurvey() {
        val currentState = _uiState.value

        if (currentState.title.isBlank()) {
            _uiState.update { it.copy(submitErrorMessage = "Survey title cannot be empty") }
            return
        }

        // Map UI State to Request DTO (Same mapping as Create)
        val questionRequests = currentState.questions.mapIndexed { qIndex, qForm ->
            val optionRequests = qForm.options
                .filter { it.text.isNotBlank() }
                .mapIndexed { oIndex, oForm ->
                    OptionRequest(text = oForm.text, orderIndex = oIndex + 1)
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

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, submitErrorMessage = null) }

            try {
                val response = surveyApi.updateSurvey(surveyId, request)

                if (response.isSuccessful) {
                    eventManager.showSnackbar("Survey updated successfully")
                    _uiState.update { it.copy(isSubmitting = false, isSuccess = true) }
                } else {
                    val errorMsg = ApiErrorParser.parseError(response)
                    _uiState.update { it.copy(isSubmitting = false, submitErrorMessage = errorMsg) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false, submitErrorMessage = e.message ?: "Network error") }
            }
        }
    }

}