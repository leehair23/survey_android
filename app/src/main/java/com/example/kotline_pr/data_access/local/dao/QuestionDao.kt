package com.example.kotline_pr.data_access.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.kotline_pr.data_access.local.QuestionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Query("SELECT * FROM questions WHERE surveyId = :surveyId ORDER BY orderIndex ASC")
    fun getQuestionsForSurvey(surveyId: String): Flow<List<QuestionEntity>>
}
