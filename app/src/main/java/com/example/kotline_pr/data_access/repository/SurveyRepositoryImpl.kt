package com.example.kotline_pr.data_access.repository

import com.example.kotline_pr.data_access.local.SurveyEntity
import com.example.kotline_pr.data_access.local.dao.SurveyDao
import com.example.kotline_pr.domain.repository.SurveyRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SurveyRepositoryImpl @Inject constructor(
    private val surveyDao: SurveyDao
) : SurveyRepository {
    override fun getSurveys(): Flow<List<SurveyEntity>> = surveyDao.getAllSurveys()

    override suspend fun getSurveyById(id: String): SurveyEntity? = surveyDao.getSurveyById(id)

    override suspend fun saveSurvey(survey: SurveyEntity) = surveyDao.insertSurvey(survey)

    override suspend fun deleteSurvey(id: String, timestamp: String) = surveyDao.softDeleteSurvey(id, timestamp)

}