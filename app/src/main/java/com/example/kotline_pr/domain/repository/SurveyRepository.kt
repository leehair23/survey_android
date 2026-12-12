package com.example.kotline_pr.domain.repository

import com.example.kotline_pr.data_access.local.SurveyEntity
import kotlinx.coroutines.flow.Flow

interface SurveyRepository {
    fun getSurveys(): Flow<List<SurveyEntity>>
    suspend fun getSurveyById(id: String): SurveyEntity?
    suspend fun saveSurvey(survey: SurveyEntity)
    suspend fun deleteSurvey(id: String, timestamp: String)

}