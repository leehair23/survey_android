package com.example.kotline_pr.ui.survey.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kotline_pr.data_access.local.TokenManager
import com.example.kotline_pr.data_access.remote.api.SurveyApi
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
class SurveyListViewModel @Inject constructor(
    private val tokenManager: TokenManager,
    private val surveyApi: SurveyApi,
    private val eventManager: EventManager
) : ViewModel() {
    // Make _uiState as mutable, making the Unidirectional Data Flow, therefore,
    // ensures thhat only the ViewModel can modify the state
    private val _uiState = MutableStateFlow(SurveyListUiState())
    // This one is read-only, using as a consumable
    val uiState: StateFlow<SurveyListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val role = tokenManager.userRoleFlow.first()
            _uiState.update { it.copy(userRole = role) }
        }
        loadSurveys()
    }

    fun deleteSurvey(id: String) {
        // Suppress multiple deletion if deleting survey is happening
        if (_uiState.value.deletingSurveyId != null) return

        if (id.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Survey ID cannot be empty")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    deletingSurveyId = id,
                    errorMessage = null
                )
            }

            try {
                val response = surveyApi.deleteSurvey(id)

                if (response.isSuccessful) {
                    eventManager.showSnackbar("Survey deleted successfully")
                    // Reload surveys after successful deletion
                    val role = tokenManager.userRoleFlow.first()

                    val surveyResponse = if (role == UserRole.ADMIN) {
                        surveyApi.getAllSurveysForAdmin()
                    } else {
                        surveyApi.getAvailableSurveys()
                    }

                    val surveys = surveyResponse.body()?.payload

                    if (surveyResponse.isSuccessful && surveys != null) {
                        _uiState.update {
                            it.copy(surveys = surveys)
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                errorMessage = "Deleted successfully, but failed to reload surveys."
                            )
                        }
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            errorMessage = "Failed to delete: ${response.code()} ${response.message()}"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(errorMessage = e.message ?: "Network error")
                }
            } finally {
                _uiState.update {
                    it.copy(deletingSurveyId = null)
                }
            }
        }
    }

    private fun loadSurveys() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            val role = tokenManager.userRoleFlow.first()

            _uiState.update { it.copy(userRole = role) }

            val result = runCatching {
                if (role == UserRole.ADMIN) {
                    surveyApi.getAllSurveysForAdmin()
                } else {
                    surveyApi.getAvailableSurveys()
                }
            }

            result.fold(
                onSuccess = { response ->
                    val surveyPayload = response.body()?.payload
                    if (response.isSuccessful && surveyPayload != null) {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                surveys = surveyPayload
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = "Failed to load: ${response.code()} ${response.message()}"
                            )
                        }
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Network error"
                        )
                    }
                }
            )
        }
    }
}