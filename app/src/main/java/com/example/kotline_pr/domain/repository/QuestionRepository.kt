package com.example.kotline_pr.domain.repository

import com.example.kotline_pr.data_access.local.QuestionEntity
import kotlinx.coroutines.flow.Flow

interface QuestionRepository {
    fun getQuestionsForSurvey(surveyId: String): Flow<List<QuestionEntity>>
    suspend fun saveQuestions(questions: List<QuestionEntity>)
}