package com.example.kotline_pr.data_access.repository

import com.example.kotline_pr.data_access.local.QuestionEntity
import com.example.kotline_pr.data_access.local.dao.QuestionDao
import com.example.kotline_pr.domain.repository.QuestionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class QuestionRepositoryImpl @Inject constructor(
    private val questionDao: QuestionDao
) : QuestionRepository {
    override fun getQuestionsForSurvey(surveyId: String): Flow<List<QuestionEntity>> =
        questionDao.getQuestionsForSurvey(surveyId)

    override suspend fun saveQuestions(questions: List<QuestionEntity>) =
        questionDao.insertQuestions(questions)

}